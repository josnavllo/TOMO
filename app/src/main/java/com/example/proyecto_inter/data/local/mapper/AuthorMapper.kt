package com.example.proyecto_inter.data.local.mapper

import com.example.proyecto_inter.data.local.entities.AuthorEntity
import com.example.proyecto_inter.domain.model.Author

fun AuthorEntity.toDomain(): Author {
    return Author(
        id = id,
        name = name,
        profileImageUrl = profileImageUrl,
        location = location,
        bio = bio,
        booksCount = booksCount,
        rating = rating,
        readersCount = readersCount,
        reviewsCount = reviewsCount
    )
}

fun Author.toEntity(): AuthorEntity {
    return AuthorEntity(
        id = id,
        name = name,
        profileImageUrl = profileImageUrl,
        location = location,
        bio = bio,
        booksCount = booksCount,
        rating = rating,
        readersCount = readersCount,
        reviewsCount = reviewsCount
    )
}
