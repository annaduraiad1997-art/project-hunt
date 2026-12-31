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
import com.meenavan.tidecast.ui.theme.OceanSkyBottom
import com.meenavan.tidecast.ui.theme.OceanSkyMid
import com.meenavan.tidecast.ui.theme.OceanSkyTop

/**
 * Cream + subtle Navy & Amber ambient mist backdrop so translucent macOS-style
 * frosted glass panels refract real depth while staying crisp in bright sunlight.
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
                // Warm Amber sun mist orb (top-right)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFF5B041).copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.13f),
                        radius = size.width * 0.68f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.13f),
                    radius = size.width * 0.68f
                )
                // Soft Navy depth orb (mid-left)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF14283D).copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.10f, size.height * 0.48f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.10f, size.height * 0.48f),
                    radius = size.width * 0.65f
                )
                // Rich Amber glow orb (bottom-right)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFD98A1C).copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width * 0.82f, size.height * 0.88f),
                        radius = size.width * 0.72f
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.88f),
                    radius = size.width * 0.72f
                )
            },
        content = content
    )
}

/**
 * Frosted Cream Glass panel with crisp specular rim and soft Navy shadow.
 */
fun Modifier.glassPanel(
    cornerRadius: Dp = 26.dp,
    alpha: Float = 0.68f,
    elevation: Dp = 10.dp,
    tint: Color = Color(0xFFFFFDF7)
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color(0xFF14283D).copy(alpha = 0.16f),
            spotColor = Color(0xFF14283D).copy(alpha = 0.22f)
        )
        .clip(shape)
        .background(
            Brush.verticalGradient(
                colors = listOf(
                    tint.copy(alpha = (alpha + 0.16f).coerceAtMost(0.92f)),
                    tint.copy(alpha = alpha),
                    tint.copy(alpha = (alpha - 0.08f).coerceAtLeast(0.32f))
                )
            )
        )
        .border(
            width = 1.2.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.92f),
                    Color(0xFFF5D89B).copy(alpha = 0.45f),
                    Color(0xFF14283D).copy(alpha = 0.18f)
                )
            ),
            shape = shape
        )
}

/**
 * True floating macOS M4 Dock translucent Cream-Glass window with deep soft Navy shadow.
 */
fun Modifier.macGlassDock(
    cornerRadius: Dp = 30.dp,
    elevation: Dp = 20.dp
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color(0xFF0E1F31).copy(alpha = 0.28f),
            spotColor = Color(0xFF0E1F31).copy(alpha = 0.36f)
        )
        .clip(shape)
        .background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFFDF7).copy(alpha = 0.62f),
                    Color(0xFFF3E9D4).copy(alpha = 0.44f)
                )
            )
        )
        .border(
            width = 1.3.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.94f),
                    Color(0xFFF5B041).copy(alpha = 0.42f),
                    Color(0xFF14283D).copy(alpha = 0.24f)
                )
            ),
            shape = shape
        )
}

/**
 * Deep matte Navy glass surface with brushed Amber edge (Header pill, active tab, Hero score card).
 */
fun Modifier.matteDarkGlass(
    cornerRadius: Dp = 26.dp,
    elevation: Dp = 10.dp
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color(0xFF0B1928).copy(alpha = 0.30f),
            spotColor = Color(0xFF0B1928).copy(alpha = 0.36f)
        )
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(
                    Color(0xEB1D3856),
                    Color(0xF014283D),
                    Color(0xF20F2032)
                )
            )
        )
        .border(
            width = 1.15.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFF5B041).copy(alpha = 0.65f),
                    Color(0xFFFBF7EE).copy(alpha = 0.22f),
                    Color(0xFFF5B041).copy(alpha = 0.40f)
                )
            ),
            shape = shape
        )
}
