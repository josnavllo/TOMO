package com.example.proyecto_inter.data.repository

import com.example.proyecto_inter.data.local.dao.ListBookDao
import com.example.proyecto_inter.data.local.dao.ReviewDao
import com.example.proyecto_inter.data.local.dao.UserListDao
import com.example.proyecto_inter.data.local.entities.ListBookEntity
import com.example.proyecto_inter.data.local.mapper.toDomain
import com.example.proyecto_inter.data.local.mapper.toEntity
import com.example.proyecto_inter.data.remote.FirestoreService
import com.example.proyecto_inter.domain.model.Review
import com.example.proyecto_inter.domain.repository.ReviewRepository
import javax.inject.Inject

class ReviewRepositoryImpl @Inject constructor(
    private val reviewDao: ReviewDao,
    private val bookDao: com.example.proyecto_inter.data.local.dao.BookDao,
    private val listBookDao: ListBookDao,
    private val userListDao: UserListDao,
    private val firestoreService: FirestoreService
) : ReviewRepository {

    override suspend fun getFeedReviews(): List<Review> = emptyList()

    override suspend fun getReviewsForBook(bookId: String): List<Review> =
        reviewDao.getReviewsByBookId(bookId).map { it.toDomain() }

    override suspend fun getReviewsByUser(userId: String): List<Review> =
        reviewDao.getReviewsByUserId(userId).map { it.toDomain() }

    override suspend fun getReviewByUserAndBook(userId: String, bookId: String): Review? =
        reviewDao.getReviewByUserAndBook(userId, bookId)?.toDomain()

    override suspend fun getReadBooksCountInYear(userId: String, year: Int): Int {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(year, java.util.Calendar.JANUARY, 1, 0, 0, 0)
        val startOfYear = calendar.timeInMillis
        calendar.set(year, java.util.Calendar.DECEMBER, 31, 23, 59, 59)
        val endOfYear = calendar.timeInMillis
        return reviewDao.getReadBooksCountInYear(userId, startOfYear, endOfYear)
    }

    override suspend fun getReadBooksInYear(userId: String, year: Int): List<com.example.proyecto_inter.domain.model.Book> {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(year, java.util.Calendar.JANUARY, 1, 0, 0, 0)
        val startOfYear = calendar.timeInMillis
        calendar.set(year, java.util.Calendar.DECEMBER, 31, 23, 59, 59)
        val endOfYear = calendar.timeInMillis
        
        val reviews = reviewDao.getReadReviewsInYear(userId, startOfYear, endOfYear)
        return reviews.mapNotNull { review ->
            bookDao.getBookById(review.bookId)?.let {
                com.example.proyecto_inter.domain.model.Book(
                    id = it.id,
                    title = it.title,
                    author = it.author,
                    year = it.year.toString(),
                    description = it.description,
                    genre = it.genre,
                    coverUrl = it.coverUrl,
                    rating = it.rating
                )
            }
        }
    }

    override suspend fun publishReview(review: Review) {
        reviewDao.insertReview(review.toEntity())
        // Sincronizar con Firestore
        try {
            firestoreService.saveReview(review.userId, review.bookId, mapOf(
                "id"          to review.id,
                "rating"      to review.rating,
                "ratingMode"  to review.ratingMode,
                "ownsBook"    to review.ownsBook,
                "reviewText"  to review.reviewText,
                "hasSpoilers" to review.hasSpoilers,
                "startDate"   to review.startDate,
                "endDate"     to review.endDate,
                "publishDate" to review.publishDate
            ))
            
            // Backup the book details to Firestore
            val book = bookDao.getBookById(review.bookId)
            if (book != null) {
                firestoreService.saveBook(review.userId, review.bookId, mapOf(
                    "id" to book.id,
                    "title" to book.title,
                    "author" to book.author,
                    "year" to book.year.toString(),
                    "description" to book.description,
                    "genre" to book.genre,
                    "coverUrl" to book.coverUrl,
                    "rating" to book.rating
                ))
                
                firestoreService.logActivity(
                    userId = review.userId,
                    actionType = "review",
                    bookId = review.bookId,
                    extraData = mapOf(
                        "rating" to (review.rating ?: 0.0),
                        "reviewText" to (review.reviewText ?: ""),
                        "hasSpoilers" to review.hasSpoilers
                    )
                )
            }
        } catch (_: Exception) { /* offline — Room tiene la copia */ }
    }

    override suspend fun deleteReview(id: String) {
        reviewDao.deleteReview(id)
    }

    /**
     * Devuelve el timestamp de cuando se añadió el libro a la lista "Leyendo"
     * para rellenar automáticamente la fecha de inicio de lectura.
     */
    suspend fun getReadingStartDate(readingListId: String, bookId: String): Long? =
        listBookDao.getEntryForBookInList(readingListId, bookId)?.addedAt
}
