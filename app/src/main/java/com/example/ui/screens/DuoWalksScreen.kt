package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.UserProfileData
import com.example.ui.components.AvatarOrPhotoImage
import com.example.ui.components.WalkCompatibilityCard
import com.example.model.DatingProfile
import com.example.model.DuoWalkInvitation
import com.example.model.MatchItem
import com.example.model.MatchSafetyHelper
import com.example.model.WalkStatus
import com.example.ui.theme.*
import com.example.utils.ImageStorageHelper
import java.text.SimpleDateFormat
import java.util.*

enum class WalkViewMode(val label: String, val icon: String) {
    LIST("Liste des balades", "📋"),
    CALENDAR("Calendrier des balades", "📅")
}

@Composable
fun DuoWalksScreen(
    matches: List<MatchItem>,
    onOpenChat: (MatchItem) -> Unit,
    onProposeWalk: (DatingProfile) -> Unit,
    onOpenWalkReview: (DuoWalkInvitation) -> Unit,
    onSaveWalkSouvenirPhoto: (walkId: String, photoUri: String) -> Unit,
    currentUserId: String = "",
    userProfile: UserProfileData = UserProfileData(),
    onRespondToWalkProposal: (matchId: String, walkId: String?, accept: Boolean) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentViewMode by remember { mutableStateOf(WalkViewMode.LIST) }
    var targetWalkForPhoto by remember { mutableStateOf<String?>(null) }

    val walkEligibleMatches = remember(matches) {
        MatchSafetyHelper.filterWalkEligibleMatches(matches)
    }
    val walks = remember(walkEligibleMatches) {
        walkEligibleMatches.mapNotNull { match ->
            match.scheduledWalk?.let { walk -> match to walk }
        }
    }

    // Camera launcher for meetup souvenir photo
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        val walkId = targetWalkForPhoto
        if (bitmap != null && walkId != null) {
            val savedUri = ImageStorageHelper.saveBitmapToInternalStorage(context, bitmap, prefix = "walk_souvenir")
            if (savedUri != null) {
                onSaveWalkSouvenirPhoto(walkId, savedUri)
                Toast.makeText(context, "Photo de la rencontre enregistrée 📸", Toast.LENGTH_SHORT).show()
            }
        }
        targetWalkForPhoto = null
    }

    // Gallery launcher for meetup souvenir photo
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val walkId = targetWalkForPhoto
        if (uri != null && walkId != null) {
            val savedUri = ImageStorageHelper.copyUriToInternalStorage(context, uri, prefix = "walk_gallery")
            if (savedUri != null) {
                onSaveWalkSouvenirPhoto(walkId, savedUri)
                Toast.makeText(context, "Photo de la rencontre sélectionnée 📸", Toast.LENGTH_SHORT).show()
            }
        }
        targetWalkForPhoto = null
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("duo_walks_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Top Header
        item {
            val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            val tealBg = if (isDark) DarkModeTealContainer else DogTealContainer
            val tealFg = if (isDark) DarkModeTealText else DogTealDark
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Balades en Duo 🌳",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Rencontres canines et calendrier partagé",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tealBg
                    ) {
                        Text(
                            text = "${walks.size} prévue(s)",
                            fontWeight = FontWeight.Bold,
                            color = tealFg,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                // Switcher entre Vue Liste et Vue Calendrier
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = currentViewMode == WalkViewMode.LIST,
                        onClick = { currentViewMode = WalkViewMode.LIST },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        icon = {},
                        modifier = Modifier.testTag("segment_walk_list")
                    ) {
                        Text("📋 Liste des balades (${walks.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    SegmentedButton(
                        selected = currentViewMode == WalkViewMode.CALENDAR,
                        onClick = { currentViewMode = WalkViewMode.CALENDAR },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        icon = {},
                        modifier = Modifier.testTag("segment_walk_calendar")
                    ) {
                        Text("📅 Calendrier complet", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ==========================================
        // VUE 1 : CALENDRIER COMPLET DES BALADES
        // ==========================================
        if (currentViewMode == WalkViewMode.CALENDAR) {
            item {
                DuoWalksCalendarSection(
                    walks = walks,
                    onOpenReview = onOpenWalkReview,
                    onTakePhoto = { walkId ->
                        targetWalkForPhoto = walkId
                        cameraLauncher.launch(null)
                    },
                    onOpenChat = onOpenChat
                )
            }
        } else {
            // ==========================================
            // VUE 2 : LISTE DES BALADES
            // ==========================================
            if (walks.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🌲", fontSize = 42.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Aucune balade prévue pour le moment",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Proposez une balade à vos matchs pour faire courir vos toutous ensemble !",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                item {
                    Text(
                        text = "VOS RENDEZ-VOUS CANINS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DogTealSecondary
                    )
                }

                items(walks) { (match, walk) ->
                    WalkCardItem(
                        walk = walk,
                        match = match,
                        currentUserId = currentUserId,
                        userProfile = userProfile,
                        onRespondToWalkProposal = { accept ->
                            onRespondToWalkProposal(match.id, walk.id, accept)
                        },
                        onOpenChat = { onOpenChat(match) },
                        onOpenReview = { onOpenWalkReview(walk) },
                        onTakePhoto = {
                            targetWalkForPhoto = walk.id
                            cameraLauncher.launch(null)
                        },
                        onPickPhoto = {
                            targetWalkForPhoto = walk.id
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }
            }

            // Section: Available Matches to invite (hors compte admin officiel)
            if (walkEligibleMatches.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "PROPOSER UNE NOUVELLE BALADE À UN MATCH",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(walkEligibleMatches) { match ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                            ) {
                                val matchPhoto = match.profile.allCardPhotos.firstOrNull()?.first ?: match.profile.dog.photoUris.firstOrNull()
                                if (!matchPhoto.isNullOrBlank()) {
                                    AvatarOrPhotoImage(
                                        model = matchPhoto,
                                        contentDescription = match.profile.dog.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else if (match.profile.dog.imageResId != null) {
                                    Image(
                                        painter = painterResource(id = match.profile.dog.imageResId),
                                        contentDescription = match.profile.dog.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(match.profile.dog.breed.emoji, fontSize = 22.sp)
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${match.profile.dog.name} & ${match.profile.human.name}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "${match.profile.dog.breed.displayName} • ${match.profile.dog.displayAge}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = { onProposeWalk(match.profile) },
                                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("invite_walk_match_${match.profile.id}")
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Inviter", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Section: Safety & Duo Walk Guidelines
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DogCoralLight.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🐕🐾", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Les 4 règles d'or de la balade en duo",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = DogCoralDark
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val tips = listOf(
                            "1. Rencontre en terrain neutre : évitez le territoire habituel d'un des chiens.",
                            "2. Marche en parallèle : marchez côte à côte à distance respectueuse avant le contact direct.",
                            "3. Laisse détendue : les tensions sur la laisse créent du stress chez le chien.",
                            "4. Écoute du langage corporel : respectez si l'un des chiens demande une pause."
                        )
                        tips.forEach { tip ->
                            Text(
                                text = tip,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalkCardItem(
    walk: DuoWalkInvitation,
    match: MatchItem,
    currentUserId: String,
    userProfile: UserProfileData = UserProfileData(),
    onRespondToWalkProposal: (Boolean) -> Unit,
    onOpenChat: () -> Unit,
    onOpenReview: () -> Unit,
    onTakePhoto: () -> Unit,
    onPickPhoto: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val tealFg = if (isDark) DarkModeTealText else DogTealDark
    val tealBg = if (isDark) DarkModeTealContainer else DogTealContainer
    val amberFg = if (isDark) DarkModeAmberText else DogAmberDark
    val amberBg = if (isDark) DarkModeAmberContainer else DogAmberLight.copy(alpha = 0.7f)
    val coralFg = if (isDark) DarkModeCoralText else DogCoralDark
    val isPending = walk.status == WalkStatus.PROPOSEE
    val canResponderValidate = isPending && walk.proposerId.isNotBlank() && walk.proposerId != currentUserId
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("walk_card_${walk.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Status and Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(walk.status.badgeColorHex).copy(alpha = 0.18f)
                ) {
                    Text(
                        text = walk.status.label,
                        color = Color(walk.status.badgeColorHex),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Schedule, contentDescription = null, tint = DogTealSecondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = walk.dateTime,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = tealFg
                    )
                }
            }

            if (canResponderValidate) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onRespondToWalkProposal(true) },
                        colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 44.dp).testTag("accept_walk_card_${walk.id}")
                    ) {
                        Text("Accepter ✅", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onRespondToWalkProposal(false) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = coralFg),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 44.dp).testTag("decline_walk_card_${walk.id}")
                    ) {
                        Text("Refuser ❌", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else if (isPending) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = amberBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "⏳ En attente de validation par ${walk.partnerName}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = amberFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }

            // Météo prévue
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = amberBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "☀️ Météo : ${walk.weatherForecast}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = amberFg
                    )
                }
            }

            // Partner details
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, DogTealSecondary, CircleShape)
                ) {
                    val walkPartnerPhoto = match.profile.allCardPhotos.firstOrNull()?.first ?: match.profile.dog.photoUris.firstOrNull()
                    if (!walkPartnerPhoto.isNullOrBlank()) {
                        AvatarOrPhotoImage(
                            model = walkPartnerPhoto,
                            contentDescription = match.profile.dog.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (match.profile.dog.imageResId != null) {
                        Image(
                            painter = painterResource(id = match.profile.dog.imageResId),
                            contentDescription = match.profile.dog.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(match.profile.dog.breed.emoji, fontSize = 24.sp)
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${walk.dogName} avec ${walk.partnerName}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        if (match.profile.human.isCertifiedMaster) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("🛡️", fontSize = 14.sp)
                        }
                    }
                    Text(
                        text = "${walk.dogBreed} • ⭐ ${match.profile.human.trustRating} / 5",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Location
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = DogCoralPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = walk.location,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (walk.status == WalkStatus.CONFIRMEE) {
                WalkCompatibilityCard(
                    userProfile = userProfile,
                    partnerProfile = match.profile
                )
            }

            // PHOTO SOUVENIR DE LA RENCONTRE
            if (!walk.souvenirPhotoUri.isNullOrBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("📸 Photo souvenir de la rencontre :", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DogTealDark)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = walk.souvenirPhotoUri,
                            contentDescription = "Photo souvenir de la rencontre",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // COMPTE-RENDU & AVIS CERTIFIÉ
            if (walk.reviewReport != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DogTealContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⭐".repeat(walk.reviewReport.stars), fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Compte-rendu certifié (${walk.reviewReport.stars}/5)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DogTealDark
                            )
                        }
                        Text(
                            text = walk.reviewReport.aiSummary,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Bouton Photo de la rencontre
                FilledTonalButton(
                    onClick = onTakePhoto,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).testTag("take_walk_photo_btn_${walk.id}")
                ) {
                    Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (walk.souvenirPhotoUri.isNullOrBlank()) "Photo 📸" else "Changer 📸",
                        fontSize = 11.sp
                    )
                }

                // Bouton Compte-rendu
                Button(
                    onClick = onOpenReview,
                    colors = ButtonDefaults.buttonColors(containerColor = DogAmberTertiary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).testTag("review_walk_btn_${walk.id}")
                ) {
                    Icon(imageVector = Icons.Default.Star, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (walk.reviewReport == null) "Compte-rendu ⭐" else "Modifier avis ⭐",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Bouton Discuter
            OutlinedButton(
                onClick = onOpenChat,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Discuter avec ${walk.partnerName}", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun DuoWalksCalendarSection(
    walks: List<Pair<MatchItem, DuoWalkInvitation>>,
    onOpenReview: (DuoWalkInvitation) -> Unit,
    onTakePhoto: (walkId: String) -> Unit,
    onOpenChat: (MatchItem) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("duo_walks_calendar_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("📅", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Calendrier des Balades", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Retrouvez toutes vos rencontres canines programmées", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Bandeau Jours de la semaine / Agenda
            val daysOfWeek = listOf("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                daysOfWeek.forEachIndexed { index, day ->
                    val isWeekend = index >= 5
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isWeekend) DogTealContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.width(42.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(day, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isWeekend) DogTealDark else MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(4.dp))
                            // Indicateur de balade
                            if (walks.isNotEmpty() && isWeekend) {
                                Text("🐾", fontSize = 12.sp)
                            } else {
                                Text("•", fontSize = 12.sp, color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (walks.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("📆", fontSize = 32.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Aucune date dans le calendrier pour l'instant", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Invitez un match pour planifier une balade !", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Text("PROCHAINES DATES FIXÉES :", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DogTealSecondary)

                walks.forEach { (match, walk) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🗓️", fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(walk.dateTime, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DogTealDark)
                                }
                                Surface(
                                    color = Color(walk.status.badgeColorHex).copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = walk.status.label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(walk.status.badgeColorHex),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text(
                                text = "🐾 ${walk.dogName} avec ${walk.partnerName} (${walk.dogBreed})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Text(
                                text = "📍 ${walk.location} • Météo : ${walk.weatherForecast}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TextButton(onClick = { onTakePhoto(walk.id) }) {
                                    Text("📸 Photo", fontSize = 11.sp)
                                }
                                TextButton(onClick = { onOpenReview(walk) }) {
                                    Text("⭐ Compte-rendu", fontSize = 11.sp)
                                }
                                TextButton(onClick = { onOpenChat(match) }) {
                                    Text("💬 Message", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
