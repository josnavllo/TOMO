package com.example.proyecto_inter.domain.model

data class Notification(
    val id: String = "",
    val type: String = "", // "like" or "follow"
    val fromUserId: String = "",
    val fromUserName: String = "",
    val fromUserAvatarUrl: String = "",
    val postId: String = "", // Optional, only for "like"
    val timestamp: Long = 0L,
    val isRead: Boolean = false
)
