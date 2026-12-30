package com.lightweight.daiji.data

import android.content.Context
import com.lightweight.daiji.data.db.DaijiDatabase
import com.lightweight.daiji.data.db.DailyStudyLogEntity
import com.lightweight.daiji.data.db.DeckEntity
import com.lightweight.daiji.data.db.ExamAnswerEntity
import com.lightweight.daiji.data.db.ExamSessionEntity
import com.lightweight.daiji.data.db.QuestionEntity
import com.lightweight.daiji.data.db.QuestionProgressEntity
import com.lightweight.daiji.model.DailyStudyLog
import com.lightweight.daiji.model.Deck
import com.lightweight.daiji.model.DisplayThemeMode
import com.lightweight.daiji.model.ExamAnswer
import com.lightweight.daiji.model.ExamSession
import com.lightweight.daiji.model.ExamStatus
import com.lightweight.daiji.model.FontSizeScale
import com.lightweight.daiji.model.HighSchoolSubject
import com.lightweight.daiji.model.QuestionProgress
import com.lightweight.daiji.model.QuestionType
import com.lightweight.daiji.model.QuizQuestion
import com.lightweight.daiji.model.StudyPreferences
import com.lightweight.daiji.ui.theme.BrandConfig
import com.lightweight.daiji.ui.theme.SeriesAccent
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class DaijiLoadedData(
    val decks: List<Deck> = emptyList(),
    val questions: List<QuizQuestion> = emptyList(),
    val progressMap: Map<String, QuestionProgress> = emptyMap(),
    val dailyLogs: List<DailyStudyLog> = emptyList(),
    val inProgressExam: ExamSession? = null,
    val completedExams: List<ExamSession> = emptyList(),
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val preferences: StudyPreferences = StudyPreferences()
)

class DaijiRepository(context: Context) {
    private val appContext = context.applicationContext
    private val dao = DaijiDatabase.getInstance(appContext).daijiDao()
    private val legacyDataFile = File(appContext.filesDir, "daiji_progress.json")
    private val prefs = appContext.getSharedPreferences("daiji_prefs", Context.MODE_PRIVATE)

    fun loadAccent(): SeriesAccent {
        val saved = prefs.getString("series_accent", BrandConfig.ACCENT.name)
        return SeriesAccent.entries.firstOrNull { it.name == saved } ?: BrandConfig.ACCENT
    }

    fun saveAccent(accent: SeriesAccent) {
        prefs.edit().putString("series_accent", accent.name).apply()
    }

    fun loadPreferences(): StudyPreferences {
        val dailyGoal = prefs.getInt("daily_goal", 10).coerceIn(5, 100)
        val threshold = prefs.getInt("mistake_graduation_threshold", 2).coerceIn(1, 5)
        val themeName = prefs.getString("display_theme_mode", DisplayThemeMode.LIGHT.name)
        val fontName = prefs.getString("font_size_scale", FontSizeScale.STANDARD.name)
        return StudyPreferences(
            dailyGoal = dailyGoal,
            mistakeGraduationThreshold = threshold,
            themeMode = DisplayThemeMode.entries.firstOrNull { it.name == themeName } ?: DisplayThemeMode.LIGHT,
            fontSizeScale = FontSizeScale.entries.firstOrNull { it.name == fontName } ?: FontSizeScale.STANDARD
        )
    }

    fun savePreferences(studyPrefs: StudyPreferences) {
        prefs.edit()
            .putInt("daily_goal", studyPrefs.dailyGoal)
            .putInt("mistake_graduation_threshold", studyPrefs.mistakeGraduationThreshold)
            .putString("display_theme_mode", studyPrefs.themeMode.name)
            .putString("font_size_scale", studyPrefs.fontSizeScale.name)
            .apply()
    }

    fun saveStreaks(currentStreak: Int, bestStreak: Int) {
        prefs.edit()
            .putInt("current_streak", currentStreak)
            .putInt("best_streak", bestStreak)
            .apply()
    }

    suspend fun initializeAndLoad(): DaijiLoadedData {
        ensureBuiltInDeckSeeded()
        migrateLegacyJsonIfNeeded()
        return loadAllData()
    }

    suspend fun loadAllData(): DaijiLoadedData {
        val deckEntities = dao.getAllDecks()
        val decks = deckEntities.map { d ->
            Deck(
                id = d.id,
                name = d.name,
                isBuiltIn = d.isBuiltIn,
                isEnabled = d.isEnabled,
                createdAt = d.createdAt,
                questionCount = dao.countQuestionsInDeck(d.id)
            )
        }
        val questions = dao.getEnabledQuestions().map { it.toDomain() }
        val progressMap = dao.getAllProgress().associate { it.questionId to it.toDomain() }
        val dailyLogs = dao.getAllDailyLogs().map { it.toDomain() }
        val inProgressExam = dao.getInProgressExamSession()?.toDomain()
        val completedExams = dao.getCompletedExamSessions(20).map { it.toDomain() }

        return DaijiLoadedData(
            decks = decks,
            questions = questions,
            progressMap = progressMap,
            dailyLogs = dailyLogs,
            inProgressExam = inProgressExam,
            completedExams = completedExams,
            currentStreak = prefs.getInt("current_streak", 0),
            bestStreak = prefs.getInt("best_streak", 0),
            preferences = loadPreferences()
        )
    }

    suspend fun saveProgress(progress: QuestionProgress) {
        dao.upsertProgress(progress.toEntity())
    }

    suspend fun recordDailyAnswer(dateKey: String, isCorrect: Boolean): DailyStudyLog {
        val existing = dao.getDailyLog(dateKey)
        val updated = DailyStudyLogEntity(
            dateKey = dateKey,
            answeredCount = (existing?.answeredCount ?: 0) + 1,
            correctCount = (existing?.correctCount ?: 0) + if (isCorrect) 1 else 0
        )
        dao.upsertDailyLog(updated)
        return updated.toDomain()
    }

    suspend fun setDeckEnabled(deckId: String, enabled: Boolean) {
        dao.setDeckEnabled(deckId, enabled)
    }

    suspend fun deleteCustomDeck(deckId: String) {
        dao.deleteCustomDeck(deckId)
    }

    suspend fun importDeck(deck: Deck, questions: List<QuizQuestion>) {
        val deckEntity = DeckEntity(
            id = deck.id,
            name = deck.name,
            isBuiltIn = false,
            isEnabled = deck.isEnabled,
            createdAt = deck.createdAt
        )
        dao.replaceDeckWithQuestions(deckEntity, questions.map { it.toEntity() })
    }

    suspend fun saveExamSession(session: ExamSession, answers: List<ExamAnswer>) {
        dao.saveExamSessionWithAnswers(
            session = session.toEntity(),
            answers = answers.map { it.toEntity() }
        )
    }

    suspend fun loadExamAnswers(sessionId: String): List<ExamAnswer> {
        return dao.getExamAnswers(sessionId).map { it.toDomain() }
    }

    suspend fun resetAllProgress() {
        dao.clearAllProgress()
        dao.clearAllDailyLogs()
        dao.clearAllExamSessions()
        saveStreaks(0, 0)
    }

    suspend fun restoreBackup(payload: BackupPayload) {
        dao.clearAllProgress()
        dao.clearAllDailyLogs()
        if (payload.progressList.isNotEmpty()) {
            dao.upsertAllProgress(payload.progressList.map { it.toEntity() })
        }
        if (payload.dailyLogs.isNotEmpty()) {
            dao.upsertDailyLogs(payload.dailyLogs.map {
                DailyStudyLogEntity(
                    dateKey = it.dateKey,
                    answeredCount = it.answeredCount,
                    correctCount = it.correctCount
                )
            })
        }
        saveStreaks(payload.currentStreak, payload.bestStreak)
        savePreferences(payload.preferences)
    }

    private suspend fun ensureBuiltInDeckSeeded() {
        val existingCount = dao.countQuestionsInDeck(QuizQuestion.BUILTIN_DECK_ID)
        val assetJson = runCatching {
            appContext.assets.open("builtin_questions.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrNull()

        if (assetJson != null) {
            val root = JSONObject(assetJson)
            val assetVersion = root.optInt("version", 1)
            val savedVersion = prefs.getInt("builtin_deck_version", 0)
            if (existingCount > 0 && savedVersion >= assetVersion) return

            val deckId = root.optString("deckId", QuizQuestion.BUILTIN_DECK_ID)
            val deckName = root.optString("deckName", "高中全科精選題庫（108課綱）")
            val arr = root.optJSONArray("questions") ?: JSONArray()
            val entities = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val optsArr = obj.optJSONArray("options") ?: continue
                    val opts = buildList {
                        for (j in 0 until optsArr.length()) add(optsArr.optString(j))
                    }
                    if (opts.size < 4) continue
                    val correctIdx = obj.optInt("correctIndex", 0).coerceIn(0, 3)
                    add(
                        QuestionEntity(
                            id = obj.getString("id"),
                            deckId = deckId,
                            subject = obj.getString("subject"),
                            customSubjectLabel = null,
                            unit = obj.optString("unit", ""),
                            concept = obj.optString("concept", ""),
                            questionType = obj.optString("questionType", QuestionType.SINGLE_CHOICE.code),
                            groupId = obj.optString("groupId").takeIf { it.isNotBlank() },
                            passage = obj.optString("passage").takeIf { it.isNotBlank() },
                            prompt = obj.getString("prompt"),
                            optionsJson = JSONArray(opts).toString(),
                            correctIndex = correctIdx,
                            correctIndicesJson = JSONArray(listOf(correctIdx)).toString(),
                            explanation = obj.optString("explanation", "")
                        )
                    )
                }
            }
            if (entities.isNotEmpty()) {
                val deck = DeckEntity(
                    id = deckId,
                    name = deckName,
                    isBuiltIn = true,
                    isEnabled = true,
                    createdAt = 0L
                )
                dao.replaceDeckWithQuestions(deck, entities)
                prefs.edit().putInt("builtin_deck_version", assetVersion).apply()
                return
            }
        }

        // Fallback to in-code QuestionBankData if asset missing
        if (existingCount == 0) {
            val deck = DeckEntity(
                id = QuizQuestion.BUILTIN_DECK_ID,
                name = "高中全科精選題庫",
                isBuiltIn = true,
                isEnabled = true,
                createdAt = 0L
            )
            dao.replaceDeckWithQuestions(deck, QuestionBankData.questions.map { it.toEntity() })
        }
    }

    private suspend fun migrateLegacyJsonIfNeeded() {
        if (!legacyDataFile.exists()) return
        runCatching {
            val root = JSONObject(legacyDataFile.readText(Charsets.UTF_8))
            val arr = root.optJSONArray("records") ?: JSONArray()
            val entities = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("questionId").trim()
                    if (id.isNotEmpty()) {
                        add(
                            QuestionProgressEntity(
                                questionId = id,
                                attempts = obj.optInt("attempts", 0),
                                correctCount = obj.optInt("correctCount", 0),
                                isInMistakeBook = obj.optBoolean("isInMistakeBook", false),
                                mistakeConsecutiveCorrect = 0,
                                isBookmarked = obj.optBoolean("isBookmarked", false),
                                personalNote = "",
                                lastAttemptAt = System.currentTimeMillis()
                            )
                        )
                    }
                }
            }
            if (entities.isNotEmpty()) {
                dao.upsertAllProgress(entities)
            }
            saveStreaks(
                currentStreak = root.optInt("currentStreak", 0),
                bestStreak = root.optInt("bestStreak", 0)
            )
            val migratedFile = File(appContext.filesDir, "daiji_progress.json.migrated")
            legacyDataFile.renameTo(migratedFile)
        }
    }
}

private fun QuestionEntity.toDomain(): QuizQuestion {
    val optsArr = runCatching { JSONArray(optionsJson) }.getOrElse { JSONArray() }
    val opts = buildList {
        for (i in 0 until optsArr.length()) add(optsArr.optString(i))
    }
    val indicesArr = runCatching { JSONArray(correctIndicesJson) }.getOrElse { JSONArray() }
    val indices = buildList {
        for (i in 0 until indicesArr.length()) add(indicesArr.optInt(i))
    }.ifEmpty { listOf(correctIndex) }

    return QuizQuestion(
        id = id,
        deckId = deckId,
        subject = HighSchoolSubject.fromLabelOrName(subject) ?: HighSchoolSubject.CHINESE,
        customSubjectLabel = customSubjectLabel,
        unit = unit,
        concept = concept,
        questionType = QuestionType.fromCode(questionType),
        groupId = groupId,
        passage = passage,
        prompt = prompt,
        options = opts,
        correctIndex = correctIndex,
        correctIndices = indices,
        explanation = explanation
    )
}

private fun QuizQuestion.toEntity(): QuestionEntity = QuestionEntity(
    id = id,
    deckId = deckId,
    subject = subject.name,
    customSubjectLabel = customSubjectLabel,
    unit = unit,
    concept = concept,
    questionType = questionType.code,
    groupId = groupId,
    passage = passage,
    prompt = prompt,
    optionsJson = JSONArray(options).toString(),
    correctIndex = correctIndex,
    correctIndicesJson = JSONArray(correctIndices).toString(),
    explanation = explanation
)

private fun QuestionProgressEntity.toDomain(): QuestionProgress = QuestionProgress(
    questionId = questionId,
    attempts = attempts,
    correctCount = correctCount,
    isInMistakeBook = isInMistakeBook,
    mistakeConsecutiveCorrect = mistakeConsecutiveCorrect,
    isBookmarked = isBookmarked,
    personalNote = personalNote,
    lastAttemptAt = lastAttemptAt
)

private fun QuestionProgress.toEntity(): QuestionProgressEntity = QuestionProgressEntity(
    questionId = questionId,
    attempts = attempts,
    correctCount = correctCount,
    isInMistakeBook = isInMistakeBook,
    mistakeConsecutiveCorrect = mistakeConsecutiveCorrect,
    isBookmarked = isBookmarked,
    personalNote = personalNote,
    lastAttemptAt = lastAttemptAt
)

private fun DailyStudyLogEntity.toDomain(): DailyStudyLog = DailyStudyLog(
    dateKey = dateKey,
    answeredCount = answeredCount,
    correctCount = correctCount
)

private fun ExamSessionEntity.toDomain(): ExamSession = ExamSession(
    id = id,
    deckScope = deckScope,
    subjectFilter = subjectFilter,
    totalQuestions = totalQuestions,
    timeLimitSec = timeLimitSec,
    remainingSec = remainingSec,
    status = ExamStatus.fromCode(status),
    scoreCount = scoreCount,
    durationSec = durationSec,
    startedAt = startedAt,
    finishedAt = finishedAt
)

private fun ExamSession.toEntity(): ExamSessionEntity = ExamSessionEntity(
    id = id,
    deckScope = deckScope,
    subjectFilter = subjectFilter,
    totalQuestions = totalQuestions,
    timeLimitSec = timeLimitSec,
    remainingSec = remainingSec,
    status = status.code,
    scoreCount = scoreCount,
    durationSec = durationSec,
    startedAt = startedAt,
    finishedAt = finishedAt
)

private fun ExamAnswerEntity.toDomain(): ExamAnswer = ExamAnswer(
    id = id,
    sessionId = sessionId,
    questionId = questionId,
    orderIndex = orderIndex,
    selectedIndex = selectedIndex,
    isFlagged = isFlagged
)

private fun ExamAnswer.toEntity(): ExamAnswerEntity = ExamAnswerEntity(
    id = id,
    sessionId = sessionId,
    questionId = questionId,
    orderIndex = orderIndex,
    selectedIndex = selectedIndex,
    isFlagged = isFlagged
)
