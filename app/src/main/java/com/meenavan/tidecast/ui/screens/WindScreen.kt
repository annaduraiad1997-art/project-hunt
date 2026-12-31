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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meenavan.tidecast.data.AppLanguage
import com.meenavan.tidecast.domain.FishingScoreEngine
import com.meenavan.tidecast.ui.MainUiState
import com.meenavan.tidecast.ui.components.WindCompassCanvas
import com.meenavan.tidecast.ui.components.WindSpeedChart
import com.meenavan.tidecast.ui.theme.CyanBright
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanCard
import com.meenavan.tidecast.ui.theme.OceanCardElevated
import com.meenavan.tidecast.ui.theme.TealGlow
import com.meenavan.tidecast.ui.theme.TextMuted
import com.meenavan.tidecast.ui.theme.TextPrimary
import com.meenavan.tidecast.ui.theme.TextSecondary
import com.meenavan.tidecast.ui.tr
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun WindScreen(
    state: MainUiState,
    onSelectDate: (LocalDate) -> Unit
) {
    val lang = state.language
    val forecast = state.forecast ?: return
    val selectedDay = forecast.days.find { it.date == state.selectedDate }
        ?: forecast.days.firstOrNull()
        ?: return
    val sColor = safetyColor(selectedDay.safetyLevel)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 106.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Day chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(forecast.days) { day ->
                    val isSelected = day.date == selectedDay.date
                    val label = if (day.date == LocalDate.now()) {
                        tr(lang, "இன்று", "Today")
                    } else {
                        day.date.format(DateTimeFormatter.ofPattern("EEE d", Locale.ENGLISH))
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (isSelected) OceanCardElevated else OceanCard)
                            .border(
                                1.dp,
                                if (isSelected) TealGlow else OceanBorder.copy(alpha = 0.6f),
                                RoundedCornerShape(50)
                            )
                            .clickable { onSelectDate(day.date) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            label,
                            color = if (isSelected) TealGlow else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Wind compass + summary card
        item {
            InfoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WindCompassCanvas(
                        degrees = selectedDay.dominantWindDirectionDeg ?: 0.0,
                        modifier = Modifier.size(100.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(sColor.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                tr(lang, selectedDay.safetyLevel.labelTa, selectedDay.safetyLevel.labelEn),
                                color = sColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val dirText = if (lang == AppLanguage.TAMIL) {
                            FishingScoreEngine.compassDirectionTa(selectedDay.dominantWindDirectionDeg)
                        } else {
                            FishingScoreEngine.compassDirectionEn(selectedDay.dominantWindDirectionDeg)
                        }
                        Text(
                            tr(
                                lang,
                                "அதிகபட்ச காற்று: %.0f km/h".format(selectedDay.maxWindKmh ?: 0.0),
                                "Max Wind: %.0f km/h".format(selectedDay.maxWindKmh ?: 0.0)
                            ),
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            tr(
                                lang,
                                "சூறாவளி (Gusts): %.0f km/h • திசை: $dirText".format(selectedDay.maxGustsKmh ?: 0.0),
                                "Gusts: %.0f km/h • Dir: $dirText".format(selectedDay.maxGustsKmh ?: 0.0)
                            ),
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        selectedDay.avgWaveMeters?.let { wave ->
                            Text(
                                tr(
                                    lang,
                                    "சராசரி அலை உயரம்: %.2f m".format(wave),
                                    "Avg Wave Height: %.2f m".format(wave)
                                ),
                                color = CyanBright,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // 24h Wind Speed bar chart
        item {
            InfoCard {
                Text(
                    tr(lang, "மணிநேரக் காற்று வேகம் (km/h)", "Hourly Wind Speed (km/h)"),
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                WindSpeedChart(hourly = selectedDay.hourly)
            }
        }

        // Hourly Wind & Wave table
        item {
            SectionTitle(tr(lang, "மணிநேர விவரம்", "Hourly Breakdown"))
        }

        items(selectedDay.hourly.filter { it.time.hour % 2 == 0 }) { h ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(OceanCard)
                    .border(1.dp, OceanBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    h.time.format(DateTimeFormatter.ofPattern("h a", Locale.ENGLISH)),
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier.width(56.dp)
                )
                Text(
                    "%.0f km/h %s".format(
                        h.windSpeedKmh ?: 0.0,
                        FishingScoreEngine.compassDirectionEn(h.windDirectionDegrees)
                    ),
                    color = CyanBright,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    h.waveHeightMeters?.let { String.format(Locale.US, "%.1fm", it) } ?: "--",
                    color = TealGlow,
                    fontSize = 12.sp,
                    modifier = Modifier.width(46.dp)
                )
                Text(
                    h.pressureHpa?.let { String.format(Locale.US, "%.0f hPa", it) } ?: "--",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }
    }
}
