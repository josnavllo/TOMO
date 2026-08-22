package com.example.proyecto_inter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.proyecto_inter.data.local.entities.UserEntity

@Dao
interface UserDao {
    @Query("SELECT * FROM users_table WHERE id = :userId")
    suspend fun getUserById(userId: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users_table SET avatarUri = :uri WHERE id = :userId")
    suspend fun updateAvatarUri(userId: String, uri: String)

    @Query("SELECT COUNT(*) FROM users_table WHERE id = :userId")
    suspend fun existsUser(userId: String): Int
}