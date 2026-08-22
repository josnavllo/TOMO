package com.example.proyecto_inter.domain.repository

import com.example.proyecto_inter.domain.model.Book

interface BookRepository {
    // La palabra 'suspend' significa que esta función tarda un tiempo en ejecutarse
    // (porque va a internet o a la base de datos) y no debe bloquear la pantalla.

    suspend fun getTrendingBooks(): List<Book>

    suspend fun getBookById(id: String): Book?

    suspend fun searchBooks(query: String): List<Book>

    // Para la biblioteca del usuario
    suspend fun getBooksByUserList(listId: String): List<Book>
    // En BookRepository.kt (Interface)
    suspend fun create(book: Book) // <-- Añade esta línea a las que ya tienes
}