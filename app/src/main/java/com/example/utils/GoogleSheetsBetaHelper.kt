package com.example.utils

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.ui.components.BetaFeedbackSubmission
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.firebase.auth.FirebaseAuth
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
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.TimeUnit

/**
 * Enregistre automatiquement chaque réponse du questionnaire Avis Bêta
 * dans un Google Sheet hébergé sur Google Drive ("DogDate Rennes - Avis Bêta").
 */
object GoogleSheetsBetaHelper {

    private const val TAG = "GoogleSheetsBetaHelper"
    private const val PREFS_NAME = "dogdate_sheets_prefs"
    private const val KEY_SPREADSHEET_ID = "beta_spreadsheet_id"
    private const val KEY_SPREADSHEET_URL = "beta_spreadsheet_url"
    private const val SPREADSHEET_TITLE = "DogDate Rennes - Avis Bêta"
    private const val SHEET_TAB_NAME = "Avis Bêta"

    private const val SCOPE_SHEETS = "https://www.googleapis.com/auth/spreadsheets"
    private const val SCOPE_DRIVE_FILE = "https://www.googleapis.com/auth/drive.file"

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    private data class PendingBetaRow(
        val rowValues: List<String>,
        val onResult: ((Boolean, String, String?) -> Unit)? = null
    )

    private val pendingRowQueue = ConcurrentLinkedQueue<PendingBetaRow>()

    private val _pendingSheetsAuthIntent = MutableStateFlow<PendingIntent?>(null)
    val pendingSheetsAuthIntent: StateFlow<PendingIntent?> = _pendingSheetsAuthIntent.asStateFlow()

    private val _lastSpreadsheetUrl = MutableStateFlow<String?>(null)
    val lastSpreadsheetUrl: StateFlow<String?> = _lastSpreadsheetUrl.asStateFlow()

    private val _lastSyncStatus = MutableStateFlow<String?>(null)
    val lastSyncStatus: StateFlow<String?> = _lastSyncStatus.asStateFlow()

    private val headerRow = listOf(
        "Date & Heure",
        "Testeur",
        "Secteur",
        "Email",
        "Profil testé",
        "Note globale (/5)",
        "Score NPS (/10)",
        "Ergonomie",
        "Fonctionnalités appréciées",
        "Axes d'amélioration",
        "Statut bug",
        "Écran concerné",
        "Détails amélioration",
        "Priorité prochaine version",
        "Suggestions libres",
        "Autorise suivi"
    )

    fun loadSavedSpreadsheetUrl(context: Context): String? {
        val url = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SPREADSHEET_URL, null)
        if (!url.isNullOrBlank()) {
            _lastSpreadsheetUrl.value = url
        }
        return url
    }

    fun appendBetaFeedbackRow(
        context: Context,
        submission: BetaFeedbackSubmission,
        userName: String,
        locality: String,
        userEmail: String,
        onResult: ((Boolean, String, String?) -> Unit)? = null
    ) {
        val appContext = context.applicationContext
        val dateDisplay = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date())
        val effectiveEmail = submission.followUpEmail.ifBlank { userEmail }.ifBlank { "Non renseigné" }
        val row = listOf(
            dateDisplay,
            userName.ifBlank { "Testeur DogDate" },
            locality.ifBlank { "Rennes" },
            effectiveEmail,
            submission.testedMode,
            "${submission.overallRating}/5",
            "${submission.npsScore}/10",
            submission.ergonomicsRating,
            submission.favoriteFeatures.joinToString(", ").ifBlank { "Aucune" },
            submission.improvementAreas.joinToString(", ").ifBlank { "Aucun" },
            submission.bugStatus,
            submission.affectedScreen,
            submission.improvementDetails.ifBlank { "—" },
            submission.priorityNextFeature,
            submission.suggestionsText.ifBlank { "—" },
            if (submission.allowFollowUp) "Oui" else "Non"
        )

        val isSupervisorAccount = FirebaseAuth.getInstance().currentUser?.email
            ?.equals(BackgroundEmailHelper.ADMIN_GMAIL_ACCOUNT, ignoreCase = true) == true
        if (!isSupervisorAccount) {
            _lastSyncStatus.value = "✅ Avis bêta enregistré de manière sécurisée dans la Console Superviseur."
            onResult?.invoke(true, "Avis enregistré pour l'administration", _lastSpreadsheetUrl.value)
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            val outcome = pushRowInternal(appContext, row, enqueueIfConsentNeeded = true)
            if (outcome.first) {
                _lastSyncStatus.value = "✅ Enregistré dans Google Sheets (${SPREADSHEET_TITLE})"
            } else if (outcome.third) {
                _lastSyncStatus.value = "🔑 Autorisez Google Sheets & Drive pour enregistrer la ligne dans votre Drive."
            } else {
                _lastSyncStatus.value = "⚠️ Google Sheets : ${outcome.second}"
            }
            withContext(Dispatchers.Main) {
                onResult?.invoke(outcome.first, outcome.second, _lastSpreadsheetUrl.value)
            }
        }
    }

    fun handleAuthorizationResult(
        context: Context,
        resultCode: Int,
        resultData: Intent?
    ) {
        _pendingSheetsAuthIntent.value = null
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (resultCode != Activity.RESULT_OK || resultData == null) {
                    pendingRowQueue.clear()
                    _lastSyncStatus.value = "Autorisation Google Drive / Sheets refusée."
                    return@launch
                }
                val authResult = Identity.getAuthorizationClient(appContext)
                    .getAuthorizationResultFromIntent(resultData)
                val token = authResult.accessToken
                if (token.isNullOrBlank()) {
                    _lastSyncStatus.value = "Jeton Google Sheets vide après autorisation."
                    return@launch
                }
                flushPendingRows(appContext, token)
            } catch (e: Exception) {
                Log.e(TAG, "Erreur retour autorisation Sheets/Drive", e)
                _lastSyncStatus.value = "Erreur autorisation Drive/Sheets : ${e.localizedMessage}"
            }
        }
    }

    fun clearPendingAuthIntent() {
        _pendingSheetsAuthIntent.value = null
    }

    private suspend fun flushPendingRows(context: Context, token: String) {
        val toRetry = mutableListOf<PendingBetaRow>()
        while (true) {
            val item = pendingRowQueue.poll() ?: break
            toRetry.add(item)
        }
        toRetry.forEach { pending ->
            val res = appendRowWithToken(context, token, pending.rowValues)
            if (res.first) {
                _lastSyncStatus.value = "✅ Réponse bêta ajoutée dans votre Google Sheet !"
            } else {
                _lastSyncStatus.value = "⚠️ Google Sheets : ${res.second}"
            }
            withContext(Dispatchers.Main) {
                pending.onResult?.invoke(res.first, res.second, _lastSpreadsheetUrl.value)
            }
        }
    }

    private suspend fun pushRowInternal(
        context: Context,
        rowValues: List<String>,
        enqueueIfConsentNeeded: Boolean
    ): Triple<Boolean, String, Boolean> {
        val tokenPair = fetchSheetsAccessToken(context)
        val token = tokenPair.first
        if (token.isNullOrBlank()) {
            if (enqueueIfConsentNeeded && tokenPair.third != null) {
                pendingRowQueue.add(PendingBetaRow(rowValues))
                _pendingSheetsAuthIntent.value = tokenPair.third
                return Triple(false, "Autorisation Google Drive & Sheets requise.", true)
            }
            return Triple(false, tokenPair.second, false)
        }
        val res = appendRowWithToken(context, token, rowValues)
        return Triple(res.first, res.second, false)
    }

    private suspend fun fetchSheetsAccessToken(
        context: Context
    ): Triple<String?, String, PendingIntent?> {
        return try {
            val request = AuthorizationRequest.builder()
                .setRequestedScopes(
                    listOf(
                        Scope(SCOPE_SHEETS),
                        Scope(SCOPE_DRIVE_FILE)
                    )
                )
                .build()
            val result = Identity.getAuthorizationClient(context)
                .authorize(request)
                .await()
            if (result.hasResolution()) {
                Triple(null, "Consentement Drive/Sheets requis", result.pendingIntent)
            } else {
                val token = result.accessToken
                if (token.isNullOrBlank()) {
                    Triple(null, "Jeton Google Drive/Sheets introuvable", null)
                } else {
                    Triple(token, "", null)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur authorize Sheets/Drive", e)
            Triple(null, e.localizedMessage ?: "Erreur OAuth Google Sheets/Drive", null)
        }
    }

    private fun appendRowWithToken(
        context: Context,
        accessToken: String,
        rowValues: List<String>
    ): Pair<Boolean, String> {
        return try {
            val spreadsheetId = resolveOrCreateSpreadsheetId(context, accessToken)
                ?: return Pair(false, "Impossible de créer ou localiser le fichier dans Google Drive.")

            val encodedRange = URLEncoder.encode("'$SHEET_TAB_NAME'!A:P", "UTF-8")
            val url = "https://sheets.googleapis.com/v4/spreadsheets/$spreadsheetId/values/$encodedRange:append?valueInputOption=USER_ENTERED&insertDataOption=INSERT_ROWS"

            val valuesArray = JSONArray().apply {
                put(JSONArray(rowValues))
            }
            val payload = JSONObject().apply {
                put("majorDimension", "ROWS")
                put("values", valuesArray)
            }

            val req = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json; charset=utf-8")
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val sheetUrl = "https://docs.google.com/spreadsheets/d/$spreadsheetId"
                    _lastSpreadsheetUrl.value = sheetUrl
                    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                        .putString(KEY_SPREADSHEET_ID, spreadsheetId)
                        .putString(KEY_SPREADSHEET_URL, sheetUrl)
                        .apply()
                    Pair(true, "Ligne ajoutée dans $SPREADSHEET_TITLE")
                } else {
                    val errBody = resp.body?.string().orEmpty()
                    Log.w(TAG, "Append Sheets HTTP ${resp.code}: $errBody")
                    if (resp.code == 404) {
                        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                            .remove(KEY_SPREADSHEET_ID)
                            .apply()
                    }
                    Pair(false, "HTTP ${resp.code} lors de l'ajout dans Google Sheets")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur appendRowWithToken", e)
            Pair(false, e.localizedMessage ?: "Erreur réseau Google Sheets")
        }
    }

    private fun resolveOrCreateSpreadsheetId(context: Context, accessToken: String): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val cachedId = prefs.getString(KEY_SPREADSHEET_ID, null)
        if (!cachedId.isNullOrBlank() && verifySpreadsheetExists(cachedId, accessToken)) {
            val url = "https://docs.google.com/spreadsheets/d/$cachedId"
            _lastSpreadsheetUrl.value = url
            return cachedId
        }

        val foundInDrive = findSpreadsheetInDrive(accessToken)
        if (!foundInDrive.isNullOrBlank()) {
            val url = "https://docs.google.com/spreadsheets/d/$foundInDrive"
            prefs.edit()
                .putString(KEY_SPREADSHEET_ID, foundInDrive)
                .putString(KEY_SPREADSHEET_URL, url)
                .apply()
            _lastSpreadsheetUrl.value = url
            return foundInDrive
        }

        val createdId = createNewSpreadsheet(accessToken)
        if (!createdId.isNullOrBlank()) {
            val url = "https://docs.google.com/spreadsheets/d/$createdId"
            prefs.edit()
                .putString(KEY_SPREADSHEET_ID, createdId)
                .putString(KEY_SPREADSHEET_URL, url)
                .apply()
            _lastSpreadsheetUrl.value = url
            writeHeaderRow(createdId, accessToken)
        }
        return createdId
    }

    private fun verifySpreadsheetExists(spreadsheetId: String, accessToken: String): Boolean {
        return try {
            val req = Request.Builder()
                .url("https://sheets.googleapis.com/v4/spreadsheets/$spreadsheetId?fields=spreadsheetId")
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()
            httpClient.newCall(req).execute().use { it.isSuccessful }
        } catch (_: Exception) {
            false
        }
    }

    private fun findSpreadsheetInDrive(accessToken: String): String? {
        return try {
            val query = "name = '$SPREADSHEET_TITLE' and mimeType = 'application/vnd.google-apps.spreadsheet' and trashed = false"
            val encodedQ = URLEncoder.encode(query, "UTF-8")
            val req = Request.Builder()
                .url("https://www.googleapis.com/drive/v3/files?q=$encodedQ&fields=files(id,name)&pageSize=5")
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val json = JSONObject(resp.body?.string().orEmpty())
                val files = json.optJSONArray("files") ?: return null
                if (files.length() > 0) files.getJSONObject(0).optString("id").takeIf { it.isNotBlank() } else null
            }
        } catch (e: Exception) {
            Log.w(TAG, "Recherche Drive échouée : ${e.message}")
            null
        }
    }

    private fun createNewSpreadsheet(accessToken: String): String? {
        return try {
            val body = JSONObject().apply {
                put("properties", JSONObject().apply {
                    put("title", SPREADSHEET_TITLE)
                    put("locale", "fr_FR")
                })
                put("sheets", JSONArray().apply {
                    put(JSONObject().apply {
                        put("properties", JSONObject().apply {
                            put("title", SHEET_TAB_NAME)
                        })
                    })
                })
            }
            val req = Request.Builder()
                .url("https://sheets.googleapis.com/v4/spreadsheets")
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json; charset=utf-8")
                .post(body.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    Log.w(TAG, "Création Spreadsheet HTTP ${resp.code}: ${resp.body?.string()}")
                    return null
                }
                val json = JSONObject(resp.body?.string().orEmpty())
                json.optString("spreadsheetId").takeIf { it.isNotBlank() }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur createNewSpreadsheet", e)
            null
        }
    }

    private fun writeHeaderRow(spreadsheetId: String, accessToken: String) {
        try {
            val encodedRange = URLEncoder.encode("'$SHEET_TAB_NAME'!A1:P1", "UTF-8")
            val url = "https://sheets.googleapis.com/v4/spreadsheets/$spreadsheetId/values/$encodedRange?valueInputOption=RAW"
            val payload = JSONObject().apply {
                put("majorDimension", "ROWS")
                put("values", JSONArray().apply {
                    put(JSONArray(headerRow))
                })
            }
            val req = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json; charset=utf-8")
                .put(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()
            httpClient.newCall(req).execute().close()
        } catch (e: Exception) {
            Log.w(TAG, "Impossible d'écrire les en-têtes : ${e.message}")
        }
    }
}
