package com.example.data

import com.example.model.*
import com.example.ui.UserProfileData
import kotlin.math.roundToInt

object ExtendedDogDateData {

    // ============================================================
    // 1. VITRINE CHIENS DE REFUGE À ADOPTER (AUCUNE DONNÉE FICTIVE)
    // ============================================================
    val SHELTER_ADOPTABLE_DOGS: List<ShelterAdoptableDog> = emptyList()

    val ILLE_ET_VILAINE_SHELTERS: List<ShelterDirectoryEntry> = emptyList()
    val FRANCE_SHELTERS: List<ShelterDirectoryEntry> get() = ILLE_ET_VILAINE_SHELTERS

    // ============================================================
    // 2. PARRAINAGE / CO-PROMENADE RÉGULIÈRE DE QUARTIER
    // ============================================================
    val INITIAL_CO_WALK_REQUESTS: List<NeighborhoodCoWalkRequest> = emptyList()

    val INITIAL_TIME_CREDITS: List<TimeCreditTransaction> = emptyList()

    // ============================================================
    // 3. MINI-JEU BRISE-GLACE « TU PRÉFÈRES… »
    // ============================================================
    val WOULD_YOU_RATHER_QUESTIONS: List<WouldYouRatherQuestion> = listOf(
        WouldYouRatherQuestion(
            id = "wyr_1",
            optionA = "Balade en forêt sous la pluie battante 🌧️🌲",
            optionB = "Chocolat chaud en café dog-friendly bien au chaud ☕🐾",
            categoryEmoji = "🌦️"
        ),
        WouldYouRatherQuestion(
            id = "wyr_2",
            optionA = "Chien autorisé sur le lit et le canapé 🛋️",
            optionB = "Panier royal strictement au pied du lit 🛏️",
            categoryEmoji = "🏠"
        ),
        WouldYouRatherQuestion(
            id = "wyr_3",
            optionA = "Sortie matinale à 7h au lever du soleil 🌅",
            optionB = "Dernière balade tranquille à 22h sous les étoiles 🌙",
            categoryEmoji = "⏰"
        ),
        WouldYouRatherQuestion(
            id = "wyr_4",
            optionA = "Chien ultra sportif pour du canicross 🏃",
            optionB = "Chien pépère fan de pique-nique au parc 🧺",
            categoryEmoji = "⚡"
        ),
        WouldYouRatherQuestion(
            id = "wyr_5",
            optionA = "Week-end road-trip en van avec toutou 🚐",
            optionB = "Gîte cosy au bord de la mer ou à la montagne 🌊",
            categoryEmoji = "🧳"
        ),
        WouldYouRatherQuestion(
            id = "wyr_6",
            optionA = "Apprendre 10 tours rigolos à son chien 🎪",
            optionB = "Travailler uniquement le calme et la zénitude 🧘",
            categoryEmoji = "🎓"
        )
    )

    // ============================================================
    // 4. COUCHES SAISONNIÈRES DE VIGILANCE (CARTE)
    // ============================================================
    val SEASONAL_VIGILANCE_ZONES: List<SeasonalVigilanceZone> = listOf(
        SeasonalVigilanceZone(
            id = "vig_chasse_foret_france",
            title = "Période de Chasse (Battues week-end & jeudi)",
            emoji = "🦌",
            category = "Chasse",
            activePeriod = "Septembre à Février",
            sector = "Forêts, bois et campagnes partout en France",
            riskLevel = "Élevé (matinées)",
            advice = "Équipez votre chien d'un gilet ou collier fluo, restez sur les grands axes balisés et tenez-le en longe si des panneaux « Chasse en cours » sont posés.",
            colorHex = 0xFFD84315
        ),
        SeasonalVigilanceZone(
            id = "vig_tiques_prairies",
            title = "Pic de Tiques & Aoûtats (Hautes herbes)",
            emoji = "🕷️",
            category = "Tiques",
            activePeriod = "Mars à Novembre",
            sector = "Parcs boisés, prairies & hautes herbes",
            riskLevel = "Modéré à Élevé",
            advice = "Vérifiez antiparasitaire à jour et inspectez oreilles, cou, aisselles et entre les coussinets au retour. Gardez un tire-tique dans la pochette laisse.",
            colorHex = 0xFF6D4C41
        ),
        SeasonalVigilanceZone(
            id = "vig_nidification_berges",
            title = "Zones de Nidification (Laisse obligatoire)",
            emoji = "🦆",
            category = "Nidification",
            activePeriod = "15 Avril au 15 Juillet",
            sector = "Étangs, rivières, lacs & littoraux",
            riskLevel = "Sensible (faune)",
            advice = "Respectez les roselières et gardez les chiens en laisse près des berges pour protéger les couvées d'oiseaux d'eau et éviter les amendes.",
            colorHex = 0xFF2E7D32
        )
    )

    // ============================================================
    // 5. DÉFIS MENSUELS & WAZE INITIAL
    // ============================================================
    val INITIAL_MONTHLY_CHALLENGES: List<MonthlyChallenge> = listOf(
        MonthlyChallenge(
            id = "chal_parks",
            title = "Explorateur des Parcs de France",
            emoji = "🌳",
            description = "Validez un check-in dans 5 spots différents ce mois-ci",
            targetCount = 5,
            currentProgress = 0,
            badgeReward = "Badge « Éclaireur France »",
            rankSummary = "Défi mensuel personnel"
        ),
        MonthlyChallenge(
            id = "chal_km",
            title = "Objectif 30 km de pattes",
            emoji = "👟",
            description = "Cumulez 30 km enregistrés avec le Traceur GPS de balade",
            targetCount = 30,
            currentProgress = 0,
            badgeReward = "Badge « Mollets d'Acier »",
            rankSummary = "Suivi réel via votre traceur GPS"
        ),
        MonthlyChallenge(
            id = "chal_solidarity",
            title = "Cœur Solidaire",
            emoji = "💚",
            description = "Participez à 2 marches solidaires ou parrainages de quartier",
            targetCount = 2,
            currentProgress = 0,
            badgeReward = "Badge « Ange Gardien Canin »",
            rankSummary = "Défi entraide locale"
        ),
        MonthlyChallenge(
            id = "chal_waze",
            title = "Sentinelle des Balades",
            emoji = "🛡️",
            description = "Partagez 3 infos utiles sur la carte (fontaine, danger, avis boucle)",
            targetCount = 3,
            currentProgress = 0,
            badgeReward = "Badge « Guide Local Fiable »",
            rankSummary = "Partagez des infos utiles avec la communauté"
        )
    )

    val INITIAL_WAZE_REPORTS: List<WazeMapReport> = emptyList()

    // ============================================================
    // 6. BASE TOXICITÉ ALIMENTAIRE & PLANTES (« PEUT-IL MANGER ÇA ? »)
    // ============================================================
    val FOOD_TOXICITY_DATABASE: List<FoodToxicityItem> = listOf(
        FoodToxicityItem("tox_choco", "Chocolat (noir, lait, cacao)", "Aliment", ToxicityLevel.TOXIC_URGENT, "Vomissements, tremblements, tachycardie, convulsions.", "Contient de la théobromine mortelle. Appelez immédiatement le vétérinaire ou le centre antipoison avec le poids du chien et le % de cacao."),
        FoodToxicityItem("tox_raisin", "Raisin (frais ou sec)", "Aliment", ToxicityLevel.TOXIC_URGENT, "Vomissements, léthargie, insuffisance rénale aiguë en 24–48h.", "Même une petite poignée peut être fatale. Urgence vétérinaire immédiate."),
        FoodToxicityItem("tox_oignon", "Oignon, Ail, Échalote, Poireau", "Aliment", ToxicityLevel.TOXIC_URGENT, "Pâleur des gencives, faiblesse, urines foncées (anémie).", "Toxique cru, cuit ou en poudre. Contacter un vétérinaire rapidement."),
        FoodToxicityItem("tox_xylitol", "Xylitol (E967 · chewing-gum, sans sucre)", "Aliment", ToxicityLevel.TOXIC_URGENT, "Hypoglycémie foudroyante en 15–30 min, convulsions, atteinte hépatique.", "Urgence absolue : chaque minute compte, direction clinique 24/7."),
        FoodToxicityItem("tox_avocat", "Avocat (noyau, peau, chair)", "Aliment", ToxicityLevel.TOXIC_URGENT, "Troubles digestifs graves, risque d'occlusion par le noyau.", "Contient de la persine. Éviter totalement."),
        FoodToxicityItem("tox_macadamia", "Noix de macadamia", "Aliment", ToxicityLevel.TOXIC_URGENT, "Faiblesse des pattes arrière, fièvre, tremblements.", "Consulter un vétérinaire sans tarder."),
        FoodToxicityItem("tox_pate_crue", "Pâte à pain / brioche crue (levure)", "Aliment", ToxicityLevel.TOXIC_URGENT, "Gonflement de l'estomac, intoxication éthylique.", "Fermente dans l'estomac chaud : urgence vétérinaire."),
        FoodToxicityItem("tox_cafe", "Café, Thé, Boissons énergisantes", "Aliment", ToxicityLevel.TOXIC_URGENT, "Agitation extrême, rythme cardiaque élevé, convulsions.", "Urgence vétérinaire selon la quantité ingérée."),
        FoodToxicityItem("tox_os_cuits", "Os cuits (poulet, lapin, porc)", "Aliment", ToxicityLevel.TOXIC_URGENT, "Perforation digestive, étouffement, constipation sévère.", "Les os cuits deviennent cassants et coupants. Surveiller étroitement ou consulter."),
        FoodToxicityItem("tox_muguet", "Muguet, Laurier-rose, If, Dieffenbachia", "Plante", ToxicityLevel.TOXIC_URGENT, "Bave abondante, vomissements, troubles cardiaques graves.", "Plantes hautement cardiotoxiques : rincer la gueule et appeler le vétérinaire."),
        FoodToxicityItem("tox_glands", "Glands de chêne & Marrons d'Inde", "Plante", ToxicityLevel.TOXIC_URGENT, "Vomissements, diarrhées hémorragiques, occlusion intestinale.", "Très fréquents dans les parcs à l'automne : consulter si ingestion."),
        FoodToxicityItem("tox_limace", "Anti-limaces (Métaldéhyde) & Mort-aux-rats", "Produit", ToxicityLevel.TOXIC_URGENT, "Convulsions violentes ou hémorragies différées.", "Urgence vitale immédiate : prenez la boîte/photo et filez chez le véto."),
        FoodToxicityItem("tox_lactose", "Lait de vache & Fromages très salés", "Aliment", ToxicityLevel.CAUTION, "Diarrhées, ballonnements (intolérance au lactose).", "Éviter le lait ; un minuscule cube d'emmental nature occasionnel reste toléré."),
        FoodToxicityItem("tox_pomme_terre", "Pomme de terre crue / germée", "Aliment", ToxicityLevel.CAUTION, "Troubles digestifs et neurologiques (solanine).", "Uniquement bien cuite sans sel ni beurre."),
        FoodToxicityItem("tox_noix", "Noix, Amandes, Cacahuètes salées", "Aliment", ToxicityLevel.CAUTION, "Troubles digestifs, risque de pancréatite (trop gras/salé).", "Éviter en friandise."),
        FoodToxicityItem("safe_carotte", "Carotte (crue ou cuite)", "Aliment", ToxicityLevel.SAFE, "Aucun si coupée en bâtonnets adaptés.", "Excellente friandise saine, peu calorique et bonne pour les dents."),
        FoodToxicityItem("safe_courgette", "Courgette, Haricot vert, Concombre", "Aliment", ToxicityLevel.SAFE, "Aucun (sans assaisonnement).", "Très appréciés en complément léger ou coupe-faim."),
        FoodToxicityItem("safe_pomme", "Pomme (SANS pépins ni trognon)", "Aliment", ToxicityLevel.SAFE, "Attention : retirer absolument les pépins et le cœur.", "Quartiers frais riches en fibres et vitamines."),
        FoodToxicityItem("safe_banane", "Banane (petits morceaux)", "Aliment", ToxicityLevel.SAFE, "Riche en sucre : à donner avec modération.", "Super récompense ponctuelle."),
        FoodToxicityItem("safe_myrtille", "Myrtilles & Fraises (lavées)", "Aliment", ToxicityLevel.SAFE, "Aucun en petite quantité.", "Antioxydants naturels très appréciés."),
        FoodToxicityItem("safe_poulet", "Blanc de poulet / dinde cuit nature (SANS os)", "Aliment", ToxicityLevel.SAFE, "Vérifier l'absence totale d'os et d'épices/oignon.", "Idéal en friandise d'éducation de haute valeur."),
        FoodToxicityItem("safe_saumon", "Saumon bien cuit sans arêtes", "Aliment", ToxicityLevel.SAFE, "Jamais cru (risque parasitaire) ni fumé (trop salé).", "Excellent apport en oméga-3 pour le poil.")
    )

    // ============================================================
    // 7. FICHES D'ÉDUCATION POSITIVE PROGRESSIVES
    // ============================================================
    val POSITIVE_TRAINING_MODULES: List<PositiveTrainingModule> = listOf(
        PositiveTrainingModule(
            id = "train_recall",
            title = "Rappel Fiable en Extérieur",
            emoji = "📣",
            difficulty = "Essentiel · Niveau 1 à 3",
            durationTip = "5 min × 2 fois par jour",
            goal = "Obtenir un retour joyeux et immédiat, même en présence d'autres chiens ou d'odeurs.",
            steps = listOf(
                TrainingStepItem("rec_1", "1. Associer le prénom + mot signal à un jackpot", "À la maison sans distraction, dites « [Nom], viens ! » et offrez 3 mini-friandises très appétentes (poulet/fromage)."),
                TrainingStepItem("rec_2", "2. Répéter en longe de 5–10 m dans un parc calme", "Appelez quand il regarde déjà vers vous ; récompensez généreusement et relâchez-le jouer ensuite (ne rattachez pas systématiquement !)."),
                TrainingStepItem("rec_3", "3. Augmenter progressivement les distractions", "Pratiquez à distance croissante d'autres chiens, puis gardez un jouet couineur en réserve pour les rappels d'urgence.")
            )
        ),
        PositiveTrainingModule(
            id = "train_leash",
            title = "Marche en Laisse Détendue",
            emoji = "🦮",
            difficulty = "Quotidien · Niveau 1 à 2",
            durationTip = "10 min par balade",
            goal = "Marcher sans tension dans le bras tout en laissant le chien renifler sereinement.",
            steps = listOf(
                TrainingStepItem("lsh_1", "1. Récompenser la « zone magique » près de la jambe", "Chaque fois que la laisse forme un « U » détendu, félicitez calmement et donnez une friandise près de votre genou."),
                TrainingStepItem("lsh_2", "2. Devenir un « arbre immobile » quand il tire", "Dès que la laisse se tend, stoppez sans tirer en arrière ni crier. Reprenez la marche uniquement quand le chien relâche la tension."),
                TrainingStepItem("lsh_3", "3. Alterner marche au pied et « Tu vas sentir ! »", "Autorisez régulièrement des pauses reniflage sur commande : renifler fatigue mentalement et diminue l'excitation.")
            )
        ),
        PositiveTrainingModule(
            id = "train_alone",
            title = "Apprentissage de la Solitude Sereine",
            emoji = "🏡",
            difficulty = "Prévention SPA · Niveau 2",
            durationTip = "Progression douce sur 2–3 semaines",
            goal = "Éviter pleurs, aboiements et destructions lorsque vous quittez le logement.",
            steps = listOf(
                TrainingStepItem("aln_1", "1. Dépense physique et mentale avant le départ", "Une vraie balade de flair de 30 min avant de partir favorise un sommeil profond pendant votre absence."),
                TrainingStepItem("aln_2", "2. Départs et retours banalisés (micro-absences)", "Prenez clés/manteau sans partir, puis sortez 30 sec, 2 min, 5 min, 15 min avec un tapis de léchage ou Kong garni."),
                TrainingStepItem("aln_3", "3. Installer une zone refuge apaisante", "Laissez un vêtement portant votre odeur et évitez les grands discours émouvants au moment de passer la porte.")
            )
        ),
        PositiveTrainingModule(
            id = "train_crossing",
            title = "Croisement Calme avec d'autres Chiens",
            emoji = "🤝",
            difficulty = "Socialisation · Niveau 2",
            durationTip = "À chaque sortie au parc",
            goal = "Passer près d'un congénère sans aboyer, fixer ni sauter au bout de la laisse.",
            steps = listOf(
                TrainingStepItem("crs_1", "1. Créer une courbe de sécurité (jamais face-à-face)", "Déviez légèrement en arc de cercle pour offrir 3 à 5 m d'espace et garder la laisse souple."),
                TrainingStepItem("crs_2", "2. Jeu du « Regarde-moi / Tu as vu ? »", "Dès qu'il aperçoit l'autre chien sans réagir, dites « Oui ! » et donnez une friandise au sol ou à hauteur des yeux."),
                TrainingStepItem("crs_3", "3. Respecter son seuil de tolérance (Ruban Jaune)", "S'il fixe ou aboie, éloignez-vous calmement sans gronder : la distance était juste trop courte aujourd'hui.")
            )
        )
    )

    // ============================================================
    // 8. CHECKLIST VALISE VACANCES & TRAJET
    // ============================================================
    val DEFAULT_TRAVEL_CHECKLIST: List<TravelChecklistItem> = listOf(
        TravelChecklistItem("trv_1", "Carnet de santé / Passeport européen & vaccins à jour", "🩺", "Obligatoire en train, camping, pension et à l'étranger"),
        TravelChecklistItem("trv_2", "Numéro ICAD vérifié + médaille avec 06 gravé au collier", "🏷️", "Vérifiez votre adresse de vacances sur i-cad.fr avant de partir"),
        TravelChecklistItem("trv_3", "Croquettes pesées + 2 jours de marge + friandises", "🥣", "Évitez tout changement brusque d'alimentation en voyage"),
        TravelChecklistItem("trv_4", "Gamelle de voyage pliable + 2 L d'eau fraîche", "💧", "Pauses hydratation toutes les 2 heures sur la route"),
        TravelChecklistItem("trv_5", "Harnais de sécurité voiture / Caisse / Muselière train SNCF", "🚆", "La muselière souple est demandée dans les transports en commun"),
        TravelChecklistItem("trv_6", "Trousse anti-tiques, sérum physiologique, compresses & bande", "🩹", "Indispensable après les balades en forêt ou plage"),
        TravelChecklistItem("trv_7", "Sacs à déjections + serviette microfibre pattes", "🧻", "Pour garder gîtes, voitures et cafés impeccables"),
        TravelChecklistItem("trv_8", "Panier / plaid familier + jouet fétiche rassurant", "🧸", "Repère olfactif précieux pour dormir sereinement ailleurs"),
        TravelChecklistItem("trv_9", "Ordonnances en cours + coordonnées du vétérinaire sur place", "🏥", "Repérez la clinique d'urgence du lieu de vacances d'avance")
    )

    // ============================================================
    // FONCTIONS MÉTIER PURES (AFFINITÉS, QUIZ RACE, BOUCLE, EXPORTS)
    // ============================================================

    fun computeAffinityBreakdown(
        user: UserProfileData,
        target: DatingProfile
    ): AffinityBreakdown {
        val reasons = mutableListOf<String>()
        var score = 58

        val sharedSlots = user.walkTimeSlots.intersect(target.human.walkTimeSlots.toSet())
        if (sharedSlots.isNotEmpty()) {
            score += (sharedSlots.size * 7).coerceAtMost(14)
            reasons.add("Mêmes créneaux : ${sharedSlots.joinToString(", ") { it.shortLabel }}")
        }

        if (user.hasPet) {
            if (user.dogPlayStyle == target.dog.playStyle) {
                score += 10
                reasons.add("Style de jeu identique (${target.dog.playStyle.label})")
            } else if (user.dogEnergy == target.dog.energy) {
                score += 7
                reasons.add("Même niveau d'énergie (${target.dog.energy.label})")
            }
        } else {
            score += 8
            reasons.add("Ouvert aux binômes sans animal / co-balades")
        }

        if (target.human.distanceKm <= 1.5) {
            score += 10
            reasons.add("Très proche (${String.format("%.1f", target.human.distanceKm)} km)")
        } else if (target.human.distanceKm <= 3.5) {
            score += 6
            reasons.add("À proximité (${String.format("%.1f", target.human.distanceKm)} km)")
        }

        val userSpotKey = user.favoriteWalkSpot.lowercase()
        val matchingSpot = target.human.favoriteSpots.firstOrNull { spot ->
            val words = spot.lowercase().split(" ").filter { it.length > 4 }
            words.any { userSpotKey.contains(it) }
        }
        if (matchingSpot != null) {
            score += 8
            reasons.add("Spot commun : $matchingSpot")
        }

        if (target.human.isFlashWalkActive()) {
            score += 4
            reasons.add("Dispo Flash Walk maintenant ⚡")
        }

        if (reasons.isEmpty()) {
            reasons.add("Profil local vérifié à ${target.human.city}")
        }

        return AffinityBreakdown(
            totalPercent = score.coerceIn(60, 99),
            reasons = reasons.distinct().take(4)
        )
    }

    fun computeIdealDogProfile(
        housing: String, // "APPARTEMENT", "MAISON_JARDIN"
        dailyWalkMinutes: Int, // 30, 60, 120
        activityLevel: String, // "CALME", "MODERE", "SPORTIF"
        hasYoungKidsOrCats: Boolean,
        isFirstDog: Boolean
    ): IdealDogRecommendation {
        return when {
            dailyWalkMinutes <= 40 || activityLevel == "CALME" -> IdealDogRecommendation(
                title = "Compagnon Calme & Posé (Idéal adulte de refuge)",
                energyMatch = "Énergie douce · Petites balades régulières + câlins",
                recommendedSize = "Petit à Moyen (4 à 18 kg)",
                recommendedAge = "Adulte 3–8 ans ou Senior (déjà propre et calme)",
                suggestedProfiles = listOf(
                    "Cavalier King Charles / Bichon / Bouledogue Français",
                    "Caniche nain ou moyen (affectueux, peu de perte de poils)",
                    "Chien adulte calme en refuge SPA (tempérament déjà connu)"
                ),
                breedsToAvoid = listOf(
                    "Malinois, Border Collie, Husky, Jack Russell (besoin de dépense intense)",
                    "Chiot hyperactif si peu de temps pour la propreté"
                ),
                explanation = if (housing == "APPARTEMENT") {
                    "En appartement avec un rythme calme, un chien adulte posé ou de petit/moyen gabarit s'épanouira bien mieux qu'un chien de travail."
                } else {
                    "Même avec un jardin, privilégiez un tempérament doux qui profite de sorties tranquilles sans frustration."
                }
            )

            activityLevel == "SPORTIF" && dailyWalkMinutes >= 90 -> IdealDogRecommendation(
                title = "Partenaire Sportif & Aventurier",
                energyMatch = "Énergie haute · Canicross, rando & agilité",
                recommendedSize = "Moyen à Grand (18 à 35 kg)",
                recommendedAge = "Jeune adulte (1 à 4 ans) ou chiot si expérience",
                suggestedProfiles = listOf(
                    "Berger Australien / Golden Retriever / Labrador sportif",
                    "Braque / Setter / Chien courant (pour coureurs réguliers)",
                    if (!isFirstDog) "Border Collie ou Malinois (si stimulation mentale quotidienne)" else "Croisé Berger dynamique en refuge"
                ),
                breedsToAvoid = listOf(
                    "Races brachycéphales (Carlin, Bouledogue) peu adaptées au sport intense"
                ),
                explanation = "Votre grande disponibilité (1h30+/jour) et votre profil sportif permettent d'offrir un vrai défouloir à un chien actif."
            )

            else -> IdealDogRecommendation(
                title = "Compagnon Polyvalent & Familial",
                energyMatch = "Énergie équilibrée · Balades quotidiennes + jeux au parc",
                recommendedSize = "Petit à Moyen-Grand (10 à 25 kg)",
                recommendedAge = "Adulte (2–5 ans) ou chiot si foyer disponible",
                suggestedProfiles = listOf(
                    if (hasYoungKidsOrCats) "Golden Retriever, Labrador, Cavalier King Charles, Caniche" else "Cocker Spaniel, Beagle, Berger des Shetland, Épagneul",
                    "Croisé de refuge sociable testé avec enfants/congénères"
                ),
                breedsToAvoid = listOf(
                    if (isFirstDog) "Chiens de garde/primitifs têtus (Akita, Kangal, Malinois de lignée travail)" else "Races incompatibles avec vos chats/enfants sans socialisation"
                ),
                explanation = buildString {
                    append("Votre équilibre entre sorties et vie à la maison convient à une grande majorité de chiens sociables. ")
                    if (hasYoungKidsOrCats) {
                        append("Avec enfants ou chats, privilégiez un chien au passé connu en refuge ou une lignée douce.")
                    }
                }
            )
        }
    }

    fun generateCustomWalkLoop(
        durationMinutes: Int,
        dogProfileMode: String // "CHIOT", "SENIOR", "EQUILIBRE", "TRES_ACTIF"
    ): CustomLoopSuggestion {
        val paceKmH = when (dogProfileMode) {
            "CHIOT" -> 2.8
            "SENIOR" -> 2.6
            "TRES_ACTIF" -> 4.8
            else -> 3.8
        }
        val distKm = ((durationMinutes / 60.0) * paceKmH * 10.0).roundToInt() / 10.0

        return when (dogProfileMode) {
            "CHIOT" -> CustomLoopSuggestion(
                title = "Boucle Douce Découverte Chiot",
                spotName = "Parc urbain calme (allées ombragées)",
                durationMinutes = durationMinutes.coerceAtMost(35),
                distanceKm = distKm.coerceAtMost(1.8),
                terrainSummary = "Plat, graviers stables, sans escaliers raides",
                highlights = listOf(
                    "Fontaine d'eau potable à proximité",
                    "Bancs fréquents pour pauses observation",
                    "Socialisation douce à distance"
                ),
                safetyTip = "Règle des 5 min par mois d'âge : évitez les longs trajets et les sauts pour protéger ses articulations."
            )
            "SENIOR" -> CustomLoopSuggestion(
                title = "Boucle Confort & Ombre Senior",
                spotName = "Jardin arboré & berges calmes",
                durationMinutes = durationMinutes.coerceAtMost(45),
                distanceKm = distKm.coerceAtMost(2.2),
                terrainSummary = "Terrain très plat, 80 % ombragé, revêtement souple",
                highlights = listOf(
                    "Nombreux bancs de repos toutes les 5 min",
                    "Fraîcheur du bassin & points d'eau",
                    "Zone calme sans vélos rapides"
                ),
                safetyTip = "Laissez-le dicter son rythme et renifler tranquillement : la stimulation olfactive le comble sans fatiguer ses hanches."
            )
            "TRES_ACTIF" -> CustomLoopSuggestion(
                title = "Grande Boucle Sportive & Liberté",
                spotName = "Forêt, grand parc naturel ou sentiers",
                durationMinutes = durationMinutes,
                distanceKm = distKm,
                terrainSummary = "Sous-bois, sentiers terre/herbe, clairières étendues",
                highlights = listOf(
                    "Zone sans laisse autorisée en clairière",
                    "Points d'eau naturels & ruisseaux",
                    "Relief léger idéal pour longe ou footing"
                ),
                safetyTip = "Prévoyez une longe de 10 m et de l'eau fraîche (pensez aux tiques en sous-bois d'avril à octobre)."
            )
            else -> CustomLoopSuggestion(
                title = "Boucle Équilibrée Parc & Berges",
                spotName = "Parc naturel & chemin de halage / berges",
                durationMinutes = durationMinutes,
                distanceKm = distKm,
                terrainSummary = "Mixte halage stabilisé + prairies herbeuses",
                highlights = listOf(
                    "Alternance ombre et prairies dégagées",
                    "Distributeurs de sacs aux entrées",
                    "Atmosphère conviviale pour croiser des binômes"
                ),
                safetyTip = "Sur le halage partagé avec les vélos, gardez la laisse courte à l'approche des cyclistes."
            )
        }
    }

    fun buildDigitalDogIdText(user: UserProfileData, dog: DogProfile?): String {
        val activeDog = dog ?: user.allDogs.firstOrNull()
        val dogName = activeDog?.name?.ifBlank { "Mon chien" } ?: user.dogName.ifBlank { "Mon chien" }
        val breed = activeDog?.let {
            if (it.breed == DogBreed.NON_REPERTORIE && it.customBreedName.isNotBlank()) it.customBreedName else it.breed.displayName
        } ?: user.dogBreed.displayName
        val icad = user.carePassport.icadNumber.ifBlank { activeDog?.icadNumber ?: user.dogIcadNumber }
        val weight = activeDog?.weightKg ?: user.dogWeightKg
        val isVacc = activeDog?.isVaccinated ?: user.isDogVaccinated
        return buildString {
            append("🪪 CARTE D'IDENTITÉ CANINE NUMÉRIQUE · DogDate\n")
            append("══════════════════════════════\n")
            append("🐕 Chien : $dogName ($breed)\n")
            append("📏 Poids : ${String.format("%.1f", weight)} kg · ${activeDog?.gender ?: user.dogGender}\n")
            append("🏷️ Puce ICAD : ${icad.ifBlank { "À renseigner" }}\n")
            append("💉 Vaccins : ${if (isVacc) "À jour ✅" else "Rappel requis ⚠️"}\n")
            append("👤 Maître : ${user.firstName} ${user.lastName} (${user.locality})\n")
            if (user.phoneNumber.isNotBlank()) append("📞 Tél. Maître : ${user.phoneNumber}\n")
            if (user.carePassport.vetName.isNotBlank()) {
                append("🏥 Vétérinaire : ${user.carePassport.vetName} (${user.carePassport.vetPhone})\n")
            }
            if (user.carePassport.allergies.isNotBlank()) {
                append("⚠️ Allergies : ${user.carePassport.allergies}\n")
            }
            append("🆘 Urgences : contactez votre vétérinaire habituel")
        }
    }

    fun computeProRevenueSummary(appointments: List<ProAppointment>): ProRevenueSummary {
        val completed = appointments.filter { it.status == ProAppointmentStatus.TERMINE }
        val active = appointments.filter {
            it.status == ProAppointmentStatus.CONFIRME || it.status == ProAppointmentStatus.EN_COURS
        }
        val revenue = completed.sumOf { appt ->
            val digits = Regex("""\d+""").find(appt.priceLabel)?.value?.toIntOrNull()
            digits ?: when (appt.serviceType) {
                PetSittingServiceType.PROMENADE_PRO -> 15
                PetSittingServiceType.VISITE_DOMICILE -> 18
                PetSittingServiceType.GARDE_SOIREE -> 25
                PetSittingServiceType.GARDE_DOMICILE -> 32
                PetSittingServiceType.GARDE_JOURNEE -> 28
                PetSittingServiceType.PENSION_FAMILIALE -> 35
            }
        }
        val hours = completed.sumOf { appt ->
            when (appt.serviceType) {
                PetSittingServiceType.PROMENADE_PRO -> 0.75
                PetSittingServiceType.VISITE_DOMICILE -> 0.5
                PetSittingServiceType.GARDE_SOIREE -> 3.5
                PetSittingServiceType.GARDE_DOMICILE -> 4.0
                PetSittingServiceType.GARDE_JOURNEE -> 6.0
                PetSittingServiceType.PENSION_FAMILIALE -> 8.0
            }
        }
        return ProRevenueSummary(
            totalAppointments = appointments.size,
            completedCount = completed.size,
            ongoingOrConfirmedCount = active.size,
            estimatedHours = (hours * 10.0).roundToInt() / 10.0,
            estimatedRevenueEur = revenue
        )
    }

    fun buildProRevenueCsv(businessName: String, appointments: List<ProAppointment>): String {
        return buildString {
            append("Date;Créneau;Client;Chien;Service;Statut;Tarif;Secteur\n")
            appointments.forEach { a ->
                append("${a.dateDisplay};${a.timeSlot};${a.clientName};${a.dogName};${a.serviceType.label};${a.status.label};${a.priceLabel};${a.sector}\n")
            }
            val summary = computeProRevenueSummary(appointments)
            append("\nTOTAL ($businessName);Terminés=${summary.completedCount};Heures=${summary.estimatedHours}h;CA Estimé=${summary.estimatedRevenueEur}€\n")
        }
    }

    // ============================================================
    // 6. GARDE EN SOIRÉE / ABSENCES & BIEN-ÊTRE ANIMAL
    // ============================================================
    val EVENING_SITTING_OCCASIONS: List<SittingOccasionPreset> = listOf(
        SittingOccasionPreset(
            id = "soiree_resto",
            label = "Soirée / Resto",
            emoji = "🍽️",
            defaultSchedule = "Ce soir 19h30 - 00h30",
            tip = "Sortie hygiénique vers 22h et repas du soir respecté à l'heure habituelle."
        ),
        SittingOccasionPreset(
            id = "cine_concert",
            label = "Ciné / Concert",
            emoji = "🎬",
            defaultSchedule = "Vendredi 20h00 - 23h45",
            tip = "Présence rassurante au calme pendant que vous profitez de votre sortie."
        ),
        SittingOccasionPreset(
            id = "travail_rdv",
            label = "Travail / RDV",
            emoji = "💼",
            defaultSchedule = "Demain 17h30 - 21h30",
            tip = "Idéal en cas de réunion tardive, déplacement pro ou rendez-vous médical."
        ),
        SittingOccasionPreset(
            id = "imprevu_urgence",
            label = "Imprévu / Urgence",
            emoji = "⚡",
            defaultSchedule = "Dès que possible (2h à 4h)",
            tip = "Relais rapide entre voisins de confiance ou pet-sitters disponibles."
        ),
        SittingOccasionPreset(
            id = "nuit_tardive",
            label = "Nuit / Retour tardif",
            emoji = "🌙",
            defaultSchedule = "Soirée + Nuit jusqu'à demain matin",
            tip = "Sommeil paisible avec panier habituel, dernière balade tardive et sortie matinale."
        )
    )

    val ANIMAL_WELLBEING_BENEFITS: List<WellbeingBenefitItem> = listOf(
        WellbeingBenefitItem(
            id = "pet_no_loneliness",
            emoji = "💛",
            title = "Zéro solitude ni anxiété de séparation",
            description = "Votre chien évite les aboiements, le stress ou l'ennui liés aux longues heures seul le soir."
        ),
        WellbeingBenefitItem(
            id = "pet_routine",
            emoji = "⏰",
            title = "Routine alimentaire & sortie tardive préservées",
            description = "Repas servis à l'heure, eau fraîche renouvelée et dernière promenade hygiénique respectée."
        ),
        WellbeingBenefitItem(
            id = "pet_comfort",
            emoji = "🛋️",
            title = "Présence apaisante, câlins & sécurité affective",
            description = "À votre domicile ou dans un foyer calme, l'animal garde ses repères olfactifs et reste détendu."
        ),
        WellbeingBenefitItem(
            id = "pet_enrichment",
            emoji = "🧩",
            title = "Stimulation douce & socialisation choisie",
            description = "Jeux de flair, mastication ou balade tranquille selon son âge, son énergie et son ruban jaune."
        )
    )

    val OWNER_WELLBEING_BENEFITS: List<WellbeingBenefitItem> = listOf(
        WellbeingBenefitItem(
            id = "owner_guilt_free",
            emoji = "🌿",
            title = "Profiter de vos soirées sans culpabilité",
            description = "Restaurant, ciné, concert ou soirée entre amis sans garder les yeux rivés sur l'horloge."
        ),
        WellbeingBenefitItem(
            id = "owner_peace_of_mind",
            emoji = "🛡️",
            title = "Sérénité totale & nouvelles en direct",
            description = "Messages, photos rassurantes et accès au Passeport de garde (véto, allergies, habitudes)."
        ),
        WellbeingBenefitItem(
            id = "owner_unexpected_ready",
            emoji = "⚡",
            title = "Réactivité en cas d'imprévu ou d'horaire tardif",
            description = "Une solution locale fiable partout en France même pour un déplacement, une garde ou un retard."
        ),
        WellbeingBenefitItem(
            id = "helper_shared_joy",
            emoji = "🤝",
            title = "Complicité canine & entraide de quartier",
            description = "Pour ceux qui proposent de garder : moments de tendresse, balade joyeuse et solidarité locale."
        )
    )

    val EVENING_CARE_CHECKLIST: List<String> = listOf(
        "Laisser la ration du soir dosée & de l'eau fraîche 🥣",
        "Partager le Passeport Santé (véto, allergies, traitement) 🪪",
        "Préparer laisse, harnais, jouet doudou & sacs 🦮",
        "Préciser le niveau de sociabilité (Ruban Jaune) & ordres connus 🎗️",
        "Confirmer l'heure estimée de retour & un contact d'urgence 📞"
    )
}

