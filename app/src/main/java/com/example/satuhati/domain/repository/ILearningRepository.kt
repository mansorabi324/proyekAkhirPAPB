package com.example.satuhati.domain.repository

import com.example.satuhati.domain.model.LearningModule
import com.example.satuhati.domain.model.ModuleReadingStatus
import com.example.satuhati.domain.model.PregnancyInfo
import com.example.satuhati.domain.model.QuizResult
import kotlinx.coroutines.flow.Flow

interface ILearningRepository {
    fun getModules(): Flow<List<LearningModule>>
    fun getModuleById(id: String): Flow<LearningModule?>
    suspend fun updateReadingStatus(id: String, status: ModuleReadingStatus)
    suspend fun markModuleAsRead(id: String)
    suspend fun saveQuizResult(result: QuizResult)
    fun getQuizResults(): Flow<List<QuizResult>>
    fun getQuizResultsForModule(moduleId: String): Flow<List<QuizResult>>
    fun getLatestQuizResult(): Flow<QuizResult?>
    fun getPregnancyInfo(coupleId: String?): Flow<PregnancyInfo>
    suspend fun saveHpht(coupleId: String, hphtMillis: Long)
}
