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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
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
import java.util.Locale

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
    val wallBodyColor = if (darkTheme) Color(0xFF4A4237) else Color(0xFF1F1B17)
    val wallShadowColor = if (darkTheme) Color(0xFF0A0908) else Color(0xFF110F0C)
    val wallHighlightColor = if (darkTheme) Color(0xFF81735F) else Color(0xFF564D40)
    val thinGridColor = if (darkTheme) Color(0x4D9E9484) else Color(0x452A241D)
    val conflictOverlay = MaterialTheme.colorScheme.error.copy(alpha = 0.28f)
    val framePlinthColor = if (darkTheme) Color(0xFF2D2720) else Color(0xFF6B543C)
    val framePlinthBottom = if (darkTheme) Color(0xFF14110E) else Color(0xFF3E2F20)

    // Zoek voor elke kamer het onderste vakje om de Murdoku-stijl kamernaam-pil onderaan te verankeren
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
            val maxRow = cells.maxOf { it.first }
            val bottomCells = cells.filter { it.first == maxRow }
            val preferred = bottomCells.firstOrNull { (r, c) -> puzzle.furnitureAt(r, c) == null }
                ?: bottomCells[bottomCells.size / 2]
            map[preferred] = puzzle.rooms[rm].name.uppercase(Locale("nl", "NL"))
        }
        map
    }

    val roomFloorStyles = remember(puzzle.puzzleNumber, puzzle.rooms) {
        puzzle.rooms.mapIndexed { idx, room -> floorStyleForRoom(room.name, idx) }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 12.dp, top = 10.dp, bottom = 14.dp)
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
                            fontWeight = FontWeight.Bold,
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
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // 3D-plint onder de plattegrond voor echte dieptewerking
                    Box(
                        modifier = Modifier
                            .size(width = maxBoardWidth, height = maxBoardWidth + 6.dp)
                    ) {
                        // Geëxtrudeerde 3D-rand onderaan het bord
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .size(width = maxBoardWidth, height = maxBoardWidth)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(framePlinthColor, framePlinthBottom)
                                    )
                                )
                        )

                        // Het N×N 3D-plattegrond-raster
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .size(maxBoardWidth)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .border(2.2.dp, wallBodyColor, RoundedCornerShape(10.dp))
                        ) {
                            // 1) Achtergrondlaag: levendige Murdoku-kamervloeren + muurschaduwen
                            Canvas(modifier = Modifier.fillMaxSize()) {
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

                                        drawRoomFloorCell(
                                            x0 = x0,
                                            y0 = y0,
                                            cellW = cellW,
                                            cellH = cellH,
                                            row = r,
                                            col = c,
                                            baseColor = baseBg,
                                            style = floorStyle,
                                            darkTheme = darkTheme,
                                            hasTopWall = r == 0 || puzzle.roomAt(r - 1, c) != roomId,
                                            hasBottomWall = r == n - 1 || puzzle.roomAt(r + 1, c) != roomId,
                                            hasLeftWall = c == 0 || puzzle.roomAt(r, c - 1) != roomId,
                                            hasRightWall = c == n - 1 || puzzle.roomAt(r, c + 1) != roomId
                                        )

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

                            // 2) Interactieve cellen (3D meubels, gekantelde Polaroid-verdachten, kruisjes & notities)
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
                                                    )
                                            ) {
                                                // Cel-inhoud gecentreerd
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(
                                                            top = 2.dp,
                                                            start = 2.dp,
                                                            end = 2.dp,
                                                            bottom = if (roomLabel != null) 8.dp else 2.dp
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
                                                                    n <= 5 -> 38.dp
                                                                    n == 6 -> 32.dp
                                                                    n == 7 -> 27.dp
                                                                    else -> 22.dp
                                                                }
                                                            )
                                                            Box(
                                                                modifier = Modifier
                                                                    .background(
                                                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                                                                        shape = RoundedCornerShape(3.dp)
                                                                    )
                                                                    .padding(horizontal = 3.dp)
                                                            ) {
                                                                Text(
                                                                    text = furn.type.shortLabelNl,
                                                                    fontSize = if (n <= 6) 7.sp else 5.5.sp,
                                                                    lineHeight = 8.sp,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    color = MaterialTheme.colorScheme.onSurface,
                                                                    maxLines = 1,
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
                                                                        .background(
                                                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.56f)
                                                                        ),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Icon(
                                                                        imageVector = Icons.Rounded.Close,
                                                                        contentDescription = "Uitgesloten",
                                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                                                        modifier = Modifier.size(if (n <= 6) 18.dp else 14.dp)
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
                                                                            .height(6.dp)
                                                                    ) {
                                                                        drawOval(
                                                                            color = Color(0x52000000),
                                                                            topLeft = Offset(0f, 1.dp.toPx()),
                                                                            size = Size(size.width, size.height)
                                                                        )
                                                                    }
                                                                    PolaroidPortraitToken(
                                                                        name = if (person.isVictim) "Slacht." else person.name,
                                                                        avatarId = person.avatarId,
                                                                        gender = person.gender,
                                                                        accentColor = badgeColor,
                                                                        isVictim = person.isVictim,
                                                                        darkTheme = darkTheme,
                                                                        tiltDegrees = tilt,
                                                                        avatarSize = when {
                                                                            n <= 5 -> 28.dp
                                                                            n == 6 -> 24.dp
                                                                            n == 7 -> 20.dp
                                                                            else -> 17.dp
                                                                        },
                                                                        modifier = Modifier.width(
                                                                            when {
                                                                                n <= 5 -> 40.dp
                                                                                n == 6 -> 34.dp
                                                                                n == 7 -> 29.dp
                                                                                else -> 24.dp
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
                                                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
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

                                                // Murdoku-stijl kamernaam-pil onderaan de kamer (zoals in het boek)
                                                if (roomLabel != null) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.BottomCenter)
                                                            .padding(bottom = 2.dp, start = 2.dp, end = 2.dp)
                                                            .background(
                                                                color = if (darkTheme) Color(0xEE231F1B) else Color(0xF5FCF9F2),
                                                                shape = RoundedCornerShape(999.dp)
                                                            )
                                                            .border(
                                                                width = 0.9.dp,
                                                                color = wallBodyColor.copy(alpha = 0.85f),
                                                                shape = RoundedCornerShape(999.dp)
                                                            )
                                                            .padding(horizontal = 5.dp, vertical = 0.8.dp)
                                                    ) {
                                                        Text(
                                                            text = roomLabel,
                                                            fontSize = if (n <= 6) 6.8.sp else 5.4.sp,
                                                            lineHeight = 8.sp,
                                                            letterSpacing = 0.3.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = if (darkTheme) Color(0xFFF3EDE2) else Color(0xFF1F1B17),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 3) Voorgrondlaag: tegelvoegen, 3D-kamermuren & Murdoku-buitenramen
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cellW = size.width / n
                                val cellH = size.height / n
                                val thinPx = 0.9.dp.toPx()
                                val wallOuterPx = 4.4.dp.toPx()
                                val wallCorePx = 3.1.dp.toPx()
                                val wallCapPx = 1.0.dp.toPx()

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

                                for (pass in 0..2) {
                                    for (r in 0 until n) {
                                        for (c in 0 until n) {
                                            val rm = puzzle.roomAt(r, c)
                                            val x0 = c * cellW
                                            val y0 = r * cellH
                                            val x1 = (c + 1) * cellW
                                            val y1 = (r + 1) * cellH

                                            val topWall = r == 0 || puzzle.roomAt(r - 1, c) != rm
                                            val bottomWall = r == n - 1 || puzzle.roomAt(r + 1, c) != rm
                                            val leftWall = c == 0 || puzzle.roomAt(r, c - 1) != rm
                                            val rightWall = c == n - 1 || puzzle.roomAt(r, c + 1) != rm

                                            when (pass) {
                                                0 -> {
                                                    if (topWall) drawLine(wallShadowColor, Offset(x0, y0), Offset(x1, y0), wallOuterPx, StrokeCap.Square)
                                                    if (bottomWall) drawLine(wallShadowColor, Offset(x0, y1), Offset(x1, y1), wallOuterPx, StrokeCap.Square)
                                                    if (leftWall) drawLine(wallShadowColor, Offset(x0, y0), Offset(x0, y1), wallOuterPx, StrokeCap.Square)
                                                    if (rightWall) drawLine(wallShadowColor, Offset(x1, y0), Offset(x1, y1), wallOuterPx, StrokeCap.Square)
                                                }
                                                1 -> {
                                                    if (topWall) drawLine(wallBodyColor, Offset(x0, y0), Offset(x1, y0), wallCorePx, StrokeCap.Square)
                                                    if (bottomWall) drawLine(wallBodyColor, Offset(x0, y1), Offset(x1, y1), wallCorePx, StrokeCap.Square)
                                                    if (leftWall) drawLine(wallBodyColor, Offset(x0, y0), Offset(x0, y1), wallCorePx, StrokeCap.Square)
                                                    if (rightWall) drawLine(wallBodyColor, Offset(x1, y0), Offset(x1, y1), wallCorePx, StrokeCap.Square)
                                                }
                                                2 -> {
                                                    val shift = wallCorePx * 0.22f
                                                    if (topWall) drawLine(wallHighlightColor, Offset(x0, y0 - shift), Offset(x1, y0 - shift), wallCapPx, StrokeCap.Round)
                                                    if (bottomWall) drawLine(wallHighlightColor, Offset(x0, y1 - shift), Offset(x1, y1 - shift), wallCapPx, StrokeCap.Round)
                                                    if (leftWall) drawLine(wallHighlightColor, Offset(x0 - shift, y0), Offset(x0 - shift, y1), wallCapPx, StrokeCap.Round)
                                                    if (rightWall) drawLine(wallHighlightColor, Offset(x1 - shift, y0), Offset(x1 - shift, y1), wallCapPx, StrokeCap.Round)
                                                }
                                            }
                                        }
                                    }
                                }

                                // Murdoku-stijl raamkozijnen op enkele buitenmuren (puur decoratief op de buitenrand)
                                val winGlass = if (darkTheme) Color(0xFF7CA7C9) else Color(0xFFD6EEF8)
                                val winFrame = if (darkTheme) Color(0xFF28231D) else Color(0xFF1F1B17)
                                val winThickness = 4.2.dp.toPx()
                                val seed = puzzle.puzzleNumber

                                for (i in 0 until n) {
                                    if ((i + seed) % 3 == 1) {
                                        // Bovenmuur raam
                                        drawWallWindowCapsule(
                                            cx = (i + 0.5f) * cellW,
                                            cy = 2.dp.toPx(),
                                            length = cellW * 0.54f,
                                            thickness = winThickness,
                                            horizontal = true,
                                            glassColor = winGlass,
                                            frameColor = winFrame
                                        )
                                    }
                                    if ((i + seed * 2) % 3 == 0) {
                                        // Linkermuur raam
                                        drawWallWindowCapsule(
                                            cx = 2.dp.toPx(),
                                            cy = (i + 0.5f) * cellH,
                                            length = cellH * 0.54f,
                                            thickness = winThickness,
                                            horizontal = false,
                                            glassColor = winGlass,
                                            frameColor = winFrame
                                        )
                                    }
                                    if ((i + seed) % 3 == 2) {
                                        // Rechtermuur raam
                                        drawWallWindowCapsule(
                                            cx = size.width - 2.dp.toPx(),
                                            cy = (i + 0.5f) * cellH,
                                            length = cellH * 0.54f,
                                            thickness = winThickness,
                                            horizontal = false,
                                            glassColor = winGlass,
                                            frameColor = winFrame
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

private fun DrawScope.drawWallWindowCapsule(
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
        style = Stroke(width = 1.3.dp.toPx())
    )
    if (horizontal) {
        drawLine(
            color = frameColor.copy(alpha = 0.65f),
            start = Offset(cx - w * 0.35f, cy),
            end = Offset(cx + w * 0.35f, cy),
            strokeWidth = 0.9.dp.toPx()
        )
    } else {
        drawLine(
            color = frameColor.copy(alpha = 0.65f),
            start = Offset(cx, cy - h * 0.35f),
            end = Offset(cx, cy + h * 0.35f),
            strokeWidth = 0.9.dp.toPx()
        )
    }
}

private fun DrawScope.drawRoomFloorCell(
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
    val darkShift = Color.Black

    drawRect(
        color = baseColor,
        topLeft = Offset(x0, y0),
        size = Size(cellW, cellH)
    )

    when (style) {
        RoomFloorStyle.PARQUET_WOOD -> {
            // Warme houten planken in 3 stroken met subtiele houtnerf en kopse voeg
            val plankCount = 3
            val plankH = cellH / plankCount
            for (i in 0 until plankCount) {
                val py = y0 + i * plankH
                val tone = when ((row + col + i) % 3) {
                    0 -> lerp(baseColor, lightShift, if (darkTheme) 0.06f else 0.18f)
                    1 -> baseColor
                    else -> lerp(baseColor, darkShift, if (darkTheme) 0.15f else 0.08f)
                }
                drawRect(
                    color = tone,
                    topLeft = Offset(x0, py),
                    size = Size(cellW, plankH)
                )
                drawLine(
                    color = lerp(baseColor, darkShift, if (darkTheme) 0.34f else 0.20f),
                    start = Offset(x0, py),
                    end = Offset(x0 + cellW, py),
                    strokeWidth = 0.9f
                )
                val jointX = x0 + cellW * (((row * 3 + col * 2 + i) % 3 + 1) * 0.25f)
                drawLine(
                    color = lerp(baseColor, darkShift, if (darkTheme) 0.28f else 0.17f),
                    start = Offset(jointX, py),
                    end = Offset(jointX, py + plankH),
                    strokeWidth = 0.9f
                )
            }
        }

        RoomFloorStyle.MARBLE_CHECKER -> {
            // Klassiek Murdoku 2x2 pastel dambord (zoals Living Room / Guest Room)
            val subW = cellW / 2f
            val subH = cellH / 2f
            val lightSquare = lerp(baseColor, Color.White, if (darkTheme) 0.10f else 0.56f)
            val darkSquare = lerp(baseColor, darkShift, if (darkTheme) 0.12f else 0.04f)
            val gloss = Color.White.copy(alpha = if (darkTheme) 0.06f else 0.24f)
            for (sr in 0..1) {
                for (sc in 0..1) {
                    val sx = x0 + sc * subW
                    val sy = y0 + sr * subH
                    val sqColor = if ((sr + sc) % 2 == 0) lightSquare else darkSquare
                    drawRect(color = sqColor, topLeft = Offset(sx, sy), size = Size(subW, subH))
                    drawLine(gloss, Offset(sx, sy), Offset(sx + subW, sy), strokeWidth = 0.8f)
                    drawLine(gloss, Offset(sx, sy), Offset(sx, sy + subH), strokeWidth = 0.8f)
                }
            }
        }

        RoomFloorStyle.STONE_TILE -> {
            // Natuursteen / terracotta tegels in halfsteens verband (zoals Bathroom)
            val rows = 2
            val tileH = cellH / rows
            val groutColor = lerp(baseColor, darkShift, if (darkTheme) 0.36f else 0.22f)
            val highlight = lerp(baseColor, lightShift, if (darkTheme) 0.08f else 0.24f)
            for (i in 0 until rows) {
                val ty = y0 + i * tileH
                val tint = if ((row + col + i) % 2 == 0) highlight else baseColor
                drawRect(color = tint, topLeft = Offset(x0, ty), size = Size(cellW, tileH))
                drawLine(groutColor, Offset(x0, ty), Offset(x0 + cellW, ty), strokeWidth = 1f)
                val splitX = if ((i + row) % 2 == 0) x0 + cellW * 0.5f else x0 + cellW * 0.25f
                drawLine(groutColor, Offset(splitX, ty), Offset(splitX, ty + tileH), strokeWidth = 1f)
                if ((i + row) % 2 == 1) {
                    val splitX2 = x0 + cellW * 0.75f
                    drawLine(groutColor, Offset(splitX2, ty), Offset(splitX2, ty + tileH), strokeWidth = 1f)
                }
            }
        }

        RoomFloorStyle.CONSERVATORY_MOSAIC -> {
            // Mozaïek-tegels met ruitster-inleg (zoals Bathroom / Serre in het spel)
            val diamondColor = lerp(baseColor, lightShift, if (darkTheme) 0.09f else 0.42f)
            val lineColor = lerp(baseColor, darkShift, if (darkTheme) 0.28f else 0.14f)
            val cx = x0 + cellW / 2f
            val cy = y0 + cellH / 2f
            val diamond = Path().apply {
                moveTo(cx, y0 + cellH * 0.12f)
                lineTo(x0 + cellW * 0.88f, cy)
                lineTo(cx, y0 + cellH * 0.88f)
                lineTo(x0 + cellW * 0.12f, cy)
                close()
            }
            drawPath(diamond, color = diamondColor)
            drawPath(diamond, color = lineColor, style = Stroke(width = 0.75f))
            drawCircle(
                color = lerp(baseColor, Color(0xFF3A8455), if (darkTheme) 0.20f else 0.16f),
                radius = cellW * 0.075f,
                center = Offset(cx, cy)
            )
        }

        RoomFloorStyle.PLUSH_CARPET -> {
            // Luxe geweven kamer-tapijt met warme messing/gouden rand langs kamermuren
            val carpetBody = lerp(baseColor, Color(0xFF8B3E3E), if (darkTheme) 0.14f else 0.08f)
            drawRect(color = carpetBody, topLeft = Offset(x0, y0), size = Size(cellW, cellH))
            val weave = lerp(carpetBody, lightShift, if (darkTheme) 0.06f else 0.14f)
            val step = cellW / 4f
            for (k in 1..3) {
                drawLine(weave, Offset(x0 + k * step, y0), Offset(x0 + k * step, y0 + cellH), strokeWidth = 0.65f)
                drawLine(weave, Offset(x0, y0 + k * step), Offset(x0 + cellW, y0 + k * step), strokeWidth = 0.65f)
            }
            val trimColor = if (darkTheme) Color(0x73D4A64A) else Color(0x889A6E1C)
            val inset = cellW * 0.12f
            if (hasTopWall) drawLine(trimColor, Offset(x0 + inset, y0 + inset), Offset(x0 + cellW - inset, y0 + inset), strokeWidth = 1.7f)
            if (hasBottomWall) drawLine(trimColor, Offset(x0 + inset, y0 + cellH - inset), Offset(x0 + cellW - inset, y0 + cellH - inset), strokeWidth = 1.7f)
            if (hasLeftWall) drawLine(trimColor, Offset(x0 + inset, y0 + inset), Offset(x0 + inset, y0 + cellH - inset), strokeWidth = 1.7f)
            if (hasRightWall) drawLine(trimColor, Offset(x0 + cellW - inset, y0 + inset), Offset(x0 + cellW - inset, y0 + cellH - inset), strokeWidth = 1.7f)
        }
    }

    // Subtiele tegel-bevel lichtrand (3D-reliëf per vakje)
    val bevelLight = Color.White.copy(alpha = if (darkTheme) 0.06f else 0.24f)
    drawLine(bevelLight, Offset(x0, y0 + 0.8f), Offset(x0 + cellW, y0 + 0.8f), strokeWidth = 1f)
    drawLine(bevelLight, Offset(x0 + 0.8f, y0), Offset(x0 + 0.8f, y0 + cellH), strokeWidth = 1f)

    // 3D-muurschaduwen vanaf boven- en linkermuren (lichtbron linksboven)
    val shadowStrong = Color.Black.copy(alpha = if (darkTheme) 0.42f else 0.18f)
    val shadowDepthW = cellW * 0.22f
    val shadowDepthH = cellH * 0.22f

    if (hasTopWall) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(shadowStrong, Color.Transparent),
                startY = y0,
                endY = y0 + shadowDepthH
            ),
            topLeft = Offset(x0, y0),
            size = Size(cellW, shadowDepthH)
        )
    }
    if (hasLeftWall) {
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(shadowStrong, Color.Transparent),
                startX = x0,
                endX = x0 + shadowDepthW
            ),
            topLeft = Offset(x0, y0),
            size = Size(shadowDepthW, cellH)
        )
    }

    // Subtiele onder- & rechter-binnenrand bij omsluitende muren
    val bounceShade = Color.Black.copy(alpha = if (darkTheme) 0.22f else 0.07f)
    if (hasBottomWall) {
        drawLine(bounceShade, Offset(x0, y0 + cellH - 1.5f), Offset(x0 + cellW, y0 + cellH - 1.5f), strokeWidth = 2f)
    }
    if (hasRightWall) {
        drawLine(bounceShade, Offset(x0 + cellW - 1.5f, y0), Offset(x0 + cellW - 1.5f, y0 + cellH), strokeWidth = 2f)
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
