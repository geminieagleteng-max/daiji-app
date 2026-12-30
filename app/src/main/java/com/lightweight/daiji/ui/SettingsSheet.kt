package com.lightweight.daiji.ui

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lightweight.daiji.data.DeckImportPreview
import com.lightweight.daiji.data.ImportExportManager
import com.lightweight.daiji.model.Deck
import com.lightweight.daiji.model.DisplayThemeMode
import com.lightweight.daiji.model.FontSizeScale
import com.lightweight.daiji.model.StudyPreferences
import com.lightweight.daiji.ui.components.SeriesAlertDialog
import com.lightweight.daiji.ui.components.SeriesFullScreenDetailDialog
import com.lightweight.daiji.ui.components.SeriesOutlinedButton
import com.lightweight.daiji.ui.components.SeriesPrimaryButton
import com.lightweight.daiji.ui.components.SeriesSectionCard
import com.lightweight.daiji.ui.theme.SeriesAccent
import com.lightweight.daiji.ui.theme.SeriesDimens
import com.lightweight.daiji.ui.theme.SeriesShapes
import com.lightweight.daiji.ui.theme.SeriesTheme

private val dailyGoalOptions = listOf(5, 10, 20, 30)
private val graduationOptions = listOf(1, 2, 3)

private fun readTextFromUri(context: Context, uri: Uri): String? = runCatching {
    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
}.getOrNull()

private fun writeTextToUri(context: Context, uri: Uri, content: String): Boolean = runCatching {
    context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
        it.write(content)
    }
    true
}.getOrDefault(false)

private fun resolveFileName(context: Context, uri: Uri): String {
    runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val name = c.getString(0)
                if (!name.isNullOrBlank()) return name
            }
        }
    }
    return uri.lastPathSegment?.substringAfterLast('/') ?: "custom_deck.json"
}

@Composable
fun SettingsSheet(
    accent: SeriesAccent,
    preferences: StudyPreferences,
    decks: List<Deck>,
    pendingImportPreview: DeckImportPreview?,
    onSelectAccent: (SeriesAccent) -> Unit,
    onUpdatePreferences: (StudyPreferences) -> Unit,
    onToggleDeckEnabled: (String, Boolean) -> Unit,
    onDeleteCustomDeck: (String) -> Unit,
    onPreviewImportDeck: (String, String) -> Unit,
    onConfirmImportDeck: () -> Unit,
    onDismissImportPreview: () -> Unit,
    onBuildBackupJson: () -> String,
    onRestoreBackupJson: (String) -> Unit,
    onShowStatus: (String) -> Unit,
    onRequestReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = SeriesTheme.colors
    val context = LocalContext.current

    val importDeckLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = readTextFromUri(context, uri)
            if (text != null) {
                onPreviewImportDeck(resolveFileName(context, uri), text)
            } else {
                onShowStatus("無法讀取所選檔案")
            }
        }
    }

    val saveSampleJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val ok = writeTextToUri(context, uri, ImportExportManager.generateSampleJson())
            onShowStatus(if (ok) "已匯出 JSON 題庫範本" else "匯出範本失敗")
        }
    }

    val saveSampleCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            val ok = writeTextToUri(context, uri, ImportExportManager.generateSampleCsv())
            onShowStatus(if (ok) "已匯出 CSV 題庫範本" else "匯出範本失敗")
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val ok = writeTextToUri(context, uri, onBuildBackupJson())
            onShowStatus(if (ok) "已匯出學習紀錄備份檔" else "匯出備份失敗")
        }
    }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = readTextFromUri(context, uri)
            if (text != null) {
                onRestoreBackupJson(text)
            } else {
                onShowStatus("無法讀取備份檔")
            }
        }
    }

    SeriesFullScreenDetailDialog(
        title = "偏好與設定",
        tag = "設定",
        onDismiss = onDismiss
    ) {
        // 1. 題包管理與自訂匯入
        SeriesSectionCard(title = "題包管理（Deck）") {
            if (decks.isEmpty()) {
                Text(
                    text = "內建高中全科精選題庫",
                    color = colors.inkPrimary,
                    fontSize = 13.sp
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    decks.forEach { deck ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.paperBg, SeriesShapes.Badge)
                                .border(SeriesDimens.HairlineWidth, colors.hairline, SeriesShapes.Badge)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = deck.name,
                                    color = colors.inkPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${deck.questionCount} 題 · ${if (deck.isBuiltIn) "內建題包" else "自訂匯入"}",
                                    color = colors.inkMuted,
                                    fontSize = 11.sp
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!deck.isBuiltIn) {
                                    IconButton(
                                        onClick = { onDeleteCustomDeck(deck.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "刪除題包",
                                            tint = colors.wrong,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Switch(
                                    checked = deck.isEnabled,
                                    onCheckedChange = { enabled -> onToggleDeckEnabled(deck.id, enabled) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = colors.accent
                                    )
                                )
                            }
                        }
                    }
                }
            }

            SeriesPrimaryButton(
                text = "匯入自訂題庫（JSON / CSV）",
                icon = Icons.Outlined.FileUpload,
                onClick = {
                    importDeckLauncher.launch(arrayOf("application/json", "text/csv", "text/comma-separated-values", "text/plain", "*/*"))
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SeriesOutlinedButton(
                    text = "JSON 範本",
                    icon = Icons.Outlined.Description,
                    onClick = { saveSampleJsonLauncher.launch("daiji_sample_deck.json") },
                    modifier = Modifier.weight(1f)
                )
                SeriesOutlinedButton(
                    text = "CSV 範本",
                    icon = Icons.Outlined.Description,
                    onClick = { saveSampleCsvLauncher.launch("daiji_sample_deck.csv") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 2. 學習偏好
        SeriesSectionCard(title = "學習節奏與錯題規則") {
            Text(
                text = "每日刷題目標",
                color = colors.inkSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                dailyGoalOptions.forEach { goal ->
                    FilterChip(
                        selected = preferences.dailyGoal == goal,
                        onClick = { onUpdatePreferences(preferences.copy(dailyGoal = goal)) },
                        label = { Text("$goal 題", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentSoft,
                            selectedLabelColor = colors.accent
                        )
                    )
                }
            }

            Text(
                text = "錯題自動畢業門檻（連對次數）",
                color = colors.inkSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                graduationOptions.forEach { times ->
                    FilterChip(
                        selected = preferences.mistakeGraduationThreshold == times,
                        onClick = {
                            onUpdatePreferences(preferences.copy(mistakeGraduationThreshold = times))
                        },
                        label = { Text("連對 $times 次", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentSoft,
                            selectedLabelColor = colors.accent
                        )
                    )
                }
            }
            Text(
                text = "錯題本中的題目連續答對達門檻後將自動移出；若期間再次答錯則連對歸零。",
                color = colors.inkMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }

        // 3. 外觀與閱讀舒適度
        SeriesSectionCard(title = "外觀與閱讀體驗") {
            Text(
                text = "系列印章主題色",
                color = colors.inkSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SeriesAccent.entries.forEach { item ->
                    val selected = item == accent
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .background(item.primary, SeriesShapes.Badge)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) colors.inkPrimary else colors.hairline,
                                shape = SeriesShapes.Badge
                            )
                            .clickable { onSelectAccent(item) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Text("✓", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Text(
                text = "夜間護眼模式",
                color = colors.inkSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DisplayThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = preferences.themeMode == mode,
                        onClick = { onUpdatePreferences(preferences.copy(themeMode = mode)) },
                        label = { Text(mode.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentSoft,
                            selectedLabelColor = colors.accent
                        )
                    )
                }
            }

            Text(
                text = "題目與解析字體大小",
                color = colors.inkSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FontSizeScale.entries.forEach { scale ->
                    FilterChip(
                        selected = preferences.fontSizeScale == scale,
                        onClick = { onUpdatePreferences(preferences.copy(fontSizeScale = scale)) },
                        label = { Text(scale.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentSoft,
                            selectedLabelColor = colors.accent
                        )
                    )
                }
            }
        }

        // 4. 資料備份與重置
        SeriesSectionCard(title = "學習紀錄備份與管理") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SeriesOutlinedButton(
                    text = "匯出備份",
                    icon = Icons.Outlined.Backup,
                    onClick = { exportBackupLauncher.launch("daiji_backup.json") },
                    modifier = Modifier.weight(1f)
                )
                SeriesOutlinedButton(
                    text = "還原備份",
                    icon = Icons.Outlined.Restore,
                    onClick = { restoreBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier.weight(1f)
                )
            }
            SeriesOutlinedButton(
                text = "重置所有作答紀錄",
                icon = Icons.Outlined.RestartAlt,
                onClick = onRequestReset
            )
        }
    }

    // 匯入格式檢核預覽對話框
    pendingImportPreview?.let { preview ->
        SeriesAlertDialog(
            title = "題包匯入檢核",
            icon = Icons.Outlined.FileUpload,
            confirmText = if (preview.validQuestions.isNotEmpty()) "匯入 ${preview.validQuestions.size} 題" else "知道了",
            dismissText = "取消",
            onConfirm = {
                if (preview.validQuestions.isNotEmpty()) {
                    onConfirmImportDeck()
                } else {
                    onDismissImportPreview()
                }
            },
            onDismiss = onDismissImportPreview
        ) {
            Text(
                text = "題包名稱：${preview.deckName}",
                color = colors.inkPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "有效題目：${preview.validQuestions.size} 題 · 格式錯誤：${preview.errors.size} 筆",
                color = if (preview.errors.isEmpty()) colors.correct else colors.accent,
                fontSize = 12.sp
            )
            if (preview.errors.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.wrongSoft, SeriesShapes.Badge)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    preview.errors.take(6).forEach { err ->
                        Text(text = "• $err", color = colors.wrong, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                    if (preview.errors.size > 6) {
                        Text(
                            text = "…以及另外 ${preview.errors.size - 6} 筆錯誤",
                            color = colors.wrong,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
