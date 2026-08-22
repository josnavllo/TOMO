package com.example.proyecto_inter.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reviews_table",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["bookId"]),
        Index(value = ["userId"])
    ]
)
data class ReviewEntity(
    @PrimaryKey
    val id: String,
    val bookId: String,
    val userId: String,
    val rating: Float,          // 0.0 a 5.0 (con medias)
    val ratingMode: String,     // "stars" | "numeric" | "none"
    val ownsBook: Boolean,
    val reviewText: String,
    val hasSpoilers: Boolean,
    val startDate: Long?,
    val endDate: Long?,
    val publishDate: Long,
    val likesCount: Int
)
