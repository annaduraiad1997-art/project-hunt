package com.meenavan.tidecast.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.filled.Share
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
import com.meenavan.tidecast.data.FishingSpot
import com.meenavan.tidecast.data.SpotCategory
import com.meenavan.tidecast.domain.FishingScoreEngine
import com.meenavan.tidecast.ui.MainUiState
import com.meenavan.tidecast.ui.components.WindFlowOverlay
import com.meenavan.tidecast.ui.components.glassPanel
import com.meenavan.tidecast.ui.components.matteDarkGlass
import com.meenavan.tidecast.ui.components.shareFishingSpot
import com.meenavan.tidecast.ui.components.windSpeedColor
import com.meenavan.tidecast.ui.components.windSpeedTierLabel
import com.meenavan.tidecast.ui.theme.MoonGold
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanCard
import com.meenavan.tidecast.ui.theme.OceanCardElevated
import com.meenavan.tidecast.ui.theme.OceanDeep
import com.meenavan.tidecast.ui.theme.TealGlow
import com.meenavan.tidecast.ui.theme.TextMuted
import com.meenavan.tidecast.ui.theme.TextPrimary
import com.meenavan.tidecast.ui.theme.TextSecondary
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.MapTileProviderBasic
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.TilesOverlay
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Locale

private val EsriSatelliteTileSource = object : OnlineTileSourceBase(
    "EsriWorldImagery",
    0,
    18,
    256,
    "",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String =
        baseUrl + MapTileIndex.getZoom(pMapTileIndex) + "/" +
            MapTileIndex.getY(pMapTileIndex) + "/" +
            MapTileIndex.getX(pMapTileIndex)
}

/**
 * Free Esri Reference Places & Boundaries label overlay!
 * Adds city, town, highway, and coastal locality names right on top of the Satellite view.
 */
private val EsriLabelsTileSource = object : OnlineTileSourceBase(
    "EsriWorldLabels",
    0,
    18,
    256,
    "",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String =
        baseUrl + MapTileIndex.getZoom(pMapTileIndex) + "/" +
            MapTileIndex.getY(pMapTileIndex) + "/" +
            MapTileIndex.getX(pMapTileIndex)
}

@Composable
fun MapScreen(
    state: MainUiState,
    focusSpot: FishingSpot?,
    onFocusConsumed: () -> Unit,
    onSearch: (String) -> Unit,
    onClearSearch: () -> Unit,
    onPreviewCoordinates: (Double, Double, String?) -> Unit,
    onSaveSpot: (String, Double, Double, String, SpotCategory, String, String) -> Unit,
    onUpdateSpotLocation: (String, Double, Double) -> Unit,
    onSelectSavedSpot: (FishingSpot) -> Unit,
    onNavigateToOverview: () -> Unit
) {
    val context = LocalContext.current
    val initialLat = state.selectedSpot?.latitude ?: 11.9338
    val initialLon = state.selectedSpot?.longitude ?: 79.8355

    var pinnedPoint by remember { mutableStateOf(GeoPoint(initialLat, initialLon)) }
    var pinnedName by remember { mutableStateOf(state.selectedSpot?.name ?: "Rock Beach, Pondicherry") }
    var editingSavedSpotId by remember { mutableStateOf<String?>(state.selectedSpot?.id?.takeUnless { it.startsWith("temp_") }) }
    var pinMoved by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showSaveDialog by remember { mutableStateOf(false) }
    var isSatelliteMode by remember { mutableStateOf(true) }
    var showWindFlow by remember { mutableStateOf(true) }
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var labelsOverlayRef by remember { mutableStateOf<TilesOverlay?>(null) }
    var isMapDisposed by remember { mutableStateOf(false) }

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

            // Draw draggable, labeled pins for every saved beach spot!
            saved.forEach { spot ->
                val sp = GeoPoint(spot.latitude, spot.longitude)
                val shortLabel = spot.name.substringBefore(",").take(18)
                val marker = Marker(map).apply {
                    position = sp
                    title = "${spot.category.emoji} ${spot.name}"
                    snippet = "Hold & drag to fine-tune beach position"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    isDraggable = true
                    icon = createLabeledPinDrawable(context, shortLabel, AndroidColor.parseColor("#EAB348"), AndroidColor.parseColor("#1A364B"))
                    setOnMarkerClickListener { m, _ ->
                        pinnedPoint = m.position
                        pinnedName = spot.name
                        editingSavedSpotId = spot.id
                        pinMoved = false
                        runCatching { m.showInfoWindow() }
                        onSelectSavedSpot(spot)
                        true
                    }
                    setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                        override fun onMarkerDrag(marker: Marker) {
                            pinnedPoint = marker.position
                        }
                        override fun onMarkerDragEnd(marker: Marker) {
                            pinnedPoint = marker.position
                            pinnedName = spot.name
                            editingSavedSpotId = spot.id
                            pinMoved = true
                        }
                        override fun onMarkerDragStart(marker: Marker) {
                            pinnedName = spot.name
                            editingSavedSpotId = spot.id
                        }
                    })
                }
                map.overlays.add(marker)
            }

            val activeMarker = Marker(map).apply {
                position = currentPin
                title = pinTitle.ifBlank { "Selected Pin" }
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                isDraggable = true
                icon = createLabeledPinDrawable(
                    context,
                    pinTitle.substringBefore(",").take(16).ifBlank { "Pin" },
                    AndroidColor.parseColor("#0E7490"),
                    AndroidColor.WHITE
                )
                setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                    override fun onMarkerDrag(marker: Marker) { pinnedPoint = marker.position }
                    override fun onMarkerDragEnd(marker: Marker) {
                        pinnedPoint = marker.position
                        pinMoved = editingSavedSpotId != null
                    }
                    override fun onMarkerDragStart(marker: Marker) {}
                })
            }
            map.overlays.add(activeMarker)
            map.invalidate()
        }
    }

    fun moveMapTo(lat: Double, lon: Double, label: String, zoom: Double = 12.2) {
        val gp = GeoPoint(lat, lon)
        pinnedPoint = gp
        pinnedName = label
        mapViewRef?.let { map ->
            runCatching {
                map.controller.animateTo(gp, zoom, 450L)
                refreshMarkers(map, gp, label, state.savedSpots)
            }
        }
    }

    // Switch Satellite (+ Esri Labels overlay) vs Street Map cleanly
    LaunchedEffect(isSatelliteMode) {
        val map = mapViewRef ?: return@LaunchedEffect
        runCatching {
            map.setTileSource(if (isSatelliteMode) EsriSatelliteTileSource else TileSourceFactory.MAPNIK)
            labelsOverlayRef?.isEnabled = isSatelliteMode
            map.invalidate()
        }
    }

    LaunchedEffect(state.savedSpots, pinnedPoint, pinnedName) {
        mapViewRef?.let { map ->
            refreshMarkers(map, pinnedPoint, pinnedName, state.savedSpots)
        }
    }

    LaunchedEffect(focusSpot) {
        if (focusSpot != null) {
            moveMapTo(focusSpot.latitude, focusSpot.longitude, focusSpot.name, 13.0)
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
                moveMapTo(lat, lon, "My Location", 13.0)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(if (isSatelliteMode) EsriSatelliteTileSource else TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    isTilesScaledToDpi = true
                    minZoomLevel = 3.0
                    maxZoomLevel = 19.0
                    setBuiltInZoomControls(false)
                    controller.setZoom(11.5)
                    controller.setCenter(pinnedPoint)

                    // Add free Esri Reference Labels overlay for cities, towns & coastal localities
                    val labelProvider = MapTileProviderBasic(ctx.applicationContext, EsriLabelsTileSource)
                    val labelOverlay = TilesOverlay(labelProvider, ctx).apply {
                        loadingBackgroundColor = AndroidColor.TRANSPARENT
                        loadingLineColor = AndroidColor.TRANSPARENT
                        isEnabled = isSatelliteMode
                    }
                    overlays.add(labelOverlay)
                    labelsOverlayRef = labelOverlay

                    val tapOverlay = MapEventsOverlay(object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                            pinnedPoint = p
                            // If a saved spot is active, allow instant repositioning via "Move Pin Here"!
                            pinMoved = editingSavedSpotId != null
                            if (editingSavedSpotId == null) pinnedName = ""
                            refreshMarkers(this@apply, p, pinnedName, state.savedSpots)
                            return true
                        }

                        override fun longPressHelper(p: GeoPoint): Boolean {
                            pinnedPoint = p
                            pinnedName = ""
                            editingSavedSpotId = null
                            pinMoved = false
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

        // Color-coded animated Wind Flow Arrows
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

        // Top Search Bar + Beach Quick Chips + Wind Color Legend (clears floating top header pill!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 12.dp, end = 12.dp, top = 68.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassPanel(cornerRadius = 24.dp, alpha = 0.86f, elevation = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = TealGlow, modifier = Modifier.padding(start = 6.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            if (it.length >= 2) onSearch(it) else if (it.isBlank()) onClearSearch()
                        },
                        placeholder = { Text("Search Kalapet, Auroville, beach...", color = TextMuted, fontSize = 13.sp) },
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
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = TealGlow, strokeWidth = 2.dp)
                    } else if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            searchQuery = ""
                            onClearSearch()
                        }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = TextSecondary)
                        }
                    }
                    TextButton(onClick = { onSearch(searchQuery) }) {
                        Text("Find", color = TealGlow, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            if (state.searchResults.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = OceanCard),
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
                                        moveMapTo(place.latitude, place.longitude, place.name, 13.0)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(place.name, color = OceanDeep, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(place.displayTitle, color = TextMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Pondicherry -> Cuddalore beach chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.savedSpots, key = { it.id }) { spot ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(OceanDeep.copy(alpha = 0.90f))
                            .border(1.dp, MoonGold.copy(alpha = 0.7f), RoundedCornerShape(50))
                            .clickable {
                                moveMapTo(spot.latitude, spot.longitude, spot.name, 13.0)
                                onSelectSavedSpot(spot)
                            }
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        Text("${spot.category.emoji} ${spot.name.substringBefore(",")}", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Live Wind Direction + Color-Scale Legend Pill
            if (windFromDeg != null && windSpeedKmh != null) {
                Spacer(modifier = Modifier.height(8.dp))
                val toDeg = (windFromDeg + 180.0) % 360.0
                val fromText = FishingScoreEngine.compassDirectionEn(windFromDeg)
                val toText = FishingScoreEngine.compassDirectionEn(toDeg)
                val windTint = windSpeedColor(windSpeedKmh)
                val tier = windSpeedTierLabel(windSpeedKmh, false)

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(OceanDeep.copy(alpha = 0.88f))
                        .border(1.dp, windTint, RoundedCornerShape(14.dp))
                        .clickable { showWindFlow = !showWindFlow }
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Air, contentDescription = null, tint = windTint, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            String.format(Locale.US, "%.0f km/h • $tier • $fromText → $toText", windSpeedKmh),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        LegendDot(Color(0xFF22D3EE), "Light")
                        LegendDot(Color(0xFFFACC15), "Normal")
                        LegendDot(Color(0xFFFB923C), "High")
                        LegendDot(Color(0xFFEF4444), "Heavy")
                    }
                }
            }
        }

        // Right-side Map Controls (above bottom glass pin card & floating dock)
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 238.dp)
        ) {
            SmallFloatingActionButton(
                onClick = { showWindFlow = !showWindFlow },
                containerColor = if (showWindFlow) TealGlow else OceanCard,
                contentColor = if (showWindFlow) Color.White else TextSecondary,
                shape = CircleShape
            ) { Icon(Icons.Default.Air, contentDescription = "Toggle Wind Arrows") }

            SmallFloatingActionButton(
                onClick = { isSatelliteMode = !isSatelliteMode },
                containerColor = if (isSatelliteMode) OceanDeep else TealGlow,
                contentColor = Color.White,
                shape = CircleShape
            ) { Icon(Icons.Default.Layers, contentDescription = "Toggle Satellite View") }

            FloatingActionButton(
                onClick = {
                    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (hasFine || hasCoarse) {
                        getLastKnownLocation(context)?.let { (lat, lon) -> moveMapTo(lat, lon, "My Location", 13.0) }
                    } else {
                        locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    }
                },
                containerColor = OceanCard,
                contentColor = TealGlow,
                shape = CircleShape
            ) { Icon(Icons.Default.MyLocation, contentDescription = "My Location") }
        }

        // Bottom Frosted Glass Pin Card (sits cleanly above Floating Glass Bottom Dock!)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 84.dp)
                .glassPanel(cornerRadius = 28.dp, alpha = 0.88f, elevation = 12.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        pinnedName.ifBlank { "Tap or hold-drag pin right onto the beach" },
                        color = OceanDeep,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Text(
                        String.format(
                            Locale.US,
                            "%.4f, %.4f • %s • %d saved",
                            pinnedPoint.latitude,
                            pinnedPoint.longitude,
                            if (isSatelliteMode) "Satellite" else "Street",
                            state.savedSpots.size
                        ),
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
                IconButton(onClick = {
                    shareFishingSpot(
                        context,
                        FishingSpot(
                            id = "share",
                            name = pinnedName.ifBlank { "Pinned Fishing Spot" },
                            latitude = pinnedPoint.latitude,
                            longitude = pinnedPoint.longitude
                        )
                    )
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Share Pin", tint = TealGlow)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (pinMoved && editingSavedSpotId != null) {
                    Button(
                        onClick = {
                            editingSavedSpotId?.let { id ->
                                onUpdateSpotLocation(id, pinnedPoint.latitude, pinnedPoint.longitude)
                            }
                            pinMoved = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MoonGold, contentColor = Color.White),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1.15f)
                    ) {
                        Text("Move Pin Here", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(
                        onClick = { showSaveDialog = true },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp), tint = TealGlow)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Save Pin", color = TealGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = {
                        onPreviewCoordinates(pinnedPoint.latitude, pinnedPoint.longitude, pinnedName.ifBlank { null })
                        onNavigateToOverview()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OceanDeep, contentColor = Color.White),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1.15f)
                ) {
                    Icon(Icons.Default.Waves, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Check Tides", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showSaveDialog) {
        var nameInput by remember { mutableStateOf(pinnedName) }
        var fishInput by remember { mutableStateOf("") }
        var notesInput by remember { mutableStateOf("") }
        var selectedCategory by remember { mutableStateOf(SpotCategory.BEACH) }

        AlertDialog(
            containerColor = OceanCard,
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Fishing Point", color = OceanDeep, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Spot / Beach Name", color = TextSecondary) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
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
                                    "${cat.emoji} ${cat.labelEn}",
                                    color = if (active) Color.White else TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = fishInput,
                        onValueChange = { fishInput = it },
                        label = { Text("Fish Caught (optional)", color = TextSecondary) },
                        placeholder = { Text("e.g. Seer, Pomfret, GT", color = TextMuted, fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Notes / Bait (optional)", color = TextSecondary) },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveSpot(nameInput, pinnedPoint.latitude, pinnedPoint.longitude, "Saved", selectedCategory, notesInput, fishInput)
                        pinnedName = nameInput
                        showSaveDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealGlow, contentColor = Color.White)
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(3.dp))
        Text(label, color = Color(0xFFE0F2FE), fontSize = 9.5.sp, fontWeight = FontWeight.Medium)
    }
}

/**
 * Draws a crisp colored map dot with a high-contrast dark label pill right underneath
 * so Pondicherry -> Cuddalore beach names are unmistakably readable over Satellite imagery.
 */
private fun createLabeledPinDrawable(
    context: Context,
    label: String,
    fillColor: Int,
    strokeColor: Int
): BitmapDrawable {
    val d = context.resources.displayMetrics.density
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        textSize = 10.5f * d
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
    }
    val textW = textPaint.measureText(label)
    val pillW = (textW + 12f * d).coerceAtLeast(24f * d)
    val pillH = 16f * d
    val dotR = 7f * d
    val totalW = pillW.coerceAtLeast(dotR * 3f).toInt() + 4
    val totalH = (dotR * 2f + 4f * d + pillH).toInt() + 4

    val bmp = Bitmap.createBitmap(totalW, totalH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val cx = totalW / 2f
    val cy = dotR + 2f

    // Dot
    val fillP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor }
    val strokeP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = strokeColor
        style = Paint.Style.STROKE
        strokeWidth = 2.2f * d
    }
    canvas.drawCircle(cx, cy, dotR, fillP)
    canvas.drawCircle(cx, cy, dotR, strokeP)

    // Label pill right below dot
    val pillTop = cy + dotR + 2f * d
    val rect = RectF(cx - pillW / 2f, pillTop, cx + pillW / 2f, pillTop + pillH)
    val bgP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.argb(215, 11, 53, 83) }
    canvas.drawRoundRect(rect, 6f * d, 6f * d, bgP)
    val textY = pillTop + pillH * 0.72f
    canvas.drawText(label, cx, textY, textPaint)

    return BitmapDrawable(context.resources, bmp)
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
