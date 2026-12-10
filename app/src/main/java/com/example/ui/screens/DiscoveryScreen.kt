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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Undo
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.ui.components.AppExperienceMode
import com.example.ui.components.AppLogoCatalog
import com.example.ui.components.FlashWalkQuickBanner
import com.example.ui.components.FlashWalkToggleDialog
import com.example.ui.components.PendingActionsHomeBanner
import com.example.ui.components.PhotoReactionDialog
import com.example.ui.components.SwipeCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    canUndoSwipe: Boolean = false,
    onUndoSwipe: () -> Unit = {},
    appExperienceMode: AppExperienceMode = AppExperienceMode.BASIC,
    onSetExperienceMode: (AppExperienceMode) -> Unit = {},
    isPremium: Boolean = false,
    incomingLikesCount: Int = 0,
    dailyLikesRemaining: Int? = null,
    dailySuperWoofsRemaining: Int = 1,
    onOpenSubscription: (Int) -> Unit = {},
    isDistanceFallbackActive: Boolean = false,
    pendingWalkProposalsCount: Int = 0,
    unreadChatsCount: Int = 0,
    onOpenChats: () -> Unit = {},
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
    var isLegendDialogOpen by remember { mutableStateOf(false) }
    var photoReactionTarget by remember { mutableStateOf<DatingProfile?>(null) }
    val haptic = LocalHapticFeedback.current
    val fontScale = LocalDensity.current.fontScale
    val isSimplified = appExperienceMode == AppExperienceMode.SIMPLIFIED
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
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
            // Compact Status, Mode & Legend Pill Row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item(key = "pill_legend") {
                    AssistChip(
                        onClick = { isLegendDialogOpen = true },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Help,
                                contentDescription = null,
                                tint = DogCoralPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        label = {
                            Text(
                                text = "Légende",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        modifier = Modifier.testTag("discovery_legend_button")
                    )
                }

                if (!isSimplified && !isSupervisor) {
                    item(key = "pill_subscription") {
                        AssistChip(
                            onClick = { onOpenSubscription(0) },
                            label = {
                                val text = when {
                                    isPremium -> "✨ Premium • $dailySuperWoofsRemaining⭐"
                                    dailyLikesRemaining != null -> "✨ Premium ($dailyLikesRemaining likes rest.)"
                                    else -> "✨ Passer Premium"
                                }
                                Text(
                                    text = text,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPremium) Color(0xFFB45309) else DogCoralDark
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isPremium) DogAmberLight.copy(alpha = 0.85f) else DogCoralLight.copy(alpha = 0.85f)
                            ),
                            modifier = Modifier.testTag("discovery_premium_chip")
                        )
                    }
                    if (incomingLikesCount > 0) {
                        item(key = "pill_incoming_likes") {
                            AssistChip(
                                onClick = { onOpenSubscription(0) },
                                label = {
                                    Text(
                                        text = if (isPremium) "💘 $incomingLikesCount like(s) reçu(s)" else "💘 $incomingLikesCount like(s) • Voir",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DogCoralDark
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = DogCoralLight.copy(alpha = 0.85f)
                                ),
                                modifier = Modifier.testTag("discovery_incoming_likes_chip")
                            )
                        }
                    }
                }

                if (isSimplified) {
                    item(key = "pill_simplified_mode") {
                        AssistChip(
                            onClick = { onSetExperienceMode(AppExperienceMode.BASIC) },
                            label = {
                                Text(
                                    text = "🌿 Mode Simplifié · Basculer en complet",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogTealDark
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = DogTealContainer.copy(alpha = 0.9f)
                            ),
                            modifier = Modifier.testTag("discovery_switch_basic_chip")
                        )
                    }
                }

                if (userProfile.isIncognitoPaused) {
                    item(key = "pill_pause") {
                        InputChip(
                            selected = true,
                            onClick = { onToggleIncognitoPause(false, "") },
                            label = {
                                Text(
                                    text = "🌙 Pause • Réactiver",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Réactiver la carte",
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            colors = InputChipDefaults.inputChipColors(
                                selectedContainerColor = DogAmberLight,
                                selectedLabelColor = DogAmberDark
                            ),
                            modifier = Modifier.testTag("incognito_paused_banner")
                        )
                    }
                }

                if (!isSimplified && userProfile.hasPet && userProfile.allDogs.size > 1) {
                    val activeId = userProfile.activeWalkDog?.id ?: userProfile.allDogs.first().id
                    items(userProfile.allDogs, key = { "dog_pill_${it.id}" }) { d ->
                        FilterChip(
                            selected = d.id == activeId,
                            onClick = { onSelectActiveWalkDog(d.id) },
                            label = {
                                Text(
                                    text = "🦮 ${d.name}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        )
                    }
                }

                if (!isSimplified && userProfile.isFlashWalkActive()) {
                    item(key = "pill_flash_walk") {
                        AssistChip(
                            onClick = { isFlashWalkDialogOpen = true },
                            label = {
                                Text(
                                    text = "⚡ Balade Éclair active",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = DogAmberLight.copy(alpha = 0.65f),
                                labelColor = DogAmberDark
                            )
                        )
                    }
                }

                if (!isSimplified && isLocationActive) {
                    item(key = "pill_gps") {
                        AssistChip(
                            onClick = onOpenNearby,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.NearMe,
                                    contentDescription = null,
                                    tint = DogTealDark,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = "GPS actif",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogTealDark
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = DogTealContainer.copy(alpha = 0.65f)
                            )
                        )
                    }
                }

                if (isDistanceFallbackActive) {
                    item(key = "pill_distance_fallback") {
                        AssistChip(
                            onClick = onOpenFilters,
                            label = {
                                Text(
                                    text = "🌍 Secteur élargi (> ${filterCriteria.maxDistanceKm.toInt()} km)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogTealDark
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = DogTealContainer.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.testTag("discovery_distance_fallback_chip")
                        )
                    }
                }

                if (filterCriteria.activeFilterCount > 0) {
                    item(key = "pill_filters") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DogCoralLight.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.35f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = null,
                                    tint = DogCoralDark,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${filterCriteria.activeFilterCount} filtre(s) • < ${filterCriteria.maxDistanceKm.toInt()} km",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogCoralDark,
                                    modifier = Modifier.clickable { onOpenFilters() }
                                )
                                IconButton(
                                    onClick = onResetFilters,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("reset_filters_pill_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Réinitialiser les filtres",
                                        tint = DogCoralDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (pendingWalkProposalsCount > 0 || unreadChatsCount > 0) {
                PendingActionsHomeBanner(
                    pendingWalkProposalsCount = pendingWalkProposalsCount,
                    unreadChatsCount = unreadChatsCount,
                    onOpenChats = onOpenChats,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }

        Spacer(modifier = Modifier.height(4.dp))

        // Main Card Stack Area (responsive BoxWithConstraints, sans hauteur figée 540.dp)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (currentProfile != null) {
                val cardMaxWidth = 520.dp
                // Background peeking card for visual depth
                if (nextProfile != null) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = cardMaxWidth)
                            .fillMaxWidth(0.92f)
                            .fillMaxHeight(0.96f)
                            .offset(y = 12.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(26.dp))
                    )
                }

                // Foreground active Swipe Card keyed strictly on currentProfile.id
                key(currentProfile.id) {
                    SwipeCard(
                        profile = currentProfile,
                        onSwipeRight = { onSwipeRight(currentProfile) },
                        onSwipeLeft = { onSwipeLeft(currentProfile) },
                        onOpenDetails = { onOpenDetails(currentProfile) },
                        onAddToFavorites = { onAddToFavorites(currentProfile) },
                        onReactToPhoto = { photoReactionTarget = currentProfile },
                        userWalkTimeSlots = userProfile.walkTimeSlots,
                        modifier = Modifier
                            .widthIn(max = cardMaxWidth)
                            .fillMaxSize()
                    )
                }
            } else {
                // Empty Deck State
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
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
                            text = when {
                                filterCriteria.activeFilterCount > 0 -> "Aucun profil ne correspond à vos filtres"
                                allProfiles.isNotEmpty() -> "Vous avez parcouru les ${allProfiles.size} profil(s) disponibles !"
                                else -> "Aucun nouveau profil pour le moment"
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = when {
                                filterCriteria.activeFilterCount > 0 ->
                                    "Élargissez vos critères (distance, âge ou compatibilité animale) pour rencontrer d'autres passionné(e)s près de chez vous."
                                allProfiles.isNotEmpty() ->
                                    "Revenez au début pour revoir les profils du secteur ou ajustez vos filtres."
                                else ->
                                    "Complétez votre profil pour rencontrer d'autres personnes qui partagent l'amour des chiens et des animaux dans votre secteur !"
                            },
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        if (filterCriteria.activeFilterCount == 0 && allProfiles.isNotEmpty()) {
                            Button(
                                onClick = onResetDeck,
                                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("empty_reset_deck_button")
                            ) {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("🔄 Revoir les profils (${allProfiles.size})", fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        } else if (filterCriteria.activeFilterCount > 0) {
                            Button(
                                onClick = onResetFilters,
                                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("empty_reset_filters_button")
                            ) {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Réinitialiser les filtres (${filterCriteria.activeFilterCount})", fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        OutlinedButton(
                            onClick = onOpenFilters,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("empty_open_filters_button")
                        ) {
                            Icon(imageVector = Icons.Outlined.FilterAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Modifier les filtres")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = onOpenAccount,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("empty_open_account_button")
                        ) {
                            Icon(imageVector = Icons.Default.Person, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Créer ou Configurer mon Profil", fontWeight = FontWeight.SemiBold)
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
                    color = MaterialTheme.colorScheme.secondaryContainer,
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
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            val useTwoRowActions = !isSimplified && fontScale >= 1.2f
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = if (isSimplified) 4 else if (useTwoRowActions) 3 else 6
            ) {
                // 0. Undo Button (Retour sur le dernier profil)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(min = if (isSimplified) 72.dp else 56.dp)
                        .testTag("action_undo_container")
                ) {
                    Box(
                        modifier = Modifier.size(50.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            shadowElevation = if (canUndoSwipe) 4.dp else 0.dp,
                            color = if (canUndoSwipe) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUndoSwipe()
                                },
                                enabled = canUndoSwipe,
                                modifier = Modifier.testTag("action_undo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Undo,
                                    contentDescription = "Retour au profil précédent",
                                    tint = if (canUndoSwipe) DogAmberDark else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Retour",
                        fontSize = if (isSimplified) 12.sp else 10.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        color = if (canUndoSwipe) DogAmberDark else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                    )
                }

                // 1. Pass Button (Croix) + Texte "Passer"
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(min = if (isSimplified) 72.dp else 56.dp)
                        .testTag("action_pass_container")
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
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSwipeLeft(currentProfile)
                                },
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
                        fontSize = if (isSimplified) 12.sp else 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        color = PassRed
                    )
                }

                // 2. Bouton Coup de cœur (masqué en Mode Simplifié pour éviter de s'y perdre)
                if (!isSimplified) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .widthIn(min = 56.dp)
                            .testTag("action_super_woof_container")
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
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onSuperWoof(currentProfile)
                                    },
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
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            color = SuperWoofBlue
                        )
                    }
                }

                // 3. Like Button (Cœur) + Texte "Aimer"
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(min = if (isSimplified) 72.dp else 56.dp)
                        .testTag("action_like_container")
                ) {
                    Box(
                        modifier = Modifier.size(56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            shadowElevation = 6.dp,
                            color = DogCoralPrimary,
                            modifier = Modifier.size(54.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSwipeRight(currentProfile)
                                },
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
                        fontSize = if (isSimplified) 12.sp else 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = DogCoralPrimary
                    )
                }

                // 4. Favoris Button (masqué en Mode Simplifié)
                if (!isSimplified) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .widthIn(min = 56.dp)
                            .testTag("action_favorite_container")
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
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            color = DogAmberDark
                        )
                    }
                }

                // 5. Full Profile Info Button (i) + Texte "Détails"
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(min = if (isSimplified) 72.dp else 56.dp)
                        .testTag("action_info_container")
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
                        fontSize = if (isSimplified) 12.sp else 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            if (canUndoSwipe) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    OutlinedButton(
                        onClick = onUndoSwipe,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("empty_undo_swipe_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Revenir au dernier profil", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
        }
    }

    if (isLegendDialogOpen) {
        AlertDialog(
            onDismissRequest = { isLegendDialogOpen = false },
            title = {
                Text(
                    text = "Légende Découverte & Badges",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DiscoveryLegendRow("❤️", "Aimer (ou glisser à droite)", "Montre votre intérêt à la personne. Si c'est réciproque, vous pouvez discuter.")
                    DiscoveryLegendRow("✕", "Passer (ou glisser à gauche)", "Passe discrètement au profil suivant.")
                    DiscoveryLegendRow("↩️", "Retour", "Revient sur le profil que vous venez de passer ou d'aimer.")
                    if (!isSimplified) {
                        DiscoveryLegendRow("⭐ (bleu)", "Coup de cœur", "Envoie une marque d'intérêt prioritaire à cette personne.")
                        DiscoveryLegendRow("⭐ (or)", "Favori secret", "Sauvegarde le profil et programme un envoi discret sans pression.")
                        DiscoveryLegendRow("💬", "Réagir sur une photo", "Envoie un compliment ou brise-glace ciblé sur sa photo.")
                    }
                    DiscoveryLegendRow("ℹ️", "Détails", "Ouvre la fiche complète de la personne et de son compagnon.")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    DiscoveryLegendRow("🛡️", "Maître Certifié", "Identité confirmée par photo de vérification.")
                    DiscoveryLegendRow("⚡", "Dispo balade", "Membre disponible pour sortir dans l'heure (< 2 km).")
                    DiscoveryLegendRow("🟢 / 🟠 / 🟡", "Ruban du chien", "Vert : très sociable · Orange : prudent · Jaune : demande de l'espace.")
                }
            },
            confirmButton = {
                Button(
                    onClick = { isLegendDialogOpen = false },
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    modifier = Modifier.testTag("close_discovery_legend_button")
                ) {
                    Text("Compris", fontWeight = FontWeight.Bold)
                }
            },
            modifier = Modifier.testTag("discovery_legend_dialog")
        )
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

@Composable
private fun DiscoveryLegendRow(icon: String, title: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(text = icon, fontSize = 18.sp, modifier = Modifier.padding(top = 2.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(
                text = description,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
