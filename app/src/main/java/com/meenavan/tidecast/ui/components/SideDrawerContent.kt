package com.meenavan.tidecast.ui.components

import android.content.Context
import android.content.Intent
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.meenavan.tidecast.data.AppLanguage
import com.meenavan.tidecast.data.FishingSpot
import com.meenavan.tidecast.ui.theme.CoralWarn
import com.meenavan.tidecast.ui.theme.GoldBright
import com.meenavan.tidecast.ui.theme.HeaderOnDark
import com.meenavan.tidecast.ui.theme.HeaderOnDarkMuted
import com.meenavan.tidecast.ui.theme.MoonGold
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanCardStrong
import com.meenavan.tidecast.ui.theme.OceanDeep
import com.meenavan.tidecast.ui.theme.TealGlow
import com.meenavan.tidecast.ui.theme.TextMuted
import com.meenavan.tidecast.ui.theme.TextPrimary
import com.meenavan.tidecast.ui.theme.TextSecondary
import java.util.Locale

fun shareFishingSpot(context: Context, spot: FishingSpot) {
    val mapsUrl = String.format(Locale.US, "https://maps.google.com/?q=%.5f,%.5f", spot.latitude, spot.longitude)
    val text = buildString {
        append("${spot.category.emoji} Find Fish Spot: ${spot.name}\n")
        if (spot.region.isNotBlank()) append("Area: ${spot.region}\n")
        if (spot.fishCaught.isNotBlank()) append("Fish Caught: ${spot.fishCaught}\n")
        if (spot.notes.isNotBlank()) append("Notes: ${spot.notes}\n")
        append("Location: $mapsUrl")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Find Fish: ${spot.name}")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Share Fishing Spot"))
    }
}

@Composable
fun SideDrawerContent(
    spots: List<FishingSpot>,
    selectedSpotId: String?,
    activeTabIndex: Int,
    dailyAlertEnabled: Boolean,
    @Suppress("UNUSED_PARAMETER") lang: AppLanguage,
    onClose: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onSelectSpot: (FishingSpot) -> Unit,
    onLocateOnMap: (FishingSpot) -> Unit,
    onUpdateSpotNotes: (String, String, String) -> Unit,
    onDeleteSpot: (String) -> Unit,
    onToggleDailyAlert: (Boolean) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    val context = LocalContext.current
    var editingSpot by remember { mutableStateOf<FishingSpot?>(null) }

    // Floating Apple Glass Bubble Drawer (detached rounded panel, never glued flat to screen edge!)
    ModalDrawerSheet(
        drawerContainerColor = Color.Transparent,
        drawerTonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.86f)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .glassPanel(cornerRadius = 32.dp, alpha = 0.84f, elevation = 14.dp)
                .padding(12.dp)
        ) {
            // Floating Matte-Navy Glass Header Bubble
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .matteDarkGlass(cornerRadius = 24.dp, elevation = 6.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(GoldBright.copy(alpha = 0.22f))
                        .border(1.dp, GoldBright.copy(alpha = 0.55f), CircleShape)
                ) {
                    Icon(Icons.Default.Place, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Find Fish",
                        color = HeaderOnDark,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Text(
                        "${spots.size} saved beach points",
                        color = HeaderOnDarkMuted,
                        fontSize = 11.sp
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Menu", tint = HeaderOnDark, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Floating Bubble Navigation Pills (Map & Moon live in bottom floating glass dock!)
            DrawerBubbleNavItem(Icons.Default.Waves, "Tide Details", activeTabIndex == 0) { onSelectTab(0) }
            DrawerBubbleNavItem(Icons.Default.Phishing, "Best Time (Surf & Bait)", activeTabIndex == 5) { onSelectTab(5) }
            DrawerBubbleNavItem(Icons.Default.Air, "Wind & Waves", activeTabIndex == 2) { onSelectTab(2) }
            DrawerBubbleNavItem(Icons.Default.Checklist, "Gear, Reels & Knots", activeTabIndex == 4) { onSelectTab(4) }

            // Daily High Tide Alert toggle pill (swipe-to-dismiss notification)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .glassPanel(cornerRadius = 22.dp, alpha = 0.72f, elevation = 2.dp)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MoonGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Daily High Tide Alert", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Swipe notification to hide", color = TextMuted, fontSize = 10.sp)
                }
                Switch(
                    checked = dailyAlertEnabled,
                    onCheckedChange = onToggleDailyAlert,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = TealGlow
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = OceanBorder.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                Icon(Icons.Default.Bookmark, contentDescription = null, tint = MoonGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Saved Fishing Points",
                    color = OceanDeep,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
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
                            .glassPanel(
                                cornerRadius = 22.dp,
                                alpha = if (isSelected) 0.90f else 0.66f,
                                elevation = if (isSelected) 6.dp else 2.dp,
                                tint = if (isSelected) Color(0xFFE5F2FA) else Color.White
                            )
                            .clickable { onSelectSpot(spot) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(spot.category.emoji, fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    spot.name,
                                    color = if (isSelected) TealGlow else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${spot.region.ifBlank { spot.category.labelEn }} • " +
                                        String.format(Locale.US, "%.3f, %.3f", spot.latitude, spot.longitude),
                                    color = TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                            if (isSelected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TealGlow, modifier = Modifier.size(18.dp))
                            }
                        }

                        if (spot.fishCaught.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "🐟 ${spot.fishCaught}",
                                color = MoonGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (spot.notes.isNotBlank()) {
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
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(TealGlow.copy(alpha = 0.14f))
                                    .clickable { onLocateOnMap(spot) }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Map", color = TealGlow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { editingSpot = spot }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Default.EditNote, contentDescription = "Fish Notes", tint = MoonGold, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { shareFishingSpot(context, spot) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Default.Share, contentDescription = "Share Spot", tint = TealGlow, modifier = Modifier.size(17.dp))
                            }
                            if (spots.size > 1) {
                                IconButton(onClick = { onDeleteSpot(spot.id) }, modifier = Modifier.size(30.dp)) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = CoralWarn, modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Floating Glass Export / Import Backup Bubbles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .matteDarkGlass(cornerRadius = 20.dp, elevation = 4.dp)
                        .clickable { onExportBackup() }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .glassPanel(cornerRadius = 20.dp, alpha = 0.85f, elevation = 3.dp)
                        .clickable { onImportBackup() }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CloudDownload, contentDescription = null, tint = TealGlow, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Import", color = TealGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    editingSpot?.let { target ->
        var fishInput by remember(target.id) { mutableStateOf(target.fishCaught) }
        var notesInput by remember(target.id) { mutableStateOf(target.notes) }

        AlertDialog(
            containerColor = OceanCardStrong,
            shape = RoundedCornerShape(28.dp),
            onDismissRequest = { editingSpot = null },
            title = {
                Text(
                    "Fish Notes • ${target.name}",
                    color = OceanDeep,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = fishInput,
                        onValueChange = { fishInput = it },
                        label = { Text("Fish Caught (species)", color = TextSecondary) },
                        placeholder = { Text("e.g. Seer, Pomfret, GT, Squid", color = TextMuted, fontSize = 12.sp) },
                        maxLines = 2,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = MoonGold,
                            unfocusedBorderColor = OceanBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Bait & Spot Notes", color = TextSecondary) },
                        placeholder = { Text("e.g. Best at high tide dawn", color = TextMuted, fontSize = 12.sp) },
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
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
                        onUpdateSpotNotes(target.id, fishInput, notesInput)
                        editingSpot = null
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = TealGlow, contentColor = Color.White)
                ) {
                    Text("Save Notes", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSpot = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun DrawerBubbleNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .then(
                if (selected) {
                    Modifier.matteDarkGlass(cornerRadius = 22.dp, elevation = 5.dp)
                } else {
                    Modifier.glassPanel(cornerRadius = 22.dp, alpha = 0.60f, elevation = 2.dp)
                }
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (selected) GoldBright else TealGlow,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            label,
            color = if (selected) Color.White else TextPrimary,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
