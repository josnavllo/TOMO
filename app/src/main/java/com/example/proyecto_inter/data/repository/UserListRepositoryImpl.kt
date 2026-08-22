package com.example.proyecto_inter.data.repository

import com.example.proyecto_inter.data.local.dao.ListBookDao
import com.example.proyecto_inter.data.local.dao.UserListDao
import com.example.proyecto_inter.data.local.entities.ListBookEntity
import com.example.proyecto_inter.data.local.entities.UserListEntity
import com.example.proyecto_inter.data.local.mapper.toDomain
import com.example.proyecto_inter.data.local.mapper.toEntity
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.domain.model.UserList
import com.example.proyecto_inter.domain.repository.UserListRepository
import java.util.UUID
import javax.inject.Inject

class UserListRepositoryImpl @Inject constructor(
    private val userListDao: UserListDao,
    private val listBookDao: ListBookDao,
    private val bookDao: com.example.proyecto_inter.data.local.dao.BookDao,
    private val firestoreService: com.example.proyecto_inter.data.remote.FirestoreService
) : UserListRepository {

    // ── Listas por defecto del sistema ────────────────────────────────────────
    companion object {
        fun defaultListsFor(userId: String) = listOf(
            Triple("${userId}_read",    "Leído",        "Libros que ya has leído"),
            Triple("${userId}_reading", "Leyendo",      "Lo que estás leyendo ahora"),
            Triple("${userId}_want",    "Pendientes",  "Tu lista de deseos"),
            Triple("${userId}_dnf",     "Abandonados", "Libros que dejaste a medias")
        )
    }

    /** Inserta las 4 listas por defecto la primera vez que se abre la app */
    override suspend fun seedDefaultListsIfNeeded(userId: String) {
        if (userListDao.countDefaultLists(userId) >= 4) return  // ya sembradas
        defaultListsFor(userId).forEach { (id, name, desc) ->
            userListDao.insertList(
                UserListEntity(
                    id          = id,
                    userId      = userId,
                    name        = name,
                    description = desc,
                    isPublic    = false,
                    isDefault   = true
                )
            )
            // Solo escribir metadatos en Firestore, NUNCA sobreescribir bookIds
            // Si el documento ya existe (tiene libros), SetOptions.merge() solo actualiza
            // los campos que se envían (id, name, etc.) y preserva los bookIds existentes.
            firestoreService.saveList(userId, id, mapOf(
                "id"          to id,
                "userId"      to userId,
                "name"        to name,
                "description" to desc,
                "isPublic"    to false,
                "isDefault"   to true
                // ← bookIds intencionalmente omitido para no destruir datos existentes
            ))
        }
    }

    override suspend fun getListsForUser(userId: String): List<UserList> {
        val lists = userListDao.getListsByUserId(userId).map { entity ->
            val books = listBookDao.getBooksByListId(entity.id)
            entity.toDomain(bookIds = books.map { it.id })
        }
        
        val defaultOrder = listOf("Pendientes", "Leyendo", "Leído", "Abandonados")
        
        return lists.sortedWith { a, b ->
            if (a.isDefault && b.isDefault) {
                val indexA = defaultOrder.indexOf(a.name).takeIf { it != -1 } ?: 99
                val indexB = defaultOrder.indexOf(b.name).takeIf { it != -1 } ?: 99
                indexA.compareTo(indexB)
            } else if (a.isDefault) {
                -1
            } else if (b.isDefault) {
                1
            } else {
                a.name.compareTo(b.name, ignoreCase = true)
            }
        }
    }

    override suspend fun createList(userId: String, name: String, description: String): UserList {
        val newList = UserList(
            id          = UUID.randomUUID().toString(),
            userId      = userId,
            name        = name.trim(),
            description = description.trim(),
            isPublic    = false,
            isDefault   = false
        )
        userListDao.insertList(newList.toEntity())
        
        // Sincronizar a Firestore
        firestoreService.saveList(userId, newList.id, mapOf(
            "id" to newList.id,
            "userId" to newList.userId,
            "name" to newList.name,
            "description" to newList.description,
            "isPublic" to newList.isPublic,
            "isDefault" to newList.isDefault,
            "bookIds" to emptyList<String>()
        ))
        
        return newList
    }

    /** Solo borra listas no predeterminadas (el DAO tiene la cláusula isDefault = 0) */
    override suspend fun deleteList(listId: String) {
        userListDao.deleteList(listId)
    }

    override suspend fun addBookToList(userId: String, listId: String, bookId: String) {
        listBookDao.insertListBook(ListBookEntity(listId = listId, bookId = bookId, addedAt = System.currentTimeMillis()))
        
        // Sincronizar a Firestore (asumimos que la lista existe en Firestore o se creará fusionada)
        try {
            val list = userListDao.getListsByUserId(userId).find { it.id == listId }
            if (list != null) {
                firestoreService.addBookToList(userId, listId, bookId)
                
                // Determinar el tipo de acción si es una lista por defecto
                val actionType = when {
                    listId.endsWith("_read") -> "read"
                    listId.endsWith("_reading") -> "reading"
                    listId.endsWith("_want") -> "want"
                    listId.endsWith("_dnf") -> "dnf"
                    else -> "list_add"
                }
                firestoreService.logActivity(userId, actionType, bookId, mapOf("listName" to list.name))
                
                // Si es la lista de leídos, sincronizar contadores
                if (listId.endsWith("_read")) {
                    val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                    firestoreService.syncReadStats(userId, currentYear)
                }
            }
            
            // Backup the book details to Firestore
            val book = bookDao.getBookById(bookId)
            if (book != null) {
                firestoreService.saveBook(userId, bookId, mapOf(
                    "id" to book.id,
                    "title" to book.title,
                    "author" to book.author,
                    "year" to book.year.toString(),
                    "description" to book.description,
                    "genre" to book.genre,
                    "coverUrl" to book.coverUrl,
                    "rating" to book.rating
                ))
            }
        } catch (e: Exception) {
            // Ignorar errores de red temporales
        }
    }

    override suspend fun removeBookFromList(userId: String, listId: String, bookId: String) {
        listBookDao.removeBookFromList(listId, bookId)
        
        try {
            firestoreService.removeBookFromList(userId, listId, bookId)
            
            // Si es la lista de leídos, sincronizar contadores
            if (listId.endsWith("_read")) {
                val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                firestoreService.syncReadStats(userId, currentYear)
            }
        } catch (e: Exception) {
            // Ignorar errores de red temporales
        }
    }

    override suspend fun getBooksInList(listId: String): List<Book> {
        return listBookDao.getBooksByListId(listId).map { it.toDomain() }
    }

    override suspend fun isBookInList(listId: String, bookId: String): Boolean {
        return listBookDao.isBookInList(listId, bookId) > 0
    }

    override suspend fun getListsContainingBook(userId: String, bookId: String): List<UserList> {
        val listIds = listBookDao.getListIdsContainingBook(userId, bookId)
        return listIds.mapNotNull { listId ->
            userListDao.getListById(listId)?.toDomain()
        }
    }
}
