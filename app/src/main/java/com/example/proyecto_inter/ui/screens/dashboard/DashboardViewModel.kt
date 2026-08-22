package com.example.proyecto_inter.ui.screens.dashboard
import androidx.lifecycle.ViewModel
import com.example.proyecto_inter.ui.screens.dashboard.FeedPostUi
import com.example.proyecto_inter.ui.screens.dashboard.FeedPostType
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.data.local.dao.UserDao
import com.example.proyecto_inter.domain.repository.ReviewRepository
import com.example.proyecto_inter.domain.repository.UserListRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.proyecto_inter.utils.formatTimeAgo
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val userRepository: com.example.proyecto_inter.domain.repository.UserRepository,
    private val userListRepository: UserListRepository,
    private val reviewRepository: ReviewRepository,
    private val listBookDao: com.example.proyecto_inter.data.local.dao.ListBookDao,
    private val firestoreService: com.example.proyecto_inter.data.remote.FirestoreService,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val currentUserId: String get() = auth.currentUser?.uid ?: "user_default"
    private val readListId: String get() = "${currentUserId}_read"
    private val readingListId: String get() = "${currentUserId}_reading"
    private val wantListId: String get() = "${currentUserId}_want"
    private val dnfListId: String get() = "${currentUserId}_dnf"


    private val _feedPosts = MutableStateFlow<List<FeedPostUi>>(emptyList())
    val feedPosts: StateFlow<List<FeedPostUi>> = _feedPosts.asStateFlow()

    private val _unreadNotificationsCount = MutableStateFlow(0)
    val unreadNotificationsCount: StateFlow<Int> = _unreadNotificationsCount.asStateFlow()

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        viewModelScope.launch {
            userRepository.syncUserData(currentUserId)
            // Solo cargamos si no tenemos datos—así no se recarga al volver a la pantalla
            if (!_isLoaded.value) {
                loadFeed()
            }
        }
        
        viewModelScope.launch {
            firestoreService.listenUnreadNotificationsCount(currentUserId).collect { count ->
                _unreadNotificationsCount.value = count
            }
        }
    }

    fun markNotificationsReadLocally() {
        _unreadNotificationsCount.value = 0
    }

    fun loadFeed(forceRefresh: Boolean = false) {
        // Si ya tenemos datos y no es un refresco manual, no volvemos a cargar
        if (_isLoaded.value && !forceRefresh) return
        viewModelScope.launch {
            if (forceRefresh) _isRefreshing.value = true
            try {
                // 1. Obtener a quién sigo
                val following = userRepository.getFollowing(currentUserId)
                val targetIds = (following + currentUserId).distinct()

                // 2. Obtener actividades de Firestore
                val activities = firestoreService.getFeedActivities(targetIds)

                if (activities.isEmpty()) {
                    loadLocalFeed()
                    return@launch
                }

                // 3. Pre-fetch paralelo de todos los perfiles y libros únicos
                val uniqueUserIds = activities.mapNotNull { it["userId"] as? String }.distinct()
                val uniqueBookPairs = activities
                    .mapNotNull { a ->
                        val uid = a["userId"] as? String
                        val bid = a["bookId"] as? String
                        if (uid != null && bid != null) Pair(uid, bid) else null
                    }.distinctBy { it.second }

                val usersCache = mutableMapOf<String, com.example.proyecto_inter.domain.model.User?>()
                val booksCache = mutableMapOf<String, Map<String, Any>?>()

                coroutineScope {
                    // Perfiles en paralelo
                    val userDeferreds = uniqueUserIds.map { uid ->
                        async { uid to userRepository.getUserProfile(uid) }
                    }
                    // Libros en paralelo
                    val bookDeferreds = uniqueBookPairs.map { (uid, bid) ->
                        async {
                            val bookDocs = firestoreService.getUserBooks(uid)
                            bid to bookDocs.find { it["id"] == bid }
                        }
                    }
                    userDeferreds.awaitAll().forEach { (uid, user) -> usersCache[uid] = user }
                    bookDeferreds.awaitAll().forEach { (bid, book) -> booksCache[bid] = book }
                }

                // 4. Mapear a FeedPostUi
                val remotePosts = activities.mapNotNull { activity ->
                    val userId = activity["userId"] as? String ?: return@mapNotNull null
                    val bookId = activity["bookId"] as? String ?: return@mapNotNull null
                    val actionType = activity["actionType"] as? String ?: return@mapNotNull null
                    val activityId = activity["activityId"] as? String ?: return@mapNotNull null

                    val user = usersCache[userId]
                    val userName = user?.name ?: "Usuario"
                    val userAvatar = user?.profileImageUrl ?: ""

                    val book = booksCache[bookId] ?: return@mapNotNull null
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
                        val hasSpoilers = activity["hasSpoilers"] as? Boolean ?: false
                        FeedPostType.Review(
                            bookId = bookId,
                            bookTitle = bookTitle,
                            reviewText = reviewText?.takeIf { it.isNotBlank() } ?: "¡Un libro interesante!",
                            bookCoverUrl = bookCoverUrl,
                            rating = rating,
                            hasSpoilers = hasSpoilers
                        )
                    }

                    // Extraer timestamp del documento de Firestore
                    val rawTs = activity["timestamp"]
                    val activityTimestamp: Long = when (rawTs) {
                        is com.google.firebase.Timestamp -> rawTs.toDate().time
                        is Number -> rawTs.toLong()
                        else -> 0L
                    }

                    FeedPostUi(
                        postId = activityId,
                        userId = userId,
                        userName = userName,
                        userAvatarUri = userAvatar,
                        actionText = actionText,
                        timeAgo = formatTimeAgo(activityTimestamp),
                        likes = "0",
                        content = content
                    )
                }

                // 5. Cargar likes en paralelo
                val postsWithLikes = coroutineScope {
                    remotePosts.map { post ->
                        async {
                            if (post.postId.isNotEmpty()) {
                                try {
                                    val (count, likedByMe) = firestoreService.getPostLikes(post.postId, currentUserId)
                                    post.copy(likesCount = count, likedByMe = likedByMe, likes = count.toString())
                                } catch (_: Exception) { post }
                            } else post
                        }
                    }.awaitAll()
                }

                _feedPosts.value = postsWithLikes
                _isLoaded.value = true
                _isRefreshing.value = false

            } catch (e: Exception) {
                loadLocalFeed()
                _isLoaded.value = true
                _isRefreshing.value = false
            }
        }
    }

    private suspend fun loadLocalFeed() {
        val user = userRepository.getUserProfile(currentUserId)
        val userName = user?.name ?: "Usuario"
        val userAvatar = user?.profileImageUrl ?: ""

        val listBooks = try { listBookDao.getAllListBooksForUser(currentUserId) } catch (e: Exception) { emptyList() }
        val userReviews = try { reviewRepository.getReviewsByUser(currentUserId) } catch (e: Exception) { emptyList() }

        val readingBooks = try { userListRepository.getBooksInList(readingListId).map { it to "reading" } } catch (e: Exception) { emptyList() }
        val readBooks = try { userListRepository.getBooksInList(readListId).map { it to "read" } } catch (e: Exception) { emptyList() }
        val wantBooks = try { userListRepository.getBooksInList(wantListId).map { it to "want" } } catch (e: Exception) { emptyList() }
        val dnfBooks = try { userListRepository.getBooksInList(dnfListId).map { it to "dnf" } } catch (e: Exception) { emptyList() }

        val allActivity = readBooks + readingBooks + wantBooks + dnfBooks
        val sortedActivity = allActivity.map { (book, listType) ->
            val review = userReviews.find { it.bookId == book.id }
            val targetListId = "${currentUserId}_$listType"
            val addedAt = listBooks.find { it.bookId == book.id && it.listId == targetListId }?.addedAt ?: 0L
            val finalTimestamp = maxOf(review?.publishDate ?: 0L, addedAt)
            Triple(book, listType, finalTimestamp)
        }.sortedByDescending { it.third }

        val realPosts = sortedActivity.mapNotNull { (book, listType, timestamp) ->
            when (listType) {
                "read" -> {
                    val review = reviewRepository.getReviewByUserAndBook(currentUserId, book.id)
                    FeedPostUi(
                        postId = "${currentUserId}_${book.id}_read",
                        userId = currentUserId,
                        userName = userName,
                        userAvatarUri = userAvatar,
                        actionText = "ha terminado de leer",
                        timeAgo = com.example.proyecto_inter.utils.formatTimeAgo(timestamp),
                        likes = "0",
                        content = FeedPostType.Review(
                            bookId = book.id,
                            bookTitle = book.title,
                            reviewText = review?.reviewText?.takeIf { it.isNotBlank() } ?: "¡He terminado de leer este libro!",
                            bookCoverUrl = book.coverUrl,
                            rating = review?.rating,
                            hasSpoilers = review?.hasSpoilers ?: false,
                            ratingMode = review?.ratingMode
                        )
                    )
                }
                "reading" -> {
                    FeedPostUi(
                    postId = "${currentUserId}_${book.id}_reading",
                    userId = currentUserId,
                    userName = userName,
                    userAvatarUri = userAvatar,
                    actionText = "ha empezado a leer",
                    timeAgo = com.example.proyecto_inter.utils.formatTimeAgo(timestamp),
                    likes = "0",
                        content = FeedPostType.Review(
                            bookId = book.id,
                            bookTitle = book.title,
                            reviewText = "¡Tengo muchas ganas de ver qué tal está!",
                            bookCoverUrl = book.coverUrl
                        )
                    )
                }
                "want" -> {
                    FeedPostUi(
                    postId = "${currentUserId}_${book.id}_want",
                    userId = currentUserId,
                    userName = userName,
                    userAvatarUri = userAvatar,
                    actionText = "quiere leer",
                    timeAgo = com.example.proyecto_inter.utils.formatTimeAgo(timestamp),
                    likes = "0",
                        content = FeedPostType.WantToRead(
                            bookId = book.id,
                            bookTitle = book.title,
                            authorName = book.author,
                            bookCoverUrl = book.coverUrl
                        )
                    )
                }
                "dnf" -> {
                    FeedPostUi(
                    postId = "${currentUserId}_${book.id}_dnf",
                    userId = currentUserId,
                    userName = userName,
                    userAvatarUri = userAvatar,
                    actionText = "ha abandonado",
                    timeAgo = com.example.proyecto_inter.utils.formatTimeAgo(timestamp),
                    likes = "0",
                        content = FeedPostType.Review(
                            bookId = book.id,
                            bookTitle = book.title,
                            reviewText = "No era para mí, lo dejo a medias.",
                            bookCoverUrl = book.coverUrl
                        )
                    )
                }
                else -> null
            }
        }

        val allPosts = realPosts
        val postsWithLikes = allPosts.map { post ->
            if (post.postId.isNotEmpty()) {
                try {
                    val (count, likedByMe) = firestoreService.getPostLikes(post.postId, currentUserId)
                    post.copy(likesCount = count, likedByMe = likedByMe, likes = count.toString())
                } catch (_: Exception) { post }
            } else post
        }
        _feedPosts.value = postsWithLikes
    }

    fun toggleLike(post: FeedPostUi) {
        if (post.postId.isEmpty()) return
        viewModelScope.launch {
            try {
                val user = userRepository.getUserProfile(currentUserId)
                val userName = user?.username ?: "Usuario"
                val userAvatar = user?.profileImageUrl ?: ""
                val (newCount, likedByMe) = firestoreService.toggleLike(post.postId, post.userId, currentUserId, userName, userAvatar)
                _feedPosts.value = _feedPosts.value.map { p ->
                    if (p.postId == post.postId) p.copy(likesCount = newCount, likedByMe = likedByMe, likes = newCount.toString())
                    else p
                }
            } catch (_: Exception) {}
        }
    }

    fun deletePost(post: FeedPostUi) {
        if (post.postId.isEmpty() || post.userId != currentUserId) return
        viewModelScope.launch {
            try {
                firestoreService.deleteActivity(post.postId)
            } catch (_: Exception) { /* Ignorar si no existía en Firestore */ }
            // Eliminar del listado local inmediatamente
            _feedPosts.value = _feedPosts.value.filter { it.postId != post.postId }
        }
    }
}


