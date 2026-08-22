package com.example.proyecto_inter.data.local

import com.example.proyecto_inter.data.local.entities.BookEntity
import com.example.proyecto_inter.data.local.entities.UserEntity

// 1. El "Paquete" que contendrá todas nuestras listas de datos de prueba
data class TomoPayload(
    val books: List<BookEntity>,
    val users: List<UserEntity>
)

// 2. El generador de los datos
object SampleData {

    fun create(): TomoPayload {

        // --- LISTA DE LIBROS ---
        val books = listOf(
            BookEntity(
                id = "book_1",
                title = "Los Hermanos Karamazov",
                author = "Fiódor Dostoyevski",
                year = 1880,
                description = "Una apasionada novela filosófica ambientada en la Rusia del siglo XIX que profundiza en los debates éticos sobre Dios, el libre albedrío y la moralidad.",
                genre = "Ficción Filosófica",
                coverUrl = "", // Lo dejamos vacío por ahora (se verá el recuadro gris del diseño)
                rating = 4.8,
                publisher = "Ediciones Cátedra",
                pageCount = 824
            ),
            BookEntity(
                id = "book_2",
                title = "El Gran Gatsby",
                author = "F. Scott Fitzgerald",
                year = 1925,
                description = "La historia del misterioso millonario Jay Gatsby y su obsesión por la hermosa Daisy Buchanan.",
                genre = "Novela",
                coverUrl = "",
                rating = 4.2,
                publisher = "Scribner",
                pageCount = 218
            ),
            BookEntity(
                id = "book_3",
                title = "1984",
                author = "George Orwell",
                year = 1949,
                description = "Una novela política de ficción distópica que introdujo los conceptos del omnipresente Gran Hermano.",
                genre = "Ciencia Ficción",
                coverUrl = "",
                rating = 4.8,
                publisher = "Secker & Warburg",
                pageCount = 328
            ),
            BookEntity(
                id = "book_4",
                title = "Harry Potter y la piedra filosofal",
                author = "J.K. Rowling",
                year = 1997,
                description = "El primer libro de la famosa saga del joven mago.",
                genre = "Fantasía",
                coverUrl = "",
                rating = 4.8,
                publisher = "Bloomsbury",
                pageCount = 223
            )
        )

        // --- LISTA DE USUARIOS ---
        val users = listOf(
            UserEntity(
                id = "user_1",
                name = "Elena",
                username = "@elena_reads",
                bio = "Amante de la novela histórica y la ciencia ficción. Siempre con un libro en la mochila.",
                location = "Madrid, España",
                readBooksCount = 42,
                followersCount = 120,
                followingCount = 85
            )
        )

        // Devolvemos el paquete con todas las listas
        return TomoPayload(
            books = books,
            users = users
        )
    }
}
