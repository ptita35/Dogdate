package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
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
import com.example.model.AdminAccountHelper
import com.example.model.AdminUserPlanPreset
import com.example.model.DatingProfile
import com.example.model.SurveillanceActivityEntry
import com.example.model.SurveillanceWindowHelper
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealDark
import com.example.ui.theme.DogTealSecondary
import java.text.SimpleDateFormat
import java.util.*

/**
 * Visionneuse plein écran pour inspecter une photo de certification ou une pièce jointe support.
 */
@Composable
fun AdminPhotoZoomDialog(
    photoUri: String?,
    photoBase64: String?,
    title: String,
    onDismiss: () -> Unit
) {
    val decodedBitmap = remember(photoBase64) {
        if (photoBase64.isNullOrBlank()) null
        else try {
            val bytes = Base64.decode(photoBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(
            color = Color(0xFF090D16),
            modifier = Modifier
                .fillMaxSize()
                .testTag("admin_photo_zoom_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalIconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer l'aperçu")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF111827)),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        decodedBitmap != null -> {
                            Image(
                                bitmap = decodedBitmap.asImageBitmap(),
                                contentDescription = title,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        !photoUri.isNullOrBlank() -> {
                            AsyncImage(
                                model = photoUri,
                                contentDescription = title,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        else -> {
                            Text(
                                text = "Aucune photo disponible",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Fenêtre de saisie de motif personnalisé avant placement sous surveillance.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSurveillanceReasonDialog(
    targetName: String,
    initialReason: String = "",
    onConfirm: (reason: String) -> Unit,
    onDismiss: () -> Unit
) {
    var reasonText by remember(initialReason) { mutableStateOf(initialReason) }
    val presets = remember {
        listOf(
            "Signalements multiples",
            "Comportement suspect",
            "Profil incomplet / incohérent",
            "Propos déplacés",
            "Vérification identité requise"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("👁️ Placer $targetName sous surveillance", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Choisissez un motif ou précisez la raison pour le suivi de modération :",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = reasonText == preset,
                            onClick = { reasonText = preset },
                            label = { Text(preset, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = reasonText,
                    onValueChange = { reasonText = it },
                    label = { Text("Motif de surveillance") },
                    placeholder = { Text("Ex: Signalements répétés sur les balades...") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_surveillance_reason_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalReason = reasonText.trim().ifBlank { "Placé sous surveillance par le superviseur" }
                    onConfirm(finalReason)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C))
            ) {
                Text("Confirmer 👁️", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

/**
 * Inspecteur complet d'un membre depuis la Console Superviseur.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminMemberInspectorDialog(
    profile: DatingProfile,
    activityLogs: List<SurveillanceActivityEntry> = emptyList(),
    isRunningAudit: Boolean = false,
    onDismiss: () -> Unit,
    onTogglePro: (Boolean) -> Unit,
    onTogglePremium: (Boolean) -> Unit = {},
    onToggleProSubscribed: (Boolean) -> Unit = {},
    onSetUserPlanPreset: ((AdminUserPlanPreset, (Boolean, String) -> Unit) -> Unit)? = null,
    onToggleCertif: (Boolean) -> Unit,
    onRequestSurveillance: () -> Unit,
    onClearSurveillance: () -> Unit,
    onRunFullAiAudit: () -> Unit = {},
    onSendMessage: () -> Unit,
    onRequestBan: () -> Unit = {},
    onRequestDelete: () -> Unit,
    onZoomPhoto: (title: String, uri: String?, base64: String?) -> Unit
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 600.dp)
                .fillMaxHeight(0.88f)
                .testTag("admin_member_inspector_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F172A))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFF59E0B).copy(alpha = 0.2f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (profile.human.hasPet) profile.dog.breed.emoji else "💚", fontSize = 20.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = profile.human.name,
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "ID: ${profile.id} • ${profile.human.city}",
                                color = Color(0xFFCBD5E1),
                                fontSize = 11.sp
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer la fiche", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Badges statut
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        InspectorStatusChip(
                            label = if (profile.human.isCertifiedMaster) "🛡️ Maître Certifié" else "Non certifié",
                            bg = if (profile.human.isCertifiedMaster) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant,
                            fg = if (profile.human.isCertifiedMaster) Color(0xFF1B5E20) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (profile.human.isProAccount) {
                            InspectorStatusChip(
                                label = "💼 Compte Pro (${profile.human.proBusinessName.ifBlank { "Pet-sitter" }})",
                                bg = Color(0xFFE0F2F1),
                                fg = Color(0xFF0F766E)
                            )
                        }
                        if (profile.human.isPremium) {
                            InspectorStatusChip(
                                label = "✨ DogDate Premium",
                                bg = Color(0xFFFEF3C7),
                                fg = Color(0xFFB45309)
                            )
                        }
                        if (profile.human.isProSubscribed) {
                            InspectorStatusChip(
                                label = "⭐ Pro Payant",
                                bg = Color(0xFFFDE68A),
                                fg = Color(0xFF92400E)
                            )
                        }
                        if (profile.human.isUnderSurveillance) {
                            InspectorStatusChip(
                                label = "👁️ Sous surveillance (${profile.human.surveillanceReportCount} sign.)",
                                bg = Color(0xFFFFEBEE),
                                fg = Color(0xFFB71C1C)
                            )
                        }
                    }

                    // Bloc Surveillance (14 jours + Audit IA Gemini + Actions observées)
                    if (profile.human.isUnderSurveillance) {
                        val (elapsedDay, remainingDays) = SurveillanceWindowHelper.computeProgress(
                            sinceMillis = profile.human.surveillanceSinceMillis,
                            untilMillis = profile.human.surveillanceUntilMillis
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDark) Color(0xFF3E1418) else Color(0xFFFFEBEE),
                            border = BorderStroke(1.dp, if (isDark) Color(0xFFEF5350).copy(alpha = 0.55f) else Color(0xFFEF9A9A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "👁️ Dossier de Surveillance (14 jours)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB71C1C)
                                    )
                                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE65100)) {
                                        Text(
                                            text = "Jour $elapsedDay/14 · $remainingDays j restant(s)",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (profile.human.surveillanceReason.isNotBlank()) {
                                    Text(
                                        text = "Motif : ${profile.human.surveillanceReason}",
                                        fontSize = 11.5.sp,
                                        color = if (isDark) Color(0xFFFECACA) else Color(0xFF7F1D1D)
                                    )
                                }
                                if (profile.human.surveillanceSinceMillis > 0L) {
                                    Text(
                                        text = "Depuis le : ${sdf.format(Date(profile.human.surveillanceSinceMillis))}",
                                        fontSize = 10.5.sp,
                                        color = if (isDark) Color(0xFFFCA5A5) else Color(0xFF991B1B)
                                    )
                                }
                                if (profile.human.surveillanceAiAuditSummary.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = "🤖 Vérif IA Gemini (Risque : ${profile.human.surveillanceAiAuditRiskLevel.ifBlank { "MODERE" }})",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = if (isDark) Color(0xFF5EEAD4) else DogTealDark
                                            )
                                            Text(
                                                text = profile.human.surveillanceAiAuditSummary,
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                                OutlinedButton(
                                    onClick = onRunFullAiAudit,
                                    enabled = !isRunningAudit,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                                ) {
                                    if (isRunningAudit) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Audit IA complet (compte + 14j)...", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        Text("🤖 Lancer vérif IA complète (Compte + 14j)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DogTealDark)
                                    }
                                }
                                if (activityLogs.isNotEmpty()) {
                                    Text(
                                        text = "📋 Actions observées (${activityLogs.size}) :",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = Color(0xFF7F1D1D)
                                    )
                                    activityLogs.take(8).forEach { log ->
                                        Text(
                                            text = "• ${sdf.format(Date(log.timestampMillis))} · ${log.actionType} — ${log.summary}",
                                            fontSize = 10.sp,
                                            color = Color(0xFF4B5563)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Informations humaines
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("👤 Informations Maître", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DogCoralPrimary)
                            Text("Âge : ${profile.human.age} ans • Profession : ${profile.human.profession.ifBlank { "Non renseignée" }}", fontSize = 12.sp)
                            if (profile.human.email.isNotBlank()) {
                                Text("E-mail : ${profile.human.email}", fontSize = 12.sp, color = DogTealDark, fontWeight = FontWeight.SemiBold)
                            }
                            if (profile.human.isProAccount && profile.human.proBusinessName.isNotBlank()) {
                                Text(
                                    text = "Activité Pro : ${profile.human.proBusinessName}${if (profile.human.proSiretNumber.isNotBlank()) " (SIRET ${profile.human.proSiretNumber})" else ""}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text("Habitudes de balade : ${profile.human.walkHabits.ifBlank { "Non renseignées" }}", fontSize = 12.sp)
                            if (profile.human.bio.isNotBlank()) {
                                Text("Bio : \"${profile.human.bio}\"", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Informations chien(s)
                    if (profile.human.hasPet && profile.dog.name.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("🐾 Compagnon Canin", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DogTealSecondary)
                                Text(
                                    text = "${profile.dog.name} • ${profile.dog.displayBreed} (${profile.dog.gender}, ${profile.dog.ageYears} an(s) ${profile.dog.ageMonths} mois)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Gabarit : ${profile.dog.size.label} • Énergie : ${profile.dog.energy.label} • Vacciné : ${if (profile.dog.isVaccinated) "Oui" else "Non"}",
                                    fontSize = 11.5.sp
                                )
                                if (profile.dog.temperament.isNotEmpty()) {
                                    Text(
                                        text = "Tempérament : ${profile.dog.temperament.joinToString(", ")}",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Justificatif certification si présent
                    if (!profile.human.certificationPhotoUri.isNullOrBlank() || !profile.human.certificationPhotoBase64.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("📸 Selfie de Certification (cliquer pour agrandir)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            onZoomPhoto(
                                                "Selfie certification · ${profile.human.name}",
                                                profile.human.certificationPhotoUri,
                                                profile.human.certificationPhotoBase64
                                            )
                                        }
                                ) {
                                    AdminInlinePhotoBox(
                                        photoUri = profile.human.certificationPhotoUri,
                                        photoBase64 = profile.human.certificationPhotoBase64,
                                        contentDescription = "Selfie certification ${profile.human.name}",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }

                    // Formule & Statut du compte (1 clic synchronisé Cloud)
                    val currentPreset = AdminAccountHelper.resolvePlanPreset(profile.human)
                    Text("💎 Formule & Statut du compte", fontWeight = FontWeight.Black, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AdminUserPlanPreset.entries.forEach { preset ->
                            val isSelected = currentPreset == preset
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (onSetUserPlanPreset != null) {
                                        onSetUserPlanPreset(preset) { _, msg ->
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        onTogglePro(preset.isProAccount)
                                        onTogglePremium(preset.isPremium)
                                        onToggleProSubscribed(preset.isProSubscribed)
                                    }
                                },
                                label = {
                                    Text(
                                        text = "${preset.emoji} ${preset.label}",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("inspector_plan_chip_${preset.name.lowercase()}")
                            )
                        }
                    }

                    // Actions superviseur
                    Text("⚡ Actions Superviseur", fontWeight = FontWeight.Black, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                val next = !profile.human.isCertifiedMaster
                                onToggleCertif(next)
                                Toast.makeText(
                                    context,
                                    if (next) "Badge 🛡️ accordé à ${profile.human.name}" else "Badge 🛡️ retiré",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (profile.human.isCertifiedMaster) Color(0xFF475569) else Color(0xFF1565C0)
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(if (profile.human.isCertifiedMaster) "Retirer 🛡️" else "Certifier 🛡️", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        if (profile.human.isUnderSurveillance) {
                            OutlinedButton(
                                onClick = {
                                    onClearSurveillance()
                                    Toast.makeText(context, "Surveillance levée pour ${profile.human.name}", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Text("Lever surveillance 👁️", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            }
                        } else {
                            OutlinedButton(
                                onClick = onRequestSurveillance,
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Text("Placer sous surveillance 👁️", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB71C1C))
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onSendMessage()
                            },
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text("Envoyer annonce 📢", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                onDismiss()
                                onRequestBan()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text("Bannir (UID+Mail+Tél) 🔴", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onRequestDelete()
                            },
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text("Supprimer compte 🗑️", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InspectorStatusChip(label: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun AdminInlinePhotoBox(
    photoUri: String?,
    photoBase64: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val decodedBitmap = remember(photoBase64) {
        if (photoBase64.isNullOrBlank()) null
        else try {
            val bytes = Base64.decode(photoBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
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
                Text("📷 Aperçu indisponible", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
