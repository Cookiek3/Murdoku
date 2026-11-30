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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CellCoord
import com.example.model.CellMark
import com.example.model.FurnitureType
import com.example.model.PuzzleDefinition
import com.example.ui.theme.CluedokuInk
import com.example.ui.theme.CluedokuInkMuted
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NunitoFamily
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
        "keuken", "eetkamer" -> RoomFloorStyle.STONE_TILE
        "wijnkelder", "serre", "wintertuin", "balkon" -> RoomFloorStyle.CONSERVATORY_MOSAIC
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
    maxBoardSize: Dp = 540.dp,
    onCellTap: (Int, Int) -> Unit,
    onCellLongPress: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val n = puzzle.gridSize
    val roomPalette = if (darkTheme) RoomPaletteDark else RoomPaletteLight
    val suspectColors = if (darkTheme) SuspectBadgeColorsDark else SuspectBadgeColors

    val wallInk = CluedokuInk
    val thinGridColor = Color(0x38231E2E)
    val conflictOverlay = MaterialTheme.colorScheme.error.copy(alpha = 0.28f)
    val boardCardBg = if (darkTheme) Color(0xFF241E33) else Color(0xFFFFFFFF)
    val boardBorder = cluedokuBorderColor(darkTheme)
    val boardShadow = cluedokuInkColor(darkTheme)
    val coordTextColor = if (darkTheme) Color(0xFFB5ACC9) else CluedokuInkMuted

    // Zoek per kamer de langste aaneengesloten strook op de onderste rij voor de Cluedoku kamernaam-pil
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

    CluedokuComicCard(
        modifier = modifier.fillMaxWidth(),
        fillWidth = true,
        cornerRadius = 20.dp,
        borderWidth = 2.5.dp,
        shadowOffsetX = 3.dp,
        shadowOffsetY = 4.dp,
        backgroundColor = boardCardBg,
        borderColor = boardBorder,
        shadowColor = boardShadow
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 10.dp, top = 8.dp, bottom = 12.dp)
        ) {
            val coordStrip = 19.dp
            val wallInset = 5.dp
            val boundedHeightCap = if (constraints.hasBoundedHeight) maxHeight - 24.dp else maxBoardSize
            val maxOuterWidth = minOf(maxWidth - coordStrip, boundedHeightCap, maxBoardSize)
                .coerceAtLeast(210.dp)
            val innerGridSize = maxOuterWidth - (wallInset * 2)
            val cellDp = innerGridSize / n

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
                            fontFamily = FredokaFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = coordTextColor,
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
                                    fontFamily = FredokaFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = coordTextColor
                                )
                            }
                        }
                    }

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

                                    val furnType = puzzle.furnitureAt(r, c)?.type
                                    if (furnType == FurnitureType.OPEN_HAARD ||
                                        furnType == FurnitureType.KROONLUCHTER ||
                                        furnType == FurnitureType.BUREAU
                                    ) {
                                        val cx = x0 + cellW * 0.5f
                                        val cy = y0 + cellH * 0.5f
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    Color(0xFFFFE58A).copy(alpha = 0.24f),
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

                        // 2) Interactieve cellen: Cluedoku meubels, tokens, kruisjes & notities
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
                                                val furnSize = (cellDp * 0.56f).coerceIn(20.dp, 48.dp)
                                                val labelPad = (cellDp * 0.13f).coerceIn(7.dp, 11.dp)
                                                Box(
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    FurnitureGraphic(
                                                        type = furn.type,
                                                        darkTheme = darkTheme,
                                                        size = furnSize,
                                                        modifier = Modifier.padding(
                                                            top = if (labelOnTop) labelPad else 0.dp,
                                                            bottom = if (labelOnTop) 0.dp else labelPad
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
                                                                color = Color(0xF5FFFFFF),
                                                                shape = RoundedCornerShape(999.dp)
                                                            )
                                                            .border(
                                                                width = 0.85.dp,
                                                                color = wallInk.copy(alpha = 0.72f),
                                                                shape = RoundedCornerShape(999.dp)
                                                            )
                                                            .padding(horizontal = 4.dp, vertical = 0.5.dp)
                                                    ) {
                                                        Text(
                                                            text = furn.type.shortLabelNl,
                                                            fontFamily = NunitoFamily,
                                                            fontSize = when {
                                                                n <= 5 -> 7.2.sp
                                                                n == 6 -> 6.4.sp
                                                                n == 7 -> 5.7.sp
                                                                else -> 5.0.sp
                                                            },
                                                            lineHeight = 8.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = wallInk,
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
                                                        val crossCircleSize = (cellDp * 0.38f).coerceIn(16.dp, 28.dp)
                                                        val crossIconSize = (cellDp * 0.27f).coerceIn(11.dp, 20.dp)
                                                        Box(
                                                            modifier = Modifier
                                                                .size(crossCircleSize)
                                                                .clip(CircleShape)
                                                                .background(Color(0xCAFFFFFF))
                                                                .border(1.dp, wallInk.copy(alpha = 0.35f), CircleShape),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Close,
                                                                contentDescription = "Uitgesloten",
                                                                tint = wallInk,
                                                                modifier = Modifier.size(crossIconSize)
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
                                                        val avatarSize = (cellDp * 0.50f).coerceIn(18.dp, 38.dp)
                                                        CluedokuBoardToken(
                                                            name = shortTokenName(person.name),
                                                            avatarId = person.avatarId,
                                                            gender = person.gender,
                                                            accentColor = badgeColor,
                                                            isVictim = person.isVictim,
                                                            darkTheme = darkTheme,
                                                            avatarSize = avatarSize
                                                        )
                                                    }

                                                    is CellMark.PencilNotes -> {
                                                        val sorted = mark.candidateIndices.sorted()
                                                        val colsPerRow = if (n <= 6) 3 else 4
                                                        Box(
                                                            modifier = Modifier
                                                                .background(
                                                                    color = Color(0xF0FFFFFF),
                                                                    shape = RoundedCornerShape(7.dp)
                                                                )
                                                                .border(
                                                                    width = 1.dp,
                                                                    color = wallInk.copy(alpha = 0.4f),
                                                                    shape = RoundedCornerShape(7.dp)
                                                                )
                                                                .padding(horizontal = 3.5.dp, vertical = 1.5.dp)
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

                        // 3) Voorgrondlaag: Cluedoku muren, subtiel raster en witte capsule-ramen
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val pad = wallInset.toPx()
                            val gridW = size.width - pad * 2f
                            val gridH = size.height - pad * 2f
                            val cellW = gridW / n
                            val cellH = gridH / n
                            val thinPx = 0.85.dp.toPx()
                            val wallPx = 3.8.dp.toPx()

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

                                    if (topWall) drawLine(wallInk, Offset(x0, y0), Offset(x1, y0), wallPx, StrokeCap.Round)
                                    if (bottomWall) drawLine(wallInk, Offset(x0, y1), Offset(x1, y1), wallPx, StrokeCap.Round)
                                    if (leftWall) drawLine(wallInk, Offset(x0, y0), Offset(x0, y1), wallPx, StrokeCap.Round)
                                    if (rightWall) drawLine(wallInk, Offset(x1, y0), Offset(x1, y1), wallPx, StrokeCap.Round)
                                }
                            }

                            val winGlass = Color(0xFFFFFFFF)
                            val winFrame = wallInk
                            val winThickness = 5.8.dp.toPx()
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

                        // 4) Witte Cluedoku kamernaam-pillen met dikke inktomlijning
                        Layout(
                            modifier = Modifier
                                .padding(wallInset)
                                .fillMaxSize(),
                            content = {
                                roomBanners.forEach { banner ->
                                    Box(
                                        modifier = Modifier
                                            .background(Color.White, RoundedCornerShape(999.dp))
                                            .border(1.4.dp, wallInk, RoundedCornerShape(999.dp))
                                            .padding(horizontal = 7.dp, vertical = 1.5.dp)
                                    ) {
                                        Text(
                                            text = banner.label,
                                            fontFamily = FredokaFamily,
                                            fontSize = when {
                                                n <= 5 -> 7.8.sp
                                                n == 6 -> 7.0.sp
                                                else -> 6.0.sp
                                            },
                                            lineHeight = 9.sp,
                                            letterSpacing = 0.4.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = wallInk,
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
    val radius = CornerRadius(thickness * 0.48f, thickness * 0.48f)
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
        style = Stroke(width = 1.6.dp.toPx())
    )
    if (horizontal) {
        drawLine(
            color = frameColor,
            start = Offset(cx - w * 0.30f, cy),
            end = Offset(cx + w * 0.30f, cy),
            strokeWidth = 0.9.dp.toPx()
        )
    } else {
        drawLine(
            color = frameColor,
            start = Offset(cx, cy - h * 0.30f),
            end = Offset(cx, cy + h * 0.30f),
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
    val lineInk = CluedokuInk

    drawRect(
        color = baseColor,
        topLeft = Offset(x0, y0),
        size = Size(cellW, cellH)
    )

    when (style) {
        RoomFloorStyle.PARQUET_WOOD -> {
            val plankCount = 3
            val plankH = cellH / plankCount
            val lineColor = lerp(baseColor, lineInk, if (darkTheme) 0.14f else 0.10f)
            for (i in 0 until plankCount) {
                val py = y0 + i * plankH
                val tone = when ((row + col + i) % 3) {
                    0 -> lerp(baseColor, lightShift, 0.20f)
                    1 -> baseColor
                    else -> lerp(baseColor, Color(0xFFE0BA80), 0.14f)
                }
                drawRect(color = tone, topLeft = Offset(x0, py), size = Size(cellW, plankH))
                drawLine(lineColor, Offset(x0, py), Offset(x0 + cellW, py), strokeWidth = 0.75f)
                val jointX = x0 + cellW * (((row * 3 + col * 2 + i) % 3 + 1) * 0.25f)
                drawLine(lineColor, Offset(jointX, py), Offset(jointX, py + plankH), strokeWidth = 0.75f)
            }
        }

        RoomFloorStyle.MARBLE_CHECKER -> {
            // Subtiel Cluedoku 2x2 pastel dambord (lichte en basistint van dezelfde kamerkleur)
            val subW = cellW / 2f
            val subH = cellH / 2f
            val lightSquare = lerp(baseColor, lightShift, if (darkTheme) 0.18f else 0.30f)
            for (sr in 0..1) {
                for (sc in 0..1) {
                    val sx = x0 + sc * subW
                    val sy = y0 + sr * subH
                    val sqColor = if ((sr + sc) % 2 == 0) lightSquare else baseColor
                    drawRect(color = sqColor, topLeft = Offset(sx, sy), size = Size(subW, subH))
                }
            }
        }

        RoomFloorStyle.STONE_TILE -> {
            // Bloesemroze/stenen 2x2 tegels met subtiele '+' merkjes (zoals Keuken in Cluedoku!)
            val subW = cellW / 2f
            val subH = cellH / 2f
            val grout = lerp(baseColor, lightShift, 0.35f)
            drawLine(grout, Offset(x0 + subW, y0), Offset(x0 + subW, y0 + cellH), strokeWidth = 0.8f)
            drawLine(grout, Offset(x0, y0 + subH), Offset(x0 + cellW, y0 + subH), strokeWidth = 0.8f)

            val plusColor = lerp(baseColor, lineInk, if (darkTheme) 0.22f else 0.18f)
            val arm = cellW * 0.065f
            val centerPts = listOf(
                Offset(x0 + cellW * 0.25f, y0 + cellH * 0.25f),
                Offset(x0 + cellW * 0.75f, y0 + cellH * 0.75f)
            )
            centerPts.forEach { p ->
                drawLine(plusColor, Offset(p.x - arm, p.y), Offset(p.x + arm, p.y), strokeWidth = 0.9f)
                drawLine(plusColor, Offset(p.x, p.y - arm), Offset(p.x, p.y + arm), strokeWidth = 0.9f)
            }
        }

        RoomFloorStyle.CONSERVATORY_MOSAIC -> {
            // Zachte ruitvormige tegels (zoals Wijnkelder in Cluedoku!)
            val tileLight = lerp(baseColor, lightShift, if (darkTheme) 0.20f else 0.34f)
            val cx = x0 + cellW / 2f
            val cy = y0 + cellH / 2f
            val diamond = Path().apply {
                moveTo(cx, y0 + cellH * 0.06f)
                lineTo(x0 + cellW - cellW * 0.06f, cy)
                lineTo(cx, y0 + cellH - cellH * 0.06f)
                lineTo(x0 + cellW * 0.06f, cy)
                close()
            }
            drawPath(diamond, color = tileLight)
        }

        RoomFloorStyle.PLUSH_CARPET -> {
            // Zacht 2x2 pastel tegel/tapijtraster (zoals Slaapkamer/Biljartkamer in Cluedoku!)
            val subW = cellW / 2f
            val subH = cellH / 2f
            val altTile = lerp(baseColor, lightShift, if (darkTheme) 0.16f else 0.26f)
            val groutColor = lerp(baseColor, lineInk, if (darkTheme) 0.12f else 0.08f)
            for (sr in 0..1) {
                for (sc in 0..1) {
                    val sx = x0 + sc * subW
                    val sy = y0 + sr * subH
                    val sqColor = if ((sr + sc + row + col) % 2 == 0) altTile else baseColor
                    drawRect(color = sqColor, topLeft = Offset(sx, sy), size = Size(subW, subH))
                }
            }
            drawLine(groutColor, Offset(x0 + subW, y0), Offset(x0 + subW, y0 + cellH), strokeWidth = 0.7f)
            drawLine(groutColor, Offset(x0, y0 + subH), Offset(x0 + cellW, y0 + subH), strokeWidth = 0.7f)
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
