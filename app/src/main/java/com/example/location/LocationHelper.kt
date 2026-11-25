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

    // Coordonnées par défaut : Centre de Rennes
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
            Log.w(TAG, "Location permission not granted, fallback to Rennes default coordinates")
            onLocationReceived(DEFAULT_RENNES_LAT, DEFAULT_RENNES_LON)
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
                            Log.w(TAG, "No location fix, using default Rennes coordinates")
                            onLocationReceived(DEFAULT_RENNES_LAT, DEFAULT_RENNES_LON)
                        }
                    }.addOnFailureListener {
                        onLocationReceived(DEFAULT_RENNES_LAT, DEFAULT_RENNES_LON)
                    }
                }
            }.addOnFailureListener { e ->
                Log.e(TAG, "Failed to get current location from Play Services", e)
                onLocationReceived(DEFAULT_RENNES_LAT, DEFAULT_RENNES_LON)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception accessing fusedLocationClient", e)
            onLocationReceived(DEFAULT_RENNES_LAT, DEFAULT_RENNES_LON)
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
     * Retourne ou extrapole des coordonnées géographiques réelles dans Rennes pour un profil
     */
    fun getProfileCoordinates(latitude: Double, longitude: Double, profileId: String): Pair<Double, Double> {
        if (latitude != 0.0 && longitude != 0.0 && !(latitude == DEFAULT_RENNES_LAT && longitude == DEFAULT_RENNES_LON)) {
            return latitude to longitude
        }
        val sectors = listOf(
            48.1147 to -1.6700, // Parc du Thabor
            48.1250 to -1.6730, // Prairies Saint-Martin
            48.1360 to -1.6440, // Gayeulles
            48.1110 to -1.6470, // Plaine de Baud
            48.1140 to -1.6810, // Sainte-Anne / Hoche
            48.1090 to -1.6910, // Mail François Mitterrand
            48.0900 to -1.6850, // Bréquigny
            48.1180 to -1.6030, // Cesson-Sévigné
            48.0850 to -1.6600, // Poterie
            48.1290 to -1.6920  // Beauregard
        )
        val hash = kotlin.math.abs(profileId.hashCode())
        val base = sectors[hash % sectors.size]
        val jitterLat = ((hash % 80) - 40) * 0.00015
        val jitterLon = (((hash / 10) % 80) - 40) * 0.00015
        return (base.first + jitterLat) to (base.second + jitterLon)
    }
}
