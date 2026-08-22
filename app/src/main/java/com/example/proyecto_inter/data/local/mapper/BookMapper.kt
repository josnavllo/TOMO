package com.example.proyecto_inter.data.local.mapper

import com.example.proyecto_inter.data.local.entities.BookEntity
import com.example.proyecto_inter.domain.model.Book

// De Base de Datos (Entity) a Pantalla (Domain)
fun BookEntity.toDomain(): Book {
    return Book(
        id = id, // Texto a Texto (¡Sin tocar!)
        title = title,
        author = author,
        year = year.toString(), // Aquí sí: Número a Texto
        description = description,
        genre = genre,
        coverUrl = coverUrl,
        rating = rating,
        publisher = publisher,
        pageCount = pageCount
    )
}

// De Pantalla (Domain) a Base de Datos (Entity)
fun Book.toEntity(): BookEntity {
    return BookEntity(
        id = id, // Texto a Texto (¡Sin tocar!)
        title = title,
        author = author,
        year = year.toIntOrNull() ?: 0, // Aquí sí: Texto a Número
        description = description,
        genre = genre,
        coverUrl = coverUrl,
        rating = rating,
        publisher = publisher,
        pageCount = pageCount
    )
}