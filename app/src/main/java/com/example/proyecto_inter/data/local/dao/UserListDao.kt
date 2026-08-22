package com.example.proyecto_inter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.proyecto_inter.data.local.entities.UserListEntity

@Dao
interface UserListDao {
    @Query("SELECT * FROM user_lists_table WHERE userId = :userId ORDER BY isDefault DESC, name ASC")
    suspend fun getListsByUserId(userId: String): List<UserListEntity>

    @Query("SELECT * FROM user_lists_table WHERE id = :listId LIMIT 1")
    suspend fun getListById(listId: String): UserListEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(userList: UserListEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg userLists: UserListEntity)

    @Query("DELETE FROM user_lists_table WHERE id = :listId AND isDefault = 0")
    suspend fun deleteList(listId: String)

    @Query("SELECT COUNT(*) FROM user_lists_table WHERE userId = :userId AND isDefault = 1")
    suspend fun countDefaultLists(userId: String): Int
}
