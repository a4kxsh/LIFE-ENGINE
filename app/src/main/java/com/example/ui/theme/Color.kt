package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object ThemeState {
    var isDark by mutableStateOf(true)
}

// Clean, modern iOS System style colors
val IosBlue = Color(0xFF007AFF)
val IosGreen = Color(0xFF34C759)
val IosOrange = Color(0xFFFF9500)
val IosPink = Color(0xFFFF2D55)
val IosRed = Color(0xFFFF3B30)
val IosPurple = Color(0xFF5856D6)
val IosTeal = Color(0xFF30B0C7)
val IosYellow = Color(0xFFFFCC00)

val AnimeNeonPink = IosPink
val AnimeNeonGreen = IosGreen
val AnimeNeonYellow = IosYellow
val AnimeNeonCyan = IosTeal
val AnimeNeonOrange = IosOrange
val AnimePurple = IosPurple
val AnimeCoral = IosRed

// Transparent RetroCream to support full-bleed background gradients
val RetroCream: Color
    get() = Color.Transparent

// Warm textured manga book page vs ink slate dark mode
val SolidWhite: Color
    get() = if (ThemeState.isDark) Color(0xFF1C1C1E) else Color(0xFFFFFFFF)

val HeavyInk: Color
    get() = if (ThemeState.isDark) Color(0xFFFFFFFF) else Color(0xFF000000)

val BrutalYellow: Color
    get() = if (ThemeState.isDark) Color(0xFFFFFFFF) else Color(0xFF1C1C1E)

val ElectricBlue: Color
    get() = if (ThemeState.isDark) Color(0xFFE5E5EA) else Color(0xFF3A3A3C)

val CoralPunch: Color
    get() = if (ThemeState.isDark) Color(0xFFD1D1D6) else Color(0xFF48484A)

val MutedGray: Color
    get() = Color(0xFF8E8E93)

val DarkCardBg: Color
    get() = if (ThemeState.isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)

val SoftGrayBg: Color
    get() = if (ThemeState.isDark) Color(0xFF121214) else Color(0xFFF2F2F7)

val LightYellow: Color
    get() = if (ThemeState.isDark) Color(0xFF1C1C1E).copy(alpha = 0.8f) else Color(0xFFFFFFFF).copy(alpha = 0.9f)

val LightBlue: Color
    get() = if (ThemeState.isDark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)

// Beautiful dynamic iOS style background gradient
val ThemeGradient: Brush
    @Composable
    get() {
        val startColor = if (ThemeState.isDark) Color(0xFF000000) else Color(0xFFF2F2F7)
        val middleColor = if (ThemeState.isDark) Color(0xFF121214) else Color(0xFFE5E5EA)
        val endColor = if (ThemeState.isDark) Color(0xFF08080C) else Color(0xFFD1D1D6)
        return Brush.verticalGradient(
            colors = listOf(startColor, middleColor, endColor)
        )
    }
