package com.example.proyecto_inter.ui.screens.profile
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.data.local.dao.ReadingChallengeDao
import com.example.proyecto_inter.data.local.dao.UserDao
import com.example.proyecto_inter.data.local.entities.UserEntity
import com.example.proyecto_inter.data.remote.FirestoreService
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.domain.repository.UserListRepository
import com.example.proyecto_inter.domain.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class ProfileActivityItem(
    val book: Book,
    val listType: String,
    val reviewText: String? = null,
    val rating: Float? = null,
    val ratingMode: String? = null,
    val hasSpoilers: Boolean = false,
    val timestamp: Long = 0L
)

data class ProfileUiData(
    val name: String            = "Usuario",
    val username: String        = "@usuario",
    val bio: String             = "",
    val location: String        = "",
    val avatarUri: String       = "",
    val readBooksCount: Int     = 0,
    val followersCount: Int     = 0,
    val followingCount: Int     = 0,
    val challengeId: String     = "",
    val challengeYear: Int      = Calendar.getInstance().get(Calendar.YEAR),
    val challengeTarget: Int    = 0,
    val challengeCompleted: Int = 0,
    val hasChallenge: Boolean   = false,
    val recentlyRead: List<Book> = emptyList(),
    val recentActivity: List<ProfileActivityItem> = emptyList()
)

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    data class Success(val data: ProfileUiData) : ProfileUiState()
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userDao: UserDao,
    private val challengeDao: ReadingChallengeDao,
    private val userListRepository: UserListRepository,
    private val userRepository: UserRepository,
    private val firestoreService: FirestoreService,
    private val reviewRepository: com.example.proyecto_inter.domain.repository.ReviewRepository,
    private val listBookDao: com.example.proyecto_inter.data.local.dao.ListBookDao,
    private val auth: FirebaseAuth
) : ViewModel() {

    // El UID real del usuario autenticado (o "user_default" como fallback offline)
    val userId: String get() = auth.currentUser?.uid ?: "user_default"
    val readListId: String get() = "${userId}_read"

    private val currentYear = Calendar.getInstance().get(Calendar.YEAR)

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _editDialogOpen = MutableStateFlow(false)
    val editDialogOpen: StateFlow<Boolean> = _editDialogOpen.asStateFlow()

    private val _followsList = MutableStateFlow<List<Map<String, Any>>>(emptyList())
    val followsList: StateFlow<List<Map<String, Any>>> = _followsList.asStateFlow()

    private val _followsDialogMode = MutableStateFlow<String?>(null) // "followers" or "following" or null
    val followsDialogMode: StateFlow<String?> = _followsDialogMode.asStateFlow()

    private val _isLoadingFollows = MutableStateFlow(false)
    val isLoadingFollows: StateFlow<Boolean> = _isLoadingFollows.asStateFlow()

    fun openFollowsDialog(mode: String) {
        _followsDialogMode.value = mode
        _followsList.value = emptyList()
        loadFollows(mode)
    }

    fun closeFollowsDialog() {
        _followsDialogMode.value = null
        _followsList.value = emptyList()
    }

    private fun loadFollows(mode: String) {
        _isLoadingFollows.value = true
        viewModelScope.launch {
            try {
                val uids = if (mode == "followers") {
                    firestoreService.getFollowers(userId)
                } else {
                    firestoreService.getFollowing(userId)
                }

                if (uids.isEmpty()) {
                    _followsList.value = emptyList()
                    _isLoadingFollows.value = false
                    return@launch
                }

                val profiles = firestoreService.getUsersBasicInfo(uids)

                // Si no encontramos perfiles pero sí tenemos UIDs, crear entradas básicas
                if (profiles.isEmpty() && uids.isNotEmpty()) {
                    val fallback = uids.map { uid ->
                        mapOf<String, Any>(
                            "id" to uid,
                            "name" to "Usuario",
                            "username" to "@usuario"
                        )
                    }
                    _followsList.value = fallback
                } else {
                    _followsList.value = profiles
                }
            } catch (e: Exception) {
                _followsList.value = emptyList()
            }
            _isLoadingFollows.value = false
        }
    }

    init {
        // Llamada inmediata para que la UI cargue desde Room/datos locales sin esperar a Firestore
        loadProfile()

        // Listener en tiempo real: cuando Firestore cambia, actualiza Room y refresca la UI
        viewModelScope.launch {
            firestoreService.listenUserProfile(userId).collect { firestoreData ->
                if (firestoreData != null) {
                    val entity = UserEntity(
                        id             = userId,
                        name           = firestoreData["name"] as? String ?: "Usuario",
                        username       = firestoreData["username"] as? String ?: "@usuario",
                        bio            = firestoreData["bio"] as? String ?: "",
                        location       = firestoreData["location"] as? String ?: "",
                        avatarUri      = firestoreData["avatarUri"] as? String ?: "",
                        readBooksCount = (firestoreData["readBooksCount"] as? Number)?.toInt() ?: 0,
                        followersCount = (firestoreData["followersCount"] as? Number)?.toInt() ?: 0,
                        followingCount = (firestoreData["followingCount"] as? Number)?.toInt() ?: 0
                    )
                    if (userDao.existsUser(userId) == 0) {
                        userDao.insertUser(entity)
                    } else {
                        userDao.updateUser(entity)
                    }
                    // Refresca UI con datos actualizados de Room (sin llamar a syncFollowStats para evitar bucle)
                    refreshProfileFromRoom()
                }
            }
        }
        viewModelScope.launch {
            // Recargar perfil automáticamente si cambia el reto en base de datos
            challengeDao.getChallengeByUserIdAndYearFlow(userId, currentYear).collect {
                refreshProfileFromRoom()
            }
        }
    }

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    fun loadProfile(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            if (forceRefresh) {
                _isRefreshing.value = true
            }

            // Al cargar explícitamente, sincronizar contadores de seguidores desde la nube
            try { firestoreService.syncFollowStats(userId) } catch (_: Exception) {}
            
            // Si se fuerza refresco o no hay datos locales, hacer sync completo desde Firestore
            if (forceRefresh || userDao.existsUser(userId) == 0) {
                try { userRepository.syncUserData(userId) } catch (_: Exception) {}
            }

            // Si sigue sin haber datos tras el sync (sin red), crear perfil mínimo
            if (userDao.existsUser(userId) == 0) {
                val firestoreData = try { firestoreService.getUserProfile(userId) } catch (_: Exception) { null }
                if (firestoreData != null) {
                    val name = firestoreData["name"] as? String ?: auth.currentUser?.displayName
                        ?: auth.currentUser?.email?.substringBefore("@") ?: "Usuario"
                    userDao.insertUser(
                        UserEntity(
                            id = userId,
                            name = name,
                            username = firestoreData["username"] as? String ?: "@${name.lowercase().replace(" ", "_")}",
                            bio = firestoreData["bio"] as? String ?: "",
                            location = firestoreData["location"] as? String ?: "",
                            avatarUri = firestoreData["avatarUri"] as? String ?: "",
                            readBooksCount = (firestoreData["readBooksCount"] as? Number)?.toInt() ?: 0,
                            followersCount = (firestoreData["followersCount"] as? Number)?.toInt() ?: 0,
                            followingCount = (firestoreData["followingCount"] as? Number)?.toInt() ?: 0
                        )
                    )
                } else {
                    // Sin red y sin caché: crear perfil vacío
                    val name = auth.currentUser?.displayName
                        ?: auth.currentUser?.email?.substringBefore("@")
                        ?: "Usuario"
                    userDao.insertUser(
                        UserEntity(
                            id = userId, name = name, username = "@${name.lowercase().replace(" ", "_")}",
                            bio = "", location = "", readBooksCount = 0,
                            followersCount = 0, followingCount = 0, avatarUri = ""
                        )
                    )
                }
            }
            refreshProfileFromRoom()
            if (forceRefresh) {
                _isRefreshing.value = false
            }
        }
    }

    private suspend fun refreshProfileFromRoom() {
        val user = userDao.getUserById(userId) ?: return
        val challenge = challengeDao.getChallengeByUserIdAndYear(userId, currentYear)
        val challengeCompleted = reviewRepository.getReadBooksCountInYear(userId, currentYear)

        val userReviews = try { reviewRepository.getReviewsByUser(userId) } catch (e: Exception) { emptyList() }
        val listBooks = try { listBookDao.getAllListBooksForUser(userId) } catch (e: Exception) { emptyList() }
        val readBooks = try { userListRepository.getBooksInList(readListId) } catch (e: Exception) { emptyList() }
        
        val readingBooks = try { userListRepository.getBooksInList("${userId}_reading").map { it to "reading" } } catch (e: Exception) { emptyList() }
        val readBooksMapped = readBooks.map { it to "read" }
        val wantBooks = try { userListRepository.getBooksInList("${userId}_want").map { it to "want" } } catch (e: Exception) { emptyList() }
        val dnfBooks = try { userListRepository.getBooksInList("${userId}_dnf").map { it to "dnf" } } catch (e: Exception) { emptyList() }
        
        val allActivity = readBooksMapped + readingBooks + wantBooks + dnfBooks
        val activityItems = allActivity.map { (book, listType) ->
            val review = userReviews.find { it.bookId == book.id }
            val targetListId = "${userId}_$listType"
            val addedAt = listBooks.find { it.bookId == book.id && it.listId == targetListId }?.addedAt ?: 0L

            val baseTimestamp = when {
                review != null && (review.publishDate ?: 0L) > 0L -> review.publishDate!!
                addedAt > 0L -> addedAt
                else -> 0L
            }

            val typePriority = when (listType) {
                "read"    -> 3L
                "reading" -> 2L
                "dnf"     -> 1L
                else      -> 0L
            }

            val sortKey = baseTimestamp * 10L + typePriority

            Pair(
                ProfileActivityItem(
                    book = book,
                    listType = listType,
                    reviewText = review?.reviewText?.takeIf { it.isNotBlank() },
                    rating = review?.rating,
                    ratingMode = review?.ratingMode,
                    hasSpoilers = review?.hasSpoilers ?: false,
                    timestamp = baseTimestamp
                ),
                sortKey
            )
        }.sortedByDescending { it.second }.map { it.first }

        _uiState.value = ProfileUiState.Success(
            ProfileUiData(
                name               = user.name,
                username           = user.username,
                bio                = user.bio,
                location           = user.location,
                avatarUri          = user.avatarUri,
                readBooksCount     = readBooks.size,
                followersCount     = user.followersCount,
                followingCount     = user.followingCount,
                challengeId        = challenge?.id ?: "",
                challengeYear      = currentYear,
                challengeTarget    = challenge?.targetBooks ?: 0,
                challengeCompleted = challengeCompleted,
                hasChallenge       = challenge != null,
                recentlyRead       = readBooks,
                recentActivity     = activityItems
            )
        )
    }

    fun saveProfile(name: String, username: String, bio: String, location: String) {
        viewModelScope.launch {
            val user = userDao.getUserById(userId) ?: return@launch
            val updated = user.copy(
                name     = name.trim().ifBlank { "Usuario" },
                username = username.trim().ifBlank { "@usuario" },
                bio      = bio.trim(),
                location = location.trim()
            )
            // Guardar en Room
            userDao.updateUser(updated)
            // Sincronizar con Firestore
            try {
                firestoreService.saveUserProfile(userId, mapOf(
                    "name"     to updated.name,
                    "username" to updated.username,
                    "bio"      to updated.bio,
                    "location" to updated.location
                ))
            } catch (e: Exception) { /* offline, Room tiene la copia */ }
            _editDialogOpen.value = false
            loadProfile()
        }
    }

    fun saveAvatarUri(uri: String) {
        viewModelScope.launch {
            userDao.updateAvatarUri(userId, uri)
            try { firestoreService.saveUserProfile(userId, mapOf("avatarUri" to uri)) } catch (_: Exception) {}
            loadProfile()
        }
    }

    fun openEditDialog()  { _editDialogOpen.value = true  }
    fun closeEditDialog() { _editDialogOpen.value = false }
}


