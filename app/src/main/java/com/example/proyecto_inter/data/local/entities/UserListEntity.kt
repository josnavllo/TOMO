package com.example.proyecto_inter.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla de listas de usuario.
 * Se eliminó la ForeignKey a UserEntity porque no tenemos autenticación real —
 * el userId es un identificador lógico, no una FK estricta de BD.
 * isDefault = true → lista del sistema que no puede eliminarse.
 */
@Entity(tableName = "user_lists_table")
data class UserListEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val name: String,
    val description: String,
    val isPublic: Boolean,
    val isDefault: Boolean = false
)
