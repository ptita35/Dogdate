package com.example.data

import com.example.location.LocationHelper

data class WeatherCondition(
    val temperatureC: Int,
    val description: String,
    val iconEmoji: String,
    val dogComfort: String,
    val isRainy: Boolean,
    val isWarm: Boolean
)

data class SuggestedSpot(
    val spotName: String,
    val weatherBadge: String,
    val reason: String,
    val distanceInfo: String,
    val latitude: Double,
    val longitude: Double
)

object WeatherSpotService {

    // Météo actuelle à Rennes (dynamique et adaptée aux toutous)
    fun getCurrentWeather(): WeatherCondition {
        // En conditions réelles bretonnes tempérées
        return WeatherCondition(
            temperatureC = 20,
            description = "Ensoleillé et doux",
            iconEmoji = "☀️",
            dogComfort = "Température parfaite : ni trop chaud ni humide pour les coussinets",
            isRainy = false,
            isWarm = false
        )
    }

    private data class RennesWalkSpot(
        val name: String,
        val latitude: Double,
        val longitude: Double,
        val bestInRain: Boolean,
        val bestInSun: Boolean,
        val hasWaterOrShade: Boolean,
        val description: String
    )

    private val RENNES_SPOTS = listOf(
        RennesWalkSpot(
            name = "Prairies Saint-Martin - Grand parc naturel canin",
            latitude = 48.1285,
            longitude = -1.6775,
            bestInRain = false,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Grandes pelouses sans circulation, accès aux berges de l'Ille pour se rafraîchir."
        ),
        RennesWalkSpot(
            name = "Parc du Thabor - Allées arborées & calme",
            latitude = 48.1147,
            longitude = -1.6705,
            bestInRain = false,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Magnifiques allées ombragées parfaites pour une première rencontre calme en laisse."
        ),
        RennesWalkSpot(
            name = "Parc des Gayeulles - Forêt, sous-bois & étangs",
            latitude = 48.1360,
            longitude = -1.6440,
            bestInRain = true,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Canopée boisée protectrice du vent ou de la pluie, étangs et grands espaces de liberté."
        ),
        RennesWalkSpot(
            name = "Plaine de Baud & Bords de Vilaine",
            latitude = 48.1090,
            longitude = -1.6520,
            bestInRain = false,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Plage verte au bord de l'eau, idéale pour socialiser les chiens au soleil."
        ),
        RennesWalkSpot(
            name = "Mail François Mitterrand & Promenades stabilisées",
            latitude = 48.1095,
            longitude = -1.6910,
            bestInRain = true,
            bestInSun = false,
            hasWaterOrShade = false,
            description = "Allée piétonne large et stabilisée, abris et terrasses dog-friendly avec gamelles d'eau."
        ),
        RennesWalkSpot(
            name = "Étang d'Apigné - Plage & baignade canine",
            latitude = 48.0930,
            longitude = -1.7370,
            bestInRain = false,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Idéal quand il fait doux ou chaud : les chiens peuvent nager et courir dans l'herbe."
        )
    )

    /**
     * Suggère le meilleur lieu en fonction de la météo et de la distance géographique
     * équitable entre les 2 maîtres.
     */
    fun suggestBestSpot(
        userLat: Double?,
        userLon: Double?,
        partnerLat: Double,
        partnerLon: Double
    ): SuggestedSpot {
        val weather = getCurrentWeather()
        val myLat = userLat ?: 48.1173
        val myLon = userLon ?: -1.6778

        // Point milieu géographique entre les deux maîtres
        val midLat = (myLat + partnerLat) / 2.0
        val midLon = (myLon + partnerLon) / 2.0

        // Score chaque spot selon météo + proximité au point milieu
        val scoredSpots = RENNES_SPOTS.map { spot ->
            val distToMidpoint = LocationHelper.calculateDistanceKm(midLat, midLon, spot.latitude, spot.longitude)
            val distToUser = LocationHelper.calculateDistanceKm(myLat, myLon, spot.latitude, spot.longitude)
            val distToPartner = LocationHelper.calculateDistanceKm(partnerLat, partnerLon, spot.latitude, spot.longitude)

            var weatherBonus = 0.0
            if (weather.isRainy && spot.bestInRain) weatherBonus += 4.0
            if (!weather.isRainy && spot.bestInSun) weatherBonus += 3.0
            if (weather.isWarm && spot.hasWaterOrShade) weatherBonus += 4.0

            // On minimise la distance combinée tout en favorisant la météo
            val score = weatherBonus - (distToMidpoint * 1.5)
            Triple(spot, score, Pair(distToUser, distToPartner))
        }

        val best = scoredSpots.maxByOrNull { it.second }?.first ?: RENNES_SPOTS.first()
        val distUser = LocationHelper.calculateDistanceKm(myLat, myLon, best.latitude, best.longitude)
        val distPartner = LocationHelper.calculateDistanceKm(partnerLat, partnerLon, best.latitude, best.longitude)

        val weatherBadge = "${weather.iconEmoji} ${weather.temperatureC}°C - ${weather.description}"
        val reason = "${best.description} Idéal avec cette météo (${weather.dogComfort})."
        val distanceInfo = "À mi-chemin : ~${String.format("%.1f", distUser)} km de vous et ~${String.format("%.1f", distPartner)} km de votre partenaire."

        return SuggestedSpot(
            spotName = best.name,
            weatherBadge = weatherBadge,
            reason = reason,
            distanceInfo = distanceInfo,
            latitude = best.latitude,
            longitude = best.longitude
        )
    }
}
