package fr.timesup.game.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TeamColors = listOf(
    Color(0xFFE63946),
    Color(0xFF3A86FF),
    Color(0xFF2A9D8F),
    Color(0xFFF4A261),
    Color(0xFF8E44AD),
    Color(0xFFD4A017),
)

fun teamColor(index: Int) = TeamColors[index % TeamColors.size]

val FoundGreen = Color(0xFF2E9E5B)

private val Colors = lightColorScheme(
    primary = Red,
    onPrimary = Color.White,
    primaryContainer = Color.White,
    onPrimaryContainer = Ink,
    secondary = Ink,
    onSecondary = Color.White,
    secondaryContainer = Ink,
    onSecondaryContainer = Yellow,
    tertiary = Red,
    background = Yellow,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFFFF0B8),
    onSurfaceVariant = Color(0xFF4A3A1E),
    surfaceTint = Color.White,
    outline = Ink,
    outlineVariant = Color(0x551B120C),
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFFFF0B8),
)

@Composable
fun TimesUpTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
