package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BrutalistColorScheme = darkColorScheme(
    primary = HeavyInk,                      // White / Black
    secondary = BrutalYellow,                // Dynamic dynamic monochromatic contrast
    tertiary = ElectricBlue,
    background = RetroCream,                 // Transparent to show liquid background
    surface = SolidWhite,                    // Frosted glass cards
    onPrimary = Color(0xFF0F1012),
    onSecondary = Color(0xFF0F1012),
    onTertiary = SolidWhite,
    onBackground = HeavyInk,
    onSurface = HeavyInk,
    error = CoralPunch
)

private val CosmicBlueScheme = darkColorScheme(
    primary = HeavyInk,
    secondary = Color(0xFFE5E5EA),          // PLATINUM Silver
    tertiary = Color(0xFFFFFFFF),            // PLATINUM High Gloss
    background = RetroCream,
    surface = SolidWhite,
    onPrimary = Color(0xFF0F1012),
    onSecondary = Color(0xFF0F1012),
    onTertiary = SolidWhite,
    onBackground = HeavyInk,
    onSurface = HeavyInk,
    error = CoralPunch
)

private val CyberpunkOrangeScheme = darkColorScheme(
    primary = HeavyInk,
    secondary = Color(0xFF8E8E93),          // TITANIUM Grey
    tertiary = Color(0xFF48484A),            // TITANIUM Deep Grey
    background = RetroCream,
    surface = SolidWhite,
    onPrimary = Color(0xFF0F1012),
    onSecondary = Color(0xFF0F1012),
    onTertiary = SolidWhite,
    onBackground = HeavyInk,
    onSurface = HeavyInk,
    error = CoralPunch
)

private val RagingRedScheme = darkColorScheme(
    primary = HeavyInk,
    secondary = Color(0xFF3A3A3C),          // CARBON Matte Grey
    tertiary = Color(0xFF1C1C1E),            // CARBON Forged Black
    background = RetroCream,
    surface = SolidWhite,
    onPrimary = Color(0xFF0F1012),
    onSecondary = Color(0xFFFFFFFF),
    onTertiary = SolidWhite,
    onBackground = HeavyInk,
    onSurface = HeavyInk,
    error = Color(0xFF48484A)
)

@Composable
fun MyApplicationTheme(
    activeTheme: String = "YELLOW",
    darkTheme: Boolean = true, // Force dark theme
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val selectedScheme = when (activeTheme) {
        "BLUE" -> CosmicBlueScheme
        "CYBERPUNK_ORANGE" -> CyberpunkOrangeScheme
        "RAGING_RED" -> RagingRedScheme
        else -> BrutalistColorScheme
    }

    MaterialTheme(
        colorScheme = selectedScheme,
        typography = Typography,
        content = content
    )
}

