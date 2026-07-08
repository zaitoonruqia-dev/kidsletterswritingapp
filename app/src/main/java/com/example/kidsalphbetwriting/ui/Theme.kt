package com.ruqiazaitoon.kidsalphbetwriting.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Sunshine = Color(0xFFFFD166)
val Coral = Color(0xFFFF6B6B)
val Sky = Color(0xFF4D96FF)
val Mint = Color(0xFF6BCB77)
val Grape = Color(0xFF845EC2)
val Ink = Color(0xFF263238)
val Paper = Color(0xFFFFFBF2)
val Cream = Color(0xFFFFF3D6)
val BubbleBlue = Color(0xFFE6F3FF)
val Chalk = Color(0xFFFFFFFF)

private val DarkColorScheme = darkColorScheme(
    primary = Sunshine,
    onPrimary = Ink,
    secondary = Mint,
    onSecondary = Ink,
    tertiary = Coral,
    background = Color(0xFF162033),
    onBackground = Chalk,
    surface = Color(0xFF26334D),
    onSurface = Chalk
)

private val LightColorScheme = lightColorScheme(
    primary = Sky,
    onPrimary = Chalk,
    secondary = Sunshine,
    onSecondary = Ink,
    tertiary = Coral,
    onTertiary = Chalk,
    background = Paper,
    onBackground = Ink,
    surface = Chalk,
    onSurface = Ink,
    surfaceVariant = BubbleBlue,
    onSurfaceVariant = Ink
)

private val AppTypography = Typography()

@Composable
fun KidsAlphabetWritingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
