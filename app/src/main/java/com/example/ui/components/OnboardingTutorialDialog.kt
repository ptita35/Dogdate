package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.DogPlayStyle
import com.example.ui.theme.*

enum class TutorialStep(
    val title: String,
    val shortLabel: String,
    val emoji: String,
    val themeColor: Color
) {
    WELCOME_MODES("Profils, Adoption & Mode Pause", "1. Profils", "🐾", DogCoralPrimary),
    MATCHING_FLASH("Rencontres, Affinités, Chat & Radar", "2. Rencontres", "⚡", Color(0xFFD81B60)),
    PLAY_STYLES("Styles de jeu, Ruban Jaune & Duo", "3. Entente", "🎮", Color(0xFFE65100)),
    PRO_PETSITTING("Pet-Sitting Pro, RDV & Revenus", "4. Espace Pro", "💼", Color(0xFF0F766E)),
    MAP_COMMUNITY("Carte, GPS, Waze, Clubs & Entraide", "5. Carte & Vie", "🗺️", DogTealSecondary),
    HEALTH_EDUCATION("Santé, Toxicité IA, Éduc & Valise", "6. Santé & IA", "🩺", Color(0xFF00897B)),
    SAFETY_TRUST("Sécurité, Dead Man's Switch & SOS", "7. Sécurité", "🛡️", Color(0xFF6A1B9A))
}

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
                                    currentStep.themeColor.copy(alpha = 0.14f),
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
                                            text = "Guide Complet DogDate",
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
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
                                            "Vue complète des ${steps.size} chapitres · Toutes les fonctionnalités"
                                        } else {
                                            "Étape ${currentStepIndex + 1}/${steps.size} · ${currentStep.title}"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = currentStep.themeColor,
                                        maxLines = 1,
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
                                        Text("Précédent", fontSize = 12.sp, maxLines = 1)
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
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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
// CHAPITRE 1 : PROFILS, ADOPTION RESPONSABLE & MODE PAUSE
// =========================================================================
@Composable
private fun Step1WelcomeModesContent(
    onJumpToProStep: (() -> Unit)?
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TutorialHeroBanner(
            emoji = "🐾",
            title = "Bienvenue sur DogDate : 3 façons d'y participer",
            description = "Que vous ayez un chien, que vous aimiez les animaux sans en avoir, ou que vous soyez pet-sitter professionnel, DogDate adapte vos onglets et vos rencontres.",
            accentColor = DogCoralPrimary
        )

        TutorialSectionLabel(text = "CHOIX DU COMPTE À L'INSCRIPTION", color = DogCoralPrimary)

        TutorialActionCard(
            icon = Icons.Default.Pets,
            iconColor = DogCoralPrimary,
            iconBg = DogCoralPrimary.copy(alpha = 0.14f),
            badge = "AVEC CHIEN",
            title = "🐕 Maître avec animal",
            description = "Précisez si vous recherchez une personne qui a elle aussi un animal ou simplement quelqu'un qui aime les animaux. Gérez plusieurs chiens dans le même foyer."
        )

        TutorialActionCard(
            icon = Icons.Default.FavoriteBorder,
            iconColor = Color(0xFFD81B60),
            iconBg = Color(0xFFD81B60).copy(alpha = 0.14f),
            badge = "SANS ANIMAL",
            title = "🤝 Sans animal & Co-balades « Découverte »",
            description = "Pas de chien mais passionné(e) d'animaux ? Choisissez votre préférence dès l'inscription et proposez des « Co-balades Découverte » pour accompagner un maître lors d'une promenade."
        )

        TutorialActionCard(
            icon = Icons.Default.BusinessCenter,
            iconColor = Color(0xFF0F766E),
            iconBg = Color(0xFF0F766E).copy(alpha = 0.14f),
            badge = "SANS SWIPE",
            title = "💼 Compte Pro Pet-Sitter",
            description = "Un espace 100 % professionnel : les onglets de rencontre sont remplacés par votre Carnet de RDV, votre grille de créneaux et vos clients. Renseignez SIRET, ACACED, RC Pro et secteur."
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

        TutorialSectionLabel(text = "PROFIL ENRICHI, MULTI-CHIENS & MODE PAUSE", color = DogCoralPrimary)

        TutorialActionCard(
            icon = Icons.Default.QuestionAnswer,
            iconColor = DogAmberDark,
            iconBg = DogAmberTertiary.copy(alpha = 0.15f),
            title = "💬 Prompts brise-glace, Horaires & Réseaux",
            description = "Complétez vos phrases d'accroche (« Notre balade parfaite », « Le défaut adorable de mon chien »), indiquez vos créneaux habituels (7h, midi, 19h, week-end) et liez vos comptes Instagram / TikTok / Petfluencer."
        )

        TutorialActionCard(
            icon = Icons.Default.PauseCircleOutline,
            iconColor = DogTealSecondary,
            iconBg = DogTealSecondary.copy(alpha = 0.14f),
            badge = "FLEXIBLE",
            title = "🌴 Mode Pause / Vacances & Sélecteur Multi-chiens",
            description = "Masquez temporairement votre carte (vacances, chaleurs, convalescence) sans perdre vos matchs, et sélectionnez « Avec quel chien je sors aujourd'hui ? » pour vos check-ins, RDV et suivi GPS."
        )

        TutorialSectionLabel(text = "ADOPTION RESPONSABLE & REFUGES 35", color = PassRed)

        TutorialActionCard(
            icon = Icons.AutoMirrored.Filled.FactCheck,
            iconColor = PassRed,
            iconBg = PassRed.copy(alpha = 0.14f),
            badge = "ANTI-SPA",
            title = "🐶 Test « Suis-je fait pour avoir un chien ? »",
            description = "Avant d'adopter, évaluez en 10 questions (temps, budget véto, vacances, patience) si votre quotidien est prêt afin d'éviter un abandon. Accessible dès la connexion, dans Mon Profil et dans Clubs & Troc."
        )

        TutorialActionCard(
            icon = Icons.Default.Pets,
            iconColor = Color(0xFF0F766E),
            iconBg = Color(0xFF0F766E).copy(alpha = 0.14f),
            badge = "QUIZ & REFUGES",
            title = "🎯 Quiz « Chien Idéal » & Vitrine Refuges SPA 35",
            description = "Identifiez le gabarit, l'âge et le tempérament compatibles avec votre logement/sport (avec alertes sur les races inadaptées) et consultez les fiches de chiens à adopter en Ille-et-Vilaine."
        )

        TutorialActionCard(
            icon = Icons.Default.Palette,
            iconColor = MaterialTheme.colorScheme.primary,
            iconBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            title = "🎨 Logos, Mode Sombre, Questionnaire Bêta & Support",
            description = "Personnalisez votre logo DogDate (7 styles), activez le mode sombre, partagez vos idées via le Questionnaire Bêta (période de test), consultez les CGU ou contactez le support (dogdate@netc.fr)."
        )
    }
}

// =========================================================================
// CHAPITRE 2 : RENCONTRES, AFFINITÉS, CHAT & RADAR
// =========================================================================
@Composable
private fun Step2MatchingAndFlashContent() {
    val pinkAccent = Color(0xFFD81B60)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TutorialHeroBanner(
            emoji = "⚡",
            title = "Rencontres spontanées, Affinités & Messagerie",
            description = "Comprenez vos affinités, réagissez directement sur une photo, activez le mode Balade Éclair et brisez la glace sans gêne.",
            accentColor = pinkAccent
        )

        TutorialSectionLabel(text = "DÉCOUVERTE, CARTES & AFFINITÉS", color = pinkAccent)

        TutorialActionCard(
            icon = Icons.Default.Favorite,
            iconColor = DogCoralPrimary,
            iconBg = DogCoralPrimary.copy(alpha = 0.14f),
            title = "✕ Passer · ⭐ Coup de cœur · ❤️ Aimer · ℹ️ Fiche & Filtres",
            description = "Faites défiler les cartes ou utilisez les boutons, filtrez par gabarit, caractère, âge, rayon ou horaires, et consultez sur chaque fiche l'indice d'affinité détaillé (%)."
        )

        TutorialActionCard(
            icon = Icons.Default.Star,
            iconColor = MatchGold,
            iconBg = MatchGold.copy(alpha = 0.16f),
            badge = "ANTI-STRESS",
            title = "🕰️ Favori Secret Différé (Bouton or)",
            description = "Hésitant(e) ? Programmez un envoi discret entre 2 jours et 1 semaine : l'autre personne ne reçoit votre message que si vous le souhaitez, et vous n'êtes notifié(e) qu'en cas d'intérêt mutuel."
        )

        TutorialActionCard(
            icon = Icons.Default.FlashOn,
            iconColor = Color(0xFFE65100),
            iconBg = Color(0xFFFF9800).copy(alpha = 0.16f),
            badge = "ÉCLAIR 1H / 2H",
            title = "⚡ Mode « Dispo pour une balade maintenant »",
            description = "Activez votre statut Balade Éclair pour 1h ou 2h avec une courte note : votre profil remonte en priorité auprès des membres compatibles à moins de 2 km."
        )

        TutorialActionCard(
            icon = Icons.Default.AddComment,
            iconColor = pinkAccent,
            iconBg = pinkAccent.copy(alpha = 0.14f),
            badge = "DIRECT PHOTO",
            title = "📸 Réaction directe sur une photo",
            description = "Un détail sur une photo duo ou un portrait du chien vous fait sourire ? Aimez ou commentez cette photo précise avant même d'ouvrir la discussion."
        )

        TutorialActionCard(
            icon = Icons.Default.NearMe,
            iconColor = DogTealSecondary,
            iconBg = DogTealSecondary.copy(alpha = 0.14f),
            title = "📍 Onglet « À proximité » (Autour de vous)",
            description = "Repérez les profils près de chez vous et affinez la liste par rayon (km), gabarit ou tranche d'âge."
        )

        TutorialSectionLabel(text = "MESSAGERIE ENRICHIE & BRISE-GLACES", color = pinkAccent)

        TutorialActionCard(
            icon = Icons.AutoMirrored.Filled.Chat,
            iconColor = Color(0xFF5E35B1),
            iconBg = Color(0xFF5E35B1).copy(alpha = 0.14f),
            badge = "IA & JEU",
            title = "🎲 « Tu préfères… », Brise-glace IA, Vocaux & GPS",
            description = "Dans le chat : lancez une carte mini-jeu « Tu préfères… », demandez à l'IA Gemini un premier message personnalisé, envoyez photos, vocaux, position GPS en direct ou invitations de balade."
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
            description = "Précisez le style de jeu et le besoin d'espace de votre compagnon pour des présentations sereines dès la première minute.",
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
            description = "Signalez si votre chien est très sociable, en éducation, sensible/senior ou a besoin d'espace. Chaque profil compare aussi automatiquement vos styles de jeu et ententes (enfants, congénères)."
        )

        TutorialActionCard(
            icon = Icons.Default.Checklist,
            iconColor = DogTealSecondary,
            iconBg = DogTealSecondary.copy(alpha = 0.14f),
            badge = "DANS LE CHAT",
            title = "📋 Guide express de première rencontre",
            description = "Avant un premier rendez-vous, cochez dans le chat nos réflexes clés : marcher côte à côte en laisse détendue plutôt que face à face, sans jouets au début, avec friandises."
        )

        TutorialActionCard(
            icon = Icons.Default.RateReview,
            iconColor = amberAccent,
            iconBg = amberAccent.copy(alpha = 0.14f),
            badge = "POST-BALADE",
            title = "⭐ Balades Duo, Calendrier & Avis détaillés IA",
            description = "Planifiez vos sorties dans « Balades Duo » (calendrier + météo) puis notez séparément l'entente entre chiens et l'expérience humaine avec photo souvenir et synthèse IA."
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
            description = "Un mode dédié aux professionnels du secteur canin (sans swipe ni rencontres) pour gérer votre planning, vos contrats, vos rapports et votre chiffre d'affaires.",
            accentColor = proTeal
        )

        TutorialSectionLabel(text = "POUR LES COMPTES PRO", color = proTeal)

        TutorialActionCard(
            icon = Icons.AutoMirrored.Filled.EventNote,
            iconColor = proTeal,
            iconBg = proTeal.copy(alpha = 0.14f),
            badge = "SANS SWIPE",
            title = "📅 Carnet RDV & Grille interactive Semaine / Mois",
            description = "Bloquez ou libérez vos créneaux horaires sur la grille visuelle, suivez chaque prestation (Demandé → Confirmé → En cours → Terminé), créez un RDV manuel et discutez avec vos clients."
        )

        TutorialActionCard(
            icon = Icons.Default.VerifiedUser,
            iconColor = proTeal,
            iconBg = proTeal.copy(alpha = 0.14f),
            badge = "CONTRAT & PASSEPORT",
            title = "🏅 Offres tarifées, Passeport de garde & Devis numérique",
            description = "Publiez vos tarifs (Balade 30 min, Visite, Garde, Pension) et gabarits acceptés. À chaque réservation confirmée, recevez le Passeport de garde (véto, ICAD, ration, allergies, peurs) et l'autorisation de soins d'urgence."
        )

        TutorialActionCard(
            icon = Icons.Default.PhotoCamera,
            iconColor = Color(0xFF0284C7),
            iconBg = Color(0xFF0284C7).copy(alpha = 0.14f),
            badge = "EN DIRECT",
            title = "📸 Rapports de garde en direct",
            description = "Pendant la prestation, cochez en un geste : repas pris, balade effectuée, besoins OK, humeur du chien, et joignez une photo pour rassurer le propriétaire instantanément."
        )

        TutorialActionCard(
            icon = Icons.Default.Assessment,
            iconColor = proTeal,
            iconBg = proTeal.copy(alpha = 0.14f),
            badge = "EXPORT CSV",
            title = "📊 Tableau de bord Revenus & Export Micro-entreprise",
            description = "Suivez en temps réel votre chiffre d'affaires, le nombre de gardes terminées et vos heures travaillées, puis exportez l'historique en CSV pour votre comptabilité."
        )

        TutorialSectionLabel(text = "POUR LES PROPRIÉTAIRES", color = proTeal)

        TutorialActionCard(
            icon = Icons.Default.EventAvailable,
            iconColor = DogCoralPrimary,
            iconBg = DogCoralPrimary.copy(alpha = 0.14f),
            badge = "AVIS VÉRIFIÉS",
            title = "📲 Réserver un Pro (📅 RDV) & Avis après garde terminée",
            description = "Dans « Services > Pet-Sitting & Pros », filtrez par prestation, signez le contrat numérique avec transmission auto du Passeport et publiez un avis vérifié uniquement une fois le RDV terminé."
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
            title = "Carte de Rennes, GPS, Waze canin & Entraide",
            description = "Explorez les parcs, enregistrez vos parcours GPS, signalez les aléas terrain et partagez des sorties solidaires ou des clubs de quartier.",
            accentColor = DogTealSecondary
        )

        TutorialSectionLabel(text = "CARTE, CHECK-IN, GPS & BOUCLES", color = DogTealSecondary)

        TutorialActionCard(
            icon = Icons.Default.Place,
            iconColor = SuperWoofBlue,
            iconBg = SuperWoofBlue.copy(alpha = 0.14f),
            badge = "CHECK-IN LIVE",
            title = "🌳 Parcs, Check-in & Passeport des Parcs",
            description = "Repérez fontaines, sacs et zones sans laisse à Rennes (Thabor, Gayeulles, Prairies Saint-Martin…) ou via Google Maps. Validez un Check-in au parc pour collectionner les badges du Passeport !"
        )

        TutorialActionCard(
            icon = Icons.Default.Route,
            iconColor = DogTealSecondary,
            iconBg = DogTealSecondary.copy(alpha = 0.14f),
            badge = "GPS & BOUCLE",
            title = "🛰️ Traceur GPS en direct & Générateur de boucle",
            description = "Enregistrez vos balades (durée, distance km, kcal) dans votre Journal, ou générez un parcours sur mesure selon l'âge et l'énergie du chien (Chiot, Senior, Équilibré, Sportif)."
        )

        TutorialActionCard(
            icon = Icons.Default.Explore,
            iconColor = Color(0xFFE65100),
            iconBg = Color(0xFFFF9800).copy(alpha = 0.15f),
            badge = "WAZE & SAISONS",
            title = "🚨 Waze des maîtres, Couches saisonnières & Lieux pluie",
            description = "Signalez en 1 clic fontaine fermée, distributeur vide, boue ou portail cassé ; consultez les zones de chasse/tiques/nidification, les itinéraires notés et les cafés couverts dog-friendly en cas de pluie."
        )

        TutorialActionCard(
            icon = Icons.Default.EmojiEvents,
            iconColor = DogAmberDark,
            iconBg = DogAmberTertiary.copy(alpha = 0.15f),
            badge = "DÉFIS & MEUTES",
            title = "🏆 Défis mensuels, Balades de Meute, Sondages & Album",
            description = "Relevez les défis de quartier sans compétition toxique. Dans les Balades de Meute, votez en 1 clic aux sondages horaires/lieux et partagez vos photos dans l'album commun."
        )

        TutorialSectionLabel(text = "CLUBS, TROC, BANQUE DE TEMPS & PROS LOCAUX", color = DogTealSecondary)

        TutorialActionCard(
            icon = Icons.Default.VolunteerActivism,
            iconColor = Color(0xFF7B1FA2),
            iconBg = Color(0xFF7B1FA2).copy(alpha = 0.14f),
            badge = "CRÉDITS ENTRAIDE",
            title = "🤝 Clubs, Troc, Co-promenades & Banque de temps",
            description = "Rejoignez les mini-clubs (Chiots, Seniors, Canicross, Petits gabarits), troquez/donnez vos accessoires, participez aux sorties refuges et gagnez des Crédits Entraide en promenant le chien d'un voisin."
        )

        TutorialActionCard(
            icon = Icons.Default.Storefront,
            iconColor = DogCoralPrimary,
            iconBg = DogCoralPrimary.copy(alpha = 0.14f),
            title = "🏥 Annuaire collaboratif des Pros locaux",
            description = "Consultez et enrichissez la liste des vétérinaires, ostéopathes, toiletteurs et éducateurs bienveillants recommandés par les membres rennais."
        )
    }
}

// =========================================================================
// CHAPITRE 6 : SANTÉ, TOXICITÉ IA, ÉDUCATION POSITIVE & VALISE
// =========================================================================
@Composable
private fun Step6HealthEducationAiContent() {
    val healthTeal = Color(0xFF00897B)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TutorialHeroBanner(
            emoji = "🩺",
            title = "Bien-être, Alimentation sûre & Éducation",
            description = "Protégez votre compagnon au quotidien depuis le menu central (Alimentation & Bien-être) ou votre Profil.",
            accentColor = healthTeal
        )

        TutorialSectionLabel(text = "ALIMENTATION SÛRE & LANGAGE DU CHIEN", color = healthTeal)

        TutorialActionCard(
            icon = Icons.Default.Biotech,
            iconColor = PassRed,
            iconBg = PassRed.copy(alpha = 0.14f),
            badge = "VÉRIFICATEUR",
            title = "🥗 Guide « Peut-il manger ça ? » (Aliments & Plantes)",
            description = "Recherchez chocolat, raisin, fruits, légumes ou plantes… ou prenez une photo : notre guide indique simplement si l'aliment est adapté ou à éviter, avec les bons réflexes vétérinaires."
        )

        TutorialActionCard(
            icon = Icons.Default.CameraAlt,
            iconColor = Color(0xFF5E35B1),
            iconBg = Color(0xFF5E35B1).copy(alpha = 0.14f),
            badge = "ATTITUDES",
            title = "🐾 Comprendre le langage de votre chien (Photo)",
            description = "Importez une photo de votre chien pour obtenir des pistes bienveillantes sur les oreilles, la queue et sa posture (détente, envie de jouer ou besoin de calme)."
        )

        TutorialSectionLabel(text = "ÉDUCATION, SUIVI & PAPIERS", color = healthTeal)

        TutorialActionCard(
            icon = Icons.Default.School,
            iconColor = DogAmberDark,
            iconBg = DogAmberTertiary.copy(alpha = 0.15f),
            badge = "PROGRESSIF",
            title = "🎓 Fiches d'éducation positive étape par étape",
            description = "Suivez votre progression sur 4 modules clés (rappel fiable, marche en laisse détendue, apprentissage de la solitude, croisement calme) avec conseils pratiques."
        )

        TutorialActionCard(
            icon = Icons.Default.MedicalServices,
            iconColor = healthTeal,
            iconBg = healthTeal.copy(alpha = 0.14f),
            title = "💉 Carnet Santé, Croissance, Dernière sortie & Widget",
            description = "Programmez vos rappels vaccins/vermifuge/antiparasitaires (visibles aussi sur le Widget Android), suivez le poids dans le Journal de croissance et utilisez le minuteur « Dernière sortie »."
        )

        TutorialActionCard(
            icon = Icons.Default.Badge,
            iconColor = DogTealDark,
            iconBg = DogTealSecondary.copy(alpha = 0.14f),
            badge = "EXPORT & VALISE",
            title = "🪪 Carte d'identité numérique ICAD & Valise vacances",
            description = "Partagez en 1 clic la fiche d'identité complète (puce ICAD, vaccins, véto, allergies) pour les hôtels/trains/pensions, et cochez la checklist interactive « Valise vacances & Trajet »."
        )
    }
}

// =========================================================================
// CHAPITRE 7 : SÉCURITÉ EN BALADE, DEAD MAN'S SWITCH & SOS
// =========================================================================
@Composable
private fun Step7SafetyAndTrustContent() {
    val purpleAccent = Color(0xFF6A1B9A)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TutorialHeroBanner(
            emoji = "🛡️",
            title = "Sécurité en balade, SOS & Certification",
            description = "Des réflexes pensés pour promener l'esprit tranquille : interface à une main, minuteur de retour automatique, alertes locales et assistance 24/7.",
            accentColor = purpleAccent
        )

        TutorialSectionLabel(text = "EN PROMENADE & RENCONTRES SÛRES", color = purpleAccent)

        TutorialActionCard(
            icon = Icons.Default.TouchApp,
            iconColor = purpleAccent,
            iconBg = purpleAccent.copy(alpha = 0.14f),
            badge = "UNE MAIN",
            title = "🖐️ Mode « Une main / Laisse en main »",
            description = "Activez cette vue épurée à très gros boutons pendant la promenade pour lancer un check-in, enregistrer un statut vocal rapide, signaler un danger ou ouvrir les urgences sans quitter votre chien des yeux."
        )

        TutorialActionCard(
            icon = Icons.Default.Shield,
            iconColor = DogTealDark,
            iconBg = DogTealSecondary.copy(alpha = 0.14f),
            badge = "DEAD MAN'S SWITCH",
            title = "🛡️ Balade en sécurité & Minuteur de retour automatique",
            description = "Avant un RDV, envoyez lieu, heure et prénom du binôme à votre Contact de confiance et choisissez une durée limite (45, 90 ou 120 min) : sans confirmation « Je suis bien rentré(e) » à temps, une alerte SMS pré-remplie se déclenche."
        )

        TutorialSectionLabel(text = "URGENCES, ALERTES & CONFIANCE", color = PassRed)

        TutorialActionCard(
            icon = Icons.Default.Campaign,
            iconColor = PassRed,
            iconBg = PassRed.copy(alpha = 0.14f),
            badge = "RAYON 5 KM",
            title = "🚨 SOS Animal perdu / trouvé & Affiche instantanée",
            description = "En cas de fugue ou d'animal trouvé, publiez une alerte dans un rayon de 5 km et générez une affiche officielle prête à partager (photo, race, secteur, puce ICAD, téléphone)."
        )

        TutorialActionCard(
            icon = Icons.Default.Warning,
            iconColor = DogAmberDark,
            iconBg = DogAmberTertiary.copy(alpha = 0.15f),
            title = "⚠️ Dangers temps réel, Météo Coussinets & Anti-Poison",
            description = "Signalez chenilles processionnaires, cyanobactéries, verre ou appâts, vérifiez l'alerte bitume chaud (test des 7 secondes), et appelez d'un geste les Urgences Vétérinaires 24/7 ou le CAPAE-Ouest."
        )

        TutorialActionCard(
            icon = Icons.Default.Verified,
            iconColor = Color(0xFF1565C0),
            iconBg = Color(0xFF1565C0).copy(alpha = 0.14f),
            badge = "CONFIANCE",
            title = "🛡️ Badge Maître Certifié, Modération & Support IA 24/7",
            description = "Obtenez le bouclier bleu via selfie manuscrit avec code unique, signalez tout comportement suspect et posez vos questions à l'assistant IA DogDate à tout moment."
        )
    }
}

// =========================================================================
// COMPOSANTS REUTILISABLES POUR LE TUTORIEL
// =========================================================================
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
