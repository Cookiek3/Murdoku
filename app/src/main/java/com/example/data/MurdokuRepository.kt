package com.example.data

import com.example.engine.DutchMysteryContent
import com.example.engine.MurdokuGenerator
import com.example.model.CellMark
import com.example.model.Difficulty
import com.example.model.PuzzleDefinition
import com.example.model.PuzzleProgress
import com.example.model.PuzzleSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class OfflineVaultStatus(
    val cachedCount: Int = 0,
    val targetCount: Int = MurdokuRepository.BASE_PUZZLE_COUNT,
    val isGenerating: Boolean = false
) {
    val isReady: Boolean get() = cachedCount >= targetCount
}

class MurdokuRepository(private val dao: MurdokuDao) {

    companion object {
        const val BASE_PUZZLE_COUNT = 2500
    }

    private val generationMutex = Mutex()
    private val _vaultStatus = MutableStateFlow(OfflineVaultStatus())
    val vaultStatus: StateFlow<OfflineVaultStatus> = _vaultStatus.asStateFlow()

    val puzzleSummaries: Flow<List<PuzzleSummary>> = dao.observeAllPuzzles().map { list ->
        list.map { entity ->
            PuzzleSummary(
                puzzleNumber = entity.puzzleNumber,
                titleNl = entity.titleNl,
                difficulty = Difficulty.valueOf(entity.difficultyName),
                isSolved = entity.isSolved,
                hasProgress = entity.hasProgress,
                isBookmarked = entity.isBookmarked,
                elapsedSeconds = entity.elapsedSeconds,
                killerName = entity.killerName,
                hintsUsed = entity.hintsUsed,
                attempts = entity.attempts,
                score = entity.score,
                solvedAtEpochMs = entity.solvedAtEpochMs
            )
        }
    }

    fun observePuzzleWithProgress(puzzleNumber: Int): Flow<Pair<PuzzleDefinition, PuzzleProgress>?> {
        return dao.observePuzzle(puzzleNumber).map { entity ->
            entity?.let {
                val def = MurdokuJsonCodec.decodeDefinition(it.definitionJson)
                val prog = MurdokuJsonCodec.decodeProgress(it.progressJson, def.gridSize)
                def to prog
            }
        }
    }

    suspend fun ensurePuzzleExists(puzzleNumber: Int) = withContext(Dispatchers.Default) {
        if (dao.getPuzzle(puzzleNumber) == null) {
            val entity = buildEntity(puzzleNumber)
            dao.insertAllIgnore(listOf(entity))
        }
    }

    suspend fun getPuzzleDefinition(puzzleNumber: Int): PuzzleDefinition? = withContext(Dispatchers.IO) {
        dao.getPuzzle(puzzleNumber)?.let { MurdokuJsonCodec.decodeDefinition(it.definitionJson) }
    }

    suspend fun getPuzzlesForBundle(puzzleNumbers: List<Int>): List<PuzzleDefinition> = withContext(Dispatchers.IO) {
        puzzleNumbers.mapNotNull { num ->
            val existing = dao.getPuzzle(num) ?: buildEntity(num).also { dao.insertAllIgnore(listOf(it)) }
            MurdokuJsonCodec.decodeDefinition(existing.definitionJson)
        }
    }

    suspend fun ensureOfflineVaultPopulated() = withContext(Dispatchers.Default) {
        generationMutex.withLock {
            val existingSet = dao.getExistingPuzzleNumbers().toHashSet()
            val initialCount = existingSet.size
            _vaultStatus.value = OfflineVaultStatus(
                cachedCount = initialCount,
                targetCount = BASE_PUZZLE_COUNT,
                isGenerating = initialCount < BASE_PUZZLE_COUNT
            )
            if (initialCount >= BASE_PUZZLE_COUNT) return@withLock

            // Maak eerst een snelle starter-selectie over alle 4 moeilijkheidsgraden (inclusief de Dagelijkse Puzzel)
            val todayNum = com.example.engine.DailyPuzzleSelector.getTodayInfo().puzzleNumber
            val starterNumbers = ((1..10) + (626..635) + (1251..1260) + (1876..1885) + todayNum).distinct()
            val missingStarters = starterNumbers.filter { it !in existingSet }
            if (missingStarters.isNotEmpty()) {
                val batch = coroutineScope {
                    missingStarters.map { num -> async(Dispatchers.Default) { buildEntity(num) } }.awaitAll()
                }
                dao.insertAllIgnore(batch)
                existingSet.addAll(missingStarters)
                _vaultStatus.value = OfflineVaultStatus(existingSet.size, BASE_PUZZLE_COUNT, true)
            }

            // Genereer alle resterende zaken t/m #2500 parallel per batch voor directe offline opslag
            val remaining = (1..BASE_PUZZLE_COUNT).filter { it !in existingSet }
            val chunkSize = 40
            for (chunk in remaining.chunked(chunkSize)) {
                val entities = coroutineScope {
                    chunk.map { num -> async(Dispatchers.Default) { buildEntity(num) } }.awaitAll()
                }
                dao.insertAllIgnore(entities)
                existingSet.addAll(chunk)
                _vaultStatus.value = OfflineVaultStatus(
                    cachedCount = existingSet.size,
                    targetCount = BASE_PUZZLE_COUNT,
                    isGenerating = existingSet.size < BASE_PUZZLE_COUNT
                )
            }
            _vaultStatus.value = OfflineVaultStatus(
                cachedCount = dao.getPuzzleCount(),
                targetCount = BASE_PUZZLE_COUNT,
                isGenerating = false
            )
        }
    }

    suspend fun generateNewCustomPuzzle(difficulty: Difficulty): Int = withContext(Dispatchers.Default) {
        generationMutex.withLock {
            val maxNum = maxOf(BASE_PUZZLE_COUNT, dao.getMaxPuzzleNumber() ?: BASE_PUZZLE_COUNT)
            val nextNum = maxNum + 1
            val def = MurdokuGenerator.generatePuzzle(
                puzzleNumber = nextNum,
                difficulty = difficulty,
                customSeed = System.currentTimeMillis() xor (nextNum.toLong() * 48271L)
            )
            val entity = toEntity(def)
            dao.upsert(entity)
            _vaultStatus.value = _vaultStatus.value.copy(
                cachedCount = dao.getPuzzleCount(),
                isGenerating = false
            )
            nextNum
        }
    }

    suspend fun saveProgress(puzzleNumber: Int, progress: PuzzleProgress) = withContext(Dispatchers.IO) {
        val hasProgress = progress.isSolved ||
            progress.attempts > 0 ||
            progress.hintsUsed > 0 ||
            progress.checkedClueIds.isNotEmpty() ||
            progress.selectedKillerIndex != null ||
            progress.gridMarks.any { row -> row.any { it !is CellMark.Empty } }
        dao.updateProgress(
            puzzleNumber = puzzleNumber,
            progressJson = MurdokuJsonCodec.encodeProgress(progress),
            isSolved = progress.isSolved,
            hasProgress = hasProgress,
            isBookmarked = progress.isBookmarked,
            elapsedSeconds = progress.elapsedSeconds,
            hintsUsed = progress.hintsUsed,
            attempts = progress.attempts,
            score = progress.score,
            solvedAtEpochMs = progress.solvedAtEpochMs
        )
    }

    private fun buildEntity(puzzleNumber: Int): MurdokuEntity {
        val difficulty = DutchMysteryContent.difficultyForPuzzleNumber(puzzleNumber)
        val def = MurdokuGenerator.generatePuzzle(puzzleNumber, difficulty)
        return toEntity(def)
    }

    private fun toEntity(def: PuzzleDefinition): MurdokuEntity {
        val emptyProg = MurdokuJsonCodec.emptyProgress(def.gridSize)
        return MurdokuEntity(
            puzzleNumber = def.puzzleNumber,
            titleNl = def.titleNl,
            difficultyName = def.difficulty.name,
            gridSize = def.gridSize,
            killerName = def.persons[def.killerPersonIndex].name,
            definitionJson = MurdokuJsonCodec.encodeDefinition(def),
            progressJson = MurdokuJsonCodec.encodeProgress(emptyProg),
            isSolved = false,
            hasProgress = false,
            isBookmarked = false,
            elapsedSeconds = 0
        )
    }
}
