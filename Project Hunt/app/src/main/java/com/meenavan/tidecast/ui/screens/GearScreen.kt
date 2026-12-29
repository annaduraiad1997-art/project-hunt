package com.meenavan.tidecast.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meenavan.tidecast.data.AppLanguage
import com.meenavan.tidecast.data.GearCategory
import com.meenavan.tidecast.data.GearItem
import com.meenavan.tidecast.data.MoonPhaseType
import com.meenavan.tidecast.ui.MainUiState
import com.meenavan.tidecast.ui.theme.AmberMid
import com.meenavan.tidecast.ui.theme.CoralWarn
import com.meenavan.tidecast.ui.theme.CyanBright
import com.meenavan.tidecast.ui.theme.MoonGold
import com.meenavan.tidecast.ui.theme.OceanAbyss
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanCard
import com.meenavan.tidecast.ui.theme.OceanCardElevated
import com.meenavan.tidecast.ui.theme.Seafoam
import com.meenavan.tidecast.ui.theme.TealGlow
import com.meenavan.tidecast.ui.theme.TextMuted
import com.meenavan.tidecast.ui.theme.TextPrimary
import com.meenavan.tidecast.ui.theme.TextSecondary
import com.meenavan.tidecast.ui.tr

@Composable
fun GearScreen(
    state: MainUiState,
    onToggleItem: (String) -> Unit,
    onAddItem: (String, GearCategory) -> Unit,
    onDeleteItem: (String) -> Unit,
    onResetChecklist: () -> Unit
) {
    val lang = state.language
    var showAddDialog by remember { mutableStateOf(false) }

    val selectedDay = state.forecast?.days?.find { it.date == state.selectedDate }
        ?: state.forecast?.days?.firstOrNull()

    // Generate smart gear recommendations based on live wind, tide range, waves, and moon phase
    val tips = remember(selectedDay, lang) {
        buildList {
            val maxWind = selectedDay?.maxWindKmh ?: 0.0
            val avgWave = selectedDay?.avgWaveMeters ?: 0.0
            val tideRange = selectedDay?.tideRangeMeters ?: 0.0
            val moonPhase = selectedDay?.moon?.phaseType

            if (maxWind >= 22.0) {
                add(
                    tr(
                        lang,
                        "💨 காற்று அதிகம் (%.0f km/h): கனமான குண்டு (40–80g sinker) மற்றும் வலிமையான braided line எடுத்துச்செல்லுங்கள்.".format(maxWind),
                        "💨 Strong wind (%.0f km/h): Pack heavier sinkers (40–80g) and stronger braided line.".format(maxWind)
                    )
                )
            } else {
                add(
                    tr(
                        lang,
                        "🍃 மிதமான காற்று: இலகுவான jigs மற்றும் topwater lures நன்றாக வேலை செய்யும்.",
                        "🍃 Light breeze: Light jigs and topwater lures will cast smoothly."
                    )
                )
            }

            if (tideRange >= 0.8) {
                add(
                    tr(
                        lang,
                        "🌊 டைடு ஓட்டம் அதிகம் (%.2f m): இழுவையைத் தாங்கக்கூடிய rig மற்றும் கூடுதல் swivels வையுங்கள்.".format(tideRange),
                        "🌊 Strong tide swing (%.2f m): Use rolling swivels and sturdy bottom rigs.".format(tideRange)
                    )
                )
            }

            if (avgWave >= 1.2) {
                add(
                    tr(
                        lang,
                        "🦺 அலை உயரம் %.1f m: லைஃப் ஜாக்கெட், பாதுகாப்பு கயிறு மற்றும் நழுவாத காலணிகள் அவசியம்.".format(avgWave),
                        "🦺 Waves averaging %.1f m: Life jacket, safety rope, and grip footwear are essential.".format(avgWave)
                    )
                )
            }

            if (moonPhase == MoonPhaseType.FULL_MOON || moonPhase == MoonPhaseType.NEW_MOON) {
                add(
                    tr(
                        lang,
                        "🌕 அமாவாசை / பௌர்ணமி: இரவு நேர மீன்பிடிக்கு glow lures மற்றும் headlamp / extra battery எடுத்துச்செல்லுங்கள்.",
                        "🌕 Peak Moon phase: Bring glow lures and a charged headlamp for dawn/night fishing."
                    )
                )
            }
        }
    }

    val checkedCount = state.gearItems.count { it.checked }
    val totalCount = state.gearItems.size
    val progress = if (totalCount > 0) checkedCount.toFloat() / totalCount else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Smart Condition-Based Gear Tips
        item {
            InfoCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MoonGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        tr(lang, "இன்றைய நிலைக்கு ஏற்ற சாதன பரிந்துரை", "Recommended Gear for Today"),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                tips.forEach { tip ->
                    Text(
                        tip,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 3.dp)
                    )
                }
            }
        }

        // Trip Checklist Progress + Actions
        item {
            InfoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            tr(lang, "மீன்பிடி பயணப் பட்டியல்", "Trip Gear Checklist"),
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            tr(
                                lang,
                                "$checkedCount / $totalCount பொருட்கள் தயார்",
                                "$checkedCount / $totalCount items packed"
                            ),
                            color = if (checkedCount == totalCount && totalCount > 0) Seafoam else TealGlow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Row {
                        IconButton(onClick = onResetChecklist) {
                            Icon(Icons.Default.RestartAlt, contentDescription = "Reset", tint = AmberMid)
                        }
                        IconButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add Gear", tint = TealGlow)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (checkedCount == totalCount && totalCount > 0) Seafoam else TealGlow,
                    trackColor = OceanBorder.copy(alpha = 0.5f)
                )
            }
        }

        // Grouped gear checklist rows
        items(state.gearItems, key = { it.id }) { item ->
            GearItemRow(
                item = item,
                lang = lang,
                onToggle = { onToggleItem(item.id) },
                onDelete = { onDeleteItem(item.id) }
            )
        }

        // Bottom Add Custom Gear button
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = TealGlow, contentColor = OceanAbyss),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    tr(lang, "புதிய சாதனம் சேர்க்க", "Add Custom Gear Item"),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showAddDialog) {
        var nameInput by remember { mutableStateOf("") }
        var selectedCat by remember { mutableStateOf(GearCategory.TACKLE) }

        AlertDialog(
            containerColor = OceanCard,
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(tr(lang, "புதிய மீன்பிடி சாதனம்", "Add Fishing Gear"), color = TextPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(tr(lang, "பொருள் பெயர்", "Item name"), color = TextSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = TealGlow,
                            unfocusedBorderColor = OceanBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GearCategory.entries) { cat ->
                            val active = selectedCat == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) TealGlow else OceanCardElevated)
                                    .border(1.dp, if (active) TealGlow else OceanBorder, RoundedCornerShape(50))
                                    .clickable { selectedCat = cat }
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
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddItem(nameInput, selectedCat)
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealGlow, contentColor = OceanAbyss)
                ) {
                    Text(tr(lang, "சேர்", "Add"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(tr(lang, "ரத்து", "Cancel"), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun GearItemRow(
    item: GearItem,
    lang: AppLanguage,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (item.checked) OceanCard.copy(alpha = 0.65f) else OceanCard)
            .border(
                1.dp,
                if (item.checked) Seafoam.copy(alpha = 0.45f) else OceanBorder.copy(alpha = 0.6f),
                RoundedCornerShape(14.dp)
            )
            .clickable { onToggle() }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.checked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = Seafoam,
                checkmarkColor = OceanAbyss,
                uncheckedColor = CyanBright
            )
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (lang == AppLanguage.TAMIL) item.nameTa else item.nameEn,
                color = if (item.checked) TextMuted else TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                textDecoration = if (item.checked) TextDecoration.LineThrough else TextDecoration.None
            )
            Text(
                "${item.category.emoji} " + tr(lang, item.category.labelTa, item.category.labelEn),
                color = TextMuted,
                fontSize = 11.sp
            )
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
            Icon(
                Icons.Default.DeleteOutline,
                contentDescription = "Delete",
                tint = CoralWarn.copy(alpha = 0.8f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
