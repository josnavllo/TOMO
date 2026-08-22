package com.example.proyecto_inter.ui.screens.onboarding
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.data.remote.FirestoreService
import com.example.proyecto_inter.domain.repository.BookRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

sealed class OnboardingImportState {
    object Idle : OnboardingImportState()
    data class Loading(val current: Int, val total: Int) : OnboardingImportState()
    data class Success(val count: Int) : OnboardingImportState()
    data class Error(val message: String) : OnboardingImportState()
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val firestoreService: FirestoreService,
    private val bookRepository: BookRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _importState = MutableStateFlow<OnboardingImportState>(OnboardingImportState.Idle)
    val importState: StateFlow<OnboardingImportState> = _importState.asStateFlow()

    fun resetImport() {
        _importState.value = OnboardingImportState.Idle
    }

    /**
     * Importa libros desde un CSV exportado de Goodreads.
     * Columnas esperadas de Goodreads:
     * Book Id, Title, Author, Author l-f, Additional Authors, ISBN, ISBN13, My Rating,
     * Average Rating, Publisher, Binding, Number of Pages, Year Published, Original Publication Year,
     * Date Read, Date Added, Bookshelves, Bookshelves with positions, Exclusive Shelf,
     * My Review, Spoiler, Private Notes, Read Count, Owned Copies
     */
    fun importGoodreadsCSV(context: Context, uri: Uri) {
        viewModelScope.launch {
            _importState.value = OnboardingImportState.Loading(0, 100)
            try {
                val uid = auth.currentUser?.uid ?: throw Exception("No hay sesión activa")

                val books = withContext(Dispatchers.IO) {
                    parseGoodreadsCSV(context, uri)
                }

                if (books.isEmpty()) {
                    _importState.value = OnboardingImportState.Error(
                        "No se encontraron libros en el archivo. Asegúrate de exportar el CSV desde Goodreads."
                    )
                    return@launch
                }

                _importState.value = OnboardingImportState.Loading(0, books.size)
                var importedCount = 0
                books.forEachIndexed { index, entry ->
                    try {
                        // Buscar el libro en Google Books para obtener la portada y el ID
                        var matchedBook: com.example.proyecto_inter.domain.model.Book? = null
                        try {
                            val searchResults = bookRepository.searchBooks(
                                "${entry.title} ${entry.author}".take(60)
                            )
                            matchedBook = searchResults.firstOrNull {
                                it.title.contains(entry.title, ignoreCase = true) ||
                                entry.title.contains(it.title, ignoreCase = true)
                            } ?: searchResults.firstOrNull()
                        } catch (e: Exception) {
                            // Si falla la búsqueda, el fallback inserta los datos crudos del CSV
                        }

                        val bookData = mapOf<String, Any?>(
                            "title" to (matchedBook?.title ?: entry.title),
                            "author" to (matchedBook?.author ?: entry.author),
                            "coverUrl" to (matchedBook?.coverUrl ?: ""),
                            "genre" to (matchedBook?.genre ?: ""),
                            "year" to (matchedBook?.year ?: entry.yearPublished),
                            "publisher" to (matchedBook?.publisher ?: entry.publisher),
                            "pageCount" to (matchedBook?.pageCount ?: entry.pageCount),
                            "rating" to (matchedBook?.rating ?: 0.0),
                            "description" to (matchedBook?.description ?: ""),
                            "id" to (matchedBook?.id ?: "")
                        ).filterValues { it != null }

                        val bookId = matchedBook?.id ?: entry.title.lowercase().replace(" ", "_").take(40)

                        // Guardar el libro en Firestore
                        @Suppress("UNCHECKED_CAST")
                        firestoreService.saveBook(uid, bookId, bookData as Map<String, Any>)

                        // Añadir a la lista correspondiente según el estado de lectura
                        val listSuffix = when (entry.shelf) {
                            "read" -> "read"
                            "currently-reading" -> "reading"
                            "did-not-finish", "dnf" -> "dnf"
                            else -> "want"
                        }
                        firestoreService.addBookToList(uid, "${uid}_$listSuffix", bookId)

                        // Si tiene reseña de Goodreads, guardarla
                        if (entry.myRating > 0 || entry.review.isNotBlank()) {
                            // Convertir "Date Read" de Goodreads (formato YYYY/MM/DD) a timestamp
                            val readTimestamp: Long = if (entry.dateRead.isNotBlank()) {
                                try {
                                    val sdf = java.text.SimpleDateFormat("yyyy/MM/dd", java.util.Locale.US)
                                    sdf.parse(entry.dateRead)?.time ?: System.currentTimeMillis()
                                } catch (_: Exception) { System.currentTimeMillis() }
                            } else System.currentTimeMillis()

                            val reviewData = mapOf<String, Any>(
                                "rating"      to entry.myRating.toFloat(),
                                "ratingMode"  to if (entry.myRating > 0) "stars" else "none",
                                "reviewText"  to entry.review,
                                "hasSpoilers" to false,
                                "ownsBook"    to false,
                                "endDate"     to readTimestamp,
                                "publishDate" to readTimestamp,
                                "timestamp"   to readTimestamp
                            )
                            firestoreService.saveReview(uid, bookId, reviewData)
                        }

                        importedCount++
                        _importState.value = OnboardingImportState.Loading(index + 1, books.size)
                        kotlinx.coroutines.delay(250) // Evitar rate limits de la API
                    } catch (e: Exception) {
                        // Ignorar errores individuales de libros
                        _importState.value = OnboardingImportState.Loading(index + 1, books.size)
                    }
                }

                // Sincronizar estadísticas
                val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                firestoreService.syncReadStats(uid, currentYear)

                _importState.value = OnboardingImportState.Success(importedCount)
            } catch (e: Exception) {
                _importState.value = OnboardingImportState.Error(
                    e.localizedMessage ?: "Error desconocido al importar"
                )
            }
        }
    }

    private fun parseGoodreadsCSV(context: Context, uri: Uri): List<GoodreadsEntry> {
        val entries = mutableListOf<GoodreadsEntry>()
        try {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                val lines = reader.readLines()
                if (lines.size < 2) return emptyList()

                // Parsear el header
                val header = parseCSVLine(lines[0])
                val titleIdx     = header.indexOfFirst { it.contains("Title", ignoreCase = true) }
                val authorIdx    = header.indexOfFirst { it.contains("Author") && !it.contains("Additional") }
                val ratingIdx    = header.indexOfFirst { it == "My Rating" || it.contains("My Rating") }
                val shelfIdx     = header.indexOfFirst { it.contains("Exclusive Shelf") }
                val reviewIdx    = header.indexOfFirst { it.contains("My Review") }
                val publisherIdx = header.indexOfFirst { it.contains("Publisher") }
                val pagesIdx     = header.indexOfFirst { it.contains("Number of Pages") }
                val yearIdx      = header.indexOfFirst { it.contains("Year Published") }
                val dateReadIdx  = header.indexOfFirst { it.trim() == "Date Read" || it.contains("Date Read") }

                if (titleIdx < 0) return emptyList()

                for (i in 1 until lines.size) {
                    val cols = parseCSVLine(lines[i])
                    if (cols.size <= titleIdx) continue

                    val title = cols.getOrElse(titleIdx) { "" }.trim()
                    if (title.isBlank()) continue

                    entries.add(
                        GoodreadsEntry(
                            title         = title,
                            author        = cols.getOrElse(authorIdx) { "" }.trim(),
                            myRating      = cols.getOrElse(ratingIdx) { "0" }.toIntOrNull() ?: 0,
                            shelf         = cols.getOrElse(shelfIdx) { "want" }.trim().lowercase(),
                            review        = cols.getOrElse(reviewIdx) { "" }.trim(),
                            publisher     = cols.getOrElse(publisherIdx) { "" }.trim(),
                            pageCount     = cols.getOrElse(pagesIdx) { "0" }.toIntOrNull() ?: 0,
                            yearPublished = cols.getOrElse(yearIdx) { "" }.trim(),
                            dateRead      = cols.getOrElse(dateReadIdx) { "" }.trim()
                        )
                    )
                }
            }
        } catch (e: Exception) {
            // Devolver lo que se haya parseado hasta ahora
        }
        return entries
    }

    /**
     * Parsea una línea CSV respetando campos entrecomillados con comas internas.
     */
    private fun parseCSVLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false

        for (c in line) {
            when {
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current = StringBuilder()
                }
                else -> current.append(c)
            }
        }
        result.add(current.toString())
        return result
    }

    private data class GoodreadsEntry(
        val title: String,
        val author: String,
        val myRating: Int,
        val shelf: String,
        val review: String,
        val publisher: String,
        val pageCount: Int,
        val yearPublished: String,
        val dateRead: String = ""
    )
}

