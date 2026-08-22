package com.example.proyecto_inter.ui.screens.author

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.data.remote.FirestoreService
import com.example.proyecto_inter.domain.model.Author
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.domain.repository.AuthorRepository
import com.example.proyecto_inter.domain.repository.BookRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─── ESTADO DE LA UI ────────────────────────────────────────────────────────
sealed class AuthorUiState {
    object Loading : AuthorUiState()
    data class Success(val author: Author, val books: List<Book>, val isFollowing: Boolean = false) : AuthorUiState()
    data class Error(val message: String) : AuthorUiState()
}

// ─── VIEWMODEL ──────────────────────────────────────────────────────────────
@HiltViewModel
class AuthorViewModel @Inject constructor(
    private val authorRepository: AuthorRepository,
    private val bookRepository: BookRepository,
    private val auth: FirebaseAuth,
    private val firestoreService: FirestoreService
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthorUiState>(AuthorUiState.Loading)
    val uiState: StateFlow<AuthorUiState> = _uiState.asStateFlow()

    fun loadAuthor(authorName: String) {
        if (authorName.isBlank()) {
            _uiState.value = AuthorUiState.Error("Identificador de autor no válido.")
            return
        }

        _uiState.value = AuthorUiState.Loading

        viewModelScope.launch {
            try {
                val baseAuthor = authorRepository.getAuthorByName(authorName)
                if (baseAuthor == null) {
                    _uiState.value = AuthorUiState.Error("No se pudo encontrar o generar el perfil del autor.")
                    return@launch
                }

                val fetchedBooks = bookRepository.searchBooks("inauthor:\"$authorName\"")
                val averageRating = if (fetchedBooks.isNotEmpty()) {
                    val ratedBooks = fetchedBooks.filter { it.rating > 0.0 }
                    if (ratedBooks.isNotEmpty()) ratedBooks.map { it.rating }.average() else 0.0
                } else 0.0

                val bookIds = fetchedBooks.map { it.id }.filter { it.isNotBlank() }
                val (followers, avgRating, reviews) = firestoreService.getAuthorStats(bookIds, authorName)

                val updatedAuthor = baseAuthor.copy(
                    booksCount = fetchedBooks.size,
                    rating = avgRating,
                    readersCount = followers.toString(),
                    reviewsCount = reviews.toString()
                )

                var isFollowing = false
                val currentUserId = auth.currentUser?.uid
                if (currentUserId != null) {
                    isFollowing = firestoreService.isFollowingAuthor(currentUserId, authorName)
                }

                _uiState.value = AuthorUiState.Success(updatedAuthor, fetchedBooks, isFollowing)

            } catch (e: Exception) {
                _uiState.value = AuthorUiState.Error(
                    e.localizedMessage ?: "Fallo al sincronizar los datos del autor con el servidor."
                )
            }
        }
    }

    fun toggleFollow(authorName: String) {
        val currentState = _uiState.value
        if (currentState is AuthorUiState.Success) {
            val currentUserId = auth.currentUser?.uid ?: return
            val newIsFollowing = !currentState.isFollowing
            
            // Optimistic update for UI and Readers count
            val currentReadersCount = currentState.author.readersCount.toIntOrNull() ?: 0
            val newReadersCount = if (newIsFollowing) currentReadersCount + 1 else maxOf(0, currentReadersCount - 1)
            val updatedAuthor = currentState.author.copy(readersCount = newReadersCount.toString())
            
            _uiState.value = currentState.copy(author = updatedAuthor, isFollowing = newIsFollowing)

            viewModelScope.launch {
                try {
                    if (newIsFollowing) {
                        firestoreService.followAuthor(currentUserId, authorName)
                    } else {
                        firestoreService.unfollowAuthor(currentUserId, authorName)
                    }
                } catch (e: Exception) {
                    // Revert on error
                    _uiState.value = currentState
                }
            }
        }
    }
}