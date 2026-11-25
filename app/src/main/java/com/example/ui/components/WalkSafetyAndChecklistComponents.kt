package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.DogDatingData
import com.example.model.SafetyWalkSession
import com.example.model.TrustedSafetyContact
import com.example.ui.theme.*

@Composable
fun SafetyWalkDialog(
    partnerName: String,
    defaultLocation: String,
    defaultDateTime: String,
    savedTrustedContact: TrustedSafetyContact,
    activeSessions: List<SafetyWalkSession>,
    onStartSession: (partnerName: String, location: String, dateTime: String, contactName: String, contactPhone: String, expectedDurationMinutes: Int) -> Unit,
    onConfirmReturnedSafely: (sessionId: String) -> Unit,
    onTriggerDeadManAlert: (sessionId: String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var contactName by remember { mutableStateOf(savedTrustedContact.name) }
    var contactPhone by remember { mutableStateOf(savedTrustedContact.phone) }
    var location by remember { mutableStateOf(defaultLocation.ifBlank { "Parc du Thabor (Rennes)" }) }
    var dateTime by remember { mutableStateOf(defaultDateTime.ifBlank { "Aujourd'hui" }) }
    var expectedDurationMinutes by remember { mutableIntStateOf(90) }

    val ongoingSession = activeSessions.firstOrNull { !it.returnedSafely }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = DogTealSecondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("🛡️ Balade en sécurité", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                if (ongoingSession != null) {
                    val deadlineMillis = ongoingSession.expectedReturnMillis ?: 0L
                    val isOverdue = deadlineMillis > 0L && System.currentTimeMillis() > deadlineMillis
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isOverdue || ongoingSession.deadManAlertTriggered) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                        border = BorderStroke(1.dp, if (isOverdue || ongoingSession.deadManAlertTriggered) Color(0xFFC62828) else Color(0xFF2E7D32)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Balade sécurisée active avec ${ongoingSession.partnerName}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isOverdue) Color(0xFFB71C1C) else Color(0xFF1B5E20)
                            )
                            Text(
                                text = "📍 ${ongoingSession.location} • 🕒 ${ongoingSession.dateTime}" +
                                    if (ongoingSession.expectedReturnDisplay.isNotBlank()) " • Retour prévu à ${ongoingSession.expectedReturnDisplay}" else "",
                                fontSize = 11.sp
                            )
                            if (isOverdue || ongoingSession.deadManAlertTriggered) {
                                Text(
                                    text = "⏰ Heure de retour dépassée ! Confirmez que tout va bien ou alertez votre proche.",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB71C1C)
                                )
                            }
                            Button(
                                onClick = {
                                    onConfirmReturnedSafely(ongoingSession.id)
                                    if (ongoingSession.contactPhone.isNotBlank()) {
                                        val smsBody = "Coucou ${ongoingSession.contactName}, je suis bien rentré(e) de ma balade DogDate avec ${ongoingSession.partnerName} !"
                                        try {
                                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                                data = Uri.parse("smsto:${ongoingSession.contactPhone}")
                                                putExtra("sms_body", smsBody)
                                            }
                                            context.startActivity(intent)
                                        } catch (_: Exception) {}
                                    }
                                    Toast.makeText(context, "Super ! Retour confirmé en sécurité ✅", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("confirm_returned_safely_button")
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Je suis bien rentré(e) ✅", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    onTriggerDeadManAlert(ongoingSession.id)
                                    val alertText = "🚨 ALERTE SÉCURITÉ DogDate : je n'ai pas confirmé mon retour de balade avec ${ongoingSession.partnerName} à ${ongoingSession.location}. Merci de me contacter !"
                                    try {
                                        if (ongoingSession.contactPhone.isNotBlank()) {
                                            context.startActivity(
                                                Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${ongoingSession.contactPhone}")).apply {
                                                    putExtra("sms_body", alertText)
                                                }
                                            )
                                        } else {
                                            context.startActivity(
                                                Intent.createChooser(
                                                    Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, alertText)
                                                    },
                                                    "Alerter un proche"
                                                )
                                            )
                                        }
                                    } catch (_: Exception) {}
                                },
                                border = BorderStroke(1.dp, Color(0xFFC62828)),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                            ) {
                                Text("🚨 Alerte retard / Prévenir mon proche", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                            }
                        }
                    }
                }

                Text(
                    text = "Avant une première rencontre, partagez en 1 clic le lieu, l'heure et le prénom de votre binôme ($partnerName) et activez le minuteur automatique de retour.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = contactName,
                    onValueChange = { contactName = it },
                    label = { Text("Prénom du proche de confiance") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("safety_contact_name_input")
                )
                OutlinedTextField(
                    value = contactPhone,
                    onValueChange = { contactPhone = it },
                    label = { Text("Téléphone du proche (SMS)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("safety_contact_phone_input")
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Lieu du rendez-vous") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateTime,
                    onValueChange = { dateTime = it },
                    label = { Text("Date & Heure") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("⏱️ Minuteur sécurité (Dead man's switch) :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(45 to "45 min", 90 to "1h30", 120 to "2h00").forEach { (mins, lbl) ->
                        FilterChip(
                            selected = expectedDurationMinutes == mins,
                            onClick = { expectedDurationMinutes = mins },
                            label = { Text(lbl, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Button(
                    onClick = {
                        onStartSession(partnerName, location, dateTime, contactName, contactPhone, expectedDurationMinutes)
                        val shareMsg = "🐾 Balade DogDate en sécurité : je retrouve $partnerName à « $location » ($dateTime). Minuteur retour prévu sous $expectedDurationMinutes min !"
                        try {
                            if (contactPhone.isNotBlank()) {
                                val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("smsto:${contactPhone.trim()}")
                                    putExtra("sms_body", shareMsg)
                                }
                                context.startActivity(smsIntent)
                            } else {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareMsg)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Partager ma balade en sécurité"))
                            }
                        } catch (_: Exception) {
                            Toast.makeText(context, "Session enregistrée pour votre proche ✅", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("share_safety_walk_button")
                ) {
                    Text("Partager + Activer minuteur 🛡️", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FirstMeetupChecklistDialog(
    onDismiss: () -> Unit
) {
    val items = DogDatingData.FIRST_MEETUP_CHECKLIST
    var checkedIds by remember { mutableStateOf(setOf<String>()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📋 Guide 1ère rencontre canine", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                Text(
                    text = "Réflexes express pour une première présentation sereine entre deux toutous :",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                items.forEach { item ->
                    val isChecked = item.id in checkedIds
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isChecked) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, if (isChecked) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                checkedIds = if (isChecked) checkedIds - item.id else checkedIds + item.id
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = {
                                    checkedIds = if (isChecked) checkedIds - item.id else checkedIds + item.id
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "${item.emoji} ${item.title}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = item.tip,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("close_meetup_checklist_button")
                ) {
                    Text("C'est noté ! (${checkedIds.size}/${items.size})", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
