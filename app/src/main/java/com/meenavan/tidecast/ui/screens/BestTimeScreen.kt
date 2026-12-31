package com.meenavan.tidecast.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meenavan.tidecast.domain.FishingScoreEngine
import com.meenavan.tidecast.ui.MainUiState
import com.meenavan.tidecast.ui.components.MoonPhaseCanvas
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
import com.meenavan.tidecast.ui.tr
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun BestTimeScreen(
    state: MainUiState,
    onInspectDay: (LocalDate) -> Unit
) {
    val lang = state.language
    val forecast = state.forecast

    if (forecast == null || forecast.days.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                tr(lang, "தகவல் வருகிறது...", "Loading best fishing times..."),
                color = TextSecondary
            )
        }
        return
    }

    val dayWindows = remember(forecast.days) {
        forecast.days.map { day -> day to FishingScoreEngine.computeStyleWindows(day) }
    }
    val topDayDate = remember(dayWindows) {
        dayWindows.maxByOrNull { (_, w) -> maxOf(w.surfScore, w.baitScore) }?.first?.date
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 106.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            InfoCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    tr(lang, "சிறந்த மீன்பிடி நேரம் (1 வாரம்)", "Best Time for Fishing (7 Days)"),
                    color = OceanDeep,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    tr(
                        lang,
                        "சர்ஃப் ஃபிஷிங் (Surf) மற்றும் பைட் ஃபிஷிங் (Bait) இரண்டிற்கும் டைடு, காற்று & சந்திர அடிப்படையில் கணிக்கப்பட்ட சிறந்த நேரங்கள்.",
                        "Calculated daily windows for both Surf Fishing and Bait Fishing using tide flow, wind, waves, and moon phases."
                    ),
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        items(dayWindows, key = { it.first.date.toString() }) { (day, w) ->
            val isToday = day.date == LocalDate.now()
            val isBestOfWeek = day.date == topDayDate
            val dayLabel = if (isToday) {
                tr(lang, "இன்று • ", "Today • ") + day.date.format(DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH))
            } else {
                day.date.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isBestOfWeek) OceanCardElevated else OceanCard)
                    .border(
                        width = if (isBestOfWeek) 1.8.dp else 1.dp,
                        color = if (isBestOfWeek) MoonGold else OceanBorder,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable { onInspectDay(day.date) }
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MoonPhaseCanvas(phaseFraction = day.moon.phaseFraction, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dayLabel, color = OceanDeep, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            tr(lang, day.moon.phaseType.nameTa, day.moon.phaseType.nameEn) +
                                " • " + (day.maxWindKmh?.let { "${it.toInt()} km/h" } ?: "--"),
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    if (isBestOfWeek) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MoonGold)
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                tr(lang, "சிறந்த நாள்", "Top Day"),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Surf Fishing Row
                StyleWindowBox(
                    icon = Icons.Default.Waves,
                    title = tr(lang, "சர்ஃப் ஃபிஷிங் (Surf)", "Surf Fishing"),
                    timeRange = w.surfTimeRange,
                    tip = tr(lang, w.surfTipTa, w.surfTipEn),
                    score = w.surfScore,
                    accent = TealGlow
                )

                // Bait Fishing Row
                StyleWindowBox(
                    icon = Icons.Default.Phishing,
                    title = tr(lang, "பைட் ஃபிஷிங் (Bait)", "Bait Fishing"),
                    timeRange = w.baitTimeRange,
                    tip = tr(lang, w.baitTipTa, w.baitTipEn),
                    score = w.baitScore,
                    accent = CyanBright
                )
            }
        }
    }
}

@Composable
private fun StyleWindowBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    timeRange: String,
    tip: String,
    score: Int,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(timeRange, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            Text(tip, color = TextMuted, fontSize = 10.sp)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (score >= 76) Seafoam else MoonGold)
                .padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Text(
                "$score%",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
