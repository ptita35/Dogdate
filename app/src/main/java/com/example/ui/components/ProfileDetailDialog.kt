package com.example.ui.components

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
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ExtendedDogDateData
import com.example.model.DatingProfile
import com.example.model.DogProfile
import com.example.model.WalkTimeSlot
import com.example.ui.UserProfileData
import com.example.ui.theme.*

import coil.compose.AsyncImage
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.platform.LocalContext
import com.example.utils.SocialMediaHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileDetailDialog(
    profile: DatingProfile,
    onDismiss: () -> Unit,
    onLike: () -> Unit,
    onPass: () -> Unit,
    onSuperWoof: () -> Unit,
    onAddToFavorites: () -> Unit = {},
    onOpenDogProfile: ((DogProfile) -> Unit)? = null,
    userWalkTimeSlots: List<WalkTimeSlot> = emptyList(),
    currentUserHasPet: Boolean = true,
    userProfile: UserProfileData? = null,
    onReactToPhoto: ((String) -> Unit)? = null,
    onProposeDiscoveryWalk: (() -> Unit)? = null,
    onReportAndMonitor: (() -> Unit)? = null
) {
    var selectedPhotoIndex by remember { mutableStateOf(0) }
    val cardPhotos = profile.allCardPhotos

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.94f)
                .clip(RoundedCornerShape(26.dp))
                .testTag("profile_detail_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Image & Close Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    if (cardPhotos.isNotEmpty()) {
                        val validIndex = selectedPhotoIndex.coerceIn(0, cardPhotos.size - 1)
                        AvatarOrPhotoImage(
                            model = cardPhotos[validIndex].first,
                            contentDescription = cardPhotos[validIndex].second,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (profile.dog.photoUris.isNotEmpty()) {
                        val validIndex = selectedPhotoIndex.coerceIn(0, profile.dog.photoUris.size - 1)
                        AvatarOrPhotoImage(
                            model = profile.dog.photoUris[validIndex],
                            contentDescription = "Photo de ${profile.human.name} et ${profile.dog.name}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (profile.dog.imageResId != null) {
                        Image(
                            painter = painterResource(id = profile.dog.imageResId),
                            contentDescription = "Photo de ${profile.human.name} et ${profile.dog.name}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(DogCoralLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (profile.human.hasPet) profile.dog.breed.emoji else "💚🐾", fontSize = 70.sp)
                        }
                    }

                    // Floating close button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            .testTag("close_detail_button")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer", tint = Color.White)
                    }

                    // Badges row: Maître Certifié & Compte Pro
                    if (profile.human.isCertifiedMaster || profile.human.isProAccount) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (profile.human.isCertifiedMaster) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = DogTealSecondary
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("🛡️", fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Maître Certifié",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                            if (profile.human.isProAccount) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF0F766E)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("💼", fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = profile.human.proBusinessName.ifBlank { "Pet-Sitter Pro" },
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom info on hero image + Photo Category Badge
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (cardPhotos.isNotEmpty()) {
                            val validIndex = selectedPhotoIndex.coerceIn(0, cardPhotos.size - 1)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Black.copy(alpha = 0.75f)
                            ) {
                                Text(
                                    text = cardPhotos[validIndex].second,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.72f)
                        ) {
                            FlowRow(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${profile.human.name}, ${profile.human.age} ans",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                val allDogNames = if (profile.dogs.size > 1) profile.dogs.joinToString(" & ") { it.name } else profile.dog.name
                                val heroSuffix = if (profile.human.hasPet && allDogNames.isNotBlank()) "• 🐾 $allDogNames" else "• 💚 Aime les animaux"
                                Text(
                                    text = heroSuffix,
                                    color = DogCoralLight,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "⭐ ${profile.human.trustRating} / 5",
                                    color = DogAmberTertiary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                PresenceStatusPill(
                                    lastActiveAtMillis = profile.human.lastActiveAtMillis,
                                    isOnline = profile.human.isOnline,
                                    onDarkImage = true
                                )
                            }
                        }
                    }
                }

                // Multiple Photos thumbnails (1. Selfie Duo, 2. Maître seul, 3. Chien seul)
                val allPhotosList = if (cardPhotos.isNotEmpty()) cardPhotos.map { it.first } else profile.dog.photoUris
                if (allPhotosList.size > 1) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(allPhotosList.indices.toList()) { index ->
                            val isSelected = index == selectedPhotoIndex
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) DogCoralPrimary else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedPhotoIndex = index }
                            ) {
                                AvatarOrPhotoImage(
                                    model = allPhotosList[index],
                                    contentDescription = "Photo vignette",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    if (profile.human.isUnderSurveillance) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFEBEE),
                            border = BorderStroke(1.dp, Color(0xFFEF9A9A)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("detail_surveillance_banner")
                        ) {
                            Text(
                                text = "👁️ Profil sous surveillance (vérification en cours)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB71C1C),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // ==========================================
                    // 1. LA PERSONNE & RECHERCHE CONJOINT(E) (MIS EN AVANT EN PREMIER)
                    // ==========================================
                    Column {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${profile.human.name}, ${profile.human.age} ans",
                                        fontSize = 24.sp,
                                        lineHeight = 29.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(profile.human.gender.emoji, fontSize = 20.sp)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "📍 Secteur : ${profile.human.city}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DogTealSecondary
                                    )
                                    if (profile.human.profession.isNotBlank()) {
                                        Text(
                                            text = "• ${profile.human.profession}",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // Intent Badge (Recherche de conjoint(e))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(profile.human.datingIntent.badgeColorHex).copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "${profile.human.datingIntent.emoji} ${profile.human.datingIntent.label}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(profile.human.datingIntent.badgeColorHex),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Preference & Pet Situation tags
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DogTealContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🎯", fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Recherche : ${profile.human.lookingForGender.label}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DogTealDark
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (profile.human.hasPet) DogCoralLight else Color(0xFFE8F5E9)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (profile.human.hasPet) "🐾" else "💚", fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (profile.human.hasPet) "A un animal" else "Sans animal (adore les animaux)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (profile.human.hasPet) DogCoralDark else Color(0xFF2E7D32)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DogAmberLight
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(profile.human.petPartnerPreference.emoji, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Cherche : ${profile.human.petPartnerPreference.label}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DogAmberDark
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("À propos :", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = profile.human.bio,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Score d'affinité détaillé (#5)
                        val affinity = remember(userProfile, profile) {
                            ExtendedDogDateData.computeAffinityBreakdown(
                                user = userProfile ?: UserProfileData(
                                    hasPet = currentUserHasPet,
                                    walkTimeSlots = userWalkTimeSlots
                                ),
                                target = profile
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DogCoralLight.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth().testTag("affinity_breakdown_card")
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "✨ Score d'affinité : ${affinity.totalPercent}% — Pourquoi vous matchez",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = DogCoralDark
                                )
                                affinity.reasons.forEach { reason ->
                                    Text("• $reason", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Walk habits card
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = null, tint = DogTealSecondary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Habitudes de sorties à deux", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DogTealDark)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(profile.human.walkHabits, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)

                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Spots favoris de promenade :", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                profile.human.favoriteSpots.forEach { spot ->
                                    Text("• $spot", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        // Créneaux d'horaires & Phrases brise-glace
                        if (profile.human.walkTimeSlots.isNotEmpty() || profile.human.prompts.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            WalkTimeSlotsAndPromptsSection(
                                walkTimeSlots = profile.human.walkTimeSlots,
                                prompts = profile.human.prompts,
                                userWalkTimeSlots = userWalkTimeSlots
                            )
                        }

                        // Actions rapides : Réaction directe sur photo & Co-balade Découverte
                        if (onReactToPhoto != null || (onProposeDiscoveryWalk != null && !currentUserHasPet && profile.human.hasPet && profile.human.openForDiscoveryWalk)) {
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (onReactToPhoto != null) {
                                    OutlinedButton(
                                        onClick = {
                                            val label = cardPhotos.getOrNull(selectedPhotoIndex)?.second ?: "Photo du profil"
                                            onReactToPhoto(label)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f, fill = true)
                                            .widthIn(min = 140.dp)
                                            .heightIn(min = 48.dp)
                                            .testTag("detail_react_photo_button")
                                    ) {
                                        Text("💬 Réagir à la photo", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                                    }
                                }
                                if (onProposeDiscoveryWalk != null && !currentUserHasPet && profile.human.hasPet && profile.human.openForDiscoveryWalk) {
                                    Button(
                                        onClick = {
                                            onDismiss()
                                            onProposeDiscoveryWalk()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f, fill = true)
                                            .widthIn(min = 140.dp)
                                            .heightIn(min = 48.dp)
                                            .testTag("detail_discovery_walk_button")
                                    ) {
                                        Text("💚 Co-balade", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                                    }
                                }
                            }
                        }

                        if (onReportAndMonitor != null && profile.id != userProfile?.id && !profile.human.isAdmin) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onReportAndMonitor,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                                border = BorderStroke(1.dp, Color(0xFFEF9A9A)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("detail_report_surveillance_button")
                            ) {
                                Text("🚨 Signaler & mettre sous surveillance", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Réseaux Sociaux & Liens Publics
                        if (profile.human.hasSocialLinks) {
                            val context = LocalContext.current
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth().testTag("profile_social_links_card")
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("🌐", fontSize = 16.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Réseaux Sociaux & Contact",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = DogCoralDark
                                        )
                                    }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (profile.human.instagram.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFFCE4EC),
                                                border = BorderStroke(1.dp, Color(0xFFE91E63)),
                                                modifier = Modifier.clickable {
                                                    SocialMediaHelper.openInstagram(context, profile.human.instagram)
                                                }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("📷", fontSize = 13.sp)
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = SocialMediaHelper.formatHandle(profile.human.instagram),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFC2185B)
                                                    )
                                                }
                                            }
                                        }

                                        if (profile.human.petInstagram.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFFFF3E0),
                                                border = BorderStroke(1.dp, Color(0xFFFF9800)),
                                                modifier = Modifier.clickable {
                                                    SocialMediaHelper.openInstagram(context, profile.human.petInstagram)
                                                }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("🐶", fontSize = 13.sp)
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = SocialMediaHelper.formatHandle(profile.human.petInstagram),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFE65100)
                                                    )
                                                }
                                            }
                                        }

                                        if (profile.human.tiktok.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFE0F7FA),
                                                border = BorderStroke(1.dp, Color(0xFF00ACC1)),
                                                modifier = Modifier.clickable {
                                                    SocialMediaHelper.openTikTok(context, profile.human.tiktok)
                                                }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("🎵", fontSize = 13.sp)
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = SocialMediaHelper.formatHandle(profile.human.tiktok),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF00838F)
                                                    )
                                                }
                                            }
                                        }

                                        if (profile.human.facebook.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFE8EAF6),
                                                border = BorderStroke(1.dp, Color(0xFF3F51B5)),
                                                modifier = Modifier.clickable {
                                                    SocialMediaHelper.openFacebook(context, profile.human.facebook)
                                                }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("👥", fontSize = 13.sp)
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "Facebook",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF283593)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // ==========================================
                    // 2. LE / LES TOUTOU(S) DE COMPAGNIE (OU PASSIONNÉ SANS ANIMAL)
                    // ==========================================
                    if (!profile.human.hasPet) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFE8F5E9),
                            border = BorderStroke(1.dp, Color(0xFF2E7D32).copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("💚🐾", fontSize = 22.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Passionné(e) d'animaux (sans animal actuellement)",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B5E20)
                                    )
                                }
                                Text(
                                    text = "${profile.human.name} n'a pas encore d'animal à la maison, mais adore les animaux et recherche : ${profile.human.petPartnerPreference.label.lowercase()}.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        val dogsToDisplay = if (profile.dogs.isNotEmpty()) profile.dogs else listOf(profile.dog)
                        dogsToDisplay.forEachIndexed { dIndex, d ->
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "🐾 Toutou ${if (dogsToDisplay.size > 1) "#${dIndex + 1} : " else ": "}${d.name}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DogCoralDark
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = DogAmberLight
                                    ) {
                                        Text(
                                            text = d.displayAge,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DogCoralDark,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Dog Key Stats Card
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text("Race de l'animal :", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("${d.breed.emoji} ${d.displayBreed}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text("Gabarit & Poids :", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("${d.size.label} (${d.size.weightInfo})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text("Niveau d'énergie :", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("${d.energy.emoji} ${d.energy.label}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text("Sociable avec les congénères :", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                if (d.isSociableWithMales && d.isSociableWithFemales) "✅ Très sociable" else "⚠️ Selon feeling",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text("Style de jeu :", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(d.playStyle.bgHex),
                                                border = BorderStroke(1.dp, Color(d.playStyle.colorHex).copy(alpha = 0.5f))
                                            ) {
                                                Text(
                                                    text = "${d.playStyle.emoji} ${d.playStyle.label}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(d.playStyle.colorHex),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Encadré pédagogique du style de jeu (évite les mauvaises surprises)
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(d.playStyle.bgHex),
                                    border = BorderStroke(1.dp, Color(d.playStyle.colorHex).copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(d.playStyle.emoji, fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Comportement de jeu : ${d.playStyle.label}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(d.playStyle.colorHex)
                                            )
                                            Text(
                                                text = d.playStyle.description,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                if (d.temperament.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Caractère & Tempérament :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        d.temperament.forEach { tag ->
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = DogCoralLight
                                            ) {
                                                Text(
                                                    text = tag,
                                                    color = DogCoralDark,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (d.bio.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "« ${d.bio} »",
                                        fontSize = 13.sp,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { onOpenDogProfile?.invoke(d) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DogCoralPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("btn_open_dog_profile_${d.id}")
                                ) {
                                    Text(
                                        text = "🐾 Voir le profil complet et la galerie de ${d.name}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    } // Fin else if (profile.human.hasPet)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Bottom Action buttons with labels (Passer / Coup de cœur / Favori / Aimer)
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Pass
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.testTag("detail_pass_container")
                    ) {
                        IconButton(
                            onClick = {
                                onDismiss()
                                onPass()
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .border(1.5.dp, PassRed, CircleShape)
                                .background(Color.White, CircleShape)
                                .testTag("detail_pass_button")
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Passer", tint = PassRed, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Passer",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PassRed
                        )
                    }

                    // Super Like
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.testTag("detail_super_woof_container")
                    ) {
                        IconButton(
                            onClick = {
                                onDismiss()
                                onSuperWoof()
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .border(1.5.dp, SuperWoofBlue, CircleShape)
                                .background(Color.White, CircleShape)
                                .testTag("detail_super_woof_button")
                        ) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = "Coup de cœur", tint = SuperWoofBlue, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Coup de cœur",
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SuperWoofBlue,
                            maxLines = 2
                        )
                    }

                    // Favoris (Étoile jaune)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.testTag("detail_favorite_container")
                    ) {
                        IconButton(
                            onClick = {
                                onDismiss()
                                onAddToFavorites()
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .border(1.5.dp, DogAmberTertiary, CircleShape)
                                .background(DogAmberLight, CircleShape)
                                .testTag("detail_favorite_button")
                        ) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = "Favori", tint = MatchGold, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Favori",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DogAmberDark
                        )
                    }

                    // Like
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.testTag("detail_like_container")
                    ) {
                        IconButton(
                            onClick = {
                                onDismiss()
                                onLike()
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .background(DogCoralPrimary, CircleShape)
                                .testTag("detail_like_button")
                        ) {
                            Icon(imageVector = Icons.Default.Favorite, contentDescription = "Aimer", tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Aimer",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DogCoralPrimary
                        )
                    }
                }
            }
        }
    }
}
