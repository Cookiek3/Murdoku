package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.engine.DutchMysteryContent
import com.example.model.CellCoord
import com.example.model.FurnitureType
import com.example.model.PersonGender
import com.example.ui.components.CluedokuBoardToken
import com.example.ui.components.CluedokuComicCard
import com.example.ui.components.CluedokuSuspectToken
import com.example.ui.components.FurnitureGraphic
import com.example.ui.components.PersonPortraitAvatar
import com.example.ui.components.RoomFloorStyle
import com.example.ui.components.cluedokuBackdropBrush
import com.example.ui.components.cluedokuBorderColor
import com.example.ui.components.cluedokuInkColor
import com.example.ui.components.drawCleanMurdokuFloorCell
import com.example.ui.components.drawWallWindowCapsule
import com.example.ui.theme.CluedokuAmber
import com.example.ui.theme.CluedokuCoral
import com.example.ui.theme.CluedokuCream
import com.example.ui.theme.CluedokuInk
import com.example.ui.theme.CluedokuSage
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.RoomPaletteDark
import com.example.ui.theme.RoomPaletteLight
import com.example.ui.theme.SuspectBadgeColors
import com.example.ui.theme.SuspectBadgeColorsDark
import kotlin.math.roundToInt

private data class TutorialPerson(
    val index: Int,
    val name: String,
    val role: String,
    val gender: PersonGender,
    val avatarId: Int,
    val colorIndex: Int,
    val clueTextNl: String,
    val targetCoord: Pair<Int, Int>,
    val isVictim: Boolean = false
)

private data class TutorialFurniture(
    val row: Int,
    val col: Int,
    val type: FurnitureType
)

private val tutorialPersons = listOf(
    TutorialPerson(
        index = 0,
        name = "Bas",
        role = "Slachtoffer",
        gender = PersonGender.MAN,
        avatarId = 4,
        colorIndex = 0,
        clueTextNl = "Het slachtoffer Bas werd aangetroffen in de Bibliotheek.",
        targetCoord = 1 to 1,
        isVictim = true
    ),
    TutorialPerson(
        index = 1,
        name = "Eva",
        role = "Gastvrouw",
        gender = PersonGender.VROUW,
        avatarId = 1,
        colorIndex = 1,
        clueTextNl = "Eva stond direct rechts naast de Open Haard.",
        targetCoord = 0 to 3
    ),
    TutorialPerson(
        index = 2,
        name = "Daan",
        role = "Tuinman",
        gender = PersonGender.MAN,
        avatarId = 2,
        colorIndex = 2,
        clueTextNl = "Daan stond direct onder de Kamerplant.",
        targetCoord = 3 to 2
    ),
    TutorialPerson(
        index = 3,
        name = "Lotte",
        role = "Archivaris",
        gender = PersonGender.VROUW,
        avatarId = 3,
        colorIndex = 4,
        clueTextNl = "Lotte stond direct boven de Boekenkast.",
        targetCoord = 2 to 0
    )
)

private val tutorialFurniture = listOf(
    TutorialFurniture(row = 0, col = 0, type = FurnitureType.BUREAU),
    TutorialFurniture(row = 0, col = 2, type = FurnitureType.OPEN_HAARD),
    TutorialFurniture(row = 2, col = 2, type = FurnitureType.PLANT),
    TutorialFurniture(row = 3, col = 0, type = FurnitureType.BOEKENKAST)
)

// 4x4 Oefen-plattegrond: 4 duidelijke kamers (2x2 per kamer)
private val tutorialRoomGrid = listOf(
    listOf(0, 0, 1, 1),
    listOf(0, 0, 1, 1),
    listOf(2, 2, 3, 3),
    listOf(2, 2, 3, 3)
)

private val tutorialRoomNames = listOf("BIBLIOTHEEK", "SALON", "ARCHIEF", "SERRE")
private val tutorialFloorStyles = listOf(
    RoomFloorStyle.PARQUET_WOOD,
    RoomFloorStyle.STONE_TILE,
    RoomFloorStyle.CONSERVATORY_MOSAIC,
    RoomFloorStyle.MARBLE_CHECKER
)
private val tutorialPaletteIndices = listOf(3, 1, 0, 2) // Warm abrikoos, Lavendel, Hemelsblauw, Mint-aqua

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveTutorialScreen(
    detectiveName: String,
    detectiveAvatarId: Int,
    darkTheme: Boolean,
    onPlayTick: () -> Unit = {},
    onCompleteTutorial: () -> Unit,
    modifier: Modifier = Modifier
) {
    var stepIndex by remember { mutableIntStateOf(0) }
    var inspectedPersonIndex by remember { mutableStateOf<Int?>(null) }
    var viewedPersonIndices by remember { mutableStateOf(emptySet<Int>()) }
    var placedMap by remember { mutableStateOf(emptyMap<Pair<Int, Int>, Int>()) }
    var crossedCells by remember { mutableStateOf(emptySet<Pair<Int, Int>>()) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var infoIsError by remember { mutableStateOf(false) }
    var selectedKiller by remember { mutableIntStateOf(-1) }
    var isSolved by remember { mutableStateOf(false) }

    val playerAvatar = remember(detectiveAvatarId) {
        DutchMysteryContent.detectiveProfiles.firstOrNull { it.avatarId == detectiveAvatarId }
            ?: DutchMysteryContent.detectiveProfiles.first()
    }

    val roomPalette = if (darkTheme) RoomPaletteDark else RoomPaletteLight
    val suspectColors = if (darkTheme) SuspectBadgeColorsDark else SuspectBadgeColors

    val infiniteTransition = rememberInfiniteTransition(label = "tutorial_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.96f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    BackHandler(enabled = stepIndex > 0 && !isSolved) {
        stepIndex = (stepIndex - 1).coerceAtLeast(0)
        infoMessage = null
    }

    fun markRowColRoomCrosses(placedRow: Int, placedCol: Int) {
        val roomId = tutorialRoomGrid[placedRow][placedCol]
        val extra = mutableSetOf<Pair<Int, Int>>()
        for (r in 0 until 4) {
            for (c in 0 until 4) {
                if (r == placedRow && c == placedCol) continue
                if (tutorialFurniture.any { it.row == r && it.col == c }) continue
                if (r == placedRow || c == placedCol || tutorialRoomGrid[r][c] == roomId) {
                    extra.add(r to c)
                }
            }
        }
        crossedCells = crossedCells + extra
    }

    // Welk personage hoort in de huidige stap aan bod (Eva=1, Daan=2, Lotte=3, Bas=0)
    val activeTutorialPersonIdx: Int? = when (stepIndex) {
        0 -> 1 // Eva
        1 -> 2 // Daan
        2 -> 3 // Lotte
        3 -> 0 // Bas
        else -> null
    }

    // Alleen het doelvak oplichtend als de speler eerst op het profiel onder de kaart heeft gedrukt
    val highlightedTarget: Pair<Int, Int>? = when (stepIndex) {
        0 -> if (1 in viewedPersonIndices && (0 to 3) !in placedMap) 0 to 3 else null
        1 -> if (2 in viewedPersonIndices && (3 to 2) !in placedMap) 3 to 2 else null
        2 -> if (3 in viewedPersonIndices && (2 to 0) !in placedMap) 2 to 0 else null
        3 -> if (0 in viewedPersonIndices && (1 to 1) !in placedMap) 1 to 1 else null
        else -> null
    }

    val isCurrentStepComplete = when (stepIndex) {
        0 -> (0 to 3) in placedMap
        1 -> (3 to 2) in placedMap
        2 -> (2 to 0) in placedMap
        3 -> (1 to 1) in placedMap
        else -> isSolved
    }

    val inspectedPerson = inspectedPersonIndex?.let { idx ->
        tutorialPersons.firstOrNull { it.index == idx }
    }

    val cardBorder = cluedokuBorderColor(darkTheme)
    val cardShadow = cluedokuInkColor(darkTheme)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(cluedokuBackdropBrush(darkTheme))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWideTablet = maxWidth >= 720.dp
            val maxContentWidth = if (isWideTablet) 1060.dp else 560.dp
            val maxTutorialBoardSize = if (isWideTablet) {
                (maxHeight - 150.dp).coerceIn(280.dp, 440.dp)
            } else {
                340.dp
            }

            Column(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Bovenbalk: titel + voortgang + overslaan
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PersonPortraitAvatar(
                            avatarId = playerAvatar.avatarId,
                            gender = playerAvatar.gender,
                            ringColor = MaterialTheme.colorScheme.primary,
                            darkTheme = darkTheme,
                            size = 38.dp
                        )
                        Column {
                            Text(
                                text = "Detectivetraining",
                                fontFamily = FredokaFamily,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Stap ${stepIndex + 1} van 5 • Welkom, $detectiveName",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            onPlayTick()
                            onCompleteTutorial()
                        },
                        modifier = Modifier.testTag("tutorial_skip_button")
                    ) {
                        Text("Overslaan", fontFamily = FredokaFamily)
                    }
                }

                LinearProgressIndicator(
                    progress = { (stepIndex + 1) / 5f },
                    color = CluedokuCoral,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                // Instructiekaart per stap
                CluedokuComicCard(
                    cornerRadius = 16.dp,
                    backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else CluedokuCream,
                    borderColor = cardBorder,
                    shadowColor = cardShadow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AnimatedContent(targetState = stepIndex, label = "tutorial_step_card") { step ->
                        val (title, body) = when (step) {
                            0 -> "1. Lees Eva's aanwijzing onder de kaart" to
                                when {
                                    (0 to 3) in placedMap ->
                                        "Top! Eén persoon per rij, kolom en kamer: daarom worden B1, C2 en D2–D4 automatisch uitgesloten (×)."
                                    1 !in viewedPersonIndices ->
                                        "Tik hieronder op het profiel van Eva om haar aanwijzing te lezen. De meubels op de kaart zijn vaste oriëntatiepunten."
                                    else ->
                                        "Eva stond direct rechts naast de Open Haard (C1). Tik op D1 om haar te plaatsen!"
                                }
                            1 -> "2. Plaats tuinman Daan" to
                                when {
                                    (3 to 2) in placedMap ->
                                        "Uitstekend! Daan staat op C4 en sluit kolom C, rij 4 en de Serre direct uit."
                                    2 !in viewedPersonIndices ->
                                        "Tik op het profiel van Daan onder de kaart om te zien waar hij stond."
                                    else ->
                                        "Daan stond direct onder de Kamerplant (C3). Tik op C4 om Daan te plaatsen!"
                                }
                            2 -> "3. Plaats archivaris Lotte" to
                                when {
                                    (2 to 0) in placedMap ->
                                        "Mooi! Lotte staat op A3 in het Archief en sluit kolom A verder uit."
                                    3 !in viewedPersonIndices ->
                                        "Tik op het profiel van Lotte onder de kaart voor haar aanwijzing."
                                    else ->
                                        "Lotte stond direct boven de Boekenkast (A4). Tik op A3 om Lotte te plaatsen!"
                                }
                            3 -> "4. Vind de plek van slachtoffer Bas (†)" to
                                when {
                                    (1 to 1) in placedMap ->
                                        "Alle 4 de personen staan nu goed! Bekijk de rode stippellijn tussen Bas (B2) en Lotte (A3)."
                                    0 !in viewedPersonIndices ->
                                        "Tik op het profiel van Bas (†) onder de kaart om te lezen in welke kamer hij lag."
                                    else ->
                                        "Bas ligt in de Bibliotheek. A1 heeft het Bureau, B1 is rij 1 (Eva) en A2 is kolom A (Lotte) — dus alleen B2 is over!"
                                }
                            else -> "5. Ontmasker de moordenaar!" to
                                if (!isSolved) {
                                    "De moordenaar is altijd de enige verdachte die diagonaal naast het slachtoffer (Bas op B2) staat. Wie wijs je aan?"
                                } else {
                                    "Meesterlijk opgelost, $detectiveName! Je weet nu hoe aanwijzingen bij de profielen en meubels op de kaart samenwerken."
                                }
                        }

                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    tint = CluedokuCoral,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = title,
                                    fontFamily = FredokaFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Eventuele melding bij tik op meubel of verkeerd vakje
                AnimatedVisibility(
                    visible = infoMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val msg = infoMessage ?: ""
                    Surface(
                        color = if (infoIsError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (infoIsError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // 4x4 Oefenplattegrond in exact dezelfde frisse Cluedoku-stijl als het echte spel
                val boardCardBg = if (darkTheme) Color(0xFF221D30) else Color.White
                val wallInk = CluedokuInk
                val wallTrim = Color(0xFF473E59)
                val thinGridColor = Color(0x36231E2E)

                val tutorialBoardBlock: @Composable () -> Unit = {
                CluedokuComicCard(
                    cornerRadius = 18.dp,
                    borderWidth = 2.dp,
                    shadowOffsetX = 2.dp,
                    shadowOffsetY = 3.dp,
                    backgroundColor = boardCardBg,
                    borderColor = cardBorder,
                    shadowColor = cardShadow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 12.dp, top = 8.dp, bottom = 12.dp)
                    ) {
                        val coordStrip = 18.dp
                        val wallInset = 5.dp
                        val outerSize = (maxWidth - coordStrip).coerceAtMost(maxTutorialBoardSize)
                        val innerGridSize = outerSize - (wallInset * 2)

                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(start = coordStrip + wallInset, end = wallInset)
                                    .width(innerGridSize)
                            ) {
                                for (c in 0 until 4) {
                                    Text(
                                        text = ('A' + c).toString(),
                                        fontFamily = FredokaFamily,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(Modifier.height(2.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(
                                    modifier = Modifier
                                        .width(coordStrip)
                                        .padding(vertical = wallInset)
                                        .height(innerGridSize),
                                    verticalArrangement = Arrangement.SpaceEvenly,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    for (r in 0 until 4) {
                                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = (r + 1).toString(),
                                                fontFamily = FredokaFamily,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Box(modifier = Modifier.size(outerSize)) {
                                    // 1) Kamervloeren
                                    Canvas(
                                        modifier = Modifier
                                            .padding(wallInset)
                                            .fillMaxSize()
                                    ) {
                                        val cell = size.width / 4f
                                        for (r in 0 until 4) {
                                            for (c in 0 until 4) {
                                                val rm = tutorialRoomGrid[r][c]
                                                val baseBg = roomPalette[tutorialPaletteIndices[rm] % roomPalette.size]
                                                val hasTop = r == 0 || tutorialRoomGrid[r - 1][c] != rm
                                                val hasBottom = r == 3 || tutorialRoomGrid[r + 1][c] != rm
                                                val hasLeft = c == 0 || tutorialRoomGrid[r][c - 1] != rm
                                                val hasRight = c == 3 || tutorialRoomGrid[r][c + 1] != rm

                                                drawCleanMurdokuFloorCell(
                                                    x0 = c * cell,
                                                    y0 = r * cell,
                                                    cellW = cell,
                                                    cellH = cell,
                                                    row = r,
                                                    col = c,
                                                    baseColor = baseBg,
                                                    style = tutorialFloorStyles[rm],
                                                    darkTheme = darkTheme,
                                                    hasTopWall = hasTop,
                                                    hasBottomWall = hasBottom,
                                                    hasLeftWall = hasLeft,
                                                    hasRightWall = hasRight
                                                )
                                            }
                                        }

                                        // Oplichtend doelvakje nadat speler de profiel-aanwijzing heeft geopend
                                        highlightedTarget?.let { (tr, tc) ->
                                            drawRect(
                                                color = Color(0xFFF2B649).copy(alpha = pulseAlpha * 0.34f),
                                                topLeft = Offset(tc * cell + 3f, tr * cell + 3f),
                                                size = Size(cell - 6f, cell - 6f)
                                            )
                                            drawRect(
                                                color = Color(0xFFF2B649).copy(alpha = pulseAlpha),
                                                topLeft = Offset(tc * cell + 3f, tr * cell + 3f),
                                                size = Size(cell - 6f, cell - 6f),
                                                style = Stroke(width = 3.dp.toPx())
                                            )
                                        }

                                        // Diagonale verbindingslijn tussen Lotte (2,0) en Bas (1,1)
                                        if (stepIndex >= 3 && (2 to 0) in placedMap && (1 to 1) in placedMap) {
                                            drawLine(
                                                color = Color(0xFFD63232),
                                                start = Offset(0.5f * cell, 2.5f * cell),
                                                end = Offset(1.5f * cell, 1.5f * cell),
                                                strokeWidth = 3.2.dp.toPx(),
                                                cap = StrokeCap.Round,
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                                            )
                                        }
                                    }

                                    // 2) Meubel-landmarks, Polaroids & kruisjes
                                    Column(
                                        modifier = Modifier
                                            .padding(wallInset)
                                            .fillMaxSize()
                                    ) {
                                        for (r in 0 until 4) {
                                            Row(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxWidth()
                                            ) {
                                                for (c in 0 until 4) {
                                                    val furn = tutorialFurniture.firstOrNull { it.row == r && it.col == c }
                                                    val placedIdx = placedMap[r to c]
                                                    val isCrossed = (r to c) in crossedCells
                                                    val coordLabel = CellCoord(r, c).toCoordLabel()

                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .fillMaxHeight()
                                                            .testTag("tutorial_cell_${r}_${c}")
                                                            .semantics {
                                                                contentDescription = if (furn != null) {
                                                                    "Meubel ${furn.type.shortLabelNl} op $coordLabel"
                                                                } else {
                                                                    "Oefenvakje $coordLabel"
                                                                }
                                                            }
                                                            .clickable {
                                                                infoMessage = null
                                                                if (furn != null) {
                                                                    onPlayTick()
                                                                    infoIsError = false
                                                                    infoMessage = "Op ${furn.type.articleAndNameNl} ($coordLabel) kan niemand staan. Lees de aanwijzing door op het profiel onder de plattegrond te tikken."
                                                                    return@clickable
                                                                }

                                                                val expectedPerson = activeTutorialPersonIdx ?: return@clickable
                                                                val personObj = tutorialPersons.first { it.index == expectedPerson }
                                                                if (expectedPerson !in viewedPersonIndices) {
                                                                    infoIsError = true
                                                                    infoMessage = "Tik eerst op het profiel van ${personObj.name} onder de plattegrond om de aanwijzing te lezen."
                                                                    return@clickable
                                                                }
                                                                val (tr, tc) = personObj.targetCoord
                                                                if (r == tr && c == tc && (tr to tc) !in placedMap) {
                                                                    onPlayTick()
                                                                    placedMap = placedMap + ((tr to tc) to expectedPerson)
                                                                    markRowColRoomCrosses(tr, tc)
                                                                } else if ((tr to tc) !in placedMap) {
                                                                    infoIsError = true
                                                                    infoMessage = "${personObj.clueTextNl} Daarom hoort ${personObj.name} op ${CellCoord(tr, tc).toCoordLabel()}."
                                                                }
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (furn != null) {
                                                            val labelOnTop = (r == 3 && c in 0..1)
                                                            Box(
                                                                modifier = Modifier.fillMaxSize(),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                FurnitureGraphic(
                                                                    type = furn.type,
                                                                    size = 40.dp,
                                                                    darkTheme = darkTheme,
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
                                                                        fontSize = 7.2.sp,
                                                                        lineHeight = 8.sp,
                                                                        fontWeight = FontWeight.SemiBold,
                                                                        color = Color(0xFF1E1A16),
                                                                        maxLines = 1,
                                                                        softWrap = false,
                                                                        overflow = TextOverflow.Ellipsis
                                                                    )
                                                                }
                                                            }
                                                        } else if (placedIdx != null) {
                                                            val p = tutorialPersons.first { it.index == placedIdx }
                                                            CluedokuBoardToken(
                                                                name = p.name,
                                                                avatarId = p.avatarId,
                                                                gender = p.gender,
                                                                accentColor = suspectColors[p.colorIndex % suspectColors.size],
                                                                isVictim = p.isVictim,
                                                                darkTheme = darkTheme,
                                                                avatarSize = 28.dp
                                                            )
                                                        } else if (isCrossed) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Close,
                                                                contentDescription = "Uitgesloten",
                                                                tint = CluedokuInk,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // 3) Voorgrondlaag: rasterlijnen, afgeronde Cluedoku-muren & buitenramen
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val pad = wallInset.toPx()
                                        val gridW = size.width - pad * 2f
                                        val cell = gridW / 4f
                                        val thinPx = 0.9.dp.toPx()
                                        val wallPx = 3.5.dp.toPx()
                                        val trimPx = 0.9.dp.toPx()

                                        for (i in 1..3) {
                                            drawLine(thinGridColor, Offset(pad + i * cell, pad), Offset(pad + i * cell, pad + gridW), thinPx)
                                            drawLine(thinGridColor, Offset(pad, pad + i * cell), Offset(pad + gridW, pad + i * cell), thinPx)
                                        }

                                        // Muren (afgerond Cluedoku-kader)
                                        drawRoundRect(
                                            color = wallInk,
                                            topLeft = Offset(pad, pad),
                                            size = Size(gridW, gridW),
                                            cornerRadius = CornerRadius(10f, 10f),
                                            style = Stroke(width = wallPx, join = StrokeJoin.Round)
                                        )
                                        drawLine(wallInk, Offset(pad + cell * 2, pad), Offset(pad + cell * 2, pad + gridW), wallPx, cap = StrokeCap.Round)
                                        drawLine(wallInk, Offset(pad, pad + cell * 2), Offset(pad + gridW, pad + cell * 2), wallPx, cap = StrokeCap.Round)
                                        drawLine(wallTrim, Offset(pad + cell * 2, pad), Offset(pad + cell * 2, pad + gridW), trimPx)
                                        drawLine(wallTrim, Offset(pad, pad + cell * 2), Offset(pad + gridW, pad + cell * 2), trimPx)

                                        // Buitenramen
                                        val winThick = 5.2.dp.toPx()
                                        drawWallWindowCapsule(pad + 1.5f * cell, pad, cell * 0.62f, winThick, true, Color.White, wallInk)
                                        drawWallWindowCapsule(pad, pad + 1.5f * cell, cell * 0.62f, winThick, false, Color.White, wallInk)
                                        drawWallWindowCapsule(pad + gridW, pad + 2.5f * cell, cell * 0.62f, winThick, false, Color.White, wallInk)
                                    }

                                    // 4) Kamernaam-pillen gecentreerd op onderrand van elke kamer
                                    Layout(
                                        modifier = Modifier
                                            .padding(wallInset)
                                            .fillMaxSize(),
                                        content = {
                                            tutorialRoomNames.forEach { label ->
                                                Box(
                                                    modifier = Modifier
                                                        .background(Color.White, RoundedCornerShape(999.dp))
                                                        .border(1.3.dp, wallInk, RoundedCornerShape(999.dp))
                                                        .padding(horizontal = 7.dp, vertical = 1.5.dp)
                                                ) {
                                                    Text(
                                                        text = label,
                                                        fontFamily = FredokaFamily,
                                                        fontSize = 7.6.sp,
                                                        lineHeight = 9.sp,
                                                        letterSpacing = 0.45.sp,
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
                                        val cell = w / 4f
                                        val centers = listOf(1f to 2f, 3f to 2f, 1f to 4f, 3f to 4f)
                                        val placeables = measurables.map { it.measure(Constraints(maxWidth = (cell * 2f).roundToInt())) }
                                        layout(w, h) {
                                            placeables.forEachIndexed { idx, p ->
                                                val (cxFrac, cyFrac) = centers[idx]
                                                val cx = (cxFrac * cell).roundToInt()
                                                val cy = (cyFrac * cell).roundToInt()
                                                val px = (cx - p.width / 2).coerceIn(2, (w - p.width - 2).coerceAtLeast(2))
                                                val py = (cy - p.height / 2 - 2).coerceIn(0, (h - p.height).coerceAtLeast(0))
                                                p.placeRelative(px, py)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                } // einde tutorialBoardBlock

                val tutorialProfilesAndCluesBlock: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Profielenstrip DIRECT onder de kaart (identiek aan het echte spel!)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Personages • Tik voor aanwijzingen & plaatsing",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${placedMap.size}/4",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val profileChip: @Composable (TutorialPerson, Modifier) -> Unit = { person, itemMod ->
                        val isPlaced = person.index in placedMap.values
                        val isActiveTarget = activeTutorialPersonIdx == person.index && !isPlaced
                        val isInspecting = inspectedPersonIndex == person.index
                        val badgeColor = suspectColors[person.colorIndex % suspectColors.size]
                        val borderColor = when {
                            isInspecting -> CluedokuCoral
                            isActiveTarget -> CluedokuAmber.copy(alpha = pulseAlpha)
                            else -> cardBorder.copy(alpha = 0.7f)
                        }

                        Surface(
                            color = if (isInspecting) MaterialTheme.colorScheme.primaryContainer else if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
                            shape = RoundedCornerShape(14.dp),
                            modifier = itemMod
                                .border(
                                    width = if (isInspecting || isActiveTarget) 2.2.dp else 1.5.dp,
                                    color = borderColor,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onPlayTick()
                                    infoMessage = null
                                    inspectedPersonIndex = person.index
                                    viewedPersonIndices = viewedPersonIndices + person.index
                                }
                                .testTag("tutorial_profile_${person.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CluedokuSuspectToken(
                                    name = person.name,
                                    avatarId = person.avatarId,
                                    gender = person.gender,
                                    ringColor = badgeColor,
                                    badgeLetter = if (person.isVictim) "V" else person.name.first().uppercase(),
                                    isVictim = person.isVictim,
                                    isSelected = isInspecting,
                                    isPlaced = isPlaced,
                                    darkTheme = darkTheme,
                                    avatarSize = 40.dp
                                )
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = person.role,
                                            fontFamily = FredokaFamily,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isPlaced) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Geplaatst",
                                                tint = CluedokuSage,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "1 aanwijzing",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    if (isWideTablet) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            maxItemsInEachRow = 2
                        ) {
                            tutorialPersons.forEach { person ->
                                profileChip(person, Modifier.weight(1f))
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tutorialPersons.forEach { person ->
                                profileChip(person, Modifier)
                            }
                        }
                    }
                }

                // Aanwijzingenslot onder de profielenstrip (net als in PuzzleScreen!)
                if (inspectedPerson == null) {
                    CluedokuComicCard(
                        cornerRadius = 14.dp,
                        backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
                        borderColor = cardBorder,
                        shadowColor = cardShadow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = CluedokuCoral,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Tik op een personageprofiel hierboven om diens aanwijzing te bekijken.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    val badgeColor = suspectColors[inspectedPerson.colorIndex % suspectColors.size]
                    CluedokuComicCard(
                        cornerRadius = 14.dp,
                        backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
                        borderColor = cardBorder,
                        shadowColor = cardShadow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tutorial_profile_clue_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PersonPortraitAvatar(
                                    avatarId = inspectedPerson.avatarId,
                                    gender = inspectedPerson.gender,
                                    ringColor = badgeColor,
                                    isVictim = inspectedPerson.isVictim,
                                    darkTheme = darkTheme,
                                    size = 28.dp
                                )
                                Text(
                                    text = "Aanwijzing • ${inspectedPerson.name} (${inspectedPerson.role})",
                                    fontFamily = FredokaFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = "• ${inspectedPerson.clueTextNl}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                // Stap 5: Verdachte aanwijzen als dader
                AnimatedVisibility(visible = stepIndex == 4 && !isSolved) {
                    CluedokuComicCard(
                        cornerRadius = 16.dp,
                        backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
                        borderColor = cardBorder,
                        shadowColor = cardShadow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Gavel,
                                    contentDescription = null,
                                    tint = CluedokuCoral
                                )
                                Text(
                                    text = "Wie staat diagonaal naast Bas (B2)?",
                                    fontFamily = FredokaFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                tutorialPersons.filter { !it.isVictim }.forEach { suspect ->
                                    val chosen = selectedKiller == suspect.index
                                    Surface(
                                        color = if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(
                                                width = if (chosen) 2.dp else 1.2.dp,
                                                color = if (chosen) CluedokuCoral else cardBorder.copy(alpha = 0.6f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                selectedKiller = suspect.index
                                                if (suspect.index == 3) {
                                                    infoMessage = null
                                                    isSolved = true
                                                } else {
                                                    onPlayTick()
                                                    val pos = if (suspect.index == 1) "D1" else "C4"
                                                    infoIsError = true
                                                    infoMessage = "${suspect.name} staat op $pos en dus niet diagonaal naast Bas (B2). Kijk langs de rode stippellijn naar A3!"
                                                }
                                            }
                                            .testTag("tutorial_accuse_${suspect.name.lowercase()}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            CluedokuSuspectToken(
                                                name = suspect.name,
                                                avatarId = suspect.avatarId,
                                                gender = suspect.gender,
                                                ringColor = suspectColors[suspect.colorIndex % suspectColors.size],
                                                badgeLetter = suspect.name.first().uppercase(),
                                                isSelected = chosen,
                                                darkTheme = darkTheme,
                                                avatarSize = 42.dp
                                            )
                                            Text(
                                                text = suspect.role,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Opgelost-badge na stap 5
                AnimatedVisibility(visible = isSolved) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tutorial_completed_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Lotte (A3) staat als enige diagonaal naast Bas (B2). Je bent klaar voor alle 10.000 zaken!",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                // Navigatieknoppen onderaan
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (stepIndex > 0 && !isSolved) {
                        OutlinedButton(
                            onClick = {
                                onPlayTick()
                                infoMessage = null
                                stepIndex--
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Vorige")
                        }
                    } else {
                        Spacer(Modifier.width(4.dp))
                    }

                    if (stepIndex < 4) {
                        Button(
                            onClick = {
                                onPlayTick()
                                infoMessage = null
                                val nextStep = stepIndex + 1
                                stepIndex = nextStep
                                // Focus automatisch op het profiel van de volgende stap of houd leeg zodat gebruiker zelf tikt
                                inspectedPersonIndex = null
                            },
                            enabled = isCurrentStepComplete,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CluedokuCoral,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("tutorial_next_button")
                        ) {
                            Text(if (isCurrentStepComplete) "Volgende stap" else "Voltooi deze stap", fontFamily = FredokaFamily)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    } else if (isSolved) {
                        Button(
                            onClick = onCompleteTutorial,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CluedokuCoral,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("tutorial_finish_button")
                        ) {
                            Text("Start met spelen", fontFamily = FredokaFamily)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                } // einde right column
                } // einde tutorialProfilesAndCluesBlock

                if (isWideTablet) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(modifier = Modifier.weight(0.95f)) {
                            tutorialBoardBlock()
                        }
                        Box(modifier = Modifier.weight(1.05f)) {
                            tutorialProfilesAndCluesBlock()
                        }
                    }
                } else {
                    tutorialBoardBlock()
                    tutorialProfilesAndCluesBlock()
                }
            }
        }
    }
}
