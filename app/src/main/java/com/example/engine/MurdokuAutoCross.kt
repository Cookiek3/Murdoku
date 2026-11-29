package com.example.engine

import com.example.model.CellCoord
import com.example.model.CellMark
import com.example.model.PuzzleDefinition

object MurdokuAutoCross {

    /**
     * Zet automatisch kruisjes (×) op lege vakjes in dezelfde rij, kolom en kamer als de geplaatste persoon.
     */
    fun applyAutoCrosses(
        puzzle: PuzzleDefinition,
        grid: List<MutableList<CellMark>>,
        placedRow: Int,
        placedCol: Int
    ) {
        val n = puzzle.gridSize
        val placedRoom = puzzle.roomAt(placedRow, placedCol)
        for (r in 0 until n) {
            for (c in 0 until n) {
                if (r == placedRow && c == placedCol) continue
                if (puzzle.furnitureAt(r, c) != null) continue
                if (r == placedRow || c == placedCol || puzzle.roomAt(r, c) == placedRoom) {
                    if (grid[r][c] is CellMark.Empty) {
                        grid[r][c] = CellMark.CrossedOut
                    }
                }
            }
        }
    }

    /**
     * Verwijdert kruisjes (×) in de rij, kolom en kamer van een weggehaalde persoon,
     * behalve vakjes die nog steeds worden uitgesloten door een andere geplaatste persoon.
     */
    fun clearUncoveredAutoCrosses(
        puzzle: PuzzleDefinition,
        grid: List<MutableList<CellMark>>,
        clearedRow: Int,
        clearedCol: Int
    ) {
        val n = puzzle.gridSize
        val remainingPlaced = mutableListOf<CellCoord>()
        for (r in 0 until n) {
            for (c in 0 until n) {
                if (grid[r][c] is CellMark.PlacedPerson) {
                    remainingPlaced.add(CellCoord(r, c))
                }
            }
        }

        val clearedRoom = puzzle.roomAt(clearedRow, clearedCol)
        for (r in 0 until n) {
            for (c in 0 until n) {
                if (grid[r][c] != CellMark.CrossedOut) continue
                val cellRoom = puzzle.roomAt(r, c)
                val inClearedZone = r == clearedRow || c == clearedCol || cellRoom == clearedRoom
                if (!inClearedZone) continue

                val stillCoveredByOther = remainingPlaced.any { other ->
                    other.row == r || other.col == c || puzzle.roomAt(other.row, other.col) == cellRoom
                }
                if (!stillCoveredByOther) {
                    grid[r][c] = CellMark.Empty
                }
            }
        }
    }
}
