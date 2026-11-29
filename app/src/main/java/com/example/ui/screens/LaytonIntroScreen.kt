package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.DutchMysteryContent
import com.example.model.PersonGender
import com.example.ui.components.PersonPortraitAvatar
import com.example.ui.components.PolaroidPortraitToken
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.delay

private data class LaytonStoryChapter(
    val chapterLabel: String,
    val speaker: String,
    val title: String,
    val body: String
)

private val laytonChapters = listOf(
    LaytonStoryChapter(
        chapterLabel = "HOOFDSTUK I • EEN MYSTERIEUZE BRIEF",
        speaker = "De Verteller",
        title = "Mist boven de grachten...",
        body = "Het is een kille, mistige avond wanneer de postbode een zware envelop door je brievenbus schuift. Op het dikke perkament schittert een dieprood lakzegel. Iemand op Landgoed De Eik roept dringend jouw hulp in..."
    ),
    LaytonStoryChapter(
        chapterLabel = "HOOFDSTUK II • DE KUNST VAN DEDUCTIE",
        speaker = "Hoofdinspecteur",
        title = "Elk detail vormt een aanwijzing",
        body = "De gasten wijzen allemaal naar elkaar, maar één ding liegt nooit: de plattegrond van het landgoed. Kijk naar de kamers, de meubels en elke getuigenis. Want zoals een ware meesterdetective weet: elk raadsel heeft één enkele oplossing!"
    ),
    LaytonStoryChapter(
        chapterLabel = "HOOFDSTUK III • TEKEN HET DOSSIER",
        speaker = "Jouw Paspoort",
        title = "Wie neemt deze zaak aan?",
        body = "Voordat we de zegel verbreken en de deuren van het landgoed openen: onder welke naam en met welk portret mag jouw detectivebureau bekendstaan?"
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LaytonIntroScreen(
    initialName: String,
    initialAvatarId: Int,
    darkTheme: Boolean,
    onPlayTick: () -> Unit = {},
    onCompleteIntro: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var pageIndex by remember { mutableIntStateOf(0) }
    var detectiveName by remember {
        mutableStateOf(if (initialName == "Inspecteur") "" else initialName)
    }
    var selectedAvatarId by remember { mutableIntStateOf(initialAvatarId) }

    val chapter = laytonChapters[pageIndex]
    var visibleChars by remember(pageIndex) { mutableIntStateOf(0) }

    // Typewriter-animatie zoals in Professor Layton
    LaunchedEffect(pageIndex) {
        visibleChars = 0
        val full = chapter.body
        while (visibleChars < full.length) {
            visibleChars += 2
            delay(16L)
        }
        visibleChars = full.length
    }

    BackHandler(enabled = pageIndex > 0) {
        pageIndex = (pageIndex - 1).coerceAtLeast(0)
    }

    val isTyping = visibleChars < chapter.body.length
    val displayedText = chapter.body.take(visibleChars)

    val selectedOption = remember(selectedAvatarId) {
        DutchMysteryContent.detectiveProfiles.firstOrNull { it.avatarId == selectedAvatarId }
            ?: DutchMysteryContent.detectiveProfiles.first()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "layton_glow")
    val lanternPulse by infiniteTransition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lantern_pulse"
    )
    val bobOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )

    val skyBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF101927),
            Color(0xFF1E2D40),
            Color(0xFF313B47),
            Color(0xFF2B221D)
        )
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(skyBrush)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isTablet = maxWidth >= 720.dp
        val sceneHeight = if (isTablet) 250.dp else 205.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isTablet) 760.dp else 620.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Bovenste rij: titel & overslaan-knop
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xCC241C16),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.border(1.dp, Color(0xFFB58838), RoundedCornerShape(999.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFE7BD63),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "MURDOKU NL • PROLOOG",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF6E7C8)
                        )
                    }
                }

                if (pageIndex < laytonChapters.lastIndex) {
                    TextButton(
                        onClick = {
                            onPlayTick()
                            pageIndex = laytonChapters.lastIndex
                        },
                        modifier = Modifier.testTag("intro_skip_button")
                    ) {
                        Text(
                            text = "Naar profiel ▸",
                            color = Color(0xFFE8D5B0),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Atmosferische Layton-scène Canvas (klokkentoren, landhuis, lantaarn, lakzegel-envelop)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(sceneHeight)
                    .clip(RoundedCornerShape(18.dp))
                    .border(2.dp, Color(0xFF9C722B), RoundedCornerShape(18.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Nachtelijke hemel & maanlicht
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF0E1624), Color(0xFF1D2C42), Color(0xFF39424B))
                        )
                    )
                    // Maan + halo
                    drawCircle(
                        color = Color(0x28FFF2C6),
                        radius = w * 0.14f * lanternPulse,
                        center = Offset(w * 0.80f, h * 0.24f)
                    )
                    drawCircle(
                        color = Color(0xFFF7E9C4),
                        radius = w * 0.065f,
                        center = Offset(w * 0.80f, h * 0.24f)
                    )

                    // Sterren
                    val stars = listOf(
                        0.12f to 0.16f, 0.26f to 0.11f, 0.44f to 0.19f,
                        0.61f to 0.12f, 0.90f to 0.14f, 0.34f to 0.28f
                    )
                    stars.forEach { (sx, sy) ->
                        drawCircle(
                            color = Color(0xAAFFF5DC),
                            radius = 2.2f,
                            center = Offset(w * sx, h * sy)
                        )
                    }

                    // Klokkentoren & landhuis silhouet (Professor Layton knipoog)
                    val manorPath = Path().apply {
                        moveTo(0f, h)
                        lineTo(0f, h * 0.64f)
                        lineTo(w * 0.14f, h * 0.50f)
                        lineTo(w * 0.28f, h * 0.64f)
                        lineTo(w * 0.36f, h * 0.64f)
                        lineTo(w * 0.36f, h * 0.32f)
                        lineTo(w * 0.43f, h * 0.16f) // torenspits
                        lineTo(w * 0.50f, h * 0.32f)
                        lineTo(w * 0.50f, h * 0.58f)
                        lineTo(w * 0.72f, h * 0.52f)
                        lineTo(w * 0.86f, h * 0.60f)
                        lineTo(w, h * 0.58f)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(manorPath, color = Color(0xFF151922))

                    // Verlichte klok in de toren
                    drawCircle(
                        color = Color(0xFFF2D48E),
                        radius = w * 0.036f,
                        center = Offset(w * 0.43f, h * 0.38f)
                    )
                    drawLine(
                        color = Color(0xFF231D18),
                        start = Offset(w * 0.43f, h * 0.38f),
                        end = Offset(w * 0.43f, h * 0.355f),
                        strokeWidth = 2.2f
                    )
                    drawLine(
                        color = Color(0xFF231D18),
                        start = Offset(w * 0.43f, h * 0.38f),
                        end = Offset(w * 0.45f, h * 0.39f),
                        strokeWidth = 2.0f
                    )

                    // Warme verlichte landhuisramen
                    val windowGlow = Color(0xFFE6B65C)
                    listOf(0.11f to 0.68f, 0.17f to 0.68f, 0.62f to 0.66f, 0.68f to 0.66f).forEach { (wx, wy) ->
                        drawRoundRect(
                            color = windowGlow,
                            topLeft = Offset(w * wx, h * wy),
                            size = Size(w * 0.032f, h * 0.08f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }

                    // Straatlantaarn links met gouden gloed
                    drawLine(
                        color = Color(0xFF0E1015),
                        start = Offset(w * 0.18f, h),
                        end = Offset(w * 0.18f, h * 0.44f),
                        strokeWidth = 5f
                    )
                    drawCircle(
                        color = Color(0x38FFCF6B),
                        radius = w * 0.11f * lanternPulse,
                        center = Offset(w * 0.18f, h * 0.42f)
                    )
                    drawCircle(
                        color = Color(0xFFFFDE8A),
                        radius = w * 0.024f,
                        center = Offset(w * 0.18f, h * 0.42f)
                    )

                    // Voorgrond: Miststrook & bureau-oppervlak
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xB8281D15)),
                            startY = h * 0.65f,
                            endY = h
                        )
                    )

                    // In hoofdstuk I & II: De Mysterieuze Envelop met rood lakzegel
                    if (pageIndex < 2) {
                        val envW = w * 0.42f
                        val envH = h * 0.38f
                        val ex = w * 0.5f - envW / 2f
                        val ey = h * 0.54f
                        drawRoundRect(
                            color = Color(0x3D000000),
                            topLeft = Offset(ex + 6f, ey + 8f),
                            size = Size(envW, envH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawRoundRect(
                            color = Color(0xFFF3E6CA),
                            topLeft = Offset(ex, ey),
                            size = Size(envW, envH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawRoundRect(
                            color = Color(0xFF6E5332),
                            topLeft = Offset(ex, ey),
                            size = Size(envW, envH),
                            cornerRadius = CornerRadius(10f, 10f),
                            style = Stroke(width = 2.4f)
                        )
                        // Envelopflap
                        val flap = Path().apply {
                            moveTo(ex, ey)
                            lineTo(ex + envW / 2f, if (pageIndex == 0) ey + envH * 0.56f else ey - envH * 0.34f)
                            lineTo(ex + envW, ey)
                            close()
                        }
                        drawPath(flap, color = Color(0xFFE7D6B1))
                        drawPath(flap, color = Color(0xFF6E5332), style = Stroke(width = 2.0f))

                        if (pageIndex == 0) {
                            // Rood lakzegel
                            val sealCenter = Offset(ex + envW / 2f, ey + envH * 0.54f)
                            drawCircle(color = Color(0xFF9E2324), radius = envH * 0.19f, center = sealCenter)
                            drawCircle(
                                color = Color(0xFF6B1314),
                                radius = envH * 0.19f,
                                center = sealCenter,
                                style = Stroke(width = 2f)
                            )
                        } else {
                            // Vergrootglas naast geopende brief
                            val glassCenter = Offset(ex + envW * 0.82f, ey + envH * 0.56f)
                            drawLine(
                                color = Color(0xFF5D3A22),
                                start = glassCenter,
                                end = Offset(glassCenter.x + 28f, glassCenter.y + 24f),
                                strokeWidth = 8f,
                                cap = StrokeCap.Round
                            )
                            drawCircle(color = Color(0xAAD3ECF7), radius = 22f, center = glassCenter)
                            drawCircle(
                                color = Color(0xFFD4A346),
                                radius = 22f,
                                center = glassCenter,
                                style = Stroke(width = 4.5f)
                            )
                        }
                    }
                }

                // In hoofdstuk III: live Polaroid Detectivepaspoort in de scène!
                if (pageIndex == 2) {
                    val previewName = detectiveName.trim().ifEmpty { "Inspecteur" }
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(14.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xE8FAF4E6))
                            .border(2.dp, Color(0xFF8C6422), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PolaroidPortraitToken(
                            name = previewName,
                            avatarId = selectedOption.avatarId,
                            gender = selectedOption.gender,
                            accentColor = Color(0xFF9E2A2B),
                            darkTheme = false,
                            tiltDegrees = -3f,
                            avatarSize = 54.dp,
                            modifier = Modifier.width(74.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "DETECTIVEPASPOORT",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF8C6422)
                            )
                            Text(
                                text = previewName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E1A16)
                            )
                            Text(
                                text = selectedOption.labelNl,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF5D5346)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Professor Layton stijl dialoogkader
            val boxBg = if (darkTheme) Color(0xFF1F1B17) else Color(0xFFF8F1E1)
            val boxText = if (darkTheme) Color(0xFFF3ECE0) else Color(0xFF1E1B16)
            val boxMuted = if (darkTheme) Color(0xFFBBA98E) else Color(0xFF5D5346)

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = boxBg,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, Color(0xFF9E742B), RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = pageIndex < 2) {
                        if (isTyping) {
                            visibleChars = chapter.body.length
                        } else {
                            onPlayTick()
                            pageIndex++
                        }
                    }
                    .testTag("layton_dialogue_box")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(0xFF28485A),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = chapter.speaker,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFAF6EE),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "${pageIndex + 1} / ${laytonChapters.size}",
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = boxMuted
                        )
                    }

                    Text(
                        text = chapter.chapterLabel,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB57C1E)
                    )

                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = boxText
                    )

                    Text(
                        text = displayedText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = if (pageIndex == 0) FontStyle.Italic else FontStyle.Normal,
                        color = boxText,
                        lineHeight = 22.sp
                    )

                    // Hoofdstuk 3: Naam invoeren & profielfoto kiezen
                    AnimatedVisibility(visible = pageIndex == 2) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            OutlinedTextField(
                                value = detectiveName,
                                onValueChange = { if (it.length <= 28) detectiveName = it },
                                label = { Text("Jouw detectivenaam") },
                                placeholder = { Text("Bijv. Inspecteur De Vries") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("intro_name_input")
                            )

                            Text(
                                text = "Kies jouw profielfoto (man of vrouw):",
                                style = MaterialTheme.typography.labelLarge,
                                color = boxText
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                DutchMysteryContent.detectiveProfiles.forEach { option ->
                                    val isChosen = selectedAvatarId == option.avatarId
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isChosen) Color(0x33B57C1E) else Color.Transparent
                                            )
                                            .border(
                                                width = if (isChosen) 1.6.dp else 1.dp,
                                                color = if (isChosen) Color(0xFFB57C1E) else boxMuted.copy(alpha = 0.35f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                onPlayTick()
                                                selectedAvatarId = option.avatarId
                                            }
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                            .testTag("intro_avatar_${option.avatarId}")
                                    ) {
                                        Box(contentAlignment = Alignment.TopEnd) {
                                            PersonPortraitAvatar(
                                                avatarId = option.avatarId,
                                                gender = option.gender,
                                                ringColor = if (isChosen) Color(0xFFB57C1E) else boxMuted,
                                                darkTheme = darkTheme,
                                                size = 46.dp
                                            )
                                            if (isChosen) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = "Gekozen",
                                                    tint = Color(0xFF2E6F40),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = if (option.gender == PersonGender.MAN) "Man" else "Vrouw",
                                            fontSize = 11.sp,
                                            fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isChosen) Color(0xFFB57C1E) else boxMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Navigatieknoppen onderaan het dialoogvenster
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (pageIndex > 0) {
                            OutlinedButton(
                                onClick = {
                                    onPlayTick()
                                    pageIndex--
                                }
                            ) {
                                Text("Vorige")
                            }
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }

                        if (pageIndex < laytonChapters.lastIndex) {
                            Button(
                                onClick = {
                                    if (isTyping) {
                                        visibleChars = chapter.body.length
                                    } else {
                                        onPlayTick()
                                        pageIndex++
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF9E2A2B),
                                    contentColor = Color(0xFFFAF6EE)
                                ),
                                modifier = Modifier.testTag("intro_next_button")
                            ) {
                                Text(if (isTyping) "Toon tekst" else "Volgende ▸")
                                if (!isTyping) {
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "▾",
                                        modifier = Modifier.padding(top = bobOffset.dp.coerceAtMost(3.dp))
                                    )
                                }
                            }
                        } else {
                            Button(
                                onClick = {
                                    val finalName = detectiveName.trim().ifEmpty { "Inspecteur" }
                                    onCompleteIntro(finalName, selectedAvatarId)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2E6F40),
                                    contentColor = Color(0xFFFAF6EE)
                                ),
                                modifier = Modifier.testTag("intro_start_button")
                            ) {
                                Text("Open mijn eerste zaak")
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}
