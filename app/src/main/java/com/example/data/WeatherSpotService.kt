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

    // Météo actuelle adaptée aux balades canines en France
    fun getCurrentWeather(): WeatherCondition {
        return WeatherCondition(
            temperatureC = 20,
            description = "Ensoleillé et doux",
            iconEmoji = "☀️",
            dogComfort = "Température parfaite : ni trop chaud ni humide pour les coussinets",
            isRainy = false,
            isWarm = false
        )
    }

    private data class FranceWalkSpot(
        val name: String,
        val latitude: Double,
        val longitude: Double,
        val bestInRain: Boolean,
        val bestInSun: Boolean,
        val hasWaterOrShade: Boolean,
        val description: String
    )

    private val FRANCE_SPOTS = listOf(
        FranceWalkSpot(
            name = "Bois de Vincennes - Lac Daumesnil & clairières (Paris)",
            latitude = 48.8283,
            longitude = 2.4326,
            bestInRain = true,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Grands sous-bois protecteurs, allées arborées et points d'eau pour toutous."
        ),
        FranceWalkSpot(
            name = "Parc des Buttes-Chaumont (Paris 19e)",
            latitude = 48.8809,
            longitude = 2.3828,
            bestInRain = false,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Allées vallonnées, pelouses autorisées et points d'eau au cœur de Paris."
        ),
        FranceWalkSpot(
            name = "Parc de la Tête d'Or - Caniparc & Lac (Lyon)",
            latitude = 45.7772,
            longitude = 4.8552,
            bestInRain = false,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Grands espaces verts et caniparc ombragé à deux pas des berges du Rhône."
        ),
        FranceWalkSpot(
            name = "Parc Borély & Plages du Prado (Marseille)",
            latitude = 43.2602,
            longitude = 5.3812,
            bestInRain = false,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Caniparc ombragé sous les pins et balade fraîche proche du littoral."
        ),
        FranceWalkSpot(
            name = "Île du Ramier & Bords de Garonne (Toulouse)",
            latitude = 43.5882,
            longitude = 1.4375,
            bestInRain = false,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Allées plates, verdure au bord de l'eau et zones conviviales pour les chiens."
        ),
        FranceWalkSpot(
            name = "Parc Bordelais & Caniparc (Bordeaux)",
            latitude = 44.8519,
            longitude = -0.6004,
            bestInRain = true,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Parc arboré sécurisé idéal par tous temps pour une première rencontre."
        ),
        FranceWalkSpot(
            name = "Parc de la Chantrerie & Bords de l'Erdre (Nantes)",
            latitude = 47.2856,
            longitude = -1.5226,
            bestInRain = true,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Sous-bois frais, prairies et accès aux berges de l'Erdre."
        ),
        FranceWalkSpot(
            name = "Bois de la Citadelle (Lille)",
            latitude = 50.6411,
            longitude = 3.0447,
            bestInRain = true,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Chemins ombragés le long de la Deûle et parcours canin très fréquenté."
        ),
        FranceWalkSpot(
            name = "Parc de l'Orangerie (Strasbourg)",
            latitude = 48.5919,
            longitude = 7.7775,
            bestInRain = false,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Allées arborées et points d'eau pour une rencontre sereine."
        ),
        FranceWalkSpot(
            name = "Colline du Château & Caniparc (Nice)",
            latitude = 43.6958,
            longitude = 7.2804,
            bestInRain = false,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Sentiers frais sous les pins avec fontaines d'eau potable."
        ),
        FranceWalkSpot(
            name = "Domaine de Méric (Montpellier)",
            latitude = 43.6291,
            longitude = 3.8891,
            bestInRain = false,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Grandes prairies naturelles et accès au bord du Lez."
        ),
        FranceWalkSpot(
            name = "Le Pâquier & Berges du Lac (Annecy)",
            latitude = 45.9012,
            longitude = 6.1319,
            bestInRain = false,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Grandes pelouses dégagées face au lac pour une promenade agréable."
        ),
        FranceWalkSpot(
            name = "Prairies Saint-Martin - Grand parc naturel canin (Rennes)",
            latitude = 48.1285,
            longitude = -1.6775,
            bestInRain = false,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Grandes pelouses sans circulation, accès aux berges pour se rafraîchir."
        ),
        FranceWalkSpot(
            name = "Parc du Thabor - Allées arborées & calme (Rennes)",
            latitude = 48.1147,
            longitude = -1.6705,
            bestInRain = false,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Magnifiques allées ombragées parfaites pour une première rencontre calme en laisse."
        ),
        FranceWalkSpot(
            name = "Parc des Gayeulles - Forêt, sous-bois & étangs (Rennes)",
            latitude = 48.1360,
            longitude = -1.6440,
            bestInRain = true,
            bestInSun = true,
            hasWaterOrShade = true,
            description = "Canopée boisée protectrice du vent ou de la pluie, étangs et grands espaces de liberté."
        )
    )

    /**
     * Suggère le meilleur lieu en fonction de la météo et de la distance géographique
     * équitable entre les 2 maîtres partout en France.
     */
    fun suggestBestSpot(
        userLat: Double?,
        userLon: Double?,
        partnerLat: Double,
        partnerLon: Double
    ): SuggestedSpot {
        val weather = getCurrentWeather()
        val myLat = userLat ?: LocationHelper.DEFAULT_FRANCE_LAT
        val myLon = userLon ?: LocationHelper.DEFAULT_FRANCE_LON

        // Point milieu géographique entre les deux maîtres
        val midLat = (myLat + partnerLat) / 2.0
        val midLon = (myLon + partnerLon) / 2.0

        val nearbySpots = FRANCE_SPOTS.filter { spot ->
            LocationHelper.calculateDistanceKm(midLat, midLon, spot.latitude, spot.longitude) <= 45.0
        }

        val weatherBadge = "${weather.iconEmoji} ${weather.temperatureC}°C - ${weather.description}"

        if (nearbySpots.isEmpty()) {
            val distUser = LocationHelper.calculateDistanceKm(myLat, myLon, midLat, midLon)
            val distPartner = LocationHelper.calculateDistanceKm(partnerLat, partnerLon, midLat, midLon)
            return SuggestedSpot(
                spotName = "Parc ou espace vert à mi-chemin de votre secteur",
                weatherBadge = weatherBadge,
                reason = "Point de rendez-vous centré entre vous deux (${weather.dogComfort}). Utilisez le bouton Carte pour ouvrir le parc canin le plus proche sur Google Maps.",
                distanceInfo = "À mi-chemin : ~${String.format("%.1f", distUser)} km de vous et ~${String.format("%.1f", distPartner)} km de votre partenaire.",
                latitude = midLat,
                longitude = midLon
            )
        }

        // Score chaque spot selon météo + proximité au point milieu
        val scoredSpots = nearbySpots.map { spot ->
            val distToMidpoint = LocationHelper.calculateDistanceKm(midLat, midLon, spot.latitude, spot.longitude)
            val distToUser = LocationHelper.calculateDistanceKm(myLat, myLon, spot.latitude, spot.longitude)
            val distToPartner = LocationHelper.calculateDistanceKm(partnerLat, partnerLon, spot.latitude, spot.longitude)

            var weatherBonus = 0.0
            if (weather.isRainy && spot.bestInRain) weatherBonus += 4.0
            if (!weather.isRainy && spot.bestInSun) weatherBonus += 3.0
            if (weather.isWarm && spot.hasWaterOrShade) weatherBonus += 4.0

            val score = weatherBonus - (distToMidpoint * 1.5)
            Triple(spot, score, Pair(distToUser, distToPartner))
        }

        val best = scoredSpots.maxByOrNull { it.second }?.first ?: nearbySpots.first()
        val distUser = LocationHelper.calculateDistanceKm(myLat, myLon, best.latitude, best.longitude)
        val distPartner = LocationHelper.calculateDistanceKm(partnerLat, partnerLon, best.latitude, best.longitude)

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
