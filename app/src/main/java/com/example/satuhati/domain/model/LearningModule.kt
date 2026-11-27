package com.example.satuhati.domain.model

enum class ModuleReadingStatus {
    NOT_STARTED,
    READING,
    COMPLETED
}

data class LearningModule(
    val id: String = "",
    val trimester: Int = 1, // 1: Trimester 1, 2: Trimester 2, 3: Trimester 3, 4: Pasca Salin
    val title: String = "",
    val summary: String = "",
    val estimatedMinutes: Int = 5,
    val heroImageUrl: String? = null,
    val contentSections: List<String> = emptyList(),
    val husbandTips: String = "",
    val isRead: Boolean = false,
    val readingStatus: ModuleReadingStatus = ModuleReadingStatus.NOT_STARTED,
    val lastReadAt: Long? = null,
    val questions: List<QuizQuestion> = emptyList(),
    val latestScore: Int? = null,
    val isQuizPassed: Boolean? = null
)
