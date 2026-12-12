package com.example.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.model.AdminInboxItem
import com.example.ui.UserProfileData
import com.example.ui.theme.*
import com.example.utils.BackgroundEmailHelper
import com.example.utils.ImageStorageHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

data class AdminTicketCategoryOption(
    val code: String,
    val label: String,
    val emoji: String,
    val defaultSubject: String
)

object UserAdminMessagingHelper {
    val CATEGORIES = listOf(
        AdminTicketCategoryOption("GENERAL", "Question / Aide", "💬", "Question à l'équipe DogDate"),
        AdminTicketCategoryOption("BUG", "Bug technique", "🐛", "Signalement d'un bug sur DogDate"),
        AdminTicketCategoryOption("COMPTE_PRO", "Compte Pro / Certif", "💼", "Demande Compte Pro ou Certification"),
        AdminTicketCategoryOption("SIGNALEMENT", "Sécurité / Abus", "🚨", "Signalement sécurité à l'Administration"),
        AdminTicketCategoryOption("SUGGESTION", "Idée / Amélioration", "💡", "Suggestion d'amélioration DogDate"),
        AdminTicketCategoryOption("SPONSOR", "Partenariat / Sponsor", "🤝", "Demande de sponsoring sur DogDate")
    )

    fun statusDisplay(status: String, isProcessed: Boolean): Triple<String, Color, Color> {
        val resolved = status.ifBlank { if (isProcessed) "RESOLU" else "ENVOYE" }
        return when (resolved) {
            "REPONDU" -> Triple("💬 Réponse reçue", Color(0xFFE0F2F1), Color(0xFF00695C))
            "EN_COURS" -> Triple("🔎 En cours d'examen", Color(0xFFE3F2FD), Color(0xFF1565C0))
            "RESOLU" -> Triple("✅ Résolu", Color(0xFFE8F5E9), Color(0xFF2E7D32))
            else -> Triple("⏳ Envoyé à l'Admin", Color(0xFFFFF3E0), Color(0xFFE65100))
        }
    }

    fun categoryLabel(code: String): String = when (code) {
        "BUG" -> "🐛 Bug"
        "COMPTE_PRO" -> "💼 Pro / Certif"
        "CERTIFICATION" -> "🛡️ Certification"
        "SIGNALEMENT" -> "🚨 Sécurité"
        "SUGGESTION" -> "💡 Suggestion"
        "SPONSOR" -> "🤝 Sponsor"
        "BETA" -> "🧪 Bêta"
        else -> "💬 Support"
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserAdminMessagingDialog(
    userProfile: UserProfileData,
    currentUserId: String,
    initialTab: Int = 0, // 0 = Nouveau message, 1 = Mes échanges & Réponses
    initialCategory: String = "GENERAL",
    userLatitude: Double? = null,
    userLongitude: Double? = null,
    onMessageLoggedToChat: (subject: String, message: String) -> Unit = { _, _ -> },
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val effectiveLat = userLatitude ?: userProfile.latitude.takeIf { it != 0.0 }
    val effectiveLon = userLongitude ?: userProfile.longitude.takeIf { it != 0.0 }
    val detectedChannel = remember(userProfile.locality, effectiveLat, effectiveLon) {
        BackgroundEmailHelper.resolveSupportChannelForLocation(
            locality = userProfile.locality,
            latitude = effectiveLat,
            longitude = effectiveLon
        )
    }
    var manualSelectedChannel by remember(detectedChannel) {
        mutableStateOf(detectedChannel ?: BackgroundEmailHelper.FRANCE_CHANNEL)
    }
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var selectedPriority by remember { mutableStateOf("NORMALE") }
    var subject by remember {
        mutableStateOf(
            UserAdminMessagingHelper.CATEGORIES.find { it.code == initialCategory }?.defaultSubject
                ?: "Question à l'équipe DogDate"
        )
    }
    var messageBody by remember { mutableStateOf("") }
    var attachmentUri by remember { mutableStateOf<String?>(null) }
    var historyFilter by remember { mutableStateOf("ALL") } // ALL, PENDING, REPLIED

    val myEmail = remember(userProfile.email) { userProfile.email.trim() }
    var userTickets by remember {
        mutableStateOf(
            filterTicketsForUser(
                items = BackgroundEmailHelper.loadInboxItems(context),
                userId = currentUserId,
                userEmail = myEmail
            )
        )
    }

    // Écoute temps réel Firestore /support_requests strictement filtrée pour l'utilisateur connecté
    LaunchedEffect(currentUserId, myEmail) {
        try {
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val scopedUid = authUid?.takeIf { it.isNotBlank() } ?: currentUserId
            if (authUid.isNullOrBlank()) return@LaunchedEffect
            val databaseId = context.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            db.collection("support_requests")
                .whereEqualTo("senderUserId", scopedUid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        val cloudItems = snapshot.documents.mapNotNull { doc ->
                            try {
                                val type = doc.getString("requestType") ?: "SUPPORT"
                                val processed = doc.getBoolean("isProcessed") ?: false
                                AdminInboxItem(
                                    id = doc.getString("id") ?: doc.id,
                                    senderUserId = doc.getString("senderUserId") ?: "",
                                    senderEmail = doc.getString("senderEmail") ?: "",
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
                        val combined = (cloudItems + localItems)
                            .distinctBy { it.id }
                            .sortedByDescending { it.timestampMillis }
                        userTickets = filterTicketsForUser(combined, currentUserId, myEmail)
                    }
                }
        } catch (_: Exception) {}
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val saved = ImageStorageHelper.copyUriToInternalStorage(context, uri, prefix = "admin_msg_pj")
            attachmentUri = saved ?: uri.toString()
        }
    }

    val repliedCount = remember(userTickets) {
        userTickets.count { it.adminReply.isNotBlank() || it.ticketStatus == "REPONDU" }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 600.dp)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(26.dp))
                .testTag("user_admin_messaging_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // ==========================================
                // EN-TÊTE MESSAGERIE ADMINISTRATION
                // ==========================================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    DogTealSecondary.copy(alpha = 0.18f),
                                    DogCoralLight.copy(alpha = 0.25f)
                                )
                            )
                        )
                        .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = CircleShape,
                                color = DogTealSecondary.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.45f)),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("📩", fontSize = 21.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Messagerie Administration",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    lineHeight = 20.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (detectedChannel != null) {
                                        "${detectedChannel.label} : ${detectedChannel.email}"
                                    } else {
                                        "Général : ${BackgroundEmailHelper.DOGDATE_GENERAL_EMAIL} • Support : ${BackgroundEmailHelper.DOGDATE_TECH_SUPPORT_EMAIL} • Pro : ${BackgroundEmailHelper.DOGDATE_PRO_EMAIL} • Rennes : ${BackgroundEmailHelper.DOGDATE_RENNES_EMAIL} • France : ${BackgroundEmailHelper.DOGDATE_FRANCE_EMAIL}"
                                    },
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    color = DogTealDark,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_user_admin_messaging_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Fermer")
                        }
                    }
                }

                // ==========================================
                // ONGLETS : ÉCRIRE / MES DEMANDES
                // ==========================================
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedTab == 0) DogTealSecondary else MaterialTheme.colorScheme.surface,
                        border = if (selectedTab == 0) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedTab = 0 }
                            .testTag("user_admin_tab_compose")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "✉️ Nouveau message",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 0) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedTab == 1) DogCoralPrimary else MaterialTheme.colorScheme.surface,
                        border = if (selectedTab == 1) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedTab = 1 }
                            .testTag("user_admin_tab_history")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📋 Mes échanges (${userTickets.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 1) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            if (repliedCount > 0) {
                                Spacer(modifier = Modifier.width(5.dp))
                                Badge(
                                    containerColor = if (selectedTab == 1) Color.White else DogTealSecondary,
                                    contentColor = if (selectedTab == 1) DogCoralPrimary else Color.White
                                ) {
                                    Text(repliedCount.toString(), fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                if (selectedTab == 0) {
                    // ==========================================
                    // ONGLET 1 : RÉDACTION STRUCTURÉE UTILISATEUR -> ADMIN
                    // ==========================================
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OfficialEmailsDirectoryList(
                            title = "À quelle adresse écrire ?",
                            includeNoReply = false
                        )

                        Text("1. Motif de votre message", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            UserAdminMessagingHelper.CATEGORIES.forEach { cat ->
                                val isSel = selectedCategory == cat.code
                                FilterChip(
                                    selected = isSel,
                                    onClick = {
                                        selectedCategory = cat.code
                                        subject = cat.defaultSubject
                                    },
                                    label = { Text("${cat.emoji} ${cat.label}", fontSize = 11.5.sp) }
                                )
                            }
                        }

                        Text("2. Niveau d'urgence", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = selectedPriority == "NORMALE",
                                onClick = { selectedPriority = "NORMALE" },
                                label = { Text("🟢 Normale", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = selectedPriority == "URGENTE",
                                onClick = { selectedPriority = "URGENTE" },
                                label = { Text("🔴 Urgente (Sécurité / Blocage)", fontSize = 12.sp) },
                                modifier = Modifier.weight(1.4f)
                            )
                        }

                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it },
                            label = { Text("Objet du message") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("user_admin_subject_input")
                        )

                        OutlinedTextField(
                            value = messageBody,
                            onValueChange = { messageBody = it },
                            label = { Text("Expliquez votre demande en détail") },
                            placeholder = {
                                Text(
                                    "Décrivez votre question, l'écran concerné ou votre suggestion pour l'équipe DogDate...",
                                    fontSize = 12.sp
                                )
                            },
                            minLines = 4,
                            maxLines = 7,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("user_admin_message_input")
                        )

                        // Pièce jointe photo / capture
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("user_admin_pick_photo_button")
                            ) {
                                Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (attachmentUri == null) "Joindre photo / capture" else "Changer la photo",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (attachmentUri != null) {
                                IconButton(
                                    onClick = { attachmentUri = null },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Retirer photo", tint = PassRed)
                                }
                            }
                        }

                        if (attachmentUri != null) {
                            AsyncImage(
                                model = attachmentUri,
                                contentDescription = "Aperçu pièce jointe",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }

                        if (detectedChannel == null) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Secteur destinataire :",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    BackgroundEmailHelper.ALL_SUPPORT_CHANNELS.forEach { channel ->
                                        val isSelected = manualSelectedChannel.email == channel.email
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { manualSelectedChannel = channel },
                                            label = {
                                                Text(
                                                    text = "${channel.label} (${channel.email})",
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            modifier = Modifier.testTag("support_channel_chip_${if (channel.isRennesLocal) "rennes" else "france"}")
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val activeRecipient = detectedChannel ?: manualSelectedChannel
                            Text(
                                text = if (detectedChannel != null) {
                                    "ℹ️ Votre message est envoyé simultanément à la Console Superviseur et transmis à ${activeRecipient.label} (${activeRecipient.email}) selon votre position."
                                } else {
                                    "ℹ️ Votre message est envoyé à la Console Superviseur et transmis à ${activeRecipient.label} (${activeRecipient.email})."
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp),
                                lineHeight = 15.sp
                            )
                        }

                        Button(
                            onClick = {
                                if (messageBody.isBlank()) {
                                    Toast.makeText(context, "Merci de saisir un message avant l'envoi.", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                val fullName = "${userProfile.firstName} ${userProfile.lastName}"
                                    .trim()
                                    .ifBlank { "Utilisateur Dogdate" }
                                val activeRecipient = detectedChannel ?: manualSelectedChannel
                                val effectiveEmail = userProfile.email.takeIf { it.contains("@") }
                                    ?: activeRecipient.email
                                val resolvedSubject = subject.trim().ifBlank { "Message Support Dogdate" }
                                val cleanBody = messageBody.trim()

                                BackgroundEmailHelper.sendHumanVerificationRequest(
                                    context = context,
                                    userName = fullName,
                                    userEmail = effectiveEmail,
                                    dogName = userProfile.dogName,
                                    senderUserId = currentUserId,
                                    requestType = "MESSAGE_SUPPORT",
                                    subject = resolvedSubject,
                                    messageDetails = cleanBody,
                                    photoUri = attachmentUri,
                                    showFeedbackToast = true,
                                    category = selectedCategory,
                                    priority = selectedPriority,
                                    locality = userProfile.locality,
                                    latitude = effectiveLat,
                                    longitude = effectiveLon,
                                    targetRecipientEmail = activeRecipient.email,
                                    onLogged = { newItem ->
                                        userTickets = (listOf(newItem) + userTickets).distinctBy { it.id }
                                    }
                                )
                                onMessageLoggedToChat(resolvedSubject, cleanBody)
                                messageBody = ""
                                attachmentUri = null
                                selectedTab = 1
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("user_admin_submit_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Envoyer à l'Administration", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        }
                    }
                } else {
                    // ==========================================
                    // ONGLET 2 : SUIVI DES DEMANDES & RÉPONSES ADMIN
                    // ==========================================
                    val sdf = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE) }
                    var expandedReplyTicketId by remember { mutableStateOf<String?>(null) }
                    var followUpReplyText by remember { mutableStateOf("") }
                    val displayedTickets = remember(userTickets, historyFilter) {
                        when (historyFilter) {
                            "PENDING" -> userTickets.filter { !it.isProcessed && it.adminReply.isBlank() }
                            "REPLIED" -> userTickets.filter { it.adminReply.isNotBlank() || it.isProcessed }
                            else -> userTickets
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = historyFilter == "ALL",
                                    onClick = { historyFilter = "ALL" },
                                    label = { Text("Tous (${userTickets.size})", fontSize = 11.5.sp) }
                                )
                            }
                            item {
                                val pendingCount = userTickets.count { !it.isProcessed && it.adminReply.isBlank() }
                                FilterChip(
                                    selected = historyFilter == "PENDING",
                                    onClick = { historyFilter = "PENDING" },
                                    label = { Text("⏳ En attente ($pendingCount)", fontSize = 11.5.sp) }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = historyFilter == "REPLIED",
                                    onClick = { historyFilter = "REPLIED" },
                                    label = { Text("💬 Répondus / Traités ($repliedCount)", fontSize = 11.5.sp) }
                                )
                            }
                        }

                        if (displayedTickets.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("📬", fontSize = 42.sp)
                                    Text(
                                        text = "Aucun message envoyé pour le moment",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Vos demandes au support, questions et retours Bêta apparaîtront ici avec leur statut et les réponses de l'équipe.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(
                                        onClick = { selectedTab = 0 },
                                        colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Écrire à l'Administration", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(displayedTickets, key = { it.id }) { ticket ->
                                    val (statusText, statusBg, statusFg) = UserAdminMessagingHelper.statusDisplay(
                                        ticket.ticketStatus,
                                        ticket.isProcessed
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (ticket.adminReply.isNotBlank()) DogTealSecondary.copy(alpha = 0.55f)
                                            else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier.fillMaxWidth()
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
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(shape = RoundedCornerShape(6.dp), color = statusBg) {
                                                        Text(
                                                            text = statusText,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = statusFg,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = MaterialTheme.colorScheme.surfaceVariant
                                                    ) {
                                                        Text(
                                                            text = UserAdminMessagingHelper.categoryLabel(ticket.category),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                    if (ticket.priority == "URGENTE") {
                                                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFFEBEE)) {
                                                            Text(
                                                                text = "🔴 URGENT",
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = PassRed,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = sdf.format(Date(ticket.timestampMillis)),
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            Text(
                                                text = ticket.subject,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp
                                            )
                                            Text(
                                                text = ticket.message,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                lineHeight = 16.sp
                                            )

                                            if (ticket.threadMessages.isNotEmpty()) {
                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    ticket.threadMessages.forEach { threadMsg ->
                                                        val isAdminMsg = threadMsg.senderRole == "ADMIN"
                                                        Surface(
                                                            shape = RoundedCornerShape(12.dp),
                                                            color = if (isAdminMsg) DogTealContainer.copy(alpha = 0.6f)
                                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                            border = BorderStroke(
                                                                1.dp,
                                                                if (isAdminMsg) DogTealSecondary.copy(alpha = 0.45f)
                                                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                                            ),
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            Column(
                                                                modifier = Modifier.padding(10.dp),
                                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier.fillMaxWidth(),
                                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                                ) {
                                                                    Text(
                                                                        text = if (isAdminMsg) "⚡ ${threadMsg.senderName.ifBlank { "Équipe DogDate" }}" else "👤 ${threadMsg.senderName.ifBlank { "Vous" }}",
                                                                        fontSize = 11.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = if (isAdminMsg) DogTealDark else MaterialTheme.colorScheme.onSurface
                                                                    )
                                                                    Text(
                                                                        text = sdf.format(Date(threadMsg.timestampMillis)),
                                                                        fontSize = 10.sp,
                                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                    )
                                                                }
                                                                Text(
                                                                    text = threadMsg.text,
                                                                    fontSize = 12.sp,
                                                                    color = MaterialTheme.colorScheme.onSurface,
                                                                    lineHeight = 16.sp
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            } else if (ticket.adminReply.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = DogTealContainer.copy(alpha = 0.55f),
                                                    border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.4f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(10.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Text(
                                                                text = "⚡ Réponse Équipe DogDate",
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Black,
                                                                color = DogTealDark
                                                            )
                                                            if (ticket.adminRepliedAtMillis > 0L) {
                                                                Text(
                                                                    text = sdf.format(Date(ticket.adminRepliedAtMillis)),
                                                                    fontSize = 10.sp,
                                                                    color = DogTealDark
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = ticket.adminReply,
                                                            fontSize = 12.sp,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            lineHeight = 16.sp
                                                        )
                                                    }
                                                }
                                            }

                                            if (expandedReplyTicketId == ticket.id) {
                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    OutlinedTextField(
                                                        value = followUpReplyText,
                                                        onValueChange = { followUpReplyText = it },
                                                        label = { Text("Votre réponse dans ce ticket", fontSize = 11.sp) },
                                                        minLines = 2,
                                                        maxLines = 4,
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("user_ticket_followup_input_${ticket.id}")
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        OutlinedButton(
                                                            onClick = {
                                                                expandedReplyTicketId = null
                                                                followUpReplyText = ""
                                                            },
                                                            shape = RoundedCornerShape(10.dp),
                                                            modifier = Modifier
                                                                .weight(0.4f)
                                                                .heightIn(min = 44.dp)
                                                        ) {
                                                            Text("Annuler", fontSize = 11.sp)
                                                        }
                                                        Button(
                                                            onClick = {
                                                                val cleanReply = followUpReplyText.trim()
                                                                if (cleanReply.isBlank()) {
                                                                    Toast.makeText(context, "Saisissez un message avant d'envoyer.", Toast.LENGTH_SHORT).show()
                                                                    return@Button
                                                                }
                                                                val fullName = "${userProfile.firstName} ${userProfile.lastName}"
                                                                    .trim()
                                                                    .ifBlank { "Utilisateur DogDate" }
                                                                val effectiveEmail = userProfile.email.takeIf { it.contains("@") }
                                                                    ?: BackgroundEmailHelper.ADMIN_GMAIL_ACCOUNT
                                                                BackgroundEmailHelper.appendThreadReplyToTicket(
                                                                    context = context,
                                                                    itemId = ticket.id,
                                                                    senderRole = "USER",
                                                                    senderName = fullName,
                                                                    senderEmail = effectiveEmail,
                                                                    messageText = cleanReply,
                                                                    subjectForEmail = ticket.subject,
                                                                    existingThread = ticket.threadMessages
                                                                ) {
                                                                    userTickets = filterTicketsForUser(
                                                                        items = BackgroundEmailHelper.loadInboxItems(context),
                                                                        userId = currentUserId,
                                                                        userEmail = myEmail
                                                                    )
                                                                }
                                                                onMessageLoggedToChat("Relance : ${ticket.subject}", cleanReply)
                                                                followUpReplyText = ""
                                                                expandedReplyTicketId = null
                                                                Toast.makeText(context, "Réponse ajoutée au ticket ✅", Toast.LENGTH_SHORT).show()
                                                            },
                                                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                                            shape = RoundedCornerShape(10.dp),
                                                            modifier = Modifier
                                                                .weight(0.6f)
                                                                .heightIn(min = 44.dp)
                                                                .testTag("user_ticket_followup_send_${ticket.id}")
                                                        ) {
                                                            Text("Envoyer dans le fil", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                            } else {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.End
                                                ) {
                                                    TextButton(
                                                        onClick = {
                                                            expandedReplyTicketId = ticket.id
                                                            followUpReplyText = ""
                                                        },
                                                        modifier = Modifier
                                                            .heightIn(min = 40.dp)
                                                            .testTag("user_ticket_reply_button_${ticket.id}")
                                                    ) {
                                                        Icon(Icons.Default.Reply, contentDescription = null, modifier = Modifier.size(15.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Répondre dans ce fil", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
    }
}

private fun filterTicketsForUser(
    items: List<AdminInboxItem>,
    userId: String,
    userEmail: String
): List<AdminInboxItem> {
    return items.filter { item ->
        val matchesUid = userId.isNotBlank() && item.senderUserId == userId
        val matchesEmail = userEmail.isNotBlank() && item.senderEmail.equals(userEmail, ignoreCase = true)
        matchesUid || matchesEmail
    }
}
