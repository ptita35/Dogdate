package com.example.ui.components

import androidx.compose.animation.*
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
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.model.DogBreed
import com.example.model.DogEnergy
import com.example.model.DogProfile
import com.example.model.DogSize
import com.example.ui.theme.*

/**
 * Interface Compose Material 3 pour afficher le profil d'un chien
 * incluant son Nom, son Âge et sa Race avec un design moderne et soigné.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DogProfileCard(
    dog: DogProfile,
    modifier: Modifier = Modifier,
    ownerName: String? = null,
    ownerCity: String? = null,
    onProposeWalk: (() -> Unit)? = null,
    onLikeDog: (() -> Unit)? = null,
    onViewFullPhotos: (() -> Unit)? = null
) {
    var activePhotoIndex by remember(dog.id) { mutableStateOf(0) }
    val photos = dog.photoUris

    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("dog_profile_card_${dog.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // ==========================================
            // 1. BANNIÈRE PHOTO OU AVATAR AVEC BADGES
            // ==========================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(DogCoralLight, DogCoralDark)
                        )
                    )
            ) {
                if (photos.isNotEmpty()) {
                    val validIndex = activePhotoIndex.coerceIn(0, photos.size - 1)
                    AvatarOrPhotoImage(
                        model = photos[validIndex],
                        contentDescription = "Photo de ${dog.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (dog.imageResId != null) {
                    Image(
                        painter = painterResource(id = dog.imageResId),
                        contentDescription = "Photo de ${dog.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dog.breed.emoji,
                            fontSize = 80.sp
                        )
                    }
                }

                // Dégradé sombre en bas pour lisibilité
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.35f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )

                // Top badges : Race Emoji + Stérilisation
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Badge Race Pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.65f),
                        contentColor = Color.White
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(dog.breed.emoji, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = dog.displayBreed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Badge Stérilisé(e) ou Sexe
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (dog.isSterilized) DogTealSecondary else DogAmberTertiary,
                        contentColor = Color.White
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (dog.gender.contains("Femelle", true)) "♀" else "♂", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (dog.isSterilized) "Stérilisé(e)" else dog.gender,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Bas de la photo : NOM et ÂGE du chien mis en avant en grand
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // NOM DU CHIEN
                        Text(
                            text = dog.name,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))

                        // ÂGE DU CHIEN EN BADGE DISTINCTIF
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DogAmberTertiary
                        ) {
                            Text(
                                text = dog.displayAge,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // RACE DU CHIEN
                    Text(
                        text = "Race : ${dog.displayBreed}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            // Vignettes photos si plusieurs photos
            if (photos.size > 1) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(photos.indices.toList()) { idx ->
                        val isSel = idx == activePhotoIndex
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (isSel) 2.dp else 1.dp,
                                    color = if (isSel) DogCoralPrimary else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { activePhotoIndex = idx }
                        ) {
                            AvatarOrPhotoImage(
                                model = photos[idx],
                                contentDescription = "Photo ${idx + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            // ==========================================
            // 2. CORPS DU PROFIL AVEC COMPOSANTS MATERIAL 3
            // ==========================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Fiche récapitulative des caractéristiques clés : Gabarit, Énergie, Sociabilité
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    // Gabarit
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Gabarit",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = dog.size.label,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = dog.size.weightInfo,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    VerticalDivider(modifier = Modifier.height(36.dp))

                    // Niveau d'énergie
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Énergie",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(dog.energy.emoji, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = dog.energy.label.substringBefore(" /"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    VerticalDivider(modifier = Modifier.height(36.dp))

                    // Enfants
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Enfants",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (dog.goodWithKids) "Adore 👶" else "Réservé ⚠️",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Tempérament (Chips Material 3)
                if (dog.temperament.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Tempérament & Personnalité :",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            dog.temperament.forEach { trait ->
                                SuggestionChip(
                                    onClick = { },
                                    label = { Text(trait, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                    )
                                )
                            }
                        }
                    }
                }

                // Sociabilité congénères
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = { },
                        label = {
                            Text(
                                text = if (dog.isSociableWithMales) "Sociable Mâles 🐶" else "Sélectif Mâles",
                                fontSize = 11.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (dog.isSociableWithMales) Icons.Default.Check else Icons.Default.Close,
                                contentDescription = null,
                                tint = if (dog.isSociableWithMales) LikeGreen else PassRed,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )

                    AssistChip(
                        onClick = { },
                        label = {
                            Text(
                                text = if (dog.isSociableWithFemales) "Sociable Femelles 🐕" else "Sélectif Femelles",
                                fontSize = 11.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (dog.isSociableWithFemales) Icons.Default.Check else Icons.Default.Close,
                                contentDescription = null,
                                tint = if (dog.isSociableWithFemales) LikeGreen else PassRed,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Balade favorite / Lieu de promenade
                if (dog.favoriteWalkType.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DogTealContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                contentDescription = null,
                                tint = DogTealDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Promenade idéale :",
                                    fontSize = 10.sp,
                                    color = DogTealDark
                                )
                                Text(
                                    text = dog.favoriteWalkType,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogTealDark
                                )
                            }
                        }
                    }
                }

                // Description / Bio du chien
                if (dog.bio.isNotBlank()) {
                    Text(
                        text = dog.bio,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Boutons d'action Material 3
                if (onProposeWalk != null || onLikeDog != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (onProposeWalk != null) {
                            Button(
                                onClick = onProposeWalk,
                                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_propose_walk_from_dog_card")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Proposer balade", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (onLikeDog != null) {
                            FilledTonalButton(
                                onClick = onLikeDog,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = DogCoralLight
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_like_from_dog_card")
                            ) {
                                Text("❤️ Aimer ${dog.name}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DogCoralDark)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dialogue plein écran pour afficher le profil d'un chien
 */
@Composable
fun DogProfileDialog(
    dog: DogProfile,
    onDismiss: () -> Unit,
    ownerName: String? = null,
    ownerCity: String? = null,
    onProposeWalk: (() -> Unit)? = null
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f)
                .clip(RoundedCornerShape(26.dp))
                .testTag("dog_profile_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header avec bouton de fermeture
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🐾", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Profil Canin de ${dog.name}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                // Carte profil
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    DogProfileCard(
                        dog = dog,
                        ownerName = ownerName,
                        ownerCity = ownerCity,
                        onProposeWalk = onProposeWalk
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
