package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Every surface role is set: the ones left out fall back to Material's lavender
private val LightColorScheme = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFAEF1E1),
    onPrimaryContainer = Color(0xFF073B33),
    secondary = Teal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFAEF1E1),
    onSecondaryContainer = Color(0xFF073B33),
    tertiary = Teal,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFAEF1E1),
    onTertiaryContainer = Color(0xFF073B33),
    background = Color(0xFFF1F7F5),
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE1EBE8),
    onSurfaceVariant = Color(0xFF455B5D),
    surfaceTint = Teal,
    surfaceBright = Color.White,
    surfaceDim = Color(0xFFD3E1DD),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF1F7F5),
    surfaceContainer = Color(0xFFE9F1EF),
    surfaceContainerHigh = Color(0xFFE1EBE8),
    surfaceContainerHighest = Color(0xFFD8E7E3),
    outline = Color(0xFF718789),
    outlineVariant = Color(0xFFCBDBD7),
    inverseSurface = Ink,
    inverseOnSurface = Color.White,
    inversePrimary = Mint
)

private val DarkColorScheme = darkColorScheme(
    primary = Mint,
    onPrimary = Color(0xFF04382F),
    primaryContainer = Color(0xFF165046),
    onPrimaryContainer = Color(0xFFAEF1E1),
    secondary = Mint,
    onSecondary = Color(0xFF04382F),
    secondaryContainer = Color(0xFF165046),
    onSecondaryContainer = Color(0xFFAEF1E1),
    tertiary = Mint,
    onTertiary = Color(0xFF04382F),
    tertiaryContainer = Color(0xFF165046),
    onTertiaryContainer = Color(0xFFAEF1E1),
    background = Color(0xFF111D22),
    onBackground = Color(0xFFF1F8F6),
    surface = Color(0xFF1A282D),
    onSurface = Color(0xFFF1F8F6),
    surfaceVariant = Color(0xFF263A3E),
    onSurfaceVariant = Color(0xFFBED0D1),
    surfaceTint = Mint,
    surfaceBright = Color(0xFF34494E),
    surfaceDim = Color(0xFF111D22),
    surfaceContainerLowest = Color(0xFF0C161A),
    surfaceContainerLow = Color(0xFF162429),
    surfaceContainer = Color(0xFF1A282D),
    surfaceContainerHigh = Color(0xFF203236),
    surfaceContainerHighest = Color(0xFF263A3E),
    outline = Color(0xFF8AA8AA),
    outlineVariant = Color(0xFF354C50),
    inverseSurface = Color(0xFFF1F8F6),
    inverseOnSurface = Ink,
    inversePrimary = Teal
)

/** A fixed palette, so the app looks the same on every phone. */
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
