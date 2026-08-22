package com.example.proyecto_inter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.proyecto_inter.data.local.entities.ReadingChallengeEntity

@Dao
interface ReadingChallengeDao {
    @Query("SELECT * FROM reading_challenges_table WHERE userId = :userId ORDER BY year DESC")
    suspend fun getAllByUserId(userId: String): List<ReadingChallengeEntity>

    @Query("SELECT * FROM reading_challenges_table WHERE userId = :userId AND year = :year LIMIT 1")
    suspend fun getChallengeByUserIdAndYear(userId: String, year: Int): ReadingChallengeEntity?

    @Query("SELECT * FROM reading_challenges_table WHERE userId = :userId AND year = :year LIMIT 1")
    fun getChallengeByUserIdAndYearFlow(userId: String, year: Int): kotlinx.coroutines.flow.Flow<ReadingChallengeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: ReadingChallengeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg challenges: ReadingChallengeEntity)

    @Query("DELETE FROM reading_challenges_table WHERE id = :id")
    suspend fun deleteChallenge(id: String)

    @Query("UPDATE reading_challenges_table SET completedBooks = :completed WHERE id = :id")
    suspend fun updateCompleted(id: String, completed: Int)
}
