package com.lightweight.daiji.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.OutlinedFlag
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.lightweight.daiji.model.HighSchoolSubject
import com.lightweight.daiji.model.QuizQuestion
import com.lightweight.daiji.ui.components.SeriesAlertDialog
import com.lightweight.daiji.ui.components.SeriesFilterChipRow
import com.lightweight.daiji.ui.components.SeriesFullScreenDetailDialog
import com.lightweight.daiji.ui.components.SeriesListCard
import com.lightweight.daiji.ui.components.SeriesOutlinedButton
import com.lightweight.daiji.ui.components.SeriesPrimaryButton
import com.lightweight.daiji.ui.components.SeriesSectionCard
import com.lightweight.daiji.ui.components.SeriesTag
import com.lightweight.daiji.ui.theme.SeriesDimens
import com.lightweight.daiji.ui.theme.SeriesShapes
import com.lightweight.daiji.ui.theme.SeriesTheme
import kotlinx.coroutines.delay

private val examOptionLetters = listOf("A", "B", "C", "D")
private val examCountOptions = listOf(5, 10, 20)
private val examPaceOptions = listOf(
    0 to "不限時",
    60 to "每題 1 分",
    90 to "每題 1.5 分"
)

fun formatExamTime(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return "%02d:%02d".format(m, s)
}

@Composable
fun ExamSetupDialog(
    allQuestions: List<QuizQuestion>,
    initialSubject: HighSchoolSubject?,
    onStart: (subject: HighSchoolSubject?, count: Int, secondsPerQuestion: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = SeriesTheme.colors
    var selectedSubject by remember { mutableStateOf(initialSubject) }
    var selectedCount by remember { mutableIntStateOf(10) }
    var selectedSecPerQ by remember { mutableIntStateOf(60) }

    val availableCount = remember(allQuestions, selectedSubject) {
        allQuestions.count { selectedSubject == null || it.subject == selectedSubject }
    }
    val actualCount = selectedCount.coerceAtMost(availableCount)
    val totalMinutes = if (selectedSecPerQ > 0) (actualCount * selectedSecPerQ) / 60f else 0f

    SeriesAlertDialog(
        title = "限時小測驗設定",
        icon = Icons.Outlined.Timer,
        confirmText = if (availableCount > 0) "開始測驗 ($actualCount 題)" else "無可用題目",
        dismissText = "取消",
        onConfirm = {
            if (availableCount > 0) {
                onStart(selectedSubject, actualCount, selectedSecPerQ)
            }
        },
        onDismiss = onDismiss
    ) {
        Text("測驗科目（可用 $availableCount 題）", color = colors.inkSecondary, fontSize = 12.sp)
        SeriesFilterChipRow(
            items = HighSchoolSubject.entries,
            selectedItem = selectedSubject,
            labelOf = { it.label },
            onSelect = { selectedSubject = it },
            allLabel = "全科"
        )

        Text("測驗題數", color = colors.inkSecondary, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            examCountOptions.forEach { count ->
                FilterChip(
                    selected = selectedCount == count,
                    onClick = { selectedCount = count },
                    label = { Text("$count 題", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.accentSoft,
                        selectedLabelColor = colors.accent
                    )
                )
            }
        }

        Text("計時規則", color = colors.inkSecondary, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            examPaceOptions.forEach { (sec, label) ->
                FilterChip(
                    selected = selectedSecPerQ == sec,
                    onClick = { selectedSecPerQ = sec },
                    label = { Text(label, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.accentSoft,
                        selectedLabelColor = colors.accent
                    )
                )
            }
        }

        val summary = if (selectedSecPerQ > 0) {
            "本次將隨機抽選 $actualCount 題，限時 ${"%.1f".format(totalMinutes).removeSuffix(".0")} 分鐘；交卷後統一批改，切出 App 會自動暫停並保留進度。"
        } else {
            "本次將隨機抽選 $actualCount 題（不限時），交卷後統一批改並匯入錯題本。"
        }
        Text(text = summary, color = colors.inkMuted, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExamRunnerScreen(
    exam: ActiveExamState,
    onSelectAnswer: (Int) -> Unit,
    onToggleFlag: () -> Unit,
    onJumpTo: (Int) -> Unit,
    onTick: () -> Unit,
    onPersistBackground: () -> Unit,
    onPauseAndExit: () -> Unit,
    onSubmit: () -> Unit
) {
    val colors = SeriesTheme.colors
    val fontScale = SeriesTheme.fontScale
    val lifecycleOwner = LocalLifecycleOwner.current

    var isPausedByLifecycle by remember { mutableStateOf(false) }
    var showOverviewDialog by remember { mutableStateOf(false) }
    var showSubmitConfirm by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    isPausedByLifecycle = true
                    onPersistBackground()
                }
                Lifecycle.Event.ON_START -> {
                    isPausedByLifecycle = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(exam.session.id, isPausedByLifecycle) {
        while (!isPausedByLifecycle) {
            delay(1000L)
            onTick()
        }
    }

    val q = exam.currentQuestion ?: return
    val ans = exam.currentAnswer
    val isTimed = exam.session.timeLimitSec > 0
    val isUrgent = isTimed && exam.session.remainingSec <= 60

    Scaffold(containerColor = colors.paperBg) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(innerPadding)
                .padding(horizontal = SeriesDimens.ScreenHorizontalPadding)
        ) {
            // 頂部計時與操作列
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onPauseAndExit,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                ) {
                    Text("暫停離開", color = colors.inkSecondary, fontSize = 12.sp)
                }

                Box(
                    modifier = Modifier
                        .background(
                            if (isUrgent) colors.wrongSoft else colors.softSurface,
                            SeriesShapes.Badge
                        )
                        .border(
                            SeriesDimens.HairlineWidth,
                            if (isUrgent) colors.wrong else colors.hairline,
                            SeriesShapes.Badge
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (isTimed) {
                            "剩餘 ${formatExamTime(exam.session.remainingSec)}"
                        } else {
                            "已用 ${formatExamTime(exam.session.durationSec)}"
                        },
                        color = if (isUrgent) colors.wrong else colors.inkPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showOverviewDialog = true },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GridView,
                            contentDescription = "題號總覽",
                            tint = colors.inkSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    TextButton(
                        onClick = { showSubmitConfirm = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text("交卷", color = colors.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // 進度列
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "第 ${exam.currentIndex + 1} / ${exam.questions.size} 題",
                    color = colors.inkPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "已作答 ${exam.answeredCount}/${exam.questions.size}",
                    color = colors.inkMuted,
                    fontSize = 12.sp
                )
            }

            var dragX by remember(exam.currentIndex) { mutableFloatStateOf(0f) }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .pointerInput(exam.currentIndex) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragX = 0f },
                            onHorizontalDrag = { _, amount -> dragX += amount },
                            onDragEnd = {
                                if (dragX <= -90f && exam.currentIndex < exam.questions.lastIndex) {
                                    onJumpTo(exam.currentIndex + 1)
                                } else if (dragX >= 90f && exam.currentIndex > 0) {
                                    onJumpTo(exam.currentIndex - 1)
                                }
                                dragX = 0f
                            },
                            onDragCancel = { dragX = 0f }
                        )
                    }
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 題目卡片
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.cardBg, SeriesShapes.Card)
                        .border(SeriesDimens.HairlineWidth, colors.hairline, SeriesShapes.Card)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SeriesTag(text = q.displaySubjectLabel)
                            Text(text = q.unit, color = colors.inkMuted, fontSize = 11.sp)
                        }
                        IconButton(
                            onClick = onToggleFlag,
                            modifier = Modifier.size(28.dp)
                        ) {
                            val flagged = ans?.isFlagged == true
                            Icon(
                                imageVector = if (flagged) Icons.Outlined.Flag else Icons.Outlined.OutlinedFlag,
                                contentDescription = "標記待檢查",
                                tint = if (flagged) colors.accent else colors.inkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = q.prompt,
                        color = colors.inkPrimary,
                        fontSize = (15f * fontScale).sp,
                        lineHeight = (24f * fontScale).sp
                    )
                }

                // 選項列表（可重複修改）
                q.options.forEachIndexed { idx, optText ->
                    val isSelected = ans?.selectedIndex == idx
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) colors.accentSoft else colors.cardBg, SeriesShapes.Card)
                            .border(
                                width = if (isSelected) 1.5.dp else SeriesDimens.HairlineWidth,
                                color = if (isSelected) colors.accent else colors.hairline,
                                shape = SeriesShapes.Card
                            )
                            .clickable { onSelectAnswer(idx) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    if (isSelected) colors.accent else colors.softSurface,
                                    SeriesShapes.Badge
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = examOptionLetters.getOrElse(idx) { "${idx + 1}" },
                                color = if (isSelected) Color.White else colors.inkSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = optText,
                            color = colors.inkPrimary,
                            fontSize = (14f * fontScale).sp,
                            lineHeight = (20f * fontScale).sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 底部導覽
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SeriesOutlinedButton(
                    text = "上一題",
                    onClick = { if (exam.currentIndex > 0) onJumpTo(exam.currentIndex - 1) },
                    modifier = Modifier.weight(0.38f)
                )
                if (exam.currentIndex < exam.questions.lastIndex) {
                    SeriesPrimaryButton(
                        text = "下一題 →",
                        onClick = { onJumpTo(exam.currentIndex + 1) },
                        modifier = Modifier.weight(0.62f)
                    )
                } else {
                    SeriesPrimaryButton(
                        text = "完成並交卷",
                        onClick = { showSubmitConfirm = true },
                        modifier = Modifier.weight(0.62f)
                    )
                }
            }
        }
    }

    if (showOverviewDialog) {
        SeriesAlertDialog(
            title = "題號總覽",
            icon = Icons.Outlined.GridView,
            confirmText = "繼續作答",
            dismissText = "關閉",
            onConfirm = { showOverviewDialog = false },
            onDismiss = { showOverviewDialog = false }
        ) {
            Text(
                text = "實色＝已作答、外框＝目前題目、右上小點＝標記待檢查",
                color = colors.inkMuted,
                fontSize = 11.sp
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                exam.answers.forEachIndexed { idx, item ->
                    val isCurrent = idx == exam.currentIndex
                    val isAnswered = item.selectedIndex != null
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                when {
                                    isAnswered -> colors.accentSoft
                                    else -> colors.paperBg
                                },
                                SeriesShapes.Badge
                            )
                            .border(
                                width = if (isCurrent) 2.dp else 1.dp,
                                color = if (isCurrent) colors.inkPrimary else if (item.isFlagged) colors.wrong else colors.hairline,
                                shape = SeriesShapes.Badge
                            )
                            .clickable {
                                onJumpTo(idx)
                                showOverviewDialog = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (item.isFlagged) "${idx + 1}*" else "${idx + 1}",
                            color = if (isAnswered) colors.accent else colors.inkPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    if (showSubmitConfirm) {
        val unanswered = exam.questions.size - exam.answeredCount
        SeriesAlertDialog(
            title = "確定要交卷嗎？",
            icon = Icons.Outlined.Check,
            confirmText = "確定交卷",
            dismissText = "繼續檢查",
            onConfirm = {
                showSubmitConfirm = false
                onSubmit()
            },
            onDismiss = { showSubmitConfirm = false }
        ) {
            Text(
                text = if (unanswered > 0) {
                    "尚有 $unanswered 題未作答（未作答將以答錯計分並收錄至錯題本），確定現在交卷？"
                } else {
                    "全部 ${exam.questions.size} 題皆已作答，交卷後將立即批改並產生成績單。"
                },
                color = colors.inkSecondary,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun ExamResultScreen(
    result: ExamResultState,
    onOpenQuestionDetail: (QuizQuestion) -> Unit,
    onRetake: () -> Unit,
    onClose: () -> Unit
) {
    val colors = SeriesTheme.colors
    val total = result.questions.size.coerceAtLeast(1)
    val score = result.session.scoreCount
    val percent = (score * 100) / total
    var mistakesOnly by remember { mutableStateOf(score < total) }

    val indexedItems = remember(result, mistakesOnly) {
        result.questions.mapIndexedNotNull { idx, q ->
            val ans = result.answers.getOrNull(idx)
            val isCorrect = ans?.selectedIndex == q.correctIndex
            if (mistakesOnly && isCorrect) null else Triple(idx, q, ans?.selectedIndex)
        }
    }

    SeriesFullScreenDetailDialog(
        title = "小測驗成績單",
        tag = "$percent%",
        onDismiss = onClose
    ) {
        // 成績總覽卡
        SeriesSectionCard(title = "測驗結果總覽") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score / $total",
                        color = if (percent >= 80) colors.correct else colors.accent,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("答對題數", color = colors.inkMuted, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$percent%",
                        color = colors.inkPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("正確率", color = colors.inkMuted, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatExamTime(result.session.durationSec),
                        color = colors.inkPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("總耗時", color = colors.inkMuted, fontSize = 11.sp)
                }
            }
            if (result.graduatedCount > 0) {
                Text(
                    text = "本回測驗共有 ${result.graduatedCount} 題錯題達成連對門檻並自動畢業！",
                    color = colors.correct,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // 篩選本回錯題／全部
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = mistakesOnly,
                onClick = { mistakesOnly = true },
                label = { Text("本回錯題 (${total - score})", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.wrongSoft,
                    selectedLabelColor = colors.wrong
                )
            )
            FilterChip(
                selected = !mistakesOnly,
                onClick = { mistakesOnly = false },
                label = { Text("全部題目 ($total)", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.accentSoft,
                    selectedLabelColor = colors.accent
                )
            )
        }

        if (indexedItems.isEmpty()) {
            Text(
                text = "本回全部答對，太棒了！",
                color = colors.correct,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                indexedItems.forEach { (idx, q, picked) ->
                    val isCorrect = picked == q.correctIndex
                    val pickedLabel = picked?.let { examOptionLetters.getOrElse(it) { "?" } } ?: "未答"
                    val correctLabel = examOptionLetters.getOrElse(q.correctIndex) { "?" }
                    SeriesListCard(
                        title = "第 ${idx + 1} 題 · ${q.prompt}",
                        tag = if (isCorrect) "答對" else "錯題",
                        metaText = "${q.displaySubjectLabel} · 你選 ($pickedLabel) / 正解 ($correctLabel)",
                        subtitle = "考點：${q.concept}（點擊看詳解與筆記）",
                        onClick = { onOpenQuestionDetail(q) }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SeriesOutlinedButton(
                text = "返回刷題",
                onClick = onClose,
                modifier = Modifier.weight(0.45f)
            )
            SeriesPrimaryButton(
                text = "再測一回",
                onClick = onRetake,
                modifier = Modifier.weight(0.55f)
            )
        }
    }
}
