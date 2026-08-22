package com.example.proyecto_inter.domain.model

data class User(
    val id: String = "",
    val name: String = "",
    val username: String = "",
    val bio: String = "",
    val location: String = "",
    val profileImageUrl: String = "", // URL de la foto de perfil

    // Estadísticas del perfil
    val readBooksCount: Int = 0,
    val followersCount: Int = 0,
    val followingCount: Int = 0,

    // Reto de lectura (ej. 24 de 50)
    val readingChallengeCurrent: Int = 0,
    val readingChallengeTotal: Int = 0
)