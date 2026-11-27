package com.example.satuhati.data.remote.service

import com.example.satuhati.domain.model.ModuleReadingStatus
import com.example.satuhati.domain.model.QuizResult
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class ModuleProgressRecord(
    val moduleId: String,
    val isRead: Boolean,
    val readingStatus: ModuleReadingStatus,
    val lastReadAt: Long?
)

class FirestoreLearningService(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private fun progressCollection(userId: String) =
        firestore.collection("users").document(userId).collection("learning_progress")

    private fun quizResultsCollection(userId: String) =
        firestore.collection("users").document(userId).collection("quiz_results")

    fun observeModuleProgress(userId: String): Flow<Map<String, ModuleProgressRecord>> = callbackFlow {
        val listener: ListenerRegistration = progressCollection(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                val progressMap = snapshot?.documents
                    ?.associate { doc ->
                        val moduleId = doc.getString("moduleId") ?: doc.id
                        val isRead = doc.getBoolean("isRead") == true
                        val status = when (doc.getString("readingStatus")) {
                            ModuleReadingStatus.COMPLETED.name -> ModuleReadingStatus.COMPLETED
                            ModuleReadingStatus.READING.name -> ModuleReadingStatus.READING
                            else -> if (isRead) ModuleReadingStatus.COMPLETED else ModuleReadingStatus.NOT_STARTED
                        }
                        val lastReadAt = doc.getLong("lastReadAt") ?: doc.getLong("updatedAt")
                        moduleId to ModuleProgressRecord(
                            moduleId = moduleId,
                            isRead = status == ModuleReadingStatus.COMPLETED,
                            readingStatus = status,
                            lastReadAt = lastReadAt
                        )
                    }
                    ?: emptyMap()
                trySend(progressMap)
            }
        awaitClose { listener.remove() }
    }

    fun observeQuizResults(userId: String): Flow<List<QuizResult>> = callbackFlow {
        val listener: ListenerRegistration = quizResultsCollection(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                val results = snapshot?.documents
                    ?.mapNotNull { doc ->
                        doc.data?.let { data -> quizResultFromMap(data, fallbackId = doc.id) }
                    }
                    ?.sortedByDescending { it.completedAt }
                    ?: emptyList()
                trySend(results)
            }
        awaitClose { listener.remove() }
    }

    suspend fun updateReadingStatus(userId: String, moduleId: String, status: ModuleReadingStatus) {
        val now = System.currentTimeMillis()
        val data = hashMapOf<String, Any>(
            "moduleId" to moduleId,
            "isRead" to (status == ModuleReadingStatus.COMPLETED),
            "readingStatus" to status.name,
            "lastReadAt" to now,
            "updatedAt" to now
        )
        progressCollection(userId).document(moduleId).set(data, SetOptions.merge()).await()
    }

    suspend fun markModuleAsRead(userId: String, moduleId: String) {
        updateReadingStatus(userId, moduleId, ModuleReadingStatus.COMPLETED)
    }

    suspend fun saveQuizResult(userId: String, result: QuizResult) {
        val now = System.currentTimeMillis()
        val resultId = result.resultId.ifBlank { UUID.randomUUID().toString() }
        val completedAt = if (result.completedAt > 0L) result.completedAt else now
        val normalized = result.copy(resultId = resultId, completedAt = completedAt)

        quizResultsCollection(userId)
            .document(resultId)
            .set(quizResultToMap(normalized), SetOptions.merge())
            .await()

        val progressData = hashMapOf<String, Any>(
            "moduleId" to normalized.moduleId,
            "isRead" to true,
            "readingStatus" to ModuleReadingStatus.COMPLETED.name,
            "lastReadAt" to completedAt,
            "score" to normalized.score,
            "totalQuestions" to normalized.totalQuestions,
            "correctCount" to normalized.correctCount,
            "isPassed" to normalized.isPassed,
            "achievementBadge" to normalized.achievementBadge,
            "recommendation" to normalized.recommendation,
            "updatedAt" to now
        )
        progressCollection(userId)
            .document(normalized.moduleId)
            .set(progressData, SetOptions.merge())
            .await()
    }

    companion object {
        fun quizResultToMap(result: QuizResult): Map<String, Any> {
            val resultId = result.resultId.ifBlank { UUID.randomUUID().toString() }
            val completedAt = if (result.completedAt > 0L) result.completedAt else System.currentTimeMillis()
            return hashMapOf(
                "resultId" to resultId,
                "moduleId" to result.moduleId,
                "score" to result.score,
                "totalQuestions" to result.totalQuestions,
                "correctCount" to result.correctCount,
                "isPassed" to result.isPassed,
                "achievementBadge" to result.achievementBadge,
                "recommendation" to result.recommendation,
                "completedAt" to completedAt
            )
        }

        fun quizResultFromMap(data: Map<String, Any?>, fallbackId: String = ""): QuizResult {
            return QuizResult(
                resultId = (data["resultId"] as? String)?.ifBlank { fallbackId } ?: fallbackId,
                moduleId = (data["moduleId"] as? String) ?: "",
                score = (data["score"] as? Number)?.toInt() ?: 0,
                totalQuestions = (data["totalQuestions"] as? Number)?.toInt() ?: 0,
                correctCount = (data["correctCount"] as? Number)?.toInt() ?: 0,
                isPassed = (data["isPassed"] as? Boolean) ?: false,
                achievementBadge = (data["achievementBadge"] as? String) ?: "Ayah/Bunda Siaga",
                recommendation = (data["recommendation"] as? String) ?: "",
                completedAt = (data["completedAt"] as? Number)?.toLong() ?: 0L
            )
        }
    }
}
