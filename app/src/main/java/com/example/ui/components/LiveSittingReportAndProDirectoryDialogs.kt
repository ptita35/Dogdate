package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.DogDatingData
import com.example.model.LiveSittingReport
import com.example.ui.theme.*

@Composable
fun PublishLiveSittingReportDialog(
    onPublish: (dogName: String, mealTaken: Boolean, walkDone: Boolean, pottyOk: Boolean, moodNote: String, photoUri: String?) -> Unit,
    onDismiss: () -> Unit,
    initialDogName: String = ""
) {
    var dogName by remember(initialDogName) { mutableStateOf(initialDogName) }
    var mealTaken by remember { mutableStateOf(true) }
    var walkDone by remember { mutableStateOf(true) }
    var pottyOk by remember { mutableStateOf(true) }
    var moodNote by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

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
                    Text("📋 Rapport de garde en direct", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                OutlinedTextField(
                    value = dogName,
                    onValueChange = { dogName = it },
                    label = { Text("Nom du chien gardé") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("live_report_dog_name_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🥣 Repas pris", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = mealTaken, onCheckedChange = { mealTaken = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🦮 Balade effectuée", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = walkDone, onCheckedChange = { walkDone = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("✅ Besoins OK", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = pottyOk, onCheckedChange = { pottyOk = it })
                }

                OutlinedTextField(
                    value = moodNote,
                    onValueChange = { moodNote = it },
                    label = { Text("Petit mot pour le propriétaire") },
                    placeholder = { Text("Ex: Super forme ! Grande balade aux Prairies Saint-Martin.") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (photoUri != null) "Photo prête ✅" else "Joindre une photo du toutou 📸")
                }

                Button(
                    onClick = {
                        onPublish(dogName, mealTaken, walkDone, pottyOk, moodNote, photoUri)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("publish_live_sitting_report_button")
                ) {
                    Text("Envoyer le rapport en direct 💼", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun LiveSittingReportCard(
    report: LiveSittingReport,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDFA)),
        border = BorderStroke(1.dp, Color(0xFF0F766E).copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("📋 Suivi en direct • ${report.dogName}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F766E))
                Text("${report.sitterName} • ${report.timestampDisplay}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = {},
                    leadingIcon = { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (report.mealTaken) Color(0xFF2E7D32) else Color.Gray) },
                    label = { Text(if (report.mealTaken) "Repas OK" else "Pas mangé", fontSize = 10.sp) }
                )
                AssistChip(
                    onClick = {},
                    leadingIcon = { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (report.walkDone) Color(0xFF2E7D32) else Color.Gray) },
                    label = { Text(if (report.walkDone) "Balade OK" else "À sortir", fontSize = 10.sp) }
                )
                AssistChip(
                    onClick = {},
                    leadingIcon = { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (report.pottyOk) Color(0xFF2E7D32) else Color.Gray) },
                    label = { Text(if (report.pottyOk) "Besoins OK" else "En attente", fontSize = 10.sp) }
                )
            }
            if (report.moodNote.isNotBlank()) {
                Text(report.moodNote, fontSize = 12.sp)
            }
            if (!report.photoUri.isNullOrBlank()) {
                AsyncImage(
                    model = report.photoUri,
                    contentDescription = "Photo de garde de ${report.dogName}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(10.dp))
                )
            }
        }
    }
}

@Composable
fun AddLocalProfessionalDialog(
    onAdd: (name: String, category: String, sector: String, phone: String, address: String, description: String, rating: Float) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Vétérinaire") }
    var sector by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val categories = listOf("Vétérinaire", "Ostéopathe Canin", "Toiletteur Canin", "Éducateur Canin & Comportementaliste")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🎖️ Recommander un Pro local", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Partagez un vétérinaire, ostéo, toiletteur ou éducateur bienveillant près de chez vous.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                categories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat, fontSize = 11.sp) }
                    )
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom du cabinet / professionnel") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sector, onValueChange = { sector = it }, label = { Text("Ville / Secteur (ex: Lyon, Paris, Bordeaux...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Adresse") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Téléphone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Pourquoi vous le recommandez") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(name, category, sector, phone, address, description, 5.0f)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary)
            ) {
                Text("Ajouter à l'annuaire")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}
