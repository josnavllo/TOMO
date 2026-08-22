package com.example.proyecto_inter.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "list_books_junction",
    primaryKeys = ["listId", "bookId"],
    foreignKeys = [
        ForeignKey(
            entity = UserListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["listId"]),
        Index(value = ["bookId"])
    ]
)
data class ListBookEntity(
    val listId: String,
    val bookId: String,
    val addedAt: Long = System.currentTimeMillis() // Timestamp de cuándo se añadió
)
