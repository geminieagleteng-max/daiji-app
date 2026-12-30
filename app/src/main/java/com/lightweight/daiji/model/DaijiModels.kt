package com.lightweight.daiji.model

enum class HighSchoolSubject(val label: String) {
    CHINESE("國文"),
    ENGLISH("英文"),
    MATH("數學"),
    PHYSICS("物理"),
    CHEMISTRY("化學"),
    BIOLOGY("生物"),
    HISTORY("歷史"),
    GEOGRAPHY("地理"),
    CIVICS("公民");

    companion object {
        fun fromLabelOrName(raw: String): HighSchoolSubject? {
            val trimmed = raw.trim()
            return entries.firstOrNull {
                it.label == trimmed || it.name.equals(trimmed, ignoreCase = true)
            }
        }
    }
}

enum class PracticeMode(val label: String) {
    SEQUENTIAL("順序"),
    RANDOM("隨機"),
    MISTAKES_ONLY("只刷錯題")
}

enum class QuestionType(val code: String) {
    SINGLE_CHOICE("SINGLE_CHOICE"),
    MULTI_CHOICE("MULTI_CHOICE");

    companion object {
        fun fromCode(raw: String?): QuestionType =
            entries.firstOrNull { it.code.equals(raw?.trim(), ignoreCase = true) } ?: SINGLE_CHOICE
    }
}

enum class DisplayThemeMode(val label: String) {
    SYSTEM("跟隨系統"),
    LIGHT("淺色紙本"),
    DARK("夜間護眼")
}

enum class FontSizeScale(val label: String, val multiplier: Float) {
    STANDARD("標準", 1.0f),
    LARGE("偏大", 1.18f)
}

enum class ExamStatus(val code: String) {
    IN_PROGRESS("IN_PROGRESS"),
    COMPLETED("COMPLETED"),
    ABANDONED("ABANDONED");

    companion object {
        fun fromCode(raw: String?): ExamStatus =
            entries.firstOrNull { it.code == raw } ?: IN_PROGRESS
    }
}

data class Deck(
    val id: String,
    val name: String,
    val isBuiltIn: Boolean = false,
    val isEnabled: Boolean = true,
    val createdAt: Long = 0L,
    val questionCount: Int = 0
)

data class QuizQuestion(
    val id: String,
    val deckId: String = BUILTIN_DECK_ID,
    val subject: HighSchoolSubject,
    val customSubjectLabel: String? = null,
    val unit: String,
    val concept: String,
    val questionType: QuestionType = QuestionType.SINGLE_CHOICE,
    val groupId: String? = null,
    val passage: String? = null,
    val prompt: String,
    val options: List<String>, // 4 choices (A..D)
    val correctIndex: Int,     // 0..3
    val correctIndices: List<Int> = listOf(correctIndex),
    val explanation: String
) {
    val displaySubjectLabel: String
        get() = customSubjectLabel?.takeIf { it.isNotBlank() } ?: subject.label

    companion object {
        const val BUILTIN_DECK_ID = "builtin_highschool_v1"
    }
}

data class QuestionProgress(
    val questionId: String,
    val attempts: Int = 0,
    val correctCount: Int = 0,
    val isInMistakeBook: Boolean = false,
    val mistakeConsecutiveCorrect: Int = 0,
    val isBookmarked: Boolean = false,
    val personalNote: String = "",
    val lastAttemptAt: Long = 0L
)

data class DailyStudyLog(
    val dateKey: String, // yyyy-MM-dd
    val answeredCount: Int = 0,
    val correctCount: Int = 0
)

data class ExamSession(
    val id: String,
    val deckScope: String,
    val subjectFilter: String?,
    val totalQuestions: Int,
    val timeLimitSec: Int,
    val remainingSec: Int,
    val status: ExamStatus,
    val scoreCount: Int = 0,
    val durationSec: Int = 0,
    val startedAt: Long = 0L,
    val finishedAt: Long = 0L
)

data class ExamAnswer(
    val id: Long = 0L,
    val sessionId: String,
    val questionId: String,
    val orderIndex: Int,
    val selectedIndex: Int? = null,
    val isFlagged: Boolean = false
)

data class SubjectStat(
    val subject: HighSchoolSubject,
    val totalQuestions: Int,
    val attemptedQuestions: Int,
    val totalAttempts: Int,
    val correctAttempts: Int,
    val mistakeCount: Int
) {
    val accuracyPercent: Int
        get() = if (totalAttempts > 0) (correctAttempts * 100) / totalAttempts else 0
}

data class ConceptWeaknessStat(
    val concept: String,
    val subject: HighSchoolSubject,
    val totalAttempts: Int,
    val correctAttempts: Int,
    val mistakeCount: Int
) {
    val accuracyPercent: Int
        get() = if (totalAttempts > 0) (correctAttempts * 100) / totalAttempts else 0
}

data class StudyPreferences(
    val dailyGoal: Int = 10,
    val mistakeGraduationThreshold: Int = 2,
    val themeMode: DisplayThemeMode = DisplayThemeMode.LIGHT,
    val fontSizeScale: FontSizeScale = FontSizeScale.STANDARD
)
