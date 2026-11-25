package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AdminInboxItem
import com.example.model.DatingProfile
import com.example.model.DogWalkCheckIn
import com.example.model.LostDogAlert
import com.example.model.ModerationReport
import com.example.ui.theme.DogAmberDark
import com.example.ui.theme.DogAmberLight
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealDark
import com.example.ui.theme.DogTealSecondary
import com.example.ui.theme.PassRed
import com.example.utils.BackgroundEmailHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.text.SimpleDateFormat
import java.util.*

enum class AdminTab(val label: String, val emoji: String) {
    OVERVIEW("Pilotage", "📊"),
    INBOX("Support", "📩"),
    CERTIFICATIONS("Certifs", "🛡️"),
    USERS("Membres", "👥"),
    ANNOUNCEMENTS("Diffusion", "📢"),
    REPORTS("Modération", "🚨"),
    PARK_CHECKINS("En Balade", "🌳")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardDialog(
    adminEmail: String = BackgroundEmailHelper.DOGDATE_SUPPORT_EMAIL,
    profiles: List<DatingProfile>,
    liveCheckIns: List<DogWalkCheckIn>,
    reports: List<ModerationReport> = emptyList(),
    lostDogAlerts: List<LostDogAlert> = emptyList(),
    onApproveCertification: (userId: String) -> Unit,
    onRejectCertification: (userId: String) -> Unit,
    onSendBroadcastMessage: (title: String, message: String, targetUserId: String?) -> Unit,
    onDeleteUser: (userId: String) -> Unit,
    onTakeModerationAction: (reportId: String, decision: String, details: String) -> Unit = { _, _, _ -> },
    onRequestAiReportAdvice: (ModerationReport, (String) -> Unit) -> Unit = { _, _ -> },
    onToggleUserProStatus: (userId: String, isPro: Boolean) -> Unit = { _, _ -> },
    onResolveLostDogAlert: (alertId: String) -> Unit = {},
    onToggleSurveillance: (userId: String, underSurveillance: Boolean, reason: String) -> Unit = { _, _, _ -> },
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(AdminTab.OVERVIEW) }
    var inboxItems by remember { mutableStateOf(BackgroundEmailHelper.loadInboxItems(context)) }
    var aiAdviceMap by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isAnalyzingReportId by remember { mutableStateOf<String?>(null) }

    // Filtres Boîte Support
    var inboxSearchQuery by remember { mutableStateOf("") }
    var inboxFilterKey by remember { mutableStateOf("ALL") }

    // Filtres & confirmation suppression Utilisateurs
    var userSearchQuery by remember { mutableStateOf("") }
    var userFilterKey by remember { mutableStateOf("ALL") } // ALL, CERTIFIED, PRO, PETLESS
    var pendingDeleteProfile by remember { mutableStateOf<DatingProfile?>(null) }

    // Historique session des annonces envoyées
    var sentBroadcastLog by remember { mutableStateOf<List<Triple<String, String, String>>>(emptyList()) }

    // Synchronisation en temps réel avec la collection Firestore /support_requests (Superviseur uniquement, nettoyage à la fermeture)
    DisposableEffect(Unit) {
        var registration: ListenerRegistration? = null
        try {
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser?.email.equals(BackgroundEmailHelper.ADMIN_GMAIL_ACCOUNT, ignoreCase = true)) {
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
                                        senderEmail = doc.getString("senderEmail") ?: BackgroundEmailHelper.ADMIN_GMAIL_ACCOUNT,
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
                            val localItems = BackgroundEmailHelper.loadInboxItems(context)
                            val combined = (cloudItems + localItems).distinctBy { it.id }.sortedByDescending { it.timestampMillis }
                            inboxItems = combined
                        }
                    }
            }
        } catch (_: Exception) {}
        onDispose {
            registration?.remove()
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
        val profCount = profiles.count {
            it.human.certificationStatus == "PENDING_VERIFICATION" ||
                ((!it.human.certificationPhotoUri.isNullOrBlank() || !it.human.certificationPhotoBase64.isNullOrBlank()) && !it.human.isCertifiedMaster)
        }
        val inboxCount = inboxItems.count { !it.isProcessed && it.requestType.contains("CERTIF", ignoreCase = true) }
        maxOf(profCount, inboxCount)
    }
    val openAlertsCount = remember(reports, lostDogAlerts, profiles) {
        reports.count { it.status == "PENDING" || it.status.isBlank() } +
            lostDogAlerts.count { !it.isFound } +
            profiles.count { it.human.isUnderSurveillance }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .widthIn(max = 680.dp)
                .fillMaxHeight(0.92f)
                .testTag("admin_dashboard_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Admin
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF1E293B),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("⚡", fontSize = 22.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Console Superviseur",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFE0E7FF)
                                ) {
                                    Text(
                                        text = "MASTER ADMIN",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF3730A3),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Connecté : $adminEmail • DogDate Rennes",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("admin_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer la console")
                    }
                }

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
                            onNavigateToTab = { tab -> currentTab = tab },
                            onNavigateToInboxFilter = { filterKey ->
                                inboxFilterKey = filterKey
                                currentTab = AdminTab.INBOX
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // ==========================================
                    // 1. GESTION DES CERTIFICATIONS MAÎTRE
                    // ==========================================
                    AdminTab.CERTIFICATIONS -> {
                        val pendingCertifications = remember(profiles, inboxItems) {
                            profiles.filter {
                                it.human.certificationStatus == "PENDING_VERIFICATION" ||
                                    ((!it.human.certificationPhotoUri.isNullOrBlank() || !it.human.certificationPhotoBase64.isNullOrBlank()) && !it.human.isCertifiedMaster)
                            }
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
                                                    color = Color(0xFFFFF3E0)
                                                ) {
                                                    Text("En attente ⏳", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                                }
                                            }

                                            if (!profile.human.certificationPhotoBase64.isNullOrBlank() || !profile.human.certificationPhotoUri.isNullOrBlank()) {
                                                SupportPhotoPreview(
                                                    photoUri = profile.human.certificationPhotoUri,
                                                    photoBase64 = profile.human.certificationPhotoBase64,
                                                    contentDescription = "Selfie de validation",
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(170.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                )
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
                                                        onRejectCertification(profile.id)
                                                        Toast.makeText(context, "Demande refusée pour ${profile.human.name}", Toast.LENGTH_SHORT).show()
                                                    },
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                ) {
                                                    Text("Refuser ✕", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }

                                                Button(
                                                    onClick = {
                                                        onApproveCertification(profile.id)
                                                        Toast.makeText(context, "Badge Maître Certifié 🛡️ accordé à ${profile.human.name} !", Toast.LENGTH_SHORT).show()
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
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
                                                    color = Color(0xFFFFF3E0)
                                                ) {
                                                    Text("PJ Reçue ⏳", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                                }
                                            }

                                            if (!item.photoBase64.isNullOrBlank() || !item.photoUri.isNullOrBlank()) {
                                                SupportPhotoPreview(
                                                    photoUri = item.photoUri,
                                                    photoBase64 = item.photoBase64,
                                                    contentDescription = "Selfie de certification en PJ",
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(170.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                )
                                            }

                                            Text(item.message, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        val targetId = item.senderUserId.ifBlank { item.senderEmail }
                                                        onRejectCertification(targetId)
                                                        BackgroundEmailHelper.replyToSupportTicket(
                                                            context = context,
                                                            itemId = item.id,
                                                            replyText = "Certification refusée : merci de soumettre un nouveau selfie lisible avec le code.",
                                                            adminEmail = adminEmail,
                                                            newStatus = "RESOLU"
                                                        )
                                                        inboxItems = BackgroundEmailHelper.loadInboxItems(context)
                                                        Toast.makeText(context, "Certification refusée pour ${item.userName}", Toast.LENGTH_SHORT).show()
                                                    },
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                ) {
                                                    Text("Refuser ✕", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }

                                                Button(
                                                    onClick = {
                                                        val targetId = item.senderUserId.ifBlank { item.senderEmail }
                                                        onApproveCertification(targetId)
                                                        BackgroundEmailHelper.replyToSupportTicket(
                                                            context = context,
                                                            itemId = item.id,
                                                            replyText = "Félicitations ! Votre badge Maître Certifié 🛡️ est désormais actif sur DogDate.",
                                                            adminEmail = adminEmail,
                                                            newStatus = "RESOLU"
                                                        )
                                                        inboxItems = BackgroundEmailHelper.loadInboxItems(context)
                                                        Toast.makeText(context, "Badge Maître Certifié 🛡️ accordé à ${item.userName} !", Toast.LENGTH_SHORT).show()
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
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
                        val filteredUsers = remember(profiles, userSearchQuery, userFilterKey) {
                            val q = userSearchQuery.trim()
                            profiles.filter { p ->
                                val matchesFilter = when (userFilterKey) {
                                    "CERTIFIED" -> p.human.isCertifiedMaster
                                    "PRO" -> p.human.isProAccount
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
                                        selected = userFilterKey == "CERTIFIED",
                                        onClick = { userFilterKey = "CERTIFIED" },
                                        label = { Text("🛡️ Certifiés (${profiles.count { it.human.isCertifiedMaster }})", fontSize = 11.sp) }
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
                                        selected = userFilterKey == "PETLESS",
                                        onClick = { userFilterKey = "PETLESS" },
                                        label = { Text("🤝 Sans animal (${profiles.count { !it.human.hasPet }})", fontSize = 11.sp) }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = userFilterKey == "SURVEILLANCE",
                                        onClick = { userFilterKey = "SURVEILLANCE" },
                                        label = { Text("👁️ Sous surveillance (${profiles.count { it.human.isUnderSurveillance }})", fontSize = 11.sp) }
                                    )
                                }
                            }

                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filteredUsers, key = { it.id }) { profile ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                    Text(if (profile.human.hasPet) profile.dog.breed.emoji else "💚", fontSize = 24.sp)
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Column {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(profile.human.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                            if (profile.human.isCertifiedMaster) {
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("🛡️", fontSize = 11.sp)
                                                            }
                                                            if (profile.human.isProAccount) {
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Surface(
                                                                    shape = RoundedCornerShape(6.dp),
                                                                    color = Color(0xFF0F766E)
                                                                ) {
                                                                    Text(
                                                                        text = "PRO",
                                                                        fontSize = 9.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = Color.White,
                                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                                    )
                                                                }
                                                            }
                                                            if (profile.human.isUnderSurveillance) {
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Surface(
                                                                    shape = RoundedCornerShape(6.dp),
                                                                    color = Color(0xFFFFEBEE),
                                                                    border = BorderStroke(1.dp, Color(0xFFC62828))
                                                                ) {
                                                                    Text(
                                                                        text = "👁️ SURVEILLÉ",
                                                                        fontSize = 9.sp,
                                                                        fontWeight = FontWeight.ExtraBold,
                                                                        color = Color(0xFFB71C1C),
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
                                                            fontSize = 10.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                        if (profile.human.email.isNotBlank()) {
                                                            Text(
                                                                text = profile.human.email,
                                                                fontSize = 10.sp,
                                                                color = DogTealDark
                                                            )
                                                        }
                                                        if (profile.human.isUnderSurveillance && profile.human.surveillanceReason.isNotBlank()) {
                                                            Text(
                                                                text = "Motif surveillance : ${profile.human.surveillanceReason}",
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = Color(0xFFB71C1C)
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                TextButton(
                                                    onClick = {
                                                        val nextPro = !profile.human.isProAccount
                                                        onToggleUserProStatus(profile.id, nextPro)
                                                        Toast.makeText(
                                                            context,
                                                            if (nextPro) "Statut Compte Pro activé pour ${profile.human.name}" else "Statut Pro retiré pour ${profile.human.name}",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = if (profile.human.isProAccount) "Retirer Pro" else "+ Pro",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF0F766E)
                                                    )
                                                }

                                                TextButton(
                                                    onClick = {
                                                        if (profile.human.isCertifiedMaster) {
                                                            onRejectCertification(profile.id)
                                                            Toast.makeText(context, "Badge certifié retiré pour ${profile.human.name}", Toast.LENGTH_SHORT).show()
                                                        } else {
                                                            onApproveCertification(profile.id)
                                                            Toast.makeText(context, "Badge 🛡️ accordé à ${profile.human.name}", Toast.LENGTH_SHORT).show()
                                                        }
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = if (profile.human.isCertifiedMaster) "Retirer 🛡️" else "+ Certifier 🛡️",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF1565C0)
                                                    )
                                                }

                                                TextButton(
                                                    onClick = {
                                                        val nextWatched = !profile.human.isUnderSurveillance
                                                        onToggleSurveillance(
                                                            profile.id,
                                                            nextWatched,
                                                            if (nextWatched) "Placé sous surveillance par le superviseur" else ""
                                                        )
                                                        Toast.makeText(
                                                            context,
                                                            if (nextWatched) "👁️ ${profile.human.name} placé(e) sous surveillance"
                                                            else "Surveillance levée pour ${profile.human.name}",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = if (profile.human.isUnderSurveillance) "Lever 👁️" else "👁️ Surveiller",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (profile.human.isUnderSurveillance) Color(0xFF2E7D32) else Color(0xFFB71C1C)
                                                    )
                                                }

                                                Spacer(modifier = Modifier.weight(1f))

                                                IconButton(
                                                    onClick = {
                                                        selectedTargetUserId = profile.id
                                                        currentTab = AdminTab.ANNOUNCEMENTS
                                                    },
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Icon(Icons.Default.Mail, contentDescription = "Contacter", tint = DogCoralPrimary, modifier = Modifier.size(18.dp))
                                                }

                                                IconButton(
                                                    onClick = { pendingDeleteProfile = profile },
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Supprimer", tint = Color(0xFFC62828), modifier = Modifier.size(18.dp))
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
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedTargetUserId == null,
                                        onClick = { selectedTargetUserId = null },
                                        label = { Text("🌍 Tous (${profiles.size})", fontSize = 11.sp) }
                                    )
                                }
                                items(profiles.take(20), key = { it.id }) { p ->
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
                                            broadcastTitle = "Balade collective ce week-end à Rennes 🐾"
                                            broadcastMessage = "Rejoignez-nous samedi matin aux Prairies Saint-Martin ! Pensez à l'eau et aux friandises."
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

                            OutlinedTextField(
                                value = broadcastTitle,
                                onValueChange = { broadcastTitle = it },
                                label = { Text("Titre de la notification / annonce") },
                                placeholder = { Text("Ex: Nouvelle balade au Thabor ce weekend !") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = broadcastMessage,
                                onValueChange = { broadcastMessage = it },
                                label = { Text("Message officiel") },
                                placeholder = { Text("Écrivez le message officiel pour les maîtres...") },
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

                            if (sentBroadcastLog.isNotEmpty()) {
                                Text("Historique récent (session) :", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                sentBroadcastLog.take(5).forEach { (dest, t, body) ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text("📤 À $dest · $t", fontWeight = FontWeight.Bold, fontSize = 11.sp)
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

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Panneau API Officielle Gmail (OAuth 2.0 Google Identity Services)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFE8F5E9),
                                border = BorderStroke(1.dp, Color(0xFF4CAF50)),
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
                                                color = Color(0xFF1B5E20)
                                            )
                                            Text(
                                                text = "Envoi sécurisé via OAuth 2.0 Google Identity (aucune clé API ou mot de passe requis)",
                                                fontSize = 10.sp,
                                                color = Color(0xFF374151)
                                            )
                                        }
                                        TextButton(
                                            onClick = { isGmailPanelExpanded = !isGmailPanelExpanded },
                                            modifier = Modifier.testTag("toggle_gmail_config_button")
                                        ) {
                                            Text(
                                                text = if (isGmailPanelExpanded) "Masquer" else "Tester / OAuth",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    if (isGmailPanelExpanded) {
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
                                                modifier = Modifier.weight(1f).testTag("authorize_gmail_oauth_button"),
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
                                                modifier = Modifier.weight(1f).testTag("test_gmail_api_button"),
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
                                                color = if (gmailTestStatusMessage!!.startsWith("✅") || gmailTestStatusMessage!!.startsWith("🔑")) Color(0xFF1B5E20) else Color(0xFFC62828)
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
                                val filterTabs = listOf(
                                    "ALL" to "Tous (${inboxItems.size})",
                                    "UNPROCESSED" to "⏳ À traiter ($unprocessedTicketsCount)",
                                    "URGENT" to "🔴 Urgents",
                                    "MESSAGES" to "💬 Messages",
                                    "BETA" to "🧪 Bêta",
                                    "CERTIFS" to "🛡️ Certifs",
                                    "PROCESSED" to "✅ Traités"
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
                                            photoPreview = { photoUri, photoBase64 ->
                                                SupportPhotoPreview(
                                                    photoUri = photoUri,
                                                    photoBase64 = photoBase64,
                                                    contentDescription = "Pièce jointe support",
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(165.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                )
                                            }
                                        )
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
                                                text = "Examinez les signalements reçus (avec avis IA Gemini) et supervisez les alertes SOS Chiens Perdus.",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            if (monitoredProfiles.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "👁️ PROFILS SOUS SURVEILLANCE (${monitoredProfiles.size})",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = Color(0xFFB71C1C)
                                    )
                                }
                                items(monitoredProfiles, key = { "watched_${it.id}" }) { watched ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFFFF3E0),
                                        border = BorderStroke(1.dp, Color(0xFFE65100).copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "👁️ ${watched.human.name} (${watched.human.city})",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = Color(0xFFB71C1C)
                                                )
                                                if (watched.human.surveillanceReason.isNotBlank()) {
                                                    Text(
                                                        text = "Motif : ${watched.human.surveillanceReason}",
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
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
                                        color = Color(0xFFFFEBEE),
                                        border = BorderStroke(1.dp, PassRed.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("🚨 ${alert.dogName} (${alert.breed})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PassRed)
                                                Text("Secteur : ${alert.lastSeenSector} • Contact : ${alert.ownerPhone.ifBlank { alert.ownerName }}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Button(
                                                onClick = {
                                                    onResolveLostDogAlert(alert.id)
                                                    Toast.makeText(context, "Alerte SOS pour ${alert.dogName} clôturée ✅", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text("Clôturer ✅", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            if (reports.isEmpty()) {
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
                                                    text = "Aucun signalement en attente",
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

                            items(reports, key = { it.id }) { report ->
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
                                                color = Color(0xFFFFCDD2)
                                            ) {
                                                Text(
                                                    text = report.reason,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFB71C1C),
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
                                                    onTakeModerationAction(report.id, "BANNED", "Bannissement définitif du compte et interdiction de réinscription.")
                                                    Toast.makeText(context, "Compte supprimé et banni définitivement 🔴", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1.1f),
                                                contentPadding = PaddingValues(2.dp)
                                            ) {
                                                Text("Bannir 🔴", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }

                                        if (report.reportedUserId.isNotBlank()) {
                                            val isAlreadyWatched = profiles.any { it.id == report.reportedUserId && it.human.isUnderSurveillance }
                                            OutlinedButton(
                                                onClick = {
                                                    onToggleSurveillance(
                                                        report.reportedUserId,
                                                        !isAlreadyWatched,
                                                        if (!isAlreadyWatched) report.reason else ""
                                                    )
                                                    Toast.makeText(
                                                        context,
                                                        if (!isAlreadyWatched) "👁️ ${report.reportedUserName} placé(e) sous surveillance"
                                                        else "Surveillance levée pour ${report.reportedUserName}",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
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
                                                color = Color(0xFFC8E6C9)
                                            ) {
                                                Text("${checkIn.remainingMinutes} min", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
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
