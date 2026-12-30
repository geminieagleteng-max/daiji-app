package com.lightweight.daiji.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface DaijiDao {

    // --- Decks ---
    @Query("SELECT * FROM decks ORDER BY isBuiltIn DESC, createdAt ASC")
    suspend fun getAllDecks(): List<DeckEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDeck(deck: DeckEntity)

    @Query("UPDATE decks SET isEnabled = :enabled WHERE id = :deckId")
    suspend fun setDeckEnabled(deckId: String, enabled: Boolean)

    @Query("DELETE FROM decks WHERE id = :deckId AND isBuiltIn = 0")
    suspend fun deleteCustomDeck(deckId: String)

    // --- Questions ---
    @Query("SELECT * FROM questions")
    suspend fun getAllQuestions(): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE deckId IN (SELECT id FROM decks WHERE isEnabled = 1)")
    suspend fun getEnabledQuestions(): List<QuestionEntity>

    @Query("SELECT COUNT(*) FROM questions WHERE deckId = :deckId")
    suspend fun countQuestionsInDeck(deckId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestions(questions: List<QuestionEntity>)

    @Query("DELETE FROM questions WHERE deckId = :deckId")
    suspend fun deleteQuestionsByDeck(deckId: String)

    @Transaction
    suspend fun replaceDeckWithQuestions(deck: DeckEntity, questions: List<QuestionEntity>) {
        upsertDeck(deck)
        deleteQuestionsByDeck(deck.id)
        upsertQuestions(questions)
    }

    // --- Question Progress ---
    @Query("SELECT * FROM question_progress")
    suspend fun getAllProgress(): List<QuestionProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: QuestionProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllProgress(items: List<QuestionProgressEntity>)

    @Query("DELETE FROM question_progress")
    suspend fun clearAllProgress()

    // --- Daily Study Logs ---
    @Query("SELECT * FROM daily_study_logs ORDER BY dateKey DESC")
    suspend fun getAllDailyLogs(): List<DailyStudyLogEntity>

    @Query("SELECT * FROM daily_study_logs WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyLog(dateKey: String): DailyStudyLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(log: DailyStudyLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLogs(logs: List<DailyStudyLogEntity>)

    @Query("DELETE FROM daily_study_logs")
    suspend fun clearAllDailyLogs()

    // --- Exam Sessions & Answers ---
    @Query("SELECT * FROM exam_sessions WHERE status = 'IN_PROGRESS' ORDER BY startedAt DESC LIMIT 1")
    suspend fun getInProgressExamSession(): ExamSessionEntity?

    @Query("SELECT * FROM exam_sessions WHERE status = 'COMPLETED' ORDER BY finishedAt DESC LIMIT :limit")
    suspend fun getCompletedExamSessions(limit: Int = 20): List<ExamSessionEntity>

    @Query("SELECT * FROM exam_answers WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
    suspend fun getExamAnswers(sessionId: String): List<ExamAnswerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExamSession(session: ExamSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExamAnswers(answers: List<ExamAnswerEntity>)

    @Query("DELETE FROM exam_answers WHERE sessionId = :sessionId")
    suspend fun deleteExamAnswers(sessionId: String)

    @Query("DELETE FROM exam_sessions")
    suspend fun clearAllExamSessions()

    @Transaction
    suspend fun saveExamSessionWithAnswers(session: ExamSessionEntity, answers: List<ExamAnswerEntity>) {
        upsertExamSession(session)
        deleteExamAnswers(session.id)
        upsertExamAnswers(answers)
    }
}
