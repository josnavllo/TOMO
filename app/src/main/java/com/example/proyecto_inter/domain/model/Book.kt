package com.example.proyecto_inter.domain.model

data class Book(
    val id: String = "",
    val title: String = "",
    val author: String = "",
    val year: String = "",
    val description: String = "",
    val genre: String = "",

    // Añadidos para que tu interfaz funcione:
    val coverUrl: String = "",
    val rating: Double = 0.0,
    val ratingsCount: Int = 0,
    
    // Info adicional
    val publisher: String = "",
    val pageCount: Int = 0
)