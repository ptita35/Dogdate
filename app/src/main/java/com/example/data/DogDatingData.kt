package com.example.data

import com.example.R
import com.example.model.*

object DogDatingData {

    val INITIAL_MATCHES: List<MatchItem> = emptyList()

    // Profils de départ : aucun profil de démonstration (uniquement les vrais membres inscrits)
    val RENNES_SAMPLE_NEARBY_PROFILES: List<DatingProfile> = emptyList()

    val INITIAL_PROFILES: List<DatingProfile> = emptyList()

    val COMMON_TEMPERAMENTS = listOf(
        "Joueur",
        "Câlin",
        "Sociable",
        "Calme",
        "Sportif",
        "Protecteur",
        "Curieux",
        "Obéissant",
        "Gourmand",
        "Indépendant",
        "Doux"
    )


    val CITIES = listOf(
        "Toute la France",
        "Paris",
        "Lyon",
        "Marseille",
        "Toulouse",
        "Bordeaux",
        "Nantes",
        "Lille",
        "Strasbourg",
        "Nice",
        "Montpellier",
        "Rennes",
        "Grenoble",
        "Reims",
        "Dijon",
        "Angers",
        "Clermont-Ferrand",
        "Tours",
        "Rouen",
        "Annecy",
        "Brest",
        "Metz",
        "Nancy",
        "Caen",
        "La Rochelle",
        "Ajaccio"
    )

    val POPULAR_WALK_SPOTS = listOf(
        "Bois de Vincennes & Lac Daumesnil (Paris)",
        "Parc de la Tête d'Or (Lyon)",
        "Parc Borély & Plages du Prado (Marseille)",
        "Prairie des Filtres & Île du Ramier (Toulouse)",
        "Parc Bordelais & Quais de Garonne (Bordeaux)",
        "Île de Versailles & Bords de l'Erdre (Nantes)",
        "Parc de la Citadelle (Lille)",
        "Parc de l'Orangerie (Strasbourg)",
        "Parc du Thabor & Gayeulles (Rennes)",
        "Promenade du Paillon & Colline du Château (Nice)",
        "Le Pâquier & Bords du Lac (Annecy)"
    )

    // ==========================================
    // CARTE DES PARCS ET CANIPARCS EN FRANCE
    // ==========================================
    val FRANCE_PARK_SPOTS = listOf(
        DogParkSpot(
            id = "paris_vincennes",
            name = "Bois de Vincennes (Paris)",
            type = SpotType.ZONE_SANS_LAISSE,
            sector = "Paris",
            latitude = 48.8283,
            longitude = 2.4326,
            shortDesc = "995 ha de forêt, lacs et vastes clairières pour balades canines en Île-de-France.",
            fullDesc = "Grand poumon vert à l'est de Paris avec de larges allées boisées, zones tolérées sans laisse selon les secteurs et points d'eau.",
            isOffLeashAllowed = true,
            isEnclosed = false,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.9f,
            reviewCount = 148
        ),
        DogParkSpot(
            id = "paris_buttes_chaumont",
            name = "Parc des Buttes-Chaumont (Paris 19e)",
            type = SpotType.PARC_CLASSIQUE,
            sector = "Paris",
            latitude = 48.8809,
            longitude = 2.3828,
            shortDesc = "Allées escarpées, pelouses autorisées et points d'eau au cœur de Paris.",
            fullDesc = "Parc emblématique du nord-est parisien, très apprécié des maîtres pour ses sentiers vallonnés et ses rencontres matinales (laisse sur les axes).",
            isOffLeashAllowed = false,
            isEnclosed = true,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.7f,
            reviewCount = 92
        ),
        DogParkSpot(
            id = "lyon_tete_dor",
            name = "Parc de la Tête d'Or (Lyon)",
            type = SpotType.PARC_CANIN,
            sector = "Lyon",
            latitude = 45.7772,
            longitude = 4.8552,
            shortDesc = "Caniparc clôturé et 117 ha d'allées autour du lac lyonnais.",
            fullDesc = "Lieu incontournable des propriétaires de chiens à Lyon, avec espaces canins dédiés et grandes boucles ombragées le long du Rhône.",
            isOffLeashAllowed = true,
            isEnclosed = true,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.9f,
            reviewCount = 134
        ),
        DogParkSpot(
            id = "marseille_borely",
            name = "Parc Borély & Caniparc (Marseille)",
            type = SpotType.PARC_CANIN,
            sector = "Marseille",
            latitude = 43.2602,
            longitude = 5.3812,
            shortDesc = "Espace canin ombragé proche de la mer et grandes allées.",
            fullDesc = "Très prisé des maîtres marseillais : espace clos dédié aux jeux entre chiens et promenades fraîches sous les pins.",
            isOffLeashAllowed = true,
            isEnclosed = true,
            hasWaterPoint = true,
            hasAgility = true,
            rating = 4.8f,
            reviewCount = 89
        ),
        DogParkSpot(
            id = "toulouse_ramier",
            name = "Île du Ramier & Prairie des Filtres (Toulouse)",
            type = SpotType.ZONE_SANS_LAISSE,
            sector = "Toulouse",
            latitude = 43.5882,
            longitude = 1.4375,
            shortDesc = "Bords de Garonne, grands espaces verts et zone de liberté.",
            fullDesc = "Spot favori des Toulousains pour se retrouver au bord de la Garonne avec des sentiers plats et de belles zones ombragées.",
            isOffLeashAllowed = true,
            isEnclosed = false,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.8f,
            reviewCount = 74
        ),
        DogParkSpot(
            id = "bordeaux_bordelais",
            name = "Parc Bordelais (Bordeaux)",
            type = SpotType.PARC_CANIN,
            sector = "Bordeaux",
            latitude = 44.8519,
            longitude = -0.6004,
            shortDesc = "28 ha arborés avec caniparcs sécurisés et grande boucle plate.",
            fullDesc = "Le parc historique de Bordeaux propose des espaces clos pour la détente sans laisse et de larges allées conviviales.",
            isOffLeashAllowed = true,
            isEnclosed = true,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.8f,
            reviewCount = 81
        ),
        DogParkSpot(
            id = "nantes_erdre",
            name = "Parc de la Chantrerie & Bords de l'Erdre (Nantes)",
            type = SpotType.ZONE_SANS_LAISSE,
            sector = "Nantes",
            latitude = 47.2856,
            longitude = -1.5226,
            shortDesc = "Grands bois, prairies et accès à l'Erdre pour courir au vert.",
            fullDesc = "Cadre naturel exceptionnel au nord de Nantes avec clairières, berges calmes et nombreux maîtres chaque week-end.",
            isOffLeashAllowed = true,
            isEnclosed = false,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.9f,
            reviewCount = 77
        ),
        DogParkSpot(
            id = "lille_citadelle",
            name = "Bois de la Citadelle (Lille)",
            type = SpotType.PARC_CANIN,
            sector = "Lille",
            latitude = 50.6411,
            longitude = 3.0447,
            shortDesc = "Poumon vert lillois le long de la Deûle avec parcours canin.",
            fullDesc = "Allées boisées le long des remparts et de la Deûle, parfait pour des balades collectives ou des rencontres calmes.",
            isOffLeashAllowed = true,
            isEnclosed = false,
            hasWaterPoint = true,
            hasAgility = true,
            rating = 4.8f,
            reviewCount = 96
        ),
        DogParkSpot(
            id = "strasbourg_orangerie",
            name = "Parc de l'Orangerie (Strasbourg)",
            type = SpotType.PARC_CLASSIQUE,
            sector = "Strasbourg",
            latitude = 48.5919,
            longitude = 7.7775,
            shortDesc = "Allées ombragées, canaux et point d'eau au cœur de Strasbourg.",
            fullDesc = "Grand parc alsacien très fréquenté par les maîtres pour des balades conviviales en laisse ou longe maîtrisée.",
            isOffLeashAllowed = false,
            isEnclosed = false,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.7f,
            reviewCount = 68
        ),
        DogParkSpot(
            id = "nice_chateau",
            name = "Colline du Château & Caniparc (Nice)",
            type = SpotType.PARC_CANIN,
            sector = "Nice",
            latitude = 43.6958,
            longitude = 7.2804,
            shortDesc = "Balade panoramique ombragée et espaces canins à Nice.",
            fullDesc = "Sentiers sous les pins surplombant la Baie des Anges avec fontaines d'eau fraîche.",
            isOffLeashAllowed = false,
            isEnclosed = true,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.7f,
            reviewCount = 54
        ),
        DogParkSpot(
            id = "montpellier_meric",
            name = "Domaine de Méric (Montpellier)",
            type = SpotType.ZONE_SANS_LAISSE,
            sector = "Montpellier",
            latitude = 43.6291,
            longitude = 3.8891,
            shortDesc = "Grand parc sauvage au bord du Lez, très apprécié des chiens.",
            fullDesc = "Prairies naturelles, accès au Lez pour rafraîchir les pattes et grande convivialité entre maîtres.",
            isOffLeashAllowed = true,
            isEnclosed = false,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.8f,
            reviewCount = 63
        ),
        DogParkSpot(
            id = "annecy_paquier",
            name = "Le Pâquier & Berges du Lac (Annecy)",
            type = SpotType.POINT_EAU,
            sector = "Annecy",
            latitude = 45.9012,
            longitude = 6.1319,
            shortDesc = "Grandes pelouses face aux montagnes et points de baignade au lac.",
            fullDesc = "Promenade incontournable au bord du lac d'Annecy (pensez aux zones autorisées selon la saison).",
            isOffLeashAllowed = false,
            isEnclosed = false,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.9f,
            reviewCount = 71
        ),
        DogParkSpot(
            id = "gayeulles",
            name = "Parc des Gayeulles (Rennes)",
            type = SpotType.ZONE_SANS_LAISSE,
            sector = "Rennes",
            latitude = 48.1360,
            longitude = -1.6440,
            shortDesc = "100 ha de verdure, étangs, sous-bois et grande zone de liberté canine.",
            fullDesc = "Le plus grand parc de Rennes. Les chiens peuvent s'ébattre en liberté sous le contrôle de leur maître dans les grandes clairières et les sous-bois.",
            isOffLeashAllowed = true,
            isEnclosed = false,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.9f,
            reviewCount = 86
        ),
        DogParkSpot(
            id = "prairies_st_martin",
            name = "Prairies Saint-Martin (Rennes)",
            type = SpotType.ZONE_SANS_LAISSE,
            sector = "Rennes",
            latitude = 48.1250,
            longitude = -1.6730,
            shortDesc = "30 ha de nature préservée le long du canal d'Ille, très prisé des maîtres.",
            fullDesc = "Sentiers dégagés, pelouses pour courir et accès aux berges peu profondes pour se rafraîchir les pattes.",
            isOffLeashAllowed = true,
            isEnclosed = false,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.9f,
            reviewCount = 112
        ),
        DogParkSpot(
            id = "thabor",
            name = "Parc du Thabor (Rennes)",
            type = SpotType.PARC_CLASSIQUE,
            sector = "Rennes",
            latitude = 48.1144,
            longitude = -1.6698,
            shortDesc = "Jardin botanique remarquable, allées ombragées. Laisse obligatoire.",
            fullDesc = "Parc historique avec roseraie et cascades, très adapté aux balades calmes et aux chiens en apprentissage.",
            isOffLeashAllowed = false,
            isEnclosed = true,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.7f,
            reviewCount = 95
        ),
        DogParkSpot(
            id = "veto_urgence",
            name = "Urgences Vétérinaires France (3115)",
            type = SpotType.VETERINAIRE_URGENCE,
            sector = "Toute la France",
            latitude = 46.6034,
            longitude = 1.8883,
            shortDesc = "Numéro national gratuit 3115 ou clinique de garde de votre secteur.",
            fullDesc = "Pour toute urgence (coup de chaleur, ingestion, blessure), appelez directement votre vétérinaire habituel, le 3115 (service de garde) ou cherchez la clinique 24/7 la plus proche sur Google Maps.",
            isOffLeashAllowed = false,
            isEnclosed = true,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 0f,
            reviewCount = 0
        )
    )

    val RENNES_PARK_SPOTS: List<DogParkSpot> get() = FRANCE_PARK_SPOTS

    // ==========================================
    // ITINÉRAIRES DE BALADE BALISÉS EN FRANCE
    // ==========================================
    val FRANCE_WALK_ROUTES = listOf(
        WalkRoute(
            id = "route_vincennes",
            name = "Tour du Lac Daumesnil (Bois de Vincennes)",
            sector = "Paris",
            distanceKm = 4.5,
            durationMinutes = 55,
            difficulty = "Facile",
            highlights = "Allées forestières ombragées, tour du lac et rencontres canines toute la journée.",
            startLatitude = 48.8315,
            startLongitude = 2.4114,
            waypoints = listOf(
                48.8315 to 2.4114,
                48.8340 to 2.4180,
                48.8295 to 2.4230,
                48.8280 to 2.4140,
                48.8315 to 2.4114
            ),
            hasWaterPoint = true,
            hasShade = true,
            isOffLeash = true,
            mudLevel = "Sec (stabilisé)",
            rating = 4.9f,
            reviewCount = 84
        ),
        WalkRoute(
            id = "route_lyon_rhone",
            name = "Boucle Parc de la Tête d'Or & Berges du Rhône",
            sector = "Lyon",
            distanceKm = 4.8,
            durationMinutes = 60,
            difficulty = "Facile",
            highlights = "Grandes pelouses, points d'eau et cheminement piéton sécurisé au bord du Rhône.",
            startLatitude = 45.7772,
            startLongitude = 4.8552,
            waypoints = listOf(
                45.7772 to 4.8552,
                45.7810 to 4.8590,
                45.7825 to 4.8510,
                45.7760 to 4.8475,
                45.7772 to 4.8552
            ),
            hasWaterPoint = true,
            hasShade = true,
            isOffLeash = false,
            mudLevel = "Sec (stabilisé)",
            rating = 4.8f,
            reviewCount = 63
        ),
        WalkRoute(
            id = "route_bordeaux_quais",
            name = "Parc Bordelais & Allées Ombragées",
            sector = "Bordeaux",
            distanceKm = 3.5,
            durationMinutes = 45,
            difficulty = "Facile",
            highlights = "Chemins sous les chênes centenaires et passage par le caniparc.",
            startLatitude = 44.8519,
            startLongitude = -0.6004,
            waypoints = listOf(
                44.8519 to -0.6004,
                44.8550 to -0.5980,
                44.8535 to -0.6045,
                44.8519 to -0.6004
            ),
            hasWaterPoint = true,
            hasShade = true,
            isOffLeash = true,
            mudLevel = "Faible",
            rating = 4.8f,
            reviewCount = 47
        ),
        WalkRoute(
            id = "route_nantes_erdre",
            name = "Sentier de la Chantrerie au bord de l'Erdre",
            sector = "Nantes",
            distanceKm = 4.1,
            durationMinutes = 50,
            difficulty = "Facile",
            highlights = "Sous-bois frais, prairies dégagées et points d'accès à l'eau.",
            startLatitude = 47.2856,
            startLongitude = -1.5226,
            waypoints = listOf(
                47.2856 to -1.5226,
                47.2885 to -1.5190,
                47.2845 to -1.5165,
                47.2856 to -1.5226
            ),
            hasWaterPoint = true,
            hasShade = true,
            isOffLeash = true,
            mudLevel = "Humide après pluie",
            rating = 4.9f,
            reviewCount = 52
        ),
        WalkRoute(
            id = "route_prairies",
            name = "La Grande Boucle des Prairies Saint-Martin",
            sector = "Rennes",
            distanceKm = 3.8,
            durationMinutes = 45,
            difficulty = "Facile",
            highlights = "Chemins en terre battue, passage sur passerelles en bois, liberté canine autorisée.",
            startLatitude = 48.1250,
            startLongitude = -1.6730,
            waypoints = listOf(
                48.1250 to -1.6730,
                48.1280 to -1.6750,
                48.1300 to -1.6710,
                48.1270 to -1.6690,
                48.1250 to -1.6730
            ),
            hasWaterPoint = true,
            hasShade = false,
            isOffLeash = true,
            mudLevel = "Humide après pluie",
            rating = 4.9f,
            reviewCount = 42
        ),
        WalkRoute(
            id = "route_gayeulles",
            name = "Le Sentier des Étangs aux Gayeulles",
            sector = "Rennes",
            distanceKm = 5.2,
            durationMinutes = 70,
            difficulty = "Moyen",
            highlights = "Sous-bois denses, rencontre garantie avec de nombreux copains, ombre assurée.",
            startLatitude = 48.1360,
            startLongitude = -1.6440,
            waypoints = listOf(
                48.1360 to -1.6440,
                48.1390 to -1.6410,
                48.1410 to -1.6470,
                48.1370 to -1.6500,
                48.1360 to -1.6440
            ),
            hasWaterPoint = true,
            hasShade = true,
            isOffLeash = true,
            mudLevel = "Boueux sous-bois",
            rating = 4.8f,
            reviewCount = 57
        )
    )

    val RENNES_WALK_ROUTES: List<WalkRoute> get() = FRANCE_WALK_ROUTES

    // ==========================================
    // BALADES COLLECTIVES INITIALES
    // ==========================================
    val INITIAL_COLLECTIVE_WALKS = emptyList<CollectiveWalk>()

    // ==========================================
    // ALERTES DE SÉCURITÉ & VIGILANCE COMMUNAUTAIRE
    // ==========================================
    val INITIAL_DANGER_ALERTS = emptyList<DangerAlert>()

    val INITIAL_LOST_DOG_ALERTS = emptyList<LostDogAlert>()

    val INITIAL_WALK_LOGBOOK = emptyList<WalkLogEntry>()

    // ==========================================
    // 5. URGENCES VÉTÉRINAIRES (SANS DONNÉES FICTIVES)
    // ==========================================
    val RENNES_VET_EMERGENCIES: List<VetEmergencyClinic> = emptyList()

    // ==========================================
    // 6. ENTRAIDE & SERVICES ENTRE MAÎTRES
    // ==========================================
    val INITIAL_DOG_SITTING_REQUESTS = emptyList<DogSittingHelpRequest>()

    // ==========================================
    // 7. PROFESSIONNELS CANINS (ALIMENTÉ PAR LA COMMUNAUTÉ)
    // ==========================================
    val RENNES_DOG_PROFESSIONALS: List<DogProfessional> = emptyList()

    // ==========================================
    // 8. MÉTÉO CANINO-SENSIBLE & COUSSINETS
    // ==========================================
    val DEFAULT_CANINE_WEATHER = CanineWeatherInfo(
        airTempC = 19,
        groundEstimatedTempC = 23,
        condition = "Ciel doux & belles éclaircies",
        conditionEmoji = "⛅",
        asphaltRisk = PawAsphaltRisk.SAFE,
        recommendedWaterMl = 450,
        adviceHeadline = "Conditions idéales pour une balade",
        adviceDetail = "Température douce et sol tempéré. Parfait pour explorer les parcs, bois et espaces verts près de chez vous. Pensez à faire une pause eau toutes les 30 minutes.",
        checklist = listOf(
            "Gourde d'eau fraîche 💧",
            "Sacs à déjections 💩",
            "Longe 10m pour liberté sécurisée 🦮",
            "Pince à tiques (zones herbeuses) 🩹"
        )
    )

    // ==========================================
    // 9. PROMPTS BRISE-GLACE, BADGES PARCS, CAFÉS & COMMUNAUTÉ
    // ==========================================
    val PROFILE_PROMPT_TEMPLATES = listOf(
        "Le défaut adorable de mon chien",
        "Notre balade parfaite un dimanche",
        "Pourquoi j'adore les animaux",
        "La friandise qui le fait obéir instantanément",
        "Ce que je préfère partager lors d'une sortie"
    )

    val PARK_BADGES = listOf(
        ParkBadge(
            id = "badge_parc",
            title = "Explorateur des Parcs",
            emoji = "🌳",
            description = "Valider 3 check-ins dans des parcs ou caniparcs",
            targetParkKey = "parc",
            requiredCount = 3
        ),
        ParkBadge(
            id = "badge_foret",
            title = "Amoureux des Forêts",
            emoji = "🌲",
            description = "Valider 3 check-ins en forêt, bois ou grand parc",
            targetParkKey = "foret",
            requiredCount = 3
        ),
        ParkBadge(
            id = "badge_eau",
            title = "Roi des Berges & Lacs",
            emoji = "🏞️",
            description = "Valider 3 check-ins au bord de l'eau, canal ou lac",
            targetParkKey = "eau",
            requiredCount = 3
        ),
        ParkBadge(
            id = "badge_france",
            title = "Globe-Trotteur Canin",
            emoji = "🇫🇷",
            description = "Valider 2 check-ins partout en France",
            targetParkKey = "france_explorer",
            requiredCount = 2
        ),
        ParkBadge(
            id = "badge_10_walks",
            title = "10 Balades Partagées",
            emoji = "🏅",
            description = "Participer ou valider 10 balades avec la communauté",
            targetParkKey = "SHARED_WALKS",
            requiredCount = 10
        )
    )

    val RAINY_INDOOR_DOG_SPOTS: List<DogFriendlyIndoorSpot> = emptyList()

    val FIRST_MEETUP_CHECKLIST = listOf(
        FirstMeetupChecklistItem(
            id = "chk_1",
            title = "Marcher côte à côte en laisse détendue",
            tip = "Évitez le face-à-face direct au début : avancez dans la même direction pendant 5 minutes.",
            emoji = "🚶"
        ),
        FirstMeetupChecklistItem(
            id = "chk_2",
            title = "Pas de jouets ni balles au démarrage",
            tip = "Les jouets peuvent déclencher de la protection de ressource entre deux chiens qui se découvrent.",
            emoji = "🎾"
        ),
        FirstMeetupChecklistItem(
            id = "chk_3",
            title = "Prévoir des friandises appétentes",
            tip = "Récompensez les regards calmes et le retour vers vous dès que nécessaire.",
            emoji = "🦴"
        ),
        FirstMeetupChecklistItem(
            id = "chk_4",
            title = "Observer les signaux d'apaisement",
            tip = "Si l'un détourne la tête, renifle le sol ou baille, donnez-lui de l'espace sans forcer.",
            emoji = "👀"
        )
    )

    val INITIAL_AFFINITY_CLUBS: List<AffinityClub> = emptyList()

    val INITIAL_SOLIDARITY_WALKS: List<SolidarityWalkEvent> = emptyList()
}
