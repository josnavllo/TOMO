package com.example.proyecto_inter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.proyecto_inter.data.local.entities.BookEntity
import com.example.proyecto_inter.data.local.entities.ListBookEntity

@Dao
interface ListBookDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListBook(listBook: ListBookEntity)

    @Query("DELETE FROM list_books_junction WHERE listId = :listId AND bookId = :bookId")
    suspend fun removeBookFromList(listId: String, bookId: String)

    @Query("""
        SELECT b.* FROM books_table b
        INNER JOIN list_books_junction lb ON b.id = lb.bookId
        WHERE lb.listId = :listId
    """)
    suspend fun getBooksByListId(listId: String): List<BookEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(vararg listBooks: ListBookEntity)

    @Query("SELECT COUNT(*) FROM list_books_junction WHERE listId = :listId AND bookId = :bookId")
    suspend fun isBookInList(listId: String, bookId: String): Int

    @Query("""
        SELECT lb.listId FROM list_books_junction lb
        INNER JOIN user_lists_table ul ON lb.listId = ul.id
        WHERE ul.userId = :userId AND lb.bookId = :bookId
    """)
    suspend fun getListIdsContainingBook(userId: String, bookId: String): List<String>

    @Query("SELECT * FROM list_books_junction WHERE listId = :listId AND bookId = :bookId LIMIT 1")
    suspend fun getEntryForBookInList(listId: String, bookId: String): ListBookEntity?

    @Query("DELETE FROM list_books_junction WHERE bookId = :bookId AND listId IN (:listIds)")
    suspend fun removeBookFromLists(bookId: String, listIds: List<String>)

    @Query("""
        SELECT lb.* FROM list_books_junction lb
        INNER JOIN user_lists_table ul ON lb.listId = ul.id
        WHERE ul.userId = :userId
    """)
    suspend fun getAllListBooksForUser(userId: String): List<ListBookEntity>
}
