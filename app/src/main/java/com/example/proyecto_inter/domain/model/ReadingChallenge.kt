package com.example.proyecto_inter.domain.model

data class ReadingChallenge(
    val id: String = "",
    val userId: String = "", // A quién pertenece este reto
    val year: Int = 2026,    // El año del reto
    val targetBooks: Int = 0, // Libros que se propone leer (ej. 50)
    val completedBooks: Int = 0 // Libros que ya ha leído (ej. 12)
)