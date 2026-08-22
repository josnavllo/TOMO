package com.example.proyecto_inter.data.remote.mapper

import com.example.proyecto_inter.data.local.entities.BookEntity
import com.example.proyecto_inter.data.remote.dto.VolumeItem
import java.util.UUID

fun VolumeItem.toEntity(): BookEntity {
    // Google suele mandar HTTP plano para las imágenes, pero Android bloquea HTTP plano.
    // Reemplazamos la url para forzar HTTPS si viene en HTTP.
    val thumbnailUrl = this.volumeInfo.imageLinks?.thumbnail?.replace("http:", "https:")

    // Extraer año de publicacion (a veces Google books devuelve solo el año o el timestamp YYYY-MM-DD)
    val publishedYear = this.volumeInfo.publishedDate?.take(4)?.toIntOrNull() ?: 0

    return BookEntity(
        id = this.id, // Google books ya proporciona un ID de volumen unico
        title = this.volumeInfo.title ?: "Título desconocido",
        author = this.volumeInfo.authors?.firstOrNull() ?: "Autor desconocido",
        year = publishedYear,
        description = this.volumeInfo.description ?: "",
        genre = this.volumeInfo.categories?.firstOrNull() ?: "General",
        coverUrl = thumbnailUrl ?: "",
        rating = this.volumeInfo.averageRating ?: 0.0,
        publisher = this.volumeInfo.publisher ?: "Editorial desconocida",
        pageCount = this.volumeInfo.pageCount ?: 0
    )
}

fun VolumeItem.toDomain(): com.example.proyecto_inter.domain.model.Book {
    val thumbnailUrl = this.volumeInfo.imageLinks?.thumbnail?.replace("http:", "https:")
    val publishedYear = this.volumeInfo.publishedDate?.take(4) ?: "0"
    
    return com.example.proyecto_inter.domain.model.Book(
        id = this.id,
        title = this.volumeInfo.title ?: "Título desconocido",
        author = this.volumeInfo.authors?.firstOrNull() ?: "Autor desconocido",
        year = publishedYear,
        description = this.volumeInfo.description ?: "",
        genre = this.volumeInfo.categories?.firstOrNull() ?: "General",
        coverUrl = thumbnailUrl ?: "",
        rating = this.volumeInfo.averageRating ?: 0.0,
        ratingsCount = this.volumeInfo.ratingsCount ?: 0,
        publisher = this.volumeInfo.publisher ?: "Editorial desconocida",
        pageCount = this.volumeInfo.pageCount ?: 0
    )
}
