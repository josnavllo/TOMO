package com.example.proyecto_inter.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "authors_table")
data class AuthorEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val profileImageUrl: String,
    val location: String,
    val bio: String,
    val booksCount: Int,
    val rating: Double,
    val readersCount: String,
    val reviewsCount: String
)
