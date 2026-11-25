package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DatingProfile

@Composable
fun ReportAndSurveillanceDialog(
    targetProfile: DatingProfile,
    onConfirmReport: (reason: String, details: String) -> Unit,
    onDismiss: () -> Unit
) {
    val reasons = listOf(
        "Comportement inapproprié ou harcèlement",
        "Chien agressif non signalé (Ruban jaune manquant)",
        "Faux profil ou usurpation d'identité",
        "Démarchage commercial sans Compte Pro",
        "Propos offensants ou dangereux",
        "Autre motif de vigilance"
    )
    var selectedReason by remember { mutableStateOf(reasons.first()) }
    var detailsText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Flag,
                contentDescription = "Signaler et surveiller",
                tint = Color(0xFFC62828),
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Signaler & placer sous surveillance",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFEBEE),
                    border = BorderStroke(1.dp, Color(0xFFEF9A9A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = null,
                            tint = Color(0xFFB71C1C),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Le profil de ${targetProfile.human.name} sera signalé au superviseur et immédiatement placé sous surveillance renforcée.",
                            fontSize = 11.5.sp,
                            color = Color(0xFFB71C1C),
                            lineHeight = 16.sp
                        )
                    }
                }

                Text(
                    text = "Motif du signalement :",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    reasons.forEach { reason ->
                        val isSelected = selectedReason == reason
                        Surface(
                            onClick = { selectedReason = reason },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) Color(0xFFC62828) else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedReason = reason },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFC62828))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = reason,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = detailsText,
                    onValueChange = { detailsText = it },
                    label = { Text("Précisions pour le superviseur (optionnel)") },
                    placeholder = { Text("Lieu, date ou description factuelle...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("report_surveillance_details_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmReport(selectedReason, detailsText.trim())
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFC62828),
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("confirm_report_surveillance_button")
            ) {
                Text("Signaler & Surveiller", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_report_surveillance_button")
            ) {
                Text("Annuler")
            }
        },
        modifier = Modifier.testTag("report_surveillance_dialog")
    )
}
