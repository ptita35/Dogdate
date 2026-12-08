package com.example.location

import android.content.Context
import android.location.Geocoder
import android.util.Log
import java.util.Locale

data class NeighborhoodItem(
    val id: String,
    val name: String, // e.g. "Gayeulles"
    val fullName: String, // e.g. "Gayeulles (Parc des Gayeulles)"
    val sectorGroup: String, // e.g. "Rennes Nord-Est"
    val emoji: String, // e.g. "🌳"
    val latitude: Double,
    val longitude: Double,
    val popularWalkSpots: List<String>
)

object NeighborhoodHelper {

    private const val TAG = "NeighborhoodHelper"

    /**
     * Liste des principales villes et secteurs de balade canine partout en France
     * (complétée dynamiquement par la recherche libre et le GPS Geocoder).
     */
    val ALL_NEIGHBORHOODS = listOf(
        NeighborhoodItem(
            id = "paris",
            name = "Paris",
            fullName = "Paris (Bois de Vincennes, Boulogne & Buttes-Chaumont)",
            sectorGroup = "Île-de-France • 75",
            emoji = "🗼",
            latitude = 48.8566,
            longitude = 2.3522,
            popularWalkSpots = listOf("Bois de Vincennes", "Bois de Boulogne", "Parc des Buttes-Chaumont")
        ),
        NeighborhoodItem(
            id = "lyon",
            name = "Lyon",
            fullName = "Lyon (Parc de la Tête d'Or & Berges du Rhône)",
            sectorGroup = "Auvergne-Rhône-Alpes • 69",
            emoji = "🦁",
            latitude = 45.7640,
            longitude = 4.8357,
            popularWalkSpots = listOf("Parc de la Tête d'Or", "Berges du Rhône", "Parc de Parilly")
        ),
        NeighborhoodItem(
            id = "marseille",
            name = "Marseille",
            fullName = "Marseille (Parc Borély & Calanques)",
            sectorGroup = "Provence-Alpes-Côte d'Azur • 13",
            emoji = "⚓",
            latitude = 43.2965,
            longitude = 5.3698,
            popularWalkSpots = listOf("Parc Borély", "Parc Longchamp", "Corniche & Plages du Prado")
        ),
        NeighborhoodItem(
            id = "toulouse",
            name = "Toulouse",
            fullName = "Toulouse (Prairie des Filtres & Canal du Midi)",
            sectorGroup = "Occitanie • 31",
            emoji = "🌸",
            latitude = 43.6047,
            longitude = 1.4442,
            popularWalkSpots = listOf("Prairie des Filtres", "Base de loisirs de la Ramée", "Jardin des Plantes")
        ),
        NeighborhoodItem(
            id = "bordeaux",
            name = "Bordeaux",
            fullName = "Bordeaux (Parc Bordelais & Quais de Garonne)",
            sectorGroup = "Nouvelle-Aquitaine • 33",
            emoji = "🍇",
            latitude = 44.8378,
            longitude = -0.5792,
            popularWalkSpots = listOf("Parc Bordelais", "Quais de la Garonne", "Parc Majolan")
        ),
        NeighborhoodItem(
            id = "nantes",
            name = "Nantes",
            fullName = "Nantes (Île de Versailles & Bords de l'Erdre)",
            sectorGroup = "Pays de la Loire • 44",
            emoji = "⛵",
            latitude = 47.2184,
            longitude = -1.5536,
            popularWalkSpots = listOf("Parc de Procé", "Bords de l'Erdre", "Île de Versailles")
        ),
        NeighborhoodItem(
            id = "lille",
            name = "Lille",
            fullName = "Lille (Parc de la Citadelle & Bois de Boulogne)",
            sectorGroup = "Hauts-de-France • 59",
            emoji = "🧱",
            latitude = 50.6292,
            longitude = 3.0573,
            popularWalkSpots = listOf("Parc de la Citadelle", "Bords de la Deûle", "Parc Jean-Baptiste Lebas")
        ),
        NeighborhoodItem(
            id = "strasbourg",
            name = "Strasbourg",
            fullName = "Strasbourg (Parc de l'Orangerie & Bords de l'Ill)",
            sectorGroup = "Grand Est • 67",
            emoji = "🦢",
            latitude = 48.5734,
            longitude = 7.7521,
            popularWalkSpots = listOf("Parc de l'Orangerie", "Parc de la Citadelle", "Forêt de la Robertsau")
        ),
        NeighborhoodItem(
            id = "nice",
            name = "Nice",
            fullName = "Nice (Promenade du Paillon & Parc Castel des Deux Rois)",
            sectorGroup = "Provence-Alpes-Côte d'Azur • 06",
            emoji = "☀️",
            latitude = 43.7102,
            longitude = 7.2620,
            popularWalkSpots = listOf("Parc du Mont Boron", "Promenade du Paillon", "Parc de la Colline du Château")
        ),
        NeighborhoodItem(
            id = "montpellier",
            name = "Montpellier",
            fullName = "Montpellier (Domaine de Méric & Rives du Lez)",
            sectorGroup = "Occitanie • 34",
            emoji = "🌞",
            latitude = 43.6108,
            longitude = 3.8767,
            popularWalkSpots = listOf("Domaine de Méric", "Rives du Lez", "Bois de Montmaur")
        ),
        NeighborhoodItem(
            id = "rennes",
            name = "Rennes",
            fullName = "Rennes (Parc du Thabor, Gayeulles & Prairies St-Martin)",
            sectorGroup = "Bretagne • 35",
            emoji = "🌳",
            latitude = 48.1173,
            longitude = -1.6778,
            popularWalkSpots = listOf("Parc des Gayeulles", "Prairies Saint-Martin", "Parc du Thabor")
        ),
        NeighborhoodItem(
            id = "grenoble",
            name = "Grenoble",
            fullName = "Grenoble (Parc Paul Mistral & Berges de l'Isère)",
            sectorGroup = "Auvergne-Rhône-Alpes • 38",
            emoji = "🏔️",
            latitude = 45.1885,
            longitude = 5.7245,
            popularWalkSpots = listOf("Parc Paul Mistral", "Parc Bachelard", "Berges de l'Isère")
        ),
        NeighborhoodItem(
            id = "reims",
            name = "Reims",
            fullName = "Reims (Parc de Champagne & Coulée Verte)",
            sectorGroup = "Grand Est • 51",
            emoji = "🥂",
            latitude = 49.2583,
            longitude = 4.0317,
            popularWalkSpots = listOf("Parc de Champagne", "Parc Léo Lagrange", "Coulée Verte")
        ),
        NeighborhoodItem(
            id = "dijon",
            name = "Dijon",
            fullName = "Dijon (Parc de la Colombière & Lac Kir)",
            sectorGroup = "Bourgogne-Franche-Comté • 21",
            emoji = "🌲",
            latitude = 47.3220,
            longitude = 5.0415,
            popularWalkSpots = listOf("Parc de la Colombière", "Lac Kir", "Combe à la Serpent")
        ),
        NeighborhoodItem(
            id = "angers",
            name = "Angers",
            fullName = "Angers (Lac de Maine & Parc Balzac)",
            sectorGroup = "Pays de la Loire • 49",
            emoji = "🏰",
            latitude = 47.4784,
            longitude = -0.5632,
            popularWalkSpots = listOf("Lac de Maine", "Parc Balzac", "Parc de Pignerolle")
        ),
        NeighborhoodItem(
            id = "clermont_ferrand",
            name = "Clermont-Ferrand",
            fullName = "Clermont-Ferrand (Parc Montjuzet & Chaîne des Puys)",
            sectorGroup = "Auvergne-Rhône-Alpes • 63",
            emoji = "🌋",
            latitude = 45.7772,
            longitude = 3.0870,
            popularWalkSpots = listOf("Parc de Montjuzet", "Parc du Creux de l'Enfer", "Bois de la Comté")
        ),
        NeighborhoodItem(
            id = "tours",
            name = "Tours",
            fullName = "Tours (Bords de Loire & Parc de la Gloriette)",
            sectorGroup = "Centre-Val de Loire • 37",
            emoji = "🦢",
            latitude = 47.3941,
            longitude = 0.6848,
            popularWalkSpots = listOf("Parc de la Gloriette", "Bords de Loire", "Lac de la Bergeonnerie")
        ),
        NeighborhoodItem(
            id = "rouen",
            name = "Rouen",
            fullName = "Rouen (Jardin des Plantes & Forêt Verte)",
            sectorGroup = "Normandie • 76",
            emoji = "⛵",
            latitude = 49.4432,
            longitude = 1.0999,
            popularWalkSpots = listOf("Quais de Seine", "Forêt Verte", "Jardin des Plantes")
        ),
        NeighborhoodItem(
            id = "annecy",
            name = "Annecy",
            fullName = "Annecy (Bords du Lac & Pâquier)",
            sectorGroup = "Auvergne-Rhône-Alpes • 74",
            emoji = "🏞️",
            latitude = 45.8992,
            longitude = 6.1294,
            popularWalkSpots = listOf("Bords du Lac d'Annecy", "Le Pâquier", "Parc Charles Bosson")
        ),
        NeighborhoodItem(
            id = "brest",
            name = "Brest",
            fullName = "Brest (Vallon du Stang-Alar & Moulin Blanc)",
            sectorGroup = "Bretagne • 29",
            emoji = "⚓",
            latitude = 48.3904,
            longitude = -4.4861,
            popularWalkSpots = listOf("Vallon du Stang-Alar", "Bois de Keroual", "Plage du Moulin Blanc")
        ),
        NeighborhoodItem(
            id = "metz",
            name = "Metz",
            fullName = "Metz (Plan d'eau & Berges de la Moselle)",
            sectorGroup = "Grand Est • 57",
            emoji = "🌿",
            latitude = 49.1193,
            longitude = 6.1757,
            popularWalkSpots = listOf("Plan d'eau Saint-Symphorien", "Berges de la Moselle", "Parc de la Seille")
        ),
        NeighborhoodItem(
            id = "nancy",
            name = "Nancy",
            fullName = "Nancy (Parc de la Pépinière & Forêt de Haye)",
            sectorGroup = "Grand Est • 54",
            emoji = "🌳",
            latitude = 48.6921,
            longitude = 6.1844,
            popularWalkSpots = listOf("Parc de la Pépinière", "Forêt de Haye", "Parc Sainte-Marie")
        ),
        NeighborhoodItem(
            id = "caen",
            name = "Caen",
            fullName = "Caen (Prairie de Caen & Colline aux Oiseaux)",
            sectorGroup = "Normandie • 14",
            emoji = "🌾",
            latitude = 49.1829,
            longitude = -0.3707,
            popularWalkSpots = listOf("La Prairie", "Vallée des Jardins", "Canal de l'Orne")
        ),
        NeighborhoodItem(
            id = "amiens",
            name = "Amiens",
            fullName = "Amiens (Parc Saint-Pierre & Hortillonnages)",
            sectorGroup = "Hauts-de-France • 80",
            emoji = "🦆",
            latitude = 49.8941,
            longitude = 2.2958,
            popularWalkSpots = listOf("Parc Saint-Pierre", "Chemin de halage de la Somme", "Parc du Grand Marais")
        ),
        NeighborhoodItem(
            id = "la_rochelle",
            name = "La Rochelle",
            fullName = "La Rochelle (Parc Charruyer & Promenade littorale)",
            sectorGroup = "Nouvelle-Aquitaine • 17",
            emoji = "🌊",
            latitude = 46.1603,
            longitude = -1.1511,
            popularWalkSpots = listOf("Parc Charruyer", "Allées du Mail", "Port des Minimes")
        ),
        NeighborhoodItem(
            id = "nimes",
            name = "Nîmes",
            fullName = "Nîmes (Jardins de la Fontaine & Bois des Espeisses)",
            sectorGroup = "Occitanie • 30",
            emoji = "🏛️",
            latitude = 43.8367,
            longitude = 4.3601,
            popularWalkSpots = listOf("Bois des Espeisses", "Jardins de la Fontaine", "Clos Gaillard")
        ),
        NeighborhoodItem(
            id = "pau",
            name = "Pau",
            fullName = "Pau (Parc Beaumont & Bois de Pau)",
            sectorGroup = "Nouvelle-Aquitaine • 64",
            emoji = "⛰️",
            latitude = 43.2951,
            longitude = -0.3708,
            popularWalkSpots = listOf("Bois de Pau", "Berges du Gave", "Domaine de Sers")
        ),
        NeighborhoodItem(
            id = "orleans",
            name = "Orléans",
            fullName = "Orléans (Parc Floral & Bords de Loire)",
            sectorGroup = "Centre-Val de Loire • 45",
            emoji = "⚜️",
            latitude = 47.9029,
            longitude = 1.9093,
            popularWalkSpots = listOf("Île Charlemagne", "Bords de Loire", "Parc Pasteur")
        ),
        NeighborhoodItem(
            id = "besancon",
            name = "Besançon",
            fullName = "Besançon (Parc Micaud & Boucle du Doubs)",
            sectorGroup = "Bourgogne-Franche-Comté • 25",
            emoji = "💧",
            latitude = 47.2378,
            longitude = 6.0241,
            popularWalkSpots = listOf("Parc Micaud", "Forêt de Chailluz", "Promenade Chamars")
        ),
        NeighborhoodItem(
            id = "ajaccio",
            name = "Ajaccio",
            fullName = "Ajaccio (Sentier des Crêtes & Îles Sanguinaires)",
            sectorGroup = "Corse • 2A",
            emoji = "🏝️",
            latitude = 41.9192,
            longitude = 8.7386,
            popularWalkSpots = listOf("Sentier des Crêtes", "Parc Berthault", "Plage de Capo di Feno")
        )
    )

    /**
     * Recherche instantanée de villes et quartiers partout en France (ex: "paris", "lyon", "annecy", "vannes")
     * Supporte également n'importe quelle commune saisie librement via Google Maps / Geocoder.
     */
    fun searchNeighborhoods(query: String): List<NeighborhoodItem> {
        val q = query.trim().lowercase(Locale.FRENCH)
        if (q.isBlank()) return ALL_NEIGHBORHOODS

        val matches = ALL_NEIGHBORHOODS.filter {
            it.name.lowercase(Locale.FRENCH).contains(q) ||
            it.fullName.lowercase(Locale.FRENCH).contains(q) ||
            it.sectorGroup.lowercase(Locale.FRENCH).contains(q) ||
            it.popularWalkSpots.any { spot -> spot.lowercase(Locale.FRENCH).contains(q) }
        }

        if (matches.none { it.name.equals(query.trim(), ignoreCase = true) }) {
            val formattedName = query.trim().replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.FRENCH) else it.toString()
            }
            val customItem = NeighborhoodItem(
                id = "custom_${query.trim().lowercase(Locale.ROOT).replace(" ", "_")}",
                name = formattedName,
                fullName = "$formattedName (France • Google Maps)",
                sectorGroup = "Toute la France",
                emoji = "📍",
                latitude = LocationHelper.DEFAULT_FRANCE_LAT,
                longitude = LocationHelper.DEFAULT_FRANCE_LON,
                popularWalkSpots = listOf("Balades autour de $formattedName")
            )
            return listOf(customItem) + matches
        }

        return matches
    }

    /**
     * Détecte la ville de référence la plus proche des coordonnées GPS réelles de l'utilisateur
     */
    fun detectClosestNeighborhood(lat: Double, lon: Double): NeighborhoodItem {
        return ALL_NEIGHBORHOODS.minByOrNull { item ->
            LocationHelper.calculateDistanceKm(lat, lon, item.latitude, item.longitude)
        } ?: ALL_NEIGHBORHOODS.first()
    }

    /**
     * Géocode une ville ou commune française saisie manuellement via Android Geocoder
     */
    fun geocodeCityInFrance(
        context: Context,
        cityQuery: String,
        onResult: (lat: Double, lon: Double, resolvedName: String?) -> Unit
    ) {
        val clean = cityQuery.trim()
        if (clean.isBlank()) return
        val known = ALL_NEIGHBORHOODS.firstOrNull { it.name.equals(clean, ignoreCase = true) }
        if (known != null) {
            onResult(known.latitude, known.longitude, known.name)
            return
        }
        Thread {
            try {
                if (Geocoder.isPresent()) {
                    val geocoder = Geocoder(context, Locale.FRENCH)
                    @Suppress("DEPRECATION")
                    val results = geocoder.getFromLocationName("$clean, France", 1)
                    val addr = results?.firstOrNull()
                    if (addr != null) {
                        val label = addr.locality ?: addr.subAdminArea ?: clean
                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                            onResult(addr.latitude, addr.longitude, label)
                        }
                        return@Thread
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Forward geocoding failed for $clean", e)
            }
        }.start()
    }

    /**
     * Détecte la ville et le quartier réels partout en France via GPS + Android Geocoder
     */
    fun autoFillWithGpsLocation(
        context: Context,
        onComplete: (detectedNeighborhood: NeighborhoodItem, formattedAddress: String) -> Unit
    ) {
        LocationHelper.requestUserLocation(context) { lat, lon ->
            val closest = detectClosestNeighborhood(lat, lon)
            var resultItem = closest
            var addressText = closest.fullName

            try {
                if (Geocoder.isPresent()) {
                    val geocoder = Geocoder(context, Locale.FRENCH)
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(lat, lon, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        val locality = addr.locality ?: addr.subAdminArea ?: closest.name
                        val subLoc = addr.subLocality ?: addr.thoroughfare
                        val displayName = if (!subLoc.isNullOrBlank() && !subLoc.equals(locality, ignoreCase = true)) {
                            "$locality ($subLoc)"
                        } else {
                            locality
                        }
                        val region = addr.adminArea ?: "France"
                        addressText = if (!subLoc.isNullOrBlank() && !subLoc.equals(locality, ignoreCase = true)) {
                            "$subLoc ($locality)"
                        } else {
                            "$locality ($region)"
                        }
                        resultItem = NeighborhoodItem(
                            id = "gps_${locality.lowercase(Locale.ROOT).replace(" ", "_")}",
                            name = displayName,
                            fullName = addressText,
                            sectorGroup = region,
                            emoji = "📍",
                            latitude = lat,
                            longitude = lon,
                            popularWalkSpots = listOf("Parcs & balades à $locality")
                        )
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Geocoder failed, using closest French city", e)
            }

            onComplete(resultItem, addressText)
        }
    }
}
