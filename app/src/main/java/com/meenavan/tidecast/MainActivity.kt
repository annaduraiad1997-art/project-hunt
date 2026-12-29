package com.meenavan.tidecast

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.meenavan.tidecast.data.AppLanguage
import com.meenavan.tidecast.data.FishingSpot
import com.meenavan.tidecast.ui.MainViewModel
import com.meenavan.tidecast.ui.components.SavedSpotsSheet
import com.meenavan.tidecast.ui.components.SideDrawerContent
import com.meenavan.tidecast.ui.screens.GearScreen
import com.meenavan.tidecast.ui.screens.MapScreen
import com.meenavan.tidecast.ui.screens.MoonCalendarScreen
import com.meenavan.tidecast.ui.screens.OverviewScreen
import com.meenavan.tidecast.ui.screens.WindScreen
import com.meenavan.tidecast.ui.theme.OceanAbyss
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanCard
import com.meenavan.tidecast.ui.theme.OceanDeep
import com.meenavan.tidecast.ui.theme.TealGlow
import com.meenavan.tidecast.ui.theme.TextMuted
import com.meenavan.tidecast.ui.theme.TextPrimary
import com.meenavan.tidecast.ui.theme.TextSecondary
import com.meenavan.tidecast.ui.theme.TideCastTheme
import com.meenavan.tidecast.ui.tr
import kotlinx.coroutines.launch

private enum class AppTab(
    val labelTa: String,
    val labelEn: String
) {
    TIDES("டைடு", "Tides"),
    MAP("மேப்", "Map"),
    WIND("காற்று", "Wind"),
    MOON("சந்திரன்", "Moon"),
    GEAR("கியர்", "Gear")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TideCastTheme {
                TideCastRoot()
            }
        }
    }
}

@Composable
private fun TideCastRoot(vm: MainViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(AppTab.TIDES) }
    var showSpotsSheet by remember { mutableStateOf(false) }
    var mapFocusSpot by remember { mutableStateOf<FishingSpot?>(null) }

    val lang = state.language
    val spotTitle = state.selectedSpot?.let {
        if (lang == AppLanguage.TAMIL) it.nameTa else it.name
    } ?: tr(lang, "இடத்தைத் தேர்ந்தெடுக்கவும்", "Select Spot")

    LaunchedEffect(state.statusBanner) {
        val msg = state.statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusBanner()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        // Open side menu cleanly on button click (no accidental half-screen drawer pull)
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            SideDrawerContent(
                spots = state.savedSpots,
                selectedSpotId = state.selectedSpot?.id,
                activeTabIndex = activeTab.ordinal,
                lang = lang,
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
                onDeleteSpot = vm::deleteSpot
            )
        }
    ) {
        Scaffold(
            containerColor = OceanAbyss,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(OceanDeep)
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tap Menu (☰) to open all options (Map, Wind, Moon, Gear & Saved Points)
                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Icon(Icons.Default.Menu, contentDescription = "Open Menu", tint = TealGlow)
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showSpotsSheet = true }
                            .padding(vertical = 4.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = TealGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                "Find Fish • " + tr(lang, activeTab.labelTa, activeTab.labelEn),
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                            Text(
                                spotTitle,
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Bilingual toggle button (தமிழ் / EN)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(OceanCard)
                            .border(1.dp, OceanBorder, RoundedCornerShape(50))
                            .clickable { vm.toggleLanguage() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            if (lang == AppLanguage.TAMIL) "EN" else "தமிழ்",
                            color = TealGlow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = { vm.refresh() }) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = TealGlow,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = TextSecondary)
                        }
                    }
                }
            }
        ) { innerPadding ->
            // Full-screen clean view: opens directly to Tide Details with zero side-scroll bleed.
            // Tapping the top-left Menu (☰) opens Map, Wind, Moon, Gear, and Saved Points.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (activeTab) {
                    AppTab.TIDES -> OverviewScreen(
                        state = state,
                        onSelectDate = vm::selectDate,
                        onOpenMap = { activeTab = AppTab.MAP },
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
                        onResetChecklist = vm::resetGearChecklist
                    )
                }
            }
        }
    }

    if (showSpotsSheet) {
        SavedSpotsSheet(
            spots = state.savedSpots,
            selectedSpotId = state.selectedSpot?.id,
            lang = lang,
            onSelect = {
                vm.selectSpot(it)
                activeTab = AppTab.TIDES
            },
            onDelete = vm::deleteSpot,
            onDismiss = { showSpotsSheet = false }
        )
    }
}
