package com.example.satuhati.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.satuhati.data.local.entity.QuizResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizResultDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertQuizResult(result: QuizResultEntity): Long

    @Query("SELECT * FROM quiz_results ORDER BY completedAt DESC")
    fun getAllQuizResults(): Flow<List<QuizResultEntity>>

    @Query("SELECT * FROM quiz_results WHERE moduleId = :moduleId ORDER BY completedAt DESC")
    fun getQuizResultsByModule(moduleId: String): Flow<List<QuizResultEntity>>

    @Query("SELECT * FROM quiz_results WHERE moduleId = :moduleId ORDER BY completedAt DESC LIMIT 1")
    fun getLatestResultByModule(moduleId: String): QuizResultEntity?

    @Query("SELECT * FROM quiz_results ORDER BY completedAt DESC LIMIT 1")
    fun getLatestQuizResult(): Flow<QuizResultEntity?>
}
