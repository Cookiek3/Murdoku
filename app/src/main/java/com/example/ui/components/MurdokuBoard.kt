package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CellCoord
import com.example.model.CellMark
import com.example.model.PuzzleDefinition
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoomPaletteDark
import com.example.ui.theme.RoomPaletteLight
import com.example.ui.theme.SuspectBadgeColors
import com.example.ui.theme.SuspectBadgeColorsDark

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MurdokuBoard(
    puzzle: PuzzleDefinition,
    gridMarks: List<List<CellMark>>,
    conflictCells: Set<CellCoord>,
    darkTheme: Boolean = isSystemInDarkTheme(),
    onCellTap: (Int, Int) -> Unit,
    onCellLongPress: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val n = puzzle.gridSize
    val roomPalette = if (darkTheme) RoomPaletteDark else RoomPaletteLight
    val suspectColors = if (darkTheme) SuspectBadgeColorsDark else SuspectBadgeColors
    val wallColor = MaterialTheme.colorScheme.onBackground.copy(alpha = if (darkTheme) 0.85f else 0.95f)
    val thinGridColor = MaterialTheme.colorScheme.outline.copy(alpha = if (darkTheme) 0.42f else 0.50f)
    val conflictOverlay = MaterialTheme.colorScheme.error.copy(alpha = 0.26f)

    // Bepaal het beste label-vakje voor elke kamer (bij voorkeur een vakje zonder meubel als dat kan)
    val roomLabelCells = remember(puzzle.puzzleNumber, puzzle.roomGrid, puzzle.furniture) {
        val map = mutableMapOf<Pair<Int, Int>, String>()
        val cellsByRoom = mutableMapOf<Int, MutableList<Pair<Int, Int>>>()
        for (r in 0 until n) {
            for (c in 0 until n) {
                val rm = puzzle.roomAt(r, c)
                cellsByRoom.getOrPut(rm) { mutableListOf() }.add(r to c)
            }
        }
        cellsByRoom.forEach { (rm, cells) ->
            val preferred = cells.firstOrNull { (r, c) -> puzzle.furnitureAt(r, c) == null } ?: cells.first()
            map[preferred] = puzzle.rooms[rm].name
        }
        map
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 12.dp, top = 10.dp, bottom = 12.dp)
        ) {
            val coordStrip = 20.dp
            val maxBoardWidth = (maxWidth - coordStrip).coerceAtMost(460.dp)

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Kolomletters A..H
                Row(
                    modifier = Modifier
                        .padding(start = coordStrip)
                        .width(maxBoardWidth),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (c in 0 until n) {
                        Text(
                            text = ('A' + c).toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Rijnummers 1..N
                    Column(
                        modifier = Modifier
                            .width(coordStrip)
                            .height(maxBoardWidth),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        for (r in 0 until n) {
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (r + 1).toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Het N×N plattegrond-raster
                    Box(
                        modifier = Modifier
                            .size(maxBoardWidth)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            for (r in 0 until n) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    for (c in 0 until n) {
                                        val roomId = puzzle.roomAt(r, c)
                                        val roomName = puzzle.rooms[roomId].name
                                        val roomLabel = roomLabelCells[r to c]
                                        val furn = puzzle.furnitureAt(r, c)
                                        val mark = gridMarks.getOrNull(r)?.getOrNull(c) ?: CellMark.Empty
                                        val isConflict = CellCoord(r, c) in conflictCells
                                        val baseBg = roomPalette[roomId % roomPalette.size]
                                        val cellDesc = buildCellAccessibilityDescription(r, c, roomName, furn?.type?.shortLabelNl, mark, puzzle)

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .background(if (isConflict) conflictOverlay else baseBg)
                                                .testTag("grid_cell_${r}_${c}")
                                                .semantics { contentDescription = cellDesc }
                                                .combinedClickable(
                                                    onClick = { onCellTap(r, c) },
                                                    onLongClick = { onCellLongPress(r, c) }
                                                )
                                        ) {
                                            // Kamernaam linksboven in subtiel labeltje
                                            if (roomLabel != null) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopStart)
                                                        .padding(2.dp)
                                                        .background(
                                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                                            shape = RoundedCornerShape(3.dp)
                                                        )
                                                        .padding(horizontal = 3.dp, vertical = 0.5.dp)
                                                ) {
                                                    Text(
                                                        text = roomLabel,
                                                        fontSize = if (n <= 6) 8.sp else 6.5.sp,
                                                        lineHeight = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }

                                            // Cel-inhoud (Rijk meubel, Portret-avatar + Naam, Kruisje of Notities)
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(
                                                        top = if (roomLabel != null) 11.dp else 2.dp,
                                                        start = 2.dp,
                                                        end = 2.dp,
                                                        bottom = 2.dp
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (furn != null) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center
                                                    ) {
                                                        FurnitureGraphic(
                                                            type = furn.type,
                                                            darkTheme = darkTheme,
                                                            size = when {
                                                                n <= 5 -> 33.dp
                                                                n == 6 -> 28.dp
                                                                n == 7 -> 23.dp
                                                                else -> 20.dp
                                                            }
                                                        )
                                                        Text(
                                                            text = furn.type.shortLabelNl,
                                                            fontSize = if (n <= 6) 7.5.sp else 6.sp,
                                                            lineHeight = 8.5.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                } else {
                                                    when (mark) {
                                                        CellMark.Empty -> Unit
                                                        CellMark.CrossedOut -> {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Close,
                                                                contentDescription = "Uitgesloten",
                                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                                                modifier = Modifier.size(if (n <= 6) 19.dp else 15.dp)
                                                            )
                                                        }
                                                        is CellMark.PlacedPerson -> {
                                                            val person = puzzle.persons[mark.personIndex]
                                                            val badgeColor = if (isConflict) {
                                                                MaterialTheme.colorScheme.error
                                                            } else {
                                                                suspectColors[person.colorIndex % suspectColors.size]
                                                            }
                                                            Column(
                                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                                verticalArrangement = Arrangement.Center
                                                            ) {
                                                                PersonPortraitAvatar(
                                                                    avatarId = person.avatarId,
                                                                    gender = person.gender,
                                                                    ringColor = badgeColor,
                                                                    isVictim = person.isVictim,
                                                                    darkTheme = darkTheme,
                                                                    size = when {
                                                                        n <= 5 -> 30.dp
                                                                        n == 6 -> 26.dp
                                                                        n == 7 -> 22.dp
                                                                        else -> 19.dp
                                                                    }
                                                                )
                                                                Text(
                                                                    text = if (person.isVictim) "Slacht." else person.name,
                                                                    fontSize = if (n <= 6) 8.sp else 6.5.sp,
                                                                    lineHeight = 9.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = MaterialTheme.colorScheme.onBackground,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                        }
                                                        is CellMark.PencilNotes -> {
                                                            val sorted = mark.candidateIndices.sorted()
                                                            val colsPerRow = if (n <= 6) 3 else 4
                                                            Column(
                                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                                verticalArrangement = Arrangement.Center
                                                            ) {
                                                                sorted.chunked(colsPerRow).forEach { rowNotes ->
                                                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                                        rowNotes.forEach { pIdx ->
                                                                            val p = puzzle.persons[pIdx]
                                                                            Text(
                                                                                text = p.initial,
                                                                                fontFamily = JetBrainsMonoFamily,
                                                                                fontWeight = FontWeight.Bold,
                                                                                fontSize = if (n <= 6) 9.sp else 7.5.sp,
                                                                                lineHeight = 10.sp,
                                                                                color = suspectColors[p.colorIndex % suspectColors.size]
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Overlay voor dunne cel-lijnen en dikke kamermuren
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cellW = size.width / n
                            val cellH = size.height / n
                            val thinPx = 0.8.dp.toPx()
                            val thickPx = 2.6.dp.toPx()

                            for (i in 1 until n) {
                                drawLine(
                                    color = thinGridColor,
                                    start = Offset(i * cellW, 0f),
                                    end = Offset(i * cellW, size.height),
                                    strokeWidth = thinPx
                                )
                                drawLine(
                                    color = thinGridColor,
                                    start = Offset(0f, i * cellH),
                                    end = Offset(size.width, i * cellH),
                                    strokeWidth = thinPx
                                )
                            }

                            for (r in 0 until n) {
                                for (c in 0 until n) {
                                    val rm = puzzle.roomAt(r, c)
                                    val x0 = c * cellW
                                    val y0 = r * cellH
                                    val x1 = (c + 1) * cellW
                                    val y1 = (r + 1) * cellH

                                    if (r == 0 || puzzle.roomAt(r - 1, c) != rm) {
                                        drawLine(wallColor, Offset(x0, y0), Offset(x1, y0), thickPx, StrokeCap.Square)
                                    }
                                    if (r == n - 1 || puzzle.roomAt(r + 1, c) != rm) {
                                        drawLine(wallColor, Offset(x0, y1), Offset(x1, y1), thickPx, StrokeCap.Square)
                                    }
                                    if (c == 0 || puzzle.roomAt(r, c - 1) != rm) {
                                        drawLine(wallColor, Offset(x0, y0), Offset(x0, y1), thickPx, StrokeCap.Square)
                                    }
                                    if (c == n - 1 || puzzle.roomAt(r, c + 1) != rm) {
                                        drawLine(wallColor, Offset(x1, y0), Offset(x1, y1), thickPx, StrokeCap.Square)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildCellAccessibilityDescription(
    row: Int,
    col: Int,
    roomName: String,
    furnitureName: String?,
    mark: CellMark,
    puzzle: PuzzleDefinition
): String {
    val coord = CellCoord(row, col).toCoordLabel()
    val content = when {
        furnitureName != null -> "bevat $furnitureName"
        mark is CellMark.PlacedPerson -> "geplaatst: ${puzzle.persons[mark.personIndex].name}"
        mark is CellMark.CrossedOut -> "gemarkeerd met kruisje"
        mark is CellMark.PencilNotes -> "notities: ${mark.candidateIndices.joinToString { puzzle.persons[it].name }}"
        else -> "leeg"
    }
    return "Vakje $coord in $roomName, $content"
}
