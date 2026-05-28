package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = LoopRed,
    secondary = GoldGlow,
    tertiary = LoopRedGlow,
    background = ObsidianBlack,
    surface = MidnightGrey,
    onPrimary = CleanWhite,
    onSecondary = ObsidianBlack,
    onBackground = CleanWhite,
    onSurface = CleanWhite
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force Dark Theme only!
    dynamicColor: Boolean = false, // Force custom premium branding palette only!
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
