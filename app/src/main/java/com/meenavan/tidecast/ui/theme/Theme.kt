package com.meenavan.tidecast.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Apple Liquid Glass + Matte Finish Outdoor Palette (Sunlight-Readable!)
val OceanAbyss = Color(0xFFE6EEF4)        // Soft matte pearl-mist base
val OceanSkyTop = Color(0xFFD5E6F2)       // Matte glacial sky top tint
val OceanSkyMid = Color(0xFFEDF4F8)       // Soft frosted mist middle
val OceanSkyBottom = Color(0xFFE3ECF2)    // Matte coastal fog bottom

val OceanDeep = Color(0xFF1A364B)         // Matte deep marine navy (refined, not harsh black)
val OceanCard = Color(0xB8FFFFFF)         // Translucent frosted glass white (72% opacity)
val OceanCardStrong = Color(0xD9FFFFFF)   // Stronger frosted glass for key overlays (85%)
val OceanCardElevated = Color(0xCCE0EFF9) // Frosted ice-blue glass tint
val OceanBorder = Color(0x99B6CDD9)       // Soft matte glass border
val GlassHighlight = Color(0xEEFFFFFF)    // Specular Apple glass top-edge highlight

val TealGlow = Color(0xFF0E7490)          // Matte ocean teal-blue (primary accent)
val CyanBright = Color(0xFF2563A8)        // Matte cobalt blue (secondary / wind)
val Seafoam = Color(0xFF1B8A6B)           // Matte sea-sage green (High / Safe / High tide)
val MoonGold = Color(0xFFC48A28)          // Matte brushed gold (Moon / Solunar / Accents)
val CoralWarn = Color(0xFFC8464E)         // Matte coral-crimson (Low tide / Alert)
val AmberMid = Color(0xFFCB8624)          // Matte warm amber (Moderate)

val TextPrimary = Color(0xFF112A3E)       // Deep matte navy ink
val TextSecondary = Color(0xFF3E5B70)     // Muted slate text
val TextMuted = Color(0xFF688396)         // Soft matte label text

val HeaderOnDark = Color(0xFFF6FAFD)
val HeaderOnDarkMuted = Color(0xFFC6DEEE)
val GoldBright = Color(0xFFEAB348)        // Soft matte luminous gold on navy

private val GlassMatteColorScheme = lightColorScheme(
    primary = TealGlow,
    onPrimary = Color.White,
    secondary = CyanBright,
    onSecondary = Color.White,
    tertiary = MoonGold,
    onTertiary = Color.White,
    background = OceanAbyss,
    onBackground = TextPrimary,
    surface = OceanCardStrong,
    onSurface = TextPrimary,
    surfaceVariant = OceanCardElevated,
    onSurfaceVariant = TextSecondary,
    outline = OceanBorder,
    error = CoralWarn
)

@Composable
fun TideCastTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GlassMatteColorScheme,
        content = content
    )
}
