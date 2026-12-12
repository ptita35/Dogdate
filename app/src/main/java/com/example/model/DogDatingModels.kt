package com.example.model

enum class DogBreed(val displayName: String, val emoji: String) {
    GOLDEN_RETRIEVER("Golden Retriever", "🦮"),
    BERGER_AUSTRALIEN("Berger Australien", "🐕"),
    BOULEDOGUE_FRANCAIS("Bouledogue Français", "🐶"),
    BORDER_COLLIE("Border Collie", "🐕‍🦺"),
    LABRADOR("Labrador Retriever", "🦮"),
    SHIBA_INU("Shiba Inu", "🦊"),
    TECKEL("Teckel", "🌭"),
    SAMOYEDE("Samoyède", "🐻‍❄️"),
    BEAGLE("Beagle", "🐶"),
    CAVALIER_KING_CHARLES("Cavalier King Charles", "🐕"),
    BERGER_ALLEMAND("Berger Allemand", "🐺"),
    CORGI("Welsh Corgi", "🦊"),
    SPITZ_NAIN("Spitz Nain (Pomeranian)", "🐾"),
    CROISE("Croisé / Autre race", "🐾"),
    NON_REPERTORIE("Non répertorié", "🐾")
}

enum class DogSize(val label: String, val weightInfo: String) {
    PETIT("Petit", "< 10 kg"),
    MOYEN("Moyen", "10 - 25 kg"),
    GRAND("Grand", "> 25 kg")
}

enum class DogEnergy(val label: String, val emoji: String) {
    CALME("Calme / Tranquille", "🛋️"),
    EQUILIBRE("Modéré / Équilibré", "🐕"),
    TRES_ACTIF("Infatigable / Énergique", "⚡")
}

enum class UserGender(val label: String, val emoji: String) {
    FEMME("Femme", "👩"),
    HOMME("Homme", "👨"),
    NON_BINAIRE("Non-binaire", "🧑")
}

enum class DatingIntent(val label: String, val emoji: String, val badgeColorHex: Long) {
    COUPLE("Recherche conjoint(e) / Amour", "❤️", 0xFFFF5A5F),
    AMITIE("Amitié & Balades duo", "🤝", 0xFF2E7D32),
    LES_DEUX("Amour ou amitié (selon feeling)", "✨", 0xFFFF9800),
    ENTRAIDE("Entraide & Socialisation", "🐕", 0xFF1976D2)
}

enum class LookingForGender(val label: String, val emoji: String) {
    TOUS("Tous les genres", "👥"),
    FEMMES("Femmes uniquement", "👩"),
    HOMMES("Hommes uniquement", "👨")
}

enum class PetPartnerPreference(
    val label: String,
    val shortLabel: String,
    val emoji: String,
    val description: String
) {
    WITH_PET_ONLY(
        label = "Une personne qui a un animal",
        shortLabel = "Avec animal",
        emoji = "🐕",
        description = "Voir uniquement les profils qui ont un animal"
    ),
    WITH_PET_OR_LOVES_ANIMALS(
        label = "Une personne qui aime les animaux ou qui en a un",
        shortLabel = "Aime les animaux ou en a un",
        emoji = "💛",
        description = "Ouvert aux personnes avec un animal ou passionnées d'animaux sans en avoir"
    ),
    LOVES_ANIMALS_WITHOUT_PET(
        label = "Une personne sans animal qui aime les animaux",
        shortLabel = "Sans animal (aime les animaux)",
        emoji = "💚",
        description = "Voir uniquement les profils sans animal qui aiment les animaux"
    )
}

enum class PetOwnershipFilter(val label: String, val emoji: String) {
    TOUS("Tous (avec ou sans animal)", "✨"),
    AVEC_ANIMAL("Avec animal uniquement", "🐾"),
    SANS_ANIMAL("Sans animal (aime les animaux)", "💚")
}

enum class DogSortOption(val label: String, val emoji: String) {
    PROXIMITY("Proximité géographique (les plus proches)", "📍"),
    ENERGY_ASC("Niveau d'énergie (Calme en premier)", "🛋️"),
    ENERGY_DESC("Niveau d'énergie (Très actif en premier)", "⚡"),
    KIDS_FIRST("Compatibilité enfants d'abord", "👶"),
    COMPATIBILITY("Score d'affinité (%)", "✨")
}

enum class YellowRibbonStatus(
    val label: String,
    val description: String,
    val emoji: String,
    val ribbonColorHex: Long,
    val badgeBgColorHex: Long
) {
    TRES_SOCIABLE(
        "Très sociable",
        "Adore le contact direct, les jeux et saluer tous les copains",
        "🟢",
        0xFF2E7D32,
        0xFFE8F5E9
    ),
    SENSIBLE(
        "Chien sensible",
        "A besoin d'espace / En apprentissage, approche douce demandée",
        "🟡",
        0xFFF57F17,
        0xFFFFFDE7
    ),
    DISTANCE(
        "Balade à distance",
        "Préfère les balades avec un peu de distance respectueuse",
        "🔴",
        0xFFC62828,
        0xFFFFEBEE
    )
}

enum class DogPlayStyle(
    val label: String,
    val shortLabel: String,
    val emoji: String,
    val description: String,
    val colorHex: Long,
    val bgHex: Long
) {
    SPRINTER(
        label = "Sprinter & Course",
        shortLabel = "Sprinter",
        emoji = "🏃‍♂️",
        description = "Adore courir à fond, la course poursuite et les jeux de balle",
        colorHex = 0xFF1976D2,
        bgHex = 0xFFE3F2FD
    ),
    LUTTEUR(
        label = "Lutteur & Contact",
        shortLabel = "Lutteur",
        emoji = "🤼",
        description = "Jeux physiques, bousculades complices et corps-à-corps amical",
        colorHex = 0xFFE65100,
        bgHex = 0xFFFFF3E0
    ),
    CALME_RENIFLEUR(
        label = "Renifleur & Observateur",
        shortLabel = "Calme",
        emoji = "🔍",
        description = "Balade tranquille, exploration des odeurs sans agitation",
        colorHex = 0xFF2E7D32,
        bgHex = 0xFFE8F5E9
    ),
    TIMIDE_DOUX(
        label = "Timide & Approche douce",
        shortLabel = "Timide",
        emoji = "🌱",
        description = "Sensible ou réservé, a besoin d'espace et d'une approche progressive",
        colorHex = 0xFF6A1B9A,
        bgHex = 0xFFF3E5F5
    ),
    BALLE_JOUET(
        label = "Focalisé Jouet & Balle",
        shortLabel = "Joueur",
        emoji = "🎾",
        description = "Passionné par sa balle ou son bâton, préfère jouer avec son maître",
        colorHex = 0xFF00838F,
        bgHex = 0xFFE0F7FA
    );

    val badgeColorHex: Long
        get() = colorHex
}

data class PlayStyleCompatibility(
    val level: String,
    val emoji: String,
    val message: String,
    val isCaution: Boolean
)

fun checkPlayStyleCompatibility(dog1: DogPlayStyle, dog2: DogPlayStyle): PlayStyleCompatibility {
    if (dog1 == dog2) {
        return when (dog1) {
            DogPlayStyle.SPRINTER -> PlayStyleCompatibility("Excellente", "⚡", "Duo de sprinters ! Vos toutous vont adorer faire la course ensemble.", false)
            DogPlayStyle.LUTTEUR -> PlayStyleCompatibility("Excellente", "🤼", "Deux lutteurs complices ! Ils vont s'amuser au corps-à-corps en toute équité.", false)
            DogPlayStyle.CALME_RENIFLEUR -> PlayStyleCompatibility("Excellente", "🌸", "Parfaitement synchro ! Une balade reniflage paisible et harmonieuse.", false)
            DogPlayStyle.TIMIDE_DOUX -> PlayStyleCompatibility("Bonne", "🌱", "Deux chiens doux qui respecteront mutuellement leur bulle d'espace.", false)
            DogPlayStyle.BALLE_JOUET -> PlayStyleCompatibility("Bonne", "🎾", "Deux passionnés de jouets. Prévoyez deux balles distinctes !", false)
        }
    }
    if ((dog1 == DogPlayStyle.LUTTEUR && dog2 == DogPlayStyle.TIMIDE_DOUX) || (dog2 == DogPlayStyle.LUTTEUR && dog1 == DogPlayStyle.TIMIDE_DOUX)) {
        return PlayStyleCompatibility("Prudence requise", "⚠️", "Attention : un chien lutteur vif peut impressionner un chien timide. Gardez les laisses détendues au début.", true)
    }
    if ((dog1 == DogPlayStyle.SPRINTER && dog2 == DogPlayStyle.TIMIDE_DOUX) || (dog2 == DogPlayStyle.SPRINTER && dog1 == DogPlayStyle.TIMIDE_DOUX)) {
        return PlayStyleCompatibility("Approche douce", "⚠️", "Laissez le chien timide observer avant de lâcher le sprinter pour éviter qu'il ne se sente harcelé.", true)
    }
    if ((dog1 == DogPlayStyle.CALME_RENIFLEUR && dog2 == DogPlayStyle.LUTTEUR) || (dog2 == DogPlayStyle.CALME_RENIFLEUR && dog1 == DogPlayStyle.LUTTEUR)) {
        return PlayStyleCompatibility("Rythmes différents", "ℹ️", "Le chien calme peut refuser le contact physique appuyé. Prévoir une balade progressive.", false)
    }
    return PlayStyleCompatibility("Bonne entente", "🐾", "Styles de jeu complémentaires pour une balade équilibrée et détendue.", false)
}

data class DogProfile(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val breed: DogBreed,
    val customBreedName: String = "",
    val ageYears: Int,
    val ageMonths: Int = 0,
    val gender: String = "Non renseigné", // "Mâle" ou "Femelle"
    val size: DogSize,
    val energy: DogEnergy,
    val playStyle: DogPlayStyle = DogPlayStyle.CALME_RENIFLEUR,
    val isSterilized: Boolean = true,
    val isSociableWithMales: Boolean = true,
    val isSociableWithFemales: Boolean = true,
    val isSociableWithBigDogs: Boolean = true,
    val isSociableWithSmallDogs: Boolean = true,
    val goodWithKids: Boolean = true,
    val temperament: List<String> = emptyList(),
    val favoriteWalkType: String = "",
    val imageResId: Int? = null,
    val bio: String = "",
    val photoUris: List<String> = emptyList(), // Liste de photos réelles (caméra / galerie)
    val yellowRibbon: YellowRibbonStatus = YellowRibbonStatus.TRES_SOCIABLE,
    val isVaccinated: Boolean = true,
    val icadNumber: String = "",
    val weightKg: Double = 0.0,
    val healthRecord: DogHealthRecord? = null,
    val instagramHandle: String = "" // Compte Instagram dédié au toutou (Petfluencer)
) {
    val displayBreed: String
        get() = if (breed == DogBreed.NON_REPERTORIE && customBreedName.isNotBlank()) customBreedName else breed.displayName

    val displayAge: String
        get() = when {
            ageYears == 0 -> "$ageMonths mois"
            ageMonths > 0 -> "$ageYears ans et demi"
            ageYears == 1 -> "1 an"
            else -> "$ageYears ans"
        }
}

data class HumanProfile(
    val id: String,
    val lastName: String = "", // Nom de famille (gardé confidentiel, non affiché en recherche)
    val name: String, // Prénom (seul affiché lors de la recherche)
    val gender: UserGender = UserGender.FEMME,
    val datingIntent: DatingIntent = DatingIntent.LES_DEUX,
    val lookingForGender: LookingForGender = LookingForGender.TOUS,
    val hasPet: Boolean = true,
    val petPartnerPreference: PetPartnerPreference = PetPartnerPreference.WITH_PET_OR_LOVES_ANIMALS,
    val birthDate: String = "", // Date de naissance
    val age: Int, // Âge calculé affiché
    val isAdultVerified: Boolean = false, // Majorité 18+ vérifiée
    val profession: String,
    val city: String,
    val distanceKm: Double,
    val bio: String,
    val favoriteSpots: List<String>,
    val walkHabits: String,
    val avatarBgColorHex: Long = 0xFFFF5A5F,
    val latitude: Double = 46.6034,
    val longitude: Double = 1.8883,
    val isCertifiedMaster: Boolean = false, // Badge Maître Certifié (vérifié par selfie + texte)
    val certificationStatus: String = "NOT_REQUESTED", // "NOT_REQUESTED", "PENDING_VERIFICATION", "CERTIFIED", "REJECTED"
    val certificationPhotoUri: String? = null,
    val certificationPhotoBase64: String? = null,
    val certificationText: String = "",
    val trustRating: Float = 4.9f, // Note moyenne apportant de la confiance
    val reviewCount: Int = 0, // Nombre de balades évaluées
    val selfieDuoPhotoUri: String? = null,
    val personPhotoUri: String? = null,
    val email: String = "",
    val isAdmin: Boolean = false,
    val isPremium: Boolean = false,
    val isProAccount: Boolean = false,
    val isProSubscribed: Boolean = false,
    val proBusinessName: String = "",
    val proSiretNumber: String = "",
    val proHasAcaced: Boolean = false,
    val proAcacedNumber: String = "",
    val proHasRcProInsurance: Boolean = false,
    val proExperienceYears: String = "",
    val proServiceTypes: List<PetSittingServiceType> = emptyList(),
    val proInterventionSectors: String = "",
    val proRateSummary: String = "",
    val proDescription: String = "",
    val proHasVehicle: Boolean = false,
    val proAcceptedDogSizes: List<String> = listOf("Petit", "Moyen", "Grand"),
    // Réseaux Sociaux
    val instagram: String = "",
    val tiktok: String = "",
    val facebook: String = "",
    val petInstagram: String = "",
    // Prompts brise-glace, horaires, Flash Walk & Co-balade Découverte
    val prompts: List<ProfilePromptAnswer> = emptyList(),
    val walkTimeSlots: List<WalkTimeSlot> = emptyList(),
    val flashWalkExpiresAtMillis: Long = 0L,
    val flashWalkNote: String = "",
    val openForDiscoveryWalk: Boolean = false,
    val isIncognitoPaused: Boolean = false,
    val isUnderSurveillance: Boolean = false,
    val surveillanceReason: String = "",
    val surveillanceSinceMillis: Long = 0L,
    val surveillanceUntilMillis: Long = 0L,
    val surveillanceReportCount: Int = 0,
    val surveillanceAiAuditSummary: String = "",
    val surveillanceAiAuditRiskLevel: String = "",
    val surveillanceAiAuditAtMillis: Long = 0L,
    val lastActiveAtMillis: Long = 0L,
    val isOnline: Boolean = false,
    val dogAllergiesNote: String = "",
    val leashReactivityNote: String = ""
) {
    val hasSocialLinks: Boolean
        get() = instagram.isNotBlank() || tiktok.isNotBlank() || facebook.isNotBlank() || petInstagram.isNotBlank()

    fun isFlashWalkActive(nowMillis: Long = System.currentTimeMillis()): Boolean =
        flashWalkExpiresAtMillis > nowMillis
}

data class SupportThreadMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val senderRole: String = "USER", // "USER" ou "ADMIN"
    val senderName: String = "",
    val senderEmail: String = "",
    val text: String = "",
    val timestampMillis: Long = System.currentTimeMillis()
)

data class AdminInboxItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val senderUserId: String = "",
    val senderEmail: String = "",
    val recipientEmail: String = "dogdate@netc.fr",
    val userName: String,
    val dogName: String = "",
    val subject: String,
    val message: String,
    val photoUri: String? = null,
    val photoBase64: String? = null,
    val requestType: String = "CERTIFICATION_MAITRE", // "CERTIFICATION_MAITRE", "ASSISTANCE_HUMAINE", "SIGNALEMENT", "MESSAGE_SUPPORT", "QUESTIONNAIRE_BETA"
    val timestampMillis: Long = System.currentTimeMillis(),
    val isProcessed: Boolean = false,
    val deliveryChannel: String = "PENDING",
    val deliveryError: String = "",
    val category: String = "GENERAL", // "GENERAL", "BUG", "CERTIFICATION", "COMPTE_PRO", "SIGNALEMENT", "SUGGESTION", "BETA"
    val priority: String = "NORMALE", // "NORMALE", "URGENTE"
    val ticketStatus: String = "ENVOYE", // "ENVOYE", "EN_COURS", "REPONDU", "RESOLU"
    val adminReply: String = "",
    val adminRepliedAtMillis: Long = 0L,
    val adminRepliedBy: String = "",
    val threadMessages: List<SupportThreadMessage> = emptyList()
)

data class DatingProfile(
    val id: String,
    val human: HumanProfile,
    val dog: DogProfile,
    val dogs: List<DogProfile> = listOf(dog),
    val compatibilityPercentage: Int,
    val isLiked: Boolean = false,
    val isPassed: Boolean = false,
    val isSuperWoof: Boolean = false,
    val isFavorited: Boolean = false,
    val selfieDuoPhotoUri: String? = null,
    val personPhotoUri: String? = null
) {
    val displayTitleWithPet: String
        get() = if (human.hasPet && dog.name.isNotBlank()) "${human.name} & ${dog.name}" else "${human.name} 💚"

    val allCardPhotos: List<Pair<String, String>>
        get() {
            val list = mutableListOf<Pair<String, String>>()
            val mainLabel = if (human.hasPet) "📸 Selfie Duo (Maître & Toutou)" else "📸 Photo Principale (${human.name})"
            if (!selfieDuoPhotoUri.isNullOrBlank()) {
                list.add(selfieDuoPhotoUri to mainLabel)
            } else if (!human.selfieDuoPhotoUri.isNullOrBlank()) {
                list.add(human.selfieDuoPhotoUri to mainLabel)
            }

            val personLabel = if (human.hasPet) "👤 Maître (${human.name})" else "👤 ${human.name} (Aime les animaux)"
            if (!personPhotoUri.isNullOrBlank()) {
                list.add(personPhotoUri to personLabel)
            } else if (!human.personPhotoUri.isNullOrBlank()) {
                list.add(human.personPhotoUri to personLabel)
            }

            if (human.hasPet) {
                dogs.forEach { d ->
                    d.photoUris.forEach { uri ->
                        list.add(uri to "🐕 Toutou (${d.name})")
                    }
                }
            }
            return list
        }
}

data class FilterCriteria(
    val selectedBreeds: Set<DogBreed> = emptySet(),
    val minDogAge: Float = 0f,
    val maxDogAge: Float = 15f,
    val maxDistanceKm: Float = 50f,
    val selectedSizes: Set<DogSize> = emptySet(),
    val selectedEnergies: Set<DogEnergy> = emptySet(),
    val onlySterilized: Boolean = false,
    val onlySociableWithMales: Boolean = false,
    val onlySociableWithFemales: Boolean = false,
    val onlySociableWithBigDogs: Boolean = false,
    val onlySociableWithSmallDogs: Boolean = false,
    val onlyNonReactive: Boolean = false,
    val onlyGoodWithKids: Boolean = false,
    val selectedTemperaments: Set<String> = emptySet(),
    val sortBy: DogSortOption = DogSortOption.PROXIMITY,
    val selectedCity: String = "Toute la France",
    val filterByIntent: DatingIntent? = null,
    val filterByGender: LookingForGender = LookingForGender.TOUS,
    val selectedPlayStyles: Set<DogPlayStyle> = emptySet(),
    val petOwnershipFilter: PetOwnershipFilter = PetOwnershipFilter.TOUS
) {
    val activeFilterCount: Int
        get() {
            var count = 0
            if (selectedBreeds.isNotEmpty()) count++
            if (minDogAge > 0f || maxDogAge < 15f) count++
            if (maxDistanceKm < 50f) count++
            if (selectedSizes.isNotEmpty()) count++
            if (selectedEnergies.isNotEmpty()) count++
            if (onlySterilized) count++
            if (onlySociableWithMales) count++
            if (onlySociableWithFemales) count++
            if (onlySociableWithBigDogs) count++
            if (onlySociableWithSmallDogs) count++
            if (onlyNonReactive) count++
            if (onlyGoodWithKids) count++
            if (selectedTemperaments.isNotEmpty()) count++
            if (selectedPlayStyles.isNotEmpty()) count++
            if (sortBy != DogSortOption.PROXIMITY) count++
            if (selectedCity != "Toute la France" && selectedCity != "Tous les secteurs") count++
            if (filterByIntent != null) count++
            if (filterByGender != LookingForGender.TOUS) count++
            if (petOwnershipFilter != PetOwnershipFilter.TOUS) count++
            return count
        }
}

data class DogWalkCheckIn(
    val id: String = java.util.UUID.randomUUID().toString(),
    val userId: String,
    val humanName: String,
    val dogName: String,
    val dogBreed: String,
    val dogPhotoUri: String? = null,
    val parkName: String, // ex: "Parc de la Tête d'Or", "Bois de Vincennes", "Parc du Thabor"
    val latitude: Double = 46.6034,
    val longitude: Double = 1.8883,
    val remainingMinutes: Int = 45,
    val startedAtMillis: Long = System.currentTimeMillis(),
    val expiresAtMillis: Long = System.currentTimeMillis() + remainingMinutes * 60 * 1000L,
    val note: String = "Viens nous rejoindre pour faire jouer les toutous !",
    val isGoogleLocationVerified: Boolean = false,
    val detectedDistanceMeters: Int? = null
)

enum class ChatMessageType {
    TEXT,
    IMAGE,
    AUDIO,
    WALK_APPOINTMENT,
    LOCATION_SHARE
}

data class WalkAppointment(
    val id: String = java.util.UUID.randomUUID().toString(),
    val locationName: String,
    val dateTimeStr: String,
    val note: String = "",
    val isConfirmed: Boolean = false,
    val status: WalkStatus = WalkStatus.PROPOSEE,
    val proposerId: String = ""
)

data class HealthReminderItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val dueDate: String,
    val dueDateMillis: Long = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000L,
    val frequency: String = "Annuel", // "Unique", "Mensuel", "Trimestriel", "Semestriel", "Annuel"
    val isCompleted: Boolean = false,
    val isNotificationScheduled: Boolean = true,
    val category: String = "VACCIN", // "VACCIN", "VERMIFUGE", "ANTIPARASITAIRE", "VETERINAIRE", "MEDICAMENT", "AUTRE"
    val notes: String = "",
    val administeredHistory: List<String> = emptyList()
)

enum class WalkStatus(val label: String, val badgeColorHex: Long) {
    PROPOSEE("Proposée ⏳", 0xFFFF9800),
    CONFIRMEE("Confirmée 🐾", 0xFF2E7D32),
    TERMINEE("Terminée ⭐", 0xFF5A5A65),
    ANNULEE("Annulée ✕", 0xFFE53935)
}

data class WalkReviewReport(
    val stars: Int, // 1 à 5 étoiles globales
    val dogBehaviorQcm: String,
    val punctualityQcm: String,
    val spotSatisfactionQcm: String,
    val wouldWalkAgainQcm: String,
    val userNote: String = "",
    val aiSummary: String = "", // Compte-rendu généré pour valoriser le profil
    val reviewedAt: String = "",
    val dogCompatibilityStars: Int = stars,
    val dogMoodTag: String = "", // ex: "Calme", "Joueur", "Timide"
    val humanExperienceStars: Int = stars,
    val humanTags: List<String> = emptyList() // ex: "Ponctuel", "Sympa", "Bienveillant"
)

data class DuoWalkInvitation(
    val id: String,
    val profileId: String,
    val partnerName: String,
    val dogName: String,
    val dogBreed: String,
    val location: String,
    val dateTime: String,
    val notes: String = "",
    val status: WalkStatus = WalkStatus.PROPOSEE,
    val proposerId: String = "",
    val souvenirPhotoUri: String? = null, // Photo prise lors de la rencontre
    val reviewReport: WalkReviewReport? = null, // Compte-rendu (QCM + étoiles + IA)
    val weatherForecast: String = "☀️ Idéal pour toutous (20°C, doux)"
)

data class ChatMessage(
    val id: String,
    val sender: String, // "ME" or "THEM"
    val text: String,
    val timestamp: String,
    val walkInvite: DuoWalkInvitation? = null,
    val type: ChatMessageType = ChatMessageType.TEXT,
    val mediaUri: String? = null,
    val audioDurationSec: Int? = null,
    val walkAppointment: WalkAppointment? = null,
    val locationData: String? = null // Format: "Nom du lieu|latitude|longitude"
)

data class MatchItem(
    val id: String,
    val profile: DatingProfile,
    val matchedDate: String,
    val messages: List<ChatMessage> = emptyList(),
    val hasUnread: Boolean = false,
    val scheduledWalk: DuoWalkInvitation? = null
)

enum class FavoriteDelayOption(val label: String, val maxDays: Int, val description: String) {
    TWO_DAYS("2 jours", 2, "Envoi secret aléatoire d'ici 2 jours (48h max)"),
    THREE_DAYS("3 jours", 3, "Envoi secret aléatoire d'ici 3 jours"),
    FOUR_DAYS("4 jours", 4, "Envoi secret aléatoire d'ici 4 jours"),
    FIVE_DAYS("5 jours", 5, "Envoi secret aléatoire d'ici 5 jours"),
    SIX_DAYS("6 jours", 6, "Envoi secret aléatoire d'ici 6 jours"),
    ONE_WEEK("1 semaine (7 jours)", 7, "Envoi secret aléatoire d'ici 1 semaine (7 jours max)");

    companion object {
        fun fromDays(days: Int): FavoriteDelayOption = when (days) {
            2 -> TWO_DAYS
            3 -> THREE_DAYS
            4 -> FOUR_DAYS
            5 -> FIVE_DAYS
            6 -> SIX_DAYS
            else -> ONE_WEEK
        }
    }
}

data class FavoriteProfileItem(
    val id: String,
    val profile: DatingProfile,
    val secretQuestion: String,
    val delayOption: FavoriteDelayOption = FavoriteDelayOption.TWO_DAYS,
    val selectedDays: Int = 2, // Choisi entre 2 jours et 1 semaine (7 jours)
    val scheduledSendTimeMillis: Long, // Heure secrète générée aléatoirement
    val savedAtMillis: Long = System.currentTimeMillis(),
    val isSent: Boolean = false, // Envoyé en coulisses sans prévenir l'expéditeur
    val hasReplied: Boolean = false, // Le destinataire a répondu (l'expéditeur est prévenu UNIQUEMENT à ce moment)
    val replyText: String? = null,
    val repliedAtMillis: Long? = null
)

// ==========================================
// 1. CARTE DES PARCS & ITINÉRAIRES (FRANCE)
// ==========================================
enum class SpotType(val label: String, val emoji: String, val badgeColorHex: Long) {
    PARC_CANIN("Caniparc clôturé", "🐕", 0xFF2E7D32),
    ZONE_SANS_LAISSE("Zone sans laisse", "🐾", 0xFF00897B),
    PARC_CLASSIQUE("Parc (en laisse)", "🌳", 0xFF1565C0),
    POINT_EAU("Baignade / Point d'eau", "💧", 0xFF0288D1),
    ITINERAIRE_BOUCLE("Itinéraire balisé", "🥾", 0xFFE65100),
    VETERINAIRE_URGENCE("Urgence vétérinaire", "🏥", 0xFFC62828)
}

data class DogParkSpot(
    val id: String,
    val name: String,
    val type: SpotType,
    val sector: String,
    val latitude: Double,
    val longitude: Double,
    val shortDesc: String,
    val fullDesc: String,
    val isOffLeashAllowed: Boolean = true,
    val isEnclosed: Boolean = false,
    val hasWaterPoint: Boolean = false,
    val hasAgility: Boolean = false,
    val routeLengthKm: Double? = null,
    val routeDurationMinutes: Int? = null,
    val rating: Float = 4.8f,
    val reviewCount: Int = 24
)

data class WalkRoute(
    val id: String,
    val name: String,
    val sector: String,
    val distanceKm: Double,
    val durationMinutes: Int,
    val difficulty: String, // "Facile", "Moyen"
    val highlights: String,
    val startLatitude: Double,
    val startLongitude: Double,
    val waypoints: List<Pair<Double, Double>> = emptyList(),
    val hasWaterPoint: Boolean = true,
    val hasShade: Boolean = true,
    val isOffLeash: Boolean = true,
    val mudLevel: String = "Faible (stabilisé)",
    val rating: Float = 4.8f,
    val reviewCount: Int = 18
)

// ==========================================
// 2. BALADES COLLECTIVES & CHAT DE GROUPE
// ==========================================
data class CollectiveWalk(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val locationName: String,
    val sector: String,
    val latitude: Double,
    val longitude: Double,
    val dateTimeDisplay: String, // ex: "Samedi 7 Nov • 14h30"
    val organizerId: String,
    val organizerName: String,
    val organizerDogName: String,
    val organizerDogBreed: String = "Golden Retriever",
    val maxDogs: Int = 6,
    val registeredUserIds: List<String> = emptyList(),
    val registeredDogNames: List<String> = emptyList(),
    val acceptedRibbons: List<YellowRibbonStatus> = listOf(
        YellowRibbonStatus.TRES_SOCIABLE,
        YellowRibbonStatus.SENSIBLE,
        YellowRibbonStatus.DISTANCE
    ),
    val isCancelled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class CollectiveChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val walkId: String,
    val senderId: String,
    val senderName: String,
    val senderDogName: String,
    val text: String,
    val timestampDisplay: String,
    val isOrganizer: Boolean = false
)

// ==========================================
// 3. VIGILANCE, DANGERS & SOS CHIEN PERDU
// ==========================================
enum class DangerType(val label: String, val emoji: String, val badgeColorHex: Long) {
    CHENILLES_PROCESSIONNAIRES("Chenilles processionnaires", "🐛", 0xFFD32F2F),
    CYANOBACTERIES("Cyanobactéries toxiques (eau)", "🧪", 0xFFC2185B),
    VERRE_BRISE("Verre brisé / Débris", "🍾", 0xFFF57C00),
    APPAATS_SUSPECTS("Appâts suspects / Empoisonnement", "☠️", 0xFFB71C1C),
    CHIEN_AGRESSIF("Chien agressif en liberté", "⚠️", 0xFFE65100),
    ZONE_TRAVAUX("Piège / Zone de travaux", "🚧", 0xFF795548),
    AUTRE_DANGER("Autre danger immédiat", "📢", 0xFF616161)
}

data class DangerAlert(
    val id: String = java.util.UUID.randomUUID().toString(),
    val type: DangerType,
    val title: String,
    val sector: String,
    val locationDetails: String,
    val description: String,
    val authorName: String,
    val timestampDisplay: String,
    val confirmationsCount: Int = 1,
    val isResolved: Boolean = false,
    val latitude: Double = 46.6034,
    val longitude: Double = 1.8883
)

data class LostDogAlert(
    val id: String = java.util.UUID.randomUUID().toString(),
    val dogName: String,
    val breed: String,
    val lastSeenSector: String,
    val lastSeenTimeDisplay: String,
    val description: String,
    val distinctiveSigns: String,
    val photoUri: String? = null,
    val ownerName: String,
    val ownerPhone: String,
    val isUrgent: Boolean = true,
    val isFound: Boolean = false,
    val alertType: LostOrFoundType = LostOrFoundType.PERDU,
    val radiusKm: Double = 5.0,
    val createdAt: Long = System.currentTimeMillis()
)

data class ModerationReport(
    val id: String = java.util.UUID.randomUUID().toString(),
    val reportedUserId: String,
    val reportedUserName: String,
    val reportedDogName: String = "",
    val reporterId: String = "",
    val reporterName: String = "Utilisateur",
    val reason: String = "COMPORTEMENT_INAPPROPRIE",
    val details: String = "",
    val status: String = "PENDING", // "PENDING", "DISMISSED_RAS", "WARNED", "SUSPENDED", "BANNED"
    val timestampMillis: Long = System.currentTimeMillis(),
    val aiRecommendation: String? = null,
    val actionTaken: String? = null
)

// ==========================================
// 4. JOURNAL DE BORD (HISTORIQUE DES BALADES)
// ==========================================
data class WalkLogEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val partnerId: String = "",
    val partnerHumanName: String,
    val partnerDogName: String,
    val partnerDogBreed: String = "",
    val dateDisplay: String, // ex: "Samedi 24 Octobre • 15h30"
    val spotName: String, // ex: "Bois de Vincennes (Paris)" / "Parc de la Tête d'Or (Lyon)"
    val durationMinutes: Int = 45,
    val distanceKm: Double = 3.5,
    val photoSouvenirUri: String? = null,
    val starsRating: Int = 5, // 1 to 5 étoiles globales
    val dogCompatibilityStars: Int = 5,
    val dogMoodTag: String = "Joueur",
    val humanExperienceStars: Int = 5,
    val humanTags: List<String> = listOf("Ponctuel", "Sympa"),
    val feedbackNote: String = "", // Avis ou souvenir de balade
    val dogBehaviorSummary: String = "Très complices et joueurs",
    val wouldWalkAgain: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

// ==========================================
// 5. CARNET DE SANTÉ, POIDS, HYGIÈNE & URGENCES
// ==========================================

data class WeightEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val date: String,
    val weightKg: Double,
    val note: String = ""
)

data class HeatCycleData(
    val isFemale: Boolean = true,
    val isSpayed: Boolean = false,
    val lastHeatStartDate: String = "15/09/2026",
    val cycleIntervalMonths: Int = 6, // Intervalle moyen standard ~6 mois
    val heatDurationDays: Int = 21,   // Durée habituelle des chaleurs ~3 semaines
    val isInHeatNow: Boolean = false,
    val notes: String = "Cycle régulier. À l'écoute des changements de comportement en balade."
) {
    val statusSummary: String
        get() {
            if (isSpayed) return "Chienne stérilisée (aucun cycle de chaleurs) 🌸"
            if (isInHeatNow) return "🔴 En période de chaleurs actuellement (attention aux balades !)"
            return "Prochaine période estimée dans ~6 mois"
        }
}

enum class HygieneCareType(
    val label: String,
    val emoji: String,
    val defaultIntervalDays: Int,
    val shortFrequencyDesc: String,
    val veterinaryAdvice: String,
    val warningSign: String
) {
    TEETH(
        label = "Dents & Tartre",
        emoji = "🦷",
        defaultIntervalDays = 3,
        shortFrequencyDesc = "2 à 3 fois par semaine",
        veterinaryAdvice = "Brossez avec un dentifrice canin enzymatique (arôme volaille/bœuf). Ne jamais utiliser de dentifrice humain : le xylitol et le fluor sont hautement toxiques pour le chien. Frottez la face externe des dents avec un doigtier ou une brosse souple pour éliminer la plaque avant qu'elle ne se minéralise en tartre.",
        warningSign = "Mauvaise haleine persistante, liseré rouge le long des gencives ou saignements au toucher (gingivite débutante)."
    ),
    CLAWS(
        label = "Coupe des Griffes",
        emoji = "✂️",
        defaultIntervalDays = 28,
        shortFrequencyDesc = "Toutes les 3 à 4 semaines",
        veterinaryAdvice = "Surveillez particulièrement l'ergot aux pattes avant qui ne touche jamais le sol et peut s'incarner dans la peau. Repérez la pulpe (veine rosée) par transparence. Ne coupez que le bout recourbé à 45°. En cas de petit saignement accidentel, appliquez un peu de fécule de maïs ou compressez fermement 2 minutes.",
        warningSign = "Bruit franc de 'clic-clic' sur le carquet/parquet, griffe recourbée touchant le coussinet, démarche hésitante."
    ),
    EARS(
        label = "Nettoyage Oreilles",
        emoji = "👂",
        defaultIntervalDays = 14,
        shortFrequencyDesc = "Tous les 15 jours (hebdo si oreilles tombantes)",
        veterinaryAdvice = "Essentiel pour les races à oreilles tombantes (Cocker, Cavalier King Charles, Golden, Beagle, Setter). Instillez quelques gouttes de lotion auriculaire vétérinaire, massez délicatement la base du conduit auditif pendant 30 secondes pour dissoudre le cérumen, puis essuyez l'excédent avec une compresse stérile. Bannissez absolument les cotons-tiges qui tassent les débris au fond.",
        warningSign = "Chien qui secoue violemment la tête, se gratte souvent l'oreille, odeur aigre ou dépôts brunâtres épais (signe d'otite ou malassezia)."
    ),
    ANAL_GLANDS(
        label = "Glandes Anales",
        emoji = "🍑",
        defaultIntervalDays = 60,
        shortFrequencyDesc = "Tous les 2 mois ou selon gêne",
        veterinaryAdvice = "Situées à 4h et 8h de part et d'autre de l'anus, ces glandes sécrètent un liquide odorant lors de la défécation pour marquer le territoire. Si les selles sont trop molles ou le conduit étroit, elles s'engorgent et risquent d'évoluer en abcès douloureux.",
        warningSign = "Le chien fait le 'traîneau' (frotte son derrière par terre), se mordille frénétiquement la base de la queue ou dégage une forte odeur de poisson."
    )
}

data class HygieneCareItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val type: HygieneCareType,
    val lastDoneDate: String = "01/11/2026",
    val nextDueDate: String = "15/11/2026",
    val isCompleted: Boolean = false,
    val notes: String = ""
)

data class ToxicSubstanceGuide(
    val id: String,
    val name: String,
    val emoji: String,
    val category: String, // "Aliments du quotidien", "Extérieur & Végétaux", "Produits ménagers & Chimie"
    val dangerLevel: String, // "🔴 URGENCE VITALE IMMÉDIATE", "🟠 TRÈS DANGEREUX", "🟡 TOXICITÉ SÉVÈRE"
    val dangerColorHex: Long,
    val toxicDoseOrDanger: String,
    val symptoms: String,
    val firstAidReflexes: String
)

object CaninePoisonDatabase {
    const val CAPAE_OUEST_PHONE = "02 40 68 77 40" // Centre Antipoison Vétérinaire Oniris (couverture nationale)
    const val CNITV_LYON_PHONE = "04 78 87 10 40"   // Centre Antipoison Vétérinaire CNITV Lyon (couverture nationale)

    val TOXIC_SUBSTANCES: List<ToxicSubstanceGuide> = listOf(
        ToxicSubstanceGuide(
            id = "tox_chocolat",
            name = "Chocolat noir & Cacao",
            emoji = "🍫",
            category = "Aliments du quotidien",
            dangerLevel = "🔴 URGENCE VITALE IMMÉDIATE",
            dangerColorHex = 0xFFC62828,
            toxicDoseOrDanger = "La théobromine n'est pas métabolisée par le chien. Dès 2g/kg de chocolat noir à 70% (soit 40g pour un chien de 20kg), la dose peut être fatale !",
            symptoms = "Vomissements, agitation extrême, soif intense, tachycardie, halètement, tremblements musculaires, convulsions.",
            firstAidReflexes = "NE PAS FAIRE VOMIR sans avis vétérinaire. Conserver l'emballage pour identifier la teneur en cacao et le poids ingéré, appeler immédiatement le CAPAE-Ouest."
        ),
        ToxicSubstanceGuide(
            id = "tox_raisin",
            name = "Raisins (frais et secs)",
            emoji = "🍇",
            category = "Aliments du quotidien",
            dangerLevel = "🔴 URGENCE VITALE IMMÉDIATE",
            dangerColorHex = 0xFFC62828,
            toxicDoseOrDanger = "L'acide tartrique contenu dans les raisins provoque une insuffisance rénale aiguë fulgurante. Les raisins secs sont encore plus concentrés. Même 2 ou 3 grains peuvent être critiques !",
            symptoms = "Vomissements et diarrhée dans les 2 heures, léthargie sévère, douleurs abdominales, arrêt d'émission d'urine (anurie) sous 24-48h.",
            firstAidReflexes = "Consulter en urgence absolue dans les 2 heures pour faire vomir sous contrôle vétérinaire et perfuser afin de protéger les reins."
        ),
        ToxicSubstanceGuide(
            id = "tox_xylitol",
            name = "Xylitol (Édulcorant / Chewing-gum)",
            emoji = "🍬",
            category = "Aliments du quotidien",
            dangerLevel = "🔴 URGENCE VITALE IMMÉDIATE",
            dangerColorHex = 0xFFC62828,
            toxicDoseOrDanger = "Présent dans les chewing-gums sans sucre, bonbons, dentifrices humains et pâtisseries allégées. Provoque une libération massive d'insuline causant une hypoglycémie mortelle sous 30 min et une nécrose hépatique.",
            symptoms = "Perte d'équilibre, démarche ébrieuse, convulsions, faiblesse extrême, jaunisse sous 24h.",
            firstAidReflexes = "Appeler les urgences vétérinaires sur le champ. Si le chien est conscient, un frottis d'eau sucrée ou de miel sur les gencives peut temporairement limiter l'hypoglycémie pendant le trajet."
        ),
        ToxicSubstanceGuide(
            id = "tox_oignon",
            name = "Oignons, Ail, Échalotes & Poireaux",
            emoji = "🧅",
            category = "Aliments du quotidien",
            dangerLevel = "🟠 TRÈS DANGEREUX",
            dangerColorHex = 0xFFE65100,
            toxicDoseOrDanger = "Les dérivés soufrés (thiosulfates) détruisent les membranes des globules rouges (anémie hémolytique). Toxique cru, cuit, ou sous forme de poudre déshydratée (sauces, bouillons). Seuil toxique : dès 5g/kg de poids.",
            symptoms = "Urine brun foncé ou rouge, essoufflement rapide, muqueuses pâles ou bleuâtres, abattement.",
            firstAidReflexes = "Consulter un vétérinaire. Une analyse sanguine et une surveillance de l'hématocrite sont indispensables."
        ),
        ToxicSubstanceGuide(
            id = "tox_mort_aux_rats",
            name = "Mort-aux-rats & Rodenticides",
            emoji = "☠️",
            category = "Produits ménagers & Chimie",
            dangerLevel = "🔴 URGENCE VITALE IMMÉDIATE",
            dangerColorHex = 0xFFC62828,
            toxicDoseOrDanger = "Anticoagulants antivitamine K bloquant la coagulation sanguine. L'effet est traître car différé de 48h à 5 jours après l'ingestion de l'appât rouge/bleu ou du rongeur empoisonné.",
            symptoms = "Fatigue anormale, hématomes spontanés, saignements de nez ou des gencives, sang dans les selles/urines, toux avec expectorations rosées.",
            firstAidReflexes = "Prendre en photo l'emballage de l'appât ou apporter l'échantillon. Un traitement d'urgence à base de Vitamine K1 injectable et par voie orale pendant 3 à 4 semaines permet de sauver l'animal."
        ),
        ToxicSubstanceGuide(
            id = "tox_chenilles",
            name = "Chenilles processionnaires",
            emoji = "🐛",
            category = "Extérieur & Végétaux",
            dangerLevel = "🔴 URGENCE VITALE IMMÉDIATE",
            dangerColorHex = 0xFFC62828,
            toxicDoseOrDanger = "Poils microscopiques urticants libérant la thaumétopoïne (fréquents en France autour des pins et chênes au printemps). Le chien renifle ou prend la chenille dans sa gueule.",
            symptoms = "Salivation intense et bave écumeuse, langue qui gonfle démesurément et noircit (nécrose tissulaire rapide), risque d'amputation de la langue ou étouffement.",
            firstAidReflexes = "Rincer abondamment la gueule avec un jet d'eau tiède ou une bouteille en orientant la tête vers le bas pour ne pas qu'il avale les poils. NE SURTOUT PAS FROTTER ! Foncez aux urgences vétérinaires."
        ),
        ToxicSubstanceGuide(
            id = "tox_cyanobacteries",
            name = "Cyanobactéries (plans d'eau / étangs)",
            emoji = "🧪",
            category = "Extérieur & Végétaux",
            dangerLevel = "🔴 URGENCE VITALE IMMÉDIATE",
            dangerColorHex = 0xFFC62828,
            toxicDoseOrDanger = "Micro-algues toxiques proliférant dans les eaux douces stagnantes ou tièdes en été (flocs verdâtres/bleutés en surface sur étangs, lacs et rivières en France). Neurotoxines et hépatotoxines fulgurantes.",
            symptoms = "Tremblements, perte d'équilibre, convulsions, coma, détresse respiratoire. Décès possible en 30 minutes après ingestion de quelques gorgées d'eau ou léchage du pelage souillé !",
            firstAidReflexes = "Rincer immédiatement tout le chien à l'eau claire s'il sort de l'eau. Se rendre aux urgences vétérinaires dans les minutes qui suivent."
        ),
        ToxicSubstanceGuide(
            id = "tox_antigel",
            name = "Antigel voiture (Éthylène glycol)",
            emoji = "🚗",
            category = "Produits ménagers & Chimie",
            dangerLevel = "🔴 URGENCE VITALE IMMÉDIATE",
            dangerColorHex = 0xFFC62828,
            toxicDoseOrDanger = "Liquide de refroidissement souvent renversé au sol dans les garages ou parkings. A une odeur et un goût sucré irrésistibles pour les chiens. Détruit les reins irréversiblement en 12h.",
            symptoms = "Démarche chancelante comme ivre dans les 2 heures, puis accalmie trompeuse, suivie d'une insuffisance rénale aiguë foudroyante.",
            firstAidReflexes = "Urgence absolue ! Un antidote spécifique (fomépizole ou éthanol pur médical) doit être injecté dans les toutes premières heures."
        ),
        ToxicSubstanceGuide(
            id = "tox_medicaments",
            name = "Médicaments humains (Paracétamol, Ibuprofène)",
            emoji = "💊",
            category = "Produits ménagers & Chimie",
            dangerLevel = "🔴 URGENCE VITALE IMMÉDIATE",
            dangerColorHex = 0xFFC62828,
            toxicDoseOrDanger = "Ne JAMAIS donner d'antidouleur humain à un chien ! Le paracétamol détruit le foie et empêche l'hémoglobine de transporter l'oxygène. L'ibuprofène perfore la paroi de l'estomac et détruit les reins.",
            symptoms = "Urine foncée, gencives violacées, vomissements de sang, prostration.",
            firstAidReflexes = "Indiquer la molécule exacte et le dosage (mg) au centre antipoison vétérinaire (02 40 68 77 40) et se rendre en clinique."
        )
    )
}

object CanineNutritionAndHealthHelper {
    // Calcul du RER (Resting Energy Requirement) = 70 * (Poids)^0.75
    fun calculateRer(weightKg: Double): Double {
        val w = if (weightKg <= 0.0) 10.0 else weightKg
        return 70.0 * Math.pow(w, 0.75)
    }

    // Calcul du MER (Maintenance Energy Requirement)
    // Facteur d'activité : Calme = 1.2, Modéré = 1.6, Très actif = 2.0
    fun calculateDailyCalories(weightKg: Double, activityLevel: String): Int {
        val rer = calculateRer(weightKg)
        val factor = when {
            activityLevel.contains("Calme", ignoreCase = true) -> 1.2
            activityLevel.contains("Actif", ignoreCase = true) || activityLevel.contains("Énergique", ignoreCase = true) -> 2.0
            else -> 1.6 // Modéré
        }
        return Math.round(rer * factor).toInt()
    }

    // Grammes de croquettes par jour (moyenne 370 kcal / 100g)
    fun calculateKibbleGrams(calories: Int): Int {
        return Math.round(calories / 3.7).toInt()
    }

    // Composition ration ménagère équilibrée
    data class HomeCookedRation(
        val totalCalories: Int,
        val meatGrams: Int,
        val vegetableGrams: Int,
        val carbGrams: Int,
        val oilMl: Int,
        val mineralCalciumGram: Double
    )

    fun calculateHomeCookedRation(weightKg: Double, calories: Int): HomeCookedRation {
        val w = if (weightKg <= 0.0) 10.0 else weightKg
        val meatG = (Math.round(w * 15).toInt()).coerceIn(80, 800)
        val vegG = (Math.round(w * 12).toInt()).coerceIn(60, 500)
        val carbG = (Math.round(w * 8).toInt()).coerceIn(40, 350)
        val oilMl = (Math.round(w * 0.5).toInt()).coerceIn(5, 30)
        val cmv = Math.round(w * 0.4 * 10) / 10.0
        return HomeCookedRation(
            totalCalories = calories,
            meatGrams = meatG,
            vegetableGrams = vegG,
            carbGrams = carbG,
            oilMl = oilMl,
            mineralCalciumGram = cmv
        )
    }

    // Conseils posologie vermifuge & pipette selon le poids
    data class ParasiteDosageAdvice(
        val weightCategory: String,
        val dewormerProduct: String,
        val dewormerDosage: String,
        val dewormerFrequency: String,
        val antiparasitePipette: String,
        val pipetteFrequency: String,
        val expertTip: String
    )

    fun getDosageAdviceForWeight(weightKg: Double): ParasiteDosageAdvice {
        return when {
            weightKg < 5.0 -> ParasiteDosageAdvice(
                weightCategory = "Très Petit Gabarit (< 5 kg)",
                dewormerProduct = "Milbemax Tab Petit Chien / Drontal XS",
                dewormerDosage = "1/2 comprimé à croquer",
                dewormerFrequency = "Tous les 3 mois (4x / an)",
                antiparasitePipette = "Pipette Antipuces/Tiques format 2 - 4.5 kg (ex. Advantix XS / Frontline)",
                pipetteFrequency = "1 pipette toutes les 4 semaines (surtout de Mars à Novembre)",
                expertTip = "Ne jamais sous-doser un petit chien sous peine d'inefficacité, mais peser régulièrement pour rester dans la bonne tranche."
            )
            weightKg < 10.0 -> ParasiteDosageAdvice(
                weightCategory = "Petit Chien (5 - 10 kg)",
                dewormerProduct = "Milbemax Tab Petit Chien / Dolthene",
                dewormerDosage = "1 comprimé entier (tranche 5-10 kg)",
                dewormerFrequency = "Tous les 3 mois (à chaque changement de saison)",
                antiparasitePipette = "Pipette format S (4 - 10 kg)",
                pipetteFrequency = "1 pipette toutes les 4 semaines",
                expertTip = "Administrer le vermifuge de préférence au milieu d'un repas pour optimiser l'absorption digestive."
            )
            weightKg < 25.0 -> ParasiteDosageAdvice(
                weightCategory = "Gabarit Moyen (10 - 25 kg)",
                dewormerProduct = "Milbemax Tab Chien Moyen / Milpro M / Drontal",
                dewormerDosage = "1 comprimé Chien Moyen (tranche 10-25 kg)",
                dewormerFrequency = "Tous les 3 mois",
                antiparasitePipette = "Pipette format M (10 - 25 kg) ou comprimé mensuel Nexgard / Bravecto",
                pipetteFrequency = "1 pipette toutes les 4 semaines ou collier Seresto (8 mois)",
                expertTip = "Pour les chiens fréquentant les parcs et caniparcs en France, la protection antipuces et tiques doit être continue."
            )
            weightKg < 40.0 -> ParasiteDosageAdvice(
                weightCategory = "Grand Chien (25 - 40 kg)",
                dewormerProduct = "Milbemax Tab Grand Chien / Milpro L",
                dewormerDosage = "1 comprimé Grand Chien (tranche 25-50 kg)",
                dewormerFrequency = "Tous les 3 mois",
                antiparasitePipette = "Pipette format L (25 - 40 kg)",
                pipetteFrequency = "1 pipette toutes les 4 semaines",
                expertTip = "Bien écarter les poils entre les omoplates et vers la croupe pour déposer la lotion directement sur la peau sans mouiller le poil."
            )
            else -> ParasiteDosageAdvice(
                weightCategory = "Chien Géant (> 40 kg)",
                dewormerProduct = "Milbemax Tab Grand Chien XL",
                dewormerDosage = "1 comprimé et demi à 2 comprimés (selon prescription vétérinaire)",
                dewormerFrequency = "Tous les 3 mois",
                antiparasitePipette = "Pipette format XL (> 40 kg) ou combinaison spécifique",
                pipetteFrequency = "1 pipette toutes les 4 semaines",
                expertTip = "Pesée régulière chez le vétérinaire pour ajuster les doses au kilo près et prévenir les troubles articulaires."
            )
        }
    }
}

data class DogHealthRecord(
    val isVaccinated: Boolean = false,
    val icadNumber: String = "",
    val weightKg: Double = 0.0,
    val lastVaccineDate: String = "",
    val nextVaccineDueDate: String = "",
    val vaccinesList: List<String> = emptyList(),
    val lastDewormingDate: String = "",
    val lastAntiParasiteDate: String = "",
    val attendingVetName: String = "",
    val attendingVetPhone: String = "",
    val allergiesOrDiet: String = "",
    val bloodTypeOrNotes: String = "",
    val reminders: List<HealthReminderItem> = emptyList(),
    val weightHistory: List<WeightEntry> = emptyList(),
    val targetWeightKg: Double = 0.0,
    val activityLevel: String = "Modéré",
    val foodPreference: String = "Croquettes",
    val heatCycle: HeatCycleData = HeatCycleData(),
    val hygieneItems: List<HygieneCareItem> = listOf(
        HygieneCareItem(type = HygieneCareType.TEETH, lastDoneDate = "05/11/2026", nextDueDate = "08/11/2026", notes = "Dentifrice enzymatique volaille"),
        HygieneCareItem(type = HygieneCareType.CLAWS, lastDoneDate = "15/10/2026", nextDueDate = "12/11/2026", notes = "Ergots avant vérifiés"),
        HygieneCareItem(type = HygieneCareType.EARS, lastDoneDate = "28/10/2026", nextDueDate = "11/11/2026", notes = "Lotion auriculaire sans coton-tige"),
        HygieneCareItem(type = HygieneCareType.ANAL_GLANDS, lastDoneDate = "01/09/2026", nextDueDate = "01/11/2026", notes = "Pas de signe de traîneau")
    )
)

data class VetEmergencyClinic(
    val id: String,
    val name: String,
    val sector: String,
    val address: String,
    val phone: String,
    val phoneForIntent: String,
    val openingHours: String = "24h/24 • 7j/7",
    val is24h: Boolean = true,
    val description: String,
    val latitude: Double,
    val longitude: Double
)

// ==========================================
// 6. ENTRAIDE & SERVICES ENTRE MAÎTRES
// ==========================================
enum class DogHelpType(val label: String, val emoji: String, val colorHex: Long) {
    DEPANNAGE_BALADE("Dépanne-Balade", "🦮", 0xFF2E7D32),
    GARDE_SOIREE("Garde soirée / Absence", "🌙", 0xFF3949AB),
    GARDE_JOURNEE("Garde d'une journée", "🏡", 0xFF1976D2),
    WEEKEND_VACANCES("Week-end / Vacances", "🏕️", 0xFFFF9800),
    PROPOSITION_AIDE("Je propose mon aide", "🤝", 0xFF6A1B9A)
}

data class DogSittingHelpRequest(
    val id: String = java.util.UUID.randomUUID().toString(),
    val authorId: String,
    val authorName: String,
    val authorPhone: String,
    val dogName: String,
    val dogBreed: String,
    val helpType: DogHelpType,
    val sector: String,
    val dateDisplay: String,
    val message: String,
    val isFulfilled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class DogProfessional(
    val id: String,
    val name: String,
    val category: String, // "Vétérinaire", "Éducateur Canin (Méthode Positive)", "Toiletteur", "Ostéopathe Canin", "Pension / Garderie"
    val sector: String,
    val rating: Float,
    val reviewCount: Int,
    val phone: String,
    val address: String,
    val description: String,
    val tags: List<String>,
    val isCertifiedDogDate: Boolean = true,
    val recommendedByName: String = "Communauté DogDate"
)

enum class PetSittingServiceType(val label: String, val emoji: String, val colorHex: Long) {
    GARDE_DOMICILE("Garde à domicile", "🏡", 0xFF1976D2),
    GARDE_SOIREE("Garde soirée / Absence", "🌙", 0xFF3949AB),
    VISITE_DOMICILE("Visite à domicile", "🔑", 0xFF00897B),
    PROMENADE_PRO("Promenade / Dog-walking", "🦮", 0xFF2E7D32),
    PENSION_FAMILIALE("Pension familiale", "🛏️", 0xFFFF9800),
    GARDE_JOURNEE("Garderie de jour", "☀️", 0xFF8E24AA)
}

data class SittingOccasionPreset(
    val id: String,
    val label: String,
    val emoji: String,
    val defaultSchedule: String,
    val tip: String
)

data class WellbeingBenefitItem(
    val id: String,
    val emoji: String,
    val title: String,
    val description: String
)

data class PetSittingOffer(
    val id: String = java.util.UUID.randomUUID().toString(),
    val providerId: String = "",
    val providerName: String = "",
    val providerEmail: String = "",
    val providerPhone: String = "",
    val businessName: String = "",
    val isCertifiedPro: Boolean = false,
    val serviceType: PetSittingServiceType = PetSittingServiceType.GARDE_DOMICILE,
    val title: String = "",
    val description: String = "",
    val sector: String = "France",
    val priceDisplay: String = "",
    val availabilityDisplay: String = "",
    val acceptedDogSizes: List<String> = listOf("Petit", "Moyen", "Grand"),
    val priceWalk30Min: String = "",
    val priceHomeVisit: String = "",
    val priceHomeSitting: String = "",
    val availableTimeSlots: List<String> = emptyList(),
    val isActive: Boolean = true,
    val isPriorityPro: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

enum class SubscriptionPlan(val label: String, val badgeText: String) {
    FREE("Gratuit", ""),
    PREMIUM_MONTHLY("DogDate Premium (Mensuel)", "✨ Premium"),
    PREMIUM_YEARLY("DogDate Premium (Annuel)", "✨ Premium"),
    PRO_MONTHLY("DogDate Pro (Mensuel)", "⭐ Pro Prioritaire"),
    PRO_YEARLY("DogDate Pro (Annuel)", "⭐ Pro Prioritaire")
}

// ==========================================
// 7. MÉTÉO CANINO-SENSIBLE & COUSSINETS
// ==========================================
enum class PawAsphaltRisk(val label: String, val emoji: String, val advice: String, val colorHex: Long, val bgHex: Long) {
    SAFE("Coussinets en sécurité", "🟢", "Bitume frais ou tiède. Aucune précaution requise.", 0xFF2E7D32, 0xFFE8F5E9),
    CAUTION("Attention sol chaud", "🟡", "Bitume tiède à chaud. Privilégiez l'herbe et les sous-bois ombragés.", 0xFFF57C00, 0xFFFFF3E0),
    DANGER("DANGER BRÛLURE SOL", "🔴", "Bitume brûlant (> 35°C au sol) ! Risque de brûlure grave des coussinets.", 0xFFC62828, 0xFFFFEBEE)
}

data class CanineWeatherInfo(
    val airTempC: Int = 19,
    val groundEstimatedTempC: Int = 24,
    val condition: String = "Ciel doux & éclaircies",
    val conditionEmoji: String = "⛅",
    val asphaltRisk: PawAsphaltRisk = PawAsphaltRisk.SAFE,
    val recommendedWaterMl: Int = 500,
    val adviceHeadline: String = "Excellentes conditions de balade",
    val adviceDetail: String = "Température idéale pour tous les gabarits. Pensez à faire boire votre chien à mi-parcours aux points d'eau des parcs.",
    val airQualityIndex: Int = 2,
    val airQualityLabel: String = "Bonne (Faible pollution urbaine)",
    val airQualityDetails: String = "Indice 2/5 (Atmo France). Excellente respiration pour toutes les races, y compris brachycéphales.",
    val pollenDustAlert: String = "Graminées faibles • Poussière modérée sur chemins secs de gravier",
    val cyanobacteriaWarning: Boolean = false,
    val cyanobacteriaMessage: String = "Vérifiez toujours les arrêtés locaux avant toute baignade en étang, lac ou rivière.",
    val heatstrokeRiskLevel: String = "Faible",
    val checklist: List<String> = listOf("Gourde d'eau fraîche 💧", "Sacs à déjections 💩", "Longe 10m ou laisse 🦮", "Pince à tiques 🩹")
)

// ==========================================
// 8. SURVEILLANCE 14 JOURS & BANNISSEMENT (UID + MAIL + TÉL)
// ==========================================
data class SurveillanceActivityEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val userId: String = "",
    val actionType: String = "",
    val summary: String = "",
    val timestampMillis: Long = System.currentTimeMillis()
)

data class BannedAccountStatus(
    val isBanned: Boolean = false,
    val reason: String = "",
    val bannedAtMillis: Long = 0L,
    val matchedBy: String = ""
)

object BanIdentifierHelper {
    fun normalizeEmail(raw: String): String {
        val cleaned = raw.trim().lowercase(java.util.Locale.ROOT)
        return if (cleaned.contains("@")) cleaned else ""
    }

    fun normalizePhoneNumber(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return ""
        val digitsAndPlus = buildString {
            trimmed.forEachIndexed { idx, ch ->
                when {
                    ch.isDigit() -> append(ch)
                    ch == '+' && idx == 0 -> append(ch)
                }
            }
        }
        val normalized = when {
            digitsAndPlus.startsWith("00") && digitsAndPlus.length > 4 -> "+" + digitsAndPlus.drop(2)
            digitsAndPlus.startsWith("0") && digitsAndPlus.length == 10 -> "+33" + digitsAndPlus.drop(1)
            else -> digitsAndPlus
        }
        val digitCount = normalized.count { it.isDigit() }
        return if (digitCount >= 6) normalized else ""
    }

    fun hashIdentifier(type: String, normalizedValue: String): String {
        val clean = normalizedValue.trim()
        if (clean.isBlank()) return ""
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest("${type.lowercase(java.util.Locale.ROOT)}:$clean".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}

object SurveillanceWindowHelper {
    const val SURVEILLANCE_DURATION_DAYS = 14
    const val SURVEILLANCE_DURATION_MILLIS = 14L * 24L * 60L * 60L * 1000L
    private const val ONE_DAY_MILLIS = 24L * 60L * 60L * 1000L

    fun computeUntilMillis(sinceMillis: Long): Long {
        if (sinceMillis <= 0L) return 0L
        return sinceMillis + SURVEILLANCE_DURATION_MILLIS
    }

    /**
     * Retourne (jourActuel 1..14, joursRestants 0..14) pour la fenêtre de surveillance de 2 semaines.
     */
    fun computeProgress(
        sinceMillis: Long,
        untilMillis: Long = 0L,
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<Int, Int> {
        if (sinceMillis <= 0L) return 1 to SURVEILLANCE_DURATION_DAYS
        val effectiveUntil = if (untilMillis > sinceMillis) untilMillis else computeUntilMillis(sinceMillis)
        val elapsedMillis = (nowMillis - sinceMillis).coerceAtLeast(0L)
        val elapsedDays = ((elapsedMillis / ONE_DAY_MILLIS).toInt() + 1).coerceIn(1, SURVEILLANCE_DURATION_DAYS)
        val remainingMillis = (effectiveUntil - nowMillis).coerceAtLeast(0L)
        val remainingDays = if (remainingMillis == 0L) 0 else ((remainingMillis + ONE_DAY_MILLIS - 1L) / ONE_DAY_MILLIS).toInt().coerceIn(0, SURVEILLANCE_DURATION_DAYS)
        return elapsedDays to remainingDays
    }
}

data class SponsorAd(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sponsorName: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Partenaire Local",
    val promoCode: String = "",
    val ctaLabel: String = "Découvrir l'offre",
    val targetUrl: String = "",
    val badgeText: String = "Publicité Sponsorisée",
    val isActive: Boolean = true,
    val impressionsCount: Long = 0L,
    val clicksCount: Long = 0L,
    val createdAtMillis: Long = System.currentTimeMillis()
)

object PresenceHelper {
    private const val ONLINE_WINDOW_MILLIS = 3L * 60L * 1000L

    fun isRecentlyOnline(
        lastActiveAtMillis: Long,
        isOnline: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (lastActiveAtMillis <= 0L) return isOnline
        val age = (nowMillis - lastActiveAtMillis).coerceAtLeast(0L)
        return isOnline && age <= ONLINE_WINDOW_MILLIS
    }

    fun formatPresence(
        lastActiveAtMillis: Long,
        isOnline: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): String? {
        if (isRecentlyOnline(lastActiveAtMillis, isOnline, nowMillis)) {
            return "🟢 En ligne"
        }
        if (lastActiveAtMillis <= 0L) return null
        val elapsedMillis = (nowMillis - lastActiveAtMillis).coerceAtLeast(0L)
        val minutes = (elapsedMillis / 60_000L).toInt().coerceAtLeast(1)
        return when {
            minutes < 60 -> "🕒 Dernière connexion, il y a $minutes min"
            minutes < 24 * 60 -> "🕒 Dernière connexion, il y a ${minutes / 60} h"
            else -> "🕒 Dernière connexion, il y a ${minutes / (24 * 60)} j"
        }
    }
}

enum class PawHeatAlertLevel {
    NONE,
    WARNING,
    DANGER
}

data class PawHeatCheckResult(
    val level: PawHeatAlertLevel,
    val headline: String,
    val advice: String,
    val groundTempC: Int,
    val airTempC: Int
)

object PawHeatCheckHelper {
    fun evaluate(weather: CanineWeatherInfo): PawHeatCheckResult {
        return when {
            weather.asphaltRisk == PawAsphaltRisk.DANGER ||
                weather.groundEstimatedTempC >= 35 ||
                weather.airTempC >= 28 -> {
                PawHeatCheckResult(
                    level = PawHeatAlertLevel.DANGER,
                    headline = "🔴 Canicule & bitume brûlant (${weather.groundEstimatedTempC}°C au sol)",
                    advice = "Test des 7 secondes obligatoire (dos de la main sur l'asphalte). Privilégiez l'herbe, les sous-bois et emportez ${weather.recommendedWaterMl} ml d'eau.",
                    groundTempC = weather.groundEstimatedTempC,
                    airTempC = weather.airTempC
                )
            }
            weather.asphaltRisk == PawAsphaltRisk.CAUTION ||
                weather.groundEstimatedTempC >= 27 ||
                weather.airTempC >= 24 -> {
                PawHeatCheckResult(
                    level = PawHeatAlertLevel.WARNING,
                    headline = "🟡 Sol chaud (${weather.groundEstimatedTempC}°C au sol · ${weather.airTempC}°C air)",
                    advice = "Évitez le bitume en plein soleil pour protéger les coussinets. Préférez les zones ombragées et prévoyez ${weather.recommendedWaterMl} ml d'eau.",
                    groundTempC = weather.groundEstimatedTempC,
                    airTempC = weather.airTempC
                )
            }
            else -> {
                PawHeatCheckResult(
                    level = PawHeatAlertLevel.NONE,
                    headline = "🟢 Coussinets en sécurité (${weather.groundEstimatedTempC}°C au sol)",
                    advice = "Température douce idéale pour marcher.",
                    groundTempC = weather.groundEstimatedTempC,
                    airTempC = weather.airTempC
                )
            }
        }
    }
}

object WalkTimeParser {
    private val TIME_REGEX = Regex("""(\d{1,2})\s*[hH:]\s*(\d{0,2})""")

    fun parseWalkStartMillis(
        dateTimeText: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        val trimmed = dateTimeText.trim()
        if (trimmed.isEmpty()) return null
        val match = TIME_REGEX.find(trimmed) ?: return null
        val hour = match.groupValues[1].toIntOrNull()?.coerceIn(0, 23) ?: return null
        val minute = match.groupValues[2].toIntOrNull()?.coerceIn(0, 59) ?: 0

        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(java.util.Calendar.HOUR_OF_DAY, hour)
            set(java.util.Calendar.MINUTE, minute)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val lower = trimmed.lowercase(java.util.Locale.FRENCH)
        when {
            lower.contains("après-demain") -> cal.add(java.util.Calendar.DAY_OF_YEAR, 2)
            lower.contains("demain") -> cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
            lower.contains("samedi") -> advanceToDayOfWeek(cal, java.util.Calendar.SATURDAY, nowMillis)
            lower.contains("dimanche") -> advanceToDayOfWeek(cal, java.util.Calendar.SUNDAY, nowMillis)
            lower.contains("lundi") -> advanceToDayOfWeek(cal, java.util.Calendar.MONDAY, nowMillis)
            lower.contains("mardi") -> advanceToDayOfWeek(cal, java.util.Calendar.TUESDAY, nowMillis)
            lower.contains("mercredi") -> advanceToDayOfWeek(cal, java.util.Calendar.WEDNESDAY, nowMillis)
            lower.contains("jeudi") -> advanceToDayOfWeek(cal, java.util.Calendar.THURSDAY, nowMillis)
            lower.contains("vendredi") -> advanceToDayOfWeek(cal, java.util.Calendar.FRIDAY, nowMillis)
            else -> if (cal.timeInMillis <= nowMillis) cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    private fun advanceToDayOfWeek(
        cal: java.util.Calendar,
        targetDay: Int,
        nowMillis: Long
    ) {
        var safety = 0
        while ((cal.get(java.util.Calendar.DAY_OF_WEEK) != targetDay || cal.timeInMillis <= nowMillis) && safety < 8) {
            cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
            safety++
        }
    }

    /**
     * Calcule l'horodatage de déclenchement du rappel 1h avant la balade.
     * Si l'heure - 1h est déjà passée mais que la balade est à venir (ou proche), planifie dans 10s.
     */
    fun computePreWalkReminderTriggerMillis(
        dateTimeText: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val walkStart = parseWalkStartMillis(dateTimeText, nowMillis)
            ?: return nowMillis + 15_000L
        val oneHourBefore = walkStart - 3_600_000L
        return if (oneHourBefore > nowMillis + 5_000L) oneHourBefore else nowMillis + 10_000L
    }
}

object MatchSafetyHelper {
    private val ADMIN_EMAILS = setOf(
        "servicesp12345@gmail.com",
        "dogdate@netc.fr",
        "dogdate-assistance@netc.fr",
        "dogdate-france-pro@netc.fr",
        "dogdate-rennes@netc.fr",
        "dogdate-france@netc.fr",
        "noreply-dogdate@netc.fr"
    )

    fun isAdminOrOfficialProfile(profile: DatingProfile): Boolean {
        val emailLower = profile.human.email.trim().lowercase(java.util.Locale.ROOT)
        val nameTrimmed = profile.human.name.trim()
        return profile.id == "admin_official_support" ||
            profile.human.id == "admin_official_support" ||
            profile.human.isAdmin ||
            emailLower in ADMIN_EMAILS ||
            nameTrimmed.equals("DogDate", ignoreCase = true) ||
            nameTrimmed.equals("DogDate France", ignoreCase = true) ||
            nameTrimmed.equals("Dogdate - France", ignoreCase = true) ||
            nameTrimmed.contains("Équipe DogDate", ignoreCase = true) ||
            nameTrimmed.contains("Superviseur", ignoreCase = true)
    }

    fun isAdminOrOfficialMatch(match: MatchItem): Boolean {
        return match.id == "match_admin_official" || isAdminOrOfficialProfile(match.profile)
    }

    fun filterWalkEligibleMatches(matches: List<MatchItem>): List<MatchItem> {
        return matches.filterNot { isAdminOrOfficialMatch(it) }
    }
}

enum class AdminUserPlanPreset(
    val label: String,
    val emoji: String,
    val isProAccount: Boolean,
    val isProSubscribed: Boolean,
    val isPremium: Boolean
) {
    STANDARD("Standard", "👤", isProAccount = false, isProSubscribed = false, isPremium = false),
    PREMIUM("Premium", "✨", isProAccount = false, isProSubscribed = false, isPremium = true),
    PRO("Pro", "💼", isProAccount = true, isProSubscribed = false, isPremium = false),
    PRO_PLUS("Pro+", "⭐", isProAccount = true, isProSubscribed = true, isPremium = false),
    PRO_PREMIUM("Pro+ & Premium", "👑", isProAccount = true, isProSubscribed = true, isPremium = true)
}

object AdminAccountHelper {
    fun isPendingCertification(human: HumanProfile): Boolean {
        if (human.isCertifiedMaster) return false
        if (human.certificationStatus == "PENDING_VERIFICATION") return true
        if (human.certificationStatus == "REJECTED" || human.certificationStatus == "CERTIFIED") return false
        return !human.certificationPhotoUri.isNullOrBlank() || !human.certificationPhotoBase64.isNullOrBlank()
    }

    fun resolvePlanPreset(human: HumanProfile): AdminUserPlanPreset = when {
        human.isProSubscribed && human.isPremium -> AdminUserPlanPreset.PRO_PREMIUM
        human.isProSubscribed -> AdminUserPlanPreset.PRO_PLUS
        human.isProAccount && human.isPremium -> AdminUserPlanPreset.PRO_PREMIUM
        human.isProAccount -> AdminUserPlanPreset.PRO
        human.isPremium -> AdminUserPlanPreset.PREMIUM
        else -> AdminUserPlanPreset.STANDARD
    }

    fun applyPlanToProfile(profile: DatingProfile, preset: AdminUserPlanPreset): DatingProfile {
        return profile.copy(
            human = profile.human.copy(
                isProAccount = preset.isProAccount,
                isProSubscribed = preset.isProSubscribed,
                isPremium = preset.isPremium
            )
        )
    }

    fun mergeProfilesAndAdminUsers(
        datingProfiles: List<DatingProfile>,
        adminUsers: List<DatingProfile>
    ): List<DatingProfile> {
        if (adminUsers.isEmpty()) return datingProfiles
        val usersById = adminUsers.associateBy { it.id }
        val merged = datingProfiles.map { publicProfile ->
            val privateUser = usersById[publicProfile.id] ?: return@map publicProfile
            val resolvedCertStatus = privateUser.human.certificationStatus.takeIf { it != "NOT_REQUESTED" }
                ?: publicProfile.human.certificationStatus
            val resolvedCertified = when (resolvedCertStatus) {
                "CERTIFIED" -> true
                "REJECTED", "PENDING_VERIFICATION" -> false
                else -> privateUser.human.isCertifiedMaster || publicProfile.human.isCertifiedMaster
            }
            val isRejected = resolvedCertStatus == "REJECTED"
            publicProfile.copy(
                human = publicProfile.human.copy(
                    email = privateUser.human.email.ifBlank { publicProfile.human.email },
                    isProAccount = privateUser.human.isProAccount,
                    isProSubscribed = privateUser.human.isProSubscribed,
                    isPremium = privateUser.human.isPremium,
                    isCertifiedMaster = resolvedCertified,
                    certificationStatus = resolvedCertStatus,
                    certificationPhotoBase64 = if (isRejected) null else {
                        privateUser.human.certificationPhotoBase64 ?: publicProfile.human.certificationPhotoBase64
                    },
                    certificationPhotoUri = if (isRejected) null else {
                        privateUser.human.certificationPhotoUri ?: publicProfile.human.certificationPhotoUri
                    },
                    certificationText = if (isRejected) "" else {
                        privateUser.human.certificationText.ifBlank { publicProfile.human.certificationText }
                    },
                    proBusinessName = privateUser.human.proBusinessName.ifBlank { publicProfile.human.proBusinessName },
                    isAdmin = privateUser.human.isAdmin || publicProfile.human.isAdmin
                )
            )
        }
        val existingIds = datingProfiles.map { it.id }.toSet()
        val onlyInUsers = adminUsers.filter { it.id !in existingIds }
        return merged + onlyInUsers
    }
}


