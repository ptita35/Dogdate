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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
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
import com.example.model.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDialog(
    currentCriteria: FilterCriteria,
    totalMatchingProfiles: Int,
    allProfiles: List<DatingProfile> = emptyList(),
    onDismiss: () -> Unit,
    onApply: (FilterCriteria) -> Unit,
    onReset: () -> Unit
) {
    var selectedBreeds by remember { mutableStateOf(currentCriteria.selectedBreeds) }
    var ageRange by remember { mutableStateOf(currentCriteria.minDogAge..currentCriteria.maxDogAge) }
    var maxDistance by remember { mutableFloatStateOf(currentCriteria.maxDistanceKm) }
    var selectedSizes by remember { mutableStateOf(currentCriteria.selectedSizes) }
    var selectedEnergies by remember { mutableStateOf(currentCriteria.selectedEnergies) }
    var onlySterilized by remember { mutableStateOf(currentCriteria.onlySterilized) }
    var onlySociableWithMales by remember { mutableStateOf(currentCriteria.onlySociableWithMales) }
    var onlySociableWithFemales by remember { mutableStateOf(currentCriteria.onlySociableWithFemales) }
    var onlySociableWithBigDogs by remember { mutableStateOf(currentCriteria.onlySociableWithBigDogs) }
    var onlySociableWithSmallDogs by remember { mutableStateOf(currentCriteria.onlySociableWithSmallDogs) }
    var onlyNonReactive by remember { mutableStateOf(currentCriteria.onlyNonReactive) }
    var onlyGoodWithKids by remember { mutableStateOf(currentCriteria.onlyGoodWithKids) }
    var selectedTemperaments by remember { mutableStateOf(currentCriteria.selectedTemperaments) }
    var selectedPlayStyles by remember { mutableStateOf(currentCriteria.selectedPlayStyles) }
    var sortBy by remember { mutableStateOf(currentCriteria.sortBy) }
    var selectedCity by remember { mutableStateOf(currentCriteria.selectedCity) }
    var petOwnershipFilter by remember { mutableStateOf(currentCriteria.petOwnershipFilter) }

    val realTimeMatchingCount by remember(
        allProfiles, selectedBreeds, ageRange, maxDistance, selectedSizes,
        selectedEnergies, onlySterilized, onlySociableWithMales, onlySociableWithFemales,
        onlySociableWithBigDogs, onlySociableWithSmallDogs, onlyNonReactive,
        onlyGoodWithKids, selectedTemperaments, selectedPlayStyles, selectedCity, petOwnershipFilter
    ) {
        derivedStateOf {
            if (allProfiles.isEmpty()) totalMatchingProfiles
            else allProfiles.count { profile ->
                val ownershipMatch = when (petOwnershipFilter) {
                    PetOwnershipFilter.TOUS -> true
                    PetOwnershipFilter.AVEC_ANIMAL -> profile.human.hasPet
                    PetOwnershipFilter.SANS_ANIMAL -> !profile.human.hasPet
                }
                val hasDogSpecificFilters = selectedBreeds.isNotEmpty() ||
                        ageRange.start > 0f || ageRange.endInclusive < 15f ||
                        selectedSizes.isNotEmpty() ||
                        selectedEnergies.isNotEmpty() ||
                        onlySterilized ||
                        onlySociableWithMales ||
                        onlySociableWithFemales ||
                        onlySociableWithBigDogs ||
                        onlySociableWithSmallDogs ||
                        onlyNonReactive ||
                        onlyGoodWithKids ||
                        selectedTemperaments.isNotEmpty() ||
                        selectedPlayStyles.isNotEmpty()

                val dogFiltersMatch = if (!profile.human.hasPet) {
                    !hasDogSpecificFilters
                } else {
                    val breedMatch = selectedBreeds.isEmpty() || profile.dog.breed in selectedBreeds
                    val ageYears = profile.dog.ageYears.toFloat()
                    val ageMatch = ageYears >= ageRange.start && ageYears <= ageRange.endInclusive
                    val sizeMatch = selectedSizes.isEmpty() || profile.dog.size in selectedSizes
                    val energyMatch = selectedEnergies.isEmpty() || profile.dog.energy in selectedEnergies
                    val sterilMatch = !onlySterilized || profile.dog.isSterilized
                    val maleMatch = !onlySociableWithMales || profile.dog.isSociableWithMales
                    val femaleMatch = !onlySociableWithFemales || profile.dog.isSociableWithFemales
                    val bigDogMatch = !onlySociableWithBigDogs || profile.dog.isSociableWithBigDogs
                    val smallDogMatch = !onlySociableWithSmallDogs || profile.dog.isSociableWithSmallDogs
                    val nonReactiveMatch = !onlyNonReactive || profile.dog.yellowRibbon == YellowRibbonStatus.TRES_SOCIABLE
                    val kidsMatch = !onlyGoodWithKids || profile.dog.goodWithKids
                    val temperamentMatch = selectedTemperaments.isEmpty() ||
                            profile.dog.temperament.any { it in selectedTemperaments }
                    val playStyleMatch = selectedPlayStyles.isEmpty() || profile.dog.playStyle in selectedPlayStyles

                    breedMatch && ageMatch && sizeMatch && energyMatch && sterilMatch &&
                            maleMatch && femaleMatch && bigDogMatch && smallDogMatch && nonReactiveMatch &&
                            kidsMatch && temperamentMatch && playStyleMatch
                }

                val distanceMatch = profile.human.distanceKm <= maxDistance
                val cityMatch = selectedCity == "Toute la France" ||
                        selectedCity == "Tous les secteurs" ||
                        profile.human.city.contains(selectedCity.substringBefore(" ("), ignoreCase = true) ||
                        selectedCity.contains(profile.human.city.substringBefore(" ("), ignoreCase = true)

                ownershipMatch && dogFiltersMatch && distanceMatch && cityMatch
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .testTag("filter_dialog"),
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
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(DogCoralLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = null,
                                tint = DogCoralPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Filtres & Tri des Chiens",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Énergie, compatibilité enfants & tempérament",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_filter_button")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Scrollable content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {

                    // ==========================================
                    // 0. PROFILS AVEC OU SANS ANIMAL
                    // ==========================================
                    Column {
                        Text(
                            text = "🐾 Profils avec ou sans animal",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Choisissez si vous souhaitez voir des personnes avec un animal, sans animal qui aiment les animaux, ou les deux",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            PetOwnershipFilter.entries.forEach { option ->
                                val isSelected = petOwnershipFilter == option
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) DogTealContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { petOwnershipFilter = option }
                                        .testTag("filter_ownership_${option.name}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(option.emoji, fontSize = 18.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = option.label,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) DogTealDark else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { petOwnershipFilter = option },
                                            colors = RadioButtonDefaults.colors(selectedColor = DogTealSecondary)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // ==========================================
                    // 1. TRIER LES CHIENS (SORT BY)
                    // ==========================================
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "↕️ Trier les profils de chiens par",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Choisissez l'ordre d'affichage prioritaire",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            DogSortOption.entries.forEach { option ->
                                val isSelected = sortBy == option
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) DogCoralLight else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { sortBy = option }
                                        .testTag("sort_option_${option.name}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(option.emoji, fontSize = 18.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = option.label,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) DogCoralDark else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { sortBy = option },
                                            colors = RadioButtonDefaults.colors(selectedColor = DogCoralPrimary)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // ==========================================
                    // 2. NIVEAU D'ÉNERGIE (DOG ENERGY)
                    // ==========================================
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⚡ Niveau d'énergie souhaité",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            if (selectedEnergies.isNotEmpty()) {
                                TextButton(onClick = { selectedEnergies = emptySet() }) {
                                    Text("Tous", fontSize = 12.sp, color = DogCoralPrimary)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (selectedEnergies.isEmpty()) "Tous niveaux d'énergie acceptés" else "${selectedEnergies.size} niveau(x) sélectionné(s)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (energy in DogEnergy.entries) {
                                val isSelected = energy in selectedEnergies
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedEnergies = if (isSelected) selectedEnergies - energy else selectedEnergies + energy
                                    },
                                    label = {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 4.dp)) {
                                            Text(energy.emoji, fontSize = 16.sp)
                                            Text(
                                                text = energy.label.substringBefore(" /"),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DogCoralLight,
                                        selectedLabelColor = DogCoralDark
                                    ),
                                    modifier = Modifier.weight(1f).testTag("filter_energy_${energy.name}")
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // ==========================================
                    // 2.5 STYLE DE JEU DU CHIEN (COMPATIBILITÉ SANS MAUVAISE SURPRISE)
                    // ==========================================
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🎮 Style de jeu du toutou",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            if (selectedPlayStyles.isNotEmpty()) {
                                TextButton(onClick = { selectedPlayStyles = emptySet() }) {
                                    Text("Tous", fontSize = 12.sp, color = DogCoralPrimary)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Filtrez pour trouver des chiens au style de jeu compatible (évite d'effrayer les chiens doux ou calmes)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            DogPlayStyle.entries.forEach { style ->
                                val isSelected = style in selectedPlayStyles
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) Color(style.badgeColorHex).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, Color(style.badgeColorHex)) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedPlayStyles = if (isSelected) selectedPlayStyles - style else selectedPlayStyles + style
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(style.emoji, fontSize = 18.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = style.label,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) Color(style.badgeColorHex) else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = style.description,
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Checkbox(
                                            checked = isSelected,
                                            onCheckedChange = { checked ->
                                                selectedPlayStyles = if (checked) selectedPlayStyles + style else selectedPlayStyles - style
                                            },
                                            colors = CheckboxDefaults.colors(checkedColor = Color(style.badgeColorHex))
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // ==========================================
                    // 3. COMPATIBILITÉ AVEC LES ENFANTS
                    // ==========================================
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (onlyGoodWithKids) DogTealContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onlyGoodWithKids = !onlyGoodWithKids }
                            .testTag("filter_good_with_kids_toggle")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (onlyGoodWithKids) DogTealSecondary else DogTealContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("👶", fontSize = 20.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Chiens compatibles avec les enfants",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (onlyGoodWithKids) DogTealDark else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Filtre les chiens doux, patients et sociables en présence d'enfants",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = onlyGoodWithKids,
                                onCheckedChange = { onlyGoodWithKids = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = DogTealSecondary,
                                    checkedTrackColor = DogTealContainer
                                ),
                                modifier = Modifier.testTag("switch_good_with_kids")
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // ==========================================
                    // 4. TEMPÉRAMENT DU CHIEN
                    // ==========================================
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🎭 Tempérament du chien",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            if (selectedTemperaments.isNotEmpty()) {
                                TextButton(onClick = { selectedTemperaments = emptySet() }) {
                                    Text("Tous", fontSize = 12.sp, color = DogCoralPrimary)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (selectedTemperaments.isEmpty()) "Tous les tempéraments acceptés" else "${selectedTemperaments.size} tempérament(s) sélectionné(s)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Grid of temperament chips
                        val temperamentChunks = DogDatingData.COMMON_TEMPERAMENTS.chunked(3)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (row in temperamentChunks) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    for (trait in row) {
                                        val isSelected = trait in selectedTemperaments
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                selectedTemperaments = if (isSelected) {
                                                    selectedTemperaments - trait
                                                } else {
                                                    selectedTemperaments + trait
                                                }
                                            },
                                            label = {
                                                Text(
                                                    text = trait,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = DogAmberLight,
                                                selectedLabelColor = DogAmberDark
                                            ),
                                            modifier = Modifier.weight(1f).testTag("temperament_chip_$trait")
                                        )
                                    }
                                    // Balance row if less than 3 items
                                    repeat(3 - row.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // ==========================================
                    // 5. GABARIT DU CHIEN
                    // ==========================================
                    Column {
                        Text(
                            text = "⚖️ Gabarit du chien",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (size in DogSize.entries) {
                                val isSelected = size in selectedSizes
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedSizes = if (isSelected) selectedSizes - size else selectedSizes + size
                                    },
                                    label = {
                                        Column {
                                            Text(size.label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(size.weightInfo, fontSize = 10.sp)
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // ==========================================
                    // 6. DISTANCE MAX & GÉOLOCALISATION
                    // ==========================================
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "📍 Distance géographique max",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "${maxDistance.toInt()} km",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DogTealSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Slider(
                            value = maxDistance,
                            onValueChange = { maxDistance = it },
                            valueRange = 1f..50f,
                            steps = 49,
                            colors = SliderDefaults.colors(
                                thumbColor = DogTealSecondary,
                                activeTrackColor = DogTealSecondary,
                                inactiveTrackColor = DogTealContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Filtre les chiens selon leur proximité GPS pour faciliter les rencontres au parc.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Ville / Secteur en France",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(DogDatingData.CITIES) { city ->
                                val isSelected = selectedCity == city
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedCity = city },
                                    label = { Text(city, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DogTealContainer,
                                        selectedLabelColor = DogTealDark
                                    )
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // ==========================================
                    // 7. ÂGE DU CHIEN
                    // ==========================================
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🎂 Âge du chien",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            val minAgeText = if (ageRange.start.toInt() == 0) "Chiot (< 1 an)" else "${ageRange.start.toInt()} ans"
                            val maxAgeText = if (ageRange.endInclusive >= 14f) "15+ ans" else "${ageRange.endInclusive.toInt()} ans"
                            Text(
                                text = "$minAgeText - $maxAgeText",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DogCoralPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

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
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // ==========================================
                    // 8. STÉRILISATION
                    // ==========================================
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onlySterilized = !onlySterilized }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🐾 Chiens stérilisés uniquement",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Évite les tensions entre congénères entiers",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = onlySterilized,
                            onCheckedChange = { onlySterilized = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = DogCoralPrimary, checkedTrackColor = DogCoralLight)
                        )
                    }

                    // 8b. SOCIABILITÉ MÂLES
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onlySociableWithMales = !onlySociableWithMales }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🐕 Sociable avec les mâles",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Ne propose que des toutous bienveillants avec les mâles",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = onlySociableWithMales,
                            onCheckedChange = { onlySociableWithMales = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = DogCoralPrimary, checkedTrackColor = DogCoralLight)
                        )
                    }

                    // 8c. SOCIABILITÉ FEMELLES
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onlySociableWithFemales = !onlySociableWithFemales }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🐩 Sociable avec les femelles",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Ne propose que des toutous calmes avec les femelles",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = onlySociableWithFemales,
                            onCheckedChange = { onlySociableWithFemales = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = DogCoralPrimary, checkedTrackColor = DogCoralLight)
                        )
                    }

                    // 8d. SOCIABILITÉ PETITS CHIENS
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onlySociableWithSmallDogs = !onlySociableWithSmallDogs }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🐾 Sociable petits chiens",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Approche douce et pas de prédation envers les petits gabarits",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = onlySociableWithSmallDogs,
                            onCheckedChange = { onlySociableWithSmallDogs = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = DogCoralPrimary, checkedTrackColor = DogCoralLight)
                        )
                    }

                    // 8e. NON RÉACTIF (RUBAN VERT)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onlyNonReactive = !onlyNonReactive }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🟢 Chiens très sociables & non réactifs",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Uniquement des toutous avec ruban vert (approche très facile)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = onlyNonReactive,
                            onCheckedChange = { onlyNonReactive = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = DogCoralPrimary, checkedTrackColor = DogCoralLight)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Footer Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier
                            .weight(0.4f)
                            .testTag("reset_filter_button")
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Effacer", fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            val newCriteria = FilterCriteria(
                                selectedBreeds = selectedBreeds,
                                minDogAge = ageRange.start,
                                maxDogAge = ageRange.endInclusive,
                                maxDistanceKm = maxDistance,
                                selectedSizes = selectedSizes,
                                selectedEnergies = selectedEnergies,
                                onlySterilized = onlySterilized,
                                onlySociableWithMales = onlySociableWithMales,
                                onlySociableWithFemales = onlySociableWithFemales,
                                onlySociableWithBigDogs = onlySociableWithBigDogs,
                                onlySociableWithSmallDogs = onlySociableWithSmallDogs,
                                onlyNonReactive = onlyNonReactive,
                                onlyGoodWithKids = onlyGoodWithKids,
                                selectedTemperaments = selectedTemperaments,
                                selectedPlayStyles = selectedPlayStyles,
                                sortBy = sortBy,
                                selectedCity = selectedCity,
                                petOwnershipFilter = petOwnershipFilter
                            )
                            onApply(newCriteria)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                        modifier = Modifier
                            .weight(0.6f)
                            .testTag("apply_filter_button")
                    ) {
                        Text(
                            text = "Voir les profils ($realTimeMatchingCount)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
