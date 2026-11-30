package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CluedokuBgBottom
import com.example.ui.theme.CluedokuBgTop
import com.example.ui.theme.CluedokuInk
import com.example.ui.theme.NoirBackground
import com.example.ui.theme.NoirBackgroundBottom

@Composable
fun cluedokuInkColor(darkTheme: Boolean): Color =
    if (darkTheme) Color(0xFF0E0B14) else CluedokuInk

@Composable
fun cluedokuBorderColor(darkTheme: Boolean): Color =
    if (darkTheme) Color(0xFF4C4366) else CluedokuInk

@Composable
fun cluedokuBackdropBrush(darkTheme: Boolean): Brush = Brush.verticalGradient(
    colors = if (darkTheme) {
        listOf(NoirBackground, NoirBackgroundBottom)
    } else {
        listOf(CluedokuBgTop, CluedokuBgBottom)
    }
)

/**
 * Herbruikbare Cluedoku-stijl kaart/knop met scherpe omlijning en strakke harde vector-schaduw rechtsonder.
 */
@Composable
fun CluedokuComicSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    borderWidth: Dp = 1.75.dp,
    shadowOffsetX: Dp = 1.5.dp,
    shadowOffsetY: Dp = 2.5.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    shadowColor: Color = CluedokuInk,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier.padding(end = shadowOffsetX, bottom = shadowOffsetY)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffsetX, y = shadowOffsetY)
                .clip(shape)
                .background(shadowColor)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(backgroundColor)
                .border(borderWidth, borderColor, shape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(enabled = enabled, onClick = onClick)
                    } else {
                        Modifier
                    }
                ),
            content = content
        )
    }
}

/**
 * Variant voor wrap-content kaarten/panelen waarbij `matchParentSize` voor de schaduwlaag wordt gebruikt
 * zonder `fillMaxSize()` op het kind te forceren.
 */
@Composable
fun CluedokuComicCard(
    modifier: Modifier = Modifier,
    fillWidth: Boolean = true,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 2.dp,
    shadowOffsetX: Dp = 2.dp,
    shadowOffsetY: Dp = 3.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    shadowColor: Color = CluedokuInk,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier.padding(end = shadowOffsetX, bottom = shadowOffsetY)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffsetX, y = shadowOffsetY)
                .clip(shape)
                .background(shadowColor)
        )
        Box(
            modifier = Modifier
                .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                .clip(shape)
                .background(backgroundColor)
                .border(borderWidth, borderColor, shape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(onClick = onClick)
                    } else {
                        Modifier
                    }
                ),
            content = content
        )
    }
}
