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
    CIVICS("公民")
}

enum class PracticeMode(val label: String) {
    SEQUENTIAL("順序"),
    RANDOM("隨機"),
    MISTAKES_ONLY("只刷錯題")
}

data class QuizQuestion(
    val id: String,
    val subject: HighSchoolSubject,
    val unit: String,
    val concept: String,
    val prompt: String,
    val options: List<String>, // 4 choices (A..D)
    val correctIndex: Int,     // 0..3
    val explanation: String
)

data class QuestionProgress(
    val questionId: String,
    val attempts: Int = 0,
    val correctCount: Int = 0,
    val isInMistakeBook: Boolean = false,
    val isBookmarked: Boolean = false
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
