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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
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
    val labelEn: String,
    val icon: ImageVector
) {
    TIDES("டைடு", "Tides", Icons.Default.Waves),
    MAP("மேப்", "Map", Icons.Default.Map),
    WIND("காற்று", "Wind", Icons.Default.Air),
    MOON("சந்திரன்", "Moon", Icons.Default.CalendarMonth),
    GEAR("கியர்", "Gear", Icons.Default.Checklist)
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
    val pagerState = rememberPagerState(initialPage = AppTab.TIDES.ordinal) { AppTab.entries.size }
    val snackbarHostState = remember { SnackbarHostState() }

    var showSpotsSheet by remember { mutableStateOf(false) }
    var mapFocusSpot by remember { mutableStateOf<FishingSpot?>(null) }

    val activeTab = AppTab.entries[pagerState.currentPage]
    val lang = state.language
    val spotTitle = state.selectedSpot?.let {
        if (lang == AppLanguage.TAMIL) it.nameTa else it.name
    } ?: tr(lang, "இடத்தைத் தேர்ந்தெடுக்கவும்", "Select Spot")

    fun goToTab(tab: AppTab) {
        scope.launch {
            pagerState.animateScrollToPage(tab.ordinal)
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
        // Avoid intercepting horizontal map panning while on the Map page
        gesturesEnabled = activeTab != AppTab.MAP || drawerState.isOpen,
        drawerContent = {
            SideDrawerContent(
                spots = state.savedSpots,
                selectedSpotId = state.selectedSpot?.id,
                lang = lang,
                onOpenMap = {
                    scope.launch {
                        drawerState.close()
                        pagerState.animateScrollToPage(AppTab.MAP.ordinal)
                    }
                },
                onSelectSpot = { spot ->
                    vm.selectSpot(spot)
                    scope.launch {
                        drawerState.close()
                        pagerState.animateScrollToPage(AppTab.TIDES.ordinal)
                    }
                },
                onLocateOnMap = { spot ->
                    mapFocusSpot = spot
                    vm.selectSpot(spot)
                    scope.launch {
                        drawerState.close()
                        pagerState.animateScrollToPage(AppTab.MAP.ordinal)
                    }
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
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Side Drawer toggle (swipe from left edge or tap Menu)
                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Icon(Icons.Default.Menu, contentDescription = "Locations Menu", tint = TealGlow)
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
                                tr(lang, "Fine Fish • கடல் டைடு", "Fine Fish"),
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                            Text(
                                spotTitle,
                                color = TextPrimary,
                                fontSize = 14.sp,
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
            },
            bottomBar = {
                NavigationBar(containerColor = OceanDeep, tonalElevation = 0.dp) {
                    AppTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = activeTab == tab,
                            onClick = { goToTab(tab) },
                            icon = { Icon(tab.icon, contentDescription = tab.labelEn) },
                            label = {
                                Text(
                                    tr(lang, tab.labelTa, tab.labelEn),
                                    fontSize = 11.sp,
                                    fontWeight = if (activeTab == tab) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = OceanAbyss,
                                selectedTextColor = TealGlow,
                                indicatorColor = TealGlow,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            // HorizontalPager lets the user swipe sideways directly between Tides ⇄ Map ⇄ Wind ⇄ Moon
            // Pager swipe disables only while on the Map page so dragging pans the OpenStreetMap freely.
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = activeTab != AppTab.MAP,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) { pageIndex ->
                when (AppTab.entries[pageIndex]) {
                    AppTab.TIDES -> OverviewScreen(
                        state = state,
                        onSelectDate = vm::selectDate,
                        onOpenMap = { goToTab(AppTab.MAP) },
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
                        onNavigateToOverview = { goToTab(AppTab.TIDES) }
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
                goToTab(AppTab.TIDES)
            },
            onDelete = vm::deleteSpot,
            onDismiss = { showSpotsSheet = false }
        )
    }
}
