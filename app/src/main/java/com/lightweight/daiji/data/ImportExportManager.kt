package com.lightweight.daiji.data

import com.lightweight.daiji.model.DailyStudyLog
import com.lightweight.daiji.model.DisplayThemeMode
import com.lightweight.daiji.model.FontSizeScale
import com.lightweight.daiji.model.HighSchoolSubject
import com.lightweight.daiji.model.QuestionProgress
import com.lightweight.daiji.model.QuestionType
import com.lightweight.daiji.model.QuizQuestion
import com.lightweight.daiji.model.StudyPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class DeckImportPreview(
    val deckId: String,
    val deckName: String,
    val validQuestions: List<QuizQuestion>,
    val errors: List<String>
)

data class BackupPayload(
    val progressList: List<QuestionProgress>,
    val dailyLogs: List<DailyStudyLog>,
    val currentStreak: Int,
    val bestStreak: Int,
    val preferences: StudyPreferences
)

object ImportExportManager {

    fun parseDeckFile(fileName: String, rawText: String): DeckImportPreview {
        val cleanName = fileName
            .substringBeforeLast('.')
            .trim()
            .ifBlank { "自訂題包" }
        val deckId = "custom_${UUID.randomUUID().toString().take(8)}"
        val trimmed = rawText.trimStart('\uFEFF').trim()

        return if (fileName.endsWith(".csv", ignoreCase = true) || (!trimmed.startsWith("{") && !trimmed.startsWith("["))) {
            parseCsvDeck(deckId, cleanName, trimmed)
        } else {
            parseJsonDeck(deckId, cleanName, trimmed)
        }
    }

    private fun parseJsonDeck(deckId: String, defaultName: String, text: String): DeckImportPreview {
        val errors = mutableListOf<String>()
        val valid = mutableListOf<QuizQuestion>()
        var deckName = defaultName

        val array = runCatching {
            if (text.startsWith("{")) {
                val root = JSONObject(text)
                deckName = root.optString("deckName").trim().ifBlank { defaultName }
                root.optJSONArray("questions") ?: JSONArray()
            } else {
                JSONArray(text)
            }
        }.getOrElse { e ->
            return DeckImportPreview(
                deckId = deckId,
                deckName = defaultName,
                validQuestions = emptyList(),
                errors = listOf("JSON 格式無法解析：${e.message ?: "語法錯誤"}")
            )
        }

        for (i in 0 until array.length()) {
            val rowNum = i + 1
            val obj = array.optJSONObject(i)
            if (obj == null) {
                errors.add("第 $rowNum 筆：不是有效的 JSON 物件")
                continue
            }
            val subjectRaw = obj.optString("subject").trim()
            val prompt = obj.optString("prompt").trim()
            if (prompt.isBlank()) {
                errors.add("第 $rowNum 筆：缺少題幹 (prompt)")
                continue
            }

            val options = extractJsonOptions(obj)
            if (options.size < 4 || options.any { it.isBlank() }) {
                errors.add("第 $rowNum 筆：必須提供 4 個非空選項 (options 或 optionA~D)")
                continue
            }

            val answerIdx = parseAnswerIndex(obj.opt("answer") ?: obj.opt("correctIndex"))
            if (answerIdx == null) {
                errors.add("第 $rowNum 筆：答案格式無效（請填 A~D 或 0~3）")
                continue
            }

            val matchedSubject = HighSchoolSubject.fromLabelOrName(subjectRaw)
            val qId = obj.optString("id").trim().ifBlank { "${deckId}_q${rowNum}" }

            valid.add(
                QuizQuestion(
                    id = "${deckId}_$qId",
                    deckId = deckId,
                    subject = matchedSubject ?: HighSchoolSubject.CHINESE,
                    customSubjectLabel = if (matchedSubject == null && subjectRaw.isNotBlank()) subjectRaw else null,
                    unit = obj.optString("unit").trim().ifBlank { "自訂單元" },
                    concept = obj.optString("concept").trim().ifBlank { "自訂考點" },
                    questionType = QuestionType.fromCode(obj.optString("questionType")),
                    groupId = obj.optString("groupId").trim().ifBlank { null },
                    passage = obj.optString("passage").trim().ifBlank { null },
                    prompt = prompt,
                    options = options.take(4),
                    correctIndex = answerIdx,
                    correctIndices = listOf(answerIdx),
                    explanation = obj.optString("explanation").trim().ifBlank { "（本題未附詳解）" }
                )
            )
        }

        return DeckImportPreview(
            deckId = deckId,
            deckName = deckName,
            validQuestions = valid,
            errors = errors
        )
    }

    private fun extractJsonOptions(obj: JSONObject): List<String> {
        val arr = obj.optJSONArray("options")
        if (arr != null && arr.length() >= 4) {
            return (0 until 4).map { arr.optString(it).trim() }
        }
        return listOf(
            obj.optString("optionA").trim(),
            obj.optString("optionB").trim(),
            obj.optString("optionC").trim(),
            obj.optString("optionD").trim()
        )
    }

    private fun parseCsvDeck(deckId: String, deckName: String, text: String): DeckImportPreview {
        val rows = parseCsvRows(text)
        if (rows.size < 2) {
            return DeckImportPreview(
                deckId = deckId,
                deckName = deckName,
                validQuestions = emptyList(),
                errors = listOf("CSV 內容不足（至少需包含標題列與 1 筆題目）")
            )
        }

        val headers = rows.first().map { it.trim().lowercase() }
        fun idxOf(vararg names: String): Int = headers.indexOfFirst { h -> names.any { it.equals(h, ignoreCase = true) } }

        val subjectCol = idxOf("subject", "科目")
        val unitCol = idxOf("unit", "單元")
        val conceptCol = idxOf("concept", "考點")
        val promptCol = idxOf("prompt", "question", "題目", "題幹")
        val optACol = idxOf("optiona", "a", "選項a")
        val optBCol = idxOf("optionb", "b", "選項b")
        val optCCol = idxOf("optionc", "c", "選項c")
        val optDCol = idxOf("optiond", "d", "選項d")
        val ansCol = idxOf("answer", "correctindex", "答案", "正解")
        val expCol = idxOf("explanation", "詳解", "解析")

        if (promptCol < 0 || optACol < 0 || optBCol < 0 || optCCol < 0 || optDCol < 0 || ansCol < 0) {
            return DeckImportPreview(
                deckId = deckId,
                deckName = deckName,
                validQuestions = emptyList(),
                errors = listOf("CSV 標題列缺少必要欄位（需包含 prompt, optionA, optionB, optionC, optionD, answer）")
            )
        }

        val valid = mutableListOf<QuizQuestion>()
        val errors = mutableListOf<String>()

        for (r in 1 until rows.size) {
            val row = rows[r]
            if (row.all { it.isBlank() }) continue
            val rowNum = r + 1

            fun cell(idx: Int): String = if (idx >= 0) row.getOrElse(idx) { "" }.trim() else ""

            val prompt = cell(promptCol)
            if (prompt.isBlank()) {
                errors.add("第 $rowNum 列：缺少題幹")
                continue
            }
            val opts = listOf(cell(optACol), cell(optBCol), cell(optCCol), cell(optDCol))
            if (opts.any { it.isBlank() }) {
                errors.add("第 $rowNum 列：選項 A~D 不完整")
                continue
            }
            val answerIdx = parseAnswerIndex(cell(ansCol))
            if (answerIdx == null) {
                errors.add("第 $rowNum 列：答案「${cell(ansCol)}」無效（請填 A~D 或 0~3）")
                continue
            }
            val subjectRaw = cell(subjectCol)
            val matchedSubject = HighSchoolSubject.fromLabelOrName(subjectRaw)

            valid.add(
                QuizQuestion(
                    id = "${deckId}_row$rowNum",
                    deckId = deckId,
                    subject = matchedSubject ?: HighSchoolSubject.CHINESE,
                    customSubjectLabel = if (matchedSubject == null && subjectRaw.isNotBlank()) subjectRaw else null,
                    unit = cell(unitCol).ifBlank { "自訂單元" },
                    concept = cell(conceptCol).ifBlank { "自訂考點" },
                    prompt = prompt,
                    options = opts,
                    correctIndex = answerIdx,
                    correctIndices = listOf(answerIdx),
                    explanation = cell(expCol).ifBlank { "（本題未附詳解）" }
                )
            )
        }

        return DeckImportPreview(
            deckId = deckId,
            deckName = deckName,
            validQuestions = valid,
            errors = errors
        )
    }

    private fun parseAnswerIndex(raw: Any?): Int? {
        val s = raw?.toString()?.trim()?.uppercase() ?: return null
        return when (s) {
            "A", "0" -> 0
            "B", "1" -> 1
            "C", "2" -> 2
            "D", "3" -> 3
            else -> null
        }
    }

    private fun parseCsvRows(input: String): List<List<String>> {
        val result = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < input.length) {
            val c = input[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < input.length && input[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    field.append(c)
                }
            } else {
                when (c) {
                    '"' -> inQuotes = true
                    ',' -> {
                        currentRow.add(field.toString())
                        field.clear()
                    }
                    '\r' -> Unit
                    '\n' -> {
                        currentRow.add(field.toString())
                        field.clear()
                        result.add(currentRow.toList())
                        currentRow.clear()
                    }
                    else -> field.append(c)
                }
            }
            i++
        }
        if (field.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(field.toString())
            result.add(currentRow.toList())
        }
        return result
    }

    fun generateSampleJson(): String = JSONObject().apply {
        put("deckName", "我的段考衝刺題包")
        put(
            "questions",
            JSONArray().apply {
                put(
                    JSONObject().apply {
                        put("subject", "數學")
                        put("unit", "指數與對數")
                        put("concept", "對數換底公式")
                        put("prompt", "計算 log₂ 8 + log₃ 9 的值為何？")
                        put("options", JSONArray(listOf("3", "4", "5", "6")))
                        put("answer", "C")
                        put("explanation", "log₂ 8 = 3，log₃ 9 = 2，相加得 5。")
                    }
                )
                put(
                    JSONObject().apply {
                        put("subject", "英文")
                        put("unit", "核心文法")
                        put("concept", "被動語態")
                        put("prompt", "This historic bridge ______ in 1935 and is still in use today.")
                        put("options", JSONArray(listOf("built", "was built", "has built", "is building")))
                        put("answer", "B")
                        put("explanation", "橋樑是「被建造」，且有過去時間 in 1935，故選過去被動 was built。")
                    }
                )
            }
        )
    }.toString(2)

    fun generateSampleCsv(): String = buildString {
        appendLine("subject,unit,concept,prompt,optionA,optionB,optionC,optionD,answer,explanation")
        appendLine("數學,指數與對數,對數運算,計算 log₂ 8 + log₃ 9 的值為何？,3,4,5,6,C,log₂ 8 = 3 且 log₃ 9 = 2，相加得 5。")
        appendLine("物理,運動學,平均速度,一車在 10 秒內沿直線前進 150 公尺，平均速度為何？,10 m/s,15 m/s,20 m/s,25 m/s,B,平均速度 = 位移 / 時間 = 150 / 10 = 15 m/s。")
    }

    fun exportBackupJson(
        progressMap: Map<String, QuestionProgress>,
        dailyLogs: List<DailyStudyLog>,
        currentStreak: Int,
        bestStreak: Int,
        preferences: StudyPreferences
    ): String {
        val recordsArr = JSONArray()
        progressMap.values.forEach { p ->
            recordsArr.put(
                JSONObject().apply {
                    put("questionId", p.questionId)
                    put("attempts", p.attempts)
                    put("correctCount", p.correctCount)
                    put("isInMistakeBook", p.isInMistakeBook)
                    put("mistakeConsecutiveCorrect", p.mistakeConsecutiveCorrect)
                    put("isBookmarked", p.isBookmarked)
                    put("personalNote", p.personalNote)
                    put("lastAttemptAt", p.lastAttemptAt)
                }
            )
        }
        val logsArr = JSONArray()
        dailyLogs.forEach { log ->
            logsArr.put(
                JSONObject().apply {
                    put("dateKey", log.dateKey)
                    put("answeredCount", log.answeredCount)
                    put("correctCount", log.correctCount)
                }
            )
        }
        val prefsObj = JSONObject().apply {
            put("dailyGoal", preferences.dailyGoal)
            put("mistakeGraduationThreshold", preferences.mistakeGraduationThreshold)
            put("themeMode", preferences.themeMode.name)
            put("fontSizeScale", preferences.fontSizeScale.name)
        }
        return JSONObject().apply {
            put("format", "daiji_backup_v2")
            put("exportedAt", System.currentTimeMillis())
            put("currentStreak", currentStreak)
            put("bestStreak", bestStreak)
            put("preferences", prefsObj)
            put("records", recordsArr)
            put("dailyLogs", logsArr)
        }.toString(2)
    }

    fun parseBackupJson(rawText: String): Result<BackupPayload> = runCatching {
        val root = JSONObject(rawText.trimStart('\uFEFF').trim())
        val recordsArr = root.optJSONArray("records") ?: JSONArray()
        val progressList = buildList {
            for (i in 0 until recordsArr.length()) {
                val obj = recordsArr.optJSONObject(i) ?: continue
                val id = obj.optString("questionId").trim()
                if (id.isNotEmpty()) {
                    add(
                        QuestionProgress(
                            questionId = id,
                            attempts = obj.optInt("attempts", 0),
                            correctCount = obj.optInt("correctCount", 0),
                            isInMistakeBook = obj.optBoolean("isInMistakeBook", false),
                            mistakeConsecutiveCorrect = obj.optInt("mistakeConsecutiveCorrect", 0),
                            isBookmarked = obj.optBoolean("isBookmarked", false),
                            personalNote = obj.optString("personalNote", ""),
                            lastAttemptAt = obj.optLong("lastAttemptAt", 0L)
                        )
                    )
                }
            }
        }
        val logsArr = root.optJSONArray("dailyLogs") ?: JSONArray()
        val dailyLogs = buildList {
            for (i in 0 until logsArr.length()) {
                val obj = logsArr.optJSONObject(i) ?: continue
                val dateKey = obj.optString("dateKey").trim()
                if (dateKey.isNotEmpty()) {
                    add(
                        DailyStudyLog(
                            dateKey = dateKey,
                            answeredCount = obj.optInt("answeredCount", 0),
                            correctCount = obj.optInt("correctCount", 0)
                        )
                    )
                }
            }
        }
        val prefsObj = root.optJSONObject("preferences")
        val preferences = if (prefsObj != null) {
            StudyPreferences(
                dailyGoal = prefsObj.optInt("dailyGoal", 10).coerceIn(5, 100),
                mistakeGraduationThreshold = prefsObj.optInt("mistakeGraduationThreshold", 2).coerceIn(1, 5),
                themeMode = DisplayThemeMode.entries.firstOrNull { it.name == prefsObj.optString("themeMode") }
                    ?: DisplayThemeMode.LIGHT,
                fontSizeScale = FontSizeScale.entries.firstOrNull { it.name == prefsObj.optString("fontSizeScale") }
                    ?: FontSizeScale.STANDARD
            )
        } else {
            StudyPreferences()
        }

        BackupPayload(
            progressList = progressList,
            dailyLogs = dailyLogs,
            currentStreak = root.optInt("currentStreak", 0),
            bestStreak = root.optInt("bestStreak", 0),
            preferences = preferences
        )
    }
}
