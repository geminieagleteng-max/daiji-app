package com.lightweight.daiji.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "decks")
data class DeckEntity(
    @PrimaryKey val id: String,
    val name: String,
    val isBuiltIn: Boolean,
    val isEnabled: Boolean,
    val createdAt: Long
)

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = DeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["deckId"]),
        Index(value = ["subject"]),
        Index(value = ["concept"])
    ]
)
data class QuestionEntity(
    @PrimaryKey val id: String,
    val deckId: String,
    val subject: String,
    val customSubjectLabel: String?,
    val unit: String,
    val concept: String,
    val questionType: String,
    val groupId: String?,
    val passage: String?,
    val prompt: String,
    val optionsJson: String,
    val correctIndex: Int,
    val correctIndicesJson: String,
    val explanation: String
)

@Entity(tableName = "question_progress")
data class QuestionProgressEntity(
    @PrimaryKey val questionId: String,
    val attempts: Int,
    val correctCount: Int,
    val isInMistakeBook: Boolean,
    val mistakeConsecutiveCorrect: Int,
    val isBookmarked: Boolean,
    val personalNote: String,
    val lastAttemptAt: Long
)

@Entity(tableName = "daily_study_logs")
data class DailyStudyLogEntity(
    @PrimaryKey val dateKey: String,
    val answeredCount: Int,
    val correctCount: Int
)

@Entity(
    tableName = "exam_sessions",
    indices = [Index(value = ["status"]), Index(value = ["startedAt"])]
)
data class ExamSessionEntity(
    @PrimaryKey val id: String,
    val deckScope: String,
    val subjectFilter: String?,
    val totalQuestions: Int,
    val timeLimitSec: Int,
    val remainingSec: Int,
    val status: String,
    val scoreCount: Int,
    val durationSec: Int,
    val startedAt: Long,
    val finishedAt: Long
)

@Entity(
    tableName = "exam_answers",
    foreignKeys = [
        ForeignKey(
            entity = ExamSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sessionId"]), Index(value = ["questionId"])]
)
data class ExamAnswerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sessionId: String,
    val questionId: String,
    val orderIndex: Int,
    val selectedIndex: Int?,
    val isFlagged: Boolean
)
