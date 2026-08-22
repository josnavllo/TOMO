package com.example.proyecto_inter.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.proyecto_inter.data.local.dao.*
import com.example.proyecto_inter.data.local.entities.*

@Database(
    entities = [
        BookEntity::class,
        UserEntity::class,
        AuthorEntity::class,
        ReviewEntity::class,
        UserListEntity::class,
        ReadingChallengeEntity::class,
        ListBookEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class TomoDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun userDao(): UserDao
    abstract fun authorDao(): AuthorDao
    abstract fun reviewDao(): ReviewDao
    abstract fun userListDao(): UserListDao
    abstract fun readingChallengeDao(): ReadingChallengeDao
    abstract fun listBookDao(): ListBookDao
}
