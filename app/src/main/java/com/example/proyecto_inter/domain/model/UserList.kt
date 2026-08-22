package com.example.proyecto_inter.domain.model

data class UserList(
    val id: String        = "",
    val userId: String    = "",
    val name: String      = "",
    val description: String = "",
    val isPublic: Boolean = true,
    val isDefault: Boolean = false,   // Listas del sistema (Leído, Leyendo, etc.)
    val bookIds: List<String> = emptyList()
)