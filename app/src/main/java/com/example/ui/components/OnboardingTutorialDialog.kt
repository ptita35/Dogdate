package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.DogPlayStyle
import com.example.ui.theme.*

enum class TutorialStep(
    val title: String,
    val shortLabel: String,
    val emoji: String,
    val themeColor: Color
) {
    WELCOME_MODES("Démarrage, Profils & Menu rapide", "1. Bienvenue", "🐾", DogCoralPrimary),
    MATCHING_FLASH("Rencontres, Affinités, Chat & Radar", "2. Rencontres", "⚡", Color(0xFFD81B60)),
    PLAY_STYLES("Styles de jeu, Ruban Jaune & Duo", "3. Entente", "🎮", Color(0xFFE65100)),
    PRO_PETSITTING("Pet-Sitting Pro, RDV & Revenus", "4. Espace Pro", "💼", Color(0xFF0F766E)),
    MAP_COMMUNITY("Carte, GPS, Entraide & Clubs", "5. Carte & Vie", "🗺️", DogTealSecondary),
    HEALTH_EDUCATION("Routine, Calculateurs, Santé & Éduc", "6. Santé & Outils", "🩺", Color(0xFF00897B)),
    SAFETY_TRUST("Sécurité, SOS & Autorisations", "7. Sécurité", "🛡️", Color(0xFF6A1B9A))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingTutorialDialog(
    onDismiss: () -> Unit,
    isProAccount: Boolean = false,
    modifier: Modifier = Modifier
) {
    var currentStepIndex by remember { mutableIntStateOf(0) }
    var isAllInOneView by remember { mutableStateOf(false) }

    val steps = TutorialStep.entries
    val currentStep = steps[currentStepIndex]
    val tabsListState = rememberLazyListState()
    val contentScrollState = rememberScrollState()

    LaunchedEffect(currentStepIndex, isAllInOneView) {
        if (!isAllInOneView) {
            tabsListState.animateScrollToItem(currentStepIndex)
            contentScrollState.scrollTo(0)
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (currentStepIndex + 1).toFloat() / steps.size.toFloat(),
        animationSpec = tween(durationMillis = 240),
        label = "tutorial_progress"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 620.dp)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(26.dp))
                .testTag("onboarding_tutorial_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // ==========================================
                // 1. TOP HEADER BAR + PROGRESS
                // ==========================================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    currentStep.themeColor.copy(alpha = 0.16f),
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = currentStep.themeColor.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, currentStep.themeColor.copy(alpha = 0.35f)),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(currentStep.emoji, fontSize = 22.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Guide DogDate",
                                            fontSize = 17.sp,
                                            lineHeight = 21.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isProAccount) {
                                            TutorialBadgePill(
                                                text = "MODE PRO",
                                                color = Color(0xFF0F766E)
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (isAllInOneView) {
                                            "Vue complète · ${steps.size} chapitres essentiels"
                                        } else {
                                            "Étape ${currentStepIndex + 1}/${steps.size} · ${currentStep.title}"
                                        },
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = currentStep.themeColor,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { isAllInOneView = !isAllInOneView },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("toggle_tutorial_view_mode")
                                ) {
                                    Icon(
                                        imageVector = if (isAllInOneView) Icons.Default.ViewCarousel else Icons.AutoMirrored.Filled.FormatListBulleted,
                                        contentDescription = if (isAllInOneView) "Passer en mode étape par étape" else "Afficher tout le guide",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                TextButton(
                                    onClick = onDismiss,
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = "Passer",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("close_tutorial_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Fermer le tutoriel",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (!isAllInOneView) {
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                color = currentStep.themeColor,
                                trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                            )
                        }
                    }
                }

                // ==========================================
                // 2. STEP TABS (SCROLLABLE STEPPER)
                // ==========================================
                if (!isAllInOneView) {
                    LazyRow(
                        state = tabsListState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(steps) { idx, step ->
                            val isSelected = idx == currentStepIndex
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) step.themeColor else MaterialTheme.colorScheme.surface,
                                border = if (isSelected) null else BorderStroke(
                                    1.dp,
                                    if (isProAccount && step == TutorialStep.PRO_PETSITTING) {
                                        step.themeColor.copy(alpha = 0.55f)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                    }
                                ),
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { currentStepIndex = idx }
                                    .testTag("tutorial_step_tab_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(step.emoji, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = step.shortLabel,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                }

                // ==========================================
                // 3. SCROLLABLE STEP CONTENT
                // ==========================================
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(contentScrollState)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (isAllInOneView) {
                        Step1WelcomeModesContent(onJumpToProStep = null)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Step2MatchingAndFlashContent()
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Step3PlayStylesContent()
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Step4ProPetSittingContent()
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Step5MapCommunityContent()
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Step6HealthEducationAiContent()
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Step7SafetyAndTrustContent()
                    } else {
                        AnimatedContent(
                            targetState = currentStep,
                            transitionSpec = {
                                val forward = targetState.ordinal >= initialState.ordinal
                                val slideIn = slideInHorizontally(tween(220)) { width ->
                                    if (forward) width / 4 else -width / 4
                                } + fadeIn(tween(200))
                                val slideOut = slideOutHorizontally(tween(180)) { width ->
                                    if (forward) -width / 4 else width / 4
                                } + fadeOut(tween(150))
                                slideIn togetherWith slideOut
                            },
                            label = "tutorial_step_transition"
                        ) { step ->
                            when (step) {
                                TutorialStep.WELCOME_MODES -> Step1WelcomeModesContent(
                                    onJumpToProStep = {
                                        currentStepIndex = TutorialStep.PRO_PETSITTING.ordinal
                                    }
                                )
                                TutorialStep.MATCHING_FLASH -> Step2MatchingAndFlashContent()
                                TutorialStep.PLAY_STYLES -> Step3PlayStylesContent()
                                TutorialStep.PRO_PETSITTING -> Step4ProPetSittingContent()
                                TutorialStep.MAP_COMMUNITY -> Step5MapCommunityContent()
                                TutorialStep.HEALTH_EDUCATION -> Step6HealthEducationAiContent()
                                TutorialStep.SAFETY_TRUST -> Step7SafetyAndTrustContent()
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // ==========================================
                // 4. BOTTOM ACTION & STEPPER CONTROLS
                // ==========================================
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!isAllInOneView) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                steps.forEachIndexed { i, s ->
                                    val isSelected = i == currentStepIndex
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 4.dp)
                                            .width(if (isSelected) 24.dp else 8.dp)
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                if (isSelected) s.themeColor
                                                else MaterialTheme.colorScheme.outlineVariant
                                            )
                                            .clickable { currentStepIndex = i }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (currentStepIndex > 0) {
                                    OutlinedButton(
                                        onClick = { currentStepIndex-- },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(0.38f)
                                            .heightIn(min = 48.dp)
                                            .testTag("prev_tutorial_step_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Précédent", fontSize = 12.sp, textAlign = TextAlign.Center, maxLines = 2)
                                    }
                                }

                                Button(
                                    onClick = {
                                        if (currentStepIndex < steps.size - 1) {
                                            currentStepIndex++
                                        } else {
                                            onDismiss()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = currentStep.themeColor),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(if (currentStepIndex > 0) 0.62f else 1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("next_tutorial_step_button")
                                ) {
                                    if (currentStepIndex < steps.size - 1) {
                                        Text(
                                            text = "Suivant : ${steps[currentStepIndex + 1].shortLabel}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            lineHeight = 16.sp,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Text(
                                            text = if (isProAccount) {
                                                "Ouvrir mon Espace Pro 💼"
                                            } else {
                                                "C'est parti, explorer DogDate ! 🐾"
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        } else {
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isProAccount) Color(0xFF0F766E) else DogCoralPrimary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("dismiss_all_tutorial_button")
                            ) {
                                Text(
                                    text = if (isProAccount) {
                                        "J'ai compris, ouvrir mon Carnet de RDV ! 💼"
                                    } else {
                                        "J'ai compris, explorer DogDate ! 🐾"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// CHAPITRE 1 : DÉMARRAGE, PROFILS & NAVIGATION RAPIDE
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step1WelcomeModesContent(
    onJumpToProStep: (() -> Unit)?
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Visuel immersif de bienvenue
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 152.dp)
                .clip(RoundedCornerShape(20.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_dog_walk_hero),
                contentDescription = "Balades et rencontres DogDate en France",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(top = 56.dp, start = 14.dp, end = 14.dp, bottom = 14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DogCoralPrimary
                ) {
                    Text(
                        text = "🐾 BIENVENUE SUR DOGDATE FRANCE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Des rencontres entre personnes partageant l'amour des chiens et des animaux",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    lineHeight = 20.sp
                )
            }
        }

        // Résumé en 3 gestes simples (adaptatif pour grande police)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 3
        ) {
            QuickStartMiniPill("1️⃣", "Créez votre profil", DogCoralPrimary, Modifier.weight(1f, fill = true).widthIn(min = 90.dp))
            QuickStartMiniPill("2️⃣", "Matchez à deux", Color(0xFFD81B60), Modifier.weight(1f, fill = true).widthIn(min = 90.dp))
            QuickStartMiniPill("3️⃣", "Partagez un moment", DogTealSecondary, Modifier.weight(1f, fill = true).widthIn(min = 90.dp))
        }

        TutorialSectionLabel(text = "3 FAÇONS D'UTILISER DOGDATE", color = DogCoralPrimary)

        TutorialActionCard(
            icon = Icons.Default.Pets,
            iconColor = DogCoralPrimary,
            iconBg = DogCoralPrimary.copy(alpha = 0.14f),
            badge = "AVEC CHIEN",
            title = "❤️ Rencontres avec votre chien",
            description = "Faites des rencontres amoureuses ou amicales autour de votre passion canine commune, puis partagez vos premières sorties en duo."
        )

        TutorialActionCard(
            icon = Icons.Default.FavoriteBorder,
            iconColor = Color(0xFFD81B60),
            iconBg = Color(0xFFD81B60).copy(alpha = 0.14f),
            badge = "SANS ANIMAL",
            title = "🤝 Sans animal & Amoureux des chiens",
            description = "Pas de chien mais passionné(e) d'animaux ? Rencontrez des célibataires ou amis partageant les mêmes valeurs et rejoignez des balades."
        )

        TutorialActionCard(
            icon = Icons.Default.BusinessCenter,
            iconColor = Color(0xFF0F766E),
            iconBg = Color(0xFF0F766E).copy(alpha = 0.14f),
            badge = "SANS SWIPE",
            title = "💼 Compte Pro Pet-Sitter",
            description = "Un espace 100 % pro avec Carnet de RDV, grille horaire, tarifs et clients (SIRET, ACACED, RC Pro)."
        )

        if (onJumpToProStep != null) {
            OutlinedButton(
                onClick = onJumpToProStep,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF0F766E).copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.EventNote,
                    contentDescription = null,
                    tint = Color(0xFF0F766E),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Découvrir directement l'Espace Pro & Carnet de RDV",
                    color = Color(0xFF0F766E),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        TutorialSectionLabel(text = "NAVIGATION RAPIDE & ASTUCES", color = DogCoralPrimary)

        TutorialActionCard(
            icon = Icons.Default.Apps,
            iconColor = MaterialTheme.colorScheme.primary,
            iconBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            badge = "RACCOURCIS",
            title = "⊞ Menu plein écran (9 carrés) & Menu sur le logo",
            description = "Touchez l'icône centrale à 9 carrés en bas pour ouvrir toutes les rubriques en plein écran, ou touchez le logo DogDate en haut pour ouvrir les sous-menus rapides et choisir votre style de barre."
        )

        TutorialActionCard(
            icon = Icons.Default.PauseCircleOutline,
            iconColor = DogTealSecondary,
            iconBg = DogTealSecondary.copy(alpha = 0.14f),
            badge = "FLEXIBLE",
            title = "🌴 Mode Pause / Vacances & Multi-chiens",
            description = "Mettez votre profil en pause en un geste sans perdre vos matchs, et sélectionnez avec quel chien vous sortez aujourd'hui."
        )

        TutorialActionCard(
            icon = Icons.AutoMirrored.Filled.FactCheck,
            iconColor = PassRed,
            iconBg = PassRed.copy(alpha = 0.14f),
            badge = "ANTI-SPA",
            title = "🐶 Test « Suis-je fait pour avoir un chien ? » & Refuges SPA",
            description = "Évaluez votre quotidien en 10 questions avant d'adopter et découvrez les toutous des refuges partenaires en France."
        )

        val context = LocalContext.current
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DogTealSecondary.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = DogTealDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "🌐 Site Web officiel DogDate",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = DogTealDark
                    )
                }
                Text(
                    text = "Retrouvez aussi DogDate en ligne sur votre navigateur :",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = BetaFeedbackHelper.DOGDATE_WEBSITE_URL,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DogTealDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                OutlinedButton(
                    onClick = {
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(BetaFeedbackHelper.DOGDATE_WEBSITE_URL))
                            )
                        } catch (_: Exception) {
                            Toast.makeText(
                                context,
                                "Site : ${BetaFeedbackHelper.DOGDATE_WEBSITE_URL}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("tutorial_open_website_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Ouvrir le site Web DogDate",
                        tint = DogTealDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ouvrir le site Web DogDate",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = DogTealDark
                    )
                }
            }
        }
    }
}

// =========================================================================
// CHAPITRE 2 : RENCONTRES, AFFINITÉS, CHAT & RADAR
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step2MatchingAndFlashContent() {
    val pinkAccent = Color(0xFFD81B60)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TutorialHeroBanner(
            emoji = "⚡",
            title = "Rencontres spontanées, Affinités & Messagerie",
            description = "Repérez vos affinités en un coup d'œil, réagissez directement sur une photo et lancez la conversation sans gêne.",
            accentColor = pinkAccent
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TutorialHighlightChip("❤️ Score d'affinité", pinkAccent)
            TutorialHighlightChip("⚡ Balade Éclair 1h/2h", Color(0xFFE65100))
            TutorialHighlightChip("🕰️ Favori secret", MatchGold)
        }

        TutorialSectionLabel(text = "DÉCOUVERTE, CARTES & AFFINITÉS", color = pinkAccent)

        TutorialActionCard(
            icon = Icons.Default.Favorite,
            iconColor = DogCoralPrimary,
            iconBg = DogCoralPrimary.copy(alpha = 0.14f),
            title = "✕ Passer · ⭐ Coup de cœur · ❤️ Aimer · ℹ️ Fiche & Filtres",
            description = "Faites défiler les cartes, filtrez par gabarit, caractère, âge, distance ou créneaux horaires, et consultez l'indice d'affinité détaillé (%)."
        )

        TutorialActionCard(
            icon = Icons.Default.Star,
            iconColor = MatchGold,
            iconBg = MatchGold.copy(alpha = 0.16f),
            badge = "ANTI-STRESS",
            title = "🕰️ Favori Secret Différé (Bouton or)",
            description = "Hésitant(e) ? Programmez un envoi discret entre 2 jours et 1 semaine : l'autre personne n'est prévenue que si l'intérêt est réciproque."
        )

        TutorialActionCard(
            icon = Icons.Default.FlashOn,
            iconColor = Color(0xFFE65100),
            iconBg = Color(0xFFFF9800).copy(alpha = 0.16f),
            badge = "ÉCLAIR 1H / 2H",
            title = "⚡ Mode « Dispo pour une balade maintenant »",
            description = "Activez votre statut Balade Éclair pour 1h ou 2h : votre profil remonte en priorité auprès des membres compatibles à moins de 2 km."
        )

        TutorialActionCard(
            icon = Icons.Default.AddComment,
            iconColor = pinkAccent,
            iconBg = pinkAccent.copy(alpha = 0.14f),
            badge = "DIRECT PHOTO",
            title = "📸 Réaction directe sur une photo",
            description = "Un clin d'œil sur une photo duo ou un portrait du chien ? Aimez ou commentez cette photo précise avant même le match."
        )

        TutorialActionCard(
            icon = Icons.Default.NearMe,
            iconColor = DogTealSecondary,
            iconBg = DogTealSecondary.copy(alpha = 0.14f),
            title = "📍 Onglet « À proximité »",
            description = "Visualisez les membres autour de vous classés par distance et affinez selon vos envies du moment."
        )

        TutorialSectionLabel(text = "MESSAGERIE ENRICHIE & BRISE-GLACES", color = pinkAccent)

        TutorialActionCard(
            icon = Icons.AutoMirrored.Filled.Chat,
            iconColor = Color(0xFF5E35B1),
            iconBg = Color(0xFF5E35B1).copy(alpha = 0.14f),
            badge = "JEU & VOCAUX",
            title = "🎲 « Tu préfères… », Idées de messages, Vocaux & GPS",
            description = "Dans le chat : lancez une carte mini-jeu « Tu préfères… », obtenez une idée de premier message, envoyez photos, vocaux, position ou invitations de balade."
        )
    }
}

// =========================================================================
// CHAPITRE 3 : STYLES DE JEU, RUBAN JAUNE & BALADES DUO
// =========================================================================
@Composable
private fun Step3PlayStylesContent() {
    val amberAccent = Color(0xFFE65100)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TutorialHeroBanner(
            emoji = "🎮",
            title = "Entente canine, Ruban Jaune & Balades Duo",
            description = "Indiquez le style de jeu et le besoin d'espace de votre compagnon pour des présentations sereines dès la première minute.",
            accentColor = amberAccent
        )

        TutorialSectionLabel(text = "LES 5 STYLES DE JEU CANIN", color = amberAccent)

        DogPlayStyle.entries.forEach { style ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(style.colorHex).copy(alpha = 0.08f),
                border = BorderStroke(1.dp, Color(style.colorHex).copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(style.colorHex).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(style.emoji, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = style.label,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(style.colorHex)
                        )
                        Text(
                            text = style.description,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        TutorialActionCard(
            icon = Icons.Default.Bookmark,
            iconColor = MatchGold,
            iconBg = MatchGold.copy(alpha = 0.16f),
            title = "💛 Code du Ruban Jaune & Compatibilité",
            description = "Signalez si votre chien est très sociable, sensible ou a besoin d'espace. Chaque fiche compare aussi automatiquement vos styles de jeu et ententes."
        )

        TutorialActionCard(
            icon = Icons.Default.Checklist,
            iconColor = DogTealSecondary,
            iconBg = DogTealSecondary.copy(alpha = 0.14f),
            badge = "DANS LE CHAT",
            title = "📋 Mémo de première rencontre",
            description = "Avant un premier rendez-vous, retrouvez dans le chat les bons réflexes : marcher côte à côte en laisse détendue plutôt que face à face."
        )

        TutorialActionCard(
            icon = Icons.Default.RateReview,
            iconColor = amberAccent,
            iconBg = amberAccent.copy(alpha = 0.14f),
            badge = "POST-BALADE",
            title = "⭐ Balades Duo, Calendrier & Avis souvenir",
            description = "Planifiez vos sorties dans « Balades Duo » (avec météo) puis laissez un avis bienveillant avec photo souvenir."
        )
    }
}

// =========================================================================
// CHAPITRE 4 : PET-SITTING PRO, CARNET DE RDV & REVENUS
// =========================================================================
@Composable
private fun Step4ProPetSittingContent() {
    val proTeal = Color(0xFF0F766E)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TutorialHeroBanner(
            emoji = "💼",
            title = "Espace Pro Pet-Sitting & Carnet de RDV",
            description = "Un mode dédié aux professionnels du secteur canin (sans swipe ni rencontres) pour gérer planning, contrats, rapports et revenus.",
            accentColor = proTeal
        )

        TutorialSectionLabel(text = "POUR LES COMPTES PRO", color = proTeal)

        TutorialActionCard(
            icon = Icons.AutoMirrored.Filled.EventNote,
            iconColor = proTeal,
            iconBg = proTeal.copy(alpha = 0.14f),
            badge = "SANS SWIPE",
            title = "📅 Carnet RDV & Grille interactive Semaine / Mois",
            description = "Bloquez ou libérez vos créneaux horaires, suivez chaque prestation (Demandé → Confirmé → En cours → Terminé) et échangez avec vos clients."
        )

        TutorialActionCard(
            icon = Icons.Default.VerifiedUser,
            iconColor = proTeal,
            iconBg = proTeal.copy(alpha = 0.14f),
            badge = "CONTRAT & PASSEPORT",
            title = "🏅 Tarifs, Passeport de garde & Devis numérique",
            description = "Publiez vos formules et recevez pour chaque garde le Passeport du chien (vétérinaire, puce ICAD, ration, allergies, peurs) et l'autorisation de soins."
        )

        TutorialActionCard(
            icon = Icons.Default.PhotoCamera,
            iconColor = Color(0xFF0284C7),
            iconBg = Color(0xFF0284C7).copy(alpha = 0.14f),
            badge = "EN DIRECT",
            title = "📸 Rapports de garde en direct",
            description = "Cochez repas, balade, besoins et humeur du chien pendant la garde, avec photo envoyée instantanément au propriétaire."
        )

        TutorialActionCard(
            icon = Icons.Default.Assessment,
            iconColor = proTeal,
            iconBg = proTeal.copy(alpha = 0.14f),
            badge = "EXPORT TABLEUR",
            title = "📊 Tableau de bord Revenus",
            description = "Suivez votre chiffre d'affaires, vos gardes terminées et vos heures travaillées, avec export pratique pour votre comptabilité."
        )

        TutorialSectionLabel(text = "POUR LES PROPRIÉTAIRES", color = proTeal)

        TutorialActionCard(
            icon = Icons.Default.EventAvailable,
            iconColor = DogCoralPrimary,
            iconBg = DogCoralPrimary.copy(alpha = 0.14f),
            badge = "AVIS VÉRIFIÉS",
            title = "📲 Réserver un Pro & Avis après garde terminée",
            description = "Trouvez un professionnel certifié, réservez un créneau avec transmission du Passeport et publiez un avis vérifié après la prestation."
        )
    }
}

// =========================================================================
// CHAPITRE 5 : CARTE, GPS, WAZE, CLUBS & BANQUE DE TEMPS
// =========================================================================
@Composable
private fun Step5MapCommunityContent() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TutorialHeroBanner(
            emoji = "🗺️",
            title = "Carte de France, GPS, Entraide & Clubs",
            description = "Explorez les parcs, enregistrez vos parcours GPS, signalez les aléas terrain et partagez des sorties de quartier.",
            accentColor = DogTealSecondary
        )

        TutorialSectionLabel(text = "CARTE, CHECK-IN, GPS & BOUCLES", color = DogTealSecondary)

        TutorialActionCard(
            icon = Icons.Default.Place,
            iconColor = SuperWoofBlue,
            iconBg = SuperWoofBlue.copy(alpha = 0.14f),
            badge = "CHECK-IN LIVE",
            title = "🌳 Parcs, Check-in & Passeport des Parcs",
            description = "Repérez points d'eau, distributeurs et zones sans laisse partout en France (Paris, Lyon, Bordeaux, Nantes, Rennes…). Validez vos Check-ins pour débloquer des badges !"
        )

        TutorialActionCard(
            icon = Icons.Default.Route,
            iconColor = DogTealSecondary,
            iconBg = DogTealSecondary.copy(alpha = 0.14f),
            badge = "GPS & BOUCLE",
            title = "🛰️ Traceur GPS & Générateur de boucle",
            description = "Enregistrez vos promenades (durée, distance km) dans votre Journal, ou créez un circuit adapté à l'âge et l'énergie de votre chien."
        )

        TutorialActionCard(
            icon = Icons.Default.Explore,
            iconColor = Color(0xFFE65100),
            iconBg = Color(0xFFFF9800).copy(alpha = 0.15f),
            badge = "WAZE & SAISONS",
            title = "🚨 Alertes terrain, Saisons & Lieux abrités",
            description = "Signalez en 1 clic fontaine fermée, boue ou portail cassé ; consultez les zones tiques/chasse et les adresses abritées dog-friendly les jours de pluie."
        )

        TutorialActionCard(
            icon = Icons.Default.EmojiEvents,
            iconColor = DogAmberDark,
            iconBg = DogAmberTertiary.copy(alpha = 0.15f),
            badge = "DÉFIS & MEUTES",
            title = "🏆 Défis du mois, Balades de Meute & Album commun",
            description = "Participez aux défis bienveillants et organisez des sorties groupées avec sondages horaires et album photo."
        )

        TutorialSectionLabel(text = "CLUBS, TROC, BANQUE DE TEMPS & PROS LOCAUX", color = DogTealSecondary)

        TutorialActionCard(
            icon = Icons.Default.VolunteerActivism,
            iconColor = Color(0xFF7B1FA2),
            iconBg = Color(0xFF7B1FA2).copy(alpha = 0.14f),
            badge = "ENTRAIDE",
            title = "🤝 Clubs, Troc, Co-promenades & Banque de temps",
            description = "Rejoignez les mini-clubs (Chiots, Seniors, Canicross…), troquez vos accessoires et gagnez des Crédits Entraide en promenant le chien d'un voisin."
        )

        TutorialActionCard(
            icon = Icons.Default.Storefront,
            iconColor = DogCoralPrimary,
            iconBg = DogCoralPrimary.copy(alpha = 0.14f),
            title = "🏥 Annuaire collaboratif des Pros locaux",
            description = "Consultez et recommandez vétérinaires, ostéopathes, toiletteurs et éducateurs bienveillants près de chez vous."
        )
    }
}

// =========================================================================
// CHAPITRE 6 : ROUTINE, CALCULATEURS, SANTÉ & ÉDUCATION
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step6HealthEducationAiContent() {
    val healthTeal = Color(0xFF00897B)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TutorialHeroBanner(
            emoji = "🩺",
            title = "Routine quotidienne, Calculateurs & Bien-être",
            description = "Des outils pratiques pensés pour le quotidien de votre chien, accessibles à tout moment depuis le menu central.",
            accentColor = healthTeal
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TutorialHighlightChip("⏱️ Chrono Flair", healthTeal)
            TutorialHighlightChip("🥣 Calculateurs ration & âge", DogCoralPrimary)
            TutorialHighlightChip("🥗 Aliments sûrs", PassRed)
        }

        TutorialSectionLabel(text = "NOUVEAUX OUTILS QUOTIDIENS", color = healthTeal)

        TutorialActionCard(
            icon = Icons.Default.CheckCircle,
            iconColor = healthTeal,
            iconBg = healthTeal.copy(alpha = 0.14f),
            badge = "NOUVEAU",
            title = "✅ Routine Quotidienne & Chrono Activité / Flair",
            description = "Suivez vos tâches du jour (sorties, gamelle, balade, jeu) avec compteur de série et un chrono intégré (5, 10, 15 ou 20 min) pour les séances de flair."
        )

        TutorialActionCard(
            icon = Icons.Default.Calculate,
            iconColor = DogCoralPrimary,
            iconBg = DogCoralPrimary.copy(alpha = 0.14f),
            badge = "PRATIQUE",
            title = "🧮 Calculateurs Canins : Ration, Eau & Âge humain",
            description = "Estimez en quelques secondes la ration de croquettes (g), les repas et l'eau (ml) selon son profil, ainsi que son âge équivalent humain selon son gabarit."
        )

        TutorialSectionLabel(text = "ALIMENTATION SÛRE, LANGAGE & SANTÉ", color = healthTeal)

        TutorialActionCard(
            icon = Icons.Default.Biotech,
            iconColor = PassRed,
            iconBg = PassRed.copy(alpha = 0.14f),
            badge = "VÉRIFICATEUR",
            title = "🥗 Guide « Peut-il manger ça ? » (Aliments & Plantes)",
            description = "Vérifiez par recherche ou photo si un aliment ou une plante est sans danger pour votre chien, avec les bons réflexes vétérinaires."
        )

        TutorialActionCard(
            icon = Icons.Default.CameraAlt,
            iconColor = Color(0xFF5E35B1),
            iconBg = Color(0xFF5E35B1).copy(alpha = 0.14f),
            badge = "ATTITUDES",
            title = "🐾 Comprendre le langage de votre chien (Photo)",
            description = "Importez une photo pour décrypter la posture des oreilles, de la queue et savoir s'il est détendu, joueur ou s'il demande du calme."
        )

        TutorialActionCard(
            icon = Icons.Default.School,
            iconColor = DogAmberDark,
            iconBg = DogAmberTertiary.copy(alpha = 0.15f),
            title = "🎓 Fiches d'éducation positive étape par étape",
            description = "Progressez à votre rythme sur 4 thèmes essentiels : rappel fiable, marche en laisse détendue, solitude sereine et croisement calme."
        )

        TutorialActionCard(
            icon = Icons.Default.MedicalServices,
            iconColor = healthTeal,
            iconBg = healthTeal.copy(alpha = 0.14f),
            badge = "WIDGET & VALISE",
            title = "💉 Carnet Santé, ICAD & Valise vacances",
            description = "Programmez vos rappels vaccins/vermifuge (visibles sur le Widget), exportez la fiche d'identité ICAD et cochez la checklist Valise vacances."
        )
    }
}

// =========================================================================
// CHAPITRE 7 : SÉCURITÉ EN BALADE, SOS & AUTORISATIONS
// =========================================================================
@Composable
private fun Step7SafetyAndTrustContent() {
    val purpleAccent = Color(0xFF6A1B9A)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TutorialHeroBanner(
            emoji = "🛡️",
            title = "Sécurité en balade, SOS & Confiance",
            description = "Des outils concrets pour sortir l'esprit léger : mode une main, minuteur de sécurité, alertes locales et profils vérifiés.",
            accentColor = purpleAccent
        )

        TutorialSectionLabel(text = "EN PROMENADE & RENCONTRES SÛRES", color = purpleAccent)

        TutorialActionCard(
            icon = Icons.Default.TouchApp,
            iconColor = purpleAccent,
            iconBg = purpleAccent.copy(alpha = 0.14f),
            badge = "UNE MAIN",
            title = "🖐️ Mode « Une main / Laisse en main »",
            description = "Interface simplifiée à gros boutons pendant la balade pour valider un check-in, signaler un danger ou accéder aux urgences sans quitter votre chien des yeux."
        )

        TutorialActionCard(
            icon = Icons.Default.Shield,
            iconColor = DogTealDark,
            iconBg = DogTealSecondary.copy(alpha = 0.14f),
            badge = "MINUTEUR RETOUR",
            title = "🛡️ Balade en sécurité & Contact de confiance",
            description = "Prévenez un proche du lieu et de l'heure de votre sortie avec une durée limite (45, 90 ou 120 min) : sans confirmation de retour, un message d'alerte est préparé."
        )

        TutorialSectionLabel(text = "URGENCES, CONFIANCE & AUTORISATIONS", color = PassRed)

        TutorialActionCard(
            icon = Icons.Default.Campaign,
            iconColor = PassRed,
            iconBg = PassRed.copy(alpha = 0.14f),
            badge = "RAYON 5 KM",
            title = "🚨 SOS Animal perdu / trouvé & Affiche instantanée",
            description = "Publiez une alerte autour de vous et générez une affiche prête à partager (photo, race, secteur, puce ICAD, téléphone)."
        )

        TutorialActionCard(
            icon = Icons.Default.Warning,
            iconColor = DogAmberDark,
            iconBg = DogAmberTertiary.copy(alpha = 0.15f),
            title = "⚠️ Dangers temps réel, Bitume chaud & Anti-Poison",
            description = "Signalez chenilles processionnaires, cyanobactéries ou appâts, surveillez la chaleur au sol et appelez en un geste les Urgences Vétérinaires."
        )

        TutorialActionCard(
            icon = Icons.Default.Verified,
            iconColor = Color(0xFF1565C0),
            iconBg = Color(0xFF1565C0).copy(alpha = 0.14f),
            badge = "CONFIANCE",
            title = "🛡️ Badge Maître Certifié, Modération & Support",
            description = "Obtenez le bouclier bleu, signalez tout comportement inapproprié et contactez l'équipe : Dogdate (dogdate@netc.fr), Assistance Dogdate (dogdate-assistance@netc.fr), Dogdate - France_Pro & partenaires (dogdate-france-pro@netc.fr), Dogdate - Rennes (dogdate-rennes@netc.fr) ou Dogdate - France_communauté (dogdate-france@netc.fr)."
        )

        // Encart rassurant expliquant les autorisations système demandées juste après
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DogTealSecondary.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(DogTealSecondary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = DogTealDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🔔 Autorisations proposées après ce guide",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = DogTealDark
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Une fois ce guide fermé (et votre compte prêt), votre téléphone vous proposera d'autoriser les notifications (messages, matchs, rappels) puis la localisation (parcs et duos autour de vous).",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

// =========================================================================
// COMPOSANTS REUTILISABLES POUR LE TUTORIEL
// =========================================================================
@Composable
private fun QuickStartMiniPill(
    emoji: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.30f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TutorialHighlightChip(
    text: String,
    color: Color
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.32f))
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun TutorialHeroBanner(
    emoji: String,
    title: String,
    description: String,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = accentColor.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.16f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(emoji, fontSize = 24.sp)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = accentColor
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun TutorialSectionLabel(
    text: String,
    color: Color
) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.6.sp,
        color = color,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun TutorialBadgePill(
    text: String,
    color: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(0.8.dp, color.copy(alpha = 0.35f))
    ) {
        Text(
            text = text,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun TutorialActionCard(
    icon: ImageVector,
    iconColor: Color,
    iconBg: Color,
    title: String,
    description: String,
    badge: String? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!badge.isNullOrBlank()) {
                        TutorialBadgePill(text = badge, color = iconColor)
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
