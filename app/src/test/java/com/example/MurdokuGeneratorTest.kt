package com.example

import com.example.audio.MurdokuSoundManager
import com.example.data.AppPreferences
import com.example.engine.DailyPuzzleSelector
import com.example.engine.DutchMysteryContent
import com.example.engine.MurdokuGenerator
import com.example.engine.MurdokuScoring
import com.example.model.Difficulty
import com.example.ui.components.RoomFloorStyle
import com.example.ui.components.floorStyleForRoom
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs

class MurdokuGeneratorTest {

    @Test
    fun `generate all 2500 puzzles across beginner to expert with valid unique solutions`() {
        val startMs = System.currentTimeMillis()
        for (num in 1..2500) {
            val diff = DutchMysteryContent.difficultyForPuzzleNumber(num)
            val puzzle = MurdokuGenerator.generatePuzzle(num, diff)

            val n = diff.gridSize
            assertEquals(n, puzzle.gridSize)
            assertEquals(n, puzzle.persons.size)
            assertEquals(n, puzzle.rooms.size)
            assertEquals(n, puzzle.solutionByPerson.size)
            assertTrue("Puzzel #$num heeft te weinig aanwijzingen", puzzle.clues.isNotEmpty())
            assertTrue("Puzzel #$num mist meubels", puzzle.furniture.isNotEmpty())

            // Controleer 1 persoon per rij, kolom en kamer, en geen meubel-botsing
            val rows = puzzle.solutionByPerson.map { it.row }.toSet()
            val cols = puzzle.solutionByPerson.map { it.col }.toSet()
            val rooms = puzzle.solutionByPerson.map { puzzle.roomAt(it.row, it.col) }.toSet()
            assertEquals(n, rows.size)
            assertEquals(n, cols.size)
            assertEquals(n, rooms.size)
            puzzle.solutionByPerson.forEach { coord ->
                assertTrue(puzzle.furnitureAt(coord.row, coord.col) == null)
            }

            // Controleer dat precies 1 verdachte diagonaal naast het slachtoffer staat
            val victim = puzzle.solutionByPerson[0]
            val diagNeighbors = (1 until n).filter { pIdx ->
                val p = puzzle.solutionByPerson[pIdx]
                abs(p.row - victim.row) == 1 && abs(p.col - victim.col) == 1
            }
            assertEquals(listOf(puzzle.killerPersonIndex), diagNeighbors)

            // Controleer dat alle aanwijzingen waar zijn voor de oplossing en bij minstens 1 personage horen
            assertTrue("Oplossing schendt aanwijzing bij #$num", MurdokuGenerator.evaluatePuzzleSolution(puzzle))
            puzzle.clues.forEach { clue ->
                val assignedToSomeone = (0 until n).any { pIdx -> clue.involvesPerson(pIdx) }
                assertTrue("Aanwijzing zonder gekoppeld personage in #$num: ${clue.textNl}", assignedToSomeone)
            }
        }
        val elapsedMs = System.currentTimeMillis() - startMs
        println("2500 Murdoku-puzzels gegenereerd en geverifieerd in ${elapsedMs}ms")
    }

    @Test
    fun `all four difficulty levels have 625 puzzles each across 2500 levels`() {
        assertEquals(Difficulty.BEGINNER, DutchMysteryContent.difficultyForPuzzleNumber(1))
        assertEquals(Difficulty.BEGINNER, DutchMysteryContent.difficultyForPuzzleNumber(625))
        assertEquals(Difficulty.GEVORDERD, DutchMysteryContent.difficultyForPuzzleNumber(626))
        assertEquals(Difficulty.GEVORDERD, DutchMysteryContent.difficultyForPuzzleNumber(1250))
        assertEquals(Difficulty.UITDAGEND, DutchMysteryContent.difficultyForPuzzleNumber(1251))
        assertEquals(Difficulty.UITDAGEND, DutchMysteryContent.difficultyForPuzzleNumber(1875))
        assertEquals(Difficulty.EXPERT, DutchMysteryContent.difficultyForPuzzleNumber(1876))
        assertEquals(Difficulty.EXPERT, DutchMysteryContent.difficultyForPuzzleNumber(2500))
    }

    @Test
    fun `daily puzzle selector maps 2500 consecutive days to all 2500 unique puzzles deterministically`() {
        val baseCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, Calendar.JANUARY, 1, 12, 0, 0)
        }
        val firstInfo = DailyPuzzleSelector.getTodayInfo(baseCal)
        val seen = HashSet<Int>()
        for (offset in 0L until 2500L) {
            val num = DailyPuzzleSelector.puzzleNumberForDay(firstInfo.epochDay + offset)
            assertTrue("Ongeldig puzzelnummer $num", num in 1..2500)
            seen.add(num)
        }
        assertEquals(2500, seen.size)
        // Determinisme voor dezelfde datum
        assertEquals(firstInfo.puzzleNumber, DailyPuzzleSelector.getTodayInfo(baseCal).puzzleNumber)
    }

    @Test
    fun `scoring rewards speed, fewer attempts, and fewer hints with max 3 hints`() {
        assertEquals(3, MurdokuScoring.MAX_HINTS_PER_PUZZLE)

        val fastClean = MurdokuScoring.calculateScore(
            difficulty = Difficulty.EXPERT,
            elapsedSeconds = 120,
            attempts = 1,
            hintsUsed = 0
        )
        val slowWithHintsAndRetries = MurdokuScoring.calculateScore(
            difficulty = Difficulty.EXPERT,
            elapsedSeconds = 900,
            attempts = 4,
            hintsUsed = 3
        )
        assertTrue(fastClean.totalPoints > slowWithHintsAndRetries.totalPoints)
        assertEquals(1400 + 1000 + 300 + 250, fastClean.totalPoints)
        assertTrue(slowWithHintsAndRetries.totalPoints >= 100)
    }

    @Test
    fun `sound manager handles playback and release safely in headless jvm`() {
        val manager = MurdokuSoundManager()
        manager.playPlace()
        manager.playSoftTick()
        manager.playHint()
        manager.playPuzzleSolved()
        manager.playError()
        manager.release()
    }

    @Test
    fun `github repository slug normalization accepts valid repos and rejects unsafe urls`() {
        assertEquals("jonah/murdoku-nl", AppPreferences.normalizeGithubRepoSlug("jonah/murdoku-nl"))
        assertEquals("jonah/murdoku-nl", AppPreferences.normalizeGithubRepoSlug("https://github.com/jonah/murdoku-nl.git"))
        assertEquals("jonah/murdoku-nl", AppPreferences.normalizeGithubRepoSlug("github.com/jonah/murdoku-nl/"))
        assertEquals("", AppPreferences.normalizeGithubRepoSlug("javascript:alert(1)"))
        assertEquals("", AppPreferences.normalizeGithubRepoSlug("https://evil.example.com/a/b"))
        assertEquals("", AppPreferences.normalizeGithubRepoSlug("only-owner"))
    }

    @Test
    fun `dutch rooms receive distinct thematic floor styles`() {
        assertEquals(RoomFloorStyle.PARQUET_WOOD, floorStyleForRoom("Bibliotheek", 0))
        assertEquals(RoomFloorStyle.MARBLE_CHECKER, floorStyleForRoom("Hal", 1))
        assertEquals(RoomFloorStyle.STONE_TILE, floorStyleForRoom("Keuken", 2))
        assertEquals(RoomFloorStyle.CONSERVATORY_MOSAIC, floorStyleForRoom("Serre", 3))
        assertEquals(RoomFloorStyle.PLUSH_CARPET, floorStyleForRoom("Biljartkamer", 4))

        val usedStyles = DutchMysteryContent.roomNames.mapIndexed { idx, name ->
            floorStyleForRoom(name, idx)
        }.toSet()
        assertEquals(RoomFloorStyle.entries.size, usedStyles.size)
    }
}
