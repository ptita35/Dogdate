package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import android.widget.Toast
import java.util.Locale
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*
import com.example.data.AiMessageTone
import com.example.ui.components.AiMessageAssistantDialog
import com.example.ui.components.FirstMeetupChecklistDialog
import com.example.ui.components.SafetyWalkDialog
import coil.compose.AsyncImage
import com.example.ui.UserProfileData
import com.example.ui.components.AvatarOrPhotoImage
import com.example.ui.components.PresenceStatusPill
import com.example.ui.components.WalkCompatibilityCard

@Composable
fun MatchesAndChatScreen(
    matches: List<MatchItem>,
    favorites: List<FavoriteProfileItem> = emptyList(),
    activeChat: MatchItem?,
    onSelectMatch: (MatchItem) -> Unit,
    onBackFromChat: () -> Unit,
    onSendMessage: (String) -> Unit,
    onProposeWalk: (DatingProfile) -> Unit,
    onRemoveFavorite: (FavoriteProfileItem) -> Unit = {},
    onSendFavoriteNow: (FavoriteProfileItem) -> Unit = {},
    onGenerateAiMessage: (DatingProfile, AiMessageTone, String?, (String) -> Unit) -> Unit = { _, _, _, _ -> },
    isGeneratingAi: Boolean = false,
    userPhoneNumber: String = "",
    onSendPhotoMessage: (String) -> Unit = {},
    onSendVoiceMemo: (Int) -> Unit = {},
    onSendWalkAppointment: (String, String, String) -> Unit = { _, _, _ -> },
    onRespondToWalkProposal: (matchId: String, messageId: String?, walkOrApptId: String?, accept: Boolean) -> Unit = { _, _, _, _ -> },
    onShareLocation: (String, Double, Double) -> Unit = { _, _, _ -> },
    trustedSafetyContact: TrustedSafetyContact = TrustedSafetyContact(),
    safetyWalkSessions: List<SafetyWalkSession> = emptyList(),
    onStartSafetyWalk: (String, String, String, String, String, Int) -> Unit = { _, _, _, _, _, _ -> },
    onConfirmReturnedSafely: (String) -> Unit = {},
    onTriggerDeadManAlert: (String) -> Unit = {},
    onSendWouldYouRather: (WouldYouRatherQuestion, String) -> Unit = { _, _ -> },
    isProAccount: Boolean = false,
    onOpenAdminSupportCenter: (initialTab: Int, initialCategory: String) -> Unit = { _, _ -> },
    onReportAndMonitorUser: (DatingProfile) -> Unit = {},
    onArchiveOrDeleteConversation: (MatchItem) -> Unit = {},
    allProfiles: List<DatingProfile> = emptyList(),
    incomingLikeUserIds: List<String> = emptyList(),
    isPremium: Boolean = false,
    dailyAiRemaining: Int = 3,
    onOpenSubscription: (Int) -> Unit = {},
    onOpenProfileDetails: (DatingProfile) -> Unit = {},
    onLikeBack: (DatingProfile) -> Unit = {},
    userProfile: UserProfileData = UserProfileData(),
    modifier: Modifier = Modifier
) {
    if (activeChat != null) {
        // Individual Chat View
        ChatDetailView(
            match = activeChat,
            userProfile = userProfile,
            onBack = onBackFromChat,
            onSendMessage = onSendMessage,
            onSendPhotoMessage = onSendPhotoMessage,
            onSendVoiceMemo = onSendVoiceMemo,
            onSendWalkAppointment = onSendWalkAppointment,
            onRespondToWalkProposal = { msgId, walkOrApptId, accept ->
                onRespondToWalkProposal(activeChat.id, msgId, walkOrApptId, accept)
            },
            onShareLocation = onShareLocation,
            onProposeWalk = { onProposeWalk(activeChat.profile) },
            onGenerateAiMessage = onGenerateAiMessage,
            isGeneratingAi = isGeneratingAi,
            userPhoneNumber = userPhoneNumber,
            trustedSafetyContact = trustedSafetyContact,
            safetyWalkSessions = safetyWalkSessions,
            onStartSafetyWalk = onStartSafetyWalk,
            onConfirmReturnedSafely = onConfirmReturnedSafely,
            onTriggerDeadManAlert = onTriggerDeadManAlert,
            onSendWouldYouRather = onSendWouldYouRather,
            onOpenAdminSupportCenter = onOpenAdminSupportCenter,
            onReportAndMonitorUser = { onReportAndMonitorUser(activeChat.profile) },
            isPremium = isPremium,
            dailyAiRemaining = dailyAiRemaining,
            modifier = modifier
        )
    } else {
        // Matches List & Conversations View (3 Onglets : Messagerie, Matchs, Favoris)
        MatchesListView(
            matches = matches,
            favorites = favorites,
            isProAccount = isProAccount,
            onSelectMatch = onSelectMatch,
            onProposeWalk = onProposeWalk,
            onRemoveFavorite = onRemoveFavorite,
            onSendFavoriteNow = onSendFavoriteNow,
            onOpenAdminSupportCenter = onOpenAdminSupportCenter,
            onArchiveOrDeleteConversation = onArchiveOrDeleteConversation,
            allProfiles = allProfiles,
            incomingLikeUserIds = incomingLikeUserIds,
            isPremium = isPremium,
            onOpenSubscription = onOpenSubscription,
            onOpenProfileDetails = onOpenProfileDetails,
            onLikeBack = onLikeBack,
            modifier = modifier
        )
    }
}

object ChatFilterHelper {
    fun filterMatches(matches: List<MatchItem>, query: String): List<MatchItem> {
        val q = query.trim().lowercase(Locale.FRANCE)
        if (q.isEmpty()) return matches
        return matches.filter { m ->
            m.profile.human.name.lowercase(Locale.FRANCE).contains(q) ||
                m.profile.dog.name.lowercase(Locale.FRANCE).contains(q) ||
                m.profile.human.city.lowercase(Locale.FRANCE).contains(q) ||
                m.matchedDate.lowercase(Locale.FRANCE).contains(q) ||
                m.messages.any { it.text.lowercase(Locale.FRANCE).contains(q) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MatchesListView(
    matches: List<MatchItem>,
    favorites: List<FavoriteProfileItem>,
    isProAccount: Boolean,
    onSelectMatch: (MatchItem) -> Unit,
    onProposeWalk: (DatingProfile) -> Unit,
    onRemoveFavorite: (FavoriteProfileItem) -> Unit,
    onSendFavoriteNow: (FavoriteProfileItem) -> Unit,
    onOpenAdminSupportCenter: (initialTab: Int, initialCategory: String) -> Unit = { _, _ -> },
    onArchiveOrDeleteConversation: (MatchItem) -> Unit = {},
    allProfiles: List<DatingProfile> = emptyList(),
    incomingLikeUserIds: List<String> = emptyList(),
    isPremium: Boolean = false,
    onOpenSubscription: (Int) -> Unit = {},
    onOpenProfileDetails: (DatingProfile) -> Unit = {},
    onLikeBack: (DatingProfile) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedSection by remember(isProAccount) { mutableStateOf(0) } // 0: Messagerie, 1: Matchs, 2: Favoris secrets
    var searchQuery by remember { mutableStateOf("") }
    var matchPendingDelete by remember { mutableStateOf<MatchItem?>(null) }
    var isLegendVisible by remember { mutableStateOf(false) }

    val adminMatch = remember(matches) {
        matches.find { it.id == "match_admin_official" || it.profile.id == "admin_official_support" }
    }
    val regularMatches = remember(matches) {
        matches.filterNot { MatchSafetyHelper.isAdminOrOfficialMatch(it) }
    }
    val filteredRegularMatches = remember(regularMatches, searchQuery) {
        ChatFilterHelper.filterMatches(regularMatches, searchQuery)
    }
    val unreadCount = remember(matches) {
        matches.count { it.hasUnread }
    }

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val accentCoral = if (isDark) DarkModeCoralText else DogCoralDark
    val accentTeal = if (isDark) DarkModeTealText else DogTealDark
    val accentAmber = if (isDark) DarkModeAmberText else DogAmberDark
    val pastelCoralBg = if (isDark) DarkModeCoralContainer else DogCoralLight
    val onPastelCoralText = if (isDark) Color(0xFFFFE5E6) else OnPastelCoral
    val pastelTealBg = if (isDark) DarkModeTealContainer else DogTealContainer
    val onPastelTealText = if (isDark) Color(0xFFD7F5DB) else OnPastelTeal
    val pastelAmberBg = if (isDark) DarkModeAmberContainer else DogAmberLight
    val onPastelAmberText = if (isDark) Color(0xFFFFEAC9) else OnPastelAmber

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("matches_list_view")
    ) {
        // Top Header
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = if (isProAccount) "Messagerie Clients 💼" else "Messages & Favoris",
                    fontSize = 23.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isProAccount) {
                        "Échanges directs avec les propriétaires d'animaux"
                    } else {
                        "Discussions, affinités mutuelles et favoris secrets"
                    },
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = { isLegendVisible = !isLegendVisible },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .testTag("messages_legend_button")
                ) {
                    Icon(imageVector = Icons.Default.HelpOutline, contentDescription = "Légende", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Légende", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                if (unreadCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DogCoralDark
                    ) {
                        Text(
                            text = "$unreadCount non lu${if (unreadCount > 1) "s" else ""}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = isLegendVisible) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("messages_legend_card")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Légende Messagerie", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = accentCoral)
                    Text("• ⚡ Canal Officiel : annonces de l'équipe DogDate et suivi de vos tickets support", fontSize = 11.5.sp, lineHeight = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text("• 🐾 Affinités : personnes avec un intérêt mutuel pour discuter et vous rencontrer", fontSize = 11.5.sp, lineHeight = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text("• ⭐ Favoris secrets : profils mis de côté pour un envoi différé sans pression", fontSize = 11.5.sp, lineHeight = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text("• 🛡️ Balade Sécurité & 📋 Mémo : disponibles en haut de chaque conversation", fontSize = 11.5.sp, lineHeight = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        // Section Tabs Switcher (masqué en compte Pro : messagerie clients directe)
        if (!isProAccount) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            SegmentedButton(
                selected = selectedSection == 0,
                onClick = { selectedSection = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                icon = {},
                modifier = Modifier.testTag("segment_messagerie_tab")
            ) {
                val adminHasUnread = adminMatch?.hasUnread == true
                Text(
                    text = if (adminHasUnread) "💬 Messagerie 🔴" else "💬 Messagerie",
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
            SegmentedButton(
                selected = selectedSection == 1,
                onClick = { selectedSection = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                icon = {},
                modifier = Modifier.testTag("segment_matches_tab")
            ) {
                Text(
                    text = "🐾 Affinités (${regularMatches.size})",
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
            SegmentedButton(
                selected = selectedSection == 2,
                onClick = { selectedSection = 2 },
                shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                icon = {},
                modifier = Modifier.testTag("segment_favorites_tab")
            ) {
                Text(
                    text = "⭐ Favoris (${favorites.size})",
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (selectedSection == 0 || selectedSection == 1) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Rechercher maître, chien, secteur...",
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Effacer la recherche",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("chat_search_input")
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        when (selectedSection) {
            0 -> {
                // ==========================================
                // 1. ONGLET MESSAGERIE (Discussions Matchs + Admin)
                // ==========================================
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    // Pinned Official Admin Discussion Card
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "CANAL OFFICIEL & ANNONCES 📢",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentAmber
                                )
                                Text(
                                    text = "Administration DogDate",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            val hasAdminUnread = adminMatch?.hasUnread == true
                            val lastAdminMsg = adminMatch?.messages?.lastOrNull()

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .border(
                                        width = if (hasAdminUnread) 2.dp else 1.5.dp,
                                        color = if (hasAdminUnread) DogCoralPrimary else DogAmberTertiary.copy(alpha = 0.8f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        if (adminMatch != null) {
                                            onSelectMatch(adminMatch)
                                        }
                                    }
                                    .testTag("conversation_row_match_admin_official"),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (hasAdminUnread) pastelCoralBg.copy(alpha = 0.94f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(pastelAmberBg)
                                            .border(2.dp, DogAmberTertiary, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("⚡", fontSize = 26.sp)
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "Équipe DogDate ⚡ (Administration)",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Text(
                                                text = lastAdminMsg?.timestamp ?: "Support",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(3.dp))

                                        Text(
                                            text = lastAdminMsg?.text ?: "Annonces officielles, assistance et alertes canines partout en France.",
                                            fontSize = 13.sp,
                                            color = if (hasAdminUnread) accentCoral else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f),
                                            fontWeight = if (hasAdminUnread) FontWeight.SemiBold else FontWeight.Normal,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = pastelAmberBg
                                            ) {
                                                Text(
                                                    text = "Canal officiel • Toujours disponible",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = onPastelAmberText,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            if (hasAdminUnread) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = DogCoralPrimary
                                                ) {
                                                    Text(
                                                        text = "NOUVEAU MESSAGE",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { onOpenAdminSupportCenter(1, "GENERAL") },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 40.dp)
                                                    .testTag("admin_row_tickets_button")
                                            ) {
                                                Text("📋 Mes tickets", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Button(
                                                onClick = { onOpenAdminSupportCenter(0, "GENERAL") },
                                                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 40.dp)
                                                    .testTag("admin_row_new_ticket_button")
                                            ) {
                                                Text("✉️ Écrire au support", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Section Header: Discussions entre maîtres ou clients
                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isProAccount) "DISCUSSIONS CLIENTS GARDE PRO 💬" else "DISCUSSIONS & AFFINITÉS 💬",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                    }

                    if (filteredRegularMatches.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(if (searchQuery.isNotBlank()) "🔍" else if (isProAccount) "💼" else "🐕", fontSize = 36.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = when {
                                            searchQuery.isNotBlank() -> "Aucune discussion trouvée pour « $searchQuery »"
                                            isProAccount -> "Aucune conversation client pour l'instant"
                                            else -> "Aucune discussion pour l'instant"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = when {
                                            searchQuery.isNotBlank() -> "Essayez un autre prénom, nom de chien ou ville en France."
                                            isProAccount -> "Dès qu'un propriétaire réserve un rendez-vous ou vous contacte pour une garde, la conversation apparaît ici."
                                            else -> "Dès qu'un coup de cœur est mutuel avec un maître, votre discussion apparaît ici. Consultez aussi l'onglet « Affinités » !"
                                        },
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredRegularMatches, key = { it.id }) { match ->
                            val lastMessage = match.messages.lastOrNull()
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectMatch(match) }
                                    .testTag("conversation_row_${match.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Dog avatar with human indicator
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                    ) {
                                        if (match.profile.dog.imageResId != null) {
                                            Image(
                                                painter = painterResource(id = match.profile.dog.imageResId),
                                                contentDescription = match.profile.dog.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(DogCoralLight),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(if (match.profile.human.hasPet) match.profile.dog.breed.emoji else "💚", fontSize = 24.sp)
                                                }
                                            }

                                            // Small human badge
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(match.profile.human.avatarBgColorHex))
                                                    .border(1.5.dp, Color.White, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    match.profile.human.name.take(1),
                                                    color = Color.White,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(14.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = match.profile.displayTitleWithPet,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            Text(
                                                text = lastMessage?.timestamp ?: match.matchedDate,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        PresenceStatusPill(
                                            lastActiveAtMillis = match.profile.human.lastActiveAtMillis,
                                            isOnline = match.profile.human.isOnline,
                                            modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = lastMessage?.text ?: "Vous avez matché ! Dites bonjour 🐾",
                                            fontSize = 13.sp,
                                            lineHeight = 17.sp,
                                            color = if (match.hasUnread) accentCoral else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                            fontWeight = if (match.hasUnread) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        // Walk badge if planned
                                        val walk = match.scheduledWalk
                                        if (walk != null) {
                                            val isPending = walk.status == WalkStatus.PROPOSEE
                                            val isCancelled = walk.status == WalkStatus.ANNULEE
                                            val badgeBg = when {
                                                isCancelled -> if (isDark) DarkModeCoralContainer else DogCoralLight
                                                isPending -> pastelAmberBg
                                                else -> pastelTealBg
                                            }
                                            val badgeFg = when {
                                                isCancelled -> onPastelCoralText
                                                isPending -> onPastelAmberText
                                                else -> onPastelTealText
                                            }
                                            val badgePrefix = when {
                                                isCancelled -> "❌ Refusée :"
                                                isPending -> "⏳ À valider :"
                                                else -> "🌳 Confirmée :"
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = badgeBg
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "$badgePrefix ${walk.dateTime} • ${walk.location}",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = badgeFg,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    IconButton(
                                        onClick = { matchPendingDelete = match },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("delete_conversation_btn_${match.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Supprimer ou archiver la discussion",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 0.5.dp)
                        }
                    }
                }
            }

            1 -> {
                // ==========================================
                // 2. ONGLET MATCHS (Qui m'a liké + Liste complète des profils matchés)
                // ==========================================
                val matchedIds = remember(matches) { matches.map { it.profile.id }.toSet() }
                val pendingLikerIds = remember(incomingLikeUserIds, matchedIds) {
                    incomingLikeUserIds.filter { it !in matchedIds }
                }
                val likerProfiles = remember(pendingLikerIds, allProfiles) {
                    pendingLikerIds.mapNotNull { id -> allProfiles.find { it.id == id } }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (pendingLikerIds.isNotEmpty() || !isPremium) {
                        item(key = "who_liked_me_card") {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isPremium) DogAmberLight.copy(alpha = 0.25f) else DogCoralLight.copy(alpha = 0.35f)
                                ),
                                border = BorderStroke(1.dp, if (isPremium) DogAmberDark.copy(alpha = 0.45f) else DogCoralPrimary.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("who_liked_me_card")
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
                                        Text(
                                            text = "💘 Qui m'a liké (${pendingLikerIds.size})",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isPremium) Color(0xFFF59E0B) else DogCoralPrimary
                                        ) {
                                            Text(
                                                text = if (isPremium) "✨ PREMIUM" else "🔒 PREMIUM",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    if (pendingLikerIds.isEmpty()) {
                                        Text(
                                            text = if (isPremium) {
                                                "Aucun nouveau like en attente pour le moment. Vos prochains likes apparaîtront ici dès qu'un membre vous aime !"
                                            } else {
                                                "Passez à DogDate Premium pour découvrir instantanément qui vous a liké, sans limite de likes ni d'annulations."
                                            },
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 16.sp
                                        )
                                    } else if (!isPremium) {
                                        Text(
                                            text = "${pendingLikerIds.size} personne(s) attendent votre réponse ! Passez à DogDate Premium pour voir leurs profils immédiatement.",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 16.sp
                                        )
                                    } else if (likerProfiles.isEmpty()) {
                                        Text(
                                            text = "${pendingLikerIds.size} like(s) reçu(s). Chargement des profils en cours…",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            items(likerProfiles, key = { "liker_${it.id}" }) { liker ->
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = MaterialTheme.colorScheme.surface,
                                                    border = BorderStroke(1.dp, DogAmberDark.copy(alpha = 0.3f)),
                                                    modifier = Modifier
                                                        .width(132.dp)
                                                        .clickable { onOpenProfileDetails(liker) }
                                                        .testTag("liker_card_${liker.id}")
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(10.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(52.dp)
                                                                .clip(CircleShape)
                                                                .background(DogCoralLight),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(if (liker.human.hasPet) liker.dog.breed.emoji else "💚", fontSize = 24.sp)
                                                        }
                                                        Text(
                                                            text = "${liker.human.name}, ${liker.human.age}",
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = liker.human.city,
                                                            fontSize = 10.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Button(
                                                            onClick = { onLikeBack(liker) },
                                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                            shape = RoundedCornerShape(10.dp),
                                                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .heightIn(min = 36.dp)
                                                        ) {
                                                            Text("❤️ Matcher", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (!isPremium) {
                                        Button(
                                            onClick = { onOpenSubscription(0) },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("unlock_who_liked_me_btn")
                                        ) {
                                            Text("✨ Débloquer avec DogDate Premium", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (filteredRegularMatches.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("🐾", fontSize = 48.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Aucun match pour l'instant",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Continuez à swiper dans l'onglet 'Découvrir' pour démarrer des conversations et organiser des balades !",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        // Quick Carousel at top of Matchs tab
                        item {
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text(
                                    text = "NOUVEAUX MATCHS RAPIDES 🐾",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentCoral,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(filteredRegularMatches, key = { "carousel_${it.id}" }) { match ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onSelectMatch(match) }
                                                .padding(2.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(62.dp)
                                                    .clip(CircleShape)
                                                    .border(2.dp, DogCoralPrimary, CircleShape)
                                            ) {
                                                if (match.profile.dog.imageResId != null) {
                                                    Image(
                                                        painter = painterResource(id = match.profile.dog.imageResId),
                                                        contentDescription = match.profile.dog.name,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(DogCoralLight),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(if (match.profile.human.hasPet) match.profile.dog.breed.emoji else "💚", fontSize = 24.sp)
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = if (match.profile.human.hasPet && match.profile.dog.name.isNotBlank()) match.profile.dog.name else match.profile.human.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Detailed Match Cards
                        item {
                            Text(
                                text = "PROFILS MATCHÉS (${filteredRegularMatches.size})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                            )
                        }

                        items(filteredRegularMatches, key = { "card_${it.id}" }) { match ->
                            val dog = match.profile.dog
                            val human = match.profile.human

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("match_card_${match.id}"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Dog Photo / Avatar
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .border(1.5.dp, DogCoralPrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                        ) {
                                            if (dog.imageResId != null) {
                                                Image(
                                                    painter = painterResource(id = dog.imageResId),
                                                    contentDescription = dog.name,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(DogCoralLight),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(if (match.profile.human.hasPet) dog.breed.emoji else "💚", fontSize = 32.sp)
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.width(14.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = if (match.profile.human.hasPet && dog.name.isNotBlank()) {
                                                            "${dog.name}, ${dog.ageMonths / 12} an${if (dog.ageMonths >= 24) "s" else ""}"
                                                        } else {
                                                            "${human.name}, ${human.age} ans 💚"
                                                        },
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 17.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = pastelCoralBg
                                                ) {
                                                    Text(
                                                        text = "${match.profile.compatibilityPercentage}% compatible",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = onPastelCoralText,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(2.dp))

                                            Text(
                                                text = "${dog.breed.displayName} • ${dog.gender}",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "Maître : ${human.name}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (human.isCertifiedMaster) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("🛡️", fontSize = 12.sp)
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "• à ${String.format(Locale.FRANCE, "%.1f", human.distanceKm)} km",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            if (human.favoriteSpots.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = "🌳 ${human.favoriteSpots.first()}",
                                                    fontSize = 11.sp,
                                                    lineHeight = 14.sp,
                                                    color = accentTeal,
                                                    fontWeight = FontWeight.Medium,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 0.5.dp)
                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Action Buttons: Discuter & Proposer une balade
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onSelectMatch(match) },
                                            modifier = Modifier.weight(1f).testTag("match_chat_btn_${match.id}"),
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(vertical = 8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Discuter", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = { onProposeWalk(match.profile) },
                                            modifier = Modifier.weight(1f).testTag("match_propose_walk_btn_${match.id}"),
                                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(vertical = 8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                                tint = Color.White
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Proposer balade", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // ==========================================
                // 3. ONGLET FAVORIS SECRETS (Envoi secret sans stress)
                // ==========================================
                FavoritesSectionView(
                    favorites = favorites,
                    onRemoveFavorite = onRemoveFavorite,
                    onSendFavoriteNow = onSendFavoriteNow
                )
            }
        }
    }

    matchPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { matchPendingDelete = null },
            title = {
                Text(
                    text = "Supprimer cette discussion ?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "La conversation avec ${target.profile.displayTitleWithPet} sera retirée de votre messagerie.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onArchiveOrDeleteConversation(target)
                        matchPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PassRed),
                    modifier = Modifier.testTag("confirm_delete_conversation_btn")
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { matchPendingDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatDetailView(
    match: MatchItem,
    userProfile: UserProfileData = UserProfileData(),
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendPhotoMessage: (String) -> Unit = {},
    onSendVoiceMemo: (Int) -> Unit = {},
    onSendWalkAppointment: (String, String, String) -> Unit = { _, _, _ -> },
    onRespondToWalkProposal: (messageId: String?, walkOrApptId: String?, accept: Boolean) -> Unit = { _, _, _ -> },
    onShareLocation: (String, Double, Double) -> Unit = { _, _, _ -> },
    onProposeWalk: () -> Unit,
    onGenerateAiMessage: (DatingProfile, AiMessageTone, String?, (String) -> Unit) -> Unit = { _, _, _, _ -> },
    isGeneratingAi: Boolean = false,
    userPhoneNumber: String = "",
    trustedSafetyContact: TrustedSafetyContact = TrustedSafetyContact(),
    safetyWalkSessions: List<SafetyWalkSession> = emptyList(),
    onStartSafetyWalk: (String, String, String, String, String, Int) -> Unit = { _, _, _, _, _, _ -> },
    onConfirmReturnedSafely: (String) -> Unit = {},
    onTriggerDeadManAlert: (String) -> Unit = {},
    onSendWouldYouRather: (WouldYouRatherQuestion, String) -> Unit = { _, _ -> },
    onOpenAdminSupportCenter: (initialTab: Int, initialCategory: String) -> Unit = { _, _ -> },
    onReportAndMonitorUser: () -> Unit = {},
    isPremium: Boolean = false,
    dailyAiRemaining: Int = 3,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val isAdminChannel = remember(match.id, match.profile.id) {
        match.id == "match_admin_official" || match.profile.id == "admin_official_support"
    }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val accentCoral = if (isDark) DarkModeCoralText else DogCoralDark
    val accentTeal = if (isDark) DarkModeTealText else DogTealDark
    val accentAmber = if (isDark) DarkModeAmberText else DogAmberDark
    val pastelCoralBg = if (isDark) DarkModeCoralContainer else DogCoralLight
    val onPastelCoralText = if (isDark) Color(0xFFFFE5E6) else OnPastelCoral
    val pastelTealBg = if (isDark) DarkModeTealContainer else DogTealContainer
    val onPastelTealText = if (isDark) Color(0xFFD7F5DB) else OnPastelTeal
    val pastelAmberBg = if (isDark) DarkModeAmberContainer else DogAmberLight
    val onPastelAmberText = if (isDark) Color(0xFFFFEAC9) else OnPastelAmber

    var inputText by remember { mutableStateOf("") }
    var isAiAssistantOpen by remember { mutableStateOf(false) }
    var isSharePhoneDialogVisible by remember { mutableStateOf(false) }
    var isScheduleAppointmentOpen by remember { mutableStateOf(false) }
    var isShareLocationOpen by remember { mutableStateOf(false) }
    var isSafetyWalkDialogOpen by remember { mutableStateOf(false) }
    var isMeetupChecklistOpen by remember { mutableStateOf(false) }
    var isWouldYouRatherOpen by remember { mutableStateOf(false) }
    val messagesListState = rememberLazyListState()

    LaunchedEffect(match.id, match.messages.size) {
        if (match.messages.isNotEmpty()) {
            messagesListState.animateScrollToItem(match.messages.size)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSendPhotoMessage(uri.toString())
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("chat_detail_view")
    ) {
        // Chat App Bar
        TopAppBar(
            title = {
                if (isAdminChannel) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(pastelAmberBg)
                                .border(1.5.dp, DogAmberTertiary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⚡", fontSize = 19.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Équipe DogDate ⚡",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Administration & Support Officiel",
                                fontSize = 11.sp,
                                color = accentTeal,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                        ) {
                            if (match.profile.dog.imageResId != null) {
                                Image(
                                    painter = painterResource(id = match.profile.dog.imageResId),
                                    contentDescription = match.profile.dog.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(if (match.profile.human.hasPet) match.profile.dog.breed.emoji else "💚", fontSize = 20.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = match.profile.displayTitleWithPet,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = buildString {
                                    if (match.profile.human.hasPet) {
                                        append("${match.profile.dog.breed.displayName} • à ${String.format("%.1f", match.profile.human.distanceKm)} km")
                                    } else {
                                        append("Passionné(e) d'animaux • à ${String.format("%.1f", match.profile.human.distanceKm)} km")
                                    }
                                    val presenceText = PresenceHelper.formatPresence(
                                        match.profile.human.lastActiveAtMillis,
                                        match.profile.human.isOnline
                                    )
                                    if (!presenceText.isNullOrBlank()) {
                                        append(" • ")
                                        append(presenceText)
                                    }
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                }
            },
            actions = {
                if (isAdminChannel) {
                    FilledTonalButton(
                        onClick = { onOpenAdminSupportCenter(1, "GENERAL") },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = pastelAmberBg),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .testTag("chat_admin_tickets_button")
                    ) {
                        Text("📋 Tickets", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelAmberText)
                    }
                    Button(
                        onClick = { onOpenAdminSupportCenter(0, "GENERAL") },
                        colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("chat_admin_new_ticket_button")
                    ) {
                        Text("✉️ Ticket", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    // Button to schedule walk appointment in chat
                    FilledTonalIconButton(
                        onClick = { isScheduleAppointmentOpen = true },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = pastelTealBg),
                        modifier = Modifier.testTag("chat_schedule_rdv_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Fixer RDV",
                            tint = onPastelTealText,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // AI Assistant Magic Wand Button
                    FilledTonalIconButton(
                        onClick = { isAiAssistantOpen = true },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = pastelCoralBg),
                        modifier = Modifier.testTag("chat_open_ai_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Rédiger avec l'IA",
                            tint = onPastelCoralText,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Report & Surveillance button
                    FilledTonalIconButton(
                        onClick = onReportAndMonitorUser,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (isDark) Color(0xFF541C1F) else Color(0xFFFFEBEE)
                        ),
                        modifier = Modifier.testTag("chat_report_surveillance_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = "Signaler et mettre sous surveillance",
                            tint = if (isDark) Color(0xFFFFCDD2) else Color(0xFFC62828),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Button to propose walk directly from chat
                    Button(
                        onClick = onProposeWalk,
                        colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.padding(end = 8.dp).testTag("chat_propose_walk_button")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Balade", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Bannière Balade en sécurité active + Dead Man's Switch (#25)
        val ongoingSafetySession = safetyWalkSessions.firstOrNull { !it.returnedSafely }
        if (ongoingSafetySession != null) {
            val deadlineMillis = ongoingSafetySession.expectedReturnMillis ?: 0L
            val isOverdue = deadlineMillis > 0L && System.currentTimeMillis() > deadlineMillis
            Surface(
                color = if (isOverdue || ongoingSafetySession.deadManAlertTriggered) {
                    if (isDark) Color(0xFF5E1B1E) else Color(0xFFFFEBEE)
                } else pastelTealBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isSafetyWalkDialogOpen = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val bannerTextColor = if (isOverdue || ongoingSafetySession.deadManAlertTriggered) {
                        if (isDark) Color(0xFFFFCDD2) else Color(0xFFB71C1C)
                    } else onPastelTealText
                    Text(
                        text = if (isOverdue || ongoingSafetySession.deadManAlertTriggered) {
                            "⏰ Retour prévu dépassé (${ongoingSafetySession.expectedReturnDisplay}) ! Confirmez ou alertez"
                        } else {
                            "🛡️ Balade sécurisée (${ongoingSafetySession.location}${if (ongoingSafetySession.expectedReturnDisplay.isNotBlank()) " • Retour ${ongoingSafetySession.expectedReturnDisplay}" else ""})"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = bannerTextColor,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { onConfirmReturnedSafely(ongoingSafetySession.id) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text("Bien rentré(e) ✅", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelTealText)
                    }
                }
            }
        }

        // Messages List
        LazyColumn(
            state = messagesListState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            reverseLayout = false,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            // Intro Card (Admin Support vs Match Canin)
            item {
                if (isAdminChannel) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = pastelAmberBg.copy(alpha = 0.94f)),
                        border = BorderStroke(1.dp, DogAmberTertiary.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "⚡ Canal Direct Administration DogDate",
                                fontWeight = FontWeight.Black,
                                color = onPastelAmberText,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Écrivez directement ci-dessous ou ouvrez un ticket structuré (catégorie, urgence, pièce jointe) vers nos boîtes officielles (Dogdate : dogdate@netc.fr · Assistance : dogdate-assistance@netc.fr · Pro : dogdate-france-pro@netc.fr · Rennes : dogdate-rennes@netc.fr · France : dogdate-france@netc.fr).",
                                fontSize = 11.5.sp,
                                color = onPastelAmberText.copy(alpha = 0.92f),
                                textAlign = TextAlign.Center
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onOpenAdminSupportCenter(1, "GENERAL") },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 40.dp)
                                ) {
                                    Text("📋 Suivi tickets", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelAmberText)
                                }
                                Button(
                                    onClick = { onOpenAdminSupportCenter(0, "GENERAL") },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 40.dp)
                                ) {
                                    Text("✉️ Ticket structuré", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = pastelCoralBg.copy(alpha = 0.94f)),
                        border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🐾 Duo canin confirmé !", fontWeight = FontWeight.Bold, color = onPastelCoralText, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Vous et ${match.profile.human.name} avez eu un coup de cœur mutuel. Échangez des photos de vos toutous, un vocal ou proposez un lieu de rendez-vous !",
                                fontSize = 12.sp,
                                color = onPastelCoralText.copy(alpha = 0.92f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            itemsIndexed(match.messages, key = { index, message -> "${message.id}_$index" }) { _, message ->
                MessageBubble(
                    message = message,
                    partnerName = if (isAdminChannel) "Administration DogDate ⚡" else match.profile.human.name,
                    dogName = if (isAdminChannel) "" else match.profile.dog.name,
                    userProfile = userProfile,
                    partnerProfile = if (isAdminChannel) null else match.profile,
                    onRespondToWalk = { msgId, walkOrApptId, accept ->
                        onRespondToWalkProposal(msgId, walkOrApptId, accept)
                    }
                )
            }
        }

        // Quick Reply & Action Suggestions
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isAdminChannel) {
                item {
                    AssistChip(
                        onClick = { onOpenAdminSupportCenter(0, "GENERAL") },
                        label = { Text("✉️ Ticket structuré", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelTealText) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = pastelTealBg),
                        modifier = Modifier.testTag("admin_chip_compose_ticket")
                    )
                }
                item {
                    AssistChip(
                        onClick = { onOpenAdminSupportCenter(1, "GENERAL") },
                        label = { Text("📋 Suivi réponses", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelAmberText) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = pastelAmberBg),
                        modifier = Modifier.testTag("admin_chip_track_tickets")
                    )
                }
                item {
                    AssistChip(
                        onClick = { onOpenAdminSupportCenter(0, "BUG") },
                        label = { Text("🐛 Signaler un bug", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelCoralText) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = pastelCoralBg),
                        modifier = Modifier.testTag("admin_chip_bug")
                    )
                }
                item {
                    AssistChip(
                        onClick = { onOpenAdminSupportCenter(0, "COMPTE_PRO") },
                        label = { Text("💼 Compte Pro / Certif", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelTealText) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = pastelTealBg),
                        modifier = Modifier.testTag("admin_chip_pro")
                    )
                }
            } else {
            // Bouton Fixer RDV de balade
            item {
                AssistChip(
                    onClick = { isScheduleAppointmentOpen = true },
                    label = {
                        Text("📅 Fixer un RDV", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelTealText)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = onPastelTealText,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(containerColor = pastelTealBg),
                    modifier = Modifier.testTag("quick_schedule_rdv_chip")
                )
            }

            // Bouton Partager point GPS / Itinéraire direct
            item {
                AssistChip(
                    onClick = { isShareLocationOpen = true },
                    label = {
                        Text("📍 Lieu de RDV", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelTealText)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = onPastelTealText,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(containerColor = pastelTealBg),
                    modifier = Modifier.testTag("quick_share_location_chip")
                )
            }

            // Bouton Balade en sécurité
            item {
                AssistChip(
                    onClick = { isSafetyWalkDialogOpen = true },
                    label = {
                        Text("🛡️ Balade en sécurité", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelTealText)
                    },
                    colors = AssistChipDefaults.assistChipColors(containerColor = pastelTealBg),
                    modifier = Modifier.testTag("quick_safety_walk_chip")
                )
            }

            // Bouton Guide express 1ère rencontre canine
            item {
                AssistChip(
                    onClick = { isMeetupChecklistOpen = true },
                    label = {
                        Text("📋 Guide 1ère rencontre", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelAmberText)
                    },
                    colors = AssistChipDefaults.assistChipColors(containerColor = pastelAmberBg),
                    modifier = Modifier.testTag("quick_first_meetup_guide_chip")
                )
            }

            // Mini-jeu « Tu préfères… » (#6)
            item {
                AssistChip(
                    onClick = { isWouldYouRatherOpen = true },
                    label = {
                        Text("🎲 Tu préfères…", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelCoralText)
                    },
                    colors = AssistChipDefaults.assistChipColors(containerColor = pastelCoralBg),
                    modifier = Modifier.testTag("quick_would_you_rather_chip")
                )
            }

            // Prominent AI suggestion chip
            item {
                AssistChip(
                    onClick = { isAiAssistantOpen = true },
                    label = {
                        Text(
                            text = if (isPremium) "✨ Rédiger avec l'IA" else "✨ Rédiger avec l'IA ($dailyAiRemaining rest.)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = onPastelCoralText
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = onPastelCoralText,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(containerColor = pastelCoralBg),
                    modifier = Modifier.testTag("quick_ai_chip")
                )
            }

            // Bouton Partager mon Numéro (Privé par défaut, envoyé sur demande)
            item {
                AssistChip(
                    onClick = { isSharePhoneDialogVisible = true },
                    label = {
                        Text("📱 Envoyer mon numéro", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelTealText)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            tint = onPastelTealText,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(containerColor = pastelTealBg),
                    modifier = Modifier.testTag("quick_share_phone_chip")
                )
            }

            // Réponses rapides dédiées aux gardes de soirée & occasionnelles
            item {
                AssistChip(
                    onClick = {
                        inputText = "🌙 Coucou ! Pour la garde de soirée, tu pars vers quelle heure et tu penses rentrer vers quelle heure ?"
                    },
                    label = {
                        Text("🌙 Horaires soirée", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelAmberText)
                    },
                    colors = AssistChipDefaults.assistChipColors(containerColor = pastelAmberBg),
                    modifier = Modifier.testTag("quick_sitting_hours_chip")
                )
            }
            item {
                AssistChip(
                    onClick = {
                        inputText = "🥣 Peux-tu me donner les consignes de repas, la dernière sortie pipi (ex : 22h) et ses habitudes du soir ?"
                    },
                    label = {
                        Text("🥣 Consignes repas & 22h", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelTealText)
                    },
                    colors = AssistChipDefaults.assistChipColors(containerColor = pastelTealBg),
                    modifier = Modifier.testTag("quick_sitting_instructions_chip")
                )
            }
            item {
                AssistChip(
                    onClick = {
                        inputText = "📸 Tout se passe très bien par ici ! Je t'envoie des nouvelles et une photo tout à l'heure 🐾"
                    },
                    label = {
                        Text("📸 Nouvelles / photo ?", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onPastelCoralText)
                    },
                    colors = AssistChipDefaults.assistChipColors(containerColor = pastelCoralBg),
                    modifier = Modifier.testTag("quick_sitting_photo_chip")
                )
            }
            }
        }

        // Message Input Field with Photo and Mic attachments
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Photo Attachment Button
                IconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        .testTag("chat_pick_photo_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = "Envoyer une photo",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Voice Memo Button
                IconButton(
                    onClick = {
                        Toast.makeText(context, "🎙️ Mémo vocal enregistré (0:14) !", Toast.LENGTH_SHORT).show()
                        onSendVoiceMemo(14)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                        .testTag("chat_voice_memo_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Envoyer un vocal",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Écrire un message...", fontSize = 13.sp) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputText.isNotBlank()) {
                                onSendMessage(inputText)
                                inputText = ""
                            }
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field"),
                    shape = RoundedCornerShape(20.dp),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    },
                    enabled = inputText.isNotBlank(),
                    modifier = Modifier
                        .size(48.dp)
                        .background(if (inputText.isNotBlank()) DogCoralPrimary else MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        .testTag("send_message_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Envoyer",
                        tint = if (inputText.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (isAiAssistantOpen) {
        AiMessageAssistantDialog(
            targetProfile = match.profile,
            isGenerating = isGeneratingAi,
            onGenerate = { tone, instruction, onResultCallback ->
                onGenerateAiMessage(match.profile, tone, instruction) { draftedText ->
                    onResultCallback(draftedText)
                }
            },
            onUseMessage = { text ->
                inputText = text
            },
            onDismiss = { isAiAssistantOpen = false }
        )
    }

    if (isSafetyWalkDialogOpen) {
        SafetyWalkDialog(
            partnerName = match.profile.human.name,
            defaultLocation = match.profile.human.favoriteSpots.firstOrNull() ?: "Parc à proximité",
            defaultDateTime = "Aujourd'hui",
            savedTrustedContact = trustedSafetyContact,
            activeSessions = safetyWalkSessions,
            onStartSession = onStartSafetyWalk,
            onConfirmReturnedSafely = onConfirmReturnedSafely,
            onTriggerDeadManAlert = onTriggerDeadManAlert,
            onDismiss = { isSafetyWalkDialogOpen = false }
        )
    }

    if (isMeetupChecklistOpen) {
        FirstMeetupChecklistDialog(
            onDismiss = { isMeetupChecklistOpen = false }
        )
    }

    if (isWouldYouRatherOpen) {
        AlertDialog(
            onDismissRequest = { isWouldYouRatherOpen = false },
            title = { Text("🎲 Brise-glace « Tu préfères… »", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(com.example.data.ExtendedDogDateData.WOULD_YOU_RATHER_QUESTIONS) { q ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${q.categoryEmoji} Choisissez votre réponse à envoyer :", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Button(
                                    onClick = {
                                        onSendWouldYouRather(q, q.optionA)
                                        isWouldYouRatherOpen = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(q.optionA, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onSendWouldYouRather(q, q.optionB)
                                        isWouldYouRatherOpen = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(q.optionB, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { isWouldYouRatherOpen = false }) { Text("Fermer") }
            }
        )
    }

    // Modal Fixer un Rendez-vous de Balade (avec choix libre ou parc recommandé)
    if (isScheduleAppointmentOpen) {
        val partnerCity = match.profile.human.city.trim()
        val cityParks = com.example.data.DogDatingData.FRANCE_PARK_SPOTS
            .filter { spot ->
                itMatchesCity(spot, partnerCity)
            }
            .map { it.name }
        val allOtherParks = com.example.data.DogDatingData.FRANCE_PARK_SPOTS
            .filter { it.type != SpotType.VETERINAIRE_URGENCE }
            .map { "${it.name} (${it.sector})" }
        val suggestedSpots = (
            match.profile.human.favoriteSpots.filter { it.isNotBlank() } +
                cityParks +
                listOf(
                    if (partnerCity.isNotBlank() && !partnerCity.equals("France", ignoreCase = true)) {
                        "Parc principal ($partnerCity)"
                    } else {
                        "Parc ou espace vert à proximité"
                    },
                    "Caniparc du secteur",
                    "Berges / Chemin piéton calme",
                    "Café dog-friendly"
                )
            ).distinct()
        val timeOptions = listOf(
            "Aujourd'hui à 17h30",
            "Demain à 11h00",
            "Demain à 15h30",
            "Samedi à 10h30",
            "Samedi à 14h30",
            "Dimanche à 15h00"
        )
        var selectedSpot by remember { mutableStateOf(suggestedSpots.first()) }
        var customSpotInput by remember { mutableStateOf("") }
        var selectedTime by remember { mutableStateOf(timeOptions.first()) }
        var customTimeInput by remember { mutableStateOf("") }
        var customNote by remember { mutableStateOf("On apporte la balle et les friandises !") }

        AlertDialog(
            onDismissRequest = { isScheduleAppointmentOpen = false },
            icon = {
                Icon(Icons.Default.CalendarToday, contentDescription = null, tint = DogTealSecondary, modifier = Modifier.size(34.dp))
            },
            title = {
                Text("Proposer un RDV de balade", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "Votre binôme devra accepter la proposition pour la confirmer.",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    item {
                        Text("Lieu de RDV ou de balade :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = customSpotInput,
                            onValueChange = { customSpotInput = it },
                            label = { Text("Saisir un lieu précis (rue, parc, forêt…)") },
                            placeholder = { Text("Ex: Parc du Thabor, entrée rue de Paris") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rdv_custom_location_input")
                        )
                    }
                    item {
                        Text("Ou choisir un spot suggéré :", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    items(suggestedSpots.take(5)) { spot ->
                        val isChosen = customSpotInput.isBlank() && selectedSpot == spot
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedSpot = spot
                                    customSpotInput = ""
                                }
                                .padding(vertical = 2.dp)
                        ) {
                            RadioButton(
                                selected = isChosen,
                                onClick = {
                                    selectedSpot = spot
                                    customSpotInput = ""
                                }
                            )
                            Text(spot, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    if (allOtherParks.isNotEmpty()) {
                        item {
                            Text("Parcs en France :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(allOtherParks.take(8)) { parkLabel ->
                                    FilterChip(
                                        selected = customSpotInput == parkLabel,
                                        onClick = { customSpotInput = parkLabel },
                                        label = { Text(parkLabel, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Date & Heure souhaitées :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(timeOptions) { time ->
                                FilterChip(
                                    selected = customTimeInput.isBlank() && selectedTime == time,
                                    onClick = {
                                        selectedTime = time
                                        customTimeInput = ""
                                    },
                                    label = { Text(time, fontSize = 11.sp) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = customTimeInput,
                            onValueChange = { customTimeInput = it },
                            label = { Text("Ou préciser un autre jour / horaire") },
                            placeholder = { Text("Ex: Jeudi à 18h15") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = customNote,
                            onValueChange = { customNote = it },
                            label = { Text("Petite note pour la rencontre") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalSpot = customSpotInput.trim().ifBlank { selectedSpot }
                        val finalTime = customTimeInput.trim().ifBlank { selectedTime }
                        onSendWalkAppointment(finalSpot, finalTime, customNote)
                        isScheduleAppointmentOpen = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("confirm_rdv_proposal_button")
                ) {
                    Text("Proposer le RDV ⏳", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { isScheduleAppointmentOpen = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    // Modal Partager un Point de Rendez-vous GPS ou un lieu choisi
    if (isShareLocationOpen) {
        val partnerCity = match.profile.human.city.trim()
        val partnerLat = match.profile.human.latitude
        val partnerLon = match.profile.human.longitude
        val matchingCitySpots = com.example.data.DogDatingData.FRANCE_PARK_SPOTS
            .filter {
                it.type != com.example.model.SpotType.VETERINAIRE_URGENCE && (
                    partnerCity.contains(it.sector, ignoreCase = true) ||
                        it.sector.contains(partnerCity, ignoreCase = true)
                    )
            }
            .take(5)
            .map { Triple(it.name, it.latitude, it.longitude) }
        val spots = if (matchingCitySpots.isNotEmpty()) {
            matchingCitySpots
        } else {
            val baseSpots = listOf(
                Triple(
                    if (partnerCity.isNotBlank() && !partnerCity.equals("France", ignoreCase = true)) {
                        "Point de rencontre — $partnerCity"
                    } else {
                        "Parc / Point de rencontre secteur"
                    },
                    partnerLat,
                    partnerLon
                )
            )
            baseSpots + com.example.data.DogDatingData.FRANCE_PARK_SPOTS
                .filter { it.type != com.example.model.SpotType.VETERINAIRE_URGENCE }
                .take(4)
                .map { Triple("${it.name} (${it.sector})", it.latitude, it.longitude) }
        }
        var customPlaceName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { isShareLocationOpen = false },
            icon = { Icon(Icons.Default.Place, contentDescription = null, tint = DogTealSecondary, modifier = Modifier.size(36.dp)) },
            title = { Text("Choisir un lieu de RDV", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text(
                            text = "Saisissez un lieu exact de RDV ou choisissez un parc :",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = customPlaceName,
                            onValueChange = { customPlaceName = it },
                            label = { Text("Lieu de RDV personnalisé") },
                            placeholder = { Text("Ex: Entrée Parc des Buttes-Chaumont") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("share_custom_rdv_input")
                        )
                        if (customPlaceName.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    val query = customPlaceName.trim()
                                    val matched = com.example.data.DogDatingData.FRANCE_PARK_SPOTS.firstOrNull {
                                        query.contains(it.name, ignoreCase = true) || query.contains(it.sector, ignoreCase = true)
                                    }
                                    onShareLocation(query, matched?.latitude ?: partnerLat, matched?.longitude ?: partnerLon)
                                    isShareLocationOpen = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Envoyer « ${customPlaceName.trim()} » 📍", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                    items(spots) { (name, lat, lon) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onShareLocation(name, lat, lon)
                                    isShareLocationOpen = false
                                }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("📍", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Text("Envoyer ce point de RDV", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { isShareLocationOpen = false }) { Text("Fermer") }
            }
        )
    }

    if (isSharePhoneDialogVisible) {
        var tempPhone by remember { mutableStateOf(userPhoneNumber.ifBlank { "" }) }
        AlertDialog(
            onDismissRequest = { isSharePhoneDialogVisible = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = DogTealSecondary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "Partager votre numéro de téléphone",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "🔒 Votre numéro reste privé par défaut. Ce bouton vous permet de le transmettre en un clic et en toute sécurité à ce maître pour convenir de la balade :",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = tempPhone,
                        onValueChange = { tempPhone = it },
                        label = { Text("Votre numéro de mobile") },
                        placeholder = { Text("06 12 34 56 78") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = DogTealSecondary) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("dialog_phone_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = tempPhone.trim().isNotEmpty(),
                    onClick = {
                        val numToSend = tempPhone.trim()
                        onSendMessage("📱 Voici mon numéro pour qu'on s'appelle ou s'écrive pour la balade : $numToSend 🐾")
                        isSharePhoneDialogVisible = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("confirm_share_phone_button")
                ) {
                    Text("Envoyer dans la discussion 🐾", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { isSharePhoneDialogVisible = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

private fun itMatchesCity(spot: DogParkSpot, partnerCity: String): Boolean {
    return partnerCity.isNotBlank() && (
        partnerCity.contains(spot.sector, ignoreCase = true) ||
            spot.sector.contains(partnerCity, ignoreCase = true)
        )
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    partnerName: String = "Partenaire",
    dogName: String = "Toutou",
    userProfile: UserProfileData = UserProfileData(),
    partnerProfile: DatingProfile? = null,
    onRespondToWalk: (messageId: String?, walkOrApptId: String?, accept: Boolean) -> Unit = { _, _, _ -> }
) {
    val isMe = message.sender == "ME"
    val context = LocalContext.current
    var isPlayingAudio by remember { mutableStateOf(false) }

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val outgoingBg = DogCoralDark
    val incomingBg = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
    val incomingBorder = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val pastelTealBg = if (isDark) DarkModeTealContainer else DogTealContainer
    val onPastelTealText = if (isDark) Color(0xFFD7F5DB) else OnPastelTeal
    val pastelAmberBg = if (isDark) DarkModeAmberContainer else DogAmberLight
    val onPastelAmberText = if (isDark) Color(0xFFFFEAC9) else OnPastelAmber
    val pastelCoralBg = if (isDark) DarkModeCoralContainer else DogCoralLight
    val onPastelCoralText = if (isDark) Color(0xFFFFE5E6) else OnPastelCoral

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
    ) {
        when {
            // 1. Message Image / Photo de chien
            message.type == ChatMessageType.IMAGE && !message.mediaUri.isNullOrBlank() -> {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isMe) outgoingBg else incomingBg),
                    border = if (isMe) null else incomingBorder,
                    modifier = Modifier.widthIn(max = 260.dp)
                ) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        AsyncImage(
                            model = message.mediaUri,
                            contentDescription = "Photo envoyée",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "📷 Photo de chien",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // 2. Mémo Vocal
            message.type == ChatMessageType.AUDIO -> {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isMe) outgoingBg else incomingBg,
                    contentColor = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface,
                    border = if (isMe) null else incomingBorder,
                    modifier = Modifier.widthIn(max = 240.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                isPlayingAudio = !isPlayingAudio
                                Toast.makeText(context, if (isPlayingAudio) "Lecture du vocal..." else "Vocal mis en pause", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(34.dp)
                                .background(if (isMe) Color.White.copy(alpha = 0.25f) else pastelCoralBg, CircleShape)
                        ) {
                            Icon(
                                imageVector = if (isPlayingAudio) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Écouter",
                                tint = if (isMe) Color.White else onPastelCoralText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isPlayingAudio) "▶ En écoute..." else "🎤 Mémo vocal",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(" ▂▃▅", fontSize = 10.sp, color = if (isMe) Color.White.copy(alpha = 0.9f) else DogCoralPrimary)
                            }
                            Text(
                                text = "0:${message.audioDurationSec ?: 12} min",
                                fontSize = 10.sp,
                                color = if (isMe) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 3. Carte Proposition / Rendez-vous de Balade
            message.type == ChatMessageType.WALK_APPOINTMENT && message.walkAppointment != null -> {
                val appt = message.walkAppointment
                val apptStatus = when {
                    appt.status == WalkStatus.ANNULEE -> WalkStatus.ANNULEE
                    appt.status == WalkStatus.CONFIRMEE || appt.isConfirmed -> WalkStatus.CONFIRMEE
                    else -> WalkStatus.PROPOSEE
                }
                val cardBg = when (apptStatus) {
                    WalkStatus.CONFIRMEE -> pastelTealBg
                    WalkStatus.ANNULEE -> pastelCoralBg
                    else -> pastelAmberBg
                }
                val titleFg = when (apptStatus) {
                    WalkStatus.CONFIRMEE -> onPastelTealText
                    WalkStatus.ANNULEE -> onPastelCoralText
                    else -> onPastelAmberText
                }
                val headerLabel = when (apptStatus) {
                    WalkStatus.CONFIRMEE -> "Rendez-vous confirmé !"
                    WalkStatus.ANNULEE -> "Proposition refusée / annulée"
                    WalkStatus.TERMINEE -> "Balade terminée ⭐"
                    WalkStatus.PROPOSEE -> if (isMe) "En attente de validation ⏳" else "Proposition de RDV reçue ⏳"
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.dp, titleFg.copy(alpha = 0.28f)),
                    modifier = Modifier.widthIn(max = 295.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = titleFg, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(headerLabel, fontWeight = FontWeight.Bold, color = titleFg, fontSize = 14.sp)
                        }
                        Text("📍 Lieu : ${appt.locationName}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = titleFg)
                        Text("⏰ Horaire : ${appt.dateTimeStr}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = titleFg.copy(alpha = 0.92f))
                        if (appt.note.isNotBlank()) {
                            Text("📝 ${appt.note}", fontSize = 11.sp, color = titleFg.copy(alpha = 0.85f))
                        }

                        if (apptStatus == WalkStatus.PROPOSEE && !isMe) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                            ) {
                                Button(
                                    onClick = { onRespondToWalk(message.id, appt.id, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary, contentColor = Color.White),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f).testTag("accept_walk_btn_${message.id}")
                                ) {
                                    Text("Accepter ✅", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onRespondToWalk(message.id, appt.id, false) },
                                    border = BorderStroke(1.dp, PassRed),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f).testTag("decline_walk_btn_${message.id}")
                                ) {
                                    Text("Refuser ❌", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = titleFg)
                                }
                            }
                        } else if (apptStatus == WalkStatus.PROPOSEE && isMe) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DogAmberDark.copy(alpha = 0.20f)
                            ) {
                                Text(
                                    text = "⏳ En attente de réponse de $partnerName",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = titleFg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        } else if (apptStatus == WalkStatus.CONFIRMEE) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                                Button(
                                    onClick = {
                                        try {
                                            val gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(appt.locationName))
                                            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                            context.startActivity(mapIntent)
                                        } catch (e: Exception) {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(appt.locationName))))
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary, contentColor = Color.White),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Itinéraire", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        try {
                                            val calIntent = Intent(Intent.ACTION_INSERT).apply {
                                                data = CalendarContract.Events.CONTENT_URI
                                                putExtra(CalendarContract.Events.TITLE, "Balade DogDate avec $partnerName ($dogName)")
                                                putExtra(CalendarContract.Events.EVENT_LOCATION, appt.locationName)
                                                putExtra(CalendarContract.Events.DESCRIPTION, "Rendez-vous balade canine.")
                                            }
                                            context.startActivity(calIntent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Ajouté aux rappels !", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    border = BorderStroke(1.dp, titleFg.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(13.dp), tint = titleFg)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Agenda", fontSize = 11.sp, color = titleFg)
                                }
                            }
                            if (partnerProfile != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                WalkCompatibilityCard(
                                    userProfile = userProfile,
                                    partnerProfile = partnerProfile
                                )
                            }
                        }
                    }
                }
            }

            // 4. Partage d'Itinéraire / Localisation Directe
            message.type == ChatMessageType.LOCATION_SHARE -> {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = pastelTealBg),
                    border = BorderStroke(1.dp, onPastelTealText.copy(alpha = 0.25f)),
                    modifier = Modifier.widthIn(max = 280.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📍", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Point de rendez-vous", fontWeight = FontWeight.Bold, color = onPastelTealText, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(message.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = onPastelTealText)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                try {
                                    val parts = message.locationData?.split("|")
                                    val lat = parts?.getOrNull(1)?.toDoubleOrNull()
                                    val lon = parts?.getOrNull(2)?.toDoubleOrNull()
                                    val queryName = parts?.getOrNull(0)?.takeIf { it.isNotBlank() } ?: message.text
                                    val gmmIntentUri = if (lat != null && lon != null && lat != 0.0 && lon != 0.0) {
                                        Uri.parse("geo:$lat,$lon?q=" + Uri.encode(queryName))
                                    } else {
                                        Uri.parse("geo:0,0?q=" + Uri.encode(queryName))
                                    }
                                    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                    context.startActivity(mapIntent)
                                } catch (e: Exception) {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(message.text))))
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary, contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ouvrir sur la carte", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 5. Walk Invitation Card (avec validation destinataire)
            message.walkInvite != null -> {
                val invite = message.walkInvite
                val inviteStatus = invite.status
                val cardBg = when (inviteStatus) {
                    WalkStatus.CONFIRMEE -> pastelTealBg
                    WalkStatus.ANNULEE -> pastelCoralBg
                    else -> pastelAmberBg
                }
                val titleFg = when (inviteStatus) {
                    WalkStatus.CONFIRMEE -> onPastelTealText
                    WalkStatus.ANNULEE -> onPastelCoralText
                    else -> onPastelAmberText
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.dp, titleFg.copy(alpha = 0.28f)),
                    modifier = Modifier.widthIn(max = 290.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = null, tint = titleFg)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Proposition de Balade Duo", fontWeight = FontWeight.Bold, color = titleFg, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("📍 Lieu : ${invite.location}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = titleFg)
                        Text("⏰ Horaire : ${invite.dateTime}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = titleFg.copy(alpha = 0.92f))
                        if (invite.notes.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("📝 ${invite.notes}", fontSize = 11.sp, color = titleFg.copy(alpha = 0.85f))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        if (inviteStatus == WalkStatus.PROPOSEE && !isMe) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { onRespondToWalk(message.id, invite.id, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary, contentColor = Color.White),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f).testTag("accept_walk_btn_${message.id}")
                                ) {
                                    Text("Accepter ✅", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onRespondToWalk(message.id, invite.id, false) },
                                    border = BorderStroke(1.dp, PassRed),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f).testTag("decline_walk_btn_${message.id}")
                                ) {
                                    Text("Refuser ❌", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = titleFg)
                                }
                            }
                        } else {
                            val badgeColor = when (inviteStatus) {
                                WalkStatus.CONFIRMEE -> DogTealSecondary
                                WalkStatus.ANNULEE -> PassRed
                                WalkStatus.TERMINEE -> NeutralMedium
                                WalkStatus.PROPOSEE -> DogAmberDark
                            }
                            val badgeLabel = when (inviteStatus) {
                                WalkStatus.CONFIRMEE -> "Balade confirmée 🐾"
                                WalkStatus.ANNULEE -> "Balade refusée ✕"
                                WalkStatus.TERMINEE -> "Balade terminée ⭐"
                                WalkStatus.PROPOSEE -> "⏳ En attente de validation"
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = badgeColor,
                                contentColor = Color.White
                            ) {
                                Text(
                                    text = badgeLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            if (inviteStatus == WalkStatus.CONFIRMEE && partnerProfile != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                WalkCompatibilityCard(
                                    userProfile = userProfile,
                                    partnerProfile = partnerProfile
                                )
                            }
                        }
                    }
                }
            }

            // 6. Bulle Texte classique
            else -> {
                Surface(
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isMe) 16.dp else 4.dp,
                        bottomEnd = if (isMe) 4.dp else 16.dp
                    ),
                    color = if (isMe) outgoingBg else incomingBg,
                    contentColor = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface,
                    border = if (isMe) null else incomingBorder,
                    modifier = Modifier.widthIn(max = 280.dp)
                ) {
                    Text(
                        text = message.text,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(3.dp))
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
        ) {
            Text(
                text = message.timestamp,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.80f),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun FavoritesSectionView(
    favorites: List<FavoriteProfileItem>,
    onRemoveFavorite: (FavoriteProfileItem) -> Unit,
    onSendFavoriteNow: (FavoriteProfileItem) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val pastelAmberBg = if (isDark) DarkModeAmberContainer else DogAmberLight
    val onPastelAmberText = if (isDark) Color(0xFFFFEAC9) else OnPastelAmber
    val pastelTealBg = if (isDark) DarkModeTealContainer else DogTealContainer
    val onPastelTealText = if (isDark) Color(0xFFD7F5DB) else OnPastelTeal

    if (favorites.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("⭐", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Aucun profil en favoris",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Vous hésitez à aborder un profil par peur de la réaction ? Mettez-le en favoris avec une question secrète. L'application choisira un moment aléatoire pour l'envoyer sans que vous ne sachiez quand !",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = pastelAmberBg.copy(alpha = 0.94f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🤫", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Les messages de vos favoris partent à un moment secret d'ici la fin du délai choisi. Vous ne serez PAS prévenu(e) lors de l'envoi : vous recevrez une alerte UNIQUEMENT si le destinataire vous répond !",
                            fontSize = 11.sp,
                            color = onPastelAmberText,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            items(favorites) { item ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("favorite_card_${item.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, DogAmberTertiary, CircleShape)
                            ) {
                                val favPhoto = item.profile.allCardPhotos.firstOrNull()?.first ?: item.profile.dog.photoUris.firstOrNull()
                                if (!favPhoto.isNullOrBlank()) {
                                    AvatarOrPhotoImage(
                                        model = favPhoto,
                                        contentDescription = item.profile.dog.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else if (item.profile.dog.imageResId != null) {
                                    Image(
                                        painter = painterResource(id = item.profile.dog.imageResId),
                                        contentDescription = item.profile.dog.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(if (item.profile.human.hasPet) item.profile.dog.breed.emoji else "💚", fontSize = 24.sp)
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = item.profile.displayTitleWithPet,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (item.profile.human.isCertifiedMaster) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("🛡️", fontSize = 12.sp)
                                    }
                                }
                                Text(
                                    text = if (item.profile.human.hasPet) {
                                        "${item.profile.dog.breed.displayName} • ${item.profile.human.city}"
                                    } else {
                                        "Aime les animaux • ${item.profile.human.city}"
                                    },
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            IconButton(onClick = { onRemoveFavorite(item) }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Retirer", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        // Question secrète
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Votre question secrète :", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "« ${item.secretQuestion} »",
                                    fontSize = 12.sp,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Badge délai et statut
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = pastelAmberBg
                            ) {
                                Text(
                                    text = "⏳ Délai choisi : ${if (item.selectedDays == 7) "1 semaine" else "${item.selectedDays} jours"}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = onPastelAmberText,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }

                            Text(
                                text = if (item.hasReplied) "Réponse reçue ! 🎉" else "En attente de réponse 🤫",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.hasReplied) LikeGreen else onPastelTealText
                            )
                        }

                        if (item.hasReplied && item.replyText != null) {
                            // Affichage de la réponse du destinataire
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = pastelTealBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "💬 Réponse de ${item.profile.human.name} :",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = onPastelTealText
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "« ${item.replyText} »",
                                        fontSize = 12.sp,
                                        color = onPastelTealText
                                    )
                                }
                            }

                            Button(
                                onClick = { onSendFavoriteNow(item) },
                                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("open_favorite_chat_${item.id}")
                            ) {
                                Icon(imageVector = Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ouvrir la discussion dans le Chat 💬", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            // En attente : message explicatif anti-stress
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "🔒 Protection anti-stress : vous ne serez pas prévenu lors de l'envoi. Vous recevrez une alerte UNIQUEMENT lorsque ${item.profile.human.name} vous répondra !",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }

                            OutlinedButton(
                                onClick = { onSendFavoriteNow(item) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("trigger_partner_reply_${item.id}")
                            ) {
                                Icon(imageVector = Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = onPastelTealText)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Recevoir la réponse de ${item.profile.human.name} 💬", fontSize = 11.sp, color = onPastelTealText)
                            }
                        }
                    }
                }
            }
        }
    }
}
