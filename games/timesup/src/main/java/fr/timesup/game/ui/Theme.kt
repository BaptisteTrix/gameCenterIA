package fr.timesup.game.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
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

private val LightColors = lightColorScheme(
    primary = Color(0xFFF2542D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBCF),
    onPrimaryContainer = Color(0xFF3A0B00),
    secondary = Color(0xFF0E9594),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC9F0EE),
    onSecondaryContainer = Color(0xFF002020),
    tertiary = Color(0xFFF5B700),
    background = Color(0xFFFFF8F3),
    onBackground = Color(0xFF231A16),
    surface = Color(0xFFFFF8F3),
    onSurface = Color(0xFF231A16),
    surfaceVariant = Color(0xFFF5DED5),
    onSurfaceVariant = Color(0xFF53433E),
    surfaceContainerLow = Color(0xFFFFF0EA),
    surfaceContainer = Color(0xFFFBEAE3),
    surfaceContainerHigh = Color(0xFFF5E4DD),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF8A65),
    onPrimary = Color(0xFF3A0B00),
    primaryContainer = Color(0xFF7A2A12),
    onPrimaryContainer = Color(0xFFFFDBCF),
    secondary = Color(0xFF5FD4D2),
    onSecondary = Color(0xFF003737),
    secondaryContainer = Color(0xFF004F4F),
    onSecondaryContainer = Color(0xFFC9F0EE),
    tertiary = Color(0xFFFFC857),
    background = Color(0xFF17151C),
    onBackground = Color(0xFFEDE0DB),
    surface = Color(0xFF17151C),
    onSurface = Color(0xFFEDE0DB),
    surfaceVariant = Color(0xFF3A3238),
    onSurfaceVariant = Color(0xFFD8C2BA),
    surfaceContainerLow = Color(0xFF1F1C24),
    surfaceContainer = Color(0xFF25212B),
    surfaceContainerHigh = Color(0xFF2F2A35),
)

@Composable
fun TimesUpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
