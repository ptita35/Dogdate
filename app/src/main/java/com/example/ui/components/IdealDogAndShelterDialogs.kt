package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DogDatingData
import com.example.data.ExtendedDogDateData
import com.example.model.NeighborhoodCoWalkRequest
import com.example.model.TimeCreditTransaction
import com.example.ui.theme.*

// =========================================================================
// #1. QUIZ « QUEL TYPE DE CHIEN EST FAIT POUR MOI ? » (Complément Anti-SPA)
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IdealDogQuizDialog(
    onDismiss: () -> Unit,
    onOpenShelterShowcase: () -> Unit = {}
) {
    var housing by remember { mutableStateOf("APPARTEMENT") }
    var dailyWalkMinutes by remember { mutableIntStateOf(60) }
    var activityLevel by remember { mutableStateOf("MODERE") }
    var hasYoungKidsOrCats by remember { mutableStateOf(false) }
    var isFirstDog by remember { mutableStateOf(true) }
    var showResult by remember { mutableStateOf(false) }

    val recommendation = remember(housing, dailyWalkMinutes, activityLevel, hasYoungKidsOrCats, isFirstDog) {
        ExtendedDogDateData.computeIdealDogProfile(
            housing = housing,
            dailyWalkMinutes = dailyWalkMinutes,
            activityLevel = activityLevel,
            hasYoungKidsOrCats = hasYoungKidsOrCats,
            isFirstDog = isFirstDog
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 600.dp)
                .fillMaxHeight(0.9f)
                .clip(RoundedCornerShape(26.dp))
                .testTag("ideal_dog_quiz_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(DogTealSecondary.copy(alpha = 0.16f), DogCoralLight.copy(alpha = 0.22f))
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🐕 Quel type de chien est fait pour moi ?", fontWeight = FontWeight.Black, fontSize = 16.sp)
                            Text(
                                text = "Trouvez le tempérament et le gabarit adaptés à votre vie réelle",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Fermer")
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!showResult) {
                        Text("1. Votre logement principal", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = housing == "APPARTEMENT",
                                onClick = { housing = "APPARTEMENT" },
                                label = { Text("🏢 Appartement") },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = housing == "MAISON_JARDIN",
                                onClick = { housing = "MAISON_JARDIN" },
                                label = { Text("🏡 Maison + jardin") },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Text("2. Temps de balade réaliste chaque jour (pluie comprise)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(30 to "30–40 min", 60 to "1h00 env.", 120 to "1h30 à 2h+").forEach { (mins, label) ->
                                FilterChip(
                                    selected = dailyWalkMinutes == mins,
                                    onClick = { dailyWalkMinutes = mins },
                                    label = { Text(label) }
                                )
                            }
                        }

                        Text("3. Votre rythme sportif", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("CALME" to "🛋️ Calme & posé", "MODERE" to "🚶 Balades régulières", "SPORTIF" to "🏃 Sportif / Running").forEach { (key, lbl) ->
                                FilterChip(
                                    selected = activityLevel == key,
                                    onClick = { activityLevel = key },
                                    label = { Text(lbl) }
                                )
                            }
                        }

                        Text("4. Vie de famille & expérience", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { hasYoungKidsOrCats = !hasYoungKidsOrCats }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = hasYoungKidsOrCats, onCheckedChange = { hasYoungKidsOrCats = it })
                            Text("Présence de jeunes enfants ou de chats à la maison", fontSize = 13.sp)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { isFirstDog = !isFirstDog }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = isFirstDog, onCheckedChange = { isFirstDog = it })
                            Text("Ce sera mon tout premier chien", fontSize = 13.sp)
                        }

                        Button(
                            onClick = { showResult = true },
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("compute_ideal_dog_button")
                        ) {
                            Text("Découvrir le chien idéal pour moi ✨", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    } else {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = DogTealContainer.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("✨ VOTRE PROFIL RECOMMANDÉ", fontSize = 11.sp, fontWeight = FontWeight.Black, color = DogTealDark)
                                Text(recommendation.title, fontWeight = FontWeight.Black, fontSize = 17.sp)
                                Text(recommendation.explanation, fontSize = 13.sp)
                                HorizontalDivider()
                                Text("⚡ Énergie : ${recommendation.energyMatch}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("📏 Gabarit conseillé : ${recommendation.recommendedSize}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("🎂 Âge idéal : ${recommendation.recommendedAge}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("✅ Profils & races compatibles", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1B5E20))
                                recommendation.suggestedProfiles.forEach { item ->
                                    Text("• $item", fontSize = 12.sp, color = Color(0xFF1B5E20))
                                }
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("⚠️ À éviter selon votre rythme (prévention abandon)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFB71C1C))
                                recommendation.breedsToAvoid.forEach { item ->
                                    Text("• $item", fontSize = 12.sp, color = Color(0xFFB71C1C))
                                }
                            }
                        }

                        Button(
                            onClick = {
                                onDismiss()
                                onOpenShelterShowcase()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text("Voir les chiens de refuge SPA (35) 🏡", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { showResult = false },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text("Modifier mes réponses")
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// #2. VITRINE « CHIENS DE REFUGE À ADOPTER » (SPA / ASSOCIATIONS 35)
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShelterAdoptableDogsDialog(
    onDismiss: () -> Unit,
    onOpenReadinessQuiz: () -> Unit = {},
    onOpenIdealDogQuiz: () -> Unit = {}
) {
    val context = LocalContext.current
    var filterCalmOnly by remember { mutableStateOf(false) }
    var filterCatFriendly by remember { mutableStateOf(false) }

    val dogs = remember(filterCalmOnly, filterCatFriendly) {
        ExtendedDogDateData.SHELTER_ADOPTABLE_DOGS.filter { d ->
            val calmOk = !filterCalmOnly || d.energyLabel.contains("Calme", ignoreCase = true) || d.energyLabel.contains("Équilibr", ignoreCase = true)
            val catOk = !filterCatFriendly || d.goodWithCats
            calmOk && catOk
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 620.dp)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(26.dp))
                .testTag("shelter_dogs_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF2E7D32).copy(alpha = 0.12f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("🏡 Chiens de refuge à adopter (35)", fontWeight = FontWeight.Black, fontSize = 16.sp)
                        Text(
                            text = "Fiches partenaires SPA Rennes & associations d'Ille-et-Vilaine",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = filterCalmOnly,
                                onClick = { filterCalmOnly = !filterCalmOnly },
                                label = { Text("🛋️ Calme / Équilibré") }
                            )
                            FilterChip(
                                selected = filterCatFriendly,
                                onClick = { filterCatFriendly = !filterCatFriendly },
                                label = { Text("🐱 OK Chats") }
                            )
                            AssistChip(
                                onClick = {
                                    onDismiss()
                                    onOpenIdealDogQuiz()
                                },
                                label = { Text("🎯 Quiz profil idéal") }
                            )
                            AssistChip(
                                onClick = {
                                    onDismiss()
                                    onOpenReadinessQuiz()
                                },
                                label = { Text("🛡️ Test Anti-SPA") }
                            )
                        }
                    }

                    if (dogs.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("🏡", fontSize = 36.sp)
                                    Text(
                                        text = "Aucun refuge SPA partenaire connecté pour le moment",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Aucune fiche fictive n'est affichée. Les fiches officielles des chiens à adopter apparaîtront ici dès qu'un refuge ou une association locale sera partenaire.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    items(dogs, key = { it.id }) { dog ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Color(0xFF2E7D32).copy(alpha = 0.35f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape)
                                            .background(Color(dog.photoHintColorHex)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(dog.emoji, fontSize = 26.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${dog.name} • ${dog.ageLabel}", fontWeight = FontWeight.Black, fontSize = 15.sp)
                                        Text("${dog.breed} • ${dog.sizeLabel}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("📍 ${dog.shelterName} (${dog.city})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                    }
                                }

                                Text(dog.story, fontSize = 12.sp)

                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    ShelterCompatBadge("⚡ ${dog.energyLabel}", DogTealContainer, DogTealDark)
                                    ShelterCompatBadge(if (dog.goodWithDogs) "🐕 OK Chiens" else "🐕 Chien unique", Color(0xFFE8F5E9), Color(0xFF1B5E20))
                                    ShelterCompatBadge(if (dog.goodWithCats) "🐱 OK Chats" else "🐱 Sans chat", if (dog.goodWithCats) Color(0xFFE8F5E9) else Color(0xFFFFEBEE), if (dog.goodWithCats) Color(0xFF1B5E20) else Color(0xFFB71C1C))
                                    ShelterCompatBadge(if (dog.goodWithKids) "👶 OK Enfants" else "👶 Foyer calme", Color(0xFFFFF8E1), DogAmberDark)
                                }

                                Text("🏡 Foyer recherché : ${dog.idealFamily}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                Button(
                                    onClick = {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${dog.phone.replace(" ", "")}")))
                                        } catch (_: Exception) {
                                            Toast.makeText(context, "Contact refuge : ${dog.phone}", Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Contacter le refuge (${dog.phone})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShelterCompatBadge(text: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

// =========================================================================
// #3 & #4. PARRAINAGE CO-PROMENADE DE QUARTIER & BANQUE DE TEMPS (CRÉDITS)
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NeighborhoodCoWalkAndCreditsSection(
    currentUserId: String,
    timeCreditsBalance: Int,
    transactions: List<TimeCreditTransaction>,
    coWalkRequests: List<NeighborhoodCoWalkRequest>,
    onPublishCoWalkRequest: (reasonBadge: String, dogName: String, dogBreed: String, dogSize: String, sector: String, scheduleText: String, notes: String) -> Unit,
    onVolunteerForCoWalk: (String) -> Unit,
    onSpendTimeCredit: (String, Int) -> Unit,
    onOpenShelterShowcase: () -> Unit = {}
) {
    val context = LocalContext.current
    var isPublishOpen by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Banque de temps canin (Crédits Entraide)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = DogAmberLight.copy(alpha = 0.55f)),
            border = BorderStroke(1.dp, DogAmberDark.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("⏳ Banque de Temps & Crédits Entraide", fontWeight = FontWeight.Black, fontSize = 14.sp, color = DogAmberDark)
                        Text(
                            text = "Aidez un voisin (balade bénévole = +15 pts) puis utilisez vos points sans argent !",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = DogAmberDark) {
                        Text(
                            text = "$timeCreditsBalance pts",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                if (transactions.isNotEmpty()) {
                    Text(
                        text = "Dernier mouvement : ${transactions.first().title} (${if (transactions.first().deltaPoints >= 0) "+" else ""}${transactions.first().deltaPoints} pts)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { isPublishOpen = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("Demander un coup de main (-10 pts)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    FilledTonalButton(
                        onClick = onOpenShelterShowcase,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("🏡 Refuge SPA", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Parrainage / Co-promenade régulière de quartier
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("🤝 Parrainages & Co-promenades", fontWeight = FontWeight.Black, fontSize = 15.sp)
                Text(
                    text = "Sorties gratuites pour aider maîtres seniors, blessés ou débordés",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = { isPublishOpen = true }) {
                Text("+ Publier", fontWeight = FontWeight.Bold, color = DogTealDark)
            }
        }

        coWalkRequests.forEach { req ->
            val alreadyHelpedByMe = req.helperId == currentUserId && currentUserId.isNotBlank()
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (req.isMatched) Color(0xFF2E7D32).copy(alpha = 0.4f) else DogTealSecondary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${req.dogName} (${req.dogBreed} • ${req.dogSize})", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Surface(shape = RoundedCornerShape(8.dp), color = DogTealContainer) {
                            Text(
                                text = req.reasonBadge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = DogTealDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text("👤 ${req.requesterName} • 📍 ${req.sector}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("🗓️ ${req.scheduleText}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DogCoralDark)
                    if (req.notes.isNotBlank()) {
                        Text(req.notes, fontSize = 12.sp)
                    }
                    if (req.isMatched) {
                        Text(
                            text = if (alreadyHelpedByMe) "Vous parrainez déjà cette co-promenade ! ✅ (+15 pts)" else "Binôme trouvé (${req.helperName}) ✅",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                    } else {
                        Button(
                            onClick = {
                                onVolunteerForCoWalk(req.id)
                                Toast.makeText(context, "+15 Crédits Entraide ajoutés à votre Banque de Temps ! ⏳", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text("Me proposer pour cette co-balade (+15 pts) 🐾", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    if (isPublishOpen) {
        var reason by remember { mutableStateOf("Semaine chargée") }
        var dogName by remember { mutableStateOf("") }
        var dogBreed by remember { mutableStateOf("") }
        var dogSize by remember { mutableStateOf("Moyen (15 kg)") }
        var sector by remember { mutableStateOf(DogDatingData.RENNES_PARK_SPOTS.first().sector) }
        var schedule by remember { mutableStateOf("Mardi & Jeudi 18h (40 min)") }
        var notes by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { isPublishOpen = false }) {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🤝 Demander une co-promenade", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Coût : 10 Crédits Entraide (Solde actuel : $timeCreditsBalance pts)", fontSize = 11.sp, color = DogAmberDark)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Maître senior", "Convalescence", "Semaine chargée", "Horaires décalés")) { r ->
                            FilterChip(selected = reason == r, onClick = { reason = r }, label = { Text(r, fontSize = 11.sp) })
                        }
                    }
                    OutlinedTextField(value = dogName, onValueChange = { dogName = it }, label = { Text("Nom du chien *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = dogBreed, onValueChange = { dogBreed = it }, label = { Text("Race") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = dogSize, onValueChange = { dogSize = it }, label = { Text("Gabarit") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Créneaux souhaités") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Précisions (laisse, caractère...)") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { isPublishOpen = false }, modifier = Modifier.weight(1f)) { Text("Annuler") }
                        Button(
                            onClick = {
                                if (dogName.isNotBlank()) {
                                    onPublishCoWalkRequest(reason, dogName, dogBreed, dogSize, sector, schedule, notes)
                                    onSpendTimeCredit("Demande co-promenade ($dogName)", 10)
                                    isPublishOpen = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Publier", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
