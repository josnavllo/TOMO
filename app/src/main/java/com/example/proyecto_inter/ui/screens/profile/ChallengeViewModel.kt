package com.example.proyecto_inter.ui.screens.profile
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.data.local.dao.ReadingChallengeDao
import com.example.proyecto_inter.data.local.entities.ReadingChallengeEntity
import com.example.proyecto_inter.domain.model.ReadingChallenge
import com.example.proyecto_inter.data.local.mapper.toDomain
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject

sealed class ChallengeUiState {
    object Loading : ChallengeUiState()
    data class Success(
        val challenge: ReadingChallenge?,
        val readBooks: List<com.example.proyecto_inter.domain.model.Book> = emptyList()
    ) : ChallengeUiState()
    data class Error(val message: String) : ChallengeUiState()
}

@HiltViewModel
class ChallengeViewModel @Inject constructor(
    private val challengeDao: ReadingChallengeDao,
    private val reviewRepository: com.example.proyecto_inter.domain.repository.ReviewRepository,
    private val auth: FirebaseAuth,
    private val firestoreService: com.example.proyecto_inter.data.remote.FirestoreService
) : ViewModel() {

    val userId: String get() = auth.currentUser?.uid ?: "user_default"
    private val currentYear = Calendar.getInstance().get(Calendar.YEAR)


    private val _uiState = MutableStateFlow<ChallengeUiState>(ChallengeUiState.Loading)
    val uiState: StateFlow<ChallengeUiState> = _uiState.asStateFlow()

    // Mensaje de snackbar
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init { loadChallenge() }

    fun loadChallenge() {
        viewModelScope.launch {
            try {
                challengeDao.getChallengeByUserIdAndYearFlow(userId, currentYear).collect { challengeEntity ->
                    val readBooks = reviewRepository.getReadBooksInYear(userId, currentYear)
                    
                    if (challengeEntity != null) {
                        val domainChallenge = challengeEntity.toDomain().copy(completedBooks = readBooks.size)
                        _uiState.value = ChallengeUiState.Success(domainChallenge, readBooks)
                    } else {
                        _uiState.value = ChallengeUiState.Success(null, readBooks)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = ChallengeUiState.Error("Error al cargar retos: ${e.message}")
            }
        }
    }

    fun saveChallenge(targetBooks: Int) {
        viewModelScope.launch {
            val existing = challengeDao.getChallengeByUserIdAndYear(userId, currentYear)
            val challengeToSave = if (existing != null) {
                val updated = existing.copy(targetBooks = targetBooks)
                challengeDao.insertChallenge(updated)
                _message.value = "¡Meta actualizada a $targetBooks libros!"
                updated
            } else {
                val newChallenge = ReadingChallengeEntity(
                    id             = UUID.randomUUID().toString(),
                    userId         = userId,
                    year           = currentYear,
                    targetBooks    = targetBooks,
                    completedBooks = 0
                )
                challengeDao.insertChallenge(newChallenge)
                _message.value = "¡Reto creado! Vas a leer $targetBooks libros en $currentYear"
                newChallenge
            }
            
            // Sync to Firestore
            try {
                firestoreService.saveChallenge(userId, currentYear, mapOf(
                    "id" to challengeToSave.id,
                    "userId" to challengeToSave.userId,
                    "year" to challengeToSave.year,
                    "targetBooks" to challengeToSave.targetBooks,
                    "completedBooks" to challengeToSave.completedBooks
                ))
            } catch (e: Exception) {
                e.printStackTrace()
                _message.value = "Error al sincronizar con la nube: ${e.message}"
            }

            loadChallenge()
        }
    }

    fun deleteChallenge() {
        viewModelScope.launch {
            val existing = challengeDao.getChallengeByUserIdAndYear(userId, currentYear)
            if (existing != null) {
                challengeDao.deleteChallenge(existing.id)
                _message.value = "Reto eliminado"
                
                try {
                    firestoreService.deleteChallenge(userId, currentYear)
                } catch (e: Exception) {
                    // Ignore network errors
                }
                
                loadChallenge()
            }
        }
    }

    fun clearMessage() { _message.value = null }
}

