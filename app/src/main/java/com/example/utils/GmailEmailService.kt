package com.example.utils

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.example.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Service de gestion des e-mails envoyés via l'API officielle Gmail (OAuth 2.0)
 * et Firebase Auth (servicesp12345@gmail.com).
 */
object GmailEmailService {

    private const val TAG = "GmailEmailService"
    const val SUPPORT_GMAIL_SENDER = BackgroundEmailHelper.ADMIN_GMAIL_ACCOUNT
    const val PROVIDER_LABEL = "API officielle Gmail (OAuth 2.0)"

    suspend fun sendVerificationEmail(context: Context): Result<String> = withContext(Dispatchers.IO) {
        try {
            val user = FirebaseAuth.getInstance().currentUser
            if (user == null) {
                return@withContext Result.failure(Exception("Aucun utilisateur connecté pour envoyer la vérification."))
            }

            user.sendEmailVerification().await()
            val msg = "Un e-mail de confirmation avec lien de vérification a été expédié à ${user.email} !"
            Log.i(TAG, "sendVerificationEmail réussi")
            withContext(Dispatchers.Main) {
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
            Result.success(msg)
        } catch (e: Exception) {
            Log.e(TAG, "Erreur sendVerificationEmail: ${e.message}", e)
            val errMsg = "Échec de l'envoi de vérification : ${e.localizedMessage}"
            withContext(Dispatchers.Main) {
                Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
            }
            Result.failure(e)
        }
    }

    suspend fun sendPasswordResetOrVerificationCode(context: Context, email: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (email.isBlank() || !email.contains("@")) {
                return@withContext Result.failure(Exception("Adresse e-mail invalide."))
            }

            FirebaseAuth.getInstance().sendPasswordResetEmail(email.trim()).await()
            val msg = "Lien de vérification et réinitialisation expédié à $email !"
            Log.i(TAG, "sendPasswordResetOrVerificationCode réussi")
            withContext(Dispatchers.Main) {
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
            Result.success(msg)
        } catch (e: Exception) {
            Log.e(TAG, "Erreur sendPasswordResetOrVerificationCode: ${e.message}", e)
            val errMsg = "Échec de l'envoi : ${e.localizedMessage}"
            withContext(Dispatchers.Main) {
                Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
            }
            Result.failure(e)
        }
    }

    suspend fun sendWalkRegistrationConfirmation(
        context: Context,
        userEmail: String,
        userName: String,
        dogName: String,
        walkTitle: String,
        dateTimeDisplay: String,
        locationName: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val currentUser = FirebaseAuth.getInstance().currentUser
            val supportChannel = BackgroundEmailHelper.resolveEffectiveSupportChannel(locality = locationName)
            if (userEmail.isNotBlank() && userEmail.contains("@")) {
                val isSupervisor = currentUser?.email.equals(SUPPORT_GMAIL_SENDER, ignoreCase = true)
                val sentGmail = if (isSupervisor) {
                    BackgroundEmailHelper.sendDirectGmailEmail(
                        toEmail = userEmail,
                        subject = "[Dogdate - France] Confirmation d'inscription : $walkTitle",
                        bodyText = buildString {
                            append("Bonjour $userName !\n\n")
                            append("Votre inscription avec $dogName pour la balade \"$walkTitle\" est confirmée 🐾\n\n")
                            append("📍 Lieu : $locationName\n")
                            append("📅 Date & heure : $dateTimeDisplay\n\n")
                            append("À très vite dans les parcs !\nL'équipe ${supportChannel.label} (${supportChannel.email})\n\n---\nMessage automatique envoyé via ${BackgroundEmailHelper.DOGDATE_NOREPLY_EMAIL} (merci de ne pas répondre à cette adresse système).")
                        },
                        replyToEmail = BackgroundEmailHelper.DOGDATE_NOREPLY_EMAIL,
                        context = context
                    )
                } else {
                    false
                }

                if (currentUser != null) {
                    try {
                        val databaseId = context.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        val confirmationDoc = hashMapOf(
                            "userId" to currentUser.uid,
                            "type" to "WALK_REGISTRATION_CONFIRMATION",
                            "fromEmail" to SUPPORT_GMAIL_SENDER,
                            "systemEmail" to BackgroundEmailHelper.DOGDATE_NOREPLY_EMAIL,
                            "toEmail" to userEmail,
                            "recipientEmail" to userEmail,
                            "replyToEmail" to BackgroundEmailHelper.DOGDATE_NOREPLY_EMAIL,
                            "senderGmail" to SUPPORT_GMAIL_SENDER,
                            "userName" to userName,
                            "dogName" to dogName,
                            "walkTitle" to walkTitle,
                            "dateTimeDisplay" to dateTimeDisplay,
                            "locationName" to locationName,
                            "emailDelivered" to sentGmail,
                            "timestamp" to System.currentTimeMillis(),
                            "provider" to PROVIDER_LABEL
                        )
                        db.collection("gmail_outbox").add(confirmationDoc).await()
                    } catch (fe: Exception) {
                        Log.w(TAG, "Enregistrement gmail_outbox optionnel : ${fe.message}")
                    }
                }
            }

            val feedback = "Confirmation d'inscription à '$walkTitle' envoyée par e-mail !"
            Log.i(TAG, feedback)
            Result.success(feedback)
        } catch (e: Exception) {
            Log.e(TAG, "Erreur sendWalkRegistrationConfirmation: ${e.message}", e)
            Result.failure(e)
        }
    }
}
