package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed class GoogleSignInResult {
    data class Success(val user: FirebaseUser) : GoogleSignInResult()
    data object Cancelled : GoogleSignInResult()
    data class NoCredential(val message: String) : GoogleSignInResult()
    data class Error(val message: String) : GoogleSignInResult()
}

sealed class GitHubSignInResult {
    data class Success(val user: FirebaseUser, val githubUsername: String?) : GitHubSignInResult()
    data class Error(val message: String) : GitHubSignInResult()
    data object Cancelled : GitHubSignInResult()
}

sealed class PendingOAuthResult {
    data class GoogleSuccess(val user: FirebaseUser) : PendingOAuthResult()
    data class GitHubSuccess(val user: FirebaseUser, val githubUsername: String?) : PendingOAuthResult()
    data class Error(val message: String) : PendingOAuthResult()
    data object Cancelled : PendingOAuthResult()
}

object GoogleAuthHelper {
    private const val TAG = "GoogleAuthHelper"

    private tailrec fun Context.unwrapActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.unwrapActivity()
        else -> null
    }

    suspend fun signInWithGoogle(context: Context): GoogleSignInResult {
        val credentialManager = CredentialManager.create(context)
        val serverClientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (e: Exception) {
            Log.w(TAG, "Cannot resolve default_web_client_id: ${e.message}", e)
            ""
        }

        if (serverClientId.isBlank()) {
            return GoogleSignInResult.Error(
                "Configuration Google Sign-In manquante (default_web_client_id introuvable)."
            )
        }

        val activity = context.unwrapActivity()
        val credentialContext: Context = activity ?: context

        val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(
            serverClientId = serverClientId
        ).build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()

        return try {
            val result: GetCredentialResponse = credentialManager.getCredential(
                context = credentialContext,
                request = request
            )
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken
                val authCredential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = FirebaseAuth.getInstance().signInWithCredential(authCredential).await()
                val user = authResult.user
                if (user != null) {
                    GoogleSignInResult.Success(user)
                } else {
                    GoogleSignInResult.Error("Impossible de récupérer votre compte Google.")
                }
            } else {
                Log.w(TAG, "Unexpected credential type received: ${credential::class.java.name}")
                GoogleSignInResult.Error("Type d'identifiant Google inattendu.")
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            GoogleSignInResult.Cancelled
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google credentials available via CredentialManager: ${e.message}")
            signInWithGoogleOAuthFallback(activity)
        } catch (e: GetCredentialException) {
            Log.w(TAG, "CredentialManager Google Sign-In failed (${e.type}): ${e.message}", e)
            if (e.message?.contains("No credentials", ignoreCase = true) == true) {
                signInWithGoogleOAuthFallback(activity)
            } else {
                GoogleSignInResult.Error(
                    e.localizedMessage ?: "La connexion Google a échoué. Réessayez ou utilisez l'e-mail."
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Google Sign-In failed: ${e.message}", e)
            GoogleSignInResult.Error(
                e.localizedMessage ?: "La connexion Google a échoué. Réessayez ou utilisez l'e-mail."
            )
        }
    }

    private suspend fun signInWithGoogleOAuthFallback(activity: Activity?): GoogleSignInResult {
        val noAccountMessage =
            "Aucun compte Google disponible sur cet appareil. Ajoutez un compte Google dans les paramètres Android ou connectez-vous par e-mail / GitHub ci-dessous."
        if (activity == null) {
            return GoogleSignInResult.NoCredential(noAccountMessage)
        }
        val auth = FirebaseAuth.getInstance()
        return try {
            val pendingTask = auth.pendingAuthResult
            val authResult = if (pendingTask != null) {
                pendingTask.await()
            } else {
                val provider = OAuthProvider.newBuilder("google.com")
                    .setScopes(listOf("email", "profile"))
                    .build()
                auth.startActivityForSignInWithProvider(activity, provider).await()
            }
            val user = authResult.user
            if (user != null) {
                GoogleSignInResult.Success(user)
            } else {
                GoogleSignInResult.NoCredential(noAccountMessage)
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (fallbackEx: Exception) {
            val msg = fallbackEx.message.orEmpty()
            if (msg.contains("canceled", ignoreCase = true) ||
                msg.contains("cancelled", ignoreCase = true) ||
                msg.contains("WEB_CONTEXT_CANCELED", ignoreCase = true)
            ) {
                Log.w(TAG, "Google OAuth web fallback cancelled: $msg")
                GoogleSignInResult.Cancelled
            } else {
                Log.w(TAG, "Google OAuth web fallback unavailable: $msg")
                GoogleSignInResult.NoCredential(noAccountMessage)
            }
        }
    }

    suspend fun checkPendingOAuthSignIn(): PendingOAuthResult? {
        val pendingTask = FirebaseAuth.getInstance().pendingAuthResult ?: return null
        return try {
            val authResult = pendingTask.await()
            val user = authResult.user
                ?: return PendingOAuthResult.Error("Impossible de récupérer votre compte après connexion.")
            val providerId = authResult.additionalUserInfo?.providerId ?: authResult.credential?.provider
            if (providerId == "google.com") {
                PendingOAuthResult.GoogleSuccess(user)
            } else {
                val githubLogin = authResult.additionalUserInfo?.profile?.get("login") as? String
                PendingOAuthResult.GitHubSuccess(user = user, githubUsername = githubLogin)
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            when (val mapped = mapGitHubAuthException(e)) {
                is GitHubSignInResult.Cancelled -> PendingOAuthResult.Cancelled
                is GitHubSignInResult.Error -> PendingOAuthResult.Error(mapped.message)
                is GitHubSignInResult.Success -> PendingOAuthResult.GitHubSuccess(mapped.user, mapped.githubUsername)
            }
        }
    }

    suspend fun checkPendingGitHubSignIn(): GitHubSignInResult? {
        val pendingTask = FirebaseAuth.getInstance().pendingAuthResult ?: return null
        return try {
            val authResult = pendingTask.await()
            extractGitHubResult(authResult)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            mapGitHubAuthException(e)
        }
    }

    suspend fun signInWithGitHub(activity: Activity): GitHubSignInResult {
        val auth = FirebaseAuth.getInstance()
        return try {
            val pendingTask = auth.pendingAuthResult
            val authResult = if (pendingTask != null) {
                pendingTask.await()
            } else {
                val provider = OAuthProvider.newBuilder("github.com")
                    .setScopes(listOf("user:email", "read:user"))
                    .addCustomParameter("allow_signup", "true")
                    .build()
                auth.startActivityForSignInWithProvider(activity, provider).await()
            }
            extractGitHubResult(authResult)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "GitHub Sign-In failed: ${e.message}", e)
            mapGitHubAuthException(e)
        }
    }

    private fun extractGitHubResult(authResult: AuthResult): GitHubSignInResult {
        val user = authResult.user
        return if (user != null) {
            val githubLogin = authResult.additionalUserInfo?.profile?.get("login") as? String
            GitHubSignInResult.Success(user = user, githubUsername = githubLogin)
        } else {
            GitHubSignInResult.Error("Impossible de récupérer votre profil GitHub.")
        }
    }

    private fun mapGitHubAuthException(e: Exception): GitHubSignInResult {
        if (e is FirebaseAuthUserCollisionException) {
            return GitHubSignInResult.Error(
                "Cette adresse e-mail est déjà utilisée avec une autre méthode (Google ou e-mail/mot de passe). Connectez-vous avec cette méthode."
            )
        }
        val msg = e.message.orEmpty()
        if (msg.contains("canceled", ignoreCase = true) ||
            msg.contains("cancelled", ignoreCase = true) ||
            msg.contains("WEB_CONTEXT_CANCELED", ignoreCase = true)
        ) {
            return GitHubSignInResult.Cancelled
        }
        if (msg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
            msg.contains("not enabled", ignoreCase = true)
        ) {
            return GitHubSignInResult.Error(
                "La connexion GitHub doit d'abord être activée dans les paramètres d'authentification du projet."
            )
        }
        return GitHubSignInResult.Error(
            e.localizedMessage ?: "Erreur lors de la connexion avec GitHub."
        )
    }

    fun getCurrentUser(): FirebaseUser? {
        return FirebaseAuth.getInstance().currentUser
    }

    fun signOut() {
        FirebaseAuth.getInstance().signOut()
    }

    suspend fun signOutWithCredentialClear(context: Context) {
        withContext(NonCancellable) {
            try {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                FirebaseAuth.getInstance().signOut()
            }
        }
    }
}
