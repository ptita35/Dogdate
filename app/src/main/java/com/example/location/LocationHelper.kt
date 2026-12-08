package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

object LocationHelper {

    private const val TAG = "LocationHelper"

    // Coordonnées par défaut : Centre géographique de la France
    const val DEFAULT_FRANCE_LAT = 46.6034
    const val DEFAULT_FRANCE_LON = 1.8883

    // Alias historiques conservés pour compatibilité ascendante
    const val DEFAULT_RENNES_LAT = 48.1173
    const val DEFAULT_RENNES_LON = -1.6778

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    /**
     * Récupère la position géographique réelle de l'utilisateur via Google Play Location Services
     */
    @SuppressLint("MissingPermission")
    fun requestUserLocation(
        context: Context,
        onLocationReceived: (latitude: Double, longitude: Double) -> Unit
    ) {
        if (!hasLocationPermission(context)) {
            Log.w(TAG, "Location permission not granted, fallback to France default coordinates")
            onLocationReceived(DEFAULT_FRANCE_LAT, DEFAULT_FRANCE_LON)
            return
        }

        try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            val cancellationTokenSource = CancellationTokenSource()

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                cancellationTokenSource.token
            ).addOnSuccessListener { location: Location? ->
                if (location != null) {
                    Log.d(TAG, "Location received from Play Services: ${location.latitude}, ${location.longitude}")
                    onLocationReceived(location.latitude, location.longitude)
                } else {
                    fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc: Location? ->
                        if (lastLoc != null) {
                            Log.d(TAG, "LastLocation received: ${lastLoc.latitude}, ${lastLoc.longitude}")
                            onLocationReceived(lastLoc.latitude, lastLoc.longitude)
                        } else {
                            Log.w(TAG, "No location fix, using default France coordinates")
                            onLocationReceived(DEFAULT_FRANCE_LAT, DEFAULT_FRANCE_LON)
                        }
                    }.addOnFailureListener {
                        onLocationReceived(DEFAULT_FRANCE_LAT, DEFAULT_FRANCE_LON)
                    }
                }
            }.addOnFailureListener { e ->
                Log.e(TAG, "Failed to get current location from Play Services", e)
                onLocationReceived(DEFAULT_FRANCE_LAT, DEFAULT_FRANCE_LON)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception accessing fusedLocationClient", e)
            onLocationReceived(DEFAULT_FRANCE_LAT, DEFAULT_FRANCE_LON)
        }
    }

    /**
     * Calcule la distance réelle en kilomètres entre deux points GPS
     */
    fun calculateDistanceKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        val meters = results[0]
        return (Math.round((meters / 1000.0) * 10.0) / 10.0).coerceAtLeast(0.1)
    }

    /**
     * Retourne les coordonnées GPS du profil partout en France (ou extrapole si absentes)
     */
    fun getProfileCoordinates(latitude: Double, longitude: Double, profileId: String): Pair<Double, Double> {
        if (latitude != 0.0 && longitude != 0.0) {
            return latitude to longitude
        }
        val sectors = listOf(
            48.8566 to 2.3522,  // Paris
            45.7640 to 4.8357,  // Lyon
            43.2965 to 5.3698,  // Marseille
            43.6047 to 1.4442,  // Toulouse
            44.8378 to -0.5792, // Bordeaux
            47.2184 to -1.5536, // Nantes
            50.6292 to 3.0573,  // Lille
            48.5734 to 7.7521,  // Strasbourg
            43.7102 to 7.2620,  // Nice
            48.1147 to -1.6700  // Rennes
        )
        val hash = kotlin.math.abs(profileId.hashCode())
        val base = sectors[hash % sectors.size]
        val jitterLat = ((hash % 80) - 40) * 0.00015
        val jitterLon = (((hash / 10) % 80) - 40) * 0.00015
        return (base.first + jitterLat) to (base.second + jitterLon)
    }
}
