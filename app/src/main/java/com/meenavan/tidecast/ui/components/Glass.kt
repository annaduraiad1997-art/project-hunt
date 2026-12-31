package com.meenavan.tidecast.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.meenavan.tidecast.ui.theme.GlassHighlight
import com.meenavan.tidecast.ui.theme.MoonGold
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanSkyBottom
import com.meenavan.tidecast.ui.theme.OceanSkyMid
import com.meenavan.tidecast.ui.theme.OceanSkyTop
import com.meenavan.tidecast.ui.theme.TealGlow

/**
 * Soft matte layered coastal backdrop with subtle translucent ambient orbs
 * so frosted glass cards visibly refract depth without hurting sunlight readability.
 */
@Composable
fun GlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(OceanSkyTop, OceanSkyMid, OceanSkyBottom)
                )
            )
            .drawBehind {
                // Soft matte teal mist orb (top-right)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(TealGlow.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.12f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.12f),
                    radius = size.width * 0.65f
                )
                // Warm matte sand-gold glow orb (mid-left)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(MoonGold.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.48f),
                        radius = size.width * 0.62f
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.48f),
                    radius = size.width * 0.62f
                )
                // Cool coastal blue orb (bottom-right)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF2563A8).copy(alpha = 0.13f), Color.Transparent),
                        center = Offset(size.width * 0.82f, size.height * 0.88f),
                        radius = size.width * 0.70f
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.88f),
                    radius = size.width * 0.70f
                )
            },
        content = content
    )
}

/**
 * Apple-style frosted glass surface modifier with specular highlight border and rounded bubble corners.
 */
fun Modifier.glassPanel(
    cornerRadius: Dp = 26.dp,
    alpha: Float = 0.76f,
    elevation: Dp = 6.dp,
    tint: Color = Color.White
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color(0xFF1A364B).copy(alpha = 0.12f),
            spotColor = Color(0xFF1A364B).copy(alpha = 0.16f)
        )
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(
                    tint.copy(alpha = (alpha + 0.10f).coerceAtMost(0.94f)),
                    tint.copy(alpha = alpha)
                )
            )
        )
        .border(
            width = 1.2.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    GlassHighlight.copy(alpha = 0.92f),
                    OceanBorder.copy(alpha = 0.55f),
                    GlassHighlight.copy(alpha = 0.50f)
                )
            ),
            shape = shape
        )
}

/**
 * Dark matte-glass surface modifier for hero cards, headers, and floating contrast chips.
 */
fun Modifier.matteDarkGlass(
    cornerRadius: Dp = 26.dp,
    elevation: Dp = 8.dp
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color(0xFF0E2233).copy(alpha = 0.25f),
            spotColor = Color(0xFF0E2233).copy(alpha = 0.28f)
        )
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(
                    Color(0xE81E3F58),
                    Color(0xEE152E41)
                )
            )
        )
        .border(
            width = 1.1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.10f),
                    Color(0xFFEAB348).copy(alpha = 0.28f)
                )
            ),
            shape = shape
        )
}
