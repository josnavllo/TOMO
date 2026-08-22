package com.example.proyecto_inter.data.remote.dto

data class WikipediaResponse(
    val extract: String?,         // Aquí viene la biografía en texto plano
    val thumbnail: WikiThumbnail?, // Aquí viene el objeto que contiene la imagen
    val originalimage: WikiThumbnail? // Imagen original de mejor calidad
)

data class WikiThumbnail(
    val source: String?           // Aquí viene la URL final de la foto JPG/PNG
)

// DTOs para la API de búsqueda de MediaWiki (w/api.php)
data class WikiSearchApiResponse(
    val query: WikiSearchQuery?
)

data class WikiSearchQuery(
    val search: List<WikiSearchResult>?
)

data class WikiSearchResult(
    val title: String
)