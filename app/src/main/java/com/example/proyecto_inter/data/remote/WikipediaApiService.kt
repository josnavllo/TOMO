package com.example.proyecto_inter.data.remote

import com.example.proyecto_inter.data.remote.dto.WikiSearchApiResponse
import com.example.proyecto_inter.data.remote.dto.WikipediaResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface WikipediaApiService {
    // Búsqueda directa por título de artículo (requiere nombre exacto con guiones bajos)
    @GET("api/rest_v1/page/summary/{articleTitle}")
    suspend fun getAuthorSummary(
        @Path("articleTitle") articleTitle: String
    ): WikipediaResponse

    // Búsqueda de texto libre en Wikipedia — útil cuando el nombre del autor
    // no coincide exactamente con el título del artículo (ej: "AC Doyle" → "Arthur Conan Doyle")
    @GET("w/api.php?action=query&list=search&srlimit=1&format=json")
    suspend fun searchAuthor(
        @Query("srsearch") query: String
    ): WikiSearchApiResponse
}