package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DogDatingData
import com.example.location.GoogleMapsHelper
import com.example.location.LocationHelper
import com.example.model.*
import com.example.ui.UserProfileData
import com.example.ui.components.AvatarOrPhotoImage
import com.example.ui.components.GoogleWalkCheckInDialog
import com.example.ui.components.PawHeatCheckBanner
import com.example.ui.components.PendingActionsHomeBanner
import com.example.ui.components.WalkCompatibilityCard
import com.example.ui.theme.*

/**
 * Interface épurée, grande lisibilité et gros boutons pour le Mode Simplifié :
 * regroupe Check-in en parc, lieu de RDV & validation des balades, toutous en balade autour
 * et signalement rapide de dangers.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimplifiedWalkAndCheckInScreen(
    userProfile: UserProfileData,
    currentUserId: String,
    activeParkCheckIn: DogWalkCheckIn?,
    liveParkCheckIns: List<DogWalkCheckIn>,
    matches: List<MatchItem>,
    collectiveWalks: List<CollectiveWalk>,
    dangerAlerts: List<DangerAlert>,
    userLatitude: Double,
    userLongitude: Double,
    canineWeather: CanineWeatherInfo = DogDatingData.DEFAULT_CANINE_WEATHER,
    pendingWalkProposalsCount: Int = 0,
    unreadChatsCount: Int = 0,
    onOpenChats: () -> Unit = {},
    onStartParkCheckIn: (parkName: String, durationMinutes: Int, note: String, latitude: Double?, longitude: Double?, isGoogleVerified: Boolean, distanceMeters: Int?) -> Unit,
    onStopParkCheckIn: () -> Unit,
    onProposeWalk: (DatingProfile) -> Unit,
    onRespondToWalkProposal: (matchId: String, walkId: String?, accept: Boolean) -> Unit,
    onOpenChat: (MatchItem) -> Unit,
    onJoinCollectiveWalk: (String) -> Unit,
    onLeaveCollectiveWalk: (String) -> Unit,
    onOpenReportDanger: () -> Unit,
    onConfirmDanger: (String) -> Unit,
    onResolveDanger: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val cardBg = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
    val tealInk = if (isDark) DarkModeTealText else DogTealDark
    val tealSurface = if (isDark) DarkModeTealContainer else DogTealContainer
    val coralInk = if (isDark) DarkModeCoralText else DogCoralDark
    val coralSurface = if (isDark) DarkModeCoralContainer else DogCoralLight
    val amberInk = if (isDark) DarkModeAmberText else DogAmberDark
    val amberSurface = if (isDark) DarkModeAmberContainer else DogAmberLight

    var isFullCheckInDialogOpen by remember { mutableStateOf(false) }
    var quickPlaceQuery by remember(userProfile.favoriteWalkSpot) {
        mutableStateOf(userProfile.favoriteWalkSpot.ifBlank { "" })
    }
    var quickDurationMinutes by remember { mutableIntStateOf(45) }

    val nearbySpots = remember(userLatitude, userLongitude, userProfile.locality, quickPlaceQuery) {
        val q = quickPlaceQuery.trim()
        val base = if (q.isNotBlank()) {
            DogDatingData.FRANCE_PARK_SPOTS.filter {
                it.name.contains(q, ignoreCase = true) || it.sector.contains(q, ignoreCase = true)
            }
        } else {
            DogDatingData.FRANCE_PARK_SPOTS.sortedBy { spot ->
                LocationHelper.calculateDistanceKm(userLatitude, userLongitude, spot.latitude, spot.longitude)
            }
        }
        base.take(5)
    }

    val walkEligibleMatches = remember(matches) {
        MatchSafetyHelper.filterWalkEligibleMatches(matches)
    }
    val scheduledWalks = remember(walkEligibleMatches) {
        walkEligibleMatches.mapNotNull { m -> m.scheduledWalk?.let { m to it } }
    }
    val activeDangers = remember(dangerAlerts) {
        dangerAlerts.filter { !it.isResolved }
    }

    if (isFullCheckInDialogOpen) {
        GoogleWalkCheckInDialog(
            userDogName = userProfile.activeWalkDog?.name ?: userProfile.dogName,
            initialLatitude = userLatitude.takeIf { it != 0.0 },
            initialLongitude = userLongitude.takeIf { it != 0.0 },
            canineWeather = canineWeather,
            onDismiss = { isFullCheckInDialogOpen = false },
            onConfirmCheckIn = { park, dur, note, lat, lon, isGoogle, distMeters ->
                onStartParkCheckIn(park, dur, note, lat, lon, isGoogle, distMeters)
                isFullCheckInDialogOpen = false
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("simplified_walk_checkin_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // En-tête clair et direct
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = cardBg,
                tonalElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "🌳 Check-in & Balade",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Indiquez votre lieu de balade, retrouvez vos amis au parc et validez vos rendez-vous.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (pendingWalkProposalsCount > 0 || unreadChatsCount > 0) {
            item {
                PendingActionsHomeBanner(
                    pendingWalkProposalsCount = pendingWalkProposalsCount,
                    unreadChatsCount = unreadChatsCount,
                    onOpenChats = onOpenChats
                )
            }
        }

        // 1. BLOC PRINCIPAL : MON CHECK-IN BALADE
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (activeParkCheckIn != null) tealSurface else cardBg
                ),
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (activeParkCheckIn != null) DogTealSecondary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth().testTag("simplified_checkin_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (activeParkCheckIn != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = DogTealSecondary,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("🟢", fontSize = 20.sp)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Vous êtes en balade !",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = tealInk
                                )
                                Text(
                                    text = "📍 ${activeParkCheckIn.parkName} • ${activeParkCheckIn.remainingMinutes} min",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    GoogleMapsHelper.openAreaMap(
                                        context = context,
                                        latitude = activeParkCheckIn.latitude,
                                        longitude = activeParkCheckIn.longitude,
                                        query = activeParkCheckIn.parkName
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 50.dp)
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Carte", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Button(
                                onClick = {
                                    onStopParkCheckIn()
                                    Toast.makeText(context, "Balade terminée 🐾", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .testTag("simplified_stop_checkin_btn")
                            ) {
                                Text("Terminer", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    } else {
                        PawHeatCheckBanner(canineWeather = canineWeather)

                        Text(
                            text = "📍 Démarrer mon Check-in",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = quickPlaceQuery,
                            onValueChange = { quickPlaceQuery = it },
                            label = { Text("Lieu de balade ou adresse de RDV") },
                            placeholder = { Text("Ex: Parc du Thabor, Parc de la Tête d'Or...") },
                            leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = DogTealSecondary) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("simplified_rdv_input")
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(nearbySpots) { spot ->
                                FilterChip(
                                    selected = quickPlaceQuery.equals(spot.name, ignoreCase = true),
                                    onClick = { quickPlaceQuery = spot.name },
                                    label = { Text("${spot.name} (${spot.sector})", fontSize = 12.sp) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(30, 45, 60).forEach { mins ->
                                FilterChip(
                                    selected = quickDurationMinutes == mins,
                                    onClick = { quickDurationMinutes = mins },
                                    label = { Text("$mins min", fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DogTealSecondary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val chosenPlace = quickPlaceQuery.trim()
                                    .ifBlank { nearbySpots.firstOrNull()?.name ?: "Parc à proximité" }
                                val matchedSpot = DogDatingData.FRANCE_PARK_SPOTS.firstOrNull {
                                    it.name.equals(chosenPlace, ignoreCase = true) ||
                                        chosenPlace.contains(it.name, ignoreCase = true)
                                }
                                onStartParkCheckIn(
                                    chosenPlace,
                                    quickDurationMinutes,
                                    "En balade à $chosenPlace, rejoignez-nous ! 🐾",
                                    matchedSpot?.latitude ?: userLatitude.takeIf { it != 0.0 },
                                    matchedSpot?.longitude ?: userLongitude.takeIf { it != 0.0 },
                                    false,
                                    null
                                )
                                Toast.makeText(context, "🟢 Check-in activé à $chosenPlace", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("simplified_start_checkin_btn")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Activer mon Check-in", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }

                        TextButton(
                            onClick = { isFullCheckInDialogOpen = true },
                            modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Détecter ma position GPS exacte", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // 2. BALADES & VALIDATIONS EN COURS
        item {
            Text(
                text = "🤝 Mes balades & lieux de RDV",
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (scheduledWalks.isNotEmpty()) {
            items(scheduledWalks, key = { it.second.id }) { (match, walk) ->
                val isPending = walk.status == WalkStatus.PROPOSEE
                val canIValidate = isPending && (walk.proposerId.isBlank() || walk.proposerId != currentUserId)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(
                        1.5.dp,
                        when (walk.status) {
                            WalkStatus.PROPOSEE -> amberInk.copy(alpha = 0.6f)
                            WalkStatus.CONFIRMEE -> DogTealSecondary.copy(alpha = 0.6f)
                            WalkStatus.ANNULEE -> coralInk.copy(alpha = 0.5f)
                            WalkStatus.TERMINEE -> MaterialTheme.colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("simplified_walk_card_${walk.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = when (walk.status) {
                                    WalkStatus.PROPOSEE -> amberSurface
                                    WalkStatus.CONFIRMEE -> tealSurface
                                    WalkStatus.ANNULEE -> coralSurface
                                    WalkStatus.TERMINEE -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            ) {
                                Text(
                                    text = walk.status.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (walk.status) {
                                        WalkStatus.PROPOSEE -> amberInk
                                        WalkStatus.CONFIRMEE -> tealInk
                                        WalkStatus.ANNULEE -> coralInk
                                        WalkStatus.TERMINEE -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Text(
                                text = walk.dateTime,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = tealInk
                            )
                        }

                        Text(
                            text = "🐾 ${walk.dogName} & ${walk.partnerName}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "📍 Lieu de RDV : ${walk.location}",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (canIValidate) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onRespondToWalkProposal(match.id, walk.id, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("simplified_accept_walk_${walk.id}")
                                ) {
                                    Text("Accepter ✅", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onRespondToWalkProposal(match.id, walk.id, false) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = coralInk),
                                    border = BorderStroke(1.dp, coralInk),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("simplified_decline_walk_${walk.id}")
                                ) {
                                    Text("Refuser ❌", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else if (isPending) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = amberSurface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "⏳ En attente que ${walk.partnerName} valide ce lieu de RDV.",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = amberInk,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        if (walk.status == WalkStatus.CONFIRMEE) {
                            WalkCompatibilityCard(
                                userProfile = userProfile,
                                partnerProfile = match.profile
                            )
                        }

                        OutlinedButton(
                            onClick = { onOpenChat(match) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ouvrir la discussion", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        } else if (walkEligibleMatches.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aucune balade planifiée. Likez des profils dans Découverte puis proposez un parc de RDV !",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        // Proposer une balade rapide avec choix de lieu de RDV à un match existant (hors compte admin officiel)
        if (walkEligibleMatches.isNotEmpty()) {
            items(walkEligibleMatches.take(4), key = { "invite_${it.id}" }) { match ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val photo = match.profile.allCardPhotos.firstOrNull()?.first ?: match.profile.dog.photoUris.firstOrNull()
                            if (!photo.isNullOrBlank()) {
                                AvatarOrPhotoImage(
                                    model = photo,
                                    contentDescription = match.profile.dog.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(match.profile.dog.breed.emoji, fontSize = 24.sp)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${match.profile.human.name} & ${match.profile.dog.name}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = match.profile.human.city.ifBlank { "France" },
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { onProposeWalk(match.profile) },
                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Lieu de RDV 📍", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. TOUTOUS EN BALADE AUTOUR DE VOUS
        if (liveParkCheckIns.isNotEmpty()) {
            item {
                Text(
                    text = "🐶 En balade en ce moment (${liveParkCheckIns.size})",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            items(liveParkCheckIns.take(5), key = { it.id }) { checkIn ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("🐾", fontSize = 24.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${checkIn.dogName} (${checkIn.humanName})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "📍 ${checkIn.parkName} • ${checkIn.remainingMinutes} min restantes",
                                fontSize = 13.sp,
                                color = tealInk
                            )
                            if (checkIn.note.isNotBlank()) {
                                Text(
                                    text = checkIn.note,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        FilledTonalButton(
                            onClick = {
                                GoogleMapsHelper.openAreaMap(
                                    context = context,
                                    latitude = checkIn.latitude,
                                    longitude = checkIn.longitude,
                                    query = checkIn.parkName
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Y aller", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 4. BALADES DE GROUPE RAPIDES
        if (collectiveWalks.isNotEmpty()) {
            item {
                Text(
                    text = "🐕‍🦺 Balades de groupe",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            items(collectiveWalks.take(3), key = { it.id }) { walk ->
                val isJoined = currentUserId in walk.registeredUserIds
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(walk.title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("📍 ${walk.locationName} • ${walk.dateTimeDisplay}", fontSize = 13.sp, color = tealInk)
                            Text("👥 ${walk.registeredUserIds.size}/${walk.maxDogs} participants", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = {
                                if (isJoined) onLeaveCollectiveWalk(walk.id) else onJoinCollectiveWalk(walk.id)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isJoined) MaterialTheme.colorScheme.surfaceVariant else DogTealSecondary,
                                contentColor = if (isJoined) MaterialTheme.colorScheme.onSurface else Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(if (isJoined) "Quitter" else "Rejoindre", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 5. VIGILANCE & SIGNALEMENT DE DANGER EN 1 CLIC
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                border = BorderStroke(1.5.dp, Color(0xFFE65100).copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚠️ Dangers locaux (${activeDangers.size})",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Button(
                            onClick = onOpenReportDanger,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("simplified_report_danger_btn")
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Signaler", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (activeDangers.isEmpty()) {
                        Text(
                            text = "✅ Aucun danger actif signalé près de vous.",
                            fontSize = 13.sp,
                            color = tealInk,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        activeDangers.take(3).forEach { alert ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(alert.type.badgeColorHex).copy(alpha = if (isDark) 0.18f else 0.10f),
                                border = BorderStroke(1.dp, Color(alert.type.badgeColorHex).copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${alert.type.emoji} ${alert.title}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "📍 ${alert.sector} • ${alert.locationDetails}",
                                        fontSize = 12.sp,
                                        color = tealInk
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilledTonalButton(
                                            onClick = { onConfirmDanger(alert.id) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.heightIn(min = 44.dp)
                                        ) {
                                            Text("👍 Confirmer (${alert.confirmationsCount})", fontSize = 12.sp)
                                        }
                                        TextButton(
                                            onClick = { onResolveDanger(alert.id) },
                                            modifier = Modifier.heightIn(min = 44.dp)
                                        ) {
                                            Text("Résolu ✅", fontSize = 12.sp, color = tealInk)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
