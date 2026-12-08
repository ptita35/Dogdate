package com.example.location

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Utilitaire pour interagir avec l'application Google Maps et ses services de navigation
 */
object GoogleMapsHelper {

    /**
     * Ouvre l'itinéraire Google Maps direct vers un maître ou un parc de balade
     */
    fun openNavigation(
        context: Context,
        latitude: Double,
        longitude: Double,
        label: String = "Lieu de rencontre canin"
    ) {
        try {
            // 1. Tente avec le schéma natif Google Navigation
            val navUri = Uri.parse("google.navigation:q=$latitude,$longitude")
            val navIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
                setPackage("com.google.android.apps.maps")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(navIntent)
        } catch (e: Exception) {
            // 2. Fallback universel vers le schéma web Google Maps Directions
            try {
                val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude")
                val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(webIntent)
            } catch (e2: Exception) {
                Toast.makeText(context, "Impossible d'ouvrir Google Maps pour : $label", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Ouvre la carte Google Maps centrée sur les coordonnées spécifiées
     */
    fun openAreaMap(
        context: Context,
        latitude: Double,
        longitude: Double,
        query: String = "parc canin à proximité"
    ) {
        try {
            val geoUri = Uri.parse("geo:$latitude,$longitude?q=${Uri.encode(query)}")
            val intent = Intent(Intent.ACTION_VIEW, geoUri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}")
                val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(webIntent)
            } catch (e2: Exception) {
                Toast.makeText(context, "Impossible d'ouvrir Google Maps", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
