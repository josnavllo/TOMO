package com.example.proyecto_inter.domain.model

data class Author(
    val id: String = "",
    val name: String = "",
    val profileImageUrl: String = "",
    val location: String = "",    // Ej: "Reino Unido"
    val bio: String = "",         // Biografía completa

    // Estadísticas
    val booksCount: Int = 0,      // Ej: 120 Obras
    val rating: Double = 0.0,     // Ej: 4.8
    val readersCount: String = "", // Ej: "2.1M" (Lo ponemos como String para formatearlo fácil, o Int si prefieres calcularlo)
    val reviewsCount: String = ""  // Ej: "15.4k"
)