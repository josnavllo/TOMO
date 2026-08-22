package com.example.proyecto_inter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.proyecto_inter.data.local.entities.ReviewEntity

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews_table WHERE bookId = :bookId ORDER BY publishDate DESC")
    suspend fun getReviewsByBookId(bookId: String): List<ReviewEntity>

    @Query("SELECT * FROM reviews_table WHERE userId = :userId ORDER BY publishDate DESC")
    suspend fun getReviewsByUserId(userId: String): List<ReviewEntity>

    @Query("SELECT * FROM reviews_table WHERE userId = :userId AND bookId = :bookId LIMIT 1")
    suspend fun getReviewByUserAndBook(userId: String, bookId: String): ReviewEntity?

    @Query("SELECT COUNT(*) FROM reviews_table WHERE userId = :userId AND endDate >= :startOfYear AND endDate <= :endOfYear")
    suspend fun getReadBooksCountInYear(userId: String, startOfYear: Long, endOfYear: Long): Int

    @Query("SELECT * FROM reviews_table WHERE userId = :userId AND endDate >= :startOfYear AND endDate <= :endOfYear ORDER BY endDate DESC")
    suspend fun getReadReviewsInYear(userId: String, startOfYear: Long, endOfYear: Long): List<ReviewEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg reviews: ReviewEntity)

    @Query("DELETE FROM reviews_table WHERE id = :id")
    suspend fun deleteReview(id: String)
}
