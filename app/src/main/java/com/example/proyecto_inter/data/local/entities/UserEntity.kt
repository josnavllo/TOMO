package com.example.proyecto_inter.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users_table")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val username: String,
    val bio: String,
    val location: String,
    val readBooksCount: Int,
    val followersCount: Int,
    val followingCount: Int,
    val avatarUri: String = ""   // URI de la imagen de perfil (vacío = usar iniciales)
)