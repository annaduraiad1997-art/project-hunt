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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meenavan.tidecast.data.ActivityLevel
import com.meenavan.tidecast.data.MoonDayInfo
import com.meenavan.tidecast.domain.FishingScoreEngine
import com.meenavan.tidecast.domain.MoonCalculator
import com.meenavan.tidecast.ui.MainUiState
import com.meenavan.tidecast.ui.components.MoonPhaseCanvas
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

private data class CalendarDaySummary(
    val date: LocalDate,
    val moon: MoonDayInfo,
    val score: Int,
    val level: ActivityLevel,
    val hasLiveForecast: Boolean
)

@Composable
fun MoonCalendarScreen(
    state: MainUiState,
    onSelectDate: (LocalDate) -> Unit,
    onChangeMonth: (Long) -> Unit
) {
    val lang = state.language
    val ym = state.calendarMonth
    val forecastDays = state.forecast?.days
    val liveByDate = remember(forecastDays) {
        forecastDays?.associateBy { it.date }.orEmpty()
    }

    val monthSummaries = remember(ym, liveByDate) {
        runCatching {
            MoonCalculator.calculateMonth(ym.year, ym.monthValue).map { moon ->
                val live = liveByDate[moon.date]
                val finalScore = live?.fishingScore ?: moon.moonActivityScore
                CalendarDaySummary(
                    date = moon.date,
                    moon = moon,
                    score = finalScore,
                    level = FishingScoreEngine.toActivityLevel(finalScore),
                    hasLiveForecast = live != null
                )
            }
        }.getOrDefault(emptyList())
    }

    if (monthSummaries.isEmpty()) return

    val today = remember { LocalDate.now() }
    val selectedSummary = monthSummaries.find { it.date == state.selectedDate }
        ?: monthSummaries.find { it.date == today }
        ?: monthSummaries.firstOrNull()
        ?: return

    val bestDays = remember(monthSummaries) {
        monthSummaries.sortedByDescending { it.score }.take(6)
    }

    val firstDayOffset = (ym.atDay(1).dayOfWeek.value % 7) // Sunday = 0
    val monthHeader = remember(ym) {
        ym.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 106.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Month Header + Crash-safe Fixed-Height Calendar Grid
        item {
            InfoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onChangeMonth(-1) }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month", tint = TextPrimary)
                    }
                    Text(
                        monthHeader,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    IconButton(onClick = { onChangeMonth(1) }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Next Month", tint = TextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val weekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekdays.forEach { d ->
                        Text(
                            d,
                            color = TextMuted,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val totalSlots = firstDayOffset + monthSummaries.size
                val rows = (totalSlots + 6) / 7
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (c in 0 until 7) {
                                val index = r * 7 + c - firstDayOffset
                                if (index in monthSummaries.indices) {
                                    val item = monthSummaries[index]
                                    val isSelected = item.date == selectedSummary.date
                                    val dotColor = activityColor(item.level)
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) OceanCardElevated else OceanCard)
                                            .border(
                                                width = if (isSelected) 1.5.dp else 0.7.dp,
                                                color = if (isSelected) TealGlow else OceanBorder.copy(alpha = 0.45f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable { onSelectDate(item.date) }
                                            .padding(2.dp)
                                    ) {
                                        Text(
                                            "${item.date.dayOfMonth}",
                                            color = if (item.date == today) MoonGold else TextPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                        MoonPhaseCanvas(
                                            phaseFraction = item.moon.phaseFraction,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).height(54.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Day Moon + Activity Detail Card
        item {
            val moon = selectedSummary.moon
            val scoreColor = activityColor(selectedSummary.level)
            val dateFormatted = remember(selectedSummary.date) {
                selectedSummary.date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH))
            }
            InfoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MoonPhaseCanvas(phaseFraction = moon.phaseFraction, modifier = Modifier.size(54.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dateFormatted, color = TextSecondary, fontSize = 12.sp)
                        Text(
                            tr(lang, moon.phaseType.nameTa, moon.phaseType.nameEn),
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            tr(
                                lang,
                                "வெளிச்சம்: ${moon.illuminationPercent}% • வயது: ${String.format(Locale.US, "%.1f", moon.lunarAgeDays)} நாட்கள்",
                                "Illumination: ${moon.illuminationPercent}% • Age: ${String.format(Locale.US, "%.1f", moon.lunarAgeDays)} days"
                            ),
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "${selectedSummary.score}%",
                            color = scoreColor,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            if (selectedSummary.hasLiveForecast) {
                                tr(lang, "டைடு+காற்று", "Tide+Wind")
                            } else {
                                tr(lang, "சந்திரன்", "Lunar")
                            },
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    tr(
                        lang,
                        "சந்திர உதயம்: ${FishingScoreEngine.formatHourDecimal(moon.moonriseHour)}  •  அஸ்தமனம்: ${FishingScoreEngine.formatHourDecimal(moon.moonsetHour)}",
                        "Moonrise: ${FishingScoreEngine.formatHourDecimal(moon.moonriseHour)}  •  Moonset: ${FishingScoreEngine.formatHourDecimal(moon.moonsetHour)}"
                    ),
                    color = MoonGold,
                    fontSize = 12.sp
                )
            }
        }

        // Top High Fishing Activity Days this Month
        item {
            SectionTitle(
                tr(
                    lang,
                    "இந்த மாத அதிக மீன்பிடி நாட்கள்",
                    "Best Fishing Days This Month"
                )
            )
        }

        items(bestDays, key = { it.date.toString() }) { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(OceanCard)
                    .border(1.dp, OceanBorder.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                    .clickable { onSelectDate(item.date) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MoonPhaseCanvas(phaseFraction = item.moon.phaseFraction, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        item.date.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        tr(lang, item.moon.phaseType.nameTa, item.moon.phaseType.nameEn) +
                            if (item.hasLiveForecast) {
                                tr(lang, " • டைடு & காற்று இணைப்பு", " • Tide + Wind matched")
                            } else {
                                tr(lang, " • சந்திர அடிப்படையில்", " • Lunar forecast")
                            },
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Seafoam.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        "${item.score}%",
                        color = Seafoam,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
