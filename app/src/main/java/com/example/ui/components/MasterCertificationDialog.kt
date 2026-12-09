package com.example.ui.components

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.ui.theme.*
import com.example.utils.BackgroundEmailHelper
import com.example.utils.ImageStorageHelper

@Composable
fun MasterCertificationDialog(
    currentPhotoUri: String?,
    currentText: String,
    userName: String = "Maître DogDate",
    userEmail: String = "",
    dogName: String = "",
    senderUserId: String = "",
    userLocality: String = "",
    userLatitude: Double? = null,
    userLongitude: Double? = null,
    onDismiss: () -> Unit,
    onConfirmCertification: (photoUri: String, text: String) -> Unit
) {
    val context = LocalContext.current
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var photoUriString by remember { mutableStateOf(currentPhotoUri ?: "") }
    var certText by remember { mutableStateOf(if (currentText.isNotBlank()) currentText else "DogDate 18+ - Maître certifié et bienveillant") }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            capturedBitmap = bitmap
            val savedUri = ImageStorageHelper.saveBitmapToInternalStorage(context, bitmap, prefix = "certif_selfie")
            if (savedUri != null) {
                photoUriString = savedUri
                Toast.makeText(context, "Photo de certification enregistrée !", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.90f)
                .clip(RoundedCornerShape(24.dp))
                .testTag("master_certification_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(DogTealContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🛡️", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Certification du Compte",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Badge 'Maître Certifié' (Optionnel)",
                                fontSize = 12.sp,
                                color = DogTealSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_certif_dialog")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DogTealContainer.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("✨", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Pourquoi devenir Maître Certifié ?",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = DogTealDark
                                )
                            }
                            Text(
                                text = "Le badge 'Maître Certifié 🛡️' apparaît sur votre profil, renforce la vérification d'identité et de majorité (18+) auprès de notre équipe et multiplie par 3 les chances de réponses !",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Comment faire : Prenez-vous en photo (selfie caméra en direct) avec un mot manuscrit « DogDate 18+ » pour valider votre identité et votre majorité.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = DogTealDark
                            )
                        }
                    }

                    // Zone d'aperçu / capture photo
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .border(1.dp, DogTealSecondary.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            capturedBitmap != null -> {
                                Image(
                                    bitmap = capturedBitmap!!.asImageBitmap(),
                                    contentDescription = "Photo selfie de certification",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            photoUriString.isNotBlank() -> {
                                AsyncImage(
                                    model = photoUriString,
                                    contentDescription = "Photo de certification",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            else -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text("📸", fontSize = 36.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Aucune photo de certification prise pour l'instant",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    // Bouton de prise de photo par caméra
                    Button(
                        onClick = { cameraLauncher.launch(null) },
                        colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("take_certif_selfie_button")
                    ) {
                        Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (photoUriString.isNotBlank() || capturedBitmap != null) "Reprendre la photo (Caméra)" else "Prendre ma photo de validation (Caméra)",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Champ de texte de validation
                    OutlinedTextField(
                        value = certText,
                        onValueChange = { certText = it },
                        label = { Text("Texte de validation") },
                        placeholder = { Text("Ex: DogDate - Lucas & Max") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("certif_text_field"),
                        singleLine = true,
                        supportingText = {
                            Text("Un mot ou phrase prouvant l'authenticité de votre profil", fontSize = 11.sp)
                        }
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Actions Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Plus tard")
                    }

                    Button(
                        onClick = {
                            if (photoUriString.isBlank() && capturedBitmap == null) {
                                Toast.makeText(context, "Veuillez prendre une photo avec la caméra", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            // Envoi du mail de vérification humaine via l'API Gmail (Rennes ou France selon la position) avec la photo en PJ
                            BackgroundEmailHelper.sendHumanVerificationRequest(
                                context = context,
                                userName = userName,
                                userEmail = userEmail,
                                dogName = dogName,
                                senderUserId = senderUserId,
                                requestType = "CERTIFICATION_MAÎTRE",
                                subject = "Demande Badge Maître Certifié : $userName ($dogName)",
                                messageDetails = "Nouvelle demande de certification reçue de $userName ($userEmail). Chien: $dogName. Texte manuscrit: '$certText'.",
                                photoUri = photoUriString,
                                locality = userLocality,
                                latitude = userLatitude,
                                longitude = userLongitude
                            )

                            // Mise à jour de l'état en attente de vérification
                            onConfirmCertification(photoUriString, certText)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_certification_button")
                    ) {
                        Text("Envoyer pour validation 🛡️", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
