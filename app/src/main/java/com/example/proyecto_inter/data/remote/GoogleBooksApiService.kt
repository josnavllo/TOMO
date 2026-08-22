package com.example.proyecto_inter.data.remote

import com.example.proyecto_inter.BuildConfig
import com.example.proyecto_inter.data.remote.dto.GoogleBooksResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface GoogleBooksApiService {

    @GET("volumes")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("maxResults") maxResults: Int = 20,
        @Query("langRestrict") langRestrict: String = "es", // Priorizamos español de forma nativa en la API
        @Query("hl") hl: String = "es", // Solicita traducción de metadatos (como sinopsis) al español
        @Query("printType") printType: String = "books",
        @Query("orderBy") orderBy: String = "relevance",
        @Query("key") apiKey: String = BuildConfig.GOOGLE_BOOKS_API_KEY
    ): GoogleBooksResponse

    @GET("volumes/{id}")
    suspend fun getBookById(
        @retrofit2.http.Path("id") id: String,
        @Query("hl") hl: String = "es",
        @Query("key") apiKey: String = BuildConfig.GOOGLE_BOOKS_API_KEY
    ): com.example.proyecto_inter.data.remote.dto.VolumeItem
}
