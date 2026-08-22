package com.example.proyecto_inter.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.domain.model.UserList
import com.example.proyecto_inter.domain.repository.UserListRepository
import com.example.proyecto_inter.domain.repository.UserRepository
import com.example.proyecto_inter.data.local.dao.UserListDao
import com.example.proyecto_inter.data.local.dao.ListBookDao
import com.example.proyecto_inter.data.remote.FirestoreService
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LibraryUiState(
    val defaultLists: List<UserList> = emptyList(),
    val customLists: List<UserList>  = emptyList(),
    val booksInSelectedList: List<Book> = emptyList(),
    val selectedListId: String       = "",
    val isLoading: Boolean           = true,
    val ownedBookIds: Set<String>    = emptySet(),
    val showOnlyOwned: Boolean       = false,
    val userRatings: Map<String, Pair<Float, String>> = emptyMap()
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val userListRepository: UserListRepository,
    private val userRepository: UserRepository,
    private val userListDao: UserListDao,
    private val listBookDao: ListBookDao,
    private val firestoreService: FirestoreService,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    val currentUserId: String get() = auth.currentUser?.uid ?: "user_default"

    init { loadLibrary() }

    fun loadLibrary() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            // Sincronizar desde Firestore si no hay listas O si las listas están vacías
            // (puede ocurrir si seedDefaultListsIfNeeded sobreescribió los bookIds en una sesión anterior)
            val listCount = userListDao.countDefaultLists(currentUserId)
            val hasBooks = try { userListDao.getListsByUserId(currentUserId).isNotEmpty() &&
                listBookDao.getAllListBooksForUser(currentUserId).isNotEmpty() } catch (_: Exception) { false }
            if (listCount == 0 || !hasBooks) {
                try { userRepository.syncUserData(currentUserId) } catch (_: Exception) {}
            }

            userListRepository.seedDefaultListsIfNeeded(currentUserId)
            val allLists = userListRepository.getListsForUser(currentUserId)
            val defaults = allLists.filter { it.isDefault }
            val customs  = allLists.filter { !it.isDefault }
            val firstId  = _uiState.value.selectedListId
                .ifBlank { defaults.firstOrNull()?.id ?: "" }
            val books    = if (firstId.isNotBlank())
                userListRepository.getBooksInList(firstId) else emptyList()
                
            val reviews = try { firestoreService.getUserReviews(currentUserId) } catch (e: Exception) { emptyList() }
            val ownedBookIds = reviews
                .filter { (it["ownsBook"] as? Boolean) == true }
                .mapNotNull { it["bookId"] as? String }
                .toSet()
                
            val userRatings = reviews.associate { doc ->
                val bookId = doc["bookId"] as? String ?: ""
                val rating = (doc["rating"] as? Number)?.toFloat() ?: 0f
                val ratingMode = doc["ratingMode"] as? String ?: "none"
                bookId to Pair(rating, ratingMode)
            }.filterKeys { it.isNotEmpty() }

            _uiState.value = LibraryUiState(
                defaultLists         = defaults,
                customLists          = customs,
                booksInSelectedList  = books,
                selectedListId       = firstId,
                isLoading            = false,
                ownedBookIds         = ownedBookIds,
                showOnlyOwned        = _uiState.value.showOnlyOwned,
                userRatings          = userRatings
            )
        }
    }

    fun selectList(listId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, selectedListId = listId)
            val books = userListRepository.getBooksInList(listId)
            _uiState.value = _uiState.value.copy(booksInSelectedList = books, isLoading = false)
        }
    }

    fun toggleOwnedFilter() {
        _uiState.value = _uiState.value.copy(showOnlyOwned = !_uiState.value.showOnlyOwned)
    }
}