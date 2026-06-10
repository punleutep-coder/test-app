package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SparboxGoldDark,
    onPrimary = SparboxPaperDeepDark,
    secondary = SparboxSuccessDark,
    onSecondary = Color.White,
    background = SparboxPaperDeepDark,
    surface = SparboxPaperDark,
    onBackground = SparboxInkDark,
    onSurface = SparboxInkDark,
    surfaceVariant = SparboxPaperDeepDark,
    onSurfaceVariant = SparboxMutedDark,
    outline = SparboxInkDark
)

private val LightColorScheme = lightColorScheme(
    primary = SparboxGoldLight,
    onPrimary = SparboxPaperDeepLight,
    secondary = SparboxSuccessLight,
    onSecondary = Color.White,
    background = SparboxPaperDeepLight,
    surface = SparboxPaperLight,
    onBackground = SparboxInkLight,
    onSurface = SparboxInkLight,
    surfaceVariant = SparboxPaperDeepLight,
    onSurfaceVariant = SparboxMutedLight,
    outline = SparboxInkLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
