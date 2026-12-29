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
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.meenavan.tidecast.data.AppLanguage
import com.meenavan.tidecast.data.DayFishingForecast
import com.meenavan.tidecast.data.SeaSafetyLevel
import com.meenavan.tidecast.data.TideEvent
import com.meenavan.tidecast.data.TideEventType
import com.meenavan.tidecast.domain.FishingScoreEngine
import com.meenavan.tidecast.ui.MainUiState
import com.meenavan.tidecast.ui.components.MoonPhaseCanvas
import com.meenavan.tidecast.ui.components.TideCurveChart
import com.meenavan.tidecast.ui.theme.AmberMid
import com.meenavan.tidecast.ui.theme.CoralWarn
import com.meenavan.tidecast.ui.theme.CyanBright
import com.meenavan.tidecast.ui.theme.MoonGold
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanCard
import com.meenavan.tidecast.ui.theme.OceanCardElevated
import com.meenavan.tidecast.ui.theme.Seafoam
import com.meenavan.tidecast.ui.theme.TealGlow
import com.meenavan.tidecast.ui.theme.TextMuted
import com.meenavan.tidecast.ui.theme.TextPrimary
import com.meenavan.tidecast.ui.theme.TextSecondary
import com.meenavan.tidecast.ui.tr
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun OverviewScreen(
    state: MainUiState,
    onSelectDate: (LocalDate) -> Unit,
    onOpenMap: () -> Unit,
    onRetry: () -> Unit
) {
    val lang = state.language
    val forecast = state.forecast

    if (state.isLoading && forecast == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = TealGlow)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    tr(lang, "டைடு & வானிலை தகவல் வருகிறது...", "Loading tide & wind data..."),
                    color = TextSecondary
                )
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
                Text(
                    tr(lang, "தகவலைப் பெற முடியவில்லை", "Could not load forecast"),
                    color = CoralWarn,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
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
                    Text(
                        tr(lang, "மீண்டும் முயற்சி", "Retry"),
                        color = Color(0xFF061620),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        return
    }

    if (forecast == null) return

    val selectedDay: DayFishingForecast = forecast.days.find { it.date == state.selectedDate }
        ?: forecast.days.firstOrNull()
        ?: return

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!forecast.hasMarineData) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AmberMid.copy(alpha = 0.14f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AmberMid.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .clickable { onOpenMap() }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = AmberMid)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            tr(
                                lang,
                                "இந்த இடம் கடலுக்குத் தொலைவில் உள்ளது. டைடு பார்க்க மேப்பில் கடற்கரைப் பகுதியைத் தேர்வு செய்யவும்.",
                                "No marine tide cell here. Tap to pick a point closer to the sea on the map."
                            ),
                            color = TextPrimary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 7-day forecast selector strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(forecast.days) { day ->
                    DayChipCard(
                        day = day,
                        isSelected = day.date == selectedDay.date,
                        lang = lang,
                        onClick = { onSelectDate(day.date) }
                    )
                }
            }
        }

        // Fishing Activity Score Hero Card
        item {
            ActivityHeroCard(day = selectedDay, lang = lang)
        }

        // High Tide / Low Tide cards
        item {
            SectionTitle(tr(lang, "உயர் / தாழ் அலை நேரங்கள் (High & Low Tide)", "High & Low Tide Times"))
            Spacer(modifier = Modifier.height(8.dp))
            if (selectedDay.tideEvents.isEmpty()) {
                InfoCard {
                    Text(
                        tr(
                            lang,
                            "இந்த இடத்திற்கான கடல் மட்ட அலைத் தகவல் கிடைக்கவில்லை.",
                            "Sea-level tide data is unavailable for this coordinate."
                        ),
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
                                TideEventCard(
                                    event = ev,
                                    lang = lang,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Tide Curve Canvas Chart
        if (selectedDay.hourly.any { it.seaLevelMeters != null }) {
            item {
                InfoCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            tr(lang, "24 மணி நேர டைடு வரைபடம்", "24h Tide Curve"),
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        selectedDay.tideRangeMeters?.let { range ->
                            Text(
                                tr(
                                    lang,
                                    "மாறுபாடு: %.2f மீ".format(range),
                                    "Range: %.2f m".format(range)
                                ),
                                color = TealGlow,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        tr(
                            lang,
                            "தங்கப் பகுதி = சிறந்த மீன்பிடி நேரம் (Solunar Major Window)",
                            "Gold band = Peak Solunar feeding window"
                        ),
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TideCurveChart(
                        hourly = selectedDay.hourly,
                        tideEvents = selectedDay.tideEvents,
                        majorWindows = selectedDay.moon.majorWindows,
                        isToday = selectedDay.date == LocalDate.now()
                    )
                }
            }
        }

        // Score Breakdown Card
        item {
            ScoreBreakdownCard(day = selectedDay, lang = lang)
        }

        // Solunar Major & Minor Feeding Windows
        item {
            InfoCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WbTwilight, contentDescription = null, tint = MoonGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        tr(lang, "சிறந்த மீன்பிடி நேரங்கள் (Solunar)", "Peak Fishing Windows"),
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                selectedDay.moon.majorWindows.forEach { w ->
                    WindowRow(
                        label = tr(lang, "முக்கிய நேரம் (Major)", "Major Window"),
                        timeText = "${FishingScoreEngine.formatHourDecimal(w.startHour)} – ${FishingScoreEngine.formatHourDecimal(w.endHour)}",
                        color = MoonGold
                    )
                }
                selectedDay.moon.minorWindows.forEach { w ->
                    WindowRow(
                        label = tr(lang, "துணை நேரம் (Minor)", "Minor Window"),
                        timeText = "${FishingScoreEngine.formatHourDecimal(w.startHour)} – ${FishingScoreEngine.formatHourDecimal(w.endHour)}",
                        color = CyanBright
                    )
                }
                if (selectedDay.sunriseTime != null && selectedDay.sunsetTime != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        tr(
                            lang,
                            "சூரிய உதயம்: ${selectedDay.sunriseTime}   •   அஸ்தமனம்: ${selectedDay.sunsetTime}",
                            "Sunrise: ${selectedDay.sunriseTime}   •   Sunset: ${selectedDay.sunsetTime}"
                        ),
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Source disclaimer
        item {
            Text(
                tr(
                    lang,
                    "குறிப்பு: இலவச Open-Meteo Marine & Weather மாதிரித் தரவு. துறைமுக அளவுகளுடன் சிறிய வேறுபாடு இருக்கலாம்.",
                    "Note: Powered by free Open-Meteo Marine & Weather models. Local harbour tide heights may vary slightly."
                ),
                color = TextMuted,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun DayChipCard(
    day: DayFishingForecast,
    isSelected: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val isToday = day.date == LocalDate.now()
    val dayLabel = if (isToday) {
        tr(lang, "இன்று", "Today")
    } else {
        day.date.format(DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH))
    }
    val dateLabel = day.date.format(DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH))
    val scoreColor = activityColor(day.activityLevel)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) OceanCardElevated else OceanCard)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) TealGlow else OceanBorder.copy(alpha = 0.6f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 6.dp)
    ) {
        Text(dayLabel, color = if (isSelected) TealGlow else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        Text(dateLabel, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(6.dp))
        MoonPhaseCanvas(phaseFraction = day.moon.phaseFraction, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "${day.fishingScore}%",
            color = scoreColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ActivityHeroCard(day: DayFishingForecast, lang: AppLanguage) {
    val accent = activityColor(day.activityLevel)
    val safetyColor = safetyColor(day.safetyLevel)

    Card(
        colors = CardDefaults.cardColors(containerColor = OceanCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, OceanBorder, RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular Score Gauge
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(104.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = OceanBorder.copy(alpha = 0.55f),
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
                    Text(
                        "${day.fishingScore}",
                        color = TextPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("/100", color = TextMuted, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    tr(lang, day.activityLevel.labelTa, day.activityLevel.labelEn),
                    color = accent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${day.moon.phaseType.emoji} " + tr(lang, day.moon.phaseType.nameTa, day.moon.phaseType.nameEn) +
                        " (${day.moon.illuminationPercent}%)",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                day.maxWindKmh?.let { w ->
                    val dirText = if (lang == AppLanguage.TAMIL) {
                        FishingScoreEngine.compassDirectionTa(day.dominantWindDirectionDeg)
                    } else {
                        FishingScoreEngine.compassDirectionEn(day.dominantWindDirectionDeg)
                    }
                    Text(
                        tr(
                            lang,
                            "காற்று: %.0f km/h ($dirText)".format(w),
                            "Wind: %.0f km/h ($dirText)".format(w)
                        ),
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(safetyColor.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        tr(lang, day.safetyLevel.labelTa, day.safetyLevel.labelEn),
                        color = safetyColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun TideEventCard(event: TideEvent, lang: AppLanguage, modifier: Modifier = Modifier) {
    val isHigh = event.type == TideEventType.HIGH
    val color = if (isHigh) Seafoam else CoralWarn
    val timeText = event.time.format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(OceanCard)
            .border(1.dp, OceanBorder.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.16f))
        ) {
            Icon(
                imageVector = if (isHigh) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                if (isHigh) tr(lang, "ஹை டைடு", "High Tide") else tr(lang, "லோ டைடு", "Low Tide"),
                color = TextSecondary,
                fontSize = 11.sp
            )
            Text(timeText, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(
                String.format(Locale.US, "%.2f m", event.heightMeters),
                color = color,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ScoreBreakdownCard(day: DayFishingForecast, lang: AppLanguage) {
    val b = day.scoreBreakdown
    InfoCard {
        Text(
            tr(lang, "மீன்பிடி மதிப்பீட்டுப் பிரிவு", "Score Breakdown"),
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        ScoreBar(tr(lang, "சந்திரன் & Solunar", "Moon & Solunar"), b.moonScore, MoonGold)
        b.tideScore?.let { ScoreBar(tr(lang, "டைடு ஓட்டம்", "Tide Movement"), it, TealGlow) }
        b.windSeaScore?.let { ScoreBar(tr(lang, "காற்று & அலை நிலை", "Wind & Sea"), it, CyanBright) }
        b.dawnPressureScore?.let { ScoreBar(tr(lang, "காற்றழுத்தம்", "Pressure Trend"), it, Seafoam) }
    }
}

@Composable
private fun ScoreBar(label: String, score: Int, color: Color) {
    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = TextSecondary, fontSize = 12.sp)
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
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, color = TextSecondary, fontSize = 13.sp)
        }
        Text(timeText, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun InfoCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = OceanCard),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, OceanBorder.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
        fontWeight = FontWeight.Bold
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
