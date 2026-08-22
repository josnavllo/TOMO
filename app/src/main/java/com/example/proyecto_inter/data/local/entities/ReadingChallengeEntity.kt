package com.example.proyecto_inter.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * FK eliminada por el mismo motivo que UserListEntity:
 * no hay autenticación real, el userId es un id lógico.
 */
@Entity(tableName = "reading_challenges_table")
data class ReadingChallengeEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val year: Int,
    val targetBooks: Int,
    val completedBooks: Int
)
