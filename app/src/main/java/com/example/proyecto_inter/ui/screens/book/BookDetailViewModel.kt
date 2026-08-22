package com.example.proyecto_inter.ui.screens.book
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.data.local.dao.UserDao
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.domain.model.Review
import com.example.proyecto_inter.domain.model.User
import com.example.proyecto_inter.domain.repository.BookRepository
import com.example.proyecto_inter.domain.repository.ReviewRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class BookDetailUiState {
    object Loading : BookDetailUiState()
    data class Success(val book: Book) : BookDetailUiState()
    data class Error(val message: String) : BookDetailUiState()
}

@HiltViewModel
class BookDetailViewModel @Inject constructor(
    private val repository: BookRepository,
    private val reviewRepository: ReviewRepository,
    private val userDao: UserDao
) : ViewModel() {

    private val _uiState = MutableStateFlow<BookDetailUiState>(BookDetailUiState.Loading)
    val uiState: StateFlow<BookDetailUiState> = _uiState.asStateFlow()

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    private val _currentUser = MutableStateFlow<com.example.proyecto_inter.data.local.entities.UserEntity?>(null)
    val currentUser: StateFlow<com.example.proyecto_inter.data.local.entities.UserEntity?> = _currentUser.asStateFlow()

    init {
        viewModelScope.launch {
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "user_default"
            _currentUser.value = userDao.getUserById(uid)
        }
    }

    fun loadBook(bookId: String) {
        viewModelScope.launch {
            _uiState.value = BookDetailUiState.Loading
            try {
                val book = repository.getBookById(bookId)
                if (book != null) {
                    _uiState.value = BookDetailUiState.Success(book)
                } else {
                    _uiState.value = BookDetailUiState.Error("No se encontró el libro.")
                }
            } catch (e: Exception) {
                _uiState.value = BookDetailUiState.Error(e.message ?: "Error al cargar el libro")
            }
        }
    }

    fun loadReviews(bookId: String) {
        viewModelScope.launch {
            try {
                _reviews.value = reviewRepository.getReviewsForBook(bookId)
            } catch (e: Exception) {
                // Ignore error, fallback to empty list
            }
        }
    }
}


