package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VolunteerActivism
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
import com.example.model.*
import com.example.ui.theme.*

@Composable
fun CommunityClubsAndSwapTabContent(
    currentUserId: String,
    clubs: List<AffinityClub>,
    clubPosts: List<ClubPost>,
    accessorySwaps: List<AccessorySwapItem>,
    solidarityWalks: List<SolidarityWalkEvent>,
    onToggleJoinClub: (String) -> Unit,
    onPostToClub: (clubId: String, text: String) -> Unit,
    onPublishSwap: (title: String, category: String, condition: String, priceLabel: String, isFree: Boolean, sector: String, desc: String, photoUri: String?) -> Unit,
    onClaimSwap: (String) -> Unit,
    onToggleJoinSolidarity: (String) -> Unit,
    onOpenDogReadinessQuiz: () -> Unit = {},
    onOpenIdealDogQuiz: () -> Unit = {},
    onOpenShelterShowcase: () -> Unit = {},
    timeCreditsBalance: Int = 20,
    timeCreditTransactions: List<TimeCreditTransaction> = emptyList(),
    coWalkRequests: List<NeighborhoodCoWalkRequest> = emptyList(),
    onPublishCoWalkRequest: (String, String, String, String, String, String, String) -> Unit = { _, _, _, _, _, _, _ -> },
    onVolunteerForCoWalk: (String) -> Unit = {},
    onSpendTimeCredit: (String, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var subSection by remember { mutableIntStateOf(0) } // 0 = Clubs, 1 = Troc & Dons, 2 = Sorties solidaires
    var activeClubForPosts by remember { mutableStateOf<AffinityClub?>(null) }
    var isAddSwapOpen by remember { mutableStateOf(false) }
    var swapFilterFreeOnly by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = subSection == 0,
                    onClick = { subSection = 0 },
                    leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Clubs", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.weight(1f).testTag("subtab_clubs")
                )
                FilterChip(
                    selected = subSection == 1,
                    onClick = { subSection = 1 },
                    leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Troc & Dons", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.weight(1f).testTag("subtab_swaps")
                )
                FilterChip(
                    selected = subSection == 2,
                    onClick = { subSection = 2 },
                    leadingIcon = { Icon(Icons.Default.VolunteerActivism, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Solidaires", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.weight(1f).testTag("subtab_solidarity")
                )
            }
        }

        when (subSection) {
            0 -> {
                item {
                    Text(
                        text = "Mini-clubs locaux par affinité",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Rejoignez les groupes près de chez vous pour échanger et sortir ensemble.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(clubs, key = { it.id }) { club ->
                    val isMember = currentUserId in club.memberIds
                    val postsCount = clubPosts.count { it.clubId == club.id }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Text(club.emoji, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(club.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(
                                            text = "${club.memberIds.size} membre(s) • $postsCount message(s)",
                                            fontSize = 11.sp,
                                            color = DogTealDark
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = DogCoralLight
                                ) {
                                    Text(
                                        text = club.categoryLabel,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DogCoralDark,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(club.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onToggleJoinClub(club.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isMember) MaterialTheme.colorScheme.surfaceVariant else DogTealSecondary,
                                        contentColor = if (isMember) MaterialTheme.colorScheme.onSurface else Color.White
                                    ),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text(if (isMember) "Membre ✓ (Quitter)" else "Rejoindre", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { activeClubForPosts = club },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text("Discussion 💬", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Troc & Dons entre voisins", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Harnais trop petits, jouets, manteaux...", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = { isAddSwapOpen = true },
                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("open_add_swap_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Publier", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !swapFilterFreeOnly,
                            onClick = { swapFilterFreeOnly = false },
                            label = { Text("Tout voir") }
                        )
                        FilterChip(
                            selected = swapFilterFreeOnly,
                            onClick = { swapFilterFreeOnly = true },
                            label = { Text("Dons gratuits 🎁") }
                        )
                    }
                }
                val visibleSwaps = if (swapFilterFreeOnly) accessorySwaps.filter { it.isFreeDonation } else accessorySwaps
                if (visibleSwaps.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🧸", fontSize = 32.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Aucun accessoire publié pour l'instant.", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Donnez ou troquez un harnais, un jouet ou un manteau avec vos voisins !", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    items(visibleSwaps, key = { it.id }) { item ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (item.isFreeDonation) Color(0xFFE8F5E9) else DogAmberLight
                                    ) {
                                        Text(
                                            text = item.priceLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (item.isFreeDonation) Color(0xFF2E7D32) else DogAmberDark,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (!item.photoUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = item.photoUri,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                Text(
                                    text = "${item.category} • ${item.condition} • 📍 ${item.sector} • Par ${item.sellerName}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (item.description.isNotBlank()) {
                                    Text(item.description, fontSize = 12.sp)
                                }
                                if (item.isClaimed) {
                                    Text("Réservé par ${item.claimedByName} ✅", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DogTealDark)
                                } else {
                                    Button(
                                        onClick = { onClaimSwap(item.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                    ) {
                                        Text("Je suis intéressé(e) / Réserver 🤝", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                        border = BorderStroke(1.dp, Color(0xFF2E7D32).copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("💚 Sorties solidaires & Refuges", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1B5E20))
                            Text(
                                text = "Marches collectives et parrainages ouverts aussi aux membres sans animal qui souhaitent s'investir !",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedButton(
                                onClick = onOpenDogReadinessQuiz,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF2E7D32).copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("solidarity_open_readiness_quiz_button")
                            ) {
                                Text(
                                    text = "🐶 Test Anti-SPA : Suis-je fait pour adopter un chien ?",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B5E20)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = onOpenIdealDogQuiz,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text("🎯 Chien idéal ?", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = onOpenShelterShowcase,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text("🏡 Refuge SPA 35", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                item {
                    NeighborhoodCoWalkAndCreditsSection(
                        currentUserId = currentUserId,
                        timeCreditsBalance = timeCreditsBalance,
                        transactions = timeCreditTransactions,
                        coWalkRequests = coWalkRequests,
                        onPublishCoWalkRequest = onPublishCoWalkRequest,
                        onVolunteerForCoWalk = onVolunteerForCoWalk,
                        onSpendTimeCredit = onSpendTimeCredit,
                        onOpenShelterShowcase = onOpenShelterShowcase
                    )
                }
                items(solidarityWalks, key = { it.id }) { event ->
                    val isGoing = currentUserId in event.participantIds
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(event.shelterName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DogTealDark)
                            Text(event.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("📅 ${event.dateTimeDisplay} • 📍 ${event.location}", fontSize = 12.sp, color = DogCoralDark, fontWeight = FontWeight.SemiBold)
                            Text(event.description, fontSize = 12.sp)
                            if (event.openToPetlessMembers) {
                                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE8F5E9)) {
                                    Text(
                                        text = "🐾 Ouvert aux membres sans animal",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B5E20),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Button(
                                onClick = { onToggleJoinSolidarity(event.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isGoing) MaterialTheme.colorScheme.surfaceVariant else DogCoralPrimary,
                                    contentColor = if (isGoing) MaterialTheme.colorScheme.onSurface else Color.White
                                ),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = if (isGoing) "Inscrit(e) ✅ (${event.participantIds.size} participants)" else "Participer à la marche solidaire (${event.participantIds.size})",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    activeClubForPosts?.let { club ->
        ClubDiscussionDialog(
            club = club,
            posts = clubPosts.filter { it.clubId == club.id },
            onSendPost = { text -> onPostToClub(club.id, text) },
            onDismiss = { activeClubForPosts = null }
        )
    }

    if (isAddSwapOpen) {
        AddAccessorySwapDialog(
            onPublish = { title, cat, cond, price, isFree, sector, desc, photoUri ->
                onPublishSwap(title, cat, cond, price, isFree, sector, desc, photoUri)
                isAddSwapOpen = false
            },
            onDismiss = { isAddSwapOpen = false }
        )
    }
}

@Composable
private fun ClubDiscussionDialog(
    club: AffinityClub,
    posts: List<ClubPost>,
    onSendPost: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var message by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(22.dp)) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .heightIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${club.emoji} ${club.name}", fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false).heightIn(min = 160.dp, max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (posts.isEmpty()) {
                        item {
                            Text(
                                text = "Aucun message dans ce club. Lancez la discussion !",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(posts, key = { it.id }) { post ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "${post.authorName} (${post.dogName}) • ${post.createdAtDisplay}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DogCoralDark
                                    )
                                    Text(post.text, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        placeholder = { Text("Écrire un message au club...") },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (message.isNotBlank()) {
                                onSendPost(message)
                                message = ""
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Envoyer", tint = DogCoralPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddAccessorySwapDialog(
    onPublish: (String, String, String, String, Boolean, String, String, String?) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Harnais / Laisse") }
    var condition by remember { mutableStateOf("Très bon état") }
    var isFree by remember { mutableStateOf(true) }
    var priceText by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🧸 Publier un accessoire", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Objet (ex: Harnais Julius K9 M)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = isFree, onClick = { isFree = true }, label = { Text("Don gratuit 🎁") })
                    FilterChip(selected = !isFree, onClick = { isFree = false }, label = { Text("Petit prix €") })
                }
                if (!isFree) {
                    OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Prix (ex: 8 €)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                OutlinedTextField(value = sector, onValueChange = { sector = it }, label = { Text("Ville / Quartier (ex: Lyon, Paris, Bordeaux...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Précisions (taille, état...)") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (photoUri != null) "Photo sélectionnée ✅" else "Ajouter une photo")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onPublish(title, category, condition, priceText, isFree, sector, desc, photoUri)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary)
            ) { Text("Publier") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}

@Composable
fun GrowthJournalAndSouvenirsSection(
    entries: List<DogGrowthEntry>,
    walkLogs: List<WalkLogEntry>,
    onAddGrowthEntry: (monthLabel: String, weightKg: Double, heightCm: Int, milestone: String, note: String, photoUri: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var isAddEntryOpen by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val souvenirs = walkLogs.filter { !it.photoSouvenirUri.isNullOrBlank() || it.partnerHumanName.isNotBlank() }
        if (souvenirs.isNotEmpty()) {
            Text("📸 Album Souvenirs des balades (${souvenirs.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(souvenirs, key = { it.id }) { log ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = DogCoralLight.copy(alpha = 0.35f)),
                        modifier = Modifier.width(190.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (!log.photoSouvenirUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = log.photoSouvenirUri,
                                    contentDescription = "Souvenir avec ${log.partnerHumanName}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(10.dp))
                                )
                            }
                            Text("🐾 ${log.partnerHumanName} & ${log.partnerDogName}", fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 15.sp, maxLines = 2)
                            Text("📍 ${log.spotName}", fontSize = 10.sp, lineHeight = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            Text("📅 ${log.dateDisplay}", fontSize = 10.sp, color = DogCoralDark)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("📈 Journal de croissance", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            TextButton(onClick = { isAddEntryOpen = true }) {
                Text("+ Ajouter un mois", fontWeight = FontWeight.Bold)
            }
        }
        if (entries.isEmpty()) {
            Text(
                text = "Suivez le poids, la taille et les progrès de votre chien mois après mois.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            entries.forEach { entry ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${entry.monthLabel} • ${entry.weightKg} kg", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            if (entry.milestone.isNotBlank()) Text("🏆 ${entry.milestone}", fontSize = 11.sp, color = DogTealDark)
                            if (entry.note.isNotBlank()) Text(entry.note, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    if (isAddEntryOpen) {
        var monthLabel by remember { mutableStateOf("Mois actuel") }
        var weightStr by remember { mutableStateOf("18.5") }
        var milestone by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var photoUri by remember { mutableStateOf<String?>(null) }
        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) photoUri = uri.toString()
        }

        AlertDialog(
            onDismissRequest = { isAddEntryOpen = false },
            title = { Text("📈 Nouvelle étape de croissance") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = monthLabel, onValueChange = { monthLabel = it }, label = { Text("Mois / Âge (ex: 8 mois)") }, singleLine = true)
                    OutlinedTextField(value = weightStr, onValueChange = { weightStr = it }, label = { Text("Poids (kg)") }, singleLine = true)
                    OutlinedTextField(value = milestone, onValueChange = { milestone = it }, label = { Text("Progrès (ex: Rappel acquis)") }, singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note souvenir") }, maxLines = 2)
                    OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Text(if (photoUri != null) "Photo ajoutée ✅" else "Photo souvenir (optionnel)")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val kg = weightStr.replace(",", ".").toDoubleOrNull() ?: 15.0
                    onAddGrowthEntry(monthLabel, kg, 0, milestone, note, photoUri)
                    isAddEntryOpen = false
                }) { Text("Enregistrer") }
            },
            dismissButton = { TextButton(onClick = { isAddEntryOpen = false }) { Text("Annuler") } }
        )
    }
}
