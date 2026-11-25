package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.ExtendedDogDateData
import com.example.model.DogCarePassport
import com.example.model.ToxicityLevel
import com.example.ui.UserProfileData
import com.example.ui.theme.*
import com.example.utils.ImageStorageHelper

enum class HealthHubTab(val label: String, val emoji: String) {
    TOXICITY("Alimentation sûre", "🥗"),
    CALMING_SIGNALS("Langage du chien", "🐾"),
    TRAINING("Éducation douce", "🎓"),
    IDENTITY_PASSPORT("Carnet & Garde", "🪪"),
    TRAVEL_BAG("Valise", "🧳")
}

@Composable
fun DogHealthAndEducationHubDialog(
    initialTab: HealthHubTab = HealthHubTab.TOXICITY,
    userProfile: UserProfileData,
    completedTrainingSteps: Set<String>,
    travelChecklistIdsChecked: Set<String>,
    onToggleTrainingStep: (String) -> Unit,
    onToggleTravelItem: (String) -> Unit,
    onUpdateCarePassport: (DogCarePassport) -> Unit,
    onAnalyzeFoodWithAi: (query: String, photoUri: String?, onResult: (Result<String>) -> Unit) -> Unit,
    onAnalyzeCalmingWithAi: (photoUri: String?, notes: String, onResult: (Result<String>) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    var currentTab by remember(initialTab) { mutableStateOf(initialTab) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .widthIn(max = 620.dp)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(26.dp))
                .testTag("health_education_hub_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DogTealContainer.copy(alpha = 0.55f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("🐾 Bien-être, Alimentation & Éducation", fontWeight = FontWeight.Black, fontSize = 17.sp)
                        Text(
                            text = "Aliments adaptés, compréhension du chien, éducation douce & carnet",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                // Tab bar
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(HealthHubTab.entries) { tab ->
                        FilterChip(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            label = { Text("${tab.emoji} ${tab.label}", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("health_hub_tab_${tab.name.lowercase()}")
                        )
                    }
                }

                HorizontalDivider()

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        HealthHubTab.TOXICITY -> FoodToxicityScannerTab(onAnalyzeFoodWithAi = onAnalyzeFoodWithAi)
                        HealthHubTab.CALMING_SIGNALS -> CalmingSignalsAiTab(onAnalyzeCalmingWithAi = onAnalyzeCalmingWithAi)
                        HealthHubTab.TRAINING -> PositiveTrainingTab(
                            completedSteps = completedTrainingSteps,
                            onToggleStep = onToggleTrainingStep
                        )
                        HealthHubTab.IDENTITY_PASSPORT -> DigitalIdentityAndPassportTab(
                            userProfile = userProfile,
                            onUpdateCarePassport = onUpdateCarePassport
                        )
                        HealthHubTab.TRAVEL_BAG -> TravelChecklistTab(
                            checkedIds = travelChecklistIdsChecked,
                            onToggleItem = onToggleTravelItem
                        )
                    }
                }
            }
        }
    }
}

// ============================================================
// #21. SCANNER / RECHERCHE « PEUT-IL MANGER ÇA ? »
// ============================================================
@Composable
private fun FoodToxicityScannerTab(
    onAnalyzeFoodWithAi: (String, String?, (Result<String>) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var aiLoading by remember { mutableStateOf(false) }
    var aiResult by remember { mutableStateOf<String?>(null) }
    var aiError by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            photoUri = ImageStorageHelper.copyUriToInternalStorage(context, uri, prefix = "tox_scan")
        }
    }

    val filteredDb = remember(query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) ExtendedDogDateData.FOOD_TOXICITY_DATABASE
        else ExtendedDogDateData.FOOD_TOXICITY_DATABASE.filter {
            it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Vérifier un aliment ou une plante (pomme, chocolat...)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("toxicity_search_input")
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🌿 Vérification par photo ou nom", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        text = "Un doute sur une plante rencontrée en balade ou un aliment de la cuisine ?",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!photoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Photo aliment ou plante",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(12.dp))
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (photoUri == null) "Photo" else "Changer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                if (query.isBlank() && photoUri == null) {
                                    Toast.makeText(context, "Saisissez un nom ou ajoutez une photo.", Toast.LENGTH_SHORT).show()
                                } else {
                                    aiLoading = true
                                    aiError = null
                                    onAnalyzeFoodWithAi(query, photoUri) { res ->
                                        aiLoading = false
                                        res.onSuccess { aiResult = it }.onFailure { aiError = it.localizedMessage ?: "Erreur d'analyse" }
                                    }
                                }
                            },
                            enabled = !aiLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                            modifier = Modifier.weight(1.3f).heightIn(min = 48.dp).testTag("analyze_toxicity_ai_button")
                        ) {
                            if (aiLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                            } else {
                                Text("Vérifier cet aliment ✨", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    aiResult?.let {
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface) {
                            Text(it, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
                        }
                    }
                    aiError?.let {
                        Text(it, fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        items(filteredDb, key = { it.id }) { item ->
            val levelColor = Color(item.level.colorHex)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, levelColor.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Surface(shape = RoundedCornerShape(8.dp), color = levelColor.copy(alpha = 0.14f)) {
                            Text(
                                text = "${item.level.emoji} ${item.level.label}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = levelColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text("Symptômes / Risques : ${item.symptoms}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("👉 ${item.actionAdvice}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ============================================================
// #24. ANALYSE IA DES SIGNAUX D'APAISEMENT (PHOTO)
// ============================================================
@Composable
private fun CalmingSignalsAiTab(
    onAnalyzeCalmingWithAi: (String?, String, (Result<String>) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var photoUri by remember { mutableStateOf<String?>(null) }
    var notes by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            photoUri = ImageStorageHelper.copyUriToInternalStorage(context, uri, prefix = "calming_sig")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("🐾 Comprendre les attitudes de votre chien", fontWeight = FontWeight.Black, fontSize = 15.sp)
        Text(
            text = "Ajoutez une photo de votre chien (oreilles, queue, posture) pour décrypter s'il est détendu, attentif ou s'il a besoin d'espace.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = "Photo du chien à analyser",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(16.dp))
            )
        }

        OutlinedButton(
            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (photoUri == null) "Choisir une photo du chien" else "Changer la photo", fontWeight = FontWeight.Bold)
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Contexte (ex: croisement au parc, arrivée d'un invité, léchage de truffe...)") },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (photoUri == null && notes.isBlank()) {
                    Toast.makeText(context, "Ajoutez une photo ou décrivez la posture observée.", Toast.LENGTH_SHORT).show()
                } else {
                    loading = true
                    errorText = null
                    onAnalyzeCalmingWithAi(photoUri, notes) { res ->
                        loading = false
                        res.onSuccess { resultText = it }.onFailure { errorText = it.localizedMessage ?: "Erreur" }
                    }
                }
            },
            enabled = !loading,
            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("analyze_calming_signals_button")
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
            } else {
                Text("Comprendre sa posture 🔍", fontWeight = FontWeight.Bold)
            }
        }

        resultText?.let {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DogTealContainer.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.4f))
            ) {
                Text(it, fontSize = 12.sp, modifier = Modifier.padding(14.dp))
            }
        }
        errorText?.let {
            Text(it, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
        }

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("📖 Repères rapides (Turid Rugaas)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("• Léchage rapide de truffe / bâillement hors fatigue : petit stress ou demande de calme.", fontSize = 11.sp)
                Text("• Détournement du regard / trajectoire courbe : politesse canine pour éviter le conflit.", fontSize = 11.sp)
                Text("• « Œil de baleine » (blanc de l'œil visible) + corps figé : inconfort fort, donnez de l'espace.", fontSize = 11.sp)
            }
        }
    }
}

// ============================================================
// #23. FICHES D'ÉDUCATION POSITIVE PROGRESSIVES
// ============================================================
@Composable
private fun PositiveTrainingTab(
    completedSteps: Set<String>,
    onToggleStep: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(ExtendedDogDateData.POSITIVE_TRAINING_MODULES, key = { it.id }) { module ->
            val doneCount = module.steps.count { it.id in completedSteps }
            val progress = doneCount.toFloat() / module.steps.size.coerceAtLeast(1).toFloat()

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${module.emoji} ${module.title}", fontWeight = FontWeight.Black, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        Text("$doneCount/${module.steps.size}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DogTealDark)
                    }
                    Text("${module.difficulty} • ⏱️ ${module.durationTip}", fontSize = 11.sp, color = DogCoralDark, fontWeight = FontWeight.SemiBold)
                    Text(module.goal, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LinearProgressIndicator(
                        progress = { progress },
                        color = DogTealSecondary,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )
                    module.steps.forEach { step ->
                        val checked = step.id in completedSteps
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (checked) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onToggleStep(step.id) }
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                                Checkbox(checked = checked, onCheckedChange = { onToggleStep(step.id) })
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(step.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(step.instruction, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// #22 & #17. CARTE D'IDENTITÉ NUMÉRIQUE & PASSEPORT DE GARDE PRO
// ============================================================
@Composable
private fun DigitalIdentityAndPassportTab(
    userProfile: UserProfileData,
    onUpdateCarePassport: (DogCarePassport) -> Unit
) {
    val context = LocalContext.current
    val activeDog = userProfile.activeWalkDog ?: userProfile.allDogs.firstOrNull()
    val idText = remember(userProfile, activeDog) {
        ExtendedDogDateData.buildDigitalDogIdText(userProfile, activeDog)
    }

    var vetName by remember(userProfile.carePassport) { mutableStateOf(userProfile.carePassport.vetName) }
    var vetPhone by remember(userProfile.carePassport) { mutableStateOf(userProfile.carePassport.vetPhone) }
    var icad by remember(userProfile.carePassport) {
        mutableStateOf(userProfile.carePassport.icadNumber.ifBlank { activeDog?.icadNumber ?: userProfile.dogIcadNumber })
    }
    var kibble by remember(userProfile.carePassport) { mutableStateOf(userProfile.carePassport.kibbleGramsPerDay) }
    var allergies by remember(userProfile.carePassport) { mutableStateOf(userProfile.carePassport.allergies) }
    var fears by remember(userProfile.carePassport) { mutableStateOf(userProfile.carePassport.fearsAndTriggers) }
    var commands by remember(userProfile.carePassport) { mutableStateOf(userProfile.carePassport.knownCommands) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
            border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.35f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🪪 Carte d'Identité Numérique", fontWeight = FontWeight.Black, fontSize = 15.sp)
                Text(idText, fontSize = 12.sp)
                Button(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, idText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Partager la carte d'identité du chien"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Exporter / Partager (Train, Hôtel, Véto)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color(0xFF0F766E).copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("📋 Passeport de Garde (transmis auto aux Pros)", fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color(0xFF0F766E))
                OutlinedTextField(value = vetName, onValueChange = { vetName = it }, label = { Text("Vétérinaire traitant") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = vetPhone, onValueChange = { vetPhone = it }, label = { Text("Téléphone vétérinaire") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = icad, onValueChange = { icad = it }, label = { Text("N° Puce / Tatouage ICAD") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = kibble, onValueChange = { kibble = it }, label = { Text("Dosage croquettes & horaires") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Allergies / Traitements") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = fears, onValueChange = { fears = it }, label = { Text("Peurs & réactions (vélos, orages...)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = commands, onValueChange = { commands = it }, label = { Text("Mots-ordres connus") }, modifier = Modifier.fillMaxWidth())

                Button(
                    onClick = {
                        onUpdateCarePassport(
                            DogCarePassport(
                                vetName = vetName.trim(),
                                vetPhone = vetPhone.trim(),
                                icadNumber = icad.trim(),
                                kibbleGramsPerDay = kibble.trim(),
                                allergies = allergies.trim(),
                                fearsAndTriggers = fears.trim(),
                                knownCommands = commands.trim()
                            )
                        )
                        Toast.makeText(context, "Passeport de garde enregistré ! ✅", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Enregistrer le Passeport de Garde 💾", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ============================================================
// #26. CHECKLIST VALISE VACANCES & TRAJET
// ============================================================
@Composable
private fun TravelChecklistTab(
    checkedIds: Set<String>,
    onToggleItem: (String) -> Unit
) {
    val total = ExtendedDogDateData.DEFAULT_TRAVEL_CHECKLIST.size
    val done = ExtendedDogDateData.DEFAULT_TRAVEL_CHECKLIST.count { it.id in checkedIds }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("🧳 Valise Vacances & Trajet ($done/$total prêts)", fontWeight = FontWeight.Black, fontSize = 15.sp)
                LinearProgressIndicator(
                    progress = { done.toFloat() / total.coerceAtLeast(1).toFloat() },
                    color = DogTealSecondary,
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                )
            }
        }
        items(ExtendedDogDateData.DEFAULT_TRAVEL_CHECKLIST, key = { it.id }) { item ->
            val checked = item.id in checkedIds
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (checked) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, if (checked) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onToggleItem(item.id) }
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                    Checkbox(checked = checked, onCheckedChange = { onToggleItem(item.id) })
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${item.categoryEmoji} ${item.label}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(item.tip, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
