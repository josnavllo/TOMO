package com.example.proyecto_inter.data.repository

import com.example.proyecto_inter.data.local.dao.AuthorDao
import com.example.proyecto_inter.data.local.entities.AuthorEntity
import com.example.proyecto_inter.data.local.mapper.toDomain
import com.example.proyecto_inter.domain.model.Author
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.domain.repository.AuthorRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID
import javax.inject.Inject

class AuthorRepositoryImpl @Inject constructor(
    private val authorDao: AuthorDao
) : AuthorRepository {

    companion object {
        private const val TAG = "AuthorRepo"
        private const val WIKI = "https://es.wikipedia.org"
        private const val UA   = "TomoApp/1.0 (android;educational)"
        private const val TO   = 15_000
    }

    override suspend fun getAuthorByName(name: String): Author = withContext(Dispatchers.IO) {

        // ─── 1. ESTRATEGIA CACHÉ-FIRST (Single Source of Truth) ─────────────
        val cachedAuthor = authorDao.getAuthorByName(name)

        if (cachedAuthor != null && cachedAuthor.location != "Desconocida") {
            android.util.Log.d(TAG, "Cargado desde Room: '$name'")
            return@withContext cachedAuthor.toDomain()
        }

        // ── 2. FALLA LA CACHÉ -> CONSULTA A LA RED (WIKIPEDIA) ──
        var bio   = "Biografía pendiente de resolución desde proveedor externo."
        var image = ""
        var location = "Desconocida"

        // Intento A: Búsqueda directa por título exacto
        val direct = getSummary(name.replace(" ", "_"))
        if (direct != null) {
            bio   = direct.first
            image = direct.second
            location = direct.third
            android.util.Log.d(TAG, "Directo OK '$name' -> img=$image")
        } else {
            // Intento B: Búsqueda por texto libre si el título exacto falla
            val title = searchTitle(name)
            if (title != null) {
                val found = getSummary(title.replace(" ", "_"))
                if (found != null) {
                    bio = found.first
                    image = found.second
                    location = found.third
                    android.util.Log.d(TAG, "Search OK '$title' -> img=$image")
                }
            }
        }

        // Saneamiento de seguridad para Coil (HTTP a HTTPS)
        if (image.startsWith("http://")) {
            image = image.replace("http://", "https://")
        }

        // ─── 3. PERSISTENCIA EN CACHÉ ───────────────────────────────────────
        android.util.Log.d(TAG, "Guardando nuevo autor '$name' con image='$image'")

        val entity = AuthorEntity(
            id = UUID.randomUUID().toString(),
            name = name,
            profileImageUrl = image,
            location = location,
            bio = bio,
            booksCount = 0,
            rating = 0.0,
            readersCount = "0",
            reviewsCount = "0"
        )

        authorDao.insertAuthor(entity)
        entity.toDomain()
    }

    private fun getSummary(title: String): Triple<String, String, String>? {
        val url = "$WIKI/api/rest_v1/page/summary/$title"
        return try {
            val c = (URL(url).openConnection() as HttpURLConnection).apply {
                setRequestProperty("User-Agent", UA)
                setRequestProperty("Accept", "application/json")
                connectTimeout = TO; readTimeout = TO; requestMethod = "GET"
            }
            c.connect()
            if (c.responseCode != 200) { c.disconnect(); return null }
            val body = c.inputStream.bufferedReader(Charsets.UTF_8).readText().also { c.disconnect() }
            val j   = JSONObject(body)
            val ext = j.optString("extract").takeIf { it.isNotBlank() } ?: return null
            val desc = j.optString("description", "Desconocido").takeIf { it.isNotBlank() }?.replaceFirstChar { it.uppercase() } ?: "Desconocido"

            // Excelente lógica de fallback: Prioriza imagen original, si no, usa el thumbnail
            val img = j.optJSONObject("originalimage")?.optString("source", "").orEmpty()
                .ifBlank { j.optJSONObject("thumbnail")?.optString("source", "").orEmpty() }

            Triple(ext, img, desc)
        } catch (e: Exception) {
            android.util.Log.e(TAG, "getSummary EX $title: ${e.javaClass.simpleName}: ${e.message}")
            null
        }
    }

    private fun searchTitle(q: String): String? {
        val url = "$WIKI/w/api.php?action=query&list=search&srlimit=1&format=json&srsearch=${URLEncoder.encode(q,"UTF-8")}"
        return try {
            val c = (URL(url).openConnection() as HttpURLConnection).apply {
                setRequestProperty("User-Agent", UA)
                connectTimeout = TO; readTimeout = TO; requestMethod = "GET"
            }
            c.connect()
            if (c.responseCode != 200) { c.disconnect(); return null }
            val body = c.inputStream.bufferedReader(Charsets.UTF_8).readText().also { c.disconnect() }

            JSONObject(body).optJSONObject("query")?.optJSONArray("search")
                ?.takeIf { it.length() > 0 }?.getJSONObject(0)?.optString("title")
                ?.takeIf { it.isNotBlank() }

        } catch (e: Exception) {
            android.util.Log.e(TAG, "searchTitle EX $q: ${e.message}"); null
        }
    }

    override suspend fun getBooksByAuthor(authorId: String): List<Book> = emptyList()
    override suspend fun followAuthor(authorId: String) {}
    override suspend fun isAuthorFollowedByUser(authorId: String): Boolean = false
}
