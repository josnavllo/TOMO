package com.example.proyecto_inter.domain.repository

import com.example.proyecto_inter.domain.model.Review

interface ReviewRepository {
    suspend fun getFeedReviews(): List<Review>
    suspend fun getReviewsForBook(bookId: String): List<Review>
    suspend fun getReviewsByUser(userId: String): List<Review>
    suspend fun getReviewByUserAndBook(userId: String, bookId: String): Review?
    suspend fun getReadBooksCountInYear(userId: String, year: Int): Int
    suspend fun getReadBooksInYear(userId: String, year: Int): List<com.example.proyecto_inter.domain.model.Book>
    suspend fun publishReview(review: Review)
    suspend fun deleteReview(id: String)
}