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

    var selectedLocation by remember { mutableStateOf(suggestedSpot.spotName) }
    var customLocation by remember { mutableStateOf("") }
    var selectedTimeSlot by remember { mutableStateOf("Samedi à 15h00") }
    var customDateTime by remember { mutableStateOf("") }
    var walkNotes by remember { mutableStateOf("Rencontre en terrain neutre avec laisse détendue et friandises !") }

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
                                .background(DogTealContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                contentDescription = null,
                                tint = DogTealSecondary,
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
                        colors = CardDefaults.cardColors(containerColor = DogCoralLight),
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
                                    color = DogCoralDark
                                )
                                Text(
                                    text = "Âge : ${targetProfile.dog.displayAge} • ${targetProfile.dog.energy.label}",
                                    fontSize = 12.sp,
                                    color = DogCoralDark.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    // 1. Lieu de rendez-vous
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = DogTealSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lieu de rendez-vous", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        // CARTE SUGGESTION MÉTÉO & DISTANCE
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DogTealContainer),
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
                                        color = DogTealDark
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
                                    color = DogTealDark
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Spots recommendations
                        Text("Autres spots populaires à Rennes :", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(targetProfile.human.favoriteSpots + DogDatingData.POPULAR_WALK_SPOTS.take(4)) { spot ->
                                val isSelected = selectedLocation == spot && customLocation.isEmpty()
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedLocation = spot
                                        customLocation = ""
                                    },
                                    label = { Text(spot, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DogTealContainer,
                                        selectedLabelColor = DogTealDark
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customLocation,
                            onValueChange = { customLocation = it },
                            label = { Text("Ou entrez un lieu personnalisé") },
                            placeholder = { Text("Ex: Square des Batignolles") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    // 2. Date et Heure
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Schedule, contentDescription = null, tint = DogTealSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Date et Heure souhaitées", fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
                        Text("Message d'invitation", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = walkNotes,
                            onValueChange = { walkNotes = it },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 3
                        )
                    }

                    // Dog Safety Tip
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("💡", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Conseil balade : pour une première rencontre réussie, prévoyez une marche dynamique en parallèle avant de détacher les chiens.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            val finalLocation = customLocation.ifBlank { selectedLocation }
                            val finalDateTime = customDateTime.ifBlank { selectedTimeSlot }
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
                            text = "Envoyer la proposition de balade 🌳🐾",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
