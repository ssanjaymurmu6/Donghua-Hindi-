package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KinoColorScheme = darkColorScheme(
    primary = CinemaAmber,
    onPrimary = OnAmber,
    primaryContainer = CinemaAmberDark,
    onPrimaryContainer = CinemaAmberSoft,
    secondary = MoonlightSilver,
    onSecondary = Obsidian,
    secondaryContainer = RaisedGraphite,
    onSecondaryContainer = OffWhite,
    tertiary = TierPlusColor,
    onTertiary = Obsidian,
    background = Obsidian,
    onBackground = OffWhite,
    surface = Obsidian,
    onSurface = OffWhite,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = MoonlightSilver,
    surfaceContainerLowest = MidnightVoid,
    surfaceContainerLow = ElevatedSlate,
    surfaceContainer = ElevatedSlate,
    surfaceContainerHigh = RaisedGraphite,
    surfaceContainerHighest = RaisedGraphite,
    outline = CardBorder,
    outlineVariant = CardBorder.copy(alpha = 0.6f),
    error = LockedRose,
    onError = Obsidian,
    errorContainer = ErrorContainerDark,
    onErrorContainer = LockedRose
)

val KinoShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun KinoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KinoColorScheme,
        typography = KinoTypography,
        shapes = KinoShapes,
        content = content
    )
}
