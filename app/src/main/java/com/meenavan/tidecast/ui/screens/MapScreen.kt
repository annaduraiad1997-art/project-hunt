package com.meenavan.tidecast.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.graphics.drawable.GradientDrawable
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.meenavan.tidecast.data.AppLanguage
import com.meenavan.tidecast.data.FishingSpot
import com.meenavan.tidecast.data.SpotCategory
import com.meenavan.tidecast.domain.FishingScoreEngine
import com.meenavan.tidecast.ui.MainUiState
import com.meenavan.tidecast.ui.components.WindFlowOverlay
import com.meenavan.tidecast.ui.theme.AmberMid
import com.meenavan.tidecast.ui.theme.CoralWarn
import com.meenavan.tidecast.ui.theme.OceanAbyss
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanCard
import com.meenavan.tidecast.ui.theme.OceanCardElevated
import com.meenavan.tidecast.ui.theme.TealGlow
import com.meenavan.tidecast.ui.theme.TextMuted
import com.meenavan.tidecast.ui.theme.TextPrimary
import com.meenavan.tidecast.ui.theme.TextSecondary
import com.meenavan.tidecast.ui.tr
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Locale

/**
 * Free zero-key Esri World Imagery satellite tile source.
 * Uses ArcGIS REST {z}/{y}/{x} order (Y before X).
 */
private val EsriSatelliteTileSource = object : OnlineTileSourceBase(
    "EsriWorldImagery",
    0,
    18,
    256,
    "",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        return baseUrl +
            MapTileIndex.getZoom(pMapTileIndex) + "/" +
            MapTileIndex.getY(pMapTileIndex) + "/" +
            MapTileIndex.getX(pMapTileIndex)
    }
}

@Composable
fun MapScreen(
    state: MainUiState,
    focusSpot: FishingSpot?,
    onFocusConsumed: () -> Unit,
    onSearch: (String) -> Unit,
    onClearSearch: () -> Unit,
    onPreviewCoordinates: (Double, Double, String?) -> Unit,
    onSaveSpot: (String, Double, Double, String, SpotCategory, String) -> Unit,
    onSelectSavedSpot: (FishingSpot) -> Unit,
    onNavigateToOverview: () -> Unit
) {
    val context = LocalContext.current
    val lang = state.language
    val initialLat = state.selectedSpot?.latitude ?: 13.0500
    val initialLon = state.selectedSpot?.longitude ?: 80.2824

    var pinnedPoint by remember { mutableStateOf(GeoPoint(initialLat, initialLon)) }
    var pinnedName by remember {
        mutableStateOf(
            if (lang == AppLanguage.TAMIL) state.selectedSpot?.nameTa ?: ""
            else state.selectedSpot?.name ?: ""
        )
    }
    var searchQuery by remember { mutableStateOf("") }
    var showSaveDialog by remember { mutableStateOf(false) }
    var isSatelliteMode by remember { mutableStateOf(true) } // Default: Satellite view
    var showWindFlow by remember { mutableStateOf(true) } // Default: Animated wind arrows ON
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var isMapDisposed by remember { mutableStateOf(false) }

    // Resolve live wind speed & direction for current hour (or selected day)
    val activeDay = state.forecast?.days?.find { it.date == state.selectedDate }
        ?: state.forecast?.days?.firstOrNull()
    val liveHour = remember(activeDay) {
        val nowHour = LocalDateTime.now().hour
        if (activeDay?.date == LocalDate.now()) {
            activeDay.hourly.minByOrNull { kotlin.math.abs(it.time.hour - nowHour) }
        } else {
            activeDay?.hourly?.find { it.time.hour == 12 } ?: activeDay?.hourly?.firstOrNull()
        }
    }
    val windFromDeg = liveHour?.windDirectionDegrees ?: activeDay?.dominantWindDirectionDeg
    val windSpeedKmh = liveHour?.windSpeedKmh ?: activeDay?.maxWindKmh

    fun refreshMarkers(map: MapView, currentPin: GeoPoint, pinTitle: String, saved: List<FishingSpot>) {
        if (isMapDisposed) return
        runCatching {
            map.overlays.removeAll { it is Marker }

            // Saved fishing location points as golden circular pins
            saved.forEach { spot ->
                val sp = GeoPoint(spot.latitude, spot.longitude)
                val displayLabel = if (lang == AppLanguage.TAMIL) spot.nameTa else spot.name
                val marker = Marker(map).apply {
                    position = sp
                    title = "${spot.category.emoji} $displayLabel"
                    snippet = spot.notes.ifBlank { tr(lang, spot.category.labelTa, spot.category.labelEn) }
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    icon = createPinDrawable(context, AndroidColor.parseColor("#FFD166"), AndroidColor.parseColor("#082433"), 16)
                    setOnMarkerClickListener { m, _ ->
                        pinnedPoint = sp
                        pinnedName = displayLabel
                        runCatching { m.showInfoWindow() }
                        onSelectSavedSpot(spot)
                        true
                    }
                }
                map.overlays.add(marker)
            }

            // Active dropped pin highlighted in bright teal
            val activeMarker = Marker(map).apply {
                position = currentPin
                title = pinTitle.ifBlank { tr(lang, "தேர்ந்தெடுத்த இடம்", "Pinned Spot") }
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                icon = createPinDrawable(context, AndroidColor.parseColor("#16C4C2"), AndroidColor.WHITE, 20)
            }
            map.overlays.add(activeMarker)
            map.invalidate()
        }
    }

    fun moveMapTo(lat: Double, lon: Double, label: String) {
        val gp = GeoPoint(lat, lon)
        pinnedPoint = gp
        pinnedName = label
        mapViewRef?.let { map ->
            map.controller.animateTo(gp, 11.5, 450L)
            refreshMarkers(map, gp, label, state.savedSpots)
        }
    }

    // Switch between Satellite imagery and Street Map dynamically
    LaunchedEffect(isSatelliteMode) {
        mapViewRef?.let { map ->
            map.setTileSource(if (isSatelliteMode) EsriSatelliteTileSource else TileSourceFactory.MAPNIK)
            map.invalidate()
        }
    }

    // Redraw markers whenever saved points change
    LaunchedEffect(state.savedSpots, pinnedPoint, pinnedName, lang) {
        mapViewRef?.let { map ->
            refreshMarkers(map, pinnedPoint, pinnedName, state.savedSpots)
        }
    }

    // Center on a specific spot when requested from the side drawer
    LaunchedEffect(focusSpot) {
        if (focusSpot != null) {
            val label = if (lang == AppLanguage.TAMIL) focusSpot.nameTa else focusSpot.name
            moveMapTo(focusSpot.latitude, focusSpot.longitude, label)
            onFocusConsumed()
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            getLastKnownLocation(context)?.let { (lat, lon) ->
                moveMapTo(lat, lon, tr(lang, "என் இடம்", "My Location"))
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Free Satellite / Street Map via OSMDroid
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(if (isSatelliteMode) EsriSatelliteTileSource else TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(10.0)
                    controller.setCenter(pinnedPoint)

                    val tapOverlay = MapEventsOverlay(object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                            pinnedPoint = p
                            pinnedName = ""
                            refreshMarkers(this@apply, p, "", state.savedSpots)
                            return true
                        }

                        override fun longPressHelper(p: GeoPoint): Boolean {
                            pinnedPoint = p
                            pinnedName = ""
                            showSaveDialog = true
                            refreshMarkers(this@apply, p, "", state.savedSpots)
                            return true
                        }
                    })
                    overlays.add(tapOverlay)
                    refreshMarkers(this, pinnedPoint, pinnedName, state.savedSpots)
                    mapViewRef = this
                }
            }
        )

        // Animated directional wind arrows flowing over the map
        if (showWindFlow && windFromDeg != null && windSpeedKmh != null) {
            WindFlowOverlay(
                windFromDegrees = windFromDeg,
                windSpeedKmh = windSpeedKmh,
                modifier = Modifier.fillMaxSize()
            )
        }

        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner, mapViewRef) {
            val map = mapViewRef
            runCatching { map?.onResume() }
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> runCatching { map?.onResume() }
                    Lifecycle.Event.ON_PAUSE -> runCatching { map?.onPause() }
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                runCatching { map?.onPause() }
            }
        }

        DisposableEffect(Unit) {
            onDispose {
                isMapDisposed = true
                runCatching { mapViewRef?.onDetach() }
                mapViewRef = null
            }
        }

        // Top Search + Saved Chips + Live Wind Direction Pill
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = OceanCard.copy(alpha = 0.94f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OceanBorder, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = TealGlow,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            if (it.isBlank()) onClearSearch()
                        },
                        placeholder = {
                            Text(
                                tr(lang, "கடற்கரை / நகரம் தேடவும்...", "Search beach or city..."),
                                color = TextMuted,
                                fontSize = 13.sp
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            cursorColor = TealGlow
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    if (state.isSearchingPlaces) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(20.dp)
                                .padding(end = 6.dp),
                            color = TealGlow,
                            strokeWidth = 2.dp
                        )
                    } else if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            searchQuery = ""
                            onClearSearch()
                        }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = TextSecondary)
                        }
                    }
                    TextButton(onClick = { onSearch(searchQuery) }) {
                        Text(tr(lang, "தேடு", "Go"), color = TealGlow, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (state.searchResults.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = OceanCard.copy(alpha = 0.98f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, OceanBorder, RoundedCornerShape(14.dp))
                ) {
                    LazyColumn(modifier = Modifier.height((state.searchResults.size * 52).coerceAtMost(210).dp)) {
                        items(state.searchResults) { place ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        searchQuery = place.name
                                        onClearSearch()
                                        moveMapTo(place.latitude, place.longitude, place.name)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(place.name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(place.displayTitle, color = TextMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick chips for saved fishing points
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.savedSpots, key = { it.id }) { spot ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(OceanCardElevated.copy(alpha = 0.92f))
                            .border(1.dp, OceanBorder, RoundedCornerShape(50))
                            .clickable {
                                moveMapTo(
                                    spot.latitude,
                                    spot.longitude,
                                    if (lang == AppLanguage.TAMIL) spot.nameTa else spot.name
                                )
                                onSelectSavedSpot(spot)
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            "${spot.category.emoji} " + if (lang == AppLanguage.TAMIL) spot.nameTa else spot.name,
                            color = TextPrimary,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Live Wind Direction Indicator Pill
            if (windFromDeg != null && windSpeedKmh != null) {
                Spacer(modifier = Modifier.height(8.dp))
                val toDeg = (windFromDeg + 180.0) % 360.0
                val fromText = if (lang == AppLanguage.TAMIL) {
                    FishingScoreEngine.compassDirectionTa(windFromDeg)
                } else {
                    FishingScoreEngine.compassDirectionEn(windFromDeg)
                }
                val toText = if (lang == AppLanguage.TAMIL) {
                    FishingScoreEngine.compassDirectionTa(toDeg)
                } else {
                    FishingScoreEngine.compassDirectionEn(toDeg)
                }
                val windTint = when {
                    windSpeedKmh >= 30.0 -> CoralWarn
                    windSpeedKmh >= 19.0 -> AmberMid
                    else -> TealGlow
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(OceanAbyss.copy(alpha = 0.86f))
                        .border(1.dp, windTint.copy(alpha = 0.65f), RoundedCornerShape(50))
                        .clickable { showWindFlow = !showWindFlow }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Air,
                        contentDescription = null,
                        tint = windTint,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        tr(
                            lang,
                            "%.0f km/h • $fromText → $toText".format(windSpeedKmh),
                            "%.0f km/h • $fromText → $toText".format(windSpeedKmh)
                        ),
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Right-side Map Controls: Satellite Toggle, Wind Flow Toggle, My Location
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 166.dp)
        ) {
            SmallFloatingActionButton(
                onClick = { showWindFlow = !showWindFlow },
                containerColor = if (showWindFlow) TealGlow else OceanCardElevated,
                contentColor = if (showWindFlow) OceanAbyss else TextSecondary,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Air, contentDescription = "Toggle Wind Arrows")
            }

            SmallFloatingActionButton(
                onClick = { isSatelliteMode = !isSatelliteMode },
                containerColor = if (isSatelliteMode) OceanCardElevated else TealGlow,
                contentColor = if (isSatelliteMode) TealGlow else OceanAbyss,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Layers, contentDescription = "Toggle Satellite View")
            }

            FloatingActionButton(
                onClick = {
                    val hasFine = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    val hasCoarse = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasFine || hasCoarse) {
                        getLastKnownLocation(context)?.let { (lat, lon) ->
                            moveMapTo(lat, lon, tr(lang, "என் இடம்", "My Location"))
                        }
                    } else {
                        locationLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                containerColor = OceanCardElevated,
                contentColor = TealGlow,
                shape = CircleShape
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "My Location")
            }
        }

        // Subtle tile attribution badge
        Text(
            text = if (isSatelliteMode) "Imagery: Esri" else "Map: OpenStreetMap",
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 9.sp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, bottom = 152.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black.copy(alpha = 0.45f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )

        // Bottom Pin Action Card
        Card(
            colors = CardDefaults.cardColors(containerColor = OceanCard.copy(alpha = 0.96f)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(14.dp)
                .border(1.dp, OceanBorder, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    pinnedName.ifBlank {
                        tr(
                            lang,
                            "மேப்பில் தட்டி அல்லது அழுத்தி பிடித்து பின் செய்யவும்",
                            "Tap or long-press map to drop a fishing pin"
                        )
                    },
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    String.format(
                        Locale.US,
                        "Lat %.4f, Lon %.4f  •  %s",
                        pinnedPoint.latitude,
                        pinnedPoint.longitude,
                        if (isSatelliteMode) tr(lang, "சாட்டிலைட்", "Satellite") else tr(lang, "மேப்", "Map")
                    ) + "  •  " + tr(lang, "${state.savedSpots.size} இடங்கள்", "${state.savedSpots.size} saved"),
                    color = TextSecondary,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showSaveDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.05f)
                    ) {
                        Icon(
                            Icons.Default.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = TealGlow
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(lang, "சேமி", "Save Pin"), color = TealGlow)
                    }
                    Button(
                        onClick = {
                            onPreviewCoordinates(
                                pinnedPoint.latitude,
                                pinnedPoint.longitude,
                                pinnedName.ifBlank { null }
                            )
                            onNavigateToOverview()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TealGlow, contentColor = OceanAbyss),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Icon(Icons.Default.Waves, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(lang, "டைடு பார்க்க", "Check Tides"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        var nameInput by remember { mutableStateOf(pinnedName) }
        var notesInput by remember { mutableStateOf("") }
        var selectedCategory by remember { mutableStateOf(SpotCategory.BEACH) }

        AlertDialog(
            containerColor = OceanCard,
            onDismissRequest = { showSaveDialog = false },
            title = {
                Text(tr(lang, "ஃபிஷிங் பாயிண்ட் சேமிக்க", "Save Fishing Point"), color = TextPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(tr(lang, "இடத்தின் பெயர்", "Point Name"), color = TextSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = TealGlow,
                            unfocusedBorderColor = OceanBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        tr(lang, "இட வகை:", "Spot Type:"),
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(SpotCategory.entries) { cat ->
                            val active = selectedCategory == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) TealGlow else OceanCardElevated)
                                    .border(1.dp, if (active) TealGlow else OceanBorder, RoundedCornerShape(50))
                                    .clickable { selectedCategory = cat }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    "${cat.emoji} " + tr(lang, cat.labelTa, cat.labelEn),
                                    color = if (active) OceanAbyss else TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text(tr(lang, "குறிப்பு (optional)", "Notes (optional)"), color = TextSecondary) },
                        placeholder = {
                            Text(
                                tr(lang, "எ.கா: காலை 5 மணிக்கு நல்ல மீன் கிடைக்கும்", "e.g. Good catch at dawn"),
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        },
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = TealGlow,
                            unfocusedBorderColor = OceanBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveSpot(
                            nameInput,
                            pinnedPoint.latitude,
                            pinnedPoint.longitude,
                            "Saved",
                            selectedCategory,
                            notesInput
                        )
                        pinnedName = nameInput
                        showSaveDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealGlow, contentColor = OceanAbyss)
                ) {
                    Text(tr(lang, "சேமி", "Save"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(tr(lang, "ரத்து", "Cancel"), color = TextSecondary)
                }
            }
        )
    }
}

private fun createPinDrawable(
    context: Context,
    fillColor: Int,
    strokeColor: Int,
    sizeDp: Int
): GradientDrawable {
    val px = (sizeDp * context.resources.displayMetrics.density).toInt()
    val strokePx = (2.5f * context.resources.displayMetrics.density).toInt()
    return GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setSize(px, px)
        setColor(fillColor)
        setStroke(strokePx, strokeColor)
    }
}

@SuppressLint("MissingPermission")
private fun getLastKnownLocation(context: Context): Pair<Double, Double>? {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
    for (p in providers) {
        val loc = runCatching { lm.getLastKnownLocation(p) }.getOrNull()
        if (loc != null) return loc.latitude to loc.longitude
    }
    return null
}
