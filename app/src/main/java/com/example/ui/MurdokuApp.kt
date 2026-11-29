package com.example.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.PuzzleDefinition
import com.example.pdf.MurdokuPdfExporter
import com.example.ui.screens.LaytonIntroScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PuzzleScreen
import com.example.ui.screens.RulesAndOfflineScreen
import com.example.ui.screens.StatsScreen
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

    // Timer pauzeren/hervatten op lifecycle
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.pauseTimer()
                Lifecycle.Event.ON_RESUME -> {
                    viewModel.refreshDailyPuzzleDate()
                    if (currentTab == AppTab.SPELEN) viewModel.resumeTimerIfActive()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun openPuzzle(puzzleNumber: Int) {
        lastOpenedPuzzleNumber = puzzleNumber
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

    // BackHandler voor sub-tabbladen terug naar Zaken-overzicht
    BackHandler(enabled = settings.hasCompletedIntro && currentTab != AppTab.ZAKEN) {
        if (currentTab == AppTab.SPELEN) viewModel.pauseTimer()
        currentTab = AppTab.ZAKEN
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
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 800.dp

                Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar {
                            NavigationBarItem(
                                selected = currentTab == AppTab.ZAKEN,
                                onClick = {
                                    if (currentTab == AppTab.SPELEN) viewModel.pauseTimer()
                                    currentTab = AppTab.ZAKEN
                                },
                                icon = { Icon(Icons.Rounded.FolderCopy, contentDescription = null) },
                                label = { Text(AppTab.ZAKEN.labelNl) },
                                modifier = Modifier.testTag("nav_zaken")
                            )
                            NavigationBarItem(
                                selected = currentTab == AppTab.SPELEN,
                                onClick = {
                                    if (activeState.puzzle == null) {
                                        openPuzzle(lastOpenedPuzzleNumber)
                                    } else {
                                        currentTab = AppTab.SPELEN
                                        viewModel.resumeTimerIfActive()
                                    }
                                },
                                icon = { Icon(Icons.Rounded.GridView, contentDescription = null) },
                                label = { Text(AppTab.SPELEN.labelNl) },
                                modifier = Modifier.testTag("nav_spelen")
                            )
                            NavigationBarItem(
                                selected = currentTab == AppTab.STATISTIEKEN,
                                onClick = {
                                    if (currentTab == AppTab.SPELEN) viewModel.pauseTimer()
                                    currentTab = AppTab.STATISTIEKEN
                                },
                                icon = { Icon(Icons.Rounded.BarChart, contentDescription = null) },
                                label = { Text(AppTab.STATISTIEKEN.labelNl) },
                                modifier = Modifier.testTag("nav_statistieken")
                            )
                            NavigationBarItem(
                                selected = currentTab == AppTab.REGELS,
                                onClick = {
                                    if (currentTab == AppTab.SPELEN) viewModel.pauseTimer()
                                    currentTab = AppTab.REGELS
                                },
                                icon = { Icon(Icons.Rounded.MenuBook, contentDescription = null) },
                                label = { Text(AppTab.REGELS.labelNl) },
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
                                onClick = {
                                    if (currentTab == AppTab.SPELEN) viewModel.pauseTimer()
                                    currentTab = AppTab.ZAKEN
                                },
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
                                        viewModel.resumeTimerIfActive()
                                    }
                                },
                                icon = { Icon(Icons.Rounded.GridView, contentDescription = null) },
                                label = { Text(AppTab.SPELEN.labelNl) },
                                modifier = Modifier.testTag("rail_spelen")
                            )
                            NavigationRailItem(
                                selected = currentTab == AppTab.STATISTIEKEN,
                                onClick = {
                                    if (currentTab == AppTab.SPELEN) viewModel.pauseTimer()
                                    currentTab = AppTab.STATISTIEKEN
                                },
                                icon = { Icon(Icons.Rounded.BarChart, contentDescription = null) },
                                label = { Text(AppTab.STATISTIEKEN.labelNl) },
                                modifier = Modifier.testTag("rail_statistieken")
                            )
                            NavigationRailItem(
                                selected = currentTab == AppTab.REGELS,
                                onClick = {
                                    if (currentTab == AppTab.SPELEN) viewModel.pauseTimer()
                                    currentTab = AppTab.REGELS
                                },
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
                                onBack = {
                                    viewModel.pauseTimer()
                                    currentTab = AppTab.ZAKEN
                                },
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
                                            com.example.model.Difficulty.GEVORDERD -> 626
                                            com.example.model.Difficulty.UITDAGEND -> 1251
                                            com.example.model.Difficulty.EXPERT -> 1876
                                        }
                                        val list = viewModel.getBundlePuzzles((start until start + 5).toList())
                                        exportPuzzlesAsPdf(list, printDirectly = false)
                                    }
                                },
                                onReplayIntro = viewModel::replayIntro
                            )
                        }
                    }
                }
            }
            }
        }
    }
}
