package com.example.proyecto_inter.data.local.mapper

import com.example.proyecto_inter.data.local.entities.UserEntity
import com.example.proyecto_inter.domain.model.User

fun UserEntity.toDomain(): User {
    return User(
        id = id,
        name = name,
        username = username,
        bio = bio,
        location = location,
        profileImageUrl = avatarUri,
        readBooksCount = readBooksCount,
        followersCount = followersCount,
        followingCount = followingCount
    )
}

fun User.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        name = name,
        username = username,
        bio = bio,
        location = location,
        readBooksCount = readBooksCount,
        followersCount = followersCount,
        followingCount = followingCount
    )
}
