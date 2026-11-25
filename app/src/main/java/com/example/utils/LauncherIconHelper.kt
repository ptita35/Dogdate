package com.example.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log

/**
 * Synchronise le logo choisi dans DogDate avec l'icône officielle du lanceur (menu du téléphone)
 * via les <activity-alias> déclarés dans AndroidManifest.xml.
 */
object LauncherIconHelper {

    private const val TAG = "LauncherIconHelper"

    private val aliasMap: Map<String, String> = mapOf(
        "crest_dating" to "com.example.MainActivityCrestDating",
        "duo_heart" to "com.example.MainActivityDuoHeart",
        "playful_dog" to "com.example.MainActivityPlayfulDog",
        "walk_sunset" to "com.example.MainActivityWalkSunset",
        "geom_heart" to "com.example.MainActivityGeomHeart",
        "paw_highfive" to "com.example.MainActivityPawHighfive",
        "frenchie_heart" to "com.example.MainActivityFrenchieHeart"
    )

    fun getAliasClassName(logoId: String): String =
        aliasMap[logoId] ?: aliasMap.getValue("crest_dating")

    fun applyLauncherIcon(context: Context, logoId: String): Boolean {
        return try {
            val pm = context.packageManager
            val packageName = context.packageName
            val targetAlias = getAliasClassName(logoId)
            val targetComponent = ComponentName(packageName, targetAlias)

            // Active d'abord le nouvel alias pour éviter toute disparition de l'icône
            val currentTargetState = pm.getComponentEnabledSetting(targetComponent)
            if (currentTargetState != PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                pm.setComponentEnabledSetting(
                    targetComponent,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP
                )
            }

            // Désactive les autres alias si nécessaire
            aliasMap.values.filter { it != targetAlias }.forEach { otherAlias ->
                val otherComponent = ComponentName(packageName, otherAlias)
                val state = pm.getComponentEnabledSetting(otherComponent)
                val isCurrentlyEnabled = state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
                    (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT &&
                        otherAlias == "com.example.MainActivityCrestDating")
                if (isCurrentlyEnabled || state != PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
                    pm.setComponentEnabledSetting(
                        otherComponent,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }
            true
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors du changement d'icône du lanceur pour $logoId", e)
            false
        }
    }
}
