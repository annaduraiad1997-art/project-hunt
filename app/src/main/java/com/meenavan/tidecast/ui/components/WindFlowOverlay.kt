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
 * 4-tier color coding for wind speed on the satellite map:
 * - Light (< 12 km/h): Cyan/Green (#22D3EE)
 * - Normal (12–21 km/h): Yellow/Gold (#FACC15)
 * - High (22–31 km/h): Orange (#FB923C)
 * - Heavy (32+ km/h): Bright Red (#EF4444)
 */
fun windSpeedColor(windSpeedKmh: Double): Color = when {
    windSpeedKmh >= 32.0 -> Color(0xFFEF4444)
    windSpeedKmh >= 22.0 -> Color(0xFFFB923C)
    windSpeedKmh >= 12.0 -> Color(0xFFFACC15)
    else -> Color(0xFF22D3EE)
}

fun windSpeedTierLabel(windSpeedKmh: Double, isTamil: Boolean): String = when {
    windSpeedKmh >= 32.0 -> if (isTamil) "கடும் காற்று (Heavy)" else "Heavy"
    windSpeedKmh >= 22.0 -> if (isTamil) "அதிக காற்று (High)" else "High"
    windSpeedKmh >= 12.0 -> if (isTamil) "சாதாரண காற்று (Normal)" else "Normal"
    else -> if (isTamil) "லேசான காற்று (Light)" else "Light"
}

/**
 * Animated directional wind arrow overlay rendered above the satellite map.
 * Meteorological convention: `windFromDegrees` is the bearing wind blows FROM;
 * arrows flow TOWARD `(windFromDegrees + 180°) % 360`.
 */
@Composable
fun WindFlowOverlay(
    windFromDegrees: Double,
    windSpeedKmh: Double,
    modifier: Modifier = Modifier
) {
    val toBearingRad = Math.toRadians(((windFromDegrees + 180.0) % 360.0) - 90.0)
    val dx = cos(toBearingRad).toFloat()
    val dy = sin(toBearingRad).toFloat()

    // Scale cycle speed, arrow thickness, and length clearly with wind intensity
    val durationMs = when {
        windSpeedKmh >= 32.0 -> 1250
        windSpeedKmh >= 22.0 -> 1800
        windSpeedKmh >= 12.0 -> 2600
        else -> 3700
    }
    val strokeW = when {
        windSpeedKmh >= 32.0 -> 5.2f
        windSpeedKmh >= 22.0 -> 4.4f
        windSpeedKmh >= 12.0 -> 3.6f
        else -> 2.8f
    }
    val baseTail = when {
        windSpeedKmh >= 32.0 -> 54f
        windSpeedKmh >= 22.0 -> 48f
        windSpeedKmh >= 12.0 -> 40f
        else -> 32f
    }
    val arrowColor = windSpeedColor(windSpeedKmh)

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
                            lengthScale = 0.78f + rng.nextFloat() * 0.45f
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
        val travelDist = 120f
        val headSize = if (windSpeedKmh >= 22.0) 13.5f else 11f
        val perpX = -dy
        val perpY = dx

        particles.forEach { p ->
            val t = (progress + p.phaseOffset) % 1f
            val alpha = sin(t * Math.PI).toFloat().coerceIn(0f, 1f) * 0.92f
            val travel = (t - 0.5f) * travelDist

            val centerX = p.normX * size.width + dx * travel
            val centerY = p.normY * size.height + dy * travel
            val tailLen = baseTail * p.lengthScale

            val tailStart = Offset(centerX - dx * tailLen, centerY - dy * tailLen)
            val tip = Offset(centerX + dx * (tailLen * 0.35f), centerY + dy * (tailLen * 0.35f))

            // Dark outline halo for high contrast over satellite imagery
            drawLine(
                color = Color(0xFF041017).copy(alpha = alpha * 0.65f),
                start = tailStart,
                end = tip,
                strokeWidth = strokeW + 3.4f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = arrowColor.copy(alpha = alpha),
                start = tailStart,
                end = tip,
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )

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
                color = Color(0xFF041017).copy(alpha = alpha * 0.65f),
                style = Stroke(width = strokeW + 3.0f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = headPath,
                color = arrowColor.copy(alpha = alpha),
                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}
