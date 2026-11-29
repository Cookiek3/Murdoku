package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PersonGender

private data class PortraitStyle(
    val bg: Color,
    val skin: Color,
    val hair: Color,
    val outfit: Color,
    val accent: Color,
    val hairStyle: Int, // 0=bob, 1=longWavy, 2=bun, 3=curlyBob, 4=shortParted, 5=slicked, 6=shortCurly, 7=silverSide
    val hasGlasses: Boolean,
    val hasBeardOrMustache: Int, // 0=none, 1=mustache, 2=beard
    val hasHat: Boolean,
    val hasEarrings: Boolean
)

private val skinTones = listOf(
    Color(0xFFF6D5BE),
    Color(0xFFEAC0A2),
    Color(0xFFD29B74),
    Color(0xFFA96E4B),
    Color(0xFF7B4B32),
    Color(0xFFFCE2CE)
)

private val hairColors = listOf(
    Color(0xFF2B211B), // Donkerbruin
    Color(0xFF5A3724), // Kastanje
    Color(0xFFB87A3D), // Honingblond
    Color(0xFF9E3F24), // Koperrood
    Color(0xFF1A191B), // Gitzwart
    Color(0xFF8C8984), // Zilvergrijs
    Color(0xFF423229)  // Espresso
)

private val outfitColors = listOf(
    Color(0xFF2B4257), // Marineblauw
    Color(0xFF7A282B), // Bordeaux
    Color(0xFF2E5941), // Bosgroen
    Color(0xFF543C61), // Pruim
    Color(0xFF825D2A), // Camel/Trenchcoat
    Color(0xFF33363B), // Antraciet
    Color(0xFF205B63)  // Petrol
)

private val studioBackgrounds = listOf(
    Color(0xFFE7DFCF),
    Color(0xFFDCE6ED),
    Color(0xFFE1EBDC),
    Color(0xFFF0DEDC),
    Color(0xFFEAE1F0),
    Color(0xFFF1E8D2)
)

private fun styleForAvatar(avatarId: Int, gender: PersonGender): PortraitStyle {
    val seed = kotlin.math.abs(avatarId * 37 + if (gender == PersonGender.VROUW) 11 else 29)
    val isDetective = avatarId in 50..59
    val bg = studioBackgrounds[seed % studioBackgrounds.size]
    val skin = skinTones[(seed + avatarId) % skinTones.size]
    val hair = hairColors[(seed * 3 + avatarId) % hairColors.size]
    val outfit = if (isDetective) Color(0xFF7A5B36) else outfitColors[(seed * 5 + avatarId) % outfitColors.size]
    val accent = if (isDetective) Color(0xFFD4A346) else Color(0xFFFAF6EE)

    val hairStyle = if (gender == PersonGender.VROUW) {
        avatarId % 4 // 0=bob, 1=longWavy, 2=bun, 3=curlyBob
    } else {
        4 + (avatarId % 4) // 4=shortParted, 5=slicked, 6=shortCurly, 7=silverSide
    }

    val hasGlasses = (avatarId % 3 == 1)
    val facialHair = if (gender == PersonGender.MAN) {
        when (avatarId % 4) {
            1 -> 1 // snor
            2 -> 2 // baard
            else -> 0
        }
    } else 0
    val hasHat = isDetective && (avatarId % 2 == 0)
    val hasEarrings = (gender == PersonGender.VROUW) && (avatarId % 2 == 0)

    return PortraitStyle(
        bg = bg,
        skin = skin,
        hair = hair,
        outfit = outfit,
        accent = accent,
        hairStyle = hairStyle,
        hasGlasses = hasGlasses,
        hasBeardOrMustache = facialHair,
        hasHat = hasHat,
        hasEarrings = hasEarrings
    )
}

@Composable
fun PersonPortraitAvatar(
    avatarId: Int,
    gender: PersonGender,
    ringColor: Color,
    isVictim: Boolean = false,
    darkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme(),
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val style = styleForAvatar(avatarId, gender)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(width = (if (size >= 36.dp) 2.dp else 1.5.dp), color = ringColor, shape = CircleShape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f

            // Studio-achtergrond (gedempt in donkere modus om verblinding te voorkomen)
            val studioBg = if (darkTheme) {
                if (isVictim) Color(0xFF472527) else Color(0xFF2B2823)
            } else {
                if (isVictim) Color(0xFFF6DFDF) else style.bg
            }
            drawCircle(color = studioBg)

            // Schouders / Kleding
            val shoulderTop = h * 0.72f
            drawOval(
                color = style.outfit,
                topLeft = Offset(w * 0.14f, shoulderTop),
                size = Size(w * 0.72f, h * 0.44f)
            )
            // Kraag / Sjaal / Stropdas accent
            val collarPath = Path().apply {
                moveTo(cx - w * 0.11f, shoulderTop + h * 0.02f)
                lineTo(cx, shoulderTop + h * 0.14f)
                lineTo(cx + w * 0.11f, shoulderTop + h * 0.02f)
                close()
            }
            drawPath(collarPath, color = style.accent)

            // Nek
            drawRect(
                color = style.skin.copy(alpha = 0.92f),
                topLeft = Offset(cx - w * 0.09f, h * 0.59f),
                size = Size(w * 0.18f, h * 0.16f)
            )

            // Achterste haarlaag (vrouwen met lang/krullend haar of knotje)
            when (style.hairStyle) {
                0 -> { // Bob
                    drawRoundRect(
                        color = style.hair,
                        topLeft = Offset(cx - w * 0.27f, h * 0.24f),
                        size = Size(w * 0.54f, h * 0.42f),
                        cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
                    )
                }
                1 -> { // Lang golvend
                    drawRoundRect(
                        color = style.hair,
                        topLeft = Offset(cx - w * 0.28f, h * 0.22f),
                        size = Size(w * 0.56f, h * 0.52f),
                        cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
                    )
                }
                2 -> { // Knotje bovenop
                    drawCircle(
                        color = style.hair,
                        radius = w * 0.13f,
                        center = Offset(cx, h * 0.17f)
                    )
                    drawCircle(
                        color = style.hair,
                        radius = w * 0.24f,
                        center = Offset(cx, h * 0.37f)
                    )
                }
                3 -> { // Krullende bob
                    val curls = listOf(
                        Offset(cx - w * 0.22f, h * 0.36f),
                        Offset(cx + w * 0.22f, h * 0.36f),
                        Offset(cx - w * 0.23f, h * 0.49f),
                        Offset(cx + w * 0.23f, h * 0.49f),
                        Offset(cx, h * 0.27f)
                    )
                    curls.forEach { pos ->
                        drawCircle(color = style.hair, radius = w * 0.14f, center = pos)
                    }
                }
            }

            // Oorbellen (indien vrouw)
            if (style.hasEarrings) {
                drawCircle(color = Color(0xFFF6E7C8), radius = w * 0.035f, center = Offset(cx - w * 0.22f, h * 0.49f))
                drawCircle(color = Color(0xFFF6E7C8), radius = w * 0.035f, center = Offset(cx + w * 0.22f, h * 0.49f))
            }

            // Gezicht
            val headW = w * 0.42f
            val headH = h * 0.44f
            val headTop = h * 0.22f
            drawOval(
                color = style.skin,
                topLeft = Offset(cx - headW / 2f, headTop),
                size = Size(headW, headH)
            )

            // Bovenste haarlaag / pony / kapsel
            when (style.hairStyle) {
                0, 1, 2 -> {
                    val bangsPath = Path().apply {
                        moveTo(cx - headW * 0.52f, headTop + headH * 0.36f)
                        quadraticTo(cx - headW * 0.1f, headTop - headH * 0.12f, cx + headW * 0.52f, headTop + headH * 0.30f)
                        quadraticTo(cx, headTop - headH * 0.24f, cx - headW * 0.52f, headTop + headH * 0.36f)
                        close()
                    }
                    drawPath(bangsPath, color = style.hair)
                }
                3 -> {
                    drawCircle(color = style.hair, radius = w * 0.11f, center = Offset(cx - w * 0.12f, headTop + h * 0.04f))
                    drawCircle(color = style.hair, radius = w * 0.12f, center = Offset(cx + w * 0.04f, headTop + h * 0.02f))
                    drawCircle(color = style.hair, radius = w * 0.10f, center = Offset(cx + w * 0.15f, headTop + h * 0.06f))
                }
                4 -> { // Man: scheiding kort haar
                    drawArc(
                        color = style.hair,
                        startAngle = 185f,
                        sweepAngle = 170f,
                        useCenter = true,
                        topLeft = Offset(cx - headW * 0.54f, headTop - h * 0.04f),
                        size = Size(headW * 1.08f, headH * 0.55f)
                    )
                }
                5 -> { // Man: naar achter gekamd
                    drawArc(
                        color = style.hair,
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = true,
                        topLeft = Offset(cx - headW * 0.52f, headTop - h * 0.06f),
                        size = Size(headW * 1.04f, headH * 0.48f)
                    )
                }
                6 -> { // Man: korte krullen
                    for (dx in listOf(-0.14f, -0.05f, 0.05f, 0.14f)) {
                        drawCircle(
                            color = style.hair,
                            radius = w * 0.08f,
                            center = Offset(cx + w * dx, headTop + h * 0.03f)
                        )
                    }
                }
                else -> { // Man: zilveren slapen / klassiek
                    drawArc(
                        color = style.hair,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - headW * 0.52f, headTop - h * 0.02f),
                        size = Size(headW * 1.04f, headH * 0.45f)
                    )
                }
            }

            // Ogen & wenkbrauwen
            val eyeY = h * 0.43f
            val eyeDx = w * 0.085f
            val eyeColor = Color(0xFF1C1B18)
            drawCircle(color = eyeColor, radius = w * 0.024f, center = Offset(cx - eyeDx, eyeY))
            drawCircle(color = eyeColor, radius = w * 0.024f, center = Offset(cx + eyeDx, eyeY))

            // Wenkbrauwen
            drawLine(
                color = style.hair,
                start = Offset(cx - eyeDx - w * 0.04f, eyeY - h * 0.045f),
                end = Offset(cx - eyeDx + w * 0.04f, eyeY - h * 0.05f),
                strokeWidth = (w * 0.022f).coerceAtLeast(1f),
                cap = StrokeCap.Round
            )
            drawLine(
                color = style.hair,
                start = Offset(cx + eyeDx - w * 0.04f, eyeY - h * 0.05f),
                end = Offset(cx + eyeDx + w * 0.04f, eyeY - h * 0.045f),
                strokeWidth = (w * 0.022f).coerceAtLeast(1f),
                cap = StrokeCap.Round
            )

            // Bril
            if (style.hasGlasses) {
                val gStroke = Stroke(width = (w * 0.022f).coerceAtLeast(1f))
                val gColor = Color(0xFF2D2926)
                drawCircle(color = gColor, radius = w * 0.062f, center = Offset(cx - eyeDx, eyeY), style = gStroke)
                drawCircle(color = gColor, radius = w * 0.062f, center = Offset(cx + eyeDx, eyeY), style = gStroke)
                drawLine(
                    color = gColor,
                    start = Offset(cx - eyeDx + w * 0.06f, eyeY),
                    end = Offset(cx + eyeDx - w * 0.06f, eyeY),
                    strokeWidth = (w * 0.02f).coerceAtLeast(1f)
                )
            }

            // Baard of snor
            if (style.hasBeardOrMustache == 2) {
                drawArc(
                    color = style.hair,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = true,
                    topLeft = Offset(cx - headW * 0.48f, h * 0.42f),
                    size = Size(headW * 0.96f, headH * 0.56f)
                )
            } else if (style.hasBeardOrMustache == 1) {
                drawLine(
                    color = style.hair,
                    start = Offset(cx - w * 0.075f, h * 0.53f),
                    end = Offset(cx + w * 0.075f, h * 0.53f),
                    strokeWidth = (w * 0.036f).coerceAtLeast(1.4f),
                    cap = StrokeCap.Round
                )
            }

            // Mond
            if (isVictim) {
                // Subtiele neutrale lijn voor slachtoffer
                drawLine(
                    color = Color(0xFF7A282B),
                    start = Offset(cx - w * 0.05f, h * 0.56f),
                    end = Offset(cx + w * 0.05f, h * 0.56f),
                    strokeWidth = (w * 0.024f).coerceAtLeast(1f),
                    cap = StrokeCap.Round
                )
            } else {
                drawArc(
                    color = Color(0xFF7D4339),
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.06f, h * 0.52f),
                    size = Size(w * 0.12f, h * 0.06f),
                    style = Stroke(width = (w * 0.024f).coerceAtLeast(1f), cap = StrokeCap.Round)
                )
            }

            // Detective-hoed voor speler-profielen
            if (style.hasHat) {
                val hatColor = Color(0xFF3E352B)
                drawRoundRect(
                    color = hatColor,
                    topLeft = Offset(cx - w * 0.24f, h * 0.09f),
                    size = Size(w * 0.48f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                drawRoundRect(
                    color = Color(0xFF2B241D),
                    topLeft = Offset(cx - w * 0.34f, h * 0.21f),
                    size = Size(w * 0.68f, h * 0.06f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                )
            }
        }
    }
}

@Composable
fun PolaroidPortraitToken(
    name: String,
    avatarId: Int,
    gender: PersonGender,
    accentColor: Color,
    isVictim: Boolean = false,
    darkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme(),
    tiltDegrees: Float = 0f,
    avatarSize: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val frameBg = if (darkTheme) Color(0xFF28241E) else Color(0xFFFCF9F2)
    val frameBorder = if (darkTheme) Color(0xFF6B6153) else Color(0xFF2B2620)
    val textColor = if (darkTheme) Color(0xFFF2ECE1) else Color(0xFF1D1A16)
    val innerBg = if (darkTheme) {
        accentColor.copy(alpha = 0.26f)
    } else {
        accentColor.copy(alpha = 0.20f)
    }

    Surface(
        shape = RoundedCornerShape(4.dp),
        color = frameBg,
        shadowElevation = 3.dp,
        modifier = modifier
            .graphicsLayer { rotationZ = tiltDegrees }
            .border(1.dp, frameBorder, RoundedCornerShape(4.dp))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp),
            modifier = Modifier.padding(start = 2.5.dp, end = 2.5.dp, top = 2.5.dp, bottom = 2.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(2.dp))
                    .background(innerBg)
                    .border(0.75.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
                    .padding(1.5.dp)
            ) {
                PersonPortraitAvatar(
                    avatarId = avatarId,
                    gender = gender,
                    ringColor = accentColor,
                    isVictim = isVictim,
                    darkTheme = darkTheme,
                    size = avatarSize
                )
                if (isVictim) {
                    Canvas(modifier = Modifier.size(avatarSize)) {
                        val pad = size.width * 0.14f
                        val crossColor = Color(0xFFD63232)
                        drawLine(
                            color = crossColor,
                            start = Offset(pad, pad),
                            end = Offset(size.width - pad, size.height - pad),
                            strokeWidth = (size.width * 0.10f).coerceAtLeast(1.8f),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = crossColor,
                            start = Offset(size.width - pad, pad),
                            end = Offset(pad, size.height - pad),
                            strokeWidth = (size.width * 0.10f).coerceAtLeast(1.8f),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
            Text(
                text = name,
                fontSize = if (avatarSize >= 26.dp) 7.5.sp else 6.sp,
                lineHeight = 8.5.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

