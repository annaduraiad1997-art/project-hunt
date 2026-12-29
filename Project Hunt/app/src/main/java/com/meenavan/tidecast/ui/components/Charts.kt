package com.meenavan.tidecast.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.meenavan.tidecast.data.FeedingWindow
import com.meenavan.tidecast.data.HourlyCondition
import com.meenavan.tidecast.data.TideEvent
import com.meenavan.tidecast.data.TideEventType
import com.meenavan.tidecast.ui.theme.AmberMid
import com.meenavan.tidecast.ui.theme.CoralWarn
import com.meenavan.tidecast.ui.theme.CyanBright
import com.meenavan.tidecast.ui.theme.MoonGold
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanDeep
import com.meenavan.tidecast.ui.theme.Seafoam
import com.meenavan.tidecast.ui.theme.TealGlow
import java.time.LocalDateTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

@Composable
fun TideCurveChart(
    hourly: List<HourlyCondition>,
    tideEvents: List<TideEvent>,
    majorWindows: List<FeedingWindow>,
    isToday: Boolean,
    modifier: Modifier = Modifier
) {
    val points = hourly.mapNotNull { h ->
        h.seaLevelMeters?.let { h.time.hour + h.time.minute / 60f to it.toFloat() }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
    ) {
        if (points.size < 2) return@Canvas

        val padLeft = 42f
        val padRight = 24f
        val padTop = 34f
        val padBottom = 42f
        val chartW = size.width - padLeft - padRight
        val chartH = size.height - padTop - padBottom

        val minVal = points.minOf { it.second }
        val maxVal = points.maxOf { it.second }
        val span = max(maxVal - minVal, 0.25f)
        val yMin = minVal - span * 0.15f
        val yMax = maxVal + span * 0.15f

        fun xForHour(h: Float): Float = padLeft + (h / 23f).coerceIn(0f, 1f) * chartW
        fun yForHeight(v: Float): Float = padTop + (1f - (v - yMin) / (yMax - yMin)) * chartH

        // Shade Solunar major feeding windows in soft gold
        majorWindows.forEach { w ->
            val startX = xForHour(w.startHour.toFloat())
            val endX = xForHour(w.endHour.toFloat())
            if (endX > startX) {
                drawRect(
                    color = MoonGold.copy(alpha = 0.12f),
                    topLeft = Offset(startX, padTop),
                    size = Size(endX - startX, chartH)
                )
            }
        }

        // Horizontal grid lines + y-axis labels
        val textPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#8FB0C2")
            textSize = 24f
            isAntiAlias = true
        }
        val gridSteps = 3
        for (i in 0..gridSteps) {
            val frac = i / gridSteps.toFloat()
            val y = padTop + frac * chartH
            val value = yMax - frac * (yMax - yMin)
            drawLine(
                color = OceanBorder.copy(alpha = 0.45f),
                start = Offset(padLeft, y),
                end = Offset(size.width - padRight, y),
                strokeWidth = 1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )
            drawContext.canvas.nativeCanvas.drawText(
                String.format("%.1fm", value),
                4f,
                y + 8f,
                textPaint
            )
        }

        // X-axis hour labels (0, 6, 12, 18, 23)
        val hours = listOf(0 to "12a", 6 to "6a", 12 to "12p", 18 to "6p", 23 to "11p")
        val xLabelPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#8FB0C2")
            textSize = 24f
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

        // Smooth cubic curve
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
                colors = listOf(TealGlow.copy(alpha = 0.42f), Color.Transparent),
                startY = padTop,
                endY = padTop + chartH
            )
        )
        drawPath(
            path = curvePath,
            color = TealGlow,
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )

        // Current time marker
        if (isToday) {
            val now = LocalDateTime.now()
            val nowHour = now.hour + now.minute / 60f
            val nowX = xForHour(nowHour)
            drawLine(
                color = MoonGold,
                start = Offset(nowX, padTop),
                end = Offset(nowX, padTop + chartH),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
            )
        }

        // High / Low event markers
        val markerPaint = Paint().apply {
            textSize = 23f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
        tideEvents.forEach { ev ->
            val h = ev.time.hour + ev.time.minute / 60f
            val cx = xForHour(h)
            val cy = yForHeight(ev.heightMeters.toFloat())
            val color = if (ev.type == TideEventType.HIGH) Seafoam else CoralWarn
            drawCircle(color = OceanDeep, radius = 10f, center = Offset(cx, cy))
            drawCircle(color = color, radius = 7f, center = Offset(cx, cy))

            markerPaint.color = if (ev.type == TideEventType.HIGH) {
                android.graphics.Color.parseColor("#34D399")
            } else {
                android.graphics.Color.parseColor("#FB7185")
            }
            val label = if (ev.type == TideEventType.HIGH) "H" else "L"
            val labelY = if (ev.type == TideEventType.HIGH) cy - 16f else cy + 30f
            drawContext.canvas.nativeCanvas.drawText(label, cx, labelY.coerceIn(22f, padTop + chartH + 26f), markerPaint)
        }
    }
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
        val padLeft = 40f
        val padBottom = 34f
        val padTop = 20f
        val padRight = 14f
        val chartW = size.width - padLeft - padRight
        val chartH = size.height - padTop - padBottom
        val maxWind = max(points.maxOf { it.second }, 25f) * 1.15f

        val barWidth = (chartW / points.size.toFloat()) * 0.65f
        val step = chartW / points.size.toFloat()

        val labelPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#8FB0C2")
            textSize = 22f
            isAntiAlias = true
        }
        drawContext.canvas.nativeCanvas.drawText("${maxWind.toInt()}", 4f, padTop + 16f, labelPaint)
        drawContext.canvas.nativeCanvas.drawText("0", 12f, padTop + chartH, labelPaint)

        points.forEachIndexed { idx, (hour, speed) ->
            val barH = (speed / maxWind) * chartH
            val x = padLeft + idx * step + (step - barWidth) / 2f
            val y = padTop + chartH - barH
            val color = when {
                speed >= 30f -> CoralWarn
                speed >= 19f -> AmberMid
                else -> CyanBright
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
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

        // Dark lunar disc
        drawCircle(color = Color(0xFF1A2F3D), radius = r, center = center)

        // Illuminated side approximated cleanly via phaseFraction (0=New, 0.5=Full)
        val p = ((phaseFraction % 1.0) + 1.0) % 1.0
        val illumPath = Path()
        val steps = 36
        if (p in 0.02..0.98) {
            val isWaxing = p < 0.5
            // Outer sunlit semicircle
            for (i in 0..steps) {
                val angle = -PI / 2.0 + (PI * i / steps)
                val x = center.x + (if (isWaxing) cos(angle) else -cos(angle)).toFloat() * r
                val y = center.y + sin(angle).toFloat() * r
                if (i == 0) illumPath.moveTo(x, y) else illumPath.lineTo(x, y)
            }
            // Inner terminator ellipse
            val cosPhase = cos(2.0 * PI * p).toFloat()
            for (i in steps downTo 0) {
                val angle = -PI / 2.0 + (PI * i / steps)
                val innerX = center.x + (if (isWaxing) cos(angle) * cosPhase else -cos(angle) * cosPhase).toFloat() * r
                val y = center.y + sin(angle).toFloat() * r
                illumPath.lineTo(innerX, y)
            }
            illumPath.close()
            drawPath(path = illumPath, color = MoonGold)
        }
        drawCircle(
            color = MoonGold.copy(alpha = 0.25f),
            radius = r,
            center = center,
            style = Stroke(width = 1.5f)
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

        drawCircle(color = OceanBorder.copy(alpha = 0.6f), radius = r, center = c, style = Stroke(width = 3f))
        drawCircle(color = OceanDeep, radius = r - 3f, center = c)

        val textPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#8FB0C2")
            textSize = r * 0.28f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
        drawContext.canvas.nativeCanvas.drawText("N", c.x, c.y - r + r * 0.34f, textPaint)
        drawContext.canvas.nativeCanvas.drawText("S", c.x, c.y + r - r * 0.14f, textPaint)
        drawContext.canvas.nativeCanvas.drawText("E", c.x + r - r * 0.24f, c.y + r * 0.1f, textPaint)
        drawContext.canvas.nativeCanvas.drawText("W", c.x - r + r * 0.24f, c.y + r * 0.1f, textPaint)

        // Arrow pointing toward wind direction (meteorological degrees from North clockwise)
        val rad = Math.toRadians(degrees - 90.0)
        val tip = Offset(c.x + cos(rad).toFloat() * r * 0.62f, c.y + sin(rad).toFloat() * r * 0.62f)
        val tail = Offset(c.x - cos(rad).toFloat() * r * 0.45f, c.y - sin(rad).toFloat() * r * 0.45f)
        drawLine(color = CyanBright, start = tail, end = tip, strokeWidth = 6f, cap = StrokeCap.Round)
        drawCircle(color = MoonGold, radius = 8f, center = tip)
        drawCircle(color = TealGlow, radius = 6f, center = c)
    }
}
