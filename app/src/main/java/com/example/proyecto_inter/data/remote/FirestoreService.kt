package com.example.proyecto_inter.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.channels.awaitClose
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Servicio que encapsula todas las operaciones con Firestore.
 * Estructura de colecciones:
 *   users/{uid}/profile  (documento)
 *   users/{uid}/lists/{listId}
 *   users/{uid}/challenges/{year}
 *   users/{uid}/reviews/{reviewId}
 */
@Singleton
class FirestoreService @Inject constructor(
    private val db: FirebaseFirestore
) {

    // ── Perfil de usuario ─────────────────────────────────────────────────────

    suspend fun saveUserProfile(uid: String, data: Map<String, Any>) {
        db.collection("users").document(uid)
            .collection("profile").document("data")
            .set(data, SetOptions.merge())
            .await()
    }

    suspend fun getUserProfile(uid: String): Map<String, Any>? {
        return db.collection("users").document(uid)
            .collection("profile").document("data")
            .get().await().data
    }

    fun listenUserProfile(uid: String): kotlinx.coroutines.flow.Flow<Map<String, Any>?> = kotlinx.coroutines.flow.callbackFlow {
        val listener = db.collection("users").document(uid)
            .collection("profile").document("data")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(snapshot?.data)
            }
        awaitClose { listener.remove() }
    }

    // ── Reto de lectura ────────────────────────────────────────────────────────

    suspend fun saveChallenge(uid: String, year: Int, data: Map<String, Any>) {
        db.collection("users").document(uid)
            .collection("challenges").document(year.toString())
            .set(data, SetOptions.merge())
            .await()
    }

    suspend fun getChallenge(uid: String, year: Int): Map<String, Any>? {
        return db.collection("users").document(uid)
            .collection("challenges").document(year.toString())
            .get().await().data
    }

    suspend fun deleteChallenge(uid: String, year: Int) {
        db.collection("users").document(uid)
            .collection("challenges").document(year.toString())
            .delete()
            .await()
    }

    // ── Listas de lectura ─────────────────────────────────────────────────────

    suspend fun syncReadStats(uid: String, currentYear: Int) {
        try {
            val readListDoc = db.collection("users").document(uid).collection("lists").document("${uid}_read").get().await()
            val bookIds = readListDoc.get("bookIds") as? List<*>
            val count = bookIds?.size ?: 0
            
            val batch = db.batch()
            
            val profileRef = db.collection("users").document(uid).collection("profile").document("data")
            batch.update(profileRef, "readBooksCount", count)
            
            val challengeRef = db.collection("users").document(uid).collection("challenges").document(currentYear.toString())
            // Only update completedBooks if the challenge document already exists
            val challengeDoc = challengeRef.get().await()
            if (challengeDoc.exists()) {
                batch.update(challengeRef, "completedBooks", count)
            }
            
            batch.commit().await()
        } catch (e: Exception) {
            // Log or handle safely
        }
    }

    suspend fun saveList(uid: String, listId: String, data: Map<String, Any>) {
        db.collection("users").document(uid)
            .collection("lists").document(listId)
            .set(data, SetOptions.merge())
            .await()
    }

    suspend fun getUserLists(uid: String): List<Map<String, Any>> {
        return db.collection("users").document(uid)
            .collection("lists")
            .get().await()
            .documents.mapNotNull { it.data }
    }

    suspend fun addBookToList(uid: String, listId: String, bookId: String) {
        val docRef = db.collection("users").document(uid)
            .collection("lists").document(listId)
        val current = docRef.get().await().data?.get("bookIds") as? List<*> ?: emptyList<String>()
        val updated = (current.filterIsInstance<String>() + bookId).distinct()
        docRef.set(mapOf("bookIds" to updated), SetOptions.merge()).await()
    }

    suspend fun removeBookFromList(uid: String, listId: String, bookId: String) {
        val docRef = db.collection("users").document(uid)
            .collection("lists").document(listId)
        val current = docRef.get().await().data?.get("bookIds") as? List<*> ?: emptyList<String>()
        val updated = current.filterIsInstance<String>().filter { it != bookId }
        docRef.set(mapOf("bookIds" to updated), SetOptions.merge()).await()
    }

    // ── Reseñas ───────────────────────────────────────────────────────────────

    suspend fun saveReview(uid: String, bookId: String, data: Map<String, Any?>) {
        db.collection("users").document(uid)
            .collection("reviews").document(bookId)
            .set(data, SetOptions.merge())
            .await()
    }

    suspend fun getReview(uid: String, bookId: String): Map<String, Any>? {
        return db.collection("users").document(uid)
            .collection("reviews").document(bookId)
            .get().await().data
    }

    suspend fun getUserReviews(uid: String): List<Map<String, Any>> {
        return db.collection("users").document(uid)
            .collection("reviews")
            .get().await()
            .documents.mapNotNull { doc ->
                val data = doc.data
                if (data != null) {
                    val mutableData = data.toMutableMap()
                    mutableData["bookId"] = doc.id
                    mutableData
                } else null
            }
    }

    // ── Libros Guardados (Copia en Nube) ──────────────────────────────────────

    suspend fun saveBook(uid: String, bookId: String, data: Map<String, Any?>) {
        db.collection("users").document(uid)
            .collection("books").document(bookId)
            .set(data, SetOptions.merge())
            .await()
    }

    suspend fun getUserBooks(uid: String): List<Map<String, Any>> {
        return db.collection("users").document(uid)
            .collection("books")
            .get().await()
            .documents.mapNotNull { it.data }
    }

    // ── Me Gusta (Likes) ──────────────────────────────────────────

    /**
     * Devuelve el número de likes de un post y si el usuario actual ya lo ha dado.
     * El postId tiene el formato "authorUserId_bookId_listType"
     */
    suspend fun getPostLikes(postId: String, viewerUid: String): Pair<Int, Boolean> {
        val doc = db.collection("post_likes").document(postId).get().await()
        val likers = doc.data?.get("likers") as? List<*> ?: emptyList<String>()
        val likedByMe = likers.contains(viewerUid)
        return Pair(likers.size, likedByMe)
    }

    /**
     * Añade o quita el like del usuario actual en el post y devuelve el nuevo estado.
     */
    suspend fun toggleLike(postId: String, targetUserId: String, uid: String, userName: String, userAvatar: String): Pair<Int, Boolean> {
        val docRef = db.collection("post_likes").document(postId)
        val current = docRef.get().await().data?.get("likers") as? List<*> ?: emptyList<String>()
        val likers = current.filterIsInstance<String>().toMutableList()
        val likedByMe: Boolean
        
        val batch = db.batch()
        
        if (likers.contains(uid)) {
            likers.remove(uid)
            likedByMe = false
        } else {
            likers.add(uid)
            likedByMe = true
            
            // Si le hemos dado like, y no es nuestro propio post, mandamos notificación
            if (targetUserId != uid && targetUserId.isNotEmpty()) {
                val notifRef = db.collection("users").document(targetUserId).collection("notifications").document()
                val notifData = mapOf(
                    "id" to notifRef.id,
                    "type" to "like",
                    "fromUserId" to uid,
                    "fromUserName" to userName,
                    "fromUserAvatarUrl" to userAvatar,
                    "postId" to postId,
                    "timestamp" to System.currentTimeMillis(),
                    "isRead" to false
                )
                batch.set(notifRef, notifData)
            }
        }
        
        batch.set(docRef, mapOf("likers" to likers), SetOptions.merge())
        batch.commit().await()
        
        return Pair(likers.size, likedByMe)
    }

    // ── Red Social (Seguidores y Siguiendo) ──────────────────────────────────

    suspend fun syncFollowStats(uid: String) {
        try {
            val followingCount = db.collection("users").document(uid).collection("following").count().get(com.google.firebase.firestore.AggregateSource.SERVER).await().count
            val followersCount = db.collection("users").document(uid).collection("followers").count().get(com.google.firebase.firestore.AggregateSource.SERVER).await().count
            
            val profileRef = db.collection("users").document(uid).collection("profile").document("data")
            profileRef.set(
                mapOf(
                    "followingCount" to followingCount.toInt(),
                    "followersCount" to followersCount.toInt()
                ), 
                SetOptions.merge()
            ).await()
        } catch (e: Exception) {
            // Ignorar errores
        }
    }

    suspend fun followUser(followerId: String, followerName: String, followerAvatar: String, followingId: String) {
        val batch = db.batch()
        
        // Añadir a subcolección de following del follower
        val followerRef = db.collection("users").document(followerId).collection("following").document(followingId)
        batch.set(followerRef, mapOf("timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()))
        
        // Añadir a subcolección de followers del following
        val followingRef = db.collection("users").document(followingId).collection("followers").document(followerId)
        batch.set(followingRef, mapOf("timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()))
        
        // Incrementar followingCount
        val followerProfileRef = db.collection("users").document(followerId).collection("profile").document("data")
        batch.set(followerProfileRef, mapOf("followingCount" to com.google.firebase.firestore.FieldValue.increment(1)), com.google.firebase.firestore.SetOptions.merge())
        
        // Incrementar followersCount
        val followingProfileRef = db.collection("users").document(followingId).collection("profile").document("data")
        batch.set(followingProfileRef, mapOf("followersCount" to com.google.firebase.firestore.FieldValue.increment(1)), com.google.firebase.firestore.SetOptions.merge())
        
        // Crear notificación
        val notificationRef = db.collection("users").document(followingId).collection("notifications").document()
        val notificationData = mapOf(
            "id" to notificationRef.id,
            "type" to "follow",
            "fromUserId" to followerId,
            "fromUserName" to followerName,
            "fromUserAvatarUrl" to followerAvatar,
            "postId" to "",
            "timestamp" to System.currentTimeMillis(),
            "isRead" to false
        )
        batch.set(notificationRef, notificationData)
        
        batch.commit().await()
    }

    suspend fun unfollowUser(followerId: String, followingId: String) {
        val batch = db.batch()
        
        val followerRef = db.collection("users").document(followerId).collection("following").document(followingId)
        batch.delete(followerRef)
        
        val followingRef = db.collection("users").document(followingId).collection("followers").document(followerId)
        batch.delete(followingRef)
        
        // Decrementar followingCount
        val followerProfileRef = db.collection("users").document(followerId).collection("profile").document("data")
        batch.set(followerProfileRef, mapOf("followingCount" to com.google.firebase.firestore.FieldValue.increment(-1)), com.google.firebase.firestore.SetOptions.merge())
        
        // Decrementar followersCount
        val followingProfileRef = db.collection("users").document(followingId).collection("profile").document("data")
        batch.set(followingProfileRef, mapOf("followersCount" to com.google.firebase.firestore.FieldValue.increment(-1)), com.google.firebase.firestore.SetOptions.merge())
        
        batch.commit().await()
    }

    suspend fun isFollowing(followerId: String, followingId: String): Boolean {
        val doc = db.collection("users").document(followerId).collection("following").document(followingId).get().await()
        return doc.exists()
    }

    suspend fun getFollowing(uid: String): List<String> {
        val docs = db.collection("users").document(uid).collection("following").get().await()
        return docs.documents.map { it.id }
    }

    suspend fun getFollowers(uid: String): List<String> {
        val docs = db.collection("users").document(uid).collection("followers").get().await()
        return docs.documents.map { it.id }
    }

    suspend fun getUsersBasicInfo(uids: List<String>): List<Map<String, Any>> {
        if (uids.isEmpty()) return emptyList()
        val result = mutableListOf<Map<String, Any>>()
        for (uid in uids) {
            try {
                // El perfil se guarda en users/{uid}/profile/data
                val doc = db.collection("users").document(uid)
                    .collection("profile").document("data").get().await()
                if (doc.exists()) {
                    val data = doc.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = uid
                    result.add(data)
                } else {
                    // Fallback: intentar leer directamente del documento raíz
                    val rootDoc = db.collection("users").document(uid).get().await()
                    if (rootDoc.exists()) {
                        val data = rootDoc.data?.toMutableMap() ?: mutableMapOf()
                        data["id"] = uid
                        result.add(data)
                    }
                }
            } catch (e: Exception) {
                // Ignorar errores individuales
            }
        }
        return result
    }

    // ── Seguimiento de Autores ──────────────────────────────────────────────

    suspend fun followAuthor(userId: String, authorId: String) {
        val docRef = db.collection("users").document(userId)
            .collection("following_authors").document(authorId)
        docRef.set(mapOf("authorName" to authorId, "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()), SetOptions.merge()).await()
    }

    suspend fun unfollowAuthor(userId: String, authorId: String) {
        val docRef = db.collection("users").document(userId)
            .collection("following_authors").document(authorId)
        docRef.delete().await()
    }

    suspend fun isFollowingAuthor(userId: String, authorId: String): Boolean {
        val doc = db.collection("users").document(userId)
            .collection("following_authors").document(authorId).get().await()
        return doc.exists()
    }

    // ── Búsqueda de Usuarios ────────────────────────────────────────────────

    suspend fun searchUsers(query: String): List<Map<String, Any>> {
        if (query.isBlank()) return emptyList()
        val queryLower = query.lowercase().trim()
        val queryWithAt = if (queryLower.startsWith("@")) queryLower else "@$queryLower"
        val queryWithoutAt = queryLower.removePrefix("@")
        
        // Búsqueda con @
        val docsWithAt = db.collectionGroup("profile")
            .whereGreaterThanOrEqualTo("username", queryWithAt)
            .whereLessThanOrEqualTo("username", queryWithAt + "\uf8ff")
            .get().await()
            
        // Búsqueda sin @ (para cuentas antiguas)
        val docsWithoutAt = db.collectionGroup("profile")
            .whereGreaterThanOrEqualTo("username", queryWithoutAt)
            .whereLessThanOrEqualTo("username", queryWithoutAt + "\uf8ff")
            .get().await()
            
        val results = mutableListOf<Map<String, Any>>()
        val seenUids = mutableSetOf<String>()
        
        for (doc in docsWithAt.documents + docsWithoutAt.documents) {
            val uid = doc.reference.parent.parent?.id ?: continue
            if (seenUids.contains(uid)) continue
            seenUids.add(uid)
            
            val data = doc.data ?: continue
            
            // Reconstruimos un mapa con el ID real del usuario, no el de profile/data
            val merged = data.toMutableMap()
            merged["uid"] = uid
            results.add(merged)
        }
        return results
    }

    // ── Notificaciones ───────────────────────────────────────────────────────

    suspend fun getNotifications(uid: String): List<Map<String, Any>> {
        val docs = db.collection("users").document(uid).collection("notifications")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get().await()
            
        return docs.documents.mapNotNull {
            it.data?.plus("id" to it.id)
        }
    }

    suspend fun markNotificationsAsRead(uid: String) {
        val docs = db.collection("users").document(uid).collection("notifications")
            .whereEqualTo("isRead", false)
            .get().await()
            
        if (docs.isEmpty) return
        
        val batch = db.batch()
        for (doc in docs.documents) {
            batch.update(doc.reference, "isRead", true)
        }
        batch.commit().await()
    }
    
    fun listenUnreadNotificationsCount(uid: String): kotlinx.coroutines.flow.Flow<Int> = kotlinx.coroutines.flow.callbackFlow {
        val listener = db.collection("users").document(uid).collection("notifications")
            .whereEqualTo("isRead", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(0)
                    return@addSnapshotListener
                }
                trySend(snapshot?.size() ?: 0)
            }
        awaitClose { listener.remove() }
    }

    // ── Actividad (Feed Global) ─────────────────────────────────────────────

    suspend fun logActivity(userId: String, actionType: String, bookId: String, extraData: Map<String, Any> = emptyMap()) {
        // Evitar duplicados de lectura y reseña
        if (actionType == "review") {
            val existing = db.collection("activities")
                .whereEqualTo("userId", userId)
                .whereEqualTo("bookId", bookId)
                .whereEqualTo("actionType", "read")
                .get().await()
            
            for (doc in existing.documents) {
                val timestamp = doc.getTimestamp("timestamp")?.toDate()?.time ?: 0
                if (System.currentTimeMillis() - timestamp < 24 * 60 * 60 * 1000) {
                    doc.reference.delete().await()
                }
            }
        } else if (actionType == "read") {
            val existingReview = db.collection("activities")
                .whereEqualTo("userId", userId)
                .whereEqualTo("bookId", bookId)
                .whereEqualTo("actionType", "review")
                .get().await()
                
            for (doc in existingReview.documents) {
                val timestamp = doc.getTimestamp("timestamp")?.toDate()?.time ?: 0
                if (System.currentTimeMillis() - timestamp < 24 * 60 * 60 * 1000) {
                    return // No registrar "read" si ya hay una reseña reciente
                }
            }
        }

        val activity = mutableMapOf<String, Any>(
            "userId" to userId,
            "actionType" to actionType, // "read", "reading", "want", "dnf", "review"
            "bookId" to bookId,
            "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )
        activity.putAll(extraData)
        
        db.collection("activities").add(activity).await()
    }

    suspend fun getAuthorFollowersCount(authorName: String): Int {
        return try {
            db.collectionGroup("following_authors")
                .whereEqualTo("authorName", authorName)
                .count().get(com.google.firebase.firestore.AggregateSource.SERVER).await().count.toInt()
        } catch (e: Exception) { 0 }
    }

    suspend fun getAuthorStats(bookIds: List<String>, authorName: String): Triple<Int, Double, Int> {
        val followers = getAuthorFollowersCount(authorName)
        if (bookIds.isEmpty()) return Triple(followers, 0.0, 0)
        
        var totalReviewsWithText = 0
        var totalRatingSum = 0.0
        var totalRatingCount = 0
        
        try {
            val chunks = bookIds.chunked(10)
            for (chunk in chunks) {
                val docs = db.collection("activities")
                    .whereIn("bookId", chunk)
                    .whereEqualTo("actionType", "review")
                    .get().await().documents
                
                for (doc in docs) {
                    val rating = (doc.get("rating") as? Number)?.toDouble() ?: 0.0
                    val text = doc.getString("reviewText") ?: ""
                    
                    if (rating > 0.0) {
                        totalRatingSum += rating
                        totalRatingCount++
                    }
                    if (text.isNotBlank()) {
                        totalReviewsWithText++
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("FirestoreService", "Error getAuthorStats", e)
        }
        
        val avgRating = if (totalRatingCount > 0) totalRatingSum / totalRatingCount else 0.0
        return Triple(followers, avgRating, totalReviewsWithText)
    }

    suspend fun getFeedActivities(userIds: List<String>): List<Map<String, Any>> {
        if (userIds.isEmpty()) return emptyList()
        // Firestore 'in' query supports up to 10 items. Si hay más, habría que paginar o partir.
        // Para el prototipo cortaremos a 10.
        val targetIds = userIds.take(10)
        val docs = db.collection("activities")
            .whereIn("userId", targetIds)
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(50)
            .get().await()
            
        return docs.documents.mapNotNull { doc -> 
            val data = doc.data
            if (data != null) {
                val map = data.toMutableMap()
                map["activityId"] = doc.id
                map
            } else null
        }
    }
    suspend fun deleteActivity(activityId: String) {
        db.collection("activities").document(activityId).delete().await()
    }
}


