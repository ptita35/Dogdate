package com.example.ui.components

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.location.GoogleMapsHelper
import com.example.model.CollectiveWalk
import com.example.model.DangerAlert
import com.example.model.DatingProfile
import com.example.model.DogParkSpot
import com.example.model.DogWalkCheckIn
import com.example.model.YellowRibbonStatus
import com.example.ui.theme.DogAmberLight
import com.example.ui.theme.DogAmberTertiary
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealContainer
import com.example.ui.theme.DogTealDark
import com.example.ui.theme.DogTealSecondary

sealed interface NearbyMapSelection {
    data class ProfileSelection(val profile: DatingProfile, val distanceKm: Double) : NearbyMapSelection
    data class CheckInSelection(val checkIn: DogWalkCheckIn) : NearbyMapSelection
    data class WalkSelection(val walk: CollectiveWalk) : NearbyMapSelection
    data class SpotSelection(val spot: DogParkSpot) : NearbyMapSelection
    data class DangerSelection(val alert: DangerAlert) : NearbyMapSelection
}

/**
 * Carte d'aperçu interactive affichée au bas de la vue OpenStreetMap du Mode Basique
 * lorsqu'un marqueur (utilisateur, check-in en direct, balade de groupe, parc ou danger) est touché.
 */
@Composable
fun NearbyMapSelectionCard(
    selection: NearbyMapSelection,
    context: Context,
    currentUserId: String,
    onDismiss: () -> Unit,
    onOpenDetails: (DatingProfile) -> Unit,
    onLikeProfile: (DatingProfile) -> Unit,
    onProposeWalk: (DatingProfile) -> Unit,
    onAddToFavorites: (DatingProfile) -> Unit,
    onJoinCollectiveWalk: (String) -> Unit,
    onLeaveCollectiveWalk: (String) -> Unit,
    onConfirmDanger: (String) -> Unit,
    onResolveDanger: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("nearby_map_selection_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            when (selection) {
                is NearbyMapSelection.ProfileSelection -> {
                    val profile = selection.profile
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 48.dp, top = 14.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.clickable { onOpenDetails(profile) }
                        ) {
                            val primaryPhoto = profile.allCardPhotos.firstOrNull()?.first
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Color(profile.human.avatarBgColorHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!primaryPhoto.isNullOrBlank()) {
                                    AvatarOrPhotoImage(
                                        model = primaryPhoto,
                                        contentDescription = "Photo de ${profile.human.name}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(if (profile.human.hasPet) profile.dog.breed.emoji else "💚", fontSize = 24.sp)
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (profile.human.hasPet) {
                                        "${profile.human.name} & ${profile.dog.name}"
                                    } else {
                                        "${profile.human.name}, ${profile.human.age} ans"
                                    },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${if (profile.human.hasPet) "${profile.dog.displayBreed} • " else "Sans animal • "}📍 ${String.format("%.1f", selection.distanceKm)} km",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                PresenceStatusPill(
                                    lastActiveAtMillis = profile.human.lastActiveAtMillis,
                                    isOnline = profile.human.isOnline
                                )
                            }
                        }

                        if (profile.human.hasPet && profile.dog.yellowRibbon != YellowRibbonStatus.TRES_SOCIABLE) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(profile.dog.yellowRibbon.badgeBgColorHex)
                            ) {
                                Text(
                                    text = "${profile.dog.yellowRibbon.emoji} ${profile.dog.yellowRibbon.label}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(profile.dog.yellowRibbon.ribbonColorHex),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onLikeProfile(profile) },
                                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("nearby_map_like_button")
                            ) {
                                Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Aimer", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = { onProposeWalk(profile) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("nearby_map_walk_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Balade", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            IconButton(
                                onClick = { onAddToFavorites(profile) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(DogAmberLight.copy(alpha = 0.5f), CircleShape)
                                    .testTag("nearby_map_favorite_button")
                            ) {
                                Icon(Icons.Default.Star, contentDescription = "Mettre en favoris", tint = DogAmberTertiary)
                            }
                        }
                    }
                }

                is NearbyMapSelection.CheckInSelection -> {
                    val checkIn = selection.checkIn
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 48.dp, top = 14.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DogTealContainer
                        ) {
                            Text(
                                text = "🟢 EN BALADE EN DIRECT • ${checkIn.remainingMinutes} min restantes",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DogTealDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "${checkIn.dogName} (${checkIn.dogBreed}) — ${checkIn.humanName}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "📍 ${checkIn.parkName}",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DogTealSecondary
                        )
                        if (checkIn.note.isNotBlank()) {
                            Text(
                                text = "\"${checkIn.note}\"",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = {
                                GoogleMapsHelper.openAreaMap(
                                    context = context,
                                    latitude = checkIn.latitude,
                                    longitude = checkIn.longitude,
                                    query = checkIn.parkName
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("nearby_map_checkin_go_button")
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Rejoindre ce parc", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                is NearbyMapSelection.WalkSelection -> {
                    val walk = selection.walk
                    val isJoined = currentUserId in walk.registeredUserIds
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 48.dp, top = 14.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "🐕‍🦺 ${walk.title}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "📍 ${walk.locationName} • ${walk.dateTimeDisplay}",
                            fontSize = 12.5.sp,
                            color = DogTealSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "👥 ${walk.registeredUserIds.size}/${walk.maxDogs} participants • Organisé par ${walk.organizerName}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    if (isJoined) onLeaveCollectiveWalk(walk.id) else onJoinCollectiveWalk(walk.id)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isJoined) MaterialTheme.colorScheme.surfaceVariant else DogTealSecondary,
                                    contentColor = if (isJoined) MaterialTheme.colorScheme.onSurface else Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("nearby_map_join_walk_button")
                            ) {
                                Text(if (isJoined) "Se désinscrire" else "Rejoindre", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    GoogleMapsHelper.openAreaMap(
                                        context = context,
                                        latitude = walk.latitude,
                                        longitude = walk.longitude,
                                        query = walk.locationName
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Y aller", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                is NearbyMapSelection.SpotSelection -> {
                    val spot = selection.spot
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 48.dp, top = 14.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${spot.type.emoji} ${spot.name}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "📍 ${spot.sector} • ${spot.type.label}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (spot.shortDesc.isNotBlank()) {
                            Text(
                                text = spot.shortDesc,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        FilledTonalButton(
                            onClick = {
                                GoogleMapsHelper.openAreaMap(
                                    context = context,
                                    latitude = spot.latitude,
                                    longitude = spot.longitude,
                                    query = spot.name
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Itinéraire vers ce lieu", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                is NearbyMapSelection.DangerSelection -> {
                    val alert = selection.alert
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 48.dp, top = 14.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "⚠️ ${alert.type.emoji} ${alert.title}",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD32F2F)
                        )
                        Text(
                            text = "📍 ${alert.sector} • ${alert.locationDetails}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (alert.description.isNotBlank()) {
                            Text(
                                text = alert.description,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            FilledTonalButton(
                                onClick = { onConfirmDanger(alert.id) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("👍 Confirmer (${alert.confirmationsCount})", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    onResolveDanger(alert.id)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Résolu ✅", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .testTag("nearby_map_selection_close")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Fermer l'aperçu",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
