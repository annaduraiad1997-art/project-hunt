package com.meenavan.tidecast.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Outdoor Sunlight-Readable Palette: Crisp White Cards + Deep Ocean Navy Header + Blue, Gold & Red
val OceanAbyss = Color(0xFFF0F6FA)        // Bright mist-white main screen background
val OceanDeep = Color(0xFF0B3553)         // Deep marine navy top bar / side drawer header
val OceanCard = Color(0xFFFFFFFF)         // Pure white cards for maximum sunlight clarity
val OceanCardElevated = Color(0xFFE0F2FE) // Selected ice-blue highlight card
val OceanBorder = Color(0xFFBDD4E3)       // Crisp ocean-slate card borders

val TealGlow = Color(0xFF0284C7)          // Bold Ocean Blue (primary accent)
val CyanBright = Color(0xFF1D4ED8)        // Rich Royal Blue (wind / secondary accent)
val Seafoam = Color(0xFF059669)           // Vivid Emerald Green (High activity / Safe / High tide)
val MoonGold = Color(0xFFD97706)          // Rich Outdoor Gold (Moon / Solunar / Highlights)
val CoralWarn = Color(0xFFDC2626)         // Bold Signal Red (Low tide / Caution / Heavy wind)
val AmberMid = Color(0xFFD97706)          // Warm Amber-Gold (Moderate / Normal)

val TextPrimary = Color(0xFF0B2235)       // Deep navy-black ink for crisp outdoor reading
val TextSecondary = Color(0xFF33536B)     // Slate navy secondary text
val TextMuted = Color(0xFF5D7A90)         // Subtle muted label text

val HeaderOnDark = Color(0xFFFFFFFF)
val HeaderOnDarkMuted = Color(0xFFBAE6FD)
val GoldBright = Color(0xFFFBBF24)        // Bright gold for dark navy surfaces / moon disc

private val SunlightColorScheme = lightColorScheme(
    primary = TealGlow,
    onPrimary = Color.White,
    secondary = CyanBright,
    onSecondary = Color.White,
    tertiary = MoonGold,
    onTertiary = Color.White,
    background = OceanAbyss,
    onBackground = TextPrimary,
    surface = OceanCard,
    onSurface = TextPrimary,
    surfaceVariant = OceanCardElevated,
    onSurfaceVariant = TextSecondary,
    outline = OceanBorder,
    error = CoralWarn
)

@Composable
fun TideCastTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SunlightColorScheme,
        content = content
    )
}
