package com.example.data

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

sealed class GitHubSignInResult {
    data class Success(val user: FirebaseUser, val githubUsername: String?) : GitHubSignInResult()
    data class Error(val message: String) : GitHubSignInResult()
    data object Cancelled : GitHubSignInResult()
}

object GoogleAuthHelper {
    private const val TAG = "GoogleAuthHelper"

    suspend fun signInWithGoogle(context: Context): FirebaseUser? {
        val credentialManager = CredentialManager.create(context)
        val serverClientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (e: Exception) {
            Log.e(TAG, "Cannot resolve default_web_client_id", e)
            ""
        }

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(serverClientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val result: GetCredentialResponse = credentialManager.getCredential(
                context = context,
                request = request
            )
            val credential = result.credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken
                val authCredential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = FirebaseAuth.getInstance().signInWithCredential(authCredential).await()
                authResult.user
            } else {
                Log.w(TAG, "Unexpected credential type received: ${credential::class.java.name}")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed or cancelled", e)
            null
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
            Log.e(TAG, "GitHub Sign-In failed", e)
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
}
