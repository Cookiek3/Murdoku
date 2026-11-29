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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CellCoord
import com.example.model.CellMark
import com.example.model.FurnitureType
import com.example.model.PuzzleDefinition
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoomPaletteDark
import com.example.ui.theme.RoomPaletteLight
import com.example.ui.theme.SuspectBadgeColors
import com.example.ui.theme.SuspectBadgeColorsDark
import java.util.Locale
import kotlin.math.roundToInt

enum class RoomFloorStyle {
    PARQUET_WOOD,
    MARBLE_CHECKER,
    STONE_TILE,
    CONSERVATORY_MOSAIC,
    PLUSH_CARPET
}

fun floorStyleForRoom(roomName: String, roomId: Int): RoomFloorStyle {
    return when (roomName.lowercase()) {
        "bibliotheek", "studeerkamer", "werkkamer", "archief", "muziekkamer" -> RoomFloorStyle.PARQUET_WOOD
        "hal", "galerij", "salon" -> RoomFloorStyle.MARBLE_CHECKER
        "keuken", "eetkamer", "wijnkelder" -> RoomFloorStyle.STONE_TILE
        "serre", "wintertuin", "balkon" -> RoomFloorStyle.CONSERVATORY_MOSAIC
        "biljartkamer", "logeerkamer" -> RoomFloorStyle.PLUSH_CARPET
        else -> RoomFloorStyle.entries[roomId % RoomFloorStyle.entries.size]
    }
}

private data class RoomBannerPlacement(
    val label: String,
    val row: Int,
    val startCol: Int,
    val endCol: Int,
    val centerColFraction: Float,
    val spanCols: Int
)

private fun shortTokenName(fullName: String): String {
    return if (fullName.length <= 9) fullName else fullName.substringBefore(" ")
}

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

    val wallInk = Color(0xFF1A1714)
    val wallTrim = Color(0xFF3F3830)
    val thinGridColor = Color(0x421D1A16)
    val conflictOverlay = MaterialTheme.colorScheme.error.copy(alpha = 0.28f)
    val boardCardBg = if (darkTheme) Color(0xFF221F1B) else Color(0xFFFFFCF6)

    // Zoek per kamer de langste aaneengesloten strook op de onderste rij voor de Murdoku kamernaam-pil
    val roomBanners = remember(puzzle.puzzleNumber, puzzle.roomGrid, puzzle.rooms) {
        val cellsByRoom = mutableMapOf<Int, MutableList<Pair<Int, Int>>>()
        for (r in 0 until n) {
            for (c in 0 until n) {
                cellsByRoom.getOrPut(puzzle.roomAt(r, c)) { mutableListOf() }.add(r to c)
            }
        }
        cellsByRoom.entries.sortedBy { it.key }.map { (rm, cells) ->
            val maxRow = cells.maxOf { it.first }
            val cols = cells.filter { it.first == maxRow }.map { it.second }.sorted()
            var bestStart = cols.first()
            var bestEnd = cols.first()
            var curStart = cols.first()
            var curEnd = cols.first()
            for (idx in 1 until cols.size) {
                if (cols[idx] == curEnd + 1) {
                    curEnd = cols[idx]
                } else {
                    if (curEnd - curStart > bestEnd - bestStart) {
                        bestStart = curStart
                        bestEnd = curEnd
                    }
                    curStart = cols[idx]
                    curEnd = cols[idx]
                }
            }
            if (curEnd - curStart > bestEnd - bestStart) {
                bestStart = curStart
                bestEnd = curEnd
            }
            RoomBannerPlacement(
                label = puzzle.rooms[rm].name.uppercase(Locale("nl", "NL")),
                row = maxRow,
                startCol = bestStart,
                endCol = bestEnd,
                centerColFraction = (bestStart + bestEnd + 1) / 2f,
                spanCols = (bestEnd - bestStart + 1)
            )
        }
    }

    val bannerBottomCells = remember(roomBanners) {
        buildSet {
            roomBanners.forEach { b ->
                for (c in b.startCol..b.endCol) add(b.row to c)
            }
        }
    }

    val roomFloorStyles = remember(puzzle.puzzleNumber, puzzle.rooms) {
        puzzle.rooms.mapIndexed { idx, room -> floorStyleForRoom(room.name, idx) }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = boardCardBg,
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 10.dp, top = 8.dp, bottom = 12.dp)
        ) {
            val coordStrip = 19.dp
            val wallInset = 5.dp
            val maxOuterWidth = (maxWidth - coordStrip).coerceAtMost(470.dp)
            val innerGridSize = maxOuterWidth - (wallInset * 2)

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Kolomletters A..H exact uitgelijnd boven het raster
                Row(
                    modifier = Modifier
                        .padding(start = coordStrip + wallInset, end = wallInset)
                        .width(innerGridSize),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (c in 0 until n) {
                        Text(
                            text = ('A' + c).toString(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Rijnummers 1..N exact uitgelijnd naast het raster
                    Column(
                        modifier = Modifier
                            .width(coordStrip)
                            .padding(vertical = wallInset)
                            .height(innerGridSize),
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
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Plattegrond met subtiele randmarge zodat buitenramen en kamernaam-pillen nooit afgeknipt worden
                    Box(modifier = Modifier.size(maxOuterWidth)) {
                        // 1) Kamervloeren binnen het N×N raster
                        Canvas(
                            modifier = Modifier
                                .padding(wallInset)
                                .fillMaxSize()
                        ) {
                            val cellW = size.width / n
                            val cellH = size.height / n

                            for (r in 0 until n) {
                                for (c in 0 until n) {
                                    val roomId = puzzle.roomAt(r, c)
                                    val baseBg = roomPalette[roomId % roomPalette.size]
                                    val floorStyle = roomFloorStyles[roomId]
                                    val isConflict = CellCoord(r, c) in conflictCells
                                    val x0 = c * cellW
                                    val y0 = r * cellH

                                    val hasTopWall = r == 0 || puzzle.roomAt(r - 1, c) != roomId
                                    val hasBottomWall = r == n - 1 || puzzle.roomAt(r + 1, c) != roomId
                                    val hasLeftWall = c == 0 || puzzle.roomAt(r, c - 1) != roomId
                                    val hasRightWall = c == n - 1 || puzzle.roomAt(r, c + 1) != roomId

                                    drawCleanMurdokuFloorCell(
                                        x0 = x0,
                                        y0 = y0,
                                        cellW = cellW,
                                        cellH = cellH,
                                        row = r,
                                        col = c,
                                        baseColor = baseBg,
                                        style = floorStyle,
                                        darkTheme = darkTheme,
                                        hasTopWall = hasTopWall,
                                        hasBottomWall = hasBottomWall,
                                        hasLeftWall = hasLeftWall,
                                        hasRightWall = hasRightWall
                                    )

                                    // Subtiele warme sfeer-belichting op de vloer rond lichtgevende meubels
                                    val furnType = puzzle.furnitureAt(r, c)?.type
                                    if (furnType == FurnitureType.OPEN_HAARD ||
                                        furnType == FurnitureType.KROONLUCHTER ||
                                        furnType == FurnitureType.BUREAU
                                    ) {
                                        val cx = x0 + cellW * 0.5f
                                        val cy = y0 + cellH * 0.5f
                                        drawCircle(
                                            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                                                colors = listOf(
                                                    Color(0xFFFFE082).copy(alpha = 0.22f),
                                                    Color.Transparent
                                                ),
                                                center = Offset(cx, cy),
                                                radius = cellW * 0.78f
                                            ),
                                            radius = cellW * 0.78f,
                                            center = Offset(cx, cy)
                                        )
                                    }

                                    if (isConflict) {
                                        drawRect(
                                            color = conflictOverlay,
                                            topLeft = Offset(x0, y0),
                                            size = Size(cellW, cellH)
                                        )
                                    }
                                }
                            }
                        }

                        // 2) Interactieve cellen: grote 2.5D meubel-illustraties (zonder tekstlabel!), Polaroids, kruisjes & notities
                        Column(
                            modifier = Modifier
                                .padding(wallInset)
                                .fillMaxSize()
                        ) {
                            for (r in 0 until n) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    for (c in 0 until n) {
                                        val roomId = puzzle.roomAt(r, c)
                                        val roomName = puzzle.rooms[roomId].name
                                        val furn = puzzle.furnitureAt(r, c)
                                        val mark = gridMarks.getOrNull(r)?.getOrNull(c) ?: CellMark.Empty
                                        val isConflict = CellCoord(r, c) in conflictCells
                                        val cellDesc = buildCellAccessibilityDescription(
                                            r,
                                            c,
                                            roomName,
                                            furn?.type?.shortLabelNl,
                                            mark,
                                            puzzle
                                        )

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .testTag("grid_cell_${r}_${c}")
                                                .semantics { contentDescription = cellDesc }
                                                .combinedClickable(
                                                    onClick = { onCellTap(r, c) },
                                                    onLongClick = { onCellLongPress(r, c) }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (furn != null) {
                                                val labelOnTop = (r to c) in bannerBottomCells
                                                val furnSize = when {
                                                    n <= 5 -> 39.dp
                                                    n == 6 -> 33.dp
                                                    n == 7 -> 27.dp
                                                    else -> 22.dp
                                                }
                                                Box(
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    FurnitureGraphic(
                                                        type = furn.type,
                                                        darkTheme = darkTheme,
                                                        size = furnSize,
                                                        modifier = Modifier.padding(
                                                            top = if (labelOnTop) 9.dp else 0.dp,
                                                            bottom = if (labelOnTop) 0.dp else 9.dp
                                                        )
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .align(if (labelOnTop) Alignment.TopCenter else Alignment.BottomCenter)
                                                            .padding(
                                                                top = if (labelOnTop) 2.dp else 0.dp,
                                                                bottom = if (labelOnTop) 0.dp else 2.dp,
                                                                start = 2.dp,
                                                                end = 2.dp
                                                            )
                                                            .background(
                                                                color = Color(0xEBFFFDF7),
                                                                shape = RoundedCornerShape(4.dp)
                                                            )
                                                            .border(
                                                                width = 0.6.dp,
                                                                color = Color(0x551A1714),
                                                                shape = RoundedCornerShape(4.dp)
                                                            )
                                                            .padding(horizontal = 3.dp, vertical = 0.5.dp)
                                                    ) {
                                                        Text(
                                                            text = furn.type.shortLabelNl,
                                                            fontSize = when {
                                                                n <= 5 -> 7.2.sp
                                                                n == 6 -> 6.4.sp
                                                                n == 7 -> 5.7.sp
                                                                else -> 5.0.sp
                                                            },
                                                            lineHeight = 8.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = Color(0xFF1E1A16),
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            } else {
                                                when (mark) {
                                                    CellMark.Empty -> Unit
                                                    CellMark.CrossedOut -> {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(if (n <= 6) 24.dp else 18.dp)
                                                                .clip(CircleShape)
                                                                .background(Color(0xB8FFFDF8)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Close,
                                                                contentDescription = "Uitgesloten",
                                                                tint = Color(0xFF2B2722),
                                                                modifier = Modifier.size(if (n <= 6) 17.dp else 13.dp)
                                                            )
                                                        }
                                                    }

                                                    is CellMark.PlacedPerson -> {
                                                        val person = puzzle.persons[mark.personIndex]
                                                        val badgeColor = if (isConflict) {
                                                            MaterialTheme.colorScheme.error
                                                        } else {
                                                            suspectColors[person.colorIndex % suspectColors.size]
                                                        }
                                                        val tilt = if (mark.personIndex % 2 == 0) -3.5f else 3.5f
                                                        Box(contentAlignment = Alignment.BottomCenter) {
                                                            Canvas(
                                                                modifier = Modifier
                                                                    .width(if (n <= 6) 36.dp else 26.dp)
                                                                    .height(5.dp)
                                                            ) {
                                                                drawOval(
                                                                    color = Color(0x40000000),
                                                                    topLeft = Offset(0f, 1.dp.toPx()),
                                                                    size = Size(size.width, size.height)
                                                                )
                                                            }
                                                            PolaroidPortraitToken(
                                                                name = shortTokenName(person.name),
                                                                avatarId = person.avatarId,
                                                                gender = person.gender,
                                                                accentColor = badgeColor,
                                                                isVictim = person.isVictim,
                                                                darkTheme = darkTheme,
                                                                tiltDegrees = tilt,
                                                                avatarSize = when {
                                                                    n <= 5 -> 30.dp
                                                                    n == 6 -> 25.dp
                                                                    n == 7 -> 21.dp
                                                                    else -> 17.dp
                                                                },
                                                                modifier = Modifier.width(
                                                                    when {
                                                                        n <= 5 -> 42.dp
                                                                        n == 6 -> 36.dp
                                                                        n == 7 -> 30.dp
                                                                        else -> 25.dp
                                                                    }
                                                                )
                                                            )
                                                        }
                                                    }

                                                    is CellMark.PencilNotes -> {
                                                        val sorted = mark.candidateIndices.sorted()
                                                        val colsPerRow = if (n <= 6) 3 else 4
                                                        Box(
                                                            modifier = Modifier
                                                                .background(
                                                                    color = Color(0xEBFFFDF8),
                                                                    shape = RoundedCornerShape(6.dp)
                                                                )
                                                                .padding(horizontal = 3.dp, vertical = 1.dp)
                                                        ) {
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
                                                                                color = SuspectBadgeColors[p.colorIndex % SuspectBadgeColors.size]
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

                        // 3) Voorgrondlaag: strakke architecturale lijnen, muren en onafgekapte Murdoku-buitenramen
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val pad = wallInset.toPx()
                            val gridW = size.width - pad * 2f
                            val gridH = size.height - pad * 2f
                            val cellW = gridW / n
                            val cellH = gridH / n
                            val thinPx = 0.9.dp.toPx()
                            val wallPx = 3.5.dp.toPx()
                            val trimPx = 0.9.dp.toPx()

                            for (i in 1 until n) {
                                drawLine(
                                    color = thinGridColor,
                                    start = Offset(pad + i * cellW, pad),
                                    end = Offset(pad + i * cellW, pad + gridH),
                                    strokeWidth = thinPx
                                )
                                drawLine(
                                    color = thinGridColor,
                                    start = Offset(pad, pad + i * cellH),
                                    end = Offset(pad + gridW, pad + i * cellH),
                                    strokeWidth = thinPx
                                )
                            }

                            // Dikke zwarte kamermuren + lichte binnentrim
                            for (pass in 0..1) {
                                for (r in 0 until n) {
                                    for (c in 0 until n) {
                                        val rm = puzzle.roomAt(r, c)
                                        val x0 = pad + c * cellW
                                        val y0 = pad + r * cellH
                                        val x1 = pad + (c + 1) * cellW
                                        val y1 = pad + (r + 1) * cellH

                                        val topWall = r == 0 || puzzle.roomAt(r - 1, c) != rm
                                        val bottomWall = r == n - 1 || puzzle.roomAt(r + 1, c) != rm
                                        val leftWall = c == 0 || puzzle.roomAt(r, c - 1) != rm
                                        val rightWall = c == n - 1 || puzzle.roomAt(r, c + 1) != rm

                                        if (pass == 0) {
                                            if (topWall) drawLine(wallInk, Offset(x0, y0), Offset(x1, y0), wallPx, StrokeCap.Square)
                                            if (bottomWall) drawLine(wallInk, Offset(x0, y1), Offset(x1, y1), wallPx, StrokeCap.Square)
                                            if (leftWall) drawLine(wallInk, Offset(x0, y0), Offset(x0, y1), wallPx, StrokeCap.Square)
                                            if (rightWall) drawLine(wallInk, Offset(x1, y0), Offset(x1, y1), wallPx, StrokeCap.Square)
                                        } else {
                                            if (topWall) drawLine(wallTrim, Offset(x0, y0), Offset(x1, y0), trimPx, StrokeCap.Round)
                                            if (bottomWall) drawLine(wallTrim, Offset(x0, y1), Offset(x1, y1), trimPx, StrokeCap.Round)
                                            if (leftWall) drawLine(wallTrim, Offset(x0, y0), Offset(x0, y1), trimPx, StrokeCap.Round)
                                            if (rightWall) drawLine(wallTrim, Offset(x1, y0), Offset(x1, y1), trimPx, StrokeCap.Round)
                                        }
                                    }
                                }
                            }

                            // Heldere Murdoku dubbele raamkozijnen duidelijk zichtbaar bovenop de buitenmuren
                            val winGlass = Color(0xFFFFFFFF)
                            val winFrame = wallInk
                            val winThickness = 5.4.dp.toPx()
                            val seed = puzzle.puzzleNumber

                            for (i in 0 until n) {
                                if ((i + seed) % 3 == 1) {
                                    drawWallWindowCapsule(
                                        cx = pad + (i + 0.5f) * cellW,
                                        cy = pad,
                                        length = cellW * 0.62f,
                                        thickness = winThickness,
                                        horizontal = true,
                                        glassColor = winGlass,
                                        frameColor = winFrame
                                    )
                                }
                                if ((i + seed * 2) % 3 == 0) {
                                    drawWallWindowCapsule(
                                        cx = pad,
                                        cy = pad + (i + 0.5f) * cellH,
                                        length = cellH * 0.62f,
                                        thickness = winThickness,
                                        horizontal = false,
                                        glassColor = winGlass,
                                        frameColor = winFrame
                                    )
                                }
                                if ((i + seed) % 3 == 2) {
                                    drawWallWindowCapsule(
                                        cx = pad + gridW,
                                        cy = pad + (i + 0.5f) * cellH,
                                        length = cellH * 0.62f,
                                        thickness = winThickness,
                                        horizontal = false,
                                        glassColor = winGlass,
                                        frameColor = winFrame
                                    )
                                }
                            }
                        }

                        // 4) Kamernaam-pillen exact gecentreerd op de onderrand van elke kamer (zoals in het boek!)
                        Layout(
                            modifier = Modifier
                                .padding(wallInset)
                                .fillMaxSize(),
                            content = {
                                roomBanners.forEach { banner ->
                                    val pillBg = Color(0xFFFCF9F2)
                                    val pillBorder = wallInk
                                    val pillText = Color(0xFF1B1814)
                                    Box(
                                        modifier = Modifier
                                            .background(pillBg, RoundedCornerShape(999.dp))
                                            .border(1.1.dp, pillBorder, RoundedCornerShape(999.dp))
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = banner.label,
                                            fontSize = when {
                                                n <= 5 -> 7.8.sp
                                                n == 6 -> 7.0.sp
                                                else -> 6.0.sp
                                            },
                                            lineHeight = 9.sp,
                                            letterSpacing = 0.35.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = pillText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        ) { measurables, constraints ->
                            val w = constraints.maxWidth
                            val h = constraints.maxHeight
                            val cellW = w.toFloat() / n
                            val cellH = h.toFloat() / n
                            val placeables = measurables.mapIndexed { index, measurable ->
                                val maxBannerW = ((roomBanners[index].spanCols * cellW) * 1.15f)
                                    .roundToInt()
                                    .coerceIn(48, w)
                                measurable.measure(Constraints(maxWidth = maxBannerW))
                            }
                            layout(w, h) {
                                placeables.forEachIndexed { index, placeable ->
                                    val banner = roomBanners[index]
                                    val cx = (banner.centerColFraction * cellW).roundToInt()
                                    val cy = ((banner.row + 1) * cellH).roundToInt()
                                    val px = (cx - placeable.width / 2).coerceIn(2, (w - placeable.width - 2).coerceAtLeast(2))
                                    val py = (cy - placeable.height / 2 - 2).coerceIn(0, (h - placeable.height).coerceAtLeast(0))
                                    placeable.placeRelative(px, py)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun DrawScope.drawWallWindowCapsule(
    cx: Float,
    cy: Float,
    length: Float,
    thickness: Float,
    horizontal: Boolean,
    glassColor: Color,
    frameColor: Color
) {
    val w = if (horizontal) length else thickness
    val h = if (horizontal) thickness else length
    val topLeft = Offset(cx - w / 2f, cy - h / 2f)
    val radius = CornerRadius(thickness * 0.45f, thickness * 0.45f)
    drawRoundRect(
        color = glassColor,
        topLeft = topLeft,
        size = Size(w, h),
        cornerRadius = radius
    )
    drawRoundRect(
        color = frameColor,
        topLeft = topLeft,
        size = Size(w, h),
        cornerRadius = radius,
        style = Stroke(width = 1.4.dp.toPx())
    )
    if (horizontal) {
        drawLine(
            color = frameColor,
            start = Offset(cx - w * 0.34f, cy),
            end = Offset(cx + w * 0.34f, cy),
            strokeWidth = 0.9.dp.toPx()
        )
    } else {
        drawLine(
            color = frameColor,
            start = Offset(cx, cy - h * 0.34f),
            end = Offset(cx, cy + h * 0.34f),
            strokeWidth = 0.9.dp.toPx()
        )
    }
}

internal fun DrawScope.drawCleanMurdokuFloorCell(
    x0: Float,
    y0: Float,
    cellW: Float,
    cellH: Float,
    row: Int,
    col: Int,
    baseColor: Color,
    style: RoomFloorStyle,
    darkTheme: Boolean,
    hasTopWall: Boolean,
    hasBottomWall: Boolean,
    hasLeftWall: Boolean,
    hasRightWall: Boolean
) {
    val lightShift = Color.White
    val lineInk = Color(0xFF3A3229)

    drawRect(
        color = baseColor,
        topLeft = Offset(x0, y0),
        size = Size(cellW, cellH)
    )

    when (style) {
        RoomFloorStyle.PARQUET_WOOD -> {
            // Schone, lichte Murdoku houtplanken zonder donkere schaduwen
            val plankCount = 3
            val plankH = cellH / plankCount
            val lineColor = lerp(baseColor, lineInk, if (darkTheme) 0.14f else 0.11f)
            for (i in 0 until plankCount) {
                val py = y0 + i * plankH
                val tone = when ((row + col + i) % 3) {
                    0 -> lerp(baseColor, lightShift, 0.22f)
                    1 -> baseColor
                    else -> lerp(baseColor, Color(0xFFE6BE8A), 0.14f)
                }
                drawRect(color = tone, topLeft = Offset(x0, py), size = Size(cellW, plankH))
                drawLine(lineColor, Offset(x0, py), Offset(x0 + cellW, py), strokeWidth = 0.8f)
                val jointX = x0 + cellW * (((row * 3 + col * 2 + i) % 3 + 1) * 0.25f)
                drawLine(lineColor, Offset(jointX, py), Offset(jointX, py + plankH), strokeWidth = 0.8f)
            }
        }

        RoomFloorStyle.MARBLE_CHECKER -> {
            // Vrolijk Murdoku 2x2 pastel & botergeel dambord (zoals Guest Room in het voorbeeld!)
            val subW = cellW / 2f
            val subH = cellH / 2f
            val creamSquare = if (darkTheme) Color(0xFFF3E49F) else Color(0xFFFFF3B0)
            val pastelSquare = baseColor
            for (sr in 0..1) {
                for (sc in 0..1) {
                    val sx = x0 + sc * subW
                    val sy = y0 + sr * subH
                    val sqColor = if ((sr + sc) % 2 == 0) creamSquare else pastelSquare
                    drawRect(color = sqColor, topLeft = Offset(sx, sy), size = Size(subW, subH))
                }
            }
        }

        RoomFloorStyle.STONE_TILE -> {
            // Strakke lichte tegelvloer in baksteenverband (zoals Bathroom in het voorbeeld)
            val rows = 2
            val tileH = cellH / rows
            val groutColor = lerp(baseColor, lineInk, if (darkTheme) 0.16f else 0.13f)
            val highlight = lerp(baseColor, lightShift, 0.28f)
            for (i in 0 until rows) {
                val ty = y0 + i * tileH
                val tint = if ((row + col + i) % 2 == 0) highlight else baseColor
                drawRect(color = tint, topLeft = Offset(x0, ty), size = Size(cellW, tileH))
                drawLine(groutColor, Offset(x0, ty), Offset(x0 + cellW, ty), strokeWidth = 0.85f)
                val splitX = if ((i + row) % 2 == 0) x0 + cellW * 0.5f else x0 + cellW * 0.25f
                drawLine(groutColor, Offset(splitX, ty), Offset(splitX, ty + tileH), strokeWidth = 0.85f)
                if ((i + row) % 2 == 1) {
                    drawLine(groutColor, Offset(x0 + cellW * 0.75f, ty), Offset(x0 + cellW * 0.75f, ty + tileH), strokeWidth = 0.85f)
                }
            }
        }

        RoomFloorStyle.CONSERVATORY_MOSAIC -> {
            // Frisse serre-/tuinmozaïek tegels met helder ruitaccent
            val tileLight = lerp(baseColor, lightShift, 0.42f)
            val lineColor = lerp(baseColor, lineInk, if (darkTheme) 0.14f else 0.11f)
            val inset = cellW * 0.18f
            val cx = x0 + cellW / 2f
            val cy = y0 + cellH / 2f
            val diamond = Path().apply {
                moveTo(cx, y0 + inset)
                lineTo(x0 + cellW - inset, cy)
                lineTo(cx, y0 + cellH - inset)
                lineTo(x0 + inset, cy)
                close()
            }
            drawPath(diamond, color = tileLight)
            drawPath(diamond, color = lineColor, style = Stroke(width = 0.75f))
        }

        RoomFloorStyle.PLUSH_CARPET -> {
            // Schoon pastel kleed met fijne weeflijntjes en subtiele randbies
            val weave = lerp(baseColor, lightShift, 0.26f)
            val step = cellW / 4f
            for (k in 1..3) {
                drawLine(weave, Offset(x0 + k * step, y0), Offset(x0 + k * step, y0 + cellH), strokeWidth = 0.7f)
                drawLine(weave, Offset(x0, y0 + k * step), Offset(x0 + cellW, y0 + k * step), strokeWidth = 0.7f)
            }
            val trimColor = lerp(baseColor, lineInk, if (darkTheme) 0.18f else 0.15f)
            val inset = cellW * 0.12f
            if (hasTopWall) drawLine(trimColor, Offset(x0 + inset, y0 + inset), Offset(x0 + cellW - inset, y0 + inset), strokeWidth = 1.25f)
            if (hasBottomWall) drawLine(trimColor, Offset(x0 + inset, y0 + cellH - inset), Offset(x0 + cellW - inset, y0 + cellH - inset), strokeWidth = 1.25f)
            if (hasLeftWall) drawLine(trimColor, Offset(x0 + inset, y0 + inset), Offset(x0 + inset, y0 + cellH - inset), strokeWidth = 1.25f)
            if (hasRightWall) drawLine(trimColor, Offset(x0 + cellW - inset, y0 + inset), Offset(x0 + cellW - inset, y0 + cellH - inset), strokeWidth = 1.25f)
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
