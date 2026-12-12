package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AdminAccountHelper
import com.example.model.AdminInboxItem
import com.example.model.AdminUserPlanPreset
import com.example.model.DatingProfile
import com.example.model.DogWalkCheckIn
import com.example.model.LostDogAlert
import com.example.model.ModerationReport
import com.example.model.SponsorAd
import com.example.model.SurveillanceActivityEntry
import com.example.model.SurveillanceWindowHelper
import com.example.ui.theme.DogAmberDark
import com.example.ui.theme.DogAmberLight
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealContainer
import com.example.ui.theme.DogTealDark
import com.example.ui.theme.DogTealSecondary
import com.example.ui.theme.PassRed
import com.example.utils.BackgroundEmailHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class AdminTab(val label: String, val emoji: String) {
    OVERVIEW("Pilotage", "📊"),
    INBOX("Support", "📩"),
    CERTIFICATIONS("Certifs", "🛡️"),
    USERS("Membres", "👥"),
    ANNOUNCEMENTS("Diffusion", "📢"),
    SPONSORS("Sponsors", "🏷️"),
    REPORTS("Modération", "🚨"),
    PARK_CHECKINS("En Balade", "🌳")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardDialog(
    adminEmail: String = BackgroundEmailHelper.DOGDATE_SUPPORT_EMAIL,
    profiles: List<DatingProfile>,
    liveCheckIns: List<DogWalkCheckIn>,
    reports: List<ModerationReport> = emptyList(),
    lostDogAlerts: List<LostDogAlert> = emptyList(),
    initialTab: AdminTab = AdminTab.OVERVIEW,
    onApproveCertification: (userId: String) -> Unit,
    onRejectCertification: (userId: String) -> Unit,
    onSetCertificationStatus: (userId: String, approve: Boolean, onResult: (Boolean, String) -> Unit) -> Unit = { userId, approve, onResult ->
        if (approve) onApproveCertification(userId) else onRejectCertification(userId)
        onResult(true, if (approve) "Badge Maître Certifié 🛡️ accordé" else "Demande refusée ✕")
    },
    onSendBroadcastMessage: (title: String, message: String, targetUserId: String?) -> Unit,
    onDeleteUser: (userId: String) -> Unit,
    onTakeModerationAction: (reportId: String, decision: String, details: String) -> Unit = { _, _, _ -> },
    onRequestAiReportAdvice: (ModerationReport, (String) -> Unit) -> Unit = { _, _ -> },
    onToggleUserProStatus: (userId: String, isPro: Boolean) -> Unit = { _, _ -> },
    onResolveLostDogAlert: (alertId: String) -> Unit = {},
    onToggleSurveillance: (userId: String, underSurveillance: Boolean, reason: String) -> Unit = { _, _, _ -> },
    surveillanceActivityLogsMap: Map<String, List<SurveillanceActivityEntry>> = emptyMap(),
    auditingUserId: String? = null,
    onLoadSurveillanceLogs: (userId: String) -> Unit = {},
    onRunSurveillanceAiAudit: (userId: String) -> Unit = {},
    onBanUser: (profile: DatingProfile, reason: String) -> Unit = { _, _ -> },
    onCleanupDemoProfiles: () -> Unit = {},
    onSuggestAiSupportReply: (suspend (AdminInboxItem, String) -> Result<String>)? = null,
    onSuggestAiPrivateMessage: (suspend (recipientName: String, dogName: String, city: String, topicHint: String) -> Result<Pair<String, String>>)? = null,
    onSuggestAiAnnouncement: (suspend (topicHint: String) -> Result<Pair<String, String>>)? = null,
    onToggleUserPremium: (userId: String, isPremium: Boolean) -> Unit = { _, _ -> },
    onToggleUserProSubscribed: (userId: String, isProSubscribed: Boolean) -> Unit = { _, _ -> },
    onSetUserPlanPreset: (userId: String, preset: AdminUserPlanPreset, onResult: (Boolean, String) -> Unit) -> Unit = { _, _, _ -> },
    sponsorAds: List<SponsorAd> = emptyList(),
    onSaveSponsorAd: (sponsorName: String, title: String, description: String, category: String, promoCode: String, ctaLabel: String, targetUrl: String) -> Unit = { _, _, _, _, _, _, _ -> },
    onToggleSponsorAdActive: (adId: String, isActive: Boolean) -> Unit = { _, _ -> },
    onDeleteSponsorAd: (adId: String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val coroutineScope = rememberCoroutineScope()
    var currentTab by remember(initialTab) { mutableStateOf(initialTab) }
    var inboxItems by remember { mutableStateOf(BackgroundEmailHelper.loadInboxItems(context)) }
    var aiAdviceMap by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isAnalyzingReportId by remember { mutableStateOf<String?>(null) }

    // Filtres Boîte Support
    var inboxSearchQuery by remember { mutableStateOf("") }
    var inboxFilterKey by remember { mutableStateOf("ALL") }

    // Filtres, tri, inspecteur & surveillance Utilisateurs
    var userSearchQuery by remember { mutableStateOf("") }
    var userFilterKey by remember { mutableStateOf("ALL") } // ALL, CERTIFIED, PRO, PETLESS, SURVEILLANCE
    var userSortKey by remember { mutableStateOf("DEFAULT") } // DEFAULT, NAME, REPORTS
    var pendingDeleteProfile by remember { mutableStateOf<DatingProfile?>(null) }
    var pendingBanProfile by remember { mutableStateOf<DatingProfile?>(null) }
    var pendingBanReason by remember { mutableStateOf("Signalement avéré et violation de la charte DogDate") }
    var inspectingProfile by remember { mutableStateOf<DatingProfile?>(null) }
    var surveillancePromptTarget by remember { mutableStateOf<Pair<String, String>?>(null) } // userId to name
    var zoomedPhotoState by remember { mutableStateOf<Triple<String, String?, String?>?>(null) } // title, uri, base64

    LaunchedEffect(inspectingProfile?.id) {
        val id = inspectingProfile?.id
        if (!id.isNullOrBlank()) {
            onLoadSurveillanceLogs(id)
        }
    }

    // Purge automatique au lancement des messages support traités depuis plus de 7 jours
    LaunchedEffect(Unit) {
        val localPurged = BackgroundEmailHelper.purgeExpiredProcessedInboxItems(context)
        if (localPurged > 0) {
            inboxItems = BackgroundEmailHelper.loadInboxItems(context)
        }
    }

    // Filtres Modération & Diffusion
    var reportFilterKey by remember { mutableStateOf("ALL") } // ALL, ACTIVE, PROCESSED, SOS
    var recipientSearchQuery by remember { mutableStateOf("") }

    // Historique annonces (Firestore + session)
    var sentBroadcastLog by remember { mutableStateOf<List<Triple<String, String, String>>>(emptyList()) }
    var cloudAnnouncements by remember { mutableStateOf<List<Triple<String, String, Long>>>(emptyList()) }

    // Synchronisation en temps réel avec /support_requests et /admin_announcements (Superviseur uniquement)
    DisposableEffect(Unit) {
        var registration: ListenerRegistration? = null
        var announcementsReg: ListenerRegistration? = null
        try {
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (BackgroundEmailHelper.isAuthenticatedSupervisor(currentUser)) {
                val databaseId = context.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                registration = db.collection("support_requests")
                    .addSnapshotListener { snapshot, _ ->
                        if (snapshot != null) {
                            val cloudItems = snapshot.documents.mapNotNull { doc ->
                                try {
                                    val type = doc.getString("requestType") ?: "SUPPORT"
                                    val processed = doc.getBoolean("isProcessed") ?: false
                                    AdminInboxItem(
                                        id = doc.getString("id") ?: doc.id,
                                        senderUserId = doc.getString("senderUserId") ?: "",
                                        senderEmail = doc.getString("senderEmail") ?: BackgroundEmailHelper.DOGDATE_SUPPORT_EMAIL,
                                        recipientEmail = doc.getString("recipientEmail") ?: BackgroundEmailHelper.DOGDATE_SUPPORT_EMAIL,
                                        userName = doc.getString("userName") ?: "Utilisateur",
                                        dogName = doc.getString("dogName") ?: "",
                                        subject = doc.getString("subject") ?: "Demande Support",
                                        message = doc.getString("message") ?: "",
                                        photoUri = doc.getString("photoUri")?.takeIf { it.isNotBlank() },
                                        photoBase64 = doc.getString("photoBase64")?.takeIf { it.isNotBlank() },
                                        requestType = type,
                                        timestampMillis = doc.getLong("timestampMillis") ?: System.currentTimeMillis(),
                                        isProcessed = processed,
                                        deliveryChannel = doc.getString("deliveryChannel") ?: "PENDING",
                                        deliveryError = doc.getString("deliveryError") ?: "",
                                        category = doc.getString("category")?.takeIf { it.isNotBlank() }
                                            ?: BackgroundEmailHelper.inferCategoryFromRequestType(type),
                                        priority = doc.getString("priority")?.takeIf { it.isNotBlank() } ?: "NORMALE",
                                        ticketStatus = doc.getString("ticketStatus")?.takeIf { it.isNotBlank() }
                                            ?: if (processed) "RESOLU" else "ENVOYE",
                                        adminReply = doc.getString("adminReply") ?: "",
                                        adminRepliedAtMillis = doc.getLong("adminRepliedAtMillis") ?: 0L,
                                        adminRepliedBy = doc.getString("adminRepliedBy") ?: "",
                                        threadMessages = BackgroundEmailHelper.parseThreadMessagesFromFirestore(doc.get("threadMessages"))
                                    )
                                } catch (_: Exception) { null }
                            }
                            val now = System.currentTimeMillis()
                            BackgroundEmailHelper.purgeExpiredProcessedInboxItems(
                                context = context,
                                cloudItems = cloudItems,
                                nowMillis = now
                            )
                            val localItems = BackgroundEmailHelper.loadInboxItems(context)
                            val combined = (cloudItems + localItems)
                                .distinctBy { it.id }
                                .filterNot { BackgroundEmailHelper.isExpiredProcessedTicket(it, now) }
                                .sortedByDescending { it.timestampMillis }
                            inboxItems = combined
                        }
                    }

                announcementsReg = db.collection("admin_announcements")
                    .limit(20)
                    .addSnapshotListener { snapshot, _ ->
                        if (snapshot != null) {
                            cloudAnnouncements = snapshot.documents.mapNotNull { doc ->
                                val title = doc.getString("title") ?: return@mapNotNull null
                                val body = doc.getString("message") ?: doc.getString("content") ?: ""
                                val created = doc.getLong("createdAt") ?: 0L
                                val target = doc.getString("targetUserId") ?: "ALL"
                                Triple(if (target == "ALL") "🌍 Tous · $title" else "🎯 $title", body, created)
                            }.sortedByDescending { it.third }
                        }
                    }
            }
        } catch (_: Exception) {}
        onDispose {
            registration?.remove()
            announcementsReg?.remove()
        }
    }

    var isGmailPanelExpanded by remember { mutableStateOf(false) }
    var isTestingGmail by remember { mutableStateOf(false) }
    var gmailTestStatusMessage by remember { mutableStateOf<String?>(null) }
    var resendingItemId by remember { mutableStateOf<String?>(null) }

    // État d'envoi de message admin
    var broadcastTitle by remember { mutableStateOf("") }
    var broadcastMessage by remember { mutableStateOf("") }
    var selectedTargetUserId by remember { mutableStateOf<String?>(null) } // null = tous les utilisateurs

    // Compteurs pour badges d'onglets
    val unprocessedTicketsCount = remember(inboxItems) { inboxItems.count { !it.isProcessed } }
    val pendingCertifsCount = remember(profiles, inboxItems) {
        val pendingProfiles = profiles.filter { AdminAccountHelper.isPendingCertification(it.human) }
        val pendingProfileIds = pendingProfiles.map { it.id }.toSet()
        val pendingInboxOnlyCount = inboxItems.count { item ->
            !item.isProcessed &&
                item.requestType.contains("CERTIF", ignoreCase = true) &&
                (item.senderUserId.isBlank() || item.senderUserId !in pendingProfileIds)
        }
        pendingProfiles.size + pendingInboxOnlyCount
    }
    val openAlertsCount = remember(reports, lostDogAlerts, profiles) {
        reports.count { it.status == "PENDING" || it.status.isBlank() } +
            lostDogAlerts.count { !it.isFound } +
            profiles.count { it.human.isUnderSurveillance }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxSize()
                .testTag("admin_dashboard_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Header Admin Exécutif plein écran
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                            )
                        )
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFF59E0B),
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("⚡", fontSize = 22.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Console Superviseur",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 17.sp,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFFF59E0B).copy(alpha = 0.22f)
                                        ) {
                                            Text(
                                                text = "ADMIN",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFFBBF24),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "$adminEmail • DogDate France",
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        color = Color(0xFFCBD5E1),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("admin_close_button")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Fermer la console", tint = Color.White)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val headerMetrics = listOf(
                                Triple("📩 $unprocessedTicketsCount support", if (unprocessedTicketsCount > 0) Color(0xFFF59E0B) else Color(0xFF94A3B8), AdminTab.INBOX),
                                Triple("🛡️ $pendingCertifsCount certifs", if (pendingCertifsCount > 0) Color(0xFF38BDF8) else Color(0xFF94A3B8), AdminTab.CERTIFICATIONS),
                                Triple("👥 ${profiles.size} membres", Color(0xFF34D399), AdminTab.USERS)
                            )
                            headerMetrics.forEach { (label, accent, targetTab) ->
                                Surface(
                                    onClick = { currentTab = targetTab },
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {

                Spacer(modifier = Modifier.height(10.dp))

                // Onglets Admin avec badges temps réel
                ScrollableTabRow(
                    selectedTabIndex = currentTab.ordinal,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    contentColor = MaterialTheme.colorScheme.primary,
                    edgePadding = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    AdminTab.entries.forEach { tab ->
                        val badgeNum = when (tab) {
                            AdminTab.INBOX -> unprocessedTicketsCount
                            AdminTab.CERTIFICATIONS -> pendingCertifsCount
                            AdminTab.SPONSORS -> sponsorAds.count { it.isActive }
                            AdminTab.REPORTS -> openAlertsCount
                            AdminTab.PARK_CHECKINS -> liveCheckIns.size
                            else -> 0
                        }
                        Tab(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}"),
                            text = {
                                Text(
                                    text = if (badgeNum > 0) "${tab.emoji} ${tab.label} ($badgeNum)" else "${tab.emoji} ${tab.label}",
                                    fontSize = 11.sp,
                                    fontWeight = if (currentTab == tab) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // CONTENU DES ONGLETS
                when (currentTab) {
                    // ==========================================
                    // 0. TABLEAU DE BORD PILOTAGE & SYNTHÈSE BÊTA
                    // ==========================================
                    AdminTab.OVERVIEW -> {
                        AdminOverviewTabContent(
                            profiles = profiles,
                            inboxItems = inboxItems,
                            reports = reports,
                            liveCheckIns = liveCheckIns,
                            lostDogAlerts = lostDogAlerts,
                            sponsorAds = sponsorAds,
                            onNavigateToTab = { tab -> currentTab = tab },
                            onNavigateToInboxFilter = { filterKey ->
                                inboxFilterKey = filterKey
                                currentTab = AdminTab.INBOX
                            },
                            onCleanupDemoProfiles = onCleanupDemoProfiles,
                            onCopySummaryReport = { reportText ->
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Rapport Superviseur DogDate", reportText))
                                Toast.makeText(context, "Rapport copié dans le presse-papiers 📋", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // ==========================================
                    // 1. GESTION DES CERTIFICATIONS MAÎTRE
                    // ==========================================
                    AdminTab.CERTIFICATIONS -> {
                        val pendingCertifications = remember(profiles) {
                            profiles.filter { AdminAccountHelper.isPendingCertification(it.human) }
                        }
                        val pendingInboxCertifs = remember(pendingCertifications, inboxItems) {
                            val profileIds = pendingCertifications.map { it.id }.toSet()
                            inboxItems.filter { item ->
                                !item.isProcessed &&
                                    item.requestType.contains("CERTIF", ignoreCase = true) &&
                                    (item.senderUserId.isBlank() || item.senderUserId !in profileIds)
                            }
                        }

                        if (pendingCertifications.isEmpty() && pendingInboxCertifs.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🛡️", fontSize = 42.sp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Aucune demande de certification en attente", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Toutes les demandes de Maître Certifié ont été traitées.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(pendingCertifications) { profile ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text("${profile.human.name} & ${profile.dog.name}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    Text("Quartier : ${profile.human.city} • Race : ${profile.dog.breed.displayName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (isDark) Color(0xFF3E2712) else Color(0xFFFFF3E0)
                                                ) {
                                                    Text(
                                                        "En attente ⏳",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isDark) Color(0xFFFDBA74) else Color(0xFFE65100),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }

                                            if (!profile.human.certificationPhotoBase64.isNullOrBlank() || !profile.human.certificationPhotoUri.isNullOrBlank()) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(170.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .clickable {
                                                            zoomedPhotoState = Triple(
                                                                "Selfie de validation · ${profile.human.name}",
                                                                profile.human.certificationPhotoUri,
                                                                profile.human.certificationPhotoBase64
                                                            )
                                                        }
                                                ) {
                                                    SupportPhotoPreview(
                                                        photoUri = profile.human.certificationPhotoUri,
                                                        photoBase64 = profile.human.certificationPhotoBase64,
                                                        contentDescription = "Selfie de validation (cliquer pour agrandir)",
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = Color.Black.copy(alpha = 0.6f),
                                                        modifier = Modifier
                                                            .align(Alignment.BottomEnd)
                                                            .padding(8.dp)
                                                    ) {
                                                        Text(
                                                            text = "🔍 Agrandir",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.White,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            if (profile.human.certificationText.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = "Mot manuscrit : \"${profile.human.certificationText}\"",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        modifier = Modifier.padding(8.dp)
                                                    )
                                                }
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        onSetCertificationStatus(profile.id, false) { ok, message ->
                                                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                                            if (ok) {
                                                                val matchingTicketIds = inboxItems.filter { item ->
                                                                    !item.isProcessed &&
                                                                        item.requestType.contains("CERTIF", ignoreCase = true) &&
                                                                        (item.senderUserId == profile.id ||
                                                                            (profile.human.email.isNotBlank() && item.senderEmail.equals(profile.human.email, ignoreCase = true)))
                                                                }.map { it.id }.toSet()
                                                                matchingTicketIds.forEach { ticketId ->
                                                                    BackgroundEmailHelper.replyToSupportTicket(
                                                                        context = context,
                                                                        itemId = ticketId,
                                                                        replyText = "Certification refusée : merci de soumettre un nouveau selfie lisible avec le code.",
                                                                        adminEmail = adminEmail,
                                                                        newStatus = "RESOLU"
                                                                    )
                                                                }
                                                                if (matchingTicketIds.isNotEmpty()) {
                                                                    inboxItems = inboxItems.map { item ->
                                                                        if (item.id in matchingTicketIds) {
                                                                            item.copy(isProcessed = true, ticketStatus = "RESOLU")
                                                                        } else item
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    },
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                        .testTag("certif_reject_button_${profile.id}")
                                                ) {
                                                    Text("Refuser ✕", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }

                                                Button(
                                                    onClick = {
                                                        onSetCertificationStatus(profile.id, true) { ok, message ->
                                                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                                            if (ok) {
                                                                val matchingTicketIds = inboxItems.filter { item ->
                                                                    !item.isProcessed &&
                                                                        item.requestType.contains("CERTIF", ignoreCase = true) &&
                                                                        (item.senderUserId == profile.id ||
                                                                            (profile.human.email.isNotBlank() && item.senderEmail.equals(profile.human.email, ignoreCase = true)))
                                                                }.map { it.id }.toSet()
                                                                matchingTicketIds.forEach { ticketId ->
                                                                    BackgroundEmailHelper.replyToSupportTicket(
                                                                        context = context,
                                                                        itemId = ticketId,
                                                                        replyText = "Félicitations ! Votre badge Maître Certifié 🛡️ est désormais actif sur DogDate.",
                                                                        adminEmail = adminEmail,
                                                                        newStatus = "RESOLU"
                                                                    )
                                                                }
                                                                if (matchingTicketIds.isNotEmpty()) {
                                                                    inboxItems = inboxItems.map { item ->
                                                                        if (item.id in matchingTicketIds) {
                                                                            item.copy(isProcessed = true, ticketStatus = "RESOLU")
                                                                        } else item
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                        .testTag("certif_approve_button_${profile.id}")
                                                ) {
                                                    Text("Valider ✅", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }

                                items(pendingInboxCertifs) { item ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${item.userName} ${if (item.dogName.isNotBlank()) "& ${item.dogName}" else ""}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                                    Text("Email : ${item.senderEmail}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (isDark) Color(0xFF3E2712) else Color(0xFFFFF3E0)
                                                ) {
                                                    Text(
                                                        "PJ Reçue ⏳",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isDark) Color(0xFFFDBA74) else Color(0xFFE65100),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }

                                            if (!item.photoBase64.isNullOrBlank() || !item.photoUri.isNullOrBlank()) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(170.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .clickable {
                                                            zoomedPhotoState = Triple(
                                                                "Selfie en PJ · ${item.userName}",
                                                                item.photoUri,
                                                                item.photoBase64
                                                            )
                                                        }
                                                ) {
                                                    SupportPhotoPreview(
                                                        photoUri = item.photoUri,
                                                        photoBase64 = item.photoBase64,
                                                        contentDescription = "Selfie de certification en PJ (cliquer pour agrandir)",
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = Color.Black.copy(alpha = 0.6f),
                                                        modifier = Modifier
                                                            .align(Alignment.BottomEnd)
                                                            .padding(8.dp)
                                                    ) {
                                                        Text(
                                                            text = "🔍 Agrandir",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.White,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            Text(item.message, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        val targetId = item.senderUserId.ifBlank { item.senderEmail }
                                                        onSetCertificationStatus(targetId, false) { ok, message ->
                                                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                                            if (ok) {
                                                                BackgroundEmailHelper.replyToSupportTicket(
                                                                    context = context,
                                                                    itemId = item.id,
                                                                    replyText = "Certification refusée : merci de soumettre un nouveau selfie lisible avec le code.",
                                                                    adminEmail = adminEmail,
                                                                    newStatus = "RESOLU"
                                                                )
                                                                inboxItems = inboxItems.map { existing ->
                                                                    if (existing.id == item.id) {
                                                                        existing.copy(isProcessed = true, ticketStatus = "RESOLU")
                                                                    } else existing
                                                                }
                                                            }
                                                        }
                                                    },
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                        .testTag("certif_inbox_reject_button_${item.id}")
                                                ) {
                                                    Text("Refuser ✕", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }

                                                Button(
                                                    onClick = {
                                                        val targetId = item.senderUserId.ifBlank { item.senderEmail }
                                                        onSetCertificationStatus(targetId, true) { ok, message ->
                                                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                                            if (ok) {
                                                                BackgroundEmailHelper.replyToSupportTicket(
                                                                    context = context,
                                                                    itemId = item.id,
                                                                    replyText = "Félicitations ! Votre badge Maître Certifié 🛡️ est désormais actif sur DogDate.",
                                                                    adminEmail = adminEmail,
                                                                    newStatus = "RESOLU"
                                                                )
                                                                inboxItems = inboxItems.map { existing ->
                                                                    if (existing.id == item.id) {
                                                                        existing.copy(isProcessed = true, ticketStatus = "RESOLU")
                                                                    } else existing
                                                                }
                                                            }
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                        .testTag("certif_inbox_approve_button_${item.id}")
                                                ) {
                                                    Text("Valider ✅", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ==========================================
                    // 2. SUPERVISION DES COMPTES UTILISATEURS
                    // ==========================================
                    AdminTab.USERS -> {
                        val filteredUsers = remember(profiles, userSearchQuery, userFilterKey, userSortKey) {
                            val q = userSearchQuery.trim()
                            val base = profiles.filter { p ->
                                val matchesFilter = when (userFilterKey) {
                                    "CERTIFIED" -> p.human.isCertifiedMaster
                                    "PRO" -> p.human.isProAccount
                                    "PRO_PLUS" -> p.human.isProSubscribed
                                    "PREMIUM" -> p.human.isPremium
                                    "PETLESS" -> !p.human.hasPet
                                    "SURVEILLANCE" -> p.human.isUnderSurveillance
                                    else -> true
                                }
                                if (!matchesFilter) return@filter false
                                if (q.isBlank()) return@filter true
                                p.human.name.contains(q, ignoreCase = true) ||
                                    p.dog.name.contains(q, ignoreCase = true) ||
                                    p.human.city.contains(q, ignoreCase = true) ||
                                    p.human.email.contains(q, ignoreCase = true)
                            }
                            when (userSortKey) {
                                "NAME" -> base.sortedBy { it.human.name.lowercase(Locale.FRANCE) }
                                "REPORTS" -> base.sortedByDescending {
                                    (if (it.human.isUnderSurveillance) 1000 else 0) + it.human.surveillanceReportCount
                                }
                                else -> base
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = userSearchQuery,
                                onValueChange = { userSearchQuery = it },
                                placeholder = { Text("Rechercher membre, chien, quartier, email...", fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                trailingIcon = {
                                    if (userSearchQuery.isNotBlank()) {
                                        IconButton(onClick = { userSearchQuery = "" }) {
                                            Icon(Icons.Default.Close, contentDescription = "Effacer", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_users_search_input")
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = userFilterKey == "ALL",
                                        onClick = { userFilterKey = "ALL" },
                                        label = { Text("Tous (${profiles.size})", fontSize = 11.sp) }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = userFilterKey == "PREMIUM",
                                        onClick = { userFilterKey = "PREMIUM" },
                                        label = { Text("✨ Premium (${profiles.count { it.human.isPremium }})", fontSize = 11.sp) }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = userFilterKey == "PRO",
                                        onClick = { userFilterKey = "PRO" },
                                        label = { Text("💼 Pros (${profiles.count { it.human.isProAccount }})", fontSize = 11.sp) }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = userFilterKey == "PRO_PLUS",
                                        onClick = { userFilterKey = "PRO_PLUS" },
                                        label = { Text("⭐ Pro+ (${profiles.count { it.human.isProSubscribed }})", fontSize = 11.sp) }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = userFilterKey == "CERTIFIED",
                                        onClick = { userFilterKey = "CERTIFIED" },
                                        label = { Text("🛡️ Certifiés (${profiles.count { it.human.isCertifiedMaster }})", fontSize = 11.sp) }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = userFilterKey == "PETLESS",
                                        onClick = { userFilterKey = "PETLESS" },
                                        label = { Text("🤝 Sans animal (${profiles.count { !it.human.hasPet }})", fontSize = 11.sp) }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = userFilterKey == "SURVEILLANCE",
                                        onClick = { userFilterKey = "SURVEILLANCE" },
                                        label = { Text("👁️ Surveillés (${profiles.count { it.human.isUnderSurveillance }})", fontSize = 11.sp) }
                                    )
                                }
                            }

                            // Barre de tri
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Tri :", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                listOf(
                                    "DEFAULT" to "Défaut",
                                    "NAME" to "A → Z",
                                    "REPORTS" to "Vigilance"
                                ).forEach { (key, label) ->
                                    AssistChip(
                                        onClick = { userSortKey = key },
                                        label = {
                                            Text(
                                                label,
                                                fontSize = 10.5.sp,
                                                fontWeight = if (userSortKey == key) FontWeight.Bold else FontWeight.Normal,
                                                color = if (userSortKey == key) DogCoralPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    )
                                }
                            }

                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filteredUsers, key = { it.id }) { profile ->
                                    val activePreset = AdminAccountHelper.resolvePlanPreset(profile.human)
                                    val alertBg = if (isDark) Color(0xFF3B1518) else Color(0xFFFFEBEE)
                                    val alertFg = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB71C1C)
                                    val planSectionBg = if (isDark) Color(0xFF172030) else Color(0xFFF8FAFC)
                                    val emailColor = if (isDark) Color(0xFF5EEAD4) else DogTealDark

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (profile.human.isUnderSurveillance) Color(0xFFC62828).copy(alpha = 0.55f)
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                    Text(if (profile.human.hasPet) profile.dog.breed.emoji else "💚", fontSize = 24.sp)
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Column {
                                                        FlowRow(
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Text(
                                                                profile.human.name,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 13.5.sp,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                            if (profile.human.isCertifiedMaster) {
                                                                Text("🛡️", fontSize = 12.sp)
                                                            }
                                                            if (profile.human.isProAccount) {
                                                                Surface(
                                                                    shape = RoundedCornerShape(6.dp),
                                                                    color = Color(0xFF0F766E)
                                                                ) {
                                                                    Text(
                                                                        text = if (profile.human.isProSubscribed) "PRO+" else "PRO",
                                                                        fontSize = 9.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = Color.White,
                                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                                    )
                                                                }
                                                            }
                                                            if (profile.human.isPremium) {
                                                                Surface(
                                                                    shape = RoundedCornerShape(6.dp),
                                                                    color = Color(0xFFD97706)
                                                                ) {
                                                                    Text(
                                                                        text = "PREMIUM ✨",
                                                                        fontSize = 9.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = Color.White,
                                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                                    )
                                                                }
                                                            }
                                                            if (profile.human.isUnderSurveillance) {
                                                                Surface(
                                                                    shape = RoundedCornerShape(6.dp),
                                                                    color = alertBg,
                                                                    border = BorderStroke(1.dp, Color(0xFFC62828))
                                                                ) {
                                                                    Text(
                                                                        text = "👁️ SURVEILLÉ",
                                                                        fontSize = 9.sp,
                                                                        fontWeight = FontWeight.ExtraBold,
                                                                        color = alertFg,
                                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        Text(
                                                            text = if (profile.human.hasPet) {
                                                                "${profile.dog.name} (${profile.dog.breed.displayName}) • ${profile.human.city}"
                                                            } else {
                                                                "Profil Sans animal • ${profile.human.city}"
                                                            },
                                                            fontSize = 10.5.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                        if (profile.human.email.isNotBlank()) {
                                                            Text(
                                                                text = profile.human.email,
                                                                fontSize = 10.sp,
                                                                color = emailColor
                                                            )
                                                        }
                                                        if (profile.human.isUnderSurveillance && profile.human.surveillanceReason.isNotBlank()) {
                                                            Text(
                                                                text = "Motif surveillance : ${profile.human.surveillanceReason}",
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = alertFg
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            // Sélecteur direct de formule (synchronisé Firestore + feedback réel)
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = planSectionBg,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = "💎 Formule du compte (${activePreset.emoji} ${activePreset.label}) :",
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    FlowRow(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        AdminUserPlanPreset.entries.forEach { preset ->
                                                            val selected = activePreset == preset
                                                            FilterChip(
                                                                selected = selected,
                                                                onClick = {
                                                                    onSetUserPlanPreset(profile.id, preset) { _, message ->
                                                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                                                    }
                                                                },
                                                                label = {
                                                                    Text(
                                                                        text = "${preset.emoji} ${preset.label}",
                                                                        fontSize = 10.5.sp,
                                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                                    )
                                                                },
                                                                modifier = Modifier.testTag("user_plan_chip_${profile.id}_${preset.name.lowercase()}")
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            FlowRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = { inspectingProfile = profile },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("user_inspect_button_${profile.id}")
                                                ) {
                                                    Text("👁️ Fiche", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        val grant = !profile.human.isCertifiedMaster
                                                        onSetCertificationStatus(profile.id, grant) { _, message ->
                                                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                                        }
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("user_certif_toggle_button_${profile.id}")
                                                ) {
                                                    Text(
                                                        text = if (profile.human.isCertifiedMaster) "Retirer 🛡️" else "+ Certifier 🛡️",
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isDark) Color(0xFF93C5FD) else Color(0xFF1565C0)
                                                    )
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        if (profile.human.isUnderSurveillance) {
                                                            onToggleSurveillance(profile.id, false, "")
                                                            Toast.makeText(context, "Surveillance levée pour ${profile.human.name}", Toast.LENGTH_SHORT).show()
                                                        } else {
                                                            surveillancePromptTarget = profile.id to profile.human.name
                                                        }
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Text(
                                                        text = if (profile.human.isUnderSurveillance) "Lever 👁️" else "👁️ Surveiller",
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (profile.human.isUnderSurveillance) {
                                                            if (isDark) Color(0xFF86EFAC) else Color(0xFF2E7D32)
                                                        } else {
                                                            alertFg
                                                        }
                                                    )
                                                }

                                                IconButton(
                                                    onClick = {
                                                        selectedTargetUserId = profile.id
                                                        currentTab = AdminTab.ANNOUNCEMENTS
                                                    },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(Icons.Default.Mail, contentDescription = "Contacter", tint = DogCoralPrimary, modifier = Modifier.size(18.dp))
                                                }

                                                IconButton(
                                                    onClick = { pendingDeleteProfile = profile },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Supprimer", tint = alertFg, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ==========================================
                    // 3. ENVOI DE MESSAGES & PUSH OFFICIELS
                    // ==========================================
                    AdminTab.ANNOUNCEMENTS -> {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DogCoralPrimary.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("📢 Diffusion Officielle Équipe DogDate", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DogCoralPrimary)
                                    Text(
                                        text = if (selectedTargetUserId == null) "Ce message arrive directement dans le canal 'Équipe DogDate ⚡' de tous les membres et déclenche une notification."
                                        else "Message privé ciblé vers le membre sélectionné dans le fil officiel 'Équipe DogDate ⚡'.",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text("Destinataire :", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            OutlinedTextField(
                                value = recipientSearchQuery,
                                onValueChange = { recipientSearchQuery = it },
                                placeholder = { Text("Filtrer un membre destinataire...", fontSize = 11.5.sp) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            val matchingRecipients = remember(profiles, recipientSearchQuery) {
                                val rq = recipientSearchQuery.trim()
                                if (rq.isBlank()) profiles
                                else profiles.filter {
                                    it.human.name.contains(rq, ignoreCase = true) ||
                                        it.dog.name.contains(rq, ignoreCase = true) ||
                                        it.human.email.contains(rq, ignoreCase = true)
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedTargetUserId == null,
                                        onClick = { selectedTargetUserId = null },
                                        label = { Text("🌍 Tous (${profiles.size})", fontSize = 11.sp) }
                                    )
                                }
                                items(matchingRecipients, key = { it.id }) { p ->
                                    FilterChip(
                                        selected = selectedTargetUserId == p.id || (p.human.email.isNotBlank() && selectedTargetUserId == p.human.email),
                                        onClick = { selectedTargetUserId = p.id },
                                        label = { Text("${p.human.name}${if (p.dog.name.isNotBlank()) " & ${p.dog.name}" else ""}", fontSize = 11.sp) }
                                    )
                                }
                            }

                            if (selectedTargetUserId != null) {
                                val targetLabel = profiles.find { it.id == selectedTargetUserId || it.human.email == selectedTargetUserId }?.human?.name ?: selectedTargetUserId
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Destinataire ciblé : $targetLabel", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DogCoralPrimary)
                                    TextButton(onClick = { selectedTargetUserId = null }) {
                                        Text("Passer à Tous", fontSize = 10.sp)
                                    }
                                }
                            }

                            Text("Modèles rapides :", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    AssistChip(
                                        onClick = {
                                            broadcastTitle = "Balade collective ce week-end 🐾"
                                            broadcastMessage = "Rejoignez-nous ce week-end pour une grande balade au parc ! Pensez à l'eau et aux friandises."
                                        },
                                        label = { Text("🌳 Balade Meute", fontSize = 10.5.sp) }
                                    )
                                }
                                item {
                                    AssistChip(
                                        onClick = {
                                            broadcastTitle = "Mise à jour Bêta disponible 🧪"
                                            broadcastMessage = "Merci pour vos retours ! N'hésitez pas à remplir le Questionnaire Bêta dans Mon Profil pour nous partager vos idées."
                                        },
                                        label = { Text("🧪 Appel Bêta", fontSize = 10.5.sp) }
                                    )
                                }
                                item {
                                    AssistChip(
                                        onClick = {
                                            broadcastTitle = "Vigilance Coussinets & Hydratation ☀️"
                                            broadcastMessage = "Attention aux heures chaudes sur le bitume : testez le sol 7 secondes avec la main avant la sortie."
                                        },
                                        label = { Text("☀️ Vigilance été", fontSize = 10.5.sp) }
                                    )
                                }
                            }

                            // Proposition IA de rédaction (Message privé ciblé OU Annonce globale)
                            if (onSuggestAiPrivateMessage != null || onSuggestAiAnnouncement != null) {
                                var aiDraftHint by remember(selectedTargetUserId) { mutableStateOf("") }
                                var isGeneratingAiDraft by remember { mutableStateOf(false) }
                                var aiDraftError by remember { mutableStateOf<String?>(null) }
                                val targetProfile = remember(selectedTargetUserId, profiles) {
                                    profiles.find { it.id == selectedTargetUserId || (it.human.email.isNotBlank() && it.human.email == selectedTargetUserId) }
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = DogTealSecondary.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (selectedTargetUserId != null) "✨ Assistant IA : Message privé" else "✨ Assistant IA : Annonce communautaire",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = DogTealDark
                                        )
                                        OutlinedTextField(
                                            value = aiDraftHint,
                                            onValueChange = { aiDraftHint = it },
                                            label = {
                                                Text(
                                                    text = if (selectedTargetUserId != null) "Thème du message privé (optionnel)" else "Thème de l'annonce (optionnel)",
                                                    fontSize = 11.sp
                                                )
                                            },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_ai_broadcast_hint_input")
                                        )
                                        Button(
                                            onClick = {
                                                isGeneratingAiDraft = true
                                                aiDraftError = null
                                                coroutineScope.launch {
                                                    val res = if (selectedTargetUserId != null && onSuggestAiPrivateMessage != null) {
                                                        val rName = targetProfile?.human?.name ?: selectedTargetUserId ?: "Membre"
                                                        val dName = targetProfile?.dog?.name ?: ""
                                                        val cName = targetProfile?.human?.city ?: ""
                                                        onSuggestAiPrivateMessage(rName, dName, cName, aiDraftHint.trim())
                                                    } else if (onSuggestAiAnnouncement != null) {
                                                        onSuggestAiAnnouncement(aiDraftHint.trim())
                                                    } else {
                                                        Result.failure(IllegalStateException("Service IA indisponible"))
                                                    }
                                                    isGeneratingAiDraft = false
                                                    res.onSuccess { (title, body) ->
                                                        broadcastTitle = title
                                                        broadcastMessage = body
                                                    }.onFailure { err ->
                                                        aiDraftError = err.message ?: "Erreur lors de la proposition IA."
                                                    }
                                                }
                                            },
                                            enabled = !isGeneratingAiDraft,
                                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_suggest_ai_broadcast_button")
                                        ) {
                                            if (isGeneratingAiDraft) {
                                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Génération IA...", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            } else {
                                                Text(
                                                    text = if (selectedTargetUserId != null) "✨ Proposer message privé IA" else "✨ Proposer annonce IA",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        if (!aiDraftError.isNullOrBlank()) {
                                            Text(
                                                text = aiDraftError!!,
                                                fontSize = 11.sp,
                                                color = PassRed,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = broadcastTitle,
                                onValueChange = { broadcastTitle = it },
                                label = { Text("Titre de la notification / annonce") },
                                placeholder = { Text("Ex: Nouvelle balade collective ce weekend !") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = broadcastMessage,
                                onValueChange = { broadcastMessage = it },
                                label = { Text("Message officiel") },
                                placeholder = { Text("Écrivez le message officiel pour les membres...") },
                                minLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    if (broadcastTitle.isBlank() || broadcastMessage.isBlank()) {
                                        Toast.makeText(context, "Veuillez renseigner un titre et un message", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    val targetLabel = profiles.find { it.id == selectedTargetUserId }?.human?.name
                                        ?: selectedTargetUserId
                                        ?: "Tous"
                                    onSendBroadcastMessage(broadcastTitle, broadcastMessage, selectedTargetUserId)
                                    sentBroadcastLog = listOf(Triple(targetLabel, broadcastTitle, broadcastMessage)) + sentBroadcastLog
                                    Toast.makeText(context, "Message officiel envoyé ! 🚀", Toast.LENGTH_LONG).show()
                                    broadcastTitle = ""
                                    broadcastMessage = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Diffuser le message 🚀", fontWeight = FontWeight.Bold)
                            }

                            if (sentBroadcastLog.isNotEmpty() || cloudAnnouncements.isNotEmpty()) {
                                Text("Historique des annonces officielles :", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                sentBroadcastLog.take(5).forEach { (dest, t, body) ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = DogCoralPrimary.copy(alpha = 0.08f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text("📤 À $dest · $t", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            Text(body, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                                cloudAnnouncements.take(8).forEach { (titleLabel, body, _) ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text(titleLabel, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            Text(body, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ==========================================
                    // 4. BOÎTE DE RÉCEPTION SUPPORT & MESSAGERIE ADMIN
                    // ==========================================
                    AdminTab.INBOX -> {
                        val filteredInbox = remember(inboxItems, inboxSearchQuery, inboxFilterKey) {
                            AdminConsoleAnalytics.filterInboxItems(inboxItems, inboxSearchQuery, inboxFilterKey)
                        }
                        val processedCount = remember(inboxItems) { inboxItems.count { it.isProcessed } }
                        val gmailPanelBg = if (isDark) Color(0xFF0E291A) else Color(0xFFE8F5E9)
                        val gmailPanelBorder = if (isDark) Color(0xFF22C55E).copy(alpha = 0.55f) else Color(0xFF4CAF50)
                        val gmailTitleColor = if (isDark) Color(0xFF86EFAC) else Color(0xFF1B5E20)
                        val gmailSubtitleColor = if (isDark) Color(0xFFD1FAE5) else Color(0xFF374151)

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Panneau API Officielle Gmail (OAuth 2.0 Google Identity Services)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = gmailPanelBg,
                                border = BorderStroke(1.dp, gmailPanelBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "🔐 API Officielle Gmail (${BackgroundEmailHelper.ADMIN_GMAIL_ACCOUNT})",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = gmailTitleColor
                                            )
                                            Text(
                                                text = "Expéditeur : ${BackgroundEmailHelper.ADMIN_GMAIL_ACCOUNT} • Système (${BackgroundEmailHelper.DOGDATE_NOREPLY_PURPOSE}) : ${BackgroundEmailHelper.DOGDATE_NOREPLY_EMAIL} → Boîtes : Général (${BackgroundEmailHelper.DOGDATE_GENERAL_EMAIL}), Support (${BackgroundEmailHelper.DOGDATE_TECH_SUPPORT_EMAIL}), Pro (${BackgroundEmailHelper.DOGDATE_PRO_EMAIL}), Dogdate - Rennes (${BackgroundEmailHelper.DOGDATE_RENNES_EMAIL}) & Dogdate - France (${BackgroundEmailHelper.DOGDATE_FRANCE_EMAIL})",
                                                fontSize = 10.sp,
                                                color = gmailSubtitleColor
                                            )
                                        }
                                        TextButton(
                                            onClick = { isGmailPanelExpanded = !isGmailPanelExpanded },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("toggle_gmail_config_button")
                                        ) {
                                            Text(
                                                text = if (isGmailPanelExpanded) "Masquer" else "Tester / OAuth",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    if (isGmailPanelExpanded) {
                                        OfficialEmailsDirectoryList(
                                            title = "Répartition des boîtes e-mail DogDate"
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    BackgroundEmailHelper.authorizeGmailAccess(context) { _, msg ->
                                                        gmailTestStatusMessage = msg
                                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                    }
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("authorize_gmail_oauth_button"),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Text("🔑 Autoriser Gmail", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Button(
                                                onClick = {
                                                    isTestingGmail = true
                                                    gmailTestStatusMessage = null
                                                    BackgroundEmailHelper.testGmailApiDelivery(context) { _, msg ->
                                                        isTestingGmail = false
                                                        gmailTestStatusMessage = msg
                                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                    }
                                                },
                                                enabled = !isTestingGmail,
                                                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("test_gmail_api_button"),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                if (isTestingGmail) {
                                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Color.White)
                                                } else {
                                                    Text("Tester Gmail API", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                }
                                            }
                                        }
                                        if (!gmailTestStatusMessage.isNullOrBlank()) {
                                            Text(
                                                text = gmailTestStatusMessage!!,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (gmailTestStatusMessage!!.startsWith("✅") || gmailTestStatusMessage!!.startsWith("🔑")) gmailTitleColor else Color(0xFFEF4444)
                                            )
                                        }
                                    }
                                }
                            }

                            // Bandeau d'hygiène & purge Support (auto > 7j + purge manuelle)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDark) Color(0xFF172030) else Color(0xFFF1F5F9),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "🧹 Auto-purge : les tickets traités > 7 jours sont supprimés automatiquement.",
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (processedCount > 0) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        TextButton(
                                            onClick = {
                                                val currentSnapshot = inboxItems
                                                BackgroundEmailHelper.purgeAllProcessedInboxItems(context, currentSnapshot) { removedCount ->
                                                    inboxItems = BackgroundEmailHelper.loadInboxItems(context)
                                                    Toast.makeText(
                                                        context,
                                                        "$removedCount message(s) traité(s) supprimé(s) 🗑️",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                                inboxItems = inboxItems.filterNot { it.isProcessed }
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_purge_processed_inbox_button")
                                        ) {
                                            Text(
                                                text = "🗑️ Purger ($processedCount)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFC62828)
                                            )
                                        }
                                    }
                                }
                            }

                            // Barre de recherche & filtres Boîte Support
                            OutlinedTextField(
                                value = inboxSearchQuery,
                                onValueChange = { inboxSearchQuery = it },
                                placeholder = { Text("Filtrer par nom, e-mail, sujet ou mot-clé...", fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                trailingIcon = {
                                    if (inboxSearchQuery.isNotBlank()) {
                                        IconButton(onClick = { inboxSearchQuery = "" }) {
                                            Icon(Icons.Default.Close, contentDescription = "Effacer", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_inbox_search_input")
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val gmailErrorsCount = inboxItems.count { it.deliveryChannel != "GMAIL_API" }
                                val filterTabs = listOf(
                                    "ALL" to "Tous (${inboxItems.size})",
                                    "UNPROCESSED" to "⏳ À traiter ($unprocessedTicketsCount)",
                                    "URGENT" to "🔴 Urgents",
                                    "MESSAGES" to "💬 Messages",
                                    "BETA" to "🧪 Bêta",
                                    "CERTIFS" to "🛡️ Certifs",
                                    "GMAIL_ERROR" to "⚠️ Non livrés Gmail ($gmailErrorsCount)",
                                    "PROCESSED" to "✅ Traités ($processedCount)"
                                )
                                items(filterTabs) { (key, label) ->
                                    FilterChip(
                                        selected = inboxFilterKey == key,
                                        onClick = { inboxFilterKey = key },
                                        label = { Text(label, fontSize = 10.5.sp) }
                                    )
                                }
                            }

                            if (filteredInbox.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("📭", fontSize = 42.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Aucun ticket correspondant", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(
                                            text = "Les messages utilisateurs, demandes d'aide et retours Bêta apparaîtront ici.",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredInbox, key = { it.id }) { item ->
                                        AdminInboxTicketCard(
                                            item = item,
                                            adminEmail = adminEmail,
                                            resendingItemId = resendingItemId,
                                            onResendGmail = { targetItem ->
                                                resendingItemId = targetItem.id
                                                BackgroundEmailHelper.resendInboxItem(context, targetItem) { _, msg ->
                                                    resendingItemId = null
                                                    inboxItems = BackgroundEmailHelper.loadInboxItems(context)
                                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                }
                                            },
                                            onReplyDirectInApp = { targetItem, reply ->
                                                BackgroundEmailHelper.replyToSupportTicket(
                                                    context = context,
                                                    itemId = targetItem.id,
                                                    replyText = reply,
                                                    adminEmail = adminEmail,
                                                    newStatus = "REPONDU"
                                                ) {
                                                    inboxItems = BackgroundEmailHelper.loadInboxItems(context)
                                                }
                                                val targetUidOrEmail = targetItem.senderUserId.ifBlank { targetItem.senderEmail }
                                                onSendBroadcastMessage(
                                                    "Réponse Support : ${targetItem.subject}",
                                                    reply,
                                                    targetUidOrEmail
                                                )
                                                Toast.makeText(context, "Réponse envoyée à ${targetItem.userName} dans l'app ✅", Toast.LENGTH_SHORT).show()
                                            },
                                            onUpdateStatus = { targetItem, newStatus, processed ->
                                                BackgroundEmailHelper.updateTicketStatus(
                                                    context = context,
                                                    itemId = targetItem.id,
                                                    ticketStatus = newStatus,
                                                    isProcessed = processed
                                                )
                                                inboxItems = BackgroundEmailHelper.loadInboxItems(context)
                                                Toast.makeText(context, "Statut mis à jour : $newStatus", Toast.LENGTH_SHORT).show()
                                            },
                                            onDeleteItem = { targetItem ->
                                                BackgroundEmailHelper.deleteInboxItem(context, targetItem.id) { _, msg ->
                                                    inboxItems = inboxItems.filterNot { it.id == targetItem.id }
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                }
                                                inboxItems = inboxItems.filterNot { it.id == targetItem.id }
                                            },
                                            onMonitorAuthor = { targetItem ->
                                                if (targetItem.senderUserId.isNotBlank()) {
                                                    onToggleSurveillance(
                                                        targetItem.senderUserId,
                                                        true,
                                                        "Surveillance ouverte depuis ticket : ${targetItem.subject}"
                                                    )
                                                    Toast.makeText(
                                                        context,
                                                        "👁️ ${targetItem.userName} placé(e) sous surveillance",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            },
                                            onOpenModerationForAuthor = {
                                                currentTab = AdminTab.REPORTS
                                            },
                                            onSuggestAiReply = onSuggestAiSupportReply,
                                            photoPreview = { photoUri, photoBase64 ->
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(165.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .clickable {
                                                            zoomedPhotoState = Triple(
                                                                "Pièce jointe · ${item.userName}",
                                                                photoUri,
                                                                photoBase64
                                                            )
                                                        }
                                                ) {
                                                    SupportPhotoPreview(
                                                        photoUri = photoUri,
                                                        photoBase64 = photoBase64,
                                                        contentDescription = "Pièce jointe support",
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ==========================================
                    // 4bis. CAMPAGNES SPONSORS (TOUS LES 20 SWIPES)
                    // ==========================================
                    AdminTab.SPONSORS -> {
                        var sponsorNameInput by remember { mutableStateOf("") }
                        var sponsorTitleInput by remember { mutableStateOf("") }
                        var sponsorDescriptionInput by remember { mutableStateOf("") }
                        var sponsorCategoryInput by remember { mutableStateOf("Animalerie / Nutrition") }
                        var sponsorPromoCodeInput by remember { mutableStateOf("") }
                        var sponsorCtaLabelInput by remember { mutableStateOf("Découvrir l'offre") }
                        var sponsorTargetUrlInput by remember { mutableStateOf("") }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = DogTealContainer.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("🏷️", fontSize = 22.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Publicités Sponsors (tous les 20 swipes)",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = DogTealDark
                                            )
                                            Text(
                                                text = "Publiez ici vos vrais partenaires (animaleries, vétérinaires, éducateurs). Les comptes Premium ne voient aucune publicité.",
                                                fontSize = 11.sp,
                                                lineHeight = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "➕ Nouvelle campagne sponsorisée",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        OutlinedTextField(
                                            value = sponsorNameInput,
                                            onValueChange = { sponsorNameInput = it },
                                            label = { Text("Nom du partenaire / sponsor *") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_sponsor_name_input")
                                        )
                                        OutlinedTextField(
                                            value = sponsorTitleInput,
                                            onValueChange = { sponsorTitleInput = it },
                                            label = { Text("Titre de l'offre *") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_sponsor_title_input")
                                        )
                                        OutlinedTextField(
                                            value = sponsorDescriptionInput,
                                            onValueChange = { sponsorDescriptionInput = it },
                                            label = { Text("Description de la campagne") },
                                            minLines = 2,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_sponsor_desc_input")
                                        )
                                        OutlinedTextField(
                                            value = sponsorCategoryInput,
                                            onValueChange = { sponsorCategoryInput = it },
                                            label = { Text("Catégorie (ex: Vétérinaire, Éducateur)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = sponsorPromoCodeInput,
                                            onValueChange = { sponsorPromoCodeInput = it },
                                            label = { Text("Code promo (optionnel)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = sponsorCtaLabelInput,
                                            onValueChange = { sponsorCtaLabelInput = it },
                                            label = { Text("Libellé du bouton d'action") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = sponsorTargetUrlInput,
                                            onValueChange = { sponsorTargetUrlInput = it },
                                            label = { Text("Lien HTTPS du sponsor (optionnel)") },
                                            placeholder = { Text("https://...") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Button(
                                            onClick = {
                                                if (sponsorNameInput.isBlank() || sponsorTitleInput.isBlank()) {
                                                    Toast.makeText(
                                                        context,
                                                        "Indiquez le nom du sponsor et le titre de l'offre",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } else {
                                                    onSaveSponsorAd(
                                                        sponsorNameInput,
                                                        sponsorTitleInput,
                                                        sponsorDescriptionInput,
                                                        sponsorCategoryInput,
                                                        sponsorPromoCodeInput,
                                                        sponsorCtaLabelInput,
                                                        sponsorTargetUrlInput
                                                    )
                                                    sponsorNameInput = ""
                                                    sponsorTitleInput = ""
                                                    sponsorDescriptionInput = ""
                                                    sponsorPromoCodeInput = ""
                                                    sponsorTargetUrlInput = ""
                                                    Toast.makeText(
                                                        context,
                                                        "Campagne sponsorisée publiée ✅",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_save_sponsor_button")
                                        ) {
                                            Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Publier l'annonce sponsorisée", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            item {
                                Text(
                                    text = "📋 CAMPAGNES ENREGISTRÉES (${sponsorAds.size})",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (sponsorAds.isEmpty()) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Aucune campagne sponsorisée externe publiée. Tous les 20 swipes, DogDate affiche l'encart « Devenir sponsor officiel DogDate / Passer Premium » sans aucune marque fictive.",
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            } else {
                                items(sponsorAds, key = { it.id }) { ad ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (ad.isActive) DogTealSecondary.copy(alpha = 0.45f)
                                            else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("admin_sponsor_card_${ad.id}")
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
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = ad.sponsorName.ifBlank { "Partenaire" },
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 14.sp
                                                    )
                                                    Text(
                                                        text = ad.title,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 12.5.sp,
                                                        color = DogTealDark
                                                    )
                                                }
                                                Switch(
                                                    checked = ad.isActive,
                                                    onCheckedChange = { nextActive ->
                                                        onToggleSponsorAdActive(ad.id, nextActive)
                                                    },
                                                    modifier = Modifier.testTag("admin_sponsor_switch_${ad.id}")
                                                )
                                            }
                                            if (ad.description.isNotBlank()) {
                                                Text(
                                                    text = ad.description,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = DogTealContainer
                                                ) {
                                                    Text(
                                                        text = "👁️ ${ad.impressionsCount} vues",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = DogTealDark,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = DogAmberLight
                                                ) {
                                                    Text(
                                                        text = "👆 ${ad.clicksCount} clics",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = DogAmberDark,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                                if (ad.promoCode.isNotBlank()) {
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = MaterialTheme.colorScheme.surfaceVariant
                                                    ) {
                                                        Text(
                                                            text = "🎟️ ${ad.promoCode}",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        onDeleteSponsorAd(ad.id)
                                                        Toast.makeText(context, "Campagne supprimée", Toast.LENGTH_SHORT).show()
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("admin_delete_sponsor_${ad.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Supprimer la campagne",
                                                        tint = PassRed,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Supprimer", fontSize = 11.5.sp, color = PassRed, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ==========================================
                    // 5. SIGNALEMENTS, MODÉRATION & ALERTES SOS
                    // ==========================================
                    AdminTab.REPORTS -> {
                        val activeLostAlerts = remember(lostDogAlerts) { lostDogAlerts.filter { !it.isFound } }
                        val monitoredProfiles = remember(profiles) { profiles.filter { it.human.isUnderSurveillance } }
                        val filteredReports = remember(reports, reportFilterKey) {
                            when (reportFilterKey) {
                                "ACTIVE" -> reports.filter { it.status == "PENDING" || it.status == "SURVEILLANCE" || it.status.isBlank() }
                                "PROCESSED" -> reports.filter { it.status != "PENDING" && it.status != "SURVEILLANCE" && it.status.isNotBlank() }
                                "SOS" -> emptyList()
                                else -> reports
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, Color(0xFFC62828).copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("🚨", fontSize = 22.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text("Modération, Sécurité & Alertes SOS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFC62828))
                                            Text(
                                                text = "Examinez les signalements reçus (avec avis IA Gemini) et supervisez les profils sous surveillance et alertes SOS.",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    val rFilters = listOf(
                                        "ALL" to "Tout (${reports.size + monitoredProfiles.size + activeLostAlerts.size})",
                                        "ACTIVE" to "⏳ Actifs (${reports.count { it.status == "PENDING" || it.status == "SURVEILLANCE" || it.status.isBlank() }})",
                                        "PROCESSED" to "✅ Traités",
                                        "SOS" to "🐾 SOS (${activeLostAlerts.size})"
                                    )
                                    items(rFilters) { (k, label) ->
                                        FilterChip(
                                            selected = reportFilterKey == k,
                                            onClick = { reportFilterKey = k },
                                            label = { Text(label, fontSize = 10.5.sp) }
                                        )
                                    }
                                }
                            }

                            if (reportFilterKey != "PROCESSED" && reportFilterKey != "SOS" && monitoredProfiles.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "👁️ PROFILS SOUS SURVEILLANCE (${monitoredProfiles.size})",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = Color(0xFFB71C1C)
                                    )
                                }
                                items(monitoredProfiles, key = { "watched_${it.id}" }) { watched ->
                                    val (elapsedDay, remainingDays) = SurveillanceWindowHelper.computeProgress(
                                        sinceMillis = watched.human.surveillanceSinceMillis,
                                        untilMillis = watched.human.surveillanceUntilMillis
                                    )
                                    val isAuditing = auditingUserId == watched.id
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isDark) Color(0xFF331D0B) else Color(0xFFFFF3E0),
                                        border = BorderStroke(1.dp, Color(0xFFE65100).copy(alpha = 0.55f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "👁️ ${watched.human.name} (${watched.human.city})",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB71C1C)
                                                    )
                                                    if (watched.human.surveillanceReason.isNotBlank()) {
                                                        Text(
                                                            text = "Motif : ${watched.human.surveillanceReason}",
                                                            fontSize = 11.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    Text(
                                                        text = "Signalements : ${maxOf(1, watched.human.surveillanceReportCount)} • Jour $elapsedDay/14 ($remainingDays j restants)",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (isDark) Color(0xFFFDBA74) else Color(0xFFE65100)
                                                    )
                                                }
                                                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE65100)) {
                                                    Text(
                                                        text = "J$elapsedDay/14",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                            if (watched.human.surveillanceAiAuditSummary.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                                    border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.4f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(modifier = Modifier.padding(8.dp)) {
                                                        Text(
                                                            text = "🤖 Vérif IA Gemini (Risque : ${watched.human.surveillanceAiAuditRiskLevel.ifBlank { "MODERE" }})",
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 10.5.sp,
                                                            color = if (isDark) Color(0xFF5EEAD4) else DogTealDark
                                                        )
                                                        Text(
                                                            text = watched.human.surveillanceAiAuditSummary,
                                                            fontSize = 10.sp,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }
                                            }
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = { inspectingProfile = watched },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text("Fiche + Logs", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                                }
                                                OutlinedButton(
                                                    onClick = { onRunSurveillanceAiAudit(watched.id) },
                                                    enabled = !isAuditing,
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = if (isAuditing) "Audit IA..." else "🤖 Audit IA 14j",
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = DogTealDark
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        onToggleSurveillance(watched.id, false, "")
                                                        Toast.makeText(context, "Surveillance levée pour ${watched.human.name}", Toast.LENGTH_SHORT).show()
                                                    },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text("Lever 👁️", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                                }
                                                Button(
                                                    onClick = {
                                                        pendingBanReason = watched.human.surveillanceReason.ifBlank {
                                                            "Signalement confirmé après surveillance 14 jours"
                                                        }
                                                        pendingBanProfile = watched
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text("Bannir 🔴", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (activeLostAlerts.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "🐾 ALERTES SOS CHIENS PERDUS ACTIVES (${activeLostAlerts.size})",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = PassRed
                                    )
                                }
                                items(activeLostAlerts, key = { "sos_${it.id}" }) { alert ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isDark) Color(0xFF3B1518) else Color(0xFFFFEBEE),
                                        border = BorderStroke(1.dp, PassRed.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("🚨 ${alert.dogName} (${alert.breed})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (isDark) Color(0xFFFCA5A5) else PassRed)
                                                Text("Secteur : ${alert.lastSeenSector} • Contact : ${alert.ownerPhone.ifBlank { alert.ownerName }}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Button(
                                                onClick = {
                                                    onResolveLostDogAlert(alert.id)
                                                    Toast.makeText(context, "Alerte SOS pour ${alert.dogName} clôturée ✅", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Text("Clôturer ✅", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            if (reportFilterKey != "SOS") {
                                if (filteredReports.isEmpty()) {
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("✅", fontSize = 26.sp)
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = "Aucun signalement correspondant",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "Tous les duos et rencontres canines se déroulent sereinement.",
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                items(filteredReports, key = { it.id }) { report ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Signalé : ${report.reportedUserName} (${report.reportedDogName})",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (isDark) Color(0xFF451A1D) else Color(0xFFFFCDD2)
                                            ) {
                                                Text(
                                                    text = report.reason,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB71C1C),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = "Signalé par : ${report.reporterName} • Statut : ${report.status}",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "\"${report.details}\"",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }

                                        val existingAiAdvice = aiAdviceMap[report.id] ?: report.aiRecommendation
                                        if (existingAiAdvice != null) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = DogTealSecondary.copy(alpha = 0.15f),
                                                border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.5f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Text("✨ Analyse IA DogDate (Gemini) :", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = DogTealSecondary)
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = existingAiAdvice,
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        } else {
                                            OutlinedButton(
                                                onClick = {
                                                    isAnalyzingReportId = report.id
                                                    onRequestAiReportAdvice(report) { advice ->
                                                        aiAdviceMap = aiAdviceMap + (report.id to advice)
                                                        isAnalyzingReportId = null
                                                    }
                                                },
                                                enabled = isAnalyzingReportId != report.id,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                if (isAnalyzingReportId == report.id) {
                                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Consultation de l'IA Gemini...", fontSize = 11.sp)
                                                } else {
                                                    Text("✨ Demander à l'IA de nous aiguiller sur la décision", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    onTakeModerationAction(report.id, "DISMISSED_RAS", "Fausse alerte classée sans suite.")
                                                    Toast.makeText(context, "Classé sans suite (RAS) ✅", Toast.LENGTH_SHORT).show()
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f),
                                                contentPadding = PaddingValues(2.dp)
                                            ) {
                                                Text("RAS 🟢", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }

                                            Button(
                                                onClick = {
                                                    onTakeModerationAction(report.id, "WARNED", "Avertissement formel transmis au maître.")
                                                    Toast.makeText(context, "Avertissement envoyé 🟡", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF57C00)),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1.1f),
                                                contentPadding = PaddingValues(2.dp)
                                            ) {
                                                Text("Avertir 🟡", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }

                                            Button(
                                                onClick = {
                                                    onTakeModerationAction(report.id, "SUSPENDED", "Compte suspendu temporairement pour 14 jours.")
                                                    Toast.makeText(context, "Compte suspendu pour 14 jours 🟠", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1.2f),
                                                contentPadding = PaddingValues(2.dp)
                                            ) {
                                                Text("Suspendre 🟠", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }

                                            Button(
                                                onClick = {
                                                    onTakeModerationAction(report.id, "BANNED", "Bannissement définitif (compte, e-mail et téléphone) suite au signalement : ${report.reason}.")
                                                    Toast.makeText(context, "Compte, e-mail et téléphone bannis définitivement 🔴", Toast.LENGTH_LONG).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1.25f),
                                                contentPadding = PaddingValues(2.dp)
                                            ) {
                                                Text("Bannir + Mail/Tél 🔴", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }

                                        if (report.reportedUserId.isNotBlank()) {
                                            val isAlreadyWatched = profiles.any { it.id == report.reportedUserId && it.human.isUnderSurveillance }
                                            OutlinedButton(
                                                onClick = {
                                                    if (isAlreadyWatched) {
                                                        onToggleSurveillance(report.reportedUserId, false, "")
                                                        Toast.makeText(context, "Surveillance levée pour ${report.reportedUserName}", Toast.LENGTH_SHORT).show()
                                                    } else {
                                                        surveillancePromptTarget = report.reportedUserId to report.reportedUserName
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = if (isAlreadyWatched) "✅ Lever la surveillance du profil" else "👁️ Placer le profil sous surveillance",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isAlreadyWatched) Color(0xFF2E7D32) else Color(0xFFB71C1C)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            }
                        }
                    }

                    // ==========================================
                    // 6. SUPERVISION DES CHECK-INS EN DIRECT
                    // ==========================================
                    AdminTab.PARK_CHECKINS -> {
                        if (liveCheckIns.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🌳", fontSize = 42.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Aucun utilisateur actuellement en balade", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Seules les vraies localisations des utilisateurs vérifiés apparaîtront.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(liveCheckIns) { checkIn ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, Color(0xFF2E7D32).copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("🟢", fontSize = 10.sp)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("${checkIn.dogName} (${checkIn.dogBreed})", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                                }
                                                Text("Maître : ${checkIn.humanName} • Parc : ${checkIn.parkName}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("Note : \"${checkIn.note}\"", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface)
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isDark) Color(0xFF143522) else Color(0xFFC8E6C9)
                                            ) {
                                                Text(
                                                    "${checkIn.remainingMinutes} min",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDark) Color(0xFF86EFAC) else Color(0xFF1B5E20),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                }
            }
        }
    }

    // Inspecteur complet d'un membre
    inspectingProfile?.let { target ->
        val freshProfile = profiles.find { it.id == target.id } ?: target
        AdminMemberInspectorDialog(
            profile = freshProfile,
            activityLogs = surveillanceActivityLogsMap[freshProfile.id].orEmpty(),
            isRunningAudit = auditingUserId == freshProfile.id,
            onDismiss = { inspectingProfile = null },
            onTogglePro = { nextPro -> onToggleUserProStatus(freshProfile.id, nextPro) },
            onTogglePremium = { nextPremium -> onToggleUserPremium(freshProfile.id, nextPremium) },
            onToggleProSubscribed = { nextProSub -> onToggleUserProSubscribed(freshProfile.id, nextProSub) },
            onSetUserPlanPreset = { preset, onResult ->
                onSetUserPlanPreset(freshProfile.id, preset, onResult)
            },
            onToggleCertif = { grant ->
                onSetCertificationStatus(freshProfile.id, grant) { _, message ->
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            },
            onRequestSurveillance = {
                surveillancePromptTarget = freshProfile.id to freshProfile.human.name
            },
            onClearSurveillance = {
                onToggleSurveillance(freshProfile.id, false, "")
            },
            onRunFullAiAudit = {
                onRunSurveillanceAiAudit(freshProfile.id)
            },
            onSendMessage = {
                selectedTargetUserId = freshProfile.id
                currentTab = AdminTab.ANNOUNCEMENTS
            },
            onRequestBan = {
                pendingBanReason = freshProfile.human.surveillanceReason.ifBlank {
                    "Signalement avéré et violation de la charte DogDate"
                }
                pendingBanProfile = freshProfile
            },
            onRequestDelete = {
                pendingDeleteProfile = freshProfile
            },
            onZoomPhoto = { title, uri, b64 ->
                zoomedPhotoState = Triple(title, uri, b64)
            }
        )
    }

    // Saisie de motif personnalisé de surveillance
    surveillancePromptTarget?.let { (userId, name) ->
        AdminSurveillanceReasonDialog(
            targetName = name,
            onConfirm = { reason ->
                onToggleSurveillance(userId, true, reason)
                Toast.makeText(context, "👁️ $name placé(e) sous surveillance (14 jours)", Toast.LENGTH_SHORT).show()
                surveillancePromptTarget = null
            },
            onDismiss = { surveillancePromptTarget = null }
        )
    }

    // Visionneuse plein écran pour selfie / pièce jointe
    zoomedPhotoState?.let { (title, uri, b64) ->
        AdminPhotoZoomDialog(
            photoUri = uri,
            photoBase64 = b64,
            title = title,
            onDismiss = { zoomedPhotoState = null }
        )
    }

    // Confirmation de bannissement définitif (UID + Email + Téléphone)
    pendingBanProfile?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingBanProfile = null },
            title = { Text("Bannir définitivement ${target.human.name} ?", fontWeight = FontWeight.Bold, color = Color(0xFFC62828)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Le compte sera supprimé et son identifiant, son adresse e-mail ainsi que son numéro de téléphone seront bloqués contre toute réinscription.",
                        fontSize = 12.5.sp
                    )
                    OutlinedTextField(
                        value = pendingBanReason,
                        onValueChange = { pendingBanReason = it },
                        label = { Text("Motif du bannissement") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onBanUser(target, pendingBanReason)
                        pendingBanProfile = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text("Bannir (UID+Mail+Tél)", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingBanProfile = null }) {
                    Text("Annuler")
                }
            }
        )
    }

    // Confirmation de suppression de compte utilisateur par le Superviseur
    pendingDeleteProfile?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteProfile = null },
            title = { Text("Confirmer la suppression ?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Voulez-vous vraiment supprimer le compte de ${target.human.name} (${target.dog.name}) ?",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteUser(target.id)
                        Toast.makeText(context, "Compte de ${target.human.name} supprimé", Toast.LENGTH_SHORT).show()
                        pendingDeleteProfile = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text("Supprimer", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteProfile = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
private fun SupportPhotoPreview(
    photoUri: String?,
    photoBase64: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val decodedBitmap = remember(photoBase64) {
        if (photoBase64.isNullOrBlank()) {
            null
        } else {
            try {
                val bytes = Base64.decode(photoBase64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } catch (_: Exception) {
                null
            }
        }
    }

    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        when {
            decodedBitmap != null -> {
                Image(
                    bitmap = decodedBitmap.asImageBitmap(),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            !photoUri.isNullOrBlank() -> {
                AsyncImage(
                    model = photoUri,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Text("📷 Pièce jointe indisponible", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
