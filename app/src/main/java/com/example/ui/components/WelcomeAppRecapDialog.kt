package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.DogCoralDark
import com.example.ui.theme.DogCoralLight
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealDark
import com.example.ui.theme.DogTealSecondary

/**
 * Récapitulatif d'accueil affiché à la toute première ouverture de DogDate (avant la création du compte).
 * Explique clairement l'objectif humain de l'application (rencontres entre personnes autour des animaux)
 * et permet de choisir immédiatement entre le Mode Basique (Complet) et le Mode Simplifié (Essentiel).
 */
@Composable
fun WelcomeAppRecapDialog(
    initialExperienceMode: AppExperienceMode,
    onContinue: (AppExperienceMode) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMode by remember(initialExperienceMode) { mutableStateOf(initialExperienceMode) }
    val scrollState = rememberScrollState()

    Dialog(
        onDismissRequest = { onContinue(selectedMode) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 580.dp)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(26.dp))
                .testTag("welcome_app_recap_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // En-tête humain & chaleureux
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    DogCoralPrimary.copy(alpha = 0.16f),
                                    DogTealSecondary.copy(alpha = 0.12f)
                                )
                            )
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 8.dp, top = 16.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_logo_duo_heart),
                                contentDescription = "Logo DogDate",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bienvenue sur DogDate",
                                    fontSize = 20.sp,
                                    lineHeight = 25.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Rencontrez des personnes qui partagent votre amour des chiens et des animaux",
                                    fontSize = 12.5.sp,
                                    lineHeight = 17.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = { onContinue(selectedMode) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("welcome_recap_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Fermer l'accueil",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Corps défilant adapté aux grandes polices système
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Principe clé : Rencontre humaine
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DogCoralLight.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "❤️ À quoi sert DogDate ?",
                                fontSize = 15.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = DogCoralDark
                            )
                            Text(
                                text = "DogDate est une application de rencontres humaines pour célibataires et passionnés d'animaux. Votre amour des chiens brise la glace naturellement — que vous ayez un compagnon ou que vous aimiez simplement passer du temps avec eux.",
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Comment ça marche en 3 étapes
                    Text(
                        text = "🧭 Comment utiliser l'application ?",
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    WelcomeRecapStepCard(
                        stepNumber = "1",
                        emoji = "👤",
                        title = "Créez votre profil humain",
                        description = "Présentez qui vous êtes, votre secteur et ce que vous recherchez (rencontre amoureuse, complicité, sorties). Ajoutez votre chien si vous en avez un — ou indiquez simplement que vous aimez les animaux.",
                        accentColor = DogCoralPrimary
                    )

                    WelcomeRecapStepCard(
                        stepNumber = "2",
                        emoji = "💕",
                        title = "Découvrez & matchez autour de vous",
                        description = "Parcourez les cartes de personnes compatibles dans Découverte ou filtrez par distance dans À proximité. Un Like réciproque ouvre directement la messagerie.",
                        accentColor = DogTealSecondary
                    )

                    WelcomeRecapStepCard(
                        stepNumber = "3",
                        emoji = "🌳",
                        title = "Rencontrez-vous dans la vraie vie",
                        description = "Discutez en privé, proposez un café ou une balade dans un parc de votre ville. Après votre inscription, vous pourrez aussi personnaliser le logo et la barre de menu.",
                        accentColor = Color(0xFF2E7D32)
                    )

                    // Choix du mode d'affichage dès le départ
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "🎛️ Choisissez votre niveau de simplicité",
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Vous pourrez changer de mode à tout moment depuis le menu ou Paramètres / Profil.",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        AppExperienceMode.entries.forEach { mode ->
                            val isSelected = selectedMode == mode
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) {
                                        if (mode == AppExperienceMode.SIMPLIFIED) Color(0xFFE8F5E9) else DogCoralLight.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    }
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) {
                                        if (mode == AppExperienceMode.SIMPLIFIED) Color(0xFF2E7D32) else DogCoralPrimary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { selectedMode = mode }
                                    .testTag("welcome_mode_${mode.name}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(mode.emoji, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mode.title,
                                            fontSize = 14.sp,
                                            lineHeight = 19.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = mode.subtitle,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Mode sélectionné",
                                            tint = if (mode == AppExperienceMode.SIMPLIFIED) Color(0xFF2E7D32) else DogCoralPrimary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    } else {
                                        RadioButton(
                                            selected = false,
                                            onClick = { selectedMode = mode }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Pied de page avec bouton principal large
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Button(
                            onClick = { onContinue(selectedMode) },
                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("welcome_recap_continue_button")
                        ) {
                            Text(
                                text = "Commencer (${selectedMode.shortLabel})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeRecapStepCard(
    stepNumber: String,
    emoji: String,
    title: String,
    description: String,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.16f),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = stepNumber,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = accentColor
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$emoji $title",
                    fontSize = 13.5.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
