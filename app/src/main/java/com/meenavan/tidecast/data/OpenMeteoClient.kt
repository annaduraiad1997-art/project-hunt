package com.meenavan.tidecast.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Locale
import java.util.concurrent.TimeUnit

@Serializable
private data class MarineApiResponse(
    val timezone: String? = null,
    val hourly: MarineHourly? = null
)

@Serializable
private data class MarineHourly(
    val time: List<String> = emptyList(),
    @SerialName("sea_level_height_msl") val seaLevelHeightMsl: List<Double?> = emptyList(),
    @SerialName("wave_height") val waveHeight: List<Double?> = emptyList(),
    @SerialName("wave_period") val wavePeriod: List<Double?> = emptyList(),
    @SerialName("wave_direction") val waveDirection: List<Double?> = emptyList()
)

@Serializable
private data class WeatherApiResponse(
    val timezone: String? = null,
    val hourly: WeatherHourly? = null,
    val daily: WeatherDaily? = null
)

@Serializable
private data class WeatherHourly(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m") val temperature2m: List<Double?> = emptyList(),
    @SerialName("wind_speed_10m") val windSpeed10m: List<Double?> = emptyList(),
    @SerialName("wind_direction_10m") val windDirection10m: List<Double?> = emptyList(),
    @SerialName("wind_gusts_10m") val windGusts10m: List<Double?> = emptyList(),
    @SerialName("pressure_msl") val pressureMsl: List<Double?> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int?> = emptyList()
)

@Serializable
private data class WeatherDaily(
    val time: List<String> = emptyList(),
    val sunrise: List<String?> = emptyList(),
    val sunset: List<String?> = emptyList(),
    @SerialName("wind_speed_10m_max") val windSpeed10mMax: List<Double?> = emptyList(),
    @SerialName("wind_gusts_10m_max") val windGusts10mMax: List<Double?> = emptyList(),
    @SerialName("wind_direction_10m_dominant") val windDirection10mDominant: List<Double?> = emptyList()
)

@Serializable
private data class GeocodingApiResponse(
    val results: List<GeocodingResult>? = null
)

@Serializable
private data class GeocodingResult(
    val name: String = "",
    val admin1: String? = null,
    val country: String? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)

@Serializable
private data class NominatimPlace(
    val name: String? = null,
    @SerialName("display_name") val displayName: String = "",
    val lat: String = "0",
    val lon: String = "0"
)

data class RawSpotData(
    val timezone: String,
    val hourlyByDate: Map<LocalDate, List<HourlyCondition>>,
    val sunriseByDate: Map<LocalDate, String?>,
    val sunsetByDate: Map<LocalDate, String?>,
    val maxWindByDate: Map<LocalDate, Double?>,
    val maxGustByDate: Map<LocalDate, Double?>,
    val dominantWindDirByDate: Map<LocalDate, Double?>,
    val hasMarineData: Boolean
)

class OpenMeteoClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun fetchRawSpotData(latitude: Double, longitude: Double): RawSpotData =
        coroutineScope {
            val lat = String.format(Locale.US, "%.4f", latitude)
            val lon = String.format(Locale.US, "%.4f", longitude)

            val marineDeferred = async(Dispatchers.IO) {
                val url =
                    "https://marine-api.open-meteo.com/v1/marine" +
                        "?latitude=$lat&longitude=$lon" +
                        "&hourly=sea_level_height_msl,wave_height,wave_period,wave_direction" +
                        "&forecast_days=7&timezone=auto&cell_selection=sea"
                runCatching {
                    val body = executeGet(url)
                    json.decodeFromString(MarineApiResponse.serializer(), body)
                }.getOrNull()
            }

            val weatherDeferred = async(Dispatchers.IO) {
                val url =
                    "https://api.open-meteo.com/v1/forecast" +
                        "?latitude=$lat&longitude=$lon" +
                        "&hourly=temperature_2m,wind_speed_10m,wind_direction_10m,wind_gusts_10m,pressure_msl,weather_code" +
                        "&daily=sunrise,sunset,wind_speed_10m_max,wind_gusts_10m_max,wind_direction_10m_dominant" +
                        "&forecast_days=7&timezone=auto"
                val body = executeGet(url)
                json.decodeFromString(WeatherApiResponse.serializer(), body)
            }

            val marine = marineDeferred.await()
            val weather = weatherDeferred.await()

            val marineMap = HashMap<String, MarinePoint>()
            val marineHourly = marine?.hourly
            var hasSeaLevel = false
            if (marineHourly != null) {
                for (i in marineHourly.time.indices) {
                    val t = marineHourly.time[i]
                    val seaLevel = marineHourly.seaLevelHeightMsl.getOrNull(i)
                    if (seaLevel != null) hasSeaLevel = true
                    marineMap[t] = MarinePoint(
                        seaLevel = seaLevel,
                        waveHeight = marineHourly.waveHeight.getOrNull(i),
                        wavePeriod = marineHourly.wavePeriod.getOrNull(i),
                        waveDirection = marineHourly.waveDirection.getOrNull(i)
                    )
                }
            }

            val hourlyList = mutableListOf<HourlyCondition>()
            val weatherHourly = weather.hourly
            if (weatherHourly != null) {
                for (i in weatherHourly.time.indices) {
                    val rawTime = weatherHourly.time[i]
                    val parsed = runCatching { LocalDateTime.parse(rawTime) }.getOrNull() ?: continue
                    val m = marineMap[rawTime]
                    hourlyList.add(
                        HourlyCondition(
                            time = parsed,
                            seaLevelMeters = m?.seaLevel,
                            waveHeightMeters = m?.waveHeight,
                            wavePeriodSeconds = m?.wavePeriod,
                            waveDirectionDegrees = m?.waveDirection,
                            windSpeedKmh = weatherHourly.windSpeed10m.getOrNull(i),
                            windGustsKmh = weatherHourly.windGusts10m.getOrNull(i),
                            windDirectionDegrees = weatherHourly.windDirection10m.getOrNull(i),
                            temperatureC = weatherHourly.temperature2m.getOrNull(i),
                            pressureHpa = weatherHourly.pressureMsl.getOrNull(i),
                            weatherCode = weatherHourly.weatherCode.getOrNull(i)
                        )
                    )
                }
            }

            val sunriseMap = mutableMapOf<LocalDate, String?>()
            val sunsetMap = mutableMapOf<LocalDate, String?>()
            val maxWindMap = mutableMapOf<LocalDate, Double?>()
            val maxGustMap = mutableMapOf<LocalDate, Double?>()
            val domDirMap = mutableMapOf<LocalDate, Double?>()

            val daily = weather.daily
            if (daily != null) {
                for (i in daily.time.indices) {
                    val d = runCatching { LocalDate.parse(daily.time[i]) }.getOrNull() ?: continue
                    sunriseMap[d] = daily.sunrise.getOrNull(i)?.substringAfter("T")
                    sunsetMap[d] = daily.sunset.getOrNull(i)?.substringAfter("T")
                    maxWindMap[d] = daily.windSpeed10mMax.getOrNull(i)
                    maxGustMap[d] = daily.windGusts10mMax.getOrNull(i)
                    domDirMap[d] = daily.windDirection10mDominant.getOrNull(i)
                }
            }

            RawSpotData(
                timezone = weather.timezone ?: marine?.timezone ?: "auto",
                hourlyByDate = hourlyList.groupBy { it.time.toLocalDate() },
                sunriseByDate = sunriseMap,
                sunsetByDate = sunsetMap,
                maxWindByDate = maxWindMap,
                maxGustByDate = maxGustMap,
                dominantWindDirByDate = domDirMap,
                hasMarineData = hasSeaLevel
            )
        }

    suspend fun searchPlaces(query: String): List<GeocodingPlace> = coroutineScope {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@coroutineScope emptyList()
        val encoded = URLEncoder.encode(trimmed, StandardCharsets.UTF_8.toString())

        // Strictly focus search on Indian coastline (especially Cuddalore -> Pondicherry -> Chennai!)
        val nominatimDeferred = async(Dispatchers.IO) {
            runCatching {
                val url =
                    "https://nominatim.openstreetmap.org/search?format=json&limit=8&countrycodes=in" +
                        "&viewbox=79.5,13.4,80.6,11.4&bounded=0&q=$encoded"
                val body = executeGet(url)
                val parsed = json.decodeFromString<List<NominatimPlace>>(body)
                parsed.mapNotNull { item ->
                    val lat = item.lat.toDoubleOrNull() ?: return@mapNotNull null
                    val lon = item.lon.toDoubleOrNull() ?: return@mapNotNull null
                    // Keep results strictly along Indian coast / TN-PY region (no random inland states!)
                    if (lat !in 8.0..13.8 || lon !in 76.0..81.0) return@mapNotNull null
                    val shortName = item.name?.takeIf { it.isNotBlank() }
                        ?: item.displayName.substringBefore(",").trim()
                    val sub = item.displayName.substringAfter(",", "").trim()
                        .split(",")
                        .take(2)
                        .joinToString(", ")
                        .trim()
                    GeocodingPlace(
                        name = shortName,
                        admin1 = sub,
                        country = "India",
                        latitude = lat,
                        longitude = lon
                    )
                }
            }.getOrDefault(emptyList())
        }

        val meteoDeferred = async(Dispatchers.IO) {
            runCatching {
                val url =
                    "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=10&language=en&format=json"
                val body = executeGet(url)
                val parsed = json.decodeFromString(GeocodingApiResponse.serializer(), body)
                parsed.results.orEmpty()
                    .filter {
                        it.country.equals("India", ignoreCase = true) &&
                            it.latitude in 8.0..13.8 &&
                            it.longitude in 76.0..81.0
                    }
                    .map {
                        GeocodingPlace(
                            name = it.name,
                            admin1 = it.admin1.orEmpty(),
                            country = "India",
                            latitude = it.latitude,
                            longitude = it.longitude
                        )
                    }
            }.getOrDefault(emptyList())
        }

        val combined = nominatimDeferred.await() + meteoDeferred.await()
        combined.distinctBy { "${String.format(Locale.US, "%.2f", it.latitude)}_${String.format(Locale.US, "%.2f", it.longitude)}" }
    }

    private fun executeGet(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "FindFishAndroid/1.0")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code} for $url")
            }
            return response.body?.string() ?: throw IllegalStateException("Empty response body")
        }
    }

    private data class MarinePoint(
        val seaLevel: Double?,
        val waveHeight: Double?,
        val wavePeriod: Double?,
        val waveDirection: Double?
    )
}
