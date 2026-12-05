package com.example.ui.components

import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import com.example.ui.theme.*
import kotlin.math.roundToInt

enum class ReadinessDimension(
    val label: String,
    val emoji: String,
    val color: Color
) {
    TIME_AVAILABILITY("Temps & Balades", "⏰", DogCoralPrimary),
    BUDGET_UNEXPECTED("Budget & Imprévus", "💶", Color(0xFF0F766E)),
    PATIENCE_HOME("Logement & Patience", "🏠", DogAmberDark),
    LONG_TERM_COMMITMENT("Engagement 15 ans", "❤️", Color(0xFF6A1B9A))
}

data class ReadinessQuizOption(
    val id: String,
    val label: String,
    val detail: String,
    val points: Int, // 0 to 10
    val redFlagWarning: String? = null
)

data class ReadinessQuizQuestion(
    val id: Int,
    val dimension: ReadinessDimension,
    val title: String,
    val realityTip: String,
    val options: List<ReadinessQuizOption>
)

enum class ReadinessVerdictLevel(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val accentColor: Color
) {
    NOT_READY(
        title = "Stop avant la SPA ! Pas encore le bon moment",
        subtitle = "Votre rythme ou vos contraintes actuelles exposent fortement à un épuisement ou à un abandon.",
        emoji = "🛑",
        accentColor = PassRed
    ),
    NEEDS_PREPARATION(
        title = "À mûrir sérieusement avant d'adopter",
        subtitle = "L'envie est là, mais un ou deux freins concrets doivent être réglés avant d'accueillir un chien.",
        emoji = "⚠️",
        accentColor = DogAmberDark
    ),
    ADAPTED_PROFILE(
        title = "Prêt(e) avec un chien au profil bien ciblé",
        subtitle = "De bonnes bases ! En choisissant un compagnon adapté à votre rythme (ex. adulte calme), tout ira bien.",
        emoji = "🐕",
        accentColor = Color(0xFF0F766E)
    ),
    FULLY_READY(
        title = "Feu vert ! Prêt(e) pour vivre avec un chien",
        subtitle = "Temps, budget, patience et vision à long terme sont réunis pour une adoption durable et heureuse.",
        emoji = "✅",
        accentColor = DogTealSecondary
    )
}

data class DogReadinessResult(
    val totalPercent: Int,
    val dimensionPercents: Map<ReadinessDimension, Int>,
    val redFlags: List<String>,
    val verdict: ReadinessVerdictLevel,
    val recommendedProfileAdvice: String,
    val actionChecklist: List<String>
)

object DogReadinessQuizBank {
    val QUESTIONS: List<ReadinessQuizQuestion> = listOf(
        ReadinessQuizQuestion(
            id = 1,
            dimension = ReadinessDimension.TIME_AVAILABILITY,
            title = "Combien de temps pouvez-vous consacrer aux sorties quotidiennes (matin, soir, pluie comprise) ?",
            realityTip = "Même avec un jardin, un chien a besoin de sortir explorer, sentir et se dépenser chaque jour.",
            options = listOf(
                ReadinessQuizOption(
                    id = "q1_a",
                    label = "Moins de 30 min par jour / il sortira surtout dans le jardin",
                    detail = "Difficile les jours de semaine ou sous la pluie",
                    points = 1,
                    redFlagWarning = "Un jardin ne remplace jamais les promenades : moins de 30 min/jour crée ennui, aboiements et destructions."
                ),
                ReadinessQuizOption(
                    id = "q1_b",
                    label = "45 min à 1h15 par jour en 2 ou 3 sorties",
                    detail = "Matin, fin de journée et sortie plus longue le week-end",
                    points = 7
                ),
                ReadinessQuizOption(
                    id = "q1_c",
                    label = "1h30 à 2h+ par jour, beau temps comme déluge",
                    detail = "Sorties stimulantes, jeux et socialisation régulière",
                    points = 10
                )
            )
        ),
        ReadinessQuizQuestion(
            id = 2,
            dimension = ReadinessDimension.TIME_AVAILABILITY,
            title = "Combien d'heures le chien restera-t-il seul d'affilée en semaine ?",
            realityTip = "L'anxiété de séparation et la malpropreté sont parmi les premiers motifs d'abandon en refuge.",
            options = listOf(
                ReadinessQuizOption(
                    id = "q2_a",
                    label = "9h à 11h d'affilée tous les jours, sans personne pour passer",
                    detail = "Journée de travail complète sans retour le midi",
                    points = 0,
                    redFlagWarning = "9h à 11h de solitude quotidienne sans coupure est une souffrance pour un chien (et cause n°1 de troubles)."
                ),
                ReadinessQuizOption(
                    id = "q2_b",
                    label = "6h à 8h avec coupure (retour midi, proche ou pet-sitter)",
                    detail = "Solution organisée pour la pause déjeuner",
                    points = 7
                ),
                ReadinessQuizOption(
                    id = "q2_c",
                    label = "Moins de 4h–5h seul (télétravail, horaires décalés ou foyer présent)",
                    detail = "Présence humaine régulière au quotidien",
                    points = 10
                )
            )
        ),
        ReadinessQuizQuestion(
            id = 3,
            dimension = ReadinessDimension.BUDGET_UNEXPECTED,
            title = "Quel budget mensuel + réserve d'urgence pouvez-vous assurer sans vous mettre en danger ?",
            realityTip = "Entre croquettes, antiparasitaires, vaccins et imprévus, un chien coûte en moyenne 80 à 150 €/mois (hors urgence).",
            options = listOf(
                ReadinessQuizOption(
                    id = "q3_a",
                    label = "Moins de 45 €/mois, et une facture véto à 800 € serait ingérable",
                    detail = "Budget très serré en cas de maladie ou d'accident",
                    points = 0,
                    redFlagWarning = "Une seule opération ou urgence vétérinaire coûte vite 600 à 1 500 € : sans réserve ni mutuelle, le risque d'abandon est réel."
                ),
                ReadinessQuizOption(
                    id = "q3_b",
                    label = "70 à 110 €/mois + petite épargne d'urgence (ou mutuelle animale)",
                    detail = "Frais courants couverts avec marge de sécurité",
                    points = 7
                ),
                ReadinessQuizOption(
                    id = "q3_c",
                    label = "120 €+/mois avec coussin financier ou assurance santé complète",
                    detail = "Alimentation de qualité, soins et imprévus anticipés",
                    points = 10
                )
            )
        ),
        ReadinessQuizQuestion(
            id = 4,
            dimension = ReadinessDimension.LONG_TERM_COMMITMENT,
            title = "Comment gérez-vous vos vacances, week-ends et déplacements professionnels ?",
            realityTip = "Chaque été, des dizaines de milliers de chiens sont abandonnés juste avant les départs en vacances.",
            options = listOf(
                ReadinessQuizOption(
                    id = "q4_a",
                    label = "Je voyage souvent loin/à l'hôtel et je verrai bien sur le moment",
                    detail = "Pas de solution de garde ni de budget pension prévu",
                    points = 1,
                    redFlagWarning = "Ne pas avoir de plan fiable pour les vacances et week-ends mène droit aux blocages dès le premier été."
                ),
                ReadinessQuizOption(
                    id = "q4_b",
                    label = "J'adapte mes destinations ou je prévois famille / pet-sitter certifié",
                    detail = "Budget garde ou hébergements dog-friendly anticipés",
                    points = 8
                ),
                ReadinessQuizOption(
                    id = "q4_c",
                    label = "Mes vacances sont organisées avec lui ou un proche/pro fiable est déjà prêt",
                    detail = "Aucun départ sans solution sûre validée d'avance",
                    points = 10
                )
            )
        ),
        ReadinessQuizQuestion(
            id = 5,
            dimension = ReadinessDimension.PATIENCE_HOME,
            title = "Quelle est votre tolérance face aux poils, pattes boueuses, bave et bêtises d'apprentissage ?",
            realityTip = "Un chiot ou un chien stressé peut mâchouiller un meuble, vomir sur le tapis ou faire pipi dedans les premiers mois.",
            options = listOf(
                ReadinessQuizOption(
                    id = "q5_a",
                    label = "Mon intérieur doit rester impeccable : je ne supporte ni poils ni dégâts",
                    detail = "Canapé neuf, parquet fragile, besoin d'ordre strict",
                    points = 1,
                    redFlagWarning = "Si l'aspect impeccable du logement passe avant tout, la cohabitation risque de devenir conflictuelle très vite."
                ),
                ReadinessQuizOption(
                    id = "q5_b",
                    label = "Je protège l'essentiel et je sais qu'il faudra aspirer bien plus souvent",
                    detail = "Quelques adaptations mais un peu d'appréhension",
                    points = 7
                ),
                ReadinessQuizOption(
                    id = "q5_c",
                    label = "Aucun souci : plaids lavables, aspirateur prêt et tolérance aux aléas",
                    detail = "J'accepte un foyer vivant et imparfait",
                    points = 10
                )
            )
        ),
        ReadinessQuizQuestion(
            id = 6,
            dimension = ReadinessDimension.PATIENCE_HOME,
            title = "S'il tire en laisse, aboie seul ou a peur des autres chiens, comment réagissez-vous ?",
            realityTip = "Beaucoup de chiens arrivent en refuge à l'adolescence (8–18 mois), quand le « mignon chiot » demande une vraie éducation.",
            options = listOf(
                ReadinessQuizOption(
                    id = "q6_a",
                    label = "J'espère un chien déjà parfait, sinon je risque de perdre patience",
                    detail = "Peu de temps ou d'envie pour travailler l'éducation",
                    points = 1,
                    redFlagWarning = "Aucun chien n'est clé-en-main : l'éducation positive demande calme, cohérence et parfois un éducateur."
                ),
                ReadinessQuizOption(
                    id = "q6_b",
                    label = "Je m'informe et je suis prêt(e) à consulter un éducateur bienveillant si besoin",
                    detail = "Ouvert(e) à apprendre les codes canins",
                    points = 8
                ),
                ReadinessQuizOption(
                    id = "q6_c",
                    label = "J'ai prévu du temps et un budget éducation dès les premiers mois",
                    detail = "Approche patiente, positive et sans brutalité",
                    points = 10
                )
            )
        ),
        ReadinessQuizQuestion(
            id = 7,
            dimension = ReadinessDimension.LONG_TERM_COMMITMENT,
            title = "Où vous voyez-vous dans 5 à 15 ans (durée de vie d'un chien) ?",
            realityTip = "Un petit chien vit souvent 14 à 17 ans : déménagement, changement de job, séparation ou arrivée d'un bébé peuvent survenir.",
            options = listOf(
                ReadinessQuizOption(
                    id = "q7_a",
                    label = "Situation très floue (études, départs probables, avenir incertain)",
                    detail = "Difficile de m'engager sur 10+ ans aujourd'hui",
                    points = 2
                ),
                ReadinessQuizOption(
                    id = "q7_b",
                    label = "Des changements peuvent arriver, mais le chien fera partie des décisions",
                    detail = "Engagement moral ferme malgré les aléas",
                    points = 8
                ),
                ReadinessQuizOption(
                    id = "q7_c",
                    label = "Vie stabilisée et engagement assumé jusqu'à sa vieillesse et ses soins seniors",
                    detail = "Prêt(e) pour toute sa vie, même âgé et moins autonome",
                    points = 10
                )
            )
        ),
        ReadinessQuizQuestion(
            id = 8,
            dimension = ReadinessDimension.PATIENCE_HOME,
            title = "Tout votre foyer (conjoint, famille, colocs) est-il unanime et le logement adapté ?",
            realityTip = "Une adoption décidée pour faire plaisir à une seule personne (ou un enfant) finit souvent par des tensions.",
            options = listOf(
                ReadinessQuizOption(
                    id = "q8_a",
                    label = "Une personne du foyer hésite / s'y oppose ou le règlement est flou",
                    detail = "Pas d'accord unanime à la maison",
                    points = 0,
                    redFlagWarning = "Si tout le foyer n'est pas 100 % d'accord, le chien devient vite la source de conflits majeurs à la maison."
                ),
                ReadinessQuizOption(
                    id = "q8_b",
                    label = "Foyer d'accord, appartement/étage nécessitant organisation pour les sorties",
                    detail = "Engagement partagé pour les balades quotidiennes",
                    points = 8
                ),
                ReadinessQuizOption(
                    id = "q8_c",
                    label = "100 % du foyer enthousiaste, logement autorisé et adapté",
                    detail = "Chacun connaît sa part de responsabilité",
                    points = 10
                )
            )
        ),
        ReadinessQuizQuestion(
            id = 9,
            dimension = ReadinessDimension.TIME_AVAILABILITY,
            title = "Allergies, forme physique et choix de la race : avez-vous pensé à la réalité ?",
            realityTip = "Prendre un Husky ou un Malinois en vivant sédentaire est une erreur classique qui mène à l'abandon.",
            options = listOf(
                ReadinessQuizOption(
                    id = "q9_a",
                    label = "Allergie possible dans le foyer ou je choisis surtout une race « jolie en photo »",
                    detail = "Critère esthétique prioritaire sur les besoins de la race",
                    points = 1,
                    redFlagWarning = "Choisir une race uniquement sur son physique (ex. chien de travail ou sportif) sans en assumer les besoins est un piège classique."
                ),
                ReadinessQuizOption(
                    id = "q9_b",
                    label = "Aucune allergie connue et je compte choisir un tempérament compatible avec ma vie",
                    detail = "Je privilégie l'énergie adaptée à mon rythme",
                    points = 8
                ),
                ReadinessQuizOption(
                    id = "q9_c",
                    label = "Tests/rencontres faits, aucune allergie et race ou chien de refuge choisi pour son caractère",
                    detail = "Démarche lucide et responsable",
                    points = 10
                )
            )
        ),
        ReadinessQuizQuestion(
            id = 10,
            dimension = ReadinessDimension.LONG_TERM_COMMITMENT,
            title = "Pourquoi souhaitez-vous vraiment vivre avec un chien aujourd'hui ?",
            realityTip = "Un chien apporte énormément d'amour, mais c'est d'abord une responsabilité quotidienne exigeante.",
            options = listOf(
                ReadinessQuizOption(
                    id = "q10_a",
                    label = "Coup de cœur récent sur les réseaux ou envie pour calmer la solitude / faire plaisir aux enfants",
                    detail = "Décision plutôt impulsive ou récente",
                    points = 2
                ),
                ReadinessQuizOption(
                    id = "q10_b",
                    label = "Envie mûrie depuis des mois d'un compagnon pour partager mon quotidien et mes sorties",
                    detail = "Réflexion déjà avancée",
                    points = 8
                ),
                ReadinessQuizOption(
                    id = "q10_c",
                    label = "Projet réfléchi depuis longtemps, prêt(e) à assumer les mauvais jours autant que les bons",
                    detail = "Conscience totale des contraintes et de la joie de vivre ensemble",
                    points = 10
                )
            )
        )
    )

    fun evaluate(answers: Map<Int, ReadinessQuizOption>): DogReadinessResult {
        val totalMax = QUESTIONS.size * 10
        val totalPoints = QUESTIONS.sumOf { q -> answers[q.id]?.points ?: 0 }
        val rawPercent = ((totalPoints.toFloat() / totalMax.toFloat()) * 100f).roundToInt().coerceIn(0, 100)

        val dimPercents = ReadinessDimension.entries.associateWith { dim ->
            val dimQuestions = QUESTIONS.filter { it.dimension == dim }
            val dimMax = (dimQuestions.size * 10).coerceAtLeast(1)
            val dimSum = dimQuestions.sumOf { q -> answers[q.id]?.points ?: 0 }
            ((dimSum.toFloat() / dimMax.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        }

        val redFlags = QUESTIONS.mapNotNull { q -> answers[q.id]?.redFlagWarning }

        val verdict = when {
            rawPercent < 45 || (redFlags.size >= 2 && rawPercent < 60) -> ReadinessVerdictLevel.NOT_READY
            rawPercent < 70 || redFlags.size >= 2 -> ReadinessVerdictLevel.NEEDS_PREPARATION
            rawPercent < 85 || redFlags.size == 1 -> ReadinessVerdictLevel.ADAPTED_PROFILE
            else -> ReadinessVerdictLevel.FULLY_READY
        }

        val timePct = dimPercents[ReadinessDimension.TIME_AVAILABILITY] ?: 0
        val budgetPct = dimPercents[ReadinessDimension.BUDGET_UNEXPECTED] ?: 0
        val patiencePct = dimPercents[ReadinessDimension.PATIENCE_HOME] ?: 0

        val profileAdvice = when (verdict) {
            ReadinessVerdictLevel.NOT_READY ->
                "Ne prenez pas de chien tout de suite : vous éviterez une détresse animale et un retour déchirant à la SPA. Commencez sans engagement via les Co-balades Découverte sur DogDate ou les marches solidaires en refuge !"
            ReadinessVerdictLevel.NEEDS_PREPARATION ->
                "Testez votre rythme réel pendant 1 mois : levez-vous 30 min plus tôt même sous la pluie, mettez 100 € de côté sur un compte dédié, et accompagnez des maîtres DogDate en balade avant de vous décider."
            ReadinessVerdictLevel.ADAPTED_PROFILE -> when {
                timePct < 70 -> "Votre profil convient plutôt à un chien adulte calme ou senior (SPA / association) déjà propre et posé, plutôt qu'à un chiot ou une race hyperactive."
                budgetPct < 75 -> "Souscrivez dès le 1er jour une mutuelle vétérinaire ou constituez une cagnotte d'urgence pour aborder l'adoption sereinement."
                patiencePct < 75 -> "Privilégiez un chien adulte au tempérament déjà connu en refuge et prévoyez 2–3 séances avec un éducateur positif."
                else -> "Vous êtes presque au top ! Validez le dernier point d'attention ci-dessus avant de visiter les refuges ou éleveurs sérieux."
            }
            ReadinessVerdictLevel.FULLY_READY ->
                "Bravo ! Vous avez la lucidité et la disponibilité pour accueillir un chien (chiot ou adulte en refuge SPA). Pensez à la règle des 3-3-3 d'adaptation, à l'identification ICAD et au Carnet de Santé DogDate !"
        }

        val checklist = buildList {
            if (timePct < 70) add("⏰ Réorganisez vos journées pour garantir au moins 1h à 1h30 de vraies balades quotidiennes.")
            if (budgetPct < 70) add("💶 Prévoyez une épargne d'urgence (800–1 500 €) ou une assurance santé animale.")
            if (patiencePct < 70) add("🏠 Validez l'accord à 100 % du foyer et anticipez les dégâts / poils des premiers mois.")
            if (verdict == ReadinessVerdictLevel.NOT_READY || verdict == ReadinessVerdictLevel.NEEDS_PREPARATION) {
                add("💚 Créez un profil « Sans animal » sur DogDate pour promener avec des maîtres ou des refuges sans risque d'abandon.")
            } else {
                add("🐾 Visitez un refuge SPA local avant d'acheter : de nombreux chiens équilibrés attendent une famille fiable.")
                add("📅 Identifiez un pet-sitter certifié sur DogDate dès le début pour anticiper vos absences et vacances.")
            }
        }

        return DogReadinessResult(
            totalPercent = rawPercent,
            dimensionPercents = dimPercents,
            redFlags = redFlags,
            verdict = verdict,
            recommendedProfileAdvice = profileAdvice,
            actionChecklist = checklist
        )
    }
}

private enum class QuizStage {
    INTRO,
    QUESTIONS,
    RESULT
}

@Composable
fun DogReadinessQuizDialog(
    onDismiss: () -> Unit,
    isLoggedIn: Boolean = true,
    onChoosePetlessSignup: (() -> Unit)? = null,
    onOpenSolidarityWalks: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var stage by remember { mutableStateOf(QuizStage.INTRO) }
    var currentQuestionIdx by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<Int, ReadinessQuizOption>() }
    val scrollState = rememberScrollState()

    val questions = DogReadinessQuizBank.QUESTIONS
    val currentQuestion = questions[currentQuestionIdx]

    LaunchedEffect(stage, currentQuestionIdx) {
        scrollState.scrollTo(0)
    }

    val animatedProgress by animateFloatAsState(
        targetValue = when (stage) {
            QuizStage.INTRO -> 0.05f
            QuizStage.QUESTIONS -> (currentQuestionIdx + 1).toFloat() / questions.size.toFloat()
            QuizStage.RESULT -> 1f
        },
        animationSpec = tween(240),
        label = "quiz_progress"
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
                .testTag("dog_readiness_quiz_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // ==========================================
                // HEADER
                // ==========================================
                val headerAccent = when (stage) {
                    QuizStage.INTRO -> DogAmberDark
                    QuizStage.QUESTIONS -> currentQuestion.dimension.color
                    QuizStage.RESULT -> DogReadinessQuizBank.evaluate(answers).verdict.accentColor
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    headerAccent.copy(alpha = 0.14f),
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
                                    color = headerAccent.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, headerAccent.copy(alpha = 0.35f)),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = when (stage) {
                                                QuizStage.INTRO -> "🐶"
                                                QuizStage.QUESTIONS -> currentQuestion.dimension.emoji
                                                QuizStage.RESULT -> DogReadinessQuizBank.evaluate(answers).verdict.emoji
                                            },
                                            fontSize = 22.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Test Anti-SPA · Adoption",
                                        fontSize = 16.sp,
                                        lineHeight = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = when (stage) {
                                            QuizStage.INTRO -> "Suis-je fait pour avoir un chien ?"
                                            QuizStage.QUESTIONS -> "Question ${currentQuestionIdx + 1} sur ${questions.size} · ${currentQuestion.dimension.label}"
                                            QuizStage.RESULT -> "Votre bilan personnalisé"
                                        },
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = headerAccent,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("close_readiness_quiz_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Fermer le test",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            color = headerAccent,
                            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                        )
                    }
                }

                // ==========================================
                // BODY
                // ==========================================
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (stage) {
                        QuizStage.INTRO -> {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = PassRed.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, PassRed.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "« Suis-je fait pour avoir un chien avant qu'il finisse à la SPA !! »",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        color = PassRed,
                                        lineHeight = 22.sp
                                    )
                                    Text(
                                        text = "Chaque année, des milliers de chiens sont abandonnés non par méchanceté, mais par manque d'anticipation : sorties sous la pluie, solitude, factures vétérinaires, vacances ou logement.",
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 18.sp
                                    )
                                }
                            }

                            Text(
                                text = "CE QUE CE TEST ANALYSE EN 2 MINUTES :",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DogAmberDark,
                                letterSpacing = 0.5.sp
                            )

                            ReadinessDimension.entries.forEach { dim ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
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
                                                .background(dim.color.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(dim.emoji, fontSize = 18.sp)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(dim.label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(
                                                text = when (dim) {
                                                    ReadinessDimension.TIME_AVAILABILITY -> "Sorties quotidiennes, solitude et choix du bon gabarit"
                                                    ReadinessDimension.BUDGET_UNEXPECTED -> "Coût mensuel réel, mutuelle et urgences vétérinaires"
                                                    ReadinessDimension.PATIENCE_HOME -> "Poils, aboiements, éducation positive et accord du foyer"
                                                    ReadinessDimension.LONG_TERM_COMMITMENT -> "Vacances, imprévus et engagement sur 12 à 16 ans"
                                                },
                                                fontSize = 11.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = DogTealSecondary.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("💚", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Pas encore prêt(e) à adopter ? Aucun souci : DogDate vous permet aussi de vivre des balades avec des chiens en mode « Sans animal » ou solidaire !",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }

                        QuizStage.QUESTIONS -> {
                            AnimatedContent(
                                targetState = currentQuestion,
                                transitionSpec = {
                                    val forward = targetState.id >= initialState.id
                                    (slideInHorizontally(tween(200)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(180))) togetherWith
                                        (slideOutHorizontally(tween(160)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(140)))
                                },
                                label = "quiz_question_anim"
                            ) { q ->
                                val selectedOption = answers[q.id]
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = q.dimension.color.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = "${q.dimension.emoji} ${q.dimension.label.uppercase()}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = q.dimension.color,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }

                                    Text(
                                        text = q.title,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 23.sp
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = null,
                                                tint = q.dimension.color,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = q.realityTip,
                                                fontSize = 11.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                lineHeight = 16.sp
                                            )
                                        }
                                    }

                                    q.options.forEachIndexed { optIdx, option ->
                                        val isSelected = selectedOption?.id == option.id
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (isSelected) q.dimension.color.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) q.dimension.color else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 62.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { answers[q.id] = option }
                                                .testTag("readiness_option_${q.id}_$optIdx")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = isSelected,
                                                    onClick = { answers[q.id] = option },
                                                    colors = RadioButtonDefaults.colors(selectedColor = q.dimension.color)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = option.label,
                                                        fontSize = 13.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        lineHeight = 18.sp
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = option.detail,
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        QuizStage.RESULT -> {
                            val result = remember(answers.toMap()) { DogReadinessQuizBank.evaluate(answers) }
                            val v = result.verdict

                            // Verdict Hero
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = v.accentColor.copy(alpha = 0.12f),
                                border = BorderStroke(1.5.dp, v.accentColor.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("readiness_result_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = v.accentColor,
                                        modifier = Modifier.size(64.dp)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "${result.totalPercent}%",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.White
                                            )
                                            Text(
                                                text = v.emoji,
                                                fontSize = 14.sp
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = v.title,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Black,
                                            color = v.accentColor,
                                            lineHeight = 20.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = v.subtitle,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }

                            // 4 dimensions breakdown
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "DÉTAIL PAR CRITÈRE DE VIE",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    ReadinessDimension.entries.forEach { dim ->
                                        val pct = result.dimensionPercents[dim] ?: 0
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("${dim.emoji} ${dim.label}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                Text("$pct %", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = dim.color)
                                            }
                                            LinearProgressIndicator(
                                                progress = { pct / 100f },
                                                color = dim.color,
                                                trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(7.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                            )
                                        }
                                    }
                                }
                            }

                            // Red flags (if any)
                            if (result.redFlags.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = PassRed.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, PassRed.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "🚨 POINTS D'ALERTE CRITIQUES (RISQUE SPA)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = PassRed
                                        )
                                        result.redFlags.forEach { warning ->
                                            Text(
                                                text = "• $warning",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                lineHeight = 17.sp
                                            )
                                        }
                                    }
                                }
                            }

                            // Advice
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = DogTealSecondary.copy(alpha = 0.09f),
                                border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "💡 ANALYSE & CONSEIL ADAPTÉ",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DogTealDark
                                    )
                                    Text(
                                        text = result.recommendedProfileAdvice,
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 18.sp
                                    )
                                }
                            }

                            // Action checklist
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "PROCHAINES ÉTAPES CONCRÈTES",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                result.actionChecklist.forEach { step ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = step,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }

                            // Contextual DogDate alternative CTA
                            if (!isLoggedIn && onChoosePetlessSignup != null && result.verdict != ReadinessVerdictLevel.FULLY_READY) {
                                Button(
                                    onClick = {
                                        onChoosePetlessSignup()
                                        onDismiss()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("quiz_choose_petless_button")
                                ) {
                                    Text(
                                        text = "Créer un profil « Sans animal » sans adopter 💚",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            } else if (isLoggedIn && onOpenSolidarityWalks != null && result.verdict != ReadinessVerdictLevel.FULLY_READY) {
                                Button(
                                    onClick = {
                                        onOpenSolidarityWalks()
                                        onDismiss()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("quiz_open_solidarity_button")
                                ) {
                                    Text(
                                        text = "Tester avec des Sorties Solidaires & Refuges 🤝",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // ==========================================
                // FOOTER CONTROLS
                // ==========================================
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (stage) {
                            QuizStage.INTRO -> {
                                Button(
                                    onClick = { stage = QuizStage.QUESTIONS },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogAmberDark),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("start_readiness_quiz_button")
                                ) {
                                    Text("Commencer le test (10 questions) 🐾", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }

                            QuizStage.QUESTIONS -> {
                                val hasAnsweredCurrent = answers[currentQuestion.id] != null
                                OutlinedButton(
                                    onClick = {
                                        if (currentQuestionIdx > 0) {
                                            currentQuestionIdx--
                                        } else {
                                            stage = QuizStage.INTRO
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(0.38f)
                                        .heightIn(min = 48.dp)
                                        .testTag("prev_quiz_question_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Retour", fontSize = 12.sp)
                                }

                                Button(
                                    onClick = {
                                        if (currentQuestionIdx < questions.size - 1) {
                                            currentQuestionIdx++
                                        } else {
                                            stage = QuizStage.RESULT
                                        }
                                    },
                                    enabled = hasAnsweredCurrent,
                                    colors = ButtonDefaults.buttonColors(containerColor = currentQuestion.dimension.color),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(0.62f)
                                        .heightIn(min = 48.dp)
                                        .testTag("next_quiz_question_button")
                                ) {
                                    Text(
                                        text = if (currentQuestionIdx < questions.size - 1) "Question suivante" else "Voir mon verdict 🔍",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }

                            QuizStage.RESULT -> {
                                val result = DogReadinessQuizBank.evaluate(answers)
                                OutlinedButton(
                                    onClick = {
                                        answers.clear()
                                        currentQuestionIdx = 0
                                        stage = QuizStage.QUESTIONS
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(0.45f)
                                        .heightIn(min = 48.dp)
                                        .testTag("retake_quiz_button")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Refaire", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        val shareText = buildString {
                                            append("🐾 Mon score au test DogDate « Suis-je fait pour avoir un chien avant qu'il finisse à la SPA !! » : ${result.totalPercent}%\n")
                                            append("${result.verdict.emoji} ${result.verdict.title}\n\n")
                                            append(result.recommendedProfileAdvice)
                                        }
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Partager mon résultat"))
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = result.verdict.accentColor),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(0.55f)
                                        .heightIn(min = 48.dp)
                                        .testTag("share_quiz_result_button")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Partager", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
