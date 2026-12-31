package com.meenavan.tidecast.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object DefaultSpots {
    // Coordinates carefully aligned ON the sandy beach / shore edge (not offshore in the water!)
    val presetSpots = listOf(
        FishingSpot(
            id = "pondy_rock_beach",
            name = "Rock Beach, Pondicherry",
            nameTa = "Rock Beach, Pondicherry",
            latitude = 11.9338,
            longitude = 79.8350,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "pondy_serenity_beach",
            name = "Serenity Beach",
            nameTa = "Serenity Beach",
            latitude = 11.9712,
            longitude = 79.8414,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "kalapet_beach",
            name = "Kalapet Beach, Pondicherry",
            nameTa = "Kalapet Beach, Pondicherry",
            latitude = 12.0279,
            longitude = 79.8632,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "auroville_beach",
            name = "Auroville Beach",
            nameTa = "Auroville Beach",
            latitude = 11.9862,
            longitude = 79.8482,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "kottakuppam_coast",
            name = "Kottakuppam Coast",
            nameTa = "Kottakuppam Coast",
            latitude = 11.9762,
            longitude = 79.8438,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "pondy_harbour",
            name = "Pondicherry Harbour",
            nameTa = "Pondicherry Harbour",
            latitude = 11.9062,
            longitude = 79.8278,
            region = "Pondicherry",
            category = SpotCategory.HARBOUR
        ),
        FishingSpot(
            id = "veerampattinam_beach",
            name = "Veerampattinam Beach",
            nameTa = "Veerampattinam Beach",
            latitude = 11.8980,
            longitude = 79.8276,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "paradise_beach",
            name = "Paradise Beach (Chunnambar)",
            nameTa = "Paradise Beach (Chunnambar)",
            latitude = 11.8742,
            longitude = 79.8206,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "nallavadu_coast",
            name = "Nallavadu / Poornankuppam",
            nameTa = "Nallavadu / Poornankuppam",
            latitude = 11.8555,
            longitude = 79.8162,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "moorthikuppam_coast",
            name = "Moorthikuppam / Pannithittu",
            nameTa = "Moorthikuppam / Pannithittu",
            latitude = 11.8322,
            longitude = 79.8118,
            region = "Pondicherry–Cuddalore",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "silver_beach_cuddalore",
            name = "Silver Beach, Cuddalore",
            nameTa = "Silver Beach, Cuddalore",
            latitude = 11.7354,
            longitude = 79.7834,
            region = "Cuddalore",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "cuddalore_harbour",
            name = "Cuddalore Harbour",
            nameTa = "Cuddalore Harbour",
            latitude = 11.7160,
            longitude = 79.7782,
            region = "Cuddalore",
            category = SpotCategory.HARBOUR
        ),
        FishingSpot(
            id = "sothikuppam_coast",
            name = "Sothikuppam Coast",
            nameTa = "Sothikuppam Coast",
            latitude = 11.6780,
            longitude = 79.7672,
            region = "Cuddalore",
            category = SpotCategory.BEACH
        ),
        // Chennai & ECR coastline beaches (shoreline-aligned!)
        FishingSpot(
            id = "mahabalipuram_beach",
            name = "Mahabalipuram Beach",
            nameTa = "Mahabalipuram Beach",
            latitude = 12.6168,
            longitude = 80.1972,
            region = "ECR, Tamil Nadu",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "kovalam_beach_chennai",
            name = "Kovalam (Covelong) Beach",
            nameTa = "Kovalam (Covelong) Beach",
            latitude = 12.7896,
            longitude = 80.2528,
            region = "Chennai ECR",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "besant_nagar_beach",
            name = "Elliot's Beach, Besant Nagar",
            nameTa = "Elliot's Beach, Besant Nagar",
            latitude = 12.9998,
            longitude = 80.2704,
            region = "Chennai",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "marina_beach_chennai",
            name = "Marina Beach, Chennai",
            nameTa = "Marina Beach, Chennai",
            latitude = 13.0500,
            longitude = 80.2810,
            region = "Chennai",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "kasimedu_harbour",
            name = "Kasimedu Harbour, Chennai",
            nameTa = "Kasimedu Harbour, Chennai",
            latitude = 13.1286,
            longitude = 80.2962,
            region = "Chennai",
            category = SpotCategory.HARBOUR
        )
    )
}

object DefaultGear {
    val items = listOf(
        GearItem("rod_reel", "Fishing Rod & Reel", "தூண்டில் கோல் & ரீல்", GearCategory.TACKLE),
        GearItem("hooks_line", "Extra Line, Hooks & Sinkers", "கூடுதல் கயிறு, கொக்கி & குண்டு", GearCategory.TACKLE),
        GearItem("pliers", "Pliers & Line Cutter", "இடுக்கி & கயிறு கத்தி", GearCategory.TACKLE),
        GearItem("bait", "Fresh Bait / Lures", "புதிய இரை / செயற்கை லூர்", GearCategory.BAIT),
        GearItem("swivels", "Swivels, Leaders & Floats", "ஸ்விவல் & மிதவை", GearCategory.BAIT),
        GearItem("life_jacket", "Life Jacket / Safety Rope", "லைஃப் ஜாக்கெட் / பாதுகாப்பு கயிறு", GearCategory.SAFETY),
        GearItem("first_aid", "First Aid Kit", "முதலுதவி பெட்டி", GearCategory.SAFETY),
        GearItem("headlamp", "Headlamp / Torch", "டார்ச் லைட் / ஹெட்லேம்ப்", GearCategory.SAFETY),
        GearItem("ice_box", "Ice Box / Fish Bag", "ஐஸ் பாக்ஸ் / மீன் பை", GearCategory.ESSENTIALS),
        GearItem("water_food", "Drinking Water & Snacks", "குடிநீர் & உணவு", GearCategory.ESSENTIALS),
        GearItem("power_bank", "Phone Power Bank", "போன் பவர் பேங்க்", GearCategory.ESSENTIALS)
    )
}

class SpotsRepository(context: Context) {

    private val prefs = context.getSharedPreferences("tidecast_prefs", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    fun loadGearItems(): List<GearItem> {
        val raw = prefs.getString(KEY_GEAR_ITEMS, null)
        if (raw.isNullOrBlank()) return DefaultGear.items
        return runCatching {
            val list = json.decodeFromString<List<GearItem>>(raw)
            list.ifEmpty { DefaultGear.items }
        }.getOrElse { DefaultGear.items }
    }

    fun saveGearItems(items: List<GearItem>) {
        prefs.edit().putString(KEY_GEAR_ITEMS, json.encodeToString(items)).apply()
    }

    fun loadReelSetups(): List<ReelLineSetup> {
        val raw = prefs.getString(KEY_REEL_SETUPS, null)
        if (raw.isNullOrBlank()) {
            return listOf(
                ReelLineSetup(
                    id = "starter_surf",
                    name = "Surf Casting Setup",
                    reelSpec = "5000 Spinning Reel",
                    lineSpec = "30 lb Braid + 25 lb Fluoro Leader",
                    notes = "Good for Pondy/Cuddalore beach waves & 40-60g sinkers"
                ),
                ReelLineSetup(
                    id = "starter_bait",
                    name = "Light Bait Setup",
                    reelSpec = "3000 Spinning Reel",
                    lineSpec = "15 lb Mono / 12 lb Braid",
                    notes = "Ideal for calm harbour/chunnambar bait fishing"
                )
            )
        }
        return runCatching {
            json.decodeFromString<List<ReelLineSetup>>(raw)
        }.getOrDefault(emptyList())
    }

    fun saveReelSetups(setups: List<ReelLineSetup>) {
        prefs.edit().putString(KEY_REEL_SETUPS, json.encodeToString(setups)).apply()
    }

    fun loadSavedSpots(): List<FishingSpot> {
        val raw = prefs.getString(KEY_SAVED_SPOTS, null)
        if (raw.isNullOrBlank()) {
            return DefaultSpots.presetSpots
        }
        return runCatching {
            val list = json.decodeFromString<List<FishingSpot>>(raw)
            if (list.isEmpty()) return DefaultSpots.presetSpots
            // Auto-update shoreline preset coordinates onto land edge (without losing user notes or custom pins)
            val presetMap = DefaultSpots.presetSpots.associateBy { it.id }
            val needsShorelineFix = !prefs.getBoolean("shoreline_fixed_v4", false)
            list.map { spot ->
                val updated = presetMap[spot.id]
                if (updated != null && needsShorelineFix) {
                    spot.copy(latitude = updated.latitude, longitude = updated.longitude)
                } else spot
            }.also {
                if (needsShorelineFix) {
                    prefs.edit().putBoolean("shoreline_fixed_v4", true).apply()
                    saveSpots(it)
                }
            }
        }.getOrElse { DefaultSpots.presetSpots }
    }

    fun loadDailyAlertEnabled(): Boolean {
        return prefs.getBoolean(KEY_DAILY_ALERT, true)
    }

    fun saveDailyAlertEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DAILY_ALERT, enabled).apply()
    }

    fun saveSpots(spots: List<FishingSpot>) {
        prefs.edit().putString(KEY_SAVED_SPOTS, json.encodeToString(spots)).apply()
    }

    fun loadLastSpotId(): String {
        return prefs.getString(KEY_LAST_SPOT_ID, DefaultSpots.presetSpots.first().id)
            ?: DefaultSpots.presetSpots.first().id
    }

    fun saveLastSpotId(spotId: String) {
        prefs.edit().putString(KEY_LAST_SPOT_ID, spotId).apply()
    }

    fun loadLanguage(): AppLanguage {
        val name = prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.name)
        return runCatching { AppLanguage.valueOf(name ?: AppLanguage.ENGLISH.name) }
            .getOrDefault(AppLanguage.ENGLISH)
    }

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
    }

    fun loadOceanSoundEnabled(): Boolean {
        return prefs.getBoolean(KEY_OCEAN_SOUND, true)
    }

    fun saveOceanSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_OCEAN_SOUND, enabled).apply()
    }

    fun exportBackupJson(): String {
        val backup = FindFishBackup(
            version = 1,
            savedSpots = loadSavedSpots(),
            gearItems = loadGearItems(),
            reelSetups = loadReelSetups(),
            oceanSoundEnabled = loadOceanSoundEnabled()
        )
        return json.encodeToString(backup)
    }

    fun importBackupJson(rawJson: String): Result<FindFishBackup> = runCatching {
        val backup = json.decodeFromString<FindFishBackup>(rawJson)
        if (backup.savedSpots.isNotEmpty()) {
            saveSpots(backup.savedSpots)
            saveLastSpotId(backup.savedSpots.first().id)
        }
        if (backup.gearItems.isNotEmpty()) {
            saveGearItems(backup.gearItems)
        }
        saveReelSetups(backup.reelSetups)
        saveOceanSoundEnabled(backup.oceanSoundEnabled)
        backup
    }

    fun readAndClearLastCrash(): String? {
        val trace = prefs.getString("last_crash_trace", null)
        if (!trace.isNullOrBlank()) {
            prefs.edit().remove("last_crash_trace").apply()
            return trace
        }
        return null
    }

    companion object {
        private const val KEY_SAVED_SPOTS = "saved_spots_json_v3"
        private const val KEY_LAST_SPOT_ID = "last_spot_id_v3"
        private const val KEY_LANGUAGE = "app_language_v2"
        private const val KEY_GEAR_ITEMS = "gear_items_json"
        private const val KEY_REEL_SETUPS = "reel_setups_json"
        private const val KEY_OCEAN_SOUND = "ocean_sound_enabled"
        private const val KEY_DAILY_ALERT = "daily_high_tide_alert_enabled"
    }
}

@kotlinx.serialization.Serializable
data class FindFishBackup(
    val version: Int = 1,
    val savedSpots: List<FishingSpot> = emptyList(),
    val gearItems: List<GearItem> = emptyList(),
    val reelSetups: List<ReelLineSetup> = emptyList(),
    val oceanSoundEnabled: Boolean = true
)
