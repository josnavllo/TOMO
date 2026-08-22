package com.example.proyecto_inter.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GoogleBooksResponse(
    val items: List<VolumeItem>?
)

data class VolumeItem(
    val id: String,
    val volumeInfo: VolumeInfo
)

data class VolumeInfo(
    val title: String?,
    val authors: List<String>?,
    val publishedDate: String?,
    val description: String?,
    val categories: List<String>?,
    val imageLinks: ImageLinks?,
    val averageRating: Double?,
    val ratingsCount: Int?,
    val publisher: String?,
    val pageCount: Int?
)

data class ImageLinks(
    val thumbnail: String?,
    val smallThumbnail: String?
)
