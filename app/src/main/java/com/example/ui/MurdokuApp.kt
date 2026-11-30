package com.example.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.PuzzleDefinition
import com.example.pdf.MurdokuPdfExporter
import com.example.ui.components.CluedokuComicCard
import com.example.ui.components.CluedokuComicSurface
import com.example.ui.components.cluedokuBorderColor
import com.example.ui.components.cluedokuInkColor
import com.example.ui.screens.InteractiveTutorialScreen
import com.example.ui.screens.LaytonIntroScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PuzzleScreen
import com.example.ui.screens.RulesAndOfflineScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.CluedokuAmber
import com.example.ui.theme.CluedokuCoral
import com.example.ui.theme.CluedokuCream
import com.example.ui.theme.CluedokuInk
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MurdokuTheme
import kotlinx.coroutines.launch

private enum class AppTab(val labelNl: String) {
    ZAKEN("Zaken"),
    SPELEN("Spelen"),
    STATISTIEKEN("Statistieken"),
    REGELS("Regels")
}

@Composable
fun MurdokuApp(
    viewModel: MurdokuViewModel = viewModel(),
    onThemeChanged: (Boolean) -> Unit = {}
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val vaultStatus by viewModel.vaultStatus.collectAsStateWithLifecycle()
    val libraryState by viewModel.libraryState.collectAsStateWithLifecycle()
    val dailyPuzzleState by viewModel.dailyPuzzleState.collectAsStateWithLifecycle()
    val statsState by viewModel.statsState.collectAsStateWithLifecycle()
    val activeState by viewModel.activeState.collectAsStateWithLifecycle()
    val isDeviceOnline by viewModel.isDeviceOnline.collectAsStateWithLifecycle()

    val darkTheme = if (settings.followSystemTheme) isSystemInDarkTheme() else settings.darkTheme
    LaunchedEffect(darkTheme) {
        onThemeChanged(darkTheme)
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(AppTab.ZAKEN) }
    var lastOpenedPuzzleNumber by remember { mutableIntStateOf(1) }
    var pendingPdfPuzzles by remember { mutableStateOf<List<PuzzleDefinition>>(emptyList()) }
    var showPauseOverlay by remember { mutableStateOf(false) }
    var pendingLeaveTab by remember { mutableStateOf(AppTab.ZAKEN) }

    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        val puzzles = pendingPdfPuzzles
        pendingPdfPuzzles = emptyList()
        if (uri != null && puzzles.isNotEmpty()) {
            scope.launch {
                val res = MurdokuPdfExporter.writePdfToUri(
                    context = context,
                    uri = uri,
                    puzzles = puzzles,
                    includeSolution = settings.includeSolutionInPdf
                )
                if (res.isSuccess) {
                    val msg = if (puzzles.size == 1) {
                        "PDF opgeslagen voor Zaak #${puzzles.first().puzzleNumber}."
                    } else {
                        "PDF-bundel met ${puzzles.size} puzzels opgeslagen."
                    }
                    snackbarHostState.showSnackbar(msg)
                } else {
                    snackbarHostState.showSnackbar("Opslaan als PDF mislukt.")
                }
            }
        }
    }

    fun requestLeaveGame(targetTab: AppTab) {
        val activeUnsolved = currentTab == AppTab.SPELEN &&
            activeState.puzzle != null &&
            activeState.progress?.isSolved != true &&
            !activeState.showSolvedDialog
        if (activeUnsolved) {
            viewModel.pauseTimer()
            pendingLeaveTab = targetTab
            showPauseOverlay = true
        } else {
            if (currentTab == AppTab.SPELEN) viewModel.pauseTimer()
            showPauseOverlay = false
            currentTab = targetTab
        }
    }

    // Timer pauzeren/hervatten op lifecycle
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    viewModel.pauseTimer()
                    if (settings.hasCompletedIntro &&
                        currentTab == AppTab.SPELEN &&
                        activeState.puzzle != null &&
                        activeState.progress?.isSolved != true &&
                        !activeState.showSolvedDialog
                    ) {
                        pendingLeaveTab = AppTab.ZAKEN
                        showPauseOverlay = true
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    viewModel.refreshDailyPuzzleDate()
                    if (currentTab == AppTab.SPELEN && !showPauseOverlay) {
                        viewModel.resumeTimerIfActive()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun openPuzzle(puzzleNumber: Int) {
        lastOpenedPuzzleNumber = puzzleNumber
        showPauseOverlay = false
        viewModel.openPuzzle(puzzleNumber)
        currentTab = AppTab.SPELEN
    }

    fun exportPuzzlesAsPdf(puzzles: List<PuzzleDefinition>, printDirectly: Boolean) {
        if (puzzles.isEmpty()) return
        if (printDirectly) {
            MurdokuPdfExporter.printPuzzles(context, puzzles, settings.includeSolutionInPdf)
        } else {
            pendingPdfPuzzles = puzzles
            val defaultName = if (puzzles.size == 1) {
                "Murdoku_NL_Zaak_${puzzles.first().puzzleNumber}.pdf"
            } else {
                "Murdoku_NL_Bundel_${puzzles.size}_Zaken.pdf"
            }
            createPdfLauncher.launch(defaultName)
        }
    }

    BackHandler(enabled = settings.hasCompletedIntro && settings.hasCompletedTutorial && showPauseOverlay) {
        showPauseOverlay = false
        viewModel.resumeTimerIfActive()
    }

    // BackHandler voor sub-tabbladen terug naar Zaken-overzicht
    BackHandler(enabled = settings.hasCompletedIntro && settings.hasCompletedTutorial && !showPauseOverlay && currentTab != AppTab.ZAKEN) {
        if (currentTab == AppTab.SPELEN) {
            requestLeaveGame(AppTab.ZAKEN)
        } else {
            currentTab = AppTab.ZAKEN
        }
    }

    MurdokuTheme(darkTheme = darkTheme) {
        if (!settings.hasCompletedIntro) {
            LaytonIntroScreen(
                initialName = settings.detectiveName,
                initialAvatarId = settings.detectiveAvatarId,
                darkTheme = darkTheme,
                onPlayTick = viewModel::playUiTick,
                onCompleteIntro = viewModel::completeIntro
            )
        } else if (!settings.hasCompletedTutorial) {
            InteractiveTutorialScreen(
                detectiveName = settings.detectiveName,
                detectiveAvatarId = settings.detectiveAvatarId,
                darkTheme = darkTheme,
                onPlayTick = viewModel::playUiTick,
                onCompleteTutorial = viewModel::completeTutorial
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 800.dp

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 0.dp,
                                    modifier = Modifier.border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    NavigationBarItem(
                                        selected = currentTab == AppTab.ZAKEN,
                                        onClick = { requestLeaveGame(AppTab.ZAKEN) },
                                        icon = { Icon(Icons.Rounded.FolderCopy, contentDescription = null) },
                                        label = { Text(AppTab.ZAKEN.labelNl, maxLines = 1, softWrap = false, fontSize = 11.sp, overflow = TextOverflow.Ellipsis) },
                                        modifier = Modifier.testTag("nav_zaken")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == AppTab.SPELEN,
                                        onClick = {
                                            if (activeState.puzzle == null) {
                                                openPuzzle(lastOpenedPuzzleNumber)
                                            } else {
                                                currentTab = AppTab.SPELEN
                                                if (!showPauseOverlay) viewModel.resumeTimerIfActive()
                                            }
                                        },
                                        icon = { Icon(Icons.Rounded.GridView, contentDescription = null) },
                                        label = { Text(AppTab.SPELEN.labelNl, maxLines = 1, softWrap = false, fontSize = 11.sp, overflow = TextOverflow.Ellipsis) },
                                        modifier = Modifier.testTag("nav_spelen")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == AppTab.STATISTIEKEN,
                                        onClick = { requestLeaveGame(AppTab.STATISTIEKEN) },
                                        icon = { Icon(Icons.Rounded.BarChart, contentDescription = null) },
                                        label = { Text(AppTab.STATISTIEKEN.labelNl, maxLines = 1, softWrap = false, fontSize = 11.sp, overflow = TextOverflow.Ellipsis) },
                                        modifier = Modifier.testTag("nav_statistieken")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == AppTab.REGELS,
                                        onClick = { requestLeaveGame(AppTab.REGELS) },
                                        icon = { Icon(Icons.Rounded.MenuBook, contentDescription = null) },
                                        label = { Text(AppTab.REGELS.labelNl, maxLines = 1, softWrap = false, fontSize = 11.sp, overflow = TextOverflow.Ellipsis) },
                                        modifier = Modifier.testTag("nav_regels")
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useRail) {
                                NavigationRail {
                                    NavigationRailItem(
                                        selected = currentTab == AppTab.ZAKEN,
                                        onClick = { requestLeaveGame(AppTab.ZAKEN) },
                                        icon = { Icon(Icons.Rounded.FolderCopy, contentDescription = null) },
                                        label = { Text(AppTab.ZAKEN.labelNl) },
                                        modifier = Modifier.testTag("rail_zaken")
                                    )
                                    NavigationRailItem(
                                        selected = currentTab == AppTab.SPELEN,
                                        onClick = {
                                            if (activeState.puzzle == null) {
                                                openPuzzle(lastOpenedPuzzleNumber)
                                            } else {
                                                currentTab = AppTab.SPELEN
                                                if (!showPauseOverlay) viewModel.resumeTimerIfActive()
                                            }
                                        },
                                        icon = { Icon(Icons.Rounded.GridView, contentDescription = null) },
                                        label = { Text(AppTab.SPELEN.labelNl) },
                                        modifier = Modifier.testTag("rail_spelen")
                                    )
                                    NavigationRailItem(
                                        selected = currentTab == AppTab.STATISTIEKEN,
                                        onClick = { requestLeaveGame(AppTab.STATISTIEKEN) },
                                        icon = { Icon(Icons.Rounded.BarChart, contentDescription = null) },
                                        label = { Text(AppTab.STATISTIEKEN.labelNl) },
                                        modifier = Modifier.testTag("rail_statistieken")
                                    )
                                    NavigationRailItem(
                                        selected = currentTab == AppTab.REGELS,
                                        onClick = { requestLeaveGame(AppTab.REGELS) },
                                        icon = { Icon(Icons.Rounded.MenuBook, contentDescription = null) },
                                        label = { Text(AppTab.REGELS.labelNl) },
                                        modifier = Modifier.testTag("rail_regels")
                                    )
                                }
                            }

                    when (currentTab) {
                        AppTab.ZAKEN -> {
                            LibraryScreen(
                                libraryState = libraryState,
                                dailyPuzzleState = dailyPuzzleState,
                                vaultStatus = vaultStatus,
                                isDeviceOnline = isDeviceOnline,
                                offlineTravelMode = settings.offlineTravelMode,
                                detectiveName = settings.detectiveName,
                                detectiveAvatarId = settings.detectiveAvatarId,
                                darkTheme = darkTheme,
                                soundEffectsEnabled = settings.soundEffectsEnabled,
                                onToggleDarkMode = { enable -> viewModel.setThemeMode(followSystem = false, darkTheme = enable) },
                                onToggleSoundEffects = viewModel::setSoundEffectsEnabled,
                                onUpdateDetectiveProfile = viewModel::setDetectiveProfile,
                                onSelectDifficulty = viewModel::setDifficultyFilter,
                                onSelectStatus = viewModel::setStatusFilter,
                                onSearchChange = viewModel::setSearchQuery,
                                onOpenPuzzle = ::openPuzzle,
                                onOpenDailyPuzzle = ::openPuzzle,
                                onGenerateExtraPuzzle = { diff ->
                                    viewModel.generateAndOpenExtraPuzzle(diff) { newNum ->
                                        openPuzzle(newNum)
                                    }
                                },
                                onExportSinglePdf = { puzzleNum ->
                                    scope.launch {
                                        viewModel.getPuzzleForExport(puzzleNum)?.let { def ->
                                            exportPuzzlesAsPdf(listOf(def), printDirectly = false)
                                        }
                                    }
                                },
                                onExportBundlePdf = { numbers, printDirectly ->
                                    scope.launch {
                                        val list = viewModel.getBundlePuzzles(numbers)
                                        exportPuzzlesAsPdf(list, printDirectly)
                                    }
                                }
                            )
                        }

                        AppTab.SPELEN -> {
                            PuzzleScreen(
                                state = activeState,
                                autoCrossEnabled = settings.autoCrossOnPlace,
                                soundEffectsEnabled = settings.soundEffectsEnabled,
                                isDailyPuzzle = activeState.puzzle?.puzzleNumber == dailyPuzzleState.info.puzzleNumber,
                                darkTheme = darkTheme,
                                onBack = { requestLeaveGame(AppTab.ZAKEN) },
                                onCellTap = viewModel::onCellTap,
                                onCellLongPress = viewModel::onCellLongPress,
                                onSelectToolMode = viewModel::setToolMode,
                                onSelectPerson = viewModel::selectPerson,
                                onDismissPersonClues = viewModel::dismissPersonClues,
                                onUndo = viewModel::undo,
                                onRedo = viewModel::redo,
                                onRequestHint = viewModel::requestHint,
                                onVerify = viewModel::verifyCurrentProgress,
                                onReset = viewModel::resetCurrentPuzzle,
                                onToggleAutoCross = viewModel::setAutoCrossOnPlace,
                                onToggleSoundEffects = viewModel::setSoundEffectsEnabled,
                                onToggleDarkMode = { enable -> viewModel.setThemeMode(followSystem = false, darkTheme = enable) },
                                onToggleClue = viewModel::toggleClueChecked,
                                onSelectKiller = viewModel::selectKillerCandidate,
                                onSubmitSolution = viewModel::submitSolution,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onDismissFeedback = viewModel::clearFeedback,
                                onDismissSolvedDialog = viewModel::dismissSolvedDialog,
                                onNextPuzzle = { nextNum ->
                                    scope.launch {
                                        val exists = viewModel.getPuzzleForExport(nextNum) != null
                                        if (exists) {
                                            openPuzzle(nextNum)
                                        } else {
                                            val diff = activeState.puzzle?.difficulty ?: com.example.model.Difficulty.BEGINNER
                                            viewModel.generateAndOpenExtraPuzzle(diff) { created ->
                                                openPuzzle(created)
                                            }
                                        }
                                    }
                                },
                                onExportPdf = { def ->
                                    exportPuzzlesAsPdf(listOf(def), printDirectly = false)
                                },
                                onPrintDirect = { def ->
                                    exportPuzzlesAsPdf(listOf(def), printDirectly = true)
                                },
                                onPauseTimer = viewModel::pauseTimer,
                                onResumeTimer = viewModel::resumeTimerIfActive,
                                onOpenPauseOverlay = {
                                    viewModel.pauseTimer()
                                    pendingLeaveTab = AppTab.ZAKEN
                                    showPauseOverlay = true
                                }
                            )
                        }

                        AppTab.STATISTIEKEN -> {
                            StatsScreen(
                                stats = statsState,
                                dailyPuzzleState = dailyPuzzleState,
                                detectiveName = settings.detectiveName,
                                detectiveAvatarId = settings.detectiveAvatarId,
                                darkTheme = darkTheme,
                                onStartPlaying = { openPuzzle(lastOpenedPuzzleNumber) },
                                onOpenPuzzle = ::openPuzzle
                            )
                        }

                        AppTab.REGELS -> {
                            RulesAndOfflineScreen(
                                vaultStatus = vaultStatus,
                                settings = settings,
                                isDeviceOnline = isDeviceOnline,
                                totalSolved = libraryState.totalSolved,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetOfflineTravelMode = viewModel::setOfflineTravelMode,
                                onSetAutoCross = viewModel::setAutoCrossOnPlace,
                                onSetIncludePdfSolution = viewModel::setIncludeSolutionInPdf,
                                onSetSoundEffects = viewModel::setSoundEffectsEnabled,
                                onExportDifficultySamplePdf = { diff ->
                                    scope.launch {
                                        val start = when (diff) {
                                            com.example.model.Difficulty.BEGINNER -> 1
                                            com.example.model.Difficulty.GEVORDERD -> 2501
                                            com.example.model.Difficulty.UITDAGEND -> 5001
                                            com.example.model.Difficulty.EXPERT -> 7501
                                        }
                                        val list = viewModel.getBundlePuzzles((start until start + 5).toList())
                                        exportPuzzlesAsPdf(list, printDirectly = false)
                                    }
                                },
                                onReplayIntro = viewModel::replayIntro,
                                onStartTutorial = viewModel::replayTutorial
                            )
                        }
                    }
                }
            }

                    // Overlay-pauzemenu bij het verlaten van het spelscherm of via pauzeknop
                    AnimatedVisibility(
                        visible = showPauseOverlay && currentTab == AppTab.SPELEN,
                        enter = fadeIn() + scaleIn(initialScale = 0.94f),
                        exit = fadeOut() + scaleOut(targetScale = 0.94f)
                    ) {
                        PauseMenuOverlay(
                            puzzleNumber = activeState.puzzle?.puzzleNumber,
                            puzzleTitle = activeState.puzzle?.titleNl.orEmpty(),
                            elapsedSeconds = activeState.progress?.elapsedSeconds ?: 0,
                            darkTheme = darkTheme,
                            onResume = {
                                viewModel.playUiTick()
                                showPauseOverlay = false
                                viewModel.resumeTimerIfActive()
                            },
                            onRestartPuzzle = {
                                viewModel.playUiTick()
                                showPauseOverlay = false
                                viewModel.resetCurrentPuzzle()
                            },
                            onReturnToMap = {
                                viewModel.playUiTick()
                                viewModel.pauseTimer()
                                showPauseOverlay = false
                                currentTab = pendingLeaveTab
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PauseMenuOverlay(
    puzzleNumber: Int?,
    puzzleTitle: String,
    elapsedSeconds: Int,
    darkTheme: Boolean,
    onResume: () -> Unit,
    onRestartPuzzle: () -> Unit,
    onReturnToMap: () -> Unit
) {
    val mins = elapsedSeconds / 60
    val secs = elapsedSeconds % 60
    val formattedTime = "%02d:%02d".format(mins, secs)
    val cardBg = if (darkTheme) Color(0xFF262036) else CluedokuCream
    val borderCol = cluedokuBorderColor(darkTheme)
    val shadowCol = cluedokuInkColor(darkTheme)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x6B2C243D))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onResume
            )
            .testTag("pause_menu_overlay"),
        contentAlignment = Alignment.Center
    ) {
        CluedokuComicCard(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            fillWidth = true,
            cornerRadius = 24.dp,
            borderWidth = 2.5.dp,
            shadowOffsetX = 3.dp,
            shadowOffsetY = 5.dp,
            backgroundColor = cardBg,
            borderColor = borderCol,
            shadowColor = shadowCol
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .background(CluedokuCoral)
                )

                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CluedokuAmber,
                        modifier = Modifier
                            .size(54.dp)
                            .border(2.dp, borderCol, CircleShape)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = null,
                                tint = CluedokuInk,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Spel gepauzeerd",
                            fontFamily = FredokaFamily,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        if (puzzleNumber != null) {
                            Text(
                                text = "Zaak #$puzzleNumber · $puzzleTitle",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.border(1.2.dp, borderCol, RoundedCornerShape(999.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = formattedTime,
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    CluedokuComicSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("pause_resume_button"),
                        cornerRadius = 14.dp,
                        borderWidth = 2.dp,
                        shadowOffsetX = 2.dp,
                        shadowOffsetY = 3.dp,
                        backgroundColor = CluedokuCoral,
                        borderColor = borderCol,
                        shadowColor = shadowCol,
                        onClick = onResume
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Hervatten", fontFamily = FredokaFamily, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    CluedokuComicSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pause_restart_button"),
                        cornerRadius = 14.dp,
                        borderWidth = 1.75.dp,
                        shadowOffsetX = 1.5.dp,
                        shadowOffsetY = 2.5.dp,
                        backgroundColor = CluedokuAmber,
                        borderColor = borderCol,
                        shadowColor = shadowCol,
                        onClick = onRestartPuzzle
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = CluedokuInk, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Puzzel herstarten", fontFamily = FredokaFamily, fontWeight = FontWeight.Bold, color = CluedokuInk)
                        }
                    }

                    CluedokuComicSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pause_return_to_map_button"),
                        cornerRadius = 14.dp,
                        borderWidth = 1.75.dp,
                        shadowOffsetX = 1.5.dp,
                        shadowOffsetY = 2.5.dp,
                        backgroundColor = MaterialTheme.colorScheme.surface,
                        borderColor = borderCol,
                        shadowColor = shadowCol,
                        onClick = onReturnToMap
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ExitToApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Terug naar overzicht",
                                fontFamily = FredokaFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
