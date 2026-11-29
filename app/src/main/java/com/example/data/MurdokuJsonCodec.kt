package com.example.data

import com.example.model.CellCoord
import com.example.model.CellMark
import com.example.model.Clue
import com.example.model.ClueCondition
import com.example.model.Difficulty
import com.example.model.FurnitureItem
import com.example.model.FurnitureType
import com.example.model.Person
import com.example.model.PersonGender
import com.example.model.PuzzleDefinition
import com.example.model.PuzzleProgress
import com.example.model.RoomRegion
import org.json.JSONArray
import org.json.JSONObject

object MurdokuJsonCodec {

    fun encodeDefinition(puzzle: PuzzleDefinition): String {
        val root = JSONObject()
        root.put("puzzleNumber", puzzle.puzzleNumber)
        root.put("titleNl", puzzle.titleNl)
        root.put("scenarioNl", puzzle.scenarioNl)
        root.put("difficulty", puzzle.difficulty.name)
        root.put("gridSize", puzzle.gridSize)
        root.put("killerPersonIndex", puzzle.killerPersonIndex)

        val roomGridArr = JSONArray()
        puzzle.roomGrid.forEach { row ->
            val rowArr = JSONArray()
            row.forEach { rowArr.put(it) }
            roomGridArr.put(rowArr)
        }
        root.put("roomGrid", roomGridArr)

        val roomsArr = JSONArray()
        puzzle.rooms.forEach { r ->
            roomsArr.put(JSONObject().apply {
                put("id", r.id)
                put("name", r.name)
                put("colorIndex", r.colorIndex)
            })
        }
        root.put("rooms", roomsArr)

        val personsArr = JSONArray()
        puzzle.persons.forEach { p ->
            personsArr.put(JSONObject().apply {
                put("index", p.index)
                put("name", p.name)
                put("role", p.role)
                put("initial", p.initial)
                put("isVictim", p.isVictim)
                put("colorIndex", p.colorIndex)
                put("gender", p.gender.name)
                put("avatarId", p.avatarId)
            })
        }
        root.put("persons", personsArr)

        val furnArr = JSONArray()
        puzzle.furniture.forEach { f ->
            furnArr.put(JSONObject().apply {
                put("id", f.id)
                put("type", f.type.name)
                put("row", f.cell.row)
                put("col", f.cell.col)
            })
        }
        root.put("furniture", furnArr)

        val cluesArr = JSONArray()
        puzzle.clues.forEach { c ->
            cluesArr.put(JSONObject().apply {
                put("id", c.id)
                put("textNl", c.textNl)
                put("cond", encodeCondition(c.condition))
            })
        }
        root.put("clues", cluesArr)

        val solArr = JSONArray()
        puzzle.solutionByPerson.forEach { coord ->
            solArr.put(JSONObject().apply {
                put("row", coord.row)
                put("col", coord.col)
            })
        }
        root.put("solution", solArr)

        return root.toString()
    }

    fun decodeDefinition(json: String): PuzzleDefinition {
        val root = JSONObject(json)
        val gridSize = root.getInt("gridSize")

        val roomGridArr = root.getJSONArray("roomGrid")
        val roomGrid = (0 until roomGridArr.length()).map { r ->
            val rowArr = roomGridArr.getJSONArray(r)
            (0 until rowArr.length()).map { c -> rowArr.getInt(c) }
        }

        val roomsArr = root.getJSONArray("rooms")
        val rooms = (0 until roomsArr.length()).map { i ->
            val obj = roomsArr.getJSONObject(i)
            RoomRegion(
                id = obj.getInt("id"),
                name = obj.getString("name"),
                colorIndex = obj.getInt("colorIndex")
            )
        }

        val personsArr = root.getJSONArray("persons")
        val persons = (0 until personsArr.length()).map { i ->
            val obj = personsArr.getJSONObject(i)
            Person(
                index = obj.getInt("index"),
                name = obj.getString("name"),
                role = obj.getString("role"),
                initial = obj.getString("initial"),
                isVictim = obj.getBoolean("isVictim"),
                colorIndex = obj.getInt("colorIndex"),
                gender = runCatching { PersonGender.valueOf(obj.optString("gender", "VROUW")) }.getOrDefault(PersonGender.VROUW),
                avatarId = obj.optInt("avatarId", 10 + i)
            )
        }

        val furnArr = root.getJSONArray("furniture")
        val furniture = (0 until furnArr.length()).map { i ->
            val obj = furnArr.getJSONObject(i)
            FurnitureItem(
                id = obj.getInt("id"),
                type = FurnitureType.valueOf(obj.getString("type")),
                cell = CellCoord(obj.getInt("row"), obj.getInt("col"))
            )
        }

        val cluesArr = root.getJSONArray("clues")
        val clues = (0 until cluesArr.length()).map { i ->
            val obj = cluesArr.getJSONObject(i)
            Clue(
                id = obj.getInt("id"),
                textNl = obj.getString("textNl"),
                condition = decodeCondition(obj.getJSONObject("cond"))
            )
        }

        val solArr = root.getJSONArray("solution")
        val solution = (0 until solArr.length()).map { i ->
            val obj = solArr.getJSONObject(i)
            CellCoord(obj.getInt("row"), obj.getInt("col"))
        }

        return PuzzleDefinition(
            puzzleNumber = root.getInt("puzzleNumber"),
            titleNl = root.getString("titleNl"),
            scenarioNl = root.getString("scenarioNl"),
            difficulty = Difficulty.valueOf(root.getString("difficulty")),
            gridSize = gridSize,
            roomGrid = roomGrid,
            rooms = rooms,
            persons = persons,
            furniture = furniture,
            clues = clues,
            solutionByPerson = solution,
            killerPersonIndex = root.getInt("killerPersonIndex")
        )
    }

    private fun encodeCondition(cond: ClueCondition): JSONObject = JSONObject().apply {
        when (cond) {
            is ClueCondition.InRoom -> {
                put("t", "InRoom"); put("p", cond.personIdx); put("r", cond.roomId); put("n", cond.negated)
            }
            is ClueCondition.EitherRoom -> {
                put("t", "EitherRoom"); put("p", cond.personIdx); put("a", cond.roomIdA); put("b", cond.roomIdB)
            }
            is ClueCondition.InRow -> {
                put("t", "InRow"); put("p", cond.personIdx); put("r", cond.row); put("n", cond.negated)
            }
            is ClueCondition.InCol -> {
                put("t", "InCol"); put("p", cond.personIdx); put("c", cond.col); put("n", cond.negated)
            }
            is ClueCondition.OnBorder -> {
                put("t", "OnBorder"); put("p", cond.personIdx); put("n", cond.negated)
            }
            is ClueCondition.NearFurniture -> {
                put("t", "NearFurn"); put("p", cond.personIdx); put("f", cond.furnitureId); put("n", cond.negated)
            }
            is ClueCondition.SameRowAsFurniture -> {
                put("t", "SameRowFurn"); put("p", cond.personIdx); put("f", cond.furnitureId)
            }
            is ClueCondition.SameColAsFurniture -> {
                put("t", "SameColFurn"); put("p", cond.personIdx); put("f", cond.furnitureId)
            }
            is ClueCondition.DiagonallyAdjacent -> {
                put("t", "DiagAdj"); put("a", cond.personA); put("b", cond.personB); put("n", cond.negated)
            }
            is ClueCondition.RelativeRow -> {
                put("t", "RelRow"); put("a", cond.personA); put("b", cond.personB); put("e", cond.exactStepAbove)
            }
            is ClueCondition.RelativeCol -> {
                put("t", "RelCol"); put("a", cond.personA); put("b", cond.personB); put("e", cond.exactStepLeft)
            }
            is ClueCondition.AdjacentToRoom -> {
                put("t", "AdjRoom"); put("p", cond.personIdx); put("r", cond.roomId)
            }
            is ClueCondition.InHalf -> {
                put("t", "InHalf"); put("p", cond.personIdx); put("top", cond.topHalf)
            }
        }
    }

    private fun decodeCondition(obj: JSONObject): ClueCondition = when (obj.getString("t")) {
        "InRoom" -> ClueCondition.InRoom(obj.getInt("p"), obj.getInt("r"), obj.getBoolean("n"))
        "EitherRoom" -> ClueCondition.EitherRoom(obj.getInt("p"), obj.getInt("a"), obj.getInt("b"))
        "InRow" -> ClueCondition.InRow(obj.getInt("p"), obj.getInt("r"), obj.getBoolean("n"))
        "InCol" -> ClueCondition.InCol(obj.getInt("p"), obj.getInt("c"), obj.getBoolean("n"))
        "OnBorder" -> ClueCondition.OnBorder(obj.getInt("p"), obj.getBoolean("n"))
        "NearFurn" -> ClueCondition.NearFurniture(obj.getInt("p"), obj.getInt("f"), obj.getBoolean("n"))
        "SameRowFurn" -> ClueCondition.SameRowAsFurniture(obj.getInt("p"), obj.getInt("f"))
        "SameColFurn" -> ClueCondition.SameColAsFurniture(obj.getInt("p"), obj.getInt("f"))
        "DiagAdj" -> ClueCondition.DiagonallyAdjacent(obj.getInt("a"), obj.getInt("b"), obj.getBoolean("n"))
        "RelRow" -> ClueCondition.RelativeRow(obj.getInt("a"), obj.getInt("b"), obj.getBoolean("e"))
        "RelCol" -> ClueCondition.RelativeCol(obj.getInt("a"), obj.getInt("b"), obj.getBoolean("e"))
        "AdjRoom" -> ClueCondition.AdjacentToRoom(obj.getInt("p"), obj.getInt("r"))
        "InHalf" -> ClueCondition.InHalf(obj.getInt("p"), obj.getBoolean("top"))
        else -> error("Onbekende aanwijzingstype")
    }

    fun encodeProgress(progress: PuzzleProgress): String {
        val root = JSONObject()
        val gridArr = JSONArray()
        progress.gridMarks.forEach { row ->
            val rowArr = JSONArray()
            row.forEach { mark ->
                val cellObj = JSONObject()
                when (mark) {
                    CellMark.Empty -> cellObj.put("k", "E")
                    CellMark.CrossedOut -> cellObj.put("k", "X")
                    is CellMark.PlacedPerson -> {
                        cellObj.put("k", "P")
                        cellObj.put("v", mark.personIndex)
                    }
                    is CellMark.PencilNotes -> {
                        cellObj.put("k", "N")
                        val notesArr = JSONArray()
                        mark.candidateIndices.sorted().forEach { notesArr.put(it) }
                        cellObj.put("v", notesArr)
                    }
                }
                rowArr.put(cellObj)
            }
            gridArr.put(rowArr)
        }
        root.put("grid", gridArr)

        val checkedArr = JSONArray()
        progress.checkedClueIds.forEach { checkedArr.put(it) }
        root.put("checkedClues", checkedArr)
        if (progress.selectedKillerIndex != null) {
            root.put("killer", progress.selectedKillerIndex)
        }
        root.put("elapsed", progress.elapsedSeconds)
        root.put("hints", progress.hintsUsed)
        root.put("attempts", progress.attempts)
        root.put("score", progress.score)
        root.put("solvedAt", progress.solvedAtEpochMs)
        root.put("solved", progress.isSolved)
        root.put("bookmarked", progress.isBookmarked)
        return root.toString()
    }

    fun decodeProgress(json: String?, gridSize: Int): PuzzleProgress {
        if (json.isNullOrBlank()) {
            return emptyProgress(gridSize)
        }
        val root = JSONObject(json)
        val gridArr = root.getJSONArray("grid")
        val marks = (0 until gridArr.length()).map { r ->
            val rowArr = gridArr.getJSONArray(r)
            (0 until rowArr.length()).map { c ->
                val cellObj = rowArr.getJSONObject(c)
                when (cellObj.getString("k")) {
                    "X" -> CellMark.CrossedOut
                    "P" -> CellMark.PlacedPerson(cellObj.getInt("v"))
                    "N" -> {
                        val notesArr = cellObj.getJSONArray("v")
                        val set = (0 until notesArr.length()).map { notesArr.getInt(it) }.toSet()
                        if (set.isEmpty()) CellMark.Empty else CellMark.PencilNotes(set)
                    }
                    else -> CellMark.Empty
                }
            }
        }
        val checkedArr = root.optJSONArray("checkedClues")
        val checked = if (checkedArr != null) {
            (0 until checkedArr.length()).map { checkedArr.getInt(it) }.toSet()
        } else emptySet()
        val killer = if (root.has("killer")) root.getInt("killer") else null
        return PuzzleProgress(
            gridMarks = marks,
            checkedClueIds = checked,
            selectedKillerIndex = killer,
            elapsedSeconds = root.optInt("elapsed", 0),
            hintsUsed = root.optInt("hints", 0),
            attempts = root.optInt("attempts", 0),
            score = root.optInt("score", 0),
            solvedAtEpochMs = root.optLong("solvedAt", 0L),
            isSolved = root.optBoolean("solved", false),
            isBookmarked = root.optBoolean("bookmarked", false)
        )
    }

    fun emptyProgress(gridSize: Int): PuzzleProgress = PuzzleProgress(
        gridMarks = List(gridSize) { List(gridSize) { CellMark.Empty } }
    )
}
