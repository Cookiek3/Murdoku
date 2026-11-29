package com.example.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MurdokuSoundManager
import com.example.data.AppPreferences
import com.example.data.MurdokuDatabase
import com.example.data.MurdokuJsonCodec
import com.example.data.MurdokuRepository
import com.example.data.OfflineVaultStatus
import com.example.data.UserSettings
import com.example.engine.DailyPuzzleInfo
import com.example.engine.DailyPuzzleSelector
import com.example.engine.DetectiveRank
import com.example.engine.MurdokuScoring
import com.example.engine.ScoreBreakdown
import com.example.model.CellCoord
import com.example.model.CellMark
import com.example.model.Difficulty
import com.example.model.PuzzleDefinition
import com.example.model.PuzzleProgress
import com.example.model.PuzzleSummary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SolveToolMode(val labelNl: String) {
    PLACE("Plaatsen"),
    CROSS("Kruisje (×)"),
    NOTES("Notities"),
    ERASE("Wissen")
}

enum class StatusFilter(val labelNl: String) {
    ALLE("Alle"),
    ONOPGELOST("Onopgelost"),
    BEZIG("Bezig"),
    OPGELOST("Opgelost"),
    FAVORIET("Bewaard")
}

data class LibraryUiState(
    val summaries: List<PuzzleSummary> = emptyList(),
    val selectedDifficulty: Difficulty? = null,
    val selectedStatus: StatusFilter = StatusFilter.ALLE,
    val searchQuery: String = "",
    val totalSolved: Int = 0,
    val totalCount: Int = 0
)

data class ActivePuzzleUiState(
    val puzzle: PuzzleDefinition? = null,
    val progress: PuzzleProgress? = null,
    val toolMode: SolveToolMode = SolveToolMode.PLACE,
    val selectedPersonIndex: Int = 1,
    val inspectedPersonIndex: Int? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val conflictCells: Set<CellCoord> = emptySet(),
    val feedbackMessage: String? = null,
    val feedbackIsError: Boolean = false,
    val showSolvedDialog: Boolean = false,
    val lastScoreBreakdown: ScoreBreakdown? = null
)

data class DifficultyStat(
    val difficulty: Difficulty,
    val totalCount: Int,
    val playedCount: Int,
    val solvedCount: Int,
    val completionOfAllPercent: Float,
    val completionOfPlayedPercent: Float,
    val averageSolveSeconds: Int?,
    val fastestSolveSeconds: Int?
)

data class StatsUiState(
    val totalAvailable: Int = 0,
    val totalPlayed: Int = 0,
    val totalSolved: Int = 0,
    val inProgressCount: Int = 0,
    val bookmarkedCount: Int = 0,
    val overallCompletionPercent: Float = 0f,
    val solvedOfPlayedPercent: Float = 0f,
    val averageSolveSeconds: Int? = null,
    val fastestSolveSeconds: Int? = null,
    val totalTimePlayedSeconds: Int = 0,
    val totalScore: Int = 0,
    val averageScore: Int? = null,
    val bestScore: Int? = null,
    val currentRank: DetectiveRank = MurdokuScoring.ranks.first(),
    val nextRank: DetectiveRank? = MurdokuScoring.ranks.getOrNull(1),
    val leaderboardEntries: List<PuzzleSummary> = emptyList(),
    val difficultyStats: List<DifficultyStat> = emptyList()
)

data class DailyPuzzleUiState(
    val info: DailyPuzzleInfo = DailyPuzzleSelector.getTodayInfo(),
    val summary: PuzzleSummary? = null,
    val isSolvedToday: Boolean = false,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0
)

class MurdokuViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MurdokuDatabase.getInstance(application)
    private val repository = MurdokuRepository(database.murdokuDao())
    private val preferences = AppPreferences(application)
    private val soundManager = MurdokuSoundManager()

    val vaultStatus: StateFlow<OfflineVaultStatus> = repository.vaultStatus

    val settings: StateFlow<UserSettings> = preferences.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSettings()
    )

    private val _isDeviceOnline = MutableStateFlow(checkCurrentOnline(application))
    val isDeviceOnline: StateFlow<Boolean> = _isDeviceOnline.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow<Difficulty?>(null)
    private val _selectedStatus = MutableStateFlow(StatusFilter.ALLE)
    private val _searchQuery = MutableStateFlow("")
    private val _todayInfo = MutableStateFlow(DailyPuzzleSelector.getTodayInfo())

    val dailyPuzzleState: StateFlow<DailyPuzzleUiState> = combine(
        _todayInfo,
        repository.puzzleSummaries,
        settings
    ) { info, all, userSettings ->
        val summary = all.firstOrNull { it.puzzleNumber == info.puzzleNumber }
        val solvedToday = userSettings.lastDailySolvedDay == info.epochDay || summary?.isSolved == true
        val activeStreak = when {
            userSettings.lastDailySolvedDay == info.epochDay ||
                userSettings.lastDailySolvedDay == info.epochDay - 1L -> userSettings.dailyStreakCount
            else -> 0
        }
        DailyPuzzleUiState(
            info = info,
            summary = summary,
            isSolvedToday = solvedToday,
            currentStreak = activeStreak,
            bestStreak = userSettings.bestDailyStreak
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DailyPuzzleUiState()
    )

    val libraryState: StateFlow<LibraryUiState> = combine(
        repository.puzzleSummaries,
        _selectedDifficulty,
        _selectedStatus,
        _searchQuery
    ) { all, diff, status, query ->
        val trimmed = query.trim().lowercase()
        val filtered = all.filter { item ->
            val matchDiff = diff == null || item.difficulty == diff
            val matchStatus = when (status) {
                StatusFilter.ALLE -> true
                StatusFilter.ONOPGELOST -> !item.isSolved && !item.hasProgress
                StatusFilter.BEZIG -> !item.isSolved && item.hasProgress
                StatusFilter.OPGELOST -> item.isSolved
                StatusFilter.FAVORIET -> item.isBookmarked
            }
            val matchQuery = trimmed.isEmpty() ||
                item.titleNl.lowercase().contains(trimmed) ||
                "#${item.puzzleNumber}".contains(trimmed) ||
                item.puzzleNumber.toString() == trimmed
            matchDiff && matchStatus && matchQuery
        }
        LibraryUiState(
            summaries = filtered,
            selectedDifficulty = diff,
            selectedStatus = status,
            searchQuery = query,
            totalSolved = all.count { it.isSolved },
            totalCount = all.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LibraryUiState()
    )

    val statsState: StateFlow<StatsUiState> = repository.puzzleSummaries.map { all ->
        val totalAvailable = all.size
        val played = all.filter { it.isSolved || it.hasProgress }
        val solved = all.filter { it.isSolved }
        val inProgress = all.count { !it.isSolved && it.hasProgress }
        val bookmarked = all.count { it.isBookmarked }

        val avgSolve = if (solved.isNotEmpty()) {
            (solved.sumOf { it.elapsedSeconds.toLong() } / solved.size).toInt()
        } else null
        val fastestSolve = solved.minOfOrNull { it.elapsedSeconds }
        val totalTime = played.sumOf { it.elapsedSeconds }

        val diffStats = Difficulty.entries.map { diff ->
            val group = all.filter { it.difficulty == diff }
            val groupPlayed = group.count { it.isSolved || it.hasProgress }
            val groupSolved = group.filter { it.isSolved }
            val groupAvg = if (groupSolved.isNotEmpty()) {
                (groupSolved.sumOf { it.elapsedSeconds.toLong() } / groupSolved.size).toInt()
            } else null
            val groupFastest = groupSolved.minOfOrNull { it.elapsedSeconds }

            DifficultyStat(
                difficulty = diff,
                totalCount = group.size,
                playedCount = groupPlayed,
                solvedCount = groupSolved.size,
                completionOfAllPercent = if (group.isNotEmpty()) (groupSolved.size * 100f / group.size) else 0f,
                completionOfPlayedPercent = if (groupPlayed > 0) (groupSolved.size * 100f / groupPlayed) else 0f,
                averageSolveSeconds = groupAvg,
                fastestSolveSeconds = groupFastest
            )
        }

        val solvedWithScore = solved.map { s ->
            if (s.score > 0) s else s.copy(
                score = MurdokuScoring.calculateScore(
                    difficulty = s.difficulty,
                    elapsedSeconds = s.elapsedSeconds,
                    attempts = maxOf(1, s.attempts),
                    hintsUsed = s.hintsUsed
                ).totalPoints
            )
        }
        val totalScore = solvedWithScore.sumOf { it.score }
        val avgScore = if (solvedWithScore.isNotEmpty()) totalScore / solvedWithScore.size else null
        val bestScore = solvedWithScore.maxOfOrNull { it.score }
        val leaderboard = solvedWithScore.sortedWith(
            compareByDescending<PuzzleSummary> { it.score }
                .thenBy { it.elapsedSeconds }
                .thenBy { it.puzzleNumber }
        )

        StatsUiState(
            totalAvailable = totalAvailable,
            totalPlayed = played.size,
            totalSolved = solved.size,
            inProgressCount = inProgress,
            bookmarkedCount = bookmarked,
            overallCompletionPercent = if (totalAvailable > 0) (solved.size * 100f / totalAvailable) else 0f,
            solvedOfPlayedPercent = if (played.isNotEmpty()) (solved.size * 100f / played.size) else 0f,
            averageSolveSeconds = avgSolve,
            fastestSolveSeconds = fastestSolve,
            totalTimePlayedSeconds = totalTime,
            totalScore = totalScore,
            averageScore = avgScore,
            bestScore = bestScore,
            currentRank = MurdokuScoring.rankForTotalScore(totalScore),
            nextRank = MurdokuScoring.nextRankAfter(totalScore),
            leaderboardEntries = leaderboard,
            difficultyStats = diffStats
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatsUiState()
    )

    private val _activeState = MutableStateFlow(ActivePuzzleUiState())
    val activeState: StateFlow<ActivePuzzleUiState> = _activeState.asStateFlow()

    private var activeObserverJob: Job? = null
    private var timerJob: Job? = null
    private val undoStack = ArrayDeque<List<List<CellMark>>>()
    private val redoStack = ArrayDeque<List<List<CellMark>>>()

    init {
        viewModelScope.launch {
            repository.ensureOfflineVaultPopulated()
        }
        registerNetworkCallback(application)
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }

    private fun checkCurrentOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun registerNetworkCallback(context: Context) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        runCatching {
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    _isDeviceOnline.value = true
                }

                override fun onLost(network: Network) {
                    _isDeviceOnline.value = checkCurrentOnline(context)
                }
            })
        }
    }

    fun setDifficultyFilter(difficulty: Difficulty?) {
        _selectedDifficulty.value = difficulty
    }

    fun setStatusFilter(status: StatusFilter) {
        _selectedStatus.value = status
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun refreshDailyPuzzleDate() {
        val fresh = DailyPuzzleSelector.getTodayInfo()
        if (fresh != _todayInfo.value) {
            _todayInfo.value = fresh
            viewModelScope.launch {
                repository.ensurePuzzleExists(fresh.puzzleNumber)
            }
        }
    }

    fun openPuzzle(puzzleNumber: Int) {
        activeObserverJob?.cancel()
        undoStack.clear()
        redoStack.clear()
        _activeState.value = ActivePuzzleUiState()

        activeObserverJob = viewModelScope.launch {
            repository.ensurePuzzleExists(puzzleNumber)
            repository.observePuzzleWithProgress(puzzleNumber).collect { pair ->
                if (pair != null) {
                    val (def, prog) = pair
                    val current = _activeState.value
                    val isSamePuzzle = current.puzzle?.puzzleNumber == def.puzzleNumber
                    val chosenPerson = if (isSamePuzzle) {
                        current.selectedPersonIndex.coerceIn(0, def.gridSize - 1)
                    } else {
                        1
                    }
                    _activeState.update {
                        it.copy(
                            puzzle = def,
                            progress = prog,
                            selectedPersonIndex = chosenPerson,
                            canUndo = undoStack.isNotEmpty(),
                            canRedo = redoStack.isNotEmpty(),
                            conflictCells = computeConflicts(def, prog.gridMarks)
                        )
                    }
                    if (!prog.isSolved) {
                        ensureTimerRunning(def.puzzleNumber)
                    } else {
                        timerJob?.cancel()
                    }
                }
            }
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
    }

    fun resumeTimerIfActive() {
        val state = _activeState.value
        val puzzle = state.puzzle ?: return
        val progress = state.progress ?: return
        if (!progress.isSolved) {
            ensureTimerRunning(puzzle.puzzleNumber)
        }
    }

    private fun ensureTimerRunning(puzzleNumber: Int) {
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _activeState.value
                val puzzle = state.puzzle ?: break
                val prog = state.progress ?: break
                if (puzzle.puzzleNumber != puzzleNumber || prog.isSolved) break
                val updated = prog.copy(elapsedSeconds = prog.elapsedSeconds + 1)
                _activeState.update { it.copy(progress = updated) }
                if (updated.elapsedSeconds % 5 == 0) {
                    repository.saveProgress(puzzleNumber, updated)
                }
            }
        }
    }

    fun setToolMode(mode: SolveToolMode) {
        _activeState.update { it.copy(toolMode = mode, feedbackMessage = null) }
    }

    fun selectPerson(personIndex: Int) {
        _activeState.update { state ->
            val wasPlaceOrNotes = state.toolMode == SolveToolMode.PLACE || state.toolMode == SolveToolMode.NOTES
            val newMode = if (state.toolMode == SolveToolMode.CROSS || state.toolMode == SolveToolMode.ERASE) {
                SolveToolMode.PLACE
            } else {
                state.toolMode
            }
            val nextInspected = if (state.inspectedPersonIndex == personIndex && wasPlaceOrNotes) {
                null
            } else {
                personIndex
            }
            state.copy(
                selectedPersonIndex = personIndex,
                inspectedPersonIndex = nextInspected,
                toolMode = newMode,
                feedbackMessage = null
            )
        }
    }

    fun dismissPersonClues() {
        _activeState.update { it.copy(inspectedPersonIndex = null) }
    }

    fun onCellTap(row: Int, col: Int) {
        val state = _activeState.value
        val puzzle = state.puzzle ?: return
        val progress = state.progress ?: return
        if (progress.isSolved) return
        val furnHere = puzzle.furnitureAt(row, col)
        if (furnHere != null) {
            if (settings.value.soundEffectsEnabled) soundManager.playSoftTick()
            val linkedClues = puzzle.clues.filter { it.involvesFurniture(furnHere.id) }
            val coordLabel = CellCoord(row, col).toCoordLabel()
            val detail = if (linkedClues.isNotEmpty()) {
                "Onderzocht: ${furnHere.type.articleAndNameNl} ($coordLabel)\n" +
                    linkedClues.joinToString("\n") { "• ${it.textNl}" }
            } else {
                "Onderzocht: ${furnHere.type.articleAndNameNl} ($coordLabel) — bezet vakje (hier kan niemand staan)."
            }
            _activeState.update {
                it.copy(
                    feedbackMessage = detail,
                    feedbackIsError = false
                )
            }
            return
        }

        val currentGrid = progress.gridMarks
        val currentCell = currentGrid[row][col]
        val newGrid = currentGrid.map { it.toMutableList() }

        when (state.toolMode) {
            SolveToolMode.PLACE -> {
                val targetPerson = state.selectedPersonIndex
                if (currentCell is CellMark.PlacedPerson && currentCell.personIndex == targetPerson) {
                    newGrid[row][col] = CellMark.Empty
                } else {
                    // Verwijder eventuele eerdere plaatsing van dezelfde persoon elders op het bord
                    for (r in 0 until puzzle.gridSize) {
                        for (c in 0 until puzzle.gridSize) {
                            val m = newGrid[r][c]
                            if (m is CellMark.PlacedPerson && m.personIndex == targetPerson) {
                                newGrid[r][c] = CellMark.Empty
                            } else if (m is CellMark.PencilNotes && targetPerson in m.candidateIndices) {
                                if (r == row || c == col || puzzle.roomAt(r, c) == puzzle.roomAt(row, col)) {
                                    val updatedNotes = m.candidateIndices - targetPerson
                                    newGrid[r][c] = if (updatedNotes.isEmpty()) CellMark.Empty else CellMark.PencilNotes(updatedNotes)
                                }
                            }
                        }
                    }
                    newGrid[row][col] = CellMark.PlacedPerson(targetPerson)

                    // Optioneel: zet automatisch kruisjes op lege cellen in dezelfde rij, kolom en kamer
                    if (settings.value.autoCrossOnPlace) {
                        val placedRoom = puzzle.roomAt(row, col)
                        for (r in 0 until puzzle.gridSize) {
                            for (c in 0 until puzzle.gridSize) {
                                if (r == row && c == col) continue
                                if (puzzle.furnitureAt(r, c) != null) continue
                                if (r == row || c == col || puzzle.roomAt(r, c) == placedRoom) {
                                    if (newGrid[r][c] is CellMark.Empty) {
                                        newGrid[r][c] = CellMark.CrossedOut
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SolveToolMode.CROSS -> {
                newGrid[row][col] = when (currentCell) {
                    CellMark.CrossedOut -> CellMark.Empty
                    else -> CellMark.CrossedOut
                }
            }

            SolveToolMode.NOTES -> {
                val p = state.selectedPersonIndex
                newGrid[row][col] = when (currentCell) {
                    is CellMark.PencilNotes -> {
                        val next = if (p in currentCell.candidateIndices) {
                            currentCell.candidateIndices - p
                        } else {
                            currentCell.candidateIndices + p
                        }
                        if (next.isEmpty()) CellMark.Empty else CellMark.PencilNotes(next)
                    }
                    else -> CellMark.PencilNotes(setOf(p))
                }
            }

            SolveToolMode.ERASE -> {
                newGrid[row][col] = CellMark.Empty
            }
        }

        commitGridChange(puzzle, progress, newGrid)
        if (settings.value.soundEffectsEnabled) {
            when (newGrid[row][col]) {
                is CellMark.PlacedPerson, is CellMark.PencilNotes -> soundManager.playPlace()
                else -> soundManager.playSoftTick()
            }
        }
    }

    fun onCellLongPress(row: Int, col: Int) {
        val state = _activeState.value
        val puzzle = state.puzzle ?: return
        val progress = state.progress ?: return
        if (progress.isSolved || puzzle.furnitureAt(row, col) != null) return

        val currentGrid = progress.gridMarks
        val newGrid = currentGrid.map { it.toMutableList() }
        newGrid[row][col] = if (currentGrid[row][col] == CellMark.CrossedOut) {
            CellMark.Empty
        } else {
            CellMark.CrossedOut
        }
        commitGridChange(puzzle, progress, newGrid)
        if (settings.value.soundEffectsEnabled) {
            soundManager.playSoftTick()
        }
    }

    private fun commitGridChange(
        puzzle: PuzzleDefinition,
        oldProgress: PuzzleProgress,
        newGrid: List<List<CellMark>>,
        extraHints: Int = 0,
        feedback: String? = null,
        feedbackError: Boolean = false
    ) {
        undoStack.addLast(oldProgress.gridMarks)
        if (undoStack.size > 40) undoStack.removeFirst()
        redoStack.clear()

        val updated = oldProgress.copy(
            gridMarks = newGrid,
            hintsUsed = oldProgress.hintsUsed + extraHints
        )
        _activeState.update {
            it.copy(
                progress = updated,
                canUndo = undoStack.isNotEmpty(),
                canRedo = false,
                conflictCells = computeConflicts(puzzle, newGrid),
                feedbackMessage = feedback,
                feedbackIsError = feedbackError
            )
        }
        viewModelScope.launch {
            repository.saveProgress(puzzle.puzzleNumber, updated)
        }
    }

    fun undo() {
        val state = _activeState.value
        val puzzle = state.puzzle ?: return
        val progress = state.progress ?: return
        if (undoStack.isEmpty() || progress.isSolved) return

        val previous = undoStack.removeLast()
        redoStack.addLast(progress.gridMarks)
        val updated = progress.copy(gridMarks = previous)
        _activeState.update {
            it.copy(
                progress = updated,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                conflictCells = computeConflicts(puzzle, previous),
                feedbackMessage = null
            )
        }
        viewModelScope.launch {
            repository.saveProgress(puzzle.puzzleNumber, updated)
        }
    }

    fun redo() {
        val state = _activeState.value
        val puzzle = state.puzzle ?: return
        val progress = state.progress ?: return
        if (redoStack.isEmpty() || progress.isSolved) return

        val next = redoStack.removeLast()
        undoStack.addLast(progress.gridMarks)
        val updated = progress.copy(gridMarks = next)
        _activeState.update {
            it.copy(
                progress = updated,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                conflictCells = computeConflicts(puzzle, next),
                feedbackMessage = null
            )
        }
        viewModelScope.launch {
            repository.saveProgress(puzzle.puzzleNumber, updated)
        }
    }

    fun toggleClueChecked(clueId: Int) {
        val state = _activeState.value
        val puzzle = state.puzzle ?: return
        val progress = state.progress ?: return
        val nextSet = if (clueId in progress.checkedClueIds) {
            progress.checkedClueIds - clueId
        } else {
            progress.checkedClueIds + clueId
        }
        val updated = progress.copy(checkedClueIds = nextSet)
        _activeState.update { it.copy(progress = updated) }
        viewModelScope.launch {
            repository.saveProgress(puzzle.puzzleNumber, updated)
        }
    }

    fun selectKillerCandidate(personIndex: Int) {
        val state = _activeState.value
        val puzzle = state.puzzle ?: return
        val progress = state.progress ?: return
        if (progress.isSolved) return
        val updated = progress.copy(selectedKillerIndex = personIndex)
        _activeState.update { it.copy(progress = updated, feedbackMessage = null) }
        viewModelScope.launch {
            repository.saveProgress(puzzle.puzzleNumber, updated)
        }
    }

    fun requestHint() {
        val state = _activeState.value
        val puzzle = state.puzzle ?: return
        val progress = state.progress ?: return
        if (progress.isSolved) return
        if (progress.hintsUsed >= MurdokuScoring.MAX_HINTS_PER_PUZZLE) {
            _activeState.update {
                it.copy(
                    feedbackMessage = "Maximum van ${MurdokuScoring.MAX_HINTS_PER_PUZZLE} hints bereikt voor deze puzzel.",
                    feedbackIsError = true
                )
            }
            return
        }

        val n = puzzle.gridSize
        val newGrid = progress.gridMarks.map { it.toMutableList() }

        // 1. Controleer eerst of er een foutieve plaatsing op het bord staat
        for (r in 0 until n) {
            for (c in 0 until n) {
                val mark = newGrid[r][c]
                if (mark is CellMark.PlacedPerson) {
                    val expected = puzzle.solutionByPerson[mark.personIndex]
                    if (expected.row != r || expected.col != c) {
                        val personName = puzzle.persons[mark.personIndex].name
                        newGrid[r][c] = CellMark.Empty
                        commitGridChange(
                            puzzle = puzzle,
                            oldProgress = progress,
                            newGrid = newGrid,
                            extraHints = 1,
                            feedback = "Hint: $personName stond niet goed op ${CellCoord(r, c).toCoordLabel()} en is verwijderd.",
                            feedbackError = false
                        )
                        if (settings.value.soundEffectsEnabled) soundManager.playHint()
                        return
                    }
                }
            }
        }

        // 2. Zoek een persoon die nog niet is geplaatst en plaats die direct op de juiste plek
        val placedPersons = mutableSetOf<Int>()
        for (r in 0 until n) {
            for (c in 0 until n) {
                val mark = newGrid[r][c]
                if (mark is CellMark.PlacedPerson) placedPersons.add(mark.personIndex)
            }
        }

        val nextPersonIdx = (0 until n).firstOrNull { it !in placedPersons }
        if (nextPersonIdx != null) {
            val sol = puzzle.solutionByPerson[nextPersonIdx]
            val person = puzzle.persons[nextPersonIdx]
            val roomName = puzzle.rooms[puzzle.roomAt(sol.row, sol.col)].name
            newGrid[sol.row][sol.col] = CellMark.PlacedPerson(nextPersonIdx)

            if (settings.value.autoCrossOnPlace) {
                val placedRoom = puzzle.roomAt(sol.row, sol.col)
                for (r in 0 until n) {
                    for (c in 0 until n) {
                        if (r == sol.row && c == sol.col) continue
                        if (puzzle.furnitureAt(r, c) != null) continue
                        if (r == sol.row || c == sol.col || puzzle.roomAt(r, c) == placedRoom) {
                            if (newGrid[r][c] is CellMark.Empty) {
                                newGrid[r][c] = CellMark.CrossedOut
                            }
                        }
                    }
                }
            }

            commitGridChange(
                puzzle = puzzle,
                oldProgress = progress,
                newGrid = newGrid,
                extraHints = 1,
                feedback = "Hint: ${person.name} staat in de $roomName (${sol.toCoordLabel()}).",
                feedbackError = false
            )
            if (settings.value.soundEffectsEnabled) soundManager.playHint()
            return
        }

        // 3. Alle personen staan goed -> wijs de dader aan
        val killer = puzzle.persons[puzzle.killerPersonIndex]
        val updated = progress.copy(
            selectedKillerIndex = puzzle.killerPersonIndex,
            hintsUsed = progress.hintsUsed + 1
        )
        _activeState.update {
            it.copy(
                progress = updated,
                feedbackMessage = "Hint: ${killer.name} staat diagonaal naast ${puzzle.persons[0].name} en is de dader!",
                feedbackIsError = false
            )
        }
        if (settings.value.soundEffectsEnabled) soundManager.playHint()
        viewModelScope.launch {
            repository.saveProgress(puzzle.puzzleNumber, updated)
        }
    }

    fun verifyCurrentProgress() {
        val state = _activeState.value
        val puzzle = state.puzzle ?: return
        val progress = state.progress ?: return

        var placedCount = 0
        var errorCount = 0
        for (r in 0 until puzzle.gridSize) {
            for (c in 0 until puzzle.gridSize) {
                val mark = progress.gridMarks[r][c]
                if (mark is CellMark.PlacedPerson) {
                    placedCount++
                    val expected = puzzle.solutionByPerson[mark.personIndex]
                    if (expected.row != r || expected.col != c) {
                        errorCount++
                    }
                }
            }
        }

        val msg = when {
            placedCount == 0 -> "Plaats eerst één of meer personen op het raster om te controleren."
            errorCount > 0 -> "Let op: $errorCount plaatsing(en) kloppen nog niet met de aanwijzingen."
            placedCount < puzzle.gridSize -> "Tot nu toe klopt alles! ($placedCount van ${puzzle.gridSize} personen juist geplaatst)"
            else -> "Alle ${puzzle.gridSize} personen staan op de juiste plek! Kies nu de moordenaar."
        }
        _activeState.update {
            it.copy(feedbackMessage = msg, feedbackIsError = errorCount > 0)
        }
    }

    fun submitSolution() {
        val state = _activeState.value
        val puzzle = state.puzzle ?: return
        val progress = state.progress ?: return

        val placedMap = mutableMapOf<Int, CellCoord>()
        for (r in 0 until puzzle.gridSize) {
            for (c in 0 until puzzle.gridSize) {
                val mark = progress.gridMarks[r][c]
                if (mark is CellMark.PlacedPerson) {
                    placedMap[mark.personIndex] = CellCoord(r, c)
                }
            }
        }

        if (placedMap.size < puzzle.gridSize) {
            val missing = puzzle.gridSize - placedMap.size
            _activeState.update {
                it.copy(
                    feedbackMessage = "Plaats nog $missing persoon/personen op de plattegrond voordat je de zaak oplost.",
                    feedbackIsError = true
                )
            }
            return
        }

        if (progress.selectedKillerIndex == null) {
            _activeState.update {
                it.copy(
                    feedbackMessage = "Selecteer onderaan eerst wie volgens jou de moordenaar is.",
                    feedbackIsError = true
                )
            }
            return
        }

        val allPositionsCorrect = (0 until puzzle.gridSize).all { p ->
            placedMap[p] == puzzle.solutionByPerson[p]
        }
        val newAttempts = progress.attempts + 1

        if (!allPositionsCorrect) {
            val updated = progress.copy(attempts = newAttempts)
            _activeState.update {
                it.copy(
                    progress = updated,
                    feedbackMessage = "Poging #$newAttempts: niet alle posities op het raster kloppen. Gebruik 'Controleer' of een hint.",
                    feedbackIsError = true
                )
            }
            if (settings.value.soundEffectsEnabled) soundManager.playError()
            viewModelScope.launch { repository.saveProgress(puzzle.puzzleNumber, updated) }
            return
        }

        if (progress.selectedKillerIndex != puzzle.killerPersonIndex) {
            val updated = progress.copy(attempts = newAttempts)
            _activeState.update {
                it.copy(
                    progress = updated,
                    feedbackMessage = "Poging #$newAttempts: verkeerde verdachte gekozen. Kijk welke verdachte als enige diagonaal naast ${puzzle.persons[0].name} staat.",
                    feedbackIsError = true
                )
            }
            if (settings.value.soundEffectsEnabled) soundManager.playError()
            viewModelScope.launch { repository.saveProgress(puzzle.puzzleNumber, updated) }
            return
        }

        // Opgelost! Bereken score op basis van tijd, pogingen en gebruikte hints
        timerJob?.cancel()
        val breakdown = MurdokuScoring.calculateScore(
            difficulty = puzzle.difficulty,
            elapsedSeconds = progress.elapsedSeconds,
            attempts = newAttempts,
            hintsUsed = progress.hintsUsed
        )
        val solvedProgress = progress.copy(
            isSolved = true,
            attempts = newAttempts,
            score = breakdown.totalPoints,
            solvedAtEpochMs = System.currentTimeMillis()
        )
        _activeState.update {
            it.copy(
                progress = solvedProgress,
                showSolvedDialog = true,
                lastScoreBreakdown = breakdown,
                feedbackMessage = null,
                feedbackIsError = false
            )
        }
        if (settings.value.soundEffectsEnabled) soundManager.playPuzzleSolved()
        viewModelScope.launch {
            repository.saveProgress(puzzle.puzzleNumber, solvedProgress)
            val today = _todayInfo.value
            if (puzzle.puzzleNumber == today.puzzleNumber) {
                preferences.recordDailyPuzzleSolved(today.epochDay)
            }
        }
    }

    fun dismissSolvedDialog() {
        _activeState.update { it.copy(showSolvedDialog = false) }
    }

    fun resetCurrentPuzzle() {
        val state = _activeState.value
        val puzzle = state.puzzle ?: return
        val progress = state.progress ?: return
        undoStack.clear()
        redoStack.clear()
        val reset = MurdokuJsonCodec.emptyProgress(puzzle.gridSize).copy(
            isBookmarked = progress.isBookmarked,
            hintsUsed = if (progress.isSolved) 0 else progress.hintsUsed,
            attempts = if (progress.isSolved) 0 else progress.attempts
        )
        _activeState.update {
            it.copy(
                progress = reset,
                canUndo = false,
                canRedo = false,
                conflictCells = emptySet(),
                lastScoreBreakdown = null,
                feedbackMessage = "Het bord is opnieuw leeggemaakt.",
                feedbackIsError = false,
                showSolvedDialog = false
            )
        }
        viewModelScope.launch {
            repository.saveProgress(puzzle.puzzleNumber, reset)
            ensureTimerRunning(puzzle.puzzleNumber)
        }
    }

    fun toggleBookmark() {
        val state = _activeState.value
        val puzzle = state.puzzle ?: return
        val progress = state.progress ?: return
        val updated = progress.copy(isBookmarked = !progress.isBookmarked)
        _activeState.update { it.copy(progress = updated) }
        viewModelScope.launch {
            repository.saveProgress(puzzle.puzzleNumber, updated)
        }
    }

    fun clearFeedback() {
        _activeState.update { it.copy(feedbackMessage = null) }
    }

    fun generateAndOpenExtraPuzzle(difficulty: Difficulty, onGenerated: (Int) -> Unit) {
        viewModelScope.launch {
            val newNumber = repository.generateNewCustomPuzzle(difficulty)
            onGenerated(newNumber)
        }
    }

    suspend fun getPuzzleForExport(puzzleNumber: Int): PuzzleDefinition? {
        return repository.getPuzzleDefinition(puzzleNumber)
    }

    suspend fun getBundlePuzzles(puzzleNumbers: List<Int>): List<PuzzleDefinition> {
        return repository.getPuzzlesForBundle(puzzleNumbers)
    }

    fun setThemeMode(followSystem: Boolean, darkTheme: Boolean) {
        viewModelScope.launch { preferences.setThemeMode(followSystem, darkTheme) }
    }

    fun setOfflineTravelMode(enabled: Boolean) {
        viewModelScope.launch { preferences.setOfflineTravelMode(enabled) }
    }

    fun setAutoCrossOnPlace(enabled: Boolean) {
        viewModelScope.launch { preferences.setAutoCrossOnPlace(enabled) }
    }

    fun setIncludeSolutionInPdf(enabled: Boolean) {
        viewModelScope.launch { preferences.setIncludeSolutionInPdf(enabled) }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setSoundEffectsEnabled(enabled) }
    }

    fun setGithubRepository(repoSlug: String) {
        viewModelScope.launch { preferences.setGithubRepository(repoSlug) }
    }

    fun setDetectiveProfile(name: String, avatarId: Int) {
        viewModelScope.launch { preferences.setDetectiveProfile(name, avatarId) }
    }

    fun playUiTick() {
        if (settings.value.soundEffectsEnabled) soundManager.playSoftTick()
    }

    fun completeIntro(name: String, avatarId: Int) {
        if (settings.value.soundEffectsEnabled) soundManager.playPuzzleSolved()
        viewModelScope.launch { preferences.completeIntro(name, avatarId) }
    }

    fun replayIntro() {
        viewModelScope.launch { preferences.resetIntro() }
    }

    fun completeTutorial() {
        if (settings.value.soundEffectsEnabled) soundManager.playPuzzleSolved()
        viewModelScope.launch { preferences.completeTutorial() }
    }

    fun replayTutorial() {
        viewModelScope.launch { preferences.resetTutorial() }
    }

    private fun computeConflicts(puzzle: PuzzleDefinition, marks: List<List<CellMark>>): Set<CellCoord> {
        val n = puzzle.gridSize
        val placed = mutableListOf<CellCoord>()
        for (r in 0 until n) {
            for (c in 0 until n) {
                if (marks[r][c] is CellMark.PlacedPerson) {
                    placed.add(CellCoord(r, c))
                }
            }
        }
        val conflicts = mutableSetOf<CellCoord>()
        for (i in placed.indices) {
            for (j in i + 1 until placed.size) {
                val a = placed[i]
                val b = placed[j]
                if (a.row == b.row || a.col == b.col || puzzle.roomAt(a.row, a.col) == puzzle.roomAt(b.row, b.col)) {
                    conflicts.add(a)
                    conflicts.add(b)
                }
            }
        }
        return conflicts
    }
}
