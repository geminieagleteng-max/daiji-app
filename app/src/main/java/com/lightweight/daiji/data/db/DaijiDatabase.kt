package com.lightweight.daiji.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DeckEntity::class,
        QuestionEntity::class,
        QuestionProgressEntity::class,
        DailyStudyLogEntity::class,
        ExamSessionEntity::class,
        ExamAnswerEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DaijiDatabase : RoomDatabase() {
    abstract fun daijiDao(): DaijiDao

    companion object {
        @Volatile
        private var INSTANCE: DaijiDatabase? = null

        fun getInstance(context: Context): DaijiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DaijiDatabase::class.java,
                    "daiji_mvp.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
