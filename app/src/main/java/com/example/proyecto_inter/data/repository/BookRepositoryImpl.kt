package com.example.proyecto_inter.data.repository

import com.example.proyecto_inter.data.local.dao.BookDao
import com.example.proyecto_inter.data.local.dao.ListBookDao
import com.example.proyecto_inter.data.local.mapper.toDomain
import com.example.proyecto_inter.data.local.mapper.toEntity
import com.example.proyecto_inter.data.remote.GoogleBooksApiService
import com.example.proyecto_inter.data.remote.mapper.toEntity
import com.example.proyecto_inter.data.remote.mapper.toDomain
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.domain.repository.BookRepository
import javax.inject.Inject

/**
 * Implementación cache-first del repositorio de libros.
 * Gestiona la sincronización y resolución de conflictos entre la fuente de datos local (Room)
 * y el proveedor externo (Google Books API).
 */
class BookRepositoryImpl @Inject constructor(
    private val bookDao: BookDao,
    private val listBookDao: ListBookDao,
    private val apiService: GoogleBooksApiService
) : BookRepository {

    override suspend fun getTrendingBooks(): List<Book> {
        // Interrogación inicial a la caché local para soporte offline.
        val cached = bookDao.getAllBooks()
        if (cached.isNotEmpty()) {
            return cached.map { it.toDomain() }.shuffled().take(20)
        }

        // Consultas reales que reflejan tendencias actuales en Google Books
        val trendingQueries = listOf(
            "bestseller 2024",
            "subject:fiction bestseller",
            "premio planeta 2024",
            "novela mas vendida 2024",
            "subject:thriller",
            "subject:mystery bestseller"
        )
        val selectedQuery = trendingQueries.random()

        return try {
            // Petición a la red (Data Transfer Objects).
            val response = apiService.searchBooks(
                query = selectedQuery,
                orderBy = "relevance",
                maxResults = 20
            )

            // Mapeo de DTOs a entidades de base de datos.
            val entities = response.items?.map { it.toEntity() } ?: emptyList()

            // Persistencia local (Single Source of Truth) mediante inserción en lote.
            if (entities.isNotEmpty()) {
                bookDao.insertAll(entities)
            }

            // Retorno del modelo de dominio a la capa de presentación.
            entities.map { it.toDomain() }

        } catch (e: Exception) {
            // Registro del trazado de excepciones de red o parseo.
            android.util.Log.e("BookRepo", "Error de sincronización en getTrendingBooks: ${e.message}", e)
            emptyList()
        }
    }

    override suspend fun getBookById(id: String): Book? {
        // Resolución primaria desde la caché local.
        val cached = bookDao.getBookById(id)
        if (cached != null) return cached.toDomain()

        // Falla de caché (Cache miss). Ejecución de petición a la API.
        return try {
            val response = apiService.searchBooks(query = id, maxResults = 1)
            val item = response.items?.firstOrNull() ?: return null
            val entity = item.toEntity()

            // Conversión a colección de un solo elemento para satisfacer la firma de inserción en lote del DAO.
            bookDao.insertAll(listOf(entity))
            entity.toDomain()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun searchBooks(query: String): List<Book> {
        // Ejecución de búsqueda delegada exclusivamente al servicio remoto para evitar resultados desactualizados.
        // La propagación de excepciones se delega a las capas superiores.
        val response = apiService.searchBooks(query = query)
        val entities = response.items?.map { it.toEntity() } ?: emptyList()
        val domainBooks = response.items?.map { it.toDomain() } ?: emptyList()

        // Sincronización en caché local mediante transacción por lotes, eliminando el overhead del bucle forEach.
        if (entities.isNotEmpty()) {
            bookDao.insertAll(entities)
        }

        return domainBooks
    }

    override suspend fun getBooksByUserList(listId: String): List<Book> {
        // Resolución determinista desde el almacenamiento relacional local.
        val entities = listBookDao.getBooksByListId(listId)
        return entities.map { it.toDomain() }
    }

    override suspend fun create(book: Book) {
        val entity = book.toEntity()
        // Encapsulación de la entidad individual para inyección en el DAO.
        bookDao.insertAll(listOf(entity))
    }
}