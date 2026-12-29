package com.meenavan.tidecast.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meenavan.tidecast.data.ActivityLevel
import com.meenavan.tidecast.data.DayFishingForecast
import com.meenavan.tidecast.data.SeaSafetyLevel
import com.meenavan.tidecast.data.TideEvent
import com.meenavan.tidecast.data.TideEventType
import com.meenavan.tidecast.domain.FishingScoreEngine
import com.meenavan.tidecast.ui.MainUiState
import com.meenavan.tidecast.ui.components.MoonPhaseCanvas
import com.meenavan.tidecast.ui.components.TideCurveChart
import com.meenavan.tidecast.ui.components.windSpeedColor
import com.meenavan.tidecast.ui.theme.AmberMid
import com.meenavan.tidecast.ui.theme.CoralWarn
import com.meenavan.tidecast.ui.theme.CyanBright
import com.meenavan.tidecast.ui.theme.MoonGold
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanCard
import com.meenavan.tidecast.ui.theme.OceanCardElevated
import com.meenavan.tidecast.ui.theme.OceanDeep
import com.meenavan.tidecast.ui.theme.Seafoam
import com.meenavan.tidecast.ui.theme.TealGlow
import com.meenavan.tidecast.ui.theme.TextMuted
import com.meenavan.tidecast.ui.theme.TextPrimary
import com.meenavan.tidecast.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun OverviewScreen(
    state: MainUiState,
    onSelectDate: (LocalDate) -> Unit,
    onOpenMap: () -> Unit,
    onOpenBestTime: () -> Unit,
    onRetry: () -> Unit
) {
    val forecast = state.forecast

    if (state.isLoading && forecast == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = TealGlow)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Loading tide & wind data...", color = TextSecondary, fontWeight = FontWeight.Medium)
            }
        }
        return
    }

    if (state.errorMessage != null && forecast == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Could not load forecast", color = CoralWarn, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(state.errorMessage, color = TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(TealGlow)
                        .clickable { onRetry() }
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text("Retry", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    if (forecast == null) return

    val selectedDay: DayFishingForecast = forecast.days.find { it.date == state.selectedDate }
        ?: forecast.days.firstOrNull()
        ?: return

    val styleWindows = remember(selectedDay) { FishingScoreEngine.computeStyleWindows(selectedDay) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!forecast.hasMarineData) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AmberMid.copy(alpha = 0.14f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AmberMid, RoundedCornerShape(14.dp))
                        .clickable { onOpenMap() }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = AmberMid)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "No marine tide cell here. Tap to pick a beach point closer to the sea.",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // 1-Week (7-Day) Calendar Selector Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionTitle("7-Day Tide Calendar")
                Text(
                    "Tap any day",
                    color = TealGlow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(forecast.days, key = { it.date.toString() }) { day ->
                    DayChipCard(
                        day = day,
                        isSelected = day.date == selectedDay.date,
                        onClick = { onSelectDate(day.date) }
                    )
                }
            }
        }

        // High Tide / Low Tide cards (Primary focus on launch!)
        item {
            val dayHeader = if (selectedDay.date == LocalDate.now()) {
                "Today's High & Low Tides"
            } else {
                selectedDay.date.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)) + " — Tides"
            }
            SectionTitle(dayHeader)
            Spacer(modifier = Modifier.height(6.dp))
            if (selectedDay.tideEvents.isEmpty()) {
                InfoCard {
                    Text(
                        "Sea-level tide data is unavailable for this coordinate.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    selectedDay.tideEvents.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { ev ->
                                TideEventCard(event = ev, modifier = Modifier.weight(1f))
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Interactive 24h Tide Curve with draggable cursor!
        if (selectedDay.hourly.any { it.seaLevelMeters != null }) {
            item {
                InfoCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("24h Tide Curve", color = OceanDeep, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        selectedDay.tideRangeMeters?.let { range ->
                            Text(
                                String.format(Locale.US, "Swing: %.2f m", range),
                                color = TealGlow,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    TideCurveChart(
                        hourly = selectedDay.hourly,
                        tideEvents = selectedDay.tideEvents,
                        majorWindows = selectedDay.moon.majorWindows,
                        isToday = selectedDay.date == LocalDate.now()
                    )
                }
            }
        }

        // Fishing Activity Score Hero Card
        item {
            ActivityHeroCard(day = selectedDay)
        }

        // Best Time Today (Surf Fishing & Bait Fishing) quick card
        item {
            InfoCard(modifier = Modifier.clickable { onOpenBestTime() }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Best Time for Fishing", color = OceanDeep, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text("See 7 Days →", color = TealGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(OceanCardElevated)
                            .border(1.dp, TealGlow.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Waves, contentDescription = null, tint = TealGlow, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Surf Fishing", color = TealGlow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(styleWindows.surfTimeRange, color = OceanDeep, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        Text("${styleWindows.surfScore}% Match", color = Seafoam, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(OceanCardElevated)
                            .border(1.dp, CyanBright.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Phishing, contentDescription = null, tint = CyanBright, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Bait Fishing", color = CyanBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(styleWindows.baitTimeRange, color = OceanDeep, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        Text("${styleWindows.baitScore}% Match", color = MoonGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Full 7-Day Upcoming High & Low Tide Summary Table
        item {
            InfoCard {
                Text("Upcoming 7-Day Tide Schedule", color = OceanDeep, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(8.dp))
                forecast.days.forEachIndexed { idx, day ->
                    val isSel = day.date == selectedDay.date
                    val highs = day.tideEvents.filter { it.type == TideEventType.HIGH }
                        .joinToString(", ") { it.time.format(DateTimeFormatter.ofPattern("h:mma", Locale.ENGLISH)) }
                        .ifBlank { "--" }
                    val lows = day.tideEvents.filter { it.type == TideEventType.LOW }
                        .joinToString(", ") { it.time.format(DateTimeFormatter.ofPattern("h:mma", Locale.ENGLISH)) }
                        .ifBlank { "--" }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) OceanCardElevated else Color.Transparent)
                            .clickable { onSelectDate(day.date) }
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.width(72.dp)) {
                            Text(
                                if (day.date == LocalDate.now()) "Today"
                                else day.date.format(DateTimeFormatter.ofPattern("EEE d", Locale.ENGLISH)),
                                color = OceanDeep,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("${day.fishingScore}%", color = activityColor(day.activityLevel), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("H: $highs", color = Seafoam, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text("L: $lows", color = CoralWarn, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        day.maxWindKmh?.let { w ->
                            Text(
                                String.format(Locale.US, "%.0f km/h", w),
                                color = windSpeedColor(w),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (idx < forecast.days.lastIndex) {
                        HorizontalDivider(color = OceanBorder.copy(alpha = 0.55f))
                    }
                }
            }
        }

        // Score Breakdown + Solunar Windows
        item {
            ScoreBreakdownCard(day = selectedDay)
        }

        item {
            InfoCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WbTwilight, contentDescription = null, tint = MoonGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Solunar Feeding Windows", color = OceanDeep, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                selectedDay.moon.majorWindows.forEach { w ->
                    WindowRow(
                        label = "Major Peak",
                        timeText = "${FishingScoreEngine.formatHourDecimal(w.startHour)} – ${FishingScoreEngine.formatHourDecimal(w.endHour)}",
                        color = MoonGold
                    )
                }
                selectedDay.moon.minorWindows.forEach { w ->
                    WindowRow(
                        label = "Minor Peak",
                        timeText = "${FishingScoreEngine.formatHourDecimal(w.startHour)} – ${FishingScoreEngine.formatHourDecimal(w.endHour)}",
                        color = CyanBright
                    )
                }
                if (selectedDay.sunriseTime != null && selectedDay.sunsetTime != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Sunrise: ${selectedDay.sunriseTime}   •   Sunset: ${selectedDay.sunsetTime}",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        item {
            Text(
                "Powered by free Open-Meteo Marine & Weather models. Local harbour tide heights may vary slightly.",
                color = TextMuted,
                fontSize = 10.5.sp,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun DayChipCard(
    day: DayFishingForecast,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isToday = day.date == LocalDate.now()
    val dayLabel = if (isToday) "Today" else day.date.format(DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH))
    val dateLabel = day.date.format(DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH))
    val scoreColor = activityColor(day.activityLevel)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) OceanDeep else OceanCard)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) MoonGold else OceanBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 6.dp)
    ) {
        Text(
            dayLabel,
            color = if (isSelected) Color(0xFFFBBF24) else TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            dateLabel,
            color = if (isSelected) Color.White else OceanDeep,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        MoonPhaseCanvas(phaseFraction = day.moon.phaseFraction, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "${day.fishingScore}%",
            color = if (isSelected) Color.White else scoreColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun ActivityHeroCard(day: DayFishingForecast) {
    val accent = activityColor(day.activityLevel)
    val safetyColor = safetyColor(day.safetyLevel)

    Card(
        colors = CardDefaults.cardColors(containerColor = OceanDeep),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, MoonGold.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(96.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.18f),
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        style = Stroke(width = 14f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = accent,
                        startAngle = 140f,
                        sweepAngle = 260f * (day.fishingScore / 100f),
                        useCenter = false,
                        style = Stroke(width = 14f, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${day.fishingScore}", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    Text("/100", color = Color(0xFFBAE6FD), fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(day.activityLevel.labelEn, color = Color(0xFFFBBF24), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "${day.moon.phaseType.emoji} ${day.moon.phaseType.nameEn} (${day.moon.illuminationPercent}%)",
                    color = Color.White,
                    fontSize = 12.5.sp
                )
                day.maxWindKmh?.let { w ->
                    val dirText = FishingScoreEngine.compassDirectionEn(day.dominantWindDirectionDeg)
                    Text(
                        String.format(Locale.US, "Wind: %.0f km/h ($dirText)", w),
                        color = Color(0xFFE0F2FE),
                        fontSize = 12.5.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(safetyColor)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(day.safetyLevel.labelEn, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TideEventCard(event: TideEvent, modifier: Modifier = Modifier) {
    val isHigh = event.type == TideEventType.HIGH
    val color = if (isHigh) Seafoam else CoralWarn
    val timeText = event.time.format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(OceanCard)
            .border(1.5.dp, color.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(color)
        ) {
            Icon(
                imageVector = if (isHigh) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                if (isHigh) "HIGH TIDE" else "LOW TIDE",
                color = color,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(timeText, color = OceanDeep, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            Text(String.format(Locale.US, "%.2f m", event.heightMeters), color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ScoreBreakdownCard(day: DayFishingForecast) {
    val b = day.scoreBreakdown
    InfoCard {
        Text("Score Breakdown", color = OceanDeep, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))
        ScoreBar("Moon & Solunar", b.moonScore, MoonGold)
        b.tideScore?.let { ScoreBar("Tide Movement", it, TealGlow) }
        b.windSeaScore?.let { ScoreBar("Wind & Sea", it, CyanBright) }
        b.dawnPressureScore?.let { ScoreBar("Pressure Trend", it, Seafoam) }
    }
}

@Composable
private fun ScoreBar(label: String, score: Int, color: Color) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text("$score%", color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (score / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = OceanBorder.copy(alpha = 0.5f)
        )
    }
}

@Composable
private fun WindowRow(label: String, timeText: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        Text(timeText, color = OceanDeep, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun InfoCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = OceanCard),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, OceanBorder, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            content()
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = OceanDeep,
        fontWeight = FontWeight.ExtraBold
    )
}

fun activityColor(level: ActivityLevel): Color = when (level) {
    ActivityLevel.HIGH -> Seafoam
    ActivityLevel.MEDIUM -> AmberMid
    ActivityLevel.LOW -> CoralWarn
}

fun safetyColor(level: SeaSafetyLevel): Color = when (level) {
    SeaSafetyLevel.SAFE -> Seafoam
    SeaSafetyLevel.MODERATE -> AmberMid
    SeaSafetyLevel.CAUTION -> CoralWarn
}
