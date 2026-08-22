package com.example.proyecto_inter.ui.screens.settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.data.local.preferences.UserPreferences
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private val _twitterConnected = MutableStateFlow(false)
    val twitterConnected: StateFlow<Boolean> = _twitterConnected.asStateFlow()

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    init {
        viewModelScope.launch {
            launch { userPreferences.isDarkMode.collectLatest { _isDarkMode.value = it } }
            launch { userPreferences.notificationsEnabled.collectLatest { _notificationsEnabled.value = it } }
            launch { userPreferences.twitterConnected.collectLatest { _twitterConnected.value = it } }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setDarkMode(enabled)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setNotificationsEnabled(enabled)
            if (enabled) {
                com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("general")
            } else {
                com.google.firebase.messaging.FirebaseMessaging.getInstance().unsubscribeFromTopic("general")
            }
        }
    }

    fun setTwitterConnected(connected: Boolean) {
        viewModelScope.launch {
            userPreferences.setTwitterConnected(connected)
            if (connected) {
                _uiMessage.value = "Conexión simulada con X (Twitter) exitosa."
            } else {
                _uiMessage.value = "Se ha desconectado de X (Twitter)."
            }
        }
    }

    fun sendPasswordResetEmail() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null && user.email != null) {
            FirebaseAuth.getInstance().sendPasswordResetEmail(user.email!!)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        _uiMessage.value = "Se ha enviado un correo a ${user.email} para restablecer tu contraseña."
                    } else {
                        _uiMessage.value = "Error al enviar el correo: ${task.exception?.message}"
                    }
                }
        } else {
            _uiMessage.value = "No hay usuario autenticado o falta el correo electrónico."
        }
    }

    fun clearMessage() {
        _uiMessage.value = null
    }
}

