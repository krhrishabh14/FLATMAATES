package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PaletteOat,
    onPrimary = PaletteCharcoal,
    primaryContainer = PaletteMocha,
    onPrimaryContainer = PaletteMilk,
    secondary = PaletteTaupe,
    onSecondary = PaletteCharcoal,
    secondaryContainer = PaletteMocha,
    onSecondaryContainer = PaletteOat,
    tertiary = PaletteMilk,
    onTertiary = PaletteCharcoal,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onBackground = PaletteMilk,
    onSurface = PaletteMilk,
    onSurfaceVariant = PaletteOat,
    outline = PaletteTaupe
)

private val LightColorScheme = lightColorScheme(
    primary = PaletteMocha,
    onPrimary = PaletteMilk,
    primaryContainer = PaletteOat,
    onPrimaryContainer = PaletteCharcoal,
    secondary = PaletteTaupe,
    onSecondary = PaletteMilk,
    secondaryContainer = PaletteOat,
    onSecondaryContainer = PaletteMocha,
    tertiary = PaletteCharcoal,
    onTertiary = PaletteMilk,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    onBackground = PaletteCharcoal,
    onSurface = PaletteCharcoal,
    onSurfaceVariant = PaletteMocha,
    outline = PaletteTaupe
)

@Composable
fun FlatMatesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep signature theme consistent
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
