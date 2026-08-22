package com.example.proyecto_inter.data.local.mapper

import com.example.proyecto_inter.data.local.entities.ReadingChallengeEntity
import com.example.proyecto_inter.domain.model.ReadingChallenge

fun ReadingChallengeEntity.toDomain(): ReadingChallenge {
    return ReadingChallenge(
        id = id,
        userId = userId,
        year = year,
        targetBooks = targetBooks,
        completedBooks = completedBooks
    )
}

fun ReadingChallenge.toEntity(): ReadingChallengeEntity {
    return ReadingChallengeEntity(
        id = id,
        userId = userId,
        year = year,
        targetBooks = targetBooks,
        completedBooks = completedBooks
    )
}
