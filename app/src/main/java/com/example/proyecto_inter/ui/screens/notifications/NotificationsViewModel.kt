package com.example.proyecto_inter.ui.screens.notifications
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.data.remote.FirestoreService
import com.example.proyecto_inter.domain.model.Notification
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class NotificationsUiState {
    object Loading : NotificationsUiState()
    data class Success(val notifications: List<Notification>) : NotificationsUiState()
    data class Error(val message: String) : NotificationsUiState()
}

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val firestoreService: FirestoreService
) : ViewModel() {

    private val _uiState = MutableStateFlow<NotificationsUiState>(NotificationsUiState.Loading)
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    init {
        loadNotifications()
    }

    private fun loadNotifications() {
        if (currentUserId == null) {
            _uiState.value = NotificationsUiState.Error("No hay sesión activa")
            return
        }

        viewModelScope.launch {
            try {
                // Marcar como leídas al entrar
                firestoreService.markNotificationsAsRead(currentUserId)

                // Cargar notificaciones
                val rawNotifs = firestoreService.getNotifications(currentUserId)
                val notifications = rawNotifs.map { map ->
                    Notification(
                        id = map["id"] as? String ?: "",
                        type = map["type"] as? String ?: "",
                        fromUserId = map["fromUserId"] as? String ?: "",
                        fromUserName = map["fromUserName"] as? String ?: "",
                        fromUserAvatarUrl = map["fromUserAvatarUrl"] as? String ?: "",
                        postId = map["postId"] as? String ?: "",
                        timestamp = (map["timestamp"] as? Long) ?: 0L,
                        isRead = true // Ya las hemos marcado como leídas
                    )
                }

                _uiState.value = NotificationsUiState.Success(notifications)
            } catch (e: Exception) {
                _uiState.value = NotificationsUiState.Error(e.message ?: "Error al cargar notificaciones")
            }
        }
    }
}

