package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.window.DialogProperties
import com.example.model.DogHelpType
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealSecondary

@Composable
fun CreateSittingHelpDialog(
    userDogName: String,
    onDismiss: () -> Unit,
    onCreate: (helpType: DogHelpType, sector: String, dateDisplay: String, message: String) -> Unit
) {
    val context = LocalContext.current
    var selectedType by remember { mutableStateOf(DogHelpType.DEPANNAGE_BALADE) }
    var sector by remember { mutableStateOf("Rennes (Gayeulles / Fougères)") }
    var dateDisplay by remember { mutableStateOf("Demain après-midi") }
    var message by remember { mutableStateOf("") }

    val rennesSectors = listOf(
        "Rennes (Gayeulles / Fougères)",
        "Rennes (Prairies Saint-Martin)",
        "Rennes (Centre / Thabor)",
        "Rennes (Villejean / Beauregard)",
        "Rennes (Bréquigny / Sud)",
        "Rennes (Mail François Mitterrand)",
        "Rennes Métropole (Cesson / Saint-Grégoire)"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.85f)
                .testTag("create_sitting_help_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Demande d'Entraide Canin",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Dépanne-balade ou garde entre maîtres rennais",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Choix du type d'entraide
                    Text("Type d'entraide :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DogHelpType.entries) { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                label = { Text("${type.emoji} ${type.label}", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(type.colorHex).copy(alpha = 0.18f),
                                    selectedLabelColor = Color(type.colorHex)
                                )
                            )
                        }
                    }

                    // 2. Secteur de Rennes
                    Text("Secteur à Rennes :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(rennesSectors) { sec ->
                            FilterChip(
                                selected = sector == sec,
                                onClick = { sector = sec },
                                label = { Text(sec.substringAfter("Rennes (").substringBefore(")").ifBlank { sec }, fontSize = 11.sp) }
                            )
                        }
                    }

                    // 3. Date et créneau
                    OutlinedTextField(
                        value = dateDisplay,
                        onValueChange = { dateDisplay = it },
                        label = { Text("Date ou créneau souhaité") },
                        placeholder = { Text("Ex: Samedi 14h-17h, Demain matin...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // 4. Message / Précisions
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Votre message aux maîtres du quartier") },
                        placeholder = {
                            Text(
                                if (selectedType == DogHelpType.PROPOSITION_AIDE)
                                    "Ex: Je fais une balade de 1h30 aux Gayeulles, je peux emmener un copain joueur !"
                                else
                                    "Ex: Bloqué(e) au travail, besoin d'une balade de 30 min pour mon toutou. Entente parfaite avec les autres chiens."
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5
                    )

                    // Notice de confiance
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = "💡 L'entraide DogDate repose sur la confiance mutuelle. Privilégiez les maîtres ayant déjà effectué des balades en duo ou certifiés avec un chien sociable.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp),
                            lineHeight = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Annuler")
                    }

                    Button(
                        onClick = {
                            if (message.isBlank()) {
                                Toast.makeText(context, "Veuillez écrire un court message explicatif", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            onCreate(selectedType, sector, dateDisplay, message.trim())
                            Toast.makeText(context, "Demande d'entraide publiée avec succès ! 🤝", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Publier l'annonce")
                    }
                }
            }
        }
    }
}
