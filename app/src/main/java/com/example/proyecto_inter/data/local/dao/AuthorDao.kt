package com.example.proyecto_inter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.proyecto_inter.data.local.entities.AuthorEntity

@Dao
interface AuthorDao {
    @Query("SELECT * FROM authors_table")
    suspend fun getAllAuthors(): List<AuthorEntity>

    @Query("SELECT * FROM authors_table WHERE id = :authorId LIMIT 1")
    suspend fun getAuthorById(authorId: String): AuthorEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuthor(author: AuthorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg authors: AuthorEntity)

    @Query("SELECT * FROM authors_table WHERE name = :name LIMIT 1")
    suspend fun getAuthorByName(name: String): AuthorEntity?

    @Query("DELETE FROM authors_table")
    suspend fun clearAll()
}
