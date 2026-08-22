package com.example.proyecto_inter.ui.screens.auth
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val user: FirebaseUser, val isNewUser: Boolean = false) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentUser: FirebaseUser? get() = auth.currentUser

    // ── Email / Contraseña ────────────────────────────────────────────────────

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                val user = result.user ?: throw Exception("Usuario no encontrado")
                _uiState.value = AuthUiState.Success(user, isNewUser = false)
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(mapFirebaseError(e.message))
            }
        }
    }

    fun signUp(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val user = result.user ?: throw Exception("Error al crear usuario")
                // Crear el perfil inicial en Firestore
                createUserProfileInFirestore(user.uid, displayName.ifBlank { email.substringBefore("@") }, "")
                _uiState.value = AuthUiState.Success(user, isNewUser = true)
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(mapFirebaseError(e.message))
            }
        }
    }

    // ── Google Sign-In ────────────────────────────────────────────────────────

    fun getGoogleSignInClient(context: Context, webClientId: String): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()
        return GoogleSignIn.getClient(context, gso)
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val result = auth.signInWithCredential(credential).await()
                val user = result.user ?: throw Exception("Error con Google Sign-In")
                // Si es usuario nuevo, crear perfil en Firestore
                if (result.additionalUserInfo?.isNewUser == true) {
                    createUserProfileInFirestore(user.uid, user.displayName ?: user.email?.substringBefore("@") ?: "Usuario", user.photoUrl?.toString() ?: "")
                }
                _uiState.value = AuthUiState.Success(user, isNewUser = result.additionalUserInfo?.isNewUser == true)
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(mapFirebaseError(e.message))
            }
        }
    }

    fun signOut() {
        auth.signOut()
        _uiState.value = AuthUiState.Idle
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private suspend fun createUserProfileInFirestore(uid: String, name: String, avatarUri: String) {
        val cleanName = name.lowercase().replace(" ", "_").replace("@", "")
        var username = "@$cleanName"
        
        // Ensure username is unique
        var isUnique = false
        var counter = 0
        while (!isUnique) {
            val docs = firestore.collectionGroup("profile")
                .whereEqualTo("username", username)
                .limit(1)
                .get().await()
                
            if (docs.isEmpty) {
                isUnique = true
            } else {
                counter++
                username = "@$cleanName$counter"
            }
        }

        val profile = mapOf(
            "name" to name,
            "username" to username,
            "bio" to "",
            "location" to "",
            "avatarUri" to avatarUri,
            "readBooksCount" to 0,
            "followersCount" to 0,
            "followingCount" to 0
        )
        firestore.collection("users").document(uid)
            .collection("profile").document("data")
            .set(profile)
            .await()

        // Crear listas por defecto
        val defaultLists = listOf(
            mapOf("id" to "${uid}_read", "name" to "Leído", "userId" to uid, "bookIds" to emptyList<String>()),
            mapOf("id" to "${uid}_reading", "name" to "Leyendo", "userId" to uid, "bookIds" to emptyList<String>()),
            mapOf("id" to "${uid}_want", "name" to "Pendientes", "userId" to uid, "bookIds" to emptyList<String>()),
            mapOf("id" to "${uid}_dnf", "name" to "Abandonados", "userId" to uid, "bookIds" to emptyList<String>())
        )
        for (list in defaultLists) {
            firestore.collection("users").document(uid)
                .collection("lists").document(list["id"] as String)
                .set(list)
                .await()
        }
    }

    private fun mapFirebaseError(msg: String?): String {
        return when {
            msg == null -> "Error desconocido"
            msg.contains("INVALID_LOGIN_CREDENTIALS") || msg.contains("invalid-credential") ->
                "Email o contraseña incorrectos"
            msg.contains("EMAIL_NOT_FOUND") || msg.contains("user-not-found") ->
                "No existe cuenta con ese email"
            msg.contains("WRONG_PASSWORD") || msg.contains("wrong-password") ->
                "Contraseña incorrecta"
            msg.contains("EMAIL_EXISTS") || msg.contains("email-already-in-use") ->
                "Ya existe una cuenta con ese email"
            msg.contains("WEAK_PASSWORD") || msg.contains("weak-password") ->
                "La contraseña debe tener al menos 6 caracteres"
            msg.contains("INVALID_EMAIL") || msg.contains("invalid-email") ->
                "El formato del email no es válido"
            msg.contains("network") || msg.contains("NETWORK") ->
                "Sin conexión a internet"
            else -> "Error: $msg"
        }
    }
}

