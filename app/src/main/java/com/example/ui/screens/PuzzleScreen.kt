package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.DutchMysteryContent
import com.example.engine.MurdokuScoring
import com.example.engine.ScoreBreakdown
import com.example.model.CellMark
import com.example.model.Clue
import com.example.model.Person
import com.example.model.PersonGender
import com.example.model.PuzzleDefinition
import com.example.model.PuzzleProgress
import com.example.ui.ActivePuzzleUiState
import com.example.ui.SolveToolMode
import com.example.ui.components.CluedokuComicCard
import com.example.ui.components.CluedokuComicSurface
import com.example.ui.components.CluedokuSuspectToken
import com.example.ui.components.MurdokuBoard
import com.example.ui.components.PersonPortraitAvatar
import com.example.ui.components.cluedokuBackdropBrush
import com.example.ui.components.cluedokuBorderColor
import com.example.ui.components.cluedokuInkColor
import com.example.ui.components.traitsForAvatar
import com.example.ui.theme.CaveatFamily
import com.example.ui.theme.CluedokuAmber
import com.example.ui.theme.CluedokuAmberBadge
import com.example.ui.theme.CluedokuCoral
import com.example.ui.theme.CluedokuCream
import com.example.ui.theme.CluedokuFemalePink
import com.example.ui.theme.CluedokuInk
import com.example.ui.theme.CluedokuInkMuted
import com.example.ui.theme.CluedokuMaleBlue
import com.example.ui.theme.CluedokuPlum
import com.example.ui.theme.CluedokuSage
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NunitoFamily
import com.example.ui.theme.SuspectBadgeColors
import com.example.ui.theme.SuspectBadgeColorsDark
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PuzzleScreen(
    state: ActivePuzzleUiState,
    autoCrossEnabled: Boolean,
    soundEffectsEnabled: Boolean,
    isDailyPuzzle: Boolean = false,
    darkTheme: Boolean = isSystemInDarkTheme(),
    onBack: () -> Unit,
    onCellTap: (Int, Int) -> Unit,
    onCellLongPress: (Int, Int) -> Unit,
    onSelectToolMode: (SolveToolMode) -> Unit,
    onSelectPerson: (Int) -> Unit,
    onDismissPersonClues: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onRequestHint: () -> Unit,
    onVerify: () -> Unit,
    onReset: () -> Unit,
    onToggleAutoCross: (Boolean) -> Unit,
    onToggleSoundEffects: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleClue: (Int) -> Unit,
    onSelectKiller: (Int) -> Unit,
    onSubmitSolution: () -> Unit,
    onToggleBookmark: () -> Unit,
    onDismissFeedback: () -> Unit,
    onDismissSolvedDialog: () -> Unit,
    onNextPuzzle: (Int) -> Unit,
    onExportPdf: (PuzzleDefinition) -> Unit,
    onPrintDirect: (PuzzleDefinition) -> Unit,
    onPauseTimer: () -> Unit = {},
    onResumeTimer: () -> Unit = {},
    onOpenPauseOverlay: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val puzzle = state.puzzle
    val progress = state.progress
    var showResetConfirm by remember { mutableStateOf(false) }
    var showAccusationDialog by remember { mutableStateOf(false) }

    if (puzzle == null || progress == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(cluedokuBackdropBrush(darkTheme)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = CluedokuCoral)
                Text(
                    text = "Zaak wordt geladen...",
                    fontFamily = FredokaFamily,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
        return
    }

    val placedPersonSet = remember(progress.gridMarks) {
        val set = mutableSetOf<Int>()
        progress.gridMarks.forEach { row ->
            row.forEach { m ->
                if (m is CellMark.PlacedPerson) set.add(m.personIndex)
            }
        }
        set
    }

    // Toon Cluedoku zaak-introductie pop-up bij het openen van een onbegonnen puzzel
    var showCaseIntro by remember(puzzle.puzzleNumber) {
        mutableStateOf(!progress.isSolved && progress.elapsedSeconds == 0 && placedPersonSet.isEmpty())
    }

    LaunchedEffect(showCaseIntro, puzzle.puzzleNumber) {
        if (showCaseIntro) {
            onPauseTimer()
        } else if (!progress.isSolved) {
            onResumeTimer()
        }
    }

    LaunchedEffect(state.showSolvedDialog) {
        if (state.showSolvedDialog) {
            showAccusationDialog = false
        }
    }

    val cluesByPerson = remember(puzzle.puzzleNumber, puzzle.clues, puzzle.persons) {
        puzzle.persons.associate { person ->
            person.index to puzzle.clues.filter { it.involvesPerson(person.index) }
        }
    }

    // Zorg dat er altijd een actief personage zichtbaar is in het aanwijzingen-kader (zoals Cluedoku)
    val activeCluePersonIndex = state.inspectedPersonIndex ?: state.selectedPersonIndex
    val activePerson = puzzle.persons.getOrNull(activeCluePersonIndex) ?: puzzle.persons.first()

    val shortLocation = remember(puzzle.titleNl) {
        DutchMysteryContent.extractLocationName(puzzle.titleNl)
    }

    val liveEstimatedScore = remember(
        puzzle.difficulty,
        progress.elapsedSeconds,
        progress.attempts,
        progress.hintsUsed,
        progress.isSolved,
        progress.score
    ) {
        if (progress.isSolved && progress.score > 0) {
            progress.score
        } else {
            MurdokuScoring.calculateScore(
                difficulty = puzzle.difficulty,
                elapsedSeconds = progress.elapsedSeconds,
                attempts = maxOf(1, progress.attempts),
                hintsUsed = progress.hintsUsed
            ).totalPoints
        }
    }

    val allPlacedCorrectly = remember(progress.gridMarks, puzzle) {
        val map = mutableMapOf<Int, Pair<Int, Int>>()
        for (r in 0 until puzzle.gridSize) {
            for (c in 0 until puzzle.gridSize) {
                val m = progress.gridMarks[r][c]
                if (m is CellMark.PlacedPerson) map[m.personIndex] = r to c
            }
        }
        map.size == puzzle.gridSize && (0 until puzzle.gridSize).all { idx ->
            val sol = puzzle.solutionByPerson[idx]
            map[idx] == (sol.row to sol.col)
        }
    }

    fun handleVerifyOrAccuse() {
        if (progress.isSolved) return
        if (allPlacedCorrectly) {
            showAccusationDialog = true
        } else {
            onVerify()
        }
    }

    val blurMod = if (showCaseIntro && Build.VERSION.SDK_INT >= 31) {
        Modifier.blur(10.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(cluedokuBackdropBrush(darkTheme))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(blurMod)
        ) {
            CluedokuPuzzleHeaderBar(
                puzzle = puzzle,
                shortLocation = shortLocation,
                placedCount = placedPersonSet.size,
                elapsedSeconds = progress.elapsedSeconds,
                liveScore = liveEstimatedScore,
                isPaused = showCaseIntro,
                isDailyPuzzle = isDailyPuzzle,
                darkTheme = darkTheme,
                onBack = onBack,
                onPauseClick = {
                    if (showCaseIntro) {
                        showCaseIntro = false
                    } else {
                        onOpenPauseOverlay()
                    }
                }
            )

            // Compacte feedbackmelding (bovenaan indien relevant)
            AnimatedVisibility(visible = state.feedbackMessage != null) {
                val msg = state.feedbackMessage ?: ""
                val bg = if (state.feedbackIsError) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                }
                val fg = if (state.feedbackIsError) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                }
                Surface(
                    color = bg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 3.dp)
                        .border(1.2.dp, cluedokuBorderColor(darkTheme), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = msg,
                            color = fg,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        if (placedPersonSet.size == puzzle.gridSize && !progress.isSolved && !state.feedbackIsError) {
                            TextButton(
                                onClick = { showAccusationDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text("Dader kiezen", fontWeight = FontWeight.Bold)
                            }
                        }
                        IconButton(
                            onClick = onDismissFeedback,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Melding sluiten",
                                tint = fg,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                val isWide = maxWidth >= 700.dp

                if (isWide) {
                    val tabletBoardCap = (maxHeight - 130.dp).coerceIn(300.dp, 530.dp)
                    Row(
                        modifier = Modifier
                            .widthIn(max = 1140.dp)
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.05f)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MurdokuBoard(
                                puzzle = puzzle,
                                gridMarks = progress.gridMarks,
                                conflictCells = state.conflictCells,
                                darkTheme = darkTheme,
                                maxBoardSize = tabletBoardCap,
                                onCellTap = onCellTap,
                                onCellLongPress = onCellLongPress
                            )

                            CluedokuBottomActionBar(
                                state = state,
                                puzzle = puzzle,
                                progress = progress,
                                allPlacedCorrectly = allPlacedCorrectly,
                                autoCrossEnabled = autoCrossEnabled,
                                soundEffectsEnabled = soundEffectsEnabled,
                                darkTheme = darkTheme,
                                onUndo = onUndo,
                                onRedo = onRedo,
                                onVerifyOrAccuse = ::handleVerifyOrAccuse,
                                onOpenAccusation = { showAccusationDialog = true },
                                onShowIntro = { showCaseIntro = true },
                                onToggleAutoCross = { onToggleAutoCross(!autoCrossEnabled) },
                                onToggleBookmark = onToggleBookmark,
                                onToggleSound = { onToggleSoundEffects(!soundEffectsEnabled) },
                                onToggleDarkMode = { onToggleDarkMode(!darkTheme) },
                                onExportPdf = { onExportPdf(puzzle) },
                                onPrintDirect = { onPrintDirect(puzzle) },
                                onRequestReset = { showResetConfirm = true }
                            )
                            Spacer(Modifier.height(8.dp))
                        }

                        Column(
                            modifier = Modifier
                                .weight(0.95f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CluedokuToolToolbar(
                                state = state,
                                darkTheme = darkTheme,
                                onSelectToolMode = onSelectToolMode,
                                onRequestHint = onRequestHint
                            )

                            CluedokuSuspectStrip(
                                persons = puzzle.persons,
                                selectedPersonIndex = state.selectedPersonIndex,
                                activeCluePersonIndex = activeCluePersonIndex,
                                placedPersons = placedPersonSet,
                                cluesByPerson = cluesByPerson,
                                darkTheme = darkTheme,
                                isTabletGrid = true,
                                onSelectPerson = onSelectPerson
                            )

                            CluedokuClueBoxCard(
                                person = activePerson,
                                clues = cluesByPerson[activePerson.index].orEmpty(),
                                checkedClueIds = progress.checkedClueIds,
                                darkTheme = darkTheme,
                                onToggleClue = onToggleClue
                            )

                            Spacer(Modifier.height(10.dp))
                        }
                    }
                } else {
                    // Phone Cluedoku-indeling (1-op-1 met de referentie-screenshots)
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MurdokuBoard(
                            puzzle = puzzle,
                            gridMarks = progress.gridMarks,
                            conflictCells = state.conflictCells,
                            darkTheme = darkTheme,
                            onCellTap = onCellTap,
                            onCellLongPress = onCellLongPress
                        )

                        CluedokuToolToolbar(
                            state = state,
                            darkTheme = darkTheme,
                            onSelectToolMode = onSelectToolMode,
                            onRequestHint = onRequestHint
                        )

                        CluedokuSuspectStrip(
                            persons = puzzle.persons,
                            selectedPersonIndex = state.selectedPersonIndex,
                            activeCluePersonIndex = activeCluePersonIndex,
                            placedPersons = placedPersonSet,
                            cluesByPerson = cluesByPerson,
                            darkTheme = darkTheme,
                            isTabletGrid = false,
                            onSelectPerson = onSelectPerson
                        )

                        CluedokuClueBoxCard(
                            person = activePerson,
                            clues = cluesByPerson[activePerson.index].orEmpty(),
                            checkedClueIds = progress.checkedClueIds,
                            darkTheme = darkTheme,
                            onToggleClue = onToggleClue
                        )

                        CluedokuBottomActionBar(
                            state = state,
                            puzzle = puzzle,
                            progress = progress,
                            allPlacedCorrectly = allPlacedCorrectly,
                            autoCrossEnabled = autoCrossEnabled,
                            soundEffectsEnabled = soundEffectsEnabled,
                            darkTheme = darkTheme,
                            onUndo = onUndo,
                            onRedo = onRedo,
                            onVerifyOrAccuse = ::handleVerifyOrAccuse,
                            onOpenAccusation = { showAccusationDialog = true },
                            onShowIntro = { showCaseIntro = true },
                            onToggleAutoCross = { onToggleAutoCross(!autoCrossEnabled) },
                            onToggleBookmark = onToggleBookmark,
                            onToggleSound = { onToggleSoundEffects(!soundEffectsEnabled) },
                            onToggleDarkMode = { onToggleDarkMode(!darkTheme) },
                            onExportPdf = { onExportPdf(puzzle) },
                            onPrintDirect = { onPrintDirect(puzzle) },
                            onRequestReset = { showResetConfirm = true }
                        )

                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }

        // Cluedoku Zaak-Introductie Pop-up Overlay (Screenshot 2)
        AnimatedVisibility(
            visible = showCaseIntro,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f)
        ) {
            CluedokuCaseIntroOverlay(
                puzzle = puzzle,
                shortLocation = shortLocation,
                darkTheme = darkTheme,
                onStartInvestigation = { showCaseIntro = false }
            )
        }
    }

    // Accusatie-dialoog ("Wie is de moordenaar?")
    if (showAccusationDialog) {
        CluedokuAccusationDialog(
            puzzle = puzzle,
            progress = progress,
            darkTheme = darkTheme,
            onSelectKiller = onSelectKiller,
            onSubmitSolution = {
                onSubmitSolution()
                if (progress.selectedKillerIndex == puzzle.killerPersonIndex && allPlacedCorrectly) {
                    showAccusationDialog = false
                }
            },
            onDismiss = { showAccusationDialog = false }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Bord leegmaken?", fontFamily = FredokaFamily) },
            text = { Text("Alle geplaatste personen, kruisjes en notities in deze puzzel worden gewist.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = CluedokuCoral),
                    onClick = {
                        showResetConfirm = false
                        onReset()
                    }
                ) { Text("Leegmaken") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Annuleren") }
            }
        )
    }

    if (state.showSolvedDialog) {
        val killer = puzzle.persons[puzzle.killerPersonIndex]
        val victim = puzzle.persons[0]
        val killerCoord = puzzle.solutionByPerson[puzzle.killerPersonIndex].toCoordLabel()
        val victimCoord = puzzle.solutionByPerson[0].toCoordLabel()
        val breakdown = state.lastScoreBreakdown ?: MurdokuScoring.calculateScore(
            difficulty = puzzle.difficulty,
            elapsedSeconds = progress.elapsedSeconds,
            attempts = maxOf(1, progress.attempts),
            hintsUsed = progress.hintsUsed
        )

        AlertDialog(
            onDismissRequest = onDismissSolvedDialog,
            icon = {
                CluedokuSuspectToken(
                    name = killer.name,
                    avatarId = killer.avatarId,
                    gender = killer.gender,
                    ringColor = CluedokuSage,
                    badgeLetter = killer.initial,
                    isVictim = false,
                    isPlaced = true,
                    darkTheme = darkTheme,
                    avatarSize = 58.dp,
                    showName = false
                )
            },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (isDailyPuzzle) {
                        Surface(
                            color = CluedokuAmber,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "Dagelijkse Puzzel Voltooid",
                                style = MaterialTheme.typography.labelSmall,
                                color = CluedokuInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                    Text(
                        text = "Zaak #${puzzle.puzzleNumber} Opgelost!",
                        fontFamily = FredokaFamily,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${killer.name} (${killer.role}) is ontmaskerd als de moordenaar! ${killer.name} stond op $killerCoord, direct diagonaal naast slachtoffer ${victim.name} ($victimCoord).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    ScoreBreakdownPanel(
                        breakdown = breakdown,
                        difficultyLabel = puzzle.difficulty.labelNl
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = CluedokuCoral),
                    onClick = {
                        onDismissSolvedDialog()
                        onNextPuzzle(puzzle.puzzleNumber + 1)
                    },
                    modifier = Modifier.testTag("next_puzzle_button")
                ) {
                    Text("Volgende zaak", fontFamily = FredokaFamily)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { onExportPdf(puzzle) }) {
                        Text("PDF")
                    }
                    TextButton(onClick = onDismissSolvedDialog) {
                        Text("Sluiten")
                    }
                }
            }
        )
    }
}

@Composable
private fun CluedokuPuzzleHeaderBar(
    puzzle: PuzzleDefinition,
    shortLocation: String,
    placedCount: Int,
    elapsedSeconds: Int,
    liveScore: Int,
    isPaused: Boolean,
    isDailyPuzzle: Boolean,
    darkTheme: Boolean,
    onBack: () -> Unit,
    onPauseClick: () -> Unit
) {
    val ink = if (darkTheme) Color(0xFFF3EFFB) else CluedokuInk
    val muted = if (darkTheme) Color(0xFFB5ACC9) else CluedokuInkMuted
    val formattedScore = remember(liveScore) {
        NumberFormat.getNumberInstance(Locale("nl", "NL")).format(liveScore)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 12.dp, top = 6.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag("back_to_library_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Terug naar overzicht",
                tint = ink,
                modifier = Modifier.size(30.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = puzzle.titleNl,
                    fontFamily = FredokaFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 20.sp,
                    color = ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isDailyPuzzle) {
                    Surface(
                        color = CluedokuAmber,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Today,
                                contentDescription = null,
                                tint = CluedokuInk,
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = "Dag",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CluedokuInk
                            )
                        }
                    }
                }
            }
            Text(
                text = "$shortLocation · niveau ${puzzle.puzzleNumber} · $placedCount/${puzzle.gridSize}",
                fontFamily = NunitoFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(8.dp))

        // Cluedoku Timer + Score Capsule met Pauzeknop
        CluedokuComicCard(
            fillWidth = false,
            cornerRadius = 999.dp,
            borderWidth = 1.5.dp,
            shadowOffsetX = 1.dp,
            shadowOffsetY = 2.dp,
            backgroundColor = MaterialTheme.colorScheme.surface,
            borderColor = cluedokuBorderColor(darkTheme),
            shadowColor = cluedokuInkColor(darkTheme),
            onClick = onPauseClick,
            modifier = Modifier.testTag("puzzle_pause_button")
        ) {
            Row(
                modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${formatDuration(elapsedSeconds)} · $formattedScore pt",
                    fontFamily = FredokaFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = ink,
                    maxLines = 1,
                    softWrap = false
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, cluedokuBorderColor(darkTheme), CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (isPaused) "Hervatten" else "Pauzeren",
                        tint = ink,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CluedokuToolToolbar(
    state: ActivePuzzleUiState,
    darkTheme: Boolean,
    onSelectToolMode: (SolveToolMode) -> Unit,
    onRequestHint: () -> Unit
) {
    val isSolved = state.progress?.isSolved == true
    val hintsUsed = state.progress?.hintsUsed ?: 0
    val hintsRemaining = (MurdokuScoring.MAX_HINTS_PER_PUZZLE - hintsUsed).coerceAtLeast(0)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        CluedokuActionButton(
            label = "Plaatsen",
            icon = Icons.Rounded.PersonOutline,
            selected = state.toolMode == SolveToolMode.PLACE,
            darkTheme = darkTheme,
            tag = "tool_place",
            onClick = { onSelectToolMode(SolveToolMode.PLACE) },
            modifier = Modifier.weight(1f)
        )
        CluedokuActionButton(
            label = "Wissen",
            icon = Icons.Rounded.Backspace,
            selected = state.toolMode == SolveToolMode.ERASE,
            darkTheme = darkTheme,
            tag = "tool_erase",
            onClick = { onSelectToolMode(SolveToolMode.ERASE) },
            modifier = Modifier.weight(1f)
        )
        CluedokuActionButton(
            label = "Kruisen",
            icon = Icons.Rounded.Close,
            selected = state.toolMode == SolveToolMode.CROSS,
            darkTheme = darkTheme,
            tag = "tool_cross",
            onClick = { onSelectToolMode(SolveToolMode.CROSS) },
            modifier = Modifier.weight(1f)
        )
        CluedokuActionButton(
            label = "Notitie",
            icon = Icons.Rounded.Edit,
            selected = state.toolMode == SolveToolMode.NOTES,
            darkTheme = darkTheme,
            tag = "tool_notes",
            onClick = { onSelectToolMode(SolveToolMode.NOTES) },
            modifier = Modifier.weight(1f)
        )

        // Hint-knop in Cluedoku goudgeel met rode teller-badge rechtsboven
        Box(modifier = Modifier.weight(1f)) {
            CluedokuActionButton(
                label = "Hint",
                icon = Icons.Rounded.Lightbulb,
                selected = false,
                customBgColor = if (hintsRemaining > 0 && !isSolved) CluedokuAmber else MaterialTheme.colorScheme.surfaceVariant,
                customFgColor = CluedokuInk,
                darkTheme = darkTheme,
                enabled = !isSolved && hintsRemaining > 0,
                tag = "hint_button",
                onClick = onRequestHint,
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-4).dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (hintsRemaining > 0) CluedokuCoral else CluedokuInkMuted)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = hintsRemaining.toString(),
                    fontFamily = FredokaFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun CluedokuActionButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    darkTheme: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    customBgColor: Color? = null,
    customFgColor: Color? = null
) {
    val bg = when {
        customBgColor != null -> customBgColor
        selected -> CluedokuPlum
        else -> MaterialTheme.colorScheme.surface
    }
    val fg = when {
        customFgColor != null -> customFgColor
        selected -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }

    CluedokuComicSurface(
        modifier = modifier
            .height(56.dp)
            .testTag(tag),
        cornerRadius = 12.dp,
        borderWidth = 1.6.dp,
        shadowOffsetX = 1.dp,
        shadowOffsetY = 2.dp,
        backgroundColor = bg,
        borderColor = cluedokuBorderColor(darkTheme),
        shadowColor = cluedokuInkColor(darkTheme),
        enabled = enabled,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 12.sp,
                color = fg,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CluedokuSuspectStrip(
    persons: List<Person>,
    selectedPersonIndex: Int,
    activeCluePersonIndex: Int,
    placedPersons: Set<Int>,
    cluesByPerson: Map<Int, List<Clue>>,
    darkTheme: Boolean,
    isTabletGrid: Boolean,
    onSelectPerson: (Int) -> Unit
) {
    val suspectColors = if (darkTheme) SuspectBadgeColorsDark else SuspectBadgeColors

    // Altijd personen met aanwijzingen eerst, personen zonder aanwijzingen laatst
    val sortedPersons = remember(persons, cluesByPerson) {
        persons.sortedWith(
            compareByDescending<Person> { cluesByPerson[it.index].orEmpty().isNotEmpty() }
                .thenBy { it.index }
        )
    }

    val renderToken: @Composable (Person) -> Unit = { person ->
        val personClues = cluesByPerson[person.index].orEmpty()
        val isActive = activeCluePersonIndex == person.index || selectedPersonIndex == person.index
        val isPlaced = person.index in placedPersons
        val ringColor = suspectColors[person.colorIndex % suspectColors.size]
        val badgeLetter = if (person.isVictim) "V" else ('A' + (person.index - 1).coerceAtLeast(0)).toString()

        CluedokuSuspectToken(
            name = person.name,
            avatarId = person.avatarId,
            gender = person.gender,
            ringColor = ringColor,
            badgeLetter = badgeLetter,
            isVictim = person.isVictim,
            isSelected = isActive,
            isPlaced = isPlaced,
            isMuted = personClues.isEmpty(),
            darkTheme = darkTheme,
            avatarSize = 48.dp,
            onClick = { onSelectPerson(person.index) },
            modifier = Modifier.testTag("select_person_${person.index}")
        )
    }

    if (isTabletGrid) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sortedPersons.forEach { person ->
                renderToken(person)
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            sortedPersons.forEach { person ->
                renderToken(person)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CluedokuClueBoxCard(
    person: Person,
    clues: List<Clue>,
    checkedClueIds: Set<Int>,
    darkTheme: Boolean,
    onToggleClue: (Int) -> Unit
) {
    val traits = remember(person.avatarId, person.gender, person.isVictim) {
        traitsForAvatar(person.avatarId, person.gender, person.isVictim)
    }

    CluedokuComicCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("person_clues_card_${person.index}"),
        fillWidth = true,
        cornerRadius = 14.dp,
        borderWidth = 1.6.dp,
        shadowOffsetX = 1.5.dp,
        shadowOffsetY = 2.5.dp,
        backgroundColor = MaterialTheme.colorScheme.surface,
        borderColor = cluedokuBorderColor(darkTheme),
        shadowColor = cluedokuInkColor(darkTheme)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (clues.isEmpty()) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) {
                            append("${person.name}: ")
                        }
                        append("Geen directe aanwijzing. Bepaal deze positie door de overige kamers, rijen en kolommen uit te sluiten.")
                    },
                    fontFamily = NunitoFamily,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                clues.forEachIndexed { idx, clue ->
                    val checked = clue.id in checkedClueIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleClue(clue.id) }
                            .padding(vertical = 2.dp)
                            .testTag("clue_item_${clue.id}"),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (clues.size > 1) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 3.dp)
                                    .size(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (checked) CluedokuSage else Color.Transparent)
                                    .border(
                                        1.4.dp,
                                        if (checked) CluedokuSage else MaterialTheme.colorScheme.outlineVariant,
                                        RoundedCornerShape(4.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (checked) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Afgevinkt",
                                        tint = Color.White,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }

                        val styledClue = buildClueHighlightText(
                            personName = if (idx == 0) person.name else null,
                            clueText = clue.textNl
                        )
                        Text(
                            text = styledClue,
                            fontFamily = NunitoFamily,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (checked) {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }

            // Kenmerkenbalk onderaan de Clue-kaart (zoals '♂ Man  👓 Bril  🎩 Hoed' in Cluedoku)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val genderColor = if (person.gender == PersonGender.MAN) CluedokuMaleBlue else CluedokuFemalePink
                val genderLabel = if (person.gender == PersonGender.MAN) "♂ Man" else "♀ Vrouw"
                Text(
                    text = genderLabel,
                    fontFamily = NunitoFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = genderColor
                )
                Text(
                    text = if (person.isVictim) "† Slachtoffer" else "• ${person.role}",
                    fontFamily = NunitoFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (person.isVictim) CluedokuCoral else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (traits.hasGlasses) {
                    Text(
                        text = "👓 Bril",
                        fontFamily = NunitoFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (traits.hasHat) {
                    Text(
                        text = "🎩 Hoed",
                        fontFamily = NunitoFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (traits.hasBeard) {
                    Text(
                        text = "🧔 Baard",
                        fontFamily = NunitoFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (traits.hasMustache) {
                    Text(
                        text = "👨 Snor",
                        fontFamily = NunitoFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun buildClueHighlightText(personName: String?, clueText: String): AnnotatedString {
    val keywords = listOf(
        "bovenste deel", "onderste deel", "buitenrand", "diagonaal",
        "horizontaal of verticaal direct naast", "direct naast",
        "niet in", "ofwel in", "precies", "boven", "onder", "links", "rechts"
    )
    return buildAnnotatedString {
        if (personName != null) {
            withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) {
                append("$personName: ")
            }
        }
        val cleanText = if (personName != null && clueText.startsWith("$personName ")) {
            clueText.removePrefix("$personName ").replaceFirstChar { it.uppercaseChar() }
        } else {
            clueText
        }

        // Accentueer rij/kolom/kamer-kernwoorden subtiel met bold
        var cursor = 0
        val regex = Regex(
            "(rij \\d+|kolom [A-H]|" + keywords.joinToString("|") { Regex.escape(it) } + ")",
            RegexOption.IGNORE_CASE
        )
        for (match in regex.findAll(cleanText)) {
            if (match.range.first > cursor) {
                append(cleanText.substring(cursor, match.range.first))
            }
            withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) {
                append(match.value)
            }
            cursor = match.range.last + 1
        }
        if (cursor < cleanText.length) {
            append(cleanText.substring(cursor))
        }
    }
}

@Composable
private fun CluedokuBottomActionBar(
    state: ActivePuzzleUiState,
    puzzle: PuzzleDefinition,
    progress: PuzzleProgress,
    allPlacedCorrectly: Boolean,
    autoCrossEnabled: Boolean,
    soundEffectsEnabled: Boolean,
    darkTheme: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onVerifyOrAccuse: () -> Unit,
    onOpenAccusation: () -> Unit,
    onShowIntro: () -> Unit,
    onToggleAutoCross: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onExportPdf: () -> Unit,
    onPrintDirect: () -> Unit,
    onRequestReset: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val isSolved = progress.isSolved

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconButton(
            onClick = onUndo,
            enabled = state.canUndo && !isSolved,
            modifier = Modifier
                .size(48.dp)
                .testTag("undo_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Undo,
                contentDescription = "Ongedaan maken",
                tint = if (state.canUndo && !isSolved) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
                },
                modifier = Modifier.size(26.dp)
            )
        }

        CluedokuComicSurface(
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .testTag("verify_button"),
            cornerRadius = 14.dp,
            borderWidth = 2.dp,
            shadowOffsetX = 2.dp,
            shadowOffsetY = 3.dp,
            backgroundColor = when {
                isSolved -> CluedokuSage
                else -> CluedokuCoral
            },
            borderColor = cluedokuBorderColor(darkTheme),
            shadowColor = cluedokuInkColor(darkTheme),
            enabled = !isSolved,
            onClick = onVerifyOrAccuse
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (allPlacedCorrectly && !isSolved) Icons.Rounded.Gavel else Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        isSolved -> "Opgelost (${progress.score} pt)"
                        allPlacedCorrectly -> "Ontmasker dader"
                        else -> "Controleer"
                    },
                    fontFamily = FredokaFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }

        Box {
            IconButton(
                onClick = { showMenu = true },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("puzzle_more_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "Meer opties",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(26.dp)
                )
            }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Opnieuw (Redo)") },
                    enabled = state.canRedo && !isSolved,
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = null) },
                    onClick = {
                        showMenu = false
                        onRedo()
                    },
                    modifier = Modifier.testTag("redo_button")
                )
                DropdownMenuItem(
                    text = { Text("Moordenaar aanwijzen") },
                    enabled = !isSolved,
                    leadingIcon = { Icon(Icons.Rounded.Gavel, contentDescription = null) },
                    onClick = {
                        showMenu = false
                        onOpenAccusation()
                    },
                    modifier = Modifier.testTag("open_accusation_menu_item")
                )
                DropdownMenuItem(
                    text = { Text(if (autoCrossEnabled) "Auto-× uitschakelen" else "Auto-× inschakelen") },
                    leadingIcon = { Icon(Icons.Rounded.AutoFixHigh, contentDescription = null) },
                    onClick = {
                        showMenu = false
                        onToggleAutoCross()
                    },
                    modifier = Modifier.testTag("auto_cross_switch")
                )
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text("Zaakbeschrijving tonen") },
                    leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                    onClick = {
                        showMenu = false
                        onShowIntro()
                    }
                )
                DropdownMenuItem(
                    text = { Text(if (progress.isBookmarked) "Bewaard verwijderen" else "Zaak bewaren") },
                    leadingIcon = {
                        Icon(
                            imageVector = if (progress.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = null
                        )
                    },
                    onClick = {
                        showMenu = false
                        onToggleBookmark()
                    },
                    modifier = Modifier.testTag("bookmark_puzzle_button")
                )
                DropdownMenuItem(
                    text = { Text(if (soundEffectsEnabled) "Geluid uitzetten" else "Geluid aanzetten") },
                    leadingIcon = {
                        Icon(
                            imageVector = if (soundEffectsEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = null
                        )
                    },
                    onClick = {
                        showMenu = false
                        onToggleSound()
                    },
                    modifier = Modifier.testTag("puzzle_sound_toggle")
                )
                DropdownMenuItem(
                    text = { Text(if (darkTheme) "Lichte modus" else "Donkere modus") },
                    leadingIcon = {
                        Icon(
                            imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = null
                        )
                    },
                    onClick = {
                        showMenu = false
                        onToggleDarkMode()
                    },
                    modifier = Modifier.testTag("puzzle_dark_mode_toggle")
                )
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text("Opslaan als PDF") },
                    leadingIcon = { Icon(Icons.Rounded.PictureAsPdf, contentDescription = null) },
                    onClick = {
                        showMenu = false
                        onExportPdf()
                    },
                    modifier = Modifier.testTag("export_pdf_button")
                )
                DropdownMenuItem(
                    text = { Text("Direct printen") },
                    leadingIcon = { Icon(Icons.Rounded.Print, contentDescription = null) },
                    onClick = {
                        showMenu = false
                        onPrintDirect()
                    },
                    modifier = Modifier.testTag("print_puzzle_button")
                )
                DropdownMenuItem(
                    text = { Text("Bord leegmaken") },
                    leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                    onClick = {
                        showMenu = false
                        onRequestReset()
                    },
                    modifier = Modifier.testTag("reset_board_button")
                )
            }
        }
    }
}

@Composable
private fun CluedokuCaseIntroOverlay(
    puzzle: PuzzleDefinition,
    shortLocation: String,
    darkTheme: Boolean,
    onStartInvestigation: () -> Unit
) {
    val victim = puzzle.persons[0]
    val quote = remember(puzzle.puzzleNumber, victim.name) {
        DutchMysteryContent.buildAtmosphericQuote(puzzle.puzzleNumber, victim.name)
    }
    val rankLabel = remember(puzzle.difficulty) {
        when (puzzle.difficulty) {
            com.example.model.Difficulty.BEGINNER -> "SPEURDER"
            com.example.model.Difficulty.GEVORDERD -> "RECHERCHEUR"
            com.example.model.Difficulty.UITDAGEND -> "INSPECTEUR"
            com.example.model.Difficulty.EXPERT -> "COMMISSARIS"
        }
    }
    val cardBg = if (darkTheme) Color(0xFF262036) else CluedokuCream
    val textInk = if (darkTheme) Color(0xFFF3EFFB) else CluedokuInk
    val subInk = if (darkTheme) Color(0xFFC0B8D4) else CluedokuInkMuted
    val suspectColors = if (darkTheme) SuspectBadgeColorsDark else SuspectBadgeColors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x6B2C243D))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("case_intro_overlay"),
        contentAlignment = Alignment.Center
    ) {
        CluedokuComicCard(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 390.dp)
                .fillMaxWidth(),
            fillWidth = true,
            cornerRadius = 24.dp,
            borderWidth = 2.5.dp,
            shadowOffsetX = 3.dp,
            shadowOffsetY = 5.dp,
            backgroundColor = cardBg,
            borderColor = cluedokuBorderColor(darkTheme),
            shadowColor = cluedokuInkColor(darkTheme)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Koraalrode bovenrand (zoals Cluedoku intro-modal!)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .background(CluedokuCoral)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Goudgele NIVEAU-pil
                    Surface(
                        color = CluedokuAmberBadge,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "NIVEAU ${puzzle.puzzleNumber} · $rankLabel",
                            fontFamily = FredokaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            letterSpacing = 0.6.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = puzzle.titleNl,
                        fontFamily = FredokaFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        lineHeight = 28.sp,
                        color = textInk
                    )

                    // Handgeschreven sfeercitaat tussen koraalrode aanhalingstekens
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = CluedokuCoral, fontWeight = FontWeight.Bold)) {
                                append("“ ")
                            }
                            append(quote)
                            withStyle(SpanStyle(color = CluedokuCoral, fontWeight = FontWeight.Bold)) {
                                append(" ”")
                            }
                        },
                        fontFamily = CaveatFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 22.sp,
                        lineHeight = 27.sp,
                        color = textInk
                    )

                    // Slachtoffer-rij met circulaire portret-token ('V') en samenvatting
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CluedokuSuspectToken(
                            name = victim.name,
                            avatarId = victim.avatarId,
                            gender = victim.gender,
                            ringColor = suspectColors[0],
                            badgeLetter = "V",
                            isVictim = true,
                            darkTheme = darkTheme,
                            avatarSize = 58.dp
                        )

                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = textInk)) {
                                    append(victim.name)
                                }
                                append(" is dood aangetroffen in $shortLocation. Er zijn ${puzzle.gridSize - 1} verdachten.")
                            },
                            fontFamily = NunitoFamily,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            color = subInk,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    CluedokuComicSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("start_investigation_button"),
                        cornerRadius = 14.dp,
                        borderWidth = 2.dp,
                        shadowOffsetX = 2.dp,
                        shadowOffsetY = 3.dp,
                        backgroundColor = CluedokuCoral,
                        borderColor = cluedokuBorderColor(darkTheme),
                        shadowColor = cluedokuInkColor(darkTheme),
                        onClick = onStartInvestigation
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Start het onderzoek",
                                fontFamily = FredokaFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CluedokuAccusationDialog(
    puzzle: PuzzleDefinition,
    progress: PuzzleProgress,
    darkTheme: Boolean,
    onSelectKiller: (Int) -> Unit,
    onSubmitSolution: () -> Unit,
    onDismiss: () -> Unit
) {
    val suspectColors = if (darkTheme) SuspectBadgeColorsDark else SuspectBadgeColors

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                color = CluedokuCoral,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Gavel,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        title = {
            Text(
                text = "Wie is de moordenaar?",
                fontFamily = FredokaFamily,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "De dader is de enige verdachte die diagonaal naast ${puzzle.persons[0].name} staat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    puzzle.persons.drop(1).forEach { suspect ->
                        val selected = progress.selectedKillerIndex == suspect.index
                        val ringColor = suspectColors[suspect.colorIndex % suspectColors.size]
                        val badgeLetter = ('A' + (suspect.index - 1).coerceAtLeast(0)).toString()
                        CluedokuSuspectToken(
                            name = suspect.name,
                            avatarId = suspect.avatarId,
                            gender = suspect.gender,
                            ringColor = ringColor,
                            badgeLetter = badgeLetter,
                            isVictim = false,
                            isSelected = selected,
                            darkTheme = darkTheme,
                            avatarSize = 48.dp,
                            onClick = { onSelectKiller(suspect.index) },
                            modifier = Modifier.testTag("accuse_suspect_${suspect.index}")
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = CluedokuCoral),
                enabled = progress.selectedKillerIndex != null && !progress.isSolved,
                onClick = onSubmitSolution,
                modifier = Modifier.testTag("solve_case_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Zaak oplossen", fontFamily = FredokaFamily)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Terug") }
        }
    )
}

@Composable
private fun ScoreBreakdownPanel(
    breakdown: ScoreBreakdown,
    difficultyLabel: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("score_breakdown_panel")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Behaalde score",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${breakdown.totalPoints} punten",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ScoreLineRow("Basis ($difficultyLabel)", "+${breakdown.basePoints}")
            ScoreLineRow(
                "Snelheidsbonus (${formatDuration(breakdown.elapsedSeconds)})",
                "+${breakdown.speedBonus}"
            )
            ScoreLineRow(
                "Pogingen (${breakdown.attempts}×)",
                formatSignedPoints(breakdown.attemptAdjustment)
            )
            ScoreLineRow(
                "Hints (${breakdown.hintsUsed}/${MurdokuScoring.MAX_HINTS_PER_PUZZLE})",
                formatSignedPoints(breakdown.hintAdjustment)
            )
        }
    }
}

@Composable
private fun ScoreLineRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun formatSignedPoints(points: Int): String = when {
    points > 0 -> "+$points"
    else -> "$points"
}
