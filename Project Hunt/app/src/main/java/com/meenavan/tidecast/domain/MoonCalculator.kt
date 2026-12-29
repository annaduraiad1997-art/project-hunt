package com.meenavan.tidecast.domain

import com.meenavan.tidecast.data.FeedingWindow
import com.meenavan.tidecast.data.MoonDayInfo
import com.meenavan.tidecast.data.MoonPhaseType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt

/**
 * Pure local astronomical Moon Phase & Solunar feeding window calculator.
 * Uses the mean synodic month anchored at a verified reference New Moon
 * (2000-01-06 18:14 UTC) so zero network calls or API keys are required.
 */
object MoonCalculator {

    private const val SYNODIC_MONTH = 29.530588853
    private val REF_NEW_MOON_SECONDS =
        LocalDateTime.of(2000, 1, 6, 18, 14, 0).toEpochSecond(ZoneOffset.UTC)

    fun calculate(date: LocalDate): MoonDayInfo {
        // Compute at local noon for stable daily lunar phase representation
        val targetSeconds = date.atTime(12, 0).toEpochSecond(ZoneOffset.UTC)
        val daysSinceRef = (targetSeconds - REF_NEW_MOON_SECONDS) / 86400.0
        val cycles = daysSinceRef / SYNODIC_MONTH
        val phaseFraction = normalize01(cycles)
        val lunarAge = phaseFraction * SYNODIC_MONTH

        // Illuminated percentage: 0% at New Moon (0.0), 100% at Full Moon (0.5)
        val illumination = ((1.0 - cos(2.0 * PI * phaseFraction)) / 2.0 * 100.0)
            .roundToInt()
            .coerceIn(0, 100)

        val phaseType = when {
            phaseFraction < 0.035 || phaseFraction >= 0.965 -> MoonPhaseType.NEW_MOON
            phaseFraction < 0.215 -> MoonPhaseType.WAXING_CRESCENT
            phaseFraction < 0.285 -> MoonPhaseType.FIRST_QUARTER
            phaseFraction < 0.465 -> MoonPhaseType.WAXING_GIBBOUS
            phaseFraction < 0.535 -> MoonPhaseType.FULL_MOON
            phaseFraction < 0.715 -> MoonPhaseType.WANING_GIBBOUS
            phaseFraction < 0.785 -> MoonPhaseType.LAST_QUARTER
            else -> MoonPhaseType.WANING_CRESCENT
        }

        // Approximate solar-relative moon transit (overhead), moonrise, moonset (local solar hours)
        // New moon transits near 12:00, Full moon near 00:00 (24:00)
        val transitOverhead = normalizeHour(12.0 + phaseFraction * 24.0)
        val transitUnderfoot = normalizeHour(transitOverhead + 12.0)
        val moonrise = normalizeHour(transitOverhead - 6.0)
        val moonset = normalizeHour(transitOverhead + 6.0)

        // Solunar theory: Major periods (~2h) centered on overhead/underfoot transits,
        // Minor periods (~1h) centered on moonrise/moonset.
        val majorWindows = listOf(
            FeedingWindow(normalizeHour(transitOverhead - 1.0), normalizeHour(transitOverhead + 1.0), true),
            FeedingWindow(normalizeHour(transitUnderfoot - 1.0), normalizeHour(transitUnderfoot + 1.0), true)
        ).sortedBy { it.startHour }

        val minorWindows = listOf(
            FeedingWindow(normalizeHour(moonrise - 0.5), normalizeHour(moonrise + 0.5), false),
            FeedingWindow(normalizeHour(moonset - 0.5), normalizeHour(moonset + 0.5), false)
        ).sortedBy { it.startHour }

        // Solunar fish activity peaks strongly around New Moon (0.0/1.0) and Full Moon (0.5),
        // has a moderate secondary peak near Quarter moons (0.25 / 0.75), and dips between.
        val distToNewOrFull = minOf(phaseFraction, abs(phaseFraction - 0.5), 1.0 - phaseFraction)
        val moonScore = when {
            distToNewOrFull <= 0.045 -> 95
            distToNewOrFull <= 0.085 -> 88
            distToNewOrFull <= 0.125 -> 78
            distToNewOrFull <= 0.175 -> 66
            distToNewOrFull <= 0.225 -> 58
            else -> 68 // quarter moon transition brings decent movement
        } + when (phaseType) {
            MoonPhaseType.FULL_MOON -> 3
            MoonPhaseType.NEW_MOON -> 2
            else -> 0
        }

        return MoonDayInfo(
            date = date,
            lunarAgeDays = lunarAge,
            phaseFraction = phaseFraction,
            illuminationPercent = illumination,
            phaseType = phaseType,
            moonriseHour = moonrise,
            moonsetHour = moonset,
            majorWindows = majorWindows,
            minorWindows = minorWindows,
            moonActivityScore = moonScore.coerceIn(45, 99)
        )
    }

    fun calculateMonth(year: Int, month: Int): List<MoonDayInfo> {
        val first = LocalDate.of(year, month, 1)
        val len = first.lengthOfMonth()
        return (1..len).map { day -> calculate(LocalDate.of(year, month, day)) }
    }

    private fun normalize01(value: Double): Double {
        val mod = value % 1.0
        return if (mod < 0) mod + 1.0 else mod
    }

    private fun normalizeHour(hour: Double): Double {
        val mod = hour % 24.0
        return if (mod < 0) mod + 24.0 else mod
    }
}
