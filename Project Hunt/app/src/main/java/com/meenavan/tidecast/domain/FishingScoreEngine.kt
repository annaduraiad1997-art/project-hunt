package com.meenavan.tidecast.domain

import com.meenavan.tidecast.data.ActivityLevel
import com.meenavan.tidecast.data.DayFishingForecast
import com.meenavan.tidecast.data.FishingSpot
import com.meenavan.tidecast.data.HourlyCondition
import com.meenavan.tidecast.data.RawSpotData
import com.meenavan.tidecast.data.ScoreBreakdown
import com.meenavan.tidecast.data.SeaSafetyLevel
import com.meenavan.tidecast.data.SpotForecastResult
import com.meenavan.tidecast.data.TideEvent
import com.meenavan.tidecast.data.TideEventType
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Combines Open-Meteo marine sea-level tides, wind/gusts/waves, barometric pressure,
 * and local Moon/Solunar phase data into actionable Fishing Activity Scores (0..100).
 */
object FishingScoreEngine {

    fun buildForecast(spot: FishingSpot, raw: RawSpotData): SpotForecastResult {
        val dates = raw.hourlyByDate.keys.sorted()
        val days = dates.map { date ->
            val hourly = raw.hourlyByDate[date].orEmpty().sortedBy { it.time }
            val prevDayLast = raw.hourlyByDate[date.minusDays(1)]?.lastOrNull()
            val nextDayFirst = raw.hourlyByDate[date.plusDays(1)]?.firstOrNull()

            // Include boundary points from adjacent days so High/Low tides near midnight are caught.
            val extended = buildList {
                if (prevDayLast != null) add(prevDayLast)
                addAll(hourly)
                if (nextDayFirst != null) add(nextDayFirst)
            }

            val tideEvents = detectTideEvents(extended, date)
            val seaLevels = hourly.mapNotNull { it.seaLevelMeters }
            val tideRange = if (seaLevels.size >= 4) {
                (seaLevels.maxOrNull()!! - seaLevels.minOrNull()!!).coerceAtLeast(0.0)
            } else null

            val moon = MoonCalculator.calculate(date)
            val maxWind = raw.maxWindByDate[date]
                ?: hourly.mapNotNull { it.windSpeedKmh }.maxOrNull()
            val maxGust = raw.maxGustByDate[date]
                ?: hourly.mapNotNull { it.windGustsKmh }.maxOrNull()
            val avgWave = hourly.mapNotNull { it.waveHeightMeters }.takeIf { it.isNotEmpty() }?.average()
            val domWindDir = raw.dominantWindDirByDate[date]
                ?: hourly.mapNotNull { it.windDirectionDegrees }.firstOrNull()

            val tideScore = computeTideScore(tideRange, tideEvents.size)
            val windSeaScore = computeWindSeaScore(maxWind, maxGust, avgWave)
            val pressureScore = computePressureScore(hourly)

            val combinedScore = if (tideScore != null) {
                (
                    moon.moonActivityScore * 0.35 +
                        tideScore * 0.30 +
                        windSeaScore * 0.25 +
                        pressureScore * 0.10
                    ).roundToInt().coerceIn(10, 99)
            } else {
                // Inland/missing marine data: re-weight Moon + Wind/Pressure
                (
                    moon.moonActivityScore * 0.55 +
                        windSeaScore * 0.30 +
                        pressureScore * 0.15
                    ).roundToInt().coerceIn(10, 99)
            }

            val activity = toActivityLevel(combinedScore)
            val safety = computeSafetyLevel(maxWind, maxGust, avgWave)

            DayFishingForecast(
                date = date,
                moon = moon,
                hourly = hourly,
                tideEvents = tideEvents,
                tideRangeMeters = tideRange,
                sunriseTime = raw.sunriseByDate[date],
                sunsetTime = raw.sunsetByDate[date],
                maxWindKmh = maxWind,
                maxGustsKmh = maxGust,
                avgWaveMeters = avgWave,
                dominantWindDirectionDeg = domWindDir,
                fishingScore = combinedScore,
                isLiveForecast = true,
                activityLevel = activity,
                safetyLevel = safety,
                scoreBreakdown = ScoreBreakdown(
                    moonScore = moon.moonActivityScore,
                    tideScore = tideScore,
                    windSeaScore = windSeaScore,
                    dawnPressureScore = pressureScore
                )
            )
        }

        return SpotForecastResult(
            spot = spot,
            timezone = raw.timezone,
            hasMarineData = raw.hasMarineData,
            days = days,
            updatedAt = LocalDateTime.now()
        )
    }

    /**
     * Local extrema detection with quadratic/parabolic refinement for smoother High/Low tide times.
     */
    private fun detectTideEvents(
        extendedHourly: List<HourlyCondition>,
        targetDate: LocalDate
    ): List<TideEvent> {
        val points = extendedHourly.mapNotNull { h ->
            h.seaLevelMeters?.let { h.time to it }
        }
        if (points.size < 3) return emptyList()

        val events = mutableListOf<TideEvent>()
        for (i in 1 until points.size - 1) {
            val prev = points[i - 1].second
            val curr = points[i].second
            val next = points[i + 1].second
            val time = points[i].first

            val isHigh = curr >= prev && curr > next
            val isLow = curr <= prev && curr < next
            if (!isHigh && !isLow) continue

            // Filter tiny numerical jitter (< 0.02 m)
            if (abs(curr - prev) < 0.015 && abs(curr - next) < 0.015) continue

            // Parabolic offset between -0.5 and +0.5 hours
            val denom = (prev - 2.0 * curr + next)
            val offsetHours = if (abs(denom) > 1e-6) {
                (0.5 * (prev - next) / denom).coerceIn(-0.49, 0.49)
            } else 0.0
            val refinedTime = time.plusMinutes((offsetHours * 60.0).roundToInt().toLong())
            val refinedHeight = curr - 0.25 * (prev - next) * offsetHours

            if (refinedTime.toLocalDate() != targetDate) continue
            events.add(
                TideEvent(
                    time = refinedTime,
                    heightMeters = refinedHeight,
                    type = if (isHigh) TideEventType.HIGH else TideEventType.LOW
                )
            )
        }
        return events.sortedBy { it.time }
    }

    private fun computeTideScore(tideRangeMeters: Double?, eventCount: Int): Int? {
        if (tideRangeMeters == null) return null
        val rangeScore = when {
            tideRangeMeters >= 1.6 -> 92
            tideRangeMeters >= 1.0 -> 88
            tideRangeMeters >= 0.6 -> 80
            tideRangeMeters >= 0.35 -> 68
            else -> 54
        }
        val flowBonus = if (eventCount >= 3) 6 else if (eventCount >= 2) 3 else 0
        return (rangeScore + flowBonus).coerceIn(40, 99)
    }

    private fun computeWindSeaScore(
        maxWindKmh: Double?,
        maxGustsKmh: Double?,
        avgWaveMeters: Double?
    ): Int {
        var score = when {
            maxWindKmh == null -> 70
            maxWindKmh in 5.0..16.0 -> 94 // ideal ripple for fishing
            maxWindKmh < 5.0 -> 82         // glassy calm
            maxWindKmh <= 24.0 -> 72       // breezy but fishable
            maxWindKmh <= 32.0 -> 50       // windy
            else -> 28                     // tough / unsafe
        }
        if (maxGustsKmh != null && maxGustsKmh > 35.0) score -= 18
        else if (maxGustsKmh != null && maxGustsKmh > 26.0) score -= 8

        if (avgWaveMeters != null) {
            score += when {
                avgWaveMeters in 0.25..0.9 -> 4
                avgWaveMeters <= 1.4 -> -4
                avgWaveMeters <= 2.0 -> -15
                else -> -28
            }
        }
        return score.coerceIn(15, 99)
    }

    private fun computePressureScore(hourly: List<HourlyCondition>): Int {
        val pressures = hourly.mapNotNull { it.pressureHpa }
        if (pressures.size < 4) return 75
        val trend = pressures.last() - pressures.first()
        return when {
            trend in -4.0..-0.5 -> 92 // slowly falling pressure triggers feeding!
            trend in -0.5..1.5 -> 84  // steady pressure
            trend in 1.5..4.0 -> 68
            else -> 56                // rapid storm change
        }
    }

    fun computeSafetyLevel(
        maxWindKmh: Double?,
        maxGustsKmh: Double?,
        avgWaveMeters: Double?
    ): SeaSafetyLevel {
        val wind = maxWindKmh ?: 0.0
        val gust = maxGustsKmh ?: 0.0
        val wave = avgWaveMeters ?: 0.0
        return when {
            wind >= 30.0 || gust >= 40.0 || wave >= 1.8 -> SeaSafetyLevel.CAUTION
            wind >= 19.0 || gust >= 28.0 || wave >= 1.1 -> SeaSafetyLevel.MODERATE
            else -> SeaSafetyLevel.SAFE
        }
    }

    fun toActivityLevel(score: Int): ActivityLevel = when {
        score >= 76 -> ActivityLevel.HIGH
        score >= 58 -> ActivityLevel.MEDIUM
        else -> ActivityLevel.LOW
    }

    fun compassDirectionEn(degrees: Double?): String {
        if (degrees == null) return "--"
        val dirs = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val index = (((degrees % 360.0) + 360.0) % 360.0 / 45.0).roundToInt() % 8
        return dirs[index]
    }

    fun compassDirectionTa(degrees: Double?): String {
        if (degrees == null) return "--"
        val dirs = arrayOf("வடக்கு", "வடகிழக்கு", "கிழக்கு", "தென்கிழக்கு", "தெற்கு", "தென்மேற்கு", "மேற்கு", "வடமேற்கு")
        val index = (((degrees % 360.0) + 360.0) % 360.0 / 45.0).roundToInt() % 8
        return dirs[index]
    }

    fun formatHourDecimal(hourDecimal: Double): String {
        val normalized = ((hourDecimal % 24.0) + 24.0) % 24.0
        val totalMinutes = (normalized * 60.0).roundToInt() % (24 * 60)
        val h24 = totalMinutes / 60
        val m = totalMinutes % 60
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return "%d:%02d %s".format(h12, m, amPm)
    }
}
