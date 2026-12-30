package com.lightweight.daiji.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lightweight.daiji.data.DaijiRepository
import com.lightweight.daiji.data.DeckImportPreview
import com.lightweight.daiji.data.ImportExportManager
import com.lightweight.daiji.data.QuestionBankData
import com.lightweight.daiji.model.ConceptWeaknessStat
import com.lightweight.daiji.model.DailyStudyLog
import com.lightweight.daiji.model.Deck
import com.lightweight.daiji.model.ExamAnswer
import com.lightweight.daiji.model.ExamSession
import com.lightweight.daiji.model.ExamStatus
import com.lightweight.daiji.model.HighSchoolSubject
import com.lightweight.daiji.model.PracticeMode
import com.lightweight.daiji.model.QuestionProgress
import com.lightweight.daiji.model.QuizQuestion
import com.lightweight.daiji.model.StudyPreferences
import com.lightweight.daiji.model.SubjectStat
import com.lightweight.daiji.ui.theme.SeriesAccent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ActiveExamState(
    val session: ExamSession,
    val questions: List<QuizQuestion>,
    val answers: List<ExamAnswer>,
    val currentIndex: Int = 0
) {
    val answeredCount: Int get() = answers.count { it.selectedIndex != null }
    val currentQuestion: QuizQuestion? get() = questions.getOrNull(currentIndex)
    val currentAnswer: ExamAnswer? get() = answers.getOrNull(currentIndex)
}

data class ExamResultState(
    val session: ExamSession,
    val questions: List<QuizQuestion>,
    val answers: List<ExamAnswer>,
    val graduatedCount: Int = 0
)

data class DaijiUiState(
    val activeTab: Int = 0, // 0 = 刷題, 1 = 錯題, 2 = 統計
    val accent: SeriesAccent = SeriesAccent.TERRACOTTA,
    val preferences: StudyPreferences = StudyPreferences(),
    val decks: List<Deck> = emptyList(),
    val allQuestions: List<QuizQuestion> = QuestionBankData.questions,
    val progressMap: Map<String, QuestionProgress> = emptyMap(),
    val dailyLogs: List<DailyStudyLog> = emptyList(),
    val inProgressExam: ExamSession? = null,
    val completedExams: List<ExamSession> = emptyList(),
    val activeExam: ActiveExamState? = null,
    val examResult: ExamResultState? = null,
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

    // Phase 4: Import preview dialog state
    val pendingImportPreview: DeckImportPreview? = null,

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

    val todayAnsweredCount: Int
        get() {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            return dailyLogs.firstOrNull { it.dateKey == today }?.answeredCount ?: 0
        }

    val studyStreakDays: Int
        get() {
            val activeDates = dailyLogs.filter { it.answeredCount > 0 }.map { it.dateKey }.toSet()
            if (activeDates.isEmpty()) return 0
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val cal = Calendar.getInstance()
            val todayKey = fmt.format(cal.time)
            if (todayKey !in activeDates) {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                if (fmt.format(cal.time) !in activeDates) return 0
            }
            var streak = 0
            while (fmt.format(cal.time) in activeDates) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            }
            return streak
        }

    val last7DaysLogs: List<Pair<String, Int>>
        get() {
            val logByKey = dailyLogs.associateBy { it.dateKey }
            val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val labelFmt = SimpleDateFormat("M/d", Locale.US)
            return (6 downTo 0).map { daysAgo ->
                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
                val key = keyFmt.format(cal.time)
                val label = if (daysAgo == 0) "今" else labelFmt.format(cal.time)
                label to (logByKey[key]?.answeredCount ?: 0)
            }
        }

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

    val weakConceptStats: List<ConceptWeaknessStat>
        get() = allQuestions
            .groupBy { it.subject to it.concept }
            .mapNotNull { (key, qs) ->
                val records = qs.mapNotNull { progressMap[it.id] }
                val attempts = records.sumOf { it.attempts }
                if (attempts < 2) return@mapNotNull null
                val correct = records.sumOf { it.correctCount }
                ConceptWeaknessStat(
                    concept = key.second,
                    subject = key.first,
                    totalAttempts = attempts,
                    correctAttempts = correct,
                    mistakeCount = records.count { it.isInMistakeBook }
                )
            }
            .sortedWith(compareBy<ConceptWeaknessStat> { it.accuracyPercent }.thenByDescending { it.totalAttempts })
            .take(5)
}

class DaijiViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DaijiRepository(application)
    private val _uiState = MutableStateFlow(
        DaijiUiState(
            accent = repository.loadAccent(),
            preferences = repository.loadPreferences()
        )
    )
    val uiState: StateFlow<DaijiUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = repository.initializeAndLoad()
            _uiState.update { state ->
                val questions = loaded.questions.ifEmpty { QuestionBankData.questions }
                val newDeck = buildDeck(questions, loaded.progressMap, state.selectedSubject, state.practiceMode)
                state.copy(
                    decks = loaded.decks,
                    allQuestions = questions,
                    progressMap = loaded.progressMap,
                    dailyLogs = loaded.dailyLogs,
                    inProgressExam = loaded.inProgressExam,
                    completedExams = loaded.completedExams,
                    currentStreak = loaded.currentStreak,
                    bestStreak = loaded.bestStreak,
                    preferences = loaded.preferences,
                    deckIds = newDeck,
                    currentIndex = 0
                )
            }
        }
    }

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun selectTab(index: Int) {
        _uiState.update { it.copy(activeTab = index, statusMessage = null) }
    }

    fun selectAccent(accent: SeriesAccent) {
        repository.saveAccent(accent)
        _uiState.update { it.copy(accent = accent, statusMessage = "已切換系列主題色") }
    }

    fun updatePreferences(updated: StudyPreferences) {
        repository.savePreferences(updated)
        _uiState.update { it.copy(preferences = updated, statusMessage = "已更新偏好設定") }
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
        val threshold = state.preferences.mistakeGraduationThreshold

        val nextInMistakeBook: Boolean
        val nextConsecutive: Int
        var graduatedBanner: String? = null

        if (!isCorrect) {
            nextInMistakeBook = true
            nextConsecutive = 0
        } else if (prev.isInMistakeBook) {
            val incremented = prev.mistakeConsecutiveCorrect + 1
            if (incremented >= threshold) {
                nextInMistakeBook = false
                nextConsecutive = 0
                graduatedBanner = "錯題已連對 $threshold 次，自動畢業！"
            } else {
                nextInMistakeBook = true
                nextConsecutive = incremented
            }
        } else {
            nextInMistakeBook = false
            nextConsecutive = 0
        }

        val updatedRecord = prev.copy(
            attempts = prev.attempts + 1,
            correctCount = prev.correctCount + if (isCorrect) 1 else 0,
            isInMistakeBook = nextInMistakeBook,
            mistakeConsecutiveCorrect = nextConsecutive,
            lastAttemptAt = System.currentTimeMillis()
        )
        val newStreak = if (isCorrect) state.currentStreak + 1 else 0
        val newBest = maxOf(state.bestStreak, newStreak)

        _uiState.update {
            it.copy(
                selectedOptionIndex = optionIndex,
                progressMap = it.progressMap + (q.id to updatedRecord),
                currentStreak = newStreak,
                bestStreak = newBest,
                statusMessage = graduatedBanner
            )
        }

        val dateKey = todayDateKey()
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveProgress(updatedRecord)
            repository.saveStreaks(newStreak, newBest)
            val updatedLog = repository.recordDailyAnswer(dateKey, isCorrect)
            _uiState.update { cur ->
                val filtered = cur.dailyLogs.filterNot { it.dateKey == dateKey }
                cur.copy(dailyLogs = (listOf(updatedLog) + filtered).sortedByDescending { it.dateKey })
            }
        }
    }

    fun nextQuestion() {
        _uiState.update { state ->
            if (state.deckIds.isEmpty()) return@update state
            val nextIdx = (state.currentIndex + 1) % state.deckIds.size
            state.copy(currentIndex = nextIdx, selectedOptionIndex = null, statusMessage = null)
        }
    }

    fun prevQuestion() {
        _uiState.update { state ->
            if (state.deckIds.isEmpty()) return@update state
            val prevIdx = if (state.currentIndex > 0) state.currentIndex - 1 else state.deckIds.lastIndex
            state.copy(currentIndex = prevIdx, selectedOptionIndex = null, statusMessage = null)
        }
    }

    fun toggleBookmark(questionId: String) {
        val prev = _uiState.value.progressMap[questionId] ?: QuestionProgress(questionId = questionId)
        val next = prev.copy(isBookmarked = !prev.isBookmarked)
        _uiState.update { state ->
            state.copy(progressMap = state.progressMap + (questionId to next))
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveProgress(next)
        }
    }

    fun savePersonalNote(questionId: String, note: String) {
        val prev = _uiState.value.progressMap[questionId] ?: QuestionProgress(questionId = questionId)
        val next = prev.copy(personalNote = note.trim())
        _uiState.update { state ->
            state.copy(
                progressMap = state.progressMap + (questionId to next),
                statusMessage = if (next.personalNote.isBlank()) "已清除筆記" else "已儲存個人筆記"
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveProgress(next)
        }
    }

    fun removeFromMistakeBook(questionId: String) {
        val prev = _uiState.value.progressMap[questionId] ?: QuestionProgress(questionId = questionId)
        val next = prev.copy(isInMistakeBook = false, mistakeConsecutiveCorrect = 0)
        _uiState.update { state ->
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
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveProgress(next)
        }
    }

    // --- Tab 1: Review ---

    fun setShowBookmarksOnly(bookmarksOnly: Boolean) {
        _uiState.update { it.copy(showBookmarksOnly = bookmarksOnly) }
    }

    fun setReviewSubjectFilter(subject: HighSchoolSubject?) {
        _uiState.update { it.copy(reviewSubjectFilter = subject) }
    }

    // --- Tab 2: Stats ---

    // --- Phase 3: Timed Exam ---

    fun startNewExam(
        subject: HighSchoolSubject?,
        questionCount: Int,
        secondsPerQuestion: Int
    ) {
        val state = _uiState.value
        val pool = state.allQuestions.filter { subject == null || it.subject == subject }
        if (pool.isEmpty()) {
            _uiState.update { it.copy(statusMessage = "此範圍目前沒有可用題目") }
            return
        }
        val picked = pool.shuffled().take(questionCount.coerceAtMost(pool.size))
        val sessionId = "exam_${UUID.randomUUID()}"
        val totalLimit = if (secondsPerQuestion > 0) picked.size * secondsPerQuestion else 0
        val session = ExamSession(
            id = sessionId,
            deckScope = "ENABLED",
            subjectFilter = subject?.name,
            totalQuestions = picked.size,
            timeLimitSec = totalLimit,
            remainingSec = totalLimit,
            status = ExamStatus.IN_PROGRESS,
            scoreCount = 0,
            durationSec = 0,
            startedAt = System.currentTimeMillis(),
            finishedAt = 0L
        )
        val answers = picked.mapIndexed { idx, q ->
            ExamAnswer(
                sessionId = sessionId,
                questionId = q.id,
                orderIndex = idx,
                selectedIndex = null,
                isFlagged = false
            )
        }
        _uiState.update {
            it.copy(
                inProgressExam = session,
                activeExam = ActiveExamState(
                    session = session,
                    questions = picked,
                    answers = answers,
                    currentIndex = 0
                ),
                examResult = null,
                statusMessage = null
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveExamSession(session, answers)
        }
    }

    fun resumeInProgressExam() {
        val pending = _uiState.value.inProgressExam ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val savedAnswers = repository.loadExamAnswers(pending.id)
            val questionById = _uiState.value.allQuestions.associateBy { it.id }
            val orderedQuestions = savedAnswers.mapNotNull { questionById[it.questionId] }
            if (orderedQuestions.isEmpty()) {
                abandonInProgressExam()
                return@launch
            }
            val validAnswers = savedAnswers.filter { questionById.containsKey(it.questionId) }
            val firstUnanswered = validAnswers.indexOfFirst { it.selectedIndex == null }.takeIf { it >= 0 } ?: 0
            _uiState.update {
                it.copy(
                    activeExam = ActiveExamState(
                        session = pending,
                        questions = orderedQuestions,
                        answers = validAnswers,
                        currentIndex = firstUnanswered
                    ),
                    examResult = null,
                    statusMessage = null
                )
            }
        }
    }

    fun abandonInProgressExam() {
        val pending = _uiState.value.activeExam?.session ?: _uiState.value.inProgressExam ?: return
        val abandoned = pending.copy(status = ExamStatus.ABANDONED, finishedAt = System.currentTimeMillis())
        _uiState.update {
            it.copy(
                activeExam = null,
                inProgressExam = null,
                statusMessage = "已放棄未完成的小測驗"
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            val existingAnswers = repository.loadExamAnswers(pending.id)
            repository.saveExamSession(abandoned, existingAnswers)
        }
    }

    fun selectExamAnswer(optionIndex: Int) {
        _uiState.update { state ->
            val exam = state.activeExam ?: return@update state
            val updatedAnswers = exam.answers.toMutableList()
            val cur = updatedAnswers.getOrNull(exam.currentIndex) ?: return@update state
            updatedAnswers[exam.currentIndex] = cur.copy(selectedIndex = optionIndex)
            state.copy(activeExam = exam.copy(answers = updatedAnswers))
        }
    }

    fun toggleExamFlag() {
        _uiState.update { state ->
            val exam = state.activeExam ?: return@update state
            val updatedAnswers = exam.answers.toMutableList()
            val cur = updatedAnswers.getOrNull(exam.currentIndex) ?: return@update state
            updatedAnswers[exam.currentIndex] = cur.copy(isFlagged = !cur.isFlagged)
            state.copy(activeExam = exam.copy(answers = updatedAnswers))
        }
    }

    fun jumpToExamQuestion(index: Int) {
        _uiState.update { state ->
            val exam = state.activeExam ?: return@update state
            val safe = index.coerceIn(0, (exam.questions.size - 1).coerceAtLeast(0))
            state.copy(activeExam = exam.copy(currentIndex = safe))
        }
    }

    fun tickExamTimer() {
        val exam = _uiState.value.activeExam ?: return
        val session = exam.session
        if (session.timeLimitSec > 0) {
            val nextRemaining = (session.remainingSec - 1).coerceAtLeast(0)
            val updatedSession = session.copy(
                remainingSec = nextRemaining,
                durationSec = session.durationSec + 1
            )
            _uiState.update { it.copy(activeExam = exam.copy(session = updatedSession)) }
            if (nextRemaining == 0) {
                submitExam()
            }
        } else {
            val updatedSession = session.copy(durationSec = session.durationSec + 1)
            _uiState.update { it.copy(activeExam = exam.copy(session = updatedSession)) }
        }
    }

    fun persistExamProgressOnBackground() {
        val exam = _uiState.value.activeExam ?: return
        _uiState.update { it.copy(inProgressExam = exam.session) }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveExamSession(exam.session, exam.answers)
        }
    }

    fun pauseExamAndClose() {
        val exam = _uiState.value.activeExam ?: return
        _uiState.update {
            it.copy(
                activeExam = null,
                inProgressExam = exam.session,
                statusMessage = "已暫停小測驗並自動儲存進度"
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveExamSession(exam.session, exam.answers)
        }
    }

    fun submitExam() {
        val state = _uiState.value
        val exam = state.activeExam ?: return
        val threshold = state.preferences.mistakeGraduationThreshold
        val now = System.currentTimeMillis()
        val updatedProgressMap = state.progressMap.toMutableMap()
        val changedProgressList = mutableListOf<QuestionProgress>()

        var scoreCount = 0
        var graduatedCount = 0
        var answeredTotal = 0

        exam.questions.forEachIndexed { idx, q ->
            val ans = exam.answers.getOrNull(idx)
            val picked = ans?.selectedIndex
            val isCorrect = picked != null && picked == q.correctIndex
            if (picked != null) answeredTotal++
            if (isCorrect) scoreCount++

            val prev = updatedProgressMap[q.id] ?: QuestionProgress(questionId = q.id)
            val nextInMistakeBook: Boolean
            val nextConsecutive: Int

            if (!isCorrect) {
                nextInMistakeBook = true
                nextConsecutive = 0
            } else if (prev.isInMistakeBook) {
                val inc = prev.mistakeConsecutiveCorrect + 1
                if (inc >= threshold) {
                    nextInMistakeBook = false
                    nextConsecutive = 0
                    graduatedCount++
                } else {
                    nextInMistakeBook = true
                    nextConsecutive = inc
                }
            } else {
                nextInMistakeBook = false
                nextConsecutive = 0
            }

            val updated = prev.copy(
                attempts = prev.attempts + 1,
                correctCount = prev.correctCount + if (isCorrect) 1 else 0,
                isInMistakeBook = nextInMistakeBook,
                mistakeConsecutiveCorrect = nextConsecutive,
                lastAttemptAt = now
            )
            updatedProgressMap[q.id] = updated
            changedProgressList.add(updated)
        }

        val completedSession = exam.session.copy(
            status = ExamStatus.COMPLETED,
            scoreCount = scoreCount,
            finishedAt = now
        )
        val resultState = ExamResultState(
            session = completedSession,
            questions = exam.questions,
            answers = exam.answers,
            graduatedCount = graduatedCount
        )

        _uiState.update { cur ->
            cur.copy(
                progressMap = updatedProgressMap,
                activeExam = null,
                inProgressExam = null,
                examResult = resultState,
                completedExams = (listOf(completedSession) + cur.completedExams).take(20),
                statusMessage = null
            )
        }

        val dateKey = todayDateKey()
        viewModelScope.launch(Dispatchers.IO) {
            changedProgressList.forEach { repository.saveProgress(it) }
            repository.saveExamSession(completedSession, exam.answers)
            repeat(answeredTotal) { idx ->
                val isCorrect = idx < scoreCount
                repository.recordDailyAnswer(dateKey, isCorrect)
            }
            val refreshed = repository.loadAllData()
            _uiState.update { cur -> cur.copy(dailyLogs = refreshed.dailyLogs) }
        }
    }

    fun closeExamResult() {
        _uiState.update { it.copy(examResult = null) }
    }

    // --- Phase 4: Weak Concept Drill, Decks, Import/Export & Backup ---

    fun startConceptPractice(subject: HighSchoolSubject, concept: String) {
        _uiState.update { state ->
            val matchingIds = state.allQuestions
                .filter { it.subject == subject && it.concept == concept }
                .map { it.id }
            if (matchingIds.isEmpty()) return@update state
            state.copy(
                activeTab = 0,
                selectedSubject = subject,
                practiceMode = PracticeMode.SEQUENTIAL,
                deckIds = matchingIds,
                currentIndex = 0,
                selectedOptionIndex = null,
                statusMessage = "已鎖定弱點考點「$concept」（共 ${matchingIds.size} 題）"
            )
        }
    }

    fun toggleDeckEnabled(deckId: String, enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.setDeckEnabled(deckId, enabled)
            val refreshed = repository.loadAllData()
            _uiState.update { state ->
                val questions = refreshed.questions
                val newDeck = buildDeck(questions, state.progressMap, state.selectedSubject, state.practiceMode)
                state.copy(
                    decks = refreshed.decks,
                    allQuestions = questions,
                    deckIds = newDeck,
                    currentIndex = 0,
                    selectedOptionIndex = null,
                    statusMessage = if (enabled) "已啟用題包" else "已停用題包"
                )
            }
        }
    }

    fun deleteCustomDeck(deckId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteCustomDeck(deckId)
            val refreshed = repository.loadAllData()
            _uiState.update { state ->
                val questions = refreshed.questions
                val newDeck = buildDeck(questions, state.progressMap, state.selectedSubject, state.practiceMode)
                state.copy(
                    decks = refreshed.decks,
                    allQuestions = questions,
                    deckIds = newDeck,
                    currentIndex = 0,
                    selectedOptionIndex = null,
                    statusMessage = "已刪除自訂題包"
                )
            }
        }
    }

    fun previewImportDeck(fileName: String, rawText: String) {
        val preview = ImportExportManager.parseDeckFile(fileName, rawText)
        _uiState.update { it.copy(pendingImportPreview = preview) }
    }

    fun dismissImportPreview() {
        _uiState.update { it.copy(pendingImportPreview = null) }
    }

    fun confirmImportDeck() {
        val preview = _uiState.value.pendingImportPreview ?: return
        if (preview.validQuestions.isEmpty()) {
            _uiState.update { it.copy(pendingImportPreview = null, statusMessage = "沒有可匯入的有效題目") }
            return
        }
        val deck = Deck(
            id = preview.deckId,
            name = preview.deckName,
            isBuiltIn = false,
            isEnabled = true,
            createdAt = System.currentTimeMillis(),
            questionCount = preview.validQuestions.size
        )
        _uiState.update { it.copy(pendingImportPreview = null) }
        viewModelScope.launch(Dispatchers.IO) {
            repository.importDeck(deck, preview.validQuestions)
            val refreshed = repository.loadAllData()
            _uiState.update { state ->
                val questions = refreshed.questions
                val newDeck = buildDeck(questions, state.progressMap, state.selectedSubject, state.practiceMode)
                state.copy(
                    decks = refreshed.decks,
                    allQuestions = questions,
                    deckIds = newDeck,
                    currentIndex = 0,
                    selectedOptionIndex = null,
                    statusMessage = "已匯入題包「${deck.name}」（${preview.validQuestions.size} 題）"
                )
            }
        }
    }

    fun buildBackupJson(): String {
        val s = _uiState.value
        return ImportExportManager.exportBackupJson(
            progressMap = s.progressMap,
            dailyLogs = s.dailyLogs,
            currentStreak = s.currentStreak,
            bestStreak = s.bestStreak,
            preferences = s.preferences
        )
    }

    fun restoreBackupFromJson(rawText: String) {
        val parsed = ImportExportManager.parseBackupJson(rawText)
        parsed.onFailure {
            _uiState.update { state -> state.copy(statusMessage = "備份檔格式錯誤，無法還原") }
            return
        }
        val payload = parsed.getOrThrow()
        viewModelScope.launch(Dispatchers.IO) {
            repository.restoreBackup(payload)
            val refreshed = repository.loadAllData()
            _uiState.update { state ->
                val newDeck = buildDeck(state.allQuestions, refreshed.progressMap, state.selectedSubject, state.practiceMode)
                state.copy(
                    progressMap = refreshed.progressMap,
                    dailyLogs = refreshed.dailyLogs,
                    currentStreak = refreshed.currentStreak,
                    bestStreak = refreshed.bestStreak,
                    preferences = refreshed.preferences,
                    deckIds = newDeck,
                    currentIndex = 0,
                    selectedOptionIndex = null,
                    statusMessage = "已成功還原 ${payload.progressList.size} 筆學習紀錄"
                )
            }
        }
    }

    fun showStatus(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    fun resetAllProgress() {
        _uiState.update { state ->
            val freshDeck = buildDeck(state.allQuestions, emptyMap(), state.selectedSubject, PracticeMode.SEQUENTIAL)
            state.copy(
                progressMap = emptyMap(),
                dailyLogs = emptyList(),
                inProgressExam = null,
                completedExams = emptyList(),
                currentStreak = 0,
                bestStreak = 0,
                practiceMode = PracticeMode.SEQUENTIAL,
                deckIds = freshDeck,
                currentIndex = 0,
                selectedOptionIndex = null,
                statusMessage = "已重置所有作答紀錄"
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.resetAllProgress()
        }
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
