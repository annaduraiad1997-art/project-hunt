package com.meenavan.tidecast.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meenavan.tidecast.data.FeedingWindow
import com.meenavan.tidecast.data.HourlyCondition
import com.meenavan.tidecast.data.TideEvent
import com.meenavan.tidecast.data.TideEventType
import com.meenavan.tidecast.domain.FishingScoreEngine
import com.meenavan.tidecast.ui.theme.AmberMid
import com.meenavan.tidecast.ui.theme.CoralWarn
import com.meenavan.tidecast.ui.theme.CyanBright
import com.meenavan.tidecast.ui.theme.GoldBright
import com.meenavan.tidecast.ui.theme.MoonGold
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanCardElevated
import com.meenavan.tidecast.ui.theme.OceanDeep
import com.meenavan.tidecast.ui.theme.Seafoam
import com.meenavan.tidecast.ui.theme.TealGlow
import com.meenavan.tidecast.ui.theme.TextMuted
import com.meenavan.tidecast.ui.theme.TextPrimary
import java.time.LocalDateTime
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Interactive 24-Hour Tide Curve with draggable/tappable cursor scrubber!
 * Drag or tap anywhere across the graph to read exact time, sea-level height,
 * rising/falling trend, wind speed/direction, and wave height.
 */
@Composable
fun TideCurveChart(
    hourly: List<HourlyCondition>,
    tideEvents: List<TideEvent>,
    majorWindows: List<FeedingWindow>,
    isToday: Boolean,
    modifier: Modifier = Modifier
) {
    val points = remember(hourly) {
        hourly.mapNotNull { h ->
            h.seaLevelMeters?.let { h.time.hour + h.time.minute / 60f to it.toFloat() }
        }.sortedBy { it.first }
    }

    val initialHour = remember(isToday, points) {
        if (isToday) {
            val now = LocalDateTime.now()
            (now.hour + now.minute / 60f).coerceIn(0f, 23f)
        } else {
            12f
        }
    }
    var selectedHour by remember(points) { mutableStateOf(initialHour) }

    if (points.size < 2) return

    // Interpolate exact sea-level height & slope at cursor position
    val cursorHeight = remember(selectedHour, points) {
        interpolateHeight(points, selectedHour)
    }
    val nextHeight = remember(selectedHour, points) {
        interpolateHeight(points, (selectedHour + 0.25f).coerceAtMost(23.9f))
    }
    val isRising = nextHeight >= cursorHeight
    val nearestHourly = remember(selectedHour, hourly) {
        hourly.minByOrNull { kotlin.math.abs((it.time.hour + it.time.minute / 60f) - selectedHour) }
    }

    val padLeftPx = 56f
    val padRightPx = 28f

    Column(modifier = modifier.fillMaxWidth()) {
        // Live Cursor Readout Pill (Gold + Blue + Red high contrast!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(OceanCardElevated)
                .border(1.dp, TealGlow.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    FishingScoreEngine.formatHourDecimal(selectedHour.toDouble()),
                    color = OceanDeep,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    if (isRising) "↑ Rising Tide" else "↓ Falling Tide",
                    color = if (isRising) Seafoam else CoralWarn,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    String.format(Locale.US, "%.2f m", cursorHeight),
                    color = TealGlow,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text("Sea Level", color = TextMuted, fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                val wind = nearestHourly?.windSpeedKmh
                val dir = FishingScoreEngine.compassDirectionEn(nearestHourly?.windDirectionDegrees)
                Text(
                    wind?.let { String.format(Locale.US, "%.0f km/h %s", it, dir) } ?: "--",
                    color = wind?.let { windSpeedColor(it) } ?: TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    nearestHourly?.waveHeightMeters?.let { String.format(Locale.US, "Wave %.1fm", it) } ?: "Wave --",
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(215.dp)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        val usable = (size.width - padLeftPx - padRightPx).coerceAtLeast(1f)
                        val frac = ((offset.x - padLeftPx) / usable).coerceIn(0f, 1f)
                        selectedHour = (frac * 23f)
                    }
                }
                .pointerInput(points) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val usable = (size.width - padLeftPx - padRightPx).coerceAtLeast(1f)
                        val frac = ((change.position.x - padLeftPx) / usable).coerceIn(0f, 1f)
                        selectedHour = (frac * 23f)
                    }
                }
        ) {
            val padLeft = padLeftPx
            val padRight = padRightPx
            val padTop = 34f
            val padBottom = 42f
            val chartW = size.width - padLeft - padRight
            val chartH = size.height - padTop - padBottom

            val minVal = points.minOf { it.second }
            val maxVal = points.maxOf { it.second }
            val span = max(maxVal - minVal, 0.25f)
            val yMin = minVal - span * 0.16f
            val yMax = maxVal + span * 0.18f

            fun xForHour(h: Float): Float = padLeft + (h / 23f).coerceIn(0f, 1f) * chartW
            fun yForHeight(v: Float): Float = padTop + (1f - (v - yMin) / (yMax - yMin)) * chartH

            // Shade Solunar major feeding windows in warm gold
            majorWindows.forEach { w ->
                val startX = xForHour(w.startHour.toFloat())
                val endX = xForHour(w.endHour.toFloat())
                if (endX > startX) {
                    drawRect(
                        color = GoldBright.copy(alpha = 0.22f),
                        topLeft = Offset(startX, padTop),
                        size = Size(endX - startX, chartH)
                    )
                }
            }

            // Horizontal dashed grid + Y-axis labels
            val textPaint = Paint().apply {
                color = android.graphics.Color.parseColor("#33536B")
                textSize = 23f
                isAntiAlias = true
            }
            for (i in 0..3) {
                val frac = i / 3f
                val y = padTop + frac * chartH
                val value = yMax - frac * (yMax - yMin)
                drawLine(
                    color = OceanBorder.copy(alpha = 0.7f),
                    start = Offset(padLeft, y),
                    end = Offset(size.width - padRight, y),
                    strokeWidth = 1.2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )
                drawContext.canvas.nativeCanvas.drawText(
                    String.format(Locale.US, "%.1fm", value),
                    4f,
                    y + 8f,
                    textPaint
                )
            }

            // X-axis hour labels
            val hours = listOf(0 to "12a", 6 to "6a", 12 to "12p", 18 to "6p", 23 to "11p")
            val xLabelPaint = Paint().apply {
                color = android.graphics.Color.parseColor("#33536B")
                textSize = 23f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            hours.forEach { (h, label) ->
                drawContext.canvas.nativeCanvas.drawText(
                    label,
                    xForHour(h.toFloat()),
                    size.height - 8f,
                    xLabelPaint
                )
            }

            // Smooth ocean-blue cubic curve
            val curvePath = Path()
            val fillPath = Path()
            val coords = points.map { Offset(xForHour(it.first), yForHeight(it.second)) }
            curvePath.moveTo(coords.first().x, coords.first().y)
            fillPath.moveTo(coords.first().x, padTop + chartH)
            fillPath.lineTo(coords.first().x, coords.first().y)

            for (i in 0 until coords.size - 1) {
                val p0 = coords[i]
                val p1 = coords[i + 1]
                val midX = (p0.x + p1.x) / 2f
                curvePath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                fillPath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }
            fillPath.lineTo(coords.last().x, padTop + chartH)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(TealGlow.copy(alpha = 0.36f), Color.Transparent),
                    startY = padTop,
                    endY = padTop + chartH
                )
            )
            drawPath(
                path = curvePath,
                color = CyanBright,
                style = Stroke(width = 5.5f, cap = StrokeCap.Round)
            )

            // High / Low event markers (Green H, Red L)
            val markerPaint = Paint().apply {
                textSize = 24f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
                isFakeBoldText = true
            }
            tideEvents.forEach { ev ->
                val h = ev.time.hour + ev.time.minute / 60f
                val cx = xForHour(h)
                val cy = yForHeight(ev.heightMeters.toFloat())
                val color = if (ev.type == TideEventType.HIGH) Seafoam else CoralWarn
                drawCircle(color = Color.White, radius = 11f, center = Offset(cx, cy))
                drawCircle(color = color, radius = 7.5f, center = Offset(cx, cy))

                markerPaint.color = if (ev.type == TideEventType.HIGH) {
                    android.graphics.Color.parseColor("#047857")
                } else {
                    android.graphics.Color.parseColor("#B91C1C")
                }
                val label = if (ev.type == TideEventType.HIGH) "H" else "L"
                val labelY = if (ev.type == TideEventType.HIGH) cy - 16f else cy + 30f
                drawContext.canvas.nativeCanvas.drawText(
                    label,
                    cx,
                    labelY.coerceIn(22f, padTop + chartH + 24f),
                    markerPaint
                )
            }

            // Draggable Interactive Cursor Line & Glowing Handle!
            val curX = xForHour(selectedHour)
            val curY = yForHeight(cursorHeight)
            drawLine(
                color = CoralWarn,
                start = Offset(curX, padTop),
                end = Offset(curX, padTop + chartH),
                strokeWidth = 3.5f
            )
            drawCircle(color = CoralWarn.copy(alpha = 0.25f), radius = 18f, center = Offset(curX, curY))
            drawCircle(color = Color.White, radius = 11f, center = Offset(curX, curY))
            drawCircle(color = MoonGold, radius = 7.5f, center = Offset(curX, curY))
        }

        Text(
            "↔ Tap or drag the red cursor across the curve to inspect any hour",
            color = TextMuted,
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

private fun interpolateHeight(points: List<Pair<Float, Float>>, targetHour: Float): Float {
    if (points.isEmpty()) return 0f
    if (targetHour <= points.first().first) return points.first().second
    if (targetHour >= points.last().first) return points.last().second
    for (i in 0 until points.size - 1) {
        val (h0, v0) = points[i]
        val (h1, v1) = points[i + 1]
        if (targetHour in h0..h1) {
            val frac = if (h1 > h0) (targetHour - h0) / (h1 - h0) else 0f
            return v0 + (v1 - v0) * frac
        }
    }
    return points.last().second
}

@Composable
fun WindSpeedChart(
    hourly: List<HourlyCondition>,
    modifier: Modifier = Modifier
) {
    val points = hourly.mapNotNull { h ->
        h.windSpeedKmh?.let { h.time.hour to it.toFloat() }
    }
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(170.dp)
    ) {
        if (points.isEmpty()) return@Canvas
        val padLeft = 42f
        val padBottom = 34f
        val padTop = 20f
        val padRight = 14f
        val chartW = size.width - padLeft - padRight
        val chartH = size.height - padTop - padBottom
        val maxWind = max(points.maxOf { it.second }, 25f) * 1.15f

        val barWidth = (chartW / points.size.toFloat()) * 0.65f
        val step = chartW / points.size.toFloat()

        val labelPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#33536B")
            textSize = 22f
            isAntiAlias = true
        }
        drawContext.canvas.nativeCanvas.drawText("${maxWind.toInt()}", 4f, padTop + 16f, labelPaint)
        drawContext.canvas.nativeCanvas.drawText("0", 12f, padTop + chartH, labelPaint)

        points.forEachIndexed { idx, (hour, speed) ->
            val barH = (speed / maxWind) * chartH
            val x = padLeft + idx * step + (step - barWidth) / 2f
            val y = padTop + chartH - barH
            val color = windSpeedColor(speed.toDouble())
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(6f, 6f)
            )
            if (hour % 6 == 0) {
                val xp = Paint(labelPaint).apply { textAlign = Paint.Align.CENTER }
                drawContext.canvas.nativeCanvas.drawText(
                    "${hour}h",
                    x + barWidth / 2f,
                    size.height - 6f,
                    xp
                )
            }
        }
    }
}

@Composable
fun MoonPhaseCanvas(
    phaseFraction: Double,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Deep navy lunar disc so golden moon pops cleanly on white cards!
        drawCircle(color = OceanDeep, radius = r, center = center)

        val p = ((phaseFraction % 1.0) + 1.0) % 1.0
        val illumPath = Path()
        val steps = 36
        if (p in 0.02..0.98) {
            val isWaxing = p < 0.5
            for (i in 0..steps) {
                val angle = -PI / 2.0 + (PI * i / steps)
                val x = center.x + (if (isWaxing) cos(angle) else -cos(angle)).toFloat() * r
                val y = center.y + sin(angle).toFloat() * r
                if (i == 0) illumPath.moveTo(x, y) else illumPath.lineTo(x, y)
            }
            val cosPhase = cos(2.0 * PI * p).toFloat()
            for (i in steps downTo 0) {
                val angle = -PI / 2.0 + (PI * i / steps)
                val innerX = center.x + (if (isWaxing) cos(angle) * cosPhase else -cos(angle) * cosPhase).toFloat() * r
                val y = center.y + sin(angle).toFloat() * r
                illumPath.lineTo(innerX, y)
            }
            illumPath.close()
            drawPath(path = illumPath, color = GoldBright)
        }
        drawCircle(
            color = MoonGold.copy(alpha = 0.7f),
            radius = r,
            center = center,
            style = Stroke(width = 1.6f)
        )
    }
}

@Composable
fun WindCompassCanvas(
    degrees: Double,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)

        drawCircle(color = OceanBorder, radius = r, center = c, style = Stroke(width = 4f))
        drawCircle(color = OceanDeep, radius = r - 4f, center = c)

        val textPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#E0F2FE")
            textSize = r * 0.28f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
        drawContext.canvas.nativeCanvas.drawText("N", c.x, c.y - r + r * 0.34f, textPaint)
        drawContext.canvas.nativeCanvas.drawText("S", c.x, c.y + r - r * 0.14f, textPaint)
        drawContext.canvas.nativeCanvas.drawText("E", c.x + r - r * 0.24f, c.y + r * 0.1f, textPaint)
        drawContext.canvas.nativeCanvas.drawText("W", c.x - r + r * 0.24f, c.y + r * 0.1f, textPaint)

        // Arrow showing wind blowing FROM -> TO
        val fromRad = Math.toRadians(degrees - 90.0)
        val toRad = Math.toRadians(((degrees + 180.0) % 360.0) - 90.0)
        val tail = Offset(c.x + cos(fromRad).toFloat() * r * 0.50f, c.y + sin(fromRad).toFloat() * r * 0.50f)
        val tip = Offset(c.x + cos(toRad).toFloat() * r * 0.62f, c.y + sin(toRad).toFloat() * r * 0.62f)
        drawLine(color = GoldBright, start = tail, end = tip, strokeWidth = 6f, cap = StrokeCap.Round)
        drawCircle(color = CoralWarn, radius = 9f, center = tip)
        drawCircle(color = TealGlow, radius = 6f, center = c)
    }
}
