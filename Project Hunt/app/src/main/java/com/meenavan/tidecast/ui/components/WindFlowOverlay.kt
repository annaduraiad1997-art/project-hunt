package com.meenavan.tidecast.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.meenavan.tidecast.ui.theme.AmberMid
import com.meenavan.tidecast.ui.theme.CoralWarn
import com.meenavan.tidecast.ui.theme.CyanBright
import com.meenavan.tidecast.ui.theme.TealGlow
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class WindParticle(
    val normX: Float, // 0..1 base position
    val normY: Float, // 0..1 base position
    val phaseOffset: Float, // 0..1 stagger
    val lengthScale: Float // 0.7..1.3
)

/**
 * Animated directional wind arrow overlay rendered above the satellite map.
 *
 * Meteorological convention: `windFromDegrees` is the compass bearing the wind
 * blows FROM (0° = North, 90° = East). Arrows travel TOWARD `windFromDegrees + 180°`.
 */
@Composable
fun WindFlowOverlay(
    windFromDegrees: Double,
    windSpeedKmh: Double,
    modifier: Modifier = Modifier
) {
    // Convert meteorological "from" bearing to screen travel vector (x right, y down)
    val toBearingRad = Math.toRadians(((windFromDegrees + 180.0) % 360.0) - 90.0)
    val dx = cos(toBearingRad).toFloat()
    val dy = sin(toBearingRad).toFloat()

    // Scale cycle duration inversely with wind speed (faster wind = brisker arrows)
    val durationMs = when {
        windSpeedKmh >= 32.0 -> 1400
        windSpeedKmh >= 22.0 -> 2000
        windSpeedKmh >= 12.0 -> 2800
        else -> 3800
    }

    val arrowColor = when {
        windSpeedKmh >= 30.0 -> CoralWarn
        windSpeedKmh >= 19.0 -> AmberMid
        windSpeedKmh >= 10.0 -> TealGlow
        else -> CyanBright
    }

    val particles = remember {
        val rng = Random(42)
        val gridCols = 6
        val gridRows = 7
        buildList {
            for (r in 0 until gridRows) {
                for (c in 0 until gridCols) {
                    val jitterX = (rng.nextFloat() - 0.5f) * 0.11f
                    val jitterY = (rng.nextFloat() - 0.5f) * 0.09f
                    add(
                        WindParticle(
                            normX = ((c + 0.5f) / gridCols + jitterX).coerceIn(0.03f, 0.97f),
                            normY = ((r + 0.5f) / gridRows + jitterY).coerceIn(0.03f, 0.97f),
                            phaseOffset = rng.nextFloat(),
                            lengthScale = 0.78f + rng.nextFloat() * 0.48f
                        )
                    )
                }
            }
        }
    }

    val transition = rememberInfiniteTransition(label = "wind_flow")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wind_progress"
    )

    Canvas(modifier = modifier) {
        val travelDist = 115f
        val baseTail = 42f
        val headSize = 11f
        val perpX = -dy
        val perpY = dx

        particles.forEach { p ->
            val t = (progress + p.phaseOffset) % 1f
            // Smooth fade-in and fade-out along each arrow's travel path
            val alpha = sin(t * Math.PI).toFloat().coerceIn(0f, 1f) * 0.88f
            val travel = (t - 0.5f) * travelDist

            val centerX = p.normX * size.width + dx * travel
            val centerY = p.normY * size.height + dy * travel
            val tailLen = baseTail * p.lengthScale

            val tailStart = Offset(centerX - dx * tailLen, centerY - dy * tailLen)
            val tip = Offset(centerX + dx * (tailLen * 0.35f), centerY + dy * (tailLen * 0.35f))

            // Subtle dark halo for crisp contrast over both bright land & dark ocean satellite imagery
            drawLine(
                color = Color(0xFF041017).copy(alpha = alpha * 0.55f),
                start = tailStart,
                end = tip,
                strokeWidth = 6.5f,
                cap = StrokeCap.Round
            )

            // Main flowing wind streak
            drawLine(
                color = arrowColor.copy(alpha = alpha),
                start = tailStart,
                end = tip,
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )

            // Arrowhead pointing in exact travel direction (wind blowing TOWARD)
            val leftWing = Offset(
                tip.x - dx * headSize + perpX * (headSize * 0.65f),
                tip.y - dy * headSize + perpY * (headSize * 0.65f)
            )
            val rightWing = Offset(
                tip.x - dx * headSize - perpX * (headSize * 0.65f),
                tip.y - dy * headSize - perpY * (headSize * 0.65f)
            )

            val headPath = Path().apply {
                moveTo(leftWing.x, leftWing.y)
                lineTo(tip.x, tip.y)
                lineTo(rightWing.x, rightWing.y)
            }

            drawPath(
                path = headPath,
                color = Color(0xFF041017).copy(alpha = alpha * 0.55f),
                style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = headPath,
                color = arrowColor.copy(alpha = alpha),
                style = Stroke(width = 3.0f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}
