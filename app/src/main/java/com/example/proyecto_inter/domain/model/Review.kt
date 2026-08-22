package com.example.proyecto_inter.domain.model

data class Review(
    val id: String = "",
    val bookId: String = "",
    val userId: String = "",

    val rating: Float = 0f,         // 0.0 a 5.0 con medias (0.5, 1.0…)
    val ratingMode: String = "stars", // "stars" | "numeric" | "none"
    val ownsBook: Boolean = false,

    val reviewText: String = "",
    val hasSpoilers: Boolean = false,

    val startDate: Long? = null,
    val endDate: Long? = null,
    val publishDate: Long = System.currentTimeMillis(),

    val likesCount: Int = 0
)