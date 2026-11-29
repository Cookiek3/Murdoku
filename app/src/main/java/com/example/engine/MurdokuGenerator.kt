package com.example.engine

import com.example.model.CellCoord
import com.example.model.Clue
import com.example.model.ClueCondition
import com.example.model.Difficulty
import com.example.model.FurnitureItem
import com.example.model.FurnitureType
import com.example.model.Person
import com.example.model.PuzzleDefinition
import com.example.model.RoomRegion
import kotlin.math.abs
import kotlin.random.Random

object MurdokuGenerator {

    private data class CandidateClue(
        val condition: ClueCondition,
        val textNl: String,
        val priority: Int
    )

    private data class TemplateState(
        val colsByRow: IntArray,
        val victimRow: Int,
        val domains: IntArray // bitmask of valid row indices for each person p
    )

    fun generatePuzzle(puzzleNumber: Int, difficulty: Difficulty, customSeed: Long? = null): PuzzleDefinition {
        val baseSeed = customSeed ?: (puzzleNumber.toLong() * 7919L + difficulty.ordinal * 104729L + 202611L)
        for (attempt in 0 until 100) {
            val rng = Random(baseSeed + attempt * 31337L)
            val maxPlacements = when {
                attempt < 30 -> 120
                attempt < 70 -> 350
                else -> 800
            }
            val generated = tryGenerate(puzzleNumber, difficulty, rng, maxPlacements)
            if (generated != null) return generated
        }
        error("Kon puzzel #$puzzleNumber niet genereren")
    }

    private fun tryGenerate(
        puzzleNumber: Int,
        difficulty: Difficulty,
        rng: Random,
        maxPlacements: Int
    ): PuzzleDefinition? {
        val n = difficulty.gridSize

        // 1. Kies unieke oplossing: 1 persoon per rij en kolom, met precies 1 moordenaar diagonaal naast slachtoffer
        val solCols = generateSolutionColsWithUniqueDiagonal(n, rng) ?: return null
        val victimRow = findUniqueDiagonalPairVictimRow(solCols) ?: return null
        val killerRow = findUniqueDiagonalNeighborRow(solCols, victimRow) ?: return null

        // Map personen: person 0 = slachtoffer (op victimRow), overige rijen willekeurig aan verdachten
        val otherRows = (0 until n).filter { it != victimRow }.shuffled(rng)
        val personRow = IntArray(n)
        personRow[0] = victimRow
        for (p in 1 until n) {
            personRow[p] = otherRows[p - 1]
        }
        val killerPersonIndex = (1 until n).first { personRow[it] == killerRow }
        val solutionByPerson = (0 until n).map { p ->
            val r = personRow[p]
            CellCoord(r, solCols[r])
        }

        // 2. Groei N aaneengesloten kamers vanuit elke oplossings-cel
        val roomGrid = growConnectedRooms(n, solCols, rng)

        // 3. Plaats rijke meubel-obstakels verspreid over de verschillende kamers (nooit op oplossingscellen)
        val furnitureCount = when (difficulty) {
            Difficulty.BEGINNER -> 3 + rng.nextInt(2)   // 3-4
            Difficulty.GEVORDERD -> 5 + rng.nextInt(2)  // 5-6
            Difficulty.UITDAGEND -> 7 + rng.nextInt(2)  // 7-8
            Difficulty.EXPERT -> 9 + rng.nextInt(3)     // 9-11
        }
        val occupiedByPerson = (0 until n).map { r -> r * n + solCols[r] }.toSet()
        val freeCellsByRoom = (0 until n).associateWith { mutableListOf<CellCoord>() }
        for (r in 0 until n) {
            for (c in 0 until n) {
                if ((r * n + c) !in occupiedByPerson) {
                    freeCellsByRoom[roomGrid[r][c]]?.add(CellCoord(r, c))
                }
            }
        }
        val selectedCells = mutableListOf<CellCoord>()
        // Eerst 1 meubel per kamer (indien vrije cel beschikbaar) voor een rijk ingerichte plattegrond
        val roomOrder = (0 until n).shuffled(rng)
        for (rm in roomOrder) {
            if (selectedCells.size >= furnitureCount) break
            val pool = freeCellsByRoom[rm] ?: continue
            if (pool.isNotEmpty()) {
                val chosen = pool.removeAt(rng.nextInt(pool.size))
                selectedCells.add(chosen)
            }
        }
        // Vul eventueel aan uit overige vrije cellen
        if (selectedCells.size < furnitureCount) {
            val remainingFree = freeCellsByRoom.values.flatten().shuffled(rng)
            for (cell in remainingFree) {
                if (selectedCells.size >= furnitureCount) break
                selectedCells.add(cell)
            }
        }
        val chosenFurnitureTypes = FurnitureType.entries.shuffled(rng).take(selectedCells.size)
        val furniture = selectedCells.mapIndexed { idx, cell ->
            FurnitureItem(id = idx, type = chosenFurnitureTypes[idx], cell = cell)
        }
        val furnitureMask = Array(n) { BooleanArray(n) }
        furniture.forEach { furnitureMask[it.cell.row][it.cell.col] = true }

        // 4. Vind alle geldige ongelabelde plaatsingen (strikt zonder afkapping zodat uniciteit 100% bewezen is)
        val unlabeledPlacements = findUnlabeledPlacements(n, roomGrid, furnitureMask, maxPlacements)
        if (unlabeledPlacements.size > maxPlacements) return null

        // Filter naar (plaatsing, slachtofferRij) met precies 1 diagonaal buur-vakje
        val templates = mutableListOf<Pair<IntArray, Int>>()
        for (placement in unlabeledPlacements) {
            for (vRow in 0 until n) {
                if (countDiagonalNeighbors(placement, vRow) == 1) {
                    templates.add(placement to vRow)
                }
            }
        }
        if (templates.isEmpty()) return null

        val persons = DutchMysteryContent.pickPersons(n, rng)
        val roomNames = DutchMysteryContent.roomNames.shuffled(rng).take(n)
        // Zorg dat kamernummering overeenkomt met roomGrid-IDs (0..n-1)
        val rooms = (0 until n).map { id ->
            RoomRegion(id = id, name = roomNames[id], colorIndex = id % 8)
        }

        // 5. Genereer kandidaat-aanwijzingen die waar zijn voor onze gekozen oplossing
        val candidateClues = buildCandidateClues(
            n = n,
            difficulty = difficulty,
            persons = persons,
            rooms = rooms,
            roomGrid = roomGrid,
            furniture = furniture,
            solutionByPerson = solutionByPerson,
            rng = rng
        )

        // 6. Selecteer iteratief aanwijzingen tot er exact 1 unieke oplossing overblijft
        val chosen = selectMinimalUniqueClues(
            n = n,
            templates = templates,
            roomGrid = roomGrid,
            furniture = furniture,
            candidates = candidateClues,
            rng = rng
        ) ?: return null

        val title = DutchMysteryContent.buildTitle(puzzleNumber, rng)
        val scenario = DutchMysteryContent.buildScenario(title, persons[0].name, rng)

        val finalClues = chosen.mapIndexed { idx, cand ->
            Clue(id = idx + 1, textNl = cand.textNl, condition = cand.condition)
        }

        return PuzzleDefinition(
            puzzleNumber = puzzleNumber,
            titleNl = title,
            scenarioNl = scenario,
            difficulty = difficulty,
            gridSize = n,
            roomGrid = roomGrid.map { it.toList() },
            rooms = rooms,
            persons = persons,
            furniture = furniture,
            clues = finalClues,
            solutionByPerson = solutionByPerson,
            killerPersonIndex = killerPersonIndex
        )
    }

    private fun generateSolutionColsWithUniqueDiagonal(n: Int, rng: Random): IntArray? {
        val cols = IntArray(n) { -1 }
        val usedCols = BooleanArray(n)
        val victimRow = rng.nextInt(n)
        val victimCol = rng.nextInt(n)
        cols[victimRow] = victimCol
        usedCols[victimCol] = true

        // Kies precies 1 diagonaal aangrenzende buur voor het slachtoffer
        val adjRows = listOf(victimRow - 1, victimRow + 1).filter { it in 0 until n }.shuffled(rng)
        val killerRow = adjRows.first()
        val killerColOptions = listOf(victimCol - 1, victimCol + 1).filter { it in 0 until n }.shuffled(rng)
        if (killerColOptions.isEmpty()) return null
        val killerCol = killerColOptions.first()
        cols[killerRow] = killerCol
        usedCols[killerCol] = true

        // Als de andere aangrenzende rij bestaat, zorg dat de kolom NIET diagonaal grenst aan victimCol
        val remainingRows = (0 until n).filter { cols[it] == -1 }.shuffled(rng)
        for (r in remainingRows) {
            val forbiddenNearVictim = if (abs(r - victimRow) == 1) {
                setOf(victimCol - 1, victimCol + 1)
            } else emptySet()
            val choices = (0 until n).filter { !usedCols[it] && it !in forbiddenNearVictim }.shuffled(rng)
            if (choices.isEmpty()) return null
            cols[r] = choices.first()
            usedCols[choices.first()] = true
        }
        return cols
    }

    private fun findUniqueDiagonalPairVictimRow(cols: IntArray): Int? {
        val valid = (cols.indices).filter { countDiagonalNeighbors(cols, it) == 1 }
        return valid.firstOrNull()
    }

    private fun findUniqueDiagonalNeighborRow(cols: IntArray, victimRow: Int): Int? {
        val vc = cols[victimRow]
        val neighbors = (cols.indices).filter { r ->
            r != victimRow && abs(r - victimRow) == 1 && abs(cols[r] - vc) == 1
        }
        return if (neighbors.size == 1) neighbors.first() else null
    }

    private fun countDiagonalNeighbors(cols: IntArray, row: Int): Int {
        val c = cols[row]
        var count = 0
        if (row - 1 >= 0 && abs(cols[row - 1] - c) == 1) count++
        if (row + 1 < cols.size && abs(cols[row + 1] - c) == 1) count++
        return count
    }

    private fun growConnectedRooms(n: Int, solCols: IntArray, rng: Random): Array<IntArray> {
        val grid = Array(n) { IntArray(n) { -1 } }
        val roomCells = Array(n) { mutableListOf<CellCoord>() }
        for (r in 0 until n) {
            grid[r][solCols[r]] = r
            roomCells[r].add(CellCoord(r, solCols[r]))
        }

        // Gevarieerde kamergroottes (kleine kabinetten + grotere zalen) voor een realistische plattegrond en scherpe logica
        val targetSizes = IntArray(n) { i ->
            when {
                i < n / 3 -> maxOf(2, n / 2)
                i < (2 * n) / 3 -> n
                else -> n + n / 2
            }
        }.also { arr ->
            for (i in arr.indices.reversed()) {
                val j = rng.nextInt(i + 1)
                val tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp
            }
        }

        var unassigned = n * n - n
        val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)

        while (unassigned > 0) {
            val candidates = (0 until n).shuffled(rng)
                .sortedBy { roomCells[it].size.toFloat() / targetSizes[it].toFloat() }
            var expanded = false
            for (roomId in candidates) {
                val frontier = mutableListOf<CellCoord>()
                for (cell in roomCells[roomId]) {
                    for ((dr, dc) in dirs) {
                        val nr = cell.row + dr
                        val nc = cell.col + dc
                        if (nr in 0 until n && nc in 0 until n && grid[nr][nc] == -1) {
                            frontier.add(CellCoord(nr, nc))
                        }
                    }
                }
                if (frontier.isNotEmpty()) {
                    val chosen = frontier[rng.nextInt(frontier.size)]
                    grid[chosen.row][chosen.col] = roomId
                    roomCells[roomId].add(chosen)
                    unassigned--
                    expanded = true
                    break
                }
            }
            if (!expanded) break
        }
        return grid
    }

    private fun findUnlabeledPlacements(
        n: Int,
        roomGrid: Array<IntArray>,
        furnitureMask: Array<BooleanArray>,
        maxResults: Int
    ): List<IntArray> {
        val results = mutableListOf<IntArray>()
        val cols = IntArray(n) { -1 }

        fun backtrack(row: Int, usedColsMask: Int, usedRoomsMask: Int) {
            if (results.size > maxResults) return
            if (row == n) {
                results.add(cols.copyOf())
                return
            }
            for (c in 0 until n) {
                if ((usedColsMask and (1 shl c)) != 0) continue
                if (furnitureMask[row][c]) continue
                val roomId = roomGrid[row][c]
                if ((usedRoomsMask and (1 shl roomId)) != 0) continue
                cols[row] = c
                backtrack(row + 1, usedColsMask or (1 shl c), usedRoomsMask or (1 shl roomId))
            }
        }

        backtrack(0, 0, 0)
        return results
    }

    private fun buildCandidateClues(
        n: Int,
        difficulty: Difficulty,
        persons: List<Person>,
        rooms: List<RoomRegion>,
        roomGrid: Array<IntArray>,
        furniture: List<FurnitureItem>,
        solutionByPerson: List<CellCoord>,
        rng: Random
    ): List<CandidateClue> {
        val list = mutableListOf<CandidateClue>()
        val allRoomNeighbors = computeRoomAdjacency(n, roomGrid)

        val directPriority = when (difficulty) {
            Difficulty.BEGINNER -> 1
            Difficulty.GEVORDERD -> 3
            Difficulty.UITDAGEND -> 5
            Difficulty.EXPERT -> 6
        }
        val relationalPriority = when (difficulty) {
            Difficulty.BEGINNER -> 3
            Difficulty.GEVORDERD -> 2
            Difficulty.UITDAGEND -> 1
            Difficulty.EXPERT -> 1
        }
        val negativePriority = when (difficulty) {
            Difficulty.BEGINNER -> 4
            Difficulty.GEVORDERD -> 2
            Difficulty.UITDAGEND -> 2
            Difficulty.EXPERT -> 1
        }

        for (p in 0 until n) {
            val pos = solutionByPerson[p]
            val name = persons[p].name
            val trueRoomId = roomGrid[pos.row][pos.col]
            val trueRoomName = rooms[trueRoomId].name

            // 1. InRoom (positief)
            list.add(
                CandidateClue(
                    ClueCondition.InRoom(p, trueRoomId, negated = false),
                    "$name bevindt zich in de $trueRoomName.",
                    directPriority
                )
            )
            // InRoom (negatief) - alleen voor enkele willekeurige foute kamers
            rooms.filter { it.id != trueRoomId }.shuffled(rng).take(2).forEach { wrongRoom ->
                list.add(
                    CandidateClue(
                        ClueCondition.InRoom(p, wrongRoom.id, negated = true),
                        "$name is niet in de ${wrongRoom.name}.",
                        negativePriority
                    )
                )
            }
            // EitherRoom
            rooms.filter { it.id != trueRoomId }.shuffled(rng).take(2).forEach { altRoom ->
                val pair = listOf(rooms[trueRoomId], altRoom).shuffled(rng)
                list.add(
                    CandidateClue(
                        ClueCondition.EitherRoom(p, pair[0].id, pair[1].id),
                        "$name bevindt zich ofwel in de ${pair[0].name}, ofwel in de ${pair[1].name}.",
                        relationalPriority + 1
                    )
                )
            }

            // 2. Rij & Kolom (positief en negatief)
            list.add(
                CandidateClue(
                    ClueCondition.InRow(p, pos.row, negated = false),
                    "$name staat in rij ${pos.row + 1}.",
                    directPriority
                )
            )
            list.add(
                CandidateClue(
                    ClueCondition.InCol(p, pos.col, negated = false),
                    "$name staat in kolom ${'A' + pos.col}.",
                    directPriority
                )
            )
            val wrongRow = (0 until n).filter { it != pos.row }.random(rng)
            list.add(
                CandidateClue(
                    ClueCondition.InRow(p, wrongRow, negated = true),
                    "$name staat niet in rij ${wrongRow + 1}.",
                    negativePriority
                )
            )
            val wrongCol = (0 until n).filter { it != pos.col }.random(rng)
            list.add(
                CandidateClue(
                    ClueCondition.InCol(p, wrongCol, negated = true),
                    "$name staat niet in kolom ${'A' + wrongCol}.",
                    negativePriority
                )
            )

            // 3. Buitenrand
            val isOnBorder = pos.row == 0 || pos.row == n - 1 || pos.col == 0 || pos.col == n - 1
            list.add(
                CandidateClue(
                    ClueCondition.OnBorder(p, negated = !isOnBorder),
                    if (isOnBorder) "$name staat langs de buitenrand van de plattegrond."
                    else "$name staat niet aan de buitenrand van de plattegrond.",
                    relationalPriority + 1
                )
            )

            // 4. Helft van het rooster
            val mid = n / 2
            val isTop = pos.row < mid
            list.add(
                CandidateClue(
                    ClueCondition.InHalf(p, topHalf = isTop),
                    if (isTop) "$name staat in het bovenste deel (rijen 1 t/m $mid)."
                    else "$name staat in het onderste deel (rijen ${mid + 1} t/m $n).",
                    relationalPriority + 2
                )
            )

            // 5. Meubelaanwijzingen
            for (item in furniture) {
                val dr = abs(pos.row - item.cell.row)
                val dc = abs(pos.col - item.cell.col)
                val isOrthoNear = (dr + dc == 1)
                if (isOrthoNear) {
                    list.add(
                        CandidateClue(
                            ClueCondition.NearFurniture(p, item.id, negated = false),
                            "$name staat horizontaal of verticaal direct naast ${item.type.articleAndNameNl}.",
                            if (difficulty == Difficulty.BEGINNER) 1 else 2
                        )
                    )
                }
                if (pos.row == item.cell.row) {
                    list.add(
                        CandidateClue(
                            ClueCondition.SameRowAsFurniture(p, item.id),
                            "$name staat in dezelfde rij als ${item.type.articleAndNameNl}.",
                            relationalPriority
                        )
                    )
                }
                if (pos.col == item.cell.col) {
                    list.add(
                        CandidateClue(
                            ClueCondition.SameColAsFurniture(p, item.id),
                            "$name staat in dezelfde kolom als ${item.type.articleAndNameNl}.",
                            relationalPriority
                        )
                    )
                }
            }

            // 6. Aangrenzend aan een andere kamer
            val adjRooms = allRoomNeighbors[pos.row][pos.col].filter { it != trueRoomId }
            adjRooms.shuffled(rng).take(2).forEach { adjRoomId ->
                list.add(
                    CandidateClue(
                        ClueCondition.AdjacentToRoom(p, adjRoomId),
                        "$name staat niet in de ${rooms[adjRoomId].name}, maar wel direct grenzend aan die kamer.",
                        relationalPriority
                    )
                )
            }
        }

        // 7. Relaties tussen twee personen
        for (a in 0 until n) {
            for (b in 0 until n) {
                if (a == b) continue
                val posA = solutionByPerson[a]
                val posB = solutionByPerson[b]
                val nameA = persons[a].name
                val nameB = persons[b].name

                if (posA.row < posB.row) {
                    val exact = (posB.row - posA.row == 1)
                    if (exact) {
                        list.add(
                            CandidateClue(
                                ClueCondition.RelativeRow(a, b, exactStepAbove = true),
                                "$nameA staat precies één rij boven $nameB.",
                                relationalPriority
                            )
                        )
                    } else if (rng.nextFloat() < 0.45f) {
                        list.add(
                            CandidateClue(
                                ClueCondition.RelativeRow(a, b, exactStepAbove = false),
                                "$nameA staat in een hogere rij (boven) dan $nameB.",
                                relationalPriority + 1
                            )
                        )
                    }
                }
                if (posA.col < posB.col) {
                    val exact = (posB.col - posA.col == 1)
                    if (exact) {
                        list.add(
                            CandidateClue(
                                ClueCondition.RelativeCol(a, b, exactStepLeft = true),
                                "$nameA staat precies één kolom links van $nameB.",
                                relationalPriority
                            )
                        )
                    } else if (rng.nextFloat() < 0.45f) {
                        list.add(
                            CandidateClue(
                                ClueCondition.RelativeCol(a, b, exactStepLeft = false),
                                "$nameA staat verder naar links dan $nameB.",
                                relationalPriority + 1
                            )
                        )
                    }
                }

                // Diagonaal tussen verdachten (nooit direct met slachtoffer 0 om moordenaar niet weg te geven)
                if (a > 0 && b > 0 && a < b) {
                    val isDiag = abs(posA.row - posB.row) == 1 && abs(posA.col - posB.col) == 1
                    if (isDiag) {
                        list.add(
                            CandidateClue(
                                ClueCondition.DiagonallyAdjacent(a, b, negated = false),
                                "$nameA staat diagonaal naast $nameB.",
                                relationalPriority
                            )
                        )
                    } else if (rng.nextFloat() < 0.25f) {
                        list.add(
                            CandidateClue(
                                ClueCondition.DiagonallyAdjacent(a, b, negated = true),
                                "$nameA staat niet diagonaal naast $nameB.",
                                negativePriority + 1
                            )
                        )
                    }
                }
            }
        }

        return list.shuffled(rng).sortedBy { it.priority }
    }

    private fun computeRoomAdjacency(n: Int, roomGrid: Array<IntArray>): Array<Array<Set<Int>>> {
        val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        return Array(n) { r ->
            Array(n) { c ->
                val set = mutableSetOf<Int>()
                for ((dr, dc) in dirs) {
                    val nr = r + dr
                    val nc = c + dc
                    if (nr in 0 until n && nc in 0 until n) {
                        set.add(roomGrid[nr][nc])
                    }
                }
                set
            }
        }
    }

    private fun selectMinimalUniqueClues(
        n: Int,
        templates: List<Pair<IntArray, Int>>,
        roomGrid: Array<IntArray>,
        furniture: List<FurnitureItem>,
        candidates: List<CandidateClue>,
        rng: Random
    ): List<CandidateClue>? {
        val allRoomAdj = computeRoomAdjacency(n, roomGrid)
        val fullMask = (1 shl n) - 1

        var activeTemplates = templates.map { (cols, vRow) ->
            val domains = IntArray(n) { p ->
                if (p == 0) (1 shl vRow) else (fullMask xor (1 shl vRow))
            }
            TemplateState(cols, vRow, domains)
        }

        val selected = mutableListOf<CandidateClue>()
        val remaining = candidates.toMutableList()

        // Voeg aanwijzingen toe totdat er precies 1 oplossing is
        var solCount = countSolutions(n, activeTemplates, selected, roomGrid, furniture, allRoomAdj, limit = 2)
        var guard = 0
        while (solCount > 1 && remaining.isNotEmpty() && guard < 48) {
            guard++
            // Kies de hoogst scorende aanwijzing onder de top-kandidaten (priority + informatie-winst)
            val windowSize = minOf(remaining.size, 24)
            var bestIdx = -1
            var bestScore = -1.0

            for (i in 0 until windowSize) {
                val cand = remaining[i]
                val prunedCount = estimatePrunedDomainEntries(n, activeTemplates, cand.condition, roomGrid, furniture, allRoomAdj)
                if (prunedCount <= 0) continue
                val score = prunedCount * 10.0 - cand.priority * 4.0 + rng.nextDouble(0.5)
                if (score > bestScore) {
                    bestScore = score
                    bestIdx = i
                }
            }

            if (bestIdx == -1) {
                // Pak de eerste aanwijzing buiten het venster die iets snoeit
                bestIdx = remaining.indexOfFirst { cand ->
                    estimatePrunedDomainEntries(n, activeTemplates, cand.condition, roomGrid, furniture, allRoomAdj) > 0
                }
                if (bestIdx == -1) break
            }

            val chosen = remaining.removeAt(bestIdx)
            selected.add(chosen)
            activeTemplates = filterTemplatesWithClue(n, activeTemplates, chosen.condition, roomGrid, furniture, allRoomAdj)
            if (activeTemplates.isEmpty()) return null
            solCount = countSolutions(n, activeTemplates, selected, roomGrid, furniture, allRoomAdj, limit = 2)
        }

        if (solCount != 1) return null

        // Minimaliseer: verwijder overbodige aanwijzingen zolang oplossing uniek blijft
        val finalClues = selected.toMutableList()
        var idx = finalClues.size - 1
        while (idx >= 0 && finalClues.size > 3) {
            val testList = finalClues.toMutableList().apply { removeAt(idx) }
            val rebuiltTemplates = templates.map { (cols, vRow) ->
                val domains = IntArray(n) { p ->
                    if (p == 0) (1 shl vRow) else (fullMask xor (1 shl vRow))
                }
                TemplateState(cols, vRow, domains)
            }.let { base ->
                var cur = base
                for (c in testList) {
                    cur = filterTemplatesWithClue(n, cur, c.condition, roomGrid, furniture, allRoomAdj)
                }
                cur
            }
            if (countSolutions(n, rebuiltTemplates, testList, roomGrid, furniture, allRoomAdj, limit = 2) == 1) {
                finalClues.removeAt(idx)
            }
            idx--
        }

        return finalClues
    }

    private fun estimatePrunedDomainEntries(
        n: Int,
        templates: List<TemplateState>,
        cond: ClueCondition,
        roomGrid: Array<IntArray>,
        furniture: List<FurnitureItem>,
        allRoomAdj: Array<Array<Set<Int>>>
    ): Int {
        var pruned = 0
        when (cond) {
            is ClueCondition.InRoom,
            is ClueCondition.EitherRoom,
            is ClueCondition.InRow,
            is ClueCondition.InCol,
            is ClueCondition.OnBorder,
            is ClueCondition.NearFurniture,
            is ClueCondition.SameRowAsFurniture,
            is ClueCondition.SameColAsFurniture,
            is ClueCondition.AdjacentToRoom,
            is ClueCondition.InHalf -> {
                val p = unaryPerson(cond)
                for (t in templates) {
                    var dom = t.domains[p]
                    while (dom != 0) {
                        val r = Integer.numberOfTrailingZeros(dom)
                        dom = dom and (dom - 1)
                        if (!evalUnary(cond, r, t.colsByRow[r], n, roomGrid, furniture, allRoomAdj)) {
                            pruned++
                        }
                    }
                }
            }
            is ClueCondition.DiagonallyAdjacent,
            is ClueCondition.RelativeRow,
            is ClueCondition.RelativeCol -> {
                val (pA, pB) = binaryPersons(cond)
                for (t in templates) {
                    var validPairs = 0
                    var invalidPairs = 0
                    var domA = t.domains[pA]
                    while (domA != 0) {
                        val rA = Integer.numberOfTrailingZeros(domA)
                        domA = domA and (domA - 1)
                        var domB = t.domains[pB]
                        while (domB != 0) {
                            val rB = Integer.numberOfTrailingZeros(domB)
                            domB = domB and (domB - 1)
                            if (rA == rB) continue
                            if (evalBinary(cond, rA, t.colsByRow[rA], rB, t.colsByRow[rB])) validPairs++
                            else invalidPairs++
                        }
                    }
                    pruned += if (validPairs == 0) 50 else invalidPairs / maxOf(1, n - 1)
                }
            }
        }
        return pruned
    }

    private fun filterTemplatesWithClue(
        n: Int,
        templates: List<TemplateState>,
        cond: ClueCondition,
        roomGrid: Array<IntArray>,
        furniture: List<FurnitureItem>,
        allRoomAdj: Array<Array<Set<Int>>>
    ): List<TemplateState> {
        val result = ArrayList<TemplateState>(templates.size)
        for (t in templates) {
            val newDomains = t.domains.copyOf()
            when (cond) {
                is ClueCondition.InRoom,
                is ClueCondition.EitherRoom,
                is ClueCondition.InRow,
                is ClueCondition.InCol,
                is ClueCondition.OnBorder,
                is ClueCondition.NearFurniture,
                is ClueCondition.SameRowAsFurniture,
                is ClueCondition.SameColAsFurniture,
                is ClueCondition.AdjacentToRoom,
                is ClueCondition.InHalf -> {
                    val p = unaryPerson(cond)
                    var dom = newDomains[p]
                    var filtered = 0
                    while (dom != 0) {
                        val r = Integer.numberOfTrailingZeros(dom)
                        dom = dom and (dom - 1)
                        if (evalUnary(cond, r, t.colsByRow[r], n, roomGrid, furniture, allRoomAdj)) {
                            filtered = filtered or (1 shl r)
                        }
                    }
                    newDomains[p] = filtered
                }
                is ClueCondition.DiagonallyAdjacent,
                is ClueCondition.RelativeRow,
                is ClueCondition.RelativeCol -> {
                    val (pA, pB) = binaryPersons(cond)
                    var validA = 0
                    var validB = 0
                    var domA = newDomains[pA]
                    while (domA != 0) {
                        val rA = Integer.numberOfTrailingZeros(domA)
                        domA = domA and (domA - 1)
                        var domB = newDomains[pB]
                        while (domB != 0) {
                            val rB = Integer.numberOfTrailingZeros(domB)
                            domB = domB and (domB - 1)
                            if (rA != rB && evalBinary(cond, rA, t.colsByRow[rA], rB, t.colsByRow[rB])) {
                                validA = validA or (1 shl rA)
                                validB = validB or (1 shl rB)
                            }
                        }
                    }
                    newDomains[pA] = validA
                    newDomains[pB] = validB
                }
            }
            if (newDomains.all { it != 0 }) {
                result.add(TemplateState(t.colsByRow, t.victimRow, newDomains))
            }
        }
        return result
    }

    private fun countSolutions(
        n: Int,
        templates: List<TemplateState>,
        clues: List<CandidateClue>,
        roomGrid: Array<IntArray>,
        furniture: List<FurnitureItem>,
        allRoomAdj: Array<Array<Set<Int>>>,
        limit: Int
    ): Int {
        // Groepeer binaire aanwijzingen per persoon voor snelle check tijdens backtracking
        val binaryByPerson = Array(n) { mutableListOf<ClueCondition>() }
        for (c in clues) {
            val cond = c.condition
            if (cond is ClueCondition.DiagonallyAdjacent ||
                cond is ClueCondition.RelativeRow ||
                cond is ClueCondition.RelativeCol
            ) {
                val (a, b) = binaryPersons(cond)
                binaryByPerson[a].add(cond)
                binaryByPerson[b].add(cond)
            }
        }

        var total = 0
        for (t in templates) {
            val assignedRow = IntArray(n) { -1 }
            assignedRow[0] = t.victimRow
            val usedRowsMask = 1 shl t.victimRow

            // Controleer of binaire voorwaarden rondom p=0 al geschonden kunnen worden op vaste victimRow
            var ok = true
            for (cond in binaryByPerson[0]) {
                val (a, b) = binaryPersons(cond)
                val other = if (a == 0) b else a
                var domOther = t.domains[other]
                var valid = false
                while (domOther != 0) {
                    val rOther = Integer.numberOfTrailingZeros(domOther)
                    domOther = domOther and (domOther - 1)
                    val pass = if (a == 0) {
                        evalBinary(cond, t.victimRow, t.colsByRow[t.victimRow], rOther, t.colsByRow[rOther])
                    } else {
                        evalBinary(cond, rOther, t.colsByRow[rOther], t.victimRow, t.colsByRow[t.victimRow])
                    }
                    if (pass) {
                        valid = true
                        break
                    }
                }
                if (!valid) {
                    ok = false
                    break
                }
            }
            if (!ok) continue

            fun dfs(assignedCount: Int, usedMask: Int) {
                if (total >= limit) return
                if (assignedCount == n) {
                    total++
                    return
                }
                // MRV: kies onopgeloste persoon met kleinste beschikbare domein
                var bestP = -1
                var bestCount = Int.MAX_VALUE
                var bestMask = 0
                for (p in 1 until n) {
                    if (assignedRow[p] != -1) continue
                    val avail = t.domains[p] and usedMask.inv()
                    val cnt = Integer.bitCount(avail)
                    if (cnt == 0) return
                    if (cnt < bestCount) {
                        bestCount = cnt
                        bestP = p
                        bestMask = avail
                        if (cnt == 1) break
                    }
                }

                var m = bestMask
                while (m != 0) {
                    val r = Integer.numberOfTrailingZeros(m)
                    m = m and (m - 1)
                    assignedRow[bestP] = r

                    var binaryOk = true
                    for (cond in binaryByPerson[bestP]) {
                        val (a, b) = binaryPersons(cond)
                        val rA = assignedRow[a]
                        val rB = assignedRow[b]
                        if (rA != -1 && rB != -1) {
                            if (!evalBinary(cond, rA, t.colsByRow[rA], rB, t.colsByRow[rB])) {
                                binaryOk = false
                                break
                            }
                        }
                    }

                    if (binaryOk) {
                        dfs(assignedCount + 1, usedMask or (1 shl r))
                    }
                    assignedRow[bestP] = -1
                    if (total >= limit) return
                }
            }

            dfs(1, usedRowsMask)
            if (total >= limit) return total
        }
        return total
    }

    private fun unaryPerson(cond: ClueCondition): Int = when (cond) {
        is ClueCondition.InRoom -> cond.personIdx
        is ClueCondition.EitherRoom -> cond.personIdx
        is ClueCondition.InRow -> cond.personIdx
        is ClueCondition.InCol -> cond.personIdx
        is ClueCondition.OnBorder -> cond.personIdx
        is ClueCondition.NearFurniture -> cond.personIdx
        is ClueCondition.SameRowAsFurniture -> cond.personIdx
        is ClueCondition.SameColAsFurniture -> cond.personIdx
        is ClueCondition.AdjacentToRoom -> cond.personIdx
        is ClueCondition.InHalf -> cond.personIdx
        else -> error("Not unary")
    }

    private fun binaryPersons(cond: ClueCondition): Pair<Int, Int> = when (cond) {
        is ClueCondition.DiagonallyAdjacent -> cond.personA to cond.personB
        is ClueCondition.RelativeRow -> cond.personA to cond.personB
        is ClueCondition.RelativeCol -> cond.personA to cond.personB
        else -> error("Not binary")
    }

    fun evaluatePuzzleSolution(puzzle: PuzzleDefinition): Boolean {
        val n = puzzle.gridSize
        val roomGrid = Array(n) { r -> IntArray(n) { c -> puzzle.roomGrid[r][c] } }
        val allRoomAdj = computeRoomAdjacency(n, roomGrid)
        for (clue in puzzle.clues) {
            val cond = clue.condition
            when (cond) {
                is ClueCondition.DiagonallyAdjacent,
                is ClueCondition.RelativeRow,
                is ClueCondition.RelativeCol -> {
                    val (a, b) = binaryPersons(cond)
                    val pA = puzzle.solutionByPerson[a]
                    val pB = puzzle.solutionByPerson[b]
                    if (!evalBinary(cond, pA.row, pA.col, pB.row, pB.col)) return false
                }
                else -> {
                    val p = unaryPerson(cond)
                    val pos = puzzle.solutionByPerson[p]
                    if (!evalUnary(cond, pos.row, pos.col, n, roomGrid, puzzle.furniture, allRoomAdj)) return false
                }
            }
        }
        return true
    }

    /**
     * Onafhankelijke backtracking-oplosser die vanaf nul alle geldige oplossingen telt
     * (zonder puzzle.solutionByPerson te gebruiken) om 100% unieke oplosbaarheid te bewijzen.
     */
    fun countValidSolutions(puzzle: PuzzleDefinition, limit: Int = 2): Int {
        val n = puzzle.gridSize
        val roomGrid = Array(n) { r -> IntArray(n) { c -> puzzle.roomGrid[r][c] } }
        val allRoomAdj = computeRoomAdjacency(n, roomGrid)
        val furnMask = Array(n) { BooleanArray(n) }
        puzzle.furniture.forEach { furnMask[it.cell.row][it.cell.col] = true }

        val unaryByPerson = Array(n) { mutableListOf<ClueCondition>() }
        val binaryByPerson = Array(n) { mutableListOf<ClueCondition>() }
        for (clue in puzzle.clues) {
            val cond = clue.condition
            when (cond) {
                is ClueCondition.DiagonallyAdjacent,
                is ClueCondition.RelativeRow,
                is ClueCondition.RelativeCol -> {
                    val (a, b) = binaryPersons(cond)
                    binaryByPerson[a].add(cond)
                    binaryByPerson[b].add(cond)
                }
                else -> unaryByPerson[unaryPerson(cond)].add(cond)
            }
        }

        // Bepaal alle mogelijke geldige cellen per persoon
        val domainCells = Array(n) { p ->
            val valid = mutableListOf<CellCoord>()
            for (r in 0 until n) {
                for (c in 0 until n) {
                    if (furnMask[r][c]) continue
                    if (unaryByPerson[p].all { evalUnary(it, r, c, n, roomGrid, puzzle.furniture, allRoomAdj) }) {
                        valid.add(CellCoord(r, c))
                    }
                }
            }
            valid
        }
        if (domainCells.any { it.isEmpty() }) return 0

        val placed = arrayOfNulls<CellCoord>(n)
        var found = 0

        fun dfs(assignedCount: Int, usedRows: Int, usedCols: Int, usedRooms: Int) {
            if (found >= limit) return
            if (assignedCount == n) {
                val victim = placed[0] ?: return
                var diagCount = 0
                for (p in 1 until n) {
                    val c = placed[p] ?: return
                    if (abs(c.row - victim.row) == 1 && abs(c.col - victim.col) == 1) {
                        diagCount++
                    }
                }
                if (diagCount == 1) found++
                return
            }

            // MRV: kies persoon met minste overblijvende vrije cellen
            var bestP = -1
            var bestOptions: List<CellCoord>? = null
            var bestCount = Int.MAX_VALUE
            for (p in 0 until n) {
                if (placed[p] != null) continue
                val opts = domainCells[p].filter { cell ->
                    (usedRows and (1 shl cell.row)) == 0 &&
                        (usedCols and (1 shl cell.col)) == 0 &&
                        (usedRooms and (1 shl roomGrid[cell.row][cell.col])) == 0
                }
                if (opts.isEmpty()) return
                if (opts.size < bestCount) {
                    bestCount = opts.size
                    bestP = p
                    bestOptions = opts
                    if (bestCount == 1) break
                }
            }

            val options = bestOptions ?: return
            for (cell in options) {
                placed[bestP] = cell
                var binaryOk = true
                for (cond in binaryByPerson[bestP]) {
                    val (a, b) = binaryPersons(cond)
                    val cA = placed[a]
                    val cB = placed[b]
                    if (cA != null && cB != null && !evalBinary(cond, cA.row, cA.col, cB.row, cB.col)) {
                        binaryOk = false
                        break
                    }
                }
                if (binaryOk) {
                    dfs(
                        assignedCount + 1,
                        usedRows or (1 shl cell.row),
                        usedCols or (1 shl cell.col),
                        usedRooms or (1 shl roomGrid[cell.row][cell.col])
                    )
                }
                placed[bestP] = null
                if (found >= limit) return
            }
        }

        dfs(0, 0, 0, 0)
        return found
    }

    private fun evalUnary(
        cond: ClueCondition,
        r: Int,
        c: Int,
        n: Int,
        roomGrid: Array<IntArray>,
        furniture: List<FurnitureItem>,
        allRoomAdj: Array<Array<Set<Int>>>
    ): Boolean = when (cond) {
        is ClueCondition.InRoom -> {
            val match = roomGrid[r][c] == cond.roomId
            if (cond.negated) !match else match
        }
        is ClueCondition.EitherRoom -> {
            val rm = roomGrid[r][c]
            rm == cond.roomIdA || rm == cond.roomIdB
        }
        is ClueCondition.InRow -> {
            val match = r == cond.row
            if (cond.negated) !match else match
        }
        is ClueCondition.InCol -> {
            val match = c == cond.col
            if (cond.negated) !match else match
        }
        is ClueCondition.OnBorder -> {
            val onBorder = r == 0 || r == n - 1 || c == 0 || c == n - 1
            if (cond.negated) !onBorder else onBorder
        }
        is ClueCondition.NearFurniture -> {
            val f = furniture[cond.furnitureId]
            val near = abs(r - f.cell.row) + abs(c - f.cell.col) == 1
            if (cond.negated) !near else near
        }
        is ClueCondition.SameRowAsFurniture -> {
            furniture[cond.furnitureId].cell.row == r
        }
        is ClueCondition.SameColAsFurniture -> {
            furniture[cond.furnitureId].cell.col == c
        }
        is ClueCondition.AdjacentToRoom -> {
            roomGrid[r][c] != cond.roomId && cond.roomId in allRoomAdj[r][c]
        }
        is ClueCondition.InHalf -> {
            val mid = n / 2
            if (cond.topHalf) r < mid else r >= mid
        }
        else -> true
    }

    private fun evalBinary(
        cond: ClueCondition,
        rA: Int,
        cA: Int,
        rB: Int,
        cB: Int
    ): Boolean = when (cond) {
        is ClueCondition.DiagonallyAdjacent -> {
            val diag = abs(rA - rB) == 1 && abs(cA - cB) == 1
            if (cond.negated) !diag else diag
        }
        is ClueCondition.RelativeRow -> {
            if (cond.exactStepAbove) rB - rA == 1 else rA < rB
        }
        is ClueCondition.RelativeCol -> {
            if (cond.exactStepLeft) cB - cA == 1 else cA < cB
        }
        else -> true
    }
}
