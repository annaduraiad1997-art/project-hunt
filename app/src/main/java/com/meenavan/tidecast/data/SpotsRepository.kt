package com.meenavan.tidecast.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object DefaultSpots {
    val presetSpots = listOf(
        FishingSpot(
            id = "pondy_rock_beach",
            name = "Rock Beach, Pondicherry",
            nameTa = "ராக் பீச், பாண்டிச்சேரி",
            latitude = 11.9338,
            longitude = 79.8355,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "pondy_serenity_beach",
            name = "Serenity Beach",
            nameTa = "செரினிட்டி பீச்",
            latitude = 11.9722,
            longitude = 79.8453,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "kalapet_beach",
            name = "Kalapet Beach, Pondicherry",
            nameTa = "காலாப்பேட் பீச், பாண்டிச்சேரி",
            latitude = 12.0320,
            longitude = 79.8595,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "auroville_beach",
            name = "Auroville Beach",
            nameTa = "ஆரோவில் பீச்",
            latitude = 11.9885,
            longitude = 79.8520,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "kottakuppam_coast",
            name = "Kottakuppam Coast",
            nameTa = "கோட்டக்குப்பம் கடற்கரை",
            latitude = 11.9765,
            longitude = 79.8470,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "pondy_harbour",
            name = "Pondicherry Harbour",
            nameTa = "பாண்டிச்சேரி துறைமுகம்",
            latitude = 11.9065,
            longitude = 79.8260,
            region = "Pondicherry",
            category = SpotCategory.HARBOUR
        ),
        FishingSpot(
            id = "veerampattinam_beach",
            name = "Veerampattinam Beach",
            nameTa = "வீராம்பட்டினம் கடற்கரை",
            latitude = 11.8980,
            longitude = 79.8280,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "paradise_beach",
            name = "Paradise Beach (Chunnambar)",
            nameTa = "பாரடைஸ் பீச் (சுண்ணாம்பாறு)",
            latitude = 11.8740,
            longitude = 79.8210,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "nallavadu_coast",
            name = "Nallavadu / Poornankuppam",
            nameTa = "நல்லவாடு / பூர்ணாங்குப்பம்",
            latitude = 11.8550,
            longitude = 79.8180,
            region = "Pondicherry",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "moorthikuppam_coast",
            name = "Moorthikuppam / Pannithittu",
            nameTa = "மூர்த்திகுப்பம் / பன்னித்திட்டு",
            latitude = 11.8320,
            longitude = 79.8140,
            region = "Pondicherry–Cuddalore",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "silver_beach_cuddalore",
            name = "Silver Beach, Cuddalore",
            nameTa = "சில்வர் பீச், கடலூர்",
            latitude = 11.7450,
            longitude = 79.7860,
            region = "Cuddalore",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "cuddalore_harbour",
            name = "Cuddalore Harbour",
            nameTa = "கடலூர் துறைமுகம்",
            latitude = 11.7160,
            longitude = 79.7798,
            region = "Cuddalore",
            category = SpotCategory.HARBOUR
        ),
        FishingSpot(
            id = "sothikuppam_coast",
            name = "Sothikuppam Coast",
            nameTa = "சோத்திக்குப்பம் கடற்கரை",
            latitude = 11.6780,
            longitude = 79.7680,
            region = "Cuddalore",
            category = SpotCategory.BEACH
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
            list.ifEmpty { DefaultSpots.presetSpots }
        }.getOrElse { DefaultSpots.presetSpots }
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
