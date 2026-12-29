package com.meenavan.tidecast.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meenavan.tidecast.data.AppLanguage
import com.meenavan.tidecast.data.FishingSpot
import com.meenavan.tidecast.ui.theme.CoralWarn
import com.meenavan.tidecast.ui.theme.OceanAbyss
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanCard
import com.meenavan.tidecast.ui.theme.OceanCardElevated
import com.meenavan.tidecast.ui.theme.OceanDeep
import com.meenavan.tidecast.ui.theme.TealGlow
import com.meenavan.tidecast.ui.theme.TextMuted
import com.meenavan.tidecast.ui.theme.TextPrimary
import com.meenavan.tidecast.ui.theme.TextSecondary
import com.meenavan.tidecast.ui.tr
import java.util.Locale

@Composable
fun SideDrawerContent(
    spots: List<FishingSpot>,
    selectedSpotId: String?,
    activeTabIndex: Int,
    lang: AppLanguage,
    onClose: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onSelectSpot: (FishingSpot) -> Unit,
    onLocateOnMap: (FishingSpot) -> Unit,
    onDeleteSpot: (String) -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = OceanDeep,
        drawerContentColor = TextPrimary,
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.84f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Header with Close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(TealGlow.copy(alpha = 0.18f))
                ) {
                    Icon(Icons.Default.Place, contentDescription = null, tint = TealGlow)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        tr(lang, "Find Fish", "Find Fish"),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        tr(lang, "${spots.size} சேமித்த இடங்கள்", "${spots.size} saved fishing points"),
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close Menu", tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Navigation menu items (click to switch full-screen view)
            DrawerNavItem(
                icon = Icons.Default.Waves,
                label = tr(lang, "டைடு விவரங்கள் (Tides)", "Tide Details"),
                selected = activeTabIndex == 0,
                onClick = { onSelectTab(0) }
            )
            DrawerNavItem(
                icon = Icons.Default.Map,
                label = tr(lang, "சாட்டிலைட் மேப் & காற்று", "Satellite Map & Wind"),
                selected = activeTabIndex == 1,
                onClick = { onSelectTab(1) }
            )
            DrawerNavItem(
                icon = Icons.Default.Air,
                label = tr(lang, "காற்று & அலை நிலை", "Wind & Waves"),
                selected = activeTabIndex == 2,
                onClick = { onSelectTab(2) }
            )
            DrawerNavItem(
                icon = Icons.Default.CalendarMonth,
                label = tr(lang, "சந்திர காலண்டர்", "Moon Calendar"),
                selected = activeTabIndex == 3,
                onClick = { onSelectTab(3) }
            )
            DrawerNavItem(
                icon = Icons.Default.Checklist,
                label = tr(lang, "மீன்பிடி கியர் (Gear)", "Fishing Gear Checklist"),
                selected = activeTabIndex == 4,
                onClick = { onSelectTab(4) }
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = OceanBorder.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(12.dp))

            // Saved Fishing Location Points header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Bookmark, contentDescription = null, tint = TealGlow, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    tr(lang, "சேமித்த ஃபிஷிங் பாயிண்ட்ஸ்", "Saved Fishing Points"),
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(spots, key = { it.id }) { spot ->
                    val isSelected = spot.id == selectedSpotId
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) OceanCardElevated else OceanCard)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) TealGlow else OceanBorder.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectSpot(spot) }
                            .padding(11.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(spot.category.emoji, fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (lang == AppLanguage.TAMIL) spot.nameTa else spot.name,
                                    color = if (isSelected) TealGlow else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    tr(lang, spot.category.labelTa, spot.category.labelEn) + " • " +
                                        String.format(Locale.US, "%.3f, %.3f", spot.latitude, spot.longitude),
                                    color = TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = TealGlow,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        if (spot.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                spot.notes,
                                color = TextSecondary,
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                tr(lang, "மேப்பில் காட்டு", "Show on Map"),
                                color = TealGlow,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onLocateOnMap(spot) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                            if (spots.size > 1) {
                                IconButton(
                                    onClick = { onDeleteSpot(spot.id) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = CoralWarn,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) TealGlow else OceanCard)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (selected) OceanAbyss else TealGlow,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            label,
            color = if (selected) OceanAbyss else TextPrimary,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
