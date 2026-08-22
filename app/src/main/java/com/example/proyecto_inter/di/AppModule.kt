package com.example.proyecto_inter.di

import android.content.Context
import androidx.room.Room
import com.example.proyecto_inter.data.local.TomoDatabase
import com.example.proyecto_inter.data.local.dao.*
import com.example.proyecto_inter.data.remote.FirestoreService
import com.example.proyecto_inter.data.remote.GoogleBooksApiService
import com.example.proyecto_inter.data.repository.*
import com.example.proyecto_inter.domain.repository.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // 1. Firebase
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirestoreService(db: FirebaseFirestore): FirestoreService = FirestoreService(db)

    // 2. Base de Datos Room
    @Provides
    @Singleton
    fun provideTomoDatabase(@ApplicationContext context: Context): TomoDatabase {
        return Room.databaseBuilder(
            context,
            TomoDatabase::class.java,
            "narrativa_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    // 2. DAOs
    @Provides
    @Singleton
    fun provideBookDao(database: TomoDatabase): BookDao = database.bookDao()

    @Provides
    @Singleton
    fun provideUserDao(database: TomoDatabase): UserDao = database.userDao()

    @Provides
    @Singleton
    fun provideAuthorDao(database: TomoDatabase): AuthorDao = database.authorDao()

    @Provides
    @Singleton
    fun provideReviewDao(database: TomoDatabase): ReviewDao = database.reviewDao()

    @Provides
    @Singleton
    fun provideUserListDao(database: TomoDatabase): UserListDao = database.userListDao()

    @Provides
    @Singleton
    fun provideReadingChallengeDao(database: TomoDatabase): ReadingChallengeDao = database.readingChallengeDao()

    @Provides
    @Singleton
    fun provideListBookDao(database: TomoDatabase): ListBookDao = database.listBookDao()

    // 3. Red — OkHttpClient base con logging
    @Provides
    @Singleton
    @Named("baseClient")
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val retryInterceptor = okhttp3.Interceptor { chain ->
            val request = chain.request()
            var response = chain.proceed(request)
            var tryCount = 0
            while ((response.code == 503 || response.code == 429) && tryCount < 3) {
                tryCount++
                android.util.Log.w("Network", "HTTP ${response.code}. Reintentando ($tryCount/3)...")
                response.close()
                Thread.sleep((tryCount * 1000).toLong())
                response = chain.proceed(request)
            }
            response
        }
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(retryInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    // OkHttpClient dedicado para Wikipedia con User-Agent obligatorio
    @Provides
    @Singleton
    @Named("wikiClient")
    fun provideWikiOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val userAgentInterceptor = okhttp3.Interceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "TomoApp/1.0 (proyecto.intermodular@example.com)")
                .build()
            chain.proceed(request)
        }
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(userAgentInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    // 4. Retrofit apuntando a la URL base de Google Books
    @Provides
    @Singleton
    fun provideRetrofit(@Named("baseClient") okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://www.googleapis.com/books/v1/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // 5. Servicio de Google Books API
    @Provides
    @Singleton
    fun provideGoogleBooksApiService(retrofit: Retrofit): GoogleBooksApiService {
        return retrofit.create(GoogleBooksApiService::class.java)
    }

    // 6. Repositorios
    @Provides
    @Singleton
    fun provideBookRepository(
        bookDao: BookDao,
        listBookDao: ListBookDao,
        apiService: GoogleBooksApiService
    ): BookRepository {
        return BookRepositoryImpl(bookDao, listBookDao, apiService)
    }

    @Provides
    @Singleton
    fun provideAuthorRepository(
        authorDao: AuthorDao
    ): AuthorRepository {
        return AuthorRepositoryImpl(authorDao)
    }

    @Provides
    @Singleton
    fun provideUserRepository(
        userDao: UserDao,
        userListDao: UserListDao,
        readingChallengeDao: ReadingChallengeDao,
        listBookDao: ListBookDao,
        bookDao: BookDao,
        reviewDao: ReviewDao,
        firestoreService: FirestoreService,
        apiService: com.example.proyecto_inter.data.remote.GoogleBooksApiService
    ): UserRepository {
        return UserRepositoryImpl(userDao, userListDao, readingChallengeDao, listBookDao, bookDao, reviewDao, firestoreService, apiService)
    }

    @Provides
    @Singleton
    fun provideReviewRepository(
        reviewDao: ReviewDao,
        bookDao: BookDao,
        listBookDao: ListBookDao,
        userListDao: UserListDao,
        firestoreService: FirestoreService
    ): ReviewRepository {
        return ReviewRepositoryImpl(reviewDao, bookDao, listBookDao, userListDao, firestoreService)
    }

    @Provides
    @Singleton
    fun provideUserListRepository(
        userListDao: UserListDao,
        listBookDao: ListBookDao,
        bookDao: BookDao,
        firestoreService: FirestoreService
    ): UserListRepository {
        return UserListRepositoryImpl(userListDao, listBookDao, bookDao, firestoreService)
    }

}
