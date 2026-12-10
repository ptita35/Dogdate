package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.MainNavTab
import com.example.ui.screens.CommunityTab
import com.example.ui.theme.DogCoralDark
import com.example.ui.theme.DogCoralLight
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealSecondary

/**
 * Dispositions disponibles pour le menu et la barre de navigation du bas.
 * Toutes conservent la barre du bas avec les accès essentiels.
 */
enum class MenuLayoutStyle(
    val title: String,
    val shortLabel: String,
    val subtitle: String,
    val emoji: String
) {
    BARRE_CENTRE(
        title = "Classique · Bouton central",
        shortLabel = "Classique",
        subtitle = "5 boutons en bas avec le menu central ▾",
        emoji = "🎛️"
    ),
    ESSENTIEL_EPURE(
        title = "Épuré · 4 onglets essentiels",
        shortLabel = "Épuré 4",
        subtitle = "Barre allégée (Découverte, Proximité, Messages, Profil)",
        emoji = "✨"
    ),
    PILULE_FLOTTANTE(
        title = "Flottante · Pilule arrondie",
        shortLabel = "Flottante",
        subtitle = "Barre arrondie suspendue avec Parcs en accès rapide",
        emoji = "💊"
    ),
    DIRECT_PARCS(
        title = "Direct · Parcs en 1 clic",
        shortLabel = "Direct",
        subtitle = "5 onglets fixes dont Parcs & Communauté au centre",
        emoji = "🌳"
    );

    companion object {
        fun fromStorageKey(key: String?): MenuLayoutStyle =
            entries.firstOrNull { it.name == key } ?: BARRE_CENTRE
    }
}

/**
 * Niveau de richesse de l'interface :
 * - BASIC : mode complet actuel avec toutes les fonctionnalités et outils avancés
 * - SIMPLIFIED : mode essentiel épuré pour naviguer sans se perdre
 */
enum class AppExperienceMode(
    val title: String,
    val shortLabel: String,
    val subtitle: String,
    val emoji: String
) {
    BASIC(
        title = "Mode Basique (Complet)",
        shortLabel = "Basique",
        subtitle = "Toutes les fonctionnalités de l'app : carte, clubs, outils santé, troc et filtres avancés",
        emoji = "🧩"
    ),
    SIMPLIFIED(
        title = "Mode Simplifié (Essentiel)",
        shortLabel = "Simplifié",
        subtitle = "Interface simple & lisible : Découverte, Autour, Check-in & Balade, Messages et Profil",
        emoji = "🌿"
    );

    companion object {
        fun fromStorageKey(key: String?): AppExperienceMode =
            entries.firstOrNull { it.name == key } ?: BASIC
    }
}

private enum class LogoSubmenuSection {
    COMMUNITY,
    TOOLS,
    LAYOUT,
    PREFERENCES
}

/**
 * En-tête unifié avec le Logo DogDate transformé en menu déroulant interactif
 * (accès directs + sous-menus dépliables) et actions rapides (Disposition, Compte, Filtres).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DogDateLogoTopBar(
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
    shelterDirectoryCount: Int = 0,
    shelterAdoptableCount: Int = 0,
    solidarityWalkCount: Int = 0,
    activeFilterCount: Int,
    onSelectMainTab: (MainNavTab) -> Unit,
    onSelectAdvancedSearch: (Boolean) -> Unit,
    onSelectCommunityTab: (CommunityTab) -> Unit,
    onSelectMenuLayout: (MenuLayoutStyle) -> Unit,
    onSetExperienceMode: (AppExperienceMode) -> Unit = {},
    onOpenMenuLayoutPicker: () -> Unit,
    onOpenFilters: () -> Unit,
    onOpenHealthTools: () -> Unit,
    onOpenDailyTools: () -> Unit,
    onOpenFlashWalk: () -> Unit,
    onOpenIdealDogQuiz: () -> Unit,
    onOpenShelterShowcase: () -> Unit,
    onOpenLogoSelection: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenBetaFeedback: () -> Unit,
    onOpenTutorial: () -> Unit,
    isPremium: Boolean = false,
    isProSubscribed: Boolean = false,
    onOpenSubscription: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeLogo = remember(selectedLogoId) {
        AppLogoCatalog.LOGO_OPTIONS.find { it.id == selectedLogoId } ?: AppLogoCatalog.LOGO_OPTIONS.first()
    }
    var isLogoMenuOpen by remember { mutableStateOf(false) }
    var expandedSubmenu by remember { mutableStateOf<LogoSubmenuSection?>(null) }
    val isSimplified = appExperienceMode == AppExperienceMode.SIMPLIFIED

    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        tonalElevation = 2.dp,
        shadowElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("unified_logo_top_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo interactif ouvrant le menu déroulant (accès directs + sous-menus)
            Box(modifier = Modifier.weight(1f, fill = false)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isLogoMenuOpen) DogCoralLight.copy(alpha = 0.55f) else Color.Transparent,
                    border = if (isLogoMenuOpen) BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.45f)) else null,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            expandedSubmenu = null
                            isLogoMenuOpen = true
                        }
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("app_logo_header_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        // 3 lignes explicites en haut à gauche pour signaler le menu
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DogCoralPrimary.copy(alpha = 0.12f),
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("top_left_menu_hamburger_icon")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Ouvrir le menu principal",
                                    tint = DogCoralPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(activeLogo.primaryColorHex),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Image(
                                painter = painterResource(id = activeLogo.drawableResId),
                                contentDescription = "Logo DogDate",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            FlowRow(
                                verticalArrangement = Arrangement.Center,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Dogdate",
                                    fontSize = 18.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = DogCoralPrimary
                                )
                                Text(
                                    text = "- France",
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogTealSecondary,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = DogCoralPrimary.copy(alpha = 0.14f),
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Menu",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DogCoralDark
                                        )
                                        Icon(
                                            imageVector = if (isLogoMenuOpen) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = DogCoralDark,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = if (isSimplified) {
                                    "🌿 Mode Simplifié • Touchez ici"
                                } else {
                                    "${menuLayoutStyle.emoji} ${menuLayoutStyle.shortLabel} • Touchez le menu"
                                },
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                DropdownMenu(
                    expanded = isLogoMenuOpen,
                    onDismissRequest = { isLogoMenuOpen = false },
                    offset = DpOffset(x = 0.dp, y = 4.dp),
                    modifier = Modifier
                        .widthIn(min = 284.dp, max = 356.dp)
                        .heightIn(max = 560.dp)
                        .testTag("logo_dropdown_menu")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                    ) {
                        // En-tête du menu Logo
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Image(
                                    painter = painterResource(id = activeLogo.drawableResId),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Navigation DogDate",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = when {
                                            isSupervisor -> "Superviseur • Accès complet"
                                            isProAccount -> "Espace Pro • France"
                                            else -> "Communauté France"
                                        },
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DogTealSecondary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${menuLayoutStyle.emoji} ${menuLayoutStyle.shortLabel}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogTealSecondary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }

                        HorizontalDivider()

                        // Bascule rapide entre Mode Basique (Complet) et Mode Simplifié (Essentiel)
                        LogoDirectMenuItem(
                            emoji = if (isSimplified) "🧩" else "🌿",
                            title = if (isSimplified) "Passer en Mode Basique (Complet)" else "Passer en Mode Simplifié (Essentiel)",
                            onClick = {
                                isLogoMenuOpen = false
                                onSetExperienceMode(
                                    if (isSimplified) AppExperienceMode.BASIC else AppExperienceMode.SIMPLIFIED
                                )
                            }
                        )

                        HorizontalDivider()

                        // ==========================
                        // SECTION 1 : ACCÈS DIRECTS
                        // ==========================
                        Text(
                            text = if (isSimplified) "🌿 NAVIGATION ESSENTIELLE" else "⚡ ACCÈS DIRECTS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = DogCoralPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )

                        if (!isProAccount) {
                            LogoDirectMenuItem(
                                emoji = "🃏",
                                title = "Découverte en cartes",
                                isActive = currentTab == MainNavTab.DISCOVERY && !isAdvancedSearchMode,
                                onClick = {
                                    isLogoMenuOpen = false
                                    onSelectAdvancedSearch(false)
                                    onSelectMainTab(MainNavTab.DISCOVERY)
                                }
                            )
                            if (!isSimplified) {
                                LogoDirectMenuItem(
                                    emoji = "🔍",
                                    title = "Recherche avancée",
                                    isActive = currentTab == MainNavTab.DISCOVERY && isAdvancedSearchMode,
                                    onClick = {
                                        isLogoMenuOpen = false
                                        onSelectAdvancedSearch(true)
                                        onSelectMainTab(MainNavTab.DISCOVERY)
                                    }
                                )
                            }
                        } else {
                            LogoDirectMenuItem(
                                emoji = "📅",
                                title = "Carnet de rendez-vous Pro",
                                isActive = currentTab == MainNavTab.PRO_AGENDA,
                                onClick = {
                                    isLogoMenuOpen = false
                                    onSelectMainTab(MainNavTab.PRO_AGENDA)
                                }
                            )
                        }

                        LogoDirectMenuItem(
                            emoji = "📍",
                            title = "À proximité (Autour de moi)",
                            isActive = currentTab == MainNavTab.NEARBY,
                            onClick = {
                                isLogoMenuOpen = false
                                onSelectMainTab(MainNavTab.NEARBY)
                            }
                        )

                        if (isSimplified) {
                            LogoDirectMenuItem(
                                emoji = "🌳",
                                title = "Check-in & Balade",
                                isActive = currentTab == MainNavTab.DUO_WALKS,
                                onClick = {
                                    isLogoMenuOpen = false
                                    onSelectMainTab(MainNavTab.DUO_WALKS)
                                }
                            )
                        }

                        LogoDirectMenuItem(
                            emoji = "💬",
                            title = if (isProAccount) "Messagerie Clients" else "Messages & Matchs",
                            badgeText = if (unreadMatchCount > 0) unreadMatchCount.toString() else null,
                            isActive = currentTab == MainNavTab.CHATS,
                            onClick = {
                                isLogoMenuOpen = false
                                onSelectMainTab(MainNavTab.CHATS)
                            }
                        )

                        LogoDirectMenuItem(
                            emoji = if (isSupervisor) "🛡️" else "⚙️",
                            title = if (isSupervisor) "Espace Superviseur" else "Paramètres / Profil",
                            isActive = currentTab == MainNavTab.PROFILE,
                            onClick = {
                                isLogoMenuOpen = false
                                onSelectMainTab(MainNavTab.PROFILE)
                            }
                        )

                        if (!isSupervisor) {
                            LogoDirectMenuItem(
                                emoji = "✨",
                                title = when {
                                    isPremium && isProSubscribed -> "Premium & Pro+ actifs"
                                    isProSubscribed -> "Compte Pro Payant actif"
                                    isPremium -> "DogDate Premium actif"
                                    isProAccount -> "Passer Pro Payant ⭐"
                                    else -> "Premium & Compte Pro"
                                },
                                badgeText = if (isPremium || isProSubscribed) "ACTIF" else null,
                                onClick = {
                                    isLogoMenuOpen = false
                                    onOpenSubscription(if (isProAccount && !isProSubscribed) 1 else 0)
                                }
                            )
                        }

                        if (!isSimplified) {
                            LogoDirectMenuItem(
                                emoji = "🚨",
                                title = if (hasLostDogAlert) "SOS Chien Perdu (Alerte active)" else "SOS Chien Perdu & Vigilance",
                                highlightDanger = hasLostDogAlert,
                                isActive = currentTab == MainNavTab.DUO_WALKS && selectedCommunityTab == CommunityTab.SAFETY_ALERTS,
                                onClick = {
                                    isLogoMenuOpen = false
                                    onSelectCommunityTab(CommunityTab.SAFETY_ALERTS)
                                    onSelectMainTab(MainNavTab.DUO_WALKS)
                                }
                            )

                            LogoDirectMenuItem(
                                emoji = "🏡",
                                title = "Refuges SPA & Adoption",
                                badgeText = (shelterAdoptableCount + solidarityWalkCount).takeIf { it > 0 }?.toString(),
                                onClick = {
                                    isLogoMenuOpen = false
                                    onOpenShelterShowcase()
                                }
                            )
                        } else {
                            LogoDirectMenuItem(
                                emoji = "❓",
                                title = "Guide d'utilisation",
                                onClick = {
                                    isLogoMenuOpen = false
                                    onOpenTutorial()
                                }
                            )
                        }

                        if (!isSimplified) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        // ==========================
                        // SECTION 2 : SOUS-MENUS
                        // ==========================
                        Text(
                            text = "📂 SOUS-MENUS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = DogTealSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )

                        // Sous-menu 1 : Parcs & Communauté
                        LogoExpandableSubmenuHeader(
                            emoji = "🌳",
                            title = "Parcs & Communauté",
                            subtitle = "${CommunityTab.entries.size} rubriques locales",
                            isExpanded = expandedSubmenu == LogoSubmenuSection.COMMUNITY,
                            onClick = {
                                expandedSubmenu = if (expandedSubmenu == LogoSubmenuSection.COMMUNITY) null else LogoSubmenuSection.COMMUNITY
                            },
                            testTag = "logo_submenu_community"
                        )
                        AnimatedVisibility(visible = expandedSubmenu == LogoSubmenuSection.COMMUNITY) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                    .padding(vertical = 4.dp)
                            ) {
                                CommunityTab.entries.forEach { tab ->
                                    LogoSubmenuChildItem(
                                        emoji = tab.emoji,
                                        title = tab.label,
                                        isSelected = currentTab == MainNavTab.DUO_WALKS && selectedCommunityTab == tab,
                                        onClick = {
                                            isLogoMenuOpen = false
                                            onSelectCommunityTab(tab)
                                            onSelectMainTab(MainNavTab.DUO_WALKS)
                                        }
                                    )
                                }
                                LogoSubmenuChildItem(
                                    emoji = "🏡",
                                    title = if (shelterDirectoryCount > 0) "Refuges SPA ($shelterDirectoryCount)" else "Refuges SPA & Google Maps",
                                    onClick = {
                                        isLogoMenuOpen = false
                                        onOpenShelterShowcase()
                                    }
                                )
                            }
                        }

                        // Sous-menu 2 : Santé, Routine & Outils
                        LogoExpandableSubmenuHeader(
                            emoji = "🩺",
                            title = "Santé, Routine & Outils",
                            subtitle = "Ration, âge, chrono, filtres, SPA",
                            isExpanded = expandedSubmenu == LogoSubmenuSection.TOOLS,
                            onClick = {
                                expandedSubmenu = if (expandedSubmenu == LogoSubmenuSection.TOOLS) null else LogoSubmenuSection.TOOLS
                            },
                            testTag = "logo_submenu_tools"
                        )
                        AnimatedVisibility(visible = expandedSubmenu == LogoSubmenuSection.TOOLS) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                    .padding(vertical = 4.dp)
                            ) {
                                LogoSubmenuChildItem(
                                    emoji = "🥗",
                                    title = "Alimentation & Bien-être",
                                    onClick = {
                                        isLogoMenuOpen = false
                                        onOpenHealthTools()
                                    }
                                )
                                if (!isSupervisor) {
                                    LogoSubmenuChildItem(
                                        emoji = "✅",
                                        title = "Routine, Chrono & Calculateurs",
                                        onClick = {
                                            isLogoMenuOpen = false
                                            onOpenDailyTools()
                                        }
                                    )
                                }
                                if (!isSupervisor && !isProAccount) {
                                    LogoSubmenuChildItem(
                                        emoji = "⚡",
                                        title = "Balade Éclair (1h / 2h)",
                                        onClick = {
                                            isLogoMenuOpen = false
                                            onOpenFlashWalk()
                                        }
                                    )
                                }
                                if (!hasPet && !isSupervisor) {
                                    LogoSubmenuChildItem(
                                        emoji = "🎯",
                                        title = "Quel chien est fait pour moi ?",
                                        onClick = {
                                            isLogoMenuOpen = false
                                            onOpenIdealDogQuiz()
                                        }
                                    )
                                }
                                LogoSubmenuChildItem(
                                    emoji = "🏡",
                                    title = if (shelterDirectoryCount > 0) "Refuges SPA ($shelterDirectoryCount) & Bénévolat" else "Refuges SPA & Bénévolat",
                                    onClick = {
                                        isLogoMenuOpen = false
                                        onOpenShelterShowcase()
                                    }
                                )
                                LogoSubmenuChildItem(
                                    emoji = "🎛️",
                                    title = "Réglages des filtres",
                                    onClick = {
                                        isLogoMenuOpen = false
                                        onOpenFilters()
                                    }
                                )
                            }
                        }

                        // Sous-menu 3 : Disposition du menu
                        LogoExpandableSubmenuHeader(
                            emoji = "🧭",
                            title = "Disposition du menu",
                            subtitle = menuLayoutStyle.title,
                            isExpanded = expandedSubmenu == LogoSubmenuSection.LAYOUT,
                            onClick = {
                                expandedSubmenu = if (expandedSubmenu == LogoSubmenuSection.LAYOUT) null else LogoSubmenuSection.LAYOUT
                            },
                            testTag = "logo_submenu_layout"
                        )
                        AnimatedVisibility(visible = expandedSubmenu == LogoSubmenuSection.LAYOUT) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                    .padding(vertical = 4.dp)
                            ) {
                                MenuLayoutStyle.entries.forEach { style ->
                                    LogoSubmenuChildItem(
                                        emoji = style.emoji,
                                        title = style.title,
                                        isSelected = menuLayoutStyle == style,
                                        onClick = {
                                            onSelectMenuLayout(style)
                                            isLogoMenuOpen = false
                                        }
                                    )
                                }
                                LogoSubmenuChildItem(
                                    emoji = "🖼️",
                                    title = "Aperçu visuel des dispositions...",
                                    onClick = {
                                        isLogoMenuOpen = false
                                        onOpenMenuLayoutPicker()
                                    }
                                )
                            }
                        }

                        // Sous-menu 4 : Logo & Préférences
                        LogoExpandableSubmenuHeader(
                            emoji = "🎨",
                            title = "Logo & Préférences",
                            subtitle = "Icône app, thème, avis bêta, guide",
                            isExpanded = expandedSubmenu == LogoSubmenuSection.PREFERENCES,
                            onClick = {
                                expandedSubmenu = if (expandedSubmenu == LogoSubmenuSection.PREFERENCES) null else LogoSubmenuSection.PREFERENCES
                            },
                            testTag = "logo_submenu_preferences"
                        )
                        AnimatedVisibility(visible = expandedSubmenu == LogoSubmenuSection.PREFERENCES) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                    .padding(vertical = 4.dp)
                            ) {
                                LogoSubmenuChildItem(
                                    emoji = "🎨",
                                    title = "Changer le logo de l'app",
                                    onClick = {
                                        isLogoMenuOpen = false
                                        onOpenLogoSelection()
                                    }
                                )
                                LogoSubmenuChildItem(
                                    emoji = if (isDarkMode) "☀️" else "🌙",
                                    title = if (isDarkMode) "Passer en mode clair" else "Passer en mode sombre",
                                    onClick = {
                                        isLogoMenuOpen = false
                                        onToggleDarkMode()
                                    }
                                )
                                LogoSubmenuChildItem(
                                    emoji = "🧪",
                                    title = "Donner mon avis (Bêta)",
                                    onClick = {
                                        isLogoMenuOpen = false
                                        onOpenBetaFeedback()
                                    }
                                )
                                LogoSubmenuChildItem(
                                    emoji = "❓",
                                    title = "Guide d'utilisation",
                                    onClick = {
                                        isLogoMenuOpen = false
                                        onOpenTutorial()
                                    }
                                )
                            }
                        }
                        }
                    }
                }
            }

            // Actions rapides à droite : Disposition du menu (mode Basique uniquement) et Filtres (sans icône profil)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!isSimplified) {
                    FilledTonalIconButton(
                        onClick = onOpenMenuLayoutPicker,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier.testTag("top_menu_layout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DashboardCustomize,
                            contentDescription = "Changer la disposition du menu",
                            tint = DogTealSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                FilledTonalIconButton(
                    onClick = onOpenFilters,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (activeFilterCount > 0) DogCoralLight else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.testTag("open_filters_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (activeFilterCount > 0) {
                                Badge(
                                    containerColor = DogCoralPrimary,
                                    contentColor = Color.White
                                ) {
                                    Text(activeFilterCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Filtres de recherche",
                            tint = if (activeFilterCount > 0) DogCoralDark else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LogoDirectMenuItem(
    emoji: String,
    title: String,
    badgeText: String? = null,
    highlightDanger: Boolean = false,
    isActive: Boolean = false,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(emoji, fontSize = 15.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        fontWeight = if (isActive || highlightDanger) FontWeight.Bold else FontWeight.SemiBold,
                        color = when {
                            highlightDanger -> Color(0xFFD32F2F)
                            isActive -> DogCoralPrimary
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (badgeText != null) {
                    Badge(containerColor = DogCoralPrimary, contentColor = Color.White) {
                        Text(badgeText, fontSize = 10.sp)
                    }
                } else if (isActive) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = DogCoralPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        },
        onClick = onClick
    )
}

@Composable
private fun LogoExpandableSubmenuHeader(
    emoji: String,
    title: String,
    subtitle: String,
    isExpanded: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(emoji, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isExpanded) DogCoralPrimary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            imageVector = if (isExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.ChevronRight,
            contentDescription = if (isExpanded) "Replier" else "Déplier",
            tint = if (isExpanded) DogCoralPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun LogoSubmenuChildItem(
    emoji: String,
    title: String,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 48.dp)
            .padding(start = 34.dp, end = 14.dp, top = 6.dp, bottom = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(emoji, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 12.5.sp,
                lineHeight = 16.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) DogCoralPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Actif",
                tint = DogCoralPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Barre de navigation du bas multi-dispositions conservant toujours les accès essentiels.
 */
@Composable
fun DogDateBottomNavigationBar(
    menuLayoutStyle: MenuLayoutStyle,
    appExperienceMode: AppExperienceMode = AppExperienceMode.BASIC,
    currentTab: MainNavTab,
    isProAccount: Boolean,
    isSupervisor: Boolean,
    pendingProCount: Int,
    unreadMatchCount: Int,
    hasLostDogAlert: Boolean,
    isCenterNavMenuOpen: Boolean,
    onToggleCenterMenu: (Boolean) -> Unit,
    onSelectMainTab: (MainNavTab) -> Unit,
    onSelectAdvancedSearch: (Boolean) -> Unit,
    centerDropdownContent: @Composable ColumnScope.() -> Unit = {}
) {
    if (appExperienceMode == AppExperienceMode.SIMPLIFIED) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
            tonalElevation = 6.dp,
            windowInsets = WindowInsets.navigationBars,
            modifier = Modifier.testTag("main_bottom_nav_simplified")
        ) {
            EssentialPrimaryNavItem(
                currentTab = currentTab,
                isProAccount = isProAccount,
                pendingProCount = pendingProCount,
                onSelectMainTab = onSelectMainTab,
                onSelectAdvancedSearch = onSelectAdvancedSearch
            )
            EssentialNearbyNavItem(currentTab = currentTab, onSelectMainTab = onSelectMainTab)
            NavigationBarItem(
                selected = currentTab == MainNavTab.DUO_WALKS,
                onClick = { onSelectMainTab(MainNavTab.DUO_WALKS) },
                icon = {
                    BadgedBox(
                        badge = {
                            if (hasLostDogAlert) {
                                Badge(containerColor = Color(0xFFD32F2F)) {
                                    Text("!", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (currentTab == MainNavTab.DUO_WALKS) Icons.Filled.Park else Icons.Outlined.Park,
                            contentDescription = "Check-in et Balade"
                        )
                    }
                },
                label = {
                    Text(
                        text = "Balade",
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = DogTealSecondary,
                    selectedTextColor = DogTealSecondary,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.testTag("nav_walks_tab")
            )
            EssentialChatsNavItem(
                currentTab = currentTab,
                isProAccount = isProAccount,
                unreadMatchCount = unreadMatchCount,
                onSelectMainTab = onSelectMainTab
            )
            EssentialProfileNavItem(
                currentTab = currentTab,
                isProAccount = isProAccount,
                isSupervisor = isSupervisor,
                onSelectMainTab = onSelectMainTab
            )
        }
        return
    }

    when (menuLayoutStyle) {
        MenuLayoutStyle.PILULE_FLOTTANTE -> {
            FloatingPillBottomBar(
                currentTab = currentTab,
                isProAccount = isProAccount,
                isSupervisor = isSupervisor,
                pendingProCount = pendingProCount,
                unreadMatchCount = unreadMatchCount,
                hasLostDogAlert = hasLostDogAlert,
                onSelectMainTab = onSelectMainTab,
                onSelectAdvancedSearch = onSelectAdvancedSearch
            )
        }

        MenuLayoutStyle.ESSENTIEL_EPURE -> {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                tonalElevation = 6.dp,
                windowInsets = WindowInsets.navigationBars,
                modifier = Modifier.testTag("main_bottom_nav_essentiel")
            ) {
                EssentialPrimaryNavItem(
                    currentTab = currentTab,
                    isProAccount = isProAccount,
                    pendingProCount = pendingProCount,
                    onSelectMainTab = onSelectMainTab,
                    onSelectAdvancedSearch = onSelectAdvancedSearch
                )
                EssentialNearbyNavItem(currentTab = currentTab, onSelectMainTab = onSelectMainTab)
                EssentialChatsNavItem(
                    currentTab = currentTab,
                    isProAccount = isProAccount,
                    unreadMatchCount = unreadMatchCount,
                    onSelectMainTab = onSelectMainTab
                )
                EssentialProfileNavItem(
                    currentTab = currentTab,
                    isProAccount = isProAccount,
                    isSupervisor = isSupervisor,
                    onSelectMainTab = onSelectMainTab
                )
            }
        }

        MenuLayoutStyle.DIRECT_PARCS -> {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                windowInsets = WindowInsets.navigationBars,
                modifier = Modifier.testTag("main_bottom_nav_direct")
            ) {
                EssentialPrimaryNavItem(
                    currentTab = currentTab,
                    isProAccount = isProAccount,
                    pendingProCount = pendingProCount,
                    onSelectMainTab = onSelectMainTab,
                    onSelectAdvancedSearch = onSelectAdvancedSearch
                )
                EssentialNearbyNavItem(currentTab = currentTab, onSelectMainTab = onSelectMainTab)
                NavigationBarItem(
                    selected = currentTab == MainNavTab.DUO_WALKS,
                    onClick = { onSelectMainTab(MainNavTab.DUO_WALKS) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (hasLostDogAlert) {
                                    Badge(containerColor = Color(0xFFD32F2F)) {
                                        Text("!", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (currentTab == MainNavTab.DUO_WALKS) Icons.Filled.Park else Icons.Outlined.Park,
                                contentDescription = "Parcs"
                            )
                        }
                    },
                    label = {
                        Text(
                            text = "Parcs",
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DogTealSecondary,
                        selectedTextColor = DogTealSecondary,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.testTag("nav_walks_tab")
                )
                EssentialChatsNavItem(
                    currentTab = currentTab,
                    isProAccount = isProAccount,
                    unreadMatchCount = unreadMatchCount,
                    onSelectMainTab = onSelectMainTab
                )
                EssentialProfileNavItem(
                    currentTab = currentTab,
                    isProAccount = isProAccount,
                    isSupervisor = isSupervisor,
                    onSelectMainTab = onSelectMainTab
                )
            }
        }

        MenuLayoutStyle.BARRE_CENTRE -> {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                windowInsets = WindowInsets.navigationBars,
                modifier = Modifier.testTag("main_bottom_nav")
            ) {
                EssentialPrimaryNavItem(
                    currentTab = currentTab,
                    isProAccount = isProAccount,
                    pendingProCount = pendingProCount,
                    onSelectMainTab = onSelectMainTab,
                    onSelectAdvancedSearch = onSelectAdvancedSearch
                )
                EssentialNearbyNavItem(currentTab = currentTab, onSelectMainTab = onSelectMainTab)

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        NavigationBarItem(
                            selected = currentTab == MainNavTab.DUO_WALKS || isCenterNavMenuOpen,
                            onClick = { onToggleCenterMenu(true) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (hasLostDogAlert) {
                                            Badge(containerColor = Color(0xFFD32F2F)) {
                                                Text("!", color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isCenterNavMenuOpen || currentTab == MainNavTab.DUO_WALKS) DogCoralPrimary
                                                else DogCoralPrimary.copy(alpha = 0.14f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isCenterNavMenuOpen) Icons.Default.KeyboardArrowDown else Icons.Default.Apps,
                                            contentDescription = "Menu de navigation et options",
                                            tint = if (isCenterNavMenuOpen || currentTab == MainNavTab.DUO_WALKS) Color.White else DogCoralPrimary
                                        )
                                    }
                                }
                            },
                            label = {
                                Text(
                                    text = "Menu",
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DogCoralPrimary,
                                selectedTextColor = DogCoralPrimary,
                                indicatorColor = Color.Transparent
                            ),
                            modifier = Modifier.testTag("nav_walks_tab")
                        )
                    }
                }

                EssentialChatsNavItem(
                    currentTab = currentTab,
                    isProAccount = isProAccount,
                    unreadMatchCount = unreadMatchCount,
                    onSelectMainTab = onSelectMainTab
                )
                EssentialProfileNavItem(
                    currentTab = currentTab,
                    isProAccount = isProAccount,
                    isSupervisor = isSupervisor,
                    onSelectMainTab = onSelectMainTab
                )
            }
        }
    }
}

@Composable
private fun FloatingPillBottomBar(
    currentTab: MainNavTab,
    isProAccount: Boolean,
    isSupervisor: Boolean,
    pendingProCount: Int,
    unreadMatchCount: Int,
    hasLostDogAlert: Boolean,
    onSelectMainTab: (MainNavTab) -> Unit,
    onSelectAdvancedSearch: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .testTag("main_bottom_nav_pilule")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingPillTabButton(
                    label = if (isProAccount) "RDV" else "Découv.",
                    icon = if (isProAccount) Icons.Default.EventNote else if (currentTab == MainNavTab.DISCOVERY) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    selected = currentTab == if (isProAccount) MainNavTab.PRO_AGENDA else MainNavTab.DISCOVERY,
                    accentColor = if (isProAccount) Color(0xFF0F766E) else DogCoralPrimary,
                    badgeText = if (isProAccount && pendingProCount > 0) pendingProCount.toString() else null,
                    onClick = {
                        if (isProAccount) {
                            onSelectMainTab(MainNavTab.PRO_AGENDA)
                        } else {
                            onSelectAdvancedSearch(false)
                            onSelectMainTab(MainNavTab.DISCOVERY)
                        }
                    },
                    modifier = Modifier.weight(1f).testTag(if (isProAccount) "nav_pro_agenda_tab" else "nav_discovery_tab")
                )
                FloatingPillTabButton(
                    label = "Autour",
                    icon = if (currentTab == MainNavTab.NEARBY) Icons.Filled.NearMe else Icons.Outlined.NearMe,
                    selected = currentTab == MainNavTab.NEARBY,
                    accentColor = DogTealSecondary,
                    onClick = { onSelectMainTab(MainNavTab.NEARBY) },
                    modifier = Modifier.weight(1f).testTag("nav_nearby_tab")
                )
                FloatingPillTabButton(
                    label = "Parcs",
                    icon = if (currentTab == MainNavTab.DUO_WALKS) Icons.Filled.Park else Icons.Outlined.Park,
                    selected = currentTab == MainNavTab.DUO_WALKS,
                    accentColor = DogTealSecondary,
                    badgeText = if (hasLostDogAlert) "!" else null,
                    badgeDanger = hasLostDogAlert,
                    onClick = { onSelectMainTab(MainNavTab.DUO_WALKS) },
                    modifier = Modifier.weight(1f).testTag("nav_walks_tab")
                )
                FloatingPillTabButton(
                    label = if (isProAccount) "Clients" else "Messages",
                    icon = if (currentTab == MainNavTab.CHATS) Icons.AutoMirrored.Filled.Chat else Icons.Outlined.ChatBubbleOutline,
                    selected = currentTab == MainNavTab.CHATS,
                    accentColor = DogCoralPrimary,
                    badgeText = if (unreadMatchCount > 0) unreadMatchCount.toString() else null,
                    onClick = { onSelectMainTab(MainNavTab.CHATS) },
                    modifier = Modifier.weight(1f).testTag("nav_chats_tab")
                )
                FloatingPillTabButton(
                    label = when {
                        isSupervisor -> "Admin"
                        isProAccount -> "Pro"
                        else -> "Param. /\nProfil"
                    },
                    icon = when {
                        isSupervisor -> Icons.Default.Shield
                        isProAccount -> Icons.Default.BusinessCenter
                        currentTab == MainNavTab.PROFILE -> Icons.Filled.Person
                        else -> Icons.Outlined.Person
                    },
                    selected = currentTab == MainNavTab.PROFILE,
                    accentColor = if (isSupervisor || isProAccount) Color(0xFF0F766E) else DogCoralPrimary,
                    onClick = { onSelectMainTab(MainNavTab.PROFILE) },
                    modifier = Modifier.weight(1f).testTag("nav_profile_tab")
                )
            }
        }
    }
}

@Composable
private fun FloatingPillTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    badgeText: String? = null,
    badgeDanger: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (selected) accentColor.copy(alpha = 0.14f) else Color.Transparent,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
        ) {
            BadgedBox(
                badge = {
                    if (badgeText != null) {
                        Badge(
                            containerColor = if (badgeDanger) Color(0xFFD32F2F) else accentColor,
                            contentColor = Color.White
                        ) {
                            Text(badgeText, fontSize = 9.sp)
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                textAlign = TextAlign.Center,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RowScope.EssentialPrimaryNavItem(
    currentTab: MainNavTab,
    isProAccount: Boolean,
    pendingProCount: Int,
    onSelectMainTab: (MainNavTab) -> Unit,
    onSelectAdvancedSearch: (Boolean) -> Unit
) {
    if (isProAccount) {
        NavigationBarItem(
            selected = currentTab == MainNavTab.PRO_AGENDA,
            onClick = { onSelectMainTab(MainNavTab.PRO_AGENDA) },
            icon = {
                BadgedBox(
                    badge = {
                        if (pendingProCount > 0) {
                            Badge(containerColor = Color(0xFF0F766E), contentColor = Color.White) {
                                Text(pendingProCount.toString())
                            }
                        }
                    }
                ) {
                    Icon(imageVector = Icons.Default.EventNote, contentDescription = "Rendez-vous")
                }
            },
            label = {
                Text("Rendez-vous", fontSize = 10.sp, lineHeight = 12.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF0F766E),
                selectedTextColor = Color(0xFF0F766E),
                indicatorColor = Color(0xFF0F766E).copy(alpha = 0.16f)
            ),
            modifier = Modifier.testTag("nav_pro_agenda_tab")
        )
    } else {
        NavigationBarItem(
            selected = currentTab == MainNavTab.DISCOVERY,
            onClick = {
                onSelectAdvancedSearch(false)
                onSelectMainTab(MainNavTab.DISCOVERY)
            },
            icon = {
                Icon(
                    imageVector = if (currentTab == MainNavTab.DISCOVERY) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Découverte"
                )
            },
            label = {
                Text("Découverte", fontSize = 10.sp, lineHeight = 12.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DogCoralPrimary,
                selectedTextColor = DogCoralPrimary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.testTag("nav_discovery_tab")
        )
    }
}

@Composable
private fun RowScope.EssentialNearbyNavItem(
    currentTab: MainNavTab,
    onSelectMainTab: (MainNavTab) -> Unit
) {
    NavigationBarItem(
        selected = currentTab == MainNavTab.NEARBY,
        onClick = { onSelectMainTab(MainNavTab.NEARBY) },
        icon = {
            Icon(
                imageVector = if (currentTab == MainNavTab.NEARBY) Icons.Filled.NearMe else Icons.Outlined.NearMe,
                contentDescription = "À proximité"
            )
        },
        label = {
            Text("À proximité", fontSize = 10.sp, lineHeight = 12.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = DogTealSecondary,
            selectedTextColor = DogTealSecondary,
            indicatorColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        modifier = Modifier.testTag("nav_nearby_tab")
    )
}

@Composable
private fun RowScope.EssentialChatsNavItem(
    currentTab: MainNavTab,
    isProAccount: Boolean,
    unreadMatchCount: Int,
    onSelectMainTab: (MainNavTab) -> Unit
) {
    NavigationBarItem(
        selected = currentTab == MainNavTab.CHATS,
        onClick = { onSelectMainTab(MainNavTab.CHATS) },
        icon = {
            BadgedBox(
                badge = {
                    if (unreadMatchCount > 0) {
                        Badge(containerColor = DogCoralPrimary, contentColor = Color.White) {
                            Text(unreadMatchCount.toString())
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = if (currentTab == MainNavTab.CHATS) Icons.AutoMirrored.Filled.Chat else Icons.Outlined.ChatBubbleOutline,
                    contentDescription = if (isProAccount) "Clients" else "Messages"
                )
            }
        },
        label = {
            Text(
                text = if (isProAccount) "Clients" else "Messages",
                fontSize = 10.sp,
                lineHeight = 12.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = DogCoralPrimary,
            selectedTextColor = DogCoralPrimary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = Modifier.testTag("nav_chats_tab")
    )
}

@Composable
private fun RowScope.EssentialProfileNavItem(
    currentTab: MainNavTab,
    isProAccount: Boolean,
    isSupervisor: Boolean,
    onSelectMainTab: (MainNavTab) -> Unit
) {
    NavigationBarItem(
        selected = currentTab == MainNavTab.PROFILE,
        onClick = { onSelectMainTab(MainNavTab.PROFILE) },
        icon = {
            Icon(
                imageVector = when {
                    isSupervisor -> Icons.Default.Shield
                    isProAccount -> Icons.Default.BusinessCenter
                    currentTab == MainNavTab.PROFILE -> Icons.Filled.Person
                    else -> Icons.Outlined.Person
                },
                contentDescription = when {
                    isSupervisor -> "Superviseur"
                    isProAccount -> "Espace Pro"
                    else -> "Paramètres et Profil"
                }
            )
        },
        label = {
            Text(
                text = when {
                    isSupervisor -> "Superviseur"
                    isProAccount -> "Espace Pro"
                    else -> "Param. /\nProfil"
                },
                fontSize = 10.sp,
                lineHeight = 11.5.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = if (isSupervisor || isProAccount) Color(0xFF0F766E) else DogCoralPrimary,
            selectedTextColor = if (isSupervisor || isProAccount) Color(0xFF0F766E) else DogCoralPrimary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = Modifier.testTag("nav_profile_tab")
    )
}

/**
 * Fenêtre de choix visuel pour comparer et choisir la disposition du menu.
 */
@Composable
fun MenuLayoutPickerDialog(
    currentStyle: MenuLayoutStyle,
    onSelectStyle: (MenuLayoutStyle) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .testTag("menu_layout_picker_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🧭 Disposition du menu",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Le menu du logo reste toujours accessible en haut, et la barre du bas garde vos onglets essentiels.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                MenuLayoutStyle.entries.forEach { style ->
                    val isSelected = style == currentStyle
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) DogCoralLight.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) DogCoralPrimary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelectStyle(style)
                                onDismiss()
                            }
                            .testTag("layout_option_${style.name}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(style.emoji, fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = style.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) DogCoralDark else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = style.subtitle,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        onSelectStyle(style)
                                        onDismiss()
                                    }
                                )
                            }

                            // Aperçu schématique de la barre du bas
                            MenuLayoutMiniPreview(style = style, isSelected = isSelected)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MenuLayoutMiniPreview(
    style: MenuLayoutStyle,
    isSelected: Boolean
) {
    val previewItems = when (style) {
        MenuLayoutStyle.BARRE_CENTRE -> listOf("❤️", "📍", "⊞ Menu", "💬", "⚙️")
        MenuLayoutStyle.ESSENTIEL_EPURE -> listOf("❤️ Découv.", "📍 Proximité", "💬 Messages", "⚙️ Param. / Profil")
        MenuLayoutStyle.PILULE_FLOTTANTE -> listOf("❤️", "📍", "🌳", "💬", "⚙️")
        MenuLayoutStyle.DIRECT_PARCS -> listOf("❤️", "📍", "🌳 Parcs", "💬", "⚙️")
    }
    val shape = if (style == MenuLayoutStyle.PILULE_FLOTTANTE) RoundedCornerShape(22.dp) else RoundedCornerShape(10.dp)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isSelected) DogCoralPrimary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (style == MenuLayoutStyle.PILULE_FLOTTANTE) 12.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            previewItems.forEachIndexed { idx, label ->
                val isHighlight = (style == MenuLayoutStyle.BARRE_CENTRE && idx == 2) ||
                    (style == MenuLayoutStyle.DIRECT_PARCS && idx == 2) ||
                    (style == MenuLayoutStyle.PILULE_FLOTTANTE && idx == 0)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isHighlight) DogCoralPrimary.copy(alpha = 0.14f) else Color.Transparent)
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Medium,
                        color = if (isHighlight) DogCoralDark else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
