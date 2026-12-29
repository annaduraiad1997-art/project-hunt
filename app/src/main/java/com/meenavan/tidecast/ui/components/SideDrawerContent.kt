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
    lang: AppLanguage,
    onClose: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onSelectSpot: (FishingSpot) -> Unit,
    onLocateOnMap: (FishingSpot) -> Unit,
    onUpdateSpotNotes: (String, String, String) -> Unit,
    onDeleteSpot: (String) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    val context = LocalContext.current
    var editingSpot by remember { mutableStateOf<FishingSpot?>(null) }

    ModalDrawerSheet(
        drawerContainerColor = OceanAbyss,
        drawerContentColor = TextPrimary,
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.86f)
    ) {
        Column(modifier = Modifier.fillMaxHeight()) {
            // Bold Deep Navy Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OceanDeep)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(GoldBright.copy(alpha = 0.22f))
                ) {
                    Icon(Icons.Default.Place, contentDescription = null, tint = GoldBright)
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
                        tr(lang, "${spots.size} சேமித்த இடங்கள்", "${spots.size} saved spots"),
                        color = HeaderOnDarkMuted,
                        fontSize = 11.sp
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close Menu", tint = HeaderOnDark)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                // Navigation menu items
                DrawerNavItem(Icons.Default.Waves, tr(lang, "டைடு விவரங்கள்", "Tide Details"), activeTabIndex == 0) { onSelectTab(0) }
                DrawerNavItem(Icons.Default.Phishing, tr(lang, "சிறந்த நேரம் (Surf & Bait)", "Best Time (Surf & Bait)"), activeTabIndex == 5) { onSelectTab(5) }
                DrawerNavItem(Icons.Default.Map, tr(lang, "சாட்டிலைட் மேப் & காற்று", "Satellite Map & Wind"), activeTabIndex == 1) { onSelectTab(1) }
                DrawerNavItem(Icons.Default.Air, tr(lang, "காற்று & அலை நிலை", "Wind & Waves"), activeTabIndex == 2) { onSelectTab(2) }
                DrawerNavItem(Icons.Default.CalendarMonth, tr(lang, "சந்திர காலண்டர்", "Moon Calendar"), activeTabIndex == 3) { onSelectTab(3) }
                DrawerNavItem(Icons.Default.Checklist, tr(lang, "மீன்பிடி கியர்", "Fishing Gear Checklist"), activeTabIndex == 4) { onSelectTab(4) }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = OceanBorder)
                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bookmark, contentDescription = null, tint = MoonGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        tr(lang, "சேமித்த ஃபிஷிங் பாயிண்ட்ஸ்", "Saved Fishing Points"),
                        color = TextPrimary,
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
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) OceanCardElevated else OceanCard)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) TealGlow else OceanBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectSpot(spot) }
                                .padding(10.dp)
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
                                        "${spot.region.ifBlank { tr(lang, spot.category.labelTa, spot.category.labelEn) }} • " +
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
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    "🐟 " + spot.fishCaught,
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
                                Text(
                                    tr(lang, "மேப்", "Map"),
                                    color = TealGlow,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onLocateOnMap(spot) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                                IconButton(
                                    onClick = { editingSpot = spot },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.EditNote, contentDescription = "Fish Notes", tint = MoonGold, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { shareFishingSpot(context, spot) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Share Spot", tint = TealGlow, modifier = Modifier.size(17.dp))
                                }
                                if (spots.size > 1) {
                                    IconButton(
                                        onClick = { onDeleteSpot(spot.id) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = CoralWarn, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = OceanBorder)
                Spacer(modifier = Modifier.height(8.dp))

                // Export / Import Backup controls (move ALL data to another phone!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(OceanDeep)
                            .clickable { onExportBackup() }
                            .padding(vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Export", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(OceanCard)
                            .border(1.dp, TealGlow, RoundedCornerShape(10.dp))
                            .clickable { onImportBackup() }
                            .padding(vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null, tint = TealGlow, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Import", color = TealGlow, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    editingSpot?.let { target ->
        var fishInput by remember(target.id) { mutableStateOf(target.fishCaught) }
        var notesInput by remember(target.id) { mutableStateOf(target.notes) }

        AlertDialog(
            containerColor = OceanCard,
            onDismissRequest = { editingSpot = null },
            title = {
                Text(
                    tr(lang, "மீன் குறிப்புகள் • ${target.nameTa}", "Fish Notes • ${target.name}"),
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = fishInput,
                        onValueChange = { fishInput = it },
                        label = { Text(tr(lang, "பிடித்த மீன் வகைகள்", "Fish Caught (species)"), color = TextSecondary) },
                        placeholder = { Text("e.g. Seer, Pomfret, GT, Squid", color = TextMuted, fontSize = 12.sp) },
                        singleLine = false,
                        maxLines = 2,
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
                        label = { Text(tr(lang, "குறிப்பு / இரை", "Bait & Spot Notes"), color = TextSecondary) },
                        placeholder = { Text("e.g. Best at high tide dawn", color = TextMuted, fontSize = 12.sp) },
                        maxLines = 3,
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
                    colors = ButtonDefaults.buttonColors(containerColor = TealGlow, contentColor = Color.White)
                ) {
                    Text(tr(lang, "சேமி", "Save Notes"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSpot = null }) {
                    Text(tr(lang, "ரத்து", "Cancel"), color = TextSecondary)
                }
            }
        )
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
            .padding(vertical = 2.5.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) TealGlow else OceanCard)
            .border(1.dp, if (selected) TealGlow else OceanBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (selected) Color.White else TealGlow,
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
