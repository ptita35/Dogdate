package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.data.GeminiService
import com.example.model.DuoWalkInvitation
import com.example.model.WalkReviewReport
import com.example.ui.theme.*
import com.example.utils.ImageStorageHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WalkReviewDialog(
    walk: DuoWalkInvitation,
    onDismiss: () -> Unit,
    onSaveReview: (WalkReviewReport, souvenirPhotoUri: String?) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val geminiService = remember { GeminiService() }

    var stars by remember { mutableStateOf(walk.reviewReport?.stars ?: 5) }
    var dogCompatibilityStars by remember { mutableStateOf(walk.reviewReport?.dogCompatibilityStars ?: 5) }
    var dogMoodTag by remember { mutableStateOf(walk.reviewReport?.dogMoodTag?.ifBlank { "Joueur" } ?: "Joueur") }
    var humanExperienceStars by remember { mutableStateOf(walk.reviewReport?.humanExperienceStars ?: 5) }
    var selectedHumanTags by remember {
        mutableStateOf(
            walk.reviewReport?.humanTags?.takeIf { it.isNotEmpty() }?.toSet()
                ?: setOf("Ponctuel", "Sympa")
        )
    }
    var souvenirPhotoUri by remember { mutableStateOf(walk.souvenirPhotoUri ?: "") }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // QCM States
    val dogBehaviorOptions = listOf(
        "Très joueur & sociable",
        "Calme et équilibré",
        "Énergique et plein d'entrain",
        "Timide au départ puis amical"
    )
    var selectedBehavior by remember { mutableStateOf(walk.reviewReport?.dogBehaviorQcm ?: dogBehaviorOptions[0]) }

    val punctualityOptions = listOf(
        "Ponctuel & courtois",
        "Super échange et communication",
        "Très attentif aux signaux canins"
    )
    var selectedPunctuality by remember { mutableStateOf(walk.reviewReport?.punctualityQcm ?: punctualityOptions[0]) }

    val spotSatisfactionOptions = listOf(
        "Lieu parfait & sécurisé",
        "Superbe parcours de balade",
        "Idéal pour socialiser"
    )
    var selectedSpot by remember { mutableStateOf(walk.reviewReport?.spotSatisfactionQcm ?: spotSatisfactionOptions[0]) }

    val wouldRepeatOptions = listOf(
        "Oui, avec grand plaisir !",
        "À refaire dès le week-end prochain",
        "Régulièrement pour nos chiens"
    )
    var selectedWouldRepeat by remember { mutableStateOf(walk.reviewReport?.wouldWalkAgainQcm ?: wouldRepeatOptions[0]) }

    var userNote by remember { mutableStateOf(walk.reviewReport?.userNote ?: "") }
    var aiGeneratedSummary by remember { mutableStateOf(walk.reviewReport?.aiSummary ?: "") }
    var isGeneratingAi by remember { mutableStateOf(false) }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            capturedBitmap = bitmap
            val savedUri = ImageStorageHelper.saveBitmapToInternalStorage(context, bitmap, prefix = "meetup_souvenir")
            if (savedUri != null) {
                souvenirPhotoUri = savedUri
                Toast.makeText(context, "Photo de la rencontre enregistrée 📸", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Gallery launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedUri = ImageStorageHelper.copyUriToInternalStorage(context, uri, prefix = "meetup_gallery")
            if (savedUri != null) {
                souvenirPhotoUri = savedUri
                capturedBitmap = null
                Toast.makeText(context, "Photo sélectionnée 📸", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .testTag("walk_review_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(DogAmberLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⭐", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Compte-Rendu de Balade",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Rencontre avec ${walk.partnerName} & ${walk.dogName}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_review_dialog")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Photo souvenir de la rencontre (caméra ou galerie)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("📸", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Photo de la Rencontre", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Immortalisez la balade des toutous ensemble", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            if (souvenirPhotoUri.isNotBlank() || capturedBitmap != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                ) {
                                    if (capturedBitmap != null) {
                                        Image(
                                            bitmap = capturedBitmap!!.asImageBitmap(),
                                            contentDescription = "Photo souvenir",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        AsyncImage(
                                            model = souvenirPhotoUri,
                                            contentDescription = "Photo souvenir",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { cameraLauncher.launch(null) },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).testTag("take_meetup_photo_button")
                                ) {
                                    Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Caméra 📸", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        galleryLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).testTag("pick_meetup_photo_button")
                                ) {
                                    Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Galerie 🖼️", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // 2. Avis détaillés séparés : Entente animaux vs Expérience humaine
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DogAmberLight.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "🐾 Entente entre animaux (${walk.dogName})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = DogAmberDark
                            )
                            Row(horizontalArrangement = Arrangement.Center) {
                                for (i in 1..5) {
                                    IconButton(onClick = {
                                        dogCompatibilityStars = i
                                        stars = ((dogCompatibilityStars + humanExperienceStars) / 2.0 + 0.5).toInt().coerceIn(1, 5)
                                    }) {
                                        Text(if (i <= dogCompatibilityStars) "⭐" else "☆", fontSize = 24.sp)
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Calme", "Joueur", "Timide").forEach { tag ->
                                    FilterChip(
                                        selected = dogMoodTag == tag,
                                        onClick = { dogMoodTag = tag },
                                        label = { Text(tag, fontSize = 11.sp) }
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Text(
                                text = "🤝 Expérience humaine (${walk.partnerName})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = DogTealDark
                            )
                            Row(horizontalArrangement = Arrangement.Center) {
                                for (i in 1..5) {
                                    IconButton(onClick = {
                                        humanExperienceStars = i
                                        stars = ((dogCompatibilityStars + humanExperienceStars) / 2.0 + 0.5).toInt().coerceIn(1, 5)
                                    }) {
                                        Text(if (i <= humanExperienceStars) "⭐" else "☆", fontSize = 24.sp)
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Ponctuel", "Sympa", "Bienveillant").forEach { hTag ->
                                    val isSel = hTag in selectedHumanTags
                                    FilterChip(
                                        selected = isSel,
                                        onClick = {
                                            selectedHumanTags = if (isSel && selectedHumanTags.size > 1) {
                                                selectedHumanTags - hTag
                                            } else {
                                                selectedHumanTags + hTag
                                            }
                                        },
                                        label = { Text(hTag, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }

                    // 3. QCM Comportement du Chien
                    Text("Comportement de ${walk.dogName} :", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(dogBehaviorOptions) { option ->
                            FilterChip(
                                selected = selectedBehavior == option,
                                onClick = { selectedBehavior = option },
                                label = { Text(option, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DogCoralLight,
                                    selectedLabelColor = DogCoralDark
                                )
                            )
                        }
                    }

                    // 4. QCM Ponctualité & Échange
                    Text("Ponctualité & Échange avec ${walk.partnerName} :", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(punctualityOptions) { option ->
                            FilterChip(
                                selected = selectedPunctuality == option,
                                onClick = { selectedPunctuality = option },
                                label = { Text(option, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DogTealContainer,
                                    selectedLabelColor = DogTealDark
                                )
                            )
                        }
                    }

                    // 5. QCM Spot & Sécurité
                    Text("Appréciation du lieu (${walk.location}) :", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(spotSatisfactionOptions) { option ->
                            FilterChip(
                                selected = selectedSpot == option,
                                onClick = { selectedSpot = option },
                                label = { Text(option, fontSize = 11.sp) }
                            )
                        }
                    }

                    // 6. QCM Prêt à refaire
                    Text("Prêt à refaire une balade ensemble ?", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(wouldRepeatOptions) { option ->
                            FilterChip(
                                selected = selectedWouldRepeat == option,
                                onClick = { selectedWouldRepeat = option },
                                label = { Text(option, fontSize = 11.sp) }
                            )
                        }
                    }

                    // 7. Note écrite facultative
                    OutlinedTextField(
                        value = userNote,
                        onValueChange = { userNote = it },
                        label = { Text("Commentaire ou souvenir (optionnel)") },
                        placeholder = { Text("Ex: Les chiens ont couru ensemble pendant 45 min sans accroc...") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    // 8. Génération assistée par IA (Compte-rendu de confiance valorisant)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("✨", fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Compte-Rendu Rédigé par IA", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }

                                Button(
                                    onClick = {
                                        isGeneratingAi = true
                                        coroutineScope.launch {
                                            val result = geminiService.generateWalkReviewReport(
                                                partnerHumanName = walk.partnerName,
                                                partnerDogName = walk.dogName,
                                                stars = stars,
                                                dogBehaviorQcm = selectedBehavior,
                                                punctualityQcm = selectedPunctuality,
                                                spotSatisfactionQcm = selectedSpot,
                                                wouldWalkAgainQcm = selectedWouldRepeat,
                                                userNote = userNote
                                            )
                                            isGeneratingAi = false
                                            result.onSuccess { summary ->
                                                aiGeneratedSummary = summary
                                            }
                                        }
                                    },
                                    enabled = !isGeneratingAi,
                                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("generate_ai_review_button")
                                ) {
                                    if (isGeneratingAi) {
                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                                    } else {
                                        Text("✨ Rédiger avec l'IA", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            if (aiGeneratedSummary.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = aiGeneratedSummary,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(10.dp),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            } else {
                                Text(
                                    text = "Cliquez sur 'Rédiger avec l'IA' pour formuler automatiquement une appréciation bienveillante qui renforce la confiance du profil !",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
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
                        Text("Annuler")
                    }

                    Button(
                        onClick = {
                            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
                            val finalAiSummary = if (aiGeneratedSummary.isNotBlank()) aiGeneratedSummary else "$selectedBehavior, $selectedPunctuality. Très bonne expérience à $selectedSpot."
                            val report = WalkReviewReport(
                                stars = stars,
                                dogBehaviorQcm = selectedBehavior,
                                punctualityQcm = selectedPunctuality,
                                spotSatisfactionQcm = selectedSpot,
                                wouldWalkAgainQcm = selectedWouldRepeat,
                                userNote = userNote,
                                aiSummary = finalAiSummary,
                                reviewedAt = sdf.format(Date()),
                                dogCompatibilityStars = dogCompatibilityStars,
                                dogMoodTag = dogMoodTag,
                                humanExperienceStars = humanExperienceStars,
                                humanTags = selectedHumanTags.toList()
                            )
                            onSaveReview(report, souvenirPhotoUri.ifBlank { null })
                            Toast.makeText(context, "Compte-rendu enregistré avec succès ! ⭐", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("save_walk_review_button")
                    ) {
                        Text("Enregistrer ⭐", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
