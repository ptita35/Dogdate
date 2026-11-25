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
        "Tous les secteurs",
        "Rennes (Tous quartiers)",
        "Rennes - Centre / Thabor",
        "Rennes - Gayeulles / Maurepas",
        "Rennes - Prairies Saint-Martin",
        "Rennes - Baud-Chardonnet",
        "Rennes - Sainte-Anne / Mail",
        "Rennes - Villejean / Beauregard",
        "Cesson-Sévigné",
        "Saint-Grégoire",
        "Chantepie",
        "Bruz / Saint-Jacques"
    )

    val POPULAR_WALK_SPOTS = listOf(
        "Parc du Thabor - Roseraie & pelouses (Rennes Centre)",
        "Parc des Gayeulles - Étangs & clairières en liberté (Rennes)",
        "Prairies Saint-Martin - Grand espace canin naturel (Rennes)",
        "Plaine de Baud - Bords de Vilaine & plage verte (Rennes)",
        "Mail François Mitterrand & Bords du canal (Rennes)",
        "Parc des Tanneurs & Vallée de l'Ille (Rennes Nord)",
        "Parc de Champagné (Cesson-Sévigné)",
        "Parc de l'Île Robinson (Saint-Grégoire)",
        "Étang d'Apigné (Rennes Ouest)"
    )

    // ==========================================
    // CARTE DES PARCS ET CANIPARCS DE RENNES
    // ==========================================
    val RENNES_PARK_SPOTS = listOf(
        DogParkSpot(
            id = "gayeulles",
            name = "Parc des Gayeulles (La Forêt Rennaise)",
            type = SpotType.ZONE_SANS_LAISSE,
            sector = "Rennes (Gayeulles)",
            latitude = 48.1360,
            longitude = -1.6440,
            shortDesc = "100 ha de verdure, étangs, sous-bois et grande zone de liberté canine.",
            fullDesc = "Le plus grand parc de Rennes. Les chiens peuvent s'ébattre en liberté sous le contrôle de leur maître dans les grandes clairières et les sous-bois. Présence de distributeurs de sacs et de points d'eau.",
            isOffLeashAllowed = true,
            isEnclosed = false,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.9f,
            reviewCount = 86
        ),
        DogParkSpot(
            id = "prairies_st_martin",
            name = "Prairies Saint-Martin (Rivière & Plaine)",
            type = SpotType.ZONE_SANS_LAISSE,
            sector = "Rennes (Saint-Martin)",
            latitude = 48.1250,
            longitude = -1.6730,
            shortDesc = "30 ha de nature préservée le long du canal d'Ille, très prisé des maîtres.",
            fullDesc = "Un véritable paradis pour toutous en plein Rennes. Sentiers dégagés, pelouses pour courir, accès sécurisé aux berges peu profondes pour se rafraîchir les pattes en été.",
            isOffLeashAllowed = true,
            isEnclosed = false,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.9f,
            reviewCount = 112
        ),
        DogParkSpot(
            id = "plaine_baud",
            name = "Plaine de Baud & Caniparc des Plages",
            type = SpotType.PARC_CANIN,
            sector = "Rennes (Baud-Chardonnet)",
            latitude = 48.1110,
            longitude = -1.6470,
            shortDesc = "Caniparc clôturé et grande plage verte le long de la Vilaine.",
            fullDesc = "Espace canin clos pour faire courir son chien en sécurité, avec des agrès en bois. Les berges aménagées de la Vilaine permettent des balades agréables avec vue sur l'eau.",
            isOffLeashAllowed = true,
            isEnclosed = true,
            hasWaterPoint = true,
            hasAgility = true,
            rating = 4.8f,
            reviewCount = 64
        ),
        DogParkSpot(
            id = "thabor",
            name = "Parc du Thabor (Jardin Historique)",
            type = SpotType.PARC_CLASSIQUE,
            sector = "Rennes (Centre / Thabor)",
            latitude = 48.1144,
            longitude = -1.6698,
            shortDesc = "Jardin botanique remarquable, allées ombragées. Laisse obligatoire.",
            fullDesc = "Magnifique parc historique au cœur de Rennes avec roseraie et cascades. Les chiens sont les bienvenus tenus en laisse. Très adapté aux balades calmes et aux chiens en apprentissage.",
            isOffLeashAllowed = false,
            isEnclosed = true,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.7f,
            reviewCount = 95
        ),
        DogParkSpot(
            id = "beauregard",
            name = "Parc de Beauregard (Pelouses & Panorama)",
            type = SpotType.ZONE_SANS_LAISSE,
            sector = "Rennes (Villejean / Beauregard)",
            latitude = 48.1320,
            longitude = -1.7050,
            shortDesc = "Grands espaces verts ondulés et vue dégagée, idéal pour le lancer de frisbee.",
            fullDesc = "Vaste parc contemporain avec de larges étendues d'herbe. Idéal pour faire dépenser son énergie à son chien et croiser des congénères joueurs.",
            isOffLeashAllowed = true,
            isEnclosed = false,
            hasWaterPoint = false,
            hasAgility = false,
            rating = 4.6f,
            reviewCount = 38
        ),
        DogParkSpot(
            id = "brequigny",
            name = "Parc de Bréquigny (Le Sous-Bois Paisible)",
            type = SpotType.PARC_CLASSIQUE,
            sector = "Rennes (Bréquigny / Sud)",
            latitude = 48.0870,
            longitude = -1.6880,
            shortDesc = "Bois de hêtres et chênes, plan d'eau et parcours de santé ombragé.",
            fullDesc = "Parc très calme et tempéré même en été grâce à sa canopée dense. Petit cours d'eau et bancs réguliers pour se poser.",
            isOffLeashAllowed = false,
            isEnclosed = false,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.5f,
            reviewCount = 42
        ),
        DogParkSpot(
            id = "caniparc_maurepas",
            name = "Caniparc Sécurisé de Maurepas",
            type = SpotType.PARC_CANIN,
            sector = "Rennes (Maurepas)",
            latitude = 48.1285,
            longitude = -1.6570,
            shortDesc = "Parc d'ébats canin entièrement clôturé à 1.50m avec double sas d'entrée.",
            fullDesc = "Parfait pour les chiots ou les chiens n'ayant pas encore un rappel parfait. Sol mixte herbe et sable stabilisé avec poubelle canine à l'entrée.",
            isOffLeashAllowed = true,
            isEnclosed = true,
            hasWaterPoint = false,
            hasAgility = true,
            rating = 4.7f,
            reviewCount = 29
        ),
        DogParkSpot(
            id = "apigne",
            name = "Étang d'Apigné (Grand Air & Baignade)",
            type = SpotType.POINT_EAU,
            sector = "Rennes (Apigné / Ouest)",
            latitude = 48.0960,
            longitude = -1.7370,
            shortDesc = "Grand plan d'eau avec criques naturelles où les chiens aiment nager.",
            fullDesc = "Tour complet du lac de 3.2 km. Les chiens adorent sauter dans l'eau sur les berges herbeuses du fond. Éviter la zone de baignade humaine réservée.",
            isOffLeashAllowed = true,
            isEnclosed = false,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 4.9f,
            reviewCount = 130
        ),
        DogParkSpot(
            id = "veto_urgence",
            name = "Urgences Vétérinaires Rennes (Repère)",
            type = SpotType.VETERINAIRE_URGENCE,
            sector = "Rennes (Gare / Centre)",
            latitude = 48.1120,
            longitude = -1.6800,
            shortDesc = "Permanence vétérinaire d'urgence : contactez votre clinique habituelle.",
            fullDesc = "Pour toute urgence (coup de chaleur, ingestion, blessure), appelez directement votre vétérinaire ou le service de garde de votre secteur.",
            isOffLeashAllowed = false,
            isEnclosed = true,
            hasWaterPoint = true,
            hasAgility = false,
            rating = 0f,
            reviewCount = 0
        )
    )

    // ==========================================
    // ITINÉRAIRES DE BALADE BALISÉS À RENNES
    // ==========================================
    val RENNES_WALK_ROUTES = listOf(
        WalkRoute(
            id = "route_prairies",
            name = "La Grande Boucle des Prairies Saint-Martin",
            sector = "Rennes (Saint-Martin)",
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
            sector = "Rennes (Gayeulles)",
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
        ),
        WalkRoute(
            id = "route_vilaine",
            name = "La Coulée de Vilaine (Du Mail à Baud)",
            sector = "Rennes (Bords de Vilaine)",
            distanceKm = 4.2,
            durationMinutes = 55,
            difficulty = "Facile",
            highlights = "Promenade 100% au bord de l'eau, idéale au coucher du soleil.",
            startLatitude = 48.1090,
            startLongitude = -1.6880,
            waypoints = listOf(
                48.1090 to -1.6880,
                48.1105 to -1.6740,
                48.1108 to -1.6610,
                48.1110 to -1.6470
            ),
            hasWaterPoint = true,
            hasShade = true,
            isOffLeash = false,
            mudLevel = "Sec (halage stabilisé)",
            rating = 4.7f,
            reviewCount = 31
        )
    )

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
        adviceHeadline = "Conditions idéales pour une balade à Rennes",
        adviceDetail = "Température douce et sol tempéré. Parfait pour courir aux Gayeulles ou aux Prairies Saint-Martin. Pensez à faire une pause eau toutes les 30 minutes.",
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
            id = "badge_thabor",
            title = "Explorateur du Thabor",
            emoji = "🌹",
            description = "Valider 3 check-ins au Parc du Thabor",
            targetParkKey = "thabor",
            requiredCount = 3
        ),
        ParkBadge(
            id = "badge_gayeulles",
            title = "Habitué des Gayeulles",
            emoji = "🌲",
            description = "Valider 3 check-ins au Parc des Gayeulles",
            targetParkKey = "gayeulles",
            requiredCount = 3
        ),
        ParkBadge(
            id = "badge_prairies",
            title = "Roi des Prairies Saint-Martin",
            emoji = "🏞️",
            description = "Valider 3 check-ins aux Prairies Saint-Martin",
            targetParkKey = "prairies",
            requiredCount = 3
        ),
        ParkBadge(
            id = "badge_apigne",
            title = "Nageur d'Apigné",
            emoji = "🏊",
            description = "Valider 2 check-ins à l'Étang d'Apigné",
            targetParkKey = "apigne",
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
