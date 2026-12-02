package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BaristamaLightColors = lightColorScheme(
    primary = ScoutRed,
    onPrimary = Color.White,
    primaryContainer = ScoutRedContainer,
    onPrimaryContainer = ScoutOnRedContainer,
    secondary = ScoutGold,
    onSecondary = Color.White,
    secondaryContainer = ScoutGoldContainer,
    onSecondaryContainer = ScoutOnGoldContainer,
    tertiary = ScoutInk,
    onTertiary = Color.White,
    tertiaryContainer = ScoutCreamContainer,
    onTertiaryContainer = ScoutInk,
    background = ScoutCream,
    onBackground = ScoutInk,
    surface = ScoutCreamSurface,
    onSurface = ScoutInk,
    surfaceVariant = ScoutCreamContainer,
    onSurfaceVariant = ScoutMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = ScoutCreamSurface,
    surfaceContainer = ScoutCreamContainer,
    surfaceContainerHigh = ScoutCreamContainerHigh,
    outline = ScoutOutline,
    outlineVariant = ScoutOutlineVariant,
    error = StatusAlpa,
    onError = Color.White,
    errorContainer = StatusAlpaContainer,
    onErrorContainer = ScoutOnRedContainer
)

private val BaristamaDarkColors = darkColorScheme(
    primary = ScoutDarkRed,
    onPrimary = ScoutOnRedContainer,
    primaryContainer = ScoutDarkRedContainer,
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = ScoutDarkGold,
    onSecondary = ScoutOnGoldContainer,
    secondaryContainer = ScoutDarkGoldContainer,
    onSecondaryContainer = ScoutGoldContainer,
    tertiary = ScoutCreamContainer,
    onTertiary = ScoutInk,
    background = ScoutDarkBackground,
    onBackground = ScoutDarkCreamText,
    surface = ScoutDarkSurface,
    onSurface = ScoutDarkCreamText,
    surfaceVariant = ScoutDarkSurfaceHigh,
    onSurfaceVariant = Color(0xFFD6CCC2),
    surfaceContainerLowest = Color(0xFF100E0D),
    surfaceContainerLow = ScoutDarkSurface,
    surfaceContainer = ScoutDarkSurfaceHigh,
    surfaceContainerHigh = Color(0xFF38302C),
    outline = Color(0xFF5C524B),
    outlineVariant = Color(0xFF3D3530),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A)
)

val BaristamaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BaristamaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BaristamaDarkColors else BaristamaLightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = BaristamaTypography,
        shapes = BaristamaShapes,
        content = content
    )
}
