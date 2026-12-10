package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DatingProfile
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

import coil.compose.AsyncImage

import com.example.model.WalkTimeSlot

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SwipeCard(
    profile: DatingProfile,
    onSwipeRight: () -> Unit,
    onSwipeLeft: () -> Unit,
    onOpenDetails: () -> Unit,
    onAddToFavorites: () -> Unit = {},
    onReactToPhoto: (() -> Unit)? = null,
    userWalkTimeSlots: List<WalkTimeSlot> = emptyList(),
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val offsetX = remember(profile.id) { Animatable(0f) }
    val offsetY = remember(profile.id) { Animatable(0f) }

    val currentOnSwipeRight by rememberUpdatedState(onSwipeRight)
    val currentOnSwipeLeft by rememberUpdatedState(onSwipeLeft)
    val currentOnOpenDetails by rememberUpdatedState(onOpenDetails)

    val swipeThreshold = 320f
    val rotationAngle = (offsetX.value / 25f).coerceIn(-20f, 20f)
    val dragProgress = (kotlin.math.abs(offsetX.value) / swipeThreshold).coerceIn(0f, 1f)

    var currentPhotoIndex by remember(profile.id) { mutableStateOf(0) }
    val cardPhotos = profile.allCardPhotos

    val fontScale = LocalDensity.current.fontScale

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
            .graphicsLayer {
                rotationZ = rotationAngle
                val scale = 1f - (kotlin.math.abs(offsetX.value) / 2500f).coerceIn(0f, 0.08f)
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(profile.id) {
                detectDragGestures(
                    onDragEnd = {
                        coroutineScope.launch {
                            if (offsetX.value > swipeThreshold) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                offsetX.animateTo(1200f)
                                currentOnSwipeRight()
                            } else if (offsetX.value < -swipeThreshold) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                offsetX.animateTo(-1200f)
                                currentOnSwipeLeft()
                            } else {
                                launch { offsetX.animateTo(0f, spring()) }
                                launch { offsetY.animateTo(0f, spring()) }
                            }
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        coroutineScope.launch {
                            offsetX.snapTo(offsetX.value + dragAmount.x)
                            offsetY.snapTo(offsetY.value + dragAmount.y * 0.35f)
                        }
                    }
                )
            }
            .clip(RoundedCornerShape(28.dp))
            .shadow(8.dp, RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(28.dp))
            .clickable { currentOnOpenDetails() } // Click anywhere on the card to view full details!
            .testTag("swipe_card_${profile.id}")
    ) {
        val maxCardHeight = maxHeight
        val bottomPanelMaxHeight = (maxCardHeight * if (fontScale >= 1.2f) 0.56f else 0.50f).coerceAtLeast(210.dp)

        // Main Photo (Selfie Duo / Maître / Toutou)
        if (cardPhotos.isNotEmpty()) {
            val validIndex = currentPhotoIndex.coerceIn(0, cardPhotos.size - 1)
            AvatarOrPhotoImage(
                model = cardPhotos[validIndex].first,
                contentDescription = cardPhotos[validIndex].second,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (profile.dog.photoUris.isNotEmpty()) {
            val validIndex = currentPhotoIndex.coerceIn(0, profile.dog.photoUris.size - 1)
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
                    .background(
                        Brush.verticalGradient(
                            listOf(DogCoralLight, DogCoralDark)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (profile.human.hasPet) profile.dog.breed.emoji else "💚🐾",
                    fontSize = 90.sp
                )
            }
        }

        // Dark gradient overlay keeping upper photo vivid while anchoring bottom text
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.42f),
                        0.28f to Color.Transparent,
                        0.52f to Color.Black.copy(alpha = 0.25f),
                        0.72f to Color.Black.copy(alpha = 0.72f),
                        1.0f to Color.Black.copy(alpha = 0.94f)
                    )
                )
        )

        // Photo Dots Indicator & Type Label (Selfie Duo, Maître seul, Toutou)
        val photoCount = if (cardPhotos.isNotEmpty()) cardPhotos.size else profile.dog.photoUris.size
        if (photoCount > 1) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Dots
                Row(horizontalArrangement = Arrangement.Center) {
                    repeat(photoCount) { idx ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(if (idx == currentPhotoIndex) 8.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (idx == currentPhotoIndex) Color.White else Color.White.copy(alpha = 0.4f))
                                .clickable { currentPhotoIndex = idx }
                        )
                    }
                }

                // Photo Type Label Badge (e.g. 📸 Selfie Duo, 👤 Maître, 🐕 Toutou)
                if (cardPhotos.isNotEmpty()) {
                    val validIdx = currentPhotoIndex.coerceIn(0, cardPhotos.size - 1)
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = cardPhotos[validIdx].second,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Boutons discrets Précédent / Suivant pour parcourir les photos
            IconButton(
                onClick = {
                    currentPhotoIndex = if (currentPhotoIndex > 0) currentPhotoIndex - 1 else photoCount - 1
                },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 6.dp, top = (maxCardHeight * 0.26f).coerceAtLeast(88.dp))
                    .size(48.dp)
                    .background(Color.Black.copy(alpha = 0.30f), CircleShape)
                    .testTag("swipe_card_prev_photo")
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Photo précédente",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            IconButton(
                onClick = {
                    currentPhotoIndex = (currentPhotoIndex + 1) % photoCount
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 6.dp, top = (maxCardHeight * 0.26f).coerceAtLeast(88.dp))
                    .size(48.dp)
                    .background(Color.Black.copy(alpha = 0.30f), CircleShape)
                    .testTag("swipe_card_next_photo")
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Photo suivante",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // Top Badges: Distance + Certified Master + Pro + Flash Walk + Dating Intent (FlowRow prevents overlap at large fontScale)
        FlowRow(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(
                    start = 14.dp,
                    end = 14.dp,
                    top = if (photoCount > 1) 52.dp else 14.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.62f),
                contentColor = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = DogCoralPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${String.format("%.1f", profile.human.distanceKm)} km",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            // Dating Intent Badge (priorité rencontre humaine)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(profile.human.datingIntent.badgeColorHex),
                contentColor = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = profile.human.datingIntent.emoji, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = profile.human.datingIntent.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            PresenceStatusPill(
                lastActiveAtMillis = profile.human.lastActiveAtMillis,
                isOnline = profile.human.isOnline,
                onDarkImage = true
            )

            if (profile.human.isCertifiedMaster) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DogTealSecondary,
                    contentColor = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🛡️", fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Certifié", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (profile.human.isProAccount) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF0F766E),
                    contentColor = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💼", fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(if (profile.human.isProSubscribed) "Pro+" else "Pro", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (profile.human.isPremium) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF59E0B),
                    contentColor = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("✨", fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Premium", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (profile.human.isFlashWalkActive() && profile.human.distanceKm <= 2.0) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DogAmberTertiary,
                    contentColor = Color.White
                ) {
                    Text(
                        text = "⚡ Dispo balade",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Dynamic LIKE / PASS drag stamps
        if (offsetX.value > 60f) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LikeGreen.copy(alpha = 0.90f * dragProgress),
                border = BorderStroke(2.dp, Color.White.copy(alpha = dragProgress)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 24.dp, top = 84.dp)
                    .graphicsLayer {
                        rotationZ = -14f
                        alpha = dragProgress
                        val s = 0.85f + 0.15f * dragProgress
                        scaleX = s
                        scaleY = s
                    }
            ) {
                Text(
                    text = "J'AIME ❤️",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        } else if (offsetX.value < -60f) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PassRed.copy(alpha = 0.90f * dragProgress),
                border = BorderStroke(2.dp, Color.White.copy(alpha = dragProgress)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 24.dp, top = 84.dp)
                    .graphicsLayer {
                        rotationZ = 14f
                        alpha = dragProgress
                        val s = 0.85f + 0.15f * dragProgress
                        scaleX = s
                        scaleY = s
                    }
            ) {
                Text(
                    text = "PASSER ✕",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        // =======================================================
        // BOTTOM INFO AREA: PRIORITÉ À LA RENCONTRE HUMAINE + COMPAGNON EN DESSOUS
        // Hauteur plafonnée et scrollable pour préserver la photo et éviter toute coupure
        // =======================================================
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .heightIn(max = bottomPanelMaxHeight)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            // 1. PRÉNOM, ÂGE & BOUTONS D'ACTION RAPIDE
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${profile.human.name}, ${profile.human.age} ans ${profile.human.gender.emoji}",
                    color = Color.White,
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (onReactToPhoto != null) {
                    IconButton(
                        onClick = onReactToPhoto,
                        modifier = Modifier
                            .size(48.dp)
                            .background(DogCoralPrimary.copy(alpha = 0.88f), CircleShape)
                            .testTag("card_react_photo_button_${profile.id}")
                    ) {
                        Text("💬", fontSize = 17.sp)
                    }
                }

                IconButton(
                    onClick = onAddToFavorites,
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.28f), CircleShape)
                        .testTag("card_favorite_button_${profile.id}")
                ) {
                    Text(
                        text = if (profile.isFavorited) "⭐" else "☆",
                        fontSize = 18.sp
                    )
                }

                IconButton(
                    onClick = onOpenDetails,
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.28f), CircleShape)
                        .testTag("card_info_button_${profile.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Voir le profil complet",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 2. SECTEUR, PROFESSION & AFFINITÉ HUMAINE
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    modifier = Modifier.align(Alignment.CenterVertically)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📍", fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = profile.human.city,
                            color = Color.White,
                            fontSize = 12.sp,
                            lineHeight = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (profile.human.profession.isNotBlank()) {
                    Text(
                        text = "• ${profile.human.profession}",
                        color = Color.White.copy(alpha = 0.90f),
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
            }

            // Bio ou accroche humaine rapide
            val firstPrompt = profile.human.prompts.firstOrNull()
            val humanTeaser = firstPrompt?.let { "💬 « ${it.question} » : ${it.answer}" }
                ?: profile.human.bio.takeIf { it.isNotBlank() }

            if (!humanTeaser.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = humanTeaser,
                    color = Color.White.copy(alpha = 0.95f),
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3. POINT COMMUN ANIMAL (EN SECOND PLAN CONCIS)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.Black.copy(alpha = 0.58f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!profile.human.hasPet) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("💚", fontSize = 15.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Sans animal • Passionné(e) d'animaux",
                                color = Color.White,
                                fontSize = 12.5.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (profile.dogs.size > 1) {
                        profile.dogs.forEach { d ->
                            Text(
                                text = "🐾 Compagnon : ${d.name}, ${d.displayAge} (${d.displayBreed} ${d.breed.emoji})",
                                color = Color.White,
                                fontSize = 12.5.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🐾 Compagnon : ${profile.dog.name}, ${profile.dog.displayAge}, ${profile.dog.displayBreed} ${profile.dog.breed.emoji}",
                                color = Color.White,
                                fontSize = 12.5.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(profile.dog.yellowRibbon.badgeBgColorHex),
                                modifier = Modifier.align(Alignment.CenterVertically)
                            ) {
                                Text(
                                    text = "${profile.dog.yellowRibbon.emoji} ${profile.dog.yellowRibbon.label}",
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(profile.dog.yellowRibbon.ribbonColorHex),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    val sharedSlots = profile.human.walkTimeSlots.intersect(userWalkTimeSlots.toSet())
                    if (sharedSlots.isNotEmpty()) {
                        Text(
                            text = "🕒 Dispos communes : ${sharedSlots.joinToString(" • ") { it.shortLabel }}",
                            color = Color(0xFFA7F3D0),
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 4. INDICATION TACTILE DISCRÈTE
            Text(
                text = "👆 Touchez la carte pour découvrir ${profile.human.name}",
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}
