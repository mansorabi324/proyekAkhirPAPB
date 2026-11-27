package com.example.satuhati.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.satuhati.domain.model.QuizResult

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey
    val resultId: String,
    val moduleId: String,
    val score: Int,
    val totalQuestions: Int,
    val correctCount: Int,
    val isPassed: Boolean,
    val achievementBadge: String,
    val recommendation: String,
    val completedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): QuizResult {
        return QuizResult(
            resultId = resultId,
            moduleId = moduleId,
            score = score,
            totalQuestions = totalQuestions,
            correctCount = correctCount,
            isPassed = isPassed,
            achievementBadge = achievementBadge,
            recommendation = recommendation,
            completedAt = completedAt
        )
    }

    companion object {
        fun fromDomain(domain: QuizResult): QuizResultEntity {
            return QuizResultEntity(
                resultId = domain.resultId.ifBlank { java.util.UUID.randomUUID().toString() },
                moduleId = domain.moduleId,
                score = domain.score,
                totalQuestions = domain.totalQuestions,
                correctCount = domain.correctCount,
                isPassed = domain.isPassed,
                achievementBadge = domain.achievementBadge,
                recommendation = domain.recommendation,
                completedAt = if (domain.completedAt > 0) domain.completedAt else System.currentTimeMillis()
            )
        }
    }
}
