package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.MainNavTab
import com.example.ui.screens.CommunityTab
import com.example.ui.theme.DogAmberDark
import com.example.ui.theme.DogCoralDark
import com.example.ui.theme.DogCoralLight
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealDark
import com.example.ui.theme.DogTealSecondary

private data class CenterMenuGridAction(
    val id: String,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val badgeText: String? = null,
    val badgeDanger: Boolean = false,
    val isActive: Boolean = false,
    val searchKeywords: String = "",
    val onClick: () -> Unit
)

/**
 * Menu plein écran déclenché par le bouton central à 9 carrés de la barre de navigation par défaut.
 */
@Composable
fun CenterMenuFullScreenDialog(
    selectedLogoId: String,
    menuLayoutStyle: MenuLayoutStyle,
    appExperienceMode: AppExperienceMode = AppExperienceMode.BASIC,
    currentTab: MainNavTab,
    selectedCommunityTab: CommunityTab,
    isAdvancedSearchMode: Boolean,
    isProAccount: Boolean,
    isSupervisor: Boolean,
    hasPet: Boolean,
    isDarkMode: Boolean,
    unreadMatchCount: Int,
    hasLostDogAlert: Boolean,
    pendingSittingCount: Int = 0,
    shelterDirectoryCount: Int = 0,
    shelterAdoptableCount: Int = 0,
    solidarityWalkCount: Int = 0,
    activeFilterCount: Int,
    onDismiss: () -> Unit,
    onSelectMainTab: (MainNavTab) -> Unit,
    onSelectAdvancedSearch: (Boolean) -> Unit,
    onSelectCommunityTab: (CommunityTab) -> Unit,
    onSetExperienceMode: (AppExperienceMode) -> Unit = {},
    onOpenFilters: () -> Unit,
    onOpenHealthTools: () -> Unit,
    onOpenDailyTools: () -> Unit,
    onOpenFlashWalk: () -> Unit,
    onOpenIdealDogQuiz: () -> Unit,
    onOpenShelterShowcase: () -> Unit,
    onOpenMenuLayoutPicker: () -> Unit,
    onOpenBetaFeedback: () -> Unit,
    onOpenLogoSelection: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    isPremium: Boolean = false,
    isProSubscribed: Boolean = false,
    onOpenSubscription: (Int) -> Unit = {}
) {
    val activeLogo = remember(selectedLogoId) {
        AppLogoCatalog.LOGO_OPTIONS.find { it.id == selectedLogoId } ?: AppLogoCatalog.LOGO_OPTIONS.first()
    }
    var searchQuery by remember { mutableStateOf("") }
    var isSommaireView by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var primarySectionY by remember { mutableIntStateOf(0) }
    var communitySectionY by remember { mutableIntStateOf(0) }
    var toolsSectionY by remember { mutableIntStateOf(0) }
    var prefsSectionY by remember { mutableIntStateOf(0) }

    val primaryActions = remember(
        currentTab,
        isAdvancedSearchMode,
        isProAccount,
        isSupervisor,
        unreadMatchCount,
        activeFilterCount,
        isPremium,
        isProSubscribed
    ) {
        buildList {
            if (!isProAccount) {
                add(
                    CenterMenuGridAction(
                        id = "discovery",
                        emoji = "🃏",
                        title = "Découverte en cartes",
                        subtitle = "Profils & affinités",
                        accentColor = DogCoralPrimary,
                        isActive = currentTab == MainNavTab.DISCOVERY && !isAdvancedSearchMode,
                        onClick = {
                            onDismiss()
                            onSelectAdvancedSearch(false)
                            onSelectMainTab(MainNavTab.DISCOVERY)
                        }
                    )
                )
                add(
                    CenterMenuGridAction(
                        id = "advanced_search",
                        emoji = "🔍",
                        title = "Recherche avancée",
                        subtitle = "Filtres détaillés",
                        accentColor = DogCoralDark,
                        isActive = currentTab == MainNavTab.DISCOVERY && isAdvancedSearchMode,
                        onClick = {
                            onDismiss()
                            onSelectAdvancedSearch(true)
                            onSelectMainTab(MainNavTab.DISCOVERY)
                        }
                    )
                )
            } else {
                add(
                    CenterMenuGridAction(
                        id = "pro_agenda",
                        emoji = "📅",
                        title = "Carnet de RDV Pro",
                        subtitle = "Planning & réservations",
                        accentColor = Color(0xFF0F766E),
                        isActive = currentTab == MainNavTab.PRO_AGENDA,
                        onClick = {
                            onDismiss()
                            onSelectMainTab(MainNavTab.PRO_AGENDA)
                        }
                    )
                )
            }
            add(
                CenterMenuGridAction(
                    id = "nearby",
                    emoji = "📍",
                    title = "À proximité",
                    subtitle = "Autour de vous en France",
                    accentColor = DogTealSecondary,
                    isActive = currentTab == MainNavTab.NEARBY,
                    onClick = {
                        onDismiss()
                        onSelectMainTab(MainNavTab.NEARBY)
                    }
                )
            )
            add(
                CenterMenuGridAction(
                    id = "chats",
                    emoji = "💬",
                    title = if (isProAccount) "Messagerie Clients" else "Messages & Matchs",
                    subtitle = if (unreadMatchCount > 0) "$unreadMatchCount non lu(s)" else "Discussions en cours",
                    accentColor = DogCoralPrimary,
                    badgeText = if (unreadMatchCount > 0) unreadMatchCount.toString() else null,
                    isActive = currentTab == MainNavTab.CHATS,
                    onClick = {
                        onDismiss()
                        onSelectMainTab(MainNavTab.CHATS)
                    }
                )
            )
            add(
                CenterMenuGridAction(
                    id = "filters",
                    emoji = "🎛️",
                    title = "Réglages des filtres",
                    subtitle = if (activeFilterCount > 0) "$activeFilterCount filtre(s) actif(s)" else "Critères de rencontre",
                    accentColor = DogTealDark,
                    badgeText = if (activeFilterCount > 0) activeFilterCount.toString() else null,
                    onClick = {
                        onDismiss()
                        onOpenFilters()
                    }
                )
            )
            add(
                CenterMenuGridAction(
                    id = "profile",
                    emoji = if (isSupervisor) "🛡️" else if (isProAccount) "💼" else "⚙️",
                    title = if (isSupervisor) "Espace Superviseur" else if (isProAccount) "Mon Espace Pro" else "Paramètres / Profil",
                    subtitle = if (isSupervisor) "Administration" else "Compte, préférences & réglages",
                    accentColor = if (isSupervisor) Color(0xFFF59E0B) else DogCoralPrimary,
                    isActive = currentTab == MainNavTab.PROFILE,
                    onClick = {
                        onDismiss()
                        onSelectMainTab(MainNavTab.PROFILE)
                    }
                )
            )
            if (!isSupervisor) {
                add(
                    CenterMenuGridAction(
                        id = "subscription_plans",
                        emoji = "✨",
                        title = when {
                            isPremium && isProSubscribed -> "Premium & Pro+"
                            isProSubscribed -> "Compte Pro Payant"
                            isPremium -> "DogDate Premium"
                            isProAccount -> "Passer Pro Payant"
                            else -> "Premium & Pro"
                        },
                        subtitle = if (isPremium || isProSubscribed) "Abonnement actif" else "Likes illimités & Pro+",
                        accentColor = Color(0xFFF59E0B),
                        badgeText = if (isPremium || isProSubscribed) "ACTIF" else null,
                        searchKeywords = "premium pro abonnement payant google play likes illimités",
                        onClick = {
                            onDismiss()
                            onOpenSubscription(if (isProAccount && !isProSubscribed) 1 else 0)
                        }
                    )
                )
            }
            if (isSupervisor) {
                add(
                    CenterMenuGridAction(
                        id = "admin_console",
                        emoji = "⚡",
                        title = "Console Superviseur",
                        subtitle = "Support, certifs, modération",
                        accentColor = Color(0xFFD97706),
                        onClick = {
                            onDismiss()
                            onOpenAdminDashboard()
                        }
                    )
                )
            }
        }
    }

    val communityActions = remember(currentTab, selectedCommunityTab, hasLostDogAlert, pendingSittingCount, solidarityWalkCount) {
        CommunityTab.entries.map { tab ->
            val isSos = tab == CommunityTab.SAFETY_ALERTS
            val isServices = tab == CommunityTab.SERVICES
            val isSolidarity = tab == CommunityTab.CLUBS_AND_SWAP
            CenterMenuGridAction(
                id = "community_${tab.name}",
                emoji = tab.emoji,
                title = tab.label,
                subtitle = when {
                    isSos && hasLostDogAlert -> "Alerte active !"
                    isServices && pendingSittingCount > 0 -> "$pendingSittingCount demande(s) ouverte(s)"
                    isServices -> "Pet-Sitting, Soirées & Pros"
                    isSolidarity && solidarityWalkCount > 0 -> "$solidarityWalkCount marche(s) • Clubs & SPA"
                    isSolidarity -> "Clubs, Troc, SPA & Entraide"
                    else -> "Communauté France"
                },
                accentColor = when {
                    isSos && hasLostDogAlert -> Color(0xFFD32F2F)
                    isSolidarity -> Color(0xFF2E7D32)
                    else -> DogTealSecondary
                },
                badgeText = when {
                    isSos && hasLostDogAlert -> "!"
                    isServices && pendingSittingCount > 0 -> pendingSittingCount.toString()
                    isSolidarity && solidarityWalkCount > 0 -> solidarityWalkCount.toString()
                    else -> null
                },
                badgeDanger = isSos && hasLostDogAlert,
                searchKeywords = if (isSolidarity) "spa refuge bénévolat marche solidaire adoption parrainage" else "",
                isActive = currentTab == MainNavTab.DUO_WALKS && selectedCommunityTab == tab,
                onClick = {
                    onDismiss()
                    onSelectCommunityTab(tab)
                    onSelectMainTab(MainNavTab.DUO_WALKS)
                }
            )
        }
    }

    val toolActions = remember(isSupervisor, isProAccount, hasPet, shelterDirectoryCount, shelterAdoptableCount, solidarityWalkCount) {
        buildList {
            add(
                CenterMenuGridAction(
                    id = "health_tools",
                    emoji = "🥗",
                    title = "Alimentation & Bien-être",
                    subtitle = "Aliments toxiques, conseils",
                    accentColor = DogTealSecondary,
                    onClick = {
                        onDismiss()
                        onOpenHealthTools()
                    }
                )
            )
            if (!isSupervisor) {
                add(
                    CenterMenuGridAction(
                        id = "daily_tools",
                        emoji = "✅",
                        title = "Routine, Bien-être & Calc.",
                        subtitle = "Tâches, garde soirée, ration",
                        accentColor = Color(0xFF0F766E),
                        onClick = {
                            onDismiss()
                            onOpenDailyTools()
                        }
                    )
                )
            }
            if (!isSupervisor && !isProAccount) {
                add(
                    CenterMenuGridAction(
                        id = "flash_walk",
                        emoji = "⚡",
                        title = "Balade Éclair",
                        subtitle = "Dispo 1h / 2h autour",
                        accentColor = DogAmberDark,
                        onClick = {
                            onDismiss()
                            onOpenFlashWalk()
                        }
                    )
                )
            }
            if (!hasPet && !isSupervisor) {
                add(
                    CenterMenuGridAction(
                        id = "ideal_dog_quiz",
                        emoji = "🎯",
                        title = "Chien fait pour moi ?",
                        subtitle = "Quiz compatibilité",
                        accentColor = DogCoralPrimary,
                        onClick = {
                            onDismiss()
                            onOpenIdealDogQuiz()
                        }
                    )
                )
            }
            val spaBadgeCount = shelterAdoptableCount + solidarityWalkCount
            add(
                CenterMenuGridAction(
                    id = "spa_shelter",
                    emoji = "🏡",
                    title = "Refuges SPA & Adoption",
                    subtitle = when {
                        shelterAdoptableCount > 0 && shelterDirectoryCount > 0 -> "$shelterAdoptableCount chien(s) • $shelterDirectoryCount refuge(s)"
                        shelterAdoptableCount > 0 -> "$shelterAdoptableCount chien(s) à adopter"
                        shelterDirectoryCount > 0 -> "$shelterDirectoryCount refuge(s) • Bénévolat & SPA"
                        else -> "Adoption, bénévolat & Google Maps"
                    },
                    accentColor = Color(0xFF2E7D32),
                    badgeText = if (spaBadgeCount > 0) spaBadgeCount.toString() else null,
                    searchKeywords = "spa refuge adoption bénévolat chenil france famille accueil",
                    onClick = {
                        onDismiss()
                        onOpenShelterShowcase()
                    }
                )
            )
        }
    }

    val preferenceActions = remember(menuLayoutStyle, isDarkMode) {
        listOf(
            CenterMenuGridAction(
                id = "menu_layout",
                emoji = "🧭",
                title = "Disposition du menu",
                subtitle = menuLayoutStyle.shortLabel,
                accentColor = DogTealSecondary,
                onClick = {
                    onDismiss()
                    onOpenMenuLayoutPicker()
                }
            ),
            CenterMenuGridAction(
                id = "logo_picker",
                emoji = "🎨",
                title = "Changer le logo",
                subtitle = "7 styles DogDate",
                accentColor = DogCoralPrimary,
                onClick = {
                    onDismiss()
                    onOpenLogoSelection()
                }
            ),
            CenterMenuGridAction(
                id = "dark_mode",
                emoji = if (isDarkMode) "☀️" else "🌙",
                title = if (isDarkMode) "Mode clair" else "Mode sombre",
                subtitle = "Apparence de l'app",
                accentColor = Color(0xFF475569),
                onClick = {
                    onDismiss()
                    onToggleDarkMode()
                }
            ),
            CenterMenuGridAction(
                id = "beta_feedback",
                emoji = "🧪",
                title = "Avis Bêta",
                subtitle = "Donner votre retour",
                accentColor = DogAmberDark,
                onClick = {
                    onDismiss()
                    onOpenBetaFeedback()
                }
            ),
            CenterMenuGridAction(
                id = "tutorial",
                emoji = "❓",
                title = "Guide d'utilisation",
                subtitle = "Découvrir les fonctions",
                accentColor = DogTealDark,
                onClick = {
                    onDismiss()
                    onOpenTutorial()
                }
            )
        )
    }

    val isSimplifiedMode = appExperienceMode == AppExperienceMode.SIMPLIFIED
    val q = searchQuery.trim()
    val filterList: (List<CenterMenuGridAction>) -> List<CenterMenuGridAction> = { list ->
        if (q.isBlank()) list
        else list.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.subtitle.contains(q, ignoreCase = true) ||
                it.searchKeywords.contains(q, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            modifier = Modifier
                .fillMaxSize()
                .testTag("center_nav_dropdown_menu")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("center_nav_fullscreen_menu")
            ) {
                // En-tête plein écran avec gradient léger et bouton Fermer 48dp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    DogCoralPrimary.copy(alpha = 0.14f),
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                                )
                            )
                        )
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(activeLogo.primaryColorHex),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = activeLogo.drawableResId),
                                        contentDescription = "Logo DogDate",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Menu & Sommaire",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSupervisor) Color(0xFFF59E0B).copy(alpha = 0.2f) else DogCoralLight
                                        ) {
                                            Text(
                                                text = when {
                                                    isSupervisor -> "Superviseur"
                                                    isProAccount -> "Espace Pro"
                                                    else -> "France"
                                                },
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSupervisor) Color(0xFFB45309) else DogCoralDark,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Sommaire complet, parcs, gardes & outils en un clic",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            FilledTonalIconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("close_center_fullscreen_menu")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Fermer le menu"
                                )
                            }
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text("Rechercher une rubrique, un parc, un outil...", fontSize = 13.sp)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Effacer", modifier = Modifier.size(18.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("center_menu_search_input")
                        )

                        // Bascule Mode Basique (Complet) vs Mode Simplifié (Essentiel)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSimplifiedMode) Color(0xFFE8F5E9) else DogCoralLight.copy(alpha = 0.35f),
                            border = BorderStroke(
                                1.dp,
                                if (isSimplifiedMode) Color(0xFF2E7D32) else DogCoralPrimary.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onSetExperienceMode(
                                        if (isSimplifiedMode) AppExperienceMode.BASIC else AppExperienceMode.SIMPLIFIED
                                    )
                                }
                                .testTag("center_menu_toggle_experience_mode")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(appExperienceMode.emoji, fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = appExperienceMode.title,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isSimplifiedMode) {
                                                "Touchez pour afficher toutes les fonctionnalités (Mode Basique)"
                                            } else {
                                                "Touchez pour activer le Mode Simplifié (plus épuré)"
                                            },
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = if (isSimplifiedMode) "Complet →" else "Simplifier →",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSimplifiedMode) Color(0xFF2E7D32) else DogCoralDark
                                )
                            }
                        }

                        // Barre Sommaire rapide & bascule Vue Sommaire / Grille
                        val fPrimary = filterList(primaryActions)
                        val fCommunity = if (isSimplifiedMode) emptyList() else filterList(communityActions)
                        val fTools = if (isSimplifiedMode) emptyList() else filterList(toolActions)
                        val fPrefs = filterList(preferenceActions)

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("center_menu_sommaire_bar")
                        ) {
                            item {
                                FilterChip(
                                    selected = isSommaireView,
                                    onClick = { isSommaireView = !isSommaireView },
                                    label = {
                                        Text(
                                            text = if (isSommaireView) "⊞ Vue Grille" else "📑 Sommaire",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("toggle_sommaire_view_chip")
                                )
                            }
                            if (fPrimary.isNotEmpty()) {
                                item {
                                    AssistChip(
                                        onClick = {
                                            coroutineScope.launch { scrollState.animateScrollTo(primarySectionY) }
                                        },
                                        label = { Text("1. Principal (${fPrimary.size})", fontSize = 11.sp) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("sommaire_jump_primary")
                                    )
                                }
                            }
                            if (fCommunity.isNotEmpty()) {
                                item {
                                    AssistChip(
                                        onClick = {
                                            coroutineScope.launch { scrollState.animateScrollTo(communitySectionY) }
                                        },
                                        label = { Text("2. Parcs & Garde (${fCommunity.size})", fontSize = 11.sp) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("sommaire_jump_community")
                                    )
                                }
                            }
                            if (fTools.isNotEmpty()) {
                                item {
                                    AssistChip(
                                        onClick = {
                                            coroutineScope.launch { scrollState.animateScrollTo(toolsSectionY) }
                                        },
                                        label = { Text("3. Outils (${fTools.size})", fontSize = 11.sp) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("sommaire_jump_tools")
                                    )
                                }
                            }
                            if (fPrefs.isNotEmpty()) {
                                item {
                                    AssistChip(
                                        onClick = {
                                            coroutineScope.launch { scrollState.animateScrollTo(prefsSectionY) }
                                        },
                                        label = { Text("4. Aide & Réglages (${fPrefs.size})", fontSize = 11.sp) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("sommaire_jump_prefs")
                                    )
                                }
                            }
                        }
                    }
                }

                // Contenu scrollable (Sommaire structuré ou Grille plein écran)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    val fPrimary = filterList(primaryActions)
                    val fCommunity = if (isSimplifiedMode) emptyList() else filterList(communityActions)
                    val fTools = if (isSimplifiedMode) emptyList() else filterList(toolActions)
                    val fPrefs = filterList(preferenceActions)

                    if (fPrimary.isEmpty() && fCommunity.isEmpty() && fTools.isEmpty() && fPrefs.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🔍", fontSize = 40.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Aucune rubrique trouvée",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Essayez un autre mot-clé ou effacez la recherche.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else if (isSommaireView) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.testTag("center_menu_sommaire_list")
                        ) {
                            if (fPrimary.isNotEmpty()) {
                                Box(modifier = Modifier.onGloballyPositioned { primarySectionY = it.positionInParent().y.roundToInt() }) {
                                    CenterMenuSommaireCard(
                                        chapterNumber = "1",
                                        sectionTitle = "Navigation Principale",
                                        accentColor = DogCoralPrimary,
                                        items = fPrimary
                                    )
                                }
                            }
                            if (fCommunity.isNotEmpty()) {
                                Box(modifier = Modifier.onGloballyPositioned { communitySectionY = it.positionInParent().y.roundToInt() }) {
                                    CenterMenuSommaireCard(
                                        chapterNumber = "2",
                                        sectionTitle = "Parcs, Gardes & Communauté France",
                                        accentColor = DogTealSecondary,
                                        items = fCommunity
                                    )
                                }
                            }
                            if (fTools.isNotEmpty()) {
                                Box(modifier = Modifier.onGloballyPositioned { toolsSectionY = it.positionInParent().y.roundToInt() }) {
                                    CenterMenuSommaireCard(
                                        chapterNumber = "3",
                                        sectionTitle = "Outils Canins & Bien-être Animal",
                                        accentColor = Color(0xFF0F766E),
                                        items = fTools
                                    )
                                }
                            }
                            if (fPrefs.isNotEmpty()) {
                                Box(modifier = Modifier.onGloballyPositioned { prefsSectionY = it.positionInParent().y.roundToInt() }) {
                                    CenterMenuSommaireCard(
                                        chapterNumber = "4",
                                        sectionTitle = "Personnalisation, Bêta & Aide",
                                        accentColor = DogCoralDark,
                                        items = fPrefs
                                    )
                                }
                            }
                        }
                    } else {
                        // Mini sommaire replié / carte d'index rapide en haut de la vue grille
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { isSommaireView = true }
                                .testTag("center_menu_sommaire_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "📑 Sommaire complet de l'application",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "4 chapitres • ${fPrimary.size + fCommunity.size + fTools.size + fPrefs.size} rubriques (touchez pour afficher la liste)",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "Voir 📑",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogCoralPrimary
                                )
                            }
                        }

                        if (fPrimary.isNotEmpty()) {
                            Box(modifier = Modifier.onGloballyPositioned { primarySectionY = it.positionInParent().y.roundToInt() }) {
                                CenterMenuSectionGrid(
                                    sectionTitle = "1. ⚡ NAVIGATION PRINCIPALE",
                                    sectionColor = DogCoralPrimary,
                                    items = fPrimary
                                )
                            }
                        }
                        if (fCommunity.isNotEmpty()) {
                            Box(modifier = Modifier.onGloballyPositioned { communitySectionY = it.positionInParent().y.roundToInt() }) {
                                CenterMenuSectionGrid(
                                    sectionTitle = "2. 🌳 PARCS, GARDE & COMMUNAUTÉ FRANCE",
                                    sectionColor = DogTealSecondary,
                                    items = fCommunity
                                )
                            }
                        }
                        if (fTools.isNotEmpty()) {
                            Box(modifier = Modifier.onGloballyPositioned { toolsSectionY = it.positionInParent().y.roundToInt() }) {
                                CenterMenuSectionGrid(
                                    sectionTitle = "3. 🛠️ OUTILS CANINS & BIEN-ÊTRE",
                                    sectionColor = Color(0xFF0F766E),
                                    items = fTools
                                )
                            }
                        }
                        if (fPrefs.isNotEmpty()) {
                            Box(modifier = Modifier.onGloballyPositioned { prefsSectionY = it.positionInParent().y.roundToInt() }) {
                                CenterMenuSectionGrid(
                                    sectionTitle = "4. 🎨 PERSONNALISATION & AIDE",
                                    sectionColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    items = fPrefs
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun CenterMenuSommaireCard(
    chapterNumber: String,
    sectionTitle: String,
    accentColor: Color,
    items: List<CenterMenuGridAction>
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = CircleShape, color = accentColor, modifier = Modifier.size(24.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(chapterNumber, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                }
                Text(
                    text = sectionTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = accentColor
                )
            }
            HorizontalDivider(color = accentColor.copy(alpha = 0.16f))
            items.forEachIndexed { idx, action ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (action.isActive) accentColor.copy(alpha = 0.12f) else Color.Transparent)
                        .clickable(onClick = action.onClick)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("sommaire_row_${action.id}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "$chapterNumber.${idx + 1}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Text(action.emoji, fontSize = 16.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = action.title,
                                fontSize = 13.sp,
                                lineHeight = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = action.subtitle,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (action.badgeText != null) {
                        Badge(
                            containerColor = if (action.badgeDanger) Color(0xFFD32F2F) else accentColor,
                            contentColor = Color.White
                        ) {
                            Text(action.badgeText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    } else if (action.isActive) {
                        Text("Actif ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accentColor)
                    } else {
                        Text("→", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun CenterMenuSectionGrid(
    sectionTitle: String,
    sectionColor: Color,
    items: List<CenterMenuGridAction>
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = sectionTitle,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp,
            color = sectionColor
        )
        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { action ->
                    CenterMenuGridTile(
                        action = action,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CenterMenuGridTile(
    action: CenterMenuGridAction,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (action.isActive) action.accentColor.copy(alpha = 0.14f)
        else MaterialTheme.colorScheme.surface,
        tonalElevation = if (action.isActive) 4.dp else 2.dp,
        border = BorderStroke(
            width = if (action.isActive) 1.5.dp else 1.dp,
            color = if (action.isActive) action.accentColor.copy(alpha = 0.7f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = action.onClick)
            .testTag("center_menu_item_${action.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = action.accentColor.copy(alpha = 0.14f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(action.emoji, fontSize = 17.sp)
                    }
                }
                if (action.badgeText != null) {
                    Badge(
                        containerColor = if (action.badgeDanger) Color(0xFFD32F2F) else action.accentColor,
                        contentColor = Color.White
                    ) {
                        Text(action.badgeText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (action.isActive) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = action.accentColor
                    ) {
                        Text(
                            text = "Actif",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Text(
                text = action.title,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Bold,
                color = if (action.isActive) action.accentColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = action.subtitle,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
