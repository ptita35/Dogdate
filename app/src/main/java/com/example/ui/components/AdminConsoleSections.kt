package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AdminInboxItem
import com.example.model.DatingProfile
import com.example.model.DogWalkCheckIn
import com.example.model.LostDogAlert
import com.example.model.ModerationReport
import com.example.ui.theme.*
import com.example.utils.BackgroundEmailHelper
import java.text.SimpleDateFormat
import java.util.*

data class BetaFeedbackSummaryStats(
    val totalCount: Int,
    val averageRating: Double,
    val averageNps: Double
)

object AdminConsoleAnalytics {
    private val ratingRegex = Regex("""(\d)/5""")
    private val npsRegex = Regex("""NPS\s+(\d{1,2})/10""")

    fun computeBetaStats(inboxItems: List<AdminInboxItem>): BetaFeedbackSummaryStats {
        val betaItems = inboxItems.filter {
            it.requestType == "QUESTIONNAIRE_BETA" || it.category == "BETA"
        }
        if (betaItems.isEmpty()) {
            return BetaFeedbackSummaryStats(totalCount = 0, averageRating = 0.0, averageNps = 0.0)
        }
        val ratings = betaItems.mapNotNull { item ->
            val src = "${item.subject} ${item.message}"
            ratingRegex.find(src)?.groupValues?.getOrNull(1)?.toIntOrNull()?.takeIf { it in 1..5 }
        }
        val npsScores = betaItems.mapNotNull { item ->
            val src = "${item.subject} ${item.message}"
            npsRegex.find(src)?.groupValues?.getOrNull(1)?.toIntOrNull()?.takeIf { it in 0..10 }
        }
        return BetaFeedbackSummaryStats(
            totalCount = betaItems.size,
            averageRating = if (ratings.isNotEmpty()) ratings.average() else 0.0,
            averageNps = if (npsScores.isNotEmpty()) npsScores.average() else 0.0
        )
    }

    fun filterInboxItems(
        items: List<AdminInboxItem>,
        searchQuery: String,
        filterKey: String
    ): List<AdminInboxItem> {
        val q = searchQuery.trim()
        return items.filter { item ->
            val matchesFilter = when (filterKey) {
                "UNPROCESSED" -> !item.isProcessed
                "URGENT" -> item.priority == "URGENTE" && !item.isProcessed
                "MESSAGES" -> item.requestType == "MESSAGE_SUPPORT" || item.requestType == "SUPPORT" || item.requestType == "ASSISTANCE_HUMAINE"
                "BETA" -> item.requestType == "QUESTIONNAIRE_BETA" || item.category == "BETA"
                "CERTIFS" -> item.requestType.contains("CERTIF", ignoreCase = true)
                "PROCESSED" -> item.isProcessed
                else -> true
            }
            if (!matchesFilter) return@filter false
            if (q.isBlank()) return@filter true
            item.userName.contains(q, ignoreCase = true) ||
                item.senderEmail.contains(q, ignoreCase = true) ||
                item.subject.contains(q, ignoreCase = true) ||
                item.message.contains(q, ignoreCase = true) ||
                item.dogName.contains(q, ignoreCase = true)
        }
    }
}

@Composable
fun AdminOverviewTabContent(
    profiles: List<DatingProfile>,
    inboxItems: List<AdminInboxItem>,
    reports: List<ModerationReport>,
    liveCheckIns: List<DogWalkCheckIn>,
    lostDogAlerts: List<LostDogAlert>,
    onNavigateToTab: (AdminTab) -> Unit,
    onNavigateToInboxFilter: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pendingCertifs = remember(profiles, inboxItems) {
        val profCount = profiles.count {
            it.human.certificationStatus == "PENDING_VERIFICATION" ||
                ((!it.human.certificationPhotoUri.isNullOrBlank() || !it.human.certificationPhotoBase64.isNullOrBlank()) && !it.human.isCertifiedMaster)
        }
        val inboxCount = inboxItems.count { !it.isProcessed && it.requestType.contains("CERTIF", ignoreCase = true) }
        maxOf(profCount, inboxCount)
    }
    val openTickets = remember(inboxItems) { inboxItems.count { !it.isProcessed } }
    val urgentTickets = remember(inboxItems) { inboxItems.count { !it.isProcessed && it.priority == "URGENTE" } }
    val openReports = remember(reports) { reports.count { it.status == "PENDING" || it.status.isBlank() } }
    val activeLostDogs = remember(lostDogAlerts) { lostDogAlerts.count { !it.isFound } }
    val betaStats = remember(inboxItems) { AdminConsoleAnalytics.computeBetaStats(inboxItems) }
    val proCount = remember(profiles) { profiles.count { it.human.isProAccount } }
    val certifiedCount = remember(profiles) { profiles.count { it.human.isCertifiedMaster } }
    val surveillanceCount = remember(profiles) { profiles.count { it.human.isUnderSurveillance } }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Bannière Pilotage
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1E293B), Color(0xFF0F766E))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "📊 Centre de Pilotage DogDate",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Supervisez en temps réel les messages utilisateurs, certifications, signalements, alertes SOS et retours de la période Bêta.",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        // Grille KPI 2x2
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminStatCard(
                    emoji = "📩",
                    value = openTickets.toString(),
                    label = "Tickets à traiter",
                    subtitle = if (urgentTickets > 0) "dont $urgentTickets urgent(s)" else "${inboxItems.size} reçus au total",
                    accentColor = if (urgentTickets > 0) PassRed else DogCoralPrimary,
                    onClick = { onNavigateToInboxFilter("UNPROCESSED") },
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    emoji = "🛡️",
                    value = pendingCertifs.toString(),
                    label = "Certifs en attente",
                    subtitle = "$certifiedCount certifiés actifs",
                    accentColor = Color(0xFFE65100),
                    onClick = { onNavigateToTab(AdminTab.CERTIFICATIONS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminStatCard(
                    emoji = "👥",
                    value = profiles.size.toString(),
                    label = "Membres inscrits",
                    subtitle = "$proCount Compte(s) Pro",
                    accentColor = DogTealSecondary,
                    onClick = { onNavigateToTab(AdminTab.USERS) },
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    emoji = "🚨",
                    value = (openReports + activeLostDogs + surveillanceCount).toString(),
                    label = "Alertes & Modération",
                    subtitle = "$activeLostDogs SOS · $openReports sign. · $surveillanceCount surveillé(s)",
                    accentColor = PassRed,
                    onClick = { onNavigateToTab(AdminTab.REPORTS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Synthèse Bêta Testeur
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DogAmberLight.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, DogAmberDark.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onNavigateToInboxFilter("BETA") }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🧪 Synthèse Période de Test Bêta",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.5.sp,
                            color = DogAmberDark
                        )
                        Text(
                            text = "Voir les retours →",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DogAmberDark
                        )
                    }
                    if (betaStats.totalCount == 0) {
                        Text(
                            text = "Aucun questionnaire Bêta reçu pour le moment. Les réponses envoyées depuis l'app apparaîtront ici avec leur note moyenne.",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BetaMetricMiniPill(
                                label = "Questionnaires",
                                value = "${betaStats.totalCount}",
                                modifier = Modifier.weight(1f)
                            )
                            BetaMetricMiniPill(
                                label = "Note moyenne",
                                value = if (betaStats.averageRating > 0) "${String.format(Locale.FRANCE, "%.1f", betaStats.averageRating)}/5 ★" else "—",
                                modifier = Modifier.weight(1f)
                            )
                            BetaMetricMiniPill(
                                label = "NPS moyen",
                                value = if (betaStats.averageNps > 0) "${String.format(Locale.FRANCE, "%.1f", betaStats.averageNps)}/10" else "—",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Actions rapides superviseur
        item {
            Text(
                text = "RACCOURCIS SUPERVISEUR",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onNavigateToTab(AdminTab.ANNOUNCEMENTS) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text("📢 Diffuser annonce", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onNavigateToTab(AdminTab.PARK_CHECKINS) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text("🌳 Live (${liveCheckIns.size})", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(
    emoji: String,
    value: String,
    label: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.35f)),
        tonalElevation = 2.dp,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(emoji, fontSize = 20.sp)
                Text(value, fontSize = 22.sp, fontWeight = FontWeight.Black, color = accentColor)
            }
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun BetaMetricMiniPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.Black, fontSize = 13.sp, color = DogAmberDark)
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AdminInboxTicketCard(
    item: AdminInboxItem,
    adminEmail: String,
    resendingItemId: String?,
    onResendGmail: (AdminInboxItem) -> Unit,
    onReplyDirectInApp: (item: AdminInboxItem, replyText: String) -> Unit,
    onUpdateStatus: (item: AdminInboxItem, newStatus: String, processed: Boolean) -> Unit,
    onMonitorAuthor: ((AdminInboxItem) -> Unit)? = null,
    onOpenModerationForAuthor: ((AdminInboxItem) -> Unit)? = null,
    photoPreview: @Composable (photoUri: String?, photoBase64: String?) -> Unit
) {
    val context = LocalContext.current
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE) }
    var isReplyBoxExpanded by remember(item.id) { mutableStateOf(false) }
    var replyText by remember(item.id) { mutableStateOf("") }

    val isDelivered = item.deliveryChannel == "GMAIL_API"
    val deliveryLabel = when (item.deliveryChannel) {
        "GMAIL_API" -> "📧 Gmail API OK"
        "AWAITING_GMAIL_CONSENT" -> "🔑 OAuth Gmail"
        "PENDING" -> "⏳ Envoi..."
        else -> "⚠️ Cloud Firestore"
    }
    val (ticketLabel, ticketBg, ticketFg) = UserAdminMessagingHelper.statusDisplay(
        item.ticketStatus,
        item.isProcessed
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.5.dp,
            when {
                item.priority == "URGENTE" && !item.isProcessed -> PassRed.copy(alpha = 0.75f)
                !item.isProcessed -> DogCoralPrimary.copy(alpha = 0.7f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_inbox_ticket_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.subject,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = sdf.format(Date(item.timestampMillis)),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Badges statut + catégorie + urgence + Gmail API
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    Surface(shape = RoundedCornerShape(6.dp), color = ticketBg) {
                        Text(
                            text = ticketLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ticketFg,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                item {
                    Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text(
                            text = UserAdminMessagingHelper.categoryLabel(item.category),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                if (item.priority == "URGENTE") {
                    item {
                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFFEBEE)) {
                            Text(
                                text = "🔴 URGENT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PassRed,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                if (item.requestType == "QUESTIONNAIRE_BETA") {
                    item {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFFFF3E0),
                            border = BorderStroke(1.dp, Color(0xFFE65100).copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "🧪 Retour Bêta",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFE65100),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isDelivered) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    ) {
                        Text(
                            text = deliveryLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDelivered) Color(0xFF1B5E20) else Color(0xFFC62828),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (!isDelivered && item.deliveryError.isNotBlank()) {
                Text(
                    text = "Détail Gmail API : ${item.deliveryError}",
                    fontSize = 10.sp,
                    color = Color(0xFFC62828)
                )
            }

            Text(
                text = "De : ${item.userName}${if (item.dogName.isNotBlank()) " & ${item.dogName}" else ""} (${item.senderEmail}) → ${item.recipientEmail.ifBlank { BackgroundEmailHelper.DOGDATE_SUPPORT_EMAIL }}",
                fontSize = 11.sp,
                color = DogCoralPrimary,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = item.message,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (!item.photoBase64.isNullOrBlank() || !item.photoUri.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DogTealSecondary.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "📎 Pièce jointe photo incluse",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = DogTealSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                photoPreview(item.photoUri, item.photoBase64)
            }

            // Fil de discussion complet ou réponse admin simple
            if (item.threadMessages.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item.threadMessages.forEach { threadMsg ->
                        val isAdminMsg = threadMsg.senderRole == "ADMIN"
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isAdminMsg) DogTealContainer.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                if (isAdminMsg) DogTealSecondary.copy(alpha = 0.4f)
                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isAdminMsg) "⚡ ${threadMsg.senderName.ifBlank { adminEmail }}" else "👤 ${threadMsg.senderName}",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isAdminMsg) DogTealDark else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = sdf.format(Date(threadMsg.timestampMillis)),
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(threadMsg.text, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            } else if (item.adminReply.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DogTealContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "💬 Réponse envoyée (${item.adminRepliedBy.ifBlank { adminEmail }})",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DogTealDark
                        )
                        Text(item.adminReply, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            // Zone de réponse directe intégrée dans la carte (sans modèles automatiques)
            if (isReplyBoxExpanded) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                        OutlinedTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            label = { Text("Réponse directe à ${item.userName}", fontSize = 11.sp) },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_inline_reply_input_${item.id}")
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { isReplyBoxExpanded = false },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(0.4f)
                                    .heightIn(min = 44.dp)
                            ) {
                                Text("Annuler", fontSize = 11.sp)
                            }
                            Button(
                                onClick = {
                                    if (replyText.isBlank()) {
                                        Toast.makeText(context, "Écrivez une réponse avant d'envoyer", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    onReplyDirectInApp(item, replyText.trim())
                                    replyText = ""
                                    isReplyBoxExpanded = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(0.6f)
                                    .heightIn(min = 44.dp)
                                    .testTag("admin_inline_reply_send_${item.id}")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Envoyer dans l'app 🚀", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (!isDelivered) {
                OutlinedButton(
                    onClick = { onResendGmail(item) },
                    enabled = resendingItemId != item.id,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .testTag("resend_gmail_button_${item.id}")
                ) {
                    Text(
                        text = if (resendingItemId == item.id) "Envoi via Gmail API..." else "📤 Renvoyer via l'API Gmail (${BackgroundEmailHelper.DOGDATE_SUPPORT_EMAIL})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        BackgroundEmailHelper.replyViaEmail(
                            context = context,
                            toEmail = item.senderEmail,
                            subject = item.subject,
                            defaultBody = "Bonjour ${item.userName},\n\nSuite à votre message sur DogDate..."
                        )
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Mail, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("E-mail", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { isReplyBoxExpanded = !isReplyBoxExpanded },
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 44.dp)
                        .testTag("admin_toggle_reply_button_${item.id}"),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Reply, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isReplyBoxExpanded) "Masquer réponse" else "Répondre ici 💬", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Changement rapide de statut & actions superviseur sur l'auteur
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (item.senderUserId.isNotBlank() && onMonitorAuthor != null) {
                        TextButton(
                            onClick = { onMonitorAuthor(item) },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("👁️ Surveiller", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB71C1C))
                        }
                    }
                    if (onOpenModerationForAuthor != null) {
                        TextButton(
                            onClick = { onOpenModerationForAuthor(item) },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("🚨 Modération", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (item.ticketStatus != "EN_COURS" && !item.isProcessed) {
                        TextButton(
                            onClick = { onUpdateStatus(item, "EN_COURS", false) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("🔎 En cours", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                        }
                    }
                    if (item.ticketStatus != "RESOLU") {
                        TextButton(
                            onClick = { onUpdateStatus(item, "RESOLU", true) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("✅ Marquer résolu", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        }
                    }
                }
            }
        }
    }
}
