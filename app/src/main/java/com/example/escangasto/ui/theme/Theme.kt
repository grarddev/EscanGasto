package com.example.escangasto.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Emerald, onPrimary = Color.White, primaryContainer = Color(0xFF9CF8C1), onPrimaryContainer = Ink,
    secondary = Color(0xFF386A57), onSecondary = Color.White, secondaryContainer = Color(0xFFBCEFD7), onSecondaryContainer = Ink,
    tertiary = Amber, onTertiary = Color.White, tertiaryContainer = Color(0xFFFFDEA7), onTertiaryContainer = Color(0xFF2D1C00),
    background = Canvas, onBackground = Ink, surface = SurfaceLight, onSurface = Ink,
    surfaceVariant = SurfaceSoft, onSurfaceVariant = Color(0xFF445148), outline = OutlineSoft,
    outlineVariant = Color(0xFFD7E2D9), error = Error, onError = Color.White,
    errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002)
)

private val DarkColors = darkColorScheme(
    primary = EmeraldLight, onPrimary = Color(0xFF003822), primaryContainer = Color(0xFF005233), onPrimaryContainer = Color(0xFF9CF8C1),
    secondary = Color(0xFFA0D3BA), onSecondary = Color(0xFF063826), secondaryContainer = Color(0xFF204E3B), onSecondaryContainer = Color(0xFFBCEFD7),
    tertiary = Color(0xFFFFB95C), onTertiary = Color(0xFF492B00), tertiaryContainer = Color(0xFF674000), onTertiaryContainer = Color(0xFFFFDEA7),
    background = CanvasDark, onBackground = InkLight, surface = SurfaceDark, onSurface = InkLight,
    surfaceVariant = SurfaceSoftDark, onSurfaceVariant = Color(0xFFBECABF), outline = OutlineSoftDark,
    outlineVariant = Color(0xFF415046), error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun EscanGastoTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, typography = Typography, content = content)
}
