package com.example.proyecto_inter.data.repository

import com.example.proyecto_inter.data.local.dao.ReadingChallengeDao
import com.example.proyecto_inter.data.local.dao.UserDao
import com.example.proyecto_inter.data.local.dao.UserListDao
import com.example.proyecto_inter.data.local.dao.ListBookDao
import com.example.proyecto_inter.data.local.mapper.toDomain
import com.example.proyecto_inter.data.remote.mapper.toEntity
import com.example.proyecto_inter.domain.model.ReadingChallenge
import com.example.proyecto_inter.domain.model.User
import com.example.proyecto_inter.domain.model.UserList
import com.example.proyecto_inter.domain.repository.UserRepository

class UserRepositoryImpl @javax.inject.Inject constructor(
    private val userDao: UserDao,
    private val userListDao: UserListDao,
    private val readingChallengeDao: ReadingChallengeDao,
    private val listBookDao: ListBookDao,
    private val bookDao: com.example.proyecto_inter.data.local.dao.BookDao,
    private val reviewDao: com.example.proyecto_inter.data.local.dao.ReviewDao,
    private val firestoreService: com.example.proyecto_inter.data.remote.FirestoreService,
    private val apiService: com.example.proyecto_inter.data.remote.GoogleBooksApiService
) : UserRepository {

    override suspend fun getUserProfile(userId: String): User? {
        // Intentar obtener el perfil de Firestore primero para tener las estadísticas actualizadas
        try {
            val remoteMap = firestoreService.getUserProfile(userId)
            if (remoteMap != null) {
                val user = User(
                    id = userId,
                    name = remoteMap["name"] as? String ?: "",
                    username = remoteMap["username"] as? String ?: "",
                    bio = remoteMap["bio"] as? String ?: "",
                    location = remoteMap["location"] as? String ?: "",
                    profileImageUrl = remoteMap["avatarUri"] as? String ?: "",
                    readBooksCount = (remoteMap["readBooksCount"] as? Number)?.toInt() ?: 0,
                    followersCount = (remoteMap["followersCount"] as? Number)?.toInt() ?: 0,
                    followingCount = (remoteMap["followingCount"] as? Number)?.toInt() ?: 0
                )
                // Actualizar caché local
                val entity = com.example.proyecto_inter.data.local.entities.UserEntity(
                    id = user.id, name = user.name, username = user.username,
                    bio = user.bio, location = user.location, avatarUri = user.profileImageUrl,
                    readBooksCount = user.readBooksCount, followersCount = user.followersCount,
                    followingCount = user.followingCount
                )
                if (userDao.existsUser(userId) > 0) {
                    userDao.updateUser(entity)
                } else {
                    userDao.insertUser(entity)
                }
                return user
            }
        } catch (e: Exception) {
            // Ignorar y usar fallback
        }

        // Fallback a local si falla Firestore
        val entity = userDao.getUserById(userId)
        if (entity != null) return entity.toDomain()
        
        return null
    }

    override suspend fun getReadingChallenge(userId: String): com.example.proyecto_inter.domain.model.ReadingChallenge? {
        val year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        val entity = readingChallengeDao.getChallengeByUserIdAndYear(userId, year) ?: return null
        return com.example.proyecto_inter.domain.model.ReadingChallenge(
            id = entity.id, userId = entity.userId, year = entity.year,
            targetBooks = entity.targetBooks, completedBooks = entity.completedBooks
        )
    }

    override suspend fun getUserLists(userId: String): List<com.example.proyecto_inter.domain.model.UserList> {
        return emptyList()
    }

    override suspend fun followUser(followerId: String, followingId: String) {
        val followerProfile = getUserProfile(followerId)
        val followerName = followerProfile?.username ?: "Usuario"
        val followerAvatar = followerProfile?.profileImageUrl ?: ""
        firestoreService.followUser(followerId, followerName, followerAvatar, followingId)
    }

    override suspend fun unfollowUser(followerId: String, followingId: String) {
        firestoreService.unfollowUser(followerId, followingId)
    }

    override suspend fun isFollowing(followerId: String, followingId: String): Boolean {
        return firestoreService.isFollowing(followerId, followingId)
    }

    override suspend fun getFollowing(userId: String): List<String> {
        return firestoreService.getFollowing(userId)
    }

    override suspend fun searchUsers(query: String): List<User> {
        val remoteUsers = firestoreService.searchUsers(query)
        return remoteUsers.map { map ->
            User(
                id = map["uid"] as? String ?: map["id"] as? String ?: "",
                name = map["name"] as? String ?: "",
                username = map["username"] as? String ?: "",
                bio = map["bio"] as? String ?: "",
                location = map["location"] as? String ?: "",
                profileImageUrl = map["avatarUri"] as? String ?: "",
                readBooksCount = (map["readBooksCount"] as? Long)?.toInt() ?: 0,
                followersCount = (map["followersCount"] as? Long)?.toInt() ?: 0,
                followingCount = (map["followingCount"] as? Long)?.toInt() ?: 0
            )
        }
    }

    override suspend fun syncUserData(userId: String) {
        try {
            // Guardar localmente los addedAt antes de que Room los borre por el REPLACE cascade
            val existingListBooks = try { listBookDao.getAllListBooksForUser(userId) } catch(e: Exception) { emptyList() }
            val localTimestampMap = existingListBooks.associate { "${it.listId}_${it.bookId}" to it.addedAt }

            // ── PASO 1: Metadatos de listas (sin insertar relaciones libro↔lista aún) ──
            val defaultListRefs = UserListRepositoryImpl.defaultListsFor(userId)
            val remoteLists = firestoreService.getUserLists(userId)
            for (listMap in remoteLists) {
                val listId = listMap["id"] as? String ?: continue
                val defaultRef = defaultListRefs.find { it.first == listId }
                val name = listMap["name"] as? String ?: (defaultRef?.second ?: "")
                val desc = listMap["description"] as? String ?: (defaultRef?.third ?: "")
                val isPublic = listMap["isPublic"] as? Boolean ?: false
                val isDefault = (listMap["isDefault"] as? Boolean) ?: (defaultRef != null)
                userListDao.insertList(com.example.proyecto_inter.data.local.entities.UserListEntity(
                    id = listId, userId = userId, name = name,
                    description = desc, isPublic = isPublic, isDefault = isDefault
                ))
            }

            // ── PASO 2: Libros desde la copia en Firestore ─────────────────────
            val remoteBooks = firestoreService.getUserBooks(userId)
            for (bookMap in remoteBooks) {
                val bookId = bookMap["id"] as? String ?: continue
                bookDao.insertBook(com.example.proyecto_inter.data.local.entities.BookEntity(
                    id          = bookId,
                    title       = bookMap["title"] as? String ?: "",
                    author      = bookMap["author"] as? String ?: "",
                    year        = (bookMap["year"] as? String)?.toIntOrNull() ?: 0,
                    description = bookMap["description"] as? String ?: "",
                    genre       = bookMap["genre"] as? String ?: "",
                    coverUrl    = bookMap["coverUrl"] as? String ?: "",
                    rating      = (bookMap["rating"] as? Number)?.toDouble() ?: 0.0,
                    publisher   = bookMap["publisher"] as? String ?: "",
                    pageCount   = (bookMap["pageCount"] as? Number)?.toInt() ?: 0
                ))
            }

            // ── PASO 3: IDs de libros referenciados pero aún ausentes → API ───
            val remoteReviews = firestoreService.getUserReviews(userId)
            val allBookIds = mutableSetOf<String>()
            remoteLists.forEach { listMap ->
                (listMap["bookIds"] as? List<*>)?.filterIsInstance<String>()?.forEach { allBookIds.add(it) }
            }
            remoteReviews.forEach { reviewMap ->
                (reviewMap["bookId"] as? String)?.let { allBookIds.add(it) }
            }
            for (bookId in allBookIds) {
                if (bookDao.getBookById(bookId) == null) {
                    try {
                        val entity = apiService.getBookById(bookId).toEntity()
                        bookDao.insertBook(entity)
                        // Guardar en Firestore para la próxima vez
                        firestoreService.saveBook(userId, bookId, mapOf(
                            "id" to entity.id, "title" to entity.title, "author" to entity.author,
                            "year" to entity.year.toString(), "description" to entity.description,
                            "genre" to entity.genre, "coverUrl" to entity.coverUrl, "rating" to entity.rating,
                            "publisher" to entity.publisher, "pageCount" to entity.pageCount
                        ))
                    } catch (_: Exception) { /* Sin conexión o libro no encontrado */ }
                }
            }

            // ── PASO 4: Relaciones lista-libro (FK hacia books_table ya OK) ───
            val activities = try { firestoreService.getFeedActivities(listOf(userId)) } catch (e: Exception) { emptyList() }
            val bookTimestampMap = mutableMapOf<String, Long>()
            for (act in activities) {
                val bookId = act["bookId"] as? String ?: continue
                val timestampObj = act["timestamp"]
                val timestamp = when (timestampObj) {
                    is com.google.firebase.Timestamp -> timestampObj.toDate().time
                    is Number -> timestampObj.toLong()
                    else -> 0L
                }
                val existing = bookTimestampMap[bookId] ?: 0L
                if (timestamp > existing) bookTimestampMap[bookId] = timestamp
            }

            for (listMap in remoteLists) {
                val listId = listMap["id"] as? String ?: continue
                val bookIds = listMap["bookIds"] as? List<*> ?: emptyList<String>()
                for (bookIdObj in bookIds) {
                    val bookId = bookIdObj as? String ?: continue
                    if (bookDao.getBookById(bookId) == null) continue
                    
                    val dbAddedAt = localTimestampMap["${listId}_${bookId}"]
                    
                    val addedAt = bookTimestampMap[bookId] ?: dbAddedAt ?: System.currentTimeMillis()
                    
                    listBookDao.insertListBook(com.example.proyecto_inter.data.local.entities.ListBookEntity(
                        listId = listId, bookId = bookId, addedAt = addedAt
                    ))
                }
            }

            // ── PASO 4b: Reparar listas predeterminadas vacías desde actividades ─
            // Si las listas por defecto están vacías (bookIds=[]) en Firestore (por un
            // bug previo de seedDefaultListsIfNeeded), reconstruimos los bookIds desde
            // la colección de actividades, que sí conserva el historial.
            val defaultListIds = setOf("${userId}_read", "${userId}_reading", "${userId}_want", "${userId}_dnf")
            val emptyDefaultLists = remoteLists.filter { listMap ->
                val listId = listMap["id"] as? String ?: return@filter false
                if (!defaultListIds.contains(listId)) return@filter false
                val bookIds = listMap["bookIds"] as? List<*> ?: emptyList<Any>()
                bookIds.isEmpty()
            }.mapNotNull { it["id"] as? String }.toSet()

            if (emptyDefaultLists.isNotEmpty()) {
                try {
                    val activities = firestoreService.getFeedActivities(listOf(userId))
                    // Para cada libro, quedarse solo con su acción más reciente
                    val bookLatestAction = mutableMapOf<String, Pair<String, Long>>()
                    for (activity in activities) {
                        val bookId = activity["bookId"] as? String ?: continue
                        val actionType = activity["actionType"] as? String ?: continue
                        val timestampObj = activity["timestamp"]
                        val timestamp = when (timestampObj) {
                            is com.google.firebase.Timestamp -> timestampObj.toDate().time
                            is Number -> timestampObj.toLong()
                            else -> 0L
                        }
                        val existing = bookLatestAction[bookId]
                        if (existing == null || timestamp > existing.second) {
                            bookLatestAction[bookId] = actionType to timestamp
                        }
                    }
                    // Mapear acción → listId y agrupar
                    val repairedBookIds = mutableMapOf<String, MutableList<String>>()
                    for ((bookId, actionPair) in bookLatestAction) {
                        val actionType = actionPair.first
                        val listId = when (actionType) {
                            "read", "review" -> "${userId}_read"
                            "reading"        -> "${userId}_reading"
                            "want"           -> "${userId}_want"
                            "dnf"            -> "${userId}_dnf"
                            else             -> continue
                        }
                        if (emptyDefaultLists.contains(listId)) {
                            repairedBookIds.getOrPut(listId) { mutableListOf() }.add(bookId)
                        }
                    }
                    // Actualizar Firestore y Room con los bookIds reconstruidos
                    for ((listId, bookIds) in repairedBookIds) {
                        firestoreService.saveList(userId, listId, mapOf("bookIds" to bookIds))
                        for (bookId in bookIds) {
                            if (bookDao.getBookById(bookId) == null) continue
                            val dbAddedAt = localTimestampMap["${listId}_${bookId}"]
                            val addedAt = bookLatestAction[bookId]?.second ?: dbAddedAt ?: System.currentTimeMillis()
                            listBookDao.insertListBook(com.example.proyecto_inter.data.local.entities.ListBookEntity(
                                listId = listId, bookId = bookId, addedAt = addedAt
                            ))
                        }
                    }
                } catch (_: Exception) { /* Sin conexión, ignorar reparación */ }
            }


            // ── PASO 5: Reseñas (libros padre garantizados) ──────────────────
            for (reviewMap in remoteReviews) {
                val id     = reviewMap["id"] as? String ?: continue
                val bookId = reviewMap["bookId"] as? String ?: continue
                if (bookDao.getBookById(bookId) == null) continue  // FK no satisfecha
                reviewDao.insertReview(com.example.proyecto_inter.data.local.entities.ReviewEntity(
                    id          = id,
                    userId      = userId,
                    bookId      = bookId,
                    rating      = (reviewMap["rating"] as? Number)?.toFloat() ?: 0f,
                    ratingMode  = reviewMap["ratingMode"] as? String ?: "STARS",
                    ownsBook    = reviewMap["ownsBook"] as? Boolean ?: false,
                    reviewText  = reviewMap["reviewText"] as? String ?: "",
                    hasSpoilers = reviewMap["hasSpoilers"] as? Boolean ?: false,
                    startDate   = (reviewMap["startDate"] as? Number)?.toLong(),
                    endDate     = (reviewMap["endDate"] as? Number)?.toLong(),
                    publishDate = (reviewMap["publishDate"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                    likesCount  = 0
                ))
            }

            // ── PASO 6: Reto Anual ─────────────────────────────────────────────
            val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
            val remoteChallenge = firestoreService.getChallenge(userId, currentYear)
            if (remoteChallenge != null) {
                val id = remoteChallenge["id"] as? String ?: java.util.UUID.randomUUID().toString()
                readingChallengeDao.insertChallenge(com.example.proyecto_inter.data.local.entities.ReadingChallengeEntity(
                    id             = id,
                    userId         = userId,
                    year           = currentYear,
                    targetBooks    = (remoteChallenge["targetBooks"] as? Number)?.toInt() ?: 0,
                    completedBooks = (remoteChallenge["completedBooks"] as? Number)?.toInt() ?: 0
                ))
            }
            
            // ── PASO 7: Sincronizar contadores de lectura ───────────────────────
            firestoreService.syncReadStats(userId, currentYear)

        } catch (e: Exception) {
            // Ignorar errores de red para no bloquear la app
        }
    }
}
