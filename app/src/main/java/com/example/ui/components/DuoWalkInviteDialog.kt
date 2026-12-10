package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DogDatingData
import com.example.data.WeatherSpotService
import com.example.model.DatingProfile
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuoWalkInviteDialog(
    targetProfile: DatingProfile,
    userLat: Double? = null,
    userLon: Double? = null,
    onDismiss: () -> Unit,
    onConfirmWalk: (location: String, dateTime: String, notes: String) -> Unit
) {
    val suggestedSpot = remember(targetProfile, userLat, userLon) {
        WeatherSpotService.suggestBestSpot(
            userLat = userLat,
            userLon = userLon,
            partnerLat = targetProfile.human.latitude,
            partnerLon = targetProfile.human.longitude
        )
    }

    val isDarkSurface = MaterialTheme.colorScheme.surface.let {
        (it.red * 0.299f + it.green * 0.587f + it.blue * 0.114f) < 0.5f
    }
    val coralBg = if (isDarkSurface) DarkModeCoralContainer else DogCoralLight
    val coralFg = if (isDarkSurface) DarkModeCoralText else DogCoralDark
    val tealBg = if (isDarkSurface) DarkModeTealContainer else DogTealContainer
    val tealFg = if (isDarkSurface) DarkModeTealText else DogTealDark

    var rdvQuery by remember { mutableStateOf("") }
    var selectedLocation by remember { mutableStateOf(suggestedSpot.spotName) }
    var customLocation by remember { mutableStateOf("") }
    var selectedTimeSlot by remember { mutableStateOf("Samedi à 15h00") }
    var customDateTime by remember { mutableStateOf("") }
    var walkNotes by remember { mutableStateOf("Rencontre en terrain neutre avec laisse détendue et friandises !") }

    val searchableSpots = remember(rdvQuery, targetProfile) {
        val allNames = (
            listOf(suggestedSpot.spotName) +
                targetProfile.human.favoriteSpots +
                DogDatingData.FRANCE_PARK_SPOTS.map { "${it.name} (${it.sector})" } +
                DogDatingData.POPULAR_WALK_SPOTS
            ).distinct()
        val q = rdvQuery.trim()
        if (q.isBlank()) allNames.take(10)
        else allNames.filter { it.contains(q, ignoreCase = true) }.take(10)
    }

    val presetTimes = listOf(
        "Ce soir à 18h30",
        "Demain à 11h00",
        "Samedi à 15h00",
        "Dimanche matin à 10h30",
        "Dimanche à 16h00"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f)
                .clip(RoundedCornerShape(24.dp))
                .testTag("duo_walk_invite_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(tealBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                contentDescription = null,
                                tint = tealFg,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Proposer une Balade Duo",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "avec ${targetProfile.human.name} & ${targetProfile.dog.name}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_invite_dialog")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Body Form
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Dog info reminder
                    Card(
                        colors = CardDefaults.cardColors(containerColor = coralBg),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🐕", fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${targetProfile.dog.name} (${targetProfile.dog.breed.displayName})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = coralFg
                                )
                                Text(
                                    text = "Âge : ${targetProfile.dog.displayAge} • ${targetProfile.dog.energy.label}",
                                    fontSize = 12.sp,
                                    color = coralFg.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    // 1. Lieu de rendez-vous
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = tealFg, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Choisir le lieu de RDV ou de balade", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        // CARTE SUGGESTION MÉTÉO & DISTANCE
                        Card(
                            colors = CardDefaults.cardColors(containerColor = tealBg),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedLocation = suggestedSpot.spotName
                                    customLocation = ""
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "💡 Suggéré selon météo & distance",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = tealFg
                                    )
                                    Surface(
                                        color = DogTealSecondary,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = suggestedSpot.weatherBadge,
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = suggestedSpot.spotName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = suggestedSpot.reason,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "📍 ${suggestedSpot.distanceInfo}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = tealFg
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = rdvQuery,
                            onValueChange = { rdvQuery = it },
                            label = { Text("Rechercher un parc ou une ville en France") },
                            placeholder = { Text("Ex: Thabor, Tête d'Or, Vincennes, Lyon...") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Parcs et lieux de RDV :", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(searchableSpots) { spot ->
                                val isSelected = selectedLocation == spot && customLocation.isEmpty()
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedLocation = spot
                                        customLocation = ""
                                    },
                                    label = { Text(spot, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = tealBg,
                                        selectedLabelColor = tealFg
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customLocation,
                            onValueChange = { customLocation = it },
                            label = { Text("Ou saisissez une adresse / point de RDV précis") },
                            placeholder = { Text("Ex: Entrée Sud du Parc, devant la fontaine") },
                            modifier = Modifier.fillMaxWidth().testTag("duo_walk_custom_location_input"),
                            singleLine = true
                        )
                    }

                    // 2. Date et Heure
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Schedule, contentDescription = null, tint = tealFg, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Date et Heure souhaitées", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(presetTimes) { slot ->
                                val isSelected = selectedTimeSlot == slot && customDateTime.isEmpty()
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedTimeSlot = slot
                                        customDateTime = ""
                                    },
                                    label = { Text(slot, fontSize = 12.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customDateTime,
                            onValueChange = { customDateTime = it },
                            label = { Text("Ou précisez un autre jour/horaire") },
                            placeholder = { Text("Ex: Vendredi 17h30") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    // 3. Message / Notes
                    Column {
                        Text("Message d'invitation", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = walkNotes,
                            onValueChange = { walkNotes = it },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 3
                        )
                    }

                    // Pending Validation Notice + Dog Safety Tip
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDarkSurface) DarkModeAmberContainer else DogAmberLight
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("⏳", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Validation requise : la balade restera « En attente » jusqu'à ce que ${targetProfile.human.name} l'accepte.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDarkSurface) DarkModeAmberText else DogAmberDark
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Footer button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = {
                            val finalLocation = customLocation.trim().ifBlank { selectedLocation }
                            val finalDateTime = customDateTime.trim().ifBlank { selectedTimeSlot }
                            onConfirmWalk(finalLocation, finalDateTime, walkNotes)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_duo_walk_invite")
                    ) {
                        Text(
                            text = "Envoyer la proposition (en attente) ⏳",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
