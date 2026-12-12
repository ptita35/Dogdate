package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.ui.platform.LocalContext
import com.example.data.DogDatingData
import com.example.location.LocationHelper
import com.example.model.*
import com.example.ui.UserProfileData
import com.example.ui.components.AvatarOrPhotoImage
import com.example.ui.components.GoogleWalkCheckInDialog
import com.example.ui.components.InteractiveDogMapCard
import com.example.ui.components.MapGeolocatedProfile
import com.example.ui.components.MapTargetFilter
import com.example.ui.components.NearbyMapHelper
import com.example.ui.components.NearbyMapSelection
import com.example.ui.components.NearbyMapSelectionCard
import com.example.ui.components.PresenceStatusPill
import com.example.ui.theme.*

/**
 * Écran affichant une liste de profils de chiens compatibles autour de l'utilisateur
 * en utilisant la fonction utilitaire de géolocalisation Firestore.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NearbyDogsScreen(
    nearbyProfiles: List<DatingProfile>,
    isLoading: Boolean,
    currentRadiusKm: Double,
    selectedBreedFilter: DogBreed?,
    minDogAge: Int?,
    maxDogAge: Int?,
    userLatitude: Double?,
    userLongitude: Double?,
    onRadiusChange: (Double) -> Unit,
    onBreedFilterChange: (DogBreed?) -> Unit,
    onDogAgeRangeChange: (Int?, Int?) -> Unit,
    onLikeProfile: (DatingProfile) -> Unit,
    onOpenDetails: (DatingProfile) -> Unit,
    onProposeWalk: (DatingProfile) -> Unit,
    onAddToFavorites: (DatingProfile) -> Unit,
    fallbackProfiles: List<DatingProfile> = emptyList(),
    showMapToggle: Boolean = true,
    currentUserId: String = "",
    userProfile: UserProfileData = UserProfileData(),
    liveParkCheckIns: List<DogWalkCheckIn> = emptyList(),
    collectiveWalks: List<CollectiveWalk> = emptyList(),
    dangerAlerts: List<DangerAlert> = emptyList(),
    activeParkCheckIn: DogWalkCheckIn? = null,
    favoriteSpotIds: Set<String> = emptySet(),
    canineWeather: CanineWeatherInfo = DogDatingData.DEFAULT_CANINE_WEATHER,
    onRequestLocation: () -> Unit = {},
    onStartParkCheckIn: (parkName: String, durationMinutes: Int, note: String, latitude: Double?, longitude: Double?, isGoogleVerified: Boolean, distanceMeters: Int?) -> Unit = { _, _, _, _, _, _, _ -> },
    onJoinCollectiveWalk: (String) -> Unit = {},
    onLeaveCollectiveWalk: (String) -> Unit = {},
    onConfirmDanger: (String) -> Unit = {},
    onResolveDanger: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val safeCenter = remember(userLatitude, userLongitude) {
        NearbyMapHelper.resolveSafeMapCenter(userLatitude, userLongitude)
    }
    val hasLiveGps = (userLatitude != null && userLongitude != null && (userLatitude != 0.0 || userLongitude != 0.0))
    val displayLat = safeCenter.first
    val displayLon = safeCenter.second
    var isMapViewSelected by remember { mutableStateOf(false) }
    var mapTargetFilter by remember { mutableStateOf(MapTargetFilter.TOUT) }
    var mapSelection by remember { mutableStateOf<NearbyMapSelection?>(null) }
    var isCheckInDialogOpen by remember { mutableStateOf(false) }
    var isFiltersExpanded by remember { mutableStateOf(false) }
    var isAroundMeDropdownExpanded by remember { mutableStateOf(false) }
    var isLegendVisible by remember { mutableStateOf(false) }
    var focusFilter by remember { mutableStateOf("ALL") } // ALL, WITH_PET, NO_PET
    var sortByAffinity by remember { mutableStateOf(false) }
    var showOutsideRadius by remember { mutableStateOf(false) }
    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale

    val displayedProfiles = remember(nearbyProfiles, focusFilter, sortByAffinity) {
        val filtered = when (focusFilter) {
            "WITH_PET" -> nearbyProfiles.filter { it.human.hasPet }
            "NO_PET" -> nearbyProfiles.filter { !it.human.hasPet }
            else -> nearbyProfiles
        }
        if (sortByAffinity) {
            filtered.sortedByDescending { it.compatibilityPercentage }
        } else {
            filtered.sortedBy { it.human.distanceKm }
        }
    }

    val filteredFallbackProfiles = remember(fallbackProfiles, focusFilter, sortByAffinity) {
        val filtered = when (focusFilter) {
            "WITH_PET" -> fallbackProfiles.filter { it.human.hasPet }
            "NO_PET" -> fallbackProfiles.filter { !it.human.hasPet }
            else -> fallbackProfiles
        }
        if (sortByAffinity) {
            filtered.sortedByDescending { it.compatibilityPercentage }
        } else {
            filtered.sortedBy { it.human.distanceKm }
        }
    }
    val effectiveProfiles = if (displayedProfiles.isNotEmpty() || !showOutsideRadius) {
        displayedProfiles
    } else {
        filteredFallbackProfiles
    }
    val isShowingOutsideRadiusBanner = displayedProfiles.isEmpty() && showOutsideRadius && effectiveProfiles.isNotEmpty()
    val geolocatedProfilesForMap = remember(effectiveProfiles, fallbackProfiles, displayLat, displayLon) {
        val source = if (effectiveProfiles.isNotEmpty()) effectiveProfiles else fallbackProfiles
        source.map { profile ->
            val coords = LocationHelper.getProfileCoordinates(profile.human.latitude, profile.human.longitude, profile.id)
            val dist = NearbyMapHelper.haversineDistanceKm(displayLat, displayLon, coords.first, coords.second)
            MapGeolocatedProfile(
                profile = profile,
                latitude = coords.first,
                longitude = coords.second,
                distanceKm = dist
            )
        }.sortedBy { it.distanceKm }
    }
    val liveWalkersBadgeCount = remember(liveParkCheckIns, collectiveWalks) {
        NearbyMapHelper.filterLiveCheckIns(liveParkCheckIns).size +
            collectiveWalks.count { it.latitude != 0.0 && it.longitude != 0.0 }
    }

    if (isCheckInDialogOpen) {
        GoogleWalkCheckInDialog(
            userDogName = userProfile.activeWalkDog?.name ?: userProfile.dogName,
            initialLatitude = userLatitude?.takeIf { it != 0.0 },
            initialLongitude = userLongitude?.takeIf { it != 0.0 },
            canineWeather = canineWeather,
            onDismiss = { isCheckInDialogOpen = false },
            onConfirmCheckIn = { park, dur, note, lat, lon, isGoogle, distMeters ->
                onStartParkCheckIn(park, dur, note, lat, lon, isGoogle, distMeters)
                isCheckInDialogOpen = false
            }
        )
    }

    val aroundMeLabel = remember(currentRadiusKm, focusFilter, sortByAffinity) {
        val scope = when {
            currentRadiusKm <= 2.0 -> "Quartier (${currentRadiusKm.toInt()} km)"
            currentRadiusKm <= 6.0 -> "Autour de moi (${currentRadiusKm.toInt()} km)"
            else -> "Secteur (${currentRadiusKm.toInt()} km)"
        }
        val focusSuffix = when (focusFilter) {
            "WITH_PET" -> " · Avec chien"
            "NO_PET" -> " · Sans animal"
            else -> ""
        }
        val sortSuffix = if (sortByAffinity) " · Affinité" else ""
        "$scope$focusSuffix$sortSuffix"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("nearby_dogs_screen")
    ) {
        // Barre de filtres compacte sur 1 ligne (dépliable au clic pour afficher les profils immédiatement)
        val ageSummary = when {
            minDogAge == null && maxDogAge == null -> "Tous âges"
            minDogAge == 0 -> "Chiots"
            minDogAge == 1 -> "1-3 ans"
            minDogAge == 4 -> "4-7 ans"
            else -> "8+ ans"
        }
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { isFiltersExpanded = !isFiltersExpanded }
                        .testTag("nearby_compact_filter_bar"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("📍", fontSize = 15.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${currentRadiusKm.toInt()} km · $ageSummary · ${effectiveProfiles.size} profil(s)${if (hasLiveGps) " 🟢" else ""}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    FilledTonalButton(
                        onClick = { isFiltersExpanded = !isFiltersExpanded },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("nearby_collapse_toggle_button")
                    ) {
                        Text(
                            text = if (isFiltersExpanded) "Replier" else "Filtres",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = if (isFiltersExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isFiltersExpanded) "Replier les filtres" else "Déplier les filtres",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Sélecteur Liste / Carte OpenStreetMap en temps réel (Mode Basique)
                if (showMapToggle) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                            .testTag("nearby_view_mode_row"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = !isMapViewSelected,
                            onClick = { isMapViewSelected = false },
                            label = {
                                Text(
                                    text = "📋 Liste (${effectiveProfiles.size})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DogCoralPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("nearby_view_mode_list")
                        )
                        FilterChip(
                            selected = isMapViewSelected,
                            onClick = { isMapViewSelected = true },
                            label = {
                                Text(
                                    text = if (liveWalkersBadgeCount > 0) {
                                        "🗺️ Carte live ($liveWalkersBadgeCount)"
                                    } else {
                                        "🗺️ Carte OSM"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DogTealSecondary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("nearby_view_mode_map")
                        )
                    }
                }

                AnimatedVisibility(visible = isFiltersExpanded) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val lonDir = if (displayLon >= 0) "E" else "O"
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (hasLiveGps) {
                                    "Rencontres près de ${String.format("%.3f", displayLat)}°N, ${String.format("%.3f", kotlin.math.abs(displayLon))}°$lonDir"
                                } else {
                                    "Rencontres partout en France (GPS en attente)"
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilledTonalButton(
                                    onClick = { isLegendVisible = !isLegendVisible },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("nearby_legend_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.HelpOutline,
                                        contentDescription = "Légende",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Légende", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = DogTealContainer
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.NearMe,
                                            contentDescription = null,
                                            tint = DogTealDark,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "GPS 🟢",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DogTealDark
                                        )
                                    }
                                }
                            }
                        }

                        // Menu déroulant "Autour de moi" (Rayon, Profil & Tri)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { isAroundMeDropdownExpanded = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("nearby_around_me_dropdown_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null,
                            tint = DogCoralPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Autour de moi : $aroundMeLabel",
                            fontSize = 13.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isAroundMeDropdownExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Ouvrir le menu Autour de moi"
                        )
                    }

                    DropdownMenu(
                        expanded = isAroundMeDropdownExpanded,
                        onDismissRequest = { isAroundMeDropdownExpanded = false },
                        modifier = Modifier
                            .widthIn(min = 260.dp, max = 340.dp)
                            .testTag("nearby_around_me_dropdown_menu")
                    ) {
                        Text(
                            text = "📍 RAYON AUTOUR DE MOI",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DogCoralDark,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                        listOf(
                            2.0 to "Dans mon quartier (2 km)",
                            5.0 to "Autour de moi (5 km)",
                            10.0 to "Ville & alentours (10 km)",
                            20.0 to "Métropole (20 km)",
                            35.0 to "Grand secteur (35 km)"
                        ).forEach { (radius, label) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        fontWeight = if (currentRadiusKm.toInt() == radius.toInt()) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                leadingIcon = {
                                    if (currentRadiusKm.toInt() == radius.toInt()) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = DogCoralPrimary)
                                    }
                                },
                                onClick = {
                                    onRadiusChange(radius)
                                    isAroundMeDropdownExpanded = false
                                }
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        Text(
                            text = "👥 PROFILS RECHERCHÉS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DogTealDark,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                        listOf(
                            "ALL" to "Tous les passionné(e)s",
                            "WITH_PET" to "Personnes avec chien",
                            "NO_PET" to "Sans animal (aime les animaux)"
                        ).forEach { (key, label) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        fontWeight = if (focusFilter == key) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                leadingIcon = {
                                    if (focusFilter == key) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = DogTealSecondary)
                                    }
                                },
                                onClick = {
                                    focusFilter = key
                                    isAroundMeDropdownExpanded = false
                                }
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        Text(
                            text = "↕️ TRI DES RÉSULTATS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                        DropdownMenuItem(
                            text = { Text("Les plus proches d'abord", fontWeight = if (!sortByAffinity) FontWeight.Bold else FontWeight.Normal) },
                            leadingIcon = {
                                if (!sortByAffinity) Icon(Icons.Default.Check, contentDescription = null, tint = DogCoralPrimary)
                            },
                            onClick = {
                                sortByAffinity = false
                                isAroundMeDropdownExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Meilleure affinité d'abord", fontWeight = if (sortByAffinity) FontWeight.Bold else FontWeight.Normal) },
                            leadingIcon = {
                                if (sortByAffinity) Icon(Icons.Default.Check, contentDescription = null, tint = DogCoralPrimary)
                            },
                            onClick = {
                                sortByAffinity = true
                                isAroundMeDropdownExpanded = false
                            }
                        )
                    }
                }

                AnimatedVisibility(visible = isLegendVisible) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nearby_legend_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Légende À proximité", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DogCoralDark)
                            Text("• 📍 Distance : éloignement estimé autour de votre position", fontSize = 11.5.sp, lineHeight = 15.sp)
                            Text("• ✨ Affinité : compatibilité entre vous deux et vos attentes animales", fontSize = 11.5.sp, lineHeight = 15.sp)
                            Text("• ❤️ Aimer : liker la personne pour démarrer une discussion", fontSize = 11.5.sp, lineHeight = 15.sp)
                            Text("• 🐾 Balade : proposer une rencontre autour d'une promenade", fontSize = 11.5.sp, lineHeight = 15.sp)
                            Text("• ⭐ Favori : enregistrer discrètement sans pression", fontSize = 11.5.sp, lineHeight = 15.sp)
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Contrôle fin du Rayon en kilomètres (Slider interactif + puces responsives)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ajuster le rayon :",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${currentRadiusKm.toInt()} km",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DogCoralPrimary
                        )
                    }

                    Slider(
                        value = currentRadiusKm.toFloat(),
                        onValueChange = { onRadiusChange(it.toDouble()) },
                        valueRange = 1f..50f,
                        steps = 48,
                        colors = SliderDefaults.colors(
                            thumbColor = DogCoralPrimary,
                            activeTrackColor = DogCoralPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nearby_radius_slider")
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(2.0, 5.0, 10.0, 20.0, 30.0).forEach { r ->
                            val isSel = currentRadiusKm.toInt() == r.toInt()
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) DogCoralPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .widthIn(min = 52.dp)
                                    .clickable { onRadiusChange(r) }
                            ) {
                                Text(
                                    text = "${r.toInt()} km",
                                    fontSize = 12.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Filtre par Tranche d'Âge du compagnon (FlowRow adaptatif pour grande police)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Âge du compagnon (optionnel) :",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val ageOptions = listOf(
                            Triple("Tous", null, null),
                            Triple("Chiots (<1 an)", 0, 1),
                            Triple("Jeunes (1-3 ans)", 1, 3),
                            Triple("Adultes (4-7 ans)", 4, 7),
                            Triple("Seniors (8+ ans)", 8, 20)
                        )
                        ageOptions.forEach { (label, min, max) ->
                            val isSelected = minDogAge == min && maxDogAge == max
                            FilterChip(
                                selected = isSelected,
                                onClick = { onDogAgeRangeChange(min, max) },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
                    }
                }
            }
        }

        // Indicateur de chargement / statut hors rayon uniquement quand nécessaire (pour afficher les profils immédiatement)
        if (isLoading || isShowingOutsideRadiusBanner) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isShowingOutsideRadiusBanner) {
                    Text(
                        text = "${effectiveProfiles.size} profil(s) affichés (hors rayon ${currentRadiusKm.toInt()} km)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DogCoralDark
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                if (isLoading) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Recherche Firestore...", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        if (isShowingOutsideRadiusBanner) {
            Surface(
                color = DogTealContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🌍 Profils les plus proches affichés hors rayon (${currentRadiusKm.toInt()} km)",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DogTealDark,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { showOutsideRadius = false },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Masquer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Vue Carte OpenStreetMap en temps réel (Mode Basique) ou Liste des profils géolocalisés
        if (showMapToggle && isMapViewSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("nearby_osm_map_container")
            ) {
                InteractiveDogMapCard(
                    userLatitude = displayLat,
                    userLongitude = displayLon,
                    currentUserId = currentUserId,
                    spots = DogDatingData.FRANCE_PARK_SPOTS,
                    geolocatedProfiles = geolocatedProfilesForMap,
                    liveParkCheckIns = liveParkCheckIns,
                    collectiveWalks = collectiveWalks,
                    favoriteSpotIds = favoriteSpotIds,
                    selectedRoute = null,
                    mapTargetFilter = mapTargetFilter,
                    onMapTargetFilterChange = { mapTargetFilter = it },
                    selectedProfileId = (mapSelection as? NearbyMapSelection.ProfileSelection)?.profile?.id,
                    selectedCheckInId = (mapSelection as? NearbyMapSelection.CheckInSelection)?.checkIn?.id,
                    selectedCollectiveWalkId = (mapSelection as? NearbyMapSelection.WalkSelection)?.walk?.id,
                    activeParkCheckIn = activeParkCheckIn,
                    onSelectSpot = { spot ->
                        mapSelection = NearbyMapSelection.SpotSelection(spot)
                    },
                    onSelectProfile = { profile ->
                        val dist = geolocatedProfilesForMap.find { it.profile.id == profile.id }?.distanceKm ?: profile.human.distanceKm
                        mapSelection = NearbyMapSelection.ProfileSelection(profile, dist)
                    },
                    onSelectCheckIn = { checkIn ->
                        mapSelection = NearbyMapSelection.CheckInSelection(checkIn)
                    },
                    onSelectCollectiveWalk = { walk ->
                        mapSelection = NearbyMapSelection.WalkSelection(walk)
                    },
                    dangerAlerts = dangerAlerts,
                    selectedDangerId = (mapSelection as? NearbyMapSelection.DangerSelection)?.alert?.id,
                    onSelectDanger = { alert ->
                        mapSelection = NearbyMapSelection.DangerSelection(alert)
                    },
                    onRequestLocation = onRequestLocation,
                    onOpenCheckInModal = { isCheckInDialogOpen = true },
                    fillAvailableHeight = true,
                    showLiveStatusBar = true
                )

                androidx.compose.animation.AnimatedVisibility(
                    visible = mapSelection != null,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 8.dp, end = 8.dp, bottom = 68.dp)
                ) {
                    mapSelection?.let { rawSelection ->
                        val freshSelection = when (rawSelection) {
                            is NearbyMapSelection.ProfileSelection -> {
                                val latest = geolocatedProfilesForMap.find { it.profile.id == rawSelection.profile.id }
                                if (latest != null) NearbyMapSelection.ProfileSelection(latest.profile, latest.distanceKm) else rawSelection
                            }
                            is NearbyMapSelection.CheckInSelection -> {
                                val latest = NearbyMapHelper.filterLiveCheckIns(liveParkCheckIns)
                                    .find { it.id == rawSelection.checkIn.id }
                                if (latest != null) NearbyMapSelection.CheckInSelection(latest) else rawSelection
                            }
                            is NearbyMapSelection.WalkSelection -> {
                                val latest = collectiveWalks.find { it.id == rawSelection.walk.id }
                                if (latest != null) NearbyMapSelection.WalkSelection(latest) else rawSelection
                            }
                            is NearbyMapSelection.DangerSelection -> {
                                val latest = dangerAlerts.find { it.id == rawSelection.alert.id && !it.isResolved }
                                if (latest != null) NearbyMapSelection.DangerSelection(latest) else rawSelection
                            }
                            is NearbyMapSelection.SpotSelection -> rawSelection
                        }
                        NearbyMapSelectionCard(
                            selection = freshSelection,
                            context = context,
                            currentUserId = currentUserId,
                            onDismiss = { mapSelection = null },
                            onOpenDetails = onOpenDetails,
                            onLikeProfile = onLikeProfile,
                            onProposeWalk = onProposeWalk,
                            onAddToFavorites = onAddToFavorites,
                            onJoinCollectiveWalk = onJoinCollectiveWalk,
                            onLeaveCollectiveWalk = onLeaveCollectiveWalk,
                            onConfirmDanger = onConfirmDanger,
                            onResolveDanger = onResolveDanger
                        )
                    }
                }
            }
        } else if (effectiveProfiles.isEmpty() && !isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = DogAmberLight.copy(alpha = 0.5f),
                        modifier = Modifier.size(80.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("📡", fontSize = 38.sp)
                        }
                    }
                    Text(
                        text = "Aucun profil dans un rayon de ${currentRadiusKm.toInt()} km",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Text(
                        text = "Essayez d'élargir le rayon via le menu « Autour de moi » ou affichez les membres disponibles même au-delà.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (filteredFallbackProfiles.isNotEmpty()) {
                            Button(
                                onClick = { showOutsideRadius = true },
                                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("nearby_show_outside_radius_button")
                            ) {
                                Text("📍 Voir les ${filteredFallbackProfiles.size} profil(s) les plus proches (hors rayon)")
                            }
                        }
                        FilledTonalButton(
                            onClick = { onRadiusChange((currentRadiusKm + 10.0).coerceAtMost(50.0)) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Élargir à +10 km")
                        }
                        OutlinedButton(
                            onClick = {
                                focusFilter = "ALL"
                                onBreedFilterChange(null)
                                onDogAgeRangeChange(null, null)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Tous les filtres")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(effectiveProfiles, key = { it.id }) { profile ->
                    NearbyDogCard(
                        profile = profile,
                        fontScale = fontScale,
                        onOpenDetails = { onOpenDetails(profile) },
                        onLike = { onLikeProfile(profile) },
                        onProposeWalk = { onProposeWalk(profile) },
                        onAddToFavorites = { onAddToFavorites(profile) }
                    )
                }
            }
        }
    }
}

/**
 * Carte mettant en avant la rencontre humaine autour de la passion animale,
 * avec photo dégagée et infos adaptées aux grandes polices système.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NearbyDogCard(
    profile: DatingProfile,
    fontScale: Float = 1f,
    onOpenDetails: () -> Unit,
    onLike: () -> Unit,
    onProposeWalk: () -> Unit,
    onAddToFavorites: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("nearby_dog_card_${profile.id}")
            .clickable { onOpenDetails() }
    ) {
        Column {
            // Zone Image épurée : Distance + Affinité + Prénom/Âge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                val primaryPhoto = profile.allCardPhotos.firstOrNull()?.first
                if (!primaryPhoto.isNullOrBlank()) {
                    AvatarOrPhotoImage(
                        model = primaryPhoto,
                        contentDescription = "Photo de ${profile.human.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(profile.human.avatarBgColorHex)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (profile.human.hasPet) profile.dog.breed.emoji else "💚", fontSize = 64.sp)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.40f),
                                0.45f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.80f)
                            )
                        )
                )

                // Badges haut
                FlowRow(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DogTealDark.copy(alpha = 0.88f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("📍", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${profile.human.distanceKm} km",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DogCoralPrimary.copy(alpha = 0.92f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("✨", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${profile.compatibilityPercentage}% affinité",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    PresenceStatusPill(
                        lastActiveAtMillis = profile.human.lastActiveAtMillis,
                        isOnline = profile.human.isOnline,
                        onDarkImage = true
                    )
                }

                // Bas de photo épuré : Prénom & Âge de la personne
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${profile.human.name}, ${profile.human.age} ans ${profile.human.gender.emoji}",
                        fontSize = 21.sp,
                        lineHeight = 25.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Corps de la carte : Humain en premier + Compagnon ensuite (zéro chevauchement)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Intention & Secteur humain
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = "${profile.human.datingIntent.emoji} ${profile.human.datingIntent.label}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(profile.human.datingIntent.badgeColorHex)
                        )
                        if (profile.human.profession.isNotBlank()) {
                            Text(
                                text = profile.human.profession,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = DogCoralPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = profile.human.city,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Situation animale concise
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DogTealContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (!profile.human.hasPet) {
                            Text(
                                text = "💚 Sans animal • Passionné(e) d'animaux",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DogTealDark
                            )
                        } else if (profile.dogs.size > 1) {
                            Text(
                                text = "🐾 Compagnons (${profile.dogs.size}) : ${profile.dogs.joinToString(" • ") { "${it.name} (${it.displayAge}, ${it.displayBreed})" }}",
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DogTealDark
                            )
                        } else {
                            Text(
                                text = "🐾 Compagnon : ${profile.dog.name}, ${profile.dog.displayAge} • ${profile.dog.displayBreed} ${profile.dog.breed.emoji}",
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DogTealDark
                            )
                        }
                    }
                }

                // Caractéristiques clés
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (profile.human.hasPet) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text("⚖️ ${profile.dog.size.label}", fontSize = 10.sp) }
                        )
                        SuggestionChip(
                            onClick = {},
                            label = { Text("${profile.dog.energy.emoji} ${profile.dog.energy.label.substringBefore(" /")}", fontSize = 10.sp) }
                        )
                        SuggestionChip(
                            onClick = {},
                            label = { Text("👶 ${if (profile.dog.goodWithKids) "Enfants OK" else "Adultes"}", fontSize = 10.sp) }
                        )
                    } else {
                        SuggestionChip(
                            onClick = {},
                            label = { Text("💚 Aime les animaux", fontSize = 10.sp) }
                        )
                        SuggestionChip(
                            onClick = {},
                            label = { Text("${profile.human.petPartnerPreference.emoji} ${profile.human.petPartnerPreference.shortLabel}", fontSize = 10.sp) }
                        )
                    }
                }

                // Boutons d'action responsives
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onLike,
                        colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f, fill = true)
                            .widthIn(min = 115.dp)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Aimer ❤️", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }

                    FilledTonalButton(
                        onClick = onProposeWalk,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f, fill = true)
                            .widthIn(min = 115.dp)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Balade 🐾", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }

                    if (fontScale < 1.3f) {
                        IconButton(
                            onClick = onAddToFavorites,
                            modifier = Modifier
                                .background(DogAmberLight.copy(alpha = 0.5f), CircleShape)
                                .size(48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = "Mettre en favoris", tint = DogAmberTertiary)
                        }

                        IconButton(
                            onClick = onOpenDetails,
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                .size(48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = "Voir profil complet", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onAddToFavorites,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("⭐ Favori", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = onOpenDetails,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("ℹ️ Détails", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
