package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val onClick: () -> Unit
)

/**
 * Menu plein écran déclenché par le bouton central à 9 carrés de la barre de navigation par défaut.
 */
@Composable
fun CenterMenuFullScreenDialog(
    selectedLogoId: String,
    menuLayoutStyle: MenuLayoutStyle,
    currentTab: MainNavTab,
    selectedCommunityTab: CommunityTab,
    isAdvancedSearchMode: Boolean,
    isProAccount: Boolean,
    isSupervisor: Boolean,
    hasPet: Boolean,
    isDarkMode: Boolean,
    unreadMatchCount: Int,
    hasLostDogAlert: Boolean,
    activeFilterCount: Int,
    onDismiss: () -> Unit,
    onSelectMainTab: (MainNavTab) -> Unit,
    onSelectAdvancedSearch: (Boolean) -> Unit,
    onSelectCommunityTab: (CommunityTab) -> Unit,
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
    onOpenAdminDashboard: () -> Unit
) {
    val activeLogo = remember(selectedLogoId) {
        AppLogoCatalog.LOGO_OPTIONS.find { it.id == selectedLogoId } ?: AppLogoCatalog.LOGO_OPTIONS.first()
    }
    var searchQuery by remember { mutableStateOf("") }

    val primaryActions = remember(
        currentTab,
        isAdvancedSearchMode,
        isProAccount,
        isSupervisor,
        unreadMatchCount,
        activeFilterCount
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
                    subtitle = "Autour de vous à Rennes",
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
                    emoji = if (isSupervisor) "🛡️" else if (isProAccount) "💼" else "👤",
                    title = if (isSupervisor) "Espace Superviseur" else if (isProAccount) "Mon Espace Pro" else "Mon Profil",
                    subtitle = if (isSupervisor) "Administration" else "Compte, chiens & réglages",
                    accentColor = if (isSupervisor) Color(0xFFF59E0B) else DogCoralPrimary,
                    isActive = currentTab == MainNavTab.PROFILE,
                    onClick = {
                        onDismiss()
                        onSelectMainTab(MainNavTab.PROFILE)
                    }
                )
            )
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

    val communityActions = remember(currentTab, selectedCommunityTab, hasLostDogAlert) {
        CommunityTab.entries.map { tab ->
            val isSos = tab == CommunityTab.SAFETY_ALERTS
            CenterMenuGridAction(
                id = "community_${tab.name}",
                emoji = tab.emoji,
                title = tab.label,
                subtitle = if (isSos && hasLostDogAlert) "Alerte active !" else "Rennes Métropole",
                accentColor = if (isSos && hasLostDogAlert) Color(0xFFD32F2F) else DogTealSecondary,
                badgeText = if (isSos && hasLostDogAlert) "!" else null,
                badgeDanger = isSos && hasLostDogAlert,
                isActive = currentTab == MainNavTab.DUO_WALKS && selectedCommunityTab == tab,
                onClick = {
                    onDismiss()
                    onSelectCommunityTab(tab)
                    onSelectMainTab(MainNavTab.DUO_WALKS)
                }
            )
        }
    }

    val toolActions = remember(isSupervisor, isProAccount, hasPet) {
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
                        title = "Routine, Chrono & Calc.",
                        subtitle = "Tâches, flair, ration, âge",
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
            add(
                CenterMenuGridAction(
                    id = "spa_shelter",
                    emoji = "🐾",
                    title = "Adopter en Refuge (SPA)",
                    subtitle = "Chiens en Ille-et-Vilaine",
                    accentColor = DogCoralDark,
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

    val q = searchQuery.trim()
    val filterList: (List<CenterMenuGridAction>) -> List<CenterMenuGridAction> = { list ->
        if (q.isBlank()) list
        else list.filter {
            it.title.contains(q, ignoreCase = true) || it.subtitle.contains(q, ignoreCase = true)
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
            color = MaterialTheme.colorScheme.background,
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
                                    MaterialTheme.colorScheme.background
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
                                            text = "Menu DogDate",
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
                                                    else -> "Rennes"
                                                },
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSupervisor) Color(0xFFB45309) else DogCoralDark,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Tous vos accès directs, parcs et outils en un clic",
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
                    }
                }

                // Grille plein écran scrollable
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    val fPrimary = filterList(primaryActions)
                    val fCommunity = filterList(communityActions)
                    val fTools = filterList(toolActions)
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
                    } else {
                        if (fPrimary.isNotEmpty()) {
                            CenterMenuSectionGrid(
                                sectionTitle = "⚡ NAVIGATION PRINCIPALE",
                                sectionColor = DogCoralPrimary,
                                items = fPrimary
                            )
                        }
                        if (fCommunity.isNotEmpty()) {
                            CenterMenuSectionGrid(
                                sectionTitle = "🌳 PARCS & COMMUNAUTÉ RENNES",
                                sectionColor = DogTealSecondary,
                                items = fCommunity
                            )
                        }
                        if (fTools.isNotEmpty()) {
                            CenterMenuSectionGrid(
                                sectionTitle = "🛠️ OUTILS CANINS & VIE QUOTIDIENNE",
                                sectionColor = Color(0xFF0F766E),
                                items = fTools
                            )
                        }
                        if (fPrefs.isNotEmpty()) {
                            CenterMenuSectionGrid(
                                sectionTitle = "🎨 PERSONNALISATION & AIDE",
                                sectionColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                items = fPrefs
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { action ->
                    CenterMenuGridTile(
                        action = action,
                        modifier = Modifier.weight(1f)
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
                fontWeight = FontWeight.Bold,
                color = if (action.isActive) action.accentColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = action.subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
