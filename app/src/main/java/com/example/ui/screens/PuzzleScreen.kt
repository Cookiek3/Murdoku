package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.MurdokuScoring
import com.example.engine.ScoreBreakdown
import com.example.model.CellMark
import com.example.model.Clue
import com.example.model.Person
import com.example.model.PuzzleDefinition
import com.example.model.PuzzleProgress
import com.example.ui.ActivePuzzleUiState
import com.example.ui.SolveToolMode
import com.example.ui.components.MurdokuBoard
import com.example.ui.components.PersonPortraitAvatar
import com.example.ui.components.PolaroidPortraitToken
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SuspectBadgeColors
import com.example.ui.theme.SuspectBadgeColorsDark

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
    modifier: Modifier = Modifier
) {
    val puzzle = state.puzzle
    val progress = state.progress
    var showResetConfirm by remember { mutableStateOf(false) }
    var showScenarioDialog by remember { mutableStateOf(false) }

    if (puzzle == null || progress == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator()
                Text("Zaak wordt geladen...", style = MaterialTheme.typography.bodyMedium)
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

    val cluesByPerson = remember(puzzle.puzzleNumber, puzzle.clues, puzzle.persons) {
        puzzle.persons.associate { person ->
            person.index to puzzle.clues.filter { it.involvesPerson(person.index) }
        }
    }

    val inspectedPerson = state.inspectedPersonIndex?.let { idx ->
        puzzle.persons.getOrNull(idx)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Compacte moderne Murdoku-bovenbalk
        PuzzleHeaderBar(
            puzzle = puzzle,
            progress = progress,
            isDailyPuzzle = isDailyPuzzle,
            darkTheme = darkTheme,
            soundEffectsEnabled = soundEffectsEnabled,
            onBack = onBack,
            onToggleSound = { onToggleSoundEffects(!soundEffectsEnabled) },
            onToggleDarkMode = { onToggleDarkMode(!darkTheme) },
            onToggleBookmark = onToggleBookmark,
            onShowScenario = { showScenarioDialog = true },
            onExportPdf = { onExportPdf(puzzle) },
            onPrintDirect = { onPrintDirect(puzzle) },
            onRequestReset = { showResetConfirm = true }
        )

        // Feedback / Hint melding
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
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = msg,
                        color = fg,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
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
                val tabletBoardCap = (maxHeight - 165.dp).coerceIn(300.dp, 540.dp)
                Row(
                    modifier = Modifier
                        .widthIn(max = 1140.dp)
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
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
                        CompactSolverDock(
                            state = state,
                            autoCrossEnabled = autoCrossEnabled,
                            onSelectToolMode = onSelectToolMode,
                            onUndo = onUndo,
                            onRedo = onRedo,
                            onRequestHint = onRequestHint,
                            onVerify = onVerify,
                            onToggleAutoCross = onToggleAutoCross
                        )
                        Spacer(Modifier.height(10.dp))
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PersonSelectorStrip(
                            persons = puzzle.persons,
                            selectedPersonIndex = state.selectedPersonIndex,
                            inspectedPersonIndex = state.inspectedPersonIndex,
                            toolMode = state.toolMode,
                            placedPersons = placedPersonSet,
                            cluesByPerson = cluesByPerson,
                            checkedClueIds = progress.checkedClueIds,
                            darkTheme = darkTheme,
                            isSolved = progress.isSolved,
                            isTabletGrid = true,
                            onSelectPerson = onSelectPerson
                        )

                        PersonClueInspectorSlot(
                            inspectedPerson = inspectedPerson,
                            clues = inspectedPerson?.let { cluesByPerson[it.index].orEmpty() }.orEmpty(),
                            checkedClueIds = progress.checkedClueIds,
                            darkTheme = darkTheme,
                            onToggleClue = onToggleClue,
                            onDismiss = onDismissPersonClues
                        )

                        AccusationCard(
                            puzzle = puzzle,
                            progress = progress,
                            darkTheme = darkTheme,
                            onSelectKiller = onSelectKiller,
                            onSubmitSolution = onSubmitSolution
                        )
                        Spacer(Modifier.height(14.dp))
                    }
                }
            } else {
                // Gestroomlijnde verticale Murdoku-indeling voor smartphone & compacte schermen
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

                    PersonSelectorStrip(
                        persons = puzzle.persons,
                        selectedPersonIndex = state.selectedPersonIndex,
                        inspectedPersonIndex = state.inspectedPersonIndex,
                        toolMode = state.toolMode,
                        placedPersons = placedPersonSet,
                        cluesByPerson = cluesByPerson,
                        checkedClueIds = progress.checkedClueIds,
                        darkTheme = darkTheme,
                        isSolved = progress.isSolved,
                        isTabletGrid = false,
                        onSelectPerson = onSelectPerson
                    )

                    PersonClueInspectorSlot(
                        inspectedPerson = inspectedPerson,
                        clues = inspectedPerson?.let { cluesByPerson[it.index].orEmpty() }.orEmpty(),
                        checkedClueIds = progress.checkedClueIds,
                        darkTheme = darkTheme,
                        onToggleClue = onToggleClue,
                        onDismiss = onDismissPersonClues
                    )

                    CompactSolverDock(
                        state = state,
                        autoCrossEnabled = autoCrossEnabled,
                        onSelectToolMode = onSelectToolMode,
                        onUndo = onUndo,
                        onRedo = onRedo,
                        onRequestHint = onRequestHint,
                        onVerify = onVerify,
                        onToggleAutoCross = onToggleAutoCross
                    )

                    AccusationCard(
                        puzzle = puzzle,
                        progress = progress,
                        darkTheme = darkTheme,
                        onSelectKiller = onSelectKiller,
                        onSubmitSolution = onSubmitSolution
                    )

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    if (showScenarioDialog) {
        AlertDialog(
            onDismissRequest = { showScenarioDialog = false },
            title = { Text("Zaak #${puzzle.puzzleNumber}: ${puzzle.titleNl}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = puzzle.scenarioNl,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Tik op een personage onder de plattegrond om diens persoonlijke aanwijzingen te openen en af te vinken.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showScenarioDialog = false }) { Text("Begrepen") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Bord leegmaken?") },
            text = { Text("Alle geplaatste personen, kruisjes en notities in deze puzzel worden gewist.") },
            confirmButton = {
                Button(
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
                PersonPortraitAvatar(
                    avatarId = killer.avatarId,
                    gender = killer.gender,
                    ringColor = MaterialTheme.colorScheme.tertiary,
                    darkTheme = darkTheme,
                    size = 56.dp
                )
            },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (isDailyPuzzle) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "Dagelijkse Puzzel Voltooid",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                    Text(
                        text = "Zaak #${puzzle.puzzleNumber} Opgelost!",
                        style = MaterialTheme.typography.headlineSmall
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
                    onClick = {
                        onDismissSolvedDialog()
                        onNextPuzzle(puzzle.puzzleNumber + 1)
                    },
                    modifier = Modifier.testTag("next_puzzle_button")
                ) {
                    Text("Volgende zaak")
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
private fun PuzzleHeaderBar(
    puzzle: PuzzleDefinition,
    progress: PuzzleProgress,
    isDailyPuzzle: Boolean,
    darkTheme: Boolean,
    soundEffectsEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleBookmark: () -> Unit,
    onShowScenario: () -> Unit,
    onExportPdf: () -> Unit,
    onPrintDirect: () -> Unit,
    onRequestReset: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_to_library_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Terug naar overzicht"
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "#${puzzle.puzzleNumber} • ${puzzle.difficulty.labelNl}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isDailyPuzzle) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Today,
                                    contentDescription = "Dagelijkse Puzzel",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "Dag",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Timer",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = formatDuration(progress.elapsedSeconds),
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            softWrap = false,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = puzzle.titleNl,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onToggleDarkMode,
                modifier = Modifier.testTag("puzzle_dark_mode_toggle")
            ) {
                Icon(
                    imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = if (darkTheme) "Lichte modus" else "Donkere modus",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }

            Box {
                IconButton(
                    onClick = { showMenu = true },
                    modifier = Modifier.testTag("puzzle_more_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Meer opties"
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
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
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Zaakbeschrijving") },
                        leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onShowScenario()
                        }
                    )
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonSelectorStrip(
    persons: List<Person>,
    selectedPersonIndex: Int,
    inspectedPersonIndex: Int?,
    toolMode: SolveToolMode,
    placedPersons: Set<Int>,
    cluesByPerson: Map<Int, List<Clue>>,
    checkedClueIds: Set<Int>,
    darkTheme: Boolean,
    isSolved: Boolean,
    isTabletGrid: Boolean = false,
    onSelectPerson: (Int) -> Unit
) {
    val suspectColors = if (darkTheme) SuspectBadgeColorsDark else SuspectBadgeColors

    // Zet personen met aanwijzingen altijd eerst; personen zonder aanwijzingen laatst
    val sortedPersons = remember(persons, cluesByPerson) {
        persons.sortedWith(
            compareByDescending<Person> { cluesByPerson[it.index].orEmpty().isNotEmpty() }
                .thenBy { it.index }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Personages • Tik voor aanwijzingen & plaatsing",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${placedPersons.size}/${persons.size}",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        val cardContent: @Composable (Person, Modifier) -> Unit = { person, itemMod ->
            val isSelectedForBoard = selectedPersonIndex == person.index &&
                (toolMode == SolveToolMode.PLACE || toolMode == SolveToolMode.NOTES)
            val isInspecting = inspectedPersonIndex == person.index
            val isPlaced = person.index in placedPersons
            val personClues = cluesByPerson[person.index].orEmpty()
            val remainingClues = personClues.count { it.id !in checkedClueIds }
            val badgeColor = suspectColors[person.colorIndex % suspectColors.size]
            val tiltAngle = if (person.index % 2 == 0) -2.4f else 2.4f

            Surface(
                color = when {
                    isInspecting -> MaterialTheme.colorScheme.primaryContainer
                    isSelectedForBoard -> MaterialTheme.colorScheme.secondaryContainer
                    personClues.isEmpty() -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    else -> MaterialTheme.colorScheme.surface
                },
                shape = RoundedCornerShape(12.dp),
                modifier = itemMod
                    .border(
                        width = if (isInspecting || isSelectedForBoard) 2.dp else 1.dp,
                        color = when {
                            isInspecting -> MaterialTheme.colorScheme.primary
                            isSelectedForBoard -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectPerson(person.index) }
                    .testTag("select_person_${person.index}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PolaroidPortraitToken(
                        name = if (person.name.length <= 10) person.name else person.name.substringBefore(" "),
                        avatarId = person.avatarId,
                        gender = person.gender,
                        accentColor = badgeColor,
                        isVictim = person.isVictim,
                        darkTheme = darkTheme,
                        tiltDegrees = tiltAngle,
                        avatarSize = 29.dp,
                        modifier = Modifier.width(48.dp)
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (person.isVictim) "Slachtoffer" else person.role,
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isPlaced) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Geplaatst",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Text(
                            text = when {
                                personClues.isEmpty() -> if (isPlaced) "Geplaatst ✓" else "Geen aanwijzing"
                                remainingClues == 0 -> "Aanwijzingen ✓"
                                personClues.size == 1 -> "1 aanwijzing"
                                else -> "${personClues.size} aanwijzingen"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (isTabletGrid) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 2
            ) {
                sortedPersons.forEach { person ->
                    cardContent(person, Modifier.weight(1f))
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sortedPersons.forEach { person ->
                    cardContent(person, Modifier)
                }
            }
        }
    }
}

@Composable
private fun PersonClueInspectorSlot(
    inspectedPerson: Person?,
    clues: List<Clue>,
    checkedClueIds: Set<Int>,
    darkTheme: Boolean,
    onToggleClue: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val suspectColors = if (darkTheme) SuspectBadgeColorsDark else SuspectBadgeColors

    if (inspectedPerson == null) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("person_clues_prompt")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.TouchApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Druk op een personage hierboven om alleen diens aanwijzingen te bekijken.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    AnimatedVisibility(
        visible = inspectedPerson != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        val person = inspectedPerson ?: return@AnimatedVisibility
        val badgeColor = suspectColors[person.colorIndex % suspectColors.size]

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .testTag("person_clues_card_${person.index}")
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        PersonPortraitAvatar(
                            avatarId = person.avatarId,
                            gender = person.gender,
                            ringColor = badgeColor,
                            isVictim = person.isVictim,
                            darkTheme = darkTheme,
                            size = 28.dp
                        )
                        Column {
                            Text(
                                text = "Aanwijzingen • ${person.name}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${if (person.isVictim) "Slachtoffer" else person.role} • Tik op een regel om af te vinken",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("close_person_clues_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Aanwijzingen verbergen",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                if (clues.isEmpty()) {
                    Text(
                        text = "Geen directe aanwijzing voor ${person.name}. Bepaal deze positie door de overige kamers, rijen en kolommen uit te sluiten.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    clues.forEach { clue ->
                        val checked = clue.id in checkedClueIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onToggleClue(clue.id) }
                                .padding(vertical = 5.dp, horizontal = 4.dp)
                                .testTag("clue_item_${clue.id}"),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        if (checked) MaterialTheme.colorScheme.tertiary else Color.Transparent
                                    )
                                    .border(
                                        width = 1.5.dp,
                                        color = if (checked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(5.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (checked) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Afgevinkt",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            Text(
                                text = clue.textNl,
                                style = MaterialTheme.typography.bodyMedium,
                                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (checked) {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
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
private fun CompactSolverDock(
    state: ActivePuzzleUiState,
    autoCrossEnabled: Boolean,
    onSelectToolMode: (SolveToolMode) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onRequestHint: () -> Unit,
    onVerify: () -> Unit,
    onToggleAutoCross: (Boolean) -> Unit
) {
    val isSolved = state.progress?.isSolved == true
    val hintsUsed = state.progress?.hintsUsed ?: 0
    val hintsRemaining = (MurdokuScoring.MAX_HINTS_PER_PUZZLE - hintsUsed).coerceAtLeast(0)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Rij 1: 4 evenwichtige gereedschapsknoppen zonder afkappen op smalle schermen
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ToolChip(
                    selected = state.toolMode == SolveToolMode.PLACE,
                    label = "Plaatsen",
                    icon = Icons.Rounded.Create,
                    tag = "tool_place",
                    onClick = { onSelectToolMode(SolveToolMode.PLACE) },
                    modifier = Modifier.weight(1f)
                )
                ToolChip(
                    selected = state.toolMode == SolveToolMode.CROSS,
                    label = "Kruisje",
                    icon = Icons.Rounded.Close,
                    tag = "tool_cross",
                    onClick = { onSelectToolMode(SolveToolMode.CROSS) },
                    modifier = Modifier.weight(1f)
                )
                ToolChip(
                    selected = state.toolMode == SolveToolMode.NOTES,
                    label = "Notitie",
                    icon = Icons.Rounded.EditNote,
                    tag = "tool_notes",
                    onClick = { onSelectToolMode(SolveToolMode.NOTES) },
                    modifier = Modifier.weight(1f)
                )
                ToolChip(
                    selected = state.toolMode == SolveToolMode.ERASE,
                    label = "Wissen",
                    icon = Icons.Rounded.Backspace,
                    tag = "tool_erase",
                    onClick = { onSelectToolMode(SolveToolMode.ERASE) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Rij 2: Acties & Hulpmiddelen (meeschalend op telefoon & tablet)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onUndo,
                    enabled = state.canUndo && !isSolved,
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Ongedaan maken", modifier = Modifier.size(17.dp))
                }
                OutlinedButton(
                    onClick = onRedo,
                    enabled = state.canRedo && !isSolved,
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("redo_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "Opnieuw", modifier = Modifier.size(17.dp))
                }
                OutlinedButton(
                    onClick = onRequestHint,
                    enabled = !isSolved && hintsRemaining > 0,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("hint_button")
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Hint ($hintsRemaining/${MurdokuScoring.MAX_HINTS_PER_PUZZLE})", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onVerify,
                    enabled = !isSolved,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("verify_button")
                ) {
                    Icon(Icons.Rounded.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Controleer", maxLines = 1)
                }
                FilterChip(
                    selected = autoCrossEnabled,
                    onClick = { onToggleAutoCross(!autoCrossEnabled) },
                    leadingIcon = {
                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(15.dp))
                    },
                    label = { Text("Auto-×", maxLines = 1) },
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("auto_cross_switch")
                )
            }
        }
    }
}

@Composable
private fun ToolChip(
    selected: Boolean,
    label: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val fgColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .height(42.dp)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fgColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                color = fgColor,
                style = MaterialTheme.typography.labelMedium,
                fontSize = 11.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccusationCard(
    puzzle: PuzzleDefinition,
    progress: PuzzleProgress,
    darkTheme: Boolean,
    onSelectKiller: (Int) -> Unit,
    onSubmitSolution: () -> Unit
) {
    val suspectColors = if (darkTheme) SuspectBadgeColorsDark else SuspectBadgeColors

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Gavel,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Wie is de moordenaar?",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (progress.attempts > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "Pogingen: ${progress.attempts}",
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Text(
                text = "De dader is de enige verdachte die diagonaal naast ${puzzle.persons[0].name} staat.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                puzzle.persons.drop(1).forEach { suspect ->
                    val selected = progress.selectedKillerIndex == suspect.index
                    val badgeColor = suspectColors[suspect.colorIndex % suspectColors.size]
                    FilterChip(
                        selected = selected,
                        enabled = !progress.isSolved,
                        onClick = { onSelectKiller(suspect.index) },
                        leadingIcon = {
                            PersonPortraitAvatar(
                                avatarId = suspect.avatarId,
                                gender = suspect.gender,
                                ringColor = badgeColor,
                                darkTheme = darkTheme,
                                size = 22.dp
                            )
                        },
                        label = { Text(suspect.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("accuse_suspect_${suspect.index}")
                    )
                }
            }

            Button(
                onClick = onSubmitSolution,
                enabled = !progress.isSolved,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("solve_case_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (progress.isSolved) "Zaak reeds opgelost (${progress.score} pt)" else "Zaak oplossen")
            }
        }
    }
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
