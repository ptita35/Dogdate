package com.example.utils

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import android.widget.Toast
import com.example.R
import com.example.model.AdminInboxItem
import com.example.model.SupportThreadMessage
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.UserRecoverableAuthException
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.TimeUnit

object BackgroundEmailHelper {

    private const val TAG = "BackgroundEmailHelper"
    const val ADMIN_GMAIL_ACCOUNT = "servicesp12345@gmail.com"
    const val DOGDATE_GENERAL_EMAIL = "dogdate@netc.fr"
    const val DOGDATE_RENNES_EMAIL = "dogdate-rennes@netc.fr"
    const val DOGDATE_FRANCE_EMAIL = "dogdate-france@netc.fr"
    const val DOGDATE_TECH_SUPPORT_EMAIL = "dogdate-assistance@netc.fr"
    const val DOGDATE_PRO_EMAIL = "dogdate-france-pro@netc.fr"
    const val DOGDATE_NOREPLY_EMAIL = "noreply-dogdate@netc.fr"
    const val DOGDATE_NOREPLY_PURPOSE = "validation de compte, mot de passe, changement d'e-mail, activation 2FA"
    const val DOGDATE_SUPPORT_EMAIL = DOGDATE_TECH_SUPPORT_EMAIL
    private const val GMAIL_SEND_SCOPE = "https://www.googleapis.com/auth/gmail.send"

    private const val RENNES_CENTER_LAT = 48.1173
    private const val RENNES_CENTER_LON = -1.6778
    private const val DEFAULT_FRANCE_LAT = 46.6034
    private const val DEFAULT_FRANCE_LON = 1.8883
    private const val RENNES_AREA_RADIUS_KM = 35.0

    data class SupportContactChannel(
        val label: String,
        val email: String,
        val isRennesLocal: Boolean,
        val description: String
    )

    data class OfficialEmailInfo(
        val label: String,
        val email: String,
        val description: String,
        val isNoReply: Boolean = false
    )

    val GENERAL_CHANNEL = SupportContactChannel(
        label = "Dogdate",
        email = DOGDATE_GENERAL_EMAIL,
        isRennesLocal = false,
        description = "Contact général"
    )

    val TECH_SUPPORT_CHANNEL = SupportContactChannel(
        label = "Assistance Dogdate",
        email = DOGDATE_TECH_SUPPORT_EMAIL,
        isRennesLocal = false,
        description = "Bugs, aide technique et gestion des comptes"
    )

    val PRO_CHANNEL = SupportContactChannel(
        label = "Dogdate - France_Pro & partenaires",
        email = DOGDATE_PRO_EMAIL,
        isRennesLocal = false,
        description = "Professionnels, partenaires, sponsors et refuges"
    )

    val RENNES_CHANNEL = SupportContactChannel(
        label = "Dogdate - Rennes",
        email = DOGDATE_RENNES_EMAIL,
        isRennesLocal = true,
        description = "Communauté et demandes locales à Rennes"
    )

    val FRANCE_CHANNEL = SupportContactChannel(
        label = "Dogdate - France_communauté",
        email = DOGDATE_FRANCE_EMAIL,
        isRennesLocal = false,
        description = "Communauté et demandes locales hors Rennes"
    )

    val ALL_SUPPORT_CHANNELS = listOf(GENERAL_CHANNEL, TECH_SUPPORT_CHANNEL, PRO_CHANNEL, RENNES_CHANNEL, FRANCE_CHANNEL)

    val OFFICIAL_EMAIL_DIRECTORY: List<OfficialEmailInfo> = listOf(
        OfficialEmailInfo(
            label = "Dogdate",
            email = DOGDATE_GENERAL_EMAIL,
            description = "Contact général"
        ),
        OfficialEmailInfo(
            label = "Assistance Dogdate",
            email = DOGDATE_TECH_SUPPORT_EMAIL,
            description = "Bugs, aide technique et gestion des comptes"
        ),
        OfficialEmailInfo(
            label = "Dogdate - France_Pro & partenaires",
            email = DOGDATE_PRO_EMAIL,
            description = "Professionnels, partenaires, sponsors et refuges"
        ),
        OfficialEmailInfo(
            label = "Dogdate - Rennes",
            email = DOGDATE_RENNES_EMAIL,
            description = "Communauté et demandes locales à Rennes"
        ),
        OfficialEmailInfo(
            label = "Dogdate - France_communauté",
            email = DOGDATE_FRANCE_EMAIL,
            description = "Communauté et demandes locales hors Rennes"
        ),
        OfficialEmailInfo(
            label = "Dogdate - France_système",
            email = DOGDATE_NOREPLY_EMAIL,
            description = "Messages système automatiques (validation de compte, mot de passe, changement d'e-mail, activation 2FA)",
            isNoReply = true
        )
    )

    const val FEEDBACK_MESSAGE = "✅ Votre message a bien été transmis au support officiel et enregistré pour l'équipe Dogdate !"

    private fun haversineDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = kotlin.math.sin(dLat / 2.0) * kotlin.math.sin(dLat / 2.0) +
            kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
            kotlin.math.sin(dLon / 2.0) * kotlin.math.sin(dLon / 2.0)
        val c = 2.0 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1.0 - a))
        return earthRadiusKm * c
    }

    private fun normalizeLocalityText(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val decomposed = java.text.Normalizer.normalize(raw.trim().lowercase(Locale.ROOT), java.text.Normalizer.Form.NFD)
        return decomposed.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
    }

    /**
     * Détermine le canal e-mail régional à partir de la position GPS ou de la ville/secteur.
     * Retourne `null` si aucune position exploitable n'est connue (l'UI doit alors afficher les 2 adresses).
     */
    fun resolveSupportChannelForLocation(
        locality: String? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ): SupportContactChannel? {
        if (latitude != null && longitude != null) {
            val isZero = kotlin.math.abs(latitude) < 0.0001 && kotlin.math.abs(longitude) < 0.0001
            val isGenericFranceCenter = kotlin.math.abs(latitude - DEFAULT_FRANCE_LAT) < 0.05 &&
                kotlin.math.abs(longitude - DEFAULT_FRANCE_LON) < 0.05
            if (!isZero && !isGenericFranceCenter) {
                val distRennes = haversineDistanceKm(latitude, longitude, RENNES_CENTER_LAT, RENNES_CENTER_LON)
                return if (distRennes <= RENNES_AREA_RADIUS_KM) RENNES_CHANNEL else FRANCE_CHANNEL
            }
        }

        val cleanLoc = normalizeLocalityText(locality)
        val genericPlaceholders = setOf(
            "", "france", "toute la france", "secteur france",
            "a definir", "non renseignee", "france metropolitaine"
        )
        if (cleanLoc !in genericPlaceholders) {
            val rennesKeywords = listOf(
                "rennes", "ille-et-vilaine", "ille et vilaine", "35000", "35200", "35700",
                "cesson-sevigne", "cesson sevigne", "saint-gregoire", "saint gregoire",
                "bruz", "pace", "chantepie", "betton", "thorigne", "acigne",
                "mordelles", "chartres-de-bretagne", "le rheu", "chateaugiron",
                "saint-jacques-de-la-lande", "vern-sur-seiche", "thabor", "beaulieu",
                "cleunay", "brequigny", "villejean", "maurepas"
            )
            return if (rennesKeywords.any { cleanLoc.contains(it) }) RENNES_CHANNEL else FRANCE_CHANNEL
        }

        return null
    }

    fun resolveEffectiveSupportChannel(
        locality: String? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ): SupportContactChannel = resolveSupportChannelForLocation(locality, latitude, longitude) ?: FRANCE_CHANNEL

    fun formatSupportContactSummary(
        locality: String? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ): String {
        val resolved = resolveSupportChannelForLocation(locality, latitude, longitude)
        return if (resolved != null) {
            "${resolved.label} : ${resolved.email}"
        } else {
            "${GENERAL_CHANNEL.label} : ${GENERAL_CHANNEL.email} • Support : ${TECH_SUPPORT_CHANNEL.email} • Pro : ${PRO_CHANNEL.email} • ${RENNES_CHANNEL.label} : ${RENNES_CHANNEL.email} • ${FRANCE_CHANNEL.label} : ${FRANCE_CHANNEL.email}"
        }
    }

    fun isSupportMailboxEmail(email: String?): Boolean {
        if (email.isNullOrBlank()) return false
        return email.equals(DOGDATE_GENERAL_EMAIL, ignoreCase = true) ||
            email.equals(DOGDATE_TECH_SUPPORT_EMAIL, ignoreCase = true) ||
            email.equals(DOGDATE_PRO_EMAIL, ignoreCase = true) ||
            email.equals(DOGDATE_RENNES_EMAIL, ignoreCase = true) ||
            email.equals(DOGDATE_FRANCE_EMAIL, ignoreCase = true)
    }

    fun isSystemNoReplyEmail(email: String?): Boolean {
        return !email.isNullOrBlank() && email.equals(DOGDATE_NOREPLY_EMAIL, ignoreCase = true)
    }

    fun isAuthenticatedSupervisor(
        firebaseUser: com.google.firebase.auth.FirebaseUser? = try {
            FirebaseAuth.getInstance().currentUser
        } catch (_: Exception) {
            null
        }
    ): Boolean {
        return firebaseUser != null &&
            firebaseUser.isEmailVerified &&
            firebaseUser.email.equals(ADMIN_GMAIL_ACCOUNT, ignoreCase = true)
    }

    private data class PhotoAttachmentData(
        val emailJpegBytes: ByteArray?,
        val firestoreBase64: String?
    )

    private data class PendingEmailPayload(
        val supportRequestId: String?,
        val fromEmail: String,
        val toEmail: String,
        val replyToEmail: String?,
        val subject: String,
        val bodyText: String,
        val attachmentBytes: ByteArray?,
        val attachmentFilename: String
    )

    private data class TransportResult(
        val success: Boolean,
        val errorMessage: String = "",
        val waitingUserConsent: Boolean = false
    )

    private val pendingGmailQueue = ConcurrentLinkedQueue<PendingEmailPayload>()
    private val _pendingGmailAuthIntent = MutableStateFlow<PendingIntent?>(null)
    val pendingGmailAuthIntent: StateFlow<PendingIntent?> = _pendingGmailAuthIntent.asStateFlow()

    fun inferCategoryFromRequestType(requestType: String): String = when {
        requestType.contains("BETA", ignoreCase = true) -> "BETA"
        requestType.contains("CERTIF", ignoreCase = true) -> "CERTIFICATION"
        requestType.contains("SIGNAL", ignoreCase = true) -> "SIGNALEMENT"
        requestType.contains("PRO", ignoreCase = true) -> "COMPTE_PRO"
        requestType.contains("BUG", ignoreCase = true) -> "BUG"
        else -> "GENERAL"
    }

    /**
     * Envoie une demande d'intervention, un message support ou une vérification humaine (avec photo en PJ)
     * via l'API officielle Gmail (OAuth 2.0) et synchronise le ticket dans Cloud Firestore (/support_requests).
     */
    fun sendHumanVerificationRequest(
        context: Context,
        userName: String,
        userEmail: String,
        dogName: String = "",
        senderUserId: String = "",
        requestType: String = "VÉRIFICATION_MAÎTRE_CERTIFIÉ",
        subject: String,
        messageDetails: String,
        photoUri: String? = null,
        showFeedbackToast: Boolean = true,
        category: String = "",
        priority: String = "NORMALE",
        locality: String? = null,
        latitude: Double? = null,
        longitude: Double? = null,
        targetRecipientEmail: String? = null,
        onLogged: ((AdminInboxItem) -> Unit)? = null
    ) {
        val appContext = context.applicationContext
        val firebaseUser = FirebaseAuth.getInstance().currentUser
        val effectiveSenderUid = firebaseUser?.uid?.takeIf { it.isNotBlank() } ?: senderUserId
        val isSupervisorDevice = isAuthenticatedSupervisor(firebaseUser)
        val targetChannel = when {
            targetRecipientEmail.equals(DOGDATE_GENERAL_EMAIL, ignoreCase = true) -> GENERAL_CHANNEL
            targetRecipientEmail.equals(DOGDATE_TECH_SUPPORT_EMAIL, ignoreCase = true) -> TECH_SUPPORT_CHANNEL
            targetRecipientEmail.equals(DOGDATE_PRO_EMAIL, ignoreCase = true) -> PRO_CHANNEL
            targetRecipientEmail.equals(DOGDATE_RENNES_EMAIL, ignoreCase = true) -> RENNES_CHANNEL
            targetRecipientEmail.equals(DOGDATE_FRANCE_EMAIL, ignoreCase = true) -> FRANCE_CHANNEL
            else -> resolveEffectiveSupportChannel(locality = locality, latitude = latitude, longitude = longitude)
        }
        val resolvedTargetEmail = targetRecipientEmail?.takeIf { it.contains("@") } ?: targetChannel.email
        val effectiveSenderEmail = userEmail.trim().takeIf { it.contains("@") }
            ?: firebaseUser?.email?.takeIf { it.contains("@") }
            ?: resolvedTargetEmail
        val resolvedCategory = category.ifBlank { inferCategoryFromRequestType(requestType) }
        val resolvedPriority = if (priority.equals("URGENTE", ignoreCase = true)) "URGENTE" else "NORMALE"

        CoroutineScope(Dispatchers.IO).launch {
            val photoData = preparePhotoData(appContext, photoUri)
            val now = System.currentTimeMillis()
            val initialThread = listOf(
                SupportThreadMessage(
                    senderRole = "USER",
                    senderName = userName.ifBlank { "Utilisateur Dogdate" },
                    senderEmail = effectiveSenderEmail,
                    text = messageDetails,
                    timestampMillis = now
                )
            )
            val initialItem = AdminInboxItem(
                senderUserId = effectiveSenderUid,
                senderEmail = effectiveSenderEmail,
                recipientEmail = resolvedTargetEmail,
                userName = userName.ifBlank { "Utilisateur Dogdate" },
                dogName = dogName,
                subject = subject,
                message = messageDetails,
                photoUri = photoUri,
                photoBase64 = photoData.firestoreBase64,
                requestType = requestType,
                timestampMillis = now,
                isProcessed = false,
                deliveryChannel = "PENDING",
                deliveryError = "",
                category = resolvedCategory,
                priority = resolvedPriority,
                ticketStatus = "ENVOYE",
                threadMessages = initialThread
            )

            // 1. Sauvegarde locale immédiate
            saveInboxItem(appContext, initialItem)
            withContext(Dispatchers.Main) {
                onLogged?.invoke(initialItem)
            }

            // 2. Synchronisation immédiate dans Cloud Firestore (/support_requests)
            syncSupportRequestToFirestore(appContext, initialItem, emailDelivered = false, deliveryChannel = "PENDING", deliveryError = "")

            // 3. Transport Gmail API OAuth uniquement sur l'appareil Superviseur (évite toute demande OAuth intrusive aux utilisateurs finaux)
            val dispatchOutcome = if (isSupervisorDevice) {
                val payload = buildSupportPayload(
                    supportRequestId = initialItem.id,
                    item = initialItem,
                    attachmentBytes = photoData.emailJpegBytes
                )
                dispatchViaGmailApi(appContext, payload, enqueueIfConsentNeeded = true)
            } else {
                "FIRESTORE_SUPPORT" to ""
            }

            val updatedItem = initialItem.copy(
                deliveryChannel = dispatchOutcome.first,
                deliveryError = dispatchOutcome.second
            )
            saveInboxItem(appContext, updatedItem)
            syncSupportRequestToFirestore(
                context = appContext,
                item = updatedItem,
                emailDelivered = dispatchOutcome.first == "GMAIL_API",
                deliveryChannel = dispatchOutcome.first,
                deliveryError = dispatchOutcome.second
            )

            if (showFeedbackToast) {
                val feedbackToast = when (dispatchOutcome.first) {
                    "GMAIL_API" -> "✅ Demande transmise à ${targetChannel.label} ($resolvedTargetEmail) via l'API Gmail !"
                    "AWAITING_GMAIL_CONSENT" -> "🔑 Autorisez Gmail dans la fenêtre Google pour finaliser l'envoi vers $resolvedTargetEmail."
                    "FIRESTORE_SUPPORT" -> "✅ Demande enregistrée pour ${targetChannel.label} ($resolvedTargetEmail) !"
                    else -> "📩 Demande enregistrée dans la Console Dogdate (Cloud)."
                }
                withContext(Dispatchers.Main) {
                    Toast.makeText(appContext, feedbackToast, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    /**
     * Renvoie manuellement un ticket depuis la Console Admin via l'API officielle Gmail (avec photo en PJ si présente).
     */
    fun resendInboxItem(
        context: Context,
        item: AdminInboxItem,
        onComplete: (Boolean, String) -> Unit
    ) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val fromUriBytes = preparePhotoData(appContext, item.photoUri).emailJpegBytes
            val attachmentBytes = fromUriBytes ?: decodeBase64PhotoBytes(item.photoBase64)

            val payload = buildSupportPayload(
                supportRequestId = item.id,
                item = item,
                attachmentBytes = attachmentBytes
            )

            val (channel, errorMsg) = dispatchViaGmailApi(appContext, payload, enqueueIfConsentNeeded = true)
            val isOk = channel == "GMAIL_API"

            val updatedItem = item.copy(
                deliveryChannel = channel,
                deliveryError = errorMsg
            )
            saveInboxItem(appContext, updatedItem)
            syncSupportRequestToFirestore(
                context = appContext,
                item = updatedItem,
                emailDelivered = isOk,
                deliveryChannel = channel,
                deliveryError = errorMsg
            )

            val summary = when (channel) {
                "GMAIL_API" -> "✅ E-mail transmis à ${payload.toEmail} via Gmail API !"
                "AWAITING_GMAIL_CONSENT" -> "🔑 Consentement Gmail OAuth demandé à l'écran."
                else -> "❌ Échec Gmail API : $errorMsg"
            }
            withContext(Dispatchers.Main) {
                onComplete(isOk, summary)
            }
        }
    }

    /**
     * Vérifie ou déclenche l'autorisation OAuth 2.0 Gmail sur cet appareil.
     */
    fun authorizeGmailAccess(
        context: Context,
        onResult: (Boolean, String) -> Unit
    ) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val authRequest = AuthorizationRequest.builder()
                    .setRequestedScopes(listOf(Scope(GMAIL_SEND_SCOPE)))
                    .build()
                val authResult = Identity.getAuthorizationClient(appContext).authorize(authRequest).await()
                val msg = when {
                    authResult.hasResolution() && authResult.pendingIntent != null -> {
                        _pendingGmailAuthIntent.value = authResult.pendingIntent
                        "🔑 Veuillez confirmer l'autorisation Gmail OAuth dans la fenêtre Google."
                    }
                    !authResult.accessToken.isNullOrBlank() -> {
                        "✅ Autorisation Gmail OAuth 2.0 active et prête pour l'envoi sécurisé !"
                    }
                    else -> {
                        "⚠️ Jeton Gmail non obtenu pour le moment."
                    }
                }
                withContext(Dispatchers.Main) {
                    onResult(!authResult.accessToken.isNullOrBlank(), msg)
                }
            } catch (e: Exception) {
                val errMsg = "❌ Google Identity Services indisponible : ${e.localizedMessage ?: e.javaClass.simpleName}"
                withContext(Dispatchers.Main) {
                    onResult(false, errMsg)
                }
            }
        }
    }

    /**
     * Envoie un e-mail de diagnostic via l'API officielle Gmail (expéditeur : servicesp12345@gmail.com -> destinataire : dogdate@netc.fr).
     */
    fun testGmailApiDelivery(
        context: Context,
        onComplete: (Boolean, String) -> Unit
    ) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val nowStr = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.FRANCE).format(Date())
            val payload = PendingEmailPayload(
                supportRequestId = null,
                fromEmail = ADMIN_GMAIL_ACCOUNT,
                toEmail = DOGDATE_SUPPORT_EMAIL,
                replyToEmail = DOGDATE_NOREPLY_EMAIL,
                subject = "[DogDate Test Gmail API] Vérification boîte $DOGDATE_SUPPORT_EMAIL",
                bodyText = "Bonjour,\n\nCeci est un test de diagnostic envoyé via l'API officielle Gmail (OAuth 2.0) depuis DogDate France le $nowStr.\nExpéditeur : $ADMIN_GMAIL_ACCOUNT\nMessages système ($DOGDATE_NOREPLY_PURPOSE) : $DOGDATE_NOREPLY_EMAIL\nDestinataire : $DOGDATE_SUPPORT_EMAIL\n\nSi vous lisez ce message dans votre boîte DogDate, l'envoi sécurisé fonctionne parfaitement !\n\nÉquipe DogDate",
                attachmentBytes = null,
                attachmentFilename = ""
            )
            val gmailRes = sendViaGmailApi(appContext, payload, enqueueIfConsentNeeded = true)
            val message = when {
                gmailRes.success -> "✅ Test envoyé via l'API Gmail vers $DOGDATE_SUPPORT_EMAIL !"
                gmailRes.waitingUserConsent -> "🔑 Fenêtre d'autorisation Gmail OAuth ouverte : acceptez pour finaliser l'envoi."
                else -> "❌ Échec Gmail API : ${gmailRes.errorMessage}"
            }
            withContext(Dispatchers.Main) {
                onComplete(gmailRes.success, message)
            }
        }
    }

    private fun buildSupportPayload(
        supportRequestId: String?,
        item: AdminInboxItem,
        attachmentBytes: ByteArray?
    ): PendingEmailPayload {
        val targetRecipient = item.recipientEmail.takeIf { it.contains("@") } ?: DOGDATE_SUPPORT_EMAIL
        val emailBody = buildString {
            append("Nouvelle demande transmise depuis Dogdate - France :\n\n")
            append("Expéditeur : ${item.userName} (${item.senderEmail})\n")
            if (item.senderUserId.isNotBlank()) append("ID Utilisateur : ${item.senderUserId}\n")
            if (item.dogName.isNotBlank()) append("Chien : ${item.dogName}\n")
            append("Catégorie : ${item.category} · Priorité : ${item.priority}\n")
            append("Type : ${item.requestType}\n\n")
            append("Détails :\n${item.message}\n")
            if (attachmentBytes != null) {
                append("\n[Pièce jointe : photo de validation selfie_certification.jpg jointe à cet e-mail]\n")
            } else if (!item.photoUri.isNullOrBlank()) {
                append("\nRéférence photo : ${item.photoUri}\n")
            }
            append("\n---\nExpéditeur API Gmail : $ADMIN_GMAIL_ACCOUNT\nDestinataire : $targetRecipient\nRépondre à : ${item.senderEmail}\n")
        }

        return PendingEmailPayload(
            supportRequestId = supportRequestId,
            fromEmail = ADMIN_GMAIL_ACCOUNT,
            toEmail = targetRecipient,
            replyToEmail = item.senderEmail.takeIf { it.contains("@") },
            subject = "[Dogdate] ${item.subject}",
            bodyText = emailBody,
            attachmentBytes = attachmentBytes,
            attachmentFilename = "selfie_certification.jpg"
        )
    }

    private suspend fun dispatchViaGmailApi(
        appContext: Context,
        payload: PendingEmailPayload,
        enqueueIfConsentNeeded: Boolean
    ): Pair<String, String> {
        val gmailRes = sendViaGmailApi(appContext, payload, enqueueIfConsentNeeded = enqueueIfConsentNeeded)
        if (gmailRes.success) {
            return "GMAIL_API" to ""
        }
        if (gmailRes.waitingUserConsent) {
            return "AWAITING_GMAIL_CONSENT" to "En attente d'autorisation Gmail OAuth sur l'appareil"
        }
        return "ERROR" to gmailRes.errorMessage.ifBlank { "Autorisation Gmail API requise" }
    }

    /**
     * Envoi direct d'un e-mail transactionnel via l'API REST officielle Gmail (OAuth 2.0).
     */
    suspend fun sendDirectGmailEmail(
        toEmail: String,
        subject: String,
        bodyText: String,
        replyToEmail: String? = DOGDATE_NOREPLY_EMAIL,
        context: Context? = null
    ): Boolean = withContext(Dispatchers.IO) {
        val appContext = context?.applicationContext ?: return@withContext false
        sendViaGmailApi(
            appContext,
            PendingEmailPayload(
                supportRequestId = null,
                fromEmail = ADMIN_GMAIL_ACCOUNT,
                toEmail = toEmail,
                replyToEmail = replyToEmail,
                subject = subject,
                bodyText = bodyText,
                attachmentBytes = null,
                attachmentFilename = ""
            ),
            enqueueIfConsentNeeded = false
        ).success
    }

    /**
     * Appelé depuis MainActivity après que l'utilisateur a accepté l'écran de consentement OAuth Gmail.
     */
    fun onGmailConsentResult(context: Context, resultCode: Int, data: Intent?) {
        _pendingGmailAuthIntent.value = null
        val appContext = context.applicationContext
        if (resultCode != Activity.RESULT_OK || data == null) {
            Log.w(TAG, "Consentement Gmail annulé par l'utilisateur (resultCode=$resultCode)")
            while (pendingGmailQueue.isNotEmpty()) {
                val dropped = pendingGmailQueue.poll() ?: break
                dropped.supportRequestId?.let { reqId ->
                    updateLocalInboxStatus(appContext, reqId, "ERROR", "Consentement Gmail annulé par l'utilisateur")
                }
            }
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val authResult = Identity.getAuthorizationClient(appContext).getAuthorizationResultFromIntent(data)
                val token = authResult.accessToken
                if (token.isNullOrBlank()) {
                    Log.w(TAG, "Jeton OAuth Gmail absent après consentement")
                    return@launch
                }

                var sentCount = 0
                var lastFailMsg = ""
                while (pendingGmailQueue.isNotEmpty()) {
                    val payload = pendingGmailQueue.poll() ?: break
                    val res = dispatchGmailRest(token, payload)
                    if (res.success) {
                        sentCount++
                        payload.supportRequestId?.let { reqId ->
                            updateLocalInboxStatus(appContext, reqId, "GMAIL_API", "")
                            markEmailDeliveredInFirestore(appContext, reqId, "GMAIL_API", "")
                        }
                    } else {
                        lastFailMsg = res.errorMessage
                        payload.supportRequestId?.let { reqId ->
                            updateLocalInboxStatus(appContext, reqId, "ERROR", res.errorMessage)
                            markEmailFailedInFirestore(appContext, reqId, res.errorMessage)
                        }
                    }
                }
                if (sentCount > 0) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            appContext,
                            "✅ E-mail transmis à $DOGDATE_SUPPORT_EMAIL via Gmail API !",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } else if (lastFailMsg.isNotBlank()) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(appContext, "❌ Échec envoi Gmail : $lastFailMsg", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Erreur lors de la reprise après consentement Gmail", e)
            }
        }
    }

    /**
     * Envoi via l'API REST officielle Gmail (AuthorizationClient Google Identity Services + fallback GoogleAuthUtil).
     */
    private suspend fun sendViaGmailApi(
        context: Context,
        payload: PendingEmailPayload,
        enqueueIfConsentNeeded: Boolean
    ): TransportResult = withContext(Dispatchers.IO) {
        try {
            val authRequest = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(Scope(GMAIL_SEND_SCOPE)))
                .build()

            var identityError = ""
            val authResult = try {
                Identity.getAuthorizationClient(context).authorize(authRequest).await()
            } catch (e: Exception) {
                identityError = e.localizedMessage ?: e.javaClass.simpleName
                Log.w(TAG, "Identity AuthorizationClient indisponible: $identityError")
                null
            }

            if (authResult != null) {
                if (authResult.hasResolution() && authResult.pendingIntent != null) {
                    if (enqueueIfConsentNeeded) {
                        pendingGmailQueue.add(payload)
                        _pendingGmailAuthIntent.value = authResult.pendingIntent
                        Log.i(TAG, "Consentement OAuth Gmail requis — affichage de la boîte Google")
                    }
                    return@withContext TransportResult(
                        success = false,
                        errorMessage = "Autorisation Gmail OAuth requise",
                        waitingUserConsent = true
                    )
                }
                val token = authResult.accessToken
                if (!token.isNullOrBlank()) {
                    return@withContext dispatchGmailRest(token, payload)
                }
            }

            // Fallback GoogleAuthUtil si un compte Google local est déjà autorisé sans Play Services Identity
            val accountManager = android.accounts.AccountManager.get(context)
            val accounts = accountManager.getAccountsByType("com.google")
            val targetAccount = accounts.firstOrNull { it.name.equals(payload.fromEmail, ignoreCase = true) }
                ?: accounts.firstOrNull()
                ?: android.accounts.Account(payload.fromEmail, "com.google")

            var authUtilError = ""
            val accessToken = try {
                GoogleAuthUtil.getToken(context, targetAccount, "oauth2:$GMAIL_SEND_SCOPE")
            } catch (recoverable: UserRecoverableAuthException) {
                authUtilError = "Autorisation Google requise sur l'appareil"
                Log.w(TAG, "GoogleAuthUtil nécessite un consentement utilisateur: ${recoverable.message}")
                null
            } catch (authEx: Exception) {
                authUtilError = authEx.localizedMessage ?: "Compte Google non autorisé"
                Log.w(TAG, "GoogleAuthUtil token fetch info: ${authEx.message}")
                null
            }

            if (!accessToken.isNullOrBlank()) {
                return@withContext dispatchGmailRest(accessToken, payload)
            }

            val err = listOf(authUtilError, identityError).firstOrNull { it.isNotBlank() }
                ?: "Gmail API non autorisée sur cet appareil"
            TransportResult(success = false, errorMessage = err)
        } catch (e: Exception) {
            Log.e(TAG, "sendViaGmailApi exception: ${e.message}", e)
            TransportResult(false, "Gmail API : ${e.localizedMessage ?: e.javaClass.simpleName}")
        }
    }

    private fun dispatchGmailRest(accessToken: String, payload: PendingEmailPayload): TransportResult {
        return try {
            val mimeBytes = buildMimeMessage(
                fromEmail = payload.fromEmail,
                toEmail = payload.toEmail,
                replyToEmail = payload.replyToEmail,
                subject = payload.subject,
                bodyText = payload.bodyText,
                attachmentBytes = payload.attachmentBytes,
                attachmentFilename = payload.attachmentFilename
            )

            val base64UrlRaw = Base64.encodeToString(
                mimeBytes,
                Base64.URL_SAFE or Base64.NO_WRAP
            )

            val jsonBody = JSONObject().apply {
                put("raw", base64UrlRaw)
            }.toString()

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val request = Request.Builder()
                .url("https://gmail.googleapis.com/gmail/v1/users/me/messages/send")
                .addHeader("Authorization", "Bearer $accessToken")
                .post(jsonBody.toRequestBody(mediaType))
                .build()

            val client = OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()

            client.newCall(request).execute().use { response ->
                val isSuccess = response.isSuccessful
                if (isSuccess) {
                    Log.i(TAG, "Gmail API: message envoyé avec succès.")
                    TransportResult(success = true)
                } else {
                    Log.w(TAG, "Gmail API erreur HTTP ${response.code}")
                    TransportResult(false, "Gmail HTTP ${response.code}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "dispatchGmailRest exception: ${e.message}", e)
            TransportResult(false, "Gmail REST : ${e.localizedMessage ?: e.javaClass.simpleName}")
        }
    }

    /**
     * Construit un message MIME RFC 5322 conforme (multipart/mixed si une pièce jointe JPEG est présente).
     */
    private fun buildMimeMessage(
        fromEmail: String,
        toEmail: String,
        replyToEmail: String?,
        subject: String,
        bodyText: String,
        attachmentBytes: ByteArray?,
        attachmentFilename: String
    ): ByteArray {
        val encodedSubject = Base64.encodeToString(subject.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        val encodedBody = wrapBase64(bodyText.toByteArray(Charsets.UTF_8))
        val rfcDate = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.US).format(Date())
        val messageId = "<dogdate-${UUID.randomUUID()}@gmail.com>"

        val sb = StringBuilder()
        sb.append("Date: $rfcDate\r\n")
        sb.append("Message-ID: $messageId\r\n")
        sb.append("From: DogDate (API Gmail) <$fromEmail>\r\n")
        sb.append("To: <$toEmail>\r\n")
        if (!replyToEmail.isNullOrBlank() && replyToEmail.contains("@")) {
            sb.append("Reply-To: <$replyToEmail>\r\n")
        }
        sb.append("Subject: =?UTF-8?B?$encodedSubject?=\r\n")
        sb.append("X-Mailer: DogDate-France/1.0\r\n")
        sb.append("MIME-Version: 1.0\r\n")

        if (attachmentBytes != null && attachmentBytes.isNotEmpty()) {
            val boundary = "----=_DogDatePart_${System.currentTimeMillis()}"
            sb.append("Content-Type: multipart/mixed; boundary=\"$boundary\"\r\n\r\n")

            // Partie 1 : Texte UTF-8 encodé Base64
            sb.append("--$boundary\r\n")
            sb.append("Content-Type: text/plain; charset=\"UTF-8\"\r\n")
            sb.append("Content-Transfer-Encoding: base64\r\n\r\n")
            sb.append(encodedBody).append("\r\n")

            // Partie 2 : Pièce jointe JPEG
            val safeName = attachmentFilename.ifBlank { "selfie_certification.jpg" }
            sb.append("--$boundary\r\n")
            sb.append("Content-Type: image/jpeg; name=\"$safeName\"\r\n")
            sb.append("Content-Transfer-Encoding: base64\r\n")
            sb.append("Content-Disposition: attachment; filename=\"$safeName\"\r\n\r\n")
            sb.append(wrapBase64(attachmentBytes)).append("\r\n")

            sb.append("--$boundary--\r\n")
        } else {
            sb.append("Content-Type: text/plain; charset=\"UTF-8\"\r\n")
            sb.append("Content-Transfer-Encoding: base64\r\n\r\n")
            sb.append(encodedBody).append("\r\n")
        }

        return sb.toString().toByteArray(Charsets.UTF_8)
    }

    private fun wrapBase64(bytes: ByteArray): String {
        val raw = Base64.encodeToString(bytes, Base64.NO_WRAP)
        return raw.chunked(76).joinToString("\r\n")
    }

    private fun decodeBase64PhotoBytes(photoBase64: String?): ByteArray? {
        if (photoBase64.isNullOrBlank()) return null
        return try {
            Base64.decode(photoBase64, Base64.DEFAULT)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Charge et compresse la photo capturée pour l'envoi en pièce jointe JPEG + vignette Base64 Firestore.
     */
    private fun preparePhotoData(context: Context, photoUriString: String?): PhotoAttachmentData {
        if (photoUriString.isNullOrBlank()) return PhotoAttachmentData(null, null)
        return try {
            val uri = Uri.parse(photoUriString)
            val bitmap: Bitmap? = when (uri.scheme) {
                "file" -> {
                    val path = uri.path
                    if (path != null && File(path).exists()) BitmapFactory.decodeFile(path) else null
                }
                "content" -> {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                }
                else -> {
                    val file = File(photoUriString)
                    if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
                }
            }

            if (bitmap == null) {
                return PhotoAttachmentData(null, null)
            }

            val emailBitmap = scaleBitmapMax(bitmap, 1280)
            val emailBytes = ByteArrayOutputStream().use { out ->
                emailBitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                out.toByteArray()
            }
            if (emailBitmap !== bitmap) emailBitmap.recycle()

            val thumbBitmap = scaleBitmapMax(bitmap, 440)
            val thumbBytes = ByteArrayOutputStream().use { out ->
                thumbBitmap.compress(Bitmap.CompressFormat.JPEG, 70, out)
                out.toByteArray()
            }
            if (thumbBitmap !== bitmap) thumbBitmap.recycle()

            val base64Preview = Base64.encodeToString(thumbBytes, Base64.NO_WRAP)
            PhotoAttachmentData(emailBytes, base64Preview)
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lecture/compression photo PJ: ${e.message}")
            PhotoAttachmentData(null, null)
        }
    }

    fun encodePhotoPreviewBase64(context: Context, photoUriString: String?): String? {
        return preparePhotoData(context, photoUriString).firestoreBase64
    }

    private fun scaleBitmapMax(source: Bitmap, maxDimension: Int): Bitmap {
        val w = source.width
        val h = source.height
        if (w <= maxDimension && h <= maxDimension) return source
        val ratio = if (w >= h) maxDimension.toFloat() / w.toFloat() else maxDimension.toFloat() / h.toFloat()
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, newW, newH, true)
    }

    private suspend fun syncSupportRequestToFirestore(
        context: Context,
        item: AdminInboxItem,
        emailDelivered: Boolean,
        deliveryChannel: String,
        deliveryError: String
    ) {
        try {
            val databaseId = context.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            val threadMaps = item.threadMessages.map { msg ->
                mapOf(
                    "id" to msg.id,
                    "senderRole" to msg.senderRole,
                    "senderName" to msg.senderName,
                    "senderEmail" to msg.senderEmail,
                    "text" to msg.text,
                    "timestampMillis" to msg.timestampMillis
                )
            }
            val docData = hashMapOf(
                "id" to item.id,
                "senderUserId" to item.senderUserId,
                "fromEmail" to ADMIN_GMAIL_ACCOUNT,
                "senderEmail" to item.senderEmail,
                "recipientEmail" to item.recipientEmail,
                "userName" to item.userName,
                "dogName" to item.dogName,
                "subject" to item.subject,
                "message" to item.message,
                "photoUri" to (item.photoUri ?: ""),
                "photoBase64" to (item.photoBase64 ?: ""),
                "requestType" to item.requestType,
                "timestampMillis" to item.timestampMillis,
                "isProcessed" to item.isProcessed,
                "emailDelivered" to emailDelivered,
                "deliveryChannel" to deliveryChannel,
                "deliveryError" to deliveryError,
                "category" to item.category,
                "priority" to item.priority,
                "ticketStatus" to item.ticketStatus,
                "adminReply" to item.adminReply,
                "adminRepliedAtMillis" to item.adminRepliedAtMillis,
                "adminRepliedBy" to item.adminRepliedBy,
                "threadMessages" to threadMaps
            )
            db.collection("support_requests").document(item.id).set(docData, SetOptions.merge()).await()
            Log.i(TAG, "Demande support synchronisée Firestore /support_requests/${item.id} ($deliveryChannel)")
        } catch (fe: Exception) {
            Log.w(TAG, "Synchronisation Firestore /support_requests échouée : ${fe.message}")
        }
    }

    private suspend fun markEmailDeliveredInFirestore(context: Context, requestId: String, channel: String, errorMsg: String) {
        try {
            val databaseId = context.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            db.collection("support_requests").document(requestId).set(
                mapOf(
                    "emailDelivered" to true,
                    "deliveryChannel" to channel,
                    "deliveryError" to errorMsg
                ),
                SetOptions.merge()
            ).await()
        } catch (_: Exception) {}
    }

    private suspend fun markEmailFailedInFirestore(context: Context, requestId: String, errorMsg: String) {
        try {
            val databaseId = context.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            db.collection("support_requests").document(requestId).set(
                mapOf(
                    "emailDelivered" to false,
                    "deliveryChannel" to "ERROR",
                    "deliveryError" to errorMsg
                ),
                SetOptions.merge()
            ).await()
        } catch (_: Exception) {}
    }

    private fun updateLocalInboxStatus(context: Context, itemId: String, channel: String, errorMsg: String) {
        try {
            val prefs = context.getSharedPreferences("dog_dating_admin_inbox", Context.MODE_PRIVATE)
            prefs.edit()
                .putString("item_${itemId}_channel", channel)
                .putString("item_${itemId}_error", errorMsg)
                .apply()
        } catch (_: Exception) {}
    }

    /**
     * Permet à l'administrateur de répondre par email depuis sa console si souhaité
     */
    fun replyViaEmail(context: Context, toEmail: String, subject: String, defaultBody: String = "") {
        try {
            val mailtoUri = Uri.parse("mailto:$toEmail?subject=${Uri.encode("Re: [DogDate] $subject")}&body=${Uri.encode(defaultBody)}")
            val intent = Intent(Intent.ACTION_SENDTO, mailtoUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Cannot launch email reply", e)
        }
    }

    private fun encodeThreadJson(messages: List<SupportThreadMessage>): String {
        val arr = JSONArray()
        messages.forEach { m ->
            arr.put(JSONObject().apply {
                put("id", m.id)
                put("senderRole", m.senderRole)
                put("senderName", m.senderName)
                put("senderEmail", m.senderEmail)
                put("text", m.text)
                put("timestampMillis", m.timestampMillis)
            })
        }
        return arr.toString()
    }

    private fun decodeThreadJson(raw: String?): List<SupportThreadMessage> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val text = obj.optString("text", "")
                if (text.isBlank()) return@mapNotNull null
                SupportThreadMessage(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    senderRole = obj.optString("senderRole", "USER"),
                    senderName = obj.optString("senderName", ""),
                    senderEmail = obj.optString("senderEmail", ""),
                    text = text,
                    timestampMillis = obj.optLong("timestampMillis", System.currentTimeMillis())
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun parseThreadMessagesFromFirestore(raw: Any?): List<SupportThreadMessage> {
        val list = raw as? List<*> ?: return emptyList()
        return list.mapNotNull { entry ->
            val map = entry as? Map<*, *> ?: return@mapNotNull null
            val text = map["text"] as? String ?: return@mapNotNull null
            if (text.isBlank()) return@mapNotNull null
            SupportThreadMessage(
                id = map["id"] as? String ?: UUID.randomUUID().toString(),
                senderRole = map["senderRole"] as? String ?: "USER",
                senderName = map["senderName"] as? String ?: "",
                senderEmail = map["senderEmail"] as? String ?: "",
                text = text,
                timestampMillis = (map["timestampMillis"] as? Number)?.toLong() ?: System.currentTimeMillis()
            )
        }
    }

    fun saveInboxItem(context: Context, item: AdminInboxItem) {
        try {
            val prefs = context.getSharedPreferences("dog_dating_admin_inbox", Context.MODE_PRIVATE)
            val currentList = prefs.getStringSet("inbox_ids", emptySet())?.toMutableSet() ?: mutableSetOf()
            currentList.add(item.id)

            prefs.edit()
                .putStringSet("inbox_ids", currentList)
                .putString("item_${item.id}_sender_uid", item.senderUserId)
                .putString("item_${item.id}_sender", item.senderEmail)
                .putString("item_${item.id}_recipient", item.recipientEmail)
                .putString("item_${item.id}_user", item.userName)
                .putString("item_${item.id}_dog", item.dogName)
                .putString("item_${item.id}_subject", item.subject)
                .putString("item_${item.id}_message", item.message)
                .putString("item_${item.id}_photo", item.photoUri ?: "")
                .putString("item_${item.id}_photo_b64", item.photoBase64 ?: "")
                .putString("item_${item.id}_type", item.requestType)
                .putLong("item_${item.id}_time", item.timestampMillis)
                .putBoolean("item_${item.id}_processed", item.isProcessed)
                .putString("item_${item.id}_channel", item.deliveryChannel)
                .putString("item_${item.id}_error", item.deliveryError)
                .putString("item_${item.id}_category", item.category)
                .putString("item_${item.id}_priority", item.priority)
                .putString("item_${item.id}_status", item.ticketStatus)
                .putString("item_${item.id}_reply", item.adminReply)
                .putLong("item_${item.id}_reply_time", item.adminRepliedAtMillis)
                .putString("item_${item.id}_reply_by", item.adminRepliedBy)
                .putString("item_${item.id}_thread", encodeThreadJson(item.threadMessages))
                .apply()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to persist admin inbox item", e)
        }
    }

    fun loadInboxItems(context: Context): List<AdminInboxItem> {
        val list = mutableListOf<AdminInboxItem>()
        try {
            val prefs = context.getSharedPreferences("dog_dating_admin_inbox", Context.MODE_PRIVATE)
            val ids = prefs.getStringSet("inbox_ids", emptySet()) ?: emptySet()
            for (id in ids) {
                val senderUid = prefs.getString("item_${id}_sender_uid", "") ?: ""
                val sender = prefs.getString("item_${id}_sender", DOGDATE_SUPPORT_EMAIL) ?: DOGDATE_SUPPORT_EMAIL
                val recipient = prefs.getString("item_${id}_recipient", DOGDATE_SUPPORT_EMAIL) ?: DOGDATE_SUPPORT_EMAIL
                val user = prefs.getString("item_${id}_user", "Utilisateur") ?: "Utilisateur"
                val dog = prefs.getString("item_${id}_dog", "") ?: ""
                val subject = prefs.getString("item_${id}_subject", "Demande de contact") ?: "Demande de contact"
                val message = prefs.getString("item_${id}_message", "") ?: ""
                val photo = prefs.getString("item_${id}_photo", null)?.takeIf { it.isNotBlank() }
                val photoB64 = prefs.getString("item_${id}_photo_b64", null)?.takeIf { it.isNotBlank() }
                val type = prefs.getString("item_${id}_type", "SUPPORT") ?: "SUPPORT"
                val time = prefs.getLong("item_${id}_time", System.currentTimeMillis())
                val processed = prefs.getBoolean("item_${id}_processed", false)
                val channel = prefs.getString("item_${id}_channel", "PENDING") ?: "PENDING"
                val errorMsg = prefs.getString("item_${id}_error", "") ?: ""
                val category = prefs.getString("item_${id}_category", null)
                    ?.takeIf { it.isNotBlank() } ?: inferCategoryFromRequestType(type)
                val priority = prefs.getString("item_${id}_priority", "NORMALE") ?: "NORMALE"
                val status = prefs.getString("item_${id}_status", null)
                    ?.takeIf { it.isNotBlank() } ?: if (processed) "RESOLU" else "ENVOYE"
                val reply = prefs.getString("item_${id}_reply", "") ?: ""
                val replyTime = prefs.getLong("item_${id}_reply_time", 0L)
                val replyBy = prefs.getString("item_${id}_reply_by", "") ?: ""
                val thread = decodeThreadJson(prefs.getString("item_${id}_thread", null))

                list.add(
                    AdminInboxItem(
                        id = id,
                        senderUserId = senderUid,
                        senderEmail = sender,
                        recipientEmail = recipient,
                        userName = user,
                        dogName = dog,
                        subject = subject,
                        message = message,
                        photoUri = photo,
                        photoBase64 = photoB64,
                        requestType = type,
                        timestampMillis = time,
                        isProcessed = processed,
                        deliveryChannel = channel,
                        deliveryError = errorMsg,
                        category = category,
                        priority = priority,
                        ticketStatus = status,
                        adminReply = reply,
                        adminRepliedAtMillis = replyTime,
                        adminRepliedBy = replyBy,
                        threadMessages = thread
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading admin inbox", e)
        }
        return list.sortedByDescending { it.timestampMillis }
    }

    const val PROCESSED_TICKET_RETENTION_MILLIS = 7L * 24L * 60L * 60L * 1000L

    fun processedReferenceTimestampMillis(item: AdminInboxItem): Long =
        item.adminRepliedAtMillis.takeIf { it > 0L } ?: item.timestampMillis

    fun isExpiredProcessedTicket(
        item: AdminInboxItem,
        nowMillis: Long = System.currentTimeMillis(),
        retentionMillis: Long = PROCESSED_TICKET_RETENTION_MILLIS
    ): Boolean {
        if (!item.isProcessed) return false
        val refTime = processedReferenceTimestampMillis(item)
        if (refTime <= 0L) return false
        return (nowMillis - refTime) >= retentionMillis
    }

    private fun removeLocalInboxItems(prefs: android.content.SharedPreferences, itemIds: Collection<String>) {
        if (itemIds.isEmpty()) return
        val currentIds = prefs.getStringSet("inbox_ids", emptySet())?.toMutableSet() ?: mutableSetOf()
        val editor = prefs.edit()
        val suffixes = listOf(
            "sender_uid", "sender", "recipient", "user", "dog", "subject", "message",
            "photo", "photo_b64", "type", "time", "processed", "channel", "error",
            "category", "priority", "status", "reply", "reply_time", "reply_by", "thread"
        )
        for (itemId in itemIds) {
            currentIds.remove(itemId)
            for (suffix in suffixes) {
                editor.remove("item_${itemId}_$suffix")
            }
        }
        editor.putStringSet("inbox_ids", currentIds).apply()
    }

    fun deleteInboxItem(
        context: Context,
        itemId: String,
        onCompleted: ((Boolean, String) -> Unit)? = null
    ) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences("dog_dating_admin_inbox", Context.MODE_PRIVATE)
        removeLocalInboxItems(prefs, listOf(itemId))

        CoroutineScope(Dispatchers.IO).launch {
            var cloudOk = true
            var statusMsg = "Message supprimé 🗑️"
            if (isAuthenticatedSupervisor()) {
                try {
                    val databaseId = appContext.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    db.collection("support_requests").document(itemId).delete().await()
                } catch (e: Exception) {
                    cloudOk = false
                    statusMsg = "Supprimé localement (erreur Cloud : ${e.localizedMessage ?: "réseau"})"
                    Log.w(TAG, "Error deleting support_requests/$itemId", e)
                }
            }
            withContext(Dispatchers.Main) {
                onCompleted?.invoke(cloudOk, statusMsg)
            }
        }
    }

    fun purgeExpiredProcessedInboxItems(
        context: Context,
        cloudItems: List<AdminInboxItem> = emptyList(),
        nowMillis: Long = System.currentTimeMillis(),
        onCompleted: ((Int) -> Unit)? = null
    ): Int {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences("dog_dating_admin_inbox", Context.MODE_PRIVATE)
        val combined = (cloudItems + loadInboxItems(appContext)).distinctBy { it.id }
        val expiredIds = combined
            .filter { isExpiredProcessedTicket(it, nowMillis) }
            .map { it.id }
            .distinct()
        if (expiredIds.isEmpty()) return 0

        removeLocalInboxItems(prefs, expiredIds)

        CoroutineScope(Dispatchers.IO).launch {
            if (isAuthenticatedSupervisor()) {
                try {
                    val databaseId = appContext.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    for (id in expiredIds) {
                        try {
                            db.collection("support_requests").document(id).delete().await()
                        } catch (e: Exception) {
                            Log.w(TAG, "Failed auto-purge delete for support_requests/$id", e)
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed auto-purge batch", e)
                }
            }
            withContext(Dispatchers.Main) {
                onCompleted?.invoke(expiredIds.size)
            }
        }
        return expiredIds.size
    }

    fun purgeAllProcessedInboxItems(
        context: Context,
        cloudItems: List<AdminInboxItem> = emptyList(),
        onCompleted: ((Int) -> Unit)? = null
    ): Int {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences("dog_dating_admin_inbox", Context.MODE_PRIVATE)
        val combined = (cloudItems + loadInboxItems(appContext)).distinctBy { it.id }
        val processedIds = combined.filter { it.isProcessed }.map { it.id }.distinct()
        if (processedIds.isEmpty()) return 0

        removeLocalInboxItems(prefs, processedIds)

        CoroutineScope(Dispatchers.IO).launch {
            if (isAuthenticatedSupervisor()) {
                try {
                    val databaseId = appContext.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    for (id in processedIds) {
                        try {
                            db.collection("support_requests").document(id).delete().await()
                        } catch (e: Exception) {
                            Log.w(TAG, "Failed purge delete for support_requests/$id", e)
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed purge processed batch", e)
                }
            }
            withContext(Dispatchers.Main) {
                onCompleted?.invoke(processedIds.size)
            }
        }
        return processedIds.size
    }

    fun markItemProcessed(context: Context, itemId: String) {
        updateTicketStatus(context, itemId, ticketStatus = "RESOLU", isProcessed = true)
    }

    fun updateTicketStatus(
        context: Context,
        itemId: String,
        ticketStatus: String,
        isProcessed: Boolean
    ) {
        val now = System.currentTimeMillis()
        val prefs = context.getSharedPreferences("dog_dating_admin_inbox", Context.MODE_PRIVATE)
        val existingReplyTime = prefs.getLong("item_${itemId}_reply_time", 0L)
        prefs.edit().apply {
            putBoolean("item_${itemId}_processed", isProcessed)
            putString("item_${itemId}_status", ticketStatus)
            if (isProcessed && existingReplyTime <= 0L) {
                putLong("item_${itemId}_reply_time", now)
            }
            apply()
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val databaseId = context.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val payload = mutableMapOf<String, Any>(
                    "isProcessed" to isProcessed,
                    "ticketStatus" to ticketStatus
                )
                if (isProcessed && existingReplyTime <= 0L) {
                    payload["adminRepliedAtMillis"] = now
                }
                db.collection("support_requests").document(itemId).set(
                    payload,
                    SetOptions.merge()
                ).await()
            } catch (_: Exception) {}
        }
    }

    fun appendThreadReplyToTicket(
        context: Context,
        itemId: String,
        senderRole: String,
        senderName: String,
        senderEmail: String,
        messageText: String,
        subjectForEmail: String = "",
        existingThread: List<SupportThreadMessage> = emptyList(),
        newStatus: String? = null,
        isProcessed: Boolean? = null,
        onCompleted: (() -> Unit)? = null
    ) {
        val cleanText = messageText.trim()
        if (cleanText.isBlank()) return
        val appContext = context.applicationContext
        val now = System.currentTimeMillis()
        val prefs = appContext.getSharedPreferences("dog_dating_admin_inbox", Context.MODE_PRIVATE)
        val localItem = loadInboxItems(appContext).firstOrNull { it.id == itemId }
        val baseThread = (localItem?.threadMessages ?: emptyList()).ifEmpty { existingThread }.let { thread ->
            if (thread.isNotEmpty() || localItem == null || localItem.message.isBlank()) thread
            else listOf(
                SupportThreadMessage(
                    senderRole = "USER",
                    senderName = localItem.userName,
                    senderEmail = localItem.senderEmail,
                    text = localItem.message,
                    timestampMillis = localItem.timestampMillis
                )
            )
        }
        val newMsg = SupportThreadMessage(
            senderRole = senderRole,
            senderName = senderName.ifBlank { if (senderRole == "ADMIN") "Équipe DogDate" else "Utilisateur" },
            senderEmail = senderEmail.ifBlank { DOGDATE_SUPPORT_EMAIL },
            text = cleanText,
            timestampMillis = now
        )
        val updatedThread = baseThread + newMsg
        val resolvedStatus = newStatus ?: if (senderRole == "ADMIN") "REPONDU" else "EN_COURS"
        val resolvedProcessed = isProcessed ?: (senderRole == "ADMIN")

        prefs.edit().apply {
            putBoolean("item_${itemId}_processed", resolvedProcessed)
            putString("item_${itemId}_status", resolvedStatus)
            putString("item_${itemId}_thread", encodeThreadJson(updatedThread))
            if (senderRole == "ADMIN") {
                putString("item_${itemId}_reply", cleanText)
                putLong("item_${itemId}_reply_time", now)
                putString("item_${itemId}_reply_by", senderEmail.ifBlank { DOGDATE_SUPPORT_EMAIL })
            }
            apply()
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val databaseId = appContext.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val threadMaps = updatedThread.map { msg ->
                    mapOf(
                        "id" to msg.id,
                        "senderRole" to msg.senderRole,
                        "senderName" to msg.senderName,
                        "senderEmail" to msg.senderEmail,
                        "text" to msg.text,
                        "timestampMillis" to msg.timestampMillis
                    )
                }
                val updateData = mutableMapOf<String, Any>(
                    "isProcessed" to resolvedProcessed,
                    "ticketStatus" to resolvedStatus,
                    "threadMessages" to threadMaps
                )
                if (senderRole == "ADMIN") {
                    updateData["adminReply"] = cleanText
                    updateData["adminRepliedAtMillis"] = now
                    updateData["adminRepliedBy"] = senderEmail.ifBlank { DOGDATE_SUPPORT_EMAIL }
                } else if (isAuthenticatedSupervisor()) {
                    // Relance utilisateur transmise vers l'adresse régionale du ticket via Gmail API (appareil Superviseur uniquement)
                    val subj = subjectForEmail.ifBlank { localItem?.subject ?: "Suivi demande support" }
                    val targetBox = localItem?.recipientEmail?.takeIf { it.contains("@") } ?: DOGDATE_SUPPORT_EMAIL
                    sendDirectGmailEmail(
                        toEmail = targetBox,
                        subject = "[Dogdate · Relance ticket] $subj",
                        bodyText = "Relance de ${newMsg.senderName} (${newMsg.senderEmail}) sur le ticket #$itemId :\n\n$cleanText\n\n---\nExpéditeur API Gmail : $ADMIN_GMAIL_ACCOUNT\nDestinataire : $targetBox",
                        replyToEmail = newMsg.senderEmail.takeIf { it.contains("@") } ?: targetBox,
                        context = appContext
                    )
                }
                db.collection("support_requests").document(itemId).set(updateData, SetOptions.merge()).await()
            } catch (_: Exception) {}
            withContext(Dispatchers.Main) {
                onCompleted?.invoke()
            }
        }
    }

    fun replyToSupportTicket(
        context: Context,
        itemId: String,
        replyText: String,
        adminEmail: String,
        newStatus: String = "REPONDU",
        onCompleted: (() -> Unit)? = null
    ) {
        appendThreadReplyToTicket(
            context = context,
            itemId = itemId,
            senderRole = "ADMIN",
            senderName = "Superviseur DogDate",
            senderEmail = adminEmail.ifBlank { DOGDATE_SUPPORT_EMAIL },
            messageText = replyText,
            newStatus = newStatus,
            isProcessed = true,
            onCompleted = onCompleted
        )
    }
}
