package com.example.proyecto_inter.data.local.mapper

import com.example.proyecto_inter.data.local.entities.ReviewEntity
import com.example.proyecto_inter.domain.model.Review

fun ReviewEntity.toDomain(): Review {
    return Review(
        id          = id,
        bookId      = bookId,
        userId      = userId,
        rating      = rating,
        ratingMode  = ratingMode,
        ownsBook    = ownsBook,
        reviewText  = reviewText,
        hasSpoilers = hasSpoilers,
        startDate   = startDate,
        endDate     = endDate,
        publishDate = publishDate,
        likesCount  = likesCount
    )
}

fun Review.toEntity(): ReviewEntity {
    return ReviewEntity(
        id          = id,
        bookId      = bookId,
        userId      = userId,
        rating      = rating,
        ratingMode  = ratingMode,
        ownsBook    = ownsBook,
        reviewText  = reviewText,
        hasSpoilers = hasSpoilers,
        startDate   = startDate,
        endDate     = endDate,
        publishDate = publishDate,
        likesCount  = likesCount
    )
}
