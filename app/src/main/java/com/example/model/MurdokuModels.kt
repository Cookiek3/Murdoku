package com.example.model

enum class Difficulty(
    val gridSize: Int,
    val labelNl: String,
    val gridLabel: String,
    val descriptionNl: String
) {
    BEGINNER(5, "Beginner", "5×5", "Ideaal om mee te beginnen • 5 kamers"),
    GEVORDERD(6, "Gevorderd", "6×6", "Standaard detectivewerk • 6 kamers"),
    UITDAGEND(7, "Uitdagend", "7×7", "Voor ervaren speurders • 7 kamers"),
    EXPERT(8, "Expert", "8×8", "Maximale deductie • 8 kamers")
}

enum class PersonGender {
    MAN,
    VROUW
}

data class CellCoord(val row: Int, val col: Int) {
    fun toCoordLabel(): String {
        val colChar = ('A' + col)
        return "$colChar${row + 1}"
    }
}

data class Person(
    val index: Int,
    val name: String,
    val role: String,
    val initial: String,
    val isVictim: Boolean,
    val colorIndex: Int,
    val gender: PersonGender = PersonGender.VROUW,
    val avatarId: Int = 0
)

enum class FurnitureType(
    val articleAndNameNl: String,
    val shortLabelNl: String,
    val symbol: String
) {
    BUREAU("het Bureau", "Bureau", "B"),
    VLEUGEL("de Vleugel", "Vleugel", "V"),
    OPEN_HAARD("de Open Haard", "Open haard", "H"),
    BOEKENKAST("de Boekenkast", "Boekenkast", "K"),
    EETTAFEL("de Eettafel", "Eettafel", "T"),
    KLUIS("de Kluis", "Kluis", "L"),
    BILJARTTAFEL("de Biljarttafel", "Biljart", "P"),
    SOFA("de Sofa", "Sofa", "S"),
    KROONLUCHTER("de Staande Lamp", "Lamp", "R"),
    SCHILDERIJ("het Schilderij", "Schilderij", "D"),
    PLANT("de Kamerplant", "Plant", "N"),
    KLOK("de Staande Klok", "Klok", "C"),
    KOFFIETAFEL("de Salontafel", "Salontafel", "O"),
    GLOBE("de Wereldbol", "Wereldbol", "G")
}

data class FurnitureItem(
    val id: Int,
    val type: FurnitureType,
    val cell: CellCoord
)

data class RoomRegion(
    val id: Int,
    val name: String,
    val colorIndex: Int
)

sealed class ClueCondition {
    abstract fun involvesPerson(personIndex: Int): Boolean
    open fun involvesFurniture(furnitureId: Int): Boolean = false

    data class InRoom(val personIdx: Int, val roomId: Int, val negated: Boolean) : ClueCondition() {
        override fun involvesPerson(personIndex: Int) = personIdx == personIndex
    }
    data class EitherRoom(val personIdx: Int, val roomIdA: Int, val roomIdB: Int) : ClueCondition() {
        override fun involvesPerson(personIndex: Int) = personIdx == personIndex
    }
    data class InRow(val personIdx: Int, val row: Int, val negated: Boolean) : ClueCondition() {
        override fun involvesPerson(personIndex: Int) = personIdx == personIndex
    }
    data class InCol(val personIdx: Int, val col: Int, val negated: Boolean) : ClueCondition() {
        override fun involvesPerson(personIndex: Int) = personIdx == personIndex
    }
    data class OnBorder(val personIdx: Int, val negated: Boolean) : ClueCondition() {
        override fun involvesPerson(personIndex: Int) = personIdx == personIndex
    }
    data class NearFurniture(val personIdx: Int, val furnitureId: Int, val negated: Boolean) : ClueCondition() {
        override fun involvesPerson(personIndex: Int) = personIdx == personIndex
        override fun involvesFurniture(furnitureId: Int) = this.furnitureId == furnitureId
    }
    data class SameRowAsFurniture(val personIdx: Int, val furnitureId: Int) : ClueCondition() {
        override fun involvesPerson(personIndex: Int) = personIdx == personIndex
        override fun involvesFurniture(furnitureId: Int) = this.furnitureId == furnitureId
    }
    data class SameColAsFurniture(val personIdx: Int, val furnitureId: Int) : ClueCondition() {
        override fun involvesPerson(personIndex: Int) = personIdx == personIndex
        override fun involvesFurniture(furnitureId: Int) = this.furnitureId == furnitureId
    }
    data class DiagonallyAdjacent(val personA: Int, val personB: Int, val negated: Boolean) : ClueCondition() {
        override fun involvesPerson(personIndex: Int) = personA == personIndex || personB == personIndex
    }
    data class RelativeRow(val personA: Int, val personB: Int, val exactStepAbove: Boolean) : ClueCondition() {
        override fun involvesPerson(personIndex: Int) = personA == personIndex || personB == personIndex
    }
    data class RelativeCol(val personA: Int, val personB: Int, val exactStepLeft: Boolean) : ClueCondition() {
        override fun involvesPerson(personIndex: Int) = personA == personIndex || personB == personIndex
    }
    data class AdjacentToRoom(val personIdx: Int, val roomId: Int) : ClueCondition() {
        override fun involvesPerson(personIndex: Int) = personIdx == personIndex
    }
    data class InHalf(val personIdx: Int, val topHalf: Boolean) : ClueCondition() {
        override fun involvesPerson(personIndex: Int) = personIdx == personIndex
    }
}

data class Clue(
    val id: Int,
    val textNl: String,
    val condition: ClueCondition
) {
    fun involvesPerson(personIndex: Int): Boolean = condition.involvesPerson(personIndex)
    fun involvesFurniture(furnitureId: Int): Boolean = condition.involvesFurniture(furnitureId)
}

data class PuzzleDefinition(
    val puzzleNumber: Int,
    val titleNl: String,
    val scenarioNl: String,
    val difficulty: Difficulty,
    val gridSize: Int,
    val roomGrid: List<List<Int>>,
    val rooms: List<RoomRegion>,
    val persons: List<Person>,
    val furniture: List<FurnitureItem>,
    val clues: List<Clue>,
    val solutionByPerson: List<CellCoord>,
    val killerPersonIndex: Int
) {
    fun roomAt(row: Int, col: Int): Int = roomGrid[row][col]
    fun furnitureAt(row: Int, col: Int): FurnitureItem? =
        furniture.firstOrNull { it.cell.row == row && it.cell.col == col }
}

sealed class CellMark {
    data object Empty : CellMark()
    data object CrossedOut : CellMark()
    data class PlacedPerson(val personIndex: Int) : CellMark()
    data class PencilNotes(val candidateIndices: Set<Int>) : CellMark()
}

data class PuzzleProgress(
    val gridMarks: List<List<CellMark>>,
    val checkedClueIds: Set<Int> = emptySet(),
    val selectedKillerIndex: Int? = null,
    val elapsedSeconds: Int = 0,
    val hintsUsed: Int = 0,
    val attempts: Int = 0,
    val score: Int = 0,
    val solvedAtEpochMs: Long = 0L,
    val isSolved: Boolean = false,
    val isBookmarked: Boolean = false
)

data class PuzzleSummary(
    val puzzleNumber: Int,
    val titleNl: String,
    val difficulty: Difficulty,
    val isSolved: Boolean,
    val hasProgress: Boolean,
    val isBookmarked: Boolean,
    val elapsedSeconds: Int,
    val killerName: String,
    val hintsUsed: Int = 0,
    val attempts: Int = 0,
    val score: Int = 0,
    val solvedAtEpochMs: Long = 0L
)
