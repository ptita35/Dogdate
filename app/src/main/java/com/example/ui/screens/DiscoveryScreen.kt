package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DatingProfile
import com.example.model.DogSortOption
import com.example.model.FilterCriteria
import com.example.ui.UserProfileData
import com.example.ui.components.AdvancedSearchView
import com.example.ui.components.AppLogoCatalog
import com.example.ui.components.FlashWalkQuickBanner
import com.example.ui.components.FlashWalkToggleDialog
import com.example.ui.components.PhotoReactionDialog
import com.example.ui.components.SwipeCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoveryScreen(
    currentProfile: DatingProfile?,
    nextProfile: DatingProfile?,
    remainingCount: Int,
    filterCriteria: FilterCriteria,
    allProfiles: List<DatingProfile> = emptyList(),
    onSwipeRight: (DatingProfile) -> Unit,
    onSwipeLeft: (DatingProfile) -> Unit,
    onSuperWoof: (DatingProfile) -> Unit,
    onOpenDetails: (DatingProfile) -> Unit,
    onOpenFilters: () -> Unit,
    onResetFilters: () -> Unit,
    onResetDeck: () -> Unit,
    onAddToFavorites: (DatingProfile) -> Unit = {},
    onOpenAccount: () -> Unit = {},
    onOpenTutorial: () -> Unit = {},
    onApplyFilters: (FilterCriteria) -> Unit = {},
    onProposeWalk: (DatingProfile) -> Unit = {},
    isDarkMode: Boolean = false,
    onToggleDarkMode: () -> Unit = {},
    isLocationActive: Boolean = false,
    onOpenNearby: () -> Unit = {},
    selectedLogoId: String = "crest_dating",
    onOpenLogoSelection: () -> Unit = {},
    userProfile: UserProfileData = UserProfileData(),
    onToggleFlashWalk: (Boolean, Int, String) -> Unit = { _, _, _ -> },
    onReactToPhoto: (DatingProfile, String, String, String) -> Unit = { _, _, _, _ -> },
    onProposeDiscoveryWalk: (DatingProfile) -> Unit = {},
    onToggleIncognitoPause: (Boolean, String) -> Unit = { _, _ -> },
    onSelectActiveWalkDog: (String) -> Unit = {},
    onOpenHealthTools: () -> Unit = {},
    onOpenIdealDogQuiz: () -> Unit = {},
    onOpenBetaFeedback: () -> Unit = {},
    isAdvancedSearchActive: Boolean = false,
    onSetAdvancedSearchActive: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeLogo = remember(selectedLogoId) {
        AppLogoCatalog.LOGO_OPTIONS.find { it.id == selectedLogoId } ?: AppLogoCatalog.LOGO_OPTIONS.first()
    }
    val isSupervisor = remember(userProfile.isAdmin, userProfile.email) {
        userProfile.isAdmin && com.example.utils.BackgroundEmailHelper.isAuthenticatedSupervisor()
    }
    var localAdvancedSearchActive by remember(isAdvancedSearchActive) { mutableStateOf(isAdvancedSearchActive) }
    val updateAdvancedSearch: (Boolean) -> Unit = { active ->
        localAdvancedSearchActive = active
        onSetAdvancedSearchActive(active)
    }
    var isFlashWalkDialogOpen by remember { mutableStateOf(false) }
    var photoReactionTarget by remember { mutableStateOf<DatingProfile?>(null) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("discovery_screen")
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        if (localAdvancedSearchActive) {
            AdvancedSearchView(
                allProfiles = allProfiles,
                initialCriteria = filterCriteria,
                onApplyFilterAndSwipe = { newCriteria ->
                    onApplyFilters(newCriteria)
                    updateAdvancedSearch(false)
                },
                onOpenDetails = onOpenDetails,
                onLikeProfile = onSwipeRight,
                onAddToFavorites = onAddToFavorites,
                onProposeWalk = onProposeWalk,
                onClose = { updateAdvancedSearch(false) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        } else {
            // Mode Pause / Vacances (Incognito) (#9)
            if (userProfile.isIncognitoPaused) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DogAmberLight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                        .testTag("incognito_paused_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🌙 Mode Pause actif${if (userProfile.incognitoReason.isNotBlank()) " (${userProfile.incognitoReason})" else ""} • Carte masquée",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DogAmberDark,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { onToggleIncognitoPause(false, "") },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("Réactiver", fontSize = 11.sp, fontWeight = FontWeight.Black, color = DogCoralPrimary)
                        }
                    }
                }
            }

            // Sélecteur « Avec quel chien je sors aujourd'hui ? » (#10)
            if (userProfile.hasPet && userProfile.allDogs.size > 1) {
                val activeId = userProfile.activeWalkDog?.id ?: userProfile.allDogs.first().id
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Text("🦮 Sortie avec :", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    items(userProfile.allDogs, key = { it.id }) { d ->
                        FilterChip(
                            selected = d.id == activeId,
                            onClick = { onSelectActiveWalkDog(d.id) },
                            label = { Text("${d.breed.emoji} ${d.name}", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            }

            // Mode Balade Éclair affiché uniquement lorsqu'il est actif (activable depuis le menu central)
            if (userProfile.isFlashWalkActive()) {
                FlashWalkQuickBanner(
                    isActive = true,
                    expiresAtMillis = userProfile.flashWalkExpiresAtMillis,
                    note = userProfile.flashWalkNote,
                    onOpenConfig = { isFlashWalkDialogOpen = true },
                    onStop = { onToggleFlashWalk(false, 1, "") },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
            }

            // GPS Proximity Indicator Bar
            if (isLocationActive) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = DogTealContainer.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.NearMe,
                        contentDescription = null,
                        tint = DogTealDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "📍 Localisation GPS active • Profils classés par proximité",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DogTealDark
                    )
                }
            }
        }

        // Active filters bar
        if (filterCriteria.activeFilterCount > 0) {
            Surface(
                color = DogCoralLight.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = null,
                        tint = DogCoralDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = buildString {
                            if (filterCriteria.sortBy != DogSortOption.PROXIMITY) {
                                append("${filterCriteria.sortBy.emoji} ${filterCriteria.sortBy.label.substringBefore(" (")} • ")
                            }
                            if (filterCriteria.selectedEnergies.isNotEmpty()) {
                                append("Énergie : ${filterCriteria.selectedEnergies.joinToString { it.label.substringBefore(" /") }} • ")
                            }
                            if (filterCriteria.onlyGoodWithKids) {
                                append("👶 Enfants bienvenus • ")
                            }
                            if (filterCriteria.selectedTemperaments.isNotEmpty()) {
                                append("${filterCriteria.selectedTemperaments.joinToString(", ")} • ")
                            }
                            if (filterCriteria.selectedPlayStyles.isNotEmpty()) {
                                append("Jeu : ${filterCriteria.selectedPlayStyles.joinToString { it.label }} • ")
                            }
                            if (filterCriteria.selectedBreeds.isNotEmpty()) {
                                append(filterCriteria.selectedBreeds.joinToString(", ") { it.displayName })
                                append(" • ")
                            }
                            append("< ${filterCriteria.maxDistanceKm.toInt()} km")
                        },
                        fontSize = 11.sp,
                        color = DogCoralDark,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                    IconButton(
                        onClick = onResetFilters,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Réinitialiser", tint = DogCoralDark, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Main Card Stack Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (currentProfile != null) {
                // Background peeking card for visual depth
                if (nextProfile != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .height(510.dp)
                            .offset(y = 12.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, CardBorder, RoundedCornerShape(26.dp))
                    )
                }

                // Foreground active Swipe Card
                SwipeCard(
                    profile = currentProfile,
                    onSwipeRight = { onSwipeRight(currentProfile) },
                    onSwipeLeft = { onSwipeLeft(currentProfile) },
                    onOpenDetails = { onOpenDetails(currentProfile) },
                    onAddToFavorites = { onAddToFavorites(currentProfile) },
                    onReactToPhoto = { photoReactionTarget = currentProfile },
                    userWalkTimeSlots = userProfile.walkTimeSlots
                )
            } else {
                // Empty Deck State
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(DogCoralLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🐕", fontSize = 36.sp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (filterCriteria.activeFilterCount > 0) "Aucun profil ne correspond à vos filtres" else "Aucun profil de chien pour le moment",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (filterCriteria.activeFilterCount > 0) {
                                "Élargissez vos critères (énergie, compatibilité enfants, tempérament ou distance) pour trouver des partenaires de balades canines."
                            } else {
                                "Soyez parmi les premiers à inscrire votre toutou sur DogDate ! Dès que d'autres maîtres rejoindront votre secteur, ils apparaîtront ici."
                            },
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = onOpenAccount,
                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("empty_open_account_button")
                        ) {
                            Icon(imageVector = Icons.Default.Person, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Créer ou Configurer mon Profil", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = onOpenFilters,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("empty_open_filters_button")
                        ) {
                            Icon(imageVector = Icons.Outlined.FilterAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Modifier les filtres")
                        }
                    }
                }
            }
        }

        // Action Buttons Bar (Tinder-style controls with descriptive text labels)
        if (currentProfile != null) {
            if (!userProfile.hasPet && currentProfile.human.hasPet && currentProfile.human.openForDiscoveryWalk) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F5E9),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                        .clickable { onProposeDiscoveryWalk(currentProfile) }
                        .testTag("discovery_walk_pill_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "💚 Proposer une co-balade Découverte avec ${currentProfile.dog.name.ifBlank { currentProfile.human.name }}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Top
            ) {
                // 1. Pass Button (Croix) + Texte "Passer"
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.testTag("action_pass_container")
                ) {
                    Box(
                        modifier = Modifier.size(54.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            shadowElevation = 4.dp,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(50.dp)
                        ) {
                            IconButton(
                                onClick = { onSwipeLeft(currentProfile) },
                                modifier = Modifier.testTag("action_pass_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Passer",
                                    tint = PassRed,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Passer",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PassRed
                    )
                }

                // 2. Bouton Coup de cœur (Étoile bleue)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.testTag("action_super_woof_container")
                ) {
                    Box(
                        modifier = Modifier.size(54.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            shadowElevation = 5.dp,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = { onSuperWoof(currentProfile) },
                                modifier = Modifier.testTag("action_super_woof_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Coup de cœur",
                                    tint = SuperWoofBlue,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Coup de cœur",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SuperWoofBlue
                    )
                }

                // 3. Like Button (Cœur) + Texte "Aimer"
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.testTag("action_like_container")
                ) {
                    Box(
                        modifier = Modifier.size(54.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            shadowElevation = 6.dp,
                            color = DogCoralPrimary,
                            modifier = Modifier.size(54.dp)
                        ) {
                            IconButton(
                                onClick = { onSwipeRight(currentProfile) },
                                modifier = Modifier.testTag("action_like_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Aimer",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Aimer",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DogCoralPrimary
                    )
                }

                // 4. Favoris Button (Étoile jaune) + Texte "Favori"
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.testTag("action_favorite_container")
                ) {
                    Box(
                        modifier = Modifier.size(54.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            shadowElevation = 5.dp,
                            color = if (currentProfile.isFavorited) DogAmberLight else MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = { onAddToFavorites(currentProfile) },
                                modifier = Modifier.testTag("action_favorite_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Favori",
                                    tint = MatchGold,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Favori",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DogAmberDark
                    )
                }

                // 5. Full Profile Info Button (i) + Texte "Détails"
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.testTag("action_info_container")
                ) {
                    Box(
                        modifier = Modifier.size(54.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            shadowElevation = 4.dp,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = { onOpenDetails(currentProfile) },
                                modifier = Modifier.testTag("action_info_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Détails du profil",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Détails",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(20.dp))
        }
        }
    }

    if (isFlashWalkDialogOpen) {
        FlashWalkToggleDialog(
            currentNote = userProfile.flashWalkNote,
            onActivate = { hours, note -> onToggleFlashWalk(true, hours, note) },
            onDismiss = { isFlashWalkDialogOpen = false }
        )
    }

    photoReactionTarget?.let { target ->
        PhotoReactionDialog(
            profile = target,
            initialTargetLabel = "Photo duo",
            onSendReaction = { photoLabel, emoji, comment ->
                onReactToPhoto(target, photoLabel, emoji, comment)
            },
            onDismiss = { photoReactionTarget = null }
        )
    }
}
