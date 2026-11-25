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
     * Liste exhaustive des quartiers et secteurs de balades de Rennes et métropole
     */
    val ALL_NEIGHBORHOODS = listOf(
        NeighborhoodItem(
            id = "gayeulles",
            name = "Gayeulles",
            fullName = "Gayeulles (Parc des Gayeulles)",
            sectorGroup = "Rennes Nord-Est",
            emoji = "🌳",
            latitude = 48.1340,
            longitude = -1.6440,
            popularWalkSpots = listOf("Parc des Gayeulles - Étangs & clairières", "Base de loisirs", "Bois des Gayeulles")
        ),
        NeighborhoodItem(
            id = "maurepas",
            name = "Maurepas",
            fullName = "Maurepas (Gros Chêne / Motte d'Ille)",
            sectorGroup = "Rennes Nord-Est",
            emoji = "🏘️",
            latitude = 48.1280,
            longitude = -1.6580,
            popularWalkSpots = listOf("Coulée verte de Maurepas", "Parc de Maurepas", "Parc des Tanneurs")
        ),
        NeighborhoodItem(
            id = "centre_thabor",
            name = "Centre / Thabor",
            fullName = "Centre-Ville (Parc du Thabor & Saint-Hélier)",
            sectorGroup = "Rennes Centre",
            emoji = "🌸",
            latitude = 48.1145,
            longitude = -1.6705,
            popularWalkSpots = listOf("Parc du Thabor - Roseraie & orangerie", "Square de la Motte", "Bords de Vilaine")
        ),
        NeighborhoodItem(
            id = "prairies_st_martin",
            name = "Prairies Saint-Martin",
            fullName = "Prairies Saint-Martin (Grand Parc Naturel)",
            sectorGroup = "Rennes Nord",
            emoji = "🌾",
            latitude = 48.1250,
            longitude = -1.6780,
            popularWalkSpots = listOf("Canal Saint-Martin", "Grand espace canin naturel", "Chemin de halage")
        ),
        NeighborhoodItem(
            id = "centre_historique",
            name = "Centre Historique",
            fullName = "Centre Historique (Sainte-Anne / Place des Lices)",
            sectorGroup = "Rennes Centre",
            emoji = "🏰",
            latitude = 48.1140,
            longitude = -1.6805,
            popularWalkSpots = listOf("Place des Lices & Portes Mordelaises", "Mail François Mitterrand", "Place Sainte-Anne")
        ),
        NeighborhoodItem(
            id = "beauregard",
            name = "Beauregard",
            fullName = "Beauregard (Parc de Beauregard / Quincé)",
            sectorGroup = "Rennes Nord-Ouest",
            emoji = "🌾",
            latitude = 48.1310,
            longitude = -1.6980,
            popularWalkSpots = listOf("Parc de Beauregard", "Alignement du XXIe siècle", "Ferme de Quincé")
        ),
        NeighborhoodItem(
            id = "villejean",
            name = "Villejean",
            fullName = "Villejean (Parc du Berry / Université)",
            sectorGroup = "Rennes Ouest",
            emoji = "🎓",
            latitude = 48.1210,
            longitude = -1.7060,
            popularWalkSpots = listOf("Parc du Berry", "Campus Villejean", "Square de Flandre")
        ),
        NeighborhoodItem(
            id = "mail_mitterrand",
            name = "Mail Mitterrand",
            fullName = "Mail François Mitterrand (Bourg l'Évesque / Vilaine)",
            sectorGroup = "Rennes Centre-Ouest",
            emoji = "🌊",
            latitude = 48.1090,
            longitude = -1.6920,
            popularWalkSpots = listOf("Mail François Mitterrand", "Quai d'Ille-et-Rance", "Square de la Touche")
        ),
        NeighborhoodItem(
            id = "baud_chardonnet",
            name = "Baud-Chardonnet",
            fullName = "Baud-Chardonnet (Plaine de Baud & Bords de Vilaine)",
            sectorGroup = "Rennes Est",
            emoji = "🏖️",
            latitude = 48.1080,
            longitude = -1.6520,
            popularWalkSpots = listOf("Plage verte de Baud", "Bords de Vilaine est", "Parc de Baud-Chardonnet")
        ),
        NeighborhoodItem(
            id = "sud_gare",
            name = "Sud-Gare",
            fullName = "Sud-Gare (Sainte-Thérèse / Villeneuve)",
            sectorGroup = "Rennes Sud",
            emoji = "🚉",
            latitude = 48.0980,
            longitude = -1.6730,
            popularWalkSpots = listOf("Square Sarah Bernhardt", "Parc de Villeneuve", "Place Sainte-Thérèse")
        ),
        NeighborhoodItem(
            id = "brequigny",
            name = "Bréquigny",
            fullName = "Bréquigny (Parc de Bréquigny)",
            sectorGroup = "Rennes Sud",
            emoji = "🌲",
            latitude = 48.0870,
            longitude = -1.6890,
            popularWalkSpots = listOf("Grand Parc de Bréquigny", "Bassin de Bréquigny", "Coulée verte sud")
        ),
        NeighborhoodItem(
            id = "cleunay",
            name = "Cleunay",
            fullName = "Cleunay (Arsenal-Redon / Roazhon Park)",
            sectorGroup = "Rennes Sud-Ouest",
            emoji = "⚽",
            latitude = 48.1010,
            longitude = -1.7030,
            popularWalkSpots = listOf("Bords de Vilaine Ouest", "Parc de la Guérinais", "Square de Cleunay")
        ),
        NeighborhoodItem(
            id = "cesson_sevigne",
            name = "Cesson-Sévigné",
            fullName = "Cesson-Sévigné (Parc de Champagné / Vilaine)",
            sectorGroup = "Rennes Métropole Est",
            emoji = "🛶",
            latitude = 48.1190,
            longitude = -1.6030,
            popularWalkSpots = listOf("Parc de Champagné", "Base nautique de Cesson", "Manoir de Bourgchevreuil")
        ),
        NeighborhoodItem(
            id = "saint_gregoire",
            name = "Saint-Grégoire",
            fullName = "Saint-Grégoire (Île Robinson / Canal d'Ille-et-Rance)",
            sectorGroup = "Rennes Métropole Nord",
            emoji = "⛵",
            latitude = 48.1510,
            longitude = -1.6850,
            popularWalkSpots = listOf("Île Robinson", "Bords du Canal d'Ille-et-Rance", "Parc de la Maison Blanche")
        ),
        NeighborhoodItem(
            id = "chantepie",
            name = "Chantepie",
            fullName = "Chantepie (Parc Jean Moulin)",
            sectorGroup = "Rennes Métropole Sud-Est",
            emoji = "🌾",
            latitude = 48.0880,
            longitude = -1.6150,
            popularWalkSpots = listOf("Parc Jean Moulin", "Coulée verte de Chantepie", "Sentier du Blosne")
        ),
        NeighborhoodItem(
            id = "bruz",
            name = "Bruz",
            fullName = "Bruz (Moulin de Champcors / Bois de Cicé)",
            sectorGroup = "Rennes Métropole Sud",
            emoji = "🌲",
            latitude = 48.0240,
            longitude = -1.7480,
            popularWalkSpots = listOf("Moulin de Boël", "Domaine de Cicé-Blossac", "Parc de l'Étang de Champcors")
        ),
        NeighborhoodItem(
            id = "saint_jacques",
            name = "Saint-Jacques-de-la-Lande",
            fullName = "Saint-Jacques-de-la-Lande (Parc de la Gautrais / Pigeon Blanc)",
            sectorGroup = "Rennes Métropole Sud-Ouest",
            emoji = "🐕",
            latitude = 48.0900,
            longitude = -1.7000,
            popularWalkSpots = listOf("Parc de la Gautrais", "Bords du Blosne", "Coulée verte de la Morinais")
        ),
        NeighborhoodItem(
            id = "redon",
            name = "Redon",
            fullName = "Redon (Canal de Nantes à Brest / Port & Marais)",
            sectorGroup = "Pays de Redon / Ille-et-Vilaine",
            emoji = "⛵",
            latitude = 47.6530,
            longitude = -2.0870,
            popularWalkSpots = listOf("Chemin de halage du Canal", "Parc de Bel-Air", "Bords de Vilaine & Oust")
        ),
        NeighborhoodItem(
            id = "pace",
            name = "Pacé",
            fullName = "Pacé (Parc de Champalaune / Flûme)",
            sectorGroup = "Rennes Métropole Ouest",
            emoji = "🌾",
            latitude = 48.1480,
            longitude = -1.7720,
            popularWalkSpots = listOf("Sentier de la Flûme", "Parc de Champalaune", "Bois de l'Épinay")
        ),
        NeighborhoodItem(
            id = "betton",
            name = "Betton",
            fullName = "Betton (Canal d'Ille-et-Rance / Plan d'eau)",
            sectorGroup = "Rennes Métropole Nord",
            emoji = "🦆",
            latitude = 48.1820,
            longitude = -1.6430,
            popularWalkSpots = listOf("Plan d'eau de Betton", "Chemin de halage Ille-et-Rance", "Parc de la Levée")
        ),
        NeighborhoodItem(
            id = "vern_sur_seiche",
            name = "Vern-sur-Seiche",
            fullName = "Vern-sur-Seiche (Plan d'eau des Paturiaux / Seiche)",
            sectorGroup = "Rennes Métropole Sud",
            emoji = "💧",
            latitude = 48.0460,
            longitude = -1.6020,
            popularWalkSpots = listOf("Plan d'eau des Paturiaux", "Bords de Seiche", "Parc du Bois de Soeuvres")
        ),
        NeighborhoodItem(
            id = "chartres_de_bretagne",
            name = "Chartres-de-Bretagne",
            fullName = "Chartres-de-Bretagne (Parc de Lormandière)",
            sectorGroup = "Rennes Métropole Sud",
            emoji = "🌳",
            latitude = 48.0420,
            longitude = -1.7030,
            popularWalkSpots = listOf("Éco-musée de Lormandière", "Parc des Fours à Chaux", "Plaine de loisirs")
        )
    )

    /**
     * Recherche instantanée de quartiers par mot-clé (ex: "gaye", "bruz", "saint-jacques", "redon")
     * Supporte également n'importe quelle saisie libre basée sur Google Maps.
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

        // Si la recherche ne correspond pas exactement à un quartier prédéfini, proposer la localisation Google Maps personnalisée
        if (matches.none { it.name.equals(query.trim(), ignoreCase = true) }) {
            val customItem = NeighborhoodItem(
                id = "custom_${query.trim().lowercase(Locale.ROOT).replace(" ", "_")}",
                name = query.trim().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.FRENCH) else it.toString() },
                fullName = "${query.trim()} (Localisation Google Maps)",
                sectorGroup = "Rennes Métropole & Environs",
                emoji = "📍",
                latitude = 48.1173,
                longitude = -1.6778,
                popularWalkSpots = listOf("Secteur de balade personnalisé : $query")
            )
            return listOf(customItem) + matches
        }

        return matches
    }

    /**
     * Détecte le quartier de balade le plus proche des coordonnées GPS réelles de l'utilisateur
     */
    fun detectClosestNeighborhood(lat: Double, lon: Double): NeighborhoodItem {
        return ALL_NEIGHBORHOODS.minByOrNull { item ->
            LocationHelper.calculateDistanceKm(lat, lon, item.latitude, item.longitude)
        } ?: ALL_NEIGHBORHOODS.first()
    }

    /**
     * Tente un géocodage Google Maps / Android Geocoder complété par la détection de proximité locale
     */
    fun autoFillWithGpsLocation(
        context: Context,
        onComplete: (detectedNeighborhood: NeighborhoodItem, formattedAddress: String) -> Unit
    ) {
        LocationHelper.requestUserLocation(context) { lat, lon ->
            val closest = detectClosestNeighborhood(lat, lon)
            var addressText = closest.fullName

            try {
                if (Geocoder.isPresent()) {
                    val geocoder = Geocoder(context, Locale.FRENCH)
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(lat, lon, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        val subLoc = addr.subLocality ?: addr.featureName ?: addr.thoroughfare
                        val locality = addr.locality ?: "Rennes"
                        if (!subLoc.isNullOrBlank()) {
                            addressText = "$subLoc ($locality)"
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Geocoder failed, using closest predefined neighborhood", e)
            }

            onComplete(closest, addressText)
        }
    }
}
