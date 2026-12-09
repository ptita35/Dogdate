package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.*
import com.example.ui.theme.*

/**
 * Interface de recherche avancée permettant de filtrer les chiens potentiels par :
 * - Race (sélection multiple ou recherche textuelle instantanée)
 * - Âge (tranche de 0 à 15 ans avec RangeSlider)
 * - Distance géographique (1 à 50 km avec Slider interactif)
 * avec mise à jour en temps réel de la liste des profils.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedSearchView(
    allProfiles: List<DatingProfile>,
    initialCriteria: FilterCriteria,
    onApplyFilterAndSwipe: (FilterCriteria) -> Unit,
    onOpenDetails: (DatingProfile) -> Unit,
    onLikeProfile: (DatingProfile) -> Unit,
    onAddToFavorites: (DatingProfile) -> Unit,
    onProposeWalk: (DatingProfile) -> Unit,
    onClose: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // État local des filtres de recherche en temps réel
    var searchQuery by remember { mutableStateOf("") }
    var selectedBreeds by remember { mutableStateOf(initialCriteria.selectedBreeds) }
    var ageRange by remember { mutableStateOf(initialCriteria.minDogAge..initialCriteria.maxDogAge) }
    var maxDistanceKm by remember { mutableFloatStateOf(initialCriteria.maxDistanceKm) }
    var selectedSizes by remember { mutableStateOf(initialCriteria.selectedSizes) }
    var selectedEnergies by remember { mutableStateOf(initialCriteria.selectedEnergies) }
    var onlyGoodWithKids by remember { mutableStateOf(initialCriteria.onlyGoodWithKids) }
    var onlySterilized by remember { mutableStateOf(initialCriteria.onlySterilized) }
    var sortBy by remember { mutableStateOf(initialCriteria.sortBy) }
    var areExtraFiltersExpanded by remember { mutableStateOf(false) }

    // Calcul en TEMPS RÉEL de la liste des profils correspondants
    val filteredProfiles by remember(
        allProfiles,
        searchQuery,
        selectedBreeds,
        ageRange,
        maxDistanceKm,
        selectedSizes,
        selectedEnergies,
        onlyGoodWithKids,
        onlySterilized,
        sortBy
    ) {
        derivedStateOf {
            val queryClean = searchQuery.trim().lowercase()

            val list = allProfiles.filter { profile ->
                // 1. Filtre par recherche textuelle (Race, Nom du chien, Ville ou Maître)
                val textMatch = queryClean.isEmpty() ||
                        profile.dog.breed.displayName.lowercase().contains(queryClean) ||
                        profile.dog.name.lowercase().contains(queryClean) ||
                        profile.human.name.lowercase().contains(queryClean) ||
                        profile.human.city.lowercase().contains(queryClean)

                // 2. Filtre par Race(s) sélectionnée(s)
                val breedMatch = selectedBreeds.isEmpty() || profile.dog.breed in selectedBreeds

                // 3. Filtre par Âge
                val ageYears = profile.dog.ageYears.toFloat()
                val ageMatch = ageYears >= ageRange.start && ageYears <= ageRange.endInclusive

                // 4. Filtre par Distance max
                val distanceMatch = profile.human.distanceKm <= maxDistanceKm

                // 5. Filtres complémentaires
                val sizeMatch = selectedSizes.isEmpty() || profile.dog.size in selectedSizes
                val energyMatch = selectedEnergies.isEmpty() || profile.dog.energy in selectedEnergies
                val kidsMatch = !onlyGoodWithKids || profile.dog.goodWithKids
                val sterilMatch = !onlySterilized || profile.dog.isSterilized

                textMatch && breedMatch && ageMatch && distanceMatch && sizeMatch && energyMatch && kidsMatch && sterilMatch
            }

            when (sortBy) {
                DogSortOption.PROXIMITY -> list.sortedBy { it.human.distanceKm }
                DogSortOption.ENERGY_ASC -> list.sortedBy { it.dog.energy.ordinal }
                DogSortOption.ENERGY_DESC -> list.sortedByDescending { it.dog.energy.ordinal }
                DogSortOption.KIDS_FIRST -> list.sortedByDescending { it.dog.goodWithKids }
                DogSortOption.COMPATIBILITY -> list.sortedByDescending { it.compatibilityPercentage }
            }
        }
    }

    val activeCount = remember(
        selectedBreeds, ageRange, maxDistanceKm, selectedSizes,
        selectedEnergies, onlyGoodWithKids, onlySterilized, searchQuery
    ) {
        var count = 0
        if (selectedBreeds.isNotEmpty()) count++
        if (ageRange.start > 0f || ageRange.endInclusive < 15f) count++
        if (maxDistanceKm < 50f) count++
        if (selectedSizes.isNotEmpty()) count++
        if (selectedEnergies.isNotEmpty()) count++
        if (onlyGoodWithKids) count++
        if (onlySterilized) count++
        if (searchQuery.isNotBlank()) count++
        count
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("advanced_search_view")
    ) {
        // En-tête de la recherche avec champ textuel
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🔍 Recherche Avancée",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    if (activeCount > 0) {
                        TextButton(
                            onClick = {
                                searchQuery = ""
                                selectedBreeds = emptySet()
                                ageRange = 0f..15f
                                maxDistanceKm = 50f
                                selectedSizes = emptySet()
                                selectedEnergies = emptySet()
                                onlyGoodWithKids = false
                                onlySterilized = false
                            },
                            modifier = Modifier.testTag("reset_all_search_filters")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = DogCoralPrimary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Réinitialiser ($activeCount)", fontSize = 12.sp, color = DogCoralPrimary)
                        }
                    }

                    if (onClose != null) {
                        IconButton(onClick = onClose) {
                            Icon(Icons.Default.Close, contentDescription = "Fermer")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Champ de recherche en temps réel par race ou nom
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Rechercher un chien, un maître ou une ville...",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Rechercher",
                            tint = DogCoralPrimary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Effacer recherche")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DogCoralPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_breed_text_field")
                )
            }
        }

        // Section des filtres interactifs (Race, Âge, Distance)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        // ==========================================
                        // 1. FILTRE PAR ÂGE (AGE RANGE)
                        // ==========================================
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🎂 Âge du chien",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            val startLabel = if (ageRange.start.toInt() == 0) "Chiot (< 1 an)" else "${ageRange.start.toInt()} ans"
                            val endLabel = if (ageRange.endInclusive >= 14.5f) "15+ ans" else "${ageRange.endInclusive.toInt()} ans"
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DogCoralLight
                            ) {
                                Text(
                                    text = "$startLabel — $endLabel",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogCoralDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        RangeSlider(
                            value = ageRange,
                            onValueChange = { range -> ageRange = range },
                            valueRange = 0f..15f,
                            steps = 14,
                            colors = SliderDefaults.colors(
                                thumbColor = DogCoralPrimary,
                                activeTrackColor = DogCoralPrimary,
                                inactiveTrackColor = DogCoralLight
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("age_range_slider")
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(14.dp))

                        // ==========================================
                        // 3. FILTRE PAR DISTANCE GÉOGRAPHIQUE
                        // ==========================================
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "📍 Distance max (Partout en France)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DogTealContainer
                            ) {
                                Text(
                                    text = "≤ ${maxDistanceKm.toInt()} km",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogTealDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Slider(
                            value = maxDistanceKm,
                            onValueChange = { maxDistanceKm = it },
                            valueRange = 1f..50f,
                            steps = 49,
                            colors = SliderDefaults.colors(
                                thumbColor = DogTealSecondary,
                                activeTrackColor = DogTealSecondary,
                                inactiveTrackColor = DogTealContainer
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("distance_slider")
                        )

                        // Raccourcis rapides de distance
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(5f, 10f, 20f, 50f).forEach { dist ->
                                val isSelected = maxDistanceKm.toInt() == dist.toInt()
                                OutlinedButton(
                                    onClick = { maxDistanceKm = dist },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) DogTealContainer else Color.Transparent
                                    ),
                                    border = BorderStroke(1.dp, if (isSelected) DogTealSecondary else MaterialTheme.colorScheme.outlineVariant),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "${dist.toInt()} km",
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) DogTealDark else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Dépliant pour les filtres supplémentaires (Énergie, Enfants, Stérilisation, Tri)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { areExtraFiltersExpanded = !areExtraFiltersExpanded }
                                .padding(vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (areExtraFiltersExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = DogCoralPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (areExtraFiltersExpanded) "Masquer les filtres détaillés" else "+ Filtres détaillés (Énergie, Enfants, Tri...)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DogCoralPrimary
                            )
                        }

                        AnimatedVisibility(visible = areExtraFiltersExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                // Tri des résultats
                                Text("Trier par priorité :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(DogSortOption.entries) { opt ->
                                        FilterChip(
                                            selected = sortBy == opt,
                                            onClick = { sortBy = opt },
                                            leadingIcon = { Text(opt.emoji, fontSize = 12.sp) },
                                            label = { Text(opt.label.substringBefore(" ("), fontSize = 11.sp) }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Niveau d'énergie
                                Text("Énergie :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    DogEnergy.entries.forEach { energy ->
                                        val isSel = energy in selectedEnergies
                                        FilterChip(
                                            selected = isSel,
                                            onClick = {
                                                selectedEnergies = if (isSel) selectedEnergies - energy else selectedEnergies + energy
                                            },
                                            label = { Text("${energy.emoji} ${energy.label.substringBefore(" /")}", fontSize = 11.sp) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Toggle Enfants
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onlyGoodWithKids = !onlyGoodWithKids }
                                ) {
                                    Text("👶 Uniquement chiens sociables avec les enfants", fontSize = 12.sp, modifier = Modifier.weight(1f))
                                    Switch(
                                        checked = onlyGoodWithKids,
                                        onCheckedChange = { onlyGoodWithKids = it }
                                    )
                                }
                            }
                        }
                    }
                }

                // Barre d'état des résultats en temps réel
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🐾", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${filteredProfiles.size} chien(s) trouvé(s)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (activeCount > 0) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "• mis à jour en direct",
                                    fontSize = 11.sp,
                                    color = DogCoralPrimary
                                )
                            }
                        }

                        if (filteredProfiles.isNotEmpty()) {
                            FilledTonalButton(
                                onClick = {
                                    val newCriteria = FilterCriteria(
                                        selectedBreeds = selectedBreeds,
                                        minDogAge = ageRange.start,
                                        maxDogAge = ageRange.endInclusive,
                                        maxDistanceKm = maxDistanceKm,
                                        selectedSizes = selectedSizes,
                                        selectedEnergies = selectedEnergies,
                                        onlySterilized = onlySterilized,
                                        onlyGoodWithKids = onlyGoodWithKids,
                                        sortBy = sortBy
                                    )
                                    onApplyFilterAndSwipe(newCriteria)
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = DogCoralPrimary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("swipe_filtered_deck_button")
                            ) {
                                Text("Parcourir ces profils 🃏", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // LISTE DES PROFILS EN TEMPS RÉEL
            if (filteredProfiles.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("🐶", fontSize = 48.sp)
                            Text(
                                text = "Aucun chien ne correspond à ces critères",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Essayez d'élargir le rayon géographique (actuellement ${maxDistanceKm.toInt()} km) ou de réinitialiser les critères.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    searchQuery = ""
                                    selectedBreeds = emptySet()
                                    ageRange = 0f..15f
                                    maxDistanceKm = 50f
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary)
                            ) {
                                Text("Réinitialiser les filtres", fontSize = 12.sp)
                            }
                        }
                    }
                }
            } else {
                items(filteredProfiles, key = { it.id }) { profile ->
                    RealtimeDogProfileCard(
                        profile = profile,
                        onOpenDetails = { onOpenDetails(profile) },
                        onLike = { onLikeProfile(profile) },
                        onAddToFavorites = { onAddToFavorites(profile) },
                        onProposeWalk = { onProposeWalk(profile) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

/**
 * Carte de profil canin dans la liste des résultats en temps réel.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RealtimeDogProfileCard(
    profile: DatingProfile,
    onOpenDetails: () -> Unit,
    onLike: () -> Unit,
    onAddToFavorites: () -> Unit,
    onProposeWalk: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onOpenDetails() }
            .testTag("realtime_profile_card_${profile.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Photo du toutou
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DogCoralLight),
                    contentAlignment = Alignment.Center
                ) {
                    val firstPhoto = profile.allCardPhotos.firstOrNull()?.first ?: profile.dog.photoUris.firstOrNull()
                    if (firstPhoto != null) {
                        AvatarOrPhotoImage(
                            model = firstPhoto,
                            contentDescription = profile.dog.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (profile.dog.imageResId != null) {
                        Image(
                            painter = painterResource(id = profile.dog.imageResId),
                            contentDescription = profile.dog.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(profile.dog.breed.emoji, fontSize = 32.sp)
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Informations principales
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = profile.dog.name,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DogTealContainer
                        ) {
                            Text(
                                text = "📍 ${profile.human.distanceKm} km",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DogTealDark,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${profile.dog.breed.emoji} ${profile.dog.breed.displayName} • ${profile.dog.displayAge}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DogCoralDark
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Maître : ${profile.human.name} (${profile.human.city.substringBefore(" (")})",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (profile.human.isCertifiedMaster) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("✅", fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Badges complémentaires
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${profile.dog.energy.emoji} ${profile.dog.energy.label.substringBefore(" /")}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                if (profile.dog.goodWithKids) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = DogAmberLight
                    ) {
                        Text(
                            text = "👶 Enfants OK",
                            fontSize = 10.sp,
                            color = DogAmberDark,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = DogCoralLight
                ) {
                    Text(
                        text = "✨ Affinité ${profile.compatibilityPercentage}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = DogCoralDark,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))

            // Boutons d'actions rapides sur chaque fiche
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenDetails,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .heightIn(min = 42.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Fiche", fontSize = 11.sp)
                }

                FilledTonalButton(
                    onClick = onProposeWalk,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = DogTealContainer, contentColor = DogTealDark),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .heightIn(min = 42.dp)
                ) {
                    Text("🐾 Balade", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                FilledTonalIconButton(
                    onClick = onAddToFavorites,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = DogAmberLight, contentColor = DogAmberDark),
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .size(42.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = "Favori secret", modifier = Modifier.size(18.dp))
                }

                Button(
                    onClick = onLike,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .heightIn(min = 42.dp)
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Aimer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
