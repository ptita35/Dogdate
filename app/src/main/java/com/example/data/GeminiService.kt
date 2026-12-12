package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.model.DatingProfile
import com.example.model.ModerationReport
import com.example.model.SurveillanceActivityEntry
import com.example.model.SurveillanceWindowHelper
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.FirebaseAI
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CancellationException

data class SurveillanceAiAuditResult(
    val riskLevel: String,
    val summary: String,
    val behavioralFindings: String,
    val recommendedAction: String
)

enum class AiMessageTone(val label: String, val emoji: String, val description: String) {
    COMPLIMENT("Compliment Canin", "🐕", "Chaleureux, flatte le toutou et son maître"),
    WALK_PROPOSAL("Balade à proximité", "🌳", "Propose un spot de balade sympa près de chez vous"),
    HUMOR("Humour & Fun", "😄", "Plein d'esprit et brise-glace original"),
    DOG_PERSPECTIVE("De toutou à toutou", "🐾", "Comme si nos chiens voulaient se renifler le museau !")
}

class GeminiService {

    companion object {
        private const val TAG = "GeminiService"
        const val MODEL_NAME = "gemini-3.8-flash"

        const val OFF_TOPIC_WARNING = "⚠️ Cette demande ne concerne pas l'application DogDate ou le support canin.\n\nL'assistant IA de DogDate est exclusivement dédié à l'entraide entre maîtres, à la préparation des balades partout en France, aux profils canins et au support technique de l'application.\n\nMerci de poser une question relative à votre toutou, aux balades ou à l'utilisation de DogDate !"

        fun isQueryOffTopic(query: String): Boolean {
            val q = query.lowercase().trim()
            if (q.isBlank()) return false

            // Tout ce qui touche au contact, au support, à l'email, à l'application ou aux animaux est 100% pertinent
            val supportKeywords = listOf(
                "contact", "mail", "email", "joindre", "support", "aide", "écrire", "assistance",
                "question", "problème", "bug", "équipe", "adresse", "téléphone", "message",
                "chien", "toutou", "chiot", "canin", "dogdate", "balade", "france", "ville", "profil", "compte"
            )
            if (supportKeywords.any { q.contains(it) }) {
                return false
            }

            // Mots-clés strictement et manifestement hors-sujet
            val strictlyOffTopicKeywords = listOf(
                "bitcoin", "ethereum", "crypto", "trading", "cours de la bourse",
                "écris du code python", "écris du code javascript", "faire mes devoirs de maths", "équation différentielle",
                "dissertation de philosophie", "élection présidentielle", "parti politique"
            )
            if (strictlyOffTopicKeywords.any { q.contains(it) }) {
                return true
            }

            // Par défaut, laisser l'IA Gemini analyser la demande de l'utilisateur avec intelligence
            return false
        }
    }

    // Official Firebase AI Logic model initialized lazily
    private val model: GenerativeModel by lazy {
        val app = FirebaseApp.getInstance()
        FirebaseAI.getInstance(app).generativeModel(MODEL_NAME)
    }

    private val surveillanceAuditModel: GenerativeModel by lazy {
        val app = FirebaseApp.getInstance()
        val auditSchema = Schema.obj(
            mapOf(
                "riskLevel" to Schema.enumeration(listOf("FAIBLE", "MODERE", "ELEVE", "CRITIQUE")),
                "summary" to Schema.string("Synthèse claire en français de l'audit complet du compte et des actions sur 14 jours."),
                "behavioralFindings" to Schema.string("Analyse détaillée du profil, des signalements et des actions récentes observées."),
                "recommendedAction" to Schema.enumeration(
                    listOf(
                        "LEVER_SURVEILLANCE",
                        "MAINTENIR_SURVEILLANCE_14J",
                        "AVERTISSEMENT",
                        "SUSPENSION",
                        "BANNISSEMENT_DEFINITIF"
                    )
                )
            )
        )
        FirebaseAI.getInstance(app).generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.2f
                responseMimeType = "application/json"
                responseSchema = auditSchema
            }
        )
    }

    private val adminDraftModel: GenerativeModel by lazy {
        val app = FirebaseApp.getInstance()
        val draftSchema = Schema.obj(
            mapOf(
                "title" to Schema.string("Titre court et clair en français (maximum 65 caractères)"),
                "message" to Schema.string("Corps du message professionnel, chaleureux et précis en français")
            )
        )
        FirebaseAI.getInstance(app).generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.5f
                responseMimeType = "application/json"
                responseSchema = draftSchema
            }
        )
    }

    suspend fun generateIcebreaker(
        partnerHumanName: String,
        partnerDogName: String,
        partnerDogBreed: String,
        partnerDogEnergy: String,
        favoriteWalkSpot: String,
        myDogName: String,
        myDogBreed: String,
        tone: AiMessageTone = AiMessageTone.COMPLIMENT,
        customInstruction: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!customInstruction.isNullOrBlank() && isQueryOffTopic(customInstruction)) {
            return@withContext Result.success(OFF_TOPIC_WARNING)
        }

        val prompt = buildString {
            append("Tu es le copilote IA d'une application de rencontres pour propriétaires et amis des chiens en France (DogDate).\n")
            append("Rédige un message court, naturel, convivial et engageant (2 à 3 phrases maximum) pour aborder $partnerHumanName suite à un match mutuel.\n\n")
            append("Informations sur la personne à aborder :\n")
            append("- Prénom : $partnerHumanName\n")
            append("- Nom de son chien : $partnerDogName\n")
            append("- Race : $partnerDogBreed\n")
            append("- Tempérament/Énergie : $partnerDogEnergy\n")
            append("- Lieu de balade favori : $favoriteWalkSpot\n\n")
            append("Informations sur l'expéditeur :\n")
            append("- Nom de mon chien : $myDogName ($myDogBreed)\n\n")
            append("Style / Ton demandé : ${tone.label} (${tone.description})\n")
            if (!customInstruction.isNullOrBlank()) {
                append("Instruction spécifique de l'utilisateur : $customInstruction\n")
            }
            append("\nContraintes :\n")
            append("- En français, amical, sans tutoiement forcé ni familiarité excessive.\n")
            append("- Mentionne subtilement un détail sur son chien ($partnerDogName) ou une idée de balade conviviale.\n")
            append("- Ne mets pas de guillemets, ni d'en-tête, juste le texte prêt à envoyer.")
        }

        try {
            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }
            val text = response.text?.trim()
            if (!text.isNullOrBlank()) {
                Result.success(text.replace("\"", ""))
            } else {
                Result.success(getSmartFallback(partnerHumanName, partnerDogName, partnerDogBreed, favoriteWalkSpot, tone))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Logic inference error in generateIcebreaker", e)
            Result.success(getSmartFallback(partnerHumanName, partnerDogName, partnerDogBreed, favoriteWalkSpot, tone))
        }
    }

    suspend fun generateWalkReviewReport(
        partnerHumanName: String,
        partnerDogName: String,
        stars: Int,
        dogBehaviorQcm: String,
        punctualityQcm: String,
        spotSatisfactionQcm: String,
        wouldWalkAgainQcm: String,
        userNote: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val prompt = buildString {
            append("Tu es le copilote de confiance de l'application DogDate (rencontres entre maîtres et passionnés d'animaux en France).\n")
            append("Rédige un compte-rendu certifié, chaleureux et valorisant (2 phrases précises) suite à une balade terminée.\n")
            append("Ce compte-rendu apporte des étoiles et de la confiance à la communauté DogDate.\n\n")
            append("Détails de l'évaluation :\n")
            append("- Partenaire : $partnerHumanName avec le chien $partnerDogName\n")
            append("- Note globale : $stars / 5 étoiles ⭐\n")
            append("- Comportement du chien : $dogBehaviorQcm\n")
            append("- Ponctualité & échange : $punctualityQcm\n")
            append("- Appréciation du lieu : $spotSatisfactionQcm\n")
            append("- Prêt à renouveler : $wouldWalkAgainQcm\n")
            if (userNote.isNotBlank()) {
                append("- Remarque du maître : $userNote\n")
            }
            append("\nContraintes :\n")
            append("- Ton bienveillant, valorisant et authentique.\n")
            append("- Sans guillemets ni formules de salutations, texte direct destiné au badge d'avis de confiance.")
        }

        try {
            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }
            val text = response.text?.trim()
            if (!text.isNullOrBlank()) {
                Result.success(text.replace("\"", ""))
            } else {
                Result.success(getWalkReviewFallback(partnerHumanName, partnerDogName, stars, dogBehaviorQcm))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Logic inference error in generateWalkReviewReport", e)
            Result.success(getWalkReviewFallback(partnerHumanName, partnerDogName, stars, dogBehaviorQcm))
        }
    }

    suspend fun generateSupportResponse(
        contextPage: String,
        userQuestion: String,
        recentHistory: List<Pair<String, String>> = emptyList(),
        supportContactSummary: String = "Général : dogdate@netc.fr • Support technique : dogdate-assistance@netc.fr • Pro & Partenaires : dogdate-france-pro@netc.fr • Dogdate - Rennes : dogdate-rennes@netc.fr • Dogdate - France : dogdate-france@netc.fr"
    ): Result<String> = withContext(Dispatchers.IO) {
        if (isQueryOffTopic(userQuestion)) {
            return@withContext Result.success(OFF_TOPIC_WARNING)
        }

        val prompt = buildString {
            append("Tu es l'assistant de support officiel et bienveillant de l'application mobile Dogdate - France (rencontres et balades partout en France).\n")
            append("Page actuelle de l'utilisateur : $contextPage (options : 'LOGIN' = connexion, 'PROFILE' = profil et compte).\n\n")
            append("INSTRUCTION IMPORTANTE SUR LA COMPRÉHENSION DE LA DEMANDE :\n")
            append("- Analyse d'abord l'intention réelle de l'utilisateur avec bon sens et bienveillance.\n")
            append("- Si l'utilisateur demande le contact, l'adresse email de l'équipe, comment joindre le support, ou pose une question sur son compte, la connexion, les balades ou son chien, réponds TOUJOURS directement et gentiment.\n")
            append("- Les adresses email officielles sont : Général (dogdate@netc.fr), Support technique / bugs / compte / certification (dogdate-assistance@netc.fr), Pros / partenaires / sponsors / refuges (dogdate-france-pro@netc.fr), Dogdate - Rennes (dogdate-rennes@netc.fr) pour le secteur de Rennes, et Dogdate - France (dogdate-france@netc.fr) pour le reste de la France. Les messages système automatiques (validation de compte, modification du mot de passe, modification du mail du compte, activation de la 2FA) utilisent noreply-dogdate@netc.fr (ne pas orienter l'utilisateur vers cette adresse pour écrire au support). Contact recommandé selon la position actuelle : $supportContactSummary\n")
            append("- RÈGLE ESSENTIELLE : Si tu ne peux pas répondre avec certitude, si la question dépasse tes connaissances de l'application, ou s'il s'agit d'un souci technique/compte nécessitant l'intervention de l'équipe, indique clairement que tu ne peux pas répondre à cette demande et propose-lui expressément d'envoyer un mail à : dogdate-assistance@netc.fr ($supportContactSummary).\n")
            append("- Ne refuse de répondre QUE si la demande est TOTALEMENT malveillante (ex: piratage, devoirs scolaires, trading crypto).\n\n")
            append("Connaissances clés de l'application Dogdate - France :\n")
            append("- Support & Contact par email : $supportContactSummary (Général : dogdate@netc.fr · Support : dogdate-assistance@netc.fr · Pro : dogdate-france-pro@netc.fr · Dogdate - Rennes : dogdate-rennes@netc.fr · Dogdate - France : dogdate-france@netc.fr · Système no-reply : noreply-dogdate@netc.fr pour validation de compte, modification du mot de passe, modification du mail du compte et activation de la 2FA)\n")
            append("- Connexion : Google Sign-In ou Email et mot de passe sécurisé.\n")
            append("- Profil : Nom, prénom, date de naissance (18+ ans), ville/secteur en France (avec géocodage et GPS), infos du chien (race, énergie, style de jeu, sociabilité enfants) et photos ou avatars emoji personnalisés.\n")
            append("- Styles de jeu canin : 5 styles (Sprinter, Lutteur, Calme Renifleur, Timide & Doux, Balle/Jouet) pour éviter qu'un chien vif effraie un chien réservé.\n")
            append("- SOS Chien Perdu : Générateur d'affiche d'urgence prêt à être partagé sur WhatsApp, Instagram, Facebook ou imprimé.\n")
            append("- Maître Certifié : Badge bouclier 🛡️ obtenu après vérification d'un selfie avec mot manuscrit.\n")
            append("- Balades : suggestion météo, test des 7 secondes sur le bitume pour les coussinets l'été, vigilance cyanobactéries, calendrier partagé.\n\n")

            if (recentHistory.isNotEmpty()) {
                append("Historique récent de la conversation :\n")
                recentHistory.takeLast(3).forEach { (sender, text) ->
                    append("- $sender : $text\n")
                }
                append("\n")
            }

            append("Question de l'utilisateur : \"$userQuestion\"\n\n")
            append("Consignes de réponse :\n")
            append("- Réponds en français, de manière chaleureuse, précise, concise (2 à 4 phrases claires) et bienveillante.\n")
            append("- Donne la solution concrète étape par étape pour son problème.\n")
            append("- Sans guillemets autour de toute la réponse.")
        }

        try {
            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }
            val text = response.text?.trim()
            if (!text.isNullOrBlank()) {
                Result.success(text.replace("\"", ""))
            } else {
                Result.success(getSupportFallback(contextPage, userQuestion, supportContactSummary))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Logic inference error in generateSupportResponse", e)
            Result.success(getSupportFallback(contextPage, userQuestion, supportContactSummary))
        }
    }

    suspend fun analyzeCertificationWithAi(
        verificationText: String,
        dogName: String
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val prompt = buildString {
            append("Tu es le modérateur de confiance de Dogdate - France. Analyse cet engagement d'un maître pour certifier son profil :\n")
            append("Nom du chien : $dogName\n")
            append("Message / engagement du maître : \"$verificationText\"\n\n")
            append("Détermine si ce message est sincère, bienveillant et approprié pour un badge de confiance canin.\n")
            append("Réponds uniquement par 'VALIDE: [Raison]' ou 'DOUTE: [Raison nécessitant vérification humaine par mail]'")
        }
        try {
            val response = withTimeout(30_000L) {
                model.generateContent(prompt)
            }
            val text = response.text?.trim().orEmpty()
            if (text.startsWith("VALIDE")) {
                Pair(true, text.removePrefix("VALIDE:").trim())
            } else {
                Pair(false, text.removePrefix("DOUTE:").trim().ifBlank { "Nécessite vérification humaine (Général : dogdate@netc.fr · Rennes : dogdate-rennes@netc.fr · France : dogdate-france@netc.fr)" })
            }
        } catch (e: Exception) {
            Log.e(TAG, "Certification AI check fallback", e)
            Pair(false, "Vérification humaine recommandée (Général : dogdate@netc.fr · Rennes : dogdate-rennes@netc.fr · France : dogdate-france@netc.fr)")
        }
    }

    private fun getSupportFallback(
        contextPage: String,
        question: String,
        supportContactSummary: String = "Général : dogdate@netc.fr • Dogdate - Rennes : dogdate-rennes@netc.fr • Dogdate - France : dogdate-france@netc.fr"
    ): String {
        val q = question.lowercase()
        return when {
            q.contains("mail") || q.contains("email") || q.contains("contact") || q.contains("joindre") || q.contains("support") || q.contains("équipe") || q.contains("écrire") ->
                "Pour contacter notre équipe, écrivez par email à : $supportContactSummary. Nous serons ravis de vous aider ! 🐾"
            q.contains("google") || q.contains("connect") || q.contains("connexion") ->
                "Pour vous connecter, appuyez sur 'Continuer avec Google' ou utilisez votre Email et mot de passe. Si vous préférez, vous pouvez aussi renseigner vos coordonnées et votre toutou dans le formulaire puis valider !"
            q.contains("certif") || q.contains("maître certifié") || q.contains("bouclier") ->
                "Pour obtenir le badge 'Maître Certifié 🛡️', rendez-vous sur votre profil et touchez 'Obtenir la certification'. Prenez simplement un selfie avec un mot manuscrit pour prouver votre authenticité et rassurer les autres membres."
            q.contains("photo") || q.contains("galerie") || q.contains("caméra") ->
                "Vous pouvez ajouter des photos de votre toutou ou créer un avatar emoji personnalisé directement dans la section Photos de votre profil."
            q.contains("favori") || q.contains("secret") || q.contains("délai") ->
                "Les Favoris Secrets ⭐ vous permettent d'envoyer une question d'accroche avec un délai programmable entre 2 jours et 1 semaine. L'envoi est secret et sans notification d'envoi pour éviter tout stress : vous êtes prévenu(e) UNIQUEMENT si la personne vous répond !"
            q.contains("sombre") || q.contains("dark") || q.contains("nuit") ->
                "Vous pouvez basculer en Mode Sombre 🌙 à tout moment depuis le commutateur dans 'Mon Profil' ou via l'icône lune présente en haut de l'écran !"
            q.contains("balade") || q.contains("calendrier") || q.contains("météo") ->
                "Dans l'onglet 'Balades', Dogdate suggère les meilleurs lieux de balade selon la météo et la distance. Vous pouvez planifier des rendez-vous, les consulter dans le calendrier et laisser un compte-rendu certifié avec étoiles ⭐ !"
            else ->
                if (contextPage == "LOGIN") {
                    "Pour vous connecter, renseignez vos informations puis validez votre compte. Si vous rencontrez un problème particulier, écrivez-nous à : $supportContactSummary !"
                } else {
                    "Je ne peux pas répondre avec certitude à cette demande spécifique. Vous pouvez nous envoyer un mail à : $supportContactSummary — notre équipe humaine vous répondra rapidement !"
                }
        }
    }

    private fun getWalkReviewFallback(
        partnerHumanName: String,
        partnerDogName: String,
        stars: Int,
        dogBehaviorQcm: String
    ): String {
        return "Excellente balade avec $partnerHumanName et $partnerDogName ($stars/5 ⭐). Toutou $dogBehaviorQcm, maître très respectueux et ponctuel. Une rencontre de grande confiance à recommander sans hésiter !"
    }

    private fun getSmartFallback(
        partnerHumanName: String,
        partnerDogName: String,
        partnerDogBreed: String,
        favoriteWalkSpot: String,
        tone: AiMessageTone
    ): String {
        return when (tone) {
            AiMessageTone.COMPLIMENT ->
                "Salut $partnerHumanName ! $partnerDogName est vraiment magnifique, j'adore les $partnerDogBreed. Ça te dirait qu'on les fasse se rencontrer lors d'une balade ?"
            AiMessageTone.WALK_PROPOSAL ->
                "Hello $partnerHumanName ! J'ai vu que vous adorez $favoriteWalkSpot. On s'y croise pour une promenade duo avec nos toutous ce week-end ?"
            AiMessageTone.HUMOR ->
                "Salut $partnerHumanName ! Mon chien a aperçu $partnerDogName sur DogDate et m'a presque forcé la patte pour liker votre profil. On valide une balade test ?"
            AiMessageTone.DOG_PERSPECTIVE ->
                "Wouf $partnerDogName ! Je suis le toutou de mon maître et je cherche un(e) acolyte joueur(se) pour courir ensemble. Tu serais partant(e) ?"
        }
    }

    suspend fun analyzeModerationReport(
        reportedUser: String,
        dogName: String,
        reason: String,
        details: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val prompt = """
            Tu es l'assistant de modération officiel et bienveillant de l'application DogDate (rencontres et balades partout en France).
            Un incident ou comportement inapproprié a été signalé par un utilisateur.
            
            Détails du signalement :
            - Utilisateur signalé : $reportedUser (Chien : $dogName)
            - Motif du signalement : $reason
            - Description / éléments transmis : "$details"
            
            Analyse objectivement la situation en respectant la charte de sécurité de la communauté canine.
            Réponds de façon synthétique avec la structure suivante :
            1. 🔍 Évaluation de gravité : [Faible / Moyenne / Critique]
            2. 📋 Analyse du contexte : résumé en 2 phrases
            3. ⚖️ Décision recommandée pour l'administrateur : 
               - Soit "RAS (Fausse alerte ou malentendu)"
               - Soit "Avertissement officiel"
               - Soit "Suspension temporaire (préciser durée recommandée, ex: 7 ou 14 jours)"
               - Soit "Bannissement définitif et suppression du compte"
            4. 💡 Motif motivé : 1 phrase expliquant pourquoi cette sanction est appropriée.
        """.trimIndent()

        try {
            withTimeout(15000L) {
                val response = model.generateContent(prompt)
                val text = response.text?.trim()
                if (!text.isNullOrBlank()) {
                    Result.success(text)
                } else {
                    Result.success(getModerationFallback(reason, details))
                }
            }
        } catch (e: Exception) {
            if (e is CancellationException && e !is TimeoutCancellationException) throw e
            Log.w(TAG, "AI moderation fallback used: ${e.message}")
            Result.success(getModerationFallback(reason, details))
        }
    }

    private fun getModerationFallback(reason: String, details: String): String {
        return when {
            reason.contains("DANGER", ignoreCase = true) || details.contains("morsure", ignoreCase = true) || details.contains("agression", ignoreCase = true) ->
                "🔍 Gravité : Forte\n📋 Analyse : Comportement ou dangerosité signalée lors d'une rencontre.\n⚖️ Décision recommandée : Suspension de compte (14 jours) ou Bannissement si récidive.\n💡 Motif : La sécurité physique des toutous et des maîtres prime avant tout."
            reason.contains("HARCELEMENT", ignoreCase = true) || reason.contains("PROPOS", ignoreCase = true) ->
                "🔍 Gravité : Moyenne\n📋 Analyse : Échanges irrespectueux ou insistants en messagerie.\n⚖️ Décision recommandée : Avertissement officiel en premier recours, ou Suspension 7 jours.\n💡 Motif : Rappel formel des règles de bienveillance requises sur DogDate."
            else ->
                "🔍 Gravité : Faible à Moyenne\n📋 Analyse : Signalement nécessitant une vérification des faits.\n⚖️ Décision recommandée : Avertissement officiel ou RAS si malentendu.\n💡 Motif : Vérifier les antécédents avant d'appliquer une sanction plus lourde."
        }
    }

    private fun decodeResizedBitmap(context: Context, uriString: String): Bitmap? {
        return try {
            val uri = Uri.parse(uriString)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            var sampleSize = 1
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            while (maxDim / sampleSize > 1024) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Unable to decode bitmap for AI vision", e)
            null
        }
    }

    suspend fun analyzeFoodOrPlantToxicity(
        context: Context,
        query: String,
        photoUri: String?
    ): Result<String> = withContext(Dispatchers.IO) {
        val bitmap = photoUri?.takeIf { it.isNotBlank() }?.let { decodeResizedBitmap(context, it) }
        val promptText = buildString {
            append("Tu es un assistant vétérinaire canin de prévention (sans remplacer un vétérinaire d'urgence).\n")
            if (!query.isNullOrBlank()) {
                append("L'utilisateur demande si son chien peut manger ou toucher : \"$query\".\n")
            }
            if (bitmap != null) {
                append("Une photo de l'aliment, de l'emballage ou de la plante est jointe.\n")
            }
            append("\nRéponds clairement en français avec ce format concis :\n")
            append("1. Verdict immédiat : [✅ Sûr avec modération / ⚠️ À éviter / ☠️ TOXIQUE - Urgence Véto]\n")
            append("2. Pourquoi & risques : 1 à 2 phrases précises (principes actifs comme théobromine, xylitol, persine, etc.).\n")
            append("3. Conduite à tenir tout de suite : conseil concret (et rappel d'appeler un vétérinaire ou centre antipoison vétérinaire si danger).")
        }
        try {
            val response = withTimeout(60_000L) {
                if (bitmap != null) {
                    model.generateContent(content {
                        image(bitmap)
                        text(promptText)
                    })
                } else {
                    model.generateContent(promptText)
                }
            }
            val text = response.text?.trim()
            if (!text.isNullOrBlank()) {
                Result.success(text)
            } else {
                Result.failure(IllegalStateException("Réponse vide de l'IA vétérinaire. Réessayez ou appelez un vétérinaire."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Timeout in analyzeFoodOrPlantToxicity", e)
            Result.failure(IllegalStateException("Délai dépassé. En cas d'ingestion suspecte, appelez immédiatement votre vétérinaire."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Error in analyzeFoodOrPlantToxicity", e)
            Result.failure(e)
        }
    }

    suspend fun analyzeCalmingSignals(
        context: Context,
        photoUri: String?,
        notes: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val bitmap = photoUri?.takeIf { it.isNotBlank() }?.let { decodeResizedBitmap(context, it) }
        if (bitmap == null && notes.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Ajoutez une photo du chien ou décrivez sa posture."))
        }
        val promptText = buildString {
            append("Tu es éducateur canin spécialiste du langage corporel et des signaux d'apaisement (Turid Rugaas).\n")
            if (notes.isNotBlank()) {
                append("Contexte décrit par le maître : \"$notes\".\n")
            }
            if (bitmap != null) {
                append("Observe attentivement la posture du chien sur la photo (oreilles, œil de baleine, léchage de truffe, gueule tendue ou ouverte, port de queue, corps raide ou souple).\n")
            }
            append("\nRéponds en français de façon pédagogique et bienveillante :\n")
            append("1. État émotionnel perçu : [Détendu / Curieux / Légèrement inconfortable / Stressé ou en alerte]\n")
            append("2. Signaux observés : liste courte de 2–3 indices corporels.\n")
            append("3. Comment réagir tout de suite : conseil pratique et positif pour aider le chien à se sentir en sécurité.")
        }
        try {
            val response = withTimeout(60_000L) {
                if (bitmap != null) {
                    model.generateContent(content {
                        image(bitmap)
                        text(promptText)
                    })
                } else {
                    model.generateContent(promptText)
                }
            }
            val text = response.text?.trim()
            if (!text.isNullOrBlank()) {
                Result.success(text)
            } else {
                Result.failure(IllegalStateException("Impossible d'analyser cette image pour le moment."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Timeout in analyzeCalmingSignals", e)
            Result.failure(IllegalStateException("Délai dépassé lors de l'analyse photo. Réessayez."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Error in analyzeCalmingSignals", e)
            Result.failure(e)
        }
    }

    suspend fun auditMonitoredAccount14Days(
        profile: DatingProfile,
        status: ProfileSurveillanceStatus,
        activityLogs: List<SurveillanceActivityEntry>,
        reports: List<ModerationReport>
    ): Result<SurveillanceAiAuditResult> = withContext(Dispatchers.IO) {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
        val (elapsedDay, remainingDays) = SurveillanceWindowHelper.computeProgress(
            sinceMillis = status.sinceMillis,
            untilMillis = status.untilMillis
        )
        val promptText = buildString {
            append("Tu es l'auditeur sécurité et modération IA de DogDate France.\n")
            append("Effectue une vérification TOTALE de ce compte sous surveillance de 14 jours (Jour $elapsedDay/14, $remainingDays jour(s) restant(s)).\n\n")
            append("=== PROFIL UTILISATEUR ===\n")
            append("- ID : ${profile.id}\n")
            append("- Prénom / Nom affiché : ${profile.human.name}, ${profile.human.age} ans, ${profile.human.city}\n")
            append("- Profession : ${profile.human.profession.ifBlank { "Non renseignée" }}\n")
            append("- Bio : \"${profile.human.bio.ifBlank { "(vide)" }}\"\n")
            append("- Habitudes : ${profile.human.walkHabits.ifBlank { "Non renseignées" }}\n")
            append("- Compte Pro : ${profile.human.isProAccount} (${profile.human.proBusinessName}) | Maître Certifié : ${profile.human.isCertifiedMaster}\n")
            if (profile.human.hasPet) {
                append("- Chien : ${profile.dog.name} (${profile.dog.displayBreed}, ${profile.dog.ageYears} ans, ${profile.dog.gender}, tempérament: ${profile.dog.temperament.joinToString()})\n")
            } else {
                append("- Statut animal : Sans animal\n")
            }
            append("\n=== DOSSIER SURVEILLANCE ===\n")
            append("- Motif initial : ${status.reason.ifBlank { "Non précisé" }}\n")
            append("- Nombre de signalements cumulés : ${status.reportCount}\n")
            if (status.sinceMillis > 0L) append("- Début surveillance : ${sdf.format(Date(status.sinceMillis))}\n")
            append("\n=== SIGNALEMENTS RECENSÉS (${reports.size}) ===\n")
            if (reports.isEmpty()) {
                append("Aucun ticket de signalement détaillé associé.\n")
            } else {
                reports.take(15).forEach { r ->
                    append("• [${sdf.format(Date(r.timestampMillis))}] Motif: ${r.reason} | Statut: ${r.status} | Détails: \"${r.details}\"\n")
                }
            }
            append("\n=== ACTIONS EFFECTUÉES DURANT LA FENÊTRE DE 14 JOURS (${activityLogs.size}) ===\n")
            if (activityLogs.isEmpty()) {
                append("Aucune action enregistrée depuis la mise sous surveillance pour le moment.\n")
            } else {
                activityLogs.take(40).forEach { log ->
                    append("• [${sdf.format(Date(log.timestampMillis))}] ${log.actionType} : ${log.summary}\n")
                }
            }
            append("\nÉvalue objectivement la cohérence du profil, la gravité des signalements et le comportement observé sur les 14 jours.")
        }

        try {
            val response = withTimeout(60_000L) {
                surveillanceAuditModel.generateContent(promptText)
            }
            val rawJson = response.text?.trim()
                ?: return@withContext Result.failure(IllegalStateException("Réponse vide lors de l'audit IA."))
            val json = JSONObject(rawJson)
            val parsed = SurveillanceAiAuditResult(
                riskLevel = json.optString("riskLevel", "MODERE"),
                summary = json.optString("summary", rawJson),
                behavioralFindings = json.optString("behavioralFindings", ""),
                recommendedAction = json.optString("recommendedAction", "MAINTENIR_SURVEILLANCE_14J")
            )
            Result.success(parsed)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Timeout in auditMonitoredAccount14Days", e)
            Result.failure(IllegalStateException("Délai dépassé pour l'audit IA complet."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Error in auditMonitoredAccount14Days", e)
            Result.failure(e)
        }
    }

    suspend fun generateAdminSupportReply(
        userName: String,
        dogName: String,
        subject: String,
        userMessage: String,
        category: String,
        threadContext: String,
        supervisorHint: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val promptText = buildString {
            append("Tu es l'assistant du superviseur officiel de l'application DogDate (rencontres humaines autour de l'amour des chiens et des animaux en France).\n")
            append("Rédige une proposition de réponse directe, polie, rassurante et concrète au ticket support ci-dessous.\n\n")
            append("Utilisateur : ${userName.ifBlank { "Membre DogDate" }}")
            if (dogName.isNotBlank()) append(" (compagnon : $dogName)")
            append("\nCatégorie : $category\n")
            append("Objet : ${subject.ifBlank { "(sans objet)" }}\n")
            append("Message initial : \"$userMessage\"\n")
            if (threadContext.isNotBlank()) {
                append("Historique des échanges :\n$threadContext\n")
            }
            if (supervisorHint.isNotBlank()) {
                append("Consigne spécifique du superviseur : \"$supervisorHint\"\n")
            }
            append("\nContraintes : réponds uniquement par le texte final du message prêt à être envoyé (en français, vouvoiement bienveillant, 3 à 6 phrases max, sans markdown ni guillemets superflus).")
        }
        try {
            val response = withTimeout(45_000L) {
                model.generateContent(promptText)
            }
            val text = response.text?.trim()
            if (!text.isNullOrBlank()) {
                Result.success(text)
            } else {
                Result.failure(IllegalStateException("Réponse vide de l'IA pour ce ticket."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Timeout in generateAdminSupportReply", e)
            Result.failure(IllegalStateException("Délai dépassé lors de la génération de la réponse."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Error in generateAdminSupportReply", e)
            Result.failure(e)
        }
    }

    suspend fun generateAdminPrivateMessage(
        recipientName: String,
        dogName: String,
        city: String,
        topicHint: String
    ): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        val promptText = buildString {
            append("Tu es l'assistant du superviseur officiel de DogDate (application de rencontres humaines autour des chiens).\n")
            append("Propose un titre court et un message privé officiel bienveillant destiné à un utilisateur.\n")
            append("Destinataire : $recipientName")
            if (dogName.isNotBlank()) append(" (compagnon : $dogName)")
            if (city.isNotBlank()) append(", secteur : $city")
            append("\n")
            if (topicHint.isNotBlank()) {
                append("Sujet ou intention souhaitée par le superviseur : \"$topicHint\"\n")
            } else {
                append("Sujet : prise de contact officielle de suivi / information utile de la part de l'équipe DogDate.\n")
            }
            append("Rédige en français clair, respectueux (vouvoiement), sans promesse mensongère ni données inventées.")
        }
        try {
            val response = withTimeout(45_000L) {
                adminDraftModel.generateContent(promptText)
            }
            val rawJson = response.text?.trim()
                ?: return@withContext Result.failure(IllegalStateException("Réponse vide de l'IA."))
            val json = JSONObject(rawJson)
            val title = json.optString("title", "").trim()
            val message = json.optString("message", "").trim()
            if (title.isBlank() || message.isBlank()) {
                Result.failure(IllegalStateException("Contenu généré incomplet."))
            } else {
                Result.success(title to message)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Timeout in generateAdminPrivateMessage", e)
            Result.failure(IllegalStateException("Délai dépassé lors de la rédaction du message privé."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Error in generateAdminPrivateMessage", e)
            Result.failure(e)
        }
    }

    suspend fun generateAdminAnnouncement(
        topicHint: String
    ): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        val promptText = buildString {
            append("Tu es l'assistant du superviseur officiel de DogDate (application de rencontres entre passionnés de chiens et d'animaux).\n")
            append("Propose un titre court et une annonce communautaire globale destinée à tous les utilisateurs.\n")
            if (topicHint.isNotBlank()) {
                append("Thème demandé par le superviseur : \"$topicHint\"\n")
            } else {
                append("Thème : nouveauté de l'application, conseils pour réussir de belles rencontres lors des balades ou rappel convivial de sécurité.\n")
            }
            append("Rédige en français positif, clair, concis (3 à 5 phrases), prêt à être publié à toute la communauté.")
        }
        try {
            val response = withTimeout(45_000L) {
                adminDraftModel.generateContent(promptText)
            }
            val rawJson = response.text?.trim()
                ?: return@withContext Result.failure(IllegalStateException("Réponse vide de l'IA."))
            val json = JSONObject(rawJson)
            val title = json.optString("title", "").trim()
            val message = json.optString("message", "").trim()
            if (title.isBlank() || message.isBlank()) {
                Result.failure(IllegalStateException("Annonce générée incomplète."))
            } else {
                Result.success(title to message)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Timeout in generateAdminAnnouncement", e)
            Result.failure(IllegalStateException("Délai dépassé lors de la rédaction de l'annonce."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Error in generateAdminAnnouncement", e)
            Result.failure(e)
        }
    }
}
