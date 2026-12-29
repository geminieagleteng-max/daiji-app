package com.lightweight.daiji.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lightweight.daiji.data.DaijiRepository
import com.lightweight.daiji.data.DaijiSnapshot
import com.lightweight.daiji.data.QuestionBankData
import com.lightweight.daiji.model.HighSchoolSubject
import com.lightweight.daiji.model.PracticeMode
import com.lightweight.daiji.model.QuestionProgress
import com.lightweight.daiji.model.QuizQuestion
import com.lightweight.daiji.model.SubjectStat
import com.lightweight.daiji.ui.theme.SeriesAccent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DaijiUiState(
    val activeTab: Int = 0, // 0 = 刷題, 1 = 錯題, 2 = 統計
    val accent: SeriesAccent = SeriesAccent.TERRACOTTA,
    val allQuestions: List<QuizQuestion> = QuestionBankData.questions,
    val progressMap: Map<String, QuestionProgress> = emptyMap(),
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,

    // Tab 0: Practice state
    val selectedSubject: HighSchoolSubject? = null,
    val practiceMode: PracticeMode = PracticeMode.SEQUENTIAL,
    val deckIds: List<String> = QuestionBankData.questions.map { it.id },
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,

    // Tab 1: Mistakes / Bookmarks state
    val showBookmarksOnly: Boolean = false,
    val reviewSubjectFilter: HighSchoolSubject? = null,

    val statusMessage: String? = null
) {
    private val questionById: Map<String, QuizQuestion> by lazy {
        allQuestions.associateBy { it.id }
    }

    val currentQuestion: QuizQuestion?
        get() = deckIds.getOrNull(currentIndex)?.let { questionById[it] }

    val currentProgress: QuestionProgress?
        get() = currentQuestion?.let { progressMap[it.id] }

    val mistakeQuestions: List<QuizQuestion>
        get() = allQuestions.filter { progressMap[it.id]?.isInMistakeBook == true }

    val bookmarkedQuestions: List<QuizQuestion>
        get() = allQuestions.filter { progressMap[it.id]?.isBookmarked == true }

    val filteredReviewQuestions: List<QuizQuestion>
        get() {
            val base = if (showBookmarksOnly) bookmarkedQuestions else mistakeQuestions
            return base.filter { reviewSubjectFilter == null || it.subject == reviewSubjectFilter }
        }

    val totalAttempts: Int
        get() = progressMap.values.sumOf { it.attempts }

    val totalCorrect: Int
        get() = progressMap.values.sumOf { it.correctCount }

    val attemptedUniqueCount: Int
        get() = progressMap.values.count { it.attempts > 0 }

    val overallAccuracyPercent: Int
        get() = if (totalAttempts > 0) (totalCorrect * 100) / totalAttempts else 0

    val subjectStats: List<SubjectStat>
        get() = HighSchoolSubject.entries.map { subj ->
            val subjQs = allQuestions.filter { it.subject == subj }
            val records = subjQs.mapNotNull { progressMap[it.id] }
            SubjectStat(
                subject = subj,
                totalQuestions = subjQs.size,
                attemptedQuestions = records.count { it.attempts > 0 },
                totalAttempts = records.sumOf { it.attempts },
                correctAttempts = records.sumOf { it.correctCount },
                mistakeCount = records.count { it.isInMistakeBook }
            )
        }
}

class DaijiViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DaijiRepository(application)
    private val _uiState = MutableStateFlow(
        DaijiUiState(accent = repository.loadAccent())
    )
    val uiState: StateFlow<DaijiUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val snap = repository.loadSnapshot()
            _uiState.update { state ->
                state.copy(
                    progressMap = snap.progressMap,
                    currentStreak = snap.currentStreak,
                    bestStreak = snap.bestStreak
                )
            }
        }
    }

    private fun persistAsync() {
        val s = _uiState.value
        val snap = DaijiSnapshot(
            progressMap = s.progressMap,
            currentStreak = s.currentStreak,
            bestStreak = s.bestStreak
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveSnapshot(snap)
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(activeTab = index, statusMessage = null) }
    }

    fun selectAccent(accent: SeriesAccent) {
        repository.saveAccent(accent)
        _uiState.update { it.copy(accent = accent, statusMessage = "已切換系列主題色") }
    }

    // --- Tab 0: Practice ---

    fun selectSubject(subject: HighSchoolSubject?) {
        _uiState.update { state ->
            val newDeck = buildDeck(state.allQuestions, state.progressMap, subject, state.practiceMode)
            state.copy(
                selectedSubject = subject,
                deckIds = newDeck,
                currentIndex = 0,
                selectedOptionIndex = null,
                statusMessage = null
            )
        }
    }

    fun selectPracticeMode(mode: PracticeMode) {
        _uiState.update { state ->
            val newDeck = buildDeck(state.allQuestions, state.progressMap, state.selectedSubject, mode)
            state.copy(
                practiceMode = mode,
                deckIds = newDeck,
                currentIndex = 0,
                selectedOptionIndex = null,
                statusMessage = null
            )
        }
    }

    fun startMistakePractice() {
        _uiState.update { state ->
            val newDeck = buildDeck(
                state.allQuestions,
                state.progressMap,
                state.reviewSubjectFilter,
                PracticeMode.MISTAKES_ONLY
            )
            state.copy(
                activeTab = 0,
                selectedSubject = state.reviewSubjectFilter,
                practiceMode = PracticeMode.MISTAKES_ONLY,
                deckIds = newDeck,
                currentIndex = 0,
                selectedOptionIndex = null,
                statusMessage = null
            )
        }
    }

    fun submitAnswer(optionIndex: Int) {
        val state = _uiState.value
        if (state.selectedOptionIndex != null) return
        val q = state.currentQuestion ?: return

        val isCorrect = optionIndex == q.correctIndex
        val prev = state.progressMap[q.id] ?: QuestionProgress(questionId = q.id)
        val updatedRecord = prev.copy(
            attempts = prev.attempts + 1,
            correctCount = prev.correctCount + if (isCorrect) 1 else 0,
            isInMistakeBook = if (!isCorrect) true else prev.isInMistakeBook
        )
        val newStreak = if (isCorrect) state.currentStreak + 1 else 0
        val newBest = maxOf(state.bestStreak, newStreak)

        _uiState.update {
            it.copy(
                selectedOptionIndex = optionIndex,
                progressMap = it.progressMap + (q.id to updatedRecord),
                currentStreak = newStreak,
                bestStreak = newBest
            )
        }
        persistAsync()
    }

    fun nextQuestion() {
        _uiState.update { state ->
            if (state.deckIds.isEmpty()) return@update state
            val nextIdx = (state.currentIndex + 1) % state.deckIds.size
            state.copy(currentIndex = nextIdx, selectedOptionIndex = null)
        }
    }

    fun prevQuestion() {
        _uiState.update { state ->
            if (state.deckIds.isEmpty()) return@update state
            val prevIdx = if (state.currentIndex > 0) state.currentIndex - 1 else state.deckIds.lastIndex
            state.copy(currentIndex = prevIdx, selectedOptionIndex = null)
        }
    }

    fun toggleBookmark(questionId: String) {
        _uiState.update { state ->
            val prev = state.progressMap[questionId] ?: QuestionProgress(questionId = questionId)
            val next = prev.copy(isBookmarked = !prev.isBookmarked)
            state.copy(progressMap = state.progressMap + (questionId to next))
        }
        persistAsync()
    }

    fun removeFromMistakeBook(questionId: String) {
        _uiState.update { state ->
            val prev = state.progressMap[questionId] ?: QuestionProgress(questionId = questionId)
            val next = prev.copy(isInMistakeBook = false)
            val updatedMap = state.progressMap + (questionId to next)
            val newDeck = if (state.practiceMode == PracticeMode.MISTAKES_ONLY) {
                buildDeck(state.allQuestions, updatedMap, state.selectedSubject, PracticeMode.MISTAKES_ONLY)
            } else {
                state.deckIds
            }
            val safeIdx = if (newDeck.isEmpty()) 0 else state.currentIndex.coerceIn(0, newDeck.lastIndex)
            state.copy(
                progressMap = updatedMap,
                deckIds = newDeck,
                currentIndex = safeIdx,
                selectedOptionIndex = if (state.practiceMode == PracticeMode.MISTAKES_ONLY) null else state.selectedOptionIndex,
                statusMessage = "已移出錯題本"
            )
        }
        persistAsync()
    }

    // --- Tab 1: Review ---

    fun setShowBookmarksOnly(bookmarksOnly: Boolean) {
        _uiState.update { it.copy(showBookmarksOnly = bookmarksOnly) }
    }

    fun setReviewSubjectFilter(subject: HighSchoolSubject?) {
        _uiState.update { it.copy(reviewSubjectFilter = subject) }
    }

    // --- Tab 2: Stats ---

    fun resetAllProgress() {
        _uiState.update { state ->
            val freshDeck = buildDeck(state.allQuestions, emptyMap(), state.selectedSubject, PracticeMode.SEQUENTIAL)
            state.copy(
                progressMap = emptyMap(),
                currentStreak = 0,
                bestStreak = 0,
                practiceMode = PracticeMode.SEQUENTIAL,
                deckIds = freshDeck,
                currentIndex = 0,
                selectedOptionIndex = null,
                statusMessage = "已重置所有作答紀錄"
            )
        }
        persistAsync()
    }

    private fun buildDeck(
        allQuestions: List<QuizQuestion>,
        progressMap: Map<String, QuestionProgress>,
        subject: HighSchoolSubject?,
        mode: PracticeMode
    ): List<String> {
        val base = allQuestions.filter { q ->
            val matchSubj = subject == null || q.subject == subject
            val matchMode = mode != PracticeMode.MISTAKES_ONLY || progressMap[q.id]?.isInMistakeBook == true
            matchSubj && matchMode
        }
        val ids = base.map { it.id }
        return if (mode == PracticeMode.RANDOM) ids.shuffled() else ids
    }
}
