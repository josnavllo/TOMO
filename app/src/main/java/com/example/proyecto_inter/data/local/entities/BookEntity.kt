package com.example.proyecto_inter.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books_table")
data class BookEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val author: String,
    val year: Int,
    val description: String,
    val genre: String,
    val coverUrl: String,
    val rating: Double,
    val publisher: String,
    val pageCount: Int
)