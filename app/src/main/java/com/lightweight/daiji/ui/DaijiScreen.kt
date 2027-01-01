package com.lightweight.daiji.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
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
import com.lightweight.daiji.ui.components.SeriesListCard
import com.lightweight.daiji.ui.components.SeriesOutlinedButton
import com.lightweight.daiji.ui.components.SeriesPrimaryButton
import com.lightweight.daiji.ui.components.SeriesSectionCard
import com.lightweight.daiji.ui.components.SeriesSplashOverlay
import com.lightweight.daiji.ui.components.SeriesStatusBanner
import com.lightweight.daiji.ui.components.SeriesTag
import com.lightweight.daiji.ui.theme.BrandConfig
import com.lightweight.daiji.ui.theme.SeriesDimens
import com.lightweight.daiji.ui.theme.SeriesShapes
import com.lightweight.daiji.ui.theme.SeriesTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val optionLetters = listOf("A", "B", "C", "D")

private enum class SecondaryPage {
    MISTAKES,
    BOOKMARKS,
    STATS
}

@Composable
fun DaijiScreen(viewModel: DaijiViewModel) {
    val state by viewModel.uiState.collectAsState()
    val colors = SeriesTheme.colors
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showSplash by remember { mutableStateOf(true) }
    var activeSecondaryPage by remember { mutableStateOf<SecondaryPage?>(null) }
    var showQuickFilterDialog by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showExamSetupDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var detailQuestionId by remember { mutableStateOf<String?>(null) }
    var editingNoteQuestionId by remember { mutableStateOf<String?>(null) }

    val detailQuestion = detailQuestionId?.let { id ->
        state.allQuestions.firstOrNull { it.id == id }
    }
    val editingNoteQuestion = editingNoteQuestionId?.let { id ->
        state.allQuestions.firstOrNull { it.id == id }
    }

    // 進行限時小測驗時，直接全螢幕專注作答
    val activeExam = state.activeExam
    if (activeExam != null) {
        ExamRunnerScreen(
            exam = activeExam,
            onSelectAnswer = viewModel::selectExamAnswer,
            onToggleFlag = viewModel::toggleExamFlag,
            onJumpTo = viewModel::jumpToExamQuestion,
            onTick = viewModel::tickExamTimer,
            onPersistBackground = viewModel::persistExamProgressOnBackground,
            onPauseAndExit = viewModel::pauseExamAndClose,
            onSubmit = viewModel::submitExam
        )
        return
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DaijiDrawerContent(
                state = state,
                onOpenFilter = {
                    scope.launch { drawerState.close() }
                    showQuickFilterDialog = true
                },
                onOpenExam = {
                    scope.launch { drawerState.close() }
                    if (state.inProgressExam != null) {
                        viewModel.resumeInProgressExam()
                    } else {
                        showExamSetupDialog = true
                    }
                },
                onOpenMistakes = {
                    scope.launch { drawerState.close() }
                    viewModel.setShowBookmarksOnly(false)
                    activeSecondaryPage = SecondaryPage.MISTAKES
                },
                onOpenBookmarks = {
                    scope.launch { drawerState.close() }
                    viewModel.setShowBookmarksOnly(true)
                    activeSecondaryPage = SecondaryPage.BOOKMARKS
                },
                onOpenStats = {
                    scope.launch { drawerState.close() }
                    activeSecondaryPage = SecondaryPage.STATS
                },
                onOpenSettings = {
                    scope.launch { drawerState.close() }
                    showSettingsSheet = true
                }
            )
        }
    ) {
        Scaffold(containerColor = colors.paperBg) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(innerPadding)
                    .padding(horizontal = SeriesDimens.ScreenHorizontalPadding)
            ) {
                // 極簡單行頂部列：[≡]  [全科 · 順序 ▾]  今日 6/10
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { scope.launch { drawerState.open() } },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Menu,
                            contentDescription = "開啟功能選單",
                            tint = colors.inkPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    val filterLabel = "${state.selectedSubject?.label ?: "全科"} · ${state.practiceMode.label}"
                    Row(
                        modifier = Modifier
                            .background(colors.cardBg, SeriesShapes.Badge)
                            .border(SeriesDimens.HairlineWidth, colors.hairline, SeriesShapes.Badge)
                            .clickable { showQuickFilterDialog = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = filterLabel,
                            color = colors.inkPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "切換科目與模式",
                            tint = colors.inkMuted,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    val dailyDone = state.todayAnsweredCount >= state.preferences.dailyGoal
                    Text(
                        text = "今日 ${state.todayAnsweredCount}/${state.preferences.dailyGoal}",
                        color = if (dailyDone) colors.correct else colors.inkMuted,
                        fontSize = 11.sp,
                        fontWeight = if (dailyDone) FontWeight.SemiBold else FontWeight.Medium
                    )
                }

                state.statusMessage?.let { msg ->
                    SeriesStatusBanner(message = msg)
                    Spacer(modifier = Modifier.height(6.dp))
                }

                PurePracticeContent(
                    state = state,
                    onOpenFilter = { showQuickFilterDialog = true },
                    onResumeExam = viewModel::resumeInProgressExam,
                    onAbandonExam = viewModel::abandonInProgressExam,
                    onSubmitAnswer = viewModel::submitAnswer,
                    onToggleBookmark = viewModel::toggleBookmark,
                    onOpenNoteEditor = { editingNoteQuestionId = it },
                    onRemoveMistake = viewModel::removeFromMistakeBook,
                    onPrev = viewModel::prevQuestion,
                    onNext = viewModel::nextQuestion
                )
            }
        }
    }

    // 快速切換科目與刷題模式 Dialog
    if (showQuickFilterDialog) {
        QuickFilterDialog(
            selectedSubject = state.selectedSubject,
            practiceMode = state.practiceMode,
            onSelectSubject = viewModel::selectSubject,
            onSelectMode = viewModel::selectPracticeMode,
            onDismiss = { showQuickFilterDialog = false }
        )
    }

    // 次要全螢幕頁（錯題本 / 收藏集 / 統計）
    when (activeSecondaryPage) {
        SecondaryPage.MISTAKES, SecondaryPage.BOOKMARKS -> {
            ReviewFullScreenPage(
                state = state,
                onToggleBookmarks = { bookmarksOnly ->
                    viewModel.setShowBookmarksOnly(bookmarksOnly)
                    activeSecondaryPage = if (bookmarksOnly) SecondaryPage.BOOKMARKS else SecondaryPage.MISTAKES
                },
                onSelectSubject = viewModel::setReviewSubjectFilter,
                onStartMistakePractice = {
                    viewModel.startMistakePractice()
                    activeSecondaryPage = null
                },
                onOpenDetail = { detailQuestionId = it.id },
                onDismiss = { activeSecondaryPage = null }
            )
        }
        SecondaryPage.STATS -> {
            StatsFullScreenPage(
                state = state,
                onPracticeWeakConcept = { subj, concept ->
                    viewModel.startConceptPractice(subj, concept)
                    activeSecondaryPage = null
                },
                onRequestReset = { showResetDialog = true },
                onDismiss = { activeSecondaryPage = null }
            )
        }
        null -> Unit
    }

    detailQuestion?.let { q ->
        val progress = state.progressMap[q.id]
        QuestionDetailDialog(
            question = q,
            progress = progress,
            graduationThreshold = state.preferences.mistakeGraduationThreshold,
            onToggleBookmark = { viewModel.toggleBookmark(q.id) },
            onEditNote = { editingNoteQuestionId = q.id },
            onRemoveMistake = {
                viewModel.removeFromMistakeBook(q.id)
                detailQuestionId = null
            },
            onDismiss = { detailQuestionId = null }
        )
    }

    editingNoteQuestion?.let { q ->
        val currentNote = state.progressMap[q.id]?.personalNote.orEmpty()
        PersonalNoteDialog(
            question = q,
            initialNote = currentNote,
            onSave = { newNote ->
                viewModel.savePersonalNote(q.id, newNote)
                editingNoteQuestionId = null
            },
            onDismiss = { editingNoteQuestionId = null }
        )
    }

    if (showExamSetupDialog) {
        ExamSetupDialog(
            allQuestions = state.allQuestions,
            initialSubject = state.selectedSubject,
            onStart = { subj, count, secPerQ ->
                showExamSetupDialog = false
                viewModel.startNewExam(subj, count, secPerQ)
            },
            onDismiss = { showExamSetupDialog = false }
        )
    }

    state.examResult?.let { result ->
        ExamResultScreen(
            result = result,
            onOpenQuestionDetail = { detailQuestionId = it.id },
            onRetake = {
                viewModel.closeExamResult()
                showExamSetupDialog = true
            },
            onClose = viewModel::closeExamResult
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            accent = state.accent,
            preferences = state.preferences,
            decks = state.decks,
            pendingImportPreview = state.pendingImportPreview,
            onSelectAccent = viewModel::selectAccent,
            onUpdatePreferences = viewModel::updatePreferences,
            onToggleDeckEnabled = viewModel::toggleDeckEnabled,
            onDeleteCustomDeck = viewModel::deleteCustomDeck,
            onPreviewImportDeck = viewModel::previewImportDeck,
            onConfirmImportDeck = viewModel::confirmImportDeck,
            onDismissImportPreview = viewModel::dismissImportPreview,
            onBuildBackupJson = viewModel::buildBackupJson,
            onRestoreBackupJson = viewModel::restoreBackupFromJson,
            onShowStatus = viewModel::showStatus,
            onRequestReset = {
                showSettingsSheet = false
                showResetDialog = true
            },
            onDismiss = { showSettingsSheet = false }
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
                text = "這會清空所有答題次數、正確率、連對紀錄、錯題本、個人筆記與星號收藏（題庫本身不會刪除）。",
                color = colors.inkSecondary,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )
        }
    }

    SeriesSplashOverlay(
        visible = showSplash,
        onFinished = { showSplash = false }
    )
}

// ==================== 左側滑出選單（≡ Drawer） ====================

@Composable
private fun DaijiDrawerContent(
    state: DaijiUiState,
    onOpenFilter: () -> Unit,
    onOpenExam: () -> Unit,
    onOpenMistakes: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val colors = SeriesTheme.colors
    val dailyGoal = state.preferences.dailyGoal.coerceAtLeast(1)
    val todayCount = state.todayAnsweredCount
    val ratio = (todayCount.toFloat() / dailyGoal).coerceIn(0f, 1f)

    ModalDrawerSheet(
        drawerContainerColor = colors.paperBg,
        modifier = Modifier.width(288.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 品牌印章 + 今日進度摘要
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .border(1.5.dp, colors.accent, SeriesShapes.HeaderStamp)
                        .background(colors.cardBg, SeriesShapes.HeaderStamp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = BrandConfig.STAMP_CHAR,
                        color = colors.accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = BrandConfig.APP_NAME_ZH,
                        color = colors.inkPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${BrandConfig.APP_NAME_EN} · 純離線刷題本",
                        color = colors.inkMuted,
                        fontSize = 10.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.cardBg, SeriesShapes.Card)
                    .border(SeriesDimens.HairlineWidth, colors.hairline, SeriesShapes.Card)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "今日目標 $todayCount / $dailyGoal 題",
                        color = colors.inkPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "連續 ${state.studyStreakDays} 天",
                        color = colors.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(colors.softSurface, SeriesShapes.MicroTag)
                ) {
                    if (ratio > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .fillMaxHeight()
                                .background(
                                    if (todayCount >= dailyGoal) colors.correct else colors.accent,
                                    SeriesShapes.MicroTag
                                )
                        )
                    }
                }
                Text(
                    text = "目前連對 ${state.currentStreak} 題 · 最高連對 ${state.bestStreak} 題",
                    color = colors.inkMuted,
                    fontSize = 11.sp
                )
            }

            HorizontalDivider(color = colors.hairline)

            // 練習區
            DrawerSectionTitle("練習")
            DrawerActionItem(
                icon = Icons.Outlined.Tune,
                label = "切換科目與模式",
                badge = "${state.selectedSubject?.label ?: "全科"} · ${state.practiceMode.label}",
                onClick = onOpenFilter
            )
            DrawerActionItem(
                icon = Icons.Outlined.Timer,
                label = if (state.inProgressExam != null) "繼續進行中的小測驗" else "限時小測驗",
                badge = if (state.inProgressExam != null) "進行中" else null,
                highlighted = state.inProgressExam != null,
                onClick = onOpenExam
            )

            HorizontalDivider(color = colors.hairline)

            // 複習與紀錄區
            DrawerSectionTitle("複習與紀錄")
            DrawerActionItem(
                icon = Icons.Outlined.Book,
                label = "錯題本",
                badge = if (state.mistakeQuestions.isNotEmpty()) "${state.mistakeQuestions.size}" else null,
                onClick = onOpenMistakes
            )
            DrawerActionItem(
                icon = Icons.Outlined.BookmarkBorder,
                label = "星號收藏集",
                badge = if (state.bookmarkedQuestions.isNotEmpty()) "${state.bookmarkedQuestions.size}" else null,
                onClick = onOpenBookmarks
            )
            DrawerActionItem(
                icon = Icons.Outlined.BarChart,
                label = "學習統計與弱點",
                onClick = onOpenStats
            )

            HorizontalDivider(color = colors.hairline)

            // 設定區
            DrawerSectionTitle("系統")
            DrawerActionItem(
                icon = Icons.Outlined.Settings,
                label = "題包管理與偏好設定",
                badge = "${state.allQuestions.size} 題",
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
private fun DrawerSectionTitle(title: String) {
    Text(
        text = title,
        color = SeriesTheme.colors.inkMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun DrawerActionItem(
    icon: ImageVector,
    label: String,
    badge: String? = null,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    val colors = SeriesTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (highlighted) colors.accentSoft else Color.Transparent, SeriesShapes.Card)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) colors.accent else colors.inkSecondary,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = label,
                color = if (highlighted) colors.accent else colors.inkPrimary,
                fontSize = 14.sp,
                fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Normal
            )
        }
        if (badge != null) {
            Text(
                text = badge,
                color = if (highlighted) colors.accent else colors.inkMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ==================== 快速切換科目與模式 Dialog ====================

@Composable
private fun QuickFilterDialog(
    selectedSubject: HighSchoolSubject?,
    practiceMode: PracticeMode,
    onSelectSubject: (HighSchoolSubject?) -> Unit,
    onSelectMode: (PracticeMode) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = SeriesTheme.colors
    SeriesAlertDialog(
        title = "切換刷題範圍",
        icon = Icons.Outlined.Tune,
        confirmText = "完成",
        dismissText = "關閉",
        onConfirm = onDismiss,
        onDismiss = onDismiss
    ) {
        Text("選擇科目", color = colors.inkSecondary, fontSize = 12.sp)
        SeriesFilterChipRow(
            items = HighSchoolSubject.entries,
            selectedItem = selectedSubject,
            labelOf = { it.label },
            onSelect = onSelectSubject,
            allLabel = "全科"
        )
        Text("刷題順序", color = colors.inkSecondary, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PracticeMode.entries.forEach { mode ->
                FilterChip(
                    selected = practiceMode == mode,
                    onClick = { onSelectMode(mode) },
                    label = { Text(mode.label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.accentSoft,
                        selectedLabelColor = colors.accent
                    )
                )
            }
        }
    }
}

// ==================== 主畫面：純粹刷題頁 ====================

@Composable
private fun PurePracticeContent(
    state: DaijiUiState,
    onOpenFilter: () -> Unit,
    onResumeExam: () -> Unit,
    onAbandonExam: () -> Unit,
    onSubmitAnswer: (Int) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenNoteEditor: (String) -> Unit,
    onRemoveMistake: (String) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val colors = SeriesTheme.colors
    val fontScale = SeriesTheme.fontScale
    val q = state.currentQuestion
    val progress = state.currentProgress
    val answered = state.selectedOptionIndex != null

    Column(modifier = Modifier.fillMaxSize()) {
        // 僅在有未完成小測驗時顯示單行細線續考條
        state.inProgressExam?.let { pending ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.accentSoft, SeriesShapes.Card)
                    .border(SeriesDimens.HairlineWidth, colors.accent, SeriesShapes.Card)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "進行中小測驗 (${pending.totalQuestions} 題)",
                    color = colors.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    TextButton(
                        onClick = onAbandonExam,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                    ) {
                        Text("放棄", color = colors.inkMuted, fontSize = 11.sp)
                    }
                    TextButton(
                        onClick = onResumeExam,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                    ) {
                        Text("繼續", color = colors.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (q == null) {
            SeriesEmptyState(
                title = if (state.practiceMode == PracticeMode.MISTAKES_ONLY) "這個範圍沒有錯題了" else "目前沒有題目",
                subtitle = "點擊上方篩選膠囊或左上角 ≡ 切換其他科目與模式",
                icon = Icons.Outlined.CheckCircleOutline,
                actionLabel = "切換刷題範圍",
                onAction = onOpenFilter
            )
            return
        }

        var accumulatedDragX by remember(q.id) { mutableFloatStateOf(0f) }

        Column(
            modifier = Modifier
                .weight(1f)
                .pointerInput(q.id) {
                    detectHorizontalDragGestures(
                        onDragStart = { accumulatedDragX = 0f },
                        onHorizontalDrag = { _, dragAmount -> accumulatedDragX += dragAmount },
                        onDragEnd = {
                            if (accumulatedDragX <= -90f) {
                                onNext()
                            } else if (accumulatedDragX >= 90f) {
                                onPrev()
                            }
                            accumulatedDragX = 0f
                        },
                        onDragCancel = { accumulatedDragX = 0f }
                    )
                }
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 題目紙張卡片
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.cardBg, SeriesShapes.Card)
                    .border(SeriesDimens.HairlineWidth, colors.hairline, SeriesShapes.Card)
                    .padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        SeriesTag(text = q.displaySubjectLabel)
                        Text(
                            text = "${q.unit} · ${state.currentIndex + 1}/${state.deckIds.size}",
                            color = colors.inkMuted,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (progress?.isInMistakeBook == true) {
                            Box(
                                modifier = Modifier
                                    .background(colors.wrongSoft, SeriesShapes.MicroTag)
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "畢業 ${progress.mistakeConsecutiveCorrect}/${state.preferences.mistakeGraduationThreshold}",
                                    color = colors.wrong,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val hasNote = !progress?.personalNote.isNullOrBlank()
                        IconButton(
                            onClick = { onOpenNoteEditor(q.id) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EditNote,
                                contentDescription = "個人筆記",
                                tint = if (hasNote) colors.accent else colors.inkMuted,
                                modifier = Modifier.size(19.dp)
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
                }

                Text(
                    text = q.prompt,
                    color = colors.inkPrimary,
                    fontSize = (15.5f * fontScale).sp,
                    lineHeight = (25f * fontScale).sp,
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
                        .padding(horizontal = 12.dp, vertical = 13.dp),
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
                        fontSize = (14f * fontScale).sp,
                        lineHeight = (21f * fontScale).sp,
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

            // 作答後展開詳解與個人筆記
            if (answered) {
                val gotItRight = state.selectedOptionIndex == q.correctIndex
                val note = progress?.personalNote.orEmpty()
                SeriesSectionCard(
                    title = if (gotItRight) "答對了 · 詳細解析" else "正解：(${optionLetters[q.correctIndex]}) · 已收錄錯題本",
                    trailing = if (gotItRight && progress?.isInMistakeBook == true) {
                        {
                            TextButton(
                                onClick = { onRemoveMistake(q.id) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Text("直接移出", color = colors.correct, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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
                        fontSize = (13f * fontScale).sp,
                        lineHeight = (21f * fontScale).sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.paperBg, SeriesShapes.Badge)
                            .border(SeriesDimens.HairlineWidth, colors.hairline, SeriesShapes.Badge)
                            .clickable { onOpenNoteEditor(q.id) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (note.isNotBlank()) "個人筆記：$note" else "點擊寫下這題的個人筆記…",
                            color = if (note.isNotBlank()) colors.inkPrimary else colors.inkMuted,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (note.isNotBlank()) "編輯" else "新增",
                            color = colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }

        // 輕量底部列：未作答時淡化細線，作答後「下一題 →」高亮為印章色
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SeriesOutlinedButton(
                text = "← 上一題",
                onClick = onPrev,
                modifier = Modifier.weight(0.4f)
            )
            if (answered) {
                SeriesPrimaryButton(
                    text = "下一題 →",
                    onClick = onNext,
                    modifier = Modifier.weight(0.6f)
                )
            } else {
                SeriesOutlinedButton(
                    text = "跳過此題 →",
                    onClick = onNext,
                    modifier = Modifier.weight(0.6f)
                )
            }
        }
    }
}

// ==================== 次頁：錯題本與收藏集 ====================

@Composable
private fun ReviewFullScreenPage(
    state: DaijiUiState,
    onToggleBookmarks: (Boolean) -> Unit,
    onSelectSubject: (HighSchoolSubject?) -> Unit,
    onStartMistakePractice: () -> Unit,
    onOpenDetail: (QuizQuestion) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = SeriesTheme.colors
    val list = state.filteredReviewQuestions
    val threshold = state.preferences.mistakeGraduationThreshold

    SeriesFullScreenDetailDialog(
        title = if (state.showBookmarksOnly) "星號收藏集" else "錯題本",
        tag = if (state.showBookmarksOnly) "${state.bookmarkedQuestions.size} 題" else "${state.mistakeQuestions.size} 題",
        onDismiss = onDismiss
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            SeriesPrimaryButton(
                text = "立即重刷這 ${list.size} 題錯題",
                onClick = onStartMistakePractice
            )
        }

        if (list.isEmpty()) {
            SeriesEmptyState(
                title = if (state.showBookmarksOnly) "還沒有收藏的題目" else "目前沒有錯題",
                subtitle = if (state.showBookmarksOnly) "刷題時點題目卡右上角書籤即可收藏" else "答錯的題目會自動收錄到這裡供複習",
                icon = Icons.Outlined.CheckCircleOutline
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                list.forEach { q ->
                    val rec = state.progressMap[q.id]
                    val meta = buildString {
                        append(q.unit)
                        if (rec != null && rec.isInMistakeBook) {
                            append(" · 畢業 ${rec.mistakeConsecutiveCorrect}/$threshold")
                        }
                        if (rec != null && rec.attempts > 0) {
                            append(" · 答對 ${rec.correctCount}/${rec.attempts}")
                        }
                    }
                    val subtitleText = if (!rec?.personalNote.isNullOrBlank()) {
                        "筆記：${rec?.personalNote}"
                    } else {
                        "考點：${q.concept}"
                    }
                    SeriesListCard(
                        title = q.prompt,
                        tag = q.displaySubjectLabel,
                        metaText = meta,
                        subtitle = subtitleText,
                        onClick = { onOpenDetail(q) }
                    )
                }
            }
        }
    }
}

// ==================== 次頁：學習統計與弱點 ====================

@Composable
private fun StatsFullScreenPage(
    state: DaijiUiState,
    onPracticeWeakConcept: (HighSchoolSubject, String) -> Unit,
    onRequestReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = SeriesTheme.colors
    val dailyGoal = state.preferences.dailyGoal.coerceAtLeast(1)
    val todayCount = state.todayAnsweredCount
    val dailyRatio = (todayCount.toFloat() / dailyGoal).coerceIn(0f, 1f)
    val dateFmt = remember { SimpleDateFormat("MM/dd HH:mm", Locale.US) }

    SeriesFullScreenDetailDialog(
        title = "學習統計與弱點",
        tag = "統計",
        onDismiss = onDismiss
    ) {
        // 1. 今日學習節奏
        SeriesSectionCard(
            title = "今日學習節奏",
            trailing = {
                Box(
                    modifier = Modifier
                        .background(colors.accentSoft, SeriesShapes.MicroTag)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "連續 ${state.studyStreakDays} 天",
                        color = colors.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "今日進度：$todayCount / $dailyGoal 題",
                    color = colors.inkPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (todayCount >= dailyGoal) "已達標 ✓" else "還差 ${dailyGoal - todayCount} 題",
                    color = if (todayCount >= dailyGoal) colors.correct else colors.inkMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(colors.softSurface, SeriesShapes.MicroTag)
            ) {
                if (dailyRatio > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(dailyRatio)
                            .fillMaxHeight()
                            .background(
                                if (todayCount >= dailyGoal) colors.correct else colors.accent,
                                SeriesShapes.MicroTag
                            )
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                state.last7DaysLogs.forEach { (label, count) ->
                    val reached = count >= dailyGoal
                    val active = count > 0
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    when {
                                        reached -> colors.correctSoft
                                        active -> colors.accentSoft
                                        else -> colors.softSurface
                                    },
                                    SeriesShapes.Badge
                                )
                                .border(
                                    SeriesDimens.HairlineWidth,
                                    when {
                                        reached -> colors.correct
                                        active -> colors.accent
                                        else -> colors.hairline
                                    },
                                    SeriesShapes.Badge
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (count > 0) "$count" else "·",
                                color = when {
                                    reached -> colors.correct
                                    active -> colors.accent
                                    else -> colors.inkMuted
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Text(text = label, color = colors.inkMuted, fontSize = 10.sp)
                    }
                }
            }
        }

        // 2. 總覽數據列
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

        // 3. 弱點考點 Top 5
        if (state.weakConceptStats.isNotEmpty()) {
            SeriesSectionCard(title = "弱點考點 Top 5") {
                state.weakConceptStats.forEach { stat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.paperBg, SeriesShapes.Badge)
                            .border(SeriesDimens.HairlineWidth, colors.hairline, SeriesShapes.Badge)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${stat.subject.label} · ${stat.concept}",
                                color = colors.inkPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "正確率 ${stat.accuracyPercent}%（作答 ${stat.totalAttempts} 次 · 錯題 ${stat.mistakeCount}）",
                                color = if (stat.accuracyPercent < 60) colors.wrong else colors.inkMuted,
                                fontSize = 11.sp
                            )
                        }
                        TextButton(
                            onClick = { onPracticeWeakConcept(stat.subject, stat.concept) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("開刷", color = colors.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // 4. 高中九科正確率總覽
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

        // 5. 限時小測驗歷史成績
        if (state.completedExams.isNotEmpty()) {
            SeriesSectionCard(title = "限時小測驗歷史成績") {
                state.completedExams.take(10).forEach { exam ->
                    val total = exam.totalQuestions.coerceAtLeast(1)
                    val pct = (exam.scoreCount * 100) / total
                    val subjectLabel = exam.subjectFilter?.let {
                        HighSchoolSubject.fromLabelOrName(it)?.label
                    } ?: "全科"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.paperBg, SeriesShapes.Badge)
                            .border(SeriesDimens.HairlineWidth, colors.hairline, SeriesShapes.Badge)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "$subjectLabel · ${exam.totalQuestions} 題",
                                color = colors.inkPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${dateFmt.format(Date(exam.finishedAt))} · 耗時 ${formatExamTime(exam.durationSec)}",
                                color = colors.inkMuted,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = "${exam.scoreCount}/$total ($pct%)",
                            color = if (pct >= 80) colors.correct else colors.accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        SeriesOutlinedButton(
            text = "重置作答紀錄",
            icon = Icons.Outlined.RestartAlt,
            onClick = onRequestReset
        )
    }
}

// ==================== 題目詳情與個人筆記 Dialog ====================

@Composable
private fun QuestionDetailDialog(
    question: QuizQuestion,
    progress: QuestionProgress?,
    graduationThreshold: Int,
    onToggleBookmark: () -> Unit,
    onEditNote: () -> Unit,
    onRemoveMistake: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = SeriesTheme.colors
    val fontScale = SeriesTheme.fontScale
    val note = progress?.personalNote.orEmpty()

    SeriesFullScreenDetailDialog(
        title = "${question.displaySubjectLabel} · ${question.unit}",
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
        SeriesSectionCard(
            title = if (progress?.isInMistakeBook == true) {
                "題目內容 · 畢業進度 ${progress.mistakeConsecutiveCorrect}/$graduationThreshold"
            } else {
                "題目內容"
            }
        ) {
            Text(
                text = question.prompt,
                color = colors.inkPrimary,
                fontSize = (15f * fontScale).sp,
                lineHeight = (24f * fontScale).sp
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
                            fontSize = (13f * fontScale).sp,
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
                fontSize = (14f * fontScale).sp,
                lineHeight = (22f * fontScale).sp
            )
        }

        SeriesSectionCard(
            title = "個人筆記",
            trailing = {
                TextButton(
                    onClick = onEditNote,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = if (note.isBlank()) "新增筆記" else "編輯",
                        color = colors.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        ) {
            Text(
                text = if (note.isBlank()) "尚未撰寫個人筆記，點擊右上角記錄易錯點或解題口訣。" else note,
                color = if (note.isBlank()) colors.inkMuted else colors.inkPrimary,
                fontSize = 13.sp,
                lineHeight = 20.sp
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

@Composable
private fun PersonalNoteDialog(
    question: QuizQuestion,
    initialNote: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = SeriesTheme.colors
    var text by remember(question.id) { mutableStateOf(initialNote) }

    SeriesAlertDialog(
        title = "個人筆記",
        icon = Icons.Outlined.EditNote,
        confirmText = "儲存",
        dismissText = "取消",
        onConfirm = { onSave(text) },
        onDismiss = onDismiss
    ) {
        Text(
            text = "${question.displaySubjectLabel} · ${question.concept}",
            color = colors.inkMuted,
            fontSize = 11.sp
        )
        OutlinedTextField(
            value = text,
            onValueChange = { if (it.length <= 200) text = it },
            placeholder = {
                Text("記下容易混淆的關鍵字或解題口訣（最多 200 字）", fontSize = 12.sp, color = colors.inkMuted)
            },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.hairline,
                focusedTextColor = colors.inkPrimary,
                unfocusedTextColor = colors.inkPrimary
            )
        )
        Text(
            text = "${text.length} / 200",
            color = colors.inkMuted,
            fontSize = 11.sp
        )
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
