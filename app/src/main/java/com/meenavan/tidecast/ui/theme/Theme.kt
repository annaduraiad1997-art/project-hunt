package com.meenavan.tidecast.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Signature Luxury Palette: Navy • Cream • Amber (with macOS Liquid Glass translucency!)
val OceanAbyss = Color(0xFFF6F1E6)        // Warm sunlit cream base
val OceanSkyTop = Color(0xFFFBF7EE)       // Bright soft cream top
val OceanSkyMid = Color(0xFFF3ECE0)       // Warm ivory cream mid
val OceanSkyBottom = Color(0xFFE7DFCF)    // Subtle matte sand-cream bottom

val OceanDeep = Color(0xFF14283D)         // Deep maritime Navy (headers, active dock pill, hero card)
val OceanCard = Color(0xB3FFFDF7)         // Translucent frosted Cream glass
val OceanCardStrong = Color(0xECFFFDF7)   // Rich frosted Cream for dialogs
val OceanCardElevated = Color(0xCCFDF2DC) // Soft Amber-Cream tinted highlight
val OceanBorder = Color(0x99D9BE91)       // Warm muted Amber-Sand glass rim
val GlassHighlight = Color(0xF5FFFDF8)    // Crisp specular cream-white highlight

val TealGlow = Color(0xFFC97E12)          // Rich warm Amber accent (primary interactive pop!)
val CyanBright = Color(0xFF1D4F7A)        // Crisp maritime Navy-Blue for wind/curves
val Seafoam = Color(0xFF15803D)           // Fresh emerald green (High Tide / Safe / High score)
val MoonGold = Color(0xFFD98A1C)          // Luminous Amber-Gold (Moon / Solunar / Accents)
val CoralWarn = Color(0xFFDC2626)         // Bold signal red (Low Tide / Cancel X / Caution)
val AmberMid = Color(0xFFE09A2B)          // Warm Amber (Moderate / Normal)

val TextPrimary = Color(0xFF14283D)       // Deep Navy ink for maximum sunlight readability
val TextSecondary = Color(0xFF3F5368)     // Muted slate-navy secondary text
val TextMuted = Color(0xFF6B7B8C)         // Soft slate muted labels

val HeaderOnDark = Color(0xFFFBF7EE)      // Crisp warm Cream text on Navy
val HeaderOnDarkMuted = Color(0xFFE8D5AE) // Soft warm Amber-Cream subtext on Navy
val GoldBright = Color(0xFFF5B041)        // Vibrant Amber-Gold highlight on Navy

private val NavyCreamAmberScheme = lightColorScheme(
    primary = OceanDeep,
    onPrimary = Color(0xFFFBF7EE),
    secondary = MoonGold,
    onSecondary = Color.White,
    tertiary = CyanBright,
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
        colorScheme = NavyCreamAmberScheme,
        content = content
    )
}
