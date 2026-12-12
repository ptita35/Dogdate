package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.example.model.SponsorAd
import com.example.ui.theme.DogTealSecondary
import com.example.utils.BackgroundEmailHelper
import java.util.Locale

@Composable
fun AdminSettingsTabContent(
    adminEmail: String,
    profiles: List<DatingProfile>,
    inboxItems: List<AdminInboxItem>,
    reports: List<ModerationReport>,
    liveCheckIns: List<DogWalkCheckIn>,
    lostDogAlerts: List<LostDogAlert>,
    sponsorAds: List<SponsorAd>,
    isTestingGmail: Boolean,
    gmailTestStatusMessage: String?,
    onAuthorizeGmail: () -> Unit,
    onTestGmailApi: () -> Unit,
    onPurgeProcessedInbox: () -> Unit,
    onRefreshInbox: () -> Unit,
    onCleanupDemoProfiles: () -> Unit,
    onCopySummaryReport: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val gmailPanelBg = if (isDark) Color(0xFF0E291A) else Color(0xFFE8F5E9)
    val gmailPanelBorder = if (isDark) Color(0xFF22C55E).copy(alpha = 0.55f) else Color(0xFF4CAF50)
    val gmailTitleColor = if (isDark) Color(0xFF86EFAC) else Color(0xFF1B5E20)
    val gmailSubtitleColor = if (isDark) Color(0xFFD1FAE5) else Color(0xFF374151)

    val processedCount = remember(inboxItems) { inboxItems.count { it.isProcessed } }
    val pendingCount = remember(inboxItems) { inboxItems.count { !it.isProcessed } }
    val gmailDeliveredCount = remember(inboxItems) {
        inboxItems.count { it.deliveryChannel.equals("GMAIL_API", ignoreCase = true) }
    }
    val gmailErrorCount = remember(inboxItems) {
        inboxItems.count { it.deliveryChannel.equals("ERROR", ignoreCase = true) }
    }
    val activeSponsorsCount = remember(sponsorAds) { sponsorAds.count { it.isActive } }
    val certifiedCount = remember(profiles) { profiles.count { it.human.isCertifiedMaster } }
    val proCount = remember(profiles) { profiles.count { it.human.isProAccount } }
    val proSubCount = remember(profiles) { profiles.count { it.human.isProSubscribed } }
    val premiumCount = remember(profiles) { profiles.count { it.human.isPremium } }
    val petlessCount = remember(profiles) { profiles.count { !it.human.hasPet } }
    val surveillanceCount = remember(profiles) { profiles.count { it.human.isUnderSurveillance } }
    val openReportsCount = remember(reports) {
        reports.count { it.status == "PENDING" || it.status.isBlank() }
    }
    val activeLostDogsCount = remember(lostDogAlerts) { lostDogAlerts.count { !it.isFound } }
    val betaStats = remember(inboxItems) { AdminConsoleAnalytics.computeBetaStats(inboxItems) }

    LazyColumn(
        modifier = modifier.testTag("admin_settings_tab_list"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "MESSAGERIE & API OFFICIELLE GMAIL",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Panneau API Officielle Gmail déplacé depuis l'onglet Support
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = gmailPanelBg,
                border = BorderStroke(1.dp, gmailPanelBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_settings_gmail_panel")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "🔐 API Officielle Gmail (${BackgroundEmailHelper.ADMIN_GMAIL_ACCOUNT})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = gmailTitleColor
                        )
                        Text(
                            text = "Envoi sécurisé OAuth 2.0 (Google Identity Services) vers vos boîtes officielles DogDate.",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = gmailSubtitleColor
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsMetricPill(
                            label = "Gmail OK",
                            value = "$gmailDeliveredCount",
                            accentColor = gmailTitleColor,
                            modifier = Modifier.weight(1f)
                        )
                        SettingsMetricPill(
                            label = "Erreurs",
                            value = "$gmailErrorCount",
                            accentColor = if (gmailErrorCount > 0) Color(0xFFEF4444) else gmailTitleColor,
                            modifier = Modifier.weight(1f)
                        )
                        SettingsMetricPill(
                            label = "Tickets",
                            value = "${inboxItems.size}",
                            accentColor = gmailTitleColor,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OfficialEmailsDirectoryList(
                        title = "Répartition des boîtes e-mail DogDate"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onAuthorizeGmail,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("authorize_gmail_oauth_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Key,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Autoriser Gmail",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = onTestGmailApi,
                            enabled = !isTestingGmail,
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("test_gmail_api_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (isTestingGmail) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(15.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Tester Gmail API",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (!gmailTestStatusMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = gmailTestStatusMessage,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (
                                    gmailTestStatusMessage.startsWith("✅") ||
                                    gmailTestStatusMessage.startsWith("🔑")
                                ) gmailTitleColor else Color(0xFFEF4444),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Hygiène & auto-purge Support
        item {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "HYGIÈNE & PURGE DU SUPPORT",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_settings_purge_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "🧹 Auto-purge active (> 7 jours)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Les messages et tickets support marqués comme traités datant de plus de 7 jours sont supprimés automatiquement afin de garder la console fluide.",
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsMetricPill(
                            label = "En attente",
                            value = "$pendingCount",
                            accentColor = if (pendingCount > 0) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        SettingsMetricPill(
                            label = "Traités",
                            value = "$processedCount",
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRefreshInbox,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("admin_refresh_inbox_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Actualiser",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = onPurgeProcessedInbox,
                            enabled = processedCount > 0,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) Color(0xFFB91C1C) else Color(0xFFC62828)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 48.dp)
                                .testTag("admin_purge_processed_inbox_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Purger ($processedCount)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Maintenance & outils de la console de supervision
        item {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "MAINTENANCE & OUTILS SUPERVISION",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_settings_maintenance_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Actions de maintenance rapide",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCleanupDemoProfiles,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("admin_settings_cleanup_demo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CleaningServices,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Nettoyer tests",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val summary = buildString {
                                    appendLine("=== Rapport Superviseur DogDate France ===")
                                    appendLine("Membres inscrits : ${profiles.size} (Certifiés : $certifiedCount, Pros : $proCount dont $proSubCount Pro+, Premium : $premiumCount, Sans animal : $petlessCount, Surveillés : $surveillanceCount)")
                                    appendLine("Sponsors actifs : $activeSponsorsCount / ${sponsorAds.size}")
                                    appendLine("Support : $pendingCount à traiter / ${inboxItems.size} total (Gmail OK : $gmailDeliveredCount, Erreurs : $gmailErrorCount)")
                                    appendLine("Modération : $openReportsCount signalement(s) en attente · $activeLostDogsCount alerte(s) SOS active(s)")
                                    appendLine("En balade en direct : ${liveCheckIns.size}")
                                    if (betaStats.totalCount > 0) {
                                        appendLine("Bêta : ${betaStats.totalCount} retours · Note moy. ${String.format(Locale.FRANCE, "%.1f", betaStats.averageRating)}/5 · NPS moy. ${String.format(Locale.FRANCE, "%.1f", betaStats.averageNps)}/10")
                                    }
                                }
                                onCopySummaryReport(summary)
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("admin_settings_copy_summary_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Copier rapport",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AdminPanelSettings,
                            contentDescription = "Session superviseur",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Session superviseur active",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Connecté : $adminEmail",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "E-mails système (${BackgroundEmailHelper.DOGDATE_NOREPLY_PURPOSE}) : ${BackgroundEmailHelper.DOGDATE_NOREPLY_EMAIL}",
                                fontSize = 10.5.sp,
                                lineHeight = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun SettingsMetricPill(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = accentColor
            )
            Text(
                text = label,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
