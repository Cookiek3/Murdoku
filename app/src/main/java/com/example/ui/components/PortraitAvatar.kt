package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PersonGender
import com.example.ui.theme.CaveatFamily
import com.example.ui.theme.CluedokuFemalePink
import com.example.ui.theme.CluedokuInk
import com.example.ui.theme.CluedokuMaleBlue
import com.example.ui.theme.CluedokuSage
import com.example.ui.theme.NunitoFamily

data class AvatarTraits(
    val hasGlasses: Boolean,
    val hasHat: Boolean,
    val hasMustache: Boolean,
    val hasBeard: Boolean,
    val hasEarrings: Boolean
)

private data class PortraitStyle(
    val bg: Color,
    val skin: Color,
    val hair: Color,
    val outfit: Color,
    val accent: Color,
    val hairStyle: Int,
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
    Color(0xFF2B211B),
    Color(0xFF5A3724),
    Color(0xFFD19344),
    Color(0xFFA84228),
    Color(0xFF1F1B24),
    Color(0xFF8C8994),
    Color(0xFF47352B)
)

private val outfitColors = listOf(
    Color(0xFF2B6EB5),
    Color(0xFFA83942),
    Color(0xFF2E7D5B),
    Color(0xFF6B4888),
    Color(0xFFB2752D),
    Color(0xFF3E4554),
    Color(0xFF217A85)
)

private val studioBackgrounds = listOf(
    Color(0xFF7FA3B8),
    Color(0xFF9FB4D6),
    Color(0xFF9ACBB8),
    Color(0xFFD6A876),
    Color(0xFF9E8EC4),
    Color(0xFFD99AA8)
)

private fun styleForAvatar(avatarId: Int, gender: PersonGender): PortraitStyle {
    val seed = kotlin.math.abs(avatarId * 37 + if (gender == PersonGender.VROUW) 11 else 29)
    val isDetective = avatarId in 50..59
    val bg = studioBackgrounds[seed % studioBackgrounds.size]
    val skin = skinTones[(seed + avatarId) % skinTones.size]
    val hair = hairColors[(seed * 3 + avatarId) % hairColors.size]
    val outfit = if (isDetective) Color(0xFF7A5B36) else outfitColors[(seed * 5 + avatarId) % outfitColors.size]
    val accent = if (isDetective) Color(0xFFF5C249) else Color(0xFFFAF6EE)

    val hairStyle = if (gender == PersonGender.VROUW) {
        avatarId % 4
    } else {
        4 + (avatarId % 4)
    }

    val hasGlasses = (avatarId % 3 == 1)
    val facialHair = if (gender == PersonGender.MAN) {
        when (avatarId % 4) {
            1 -> 1 // snor
            2 -> 2 // baard
            else -> 0
        }
    } else 0
    val hasHat = if (isDetective) {
        avatarId % 2 == 0
    } else {
        (gender == PersonGender.MAN && avatarId % 3 == 0) || (gender == PersonGender.VROUW && avatarId % 5 == 0)
    }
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

fun traitsForAvatar(avatarId: Int, gender: PersonGender, isVictim: Boolean = false): AvatarTraits {
    val style = styleForAvatar(avatarId, gender)
    return AvatarTraits(
        hasGlasses = style.hasGlasses,
        hasHat = !isVictim && style.hasHat,
        hasMustache = style.hasBeardOrMustache == 1,
        hasBeard = style.hasBeardOrMustache == 2,
        hasEarrings = style.hasEarrings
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
    val inkColor = CluedokuInk

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(width = (if (size >= 36.dp) 2.5.dp else 1.75.dp), color = ringColor, shape = CircleShape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val strokeW = (w * 0.032f).coerceIn(1.1f, 2.2f)

            // Helder gekleurde Cluedoku achtergrond in portretcirkel
            val studioBg = if (darkTheme) {
                if (isVictim) Color(0xFF47384F) else style.bg.copy(alpha = 0.55f)
            } else {
                if (isVictim) Color(0xFF6B627D) else style.bg
            }
            drawCircle(color = studioBg)

            // Schouders / Kleding met strakke vector-omlijning
            val shoulderTop = h * 0.70f
            drawOval(
                color = style.outfit,
                topLeft = Offset(w * 0.12f, shoulderTop),
                size = Size(w * 0.76f, h * 0.46f)
            )
            drawOval(
                color = inkColor,
                topLeft = Offset(w * 0.12f, shoulderTop),
                size = Size(w * 0.76f, h * 0.46f),
                style = Stroke(width = strokeW)
            )

            // Kraag / Stropdas accent
            val collarPath = Path().apply {
                moveTo(cx - w * 0.12f, shoulderTop + h * 0.01f)
                lineTo(cx, shoulderTop + h * 0.16f)
                lineTo(cx + w * 0.12f, shoulderTop + h * 0.01f)
                close()
            }
            drawPath(collarPath, color = style.accent)
            drawPath(collarPath, color = inkColor, style = Stroke(width = strokeW * 0.75f, join = StrokeJoin.Round))

            // Nek
            drawRect(
                color = style.skin.copy(alpha = 0.96f),
                topLeft = Offset(cx - w * 0.09f, h * 0.58f),
                size = Size(w * 0.18f, h * 0.16f)
            )

            // Achterste haarlaag
            when (style.hairStyle) {
                0 -> {
                    drawRoundRect(
                        color = style.hair,
                        topLeft = Offset(cx - w * 0.27f, h * 0.24f),
                        size = Size(w * 0.54f, h * 0.42f),
                        cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
                    )
                }
                1 -> {
                    drawRoundRect(
                        color = style.hair,
                        topLeft = Offset(cx - w * 0.28f, h * 0.22f),
                        size = Size(w * 0.56f, h * 0.52f),
                        cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
                    )
                }
                2 -> {
                    drawCircle(color = style.hair, radius = w * 0.13f, center = Offset(cx, h * 0.17f))
                    drawCircle(color = style.hair, radius = w * 0.24f, center = Offset(cx, h * 0.37f))
                }
                3 -> {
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

            // Oorbellen
            if (style.hasEarrings) {
                drawCircle(color = Color(0xFFFFE57F), radius = w * 0.036f, center = Offset(cx - w * 0.22f, h * 0.49f))
                drawCircle(color = Color(0xFFFFE57F), radius = w * 0.036f, center = Offset(cx + w * 0.22f, h * 0.49f))
            }

            // Gezicht met vector-inktomlijning
            val headW = w * 0.42f
            val headH = h * 0.44f
            val headTop = h * 0.23f
            drawOval(
                color = style.skin,
                topLeft = Offset(cx - headW / 2f, headTop),
                size = Size(headW, headH)
            )
            drawOval(
                color = inkColor,
                topLeft = Offset(cx - headW / 2f, headTop),
                size = Size(headW, headH),
                style = Stroke(width = strokeW * 0.9f)
            )

            // Bovenste haarlaag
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
                4 -> {
                    drawArc(
                        color = style.hair,
                        startAngle = 185f,
                        sweepAngle = 170f,
                        useCenter = true,
                        topLeft = Offset(cx - headW * 0.54f, headTop - h * 0.04f),
                        size = Size(headW * 1.08f, headH * 0.55f)
                    )
                }
                5 -> {
                    drawArc(
                        color = style.hair,
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = true,
                        topLeft = Offset(cx - headW * 0.52f, headTop - h * 0.06f),
                        size = Size(headW * 1.04f, headH * 0.48f)
                    )
                }
                6 -> {
                    for (dx in listOf(-0.14f, -0.05f, 0.05f, 0.14f)) {
                        drawCircle(
                            color = style.hair,
                            radius = w * 0.08f,
                            center = Offset(cx + w * dx, headTop + h * 0.03f)
                        )
                    }
                }
                else -> {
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
            drawCircle(color = inkColor, radius = w * 0.025f, center = Offset(cx - eyeDx, eyeY))
            drawCircle(color = inkColor, radius = w * 0.025f, center = Offset(cx + eyeDx, eyeY))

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
                val gStroke = Stroke(width = (w * 0.026f).coerceAtLeast(1.1f))
                drawCircle(color = inkColor, radius = w * 0.064f, center = Offset(cx - eyeDx, eyeY), style = gStroke)
                drawCircle(color = inkColor, radius = w * 0.064f, center = Offset(cx + eyeDx, eyeY), style = gStroke)
                drawLine(
                    color = inkColor,
                    start = Offset(cx - eyeDx + w * 0.06f, eyeY),
                    end = Offset(cx + eyeDx - w * 0.06f, eyeY),
                    strokeWidth = (w * 0.022f).coerceAtLeast(1f)
                )
            }

            // Baard of snor
            if (style.hasBeardOrMustache == 2) {
                drawArc(
                    color = style.hair,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = true,
                    topLeft = Offset(cx - headW * 0.48f, h * 0.43f),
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
                drawLine(
                    color = Color(0xFF9E2A2B),
                    start = Offset(cx - w * 0.05f, h * 0.57f),
                    end = Offset(cx + w * 0.05f, h * 0.57f),
                    strokeWidth = (w * 0.025f).coerceAtLeast(1f),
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

            // Hoed (voor zowel detectives als verdachten met hoed-kenmerk)
            if (!isVictim && style.hasHat) {
                val hatColor = if (avatarId in 50..59) Color(0xFF473A32) else Color(0xFFB13E39)
                val brimColor = if (avatarId in 50..59) Color(0xFF2D241E) else Color(0xFF7D2926)
                drawRoundRect(
                    color = hatColor,
                    topLeft = Offset(cx - w * 0.23f, h * 0.08f),
                    size = Size(w * 0.46f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                drawRoundRect(
                    color = inkColor,
                    topLeft = Offset(cx - w * 0.23f, h * 0.08f),
                    size = Size(w * 0.46f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = Stroke(width = strokeW * 0.8f)
                )
                drawRoundRect(
                    color = brimColor,
                    topLeft = Offset(cx - w * 0.34f, h * 0.21f),
                    size = Size(w * 0.68f, h * 0.065f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                )
                drawRoundRect(
                    color = inkColor,
                    topLeft = Offset(cx - w * 0.34f, h * 0.21f),
                    size = Size(w * 0.68f, h * 0.065f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
                    style = Stroke(width = strokeW * 0.8f)
                )
            }
        }
    }
}

/**
 * Cluedoku-stijl circulaire portret-token met gekleurde ring, blauw/roze geslachtsstip,
 * donkere initialen/V-badge rechtsonder en handgeschreven cursieve naam eronder.
 */
@Composable
fun CluedokuSuspectToken(
    name: String,
    avatarId: Int,
    gender: PersonGender,
    ringColor: Color,
    badgeLetter: String,
    isVictim: Boolean = false,
    isSelected: Boolean = false,
    isPlaced: Boolean = false,
    isMuted: Boolean = false,
    darkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme(),
    avatarSize: Dp = 50.dp,
    showName: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val ink = CluedokuInk
    val nameColor = when {
        darkTheme -> Color(0xFFF3EFFB)
        isMuted -> Color(0xFF7B748F)
        else -> ink
    }
    val genderColor = if (gender == PersonGender.MAN) CluedokuMaleBlue else CluedokuFemalePink
    val genderSymbol = if (gender == PersonGender.MAN) "♂" else "♀"
    val shortName = if (name.length <= 10) name else name.substringBefore(" ")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onClick)
                        .padding(horizontal = 3.dp, vertical = 2.dp)
                } else {
                    Modifier
                }
            )
    ) {
        Box(
            modifier = Modifier.size(avatarSize + 6.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(avatarSize + 6.dp)
                        .clip(CircleShape)
                        .background(ringColor.copy(alpha = 0.24f))
                        .border(2.dp, ink, CircleShape)
                )
            }

            PersonPortraitAvatar(
                avatarId = avatarId,
                gender = gender,
                ringColor = if (isSelected) ink else ringColor,
                isVictim = isVictim,
                darkTheme = darkTheme,
                size = avatarSize
            )

            // Linksboven: geslachtsbadge (♂ / ♀)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size((avatarSize * 0.34f).coerceIn(15.dp, 20.dp))
                    .clip(CircleShape)
                    .background(genderColor)
                    .border(1.4.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = genderSymbol,
                    fontSize = 9.5.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Rechtsonder: letterbadge (A, B, C... of V voor slachtoffer) of groen vinkje
            val letterBadgeSize = (avatarSize * 0.36f).coerceIn(16.dp, 22.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(letterBadgeSize)
                    .clip(CircleShape)
                    .background(if (isPlaced) CluedokuSage else ink)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isPlaced) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Geplaatst",
                        tint = Color.White,
                        modifier = Modifier.size(letterBadgeSize * 0.65f)
                    )
                } else {
                    Text(
                        text = if (isVictim) "V" else badgeLetter,
                        fontFamily = NunitoFamily,
                        fontSize = 9.5.sp,
                        lineHeight = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }

        if (showName) {
            Spacer(Modifier.height(1.dp))
            Text(
                text = shortName,
                fontFamily = CaveatFamily,
                fontStyle = FontStyle.Italic,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 15.sp,
                color = nameColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Compacte circulaire board-token voor geplaatste verdachten en het slachtoffer op de plattegrond.
 */
@Composable
fun CluedokuBoardToken(
    name: String,
    avatarId: Int,
    gender: PersonGender,
    accentColor: Color,
    isVictim: Boolean = false,
    darkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme(),
    avatarSize: Dp = 26.dp,
    modifier: Modifier = Modifier
) {
    val ink = CluedokuInk
    val shortName = if (name.length <= 8) name else name.substringBefore(" ")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy((-3).dp),
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Harde subtiele schaduw
            Box(
                modifier = Modifier
                    .offset(x = 1.dp, y = 1.5.dp)
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(ink.copy(alpha = 0.65f))
            )
            PersonPortraitAvatar(
                avatarId = avatarId,
                gender = gender,
                ringColor = accentColor,
                isVictim = isVictim,
                darkTheme = darkTheme,
                size = avatarSize,
                modifier = Modifier.border(1.3.dp, ink, CircleShape)
            )
            if (isVictim) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size((avatarSize * 0.42f).coerceIn(10.dp, 14.dp))
                        .clip(CircleShape)
                        .background(Color(0xFFD63939))
                        .border(1.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "V",
                        fontSize = 7.sp,
                        lineHeight = 7.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .background(Color.White, RoundedCornerShape(999.dp))
                .border(1.dp, ink, RoundedCornerShape(999.dp))
                .padding(horizontal = 4.dp, vertical = 0.5.dp)
        ) {
            Text(
                text = shortName,
                fontFamily = NunitoFamily,
                fontSize = if (avatarSize >= 24.dp) 7.5.sp else 6.sp,
                lineHeight = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ink,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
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
    val innerBg = accentColor.copy(alpha = if (darkTheme) 0.26f else 0.20f)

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
