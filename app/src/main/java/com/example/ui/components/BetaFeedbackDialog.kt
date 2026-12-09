package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.UserProfileData
import com.example.ui.theme.DogAmberDark
import com.example.ui.theme.DogAmberLight
import com.example.ui.theme.DogCoralDark
import com.example.ui.theme.DogCoralLight
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealDark
import com.example.ui.theme.DogTealSecondary
import com.example.ui.theme.MatchGold
import com.example.ui.theme.PassRed
import com.example.utils.GoogleSheetsBetaHelper

data class BetaFeedbackSubmission(
    val testedMode: String,
    val overallRating: Int,
    val ergonomicsRating: String,
    val favoriteFeatures: Set<String>,
    val improvementAreas: Set<String>,
    val bugStatuses: Set<String>,
    val affectedScreens: Set<String>,
    val improvementDetails: String,
    val priorityNextFeatures: Set<String>,
    val suggestionsText: String,
    val npsScore: Int,
    val allowFollowUp: Boolean,
    val participantUsername: String = "",
    val followUpEmail: String = "",
    val betaReleaseNotificationChannel: String = "Notification App + E-mail"
)

object BetaFeedbackHelper {
    const val DOGDATE_WEBSITE_URL = "https://ais-pre-e5ygfuls7h5k35strea3zh-574165838451.europe-west2.run.app"
    const val DOGDATE_TEST_FORM_URL = "https://forms.gle/mZujSYMF34VerkMz6"

    private const val PREFS_NAME = "dog_dating_prefs"
    private const val KEY_BETA_COUNT = "beta_feedback_submitted_count"
    private const val KEY_BETA_LAST_MILLIS = "beta_feedback_last_millis"

    val TESTED_MODES = listOf(
        "Maître avec chien",
        "Sans animal",
        "Pro Pet-Sitter"
    )

    val ERGONOMICS_OPTIONS = listOf(
        "Très fluide ✨",
        "Correcte 👍",
        "Un peu chargée 📋",
        "Complexe 🧩"
    )

    val FAVORITE_FEATURES_OPTIONS = listOf(
        "Rencontres & Découverte",
        "Balade Éclair & Proximité",
        "Carte France & Signalements",
        "Traceur de parcours & Boucles",
        "Garde Pro & Rendez-vous",
        "Quiz Adoption & Refuges",
        "Bien-être, Alimentation & Éduc",
        "Balade en sécurité & Urgences",
        "Clubs, Troc & Entraide"
    )

    val IMPROVEMENT_AREA_OPTIONS = listOf(
        "Interface trop dense",
        "Inscription trop longue",
        "Navigation entre onglets",
        "Carte / GPS imprécis",
        "Textes ou boutons petits",
        "Temps de chargement",
        "Notifications / Alertes",
        "Manque de profils / contenu"
    )

    val BUG_STATUS_OPTIONS = listOf(
        "Aucun souci 🎉",
        "Problème visuel / mise en page",
        "Bouton sans réponse",
        "Lenteur / blocage",
        "Problème photo / message"
    )

    val AFFECTED_SCREEN_OPTIONS = listOf(
        "Connexion / Inscription",
        "Découverte / Cartes",
        "À proximité",
        "Carte / Parcs",
        "Messages & Favoris",
        "Espace Pro / Rendez-vous",
        "Mon Profil / Santé",
        "Guide / Quiz"
    )

    val PRIORITY_NEXT_OPTIONS = listOf(
        "Alléger les écrans",
        "Plus de filtres de recherche",
        "Synchro Google Agenda",
        "Plus de refuges / SPA",
        "Messagerie vocale améliorée",
        "Parrainage entre voisins",
        "Mode hors-ligne complet"
    )

    val NEXT_BETA_CHANNEL_OPTIONS = listOf(
        "Notification App + E-mail",
        "E-mail dès nouvelle version",
        "Notification App uniquement"
    )

    fun toggleMultiChoice(current: Set<String>, clicked: String): Set<String> {
        return if (clicked in current) current - clicked else current + clicked
    }

    fun toggleBugStatus(current: Set<String>, clicked: String): Set<String> {
        val noBugOption = BUG_STATUS_OPTIONS.first()
        if (clicked == noBugOption) {
            return setOf(noBugOption)
        }
        val withoutNoBug = current - noBugOption
        val updated = if (clicked in withoutNoBug) {
            withoutNoBug - clicked
        } else {
            withoutNoBug + clicked
        }
        return updated.ifEmpty { setOf(noBugOption) }
    }

    fun hasReportedBugs(bugStatuses: Set<String>): Boolean {
        val noBugOption = BUG_STATUS_OPTIONS.first()
        return bugStatuses.any { it != noBugOption && it != "Aucun bug 🎉" }
    }

    fun defaultModeForProfile(profile: UserProfileData): String = when {
        profile.isProAccount -> "Pro Pet-Sitter"
        profile.hasPet -> "Maître avec chien"
        else -> "Sans animal"
    }

    fun ratingLabel(rating: Int): String = when (rating) {
        1 -> "1/5 · À revoir"
        2 -> "2/5 · Perfectible"
        3 -> "3/5 · Prometteur"
        4 -> "4/5 · Très sympa"
        5 -> "5/5 · Coup de cœur !"
        else -> "Touchez une étoile pour noter"
    }

    fun isSubmissionValid(submission: BetaFeedbackSubmission): Boolean {
        return submission.overallRating in 1..5
    }

    fun buildSubject(submission: BetaFeedbackSubmission): String {
        return "[Bêta Test ${submission.overallRating}/5 ★ · NPS ${submission.npsScore}/10] Retour (${submission.testedMode})"
    }

    fun buildFormattedReport(
        submission: BetaFeedbackSubmission,
        userName: String,
        locality: String
    ): String {
        val favoritesText = if (submission.favoriteFeatures.isEmpty()) {
            "Aucun précisé"
        } else {
            submission.favoriteFeatures.joinToString(", ")
        }
        val improvementsText = if (submission.improvementAreas.isEmpty()) {
            "Aucun axe coché"
        } else {
            submission.improvementAreas.joinToString(", ")
        }
        val bugsText = submission.bugStatuses.joinToString(", ").ifBlank { BUG_STATUS_OPTIONS.first() }
        val bugScreenLine = if (!hasReportedBugs(submission.bugStatuses)) {
            "Aucun souci signalé"
        } else {
            val screens = submission.affectedScreens.joinToString(", ").ifBlank { "Non précisé" }
            "$bugsText (Écrans : $screens)"
        }
        val prioritiesText = if (submission.priorityNextFeatures.isEmpty()) {
            "Aucune précisée"
        } else {
            submission.priorityNextFeatures.joinToString(", ")
        }
        val participantDisplay = submission.participantUsername.ifBlank { userName }.ifBlank { "Anonyme" }
        val followUpLine = if (submission.allowFollowUp) {
            "Oui (${submission.followUpEmail.ifBlank { "E-mail du compte" }} · ${submission.betaReleaseNotificationChannel})"
        } else {
            "Non"
        }

        return buildString {
            appendLine("=== QUESTIONNAIRE PÉRIODE DE TEST BÊTA ===")
            appendLine("Testeur / Pseudo : $participantDisplay · Secteur : ${locality.ifBlank { "France" }}")
            appendLine("Parcours testé : ${submission.testedMode}")
            appendLine()
            appendLine("📊 ÉVALUATION GLOBALE")
            appendLine("- Note globale : ${submission.overallRating}/5 ★")
            appendLine("- Prise en main : ${submission.ergonomicsRating}")
            appendLine("- Score recommandation (NPS) : ${submission.npsScore}/10")
            appendLine("- Points forts appréciés : $favoritesText")
            appendLine()
            appendLine("🔧 CE QUI POURRAIT ÊTRE AMÉLIORÉ & BUGS")
            appendLine("- Axes d'amélioration : $improvementsText")
            appendLine("- Statut bugs : $bugScreenLine")
            appendLine("- Détails / retours précis : ${submission.improvementDetails.ifBlank { "Non renseigné" }}")
            appendLine()
            appendLine("💡 SUGGESTIONS & PRIORITÉS")
            appendLine("- Améliorations souhaitées en priorité : $prioritiesText")
            appendLine("- Idées & suggestions libres : ${submission.suggestionsText.ifBlank { "Non renseigné" }}")
            appendLine()
            appendLine("📬 SUIVI & PROCHAINES VERSIONS BÊTA")
            appendLine("- Notifier dès nouvelle version Bêta : $followUpLine")
        }.trim()
    }

    fun getSubmittedCount(context: Context): Int {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_BETA_COUNT, 0)
    }

    fun recordSubmittedFeedback(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val next = prefs.getInt(KEY_BETA_COUNT, 0) + 1
        prefs.edit()
            .putInt(KEY_BETA_COUNT, next)
            .putLong(KEY_BETA_LAST_MILLIS, System.currentTimeMillis())
            .apply()
        return next
    }
}

private enum class BetaStep(val title: String, val shortLabel: String, val emoji: String) {
    EVALUATION("Expérience & Points forts", "1. Note", "⭐"),
    IMPROVEMENTS("Améliorations & Bugs", "2. Améliorer", "🔧"),
    SUGGESTIONS("Suggestions & Envoi", "3. Idées", "💡")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BetaFeedbackDialog(
    userProfile: UserProfileData,
    onSubmitFeedback: (BetaFeedbackSubmission) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val initialMode = remember(userProfile.isProAccount, userProfile.hasPet) {
        BetaFeedbackHelper.defaultModeForProfile(userProfile)
    }
    var currentStepIndex by remember { mutableIntStateOf(0) }
    var isSubmittedSuccess by remember { mutableStateOf(false) }

    var testedMode by remember { mutableStateOf(initialMode) }
    var overallRating by remember { mutableIntStateOf(0) }
    var ergonomicsRating by remember { mutableStateOf(BetaFeedbackHelper.ERGONOMICS_OPTIONS.first()) }
    var favoriteFeatures by remember { mutableStateOf<Set<String>>(emptySet()) }

    var improvementAreas by remember { mutableStateOf<Set<String>>(emptySet()) }
    var bugStatuses by remember { mutableStateOf(setOf(BetaFeedbackHelper.BUG_STATUS_OPTIONS.first())) }
    var affectedScreens by remember { mutableStateOf<Set<String>>(emptySet()) }
    var improvementDetails by remember { mutableStateOf("") }

    var priorityNextFeatures by remember { mutableStateOf<Set<String>>(emptySet()) }
    var suggestionsText by remember { mutableStateOf("") }
    var npsScore by remember { mutableIntStateOf(8) }
    var allowFollowUp by remember { mutableStateOf(true) }
    val defaultParticipantName = remember(userProfile.firstName, userProfile.lastName) {
        "${userProfile.firstName} ${userProfile.lastName}".trim()
    }
    var participantUsername by remember { mutableStateOf(defaultParticipantName) }
    var followUpEmail by remember { mutableStateOf(userProfile.email) }
    var betaReleaseNotificationChannel by remember {
        mutableStateOf(BetaFeedbackHelper.NEXT_BETA_CHANNEL_OPTIONS.first())
    }

    val previousSentCount = remember { BetaFeedbackHelper.getSubmittedCount(context) }
    val steps = BetaStep.entries
    val currentStep = steps[currentStepIndex]
    val scrollState = rememberScrollState()

    LaunchedEffect(currentStepIndex, isSubmittedSuccess) {
        scrollState.scrollTo(0)
    }

    val animatedProgress by animateFloatAsState(
        targetValue = if (isSubmittedSuccess) 1f else (currentStepIndex + 1).toFloat() / steps.size.toFloat(),
        animationSpec = tween(durationMillis = 220),
        label = "beta_feedback_progress"
    )

    val submission = remember(
        testedMode,
        overallRating,
        ergonomicsRating,
        favoriteFeatures,
        improvementAreas,
        bugStatuses,
        affectedScreens,
        improvementDetails,
        priorityNextFeatures,
        suggestionsText,
        npsScore,
        allowFollowUp,
        participantUsername,
        followUpEmail,
        betaReleaseNotificationChannel
    ) {
        BetaFeedbackSubmission(
            testedMode = testedMode,
            overallRating = overallRating,
            ergonomicsRating = ergonomicsRating,
            favoriteFeatures = favoriteFeatures,
            improvementAreas = improvementAreas,
            bugStatuses = bugStatuses,
            affectedScreens = affectedScreens,
            improvementDetails = improvementDetails.trim(),
            priorityNextFeatures = priorityNextFeatures,
            suggestionsText = suggestionsText.trim(),
            npsScore = npsScore,
            allowFollowUp = allowFollowUp,
            participantUsername = participantUsername.trim(),
            followUpEmail = followUpEmail.trim(),
            betaReleaseNotificationChannel = betaReleaseNotificationChannel
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 600.dp)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(26.dp))
                .testTag("beta_feedback_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // ==========================================
                // EN-TÊTE BÊTA TESTEUR
                // ==========================================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    DogAmberLight.copy(alpha = 0.7f),
                                    DogCoralLight.copy(alpha = 0.35f),
                                    DogTealSecondary.copy(alpha = 0.12f)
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
                                    color = DogAmberDark.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, DogAmberDark.copy(alpha = 0.4f)),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(if (isSubmittedSuccess) "🎉" else "🧪", fontSize = 22.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Questionnaire Bêta Test",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 16.sp,
                                            lineHeight = 20.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = DogAmberDark
                                        ) {
                                            Text(
                                                text = "TEST",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (isSubmittedSuccess) {
                                            "Retour enregistré et envoyé à l'équipe DogDate"
                                        } else {
                                            "Étape ${currentStepIndex + 1}/${steps.size} · ${currentStep.title}"
                                        },
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DogCoralDark,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("close_beta_feedback_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Fermer le questionnaire",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            color = DogCoralPrimary,
                            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                        )
                    }
                }

                // ==========================================
                // ONGLETS ÉTAPES
                // ==========================================
                if (!isSubmittedSuccess) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        steps.forEachIndexed { idx, step ->
                            val isSelected = idx == currentStepIndex
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) DogCoralPrimary else MaterialTheme.colorScheme.surface,
                                border = if (isSelected) null else BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { currentStepIndex = idx }
                                    .testTag("beta_step_tab_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(step.emoji, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = step.shortLabel,
                                        fontSize = 11.sp,
                                        lineHeight = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                }

                // ==========================================
                // CORPS DU QUESTIONNAIRE
                // ==========================================
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (isSubmittedSuccess) {
                        BetaSubmissionSuccessView(
                            submission = submission,
                            totalSent = BetaFeedbackHelper.getSubmittedCount(context),
                            supportContactSummary = com.example.utils.BackgroundEmailHelper.formatSupportContactSummary(
                                locality = userProfile.locality,
                                latitude = userProfile.latitude.takeIf { it != 0.0 },
                                longitude = userProfile.longitude.takeIf { it != 0.0 }
                            ),
                            onSubmitAnother = {
                                isSubmittedSuccess = false
                                currentStepIndex = 0
                                overallRating = 0
                                improvementDetails = ""
                                suggestionsText = ""
                            },
                            onClose = onDismiss
                        )
                    } else {
                        if (previousSentCount > 0 && currentStepIndex == 0) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DogTealSecondary.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "✅ Merci ! Vous avez déjà partagé $previousSentCount retour${if (previousSentCount > 1) "s" else ""} pendant cette bêta. Vous pouvez envoyer un nouvel avis à tout moment.",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DogTealDark,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        AnimatedContent(
                            targetState = currentStep,
                            transitionSpec = {
                                val forward = targetState.ordinal >= initialState.ordinal
                                val enter = slideInHorizontally(tween(200)) { w -> if (forward) w / 4 else -w / 4 } + fadeIn(tween(180))
                                val exit = slideOutHorizontally(tween(160)) { w -> if (forward) -w / 4 else w / 4 } + fadeOut(tween(140))
                                enter togetherWith exit
                            },
                            label = "beta_step_transition"
                        ) { step ->
                            when (step) {
                                BetaStep.EVALUATION -> BetaStep1Evaluation(
                                    testedMode = testedMode,
                                    onSelectMode = { testedMode = it },
                                    overallRating = overallRating,
                                    onSelectRating = { overallRating = it },
                                    ergonomicsRating = ergonomicsRating,
                                    onSelectErgonomics = { ergonomicsRating = it },
                                    favoriteFeatures = favoriteFeatures,
                                    onToggleFavorite = { feat ->
                                        favoriteFeatures = BetaFeedbackHelper.toggleMultiChoice(favoriteFeatures, feat)
                                    }
                                )

                                BetaStep.IMPROVEMENTS -> BetaStep2Improvements(
                                    improvementAreas = improvementAreas,
                                    onToggleImprovement = { area ->
                                        improvementAreas = BetaFeedbackHelper.toggleMultiChoice(improvementAreas, area)
                                    },
                                    bugStatuses = bugStatuses,
                                    onToggleBugStatus = { clicked ->
                                        bugStatuses = BetaFeedbackHelper.toggleBugStatus(bugStatuses, clicked)
                                        if (!BetaFeedbackHelper.hasReportedBugs(bugStatuses)) {
                                            affectedScreens = emptySet()
                                        }
                                    },
                                    affectedScreens = affectedScreens,
                                    onToggleAffectedScreen = { screen ->
                                        affectedScreens = BetaFeedbackHelper.toggleMultiChoice(affectedScreens, screen)
                                    },
                                    improvementDetails = improvementDetails,
                                    onDetailsChange = { improvementDetails = it }
                                )

                                BetaStep.SUGGESTIONS -> BetaStep3Suggestions(
                                    priorityNextFeatures = priorityNextFeatures,
                                    onTogglePriority = { priority ->
                                        priorityNextFeatures = BetaFeedbackHelper.toggleMultiChoice(priorityNextFeatures, priority)
                                    },
                                    suggestionsText = suggestionsText,
                                    onSuggestionsChange = { suggestionsText = it },
                                    npsScore = npsScore,
                                    onSelectNps = { npsScore = it },
                                    allowFollowUp = allowFollowUp,
                                    onToggleFollowUp = { allowFollowUp = it },
                                    participantUsername = participantUsername,
                                    onParticipantUsernameChange = { participantUsername = it },
                                    followUpEmail = followUpEmail,
                                    onEmailChange = { followUpEmail = it },
                                    betaReleaseNotificationChannel = betaReleaseNotificationChannel,
                                    onSelectChannel = { betaReleaseNotificationChannel = it },
                                    isRatingMissing = overallRating !in 1..5,
                                    onJumpToStep1 = { currentStepIndex = 0 }
                                )
                            }
                        }
                    }
                }

                // ==========================================
                // BARRE DE NAVIGATION BASSE
                // ==========================================
                if (!isSubmittedSuccess) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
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
                                        .testTag("beta_prev_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Précédent", fontSize = 12.sp)
                                }
                            }

                            if (currentStepIndex < steps.size - 1) {
                                Button(
                                    onClick = { currentStepIndex++ },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(if (currentStepIndex > 0) 0.62f else 1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("beta_next_button")
                                ) {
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
                                }
                            } else {
                                val canSubmit = BetaFeedbackHelper.isSubmissionValid(submission)
                                Button(
                                    onClick = {
                                        BetaFeedbackHelper.recordSubmittedFeedback(context)
                                        onSubmitFeedback(submission)
                                        isSubmittedSuccess = true
                                    },
                                    enabled = canSubmit,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DogTealSecondary,
                                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(0.62f)
                                        .heightIn(min = 48.dp)
                                        .testTag("beta_submit_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (canSubmit) "Envoyer mon avis 🧪" else "Note requise (Étape 1)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        lineHeight = 16.sp,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BetaStep1Evaluation(
    testedMode: String,
    onSelectMode: (String) -> Unit,
    overallRating: Int,
    onSelectRating: (Int) -> Unit,
    ergonomicsRating: String,
    onSelectErgonomics: (String) -> Unit,
    favoriteFeatures: Set<String>,
    onToggleFavorite: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DogCoralLight.copy(alpha = 0.25f),
            border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Merci de tester DogDate en avant-première ! 🐾",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = DogCoralDark
                )
                Text(
                    text = "Ce questionnaire (1 minute) est transmis directement à l'équipe créatrice pour améliorer l'application avant sa sortie publique.",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("1. Quel profil avez-vous testé principalement ?", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BetaFeedbackHelper.TESTED_MODES.forEach { mode ->
                    FilterChip(
                        selected = testedMode == mode,
                        onClick = { onSelectMode(mode) },
                        label = { Text(mode, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("2. Quelle note globale donnez-vous à cette version test ? *", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                border = BorderStroke(
                    1.dp,
                    if (overallRating > 0) MatchGold.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (star in 1..5) {
                            val isSelected = star <= overallRating
                            IconButton(
                                onClick = { onSelectRating(star) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("beta_star_$star")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "$star étoile${if (star > 1) "s" else ""}",
                                    tint = if (isSelected) MatchGold else MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = BetaFeedbackHelper.ratingLabel(overallRating),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (overallRating > 0) DogAmberDark else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("3. Comment trouvez-vous la prise en main ?", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BetaFeedbackHelper.ERGONOMICS_OPTIONS.forEach { option ->
                    FilterChip(
                        selected = ergonomicsRating == option,
                        onClick = { onSelectErgonomics(option) },
                        label = { Text(option, fontSize = 12.sp) }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.ThumbUp, contentDescription = null, tint = DogTealSecondary, modifier = Modifier.size(16.dp))
                Text(
                    text = "4. Qu'avez-vous le plus apprécié ? (2 à 3 choix ou +)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    modifier = Modifier.weight(1f)
                )
                if (favoriteFeatures.isNotEmpty()) {
                    Text(
                        text = "${favoriteFeatures.size} choisi(s)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DogTealDark
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BetaFeedbackHelper.FAVORITE_FEATURES_OPTIONS.forEach { feature ->
                    FilterChip(
                        selected = feature in favoriteFeatures,
                        onClick = { onToggleFavorite(feature) },
                        label = { Text(feature, fontSize = 11.5.sp) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BetaStep2Improvements(
    improvementAreas: Set<String>,
    onToggleImprovement: (String) -> Unit,
    bugStatuses: Set<String>,
    onToggleBugStatus: (String) -> Unit,
    affectedScreens: Set<String>,
    onToggleAffectedScreen: (String) -> Unit,
    improvementDetails: String,
    onDetailsChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "1. Qu'est-ce qui pourrait être amélioré ? (2 à 3 choix ou +)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    modifier = Modifier.weight(1f)
                )
                if (improvementAreas.isNotEmpty()) {
                    Text(
                        text = "${improvementAreas.size} choisi(s)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DogAmberDark
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BetaFeedbackHelper.IMPROVEMENT_AREA_OPTIONS.forEach { area ->
                    FilterChip(
                        selected = area in improvementAreas,
                        onClick = { onToggleImprovement(area) },
                        label = { Text(area, fontSize = 11.5.sp) }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.BugReport, contentDescription = null, tint = PassRed, modifier = Modifier.size(17.dp))
                Text(
                    text = "2. Avez-vous constaté des bugs ou blocages ? (choix multiples)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    modifier = Modifier.weight(1f)
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BetaFeedbackHelper.BUG_STATUS_OPTIONS.forEach { status ->
                    FilterChip(
                        selected = status in bugStatuses,
                        onClick = { onToggleBugStatus(status) },
                        label = { Text(status, fontSize = 11.5.sp) }
                    )
                }
            }
        }

        if (BetaFeedbackHelper.hasReportedBugs(bugStatuses)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Sur quel(s) écran(s) cela s'est-il produit ? (choix multiples)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = PassRed
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BetaFeedbackHelper.AFFECTED_SCREEN_OPTIONS.forEach { screen ->
                        FilterChip(
                            selected = screen in affectedScreens,
                            onClick = { onToggleAffectedScreen(screen) },
                            label = { Text(screen, fontSize = 11.5.sp) }
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("3. Détails sur ces points ou bugs (facultatif)", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            OutlinedTextField(
                value = improvementDetails,
                onValueChange = onDetailsChange,
                placeholder = {
                    Text(
                        "Ex : l'écran d'inscription gagnerait à être plus court, tel bouton manquait de clarté...",
                        fontSize = 12.sp
                    )
                },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("beta_improvement_details_input")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BetaStep3Suggestions(
    priorityNextFeatures: Set<String>,
    onTogglePriority: (String) -> Unit,
    suggestionsText: String,
    onSuggestionsChange: (String) -> Unit,
    npsScore: Int,
    onSelectNps: (Int) -> Unit,
    allowFollowUp: Boolean,
    onToggleFollowUp: (Boolean) -> Unit,
    participantUsername: String,
    onParticipantUsernameChange: (String) -> Unit,
    followUpEmail: String,
    onEmailChange: (String) -> Unit,
    betaReleaseNotificationChannel: String,
    onSelectChannel: (String) -> Unit,
    isRatingMissing: Boolean,
    onJumpToStep1: () -> Unit
) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (isRatingMissing) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PassRed.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, PassRed.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onJumpToStep1() }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "⚠️ Merci d'attribuer une note sur 5 étoiles à l'étape 1 avant d'envoyer.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PassRed,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Noter →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = PassRed
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = DogAmberDark, modifier = Modifier.size(17.dp))
                Text(
                    text = "1. Quelles améliorations voulez-vous en premier ? (2 à 3 choix ou +)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    modifier = Modifier.weight(1f)
                )
                if (priorityNextFeatures.isNotEmpty()) {
                    Text(
                        text = "${priorityNextFeatures.size}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DogAmberDark
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BetaFeedbackHelper.PRIORITY_NEXT_OPTIONS.forEach { priority ->
                    FilterChip(
                        selected = priority in priorityNextFeatures,
                        onClick = { onTogglePriority(priority) },
                        label = { Text(priority, fontSize = 11.5.sp) }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("2. Vos suggestions, idées ou envies pour DogDate", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            OutlinedTextField(
                value = suggestionsText,
                onValueChange = onSuggestionsChange,
                placeholder = {
                    Text(
                        "Ex : ajouter un filtre pour les chiens réactifs, un partenariat avec tel parc ou commerce local...",
                        fontSize = 12.sp
                    )
                },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("beta_suggestions_input")
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("3. Recommanderiez-vous DogDate à un(e) proche avec chien ?", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(11) { score ->
                    val isSelected = npsScore == score
                    val badgeColor = when {
                        score >= 9 -> DogTealSecondary
                        score >= 7 -> DogAmberDark
                        else -> DogCoralPrimary
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) badgeColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectNps(score) }
                            .testTag("beta_nps_$score")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = score.toString(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("0 · Pas du tout", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Score : $npsScore / 10", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DogTealDark)
                Text("10 · Sans hésiter !", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Participer aux prochaines versions Bêta 🚀",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                        Text(
                            text = "Recevoir une alerte dès qu'une nouvelle version Bêta est disponible",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = allowFollowUp,
                        onCheckedChange = onToggleFollowUp,
                        modifier = Modifier.testTag("beta_allow_followup_switch")
                    )
                }

                if (allowFollowUp) {
                    OutlinedTextField(
                        value = participantUsername,
                        onValueChange = onParticipantUsernameChange,
                        label = { Text("Nom d'utilisateur / Prénom") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("beta_username_input")
                    )
                    OutlinedTextField(
                        value = followUpEmail,
                        onValueChange = onEmailChange,
                        label = { Text("E-mail pour recevoir les alertes Bêta") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("beta_email_input")
                    )
                    Text(
                        text = "Comment être prévenu(e) dès la sortie :",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DogTealDark
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BetaFeedbackHelper.NEXT_BETA_CHANNEL_OPTIONS.forEach { channel ->
                            FilterChip(
                                selected = betaReleaseNotificationChannel == channel,
                                onClick = { onSelectChannel(channel) },
                                label = { Text(channel, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }

        // Lien direct vers le formulaire complet App + Site Web
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = DogTealSecondary.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "📝 Bilan complet App Android + Site Web",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = DogTealDark
                )
                Text(
                    text = "Vous testez aussi le site DogDate ? Envoyez un rapport global app + site via le formulaire dédié :",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = {
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(BetaFeedbackHelper.DOGDATE_TEST_FORM_URL))
                            )
                        } catch (_: Exception) {}
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("beta_dialog_complete_form_button")
                ) {
                    Text(
                        text = "Ouvrir le formulaire App + Site (Google Forms)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DogTealDark
                    )
                }
            }
        }
    }
}

@Composable
private fun BetaSubmissionSuccessView(
    submission: BetaFeedbackSubmission,
    totalSent: Int,
    supportContactSummary: String,
    onSubmitAnother: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val sheetUrl by GoogleSheetsBetaHelper.lastSpreadsheetUrl.collectAsStateWithLifecycle()
    val syncStatus by GoogleSheetsBetaHelper.lastSyncStatus.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        GoogleSheetsBetaHelper.loadSavedSpreadsheetUrl(context)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = DogTealSecondary.copy(alpha = 0.14f),
            modifier = Modifier.size(72.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Envoyé",
                    tint = DogTealSecondary,
                    modifier = Modifier.size(42.dp)
                )
            }
        }

        Text(
            text = "Merci pour votre contribution ! 🐾",
            fontWeight = FontWeight.Black,
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Votre questionnaire (${submission.overallRating}/5 ★ · NPS ${submission.npsScore}/10) a bien été transmis au support officiel ($supportContactSummary) et enregistré dans le dossier « Google AI studio » / tableau « Dogdate - France - Avis Bêta ».",
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )

        if (!syncStatus.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (syncStatus!!.startsWith("✅")) Color(0xFFE8F5E9) else DogAmberLight.copy(alpha = 0.65f),
                border = BorderStroke(
                    1.dp,
                    if (syncStatus!!.startsWith("✅")) Color(0xFF4CAF50) else DogAmberDark.copy(alpha = 0.45f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = syncStatus!!,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (syncStatus!!.startsWith("✅")) Color(0xFF1B5E20) else DogAmberDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        if (!sheetUrl.isNullOrBlank()) {
            OutlinedButton(
                onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(sheetUrl)))
                    } catch (_: Exception) {}
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("beta_open_google_sheet_button")
            ) {
                Text("📊 Ouvrir le Google Sheet", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF1B5E20))
            }
        }

        OutlinedButton(
            onClick = {
                try {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(BetaFeedbackHelper.DOGDATE_TEST_FORM_URL))
                    )
                } catch (_: Exception) {}
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("beta_success_complete_form_button")
        ) {
            Text(
                text = "📝 Formulaire complet App + Site",
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = DogTealDark
            )
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Récapitulatif envoyé :", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DogTealDark)
                Text("• Profil testé : ${submission.testedMode}", fontSize = 11.5.sp)
                if (submission.priorityNextFeatures.isNotEmpty()) {
                    Text("• Priorités choisies : ${submission.priorityNextFeatures.joinToString(", ")}", fontSize = 11.5.sp)
                }
                if (submission.improvementAreas.isNotEmpty()) {
                    Text("• Axes notés : ${submission.improvementAreas.joinToString(", ")}", fontSize = 11.5.sp)
                }
                if (submission.allowFollowUp) {
                    Text(
                        "• Inscription prochaines Bêta : Oui (${submission.participantUsername.ifBlank { "Testeur" }} · ${submission.followUpEmail.ifBlank { "E-mail du compte" }})",
                        fontSize = 11.5.sp
                    )
                }
                Text("• Total de vos retours bêta : $totalSent", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onSubmitAnother,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Text("Nouvel avis", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("beta_success_close_button")
            ) {
                Text("Fermer", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
