package com.meenavan.tidecast.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object DefaultSpots {
    val presetSpots = listOf(
        FishingSpot(
            id = "chennai_marina",
            name = "Marina Beach, Chennai",
            nameTa = "மெரினா கடற்கரை, சென்னை",
            latitude = 13.0500,
            longitude = 80.2824,
            region = "Tamil Nadu",
            category = SpotCategory.BEACH
        ),
        FishingSpot(
            id = "kasimedu",
            name = "Kasimedu Harbour",
            nameTa = "காசிமேடு துறைமுகம்",
            latitude = 13.1286,
            longitude = 80.2981,
            region = "Chennai",
            category = SpotCategory.HARBOUR
        ),
        FishingSpot(
            id = "mahabalipuram",
            name = "Mahabalipuram Coast",
            nameTa = "மகாபலிபுரம் கடற்கரை",
            latitude = 12.6168,
            longitude = 80.1996,
            region = "Tamil Nadu",
            category = SpotCategory.ROCKS
        ),
        FishingSpot(
            id = "cuddalore",
            name = "Cuddalore Harbour",
            nameTa = "கடலூர் துறைமுகம்",
            latitude = 11.7160,
            longitude = 79.7798,
            region = "Tamil Nadu",
            category = SpotCategory.HARBOUR
        ),
        FishingSpot(
            id = "rameswaram",
            name = "Rameswaram (Pamban)",
            nameTa = "ராமேஸ்வரம் (பாம்பன்)",
            latitude = 9.2810,
            longitude = 79.2200,
            region = "Tamil Nadu",
            category = SpotCategory.DEEP_SEA
        ),
        FishingSpot(
            id = "thoothukudi",
            name = "Thoothukudi Coast",
            nameTa = "தூத்துக்குடி கடற்கரை",
            latitude = 8.7642,
            longitude = 78.1800,
            region = "Tamil Nadu",
            category = SpotCategory.HARBOUR
        ),
        FishingSpot(
            id = "kanyakumari",
            name = "Kanyakumari Point",
            nameTa = "கன்னியாகுமரி",
            latitude = 8.0780,
            longitude = 77.5510,
            region = "Tamil Nadu",
            category = SpotCategory.ROCKS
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

    companion object {
        private const val KEY_SAVED_SPOTS = "saved_spots_json"
        private const val KEY_LAST_SPOT_ID = "last_spot_id"
        private const val KEY_LANGUAGE = "app_language_v2"
        private const val KEY_GEAR_ITEMS = "gear_items_json"
    }
}
