package com.example.proyecto_inter.ui.screens.profile
import androidx.lifecycle.SavedStateHandle
import com.example.proyecto_inter.ui.screens.dashboard.FeedPostUi
import com.example.proyecto_inter.ui.screens.dashboard.FeedPostType
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.domain.model.User
import com.example.proyecto_inter.domain.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.proyecto_inter.domain.model.ReadingChallenge
import com.example.proyecto_inter.data.remote.FirestoreService
import java.util.Calendar

sealed class PublicProfileUiState {
    data object Loading : PublicProfileUiState()
    data class Success(
        val user: User, 
        val isFollowing: Boolean,
        val activities: List<FeedPostUi>,
        val challenge: ReadingChallenge?
    ) : PublicProfileUiState()
    data class Error(val message: String) : PublicProfileUiState()
}

@HiltViewModel
class PublicProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val firestoreService: FirestoreService,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val targetUserId: String = checkNotNull(savedStateHandle["userId"])

    private val _uiState = MutableStateFlow<PublicProfileUiState>(PublicProfileUiState.Loading)
    val uiState: StateFlow<PublicProfileUiState> = _uiState.asStateFlow()

    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    init {
        loadProfile()
    }

    private fun loadProfile() {
        if (currentUserId == null) {
            _uiState.value = PublicProfileUiState.Error("No hay sesión activa")
            return
        }
        
        viewModelScope.launch {
            try {
                try { firestoreService.syncFollowStats(targetUserId) } catch (_: Exception) {}
                val user = userRepository.getUserProfile(targetUserId)
                
                if (user != null) {
                    val isFollowing = userRepository.isFollowing(currentUserId, targetUserId)
                    val finalUser = user

                    // Cargar Reto de Lectura
                    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                    val challengeData = firestoreService.getChallenge(targetUserId, currentYear)
                    val challenge = challengeData?.let {
                        ReadingChallenge(
                            id = it["id"] as? String ?: "",
                            userId = targetUserId,
                            year = currentYear,
                            targetBooks = (it["targetBooks"] as? Number)?.toInt() ?: 0,
                            completedBooks = (it["completedBooks"] as? Number)?.toInt() ?: 0
                        )
                    }

                    // Cargar Actividades
                    val rawActivities = firestoreService.getFeedActivities(listOf(targetUserId))
                    val activities = rawActivities.mapNotNull { activity ->
                        val activityId = activity["activityId"] as? String ?: return@mapNotNull null
                        val actionType = activity["actionType"] as? String ?: return@mapNotNull null
                        val bookId = activity["bookId"] as? String ?: return@mapNotNull null
                        
                        val bookDocs = firestoreService.getUserBooks(targetUserId)
                        val book = bookDocs.find { it["id"] == bookId } ?: return@mapNotNull null
                        
                        val bookTitle = book["title"] as? String ?: "Libro Desconocido"
                        val bookCoverUrl = book["coverUrl"] as? String ?: ""
                        val authorName = book["author"] as? String ?: "Autor Desconocido"
                        
                        val actionText = when (actionType) {
                            "read" -> "ha terminado de leer"
                            "reading" -> "ha empezado a leer"
                            "want" -> "quiere leer"
                            "dnf" -> "ha abandonado"
                            "review" -> "ha terminado de leer y reseñado"
                            "list_add" -> {
                                val listName = activity["listName"] as? String ?: "una lista"
                                "añadió a $listName"
                            }
                            else -> "interactuó con"
                        }
                        
                        val content = if (actionType == "want") {
                            FeedPostType.WantToRead(
                                bookId = bookId,
                                bookTitle = bookTitle,
                                authorName = authorName,
                                bookCoverUrl = bookCoverUrl
                            )
                        } else {
                            val reviewText = activity["reviewText"] as? String
                            val rating = (activity["rating"] as? Number)?.toFloat()
                            val ratingMode = activity["ratingMode"] as? String ?: "STARS"
                            val hasSpoilers = activity["hasSpoilers"] as? Boolean ?: false
                            FeedPostType.Review(
                                bookId = bookId,
                                bookTitle = bookTitle,
                                reviewText = reviewText?.takeIf { it.isNotBlank() } ?: "¡Un libro interesante!",
                                bookCoverUrl = bookCoverUrl,
                                rating = rating,
                                ratingMode = ratingMode,
                                hasSpoilers = hasSpoilers
                            )
                        }
                        
                        var likesCount = 0
                        var likedByMe = false
                        try {
                            val likesData = firestoreService.getPostLikes(activityId, currentUserId)
                            likesCount = likesData.first
                            likedByMe = likesData.second
                        } catch (_: Exception) {}

                        // Extraer timestamp del documento de Firestore
                        val rawTs = activity["timestamp"]
                        val activityTimestamp: Long = when (rawTs) {
                            is com.google.firebase.Timestamp -> rawTs.toDate().time
                            is Number -> rawTs.toLong()
                            else -> 0L
                        }

                        FeedPostUi(
                            postId = activityId,
                            userId = targetUserId,
                            userName = finalUser.name,
                            userAvatarUri = finalUser.profileImageUrl,
                            actionText = actionText,
                            timeAgo = com.example.proyecto_inter.utils.formatTimeAgo(activityTimestamp),
                            likes = likesCount.toString(),
                            likesCount = likesCount,
                            likedByMe = likedByMe,
                            content = content
                        )
                    }

                    _uiState.value = PublicProfileUiState.Success(finalUser, isFollowing, activities, challenge)
                } else {
                    _uiState.value = PublicProfileUiState.Error("Usuario no encontrado")
                }
            } catch (e: Exception) {
                _uiState.value = PublicProfileUiState.Error(e.message ?: "Error al cargar perfil")
            }
        }
    }

    fun toggleFollow() {
        val currentState = _uiState.value
        if (currentState is PublicProfileUiState.Success && currentUserId != null) {
            viewModelScope.launch {
                try {
                    val isCurrentlyFollowing = currentState.isFollowing
                    
                    // Optimistic update
                    val newFollowersCount = if (isCurrentlyFollowing) {
                        maxOf(0, currentState.user.followersCount - 1)
                    } else {
                        currentState.user.followersCount + 1
                    }
                    val updatedUser = currentState.user.copy(followersCount = newFollowersCount)
                    
                    _uiState.value = currentState.copy(user = updatedUser, isFollowing = !isCurrentlyFollowing)
                    
                    if (isCurrentlyFollowing) {
                        userRepository.unfollowUser(currentUserId, targetUserId)
                    } else {
                        userRepository.followUser(currentUserId, targetUserId)
                    }
                    
                } catch (e: Exception) {
                    // Revert on error
                    _uiState.value = currentState
                }
            }
        }
    }
}


