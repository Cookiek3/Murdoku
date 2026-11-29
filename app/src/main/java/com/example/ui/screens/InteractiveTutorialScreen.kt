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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.DutchMysteryContent
import com.example.model.CellCoord
import com.example.model.FurnitureType
import com.example.model.PersonGender
import com.example.ui.components.FurnitureGraphic
import com.example.ui.components.PersonPortraitAvatar
import com.example.ui.components.PolaroidPortraitToken
import com.example.ui.theme.RoomPaletteDark
import com.example.ui.theme.RoomPaletteLight
import com.example.ui.theme.SuspectBadgeColors
import com.example.ui.theme.SuspectBadgeColorsDark

private data class TutorialPerson(
    val index: Int,
    val name: String,
    val role: String,
    val gender: PersonGender,
    val avatarId: Int,
    val colorIndex: Int,
    val isVictim: Boolean = false
)

private data class TutorialFurniture(
    val row: Int,
    val col: Int,
    val type: FurnitureType,
    val clueTitle: String,
    val clueBody: String
)

private val tutorialPersons = listOf(
    TutorialPerson(0, "Bas", "Slachtoffer", PersonGender.MAN, 4, 0, isVictim = true),
    TutorialPerson(1, "Eva", "Gastvrouw", PersonGender.VROUW, 1, 1),
    TutorialPerson(2, "Daan", "Tuinman", PersonGender.MAN, 2, 2),
    TutorialPerson(3, "Lotte", "Archivaris", PersonGender.VROUW, 3, 4)
)

private val tutorialFurniture = listOf(
    TutorialFurniture(
        row = 0,
        col = 0,
        type = FurnitureType.BUREAU,
        clueTitle = "Bureau (A1) onderzocht",
        clueBody = "Op een meubelstuk kan niemand staan, maar er ligt een notitie: 'Slachtoffer Bas is in mijn kamer, de Bibliotheek!'"
    ),
    TutorialFurniture(
        row = 0,
        col = 2,
        type = FurnitureType.OPEN_HAARD,
        clueTitle = "Open Haard (C1) onderzocht",
        clueBody = "Bij de warme gloed vind je een spoor: 'Eva stond direct rechts naast de Open Haard, dus op D1!'"
    ),
    TutorialFurniture(
        row = 2,
        col = 2,
        type = FurnitureType.PLANT,
        clueTitle = "Kamerplant (C3) onderzocht",
        clueBody = "Tussen de bladeren zit een briefje: 'Tuinman Daan stond direct onder mij op C4.'"
    ),
    TutorialFurniture(
        row = 3,
        col = 0,
        type = FurnitureType.BOEKENKAST,
        clueTitle = "Boekenkast (A4) onderzocht",
        clueBody = "Een boek steekt uit met de boodschap: 'Lotte stond direct boven de Boekenkast (op A3).'"
    )
)

// 4x4 Oefen-plattegrond: 4 duidelijke kamers (2x2 per kamer)
private val tutorialRoomGrid = listOf(
    listOf(0, 0, 1, 1),
    listOf(0, 0, 1, 1),
    listOf(2, 2, 3, 3),
    listOf(2, 2, 3, 3)
)

private val tutorialRoomNames = listOf("BIBLIOTHEEK", "SALON", "ARCHIEF", "SERRE")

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
    var inspectedFurniture by remember { mutableStateOf(emptySet<Pair<Int, Int>>()) }
    var latestDiscovery by remember { mutableStateOf<TutorialFurniture?>(null) }
    var placedMap by remember { mutableStateOf(emptyMap<Pair<Int, Int>, Int>()) }
    var crossedCells by remember { mutableStateOf(emptySet<Pair<Int, Int>>()) }
    var wrongTapMessage by remember { mutableStateOf<String?>(null) }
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
        initialValue = 0.40f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    BackHandler(enabled = stepIndex > 0 && !isSolved) {
        stepIndex = (stepIndex - 1).coerceAtLeast(0)
        wrongTapMessage = null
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

    // Bepaal welke vakjes op de 4x4 oefenkaart in de huidige stap oplichten
    val highlightedTargets: Set<Pair<Int, Int>> = when (stepIndex) {
        0 -> setOf(0 to 0, 0 to 2) - inspectedFurniture
        1 -> if ((0 to 3) !in placedMap) setOf(0 to 3) else emptySet()
        2 -> when {
            (2 to 2) !in inspectedFurniture -> setOf(2 to 2)
            (3 to 2) !in placedMap -> setOf(3 to 2)
            (1 to 1) !in placedMap -> setOf(1 to 1)
            else -> emptySet()
        }
        3 -> when {
            (3 to 0) !in inspectedFurniture && (2 to 0) !in placedMap -> setOf(3 to 0, 2 to 0)
            (2 to 0) !in placedMap -> setOf(2 to 0)
            else -> emptySet()
        }
        else -> emptySet()
    }

    val isCurrentStepComplete = when (stepIndex) {
        0 -> (0 to 0) in inspectedFurniture && (0 to 2) in inspectedFurniture
        1 -> (0 to 3) in placedMap
        2 -> (3 to 2) in placedMap && (1 to 1) in placedMap
        3 -> (2 to 0) in placedMap
        else -> isSolved
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        Text("Overslaan")
                    }
                }

                LinearProgressIndicator(
                    progress = { (stepIndex + 1) / 5f },
                    modifier = Modifier.fillMaxWidth()
                )

                // Instructiekaart per stap
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AnimatedContent(targetState = stepIndex, label = "tutorial_step_card") { step ->
                        val (title, body) = when (step) {
                            0 -> "1. Onderzoek de 3D-kamerobjecten" to
                                "Tik op het oplichtende Bureau (A1) en de Open Haard (C1) op de kaart. 3D-meubels zijn zelf bezet, maar verbergen aanwijzingen!"
                            1 -> "2. Plaats Eva & sluit vakjes uit" to
                                if ((0 to 3) !in placedMap) {
                                    "Volgens de Open Haard staat Eva direct rechts ervan. Tik op D1 om Eva te plaatsen!"
                                } else {
                                    "Top! Eén persoon per rij, kolom en kamer: daarom worden B1, D2–D4 en C2 automatisch uitgesloten (×)."
                                }
                            2 -> "3. Zoek de Plant & plaats Daan en Bas" to
                                when {
                                    (2 to 2) !in inspectedFurniture -> "Tik eerst op de 3D-Kamerplant (C3) om een nieuwe aanwijzing te vinden."
                                    (3 to 2) !in placedMap -> "Tik op C4 direct onder de Kamerplant om tuinman Daan te plaatsen!"
                                    (1 to 1) !in placedMap -> "In de Bibliotheek blijft nu alleen B2 vrij voor slachtoffer Bas (†). Tik op B2!"
                                    else -> "Uitstekend! Zowel Daan (C4) als slachtoffer Bas (B2) staan op hun juiste plek."
                                }
                            3 -> "4. Onderzoek de Boekenkast & plaats Lotte" to
                                if ((2 to 0) !in placedMap) {
                                    "Tik op de Boekenkast (A4) voor het laatste spoor, en tik daarna op A3 erboven om Lotte te plaatsen."
                                } else {
                                    "Alle vier de personen staan nu op de kaart! Kijk naar de rode diagonale lijn bij B2."
                                }
                            else -> "5. Ontmasker de moordenaar!" to
                                if (!isSolved) {
                                    "De moordenaar is altijd de enige verdachte die diagonaal naast het slachtoffer (Bas op B2) staat. Wie is het?"
                                } else {
                                    "Meesterlijk opgelost, $detectiveName! Je beheerst nu alle kneepjes van Murdoku en het onderzoeken van 3D-objecten."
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
                                    imageVector = if (step == 0 || step == 2) Icons.Rounded.Search else Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Gevonden 3D-object aanwijzing of melding
                AnimatedVisibility(
                    visible = latestDiscovery != null || wrongTapMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val discovery = latestDiscovery
                    val err = wrongTapMessage
                    if (err != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else if (discovery != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .testTag("tutorial_clue_discovery")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FurnitureGraphic(
                                    type = discovery.type,
                                    size = 34.dp,
                                    darkTheme = darkTheme
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = discovery.clueTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = discovery.clueBody,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }

                // Interactieve 4x4 oefenplattegrond met 3D meubels en diagonaal-visualisatie
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        val coordStrip = 18.dp
                        val boardSize = (maxWidth - coordStrip).coerceAtMost(320.dp)

                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(start = coordStrip)
                                    .width(boardSize)
                            ) {
                                for (c in 0 until 4) {
                                    Text(
                                        text = ('A' + c).toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(Modifier.height(4.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(
                                    modifier = Modifier
                                        .width(coordStrip)
                                        .height(boardSize),
                                    verticalArrangement = Arrangement.SpaceEvenly,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    for (r in 0 until 4) {
                                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = (r + 1).toString(),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Box(modifier = Modifier.size(boardSize)) {
                                    // Kamers & diagonale aanwijzingslijn
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val cell = size.width / 4f
                                        for (r in 0 until 4) {
                                            for (c in 0 until 4) {
                                                val rm = tutorialRoomGrid[r][c]
                                                drawRect(
                                                    color = roomPalette[rm % roomPalette.size],
                                                    topLeft = Offset(c * cell, r * cell),
                                                    size = Size(cell, cell)
                                                )
                                            }
                                        }
                                        // Rasterlijnen
                                        val gridColor = if (darkTheme) Color(0x45E5DEC9) else Color(0x3D1D1A16)
                                        for (i in 1..3) {
                                            drawLine(gridColor, Offset(i * cell, 0f), Offset(i * cell, size.height), 1.dp.toPx())
                                            drawLine(gridColor, Offset(0f, i * cell), Offset(size.width, i * cell), 1.dp.toPx())
                                        }
                                        // Dikke kamermuren
                                        val wallColor = if (darkTheme) Color(0xFF141210) else Color(0xFF1D1A16)
                                        val wallStroke = 3.2.dp.toPx()
                                        drawRect(wallColor, style = Stroke(wallStroke))
                                        drawLine(wallColor, Offset(cell * 2, 0f), Offset(cell * 2, size.height), wallStroke)
                                        drawLine(wallColor, Offset(0f, cell * 2), Offset(size.width, cell * 2), wallStroke)

                                        // Oplichtende doelvakken
                                        highlightedTargets.forEach { (tr, tc) ->
                                            drawRect(
                                                color = Color(0xFFF2B649).copy(alpha = pulseAlpha * 0.34f),
                                                topLeft = Offset(tc * cell + 3f, tr * cell + 3f),
                                                size = Size(cell - 6f, cell - 6f)
                                            )
                                            drawRect(
                                                color = Color(0xFFF2B649).copy(alpha = pulseAlpha),
                                                topLeft = Offset(tc * cell + 3f, tr * cell + 3f),
                                                size = Size(cell - 6f, cell - 6f),
                                                style = Stroke(width = 2.8.dp.toPx())
                                            )
                                        }

                                        // Diagonale verbindingslijn tussen Lotte (2,0) en Bas (1,1) in stap 4/5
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

                                    // Interactieve cellen
                                    Column(modifier = Modifier.fillMaxSize()) {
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
                                                    val roomLabel = when {
                                                        r == 1 && c == 0 -> tutorialRoomNames[0]
                                                        r == 1 && c == 2 -> tutorialRoomNames[1]
                                                        r == 3 && c == 1 -> tutorialRoomNames[2]
                                                        r == 3 && c == 3 -> tutorialRoomNames[3]
                                                        else -> null
                                                    }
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
                                                                wrongTapMessage = null
                                                                if (furn != null) {
                                                                    onPlayTick()
                                                                    inspectedFurniture = inspectedFurniture + (r to c)
                                                                    latestDiscovery = furn
                                                                    return@clickable
                                                                }

                                                                when (stepIndex) {
                                                                    0 -> {
                                                                        wrongTapMessage = "Tik in deze stap op de twee oplichtende 3D-meubels (A1 en C1) om aanwijzingen te vinden."
                                                                    }
                                                                    1 -> {
                                                                        if (r == 0 && c == 3) {
                                                                            onPlayTick()
                                                                            placedMap = placedMap + ((0 to 3) to 1)
                                                                            markRowColRoomCrosses(0, 3)
                                                                        } else {
                                                                            wrongTapMessage = "Kijk naar de aanwijzing van de Open Haard (C1): Eva hoort direct rechts op D1."
                                                                        }
                                                                    }
                                                                    2 -> {
                                                                        when {
                                                                            (2 to 2) !in inspectedFurniture -> {
                                                                                wrongTapMessage = "Onderzoek eerst de oplichtende 3D-Kamerplant (C3)!"
                                                                            }
                                                                            (3 to 2) !in placedMap -> {
                                                                                if (r == 3 && c == 2) {
                                                                                    onPlayTick()
                                                                                    placedMap = placedMap + ((3 to 2) to 2)
                                                                                    markRowColRoomCrosses(3, 2)
                                                                                } else {
                                                                                    wrongTapMessage = "Daan staat direct onder de Kamerplant (C3), op vakje C4."
                                                                                }
                                                                            }
                                                                            (1 to 1) !in placedMap -> {
                                                                                if (r == 1 && c == 1) {
                                                                                    onPlayTick()
                                                                                    placedMap = placedMap + ((1 to 1) to 0)
                                                                                    markRowColRoomCrosses(1, 1)
                                                                                } else {
                                                                                    wrongTapMessage = "In de Bibliotheek is alleen B2 nog over voor slachtoffer Bas."
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                    3 -> {
                                                                        if (r == 2 && c == 0 && (2 to 0) !in placedMap) {
                                                                            onPlayTick()
                                                                            placedMap = placedMap + ((2 to 0) to 3)
                                                                            markRowColRoomCrosses(2, 0)
                                                                        } else if ((2 to 0) !in placedMap) {
                                                                            wrongTapMessage = "Tik op A3 direct boven de Boekenkast (A4) om Lotte te plaatsen."
                                                                        }
                                                                    }
                                                                }
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (furn != null) {
                                                            FurnitureGraphic(
                                                                type = furn.type,
                                                                size = 44.dp,
                                                                darkTheme = darkTheme
                                                            )
                                                            if ((r to c) in inspectedFurniture) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.CheckCircle,
                                                                    contentDescription = "Onderzocht",
                                                                    tint = MaterialTheme.colorScheme.tertiary,
                                                                    modifier = Modifier
                                                                        .align(Alignment.TopEnd)
                                                                        .padding(3.dp)
                                                                        .size(14.dp)
                                                                )
                                                            }
                                                        } else if (placedIdx != null) {
                                                            val p = tutorialPersons[placedIdx]
                                                            PolaroidPortraitToken(
                                                                name = p.name,
                                                                avatarId = p.avatarId,
                                                                gender = p.gender,
                                                                accentColor = suspectColors[p.colorIndex % suspectColors.size],
                                                                isVictim = p.isVictim,
                                                                darkTheme = darkTheme,
                                                                tiltDegrees = if (placedIdx % 2 == 0) -3f else 3f,
                                                                avatarSize = 28.dp,
                                                                modifier = Modifier.width(42.dp)
                                                            )
                                                        } else if (isCrossed) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(22.dp)
                                                                    .clip(CircleShape)
                                                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.Close,
                                                                    contentDescription = "Uitgesloten",
                                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    modifier = Modifier.size(15.dp)
                                                                )
                                                            }
                                                        }

                                                        if (roomLabel != null) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.BottomCenter)
                                                                    .padding(bottom = 2.dp)
                                                                    .background(
                                                                        color = if (darkTheme) Color(0xFF1F1C18) else Color(0xFFFCF9F2),
                                                                        shape = RoundedCornerShape(999.dp)
                                                                    )
                                                                    .border(
                                                                        1.dp,
                                                                        if (darkTheme) Color(0xFFD0C4B0) else Color(0xFF1D1A16),
                                                                        RoundedCornerShape(999.dp)
                                                                    )
                                                                    .padding(horizontal = 4.dp, vertical = 0.5.dp)
                                                            ) {
                                                                Text(
                                                                    text = roomLabel,
                                                                    fontSize = 6.2.sp,
                                                                    lineHeight = 7.5.sp,
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    color = if (darkTheme) Color(0xFFF5EFE4) else Color(0xFF1B1814)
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

                // Stap 5: Verdachte aanwijzen als dader
                AnimatedVisibility(visible = stepIndex == 4 && !isSolved) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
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
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Wie staat diagonaal naast Bas (B2)?",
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
                                                width = if (chosen) 2.dp else 1.dp,
                                                color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                selectedKiller = suspect.index
                                                if (suspect.index == 3) {
                                                    wrongTapMessage = null
                                                    isSolved = true
                                                } else {
                                                    onPlayTick()
                                                    val pos = if (suspect.index == 1) "D1" else "C4"
                                                    wrongTapMessage = "${suspect.name} staat op $pos en dus niet diagonaal naast Bas (B2). Kijk langs de rode stippellijn naar A3!"
                                                }
                                            }
                                            .testTag("tutorial_accuse_${suspect.name.lowercase()}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            PolaroidPortraitToken(
                                                name = suspect.name,
                                                avatarId = suspect.avatarId,
                                                gender = suspect.gender,
                                                accentColor = suspectColors[suspect.colorIndex % suspectColors.size],
                                                darkTheme = darkTheme,
                                                avatarSize = 26.dp,
                                                modifier = Modifier.width(44.dp)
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
                                text = "Lotte (A3) staat als enige diagonaal naast Bas (B2). Je bent klaar voor de echte dossiers!",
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
                                wrongTapMessage = null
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
                                wrongTapMessage = null
                                stepIndex++
                            },
                            enabled = isCurrentStepComplete,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("tutorial_next_button")
                        ) {
                            Text(if (isCurrentStepComplete) "Volgende stap" else "Voltooi deze stap")
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    } else if (isSolved) {
                        Button(
                            onClick = onCompleteTutorial,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("tutorial_finish_button")
                        ) {
                            Text("Start met spelen")
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
