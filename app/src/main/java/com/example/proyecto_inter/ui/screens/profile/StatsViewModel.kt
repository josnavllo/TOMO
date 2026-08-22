package com.example.proyecto_inter.ui.screens.profile
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.data.remote.FirestoreService
import com.example.proyecto_inter.domain.repository.UserListRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import javax.inject.Inject

data class StatsData(
    val totalBooksRead: Int = 0,
    val totalPagesRead: Int = 0,
    val reviewsCount: Int = 0,
    val avgRating: Float = 0f,
    val favoriteGenre: String = "–",
    val topAuthor: String = "–",
    val booksThisYear: Int = 0,
    val booksPerMonth: List<Int> = List(12) { 0 }
)

sealed class StatsUiState {
    object Loading : StatsUiState()
    data class Success(val data: StatsData) : StatsUiState()
    data class Error(val message: String) : StatsUiState()
}

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val firestoreService: FirestoreService,
    private val userListRepository: UserListRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow<StatsUiState>(StatsUiState.Loading)
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init {
        loadStats()
    }

    fun loadStats() {
        viewModelScope.launch {
            _uiState.value = StatsUiState.Loading
            try {
                val uid = auth.currentUser?.uid ?: run {
                    _uiState.value = StatsUiState.Error("No hay sesión activa")
                    return@launch
                }
                
                cleanEmptyReviews(uid)

                val currentYear = Calendar.getInstance().get(Calendar.YEAR)

                // 1. Libros de la lista "read"
                val readBooks = try {
                    userListRepository.getBooksInList("${uid}_read")
                } catch (e: Exception) { emptyList() }

                val totalBooksRead = readBooks.size
                val totalPagesRead = readBooks.sumOf { if (it.pageCount > 0) it.pageCount else 280 }

                // 2. Género favorito
                val favoriteGenre = readBooks
                    .mapNotNull { it.genre.takeIf { g -> g.isNotBlank() } }
                    .groupingBy { it }
                    .eachCount()
                    .maxByOrNull { it.value }?.key ?: "–"

                // 3. Autor más leído
                val topAuthor = readBooks
                    .mapNotNull { it.author.takeIf { a -> a.isNotBlank() } }
                    .groupingBy { it }
                    .eachCount()
                    .maxByOrNull { it.value }?.key ?: "–"

                // 4. Reseñas del usuario
                val reviews = try {
                    firestoreService.getUserReviews(uid)
                } catch (e: Exception) { emptyList() }

                val reviewsCount = reviews.count { review ->
                    val text = review["reviewText"] as? String ?: ""
                    val rating = (review["rating"] as? Number)?.toFloat() ?: 0f
                    text.isNotBlank() || rating > 0f
                }
                val ratings = reviews.mapNotNull { (it["rating"] as? Number)?.toFloat() }.filter { it > 0 }
                val avgRating = if (ratings.isNotEmpty()) ratings.average().toFloat() else 0f

                // 5. Libros por mes del año actual (basado en endDate de reseñas)
                val booksPerMonth = MutableList(12) { 0 }
                reviews.forEach { review ->
                    val endDate = (review["endDate"] as? Number)?.toLong() ?: return@forEach
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = endDate
                    if (cal.get(Calendar.YEAR) == currentYear) {
                        val month = cal.get(Calendar.MONTH) // 0=Jan, 11=Dec
                        booksPerMonth[month]++
                    }
                }

                val booksThisYear = booksPerMonth.sum()

                _uiState.value = StatsUiState.Success(
                    StatsData(
                        totalBooksRead = totalBooksRead,
                        totalPagesRead = totalPagesRead,
                        reviewsCount = reviewsCount,
                        avgRating = avgRating,
                        favoriteGenre = favoriteGenre,
                        topAuthor = topAuthor,
                        booksThisYear = booksThisYear,
                        booksPerMonth = booksPerMonth.toList()
                    )
                )
            } catch (e: Exception) {
                _uiState.value = StatsUiState.Error("Error al cargar estadísticas: ${e.localizedMessage}")
            }
        }
    }

    private fun cleanEmptyReviews(uid: String) {
        viewModelScope.launch {
            try {
                val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                val reviewsRef = db.collection("users").document(uid).collection("reviews")
                val docs = reviewsRef.get().await()
                
                for (doc in docs.documents) {
                    val text = doc.getString("reviewText") ?: ""
                    val rating = doc.getDouble("rating")?.toFloat() ?: 0f
                    if (text.isBlank() && rating <= 0f) {
                        doc.reference.delete().await()
                    }
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
}

