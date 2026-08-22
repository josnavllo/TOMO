package com.example.proyecto_inter.data.local.mapper

import com.example.proyecto_inter.data.local.entities.UserListEntity
import com.example.proyecto_inter.domain.model.UserList

fun UserListEntity.toDomain(bookIds: List<String> = emptyList()): UserList {
    return UserList(
        id          = id,
        userId      = userId,
        name        = name,
        description = description,
        isPublic    = isPublic,
        isDefault   = isDefault,
        bookIds     = bookIds
    )
}

fun UserList.toEntity(): UserListEntity {
    return UserListEntity(
        id          = id,
        userId      = userId,
        name        = name,
        description = description,
        isPublic    = isPublic,
        isDefault   = isDefault
    )
}
