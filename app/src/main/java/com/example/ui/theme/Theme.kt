package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MurdokuLightColorScheme = lightColorScheme(
    primary = CrimsonPrimary,
    onPrimary = ParchmentCard,
    primaryContainer = CrimsonContainerLight,
    onPrimaryContainer = CrimsonOnContainerLight,
    secondary = BrassSecondary,
    onSecondary = ParchmentCard,
    secondaryContainer = BrassContainerLight,
    onSecondaryContainer = BrassOnContainerLight,
    tertiary = SageTertiary,
    onTertiary = ParchmentCard,
    tertiaryContainer = SageContainerLight,
    onTertiaryContainer = SageOnContainerLight,
    background = ParchmentLight,
    onBackground = InkDark,
    surface = ParchmentCard,
    onSurface = InkDark,
    surfaceVariant = ParchmentContainer,
    onSurfaceVariant = InkMuted,
    outline = InkHairline,
    outlineVariant = InkHairline
)

private val MurdokuDarkColorScheme = darkColorScheme(
    primary = CrimsonDark,
    onPrimary = NoirBackground,
    primaryContainer = CrimsonContainerDark,
    onPrimaryContainer = IvoryText,
    secondary = BrassDark,
    onSecondary = NoirBackground,
    secondaryContainer = BrassContainerDark,
    onSecondaryContainer = IvoryText,
    tertiary = SageDark,
    onTertiary = NoirBackground,
    tertiaryContainer = SageContainerDark,
    onTertiaryContainer = IvoryText,
    background = NoirBackground,
    onBackground = IvoryText,
    surface = NoirSurface,
    onSurface = IvoryText,
    surfaceVariant = NoirSurfaceHigh,
    onSurfaceVariant = IvoryMuted,
    outline = NoirHairline,
    outlineVariant = NoirHairline
)

val MurdokuShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MurdokuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MurdokuDarkColorScheme else MurdokuLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MurdokuTypography,
        shapes = MurdokuShapes,
        content = content
    )
}
