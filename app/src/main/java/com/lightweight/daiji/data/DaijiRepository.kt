package com.lightweight.daiji.data

import android.content.Context
import com.lightweight.daiji.model.QuestionProgress
import com.lightweight.daiji.ui.theme.BrandConfig
import com.lightweight.daiji.ui.theme.SeriesAccent
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class DaijiSnapshot(
    val progressMap: Map<String, QuestionProgress> = emptyMap(),
    val currentStreak: Int = 0,
    val bestStreak: Int = 0
)

class DaijiRepository(context: Context) {
    private val appContext = context.applicationContext
    private val dataFile = File(appContext.filesDir, "daiji_progress.json")
    private val prefs = appContext.getSharedPreferences("daiji_prefs", Context.MODE_PRIVATE)

    fun loadAccent(): SeriesAccent {
        val saved = prefs.getString("series_accent", BrandConfig.ACCENT.name)
        return SeriesAccent.entries.firstOrNull { it.name == saved } ?: BrandConfig.ACCENT
    }

    fun saveAccent(accent: SeriesAccent) {
        prefs.edit().putString("series_accent", accent.name).apply()
    }

    fun loadSnapshot(): DaijiSnapshot {
        if (!dataFile.exists()) return DaijiSnapshot()
        return runCatching {
            val root = JSONObject(dataFile.readText(Charsets.UTF_8))
            val arr = root.optJSONArray("records") ?: JSONArray()
            val map = buildMap<String, QuestionProgress> {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("questionId").trim()
                    if (id.isNotEmpty()) {
                        put(
                            id,
                            QuestionProgress(
                                questionId = id,
                                attempts = obj.optInt("attempts", 0),
                                correctCount = obj.optInt("correctCount", 0),
                                isInMistakeBook = obj.optBoolean("isInMistakeBook", false),
                                isBookmarked = obj.optBoolean("isBookmarked", false)
                            )
                        )
                    }
                }
            }
            DaijiSnapshot(
                progressMap = map,
                currentStreak = root.optInt("currentStreak", 0),
                bestStreak = root.optInt("bestStreak", 0)
            )
        }.getOrElse { DaijiSnapshot() }
    }

    fun saveSnapshot(snapshot: DaijiSnapshot) {
        val arr = JSONArray()
        snapshot.progressMap.values.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("questionId", p.questionId)
                    put("attempts", p.attempts)
                    put("correctCount", p.correctCount)
                    put("isInMistakeBook", p.isInMistakeBook)
                    put("isBookmarked", p.isBookmarked)
                }
            )
        }
        val root = JSONObject().apply {
            put("version", 1)
            put("currentStreak", snapshot.currentStreak)
            put("bestStreak", snapshot.bestStreak)
            put("records", arr)
        }
        dataFile.writeText(root.toString(2), Charsets.UTF_8)
    }
}
