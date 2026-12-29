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
import com.meenavan.tidecast.data.SpotCategory
import com.meenavan.tidecast.data.SpotForecastResult
import com.meenavan.tidecast.data.SpotsRepository
import com.meenavan.tidecast.domain.FishingScoreEngine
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
    val gearItems: List<GearItem> = emptyList()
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

        _uiState.update {
            it.copy(
                language = lang,
                savedSpots = spots,
                selectedSpot = initialSpot,
                gearItems = gear
            )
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
        notes: String = ""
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
            notes = notes.trim()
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

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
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
        if (query.trim().length < 2) {
            _uiState.update { it.copy(searchResults = emptyList(), searchError = null) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSearchingPlaces = true, searchError = null) }
            runCatching { api.searchPlaces(query) }
                .onSuccess { results ->
                    _uiState.update { it.copy(isSearchingPlaces = false, searchResults = results) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSearchingPlaces = false,
                            searchResults = emptyList(),
                            searchError = err.message ?: "Search failed"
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
