package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.UserProfileData
import com.example.ui.components.CreatePetSittingOfferDialog
import com.example.ui.components.LiveSittingReportCard
import com.example.ui.components.PublishLiveSittingReportDialog
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProWorkspaceScreen(
    userProfile: UserProfileData,
    currentUserId: String,
    appointments: List<ProAppointment>,
    myOffers: List<PetSittingOffer>,
    liveSittingReports: List<LiveSittingReport>,
    onCreateAppointment: (
        clientName: String,
        clientPhone: String,
        dogName: String,
        dogBreed: String,
        serviceType: PetSittingServiceType,
        dateDisplay: String,
        timeSlot: String,
        sector: String,
        priceLabel: String,
        notes: String
    ) -> Unit,
    onUpdateAppointmentStatus: (String, ProAppointmentStatus) -> Unit,
    onDeleteAppointment: (String) -> Unit,
    onOpenClientChat: (ProAppointment) -> Unit,
    onPublishPetSittingOffer: (PetSittingServiceType, String, String, String, String, String, List<String>, String, String, String, String, List<String>) -> Unit,
    onToggleOfferActive: (String, Boolean) -> Unit,
    onDeleteOffer: (String) -> Unit,
    onPublishLiveSittingReport: (String, Boolean, Boolean, Boolean, String, String?) -> Unit,
    onOpenOneHandWalkMode: () -> Unit,
    onEditProProfile: () -> Unit,
    onOpenTutorial: () -> Unit = {},
    onOpenBetaFeedback: () -> Unit = {},
    onToggleBlockedSlot: (String) -> Unit = {},
    onOpenProSubscription: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val proTeal = Color(0xFF0F766E)
    var selectedFilter by remember { mutableStateOf<ProAppointmentStatus?>(null) }
    var isAddAppointmentOpen by remember { mutableStateOf(false) }
    var isCreateOfferOpen by remember { mutableStateOf(false) }
    var liveReportInitialDog by remember { mutableStateOf<String?>(null) }

    val pendingCount = remember(appointments) {
        appointments.count { it.status == ProAppointmentStatus.DEMANDE }
    }
    val confirmedOrOngoingCount = remember(appointments) {
        appointments.count {
            it.status == ProAppointmentStatus.CONFIRME || it.status == ProAppointmentStatus.EN_COURS
        }
    }
    val completedCount = remember(appointments) {
        appointments.count { it.status == ProAppointmentStatus.TERMINE }
    }
    val visibleAppointments = remember(appointments, selectedFilter) {
        val list = if (selectedFilter == null) {
            appointments
        } else {
            appointments.filter { it.status == selectedFilter }
        }
        list.sortedWith(
            compareBy<ProAppointment> { it.status.ordinal }
                .thenByDescending { it.createdAt }
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("pro_workspace_screen"),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { isAddAppointmentOpen = true },
                containerColor = proTeal,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.EventAvailable, contentDescription = null) },
                text = { Text("Nouveau RDV", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("pro_fab_add_appointment")
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // En-tête Pro & Identité commerciale
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF0F766E), Color(0xFF115E59))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("💼", fontSize = 22.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = userProfile.proBusinessName.ifBlank {
                                                "${userProfile.firstName.ifBlank { "Mon" }} Pet-Sitting Pro"
                                            },
                                            fontSize = 18.sp,
                                            lineHeight = 22.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Carnet de RDV & Gestion Pet-Sitting • ${userProfile.locality}",
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp,
                                            color = Color.White.copy(alpha = 0.85f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = onOpenBetaFeedback,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("pro_open_beta_feedback_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.RateReview,
                                            contentDescription = "Questionnaire Bêta & Suggestions",
                                            tint = Color.White
                                        )
                                    }
                                    IconButton(
                                        onClick = onOpenTutorial,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("pro_open_tutorial_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.HelpOutline,
                                            contentDescription = "Ouvrir le tutoriel",
                                            tint = Color.White
                                        )
                                    }
                                    IconButton(
                                        onClick = onEditProProfile,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Modifier la fiche Pro",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }

                            // Badges certifications Pro
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ProBadgePill(
                                    if (userProfile.isProSubscribed) "⭐ PRO PAYANT ACTIF"
                                    else "💼 Pro Gratuit (${myOffers.count { it.isActive }}/1 offre)"
                                )
                                if (userProfile.proHasAcaced) {
                                    ProBadgePill("🎓 ACACED Vérifié")
                                }
                                if (userProfile.proHasRcProInsurance) {
                                    ProBadgePill("🛡️ RC Pro")
                                }
                                if (userProfile.proSiretNumber.isNotBlank()) {
                                    ProBadgePill("🏢 SIRET ${userProfile.proSiretNumber.take(14)}")
                                }
                                if (userProfile.proHasVehicle) {
                                    ProBadgePill("🚗 Véhiculé")
                                }
                                if (userProfile.proExperienceYears.isNotBlank()) {
                                    ProBadgePill("⭐ ${userProfile.proExperienceYears} d'exp.")
                                }
                            }

                            if (!userProfile.isProSubscribed) {
                                Surface(
                                    onClick = onOpenProSubscription,
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFF59E0B),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("pro_workspace_upgrade_btn")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "⭐ Passer Pro Payant : offres illimitées & mise en avant",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E293B),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "Voir →",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF1E293B)
                                        )
                                    }
                                }
                            }

                            // KPIs du Carnet de RDV
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ProKpiBox(
                                    value = confirmedOrOngoingCount.toString(),
                                    label = "RDV actifs",
                                    modifier = Modifier.weight(1f)
                                )
                                ProKpiBox(
                                    value = pendingCount.toString(),
                                    label = "Demandes",
                                    modifier = Modifier.weight(1f)
                                )
                                ProKpiBox(
                                    value = completedCount.toString(),
                                    label = "Terminés",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Raccourcis terrain Pro
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilledTonalButton(
                            onClick = { isCreateOfferOpen = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("pro_publish_offer_shortcut")
                        ) {
                            Icon(Icons.Default.AddBusiness, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Publier une offre", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    item {
                        FilledTonalButton(
                            onClick = { liveReportInitialDog = "" },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("pro_live_report_shortcut")
                        ) {
                            Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Rapport de garde", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = onOpenOneHandWalkMode,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("pro_one_hand_walk_shortcut")
                        ) {
                            Icon(Icons.Default.PanTool, contentDescription = null, modifier = Modifier.size(18.dp), tint = proTeal)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Laisse en main", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = proTeal)
                        }
                    }
                }
            }

            // #20. Tableau de bord Revenus & Historique Pro + Export CSV
            item {
                ProRevenueDashboardCard(
                    businessName = userProfile.proBusinessName.ifBlank { userProfile.firstName.ifBlank { "Mon activité Pro" } },
                    appointments = appointments
                )
            }

            // #16. Calendrier interactif par créneaux horaires (Semaine / Mois)
            item {
                ProWeeklyScheduleCard(
                    appointments = appointments,
                    blockedSlots = userProfile.proBlockedSlots,
                    onToggleBlockedSlot = onToggleBlockedSlot
                )
            }

            // Titre Carnet de RDV + Filtres
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📅 Mon Carnet de RDV (${visibleAppointments.size})",
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp
                        )
                        TextButton(onClick = { isAddAppointmentOpen = true }) {
                            Text("+ Ajouter", fontWeight = FontWeight.Bold, color = proTeal)
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedFilter == null,
                                onClick = { selectedFilter = null },
                                label = { Text("Tous (${appointments.size})", fontSize = 11.sp) }
                            )
                        }
                        items(ProAppointmentStatus.entries) { status ->
                            val count = appointments.count { it.status == status }
                            FilterChip(
                                selected = selectedFilter == status,
                                onClick = { selectedFilter = if (selectedFilter == status) null else status },
                                label = { Text("${status.emoji} ${status.label} ($count)", fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }

            // Liste des RDV
            if (visibleAppointments.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("📅🐾", fontSize = 36.sp)
                            Text(
                                text = "Aucun rendez-vous dans cette vue",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Ajoutez vos réservations clients manuellement ou recevez directement les demandes depuis vos offres Pet-Sitting.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { isAddAppointmentOpen = true },
                                colors = ButtonDefaults.buttonColors(containerColor = proTeal),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Planifier un RDV ➕", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(visibleAppointments, key = { it.id }) { appt ->
                    ProAppointmentCard(
                        appointment = appt,
                        onAccept = { onUpdateAppointmentStatus(appt.id, ProAppointmentStatus.CONFIRME) },
                        onDecline = { onUpdateAppointmentStatus(appt.id, ProAppointmentStatus.ANNULE) },
                        onStart = { onUpdateAppointmentStatus(appt.id, ProAppointmentStatus.EN_COURS) },
                        onFinish = { onUpdateAppointmentStatus(appt.id, ProAppointmentStatus.TERMINE) },
                        onSendReport = { liveReportInitialDog = appt.dogName },
                        onCall = {
                            if (appt.clientPhone.isNotBlank()) {
                                try {
                                    context.startActivity(
                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:${appt.clientPhone.replace(" ", "")}"))
                                    )
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Tél : ${appt.clientPhone}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onChat = { onOpenClientChat(appt) },
                        onDelete = { onDeleteAppointment(appt.id) }
                    )
                }
            }

            // Section Mes Offres Pet-Sitting publiées
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💼 Mes Offres visibles (${myOffers.size})",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                    TextButton(onClick = { isCreateOfferOpen = true }) {
                        Text("+ Nouvelle offre", fontWeight = FontWeight.Bold, color = proTeal)
                    }
                }
            }

            if (myOffers.isEmpty()) {
                item {
                    OutlinedCard(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Aucune offre publiée pour le moment", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                "Publiez vos tarifs (balade 30 min, visite, garde à domicile) pour recevoir des demandes de RDV des maîtres près de chez vous.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { isCreateOfferOpen = true },
                                colors = ButtonDefaults.buttonColors(containerColor = proTeal),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Créer ma première offre 💼", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(myOffers, key = { it.id }) { offer ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, proTeal.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(offer.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        "${offer.serviceType.emoji} ${offer.serviceType.label} • ${offer.priceDisplay.ifBlank { "Sur devis" }}",
                                        fontSize = 11.sp,
                                        color = proTeal,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Switch(
                                    checked = offer.isActive,
                                    onCheckedChange = { onToggleOfferActive(offer.id, it) }
                                )
                            }
                            if (offer.availableTimeSlots.isNotEmpty()) {
                                Text(
                                    "⏰ ${offer.availableTimeSlots.joinToString(", ")}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { onDeleteOffer(offer.id) }) {
                                    Text("Supprimer", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            // Derniers rapports de garde envoyés
            val myReports = liveSittingReports.filter { it.sitterId == currentUserId }
            if (myReports.isNotEmpty()) {
                item {
                    Text("📋 Mes derniers rapports envoyés", fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
                items(myReports.take(5), key = { it.id }) { report ->
                    LiveSittingReportCard(report = report)
                }
            }
        }
    }

    if (isAddAppointmentOpen) {
        AddProAppointmentDialog(
            defaultSector = userProfile.proInterventionSectors.ifBlank { userProfile.locality },
            defaultPrice = userProfile.proRateSummary,
            onConfirm = { client, phone, dog, breed, svc, date, slot, sec, price, notes ->
                onCreateAppointment(client, phone, dog, breed, svc, date, slot, sec, price, notes)
                isAddAppointmentOpen = false
            },
            onDismiss = { isAddAppointmentOpen = false }
        )
    }

    if (isCreateOfferOpen) {
        CreatePetSittingOfferDialog(
            defaultBusinessName = userProfile.proBusinessName.ifBlank { "${userProfile.firstName} Pet-Sitting" },
            defaultSector = userProfile.proInterventionSectors.ifBlank { userProfile.locality },
            onDismiss = { isCreateOfferOpen = false },
            onPublish = { type, title, business, sec, price, avail, sizes, desc, p30, pVisit, pSit, slots ->
                onPublishPetSittingOffer(type, title, business, sec, price, avail, sizes, desc, p30, pVisit, pSit, slots)
                isCreateOfferOpen = false
            }
        )
    }

    liveReportInitialDog?.let { dogDefault ->
        PublishLiveSittingReportDialog(
            initialDogName = dogDefault,
            onPublish = onPublishLiveSittingReport,
            onDismiss = { liveReportInitialDog = null }
        )
    }
}

@Composable
private fun ProBadgePill(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.White.copy(alpha = 0.18f)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ProKpiBox(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.16f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.White)
            Text(label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.9f))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProAppointmentCard(
    appointment: ProAppointment,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onStart: () -> Unit,
    onFinish: () -> Unit,
    onSendReport: () -> Unit,
    onCall: () -> Unit,
    onChat: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = Color(appointment.status.badgeColorHex)
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pro_appointment_card_${appointment.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${appointment.status.emoji} ${appointment.status.label}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (appointment.priceLabel.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = appointment.priceLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Supprimer le RDV", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(appointment.serviceType.emoji, fontSize = 22.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${appointment.dogName.ifBlank { "Chien" }}${if (appointment.dogBreed.isNotBlank()) " (${appointment.dogBreed})" else ""} • ${appointment.clientName}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "${appointment.serviceType.label} • 📅 ${appointment.dateDisplay} ${if (appointment.timeSlot.isNotBlank()) "• ⏰ ${appointment.timeSlot}" else ""}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (appointment.sector.isNotBlank()) {
                Text("📍 ${appointment.sector}", fontSize = 11.sp, color = Color(0xFF0F766E), fontWeight = FontWeight.SemiBold)
            }

            if (appointment.notes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "📝 Consignes : ${appointment.notes}",
                        fontSize = 11.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            // #17 & #18. Passeport de garde transmis automatiquement & Contrat numérique
            if (appointment.passportSummary.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0F766E).copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color(0xFF0F766E).copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("🪪 Passeport de garde reçu", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF0F766E))
                        Text(appointment.passportSummary, fontSize = 10.sp)
                    }
                }
            }

            if (appointment.clientConfirmedContract || appointment.emergencyVetAuthorized) {
                Text(
                    text = buildString {
                        if (appointment.clientConfirmedContract) append("📄 Devis & Contrat signés")
                        if (appointment.clientConfirmedContract && appointment.emergencyVetAuthorized) append(" • ")
                        if (appointment.emergencyVetAuthorized) append("🏥 Soins véto d'urgence autorisés")
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                when (appointment.status) {
                    ProAppointmentStatus.DEMANDE -> {
                        Button(
                            onClick = onAccept,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Text("Accepter ✅", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onDecline,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Text("Refuser", fontSize = 11.sp, color = PassRed)
                        }
                    }
                    ProAppointmentStatus.CONFIRME -> {
                        Button(
                            onClick = onStart,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Text("Démarrer la garde 🦮", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    ProAppointmentStatus.EN_COURS -> {
                        Button(
                            onClick = onSendReport,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Text("Rapport en direct 📋", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onFinish,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Text("Terminer 🏁", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {}
                }

                if (appointment.clientPhone.isNotBlank()) {
                    OutlinedButton(
                        onClick = onCall,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 40.dp)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Appeler", fontSize = 11.sp)
                    }
                }
                if (appointment.clientId.isNotBlank()) {
                    OutlinedButton(
                        onClick = onChat,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 40.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Chat", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AddProAppointmentDialog(
    defaultSector: String,
    defaultPrice: String,
    onConfirm: (
        clientName: String,
        clientPhone: String,
        dogName: String,
        dogBreed: String,
        serviceType: PetSittingServiceType,
        dateDisplay: String,
        timeSlot: String,
        sector: String,
        priceLabel: String,
        notes: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var clientName by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var dogName by remember { mutableStateOf("") }
    var dogBreed by remember { mutableStateOf("") }
    var serviceType by remember { mutableStateOf(PetSittingServiceType.PROMENADE_PRO) }
    var dateDisplay by remember { mutableStateOf("Demain") }
    var timeSlot by remember { mutableStateOf("14h00 - 15h00") }
    var sector by remember { mutableStateOf(defaultSector) }
    var priceLabel by remember { mutableStateOf(defaultPrice.ifBlank { "18 €" }) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("📅 Nouveau Rendez-vous Pro", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = clientName, onValueChange = { clientName = it }, label = { Text("Nom du client *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("pro_rdv_client_input"))
                OutlinedTextField(value = clientPhone, onValueChange = { clientPhone = it }, label = { Text("Téléphone client") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = dogName, onValueChange = { dogName = it }, label = { Text("Nom du chien *") }, singleLine = true, modifier = Modifier.weight(1f).testTag("pro_rdv_dog_input"))
                    OutlinedTextField(value = dogBreed, onValueChange = { dogBreed = it }, label = { Text("Race") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Text("Prestation :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PetSittingServiceType.entries) { svc ->
                        FilterChip(
                            selected = serviceType == svc,
                            onClick = { serviceType = svc },
                            label = { Text("${svc.emoji} ${svc.label}", fontSize = 10.sp) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = dateDisplay, onValueChange = { dateDisplay = it }, label = { Text("Date") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = timeSlot, onValueChange = { timeSlot = it }, label = { Text("Créneau") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = sector, onValueChange = { sector = it }, label = { Text("Secteur") }, singleLine = true, modifier = Modifier.weight(1.4f))
                    OutlinedTextField(value = priceLabel, onValueChange = { priceLabel = it }, label = { Text("Tarif") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Consignes (repas, médicaments, laisse...)") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (clientName.isNotBlank() && dogName.isNotBlank()) {
                        onConfirm(clientName, clientPhone, dogName, dogBreed, serviceType, dateDisplay, timeSlot, sector, priceLabel, notes)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                modifier = Modifier.testTag("confirm_pro_rdv_button")
            ) { Text("Ajouter au Carnet", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}

@Composable
private fun ProRevenueDashboardCard(
    businessName: String,
    appointments: List<ProAppointment>
) {
    val context = LocalContext.current
    val summary = remember(appointments) {
        com.example.data.ExtendedDogDateData.computeProRevenueSummary(appointments)
    }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFF0F766E).copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth().testTag("pro_revenue_dashboard_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("💶 Revenus & Historique Micro-Entreprise", fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color(0xFF0F766E))
                    Text("Suivi mensuel basé sur vos prestations terminées", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalButton(
                    onClick = {
                        val csv = com.example.data.ExtendedDogDateData.buildProRevenueCsv(businessName, appointments)
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_SUBJECT, "Export Comptabilité DogDate Pro - $businessName")
                            putExtra(Intent.EXTRA_TEXT, csv)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Exporter mon bilan Pro (CSV)"))
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 40.dp)
                ) {
                    Text("📤 Export CSV", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFE8F5E9), modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${summary.estimatedRevenueEur} €", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFF1B5E20))
                        Text("CA estimé", fontSize = 10.sp, color = Color(0xFF1B5E20))
                    }
                }
                Surface(shape = RoundedCornerShape(12.dp), color = DogTealContainer, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${summary.estimatedHours} h", fontWeight = FontWeight.Black, fontSize = 16.sp, color = DogTealDark)
                        Text("Heures garde", fontSize = 10.sp, color = DogTealDark)
                    }
                }
                Surface(shape = RoundedCornerShape(12.dp), color = DogAmberLight, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${summary.completedCount}/${summary.totalAppointments}", fontWeight = FontWeight.Black, fontSize = 16.sp, color = DogAmberDark)
                        Text("RDV terminés", fontSize = 10.sp, color = DogAmberDark)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProWeeklyScheduleCard(
    appointments: List<ProAppointment>,
    blockedSlots: Set<String>,
    onToggleBlockedSlot: (String) -> Unit
) {
    var viewMode by remember { mutableStateOf("SEMAINE") }
    val days = listOf("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim")
    val periods = listOf("Matin", "Midi", "Soir")

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("pro_weekly_schedule_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🗓️ Grille de disponibilités Pro", fontWeight = FontWeight.Black, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(selected = viewMode == "SEMAINE", onClick = { viewMode = "SEMAINE" }, label = { Text("Semaine", fontSize = 10.sp) })
                    FilterChip(selected = viewMode == "MOIS", onClick = { viewMode = "MOIS" }, label = { Text("Mois", fontSize = 10.sp) })
                }
            }
            Text(
                text = if (viewMode == "SEMAINE") "Touchez un créneau pour le bloquer 🔒 ou le libérer 🟢 (les RDV confirmés restent réservés 📅)."
                else "Aperçu mensuel : ${appointments.count { it.status != ProAppointmentStatus.ANNULE }} créneau(x) réservé(s) et ${blockedSlots.size} créneau(x) bloqué(s).",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            periods.forEach { period ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(period, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp))
                    days.forEach { day ->
                        val slotKey = "${day}_$period"
                        val isBooked = appointments.any {
                            it.status != ProAppointmentStatus.ANNULE &&
                                (it.dateDisplay.contains(day, ignoreCase = true) || it.timeSlot.contains(period, ignoreCase = true))
                        }
                        val isBlocked = slotKey in blockedSlots
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                isBooked -> Color(0xFF0F766E).copy(alpha = 0.18f)
                                isBlocked -> Color(0xFFFFEBEE)
                                else -> Color(0xFFE8F5E9)
                            },
                            onClick = { if (!isBooked) onToggleBlockedSlot(slotKey) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(day, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = when {
                                        isBooked -> "📅"
                                        isBlocked -> "🔒"
                                        else -> "🟢"
                                    },
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookPetSittingDialog(
    offer: PetSittingOffer,
    defaultDogName: String,
    defaultDogBreed: String,
    carePassport: DogCarePassport = DogCarePassport(),
    onConfirmBooking: (dogName: String, dogBreed: String, dateDisplay: String, timeSlot: String, notes: String, contractAccepted: Boolean, emergencyVetAuthorized: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var dogName by remember { mutableStateOf(defaultDogName) }
    var dogBreed by remember { mutableStateOf(defaultDogBreed) }
    var dateDisplay by remember { mutableStateOf("Samedi prochain") }
    var timeSlot by remember { mutableStateOf(offer.availableTimeSlots.firstOrNull() ?: "Matin (9h-11h)") }
    var notes by remember { mutableStateOf("") }
    var contractAccepted by remember { mutableStateOf(true) }
    var emergencyVetAuthorized by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("📅 Réserver un RDV Pet-Sitting", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${offer.businessName.ifBlank { offer.providerName }} • ${offer.serviceType.emoji} ${offer.serviceType.label} (${offer.priceDisplay.ifBlank { "Sur devis" }})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0F766E)
                )
                OutlinedTextField(value = dogName, onValueChange = { dogName = it }, label = { Text("Nom de votre chien *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dogBreed, onValueChange = { dogBreed = it }, label = { Text("Race") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Absence ou occasion rapide :", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(com.example.data.ExtendedDogDateData.EVENING_SITTING_OCCASIONS) { occ ->
                        FilterChip(
                            selected = timeSlot == occ.defaultSchedule,
                            onClick = {
                                timeSlot = occ.defaultSchedule
                                if (notes.isBlank()) notes = "${occ.emoji} ${occ.label} — ${occ.tip}"
                            },
                            label = { Text("${occ.emoji} ${occ.label}", fontSize = 10.sp) }
                        )
                    }
                }
                OutlinedTextField(value = dateDisplay, onValueChange = { dateDisplay = it }, label = { Text("Date souhaitée") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (offer.availableTimeSlots.isNotEmpty()) {
                    Text("Créneaux proposés par le Pro :", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(offer.availableTimeSlots) { slot ->
                            FilterChip(
                                selected = timeSlot == slot,
                                onClick = { timeSlot = slot },
                                label = { Text(slot, fontSize = 10.sp) }
                            )
                        }
                    }
                }
                OutlinedTextField(value = timeSlot, onValueChange = { timeSlot = it }, label = { Text("Horaire souhaité") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Consignes ou précisions pour le Pet-Sitter") }, maxLines = 3, modifier = Modifier.fillMaxWidth())

                // #17. Aperçu du Passeport de garde transmis automatiquement
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0F766E).copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color(0xFF0F766E).copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("🪪 Passeport de garde transmis au Pro :", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF0F766E))
                        Text("Véto : ${carePassport.vetName.ifBlank { "Non renseigné (à compléter dans Outils Santé)" }}", fontSize = 10.sp)
                        Text("Repas : ${carePassport.kibbleGramsPerDay} • Allergies : ${carePassport.allergies}", fontSize = 10.sp)
                    }
                }

                // #18. Contrat & Devis récapitulatif numérique
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = contractAccepted, onCheckedChange = { contractAccepted = it })
                    Text("Je valide le devis (${offer.priceDisplay.ifBlank { "selon accord" }}) et le contrat de garde numérique", fontSize = 11.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = emergencyVetAuthorized, onCheckedChange = { emergencyVetAuthorized = it })
                    Text("J'autorise les soins vétérinaires d'urgence si nécessaire", fontSize = 11.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmBooking(
                        dogName.ifBlank { "Mon toutou" },
                        dogBreed,
                        dateDisplay.ifBlank { "À convenir" },
                        timeSlot,
                        notes,
                        contractAccepted,
                        emergencyVetAuthorized
                    )
                    onDismiss()
                },
                enabled = contractAccepted,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                modifier = Modifier.testTag("confirm_client_petsit_booking_button")
            ) { Text("Signer & Envoyer le RDV 📅", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}
