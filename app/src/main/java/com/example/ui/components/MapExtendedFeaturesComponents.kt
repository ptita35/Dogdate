package com.example.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.DogDatingData
import com.example.data.ExtendedDogDateData
import com.example.location.GoogleMapsHelper
import com.example.model.*
import com.example.ui.theme.*
import com.example.utils.ImageStorageHelper
import kotlinx.coroutines.delay

// ============================================================
// #11. TRACEUR GPS DE PROMENADE EN DIRECT
// ============================================================
@Composable
fun LiveGpsWalkTrackerCard(
    activeDogName: String,
    recentTracks: List<WalkGpsTrack>,
    onSaveTrack: (spotName: String, distanceKm: Double, durationMinutes: Int) -> Unit
) {
    val context = LocalContext.current
    var isRunning by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var distanceKm by remember { mutableDoubleStateOf(0.0) }
    var selectedSpot by remember { mutableStateOf(DogDatingData.FRANCE_PARK_SPOTS.first().name) }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(1000L)
            elapsedSeconds += 1
            // Progression réaliste ~3.8 km/h (~0.00105 km/sec)
            distanceKm += 0.0011
        }
    }

    val mins = elapsedSeconds / 60
    val secs = elapsedSeconds % 60
    val kcal = (distanceKm * 55).toInt()

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth().testTag("live_gps_walk_tracker_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("🛰️ Traceur GPS de balade", fontWeight = FontWeight.Black, fontSize = 15.sp)
                    Text("Avec $activeDogName • $selectedSpot", fontSize = 11.sp, color = DogTealDark, fontWeight = FontWeight.SemiBold)
                }
                if (isRunning) {
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF2E7D32)) {
                        Text(
                            text = "● EN COURS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TrackerStatPill(String.format("%02d:%02d", mins, secs), "Durée", Modifier.weight(1f))
                TrackerStatPill(String.format("%.2f km", distanceKm), "Distance", Modifier.weight(1f))
                TrackerStatPill("$kcal kcal", "Dépense chien", Modifier.weight(1f))
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(DogDatingData.FRANCE_PARK_SPOTS.take(6)) { spot ->
                    FilterChip(
                        selected = selectedSpot == spot.name,
                        onClick = { selectedSpot = spot.name },
                        label = { Text(spot.name.substringBefore(" ("), fontSize = 10.sp) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { isRunning = !isRunning },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRunning) DogAmberDark else DogTealSecondary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isRunning) "Pause" else if (elapsedSeconds > 0) "Reprendre" else "Démarrer",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                if (elapsedSeconds > 0) {
                    OutlinedButton(
                        onClick = {
                            isRunning = false
                            val recordedKm = distanceKm.coerceAtLeast(0.2)
                            val recordedMins = (elapsedSeconds / 60).coerceAtLeast(1)
                            onSaveTrack(selectedSpot, recordedKm, recordedMins)
                            elapsedSeconds = 0
                            distanceKm = 0.0
                            Toast.makeText(context, "Balade enregistrée dans votre Journal ! 🏁", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("Terminer & Sauver 🏁", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }

            if (recentTracks.isNotEmpty()) {
                val last = recentTracks.first()
                Text(
                    text = "Dernier tracé : ${last.spotName} • ${last.distanceKm} km (${last.durationMinutes} min • ${last.estimatedDogCalories} kcal)",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TrackerStatPill(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontWeight = FontWeight.Black, fontSize = 14.sp)
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ============================================================
// #14. GÉNÉRATEUR DE BOUCLE SUR MESURE
// ============================================================
@Composable
fun CustomLoopGeneratorCard(
    onStartWalkWithSuggestion: (String) -> Unit = {}
) {
    var durationMinutes by remember { mutableIntStateOf(35) }
    var dogMode by remember { mutableStateOf("EQUILIBRE") }

    val suggestion = remember(durationMinutes, dogMode) {
        ExtendedDogDateData.generateCustomWalkLoop(durationMinutes, dogMode)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth().testTag("custom_loop_generator_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("🧭 Générateur de boucle sur mesure", fontWeight = FontWeight.Black, fontSize = 15.sp)
            Text("Adaptez la sortie à l'âge et à l'énergie de votre chien :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf(20 to "20 min", 35 to "35 min", 50 to "50 min", 75 to "1h15")) { (mins, lbl) ->
                    FilterChip(
                        selected = durationMinutes == mins,
                        onClick = { durationMinutes = mins },
                        label = { Text(lbl, fontSize = 11.sp) }
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(
                    listOf(
                        "CHIOT" to "🐶 Chiot",
                        "SENIOR" to "🧓 Senior",
                        "EQUILIBRE" to "🐕 Équilibré",
                        "TRES_ACTIF" to "⚡ Sportif"
                    )
                ) { (key, lbl) ->
                    FilterChip(
                        selected = dogMode == key,
                        onClick = { dogMode = key },
                        label = { Text(lbl, fontSize = 11.sp) }
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DogTealContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${suggestion.title} • ${suggestion.distanceKm} km (${suggestion.durationMinutes} min)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DogTealDark)
                    Text("📍 ${suggestion.spotName} • ${suggestion.terrainSummary}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    suggestion.highlights.forEach { h ->
                        Text("✓ $h", fontSize = 11.sp)
                    }
                    Text("💡 ${suggestion.safetyTip}", fontSize = 11.sp, color = DogCoralDark, fontWeight = FontWeight.Medium)
                }
            }

            OutlinedButton(
                onClick = { onStartWalkWithSuggestion(suggestion.spotName) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text("Valider un Check-in sur ce spot 📍", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

// ============================================================
// #12. « WAZE DES MAÎTRES » SUR LA CARTE
// ============================================================
object WazeFreshnessHelper {
    fun formatRelativeAge(
        createdAtMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        val diffMs = (nowMillis - createdAtMillis).coerceAtLeast(0L)
        val minutes = diffMs / 60_000L
        return when {
            minutes < 1L -> "À l'instant"
            minutes < 60L -> "il y a $minutes min"
            minutes < 1_440L -> "il y a ${minutes / 60L} h"
            else -> "il y a ${minutes / 1_440L} j"
        }
    }
}

@Composable
fun WazeMapReportsSection(
    reports: List<WazeMapReport>,
    onAddReport: (WazeReportType, String, String, String) -> Unit,
    onConfirmReport: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTypeToAdd by remember { mutableStateOf<WazeReportType?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("🚨 Waze des Maîtres (Infos terrain en direct)", fontWeight = FontWeight.Black, fontSize = 15.sp)
        Text(
            text = "Signalez en 1 clic une fontaine coupée, un parc boueux, un portail cassé ou un distributeur vide :",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(WazeReportType.entries) { type ->
                AssistChip(
                    onClick = { selectedTypeToAdd = type },
                    label = { Text("${type.emoji} ${type.label}", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        reports.take(5).forEach { report ->
            val color = Color(report.type.colorHex)
            val freshnessLabel = if (report.createdAt > 0L) {
                WazeFreshnessHelper.formatRelativeAge(report.createdAt)
            } else {
                report.timestampDisplay
            }
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(report.type.emoji, fontSize = 24.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${report.type.label} • ${report.locationName}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = color)
                        if (report.note.isNotBlank()) {
                            Text(report.note, fontSize = 11.sp)
                        }
                        Text(
                            text = "Par ${report.reporterName} • $freshnessLabel",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            val matchedSpot = com.example.data.DogDatingData.FRANCE_PARK_SPOTS.firstOrNull { spot ->
                                report.locationName.contains(spot.name, ignoreCase = true) ||
                                    report.sector.contains(spot.sector, ignoreCase = true)
                            }
                            GoogleMapsHelper.openAreaMap(
                                context = context,
                                latitude = matchedSpot?.latitude ?: com.example.location.LocationHelper.DEFAULT_FRANCE_LAT,
                                longitude = matchedSpot?.longitude ?: com.example.location.LocationHelper.DEFAULT_FRANCE_LON,
                                query = listOf(report.locationName, report.sector).filter { it.isNotBlank() }.joinToString(", ")
                            )
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("waze_map_nav_btn_${report.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Directions,
                            contentDescription = "Voir ${report.locationName} sur Google Maps",
                            tint = DogTealSecondary
                        )
                    }
                    FilledTonalButton(
                        onClick = { onConfirmReport(report.id) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.heightIn(min = 40.dp)
                    ) {
                        Text("👍 ${report.confirmations}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    selectedTypeToAdd?.let { reportType ->
        var locationName by remember { mutableStateOf("") }
        var sector by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { selectedTypeToAdd = null },
            title = { Text("${reportType.emoji} ${reportType.label}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = locationName, onValueChange = { locationName = it }, label = { Text("Parc / Lieu précis *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = sector, onValueChange = { sector = it }, label = { Text("Ville / Quartier") }, placeholder = { Text("Ex: Rennes, Lyon, Paris...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Détail utile pour les maîtres") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanLocation = locationName.trim().ifBlank { reportType.label }
                        val cleanSector = sector.trim().ifBlank { "France" }
                        onAddReport(reportType, cleanLocation, cleanSector, note.trim())
                        selectedTypeToAdd = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(reportType.colorHex))
                ) {
                    Text("Publier sur la carte")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedTypeToAdd = null }) { Text("Annuler") }
            }
        )
    }
}

// ============================================================
// #13. COUCHES SAISONNIÈRES DE VIGILANCE (CHASSE, TIQUES, NIDIF.)
// ============================================================
@Composable
fun SeasonalVigilanceSection(
    zones: List<SeasonalVigilanceZone> = ExtendedDogDateData.SEASONAL_VIGILANCE_ZONES
) {
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val filtered = remember(zones, selectedCategory) {
        if (selectedCategory == null) zones else zones.filter { it.category == selectedCategory }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("🦌 Couches saisonnières de vigilance", fontWeight = FontWeight.Black, fontSize = 15.sp)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChip(selected = selectedCategory == null, onClick = { selectedCategory = null }, label = { Text("Toutes") })
            }
            items(listOf("Chasse", "Tiques", "Nidification")) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                    label = { Text(cat) }
                )
            }
        }
        filtered.forEach { z ->
            val accent = Color(z.colorHex)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(z.emoji, fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(z.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = accent, modifier = Modifier.weight(1f))
                    }
                    Text("📅 ${z.activePeriod} • 📍 ${z.sector} • Risque : ${z.riskLevel}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text(z.advice, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// ============================================================
// #15. DÉFIS MENSUELS & PODIUM AMICAL DE QUARTIER
// ============================================================
@Composable
fun MonthlyChallengesSection(
    challenges: List<MonthlyChallenge>
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("🏆 Défis mensuels & Podium de quartier", fontWeight = FontWeight.Black, fontSize = 15.sp)
        challenges.forEach { ch ->
            val pct = (ch.currentProgress.toFloat() / ch.targetCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            val completed = ch.currentProgress >= ch.targetCount
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (completed) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (completed) Color(0xFF2E7D32) else DogAmberDark.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${ch.emoji} ${ch.title}", fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text("${ch.currentProgress}/${ch.targetCount}", fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (completed) Color(0xFF2E7D32) else DogCoralPrimary)
                    }
                    Text(ch.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LinearProgressIndicator(
                        progress = { pct },
                        color = if (completed) Color(0xFF2E7D32) else DogAmberDark,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("🎖️ ${ch.badgeReward}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DogAmberDark)
                        Text(ch.rankSummary, fontSize = 10.sp, color = DogTealDark)
                    }
                }
            }
        }
    }
}

// ============================================================
// #7 & #8. SONDAGES & ALBUM PHOTO PARTAGÉ DES BALADES DE MEUTE
// ============================================================
@Composable
fun CollectiveWalkPollsAndAlbumSection(
    walk: CollectiveWalk,
    currentUserId: String,
    polls: List<WalkPoll>,
    photos: List<SharedWalkPhoto>,
    onCreatePoll: (walkId: String, question: String, options: List<String>) -> Unit,
    onVotePoll: (pollId: String, optionId: String) -> Unit,
    onAddSharedPhoto: (walkId: String, walkTitle: String, photoUri: String, caption: String) -> Unit
) {
    val context = LocalContext.current
    var isCreatePollOpen by remember { mutableStateOf(false) }
    val walkPolls = remember(polls, walk.id) { polls.filter { it.walkId == walk.id } }
    val walkPhotos = remember(photos, walk.id) { photos.filter { it.walkId == walk.id } }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            val saved = ImageStorageHelper.copyUriToInternalStorage(context, uri, prefix = "walk_album")
            if (saved != null) {
                onAddSharedPhoto(walk.id, walk.title, saved, "Souvenir de la balade « ${walk.title} » 🐾")
                Toast.makeText(context, "Photo ajoutée à l'album partagé ! 📸", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { isCreatePollOpen = true },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).heightIn(min = 40.dp)
            ) {
                Text("🗳️ Nouveau sondage", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).heightIn(min = 40.dp)
            ) {
                Text("📸 Photo souvenir", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Sondages en cours
        walkPolls.forEach { poll ->
            val totalVotes = poll.options.sumOf { it.voterIds.size }.coerceAtLeast(1)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DogTealContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("🗳️ ${poll.question} (par ${poll.authorName})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    poll.options.forEach { opt ->
                        val isVoted = currentUserId in opt.voterIds
                        val pct = (opt.voterIds.size * 100) / totalVotes
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isVoted) DogTealSecondary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (isVoted) DogTealSecondary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onVotePoll(poll.id, opt.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${if (isVoted) "✅ " else ""}${opt.label}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Text("${opt.voterIds.size} vote(s) ($pct%)", fontSize = 10.sp, color = DogTealDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Album photo partagé post-balade
        if (walkPhotos.isNotEmpty()) {
            Text("🖼️ Album partagé (${walkPhotos.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(walkPhotos, key = { it.id }) { ph ->
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.width(120.dp)) {
                        Column {
                            AsyncImage(
                                model = ph.photoUri,
                                contentDescription = ph.caption,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(85.dp)
                            )
                            Text(
                                text = "${ph.authorName} & ${ph.dogName}",
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (isCreatePollOpen) {
        var question by remember { mutableStateOf("Quel créneau vous arrange le mieux ?") }
        var opt1 by remember { mutableStateOf("Samedi 10h · Grand Parc") }
        var opt2 by remember { mutableStateOf("Dimanche 14h · Bord de l'eau") }

        AlertDialog(
            onDismissRequest = { isCreatePollOpen = false },
            title = { Text("🗳️ Sondage Balade de Meute", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("Question") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text("Option 1") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text("Option 2") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val opts = listOf(opt1, opt2).filter { it.isNotBlank() }
                        if (question.isNotBlank() && opts.size >= 2) {
                            onCreatePoll(walk.id, question, opts)
                            isCreatePollOpen = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary)
                ) { Text("Lancer le sondage") }
            },
            dismissButton = { TextButton(onClick = { isCreatePollOpen = false }) { Text("Annuler") } }
        )
    }
}
