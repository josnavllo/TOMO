package com.example.proyecto_inter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.proyecto_inter.data.local.entities.BookEntity

@Dao
interface BookDao {
    // Obtener todos los libros
    @Query("SELECT * FROM books_table")
    suspend fun getAllBooks(): List<BookEntity>

    // Obtener un libro por su ID
    @Query("SELECT * FROM books_table WHERE id = :bookId")
    suspend fun getBookById(bookId: String): BookEntity?

    // Insertar una lista de libros (Ideal para nuestro SampleData)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(books: List<BookEntity>)

// O, alternativamente, usando vararg:
// suspend fun insertAll(vararg books: BookEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: BookEntity)
}