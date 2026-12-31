package com.meenavan.tidecast.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayCircle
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meenavan.tidecast.data.AppLanguage
import com.meenavan.tidecast.data.GearCategory
import com.meenavan.tidecast.data.GearItem
import com.meenavan.tidecast.data.MoonPhaseType
import com.meenavan.tidecast.data.ReelLineSetup
import com.meenavan.tidecast.ui.MainUiState
import com.meenavan.tidecast.ui.theme.AmberMid
import com.meenavan.tidecast.ui.theme.CoralWarn
import com.meenavan.tidecast.ui.theme.CyanBright
import com.meenavan.tidecast.ui.theme.MoonGold
import com.meenavan.tidecast.ui.theme.OceanBorder
import com.meenavan.tidecast.ui.theme.OceanCard
import com.meenavan.tidecast.ui.theme.OceanCardElevated
import com.meenavan.tidecast.ui.theme.OceanDeep
import com.meenavan.tidecast.ui.theme.Seafoam
import com.meenavan.tidecast.ui.theme.TealGlow
import com.meenavan.tidecast.ui.theme.TextMuted
import com.meenavan.tidecast.ui.theme.TextPrimary
import com.meenavan.tidecast.ui.theme.TextSecondary
import com.meenavan.tidecast.ui.tr

private data class KnotTutorial(
    val name: String,
    val bestForEn: String,
    val bestForTa: String,
    val quickSteps: String,
    val videoQuery: String
)

private val basicKnots = listOf(
    KnotTutorial(
        name = "Improved Clinch Knot",
        bestForEn = "Hooks & Swivels (Mono/Fluoro)",
        bestForTa = "கொக்கி / ஸ்விவல் கட்ட",
        quickSteps = "Thread eye → wrap 5–6 turns → pass tag through bottom loop → pass back through big loop → wet & pull tight.",
        videoQuery = "https://www.youtube.com/results?search_query=improved+clinch+knot+short+tutorial"
    ),
    KnotTutorial(
        name = "Palomar Knot",
        bestForEn = "Strongest Hook Knot for Braid",
        bestForTa = "பிரெய்டு கயிற்றில் உறுதியான கொக்கி முடிச்சு",
        quickSteps = "Double line → pass loop through hook eye → tie loose overhand knot → pass hook through loop → wet & tighten.",
        videoQuery = "https://www.youtube.com/results?search_query=palomar+knot+fishing+hook+short+tutorial"
    ),
    KnotTutorial(
        name = "Uni Knot (Duncan)",
        bestForEn = "All-Purpose Hook & Rig Knot",
        bestForTa = "எல்லா வகை கொக்கிகளுக்கும் ஏற்றது",
        quickSteps = "Thread eye & lay parallel → form a loop back → wrap tag 5 times inside loop → pull snugly down to the hook.",
        videoQuery = "https://www.youtube.com/results?search_query=uni+knot+fishing+hook+short+tutorial"
    ),
    KnotTutorial(
        name = "Snell Knot",
        bestForEn = "Bait Fishing Hooks (Best Hookset)",
        bestForTa = "பைட் ஃபிஷிங் கொக்கி கட்ட",
        quickSteps = "Run line through eye → lay along shank → wrap 6–8 coils tightly toward eye → pull tag line firmly straight.",
        videoQuery = "https://www.youtube.com/results?search_query=snell+knot+fishing+hook+short+tutorial"
    ),
    KnotTutorial(
        name = "Double Uni / FG Knot",
        bestForEn = "Join Braid Line to Leader",
        bestForTa = "மெயின் லைன் & லீடர் இணைக்க",
        quickSteps = "Overlap braid & leader → tie a 5-turn Uni knot on each side → pull both main lines until knots slide together.",
        videoQuery = "https://www.youtube.com/results?search_query=double+uni+knot+braid+to+leader+short"
    ),
    KnotTutorial(
        name = "Loop Knot (Rapala)",
        bestForEn = "Lures (Natural Swimming Action)",
        bestForTa = "செயற்கை லூர் கட்ட (இயல்பான நகர்வு)",
        quickSteps = "Overhand knot on line → pass tag through lure eye & back through overhand → wrap 3 turns → tighten cleanly.",
        videoQuery = "https://www.youtube.com/results?search_query=rapala+loop+knot+fishing+short+tutorial"
    )
)

@Composable
fun GearScreen(
    state: MainUiState,
    onToggleItem: (String) -> Unit,
    onAddItem: (String, GearCategory) -> Unit,
    onDeleteItem: (String) -> Unit,
    onResetChecklist: () -> Unit,
    onAddReelSetup: (String, String, String, String) -> Unit,
    onDeleteReelSetup: (String) -> Unit
) {
    val context = LocalContext.current
    val lang = state.language
    var showAddGearDialog by remember { mutableStateOf(false) }
    var showAddReelDialog by remember { mutableStateOf(false) }
    var knotsExpanded by remember { mutableStateOf(true) }

    val selectedDay = state.forecast?.days?.find { it.date == state.selectedDate }
        ?: state.forecast?.days?.firstOrNull()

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
                        "💨 காற்று அதிகம் (%.0f km/h): கனமான 40–80g sinker & வலிமையான braided line எடுத்துச் செல்லுங்கள்.".format(maxWind),
                        "💨 High wind (%.0f km/h): Pack heavier sinkers (40–80g) and stronger braided line.".format(maxWind)
                    )
                )
            } else {
                add(
                    tr(
                        lang,
                        "🍃 மிதமான காற்று: இலகுவான jigs & topwater lures நன்றாக வேலை செய்யும்.",
                        "🍃 Light breeze: Light jigs and topwater lures will cast cleanly."
                    )
                )
            }
            if (tideRange >= 0.8) {
                add(
                    tr(
                        lang,
                        "🌊 டைடு ஓட்டம் அதிகம் (%.2f m): rolling swivels & sturdy bottom rigs வையுங்கள்.".format(tideRange),
                        "🌊 Strong tide swing (%.2f m): Use rolling swivels and sturdy bottom rigs.".format(tideRange)
                    )
                )
            }
            if (avgWave >= 1.2) {
                add(
                    tr(
                        lang,
                        "🦺 அலை உயரம் %.1f m: லைஃப் ஜாக்கெட், பாதுகாப்பு கயிறு அவசியம்.".format(avgWave),
                        "🦺 Avg wave %.1f m: Life jacket and safety rope strongly recommended.".format(avgWave)
                    )
                )
            }
            if (moonPhase == MoonPhaseType.FULL_MOON || moonPhase == MoonPhaseType.NEW_MOON) {
                add(
                    tr(
                        lang,
                        "🌕 அமாவாசை / பௌர்ணமி: glow lures & headlamp எடுத்துச் செல்லுங்கள்.",
                        "🌕 Peak Moon phase: Bring glow lures and a charged headlamp."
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
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 106.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Smart Condition-Based Gear Tips
        item {
            InfoCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MoonGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        tr(lang, "இன்றைய நிலைக்கு ஏற்ற பரிந்துரை", "Recommended Gear Today"),
                        color = OceanDeep,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                tips.forEach { tip ->
                    Text(tip, color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }

        // 2. Personal Reel & Line Notes + Match Check Guide
        item {
            InfoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            tr(lang, "என் ரீல் & லைன் குறிப்புகள்", "My Reel & Line Notes"),
                            color = OceanDeep,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            tr(
                                lang,
                                "சரியான ரீல்–லைன் பொருத்தம் சரிபார்க்க",
                                "Track reels, matched lines & quick compatibility"
                            ),
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = { showAddReelDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Reel Setup", tint = TealGlow)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                // Compact match reference pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OceanCardElevated)
                        .border(1.dp, TealGlow.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        "Match Guide: 2500–3000 → 8–15 lb  •  4000–5000 → 15–30 lb  •  6000+ → 30–65 lb",
                        color = OceanDeep,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (state.reelSetups.isEmpty()) {
                    Text(
                        tr(lang, "+ கிளிக் செய்து உங்கள் ரீல்/லைன் குறிப்பைச் சேர்க்கவும்.", "Tap + to add your reel & line setup."),
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.reelSetups.forEach { setup ->
                            ReelSetupRow(setup = setup, onDelete = { onDeleteReelSetup(setup.id) })
                        }
                    }
                }
            }
        }

        // 3. Basic Knots & Hook-Tying Video Folder
        item {
            InfoCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { knotsExpanded = !knotsExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            tr(lang, "அடிப்படை முடிச்சுகள் & ஹூக் வீடியோக்கள்", "Basic Knots & Hook Videos"),
                            color = OceanDeep,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            tr(lang, "6 முக்கிய முடிச்சுகள் — குறுகிய விளக்க வீடியோக்களுடன்", "6 essential knots with short video tutorials"),
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Icon(
                        if (knotsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = TealGlow
                    )
                }
                if (knotsExpanded) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        basicKnots.forEach { knot ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(OceanCardElevated.copy(alpha = 0.65f))
                                    .border(1.dp, OceanBorder, RoundedCornerShape(12.dp))
                                    .padding(11.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(knot.name, color = OceanDeep, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(tr(lang, knot.bestForTa, knot.bestForEn), color = MoonGold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(CoralWarn)
                                            .clickable {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(knot.videoQuery)))
                                                }
                                            }
                                            .padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.PlayCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(tr(lang, "வீடியோ", "Video"), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(knot.quickSteps, color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // 4. Trip Gear Checklist Progress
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
                            color = OceanDeep,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            tr(lang, "$checkedCount / $totalCount பொருட்கள் தயார்", "$checkedCount / $totalCount items packed"),
                            color = if (checkedCount == totalCount && totalCount > 0) Seafoam else TealGlow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row {
                        IconButton(onClick = onResetChecklist) {
                            Icon(Icons.Default.RestartAlt, contentDescription = "Reset", tint = AmberMid)
                        }
                        IconButton(onClick = { showAddGearDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add Gear", tint = TealGlow)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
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

        items(state.gearItems, key = { it.id }) { item ->
            GearItemRow(
                item = item,
                lang = lang,
                onToggle = { onToggleItem(item.id) },
                onDelete = { onDeleteItem(item.id) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = { showAddGearDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = TealGlow, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(tr(lang, "புதிய சாதனம் சேர்க்க", "Add Custom Gear Item"), fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showAddGearDialog) {
        var nameInput by remember { mutableStateOf("") }
        var selectedCat by remember { mutableStateOf(GearCategory.TACKLE) }

        AlertDialog(
            containerColor = OceanCard,
            onDismissRequest = { showAddGearDialog = false },
            title = { Text(tr(lang, "புதிய மீன்பிடி சாதனம்", "Add Fishing Gear"), color = TextPrimary, fontWeight = FontWeight.Bold) },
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
                                    color = if (active) Color.White else TextPrimary,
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
                        showAddGearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealGlow, contentColor = Color.White)
                ) { Text(tr(lang, "சேர்", "Add"), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddGearDialog = false }) { Text(tr(lang, "ரத்து", "Cancel"), color = TextSecondary) }
            }
        )
    }

    if (showAddReelDialog) {
        var nameInput by remember { mutableStateOf("") }
        var reelInput by remember { mutableStateOf("") }
        var lineInput by remember { mutableStateOf("") }
        var notesInput by remember { mutableStateOf("") }

        AlertDialog(
            containerColor = OceanCard,
            onDismissRequest = { showAddReelDialog = false },
            title = { Text(tr(lang, "ரீல் & லைன் குறிப்பு சேர்க்க", "Add Reel & Line Setup"), color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Setup Name", color = TextSecondary) },
                        placeholder = { Text("e.g. Surf Rod #1", color = TextMuted, fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reelInput,
                        onValueChange = { reelInput = it },
                        label = { Text("Reel Size / Model", color = TextSecondary) },
                        placeholder = { Text("e.g. Shimano 5000", color = TextMuted, fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lineInput,
                        onValueChange = { lineInput = it },
                        label = { Text("Line & Leader (lb)", color = TextSecondary) },
                        placeholder = { Text("e.g. 30lb Braid + 25lb Fluoro", color = TextMuted, fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Notes / Target Fish", color = TextSecondary) },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddReelSetup(nameInput, reelInput, lineInput, notesInput)
                        showAddReelDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealGlow, contentColor = Color.White)
                ) { Text(tr(lang, "சேமி", "Save"), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddReelDialog = false }) { Text(tr(lang, "ரத்து", "Cancel"), color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun ReelSetupRow(setup: ReelLineSetup, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(OceanCardElevated.copy(alpha = 0.55f))
            .border(1.dp, OceanBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(setup.name, color = OceanDeep, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("🎣 Reel: ${setup.reelSpec}", color = TealGlow, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            Text("🧵 Line: ${setup.lineSpec}", color = CyanBright, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            if (setup.notes.isNotBlank()) {
                Text(setup.notes, color = TextMuted, fontSize = 10.5.sp)
            }
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = CoralWarn, modifier = Modifier.size(18.dp))
        }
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
            .background(if (item.checked) OceanCardElevated.copy(alpha = 0.5f) else OceanCard)
            .border(
                1.dp,
                if (item.checked) Seafoam.copy(alpha = 0.5f) else OceanBorder,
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
                checkmarkColor = Color.White,
                uncheckedColor = TealGlow
            )
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (lang == AppLanguage.TAMIL) item.nameTa else item.nameEn,
                color = if (item.checked) TextMuted else TextPrimary,
                fontWeight = FontWeight.SemiBold,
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
            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = CoralWarn.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
        }
    }
}
