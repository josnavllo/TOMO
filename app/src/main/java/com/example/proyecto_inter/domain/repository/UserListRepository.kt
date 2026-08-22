package com.example.proyecto_inter.domain.repository

import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.domain.model.UserList

interface UserListRepository {
    suspend fun getListsForUser(userId: String): List<UserList>
    suspend fun createList(userId: String, name: String, description: String = ""): UserList
    suspend fun deleteList(listId: String)
    suspend fun addBookToList(userId: String, listId: String, bookId: String)
    suspend fun removeBookFromList(userId: String, listId: String, bookId: String)
    suspend fun getBooksInList(listId: String): List<Book>
    suspend fun isBookInList(listId: String, bookId: String): Boolean
    suspend fun getListsContainingBook(userId: String, bookId: String): List<UserList>
    suspend fun seedDefaultListsIfNeeded(userId: String)
}
