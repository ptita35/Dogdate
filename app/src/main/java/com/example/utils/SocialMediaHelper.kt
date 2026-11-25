package com.example.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Utilitaire pour ouvrir et formater les réseaux sociaux des maîtres et chiens de Rennes
 */
object SocialMediaHelper {

    fun formatHandle(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isBlank()) return ""
        return if (trimmed.startsWith("@")) trimmed else "@$trimmed"
    }

    fun openInstagram(context: Context, handleOrUrl: String) {
        val trimmed = handleOrUrl.trim()
        if (trimmed.isBlank()) return

        val cleanHandle = trimmed
            .removePrefix("https://instagram.com/")
            .removePrefix("https://www.instagram.com/")
            .removePrefix("http://instagram.com/")
            .removePrefix("http://www.instagram.com/")
            .removePrefix("@")
            .trim('/')

        val url = "https://www.instagram.com/$cleanHandle"
        openUri(context, url, "Instagram")
    }

    fun openTikTok(context: Context, handleOrUrl: String) {
        val trimmed = handleOrUrl.trim()
        if (trimmed.isBlank()) return

        val cleanHandle = trimmed
            .removePrefix("https://tiktok.com/@")
            .removePrefix("https://www.tiktok.com/@")
            .removePrefix("http://tiktok.com/@")
            .removePrefix("http://www.tiktok.com/@")
            .removePrefix("@")
            .trim('/')

        val url = "https://www.tiktok.com/@$cleanHandle"
        openUri(context, url, "TikTok")
    }

    fun openFacebook(context: Context, urlOrUser: String) {
        val trimmed = urlOrUser.trim()
        if (trimmed.isBlank()) return

        val candidate = if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
            val upgraded = trimmed.replaceFirst(Regex("^http://", RegexOption.IGNORE_CASE), "https://")
            val parsedHost = Uri.parse(upgraded).host?.lowercase().orEmpty()
            val allowedHosts = setOf("facebook.com", "www.facebook.com", "m.facebook.com", "fb.com", "www.fb.com")
            if (parsedHost in allowedHosts) upgraded else return
        } else {
            val cleanUser = trimmed.removePrefix("@").trim('/').replace(Regex("[^A-Za-z0-9._-]"), "")
            if (cleanUser.isBlank()) return
            "https://www.facebook.com/$cleanUser"
        }
        openUri(context, candidate, "Facebook")
    }

    private fun openUri(context: Context, url: String, platformName: String) {
        val uri = Uri.parse(url)
        if (!uri.scheme.equals("https", ignoreCase = true)) {
            return
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Impossible d'ouvrir $platformName", Toast.LENGTH_SHORT).show()
        }
    }
}
