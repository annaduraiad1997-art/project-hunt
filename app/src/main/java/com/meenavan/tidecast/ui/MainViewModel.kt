package com.meenavan.tidecast.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.meenavan.tidecast.data.AppLanguage
import com.meenavan.tidecast.data.FishingSpot
import com.meenavan.tidecast.data.GearCategory
import com.meenavan.tidecast.data.GearItem
import com.meenavan.tidecast.data.GeocodingPlace
import com.meenavan.tidecast.data.OpenMeteoClient
import com.meenavan.tidecast.data.ReelLineSetup
import com.meenavan.tidecast.data.SpotCategory
import com.meenavan.tidecast.data.SpotForecastResult
import com.meenavan.tidecast.data.SpotsRepository
import com.meenavan.tidecast.domain.FishingScoreEngine
import com.meenavan.tidecast.notifications.DailyTideNotifier
import com.meenavan.tidecast.widget.FindFishWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

data class MainUiState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val savedSpots: List<FishingSpot> = emptyList(),
    val selectedSpot: FishingSpot? = null,
    val forecast: SpotForecastResult? = null,
    val selectedDate: LocalDate = LocalDate.now(),
    val calendarMonth: YearMonth = YearMonth.now(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSearchingPlaces: Boolean = false,
    val searchResults: List<GeocodingPlace> = emptyList(),
    val searchError: String? = null,
    val statusBanner: String? = null,
    val gearItems: List<GearItem> = emptyList(),
    val reelSetups: List<ReelLineSetup> = emptyList(),
    val oceanSoundEnabled: Boolean = true,
    val dailyAlertEnabled: Boolean = true,
    val lastCrashTrace: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = SpotsRepository(application)
    private val api = OpenMeteoClient()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        val spots = repo.loadSavedSpots()
        val lastId = repo.loadLastSpotId()
        val initialSpot = spots.find { it.id == lastId } ?: spots.first()
        val lang = repo.loadLanguage()
        val gear = repo.loadGearItems()
        val setups = repo.loadReelSetups()
        val soundOn = repo.loadOceanSoundEnabled()
        val alertOn = repo.loadDailyAlertEnabled()
        val crash = repo.readAndClearLastCrash()

        _uiState.update {
            it.copy(
                language = AppLanguage.ENGLISH, // English-only as requested
                savedSpots = spots,
                selectedSpot = initialSpot,
                gearItems = gear,
                reelSetups = setups,
                oceanSoundEnabled = soundOn,
                dailyAlertEnabled = alertOn,
                lastCrashTrace = crash
            )
        }
        if (alertOn) {
            DailyTideNotifier.scheduleDailyMorningAlert(application, true)
        }
        loadForecast(initialSpot)
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.TAMIL) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.TAMIL
        }
        repo.saveLanguage(next)
        _uiState.update { it.copy(language = next) }
    }

    fun selectSpot(spot: FishingSpot) {
        repo.saveLastSpotId(spot.id)
        _uiState.update { it.copy(selectedSpot = spot, errorMessage = null) }
        loadForecast(spot)
    }

    fun previewCoordinates(latitude: Double, longitude: Double, customName: String? = null) {
        val label = customName?.trim().takeUnless { it.isNullOrBlank() }
            ?: "Pinned (%.3f, %.3f)".format(latitude, longitude)
        val tempSpot = FishingSpot(
            id = "temp_${latitude}_${longitude}",
            name = label,
            nameTa = customName?.trim().takeUnless { it.isNullOrBlank() }
                ?: "குறிப்பிட்ட இடம் (%.3f, %.3f)".format(latitude, longitude),
            latitude = latitude,
            longitude = longitude,
            region = "Custom Pin"
        )
        _uiState.update { it.copy(selectedSpot = tempSpot, errorMessage = null) }
        loadForecast(tempSpot)
    }

    fun saveSpot(
        name: String,
        latitude: Double,
        longitude: Double,
        region: String = "Saved",
        category: SpotCategory = SpotCategory.BEACH,
        notes: String = "",
        fishCaught: String = ""
    ) {
        val cleanName = name.trim().ifBlank { "Spot %.3f, %.3f".format(latitude, longitude) }
        val newSpot = FishingSpot(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            nameTa = cleanName,
            latitude = latitude,
            longitude = longitude,
            region = region,
            category = category,
            notes = notes.trim(),
            fishCaught = fishCaught.trim()
        )
        val updated = listOf(newSpot) + _uiState.value.savedSpots
        repo.saveSpots(updated)
        repo.saveLastSpotId(newSpot.id)
        val msg = tr(
            _uiState.value.language,
            "\"$cleanName\" சேமித்த இடங்களில் சேர்க்கப்பட்டது!",
            "Saved \"$cleanName\" to your fishing points!"
        )
        _uiState.update {
            it.copy(
                savedSpots = updated,
                selectedSpot = newSpot,
                statusBanner = msg
            )
        }
        loadForecast(newSpot)
    }

    fun updateSpotNotes(spotId: String, fishCaught: String, notes: String) {
        val updated = _uiState.value.savedSpots.map { spot ->
            if (spot.id == spotId) {
                spot.copy(
                    fishCaught = fishCaught.trim(),
                    notes = notes.trim()
                )
            } else spot
        }
        repo.saveSpots(updated)
        val nextSelected = updated.find { it.id == _uiState.value.selectedSpot?.id } ?: _uiState.value.selectedSpot
        _uiState.update {
            it.copy(
                savedSpots = updated,
                selectedSpot = nextSelected,
                statusBanner = "Saved fish notes updated!"
            )
        }
    }

    fun updateSpotLocation(spotId: String, latitude: Double, longitude: Double) {
        val updated = _uiState.value.savedSpots.map { spot ->
            if (spot.id == spotId) spot.copy(latitude = latitude, longitude = longitude) else spot
        }
        repo.saveSpots(updated)
        val nextSelected = updated.find { it.id == spotId } ?: _uiState.value.selectedSpot
        _uiState.update {
            it.copy(
                savedSpots = updated,
                selectedSpot = nextSelected,
                statusBanner = "Spot pin moved to exact beach position!"
            )
        }
        if (nextSelected != null && nextSelected.id == spotId) {
            loadForecast(nextSelected)
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun clearLastCrash() {
        _uiState.update { it.copy(lastCrashTrace = null) }
    }

    fun toggleGearItem(itemId: String) {
        val updated = _uiState.value.gearItems.map { item ->
            if (item.id == itemId) item.copy(checked = !item.checked) else item
        }
        repo.saveGearItems(updated)
        _uiState.update { it.copy(gearItems = updated) }
    }

    fun addGearItem(name: String, category: GearCategory) {
        val clean = name.trim()
        if (clean.isBlank()) return
        val newItem = GearItem(
            id = UUID.randomUUID().toString(),
            nameEn = clean,
            nameTa = clean,
            category = category,
            checked = false
        )
        val updated = listOf(newItem) + _uiState.value.gearItems
        repo.saveGearItems(updated)
        _uiState.update { it.copy(gearItems = updated) }
    }

    fun deleteGearItem(itemId: String) {
        val updated = _uiState.value.gearItems.filterNot { it.id == itemId }
        repo.saveGearItems(updated)
        _uiState.update { it.copy(gearItems = updated) }
    }

    fun resetGearChecklist() {
        val updated = _uiState.value.gearItems.map { it.copy(checked = false) }
        repo.saveGearItems(updated)
        _uiState.update { it.copy(gearItems = updated) }
    }

    fun addReelSetup(name: String, reelSpec: String, lineSpec: String, notes: String) {
        val cleanName = name.trim().ifBlank { "My Setup" }
        val newSetup = ReelLineSetup(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            reelSpec = reelSpec.trim(),
            lineSpec = lineSpec.trim(),
            notes = notes.trim()
        )
        val updated = listOf(newSetup) + _uiState.value.reelSetups
        repo.saveReelSetups(updated)
        _uiState.update {
            it.copy(
                reelSetups = updated,
                statusBanner = tr(it.language, "ரீல் & லைன் குறிப்பு சேமிக்கப்பட்டது!", "Saved Reel & Line setup!")
            )
        }
    }

    fun deleteReelSetup(setupId: String) {
        val updated = _uiState.value.reelSetups.filterNot { it.id == setupId }
        repo.saveReelSetups(updated)
        _uiState.update { it.copy(reelSetups = updated) }
    }

    fun toggleOceanSound() {
        val next = !_uiState.value.oceanSoundEnabled
        repo.saveOceanSoundEnabled(next)
        _uiState.update { it.copy(oceanSoundEnabled = next) }
    }

    fun setDailyAlertEnabled(enabled: Boolean) {
        repo.saveDailyAlertEnabled(enabled)
        _uiState.update {
            it.copy(
                dailyAlertEnabled = enabled,
                statusBanner = if (enabled) {
                    "Daily High Tide alert ON (swipe away to hide)!"
                } else {
                    "Daily High Tide alert turned off."
                }
            )
        }
        val app = getApplication<Application>()
        DailyTideNotifier.scheduleDailyMorningAlert(app, enabled)
        if (enabled) {
            DailyTideNotifier.showDailyHighTideNotification(app)
        }
    }

    fun exportBackupJson(): String = repo.exportBackupJson()

    fun importBackupJson(rawJson: String) {
        repo.importBackupJson(rawJson)
            .onSuccess { backup ->
                val spots = repo.loadSavedSpots()
                val nextSpot = spots.firstOrNull()
                _uiState.update {
                    it.copy(
                        savedSpots = spots,
                        selectedSpot = nextSpot,
                        gearItems = repo.loadGearItems(),
                        reelSetups = repo.loadReelSetups(),
                        oceanSoundEnabled = repo.loadOceanSoundEnabled(),
                        statusBanner = "Imported ${backup.savedSpots.size} spots & ${backup.reelSetups.size} setups!"
                    )
                }
                if (nextSpot != null) loadForecast(nextSpot)
            }
            .onFailure {
                _uiState.update {
                    it.copy(statusBanner = "Invalid backup file. Please choose a Find Fish JSON backup.")
                }
            }
    }

    fun deleteSpot(spotId: String) {
        val current = _uiState.value.savedSpots
        if (current.size <= 1) return // keep at least one spot
        val wasSelected = _uiState.value.selectedSpot?.id == spotId
        val updated = current.filterNot { it.id == spotId }
        repo.saveSpots(updated)
        val nextSelected = if (wasSelected) updated.first() else _uiState.value.selectedSpot
        _uiState.update {
            it.copy(savedSpots = updated, selectedSpot = nextSelected)
        }
        if (wasSelected && nextSelected != null) {
            loadForecast(nextSelected)
        }
    }

    fun refresh() {
        _uiState.value.selectedSpot?.let { loadForecast(it) }
    }

    fun selectDate(date: LocalDate) {
        _uiState.update {
            it.copy(
                selectedDate = date,
                calendarMonth = YearMonth.from(date)
            )
        }
    }

    fun changeCalendarMonth(offset: Long) {
        _uiState.update {
            it.copy(calendarMonth = it.calendarMonth.plusMonths(offset))
        }
    }

    fun searchPlaces(query: String) {
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _uiState.update { it.copy(searchResults = emptyList(), searchError = null) }
            return
        }
        // Always match local Pondicherry -> Cuddalore beaches + saved spots first for instant beach search
        val qLower = trimmed.lowercase()
        val localMatches = (_uiState.value.savedSpots + com.meenavan.tidecast.data.DefaultSpots.presetSpots)
            .distinctBy { it.name.lowercase() }
            .filter {
                it.name.lowercase().contains(qLower) ||
                    it.nameTa.lowercase().contains(qLower) ||
                    it.region.lowercase().contains(qLower)
            }
            .map {
                GeocodingPlace(
                    name = it.name,
                    admin1 = it.region,
                    country = "India (Local Beach)",
                    latitude = it.latitude,
                    longitude = it.longitude
                )
            }

        // Show local matches immediately while online geocoding loads
        _uiState.update { it.copy(isSearchingPlaces = true, searchResults = localMatches, searchError = null) }

        viewModelScope.launch {
            runCatching { api.searchPlaces(trimmed) }
                .onSuccess { remote ->
                    val merged = (localMatches + remote).distinctBy {
                        "${"%.2f".format(it.latitude)}_${"%.2f".format(it.longitude)}"
                    }
                    _uiState.update { it.copy(isSearchingPlaces = false, searchResults = merged) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSearchingPlaces = false,
                            searchResults = localMatches,
                            searchError = if (localMatches.isEmpty()) err.message ?: "Search failed" else null
                        )
                    }
                }
        }
    }

    fun clearSearchResults() {
        _uiState.update { it.copy(searchResults = emptyList(), searchError = null) }
    }

    private fun loadForecast(spot: FishingSpot) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                val raw = api.fetchRawSpotData(spot.latitude, spot.longitude)
                FishingScoreEngine.buildForecast(spot, raw)
            }.onSuccess { result ->
                val availableDates = result.days.map { it.date }
                val currentSelected = _uiState.value.selectedDate
                val nextDate = if (availableDates.contains(currentSelected)) {
                    currentSelected
                } else {
                    availableDates.firstOrNull() ?: LocalDate.now()
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        forecast = result,
                        selectedDate = nextDate,
                        errorMessage = null
                    )
                }
                // Push fresh Today's High Tide & Surf Fishing weightage snapshot to the Home Screen Widget!
                val todayDay = result.days.find { it.date == LocalDate.now() } ?: result.days.firstOrNull()
                if (todayDay != null) {
                    val highs = todayDay.tideEvents
                        .filter { it.type == com.meenavan.tidecast.data.TideEventType.HIGH }
                        .joinToString("  •  ") { ev ->
                            val t = ev.time.format(java.time.format.DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.ENGLISH))
                            String.format(java.util.Locale.US, "%s (%.2fm)", t, ev.heightMeters)
                        }
                        .ifBlank { "No high tide data" }
                    val surfWin = FishingScoreEngine.computeStyleWindows(todayDay)
                    FindFishWidgetProvider.saveSnapshot(
                        context = getApplication(),
                        spotName = spot.name,
                        highTideSummary = "High Tide: $highs",
                        surfWindow = "Best Surf: ${surfWin.surfTimeRange}",
                        surfScore = surfWin.surfScore
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Unable to fetch forecast"
                    )
                }
            }
        }
    }
}
