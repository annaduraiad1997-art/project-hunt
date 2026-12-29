package com.meenavan.tidecast.data

import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalDateTime

enum class AppLanguage(val label: String) {
    TAMIL("தமிழ்"),
    ENGLISH("EN")
}

@Serializable
enum class SpotCategory(val labelEn: String, val labelTa: String, val emoji: String) {
    BEACH("Beach", "கடற்கரை", "🏖️"),
    HARBOUR("Harbour", "துறைமுகம்", "⚓"),
    ROCKS("Rocks / Pier", "பாறை / ஜெட்டி", "🪨"),
    DEEP_SEA("Deep Sea", "ஆழ்கடல்", "🚤"),
    LAKE_RIVER("River / Lake", "ஆறு / ஏரி", "🌊")
}

@Serializable
data class FishingSpot(
    val id: String,
    val name: String,
    val nameTa: String = name,
    val latitude: Double,
    val longitude: Double,
    val region: String = "",
    val category: SpotCategory = SpotCategory.BEACH,
    val notes: String = "",
    val fishCaught: String = ""
)

data class GeocodingPlace(
    val name: String,
    val admin1: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    val displayTitle: String
        get() = listOf(name, admin1, country)
            .filter { it.isNotBlank() }
            .joinToString(", ")
}

enum class TideEventType { HIGH, LOW }

data class TideEvent(
    val time: LocalDateTime,
    val heightMeters: Double,
    val type: TideEventType
)

data class HourlyCondition(
    val time: LocalDateTime,
    val seaLevelMeters: Double?,
    val waveHeightMeters: Double?,
    val wavePeriodSeconds: Double?,
    val waveDirectionDegrees: Double?,
    val windSpeedKmh: Double?,
    val windGustsKmh: Double?,
    val windDirectionDegrees: Double?,
    val temperatureC: Double?,
    val pressureHpa: Double?,
    val weatherCode: Int?
)

enum class MoonPhaseType(val nameEn: String, val nameTa: String, val emoji: String) {
    NEW_MOON("New Moon", "அமாவாசை", "🌑"),
    WAXING_CRESCENT("Waxing Crescent", "வளர்பிறை", "🌒"),
    FIRST_QUARTER("First Quarter", "வளர்பிறை அஷ்டமி", "🌓"),
    WAXING_GIBBOUS("Waxing Gibbous", "பெரும் வளர்பிறை", "🌔"),
    FULL_MOON("Full Moon", "பௌர்ணமி", "🌕"),
    WANING_GIBBOUS("Waning Gibbous", "தேய்பிறை தொடக்கம்", "🌖"),
    LAST_QUARTER("Last Quarter", "தேய்பிறை அஷ்டமி", "🌗"),
    WANING_CRESCENT("Waning Crescent", "தேய்பிறை", "🌘")
}

data class FeedingWindow(
    val startHour: Double,
    val endHour: Double,
    val isMajor: Boolean
)

data class MoonDayInfo(
    val date: LocalDate,
    val lunarAgeDays: Double,
    val phaseFraction: Double, // 0.0 = New, 0.5 = Full, 1.0 = next New
    val illuminationPercent: Int,
    val phaseType: MoonPhaseType,
    val moonriseHour: Double,
    val moonsetHour: Double,
    val majorWindows: List<FeedingWindow>,
    val minorWindows: List<FeedingWindow>,
    val moonActivityScore: Int // 0..100 pure lunar/solunar score
)

enum class ActivityLevel(val labelEn: String, val labelTa: String) {
    HIGH("High Activity", "அதிக மீன்பிடி"),
    MEDIUM("Good Activity", "நல்ல நிலை"),
    LOW("Low Activity", "குறைந்த நிலை")
}

enum class SeaSafetyLevel(val labelEn: String, val labelTa: String) {
    SAFE("Calm / Safe", "பாதுகாப்பான கடல்"),
    MODERATE("Moderate Breeze", "மிதமான காற்று"),
    CAUTION("Rough / Caution", "எச்சரிக்கை")
}

data class DayFishingForecast(
    val date: LocalDate,
    val moon: MoonDayInfo,
    val hourly: List<HourlyCondition>,
    val tideEvents: List<TideEvent>,
    val tideRangeMeters: Double?,
    val sunriseTime: String?,
    val sunsetTime: String?,
    val maxWindKmh: Double?,
    val maxGustsKmh: Double?,
    val avgWaveMeters: Double?,
    val dominantWindDirectionDeg: Double?,
    val fishingScore: Int, // 0..100 combined score (or lunar-only if outside 7d forecast)
    val isLiveForecast: Boolean,
    val activityLevel: ActivityLevel,
    val safetyLevel: SeaSafetyLevel,
    val scoreBreakdown: ScoreBreakdown
)

data class ScoreBreakdown(
    val moonScore: Int,
    val tideScore: Int?,
    val windSeaScore: Int?,
    val dawnPressureScore: Int?
)

@Serializable
enum class GearCategory(val labelEn: String, val labelTa: String, val emoji: String) {
    TACKLE("Tackle & Rod", "தூண்டில் & சாதனம்", "🎣"),
    BAIT("Bait & Lures", "இரை & லூர்", "🦐"),
    SAFETY("Safety", "பாதுகாப்பு", "🦺"),
    ESSENTIALS("Trip Essentials", "பயணப் பொருட்கள்", "🧰")
}

@Serializable
data class GearItem(
    val id: String,
    val nameEn: String,
    val nameTa: String = nameEn,
    val category: GearCategory = GearCategory.TACKLE,
    val checked: Boolean = false
)

@Serializable
data class ReelLineSetup(
    val id: String,
    val name: String,
    val reelSpec: String,
    val lineSpec: String,
    val notes: String = ""
)

data class SpotForecastResult(
    val spot: FishingSpot,
    val timezone: String,
    val hasMarineData: Boolean,
    val days: List<DayFishingForecast>,
    val updatedAt: LocalDateTime
)
