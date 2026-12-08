package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.DogHealthRecord
import com.example.model.DogProfile
import com.example.model.HealthReminderItem
import com.example.notifications.DogDatingNotificationHelper
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealSecondary

enum class HealthDialogTab(val label: String, val emoji: String) {
    CARNET("Passeport & Soins", "🩺"),
    POIDS_RATION("Poids & Ration", "📈"),
    CHALEURS("Chaleurs", "♀️"),
    HYGIENE("Hygiène", "🦷"),
    RAPPELS("Rappels Auto", "🔔"),
    SOS_TOXIQUE("Anti-Poison", "⚠️")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DogHealthRecordDialog(
    dog: DogProfile,
    healthRecord: DogHealthRecord,
    reminders: List<HealthReminderItem> = emptyList(),
    isOwner: Boolean = true,
    initialTab: HealthDialogTab = HealthDialogTab.CARNET,
    onSave: (DogHealthRecord) -> Unit = {},
    onAddReminder: (title: String, dueDate: String, frequency: String, category: String, notes: String) -> Unit = { _, _, _, _, _ -> },
    onToggleReminder: (id: String) -> Unit = {},
    onToggleReminderNotification: (id: String, enabled: Boolean) -> Unit = { _, _ -> },
    onDeleteReminder: (id: String) -> Unit = {},
    onTriggerTestNotification: (HealthReminderItem) -> Unit = {},
    onOpenEmergencies: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var currentTab by remember(initialTab) { mutableStateOf(initialTab) }
    var isEditing by remember { mutableStateOf(false) }
    var isAddReminderDialogOpen by remember { mutableStateOf(false) }

    // État du carnet de santé
    var isVaccinated by remember { mutableStateOf(healthRecord.isVaccinated) }
    var icadNumber by remember { mutableStateOf(healthRecord.icadNumber) }
    var weightText by remember { mutableStateOf(if (healthRecord.weightKg > 0) healthRecord.weightKg.toString() else "18.5") }
    var lastVaccineDate by remember { mutableStateOf(healthRecord.lastVaccineDate) }
    var nextVaccineDueDate by remember { mutableStateOf(healthRecord.nextVaccineDueDate) }
    var lastDewormingDate by remember { mutableStateOf(healthRecord.lastDewormingDate) }
    var lastAntiParasiteDate by remember { mutableStateOf(healthRecord.lastAntiParasiteDate) }
    var attendingVetName by remember { mutableStateOf(healthRecord.attendingVetName) }
    var attendingVetPhone by remember { mutableStateOf(healthRecord.attendingVetPhone) }
    var allergiesOrDiet by remember { mutableStateOf(healthRecord.allergiesOrDiet) }

    // Filtre des rappels
    var selectedCategoryFilter by remember { mutableStateOf("TOUS") }

    val activeReminders = remember(reminders, healthRecord.reminders) {
        if (reminders.isNotEmpty()) reminders else healthRecord.reminders
    }

    val filteredReminders = remember(activeReminders, selectedCategoryFilter) {
        if (selectedCategoryFilter == "TOUS") {
            activeReminders
        } else {
            activeReminders.filter { it.category.equals(selectedCategoryFilter, ignoreCase = true) }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .testTag("dog_health_record_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = DogCoralPrimary.copy(alpha = 0.15f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🩺", fontSize = 20.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Santé & Suivi • ${dog.name}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Passeport vaccinal, soins & rappels automatiques",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Onglets avec défilement fluide pour les 6 modules de santé
                ScrollableTabRow(
                    selectedTabIndex = currentTab.ordinal,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    contentColor = MaterialTheme.colorScheme.primary,
                    edgePadding = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    HealthDialogTab.entries.forEach { tab ->
                        Tab(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            text = {
                                Text(
                                    text = "${tab.emoji} ${tab.label}${if (tab == HealthDialogTab.RAPPELS && activeReminders.isNotEmpty()) " (${activeReminders.size})" else ""}",
                                    fontSize = 11.sp,
                                    fontWeight = if (currentTab == tab) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // CONTENU SELON L'ONGLET SÉLECTIONNÉ
                when (currentTab) {
                    HealthDialogTab.CARNET -> {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Badge de statut vaccinal
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isVaccinated) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                border = BorderStroke(1.5.dp, if (isVaccinated) Color(0xFF2E7D32) else Color(0xFFC62828)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Text(if (isVaccinated) "💉" else "⚠️", fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = if (isVaccinated) "Vaccins & Carnet à jour" else "Vaccins à renouveler",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = if (isVaccinated) Color(0xFF2E7D32) else Color(0xFFC62828)
                                            )
                                            Text(
                                                text = if (isVaccinated) "Badge visible sur le profil pour rassurer lors des balades en meute"
                                                else "Un rappel annuel est recommandé pour les sorties collectives",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                lineHeight = 13.sp
                                            )
                                        }
                                    }

                                    if (isOwner && isEditing) {
                                        Switch(
                                            checked = isVaccinated,
                                            onCheckedChange = { isVaccinated = it }
                                        )
                                    }
                                }
                            }

                            // 1. Identification & Gabarit
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Badge, contentDescription = null, tint = DogTealSecondary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Identification & Gabarit", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Numéro de puce / I-CAD :", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            if (isEditing) {
                                                OutlinedTextField(
                                                    value = icadNumber,
                                                    onValueChange = { icadNumber = it },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    singleLine = true
                                                )
                                            } else {
                                                Text(icadNumber.ifBlank { "Non renseigné" }, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(0.6f)) {
                                            Text("Poids actuel :", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            if (isEditing) {
                                                OutlinedTextField(
                                                    value = weightText,
                                                    onValueChange = { weightText = it },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    singleLine = true
                                                )
                                            } else {
                                                Text("${weightText.ifBlank { "18" }} kg", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }

                            // 2. Dates de vaccination & vermifuge
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Event, contentDescription = null, tint = DogCoralPrimary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Calendrier vaccinal & Soins périodiques", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Dernier vaccin :", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            if (isEditing) {
                                                OutlinedTextField(value = lastVaccineDate, onValueChange = { lastVaccineDate = it }, singleLine = true)
                                            } else {
                                                Text(lastVaccineDate, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Prochain rappel :", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            if (isEditing) {
                                                OutlinedTextField(value = nextVaccineDueDate, onValueChange = { nextVaccineDueDate = it }, singleLine = true)
                                            } else {
                                                Text(nextVaccineDueDate, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color(0xFF2E7D32))
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Dernier vermifuge :", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            if (isEditing) {
                                                OutlinedTextField(value = lastDewormingDate, onValueChange = { lastDewormingDate = it }, singleLine = true)
                                            } else {
                                                Text(lastDewormingDate, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Antiparasitaire puces/tiques :", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            if (isEditing) {
                                                OutlinedTextField(value = lastAntiParasiteDate, onValueChange = { lastAntiParasiteDate = it }, singleLine = true)
                                            } else {
                                                Text(lastAntiParasiteDate, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }

                            // 3. Vétérinaire traitant
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.MedicalServices, contentDescription = null, tint = DogTealSecondary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Vétérinaire Référent", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }

                                    Text("Cabinet / Praticien habituel :", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (isEditing) {
                                        OutlinedTextField(value = attendingVetName, onValueChange = { attendingVetName = it }, modifier = Modifier.fillMaxWidth())
                                        Spacer(modifier = Modifier.height(4.dp))
                                        OutlinedTextField(value = attendingVetPhone, onValueChange = { attendingVetPhone = it }, label = { Text("Téléphone") }, modifier = Modifier.fillMaxWidth())
                                    } else {
                                        Text(attendingVetName, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                                        Text("📞 $attendingVetPhone", fontSize = 11.sp, color = DogTealSecondary)
                                    }
                                }
                            }

                            // 4. Urgences & Partage
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onOpenEmergencies,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                                    border = BorderStroke(1.dp, Color(0xFFEF5350).copy(alpha = 0.6f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.WarningAmber, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Urgences 24/7", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        val shareText = buildString {
                                            appendLine("📋 CARNET DE SANTÉ CANIN • ${dog.name.uppercase()}")
                                            appendLine("Race : ${dog.breed.displayName} • Poids : ${weightText} kg")
                                            appendLine("Puce I-CAD : ${icadNumber.ifBlank { "N/A" }}")
                                            appendLine("Statut vaccinal : ${if (isVaccinated) "À JOUR (CHPLR)" else "À RENOUVELER"}")
                                            appendLine("Dernier vaccin : $lastVaccineDate • Prochain : $nextVaccineDueDate")
                                            appendLine("Dernier vermifuge : $lastDewormingDate")
                                            appendLine("Dernier antiparasitaire : $lastAntiParasiteDate")
                                            appendLine("Vétérinaire : $attendingVetName (Tél: $attendingVetPhone)")
                                            appendLine("Allergies / Régime : $allergiesOrDiet")
                                            appendLine("Partagé via l'application DogDate France 🐾")
                                        }
                                        val sendIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                            type = "text/plain"
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Partager le carnet de santé de ${dog.name}"))
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Partager Fiche 📲", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    HealthDialogTab.RAPPELS -> {
                        // SECTION DES RAPPELS AUTOMATIQUES AVEC NOTIFICATIONS LOCALES
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Bandeau d'en-tête avec bouton d'ajout rapide
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = DogCoralPrimary.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Text("⏰", fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "Rappels Locaux Automatiques",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Notifications programmées pour vaccins, vermifuges et pipettes",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = { isAddReminderDialogOpen = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Ajouter", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Filtres par type de soin
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                listOf(
                                    "TOUS" to "Tous",
                                    "VACCIN" to "💉 Vaccins",
                                    "VERMIFUGE" to "🪱 Vermifuges",
                                    "ANTIPARASITAIRE" to "🛡️ Puces/Tiques",
                                    "VETERINAIRE" to "🩺 Véto",
                                    "MEDICAMENT" to "💊 Traitements"
                                ).forEach { (cat, label) ->
                                    val isSelected = selectedCategoryFilter == cat
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedCategoryFilter = cat },
                                        label = { Text(label, fontSize = 10.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DogTealSecondary,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }

                            if (filteredReminders.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("🐕", fontSize = 28.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Aucun rappel programmé dans cette catégorie",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = "Ajoutez un rappel de vaccin, vermifuge ou antiparasitaire ci-dessus.",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // Liste des rappels de santé
                            filteredReminders.forEach { reminder ->
                                val categoryIcon = when (reminder.category.uppercase()) {
                                    "VACCIN" -> "💉"
                                    "VERMIFUGE" -> "🪱"
                                    "ANTIPARASITAIRE" -> "🛡️"
                                    "VETERINAIRE" -> "🩺"
                                    "MEDICAMENT" -> "💊"
                                    else -> "🐾"
                                }

                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (reminder.isCompleted) Color(0xFFF1F8E9) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (reminder.isCompleted) Color(0xFF81C784) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Text(categoryIcon, fontSize = 20.sp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(
                                                        text = reminder.title,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (reminder.isCompleted) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "Échéance : ${reminder.dueDate} • Cycle : ${reminder.frequency}",
                                                        fontSize = 10.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }

                                            // Bouton notification active / inactive
                                            IconButton(
                                                onClick = {
                                                    onToggleReminderNotification(reminder.id, !reminder.isNotificationScheduled)
                                                    Toast.makeText(
                                                        context,
                                                        if (!reminder.isNotificationScheduled) "🔔 Notification programmée pour ${reminder.dueDate}"
                                                        else "🔕 Notification désactivée",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (reminder.isNotificationScheduled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                                    contentDescription = "Notification",
                                                    tint = if (reminder.isNotificationScheduled) DogTealSecondary else Color.Gray,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }

                                        if (reminder.notes.isNotBlank()) {
                                            Text(
                                                text = "📝 Notes : ${reminder.notes}",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        if (reminder.administeredHistory.isNotEmpty()) {
                                            Text(
                                                text = "✅ Administré le : ${reminder.administeredHistory.take(2).joinToString(", ")}",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF2E7D32)
                                            )
                                        }

                                        // Actions : Marquer fait / Tester notification / Supprimer
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Button(
                                                onClick = {
                                                    onToggleReminder(reminder.id)
                                                    Toast.makeText(
                                                        context,
                                                        if (!reminder.isCompleted) "✅ Soin marqué comme effectué ! Enregistré dans l'historique."
                                                        else "Soin remis en attente.",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (reminder.isCompleted) Color(0xFF388E3C) else DogTealSecondary
                                                ),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                modifier = Modifier.heightIn(min = 36.dp)
                                            ) {
                                                Icon(if (reminder.isCompleted) Icons.Default.Check else Icons.Default.Done, contentDescription = null, modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (reminder.isCompleted) "Fait ✅" else "Marquer comme fait", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }

                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                TextButton(
                                                    onClick = {
                                                        onTriggerTestNotification(reminder)
                                                        Toast.makeText(context, "🔔 Notification locale envoyée !", Toast.LENGTH_SHORT).show()
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                                    modifier = Modifier.heightIn(min = 36.dp)
                                                ) {
                                                    Text("Tester l'alerte 🔔", fontSize = 10.sp)
                                                }

                                                IconButton(
                                                    onClick = { onDeleteReminder(reminder.id) },
                                                    modifier = Modifier.size(30.dp)
                                                ) {
                                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Supprimer", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HealthDialogTab.POIDS_RATION -> {
                        Box(modifier = Modifier.weight(1f)) {
                            DogWeightAndNutritionView(
                                dog = dog,
                                healthRecord = healthRecord,
                                isOwner = isOwner,
                                onUpdateRecord = onSave
                            )
                        }
                    }

                    HealthDialogTab.CHALEURS -> {
                        Box(modifier = Modifier.weight(1f)) {
                            HeatCycleTrackerView(
                                dog = dog,
                                healthRecord = healthRecord,
                                isOwner = isOwner,
                                onUpdateRecord = onSave
                            )
                        }
                    }

                    HealthDialogTab.HYGIENE -> {
                        Box(modifier = Modifier.weight(1f)) {
                            HygieneCareView(
                                dog = dog,
                                healthRecord = healthRecord,
                                isOwner = isOwner,
                                onUpdateRecord = onSave
                            )
                        }
                    }

                    HealthDialogTab.SOS_TOXIQUE -> {
                        Box(modifier = Modifier.weight(1f)) {
                            SosPoisonEmergencyView()
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action buttons en bas pour le carnet
                if (currentTab == HealthDialogTab.CARNET && isOwner) {
                    if (isEditing) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { isEditing = false },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Annuler")
                            }

                            Button(
                                onClick = {
                                    val updatedRecord = healthRecord.copy(
                                        isVaccinated = isVaccinated,
                                        icadNumber = icadNumber.trim(),
                                        weightKg = weightText.toDoubleOrNull() ?: 18.5,
                                        lastVaccineDate = lastVaccineDate.trim(),
                                        nextVaccineDueDate = nextVaccineDueDate.trim(),
                                        lastDewormingDate = lastDewormingDate.trim(),
                                        lastAntiParasiteDate = lastAntiParasiteDate.trim(),
                                        attendingVetName = attendingVetName.trim(),
                                        attendingVetPhone = attendingVetPhone.trim(),
                                        allergiesOrDiet = allergiesOrDiet.trim()
                                    )
                                    onSave(updatedRecord)
                                    isEditing = false
                                    Toast.makeText(context, "💾 Carnet de santé mis à jour avec succès !", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                modifier = Modifier.weight(1.5f)
                            ) {
                                Text("Enregistrer les modifications 🐾", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    } else {
                        Button(
                            onClick = { isEditing = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Modifier les informations médicales", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // MODALE D'AJOUT D'UN NOUVEAU RAPPEL DE SOIN CANIN
    if (isAddReminderDialogOpen) {
        var newTitle by remember { mutableStateOf("") }
        var newCategory by remember { mutableStateOf("VACCIN") }
        var newFrequency by remember { mutableStateOf("Annuel") }
        var newDueDate by remember { mutableStateOf("15/06/2027") }
        var newNotes by remember { mutableStateOf("") }

        val categories = remember {
            listOf(
                "VACCIN" to "💉 Vaccin",
                "VERMIFUGE" to "🪱 Vermifuge",
                "ANTIPARASITAIRE" to "🛡️ Puces & Tiques",
                "VETERINAIRE" to "🩺 Visite Vétérinaire",
                "MEDICAMENT" to "💊 Médicament"
            )
        }

        val frequencies = remember { listOf("Unique", "Mensuel", "Trimestriel", "Semestriel", "Annuel") }

        AlertDialog(
            onDismissRequest = { isAddReminderDialogOpen = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⏰", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Programmer un rappel santé", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Type de soin :", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        categories.forEach { (cat, label) ->
                            FilterChip(
                                selected = newCategory == cat,
                                onClick = {
                                    newCategory = cat
                                    if (newTitle.isBlank()) {
                                        newTitle = when (cat) {
                                            "VACCIN" -> "Rappel Vaccin CHPLR"
                                            "VERMIFUGE" -> "Comprimé Vermifuge"
                                            "ANTIPARASITAIRE" -> "Pipette Puces & Tiques"
                                            "VETERINAIRE" -> "Bilan annuel de santé"
                                            "MEDICAMENT" -> "Prise traitement"
                                            else -> ""
                                        }
                                    }
                                },
                                label = { Text(label, fontSize = 10.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Nom du soin ou produit") },
                        placeholder = { Text("ex: Milbemax, Nexgard, Vaccin Rage") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Périodicité :", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        frequencies.take(4).forEach { freq ->
                            FilterChip(
                                selected = newFrequency == freq,
                                onClick = { newFrequency = freq },
                                label = { Text(freq, fontSize = 10.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = newDueDate,
                        onValueChange = { newDueDate = it },
                        label = { Text("Date d'échéance (JJ/MM/AAAA)") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newNotes,
                        onValueChange = { newNotes = it },
                        label = { Text("Posologie ou notes (optionnel)") },
                        placeholder = { Text("ex: 1 comprimé avec le repas") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalTitle = newTitle.ifBlank { "Rappel de soin" }
                        onAddReminder(finalTitle, newDueDate, newFrequency, newCategory, newNotes)
                        isAddReminderDialogOpen = false
                        Toast.makeText(context, "🔔 Rappel automatique programmé pour le $newDueDate !", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Activer le rappel 🐾", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { isAddReminderDialogOpen = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}
