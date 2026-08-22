package com.example.proyecto_inter.ui.screens.book
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.data.local.dao.BookDao
import com.example.proyecto_inter.data.local.dao.ListBookDao
import com.example.proyecto_inter.data.local.dao.UserListDao
import com.example.proyecto_inter.data.repository.ReviewRepositoryImpl
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.domain.model.Review
import com.example.proyecto_inter.domain.model.UserList
import com.example.proyecto_inter.domain.repository.ReviewRepository
import com.example.proyecto_inter.domain.repository.UserListRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject

data class ReviewScreenState(
    val book: Book? = null,
    val existingReview: Review? = null,     // null = nueva reseña; not null = edición
    val startDate: Long? = null,            // auto desde lista "Leyendo"
    val endDate: Long = System.currentTimeMillis(),
    val customLists: List<UserList> = emptyList(),
    val isLoading: Boolean = true,
    val savedOk: Boolean = false,
    val errorMsg: String? = null
)

@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val reviewRepository: ReviewRepository,
    private val userListRepository: UserListRepository,
    private val bookDao: BookDao,
    private val listBookDao: ListBookDao,
    private val auth: FirebaseAuth,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val bookId: String = savedStateHandle["bookId"] ?: ""
    private val targetListId: String = savedStateHandle["targetListId"] ?: ""

    private val userId: String get() = auth.currentUser?.uid ?: "user_default"
    private val readingListId: String get() = "${userId}_reading"

    private val _state = MutableStateFlow(ReviewScreenState())
    val state: StateFlow<ReviewScreenState> = _state.asStateFlow()

    init { loadData() }

    private fun loadData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            // 1. Cargar el libro
            val book = bookDao.getBookById(bookId)?.let {
                Book(id = it.id, title = it.title, author = it.author,
                    year = it.year.toString(), description = it.description,
                    genre = it.genre, coverUrl = it.coverUrl, rating = it.rating)
            }

            // 2. Reseña existente (modo edición)
            val existing = reviewRepository.getReviewByUserAndBook(userId, bookId)

            // 3. Fecha de inicio desde "Leyendo" (si el libro estuvo ahí)
            val startDate = existing?.startDate
                ?: (reviewRepository as? ReviewRepositoryImpl)?.getReadingStartDate(readingListId, bookId)

            // 4. Listas custom del usuario
            val allLists = userListRepository.getListsForUser(userId)
            val customLists = allLists.filter { !it.isDefault }

            _state.value = ReviewScreenState(
                book           = book,
                existingReview = existing,
                startDate      = startDate,
                endDate        = existing?.endDate ?: System.currentTimeMillis(),
                customLists    = customLists,
                isLoading      = false
            )
        }
    }

    /** Guarda la reseña y mueve el libro al targetListId + listas custom seleccionadas */
    fun saveReview(
        rating: Float,
        ratingMode: String,
        reviewText: String,
        hasSpoilers: Boolean,
        ownsBook: Boolean,
        startDate: Long?,
        endDate: Long,
        selectedCustomListIds: Set<String>
    ) {
        viewModelScope.launch {
            try {
                val existing = _state.value.existingReview
                val review = Review(
                    id          = existing?.id ?: UUID.randomUUID().toString(),
                    bookId      = bookId,
                    userId      = userId,
                    rating      = rating,
                    ratingMode  = ratingMode,
                    ownsBook    = ownsBook,
                    reviewText  = reviewText,
                    hasSpoilers = hasSpoilers,
                    startDate   = startDate,
                    endDate     = endDate,
                    publishDate = existing?.publishDate ?: System.currentTimeMillis(),
                    likesCount  = existing?.likesCount ?: 0
                )
                reviewRepository.publishReview(review)

                // Mover el libro a targetListId (si se especificó, es decir, no es edición)
                if (targetListId.isNotBlank()) {
                    moveBookToTargetList(bookId, targetListId)
                }

                // Añadir a listas custom seleccionadas
                for (listId in selectedCustomListIds) {
                    userListRepository.addBookToList(userId, listId, bookId)
                }

                _state.value = _state.value.copy(savedOk = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(errorMsg = "Error al guardar: ${e.message}")
            }
        }
    }

    /**
     * Mueve el libro al targetListId eliminándolo de cualquier otra lista default
     * (las 4 listas default son mutuamente excluyentes).
     */
    private suspend fun moveBookToTargetList(bookId: String, targetListId: String) {
        val allLists = userListRepository.getListsForUser(userId)
        val defaultListIds = allLists.filter { it.isDefault }.map { it.id }
        // Eliminar de todas las listas default actuales
        for (listId in defaultListIds) {
            if (listId != targetListId) {
                userListRepository.removeBookFromList(userId, listId, bookId)
            }
        }
        // Añadir a la lista destino
        userListRepository.addBookToList(userId, targetListId, bookId)
    }

    fun clearError() { _state.value = _state.value.copy(errorMsg = null) }
}

