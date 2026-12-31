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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.meenavan.tidecast.ui.components.macGlassDock
import com.meenavan.tidecast.ui.components.shareFishingSpot
import com.meenavan.tidecast.ui.components.windSpeedColor
import com.meenavan.tidecast.ui.components.windSpeedTierLabel
import com.meenavan.tidecast.ui.theme.GoldBright
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanCardElevated
import com.meenavan.tidecast.ui.theme.OceanCardStrong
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

/**
 * Clean, professional Google-Maps-style Satellite Map:
 * - NO persistent search bar on map (uses unified top header Search icon)
 * - Opening Map shows full-screen satellite view with NO bottom card obstructing view
 * - Normal tap simply dismisses popups — NEVER drops pins or triggers Share!
 * - Long-press on empty map drops a pin & opens frosted action card (Add Location / Share / Check Tides / X Close)
 * - Long-press / hold a yellow saved beach pin opens action card (Move Pin Here / Share / Check Tides / X Close)
 */
@Composable
fun MapScreen(
    state: MainUiState,
    focusSpot: FishingSpot?,
    onFocusConsumed: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onSearch: (String) -> Unit,
    @Suppress("UNUSED_PARAMETER") onClearSearch: () -> Unit,
    onPreviewCoordinates: (Double, Double, String?) -> Unit,
    onSaveSpot: (String, Double, Double, String, SpotCategory, String, String) -> Unit,
    onUpdateSpotLocation: (String, Double, Double) -> Unit,
    onSelectSavedSpot: (FishingSpot) -> Unit,
    onNavigateToOverview: () -> Unit
) {
    val context = LocalContext.current
    val initialLat = state.selectedSpot?.latitude ?: 11.9338
    val initialLon = state.selectedSpot?.longitude ?: 79.8350

    // Action card is HIDDEN by default for a spotless full-screen map experience!
    var showPinCard by remember { mutableStateOf(false) }
    var tempPinPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var actionSpot by remember { mutableStateOf<FishingSpot?>(null) }
    var actionPoint by remember { mutableStateOf(GeoPoint(initialLat, initialLon)) }
    var pinMoved by remember { mutableStateOf(false) }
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

    fun closeActionCard(map: MapView? = mapViewRef) {
        showPinCard = false
        tempPinPoint = null
        pinMoved = false
        actionSpot = null
        map?.let { m ->
            runCatching {
                m.overlays.filterIsInstance<Marker>().forEach { it.closeInfoWindow() }
                m.invalidate()
            }
        }
    }

    fun refreshMarkers(map: MapView, saved: List<FishingSpot>, tempPin: GeoPoint?) {
        if (isMapDisposed) return
        runCatching {
            map.overlays.removeAll { it is Marker }

            // Yellow shoreline beach pins (Tap = label only • Hold/Drag = open Share/Move/Check Tides + X Close!)
            saved.forEach { spot ->
                val sp = GeoPoint(spot.latitude, spot.longitude)
                val shortLabel = spot.name.substringBefore(",").take(18)
                val marker = Marker(map).apply {
                    position = sp
                    title = "${spot.category.emoji} ${spot.name}"
                    snippet = "Hold pin to Share or Move"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    isDraggable = true
                    icon = createLabeledPinDrawable(
                        context,
                        shortLabel,
                        AndroidColor.parseColor("#F5B041"),
                        AndroidColor.parseColor("#14283D")
                    )
                    // Normal tap: just shows crisp label tooltip — does NOT open Share!
                    setOnMarkerClickListener { m, _ ->
                        runCatching { m.showInfoWindow() }
                        true
                    }
                    // Long-press hold / drag: opens professional frosted action card with Share / Move / X!
                    setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                        override fun onMarkerDragStart(m: Marker) {
                            tempPinPoint = null
                            actionSpot = spot
                            actionPoint = m.position
                            pinMoved = false
                            showPinCard = true
                        }
                        override fun onMarkerDrag(m: Marker) {
                            actionPoint = m.position
                            pinMoved = true
                        }
                        override fun onMarkerDragEnd(m: Marker) {
                            actionSpot = spot
                            actionPoint = m.position
                            pinMoved = true
                            showPinCard = true
                        }
                    })
                }
                map.overlays.add(marker)
            }

            // Show temporary pin ONLY when user deliberately long-presses the map to Add Location!
            if (tempPin != null) {
                val tempMarker = Marker(map).apply {
                    position = tempPin
                    title = "New Pin"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    isDraggable = true
                    icon = createLabeledPinDrawable(
                        context,
                        "New Pin",
                        AndroidColor.parseColor("#0F766E"),
                        AndroidColor.WHITE
                    )
                    setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                        override fun onMarkerDragStart(m: Marker) {}
                        override fun onMarkerDrag(m: Marker) { actionPoint = m.position }
                        override fun onMarkerDragEnd(m: Marker) {
                            tempPinPoint = m.position
                            actionPoint = m.position
                        }
                    })
                }
                map.overlays.add(tempMarker)
            }

            map.invalidate()
        }
    }

    fun moveMapTo(lat: Double, lon: Double, zoom: Double = 13.0) {
        val gp = GeoPoint(lat, lon)
        mapViewRef?.let { map ->
            runCatching { map.controller.animateTo(gp, zoom, 450L) }
        }
    }

    LaunchedEffect(isSatelliteMode) {
        val map = mapViewRef ?: return@LaunchedEffect
        runCatching {
            map.setTileSource(if (isSatelliteMode) EsriSatelliteTileSource else TileSourceFactory.MAPNIK)
            labelsOverlayRef?.isEnabled = isSatelliteMode
            map.invalidate()
        }
    }

    LaunchedEffect(state.savedSpots, tempPinPoint) {
        mapViewRef?.let { map ->
            refreshMarkers(map, state.savedSpots, tempPinPoint)
        }
    }

    LaunchedEffect(focusSpot) {
        if (focusSpot != null) {
            moveMapTo(focusSpot.latitude, focusSpot.longitude, 13.4)
            onFocusConsumed()
        }
    }

    // Also center smoothly whenever user picks a searched location from the top header Search dialog!
    LaunchedEffect(state.selectedSpot?.id) {
        state.selectedSpot?.let { s ->
            moveMapTo(s.latitude, s.longitude, 12.8)
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            getLastKnownLocation(context)?.let { (lat, lon) ->
                moveMapTo(lat, lon, 14.0)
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
                    controller.setZoom(11.6)
                    controller.setCenter(GeoPoint(initialLat, initialLon))

                    val labelProvider = MapTileProviderBasic(ctx.applicationContext, EsriLabelsTileSource)
                    val labelOverlay = TilesOverlay(labelProvider, ctx).apply {
                        loadingBackgroundColor = AndroidColor.TRANSPARENT
                        loadingLineColor = AndroidColor.TRANSPARENT
                        isEnabled = isSatelliteMode
                    }
                    overlays.add(labelOverlay)
                    labelsOverlayRef = labelOverlay

                    val tapOverlay = MapEventsOverlay(object : MapEventsReceiver {
                        // Normal tap: NEVER adds a pin or triggers Share — just closes open tooltips/cards!
                        override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                            closeActionCard(this@apply)
                            refreshMarkers(this@apply, state.savedSpots, null)
                            return true
                        }

                        // Long-press on zoomed spot: drops pin and opens frosted card with Add Location / Share / Check Tides / X
                        override fun longPressHelper(p: GeoPoint): Boolean {
                            tempPinPoint = p
                            actionSpot = null
                            actionPoint = p
                            pinMoved = false
                            showPinCard = true
                            refreshMarkers(this@apply, state.savedSpots, p)
                            return true
                        }
                    })
                    overlays.add(tapOverlay)
                    refreshMarkers(this, state.savedSpots, null)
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

        // Minimal top-left Wind Direction + Color Scale Pill (NO cluttering search bar!)
        if (windFromDeg != null && windSpeedKmh != null) {
            val toDeg = (windFromDeg + 180.0) % 360.0
            val fromText = FishingScoreEngine.compassDirectionEn(windFromDeg)
            val toText = FishingScoreEngine.compassDirectionEn(toDeg)
            val windTint = windSpeedColor(windSpeedKmh)
            val tier = windSpeedTierLabel(windSpeedKmh, false)

            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(start = 12.dp, top = 70.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xDD14283D))
                    .border(1.dp, windTint, RoundedCornerShape(16.dp))
                    .clickable { showWindFlow = !showWindFlow }
                    .padding(horizontal = 11.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Air, contentDescription = null, tint = windTint, modifier = Modifier.size(15.dp))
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

        // Right-side Map Controls (cleanly clear bottom dock & rise gracefully when action card is open)
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = if (showPinCard) 232.dp else 94.dp)
        ) {
            SmallFloatingActionButton(
                onClick = { showWindFlow = !showWindFlow },
                containerColor = if (showWindFlow) OceanDeep else OceanCardStrong,
                contentColor = if (showWindFlow) GoldBright else TextSecondary,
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
                        getLastKnownLocation(context)?.let { (lat, lon) -> moveMapTo(lat, lon, 14.0) }
                    } else {
                        locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    }
                },
                containerColor = OceanCardStrong,
                contentColor = OceanDeep,
                shape = CircleShape
            ) { Icon(Icons.Default.MyLocation, contentDescription = "My Location") }
        }

        // Google-Maps-Style Action Card — ONLY appears when long-pressing map or holding a yellow beach pin!
        AnimatedVisibility(
            visible = showPinCard,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 12.dp, end = 12.dp, bottom = 80.dp)
        ) {
            val titleText = actionSpot?.name ?: "Pinned Location"
            val isSavedSpot = actionSpot != null

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .macGlassDock(cornerRadius = 26.dp, elevation = 18.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(titleText, color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp)
                        Text(
                            String.format(Locale.US, "%.5f, %.5f", actionPoint.latitude, actionPoint.longitude),
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    // Google Maps-style Share button
                    IconButton(
                        onClick = {
                            shareFishingSpot(
                                context,
                                actionSpot?.copy(latitude = actionPoint.latitude, longitude = actionPoint.longitude)
                                    ?: FishingSpot(
                                        id = "share",
                                        name = "Pinned Fishing Spot",
                                        latitude = actionPoint.latitude,
                                        longitude = actionPoint.longitude
                                    )
                            )
                        },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(OceanDeep.copy(alpha = 0.14f))
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share Location", tint = OceanDeep, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    // Crisp X Close / Cancel button!
                    IconButton(
                        onClick = {
                            closeActionCard()
                            mapViewRef?.let { refreshMarkers(it, state.savedSpots, null) }
                        },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDC2626).copy(alpha = 0.14f))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel", tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isSavedSpot && pinMoved) {
                        Button(
                            onClick = {
                                actionSpot?.let { s ->
                                    onUpdateSpotLocation(s.id, actionPoint.latitude, actionPoint.longitude)
                                }
                                closeActionCard()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OceanDeep, contentColor = Color.White),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Move Pin Here", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else if (!isSavedSpot) {
                        OutlinedButton(
                            onClick = { showSaveDialog = true },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp), tint = OceanDeep)
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Add Location", color = OceanDeep, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = {
                            val spot = actionSpot
                            if (spot != null) {
                                onSelectSavedSpot(spot)
                            } else {
                                onPreviewCoordinates(actionPoint.latitude, actionPoint.longitude, null)
                            }
                            closeActionCard()
                            onNavigateToOverview()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TealGlow, contentColor = Color.White),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Waves, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Check Tides", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        var nameInput by remember { mutableStateOf("") }
        var fishInput by remember { mutableStateOf("") }
        var notesInput by remember { mutableStateOf("") }
        var selectedCategory by remember { mutableStateOf(SpotCategory.BEACH) }

        AlertDialog(
            containerColor = OceanCardStrong,
            shape = RoundedCornerShape(28.dp),
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Add Fishing Location", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Beach / Spot Name", color = TextSecondary) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(SpotCategory.entries) { cat ->
                            val active = selectedCategory == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) OceanDeep else OceanCardElevated)
                                    .border(1.dp, if (active) OceanDeep else OceanBorder, RoundedCornerShape(50))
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
                        placeholder = { Text("e.g. GT, Seer, Pomfret", color = TextMuted, fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Notes / Bait (optional)", color = TextSecondary) },
                        maxLines = 2,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveSpot(
                            nameInput,
                            actionPoint.latitude,
                            actionPoint.longitude,
                            "Tamil Nadu",
                            selectedCategory,
                            notesInput,
                            fishInput
                        )
                        showSaveDialog = false
                        closeActionCard()
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = OceanDeep, contentColor = Color.White)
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
        Text(label, color = Color(0xFFFFF8E1), fontSize = 9.5.sp, fontWeight = FontWeight.Medium)
    }
}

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

    val fillP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor }
    val strokeP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = strokeColor
        style = Paint.Style.STROKE
        strokeWidth = 2.2f * d
    }
    canvas.drawCircle(cx, cy, dotR, fillP)
    canvas.drawCircle(cx, cy, dotR, strokeP)

    val pillTop = cy + dotR + 2f * d
    val rect = RectF(cx - pillW / 2f, pillTop, cx + pillW / 2f, pillTop + pillH)
    val bgP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.argb(220, 20, 40, 61) } // Navy pill
    canvas.drawRoundRect(rect, 6f * d, 6f * d, bgP)
    canvas.drawText(label, cx, pillTop + pillH * 0.72f, textPaint)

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
