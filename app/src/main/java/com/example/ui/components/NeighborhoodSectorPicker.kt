package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.location.NeighborhoodHelper
import com.example.location.NeighborhoodItem
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeighborhoodSectorPicker(
    selectedSector: String,
    onSectorSelected: (String) -> Unit,
    onCoordinatesDetected: ((Double, Double) -> Unit)? = null,
    modifier: Modifier = Modifier,
    label: String = "Ville / Secteur de balade (France) *"
) {
    val context = LocalContext.current
    var isExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember(selectedSector) { mutableStateOf(selectedSector) }
    var isLocating by remember { mutableStateOf(false) }
    var detectedMessage by remember { mutableStateOf<String?>(null) }

    val filteredList = remember(searchQuery) {
        NeighborhoodHelper.searchNeighborhoods(searchQuery)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Champ avec autocomplétion
        ExposedDropdownMenuBox(
            expanded = isExpanded,
            onExpandedChange = { isExpanded = it },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    onSectorSelected(it)
                    isExpanded = true
                },
                label = { Text(label) },
                placeholder = { Text("Ex: Paris, Lyon, Marseille, Bordeaux, Rennes...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Ville ou quartier",
                        tint = DogCoralPrimary
                    )
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (searchQuery.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    searchQuery = ""
                                    onSectorSelected("")
                                },
                                modifier = Modifier.size(36.dp).testTag("clear_sector_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Effacer",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded)
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true)
                    .fillMaxWidth()
                    .testTag("sector_picker_textfield")
            )

            // Dropdown de suggestions autocomplétées
            if (filteredList.isNotEmpty()) {
                ExposedDropdownMenu(
                    expanded = isExpanded,
                    onDismissRequest = { isExpanded = false },
                    modifier = Modifier.heightIn(max = 260.dp)
                ) {
                    filteredList.forEach { item ->
                        DropdownMenuItem(
                            text = {
                                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(item.emoji, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = item.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "• ${item.sectorGroup}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = item.fullName,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                searchQuery = item.name
                                onSectorSelected(item.name)
                                if (item.id.startsWith("custom_")) {
                                    NeighborhoodHelper.geocodeCityInFrance(context, item.name) { lat, lon, resolvedName ->
                                        onCoordinatesDetected?.invoke(lat, lon)
                                        if (!resolvedName.isNullOrBlank()) {
                                            detectedMessage = "📍 Ville localisée : $resolvedName"
                                        }
                                    }
                                } else {
                                    onCoordinatesDetected?.invoke(item.latitude, item.longitude)
                                }
                                isExpanded = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                            modifier = Modifier.testTag("sector_item_${item.id}")
                        )
                    }
                }
            }
        }

        // Bouton Auto-fill Google Maps / GPS
        FilledTonalButton(
            onClick = {
                isLocating = true
                detectedMessage = null
                NeighborhoodHelper.autoFillWithGpsLocation(context) { detectedItem, _ ->
                    isLocating = false
                    searchQuery = detectedItem.name
                    onSectorSelected(detectedItem.name)
                    onCoordinatesDetected?.invoke(detectedItem.latitude, detectedItem.longitude)
                    detectedMessage = "📍 Ville détectée via GPS : ${detectedItem.fullName}"
                }
            },
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_autofill_google_maps_sector")
        ) {
            if (isLocating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = DogTealSecondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Détection Google Maps en cours...", fontSize = 12.sp)
            } else {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = null,
                    tint = DogTealSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Auto-détecter ma ville (Google Maps GPS)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        // Message de confirmation de détection
        AnimatedVisibility(visible = detectedMessage != null) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = detectedMessage ?: "",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        // Puces d'accès direct aux principales villes de France
        Text(
            text = "Accès rapide aux villes de France :",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val quickPicks = listOf(
                "Paris" to "🗼 Paris",
                "Lyon" to "🦁 Lyon",
                "Marseille" to "⚓ Marseille",
                "Toulouse" to "🌸 Toulouse",
                "Bordeaux" to "🍇 Bordeaux",
                "Nantes" to "⛵ Nantes",
                "Lille" to "🧱 Lille",
                "Strasbourg" to "🦢 Strasbourg",
                "Nice" to "☀️ Nice",
                "Montpellier" to "🌞 Montpellier",
                "Rennes" to "🌳 Rennes",
                "Grenoble" to "🏔️ Grenoble"
            )
            items(quickPicks) { (code, label) ->
                FilterChip(
                    selected = searchQuery.contains(code, ignoreCase = true),
                    onClick = {
                        val item = NeighborhoodHelper.ALL_NEIGHBORHOODS.find { it.name.contains(code, ignoreCase = true) }
                        searchQuery = code
                        onSectorSelected(code)
                        if (item != null) {
                            onCoordinatesDetected?.invoke(item.latitude, item.longitude)
                        }
                    },
                    label = { Text(label, fontSize = 11.sp) },
                    modifier = Modifier.testTag("quick_chip_sector_${code.lowercase().replace(" ", "_").replace("/", "_")}")
                )
            }
        }
    }
}
