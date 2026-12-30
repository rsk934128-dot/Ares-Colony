package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AresColorScheme = darkColorScheme(
    primary = MarsTerracotta,
    onPrimary = BasaltVoid,
    primaryContainer = MarsEmberContainer,
    onPrimaryContainer = MarsCoral,
    secondary = OxygenCyan,
    onSecondary = BasaltVoid,
    secondaryContainer = ColorTokens.CyanContainer,
    onSecondaryContainer = OxygenCyan,
    tertiary = FoodEmerald,
    onTertiary = BasaltVoid,
    tertiaryContainer = ColorTokens.EmeraldContainer,
    onTertiaryContainer = FoodEmerald,
    background = BasaltVoid,
    onBackground = AlabasterText,
    surface = BasaltSurface,
    onSurface = AlabasterText,
    surfaceVariant = BasaltCard,
    onSurfaceVariant = SlateSecondary,
    surfaceContainerLowest = BasaltVoid,
    surfaceContainerLow = BasaltSurface,
    surfaceContainer = BasaltCard,
    surfaceContainerHigh = BasaltElevated,
    surfaceContainerHighest = BasaltOutlineSubtle,
    outline = BasaltOutline,
    outlineVariant = BasaltOutlineSubtle,
    error = AlertCrimson,
    onError = BasaltVoid,
    errorContainer = ColorTokens.ErrorContainerDark,
    onErrorContainer = AlertCrimson,
)

private object ColorTokens {
    val CyanContainer = androidx.compose.ui.graphics.Color(0xFF103044)
    val EmeraldContainer = androidx.compose.ui.graphics.Color(0xFF123529)
    val ErrorContainerDark = androidx.compose.ui.graphics.Color(0xFF42191B)
}

val AresShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun AresColonyTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = AresColorScheme,
        typography = AresTypography,
        shapes = AresShapes,
        content = content
    )
}
