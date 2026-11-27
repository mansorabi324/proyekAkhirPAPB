package com.example.satuhati.presentation.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.satuhati.domain.model.LearningModule
import com.example.satuhati.domain.model.ModuleReadingStatus
import com.example.satuhati.domain.model.PregnancyInfo
import com.example.satuhati.domain.model.QuizResult
import com.example.satuhati.domain.repository.ILearningRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.UUID

data class LearningUiState(
    val modules: List<LearningModule> = emptyList(),
    val selectedTrimester: Int = 1,
    val selectedModule: LearningModule? = null,
    val pregnancyInfo: PregnancyInfo = PregnancyInfo(),
    val quizResults: List<QuizResult> = emptyList(),
    val latestQuizResult: QuizResult? = null,
    // Calculated Progress & Evaluation Metrics
    val totalModulesCount: Int = 0,
    val completedModulesCount: Int = 0,
    val readingModulesCount: Int = 0,
    val unstartedModulesCount: Int = 0,
    val progressPercentage: Int = 0,
    val quizzesTakenCount: Int = 0,
    val latestQuizScore: Int? = null,
    val averageQuizScore: Double? = null,
    val nextRecommendedModule: LearningModule? = null,
    // Active Quiz state
    val currentQuestionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isFeedbackExpanded: Boolean = false,
    val correctCount: Int = 0,
    val quizResult: QuizResult? = null,
    val isSubmittingQuiz: Boolean = false,
    // HPHT setup dialog state
    val showHphtDialog: Boolean = false
)

class LearningViewModel(
    private val learningRepository: ILearningRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LearningUiState())
    val uiState: StateFlow<LearningUiState> = _uiState.asStateFlow()

    private var hasAutoSelectedTrimesterFromPregnancy = false
    private var currentCoupleId: String? = null
    private var pregnancyInfoJob: Job? = null

    init {
        observeModules()
        observeQuizResults()
        observeLatestQuizResult()
        loadPregnancyInfo(null)
    }

    fun setCoupleId(coupleId: String?) {
        if (currentCoupleId != coupleId) {
            hasAutoSelectedTrimesterFromPregnancy = false
        }
        currentCoupleId = coupleId
        loadPregnancyInfo(coupleId)
    }

    private fun observeModules() {
        learningRepository.getModules()
            .onEach { list ->
                val total = list.size
                val completed = list.count { it.readingStatus == ModuleReadingStatus.COMPLETED || it.isRead }
                val reading = list.count { it.readingStatus == ModuleReadingStatus.READING && !it.isRead }
                val unstarted = total - completed - reading
                val percentage = if (total > 0) ((completed * 100) / total) else 0

                val targetTrimester = _uiState.value.selectedTrimester
                val nextRec = list.firstOrNull { it.trimester == targetTrimester && !it.isRead }
                    ?: list.firstOrNull { !it.isRead }
                    ?: list.firstOrNull()

                _uiState.value = _uiState.value.copy(
                    modules = list,
                    totalModulesCount = total,
                    completedModulesCount = completed,
                    readingModulesCount = reading,
                    unstartedModulesCount = unstarted,
                    progressPercentage = percentage,
                    nextRecommendedModule = nextRec,
                    selectedModule = list.find { it.id == _uiState.value.selectedModule?.id } ?: _uiState.value.selectedModule
                )
            }
            .launchIn(viewModelScope)
    }

    private fun observeQuizResults() {
        learningRepository.getQuizResults()
            .onEach { results ->
                val distinctQuizCount = results.map { it.moduleId }.distinct().size
                val avgScore = if (results.isNotEmpty()) {
                    results.map { it.score }.average()
                } else null

                _uiState.value = _uiState.value.copy(
                    quizResults = results,
                    quizzesTakenCount = distinctQuizCount,
                    averageQuizScore = avgScore
                )
            }
            .launchIn(viewModelScope)
    }

    private fun observeLatestQuizResult() {
        learningRepository.getLatestQuizResult()
            .onEach { latest ->
                _uiState.value = _uiState.value.copy(
                    latestQuizResult = latest,
                    latestQuizScore = latest?.score
                )
            }
            .launchIn(viewModelScope)
    }

    fun loadPregnancyInfo(coupleId: String?) {
        pregnancyInfoJob?.cancel()
        pregnancyInfoJob = learningRepository.getPregnancyInfo(coupleId)
            .onEach { pInfo ->
                val shouldUpdateSelectedTrimester = !hasAutoSelectedTrimesterFromPregnancy && pInfo.hasPregnancyData && pInfo.currentTrimester != null
                if (shouldUpdateSelectedTrimester) {
                    hasAutoSelectedTrimesterFromPregnancy = true
                    _uiState.value = _uiState.value.copy(
                        pregnancyInfo = pInfo,
                        selectedTrimester = pInfo.currentTrimester ?: _uiState.value.selectedTrimester
                    )
                } else {
                    _uiState.value = _uiState.value.copy(pregnancyInfo = pInfo)
                }
            }
            .launchIn(viewModelScope)
    }

    fun selectTrimester(trimester: Int) {
        val list = _uiState.value.modules
        val nextRec = list.firstOrNull { it.trimester == trimester && !it.isRead }
            ?: list.firstOrNull { it.trimester == trimester }
            ?: _uiState.value.nextRecommendedModule

        _uiState.value = _uiState.value.copy(
            selectedTrimester = trimester,
            nextRecommendedModule = nextRec
        )
    }

    fun selectModule(module: LearningModule) {
        _uiState.value = _uiState.value.copy(
            selectedModule = module,
            currentQuestionIndex = 0,
            selectedOptionIndex = null,
            isFeedbackExpanded = false,
            correctCount = 0,
            quizResult = null,
            isSubmittingQuiz = false
        )

        // If module is NOT_STARTED, mark as READING
        if (module.readingStatus == ModuleReadingStatus.NOT_STARTED && !module.isRead) {
            viewModelScope.launch {
                learningRepository.updateReadingStatus(module.id, ModuleReadingStatus.READING)
            }
        }
    }

    fun markCurrentModuleAsRead() {
        val mod = _uiState.value.selectedModule ?: return
        viewModelScope.launch {
            learningRepository.updateReadingStatus(mod.id, ModuleReadingStatus.COMPLETED)
        }
    }

    fun markModuleCompleted(moduleId: String) {
        viewModelScope.launch {
            learningRepository.updateReadingStatus(moduleId, ModuleReadingStatus.COMPLETED)
        }
    }

    fun selectQuizOption(optionIndex: Int) {
        val currentMod = _uiState.value.selectedModule ?: return
        val currentQ = currentMod.questions.getOrNull(_uiState.value.currentQuestionIndex) ?: return

        // Prevent selecting another option if already answered current question
        if (_uiState.value.selectedOptionIndex != null) return

        val isCorrect = optionIndex == currentQ.correctOptionIndex
        val updatedCorrectCount = if (isCorrect) _uiState.value.correctCount + 1 else _uiState.value.correctCount

        _uiState.value = _uiState.value.copy(
            selectedOptionIndex = optionIndex,
            isFeedbackExpanded = true,
            correctCount = updatedCorrectCount
        )
    }

    fun nextQuestion() {
        val currentMod = _uiState.value.selectedModule ?: return
        val nextIdx = _uiState.value.currentQuestionIndex + 1

        if (nextIdx < currentMod.questions.size) {
            _uiState.value = _uiState.value.copy(
                currentQuestionIndex = nextIdx,
                selectedOptionIndex = null,
                isFeedbackExpanded = false
            )
        } else {
            // Guard against duplicate submission (e.g. recomposition or double clicks)
            if (_uiState.value.isSubmittingQuiz || _uiState.value.quizResult != null) return

            _uiState.value = _uiState.value.copy(isSubmittingQuiz = true)

            // Evaluate Quiz
            val total = currentMod.questions.size
            val correct = _uiState.value.correctCount
            val score = if (total > 0) (correct * 100) / total else 0
            val isPassed = score >= 70

            val result = QuizResult(
                resultId = UUID.randomUUID().toString(),
                moduleId = currentMod.id,
                score = score,
                totalQuestions = total,
                correctCount = correct,
                isPassed = isPassed,
                achievementBadge = if (isPassed) "Orang Tua Siaga & Tanggap" else "Perlu Penguatan Materi",
                recommendation = if (isPassed)
                    "Pemahaman Anda sangat baik. Tetap pantau tanda bahaya dan komunikasikan setiap perubahan kondisi bersama pasangan."
                else
                    "Disarankan untuk membaca ulang modul dan menanyakan hal-hal yang belum dipahami saat jadwal konsultasi ANC.",
                completedAt = System.currentTimeMillis()
            )

            viewModelScope.launch {
                learningRepository.saveQuizResult(result)
            }

            _uiState.value = _uiState.value.copy(
                quizResult = result,
                isSubmittingQuiz = false
            )
        }
    }

    fun saveHpht(hphtMillis: Long) {
        val coupleId = currentCoupleId
        if (coupleId.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(showHphtDialog = false)
            return
        }
        viewModelScope.launch {
            learningRepository.saveHpht(coupleId, hphtMillis)
            _uiState.value = _uiState.value.copy(showHphtDialog = false)
        }
    }

    fun openHphtDialog() {
        _uiState.value = _uiState.value.copy(showHphtDialog = true)
    }

    fun closeHphtDialog() {
        _uiState.value = _uiState.value.copy(showHphtDialog = false)
    }
}
