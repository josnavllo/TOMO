package com.example.proyecto_inter.ui.screens.lists
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.data.remote.FirestoreService
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.domain.model.UserList
import com.example.proyecto_inter.domain.repository.UserListRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ListDetailUiState {
    object Loading : ListDetailUiState()
    data class Success(
        val list: UserList,
        val books: List<Book>,
        val ownedBookIds: Set<String> = emptySet(),   // IDs de libros que el usuario posee
        val showOnlyOwned: Boolean = false,
        val userRatings: Map<String, Pair<Float, String>> = emptyMap()
    ) : ListDetailUiState()
    data class Error(val message: String) : ListDetailUiState()
}

@HiltViewModel
class ListDetailViewModel @Inject constructor(
    private val userListRepository: UserListRepository,
    private val firestoreService: FirestoreService,
    private val auth: FirebaseAuth,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val listId: String = savedStateHandle.get<String>("listId") ?: ""

    private val _uiState = MutableStateFlow<ListDetailUiState>(ListDetailUiState.Loading)
    val uiState: StateFlow<ListDetailUiState> = _uiState.asStateFlow()

    init { loadList() }

    fun loadList() {
        viewModelScope.launch {
            _uiState.value = ListDetailUiState.Loading
            try {
                val userId = auth.currentUser?.uid ?: "user_default"
                val books = userListRepository.getBooksInList(listId)
                val allLists = userListRepository.getListsForUser(userId)
                val list = allLists.find { it.id == listId }
                    ?: com.example.proyecto_inter.domain.model.UserList(id = listId, name = "Lista")

                // Cargar reseñas para saber qué libros posee el usuario
                val reviews = try { firestoreService.getUserReviews(userId) } catch (e: Exception) { emptyList() }
                val ownedBookIds = reviews
                    .filter { (it["ownsBook"] as? Boolean) == true }
                    .mapNotNull { it["bookId"] as? String }
                    .toSet()

                val current = _uiState.value
                val showOnlyOwned = if (current is ListDetailUiState.Success) current.showOnlyOwned else false

                val userRatings = reviews.associate { doc ->
                    val bookId = doc["bookId"] as? String ?: ""
                    val rating = (doc["rating"] as? Number)?.toFloat() ?: 0f
                    val ratingMode = doc["ratingMode"] as? String ?: "none"
                    bookId to Pair(rating, ratingMode)
                }.filterKeys { it.isNotEmpty() }

                _uiState.value = ListDetailUiState.Success(list, books, ownedBookIds, showOnlyOwned, userRatings)
            } catch (e: Exception) {
                _uiState.value = ListDetailUiState.Error("Error al cargar la lista: ${e.message}")
            }
        }
    }

    fun toggleOwnedFilter() {
        val current = _uiState.value as? ListDetailUiState.Success ?: return
        _uiState.value = current.copy(showOnlyOwned = !current.showOnlyOwned)
    }

    fun removeBook(bookId: String) {
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: "user_default"
            userListRepository.removeBookFromList(userId, listId, bookId)
            loadList()
        }
    }
}

