package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import kotlinx.coroutines.launch
import com.example.model.AdminInboxItem
import com.example.model.DatingProfile
import com.example.model.DogWalkCheckIn
import com.example.model.LostDogAlert
import com.example.model.ModerationReport
import com.example.model.SponsorAd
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
                "GMAIL_ERROR" -> item.deliveryChannel != "GMAIL_API"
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
    sponsorAds: List<SponsorAd> = emptyList(),
    onNavigateToTab: (AdminTab) -> Unit,
    onNavigateToInboxFilter: (String) -> Unit,
    onCleanupDemoProfiles: () -> Unit = {},
    onCopySummaryReport: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val pendingCertifs = remember(profiles, inboxItems) {
        val profCount = profiles.count { com.example.model.AdminAccountHelper.isPendingCertification(it.human) }
        val inboxCount = inboxItems.count { !it.isProcessed && it.requestType.contains("CERTIF", ignoreCase = true) }
        maxOf(profCount, inboxCount)
    }
    val openTickets = remember(inboxItems) { inboxItems.count { !it.isProcessed } }
    val urgentTickets = remember(inboxItems) { inboxItems.count { !it.isProcessed && it.priority == "URGENTE" } }
    val openReports = remember(reports) { reports.count { it.status == "PENDING" || it.status.isBlank() } }
    val activeLostDogs = remember(lostDogAlerts) { lostDogAlerts.count { !it.isFound } }
    val betaStats = remember(inboxItems) { AdminConsoleAnalytics.computeBetaStats(inboxItems) }
    val proCount = remember(profiles) { profiles.count { it.human.isProAccount } }
    val premiumCount = remember(profiles) { profiles.count { it.human.isPremium } }
    val proSubCount = remember(profiles) { profiles.count { it.human.isProSubscribed } }
    val activeSponsorsCount = remember(sponsorAds) { sponsorAds.count { it.isActive } }
    val certifiedCount = remember(profiles) { profiles.count { it.human.isCertifiedMaster } }
    val surveillanceCount = remember(profiles) { profiles.count { it.human.isUnderSurveillance } }
    val petlessCount = remember(profiles) { profiles.count { !it.human.hasPet } }
    val processedTickets = remember(inboxItems) { inboxItems.count { it.isProcessed } }
    val gmailDeliveredCount = remember(inboxItems) { inboxItems.count { it.deliveryChannel == "GMAIL_API" } }
    val gmailErrorCount = remember(inboxItems) { inboxItems.count { it.deliveryChannel != "GMAIL_API" } }
    val resolutionRate = if (inboxItems.isNotEmpty()) (processedTickets.toFloat() / inboxItems.size.toFloat()).coerceIn(0f, 1f) else 1f
    val gmailRate = if (inboxItems.isNotEmpty()) (gmailDeliveredCount.toFloat() / inboxItems.size.toFloat()).coerceIn(0f, 1f) else 1f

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
                                listOf(Color(0xFF0F172A), Color(0xFF0F766E))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "📊 Centre de Pilotage DogDate",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Supervisez en temps réel les messages utilisateurs, certifications, signalements, alertes SOS et retours de la période Bêta.",
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.88f),
                            lineHeight = 16.sp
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
                    subtitle = "$proCount Pros ($proSubCount Pro+) · $premiumCount Premium",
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

        // Santé Support & Répartition Communauté
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "📈 Santé Plateforme & Support",
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Résolution Support ($processedTickets/${inboxItems.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text("${(resolutionRate * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DogTealDark)
                        }
                        LinearProgressIndicator(
                            progress = { resolutionRate },
                            color = DogTealSecondary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Livraison Gmail API ($gmailDeliveredCount/${inboxItems.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text("${(gmailRate * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                        }
                        LinearProgressIndicator(
                            progress = { gmailRate },
                            color = Color(0xFF1565C0),
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                    val isDark = isSystemInDarkTheme()
                    if (gmailErrorCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isDark) Color(0xFF451218) else Color(0xFFFFEBEE),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onNavigateToInboxFilter("GMAIL_ERROR") }
                        ) {
                            Text(
                                text = "⚠️ $gmailErrorCount ticket(s) en attente d'envoi Gmail API — Voir maintenant →",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFC62828),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                    Text(
                        text = "🧹 Hygiène boîte support : les messages traités datant de plus de 7 jours sont purgés automatiquement.",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // File d'actions prioritaires (uniquement s'il y a des éléments à traiter)
        if (urgentTickets > 0 || pendingCertifs > 0 || openReports > 0 || activeLostDogs > 0) {
            item {
                val isDark = isSystemInDarkTheme()
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) Color(0xFF332609) else Color(0xFFFFF8E1),
                    border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "⚡ FILE D'ACTIONS PRIORITAIRES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
                        )
                        if (urgentTickets > 0) {
                            PriorityActionRow(
                                emoji = "🔴",
                                text = "$urgentTickets ticket(s) support urgent(s) non traité(s)",
                                onClick = { onNavigateToInboxFilter("URGENT") }
                            )
                        }
                        if (pendingCertifs > 0) {
                            PriorityActionRow(
                                emoji = "🛡️",
                                text = "$pendingCertifs demande(s) de certification à valider",
                                onClick = { onNavigateToTab(AdminTab.CERTIFICATIONS) }
                            )
                        }
                        if (openReports > 0 || activeLostDogs > 0) {
                            PriorityActionRow(
                                emoji = "🚨",
                                text = "$openReports signalement(s) & $activeLostDogs alerte(s) SOS active(s)",
                                onClick = { onNavigateToTab(AdminTab.REPORTS) }
                            )
                        }
                    }
                }
            }
        }

        // Synthèse Bêta Testeur
        item {
            val isDark = isSystemInDarkTheme()
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isDark) Color(0xFF2D220B) else DogAmberLight.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, DogAmberDark.copy(alpha = 0.5f)),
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
                            color = if (isDark) Color(0xFFFBBF24) else DogAmberDark
                        )
                        Text(
                            text = "Voir les retours →",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFFBBF24) else DogAmberDark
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

        // Actions rapides superviseur & maintenance
        item {
            Text(
                text = "OUTILS & RACCOURCIS SUPERVISEUR",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onNavigateToTab(AdminTab.ANNOUNCEMENTS) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("📢 Annonce", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onNavigateToTab(AdminTab.SPONSORS) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_overview_sponsors_button")
                    ) {
                        Text("🏷️ Sponsors ($activeSponsorsCount)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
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
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onCleanupDemoProfiles,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_cleanup_demo_button")
                    ) {
                        Text("🧹 Nettoyer profils test", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val summary = buildString {
                                appendLine("=== Rapport Superviseur DogDate France ===")
                                appendLine("Membres inscrits : ${profiles.size} (Certifiés : $certifiedCount, Pros : $proCount dont $proSubCount Pro+, Premium : $premiumCount, Sans animal : $petlessCount, Surveillés : $surveillanceCount)")
                                appendLine("Sponsors actifs : $activeSponsorsCount / ${sponsorAds.size}")
                                appendLine("Support : $openTickets à traiter / ${inboxItems.size} total (Urgents : $urgentTickets, Gmail OK : $gmailDeliveredCount)")
                                appendLine("Modération : $openReports signalement(s) en attente · $activeLostDogs alerte(s) SOS active(s)")
                                appendLine("En balade en direct : ${liveCheckIns.size}")
                                if (betaStats.totalCount > 0) {
                                    appendLine("Bêta : ${betaStats.totalCount} retours · Note moy. ${String.format(Locale.FRANCE, "%.1f", betaStats.averageRating)}/5 · NPS moy. ${String.format(Locale.FRANCE, "%.1f", betaStats.averageNps)}/10")
                                }
                            }
                            onCopySummaryReport(summary)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_copy_summary_button")
                    ) {
                        Text("📋 Copier rapport", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = { onNavigateToTab(AdminTab.SETTINGS) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("admin_overview_settings_button")
                ) {
                    Text("⚙️ Paramètres console & API Gmail", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PriorityActionRow(
    emoji: String,
    text: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(emoji, fontSize = 14.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            }
            Text("Ouvrir →", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DogCoralPrimary)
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
            Text(label, fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 10.sp, lineHeight = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminInboxTicketCard(
    item: AdminInboxItem,
    adminEmail: String,
    resendingItemId: String?,
    onResendGmail: (AdminInboxItem) -> Unit,
    onReplyDirectInApp: (item: AdminInboxItem, replyText: String) -> Unit,
    onUpdateStatus: (item: AdminInboxItem, newStatus: String, processed: Boolean) -> Unit,
    onDeleteItem: (AdminInboxItem) -> Unit = {},
    onMonitorAuthor: ((AdminInboxItem) -> Unit)? = null,
    onOpenModerationForAuthor: ((AdminInboxItem) -> Unit)? = null,
    onSuggestAiReply: (suspend (AdminInboxItem, String) -> Result<String>)? = null,
    photoPreview: @Composable (photoUri: String?, photoBase64: String?) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE) }
    var isReplyBoxExpanded by remember(item.id) { mutableStateOf(false) }
    var replyText by remember(item.id) { mutableStateOf("") }
    var aiReplyHint by remember(item.id) { mutableStateOf("") }
    var isGeneratingAiReply by remember(item.id) { mutableStateOf(false) }
    var aiReplyError by remember(item.id) { mutableStateOf<String?>(null) }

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
                        Surface(shape = RoundedCornerShape(6.dp), color = if (isDark) Color(0xFF451218) else Color(0xFFFFEBEE)) {
                            Text(
                                text = "🔴 URGENT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDark) Color(0xFFFCA5A5) else PassRed,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                if (item.requestType == "QUESTIONNAIRE_BETA") {
                    item {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isDark) Color(0xFF33210A) else Color(0xFFFFF3E0),
                            border = BorderStroke(1.dp, Color(0xFFE65100).copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "🧪 Retour Bêta",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDark) Color(0xFFFDBA74) else Color(0xFFE65100),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                if (item.isProcessed) {
                    val refTime = BackgroundEmailHelper.processedReferenceTimestampMillis(item)
                    val remainingMs = (BackgroundEmailHelper.PROCESSED_TICKET_RETENTION_MILLIS - (System.currentTimeMillis() - refTime)).coerceAtLeast(0L)
                    val remainingDays = ((remainingMs + 86_399_999L) / 86_400_000L).toInt()
                    item {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = if (remainingDays <= 0) "🧹 Suppression auto imminente" else "🧹 Auto-suppr. dans ${remainingDays}j",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isDelivered) {
                            if (isDark) Color(0xFF103320) else Color(0xFFE8F5E9)
                        } else {
                            if (isDark) Color(0xFF451218) else Color(0xFFFFEBEE)
                        }
                    ) {
                        Text(
                            text = deliveryLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDelivered) {
                                if (isDark) Color(0xFF86EFAC) else Color(0xFF1B5E20)
                            } else {
                                if (isDark) Color(0xFFFCA5A5) else Color(0xFFC62828)
                            },
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (!isDelivered && item.deliveryError.isNotBlank()) {
                Text(
                    text = "Détail Gmail API : ${item.deliveryError}",
                    fontSize = 10.sp,
                    color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFC62828)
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

            // Zone de réponse directe intégrée dans la carte (avec suggestion IA à la demande)
            if (isReplyBoxExpanded) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (onSuggestAiReply != null) {
                            OutlinedTextField(
                                value = aiReplyHint,
                                onValueChange = { aiReplyHint = it },
                                label = { Text("Consigne IA optionnelle (ton, précision...)", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_ai_reply_hint_${item.id}")
                            )
                            OutlinedButton(
                                onClick = {
                                    isGeneratingAiReply = true
                                    aiReplyError = null
                                    coroutineScope.launch {
                                        val res = onSuggestAiReply(item, aiReplyHint.trim())
                                        isGeneratingAiReply = false
                                        res.onSuccess { suggested ->
                                            replyText = suggested
                                        }.onFailure { err ->
                                            aiReplyError = err.message ?: "Impossible de générer une suggestion IA pour le moment."
                                        }
                                    }
                                },
                                enabled = !isGeneratingAiReply,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_suggest_ai_reply_${item.id}")
                            ) {
                                if (isGeneratingAiReply) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Rédaction IA en cours...", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                } else {
                                    Text("✨ Proposer réponse IA", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (!aiReplyError.isNullOrBlank()) {
                                Text(
                                    text = aiReplyError!!,
                                    fontSize = 11.sp,
                                    color = PassRed,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        OutlinedTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            label = { Text("Réponse directe à ${item.userName}", fontSize = 11.sp) },
                            minLines = 2,
                            maxLines = 6,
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
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Annuler", fontSize = 11.5.sp)
                            }
                            Button(
                                onClick = {
                                    if (replyText.isBlank()) {
                                        Toast.makeText(context, "Écrivez une réponse avant d'envoyer", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    onReplyDirectInApp(item, replyText.trim())
                                    replyText = ""
                                    aiReplyHint = ""
                                    isReplyBoxExpanded = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(0.6f)
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_inline_reply_send_${item.id}")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Envoyer 🚀", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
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

            // Changement rapide de statut, suppression & actions superviseur sur l'auteur
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (item.senderUserId.isNotBlank() && onMonitorAuthor != null) {
                    TextButton(
                        onClick = { onMonitorAuthor(item) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("👁️ Surveiller", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB71C1C))
                    }
                }
                if (onOpenModerationForAuthor != null) {
                    TextButton(
                        onClick = { onOpenModerationForAuthor(item) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("🚨 Modération", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFC62828))
                    }
                }
                if (item.ticketStatus != "EN_COURS" && !item.isProcessed) {
                    TextButton(
                        onClick = { onUpdateStatus(item, "EN_COURS", false) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("🔎 En cours", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFF93C5FD) else Color(0xFF1565C0))
                    }
                }
                if (item.ticketStatus != "RESOLU") {
                    TextButton(
                        onClick = { onUpdateStatus(item, "RESOLU", true) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("✅ Résolu", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFF86EFAC) else Color(0xFF2E7D32))
                    }
                }
                TextButton(
                    onClick = { onDeleteItem(item) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_delete_ticket_${item.id}"),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = "Supprimer le message",
                        tint = if (isDark) Color(0xFFFCA5A5) else PassRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Supprimer",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFFFCA5A5) else PassRed
                    )
                }
            }
        }
    }
}
