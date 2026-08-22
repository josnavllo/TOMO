package com.example.proyecto_inter.ui.screens.lists
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.domain.model.UserList
import com.example.proyecto_inter.domain.repository.UserListRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class UserListsUiState {
    object Loading : UserListsUiState()
    data class Success(val lists: List<UserList>) : UserListsUiState()
    data class Error(val message: String) : UserListsUiState()
}

@HiltViewModel
class UserListsViewModel @Inject constructor(
    private val userListRepository: UserListRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    val currentUserId: String get() = auth.currentUser?.uid ?: "user_default"

    private val _uiState = MutableStateFlow<UserListsUiState>(UserListsUiState.Loading)
    val uiState: StateFlow<UserListsUiState> = _uiState.asStateFlow()

    init { seedAndLoad() }

    /** Siembra las 4 listas por defecto la primera vez y luego carga */
    private fun seedAndLoad() {
        viewModelScope.launch {
            userListRepository.seedDefaultListsIfNeeded(currentUserId)
            loadLists()
        }
    }

    fun loadLists() {
        viewModelScope.launch {
            _uiState.value = UserListsUiState.Loading
            try {
                val lists = userListRepository.getListsForUser(currentUserId)
                _uiState.value = UserListsUiState.Success(lists)
            } catch (e: Exception) {
                _uiState.value = UserListsUiState.Error("No se pudieron cargar las listas: ${e.message}")
            }
        }
    }

    fun createList(name: String, description: String = "") {
        if (name.isBlank()) return
        viewModelScope.launch {
            try {
                userListRepository.createList(currentUserId, name, description)
                loadLists()
            } catch (e: Exception) {
                _uiState.value = UserListsUiState.Error("Error al crear lista: ${e.message}")
            }
        }
    }

    fun deleteList(listId: String) {
        viewModelScope.launch {
            try {
                userListRepository.deleteList(listId)
                loadLists()
            } catch (e: Exception) {
                _uiState.value = UserListsUiState.Error("Error al eliminar lista: ${e.message}")
            }
        }
    }
}


