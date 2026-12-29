package com.meenavan.tidecast.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val OceanAbyss = Color(0xFF061620)
val OceanDeep = Color(0xFF0A2230)
val OceanCard = Color(0xFF0F2D3F)
val OceanCardElevated = Color(0xFF153A50)
val OceanBorder = Color(0xFF1F4E68)

val TealGlow = Color(0xFF16C4C2)
val CyanBright = Color(0xFF38BDF8)
val Seafoam = Color(0xFF34D399)
val MoonGold = Color(0xFFFFD166)
val CoralWarn = Color(0xFFFB7185)
val AmberMid = Color(0xFFFBBF24)

val TextPrimary = Color(0xFFF1F7FA)
val TextSecondary = Color(0xFFA6C0CF)
val TextMuted = Color(0xFF6B8A9C)

private val OceanDarkColorScheme = darkColorScheme(
    primary = TealGlow,
    onPrimary = OceanAbyss,
    secondary = CyanBright,
    onSecondary = OceanAbyss,
    tertiary = MoonGold,
    onTertiary = OceanAbyss,
    background = OceanAbyss,
    onBackground = TextPrimary,
    surface = OceanDeep,
    onSurface = TextPrimary,
    surfaceVariant = OceanCard,
    onSurfaceVariant = TextSecondary,
    outline = OceanBorder,
    error = CoralWarn
)

@Composable
fun TideCastTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OceanDarkColorScheme,
        content = content
    )
}
