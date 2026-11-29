package com.example

import com.example.audio.MurdokuSoundManager
import com.example.data.AppPreferences
import com.example.engine.DailyPuzzleSelector
import com.example.engine.DutchMysteryContent
import com.example.engine.MurdokuAutoCross
import com.example.engine.MurdokuGenerator
import com.example.engine.MurdokuScoring
import com.example.model.CellMark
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
    fun `generate all 10000 puzzles across beginner to expert with valid unique solutions`() {
        val startMs = System.currentTimeMillis()
        for (num in 1..10000) {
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

            // Bewijs onafhankelijk dat er EXACT 1 unieke geldige oplossing bestaat
            val solCount = MurdokuGenerator.countValidSolutions(puzzle, limit = 2)
            assertEquals("Puzzel #$num heeft $solCount oplossingen i.p.v. 1 unieke oplossing", 1, solCount)
        }
        val elapsedMs = System.currentTimeMillis() - startMs
        println("10000 Murdoku-puzzels gegenereerd en onafhankelijk 100% uniek oplosbaar geverifieerd in ${elapsedMs}ms")
    }

    @Test
    fun `all four difficulty levels have 2500 puzzles each across 10000 levels`() {
        assertEquals(Difficulty.BEGINNER, DutchMysteryContent.difficultyForPuzzleNumber(1))
        assertEquals(Difficulty.BEGINNER, DutchMysteryContent.difficultyForPuzzleNumber(2500))
        assertEquals(Difficulty.GEVORDERD, DutchMysteryContent.difficultyForPuzzleNumber(2501))
        assertEquals(Difficulty.GEVORDERD, DutchMysteryContent.difficultyForPuzzleNumber(5000))
        assertEquals(Difficulty.UITDAGEND, DutchMysteryContent.difficultyForPuzzleNumber(5001))
        assertEquals(Difficulty.UITDAGEND, DutchMysteryContent.difficultyForPuzzleNumber(7500))
        assertEquals(Difficulty.EXPERT, DutchMysteryContent.difficultyForPuzzleNumber(7501))
        assertEquals(Difficulty.EXPERT, DutchMysteryContent.difficultyForPuzzleNumber(10000))
    }

    @Test
    fun `daily puzzle selector maps 10000 consecutive days to all 10000 unique puzzles deterministically`() {
        val baseCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, Calendar.JANUARY, 1, 12, 0, 0)
        }
        val firstInfo = DailyPuzzleSelector.getTodayInfo(baseCal)
        val seen = HashSet<Int>()
        for (offset in 0L until 10000L) {
            val num = DailyPuzzleSelector.puzzleNumberForDay(firstInfo.epochDay + offset)
            assertTrue("Ongeldig puzzelnummer $num", num in 1..10000)
            seen.add(num)
        }
        assertEquals(10000, seen.size)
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

    @Test
    fun `removing placed suspect clears uncovered auto-crosses while keeping shared crosses`() {
        val puzzle = MurdokuGenerator.generatePuzzle(1, Difficulty.BEGINNER)
        val n = puzzle.gridSize
        val p0 = puzzle.solutionByPerson[0]
        val p1 = puzzle.solutionByPerson[1]

        val grid = List(n) { MutableList<CellMark>(n) { CellMark.Empty } }
        grid[p0.row][p0.col] = CellMark.PlacedPerson(0)
        MurdokuAutoCross.applyAutoCrosses(puzzle, grid, p0.row, p0.col)

        grid[p1.row][p1.col] = CellMark.PlacedPerson(1)
        MurdokuAutoCross.applyAutoCrosses(puzzle, grid, p1.row, p1.col)

        // Haal persoon 1 weer weg
        grid[p1.row][p1.col] = CellMark.Empty
        MurdokuAutoCross.clearUncoveredAutoCrosses(puzzle, grid, p1.row, p1.col)

        // Alleen vakjes die nog steeds door p0 worden uitgesloten mogen CrossedOut blijven
        val room0 = puzzle.roomAt(p0.row, p0.col)
        for (r in 0 until n) {
            for (c in 0 until n) {
                if (r == p0.row && c == p0.col) {
                    assertEquals(CellMark.PlacedPerson(0), grid[r][c])
                    continue
                }
                if (puzzle.furnitureAt(r, c) != null) {
                    assertEquals(CellMark.Empty, grid[r][c])
                    continue
                }
                val stillCoveredByP0 = r == p0.row || c == p0.col || puzzle.roomAt(r, c) == room0
                val expected = if (stillCoveredByP0) CellMark.CrossedOut else CellMark.Empty
                assertEquals("Cel ($r,$c) na verwijderen van verdachte", expected, grid[r][c])
            }
        }
    }
}
