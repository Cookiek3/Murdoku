package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.FurnitureType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class Studio3DPalette(
    val ink: Color,
    val shadowCore: Color,
    val shadowSoft: Color,
    val highlight: Color,
    val woodBright: Color,
    val woodMid: Color,
    val woodDeep: Color,
    val woodSkirt: Color,
    val cushionBright: Color,
    val cushionMid: Color,
    val cushionDeep: Color,
    val feltBright: Color,
    val feltMid: Color,
    val feltShadow: Color,
    val stoneBright: Color,
    val stoneMid: Color,
    val stoneDeep: Color,
    val brassBright: Color,
    val brassMid: Color,
    val brassDark: Color,
    val paperBright: Color,
    val paperShade: Color,
    val leafBright: Color,
    val leafMid: Color,
    val leafDark: Color,
    val potBright: Color,
    val potMid: Color,
    val potDark: Color,
    val warmGlowCore: Color,
    val warmGlowEdge: Color
)

private fun studio3DPalette(darkTheme: Boolean): Studio3DPalette {
    return if (darkTheme) {
        Studio3DPalette(
            ink = Color(0xFF110F0D),
            shadowCore = Color(0x75000000),
            shadowSoft = Color(0x36000000),
            highlight = Color(0x4CFFF6E5),
            woodBright = Color(0xFFD8A16F),
            woodMid = Color(0xFFA77045),
            woodDeep = Color(0xFF734727),
            woodSkirt = Color(0xFF56331A),
            cushionBright = Color(0xFFF3ECE0),
            cushionMid = Color(0xFFD7CCBA),
            cushionDeep = Color(0xFFB4A58F),
            feltBright = Color(0xFF3FA86E),
            feltMid = Color(0xFF2B8453),
            feltShadow = Color(0xFF195635),
            stoneBright = Color(0xFFC8C0B4),
            stoneMid = Color(0xFF968E83),
            stoneDeep = Color(0xFF666057),
            brassBright = Color(0xFFFFDE7A),
            brassMid = Color(0xFFE3B146),
            brassDark = Color(0xFF9A6F1B),
            paperBright = Color(0xFFFDF8ED),
            paperShade = Color(0xFFDAD0BE),
            leafBright = Color(0xFF81D88F),
            leafMid = Color(0xFF47A15C),
            leafDark = Color(0xFF286C39),
            potBright = Color(0xFFE58C67),
            potMid = Color(0xFFB9603D),
            potDark = Color(0xFF7D391F),
            warmGlowCore = Color(0x8CFFDF78),
            warmGlowEdge = Color(0x00FFAA33)
        )
    } else {
        Studio3DPalette(
            ink = Color(0xFF1D1915),
            shadowCore = Color(0x4518120C),
            shadowSoft = Color(0x2018120C),
            highlight = Color(0x66FFFFFF),
            woodBright = Color(0xFFE1AC7B),
            woodMid = Color(0xFFB2784A),
            woodDeep = Color(0xFF7D4E2B),
            woodSkirt = Color(0xFF5E381C),
            cushionBright = Color(0xFFFFFFFF),
            cushionMid = Color(0xFFEAE3D6),
            cushionDeep = Color(0xFFC8BEB0),
            feltBright = Color(0xFF3EAD70),
            feltMid = Color(0xFF2A8754),
            feltShadow = Color(0xFF1A5A37),
            stoneBright = Color(0xFFE5DFD4),
            stoneMid = Color(0xFFB6AEA2),
            stoneDeep = Color(0xFF7E766B),
            brassBright = Color(0xFFFFDF7A),
            brassMid = Color(0xFFE5B344),
            brassDark = Color(0xFFA0731C),
            paperBright = Color(0xFFFFFFFF),
            paperShade = Color(0xFFE2DAC9),
            leafBright = Color(0xFF83DB91),
            leafMid = Color(0xFF49A35E),
            leafDark = Color(0xFF2A6D3B),
            potBright = Color(0xFFE78E69),
            potMid = Color(0xFFBF643F),
            potDark = Color(0xFF843C20),
            warmGlowCore = Color(0x70FFD866),
            warmGlowEdge = Color(0x00FFA830)
        )
    }
}

private fun DrawScope.drawDirectionalFloorShadow(
    topLeft: Offset,
    size: Size,
    corner: Float,
    shadowCore: Color,
    shadowSoft: Color
) {
    // Zachte verre schaduw (lichtbron linksboven -> schaduw rechtsonder)
    drawRoundRect(
        color = shadowSoft,
        topLeft = Offset(topLeft.x + size.width * 0.05f, topLeft.y + size.height * 0.09f),
        size = Size(size.width * 1.03f, size.height * 1.03f),
        cornerRadius = CornerRadius(corner * 1.2f, corner * 1.2f)
    )
    // Strakkere contactschaduw direct onder object
    drawRoundRect(
        color = shadowCore,
        topLeft = Offset(topLeft.x + size.width * 0.025f, topLeft.y + size.height * 0.055f),
        size = size,
        cornerRadius = CornerRadius(corner, corner)
    )
}

private fun DrawScope.drawBeveled3DBlock(
    topLeft: Offset,
    size: Size,
    corner: Float,
    topBright: Color,
    topDeep: Color,
    skirtColor: Color,
    skirtHeight: Float,
    highlightColor: Color,
    inkColor: Color,
    strokeWidth: Float
) {
    // 1) Geëxtrudeerde 2.5D voorrand (dikte-lip onderaan het meubelstuk)
    if (skirtHeight > 0.5f) {
        drawRoundRect(
            color = skirtColor,
            topLeft = Offset(topLeft.x, topLeft.y + skirtHeight),
            size = size,
            cornerRadius = CornerRadius(corner, corner)
        )
        drawRoundRect(
            color = inkColor,
            topLeft = Offset(topLeft.x, topLeft.y + skirtHeight),
            size = size,
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = strokeWidth)
        )
    }

    // 2) Bovenoppervlak met 45-graden directionele belichting (linksboven verlicht -> rechtsonder schaduw)
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(topBright, lerp(topBright, topDeep, 0.45f), topDeep),
            start = topLeft,
            end = Offset(topLeft.x + size.width, topLeft.y + size.height)
        ),
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(corner, corner)
    )

    // 3) Kanten-glans op bovenste en linkerrand
    val inset = strokeWidth * 0.9f
    drawLine(
        color = highlightColor,
        start = Offset(topLeft.x + corner.coerceAtLeast(inset * 2f), topLeft.y + inset),
        end = Offset(topLeft.x + size.width - corner.coerceAtLeast(inset * 2f), topLeft.y + inset),
        strokeWidth = (strokeWidth * 0.85f).coerceAtLeast(1f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = highlightColor.copy(alpha = highlightColor.alpha * 0.7f),
        start = Offset(topLeft.x + inset, topLeft.y + corner.coerceAtLeast(inset * 2f)),
        end = Offset(topLeft.x + inset, topLeft.y + size.height - corner.coerceAtLeast(inset * 2f)),
        strokeWidth = (strokeWidth * 0.75f).coerceAtLeast(1f),
        cap = StrokeCap.Round
    )

    // 4) Strakke inktomlijning
    drawRoundRect(
        color = inkColor,
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = strokeWidth)
    )
}

private fun DrawScope.drawSphere3D(
    center: Offset,
    radius: Float,
    bright: Color,
    mid: Color,
    dark: Color,
    ink: Color,
    strokeWidth: Float,
    shadowColor: Color? = null
) {
    if (shadowColor != null) {
        drawCircle(
            color = shadowColor,
            radius = radius * 1.03f,
            center = Offset(center.x + radius * 0.16f, center.y + radius * 0.22f)
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(bright, mid, dark),
            center = Offset(center.x - radius * 0.34f, center.y - radius * 0.34f),
            radius = radius * 1.45f
        ),
        radius = radius,
        center = center
    )
    // Speculaire lichtpunt linksboven
    drawCircle(
        color = Color.White.copy(alpha = 0.65f),
        radius = (radius * 0.22f).coerceAtLeast(1.1f),
        center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f)
    )
    drawCircle(
        color = ink,
        radius = radius,
        center = center,
        style = Stroke(width = strokeWidth)
    )
}

private fun DrawScope.drawWarmLightBloom(
    center: Offset,
    radius: Float,
    coreColor: Color,
    edgeColor: Color
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(coreColor, coreColor.copy(alpha = coreColor.alpha * 0.42f), edgeColor),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

@Composable
fun FurnitureGraphic(
    type: FurnitureType,
    size: Dp = 36.dp,
    darkTheme: Boolean = isSystemInDarkTheme(),
    modifier: Modifier = Modifier
) {
    val p = studio3DPalette(darkTheme)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = (w * 0.038f).coerceIn(1.15f, 2.1f)

        when (type) {
            FurnitureType.BUREAU -> {
                // Contactschaduw onder stoel & bureau
                drawDirectionalFloorShadow(
                    topLeft = Offset(w * 0.32f, h * 0.61f),
                    size = Size(w * 0.36f, h * 0.26f),
                    corner = w * 0.08f,
                    shadowCore = p.shadowCore,
                    shadowSoft = p.shadowSoft
                )
                drawDirectionalFloorShadow(
                    topLeft = Offset(w * 0.10f, h * 0.18f),
                    size = Size(w * 0.80f, h * 0.49f),
                    corner = w * 0.07f,
                    shadowCore = p.shadowCore,
                    shadowSoft = p.shadowSoft
                )

                // Leren bureaustoel met 3D kussenglans
                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.34f, h * 0.60f),
                    size = Size(w * 0.32f, h * 0.21f),
                    corner = w * 0.08f,
                    topBright = Color(0xFFB16B55),
                    topDeep = Color(0xFF6B3626),
                    skirtColor = Color(0xFF472015),
                    skirtHeight = h * 0.04f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke * 0.9f
                )
                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.32f, h * 0.75f),
                    size = Size(w * 0.36f, h * 0.09f),
                    corner = w * 0.045f,
                    topBright = Color(0xFF93503C),
                    topDeep = Color(0xFF5A2A1C),
                    skirtColor = Color(0xFF3E1B11),
                    skirtHeight = h * 0.03f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke * 0.9f
                )

                // 2.5D Mahonie bureaublad met dikke voorrand & schaduwlijst
                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.10f, h * 0.17f),
                    size = Size(w * 0.80f, h * 0.45f),
                    corner = w * 0.06f,
                    topBright = p.woodBright,
                    topDeep = p.woodDeep,
                    skirtColor = p.woodSkirt,
                    skirtHeight = h * 0.065f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke
                )

                // Verdiept groen schrijfmatje met subtiele schaduw
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(p.feltShadow, p.feltMid, p.feltBright),
                        start = Offset(w * 0.26f, h * 0.26f),
                        end = Offset(w * 0.65f, h * 0.54f)
                    ),
                    topLeft = Offset(w * 0.26f, h * 0.26f),
                    size = Size(w * 0.39f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                drawRoundRect(
                    color = p.ink,
                    topLeft = Offset(w * 0.26f, h * 0.26f),
                    size = Size(w * 0.39f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
                    style = Stroke(width = stroke * 0.72f)
                )

                // Dossiervelletje met cast-schaduw
                drawRoundRect(
                    color = p.shadowCore,
                    topLeft = Offset(w * 0.34f, h * 0.32f),
                    size = Size(w * 0.24f, h * 0.18f),
                    cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
                )
                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.33f, h * 0.30f),
                    size = Size(w * 0.24f, h * 0.18f),
                    corner = w * 0.02f,
                    topBright = p.paperBright,
                    topDeep = p.paperShade,
                    skirtColor = p.paperShade,
                    skirtHeight = 0f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke * 0.6f
                )

                // Warme gouden lichtgloed over het bureaublad vanuit de messing lamp
                drawWarmLightBloom(
                    center = Offset(w * 0.73f, h * 0.34f),
                    radius = w * 0.28f,
                    coreColor = p.warmGlowCore,
                    edgeColor = p.warmGlowEdge
                )
                drawSphere3D(
                    center = Offset(w * 0.76f, h * 0.31f),
                    radius = w * 0.095f,
                    bright = p.brassBright,
                    mid = p.brassMid,
                    dark = p.brassDark,
                    ink = p.ink,
                    strokeWidth = stroke * 0.8f,
                    shadowColor = p.shadowCore
                )
            }

            FurnitureType.VLEUGEL -> {
                // Zachte vloerschaduw onder de vleugel
                val shadowPath = Path().apply {
                    moveTo(w * 0.19f, h * 0.23f)
                    lineTo(w * 0.58f, h * 0.19f)
                    cubicTo(w * 0.92f, h * 0.22f, w * 0.92f, h * 0.53f, w * 0.72f, h * 0.63f)
                    cubicTo(w * 0.58f, h * 0.69f, w * 0.58f, h * 0.88f, w * 0.37f, h * 0.88f)
                    lineTo(w * 0.19f, h * 0.88f)
                    close()
                }
                drawPath(shadowPath, color = p.shadowSoft)

                // 2.5D Geëxtrudeerde onderkant / kastwand van de piano
                val caseSide = Path().apply {
                    moveTo(w * 0.15f, h * 0.24f)
                    lineTo(w * 0.54f, h * 0.20f)
                    cubicTo(w * 0.88f, h * 0.22f, w * 0.88f, h * 0.54f, w * 0.68f, h * 0.63f)
                    cubicTo(w * 0.54f, h * 0.69f, w * 0.54f, h * 0.85f, w * 0.34f, h * 0.85f)
                    lineTo(w * 0.15f, h * 0.85f)
                    close()
                }
                drawPath(caseSide, color = Color(0xFF100E0C))
                drawPath(caseSide, color = p.ink, style = Stroke(width = stroke, join = StrokeJoin.Round))

                // Glanzende zwarte pianoklep met hoogglans radial gradient
                val lid = Path().apply {
                    moveTo(w * 0.15f, h * 0.17f)
                    lineTo(w * 0.54f, h * 0.13f)
                    cubicTo(w * 0.88f, h * 0.15f, w * 0.88f, h * 0.46f, w * 0.68f, h * 0.55f)
                    cubicTo(w * 0.54f, h * 0.61f, w * 0.54f, h * 0.78f, w * 0.34f, h * 0.78f)
                    lineTo(w * 0.15f, h * 0.78f)
                    close()
                }
                drawPath(
                    path = lid,
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF575049), Color(0xFF2D2925), Color(0xFF191614)),
                        center = Offset(w * 0.34f, h * 0.28f),
                        radius = w * 0.65f
                    )
                )
                drawPath(lid, color = p.ink, style = Stroke(width = stroke, join = StrokeJoin.Round))

                // Glansreflex op de lak
                drawLine(
                    color = Color(0x55FFFFFF),
                    start = Offset(w * 0.22f, h * 0.22f),
                    end = Offset(w * 0.56f, h * 0.21f),
                    strokeWidth = stroke * 1.15f,
                    cap = StrokeCap.Round
                )

                // Messing scharniertjes & koperen klepsteun
                drawCircle(p.brassBright, radius = w * 0.025f, center = Offset(w * 0.19f, h * 0.34f))
                drawCircle(p.brassBright, radius = w * 0.025f, center = Offset(w * 0.19f, h * 0.56f))

                // Klavier (ivoorwitte toetsen + zwarte toetsen + klepschaduw)
                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.15f, h * 0.72f),
                    size = Size(w * 0.33f, h * 0.12f),
                    corner = w * 0.02f,
                    topBright = p.paperBright,
                    topDeep = p.paperShade,
                    skirtColor = p.stoneMid,
                    skirtHeight = h * 0.025f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke * 0.82f
                )
                for (k in 0..3) {
                    val kx = w * (0.20f + k * 0.068f)
                    drawLine(p.ink, Offset(kx, h * 0.72f), Offset(kx, h * 0.79f), strokeWidth = stroke * 0.85f)
                }
            }

            FurnitureType.OPEN_HAARD -> {
                // Warme sfeervolle vuurgloed op de vloer rond de open haard
                drawWarmLightBloom(
                    center = Offset(w * 0.50f, h * 0.62f),
                    radius = w * 0.54f,
                    coreColor = Color(0x66FF9233),
                    edgeColor = Color(0x00FF7700)
                )

                drawDirectionalFloorShadow(
                    topLeft = Offset(w * 0.10f, h * 0.16f),
                    size = Size(w * 0.80f, h * 0.64f),
                    corner = w * 0.05f,
                    shadowCore = p.shadowCore,
                    shadowSoft = p.shadowSoft
                )

                // 2.5D Gebeeldhouwde stenen schoorsteenmantel
                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.10f, h * 0.15f),
                    size = Size(w * 0.80f, h * 0.58f),
                    corner = w * 0.05f,
                    topBright = p.stoneBright,
                    topDeep = p.stoneDeep,
                    skirtColor = p.stoneDeep,
                    skirtHeight = h * 0.07f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke
                )

                // Verdiepte donkere stooknis met binnenste schaduw
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF14100D), Color(0xFF33261D))
                    ),
                    topLeft = Offset(w * 0.22f, h * 0.29f),
                    size = Size(w * 0.56f, h * 0.42f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                drawRoundRect(
                    color = p.ink,
                    topLeft = Offset(w * 0.22f, h * 0.29f),
                    size = Size(w * 0.56f, h * 0.42f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
                    style = Stroke(width = stroke * 0.85f)
                )

                // Brandende houtblokken met gloeiende sintels
                drawLine(p.woodSkirt, Offset(w * 0.30f, h * 0.56f), Offset(w * 0.70f, h * 0.64f), strokeWidth = stroke * 2.3f, cap = StrokeCap.Round)
                drawLine(p.woodDeep, Offset(w * 0.32f, h * 0.64f), Offset(w * 0.68f, h * 0.54f), strokeWidth = stroke * 2.1f, cap = StrokeCap.Round)

                // Volumetrische vlammen & hittekern
                drawWarmLightBloom(
                    center = Offset(w * 0.50f, h * 0.52f),
                    radius = w * 0.26f,
                    coreColor = Color(0xAAFFB74D),
                    edgeColor = Color(0x00FF6F00)
                )
                drawCircle(Color(0xFFE65100), radius = w * 0.135f, center = Offset(w * 0.50f, h * 0.53f))
                drawCircle(Color(0xFFFFA726), radius = w * 0.095f, center = Offset(w * 0.49f, h * 0.52f))
                drawCircle(Color(0xFFFFF176), radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.53f))
            }

            FurnitureType.BOEKENKAST -> {
                drawDirectionalFloorShadow(
                    topLeft = Offset(w * 0.11f, h * 0.18f),
                    size = Size(w * 0.78f, h * 0.60f),
                    corner = w * 0.05f,
                    shadowCore = p.shadowCore,
                    shadowSoft = p.shadowSoft
                )

                // 2.5D Houten boekenkast met diepe voorrand
                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.11f, h * 0.17f),
                    size = Size(w * 0.78f, h * 0.56f),
                    corner = w * 0.05f,
                    topBright = p.woodBright,
                    topDeep = p.woodDeep,
                    skirtColor = p.woodSkirt,
                    skirtHeight = h * 0.065f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke
                )

                // Diepe schaduw in plankvakken
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF362010), p.woodDeep)
                    ),
                    topLeft = Offset(w * 0.16f, h * 0.25f),
                    size = Size(w * 0.68f, h * 0.43f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                )
                drawRoundRect(
                    color = p.ink,
                    topLeft = Offset(w * 0.16f, h * 0.25f),
                    size = Size(w * 0.68f, h * 0.43f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
                    style = Stroke(width = stroke * 0.7f)
                )

                // Boekruggen met 3D cilindrische highlights en gouden bandjes
                val bookColors = listOf(
                    Color(0xFFD64B4B), Color(0xFF437EC2), Color(0xFF479B62),
                    Color(0xFFE8B441), Color(0xFF985EA8), Color(0xFFE07638)
                )
                for (row in 0..1) {
                    val by = h * (0.28f + row * 0.20f)
                    for (b in 0..5) {
                        val bx = w * (0.185f + b * 0.105f)
                        val base = bookColors[(b + row * 2) % bookColors.size]
                        drawBeveled3DBlock(
                            topLeft = Offset(bx, by),
                            size = Size(w * 0.095f, h * 0.165f),
                            corner = w * 0.015f,
                            topBright = lerp(base, Color.White, 0.24f),
                            topDeep = lerp(base, Color.Black, 0.25f),
                            skirtColor = lerp(base, Color.Black, 0.35f),
                            skirtHeight = 0f,
                            highlightColor = p.highlight,
                            inkColor = p.ink,
                            strokeWidth = stroke * 0.55f
                        )
                        // Gouden bandje op boekrug
                        drawLine(
                            color = p.brassBright,
                            start = Offset(bx + w * 0.018f, by + h * 0.045f),
                            end = Offset(bx + w * 0.077f, by + h * 0.045f),
                            strokeWidth = (stroke * 0.55f).coerceAtLeast(0.8f)
                        )
                    }
                }
            }

            FurnitureType.EETTAFEL -> {
                // Contactschaduw onder stoelen + tafel
                drawDirectionalFloorShadow(
                    topLeft = Offset(w * 0.19f, h * 0.20f),
                    size = Size(w * 0.62f, h * 0.60f),
                    corner = w * 0.07f,
                    shadowCore = p.shadowCore,
                    shadowSoft = p.shadowSoft
                )

                // 4 Gevoerde eetkamerstoelen met 3D kussenschaduw
                val chairs = listOf(
                    Offset(w * 0.36f, h * 0.09f) to Size(w * 0.28f, h * 0.15f),
                    Offset(w * 0.36f, h * 0.76f) to Size(w * 0.28f, h * 0.15f),
                    Offset(w * 0.09f, h * 0.36f) to Size(w * 0.15f, h * 0.28f),
                    Offset(w * 0.76f, h * 0.36f) to Size(w * 0.15f, h * 0.28f)
                )
                chairs.forEach { (pos, sz) ->
                    drawBeveled3DBlock(
                        topLeft = pos,
                        size = sz,
                        corner = w * 0.05f,
                        topBright = p.cushionBright,
                        topDeep = p.cushionDeep,
                        skirtColor = p.woodDeep,
                        skirtHeight = h * 0.025f,
                        highlightColor = p.highlight,
                        inkColor = p.ink,
                        strokeWidth = stroke * 0.8f
                    )
                }

                // 2.5D Eiken eettafel met diepe houten rand
                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.20f, h * 0.20f),
                    size = Size(w * 0.60f, h * 0.57f),
                    corner = w * 0.06f,
                    topBright = p.woodBright,
                    topDeep = p.woodDeep,
                    skirtColor = p.woodSkirt,
                    skirtHeight = h * 0.06f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke
                )

                // Subtiele tafelloper + schaal met warm kaarslicht
                drawRoundRect(
                    color = Color(0x38FFFFFF),
                    topLeft = Offset(w * 0.39f, h * 0.24f),
                    size = Size(w * 0.22f, h * 0.49f),
                    cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
                )
                drawWarmLightBloom(
                    center = Offset(w * 0.50f, h * 0.48f),
                    radius = w * 0.22f,
                    coreColor = p.warmGlowCore,
                    edgeColor = p.warmGlowEdge
                )
                drawSphere3D(
                    center = Offset(w * 0.50f, h * 0.48f),
                    radius = w * 0.115f,
                    bright = p.paperBright,
                    mid = p.paperShade,
                    dark = p.stoneMid,
                    ink = p.ink,
                    strokeWidth = stroke * 0.72f,
                    shadowColor = p.shadowCore
                )
                drawCircle(p.brassBright, radius = w * 0.042f, center = Offset(w * 0.50f, h * 0.48f))
            }

            FurnitureType.KLUIS -> {
                val steelBright = if (darkTheme) Color(0xFF9DAAB8) else Color(0xFFB3C0CE)
                val steelMid = if (darkTheme) Color(0xFF6B7785) else Color(0xFF818E9C)
                val steelDeep = if (darkTheme) Color(0xFF424A54) else Color(0xFF56606C)
                val steelSkirt = if (darkTheme) Color(0xFF282D33) else Color(0xFF394049)

                drawDirectionalFloorShadow(
                    topLeft = Offset(w * 0.17f, h * 0.16f),
                    size = Size(w * 0.66f, h * 0.67f),
                    corner = w * 0.09f,
                    shadowCore = p.shadowCore,
                    shadowSoft = p.shadowSoft
                )

                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.17f, h * 0.15f),
                    size = Size(w * 0.66f, h * 0.64f),
                    corner = w * 0.09f,
                    topBright = steelBright,
                    topDeep = steelDeep,
                    skirtColor = steelSkirt,
                    skirtHeight = h * 0.065f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke
                )

                // Verdiepte kluisdeur naad
                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.25f, h * 0.23f),
                    size = Size(w * 0.50f, h * 0.48f),
                    corner = w * 0.05f,
                    topBright = steelMid,
                    topDeep = steelDeep,
                    skirtColor = steelSkirt,
                    skirtHeight = 0f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke * 0.72f
                )

                // Messing scharnieren
                drawBeveled3DBlock(Offset(w * 0.13f, h * 0.28f), Size(w * 0.08f, h * 0.12f), w * 0.02f, p.brassBright, p.brassDark, p.brassDark, 0f, p.highlight, p.ink, stroke * 0.7f)
                drawBeveled3DBlock(Offset(w * 0.13f, h * 0.54f), Size(w * 0.08f, h * 0.12f), w * 0.02f, p.brassBright, p.brassDark, p.brassDark, 0f, p.highlight, p.ink, stroke * 0.7f)

                // 3D Gouden cijferslot-draaischijf
                drawSphere3D(
                    center = Offset(w * 0.52f, h * 0.47f),
                    radius = w * 0.135f,
                    bright = p.brassBright,
                    mid = p.brassMid,
                    dark = p.brassDark,
                    ink = p.ink,
                    strokeWidth = stroke * 0.85f,
                    shadowColor = p.shadowCore
                )
                drawCircle(steelDeep, radius = w * 0.042f, center = Offset(w * 0.52f, h * 0.47f))
            }

            FurnitureType.BILJARTTAFEL -> {
                drawDirectionalFloorShadow(
                    topLeft = Offset(w * 0.10f, h * 0.18f),
                    size = Size(w * 0.80f, h * 0.60f),
                    corner = w * 0.07f,
                    shadowCore = p.shadowCore,
                    shadowSoft = p.shadowSoft
                )

                // Mahonie 2.5D biljartrand met houtdikte
                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.10f, h * 0.17f),
                    size = Size(w * 0.80f, h * 0.58f),
                    corner = w * 0.07f,
                    topBright = p.woodBright,
                    topDeep = p.woodDeep,
                    skirtColor = p.woodSkirt,
                    skirtHeight = h * 0.065f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke
                )

                // Verdiept biljartlaken met binnenschaduw vanaf de randen
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(p.feltShadow, p.feltMid, p.feltBright),
                        start = Offset(w * 0.18f, h * 0.25f),
                        end = Offset(w * 0.82f, h * 0.67f)
                    ),
                    topLeft = Offset(w * 0.18f, h * 0.25f),
                    size = Size(w * 0.64f, h * 0.42f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                )
                drawRoundRect(
                    color = p.ink,
                    topLeft = Offset(w * 0.18f, h * 0.25f),
                    size = Size(w * 0.64f, h * 0.42f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
                    style = Stroke(width = stroke * 0.78f)
                )

                // 6 Diepe pockets
                val pocketR = w * 0.045f
                listOf(
                    Offset(w * 0.20f, h * 0.27f), Offset(w * 0.50f, h * 0.26f), Offset(w * 0.80f, h * 0.27f),
                    Offset(w * 0.20f, h * 0.65f), Offset(w * 0.50f, h * 0.66f), Offset(w * 0.80f, h * 0.65f)
                ).forEach { pos ->
                    drawCircle(p.ink, radius = pocketR, center = pos)
                    drawCircle(Color(0x33FFFFFF), radius = pocketR * 0.7f, center = pos, style = Stroke(0.7f))
                }

                // Keu met glans + 3D biljartballen met lichtpuntjes
                drawLine(p.woodBright, Offset(w * 0.16f, h * 0.70f), Offset(w * 0.80f, h * 0.70f), strokeWidth = stroke * 1.25f, cap = StrokeCap.Round)
                drawSphere3D(Offset(w * 0.34f, h * 0.46f), w * 0.052f, Color.White, p.paperBright, p.paperShade, p.ink, stroke * 0.55f, p.shadowCore)
                drawSphere3D(Offset(w * 0.60f, h * 0.40f), w * 0.052f, Color(0xFFFF7D7A), Color(0xFFD63936), Color(0xFF8A1C1A), p.ink, stroke * 0.55f, p.shadowCore)
                drawSphere3D(Offset(w * 0.66f, h * 0.52f), w * 0.052f, Color(0xFFFFE57F), Color(0xFFF0BE3E), Color(0xFFA87B16), p.ink, stroke * 0.55f, p.shadowCore)
            }

            FurnitureType.SOFA -> {
                val velvetBright = if (darkTheme) Color(0xFFCE6E67) else Color(0xFFDC7870)
                val velvetMid = if (darkTheme) Color(0xFFA84942) else Color(0xFFB8524A)
                val velvetDeep = if (darkTheme) Color(0xFF702924) else Color(0xFF83332C)
                val velvetSkirt = if (darkTheme) Color(0xFF4C1916) else Color(0xFF5D211C)

                drawDirectionalFloorShadow(
                    topLeft = Offset(w * 0.11f, h * 0.19f),
                    size = Size(w * 0.78f, h * 0.60f),
                    corner = w * 0.16f,
                    shadowCore = p.shadowCore,
                    shadowSoft = p.shadowSoft
                )

                // Hoofdbasis + onderlip
                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.12f, h * 0.24f),
                    size = Size(w * 0.76f, h * 0.50f),
                    corner = w * 0.15f,
                    topBright = velvetMid,
                    topDeep = velvetDeep,
                    skirtColor = velvetSkirt,
                    skirtHeight = h * 0.06f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke
                )

                // Twee dikke 3D zitkussens
                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.22f, h * 0.34f),
                    size = Size(w * 0.27f, h * 0.35f),
                    corner = w * 0.07f,
                    topBright = velvetBright,
                    topDeep = velvetDeep,
                    skirtColor = velvetSkirt,
                    skirtHeight = h * 0.025f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke * 0.72f
                )
                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.51f, h * 0.34f),
                    size = Size(w * 0.27f, h * 0.35f),
                    corner = w * 0.07f,
                    topBright = velvetBright,
                    topDeep = velvetDeep,
                    skirtColor = velvetSkirt,
                    skirtHeight = h * 0.025f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke * 0.72f
                )

                // Geronde 3D armleuningen & hoge rugleuning
                drawBeveled3DBlock(Offset(w * 0.10f, h * 0.22f), Size(w * 0.15f, h * 0.52f), w * 0.08f, velvetBright, velvetDeep, velvetSkirt, h * 0.04f, p.highlight, p.ink, stroke * 0.88f)
                drawBeveled3DBlock(Offset(w * 0.75f, h * 0.22f), Size(w * 0.15f, h * 0.52f), w * 0.08f, velvetBright, velvetDeep, velvetSkirt, h * 0.04f, p.highlight, p.ink, stroke * 0.88f)
                drawBeveled3DBlock(Offset(w * 0.12f, h * 0.16f), Size(w * 0.76f, h * 0.21f), w * 0.10f, velvetBright, velvetDeep, velvetSkirt, h * 0.035f, p.highlight, p.ink, stroke * 0.92f)
            }

            FurnitureType.KROONLUCHTER -> {
                val cx = w * 0.50f
                val cy = h * 0.50f
                // Rijk warme lichthalo die sfeer geeft aan de hele tegel
                drawWarmLightBloom(
                    center = Offset(cx, cy),
                    radius = w * 0.52f,
                    coreColor = p.warmGlowCore,
                    edgeColor = p.warmGlowEdge
                )
                drawCircle(p.shadowSoft, radius = w * 0.32f, center = Offset(cx + w * 0.04f, cy + h * 0.06f))

                val armR = w * 0.30f
                for (i in 0 until 6) {
                    val ang = (i * 60.0) * PI / 180.0
                    val bx = cx + (cos(ang) * armR).toFloat()
                    val by = cy + (sin(ang) * armR).toFloat()
                    drawLine(p.brassDark, Offset(cx, cy), Offset(bx, by), strokeWidth = stroke * 1.55f, cap = StrokeCap.Round)
                    drawLine(p.brassBright, Offset(cx, cy), Offset(bx, by), strokeWidth = stroke * 0.65f, cap = StrokeCap.Round)
                    drawWarmLightBloom(Offset(bx, by), w * 0.16f, Color(0x88FFF0A8), p.warmGlowEdge)
                    drawSphere3D(Offset(bx, by), w * 0.082f, Color.White, Color(0xFFFFEE96), p.brassMid, p.ink, stroke * 0.65f)
                }
                drawSphere3D(Offset(cx, cy), w * 0.125f, p.brassBright, p.brassMid, p.brassDark, p.ink, stroke * 0.85f)
            }

            FurnitureType.SCHILDERIJ -> {
                drawOval(p.shadowSoft, Offset(w * 0.21f, h * 0.69f), Size(w * 0.60f, h * 0.20f))
                drawLine(p.woodSkirt, Offset(w * 0.32f, h * 0.85f), Offset(w * 0.50f, h * 0.15f), strokeWidth = stroke * 1.85f, cap = StrokeCap.Round)
                drawLine(p.woodDeep, Offset(w * 0.68f, h * 0.85f), Offset(w * 0.50f, h * 0.15f), strokeWidth = stroke * 1.85f, cap = StrokeCap.Round)

                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.19f, h * 0.20f),
                    size = Size(w * 0.62f, h * 0.49f),
                    corner = w * 0.04f,
                    topBright = p.brassBright,
                    topDeep = p.brassDark,
                    skirtColor = p.brassDark,
                    skirtHeight = h * 0.04f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke
                )

                // Lucht & atmosferisch landschap in het schilderij
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF7EC5EC), Color(0xFFD5EEFA))
                    ),
                    topLeft = Offset(w * 0.26f, h * 0.27f),
                    size = Size(w * 0.48f, h * 0.35f),
                    cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
                )
                val hill = Path().apply {
                    moveTo(w * 0.26f, h * 0.62f)
                    lineTo(w * 0.26f, h * 0.51f)
                    quadraticTo(w * 0.43f, h * 0.39f, w * 0.57f, h * 0.52f)
                    quadraticTo(w * 0.66f, h * 0.45f, w * 0.74f, h * 0.51f)
                    lineTo(w * 0.74f, h * 0.62f)
                    close()
                }
                drawPath(
                    path = hill,
                    brush = Brush.verticalGradient(listOf(p.leafMid, p.leafDark))
                )
                drawCircle(Color(0xFFFFE57F), radius = w * 0.055f, center = Offset(w * 0.62f, h * 0.37f))
                drawRoundRect(
                    color = p.ink,
                    topLeft = Offset(w * 0.26f, h * 0.27f),
                    size = Size(w * 0.48f, h * 0.35f),
                    cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
                    style = Stroke(width = stroke * 0.68f)
                )
            }

            FurnitureType.PLANT -> {
                val cx = w * 0.50f
                val cy = h * 0.50f
                // Zachte vloerschaduw onder de plant
                drawCircle(p.shadowSoft, radius = w * 0.42f, center = Offset(cx + w * 0.05f, cy + h * 0.06f))
                drawCircle(p.shadowCore, radius = w * 0.31f, center = Offset(cx + w * 0.03f, cy + h * 0.04f))

                // 3D Terracotta pot met rondom lichtverloop
                drawSphere3D(
                    center = Offset(cx, cy),
                    radius = w * 0.28f,
                    bright = p.potBright,
                    mid = p.potMid,
                    dark = p.potDark,
                    ink = p.ink,
                    strokeWidth = stroke * 0.85f
                )
                drawCircle(Color(0xFF362214), radius = w * 0.20f, center = Offset(cx, cy))

                // 7 3D-geschaduwde bladeren met lichte & donkere bladhelft
                for (i in 0 until 7) {
                    val deg = i * (360f / 7f) - 18f
                    rotate(degrees = deg, pivot = Offset(cx, cy)) {
                        val leftHalf = Path().apply {
                            moveTo(cx, cy)
                            quadraticTo(cx - w * 0.14f, cy - h * 0.22f, cx, cy - h * 0.41f)
                            close()
                        }
                        val rightHalf = Path().apply {
                            moveTo(cx, cy)
                            quadraticTo(cx + w * 0.14f, cy - h * 0.22f, cx, cy - h * 0.41f)
                            close()
                        }
                        val fullLeaf = Path().apply {
                            moveTo(cx, cy)
                            quadraticTo(cx - w * 0.14f, cy - h * 0.22f, cx, cy - h * 0.41f)
                            quadraticTo(cx + w * 0.14f, cy - h * 0.22f, cx, cy)
                            close()
                        }
                        drawPath(leftHalf, color = p.leafBright)
                        drawPath(rightHalf, color = p.leafMid)
                        drawPath(fullLeaf, color = p.ink, style = Stroke(width = stroke * 0.76f, join = StrokeJoin.Round))
                        drawLine(p.leafDark, Offset(cx, cy - h * 0.05f), Offset(cx, cy - h * 0.34f), strokeWidth = stroke * 0.55f)
                    }
                }
                drawSphere3D(Offset(cx, cy), w * 0.088f, p.leafBright, p.leafMid, p.leafDark, p.ink, stroke * 0.7f)
            }

            FurnitureType.KLOK -> {
                drawDirectionalFloorShadow(
                    topLeft = Offset(w * 0.24f, h * 0.13f),
                    size = Size(w * 0.52f, h * 0.74f),
                    corner = w * 0.10f,
                    shadowCore = p.shadowCore,
                    shadowSoft = p.shadowSoft
                )

                drawBeveled3DBlock(
                    topLeft = Offset(w * 0.24f, h * 0.12f),
                    size = Size(w * 0.52f, h * 0.72f),
                    corner = w * 0.10f,
                    topBright = p.woodBright,
                    topDeep = p.woodDeep,
                    skirtColor = p.woodSkirt,
                    skirtHeight = h * 0.06f,
                    highlightColor = p.highlight,
                    inkColor = p.ink,
                    strokeWidth = stroke
                )

                val dialCenter = Offset(w * 0.50f, h * 0.35f)
                drawSphere3D(dialCenter, w * 0.195f, p.brassBright, p.brassMid, p.brassDark, p.ink, stroke * 0.8f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(p.paperBright, p.paperShade),
                        center = Offset(dialCenter.x - w * 0.04f, dialCenter.y - w * 0.04f),
                        radius = w * 0.22f
                    ),
                    radius = w * 0.15f,
                    center = dialCenter
                )
                drawLine(p.ink, dialCenter, Offset(w * 0.50f, h * 0.24f), strokeWidth = stroke * 0.9f, cap = StrokeCap.Round)
                drawLine(p.ink, dialCenter, Offset(w * 0.59f, h * 0.38f), strokeWidth = stroke * 0.85f, cap = StrokeCap.Round)

                drawBeveled3DBlock(Offset(w * 0.37f, h * 0.57f), Size(w * 0.26f, h * 0.20f), w * 0.04f, Color(0xFF422814), Color(0xFF23140A), p.woodSkirt, 0f, p.highlight, p.ink, stroke * 0.7f)
                drawSphere3D(Offset(w * 0.50f, h * 0.69f), w * 0.058f, p.brassBright, p.brassMid, p.brassDark, p.ink, stroke * 0.5f)
            }

            FurnitureType.KOFFIETAFEL -> {
                val cx = w * 0.50f
                val cy = h * 0.49f
                // Zachte vloerschaduw & geëxtrudeerde houten rand onder rond blad
                drawCircle(p.shadowSoft, radius = w * 0.40f, center = Offset(cx + w * 0.04f, cy + h * 0.08f))
                drawCircle(p.woodSkirt, radius = w * 0.36f, center = Offset(cx, cy + h * 0.055f))
                drawCircle(p.ink, radius = w * 0.36f, center = Offset(cx, cy + h * 0.055f), style = Stroke(stroke))

                // Rond eiken blad met 3D radiale lichtinval
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(p.woodBright, p.woodMid, p.woodDeep),
                        center = Offset(cx - w * 0.10f, cy - h * 0.10f),
                        radius = w * 0.52f
                    ),
                    radius = w * 0.36f,
                    center = Offset(cx, cy)
                )
                drawCircle(p.ink, radius = w * 0.36f, center = Offset(cx, cy), style = Stroke(stroke))
                drawCircle(p.highlight, radius = w * 0.30f, center = Offset(cx, cy), style = Stroke(stroke * 0.55f))

                // Boekje met schaduw + 3D porseleinen kopje
                drawBeveled3DBlock(Offset(w * 0.30f, h * 0.42f), Size(w * 0.22f, h * 0.25f), w * 0.03f, Color(0xFF6698CC), Color(0xFF335B85), Color(0xFF223E5C), h * 0.025f, p.highlight, p.ink, stroke * 0.68f)
                drawSphere3D(Offset(w * 0.64f, h * 0.39f), w * 0.11f, p.paperBright, p.paperShade, p.stoneMid, p.ink, stroke * 0.65f, p.shadowCore)
                drawCircle(Color(0xFF6B3E26), radius = w * 0.055f, center = Offset(w * 0.64f, h * 0.39f))
            }

            FurnitureType.GLOBE -> {
                val cx = w * 0.50f
                val cy = h * 0.49f
                drawCircle(p.shadowSoft, radius = w * 0.39f, center = Offset(cx + w * 0.04f, cy + h * 0.07f))
                // 2.5D Houten voet
                drawCircle(p.woodSkirt, radius = w * 0.34f, center = Offset(cx, cy + h * 0.05f))
                drawCircle(p.ink, radius = w * 0.34f, center = Offset(cx, cy + h * 0.05f), style = Stroke(stroke * 0.9f))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(p.woodBright, p.woodMid, p.woodDeep),
                        center = Offset(cx - w * 0.08f, cy - h * 0.08f),
                        radius = w * 0.45f
                    ),
                    radius = w * 0.34f,
                    center = Offset(cx, cy)
                )
                drawCircle(p.ink, radius = w * 0.34f, center = Offset(cx, cy), style = Stroke(stroke * 0.9f))

                // 3D Wereldbol met oceaandiepte & speculaire hoogglans
                drawSphere3D(
                    center = Offset(cx, cy),
                    radius = w * 0.27f,
                    bright = Color(0xFF8BD7FF),
                    mid = Color(0xFF3A84B8),
                    dark = Color(0xFF1A4B70),
                    ink = p.ink,
                    strokeWidth = stroke * 0.85f,
                    shadowColor = p.shadowCore
                )
                drawCircle(p.leafMid, radius = w * 0.092f, center = Offset(w * 0.42f, h * 0.42f))
                drawCircle(p.leafBright, radius = w * 0.075f, center = Offset(w * 0.58f, h * 0.56f))
                // Speculaire glans boog
                drawCircle(Color.White.copy(alpha = 0.58f), radius = w * 0.055f, center = Offset(w * 0.39f, h * 0.37f))

                // Messing meridiaanring met glans
                drawArc(
                    brush = Brush.linearGradient(listOf(p.brassBright, p.brassMid, p.brassDark)),
                    startAngle = -55f,
                    sweepAngle = 215f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.31f, cy - h * 0.31f),
                    size = Size(w * 0.62f, h * 0.62f),
                    style = Stroke(width = stroke * 1.45f, cap = StrokeCap.Round)
                )
            }
        }
    }
}
