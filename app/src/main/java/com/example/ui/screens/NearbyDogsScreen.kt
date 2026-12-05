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
import com.example.model.*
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
    modifier: Modifier = Modifier
) {
    val displayLat = userLatitude ?: 48.1173
    val displayLon = userLongitude ?: -1.6778

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("nearby_dogs_screen")
    ) {
        // En-tête avec radar et géolocalisation
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = DogTealContainer,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("📍", fontSize = 22.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Autour de Vous",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Coordonnées : ${String.format("%.3f", displayLat)}°N, ${String.format("%.3f", displayLon)}°O",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DogTealContainer
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NearMe,
                                contentDescription = null,
                                tint = DogTealDark,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Localisation active 🟢",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DogTealDark
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Contrôle du Rayon en kilomètres (Slider interactif)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Rayon de recherche :",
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

                    // Puces rapides de rayon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(2.0, 5.0, 10.0, 20.0, 30.0).forEach { r ->
                            val isSel = currentRadiusKm.toInt() == r.toInt()
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSel) DogCoralPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onRadiusChange(r) }
                            ) {
                                Text(
                                    text = "${r.toInt()} km",
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Filtre par Tranche d'Âge du chien
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Âge du chien :",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                label = { Text(label, fontSize = 10.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Compteur & Statut
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${nearbyProfiles.size} profil(s) compatible(s) trouvé(s)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DogCoralDark
            )
            if (isLoading) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Recherche Firestore...", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Liste des profils géolocalisés
        if (nearbyProfiles.isEmpty() && !isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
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
                        text = "Aucun toutou dans un rayon de ${currentRadiusKm.toInt()} km",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Essayez d'élargir le rayon de recherche ou de réinitialiser le filtre de race pour découvrir plus de profils.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onRadiusChange((currentRadiusKm + 10.0).coerceAtMost(50.0)) },
                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Élargir à +10 km")
                        }
                        OutlinedButton(
                            onClick = {
                                onBreedFilterChange(null)
                                onDogAgeRangeChange(null, null)
                            },
                            shape = RoundedCornerShape(12.dp)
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
                items(nearbyProfiles, key = { it.id }) { profile ->
                    NearbyDogCard(
                        profile = profile,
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
 * Carte élégante affichant un chien compatible avec ses photos (selfie duo, maître, chien),
 * sa distance exacte Haversine, son pourcentage de compatibilité et actions rapides.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NearbyDogCard(
    profile: DatingProfile,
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
            // Zone Image principale avec badges flottants
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                val primaryPhoto = profile.allCardPhotos.firstOrNull()?.first
                if (!primaryPhoto.isNullOrBlank()) {
                    AsyncImage(
                        model = primaryPhoto,
                        contentDescription = "Photo ${profile.dog.name}",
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

                // Dégradé sombre pour texte
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.45f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.75f)
                                )
                            )
                        )
                )

                // Badge Distance en haut à gauche
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DogTealDark.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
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

                // Badge Affinité en haut à droite
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DogCoralPrimary.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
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

                // Overlay bas : Nom du chien & Race
                // Overlay bas : Prénom, Âge, Secteur/Quartier, Nom toutou, Âge toutou, Race toutou
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // 1. Prénom, Âge
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${profile.human.name}, ${profile.human.age} ans",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(profile.human.gender.emoji, fontSize = 16.sp)
                    }

                    // 2. Secteur / Quartier (Gayeulles, Maurepas, Centre, etc.)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.65f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📍", fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Secteur : ${profile.human.city}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    // 3. Situation animaux / Nom toutou
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.65f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (profile.human.hasPet) "🐕" else "💚", fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (profile.human.hasPet) {
                                    "${profile.dog.name}, ${profile.dog.displayAge}, ${profile.dog.displayBreed} ${profile.dog.breed.emoji}"
                                } else {
                                    "Sans animal • Adore les animaux"
                                },
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Corps de la carte : informations additionnelles
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Multi-chiens si le foyer en compte plusieurs
                if (profile.human.hasPet && profile.dogs.size > 1) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DogTealContainer
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("🐾", fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Toutous (${profile.dogs.size}) : ${profile.dogs.joinToString(" • ") { "${it.name} (${it.displayAge}, ${it.displayBreed})" }}",
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DogTealDark
                            )
                        }
                    }
                }

                // Maître détails & intention
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = DogCoralLight,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("👤", fontSize = 15.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "${profile.human.name} (${profile.human.profession})",
                                fontSize = 13.sp,
                                lineHeight = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${profile.human.datingIntent.emoji} ${profile.human.datingIntent.label}",
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Spot de balade favori
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.widthIn(max = 140.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = DogCoralPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = profile.human.favoriteSpots.firstOrNull()?.substringBefore(" -") ?: "Rennes",
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Caractéristiques clés (ou préférence animaux si sans animal)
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

                // Boutons d'action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Matcher
                    Button(
                        onClick = onLike,
                        colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Aimer ❤️", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Proposer Balade
                    FilledTonalButton(
                        onClick = onProposeWalk,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Balade 🐾", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Favoris secret
                    IconButton(
                        onClick = onAddToFavorites,
                        modifier = Modifier
                            .background(DogAmberLight.copy(alpha = 0.5f), CircleShape)
                            .size(42.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = "Mettre en favoris", tint = DogAmberTertiary)
                    }

                    // Détails
                    IconButton(
                        onClick = onOpenDetails,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            .size(42.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = "Voir profil complet", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
