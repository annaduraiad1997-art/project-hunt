package com.meenavan.tidecast

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.meenavan.tidecast.audio.OceanSoundPlayer
import com.meenavan.tidecast.data.FishingSpot
import com.meenavan.tidecast.ui.MainViewModel
import com.meenavan.tidecast.ui.components.GlassBackdrop
import com.meenavan.tidecast.ui.components.SavedSpotsSheet
import com.meenavan.tidecast.ui.components.SideDrawerContent
import com.meenavan.tidecast.ui.components.glassPanel
import com.meenavan.tidecast.ui.components.macGlassDock
import com.meenavan.tidecast.ui.components.matteDarkGlass
import com.meenavan.tidecast.ui.screens.BestTimeScreen
import com.meenavan.tidecast.ui.screens.GearScreen
import com.meenavan.tidecast.ui.screens.MapScreen
import com.meenavan.tidecast.ui.screens.MoonCalendarScreen
import com.meenavan.tidecast.ui.screens.OverviewScreen
import com.meenavan.tidecast.ui.screens.WindScreen
import com.meenavan.tidecast.ui.theme.GoldBright
import com.meenavan.tidecast.ui.theme.HeaderOnDark
import com.meenavan.tidecast.ui.theme.HeaderOnDarkMuted
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanCardStrong
import com.meenavan.tidecast.ui.theme.OceanDeep
import com.meenavan.tidecast.ui.theme.TealGlow
import com.meenavan.tidecast.ui.theme.TextMuted
import com.meenavan.tidecast.ui.theme.TextSecondary
import com.meenavan.tidecast.ui.theme.TideCastTheme
import kotlinx.coroutines.launch

private enum class AppTab(val label: String, val icon: ImageVector) {
    TIDES("Tides", Icons.Default.Waves),
    MAP("Map", Icons.Default.Map),
    WIND("Wind", Icons.Default.Air),
    MOON("Moon", Icons.Default.CalendarMonth),
    GEAR("Gear", Icons.Default.Checklist),
    BEST_TIME("Best", Icons.Default.Phishing)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TideCastTheme {
                FindFishRoot()
            }
        }
    }
}

@Composable
private fun FindFishRoot(vm: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val state by vm.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val oceanPlayer = remember { OceanSoundPlayer() }

    var activeTab by remember { mutableStateOf(AppTab.TIDES) }
    var showSpotsSheet by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var mapFocusSpot by remember { mutableStateOf<FishingSpot?>(null) }

    val spotTitle = state.selectedSpot?.name ?: "Select Spot"

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, state.oceanSoundEnabled) {
        if (state.oceanSoundEnabled) oceanPlayer.start() else oceanPlayer.stop()
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> if (state.oceanSoundEnabled) oceanPlayer.start()
                Lifecycle.Event.ON_PAUSE -> oceanPlayer.stop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            oceanPlayer.stop()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(vm.exportBackupJson().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                scope.launch { snackbarHostState.showSnackbar("Backup saved! You can import it on any phone.") }
            }.onFailure {
                scope.launch { snackbarHostState.showSnackbar("Failed to save backup file.") }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.onSuccess { raw ->
                if (raw != null) vm.importBackupJson(raw)
            }.onFailure {
                scope.launch { snackbarHostState.showSnackbar("Could not read backup file.") }
            }
        }
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        vm.setDailyAlertEnabled(granted)
    }

    val gpsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val ok = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (ok) {
            getDeviceLocation(context)?.let { (lat, lon) ->
                vm.previewCoordinates(lat, lon, "My Current Location")
                activeTab = AppTab.TIDES
                scope.launch { snackbarHostState.showSnackbar("Pinned your live location! Loading tides...") }
            }
        }
    }

    LaunchedEffect(state.statusBanner) {
        val msg = state.statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusBanner()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        scrimColor = Color(0x660D2233),
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            SideDrawerContent(
                spots = state.savedSpots,
                selectedSpotId = state.selectedSpot?.id,
                activeTabIndex = activeTab.ordinal,
                dailyAlertEnabled = state.dailyAlertEnabled,
                lang = state.language,
                onClose = { scope.launch { drawerState.close() } },
                onSelectTab = { idx ->
                    activeTab = AppTab.entries[idx]
                    scope.launch { drawerState.close() }
                },
                onSelectSpot = { spot ->
                    vm.selectSpot(spot)
                    activeTab = AppTab.TIDES
                    scope.launch { drawerState.close() }
                },
                onLocateOnMap = { spot ->
                    mapFocusSpot = spot
                    vm.selectSpot(spot)
                    activeTab = AppTab.MAP
                    scope.launch { drawerState.close() }
                },
                onUpdateSpotNotes = vm::updateSpotNotes,
                onDeleteSpot = vm::deleteSpot,
                onToggleDailyAlert = { enable ->
                    if (enable && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                        if (ok) vm.setDailyAlertEnabled(true) else notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        vm.setDailyAlertEnabled(enable)
                    }
                },
                onExportBackup = {
                    scope.launch { drawerState.close() }
                    exportLauncher.launch("FindFish-backup.json")
                },
                onImportBackup = {
                    scope.launch { drawerState.close() }
                    importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                }
            )
        }
    ) {
        GlassBackdrop {
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = 86.dp)
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    // Main content area sits behind floating glass header & floating bottom bubble dock
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                top = if (activeTab == AppTab.MAP) 0.dp else 72.dp
                            )
                    ) {
                        when (activeTab) {
                            AppTab.TIDES -> OverviewScreen(
                                state = state,
                                onSelectDate = vm::selectDate,
                                onOpenMap = { activeTab = AppTab.MAP },
                                onOpenBestTime = { activeTab = AppTab.BEST_TIME },
                                onRetry = vm::refresh
                            )

                            AppTab.MAP -> MapScreen(
                                state = state,
                                focusSpot = mapFocusSpot,
                                onFocusConsumed = { mapFocusSpot = null },
                                onSearch = vm::searchPlaces,
                                onClearSearch = vm::clearSearchResults,
                                onPreviewCoordinates = vm::previewCoordinates,
                                onSaveSpot = vm::saveSpot,
                                onUpdateSpotLocation = vm::updateSpotLocation,
                                onSelectSavedSpot = vm::selectSpot,
                                onNavigateToOverview = { activeTab = AppTab.TIDES }
                            )

                            AppTab.WIND -> WindScreen(
                                state = state,
                                onSelectDate = vm::selectDate
                            )

                            AppTab.MOON -> MoonCalendarScreen(
                                state = state,
                                onSelectDate = vm::selectDate,
                                onChangeMonth = vm::changeCalendarMonth
                            )

                            AppTab.GEAR -> GearScreen(
                                state = state,
                                onToggleItem = vm::toggleGearItem,
                                onAddItem = vm::addGearItem,
                                onDeleteItem = vm::deleteGearItem,
                                onResetChecklist = vm::resetGearChecklist,
                                onAddReelSetup = vm::addReelSetup,
                                onDeleteReelSetup = vm::deleteReelSetup
                            )

                            AppTab.BEST_TIME -> BestTimeScreen(
                                state = state,
                                onInspectDay = { date ->
                                    vm.selectDate(date)
                                    activeTab = AppTab.TIDES
                                }
                            )
                        }
                    }

                    // Floating Apple Matte-Glass Top Header Pill
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .matteDarkGlass(cornerRadius = 28.dp, elevation = 10.dp)
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Open Menu", tint = GoldBright, modifier = Modifier.size(20.dp))
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showSpotsSheet = true }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(
                                    "Find Fish • ${activeTab.label}",
                                    color = HeaderOnDarkMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    spotTitle,
                                    color = HeaderOnDark,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                if (fine || coarse) {
                                    val loc = getDeviceLocation(context)
                                    if (loc != null) {
                                        vm.previewCoordinates(loc.first, loc.second, "My Current Location")
                                        activeTab = AppTab.TIDES
                                        scope.launch { snackbarHostState.showSnackbar("Pinned your live location! Loading tides...") }
                                    } else {
                                        scope.launch { snackbarHostState.showSnackbar("Turn on GPS to pin current location.") }
                                    }
                                } else {
                                    gpsLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = "Pin Current Location", tint = HeaderOnDark, modifier = Modifier.size(18.dp))
                        }

                        IconButton(
                            onClick = { showSearchDialog = true },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Search Beach", tint = GoldBright, modifier = Modifier.size(19.dp))
                        }

                        IconButton(
                            onClick = { vm.toggleOceanSound() },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                if (state.oceanSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                contentDescription = "Ocean Sound",
                                tint = if (state.oceanSoundEnabled) GoldBright else HeaderOnDarkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { vm.refresh() },
                            modifier = Modifier.size(34.dp)
                        ) {
                            if (state.isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(15.dp), color = GoldBright, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = HeaderOnDark, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Lower macOS-style Floating Translucent Glass Bubble Dock!
                    FloatingGlassBottomDock(
                        activeTab = activeTab,
                        onSelectTab = { activeTab = it },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }

    // Instant Search Beach / Locality Dialog
    if (showSearchDialog) {
        var query by remember { mutableStateOf("") }
        AlertDialog(
            containerColor = OceanCardStrong,
            shape = RoundedCornerShape(28.dp),
            onDismissRequest = {
                vm.clearSearchResults()
                showSearchDialog = false
            },
            title = { Text("Search Beach or Area", color = OceanDeep, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = {
                            query = it
                            vm.searchPlaces(it)
                        },
                        placeholder = { Text("Pondicherry, Kalapet, Auroville, Cuddalore...", fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    val listToShow = if (query.length >= 2) {
                        state.searchResults
                    } else {
                        state.savedSpots.map {
                            com.meenavan.tidecast.data.GeocodingPlace(
                                name = it.name,
                                admin1 = it.region,
                                country = "Saved Spot",
                                latitude = it.latitude,
                                longitude = it.longitude
                            )
                        }
                    }
                    if (state.isSearchingPlaces) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TealGlow, strokeWidth = 2.dp)
                    }
                    LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                        items(listToShow) { place ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val pickedSpot = state.savedSpots.find {
                                            it.name.equals(place.name, ignoreCase = true)
                                        }
                                        if (pickedSpot != null) {
                                            mapFocusSpot = pickedSpot
                                            vm.selectSpot(pickedSpot)
                                        } else {
                                            vm.previewCoordinates(place.latitude, place.longitude, place.name)
                                        }
                                        vm.clearSearchResults()
                                        showSearchDialog = false
                                    }
                                    .padding(vertical = 9.dp)
                            ) {
                                Text(place.name, color = OceanDeep, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                Text(place.displayTitle, color = TextMuted, fontSize = 11.sp)
                            }
                            HorizontalDivider(color = OceanBorder.copy(alpha = 0.5f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.clearSearchResults()
                    showSearchDialog = false
                }) { Text("Close", color = TealGlow, fontWeight = FontWeight.Bold) }
            }
        )
    }

    state.lastCrashTrace?.let { trace ->
        AlertDialog(
            containerColor = OceanCardStrong,
            shape = RoundedCornerShape(28.dp),
            onDismissRequest = { vm.clearLastCrash() },
            title = { Text("Previous Error Report", color = OceanDeep, fontWeight = FontWeight.Bold) },
            text = { Text(trace.take(650), color = TextSecondary, fontSize = 10.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("FindFishCrash", trace))
                        vm.clearLastCrash()
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = TealGlow, contentColor = Color.White)
                ) { Text("Copy & Close") }
            },
            dismissButton = {
                TextButton(onClick = { vm.clearLastCrash() }) { Text("Dismiss", color = TextMuted) }
            }
        )
    }

    if (showSpotsSheet) {
        SavedSpotsSheet(
            spots = state.savedSpots,
            selectedSpotId = state.selectedSpot?.id,
            lang = state.language,
            onSelect = {
                vm.selectSpot(it)
                activeTab = AppTab.TIDES
            },
            onDelete = vm::deleteSpot,
            onDismiss = { showSpotsSheet = false }
        )
    }
}

/**
 * Floating translucent Apple Glass Bubble Dock at the bottom with the 3 core tabs:
 * Tides • Map • Moon
 */
@Composable
private fun FloatingGlassBottomDock(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val dockItems = listOf(
        AppTab.TIDES,
        AppTab.MAP,
        AppTab.MOON
    )
    Row(
        modifier = modifier
            .fillMaxWidth(0.84f)
            .macGlassDock(cornerRadius = 30.dp, elevation = 18.dp)
            .padding(horizontal = 7.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        dockItems.forEach { tab ->
            val selected = tab == activeTab
            val bgColor by animateColorAsState(
                targetValue = if (selected) OceanDeep.copy(alpha = 0.90f) else Color.Transparent,
                label = "dock_bg"
            )
            val tint by animateColorAsState(
                targetValue = if (selected) GoldBright else OceanDeep,
                label = "dock_tint"
            )
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(bgColor)
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 8.dp, horizontal = 6.dp)
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = tab.label,
                    color = if (selected) Color.White else OceanDeep,
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun getDeviceLocation(context: Context): Pair<Double, Double>? {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
    for (p in providers) {
        val loc = runCatching { lm.getLastKnownLocation(p) }.getOrNull()
        if (loc != null) return loc.latitude to loc.longitude
    }
    return null
}
