package com.example.proyecto_inter.domain.repository

import com.example.proyecto_inter.domain.model.ReadingChallenge
import com.example.proyecto_inter.domain.model.User
import com.example.proyecto_inter.domain.model.UserList

interface UserRepository {
    suspend fun getUserProfile(userId: String): User?

    suspend fun getReadingChallenge(userId: String): ReadingChallenge?

    suspend fun getUserLists(userId: String): List<UserList>
    suspend fun followUser(followerId: String, followingId: String)
    suspend fun unfollowUser(followerId: String, followingId: String)
    suspend fun isFollowing(followerId: String, followingId: String): Boolean
    suspend fun getFollowing(userId: String): List<String>
    suspend fun searchUsers(query: String): List<User>
    suspend fun syncUserData(userId: String)
}