package com.lightweight.daiji.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lightweight.daiji.model.HighSchoolSubject
import com.lightweight.daiji.model.PracticeMode
import com.lightweight.daiji.model.QuestionProgress
import com.lightweight.daiji.model.QuizQuestion
import com.lightweight.daiji.ui.components.SeriesAlertDialog
import com.lightweight.daiji.ui.components.SeriesCalloutBox
import com.lightweight.daiji.ui.components.SeriesEmptyState
import com.lightweight.daiji.ui.components.SeriesFilterChipRow
import com.lightweight.daiji.ui.components.SeriesFullScreenDetailDialog
import com.lightweight.daiji.ui.components.SeriesHeader
import com.lightweight.daiji.ui.components.SeriesListCard
import com.lightweight.daiji.ui.components.SeriesOutlinedButton
import com.lightweight.daiji.ui.components.SeriesPrimaryButton
import com.lightweight.daiji.ui.components.SeriesSectionCard
import com.lightweight.daiji.ui.components.SeriesSplashOverlay
import com.lightweight.daiji.ui.components.SeriesStatusBanner
import com.lightweight.daiji.ui.components.SeriesTabSwitcher
import com.lightweight.daiji.ui.components.SeriesTag
import com.lightweight.daiji.ui.theme.SeriesAccent
import com.lightweight.daiji.ui.theme.SeriesDimens
import com.lightweight.daiji.ui.theme.SeriesShapes
import com.lightweight.daiji.ui.theme.SeriesTheme

private val optionLetters = listOf("A", "B", "C", "D")

@Composable
fun DaijiScreen(viewModel: DaijiViewModel) {
    val state by viewModel.uiState.collectAsState()
    val colors = SeriesTheme.colors

    var showSplash by remember { mutableStateOf(true) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var detailQuestionId by remember { mutableStateOf<String?>(null) }

    val detailQuestion = detailQuestionId?.let { id ->
        state.allQuestions.firstOrNull { it.id == id }
    }

    Scaffold(
        containerColor = colors.paperBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(innerPadding)
                .padding(horizontal = SeriesDimens.ScreenHorizontalPadding)
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            SeriesHeader(
                trailing = {
                    if (state.currentStreak >= 2) {
                        Box(
                            modifier = Modifier
                                .background(colors.accentSoft, SeriesShapes.Badge)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "連對 ${state.currentStreak}",
                                color = colors.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    IconButton(
                        onClick = { showThemeDialog = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = "切換主題色",
                            tint = colors.inkSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))

            SeriesTabSwitcher(
                tabs = listOf(
                    "刷題",
                    if (state.mistakeQuestions.isNotEmpty()) "錯題 (${state.mistakeQuestions.size})" else "錯題",
                    "統計"
                ),
                selectedIndex = state.activeTab,
                onSelect = viewModel::selectTab
            )

            state.statusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                SeriesStatusBanner(message = msg)
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (state.activeTab) {
                0 -> PracticeTab(
                    state = state,
                    onSelectSubject = viewModel::selectSubject,
                    onSelectMode = viewModel::selectPracticeMode,
                    onSubmitAnswer = viewModel::submitAnswer,
                    onToggleBookmark = viewModel::toggleBookmark,
                    onRemoveMistake = viewModel::removeFromMistakeBook,
                    onPrev = viewModel::prevQuestion,
                    onNext = viewModel::nextQuestion
                )
                1 -> ReviewTab(
                    state = state,
                    onToggleBookmarks = viewModel::setShowBookmarksOnly,
                    onSelectSubject = viewModel::setReviewSubjectFilter,
                    onStartMistakePractice = viewModel::startMistakePractice,
                    onOpenDetail = { detailQuestionId = it.id }
                )
                else -> StatsTab(
                    state = state,
                    onRequestReset = { showResetDialog = true }
                )
            }
        }
    }

    detailQuestion?.let { q ->
        val progress = state.progressMap[q.id]
        QuestionDetailDialog(
            question = q,
            progress = progress,
            onToggleBookmark = { viewModel.toggleBookmark(q.id) },
            onRemoveMistake = {
                viewModel.removeFromMistakeBook(q.id)
                detailQuestionId = null
            },
            onDismiss = { detailQuestionId = null }
        )
    }

    if (showResetDialog) {
        SeriesAlertDialog(
            title = "重置作答紀錄？",
            icon = Icons.Outlined.RestartAlt,
            confirmText = "確定重置",
            dismissText = "取消",
            onConfirm = {
                viewModel.resetAllProgress()
                showResetDialog = false
            },
            onDismiss = { showResetDialog = false }
        ) {
            Text(
                text = "這會清空所有答題次數、正確率、連對紀錄、錯題本與星號收藏（題庫本身不會刪除）。",
                color = colors.inkSecondary,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )
        }
    }

    if (showThemeDialog) {
        SeriesAlertDialog(
            title = "切換系列印章色",
            icon = Icons.Outlined.Palette,
            confirmText = "完成",
            dismissText = "關閉",
            onConfirm = { showThemeDialog = false },
            onDismiss = { showThemeDialog = false }
        ) {
            Text(
                text = "選擇一款無印日式印章色作為《題集 DAIJI》的主題色：",
                color = colors.inkSecondary,
                fontSize = 12.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SeriesAccent.entries.forEach { accent ->
                    val selected = accent == state.accent
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .background(accent.primary, SeriesShapes.Badge)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) colors.inkPrimary else colors.hairline,
                                shape = SeriesShapes.Badge
                            )
                            .clickable { viewModel.selectAccent(accent) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Text("✓", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    SeriesSplashOverlay(
        visible = showSplash,
        onFinished = { showSplash = false }
    )
}

// ==================== Tab 0: 刷題 ====================

@Composable
private fun PracticeTab(
    state: DaijiUiState,
    onSelectSubject: (HighSchoolSubject?) -> Unit,
    onSelectMode: (PracticeMode) -> Unit,
    onSubmitAnswer: (Int) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onRemoveMistake: (String) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val colors = SeriesTheme.colors
    val q = state.currentQuestion
    val progress = state.currentProgress
    val answered = state.selectedOptionIndex != null

    Column(modifier = Modifier.fillMaxSize()) {
        // 科目篩選列
        SeriesFilterChipRow(
            items = HighSchoolSubject.entries,
            selectedItem = state.selectedSubject,
            labelOf = { it.label },
            onSelect = onSelectSubject,
            allLabel = "全科"
        )

        // 刷題模式 + 題號進度
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PracticeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.practiceMode == mode,
                        onClick = { onSelectMode(mode) },
                        label = { Text(mode.label, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentSoft,
                            selectedLabelColor = colors.accent
                        )
                    )
                }
            }
            if (state.deckIds.isNotEmpty()) {
                Text(
                    text = "${state.currentIndex + 1} / ${state.deckIds.size}",
                    color = colors.inkMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (q == null) {
            SeriesEmptyState(
                title = if (state.practiceMode == PracticeMode.MISTAKES_ONLY) "這個範圍沒有錯題了" else "目前沒有題目",
                subtitle = if (state.practiceMode == PracticeMode.MISTAKES_ONLY) "切換回「順序」或「隨機」繼續刷其他題目" else "請切換其他科目",
                icon = Icons.Outlined.CheckCircleOutline,
                actionLabel = if (state.practiceMode == PracticeMode.MISTAKES_ONLY) "切回順序刷題" else null,
                onAction = if (state.practiceMode == PracticeMode.MISTAKES_ONLY) {
                    { onSelectMode(PracticeMode.SEQUENTIAL) }
                } else null
            )
            return
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 題目紙張卡片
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
                        SeriesTag(text = q.subject.label)
                        Text(
                            text = q.unit,
                            color = colors.inkMuted,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(
                        onClick = { onToggleBookmark(q.id) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        val bookmarked = progress?.isBookmarked == true
                        Icon(
                            imageVector = if (bookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "收藏題目",
                            tint = if (bookmarked) colors.accent else colors.inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = q.prompt,
                    color = colors.inkPrimary,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Normal
                )
            }

            // A ~ D 選項卡
            q.options.forEachIndexed { idx, optText ->
                val isSelected = state.selectedOptionIndex == idx
                val isCorrectOption = idx == q.correctIndex

                val bgColor = when {
                    !answered -> colors.cardBg
                    isCorrectOption -> colors.correctSoft
                    isSelected && !isCorrectOption -> colors.wrongSoft
                    else -> colors.cardBg
                }
                val borderColor = when {
                    !answered -> colors.hairline
                    isCorrectOption -> colors.correct
                    isSelected && !isCorrectOption -> colors.wrong
                    else -> colors.hairline
                }
                val letterBg = when {
                    !answered -> colors.softSurface
                    isCorrectOption -> colors.correct
                    isSelected && !isCorrectOption -> colors.wrong
                    else -> colors.softSurface
                }
                val letterFg = when {
                    answered && (isCorrectOption || isSelected) -> Color.White
                    else -> colors.inkSecondary
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bgColor, SeriesShapes.Card)
                        .border(
                            width = if (answered && (isCorrectOption || isSelected)) 1.5.dp else SeriesDimens.HairlineWidth,
                            color = borderColor,
                            shape = SeriesShapes.Card
                        )
                        .clickable(enabled = !answered) { onSubmitAnswer(idx) }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(letterBg, SeriesShapes.Badge),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = optionLetters.getOrElse(idx) { "${idx + 1}" },
                            color = letterFg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = optText,
                        color = colors.inkPrimary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (answered && isCorrectOption) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "正確",
                            tint = colors.correct,
                            modifier = Modifier.size(18.dp)
                        )
                    } else if (answered && isSelected && !isCorrectOption) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "錯誤",
                            tint = colors.wrong,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 作答後展開詳解與考點
            if (answered) {
                val gotItRight = state.selectedOptionIndex == q.correctIndex
                SeriesSectionCard(
                    title = if (gotItRight) "答對了 · 詳細解析" else "正確答案：(${optionLetters[q.correctIndex]}) · 已加入錯題本",
                    trailing = if (gotItRight && progress?.isInMistakeBook == true) {
                        {
                            TextButton(
                                onClick = { onRemoveMistake(q.id) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Text("移出錯題本", color = colors.correct, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    } else null
                ) {
                    SeriesCalloutBox(
                        text = "核心考點：${q.concept}",
                        emphasized = false
                    )
                    Text(
                        text = q.explanation,
                        color = colors.inkPrimary,
                        fontSize = 13.sp,
                        lineHeight = 21.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        // 底部上下題導覽
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SeriesOutlinedButton(
                text = "上一題",
                onClick = onPrev,
                modifier = Modifier.weight(0.36f)
            )
            SeriesPrimaryButton(
                text = if (answered) "下一題 →" else "跳過此題",
                onClick = onNext,
                modifier = Modifier.weight(0.64f)
            )
        }
    }
}

// ==================== Tab 1: 錯題本與收藏 ====================

@Composable
private fun ReviewTab(
    state: DaijiUiState,
    onToggleBookmarks: (Boolean) -> Unit,
    onSelectSubject: (HighSchoolSubject?) -> Unit,
    onStartMistakePractice: () -> Unit,
    onOpenDetail: (QuizQuestion) -> Unit
) {
    val colors = SeriesTheme.colors
    val list = state.filteredReviewQuestions

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = !state.showBookmarksOnly,
                onClick = { onToggleBookmarks(false) },
                label = { Text("錯題本 (${state.mistakeQuestions.size})", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.accentSoft,
                    selectedLabelColor = colors.accent
                )
            )
            FilterChip(
                selected = state.showBookmarksOnly,
                onClick = { onToggleBookmarks(true) },
                label = { Text("已收藏 (${state.bookmarkedQuestions.size})", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.accentSoft,
                    selectedLabelColor = colors.accent
                )
            )
        }

        SeriesFilterChipRow(
            items = HighSchoolSubject.entries,
            selectedItem = state.reviewSubjectFilter,
            labelOf = { it.label },
            onSelect = onSelectSubject,
            allLabel = "全科"
        )

        if (!state.showBookmarksOnly && list.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            SeriesPrimaryButton(
                text = "立即重刷這 ${list.size} 題錯題",
                onClick = onStartMistakePractice
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (list.isEmpty()) {
            SeriesEmptyState(
                title = if (state.showBookmarksOnly) "還沒有收藏的題目" else "目前沒有錯題",
                subtitle = if (state.showBookmarksOnly) "刷題時點右上角書籤即可收藏重要題型" else "答錯的題目會自動收錄到這裡供複習",
                icon = Icons.Outlined.CheckCircleOutline
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(list, key = { it.id }) { q ->
                    val rec = state.progressMap[q.id]
                    val meta = buildString {
                        append(q.unit)
                        if (rec != null && rec.attempts > 0) {
                            append(" · 答對 ${rec.correctCount}/${rec.attempts}")
                        }
                    }
                    SeriesListCard(
                        title = q.prompt,
                        tag = q.subject.label,
                        metaText = meta,
                        subtitle = "考點：${q.concept}",
                        onClick = { onOpenDetail(q) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuestionDetailDialog(
    question: QuizQuestion,
    progress: QuestionProgress?,
    onToggleBookmark: () -> Unit,
    onRemoveMistake: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = SeriesTheme.colors
    SeriesFullScreenDetailDialog(
        title = "${question.subject.label} · ${question.unit}",
        tag = "詳解",
        onDismiss = onDismiss,
        trailingAction = {
            IconButton(onClick = onToggleBookmark) {
                val bookmarked = progress?.isBookmarked == true
                Icon(
                    imageVector = if (bookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "收藏",
                    tint = if (bookmarked) colors.accent else colors.inkMuted
                )
            }
        }
    ) {
        SeriesSectionCard(title = "題目內容") {
            Text(
                text = question.prompt,
                color = colors.inkPrimary,
                fontSize = 15.sp,
                lineHeight = 24.sp
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                question.options.forEachIndexed { idx, opt ->
                    val isCorrect = idx == question.correctIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isCorrect) colors.correctSoft else colors.paperBg,
                                SeriesShapes.Badge
                            )
                            .border(
                                SeriesDimens.HairlineWidth,
                                if (isCorrect) colors.correct else colors.hairline,
                                SeriesShapes.Badge
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "(${optionLetters[idx]}) $opt",
                            color = if (isCorrect) colors.correct else colors.inkPrimary,
                            fontSize = 13.sp,
                            fontWeight = if (isCorrect) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        SeriesSectionCard(title = "考點與解析") {
            SeriesCalloutBox(text = "核心考點：${question.concept}", emphasized = false)
            Text(
                text = question.explanation,
                color = colors.inkPrimary,
                fontSize = 14.sp,
                lineHeight = 22.sp
            )
        }

        if (progress?.isInMistakeBook == true) {
            SeriesOutlinedButton(
                text = "我已經學會了，移出錯題本",
                accentBorder = true,
                onClick = onRemoveMistake
            )
        }
    }
}

// ==================== Tab 2: 統計 ====================

@Composable
private fun StatsTab(
    state: DaijiUiState,
    onRequestReset: () -> Unit
) {
    val colors = SeriesTheme.colors

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.cardBg, SeriesShapes.Card)
                    .border(SeriesDimens.HairlineWidth, colors.hairline, SeriesShapes.Card)
                    .padding(vertical = 16.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatMetricColumn(
                    label = "已練習題數",
                    value = "${state.attemptedUniqueCount}/${state.allQuestions.size}"
                )
                StatMetricColumn(
                    label = "整體正確率",
                    value = if (state.totalAttempts > 0) "${state.overallAccuracyPercent}%" else "—"
                )
                StatMetricColumn(
                    label = "最高連對",
                    value = "${state.bestStreak} 題"
                )
            }
        }

        item {
            SeriesSectionCard(title = "高中九科正確率總覽") {
                state.subjectStats.forEach { stat ->
                    val barColor = when {
                        stat.totalAttempts == 0 -> colors.hairline
                        stat.accuracyPercent >= 80 -> colors.correct
                        stat.accuracyPercent >= 60 -> colors.accent
                        else -> colors.wrong
                    }
                    val barRatio = if (stat.totalAttempts > 0) {
                        (stat.accuracyPercent / 100f).coerceIn(0.04f, 1f)
                    } else 0f

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stat.subject.label,
                                    color = colors.inkPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "已刷 ${stat.attemptedQuestions}/${stat.totalQuestions}",
                                    color = colors.inkMuted,
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = if (stat.totalAttempts > 0) {
                                    "${stat.accuracyPercent}%（錯題 ${stat.mistakeCount}）"
                                } else {
                                    "尚未作答"
                                },
                                color = colors.inkSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .background(colors.softSurface, SeriesShapes.MicroTag)
                        ) {
                            if (barRatio > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(barRatio)
                                        .fillMaxHeight()
                                        .background(barColor, SeriesShapes.MicroTag)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SeriesOutlinedButton(
                text = "重置作答紀錄",
                icon = Icons.Outlined.RestartAlt,
                onClick = onRequestReset
            )
        }
    }
}

@Composable
private fun StatMetricColumn(label: String, value: String) {
    val colors = SeriesTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = value,
            color = colors.inkPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            color = colors.inkMuted,
            fontSize = 11.sp
        )
    }
}
