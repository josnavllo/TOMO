package com.example.proyecto_inter.domain.repository

import com.example.proyecto_inter.domain.model.Author
import com.example.proyecto_inter.domain.model.Book

interface AuthorRepository {
    // Obtener los datos del perfil del autor
    suspend fun getAuthorByName(name: String): Author?

    // Obtener la lista de libros que ha escrito para mostrarlos en su perfil
    suspend fun getBooksByAuthor(authorId: String): List<Book>

    // Acción del botón "+ Seguir"
    suspend fun followAuthor(authorId: String)

    // Comprobar si el usuario actual ya sigue a este autor (para cambiar el botón a "Siguiendo")
    suspend fun isAuthorFollowedByUser(authorId: String): Boolean
}