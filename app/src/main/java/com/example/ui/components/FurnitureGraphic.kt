package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.FurnitureType

private data class FurniturePalette3D(
    val shadow: Color,
    val woodTop: Color,
    val woodLeft: Color,
    val woodRight: Color,
    val woodHighlight: Color,
    val brassTop: Color,
    val brassSide: Color,
    val stoneTop: Color,
    val stoneLeft: Color,
    val stoneRight: Color,
    val feltTop: Color,
    val feltDark: Color,
    val paper: Color,
    val ink: Color,
    val velvetTop: Color,
    val velvetLeft: Color,
    val velvetRight: Color,
    val glow: Color
)

private fun palette3D(darkTheme: Boolean): FurniturePalette3D {
    return if (darkTheme) {
        FurniturePalette3D(
            shadow = Color(0x7A050403),
            woodTop = Color(0xFF7B5236),
            woodLeft = Color(0xFF4A2E1C),
            woodRight = Color(0xFF5F3D27),
            woodHighlight = Color(0xFF986A4A),
            brassTop = Color(0xFFD5A94E),
            brassSide = Color(0xFF936E24),
            stoneTop = Color(0xFF6B665E),
            stoneLeft = Color(0xFF3E3B36),
            stoneRight = Color(0xFF524E47),
            feltTop = Color(0xFF285F42),
            feltDark = Color(0xFF1A422D),
            paper = Color(0xFFD5CCB8),
            ink = Color(0xFF151311),
            velvetTop = Color(0xFF8C3639),
            velvetLeft = Color(0xFF531D1F),
            velvetRight = Color(0xFF6E2729),
            glow = Color(0x55F0B94E)
        )
    } else {
        FurniturePalette3D(
            shadow = Color(0x42241B12),
            woodTop = Color(0xFFA97449),
            woodLeft = Color(0xFF5D3A22),
            woodRight = Color(0xFF7F5232),
            woodHighlight = Color(0xFFC59163),
            brassTop = Color(0xFFE0B14A),
            brassSide = Color(0xFFA6791E),
            stoneTop = Color(0xFF9C9488),
            stoneLeft = Color(0xFF5B554D),
            stoneRight = Color(0xFF787066),
            feltTop = Color(0xFF2B7A4E),
            feltDark = Color(0xFF1B5233),
            paper = Color(0xFFFAF3E3),
            ink = Color(0xFF1F1C18),
            velvetTop = Color(0xFFA63B3E),
            velvetLeft = Color(0xFF5F1E20),
            velvetRight = Color(0xFF812B2E),
            glow = Color(0x40F2B649)
        )
    }
}

/**
 * Tekent een 3D-isometrische balk vanuit een 2D-grondvlak (cx, cy) met halve breedte rx,
 * halve diepte ry en extrusiehoogte hUp omhoog op het scherm.
 */
private fun DrawScope.drawIsoCuboid(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    hUp: Float,
    topColor: Color,
    leftColor: Color,
    rightColor: Color,
    edgeHighlight: Color? = null,
    shadowColor: Color? = null,
    outlineColor: Color? = Color(0x991A1612)
) {
    // Grondvlak hoeken: Noord (top), Oost (rechts), Zuid (onder), West (links)
    val bN = Offset(cx, cy - ry)
    val bE = Offset(cx + rx, cy)
    val bS = Offset(cx, cy + ry)
    val bW = Offset(cx - rx, cy)

    if (shadowColor != null) {
        val shOffset = Offset(rx * 0.14f, ry * 0.28f)
        val shadowPath = Path().apply {
            moveTo(bN.x + shOffset.x, bN.y + shOffset.y)
            lineTo(bE.x + shOffset.x, bE.y + shOffset.y)
            lineTo(bS.x + shOffset.x, bS.y + shOffset.y)
            lineTo(bW.x + shOffset.x, bW.y + shOffset.y)
            close()
        }
        drawPath(shadowPath, color = shadowColor)
    }

    val tN = Offset(bN.x, bN.y - hUp)
    val tE = Offset(bE.x, bE.y - hUp)
    val tS = Offset(bS.x, bS.y - hUp)
    val tW = Offset(bW.x, bW.y - hUp)

    // Linker voorvlak (tW -> tS -> bS -> bW)
    val leftFace = Path().apply {
        moveTo(tW.x, tW.y)
        lineTo(tS.x, tS.y)
        lineTo(bS.x, bS.y)
        lineTo(bW.x, bW.y)
        close()
    }
    drawPath(leftFace, color = leftColor)

    // Rechter voorvlak (tS -> tE -> bE -> bS)
    val rightFace = Path().apply {
        moveTo(tS.x, tS.y)
        lineTo(tE.x, tE.y)
        lineTo(bE.x, bE.y)
        lineTo(bS.x, bS.y)
        close()
    }
    drawPath(rightFace, color = rightColor)

    // Bovenste verlichte vlak (tN -> tE -> tS -> tW)
    val topFace = Path().apply {
        moveTo(tN.x, tN.y)
        lineTo(tE.x, tE.y)
        lineTo(tS.x, tS.y)
        lineTo(tW.x, tW.y)
        close()
    }
    drawPath(topFace, color = topColor)

    if (edgeHighlight != null) {
        drawLine(edgeHighlight, tW, tN, strokeWidth = 1.1f)
        drawLine(edgeHighlight, tN, tE, strokeWidth = 1.1f)
    }
    if (outlineColor != null) {
        val stroke = Stroke(width = 1.15f)
        drawPath(leftFace, color = outlineColor, style = stroke)
        drawPath(rightFace, color = outlineColor, style = stroke)
        drawPath(topFace, color = outlineColor, style = stroke)
    }
}

private fun DrawScope.drawIsoCylinder(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    hUp: Float,
    topColor: Color,
    sideLeftColor: Color,
    sideRightColor: Color,
    shadowColor: Color? = null
) {
    if (shadowColor != null) {
        drawOval(
            color = shadowColor,
            topLeft = Offset(cx - rx * 1.05f, cy - ry * 0.85f),
            size = Size(rx * 2.22f, ry * 2.0f)
        )
    }

    val bodyPath = Path().apply {
        moveTo(cx - rx, cy - hUp)
        lineTo(cx - rx, cy)
        cubicTo(
            cx - rx, cy + ry * 1.32f,
            cx + rx, cy + ry * 1.32f,
            cx + rx, cy
        )
        lineTo(cx + rx, cy - hUp)
        close()
    }
    drawPath(
        path = bodyPath,
        brush = Brush.horizontalGradient(
            colors = listOf(sideLeftColor, sideRightColor),
            startX = cx - rx,
            endX = cx + rx
        )
    )

    drawOval(
        color = topColor,
        topLeft = Offset(cx - rx, cy - hUp - ry),
        size = Size(rx * 2f, ry * 2f)
    )
    val outline = Color(0x881A1612)
    drawPath(bodyPath, color = outline, style = Stroke(width = 1.05f))
    drawOval(
        color = outline,
        topLeft = Offset(cx - rx, cy - hUp - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 1.05f)
    )
}

@Composable
fun FurnitureGraphic(
    type: FurnitureType,
    size: Dp = 28.dp,
    darkTheme: Boolean = isSystemInDarkTheme(),
    modifier: Modifier = Modifier
) {
    val p = palette3D(darkTheme)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        when (type) {
            FurnitureType.BUREAU -> {
                // 3D mahonie bureau met lades, groen vilt en gloeiende bureaulamp
                drawIsoCuboid(
                    cx = w * 0.5f, cy = h * 0.68f,
                    rx = w * 0.40f, ry = h * 0.20f, hUp = h * 0.25f,
                    topColor = p.woodTop, leftColor = p.woodLeft, rightColor = p.woodRight,
                    edgeHighlight = p.woodHighlight, shadowColor = p.shadow
                )
                // Groen schrijfblad bovenop
                drawIsoCuboid(
                    cx = w * 0.47f, cy = h * 0.45f,
                    rx = w * 0.20f, ry = h * 0.10f, hUp = h * 0.02f,
                    topColor = p.feltTop, leftColor = p.feltDark, rightColor = p.feltDark
                )
                // Dossiervelletje op bureau
                drawIsoCuboid(
                    cx = w * 0.46f, cy = h * 0.43f,
                    rx = w * 0.09f, ry = h * 0.05f, hUp = h * 0.015f,
                    topColor = p.paper, leftColor = p.stoneRight, rightColor = p.stoneTop
                )
                // 3D messing bureaulamp + warme gloed
                drawCircle(color = p.glow, radius = w * 0.16f, center = Offset(w * 0.64f, h * 0.34f))
                drawIsoCylinder(
                    cx = w * 0.65f, cy = h * 0.39f,
                    rx = w * 0.07f, ry = h * 0.04f, hUp = h * 0.09f,
                    topColor = p.brassTop, sideLeftColor = p.brassSide, sideRightColor = p.brassTop
                )
            }

            FurnitureType.VLEUGEL -> {
                // 3D vleugelpiano met klavier en glanzende klep
                drawOval(
                    color = p.shadow,
                    topLeft = Offset(w * 0.12f, h * 0.52f),
                    size = Size(w * 0.78f, h * 0.36f)
                )
                // Piano poten
                val legColor = p.ink
                drawLine(legColor, Offset(w * 0.24f, h * 0.60f), Offset(w * 0.24f, h * 0.80f), strokeWidth = w * 0.055f)
                drawLine(legColor, Offset(w * 0.76f, h * 0.58f), Offset(w * 0.76f, h * 0.78f), strokeWidth = w * 0.055f)
                drawLine(legColor, Offset(w * 0.50f, h * 0.70f), Offset(w * 0.50f, h * 0.86f), strokeWidth = w * 0.055f)

                val bodyTop = if (darkTheme) Color(0xFF34312E) else Color(0xFF282522)
                val bodySide = if (darkTheme) Color(0xFF1F1D1B) else Color(0xFF151311)
                val rimPath = Path().apply {
                    moveTo(w * 0.18f, h * 0.44f)
                    lineTo(w * 0.50f, h * 0.24f)
                    quadraticTo(w * 0.86f, h * 0.26f, w * 0.82f, h * 0.48f)
                    lineTo(w * 0.82f, h * 0.60f)
                    lineTo(w * 0.48f, h * 0.74f)
                    lineTo(w * 0.18f, h * 0.58f)
                    close()
                }
                drawPath(rimPath, color = bodySide)

                val lidPath = Path().apply {
                    moveTo(w * 0.18f, h * 0.44f)
                    lineTo(w * 0.50f, h * 0.24f)
                    quadraticTo(w * 0.86f, h * 0.26f, w * 0.80f, h * 0.46f)
                    lineTo(w * 0.48f, h * 0.62f)
                    close()
                }
                drawPath(lidPath, color = bodyTop)
                // Klavier vooraan
                drawIsoCuboid(
                    cx = w * 0.34f, cy = h * 0.56f,
                    rx = w * 0.15f, ry = h * 0.07f, hUp = h * 0.04f,
                    topColor = p.paper, leftColor = p.stoneRight, rightColor = p.stoneTop
                )
            }

            FurnitureType.OPEN_HAARD -> {
                // 3D stenen haardmantel met diepe vuurkist & vlammenspel
                drawIsoCuboid(
                    cx = w * 0.5f, cy = h * 0.72f,
                    rx = w * 0.38f, ry = h * 0.18f, hUp = h * 0.34f,
                    topColor = p.stoneTop, leftColor = p.stoneLeft, rightColor = p.stoneRight,
                    edgeHighlight = p.paper.copy(alpha = 0.25f), shadowColor = p.shadow
                )
                // Schoorsteen opbouw
                drawIsoCuboid(
                    cx = w * 0.5f, cy = h * 0.34f,
                    rx = w * 0.20f, ry = h * 0.10f, hUp = h * 0.18f,
                    topColor = p.stoneTop, leftColor = p.stoneLeft, rightColor = p.stoneRight
                )
                // Donkere vuuropening op rechter/voor-linker zijde
                val firebox = Path().apply {
                    moveTo(w * 0.26f, h * 0.54f)
                    lineTo(w * 0.44f, h * 0.63f)
                    lineTo(w * 0.44f, h * 0.83f)
                    lineTo(w * 0.26f, h * 0.74f)
                    close()
                }
                drawPath(firebox, color = p.ink)
                drawCircle(color = p.glow, radius = w * 0.20f, center = Offset(w * 0.35f, h * 0.69f))
                drawCircle(color = Color(0xFFD9642B), radius = w * 0.085f, center = Offset(w * 0.35f, h * 0.70f))
                drawCircle(color = Color(0xFFF4C152), radius = w * 0.045f, center = Offset(w * 0.35f, h * 0.71f))
            }

            FurnitureType.BOEKENKAST -> {
                // 3D hoge boekenkast met planken & gekleurde boekruggen
                drawIsoCuboid(
                    cx = w * 0.5f, cy = h * 0.74f,
                    rx = w * 0.34f, ry = h * 0.17f, hUp = h * 0.46f,
                    topColor = p.woodTop, leftColor = p.woodLeft, rightColor = p.woodRight,
                    edgeHighlight = p.woodHighlight, shadowColor = p.shadow
                )
                // Boekrijen op het rechter voorvlak
                val bookColors = listOf(
                    Color(0xFF9E2A2B), Color(0xFF2B598A), Color(0xFF2E6F40),
                    Color(0xFFC79535), Color(0xFF6B3E75)
                )
                for (shelf in 0..1) {
                    val baseY = h * (0.44f + shelf * 0.18f)
                    for (b in 0..3) {
                        val bx = w * (0.54f + b * 0.068f)
                        val by = baseY - b * h * 0.032f
                        drawLine(
                            color = bookColors[(shelf * 2 + b) % bookColors.size],
                            start = Offset(bx, by),
                            end = Offset(bx, by + h * 0.12f),
                            strokeWidth = w * 0.052f
                        )
                    }
                }
            }

            FurnitureType.EETTAFEL -> {
                // 3D eettafel met 4 stoeltjes en porseleinen schaal
                drawIsoCuboid(
                    cx = w * 0.26f, cy = h * 0.56f,
                    rx = w * 0.09f, ry = h * 0.05f, hUp = h * 0.14f,
                    topColor = p.woodRight, leftColor = p.woodLeft, rightColor = p.woodRight
                )
                drawIsoCuboid(
                    cx = w * 0.74f, cy = h * 0.56f,
                    rx = w * 0.09f, ry = h * 0.05f, hUp = h * 0.14f,
                    topColor = p.woodRight, leftColor = p.woodLeft, rightColor = p.woodRight
                )
                // Tafelblad op poten
                drawIsoCuboid(
                    cx = w * 0.50f, cy = h * 0.62f,
                    rx = w * 0.34f, ry = h * 0.17f, hUp = h * 0.20f,
                    topColor = p.woodTop, leftColor = p.woodLeft, rightColor = p.woodRight,
                    edgeHighlight = p.woodHighlight, shadowColor = p.shadow
                )
                // Middenstuk (kandelaar / schaal)
                drawIsoCylinder(
                    cx = w * 0.50f, cy = h * 0.42f,
                    rx = w * 0.10f, ry = h * 0.05f, hUp = h * 0.04f,
                    topColor = p.paper, sideLeftColor = p.stoneRight, sideRightColor = p.stoneTop
                )
            }

            FurnitureType.KLUIS -> {
                // 3D stalen kluis met diepe deur en messing draaischijf
                val steelTop = if (darkTheme) Color(0xFF6B7580) else Color(0xFF818C98)
                val steelLeft = if (darkTheme) Color(0xFF343A42) else Color(0xFF474E57)
                val steelRight = if (darkTheme) Color(0xFF4B535E) else Color(0xFF626B76)
                drawIsoCuboid(
                    cx = w * 0.50f, cy = h * 0.72f,
                    rx = w * 0.32f, ry = h * 0.16f, hUp = h * 0.38f,
                    topColor = steelTop, leftColor = steelLeft, rightColor = steelRight,
                    edgeHighlight = Color(0x44FFFFFF), shadowColor = p.shadow
                )
                // Messing draaiwiel op de deur
                drawCircle(color = p.brassSide, radius = w * 0.11f, center = Offset(w * 0.65f, h * 0.54f))
                drawCircle(color = p.brassTop, radius = w * 0.085f, center = Offset(w * 0.64f, h * 0.53f))
                drawCircle(color = steelLeft, radius = w * 0.03f, center = Offset(w * 0.64f, h * 0.53f))
            }

            FurnitureType.BILJARTTAFEL -> {
                // 3D biljarttafel met mahonie rand, groen laken en 3D ballen
                drawIsoCuboid(
                    cx = w * 0.50f, cy = h * 0.68f,
                    rx = w * 0.42f, ry = h * 0.21f, hUp = h * 0.22f,
                    topColor = p.woodTop, leftColor = p.woodLeft, rightColor = p.woodRight,
                    edgeHighlight = p.woodHighlight, shadowColor = p.shadow
                )
                drawIsoCuboid(
                    cx = w * 0.50f, cy = h * 0.46f,
                    rx = w * 0.33f, ry = h * 0.16f, hUp = h * 0.015f,
                    topColor = p.feltTop, leftColor = p.feltDark, rightColor = p.feltDark
                )
                drawCircle(color = p.paper, radius = w * 0.045f, center = Offset(w * 0.39f, h * 0.44f))
                drawCircle(color = Color(0xFFD63230), radius = w * 0.045f, center = Offset(w * 0.55f, h * 0.40f))
                drawCircle(color = Color(0xFFE0B43A), radius = w * 0.045f, center = Offset(w * 0.60f, h * 0.48f))
            }

            FurnitureType.SOFA -> {
                // 3D Chesterfield-bank met zitkussens, armleuningen en rugleuning
                drawIsoCuboid(
                    cx = w * 0.50f, cy = h * 0.70f,
                    rx = w * 0.38f, ry = h * 0.19f, hUp = h * 0.16f,
                    topColor = p.velvetTop, leftColor = p.velvetLeft, rightColor = p.velvetRight,
                    shadowColor = p.shadow
                )
                // Hoge rugleuning achteraan
                drawIsoCuboid(
                    cx = w * 0.39f, cy = h * 0.48f,
                    rx = w * 0.26f, ry = h * 0.11f, hUp = h * 0.18f,
                    topColor = p.velvetTop, leftColor = p.velvetLeft, rightColor = p.velvetRight,
                    edgeHighlight = Color(0x33FFFFFF)
                )
            }

            FurnitureType.KROONLUCHTER -> {
                // 3D staande kroonluchter / messing lamp met stralende lichtkegel
                drawCircle(color = p.glow, radius = w * 0.36f, center = Offset(w * 0.50f, h * 0.36f))
                drawIsoCylinder(
                    cx = w * 0.50f, cy = h * 0.78f,
                    rx = w * 0.18f, ry = h * 0.09f, hUp = h * 0.06f,
                    topColor = p.brassTop, sideLeftColor = p.brassSide, sideRightColor = p.brassTop,
                    shadowColor = p.shadow
                )
                drawLine(p.brassSide, Offset(w * 0.50f, h * 0.70f), Offset(w * 0.50f, h * 0.36f), strokeWidth = w * 0.07f)
                drawIsoCylinder(
                    cx = w * 0.50f, cy = h * 0.36f,
                    rx = w * 0.24f, ry = h * 0.11f, hUp = h * 0.05f,
                    topColor = Color(0xFFFFE596), sideLeftColor = p.brassSide, sideRightColor = p.brassTop
                )
            }

            FurnitureType.SCHILDERIJ -> {
                // 3D schilderij op houten schildersezel met gouden lijst
                drawOval(p.shadow, Offset(w * 0.24f, h * 0.68f), Size(w * 0.52f, h * 0.18f))
                drawLine(p.woodLeft, Offset(w * 0.34f, h * 0.78f), Offset(w * 0.50f, h * 0.22f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
                drawLine(p.woodRight, Offset(w * 0.66f, h * 0.78f), Offset(w * 0.50f, h * 0.22f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
                drawIsoCuboid(
                    cx = w * 0.50f, cy = h * 0.56f,
                    rx = w * 0.26f, ry = h * 0.10f, hUp = h * 0.34f,
                    topColor = p.brassTop, leftColor = p.brassSide, rightColor = Color(0xFF3E5E7A),
                    edgeHighlight = p.brassTop
                )
            }

            FurnitureType.PLANT -> {
                // 3D terracotta bloempot met gelaagd groen bladerdek
                val potTop = if (darkTheme) Color(0xFF9C5135) else Color(0xFFC46B48)
                val potLeft = if (darkTheme) Color(0xFF622D1B) else Color(0xFF884126)
                val potRight = if (darkTheme) Color(0xFF833E26) else Color(0xFFA85435)
                drawIsoCylinder(
                    cx = w * 0.50f, cy = h * 0.76f,
                    rx = w * 0.20f, ry = h * 0.10f, hUp = h * 0.24f,
                    topColor = potTop, sideLeftColor = potLeft, sideRightColor = potRight,
                    shadowColor = p.shadow
                )
                val leafDark = if (darkTheme) Color(0xFF1F4E30) else Color(0xFF235B37)
                val leafMid = if (darkTheme) Color(0xFF2F6F45) else Color(0xFF38824F)
                val leafBright = if (darkTheme) Color(0xFF478F5E) else Color(0xFF55A66E)
                drawCircle(leafDark, radius = w * 0.16f, center = Offset(w * 0.36f, h * 0.44f))
                drawCircle(leafDark, radius = w * 0.16f, center = Offset(w * 0.64f, h * 0.44f))
                drawCircle(leafMid, radius = w * 0.17f, center = Offset(w * 0.50f, h * 0.30f))
                drawCircle(leafBright, radius = w * 0.13f, center = Offset(w * 0.50f, h * 0.45f))
            }

            FurnitureType.KLOK -> {
                // 3D staande klok met wijzerplaat & slinger
                drawIsoCuboid(
                    cx = w * 0.50f, cy = h * 0.78f,
                    rx = w * 0.20f, ry = h * 0.11f, hUp = h * 0.54f,
                    topColor = p.woodTop, leftColor = p.woodLeft, rightColor = p.woodRight,
                    edgeHighlight = p.woodHighlight, shadowColor = p.shadow
                )
                drawCircle(color = p.paper, radius = w * 0.11f, center = Offset(w * 0.60f, h * 0.33f))
                drawLine(p.ink, Offset(w * 0.60f, h * 0.33f), Offset(w * 0.60f, h * 0.25f), strokeWidth = 1.8f, cap = StrokeCap.Round)
                drawLine(p.ink, Offset(w * 0.60f, h * 0.33f), Offset(w * 0.66f, h * 0.35f), strokeWidth = 1.8f, cap = StrokeCap.Round)
                drawCircle(color = p.brassTop, radius = w * 0.055f, center = Offset(w * 0.60f, h * 0.58f))
            }

            FurnitureType.KOFFIETAFEL -> {
                // 3D ronde salontafel met porseleinen kopje
                drawIsoCylinder(
                    cx = w * 0.50f, cy = h * 0.72f,
                    rx = w * 0.08f, ry = h * 0.04f, hUp = h * 0.16f,
                    topColor = p.woodLeft, sideLeftColor = p.woodLeft, sideRightColor = p.woodRight,
                    shadowColor = p.shadow
                )
                drawIsoCylinder(
                    cx = w * 0.50f, cy = h * 0.54f,
                    rx = w * 0.34f, ry = h * 0.17f, hUp = h * 0.06f,
                    topColor = p.woodHighlight, sideLeftColor = p.woodLeft, sideRightColor = p.woodRight
                )
                drawIsoCylinder(
                    cx = w * 0.48f, cy = h * 0.46f,
                    rx = w * 0.09f, ry = h * 0.05f, hUp = h * 0.045f,
                    topColor = p.paper, sideLeftColor = p.stoneRight, sideRightColor = p.stoneTop
                )
            }

            FurnitureType.GLOBE -> {
                // 3D wereldbol op mahonie standaard met messing ring
                drawIsoCylinder(
                    cx = w * 0.50f, cy = h * 0.80f,
                    rx = w * 0.18f, ry = h * 0.09f, hUp = h * 0.08f,
                    topColor = p.woodTop, sideLeftColor = p.woodLeft, sideRightColor = p.woodRight,
                    shadowColor = p.shadow
                )
                drawLine(p.woodLeft, Offset(w * 0.50f, h * 0.74f), Offset(w * 0.50f, h * 0.58f), strokeWidth = w * 0.06f)
                val oceanBrush = Brush.radialGradient(
                    colors = if (darkTheme) {
                        listOf(Color(0xFF4F8DB8), Color(0xFF214A69))
                    } else {
                        listOf(Color(0xFF5FA2CE), Color(0xFF2A628B))
                    },
                    center = Offset(w * 0.43f, h * 0.36f),
                    radius = w * 0.32f
                )
                drawCircle(brush = oceanBrush, radius = w * 0.23f, center = Offset(w * 0.50f, h * 0.43f))
                drawCircle(color = p.feltTop, radius = w * 0.085f, center = Offset(w * 0.43f, h * 0.38f))
                drawCircle(color = p.feltTop, radius = w * 0.07f, center = Offset(w * 0.58f, h * 0.48f))
                drawCircle(
                    color = p.brassTop,
                    radius = w * 0.26f,
                    center = Offset(w * 0.50f, h * 0.43f),
                    style = Stroke(width = w * 0.042f)
                )
            }
        }
    }
}
