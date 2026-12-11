package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.billing.PlayBillingManager
import com.example.billing.PlayBillingUiState
import com.example.billing.SubscriptionCatalog
import com.example.data.AiMessageTone
import com.example.data.DogDatingData
import com.example.data.ExtendedDogDateData
import com.example.data.FirestoreDogDatingRepository
import com.example.data.GeminiService
import com.example.data.GoogleAuthHelper
import com.example.location.LocationHelper
import com.example.model.*
import com.example.notifications.DogDatingNotificationHelper
import com.example.utils.BackgroundEmailHelper
import com.example.utils.GmailEmailService
import com.example.utils.LauncherIconHelper
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

data class UserProfileData(
    val id: String = "current_user",
    val email: String = "", // Adresse email de connexion
    val phoneNumber: String = "", // Numéro de téléphone pour faciliter la prise de contact (privé par défaut)
    val authProvider: String = "", // "Google", "Facebook", "Email"
    val lastName: String = "", // Nom (gardé confidentiel, non affiché en recherche)
    val firstName: String = "", // Prénom (juste prénom marqué lors de la recherche)
    val gender: UserGender = UserGender.HOMME, // Sexe
    val datingIntent: DatingIntent = DatingIntent.COUPLE, // Type de rencontre mis en avant (couple, amitié, etc.)
    val lookingForGender: LookingForGender = LookingForGender.TOUS, // Type de sexe recherché
    val hasPet: Boolean = true, // A un animal ou non
    val petPartnerPreference: PetPartnerPreference = PetPartnerPreference.WITH_PET_OR_LOVES_ANIMALS, // Recherche personne avec animal ou qui aime les animaux
    val locality: String = "France",
    val birthDate: String = "", // Date de naissance
    val calculatedAge: Int = 0, // Âge affiché calculé
    val isAdultVerified: Boolean = false, // Attestation & vérification de majorité 18+
    val adultVerifiedAtMillis: Long = 0L, // Horodatage de vérification 18+
    val profession: String = "",
    val bio: String = "",
    val isAccountCreated: Boolean = false,
    val latitude: Double = 46.6034,
    val longitude: Double = 1.8883,
    val isCertifiedMaster: Boolean = false, // Badge Maître Certifié (selfie + texte de validation)
    val certificationStatus: String = "NOT_REQUESTED", // NOT_REQUESTED, PENDING_VERIFICATION, CERTIFIED, REJECTED
    val certificationPhotoUri: String? = null,
    val certificationText: String = "",
    val isAdmin: Boolean = false,
    val isPremium: Boolean = false,
    val isProAccount: Boolean = false,
    val isProSubscribed: Boolean = false,
    val subscriptionProductId: String = "",
    val subscriptionExpiresAtMillis: Long = 0L,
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
    val trustRating: Float = 4.9f,
    val reviewCount: Int = 0,
    // Photos spécifiques du profil
    val selfieDuoPhotoUri: String? = null, // 1. Selfie Duo (Personne + Chien) - Photo principale de la carte
    val personPhotoUri: String? = null,    // 2. Photo de la personne (seule)
    // Premier chien (pour compatibilité et accès direct)
    val dogName: String = "",
    val dogBreed: DogBreed = DogBreed.GOLDEN_RETRIEVER,
    val customBreedName: String = "", // Nom personnalisé si Non répertorié
    val dogAgeYears: Int = 1,
    val dogAgeMonths: Int = 0,
    val dogGender: String = "Mâle",
    val dogSize: DogSize = DogSize.MOYEN,
    val dogEnergy: DogEnergy = DogEnergy.EQUILIBRE,
    val dogPlayStyle: DogPlayStyle = DogPlayStyle.SPRINTER,
    val goodWithKids: Boolean = true,
    val dogTemperament: List<String> = emptyList(),
    val favoriteWalkSpot: String = "",
    val dogPhotos: List<String> = emptyList(), // 3. Photos du chien
    val yellowRibbon: YellowRibbonStatus = YellowRibbonStatus.TRES_SOCIABLE,
    val isDogVaccinated: Boolean = true,
    val dogIcadNumber: String = "",
    val dogWeightKg: Double = 18.5,
    val dogHealthRecord: DogHealthRecord = DogHealthRecord(),
    // Réseaux Sociaux
    val instagram: String = "",
    val tiktok: String = "",
    val facebook: String = "",
    val petInstagram: String = "",
    // Multi-chiens complet
    val dogs: List<DogProfile> = emptyList(),
    // Notification direct nouveau profil à proximité
    val notifyOnNewNearbyProfile: Boolean = true,
    // Nouvelles fonctionnalités Rencontres, Horaires, Flash Walk & Sécurité
    val prompts: List<ProfilePromptAnswer> = emptyList(),
    val walkTimeSlots: List<WalkTimeSlot> = emptyList(),
    val flashWalkExpiresAtMillis: Long = 0L,
    val flashWalkNote: String = "",
    val openForDiscoveryWalk: Boolean = false,
    val trustedSafetyContact: TrustedSafetyContact = TrustedSafetyContact(),
    val isIncognitoPaused: Boolean = false,
    val incognitoReason: String = "",
    val activeWalkDogId: String = "",
    val timeCreditsBalance: Int = 0,
    val carePassport: DogCarePassport = DogCarePassport(),
    val proBlockedSlots: Set<String> = emptySet()
) {
    fun isFlashWalkActive(nowMillis: Long = System.currentTimeMillis()): Boolean =
        flashWalkExpiresAtMillis > nowMillis
    val activeWalkDog: DogProfile?
        get() = allDogs.firstOrNull { it.id == activeWalkDogId } ?: allDogs.firstOrNull()
    val allDogs: List<DogProfile>
        get() = if (!hasPet) {
            emptyList()
        } else if (dogs.isNotEmpty()) {
            dogs
        } else if (dogName.isNotBlank()) {
            listOf(
                DogProfile(
                    name = dogName,
                    breed = dogBreed,
                    customBreedName = customBreedName,
                    ageYears = dogAgeYears,
                    ageMonths = dogAgeMonths,
                    gender = dogGender,
                    size = dogSize,
                    energy = dogEnergy,
                    playStyle = dogPlayStyle,
                    goodWithKids = goodWithKids,
                    temperament = dogTemperament,
                    favoriteWalkType = favoriteWalkSpot,
                    photoUris = dogPhotos,
                    yellowRibbon = yellowRibbon,
                    isVaccinated = isDogVaccinated,
                    icadNumber = dogIcadNumber,
                    weightKg = dogWeightKg,
                    healthRecord = dogHealthRecord,
                    instagramHandle = petInstagram
                )
            )
        } else emptyList()
}

data class SwipeHistoryEntry(
    val profileId: String,
    val previousIndex: Int,
    val wasRightSwipe: Boolean,
    val wasSuperWoof: Boolean = false
)

data class DogDatingUiState(
    val profiles: List<DatingProfile> = DogDatingData.INITIAL_PROFILES,
    val currentIndex: Int = 0,
    val swipeHistory: List<SwipeHistoryEntry> = emptyList(),
    val hiddenConversationIds: Set<String> = emptySet(),
    val filterCriteria: FilterCriteria = FilterCriteria(),
    val matches: List<MatchItem> = DogDatingData.INITIAL_MATCHES,
    val favorites: List<FavoriteProfileItem> = emptyList(), // Profils en favoris (envoi aléatoire programmé)
    val currentMatchCelebration: DatingProfile? = null,
    val viewingProfileDetails: DatingProfile? = null,
    val isFilterDialogVisible: Boolean = false,
    val walkInviteTarget: DatingProfile? = null,
    val activeChatMatch: MatchItem? = null,
    val favoriteDialogTarget: DatingProfile? = null,
    val walkReviewTarget: DuoWalkInvitation? = null,
    val isMasterCertifOpen: Boolean = false,
    val userProfile: UserProfileData = UserProfileData(),
    val isEditProfileOpen: Boolean = false,
    val isCreateAccountOpen: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isFirebaseSyncing: Boolean = false,
    val firebaseUserId: String? = null,
    val firebaseAuthEmail: String? = null,
    val firebaseStatusMessage: String? = null,
    val isGeneratingAiMessage: Boolean = false,
    val lastGeneratedAiMessage: String? = null,
    val areSwipeRemindersEnabled: Boolean = true,
    val areMessageAlertsEnabled: Boolean = true,
    val userLatitude: Double? = null,
    val userLongitude: Double? = null,
    val isLocationPermissionGranted: Boolean = false,
    val isWelcomeRecapOpen: Boolean = false,
    val isFirstUsePersonalizationOpen: Boolean = false,
    val isTutorialOpen: Boolean = false,
    val appExperienceMode: com.example.ui.components.AppExperienceMode = com.example.ui.components.AppExperienceMode.BASIC,
    val shouldRequestPermissionsAfterRegistration: Boolean = false,
    val isDarkMode: Boolean? = null,
    val wallpaperStyle: com.example.ui.components.AppWallpaperStyle = com.example.ui.components.AppWallpaperStyle.PARC_ENSOLEILLE,
    val aiSupportTargetPage: String? = null, // "LOGIN" or "PROFILE" when open
    val nearbyRadiusKm: Double = 5.0,
    val nearbyBreedFilter: DogBreed? = null,
    val nearbyMinDogAge: Int? = null,
    val nearbyMaxDogAge: Int? = null,
    val nearbyProfiles: List<DatingProfile> = emptyList(),
    val isNearbyLoading: Boolean = false,
    val selectedLogoId: String = "crest_dating",
    val menuLayoutStyle: com.example.ui.components.MenuLayoutStyle = com.example.ui.components.MenuLayoutStyle.BARRE_CENTRE,
    val isLogoSelectionOpen: Boolean = false,
    val viewingDogProfile: DogProfile? = null,
    // 🗺️ Carte des parcs & balades collectives & alertes de sécurité
    val collectiveWalks: List<CollectiveWalk> = DogDatingData.INITIAL_COLLECTIVE_WALKS,
    val collectiveChatMessages: Map<String, List<CollectiveChatMessage>> = emptyMap(),
    val dangerAlerts: List<DangerAlert> = DogDatingData.INITIAL_DANGER_ALERTS,
    val lostDogAlerts: List<LostDogAlert> = DogDatingData.INITIAL_LOST_DOG_ALERTS,
    val selectedSpotForDetail: DogParkSpot? = null,
    val activeGroupChatWalk: CollectiveWalk? = null,
    val isCreateCollectiveWalkOpen: Boolean = false,
    val isReportDangerOpen: Boolean = false,
    val isReportLostDogOpen: Boolean = false,
    val favoriteSpotIds: Set<String> = emptySet(),
    val favoriteRouteIds: Set<String> = emptySet(),
    val walkLogbook: List<WalkLogEntry> = DogDatingData.INITIAL_WALK_LOGBOOK,
    val vetEmergencies: List<VetEmergencyClinic> = DogDatingData.RENNES_VET_EMERGENCIES,
    val dogSittingRequests: List<DogSittingHelpRequest> = DogDatingData.INITIAL_DOG_SITTING_REQUESTS,
    val petSittingOffers: List<PetSittingOffer> = emptyList(),
    val dogProfessionals: List<DogProfessional> = DogDatingData.RENNES_DOG_PROFESSIONALS,
    val canineWeather: CanineWeatherInfo = DogDatingData.DEFAULT_CANINE_WEATHER,
    // 🐾 Check-in "En balade maintenant" & Chiens en direct dans les parcs
    val activeParkCheckIn: DogWalkCheckIn? = null,
    val isCheckInDialogOpen: Boolean = false,
    val liveParkCheckIns: List<DogWalkCheckIn> = emptyList(),
    val isAdminDialogOpen: Boolean = false,
    val initialAdminTab: com.example.ui.components.AdminTab = com.example.ui.components.AdminTab.OVERVIEW,
    // 🩺 Rappels de santé (Vaccins, Vermifuges, Antiparasitaires)
    val healthReminders: List<HealthReminderItem> = emptyList(),
    // 🚨 Affiche officielle SOS Chien Perdu
    val selectedLostDogForPoster: LostDogAlert? = null,
    // 🚨 Signalements & modération (supervision humaine + avis IA)
    val moderationReports: List<com.example.model.ModerationReport> = emptyList(),
    // 🌟 Nouvelles fonctionnalités : Réactions, Itinéraires, Sécurité, Clubs, Troc, Croissance, Pro, En Promenade
    val walkRoutes: List<WalkRoute> = DogDatingData.RENNES_WALK_ROUTES,
    val photoReactions: List<PhotoDetailReaction> = emptyList(),
    val routeReviews: List<WalkRouteReview> = emptyList(),
    val parkStamps: Map<String, Int> = emptyMap(),
    val safetyWalkSessions: List<SafetyWalkSession> = emptyList(),
    val affinityClubs: List<AffinityClub> = DogDatingData.INITIAL_AFFINITY_CLUBS,
    val clubPosts: List<ClubPost> = emptyList(),
    val accessorySwaps: List<AccessorySwapItem> = emptyList(),
    val solidarityWalks: List<SolidarityWalkEvent> = DogDatingData.INITIAL_SOLIDARITY_WALKS,
    val dogGrowthEntries: List<DogGrowthEntry> = emptyList(),
    val liveSittingReports: List<LiveSittingReport> = emptyList(),
    val lastWalkTracker: LastWalkTracker = LastWalkTracker(),
    val isOneHandWalkModeOpen: Boolean = false,
    val discoveryWalkTarget: DatingProfile? = null,
    val proAppointments: List<ProAppointment> = emptyList(),
    val isDogReadinessQuizOpen: Boolean = false,
    // Nouvelles fonctionnalités étendues (Adoption, Messagerie, Carte/GPS, Pro, Santé/Éduc)
    val isIdealDogQuizOpen: Boolean = false,
    val shelterAdoptableDogs: List<ShelterAdoptableDog> = ExtendedDogDateData.SHELTER_ADOPTABLE_DOGS,
    val coWalkRequests: List<NeighborhoodCoWalkRequest> = ExtendedDogDateData.INITIAL_CO_WALK_REQUESTS,
    val timeCreditTransactions: List<TimeCreditTransaction> = ExtendedDogDateData.INITIAL_TIME_CREDITS,
    val wazeReports: List<WazeMapReport> = ExtendedDogDateData.INITIAL_WAZE_REPORTS,
    val walkPolls: List<WalkPoll> = emptyList(),
    val sharedWalkPhotos: List<SharedWalkPhoto> = emptyList(),
    val walkGpsTracks: List<WalkGpsTrack> = emptyList(),
    val monthlyChallenges: List<MonthlyChallenge> = ExtendedDogDateData.INITIAL_MONTHLY_CHALLENGES,
    val proReviews: List<ProClientReview> = emptyList(),
    val completedTrainingSteps: Set<String> = emptySet(),
    val travelChecklistIdsChecked: Set<String> = emptySet(),
    val loginBanErrorMessage: String? = null,
    val surveillanceActivityLogsMap: Map<String, List<SurveillanceActivityEntry>> = emptyMap(),
    val auditingUserId: String? = null,
    // Monétisation & Abonnements Google Play (Premium Particuliers & Pro Payant)
    val incomingLikeUserIds: List<String> = emptyList(),
    val dailyLikesUsed: Int = 0,
    val dailySuperWoofsUsed: Int = 0,
    val dailyUndoUsed: Int = 0,
    val dailyAiIcebreakersUsed: Int = 0,
    val isSubscriptionDialogOpen: Boolean = false,
    val subscriptionDialogInitialTab: Int = 0,
    val subscriptionStatusNotice: String? = null,
    val billingState: PlayBillingUiState = PlayBillingUiState(),
    // Publicités Sponsors (toutes les 20 swipes)
    val sponsorAds: List<SponsorAd> = emptyList(),
    val totalSwipesCount: Int = 0,
    val activeSponsorAdModal: SponsorAd? = null,
    val isSponsorPartnerFallbackModalOpen: Boolean = false,
    val adminUsers: List<DatingProfile> = emptyList()
)

class DogDatingViewModel(
    application: Application,
    private var repository: FirestoreDogDatingRepository? = null
) : AndroidViewModel(application) {

    private val geminiService = GeminiService()

    private val _uiState = MutableStateFlow(DogDatingUiState())
    val uiState: StateFlow<DogDatingUiState> = _uiState.asStateFlow()

    private var playBillingManager: PlayBillingManager? = null

    private var chatMessagesJob: Job? = null
    private var incomingSwipesJob: Job? = null
    private var nearbyJob: Job? = null
    private var profilesRealtimeJob: Job? = null
    private var parkCheckInsJob: Job? = null
    private var collectiveWalksJob: Job? = null
    private var collectiveChatJob: Job? = null
    private var lostDogsJob: Job? = null
    private var adminAnnouncementsJob: Job? = null
    private var moderationReportsJob: Job? = null
    private var userConversationsJob: Job? = null
    private var petSittingOffersJob: Job? = null
    private var photoReactionsJob: Job? = null
    private var routeReviewsJob: Job? = null
    private var affinityClubsJob: Job? = null
    private var clubPostsJob: Job? = null
    private var accessorySwapsJob: Job? = null
    private var solidarityWalksJob: Job? = null
    private var liveSittingReportsJob: Job? = null
    private var localProfessionalsJob: Job? = null
    private var proAppointmentsJob: Job? = null
    private var wazeReportsJob: Job? = null
    private var walkPollsJob: Job? = null
    private var sharedPhotosJob: Job? = null
    private var neighborhoodCoWalksJob: Job? = null
    private var proReviewsJob: Job? = null
    private var surveillanceJob: Job? = null
    private var sponsorAdsJob: Job? = null
    private var dangerAlertsJob: Job? = null
    private var adminUsersJob: Job? = null
    private var ownUserProfileJob: Job? = null
    private val latestSurveillanceMap = mutableMapOf<String, com.example.data.ProfileSurveillanceStatus>()
    private val knownProfileIds = mutableSetOf<String>()
    private var isFirstProfilesEmission = true
    private val notifiedSwipeIds = mutableSetOf<String>()
    private val knownConvMessageTimestamps = mutableMapOf<String, Long>()
    private val seenSittingCoWalkIds = mutableSetOf<String>()
    private var isFirstCoWalkEmission = true

    private fun isCurrentUserAdmin(): Boolean {
        return BackgroundEmailHelper.isAuthenticatedSupervisor()
    }

    fun getEffectiveUserId(): String {
        val authUid = FirebaseAuth.getInstance().currentUser?.uid
        if (!authUid.isNullOrBlank()) return authUid
        val stateUid = _uiState.value.firebaseUserId
        if (!stateUid.isNullOrBlank()) return stateUid
        val profileUid = _uiState.value.userProfile.id
        if (profileUid.isNotBlank() && profileUid != "user_me" && profileUid != "current_user") return profileUid
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        var deviceId = prefs.getString("unique_device_user_id", null)
        if (deviceId.isNullOrBlank()) {
            deviceId = "user_" + UUID.randomUUID().toString().replace("-", "").take(10)
            prefs.edit().putString("unique_device_user_id", deviceId).apply()
        }
        return deviceId
    }

    fun getAllOwnUserIds(): Set<String> {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        return buildSet {
            FirebaseAuth.getInstance().currentUser?.uid?.takeIf { it.isNotBlank() }?.let { add(it) }
            _uiState.value.firebaseUserId?.takeIf { it.isNotBlank() }?.let { add(it) }
            _uiState.value.userProfile.id.takeIf {
                it.isNotBlank() && it != "user_me" && it != "current_user"
            }?.let { add(it) }
            prefs.getString("unique_device_user_id", null)?.takeIf { it.isNotBlank() }?.let { add(it) }
            prefs.getString("user_id", null)?.takeIf { it.isNotBlank() }?.let { add(it) }
        }
    }

    private fun cancelAllRealtimeObservers() {
        chatMessagesJob?.cancel()
        incomingSwipesJob?.cancel()
        nearbyJob?.cancel()
        profilesRealtimeJob?.cancel()
        parkCheckInsJob?.cancel()
        collectiveWalksJob?.cancel()
        collectiveChatJob?.cancel()
        lostDogsJob?.cancel()
        adminAnnouncementsJob?.cancel()
        moderationReportsJob?.cancel()
        userConversationsJob?.cancel()
        petSittingOffersJob?.cancel()
        photoReactionsJob?.cancel()
        routeReviewsJob?.cancel()
        affinityClubsJob?.cancel()
        clubPostsJob?.cancel()
        accessorySwapsJob?.cancel()
        solidarityWalksJob?.cancel()
        liveSittingReportsJob?.cancel()
        localProfessionalsJob?.cancel()
        proAppointmentsJob?.cancel()
        wazeReportsJob?.cancel()
        walkPollsJob?.cancel()
        sharedPhotosJob?.cancel()
        neighborhoodCoWalksJob?.cancel()
        proReviewsJob?.cancel()
        surveillanceJob?.cancel()
        sponsorAdsJob?.cancel()
        dangerAlertsJob?.cancel()
        adminUsersJob?.cancel()
        ownUserProfileJob?.cancel()
    }

    private fun startAllRealtimeObservers() {
        val repo = repository ?: return
        val authUser = FirebaseAuth.getInstance().currentUser
        if (authUser == null) {
            // Ne jamais ouvrir de flux Firestore non authentifié avant la connexion utilisateur
            return
        }
        loadProfilesFromFirestore()
        startObservingProfilesRealTime()
        startObservingParkCheckIns()
        startObservingCollectiveWalks()
        startObservingCollectiveChatMessages()
        startObservingLostDogAlerts()
        startObservingDangerAlerts()
        if (isCurrentUserAdmin()) {
            startObservingModerationReports()
            startObservingAdminUsers()
        }
        startObservingPetSittingOffers()
        startObservingProAppointments()
        startObservingCommunityEnhancements()
        startObservingExtendedFeatures()
        startObservingSurveillanceProfiles()
        startObservingSponsorAds()

        val uid = getEffectiveUserId()
        if (!isCurrentUserAdmin()) {
            startObservingOwnUserProfile(uid)
        }
        startListeningToIncomingSwipes(uid)
        startObservingAdminAnnouncements()
        startObservingUserConversations()
    }

    init {
        DogDatingNotificationHelper.initChannels(application)
        val prefs = application.getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        val hasSeenTutorial = prefs.getBoolean("has_seen_tutorial", false)
        val hasSeenWelcomeRecap = prefs.getBoolean("has_seen_welcome_recap", false)
        val savedLogo = prefs.getString("selected_app_logo", "crest_dating") ?: "crest_dating"
        val savedMenuLayout = com.example.ui.components.MenuLayoutStyle.fromStorageKey(
            prefs.getString("menu_layout_style", null)
        )
        val savedExperienceMode = com.example.ui.components.AppExperienceMode.fromStorageKey(
            prefs.getString("app_experience_mode", null)
        )
        val savedWallpaperStyle = com.example.ui.components.AppWallpaperStyle.fromStorageKey(
            prefs.getString("wallpaper_style", null)
        )
        LauncherIconHelper.applyLauncherIcon(application, savedLogo)
        val savedIsLoggedIn = prefs.getBoolean("is_logged_in", false)
        var deviceUniqueId = prefs.getString("unique_device_user_id", null)
        if (deviceUniqueId.isNullOrBlank()) {
            deviceUniqueId = "user_" + UUID.randomUUID().toString().replace("-", "").take(10)
            prefs.edit().putString("unique_device_user_id", deviceUniqueId).apply()
        }
        val savedUserId = prefs.getString("user_id", deviceUniqueId) ?: deviceUniqueId
        val savedUserEmail = prefs.getString("user_email", null)
        val savedProfile = loadUserProfileFromPrefs(prefs)
        val isSavedSupervisor = BackgroundEmailHelper.isAuthenticatedSupervisor()
        if (isSavedSupervisor) {
            DogDatingNotificationHelper.cancelSwipeReminder(application)
        } else {
            DogDatingNotificationHelper.scheduleDailySwipeReminder(application)
        }

        prefs.getStringSet("notified_swipe_ids", emptySet())?.let { persistedSwipes ->
            notifiedSwipeIds.addAll(persistedSwipes)
        }

        val adminMessages = loadAdminMessages(prefs)
        val adminMatch = MatchItem(
            id = "match_admin_official",
            profile = ADMIN_OFFICIAL_PROFILE,
            matchedDate = "Officiel",
            messages = adminMessages,
            hasUnread = false
        )

        val savedStamps = loadParkStampsFromPrefs(prefs)
        val savedLastWalkMillis = prefs.getLong("last_walk_at_millis", 0L)
        val savedLastWalkSpot = prefs.getString("last_walk_spot", "") ?: ""
        val savedHiddenConvs = prefs.getStringSet("hidden_conversation_ids", emptySet())?.toSet() ?: emptySet()
        val savedTotalSwipes = prefs.getInt("total_swipes_count", 0).coerceAtLeast(0)

        _uiState.update {
            val initialMatches = (if (it.matches.any { m -> m.id == "match_admin_official" }) {
                it.matches
            } else {
                listOf(adminMatch) + it.matches
            }).filterNot { m -> m.id in savedHiddenConvs }
            val effectiveUserProfile = (savedProfile ?: it.userProfile).let { up ->
                if (isSavedSupervisor) {
                    up.copy(
                        id = savedUserId,
                        isAdmin = true,
                        isProAccount = false,
                        hasPet = false,
                        dogName = "",
                        dogs = emptyList()
                    )
                } else {
                    up.copy(id = savedUserId)
                }
            }
            it.copy(
                selectedLogoId = savedLogo,
                menuLayoutStyle = savedMenuLayout,
                appExperienceMode = savedExperienceMode,
                wallpaperStyle = savedWallpaperStyle,
                isLoggedIn = savedIsLoggedIn,
                firebaseUserId = savedUserId,
                firebaseAuthEmail = savedUserEmail,
                userProfile = effectiveUserProfile,
                matches = initialMatches,
                hiddenConversationIds = savedHiddenConvs,
                parkStamps = savedStamps,
                lastWalkTracker = LastWalkTracker(savedLastWalkMillis, savedLastWalkSpot),
                areSwipeRemindersEnabled = if (isSavedSupervisor) false else it.areSwipeRemindersEnabled,
                totalSwipesCount = savedTotalSwipes
            )
        }
        refreshDailyQuotasFromPrefs(prefs)
        val hasPersonalizedInitialUi = prefs.getBoolean("has_personalized_initial_ui", false)
        if (!hasSeenWelcomeRecap && !savedIsLoggedIn) {
            _uiState.update { it.copy(isWelcomeRecapOpen = true) }
        } else if (savedIsLoggedIn && !isSavedSupervisor && !hasPersonalizedInitialUi) {
            _uiState.update { it.copy(isFirstUsePersonalizationOpen = true) }
        } else if (savedIsLoggedIn && !hasSeenTutorial && !isSavedSupervisor) {
            _uiState.update { it.copy(isTutorialOpen = true) }
        }
        initPlayBilling(application)
        checkExistingFirebaseSession()
        startAllRealtimeObservers()
    }

    companion object {
        const val FREE_DAILY_LIKES_LIMIT = 15
        const val FREE_DAILY_SUPER_WOOF_LIMIT = 1
        const val PREMIUM_DAILY_SUPER_WOOF_LIMIT = 5
        const val FREE_DAILY_UNDO_LIMIT = 1
        const val FREE_DAILY_AI_ICEBREAKER_LIMIT = 3
        const val FREE_PRO_MAX_ACTIVE_OFFERS = 1

        val ADMIN_OFFICIAL_PROFILE = DatingProfile(
            id = "admin_official_support",
            human = HumanProfile(
                id = "admin_official_support",
                name = "Équipe DogDate ⚡ (Admin)",
                age = 30,
                hasPet = false,
                profession = "Support & Annonces officielles",
                city = "France",
                distanceKm = 0.0,
                bio = "Compte officiel DogDate pour les annonces communautaires, l'assistance technique et la modération.",
                favoriteSpots = listOf("Toute la France"),
                walkHabits = "Support officiel 7j/7",
                isCertifiedMaster = true,
                certificationStatus = "CERTIFIED",
                email = BackgroundEmailHelper.DOGDATE_SUPPORT_EMAIL,
                isAdmin = true
            ),
            dog = DogProfile(
                name = "",
                breed = DogBreed.NON_REPERTORIE,
                ageYears = 0,
                ageMonths = 0,
                gender = "",
                size = DogSize.MOYEN,
                energy = DogEnergy.EQUILIBRE,
                playStyle = DogPlayStyle.CALME_RENIFLEUR,
                goodWithKids = true,
                temperament = emptyList(),
                favoriteWalkType = "",
                isVaccinated = false,
                weightKg = 0.0
            ),
            dogs = emptyList(),
            compatibilityPercentage = 100
        )

        fun calculateAge(birthDateStr: String): Int {
            val trimmed = birthDateStr.trim()
            if (trimmed.isBlank()) return 0
            return try {
                val parts = trimmed.split("/", "-", ".").map { it.trim() }
                if (parts.size != 3) return 0
                val (day, month, year) = if (parts[0].length == 4 && parts[1].length in 1..2 && parts[2].length in 1..2) {
                    Triple(parts[2].toInt(), parts[1].toInt(), parts[0].toInt())
                } else if (parts[0].length in 1..2 && parts[1].length in 1..2 && parts[2].length == 4) {
                    Triple(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
                } else {
                    return 0
                }
                val today = Calendar.getInstance()
                val currentYear = today.get(Calendar.YEAR)
                if (year !in 1900..currentYear || month !in 1..12 || day !in 1..31) return 0

                val birthCal = Calendar.getInstance().apply {
                    isLenient = false
                    clear()
                    set(year, month - 1, day)
                    timeInMillis
                }
                if (birthCal.after(today)) return 0

                var age = today.get(Calendar.YEAR) - birthCal.get(Calendar.YEAR)
                val todayMonth = today.get(Calendar.MONTH)
                val birthMonth = birthCal.get(Calendar.MONTH)
                val todayDay = today.get(Calendar.DAY_OF_MONTH)
                val birthDay = birthCal.get(Calendar.DAY_OF_MONTH)
                if (todayMonth < birthMonth || (todayMonth == birthMonth && todayDay < birthDay)) {
                    age--
                }
                if (age in 1..120) age else 0
            } catch (_: Exception) {
                0
            }
        }
    }

    private fun loadAdminMessages(prefs: android.content.SharedPreferences): List<ChatMessage> {
        val saved = prefs.getString("admin_messages_history", null)
        if (saved.isNullOrBlank()) {
            return listOf(
                ChatMessage(
                    id = "admin_welcome",
                    sender = "THEM",
                    text = "📢 Bienvenue sur DogDate France !\n\nCet espace officiel vous permet de recevoir les annonces de l'équipe, les alertes canines et d'échanger avec nous.",
                    timestamp = "Support"
                )
            )
        }
        return try {
            val array = org.json.JSONArray(saved)
            val list = mutableListOf<ChatMessage>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    ChatMessage(
                        id = obj.optString("id", "msg_$i"),
                        sender = obj.optString("sender", "THEM"),
                        text = obj.optString("text", ""),
                        timestamp = obj.optString("timestamp", "Récent")
                    )
                )
            }
            if (list.isEmpty()) {
                listOf(
                    ChatMessage(
                        id = "admin_welcome",
                        sender = "THEM",
                        text = "📢 Bienvenue sur DogDate France !\n\nCet espace officiel vous permet de recevoir les annonces de l'équipe, les alertes canines et d'échanger avec nous.",
                        timestamp = "Support"
                    )
                )
            } else list
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveAdminMessages(prefs: android.content.SharedPreferences, messages: List<ChatMessage>) {
        try {
            val array = org.json.JSONArray()
            for (m in messages) {
                val obj = org.json.JSONObject()
                obj.put("id", m.id)
                obj.put("sender", m.sender)
                obj.put("text", m.text)
                obj.put("timestamp", m.timestamp)
                array.put(obj)
            }
            prefs.edit().putString("admin_messages_history", array.toString()).apply()
        } catch (e: Exception) {
            // ignore
        }
    }

    private fun saveUserProfileToPrefs(prefs: android.content.SharedPreferences, profile: UserProfileData) {
        prefs.edit()
            .putString("prof_first_name", profile.firstName)
            .putString("prof_last_name", profile.lastName)
            .putString("prof_email", profile.email)
            .putString("prof_phone", profile.phoneNumber)
            .putString("prof_gender", profile.gender.name)
            .putString("prof_intent", profile.datingIntent.name)
            .putString("prof_looking_for", profile.lookingForGender.name)
            .putBoolean("prof_has_pet", profile.hasPet)
            .putString("prof_pet_partner_pref", profile.petPartnerPreference.name)
            .putString("prof_locality", profile.locality)
            .putFloat("prof_lat", profile.latitude.toFloat())
            .putFloat("prof_lon", profile.longitude.toFloat())
            .putString("prof_birth_date", profile.birthDate)
            .putInt("prof_age", profile.calculatedAge)
            .putBoolean("prof_adult_verified", profile.isAdultVerified)
            .putLong("prof_adult_verified_at", profile.adultVerifiedAtMillis)
            .putString("prof_profession", profile.profession)
            .putString("prof_bio", profile.bio)
            .putString("prof_selfie_duo", profile.selfieDuoPhotoUri ?: "")
            .putString("prof_person_photo", profile.personPhotoUri ?: "")
            .putString("prof_dog_name", profile.dogName)
            .putString("prof_dog_breed", profile.dogBreed.name)
            .putString("prof_custom_breed", profile.customBreedName)
            .putInt("prof_dog_age_y", profile.dogAgeYears)
            .putInt("prof_dog_age_m", profile.dogAgeMonths)
            .putString("prof_dog_gender", profile.dogGender)
            .putString("prof_dog_size", profile.dogSize.name)
            .putString("prof_dog_energy", profile.dogEnergy.name)
            .putString("prof_dog_play_style", profile.dogPlayStyle.name)
            .putBoolean("prof_good_with_kids", profile.goodWithKids)
            .putString("prof_favorite_walk", profile.favoriteWalkSpot)
            .putString("prof_instagram", profile.instagram)
            .putString("prof_tiktok", profile.tiktok)
            .putString("prof_facebook", profile.facebook)
            .putString("prof_pet_instagram", profile.petInstagram)
            .putBoolean("prof_notify_new_nearby", profile.notifyOnNewNearbyProfile)
            .putBoolean("prof_is_certified", profile.isCertifiedMaster)
            .putString("prof_certif_status", profile.certificationStatus)
            .putString("prof_certif_photo", profile.certificationPhotoUri ?: "")
            .putString("prof_certif_text", profile.certificationText)
            .putBoolean("prof_is_admin", profile.isAdmin && BackgroundEmailHelper.isAuthenticatedSupervisor())
            .putBoolean("prof_is_premium", profile.isPremium)
            .putBoolean("prof_is_pro", profile.isProAccount)
            .putBoolean("prof_is_pro_subscribed", profile.isProSubscribed)
            .putString("prof_subscription_product_id", profile.subscriptionProductId)
            .putLong("prof_subscription_expires_at", profile.subscriptionExpiresAtMillis)
            .putString("prof_pro_business_name", profile.proBusinessName)
            .putString("prof_pro_siret", profile.proSiretNumber)
            .putBoolean("prof_pro_acaced", profile.proHasAcaced)
            .putString("prof_pro_acaced_num", profile.proAcacedNumber)
            .putBoolean("prof_pro_rcpro", profile.proHasRcProInsurance)
            .putString("prof_pro_exp", profile.proExperienceYears)
            .putString("prof_pro_services", profile.proServiceTypes.joinToString(",") { it.name })
            .putString("prof_pro_sectors", profile.proInterventionSectors)
            .putString("prof_pro_rates", profile.proRateSummary)
            .putString("prof_pro_desc", profile.proDescription)
            .putBoolean("prof_pro_vehicle", profile.proHasVehicle)
            .putString("prof_pro_sizes", profile.proAcceptedDogSizes.joinToString(","))
            .putString("prof_prompts_serialized", profile.prompts.joinToString("||") { "${it.question}::${it.answer}" })
            .putString("prof_walk_slots", profile.walkTimeSlots.joinToString(",") { it.name })
            .putLong("prof_flash_walk_exp", profile.flashWalkExpiresAtMillis)
            .putString("prof_flash_walk_note", profile.flashWalkNote)
            .putBoolean("prof_open_discovery", profile.openForDiscoveryWalk)
            .putString("prof_safety_name", profile.trustedSafetyContact.name)
            .putString("prof_safety_phone", profile.trustedSafetyContact.phone)
            .putBoolean("prof_incognito_paused", profile.isIncognitoPaused)
            .putString("prof_incognito_reason", profile.incognitoReason)
            .putString("prof_active_walk_dog_id", profile.activeWalkDogId)
            .putInt("prof_time_credits", profile.timeCreditsBalance)
            .putString("prof_passport_vet", profile.carePassport.vetName)
            .putString("prof_passport_vet_phone", profile.carePassport.vetPhone)
            .putString("prof_passport_kibble", profile.carePassport.kibbleGramsPerDay)
            .putString("prof_passport_allergies", profile.carePassport.allergies)
            .putString("prof_passport_fears", profile.carePassport.fearsAndTriggers)
            .putString("prof_passport_commands", profile.carePassport.knownCommands)
            .putStringSet("prof_pro_blocked_slots", profile.proBlockedSlots)
            .apply()
    }

    private fun loadUserProfileFromPrefs(prefs: android.content.SharedPreferences): UserProfileData? {
        val firstName = prefs.getString("prof_first_name", null) ?: return null
        if (firstName.isBlank()) return null
        val breedStr = prefs.getString("prof_dog_breed", DogBreed.GOLDEN_RETRIEVER.name) ?: DogBreed.GOLDEN_RETRIEVER.name
        val breed = DogBreed.entries.find { it.name == breedStr } ?: DogBreed.GOLDEN_RETRIEVER
        val genderStr = prefs.getString("prof_gender", UserGender.HOMME.name) ?: UserGender.HOMME.name
        val gender = UserGender.entries.find { it.name == genderStr } ?: UserGender.HOMME
        val intentStr = prefs.getString("prof_intent", DatingIntent.COUPLE.name) ?: DatingIntent.COUPLE.name
        val intent = DatingIntent.entries.find { it.name == intentStr } ?: DatingIntent.COUPLE
        val lookingStr = prefs.getString("prof_looking_for", LookingForGender.TOUS.name) ?: LookingForGender.TOUS.name
        val looking = LookingForGender.entries.find { it.name == lookingStr } ?: LookingForGender.TOUS
        val hasPetSaved = prefs.getBoolean("prof_has_pet", true)
        val petPrefStr = prefs.getString("prof_pet_partner_pref", PetPartnerPreference.WITH_PET_OR_LOVES_ANIMALS.name)
            ?: PetPartnerPreference.WITH_PET_OR_LOVES_ANIMALS.name
        val petPref = PetPartnerPreference.entries.find { it.name == petPrefStr }
            ?: PetPartnerPreference.WITH_PET_OR_LOVES_ANIMALS
        val sizeStr = prefs.getString("prof_dog_size", DogSize.MOYEN.name) ?: DogSize.MOYEN.name
        val size = DogSize.entries.find { it.name == sizeStr } ?: DogSize.MOYEN
        val energyStr = prefs.getString("prof_dog_energy", DogEnergy.EQUILIBRE.name) ?: DogEnergy.EQUILIBRE.name
        val energy = DogEnergy.entries.find { it.name == energyStr } ?: DogEnergy.EQUILIBRE
        val playStyleStr = prefs.getString("prof_dog_play_style", DogPlayStyle.SPRINTER.name) ?: DogPlayStyle.SPRINTER.name
        val playStyle = DogPlayStyle.entries.find { it.name == playStyleStr } ?: DogPlayStyle.SPRINTER

        val selfieDuo = prefs.getString("prof_selfie_duo", null).takeIf { !it.isNullOrBlank() }
        val personPhoto = prefs.getString("prof_person_photo", null).takeIf { !it.isNullOrBlank() }
        val userEmail = prefs.getString("prof_email", "") ?: ""
        val isAdminUser = BackgroundEmailHelper.isAuthenticatedSupervisor()

        val promptsRaw = prefs.getString("prof_prompts_serialized", "") ?: ""
        val parsedPrompts = promptsRaw.split("||").mapNotNull { entry ->
            val idx = entry.indexOf("::")
            if (idx > 0) {
                val q = entry.substring(0, idx).trim()
                val a = entry.substring(idx + 2).trim()
                if (q.isNotBlank() && a.isNotBlank()) ProfilePromptAnswer(q, a) else null
            } else null
        }
        val slotsRaw = prefs.getString("prof_walk_slots", "") ?: ""
        val parsedSlots = if (slotsRaw.isBlank()) {
            emptyList()
        } else {
            slotsRaw.split(",").mapNotNull { s -> WalkTimeSlot.entries.firstOrNull { it.name == s.trim() } }
        }
        val safetyContact = TrustedSafetyContact(
            name = prefs.getString("prof_safety_name", "") ?: "",
            phone = prefs.getString("prof_safety_phone", "") ?: ""
        )

        return UserProfileData(
            id = prefs.getString("user_id", null)?.takeIf { it.isNotBlank() } ?: "current_user",
            email = userEmail,
            phoneNumber = prefs.getString("prof_phone", "") ?: "",
            lastName = prefs.getString("prof_last_name", "") ?: "",
            firstName = firstName,
            gender = gender,
            datingIntent = intent,
            lookingForGender = looking,
            hasPet = if (isAdminUser) false else hasPetSaved,
            petPartnerPreference = petPref,
            locality = prefs.getString("prof_locality", "France") ?: "France",
            latitude = prefs.getFloat("prof_lat", 46.6034f).toDouble(),
            longitude = prefs.getFloat("prof_lon", 1.8883f).toDouble(),
            birthDate = prefs.getString("prof_birth_date", "") ?: "",
            calculatedAge = (prefs.getString("prof_birth_date", "") ?: "").let { savedBirth ->
                if (savedBirth.isNotBlank()) calculateAge(savedBirth) else prefs.getInt("prof_age", 0)
            },
            isAdultVerified = prefs.getBoolean("prof_adult_verified", false),
            adultVerifiedAtMillis = prefs.getLong("prof_adult_verified_at", 0L),
            profession = prefs.getString("prof_profession", "") ?: "",
            bio = prefs.getString("prof_bio", "") ?: "",
            selfieDuoPhotoUri = selfieDuo,
            personPhotoUri = personPhoto,
            dogName = if (isAdminUser) "" else (prefs.getString("prof_dog_name", "") ?: ""),
            dogBreed = breed,
            customBreedName = prefs.getString("prof_custom_breed", "") ?: "",
            dogAgeYears = prefs.getInt("prof_dog_age_y", 2),
            dogAgeMonths = prefs.getInt("prof_dog_age_m", 0),
            dogGender = prefs.getString("prof_dog_gender", "Mâle") ?: "Mâle",
            dogSize = size,
            dogEnergy = energy,
            dogPlayStyle = playStyle,
            goodWithKids = prefs.getBoolean("prof_good_with_kids", true),
            favoriteWalkSpot = prefs.getString("prof_favorite_walk", "") ?: "",
            instagram = prefs.getString("prof_instagram", "") ?: "",
            tiktok = prefs.getString("prof_tiktok", "") ?: "",
            facebook = prefs.getString("prof_facebook", "") ?: "",
            petInstagram = prefs.getString("prof_pet_instagram", "") ?: "",
            notifyOnNewNearbyProfile = prefs.getBoolean("prof_notify_new_nearby", true),
            isCertifiedMaster = prefs.getBoolean("prof_is_certified", false),
            certificationStatus = prefs.getString("prof_certif_status", "NOT_REQUESTED") ?: "NOT_REQUESTED",
            certificationPhotoUri = prefs.getString("prof_certif_photo", null).takeIf { !it.isNullOrBlank() },
            certificationText = prefs.getString("prof_certif_text", "") ?: "",
            isAdmin = isAdminUser,
            isPremium = if (isAdminUser) false else prefs.getBoolean("prof_is_premium", false),
            isProAccount = if (isAdminUser) false else prefs.getBoolean("prof_is_pro", false),
            isProSubscribed = if (isAdminUser) false else prefs.getBoolean("prof_is_pro_subscribed", false),
            subscriptionProductId = prefs.getString("prof_subscription_product_id", "") ?: "",
            subscriptionExpiresAtMillis = prefs.getLong("prof_subscription_expires_at", 0L),
            proBusinessName = prefs.getString("prof_pro_business_name", "") ?: "",
            proSiretNumber = prefs.getString("prof_pro_siret", "") ?: "",
            proHasAcaced = prefs.getBoolean("prof_pro_acaced", false),
            proAcacedNumber = prefs.getString("prof_pro_acaced_num", "") ?: "",
            proHasRcProInsurance = prefs.getBoolean("prof_pro_rcpro", false),
            proExperienceYears = prefs.getString("prof_pro_exp", "") ?: "",
            proServiceTypes = (prefs.getString("prof_pro_services", "") ?: "")
                .split(",")
                .mapNotNull { name -> PetSittingServiceType.entries.firstOrNull { it.name == name.trim() } },
            proInterventionSectors = prefs.getString("prof_pro_sectors", "") ?: "",
            proRateSummary = prefs.getString("prof_pro_rates", "") ?: "",
            proDescription = prefs.getString("prof_pro_desc", "") ?: "",
            proHasVehicle = prefs.getBoolean("prof_pro_vehicle", false),
            proAcceptedDogSizes = (prefs.getString("prof_pro_sizes", "") ?: "")
                .split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .ifEmpty { listOf("Petit", "Moyen", "Grand") },
            prompts = parsedPrompts,
            walkTimeSlots = parsedSlots,
            flashWalkExpiresAtMillis = prefs.getLong("prof_flash_walk_exp", 0L),
            flashWalkNote = prefs.getString("prof_flash_walk_note", "") ?: "",
            openForDiscoveryWalk = prefs.getBoolean("prof_open_discovery", false),
            trustedSafetyContact = safetyContact,
            isIncognitoPaused = prefs.getBoolean("prof_incognito_paused", false),
            incognitoReason = prefs.getString("prof_incognito_reason", "") ?: "",
            activeWalkDogId = prefs.getString("prof_active_walk_dog_id", "") ?: "",
            timeCreditsBalance = prefs.getInt("prof_time_credits", 0),
            carePassport = DogCarePassport(
                vetName = prefs.getString("prof_passport_vet", "") ?: "",
                vetPhone = prefs.getString("prof_passport_vet_phone", "") ?: "",
                icadNumber = prefs.getString("prof_dog_icad", "") ?: "",
                kibbleGramsPerDay = prefs.getString("prof_passport_kibble", "") ?: "",
                allergies = prefs.getString("prof_passport_allergies", "") ?: "",
                fearsAndTriggers = prefs.getString("prof_passport_fears", "") ?: "",
                knownCommands = prefs.getString("prof_passport_commands", "") ?: ""
            ),
            proBlockedSlots = prefs.getStringSet("prof_pro_blocked_slots", emptySet()) ?: emptySet(),
            isAccountCreated = true
        )
    }

    private fun loadParkStampsFromPrefs(prefs: android.content.SharedPreferences): Map<String, Int> {
        val raw = prefs.getString("park_passport_stamps", "") ?: ""
        if (raw.isBlank()) return emptyMap()
        return raw.split(";").mapNotNull { pair ->
            val parts = pair.split("=")
            if (parts.size == 2) {
                val count = parts[1].toIntOrNull()
                if (count != null) parts[0] to count else null
            } else null
        }.toMap()
    }

    private fun saveParkStampsToPrefs(stamps: Map<String, Int>) {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        val raw = stamps.entries.joinToString(";") { "${it.key}=${it.value}" }
        prefs.edit().putString("park_passport_stamps", raw).apply()
    }

    private fun isIgnoredOrAdminProfile(p: DatingProfile): Boolean {
        return MatchSafetyHelper.isAdminOrOfficialProfile(p) ||
                p.id == "user_prime_sascha" ||
                p.human.name.equals("PRIME Sascha", ignoreCase = true) ||
                p.human.name.equals("Michel", ignoreCase = true) ||
                p.dog.name.equals("Rocky", ignoreCase = true) ||
                p.id.contains("demo", ignoreCase = true) ||
                p.id.contains("michel", ignoreCase = true) ||
                p.id.contains("rocky", ignoreCase = true)
    }

    private fun applySurveillanceToProfile(p: DatingProfile): DatingProfile {
        val status = latestSurveillanceMap[p.id] ?: latestSurveillanceMap[p.human.id.removePrefix("human_")]
        return if (status != null) {
            p.copy(
                human = p.human.copy(
                    isUnderSurveillance = status.isUnderSurveillance,
                    surveillanceReason = status.reason,
                    surveillanceSinceMillis = status.sinceMillis,
                    surveillanceUntilMillis = status.untilMillis,
                    surveillanceReportCount = maxOf(p.human.surveillanceReportCount, status.reportCount),
                    surveillanceAiAuditSummary = status.aiAuditSummary,
                    surveillanceAiAuditRiskLevel = status.aiAuditRiskLevel,
                    surveillanceAiAuditAtMillis = status.aiAuditAtMillis
                )
            )
        } else p
    }

    private fun startObservingSurveillanceProfiles() {
        val repo = repository ?: return
        surveillanceJob?.cancel()
        surveillanceJob = viewModelScope.launch {
            repo.observeSurveillanceMap().collect { survMap ->
                latestSurveillanceMap.clear()
                latestSurveillanceMap.putAll(survMap)

                val myStatus = survMap[getEffectiveUserId()]
                if (!isCurrentUserAdmin() && myStatus != null && myStatus.isUnderSurveillance) {
                    val now = System.currentTimeMillis()
                    val effectiveUntil = if (myStatus.untilMillis > 0L) {
                        myStatus.untilMillis
                    } else {
                        SurveillanceWindowHelper.computeUntilMillis(myStatus.sinceMillis)
                    }
                    if (effectiveUntil == 0L || now <= effectiveUntil) {
                        val (_, remainingDays) = SurveillanceWindowHelper.computeProgress(
                            sinceMillis = myStatus.sinceMillis,
                            untilMillis = effectiveUntil,
                            nowMillis = now
                        )
                        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
                        val lastNotifiedSince = prefs.getLong("last_notified_surveillance_since", -1L)
                        if (myStatus.sinceMillis > 0L && lastNotifiedSince != myStatus.sinceMillis) {
                            prefs.edit().putLong("last_notified_surveillance_since", myStatus.sinceMillis).apply()
                            DogDatingNotificationHelper.showAccountSurveillanceNotification(
                                context = getApplication(),
                                reason = myStatus.reason,
                                daysRemaining = remainingDays
                            )
                            val noticeMsg = ChatMessage(
                                id = "surv_notice_${myStatus.sinceMillis}",
                                sender = "THEM",
                                text = "👁️ Avis de modération : Votre compte a été placé sous surveillance pendant 14 jours ($remainingDays jour(s) restant(s)).\nMotif : ${myStatus.reason.ifBlank { "Vérification de conformité" }}\nUne vérification complète de votre profil et de vos actions est assurée par notre IA Gemini et l'équipe DogDate.",
                                timestamp = getCurrentTimeString()
                            )
                            _uiState.update { state ->
                                val updatedMatches = state.matches.map { m ->
                                    if (m.id == "match_admin_official") {
                                        val merged = (m.messages + noticeMsg).distinctBy { it.id }
                                        saveAdminMessages(prefs, merged)
                                        m.copy(messages = merged, hasUnread = true)
                                    } else m
                                }
                                state.copy(matches = updatedMatches)
                            }
                        }
                    }
                }

                _uiState.update { state ->
                    state.copy(
                        profiles = state.profiles.map { applySurveillanceToProfile(it) },
                        nearbyProfiles = state.nearbyProfiles.map { applySurveillanceToProfile(it) }
                    )
                }
            }
        }
    }

    private fun logSelfSurveillanceActivity(actionType: String, summary: String) {
        if (isCurrentUserAdmin()) return
        val myUid = getEffectiveUserId()
        val status = latestSurveillanceMap[myUid] ?: return
        if (!status.isUnderSurveillance) return
        val now = System.currentTimeMillis()
        val effectiveUntil = if (status.untilMillis > 0L) status.untilMillis else SurveillanceWindowHelper.computeUntilMillis(status.sinceMillis)
        if (effectiveUntil > 0L && now > effectiveUntil) return
        viewModelScope.launch {
            repository?.logSurveillanceActivity(myUid, actionType, summary)
        }
    }

    private fun applyUserGpsDistances(
        list: List<DatingProfile>,
        userLat: Double?,
        userLon: Double?
    ): List<DatingProfile> {
        if (userLat == null || userLon == null) return list
        return list.map { profile ->
            val realDistance = LocationHelper.calculateDistanceKm(
                userLat,
                userLon,
                profile.human.latitude,
                profile.human.longitude
            )
            profile.copy(human = profile.human.copy(distanceKm = realDistance))
        }
    }

    private fun startObservingSponsorAds() {
        val repo = repository ?: return
        sponsorAdsJob?.cancel()
        sponsorAdsJob = viewModelScope.launch {
            repo.observeSponsorAds().collect { ads ->
                _uiState.update { it.copy(sponsorAds = ads) }
            }
        }
    }

    private fun startObservingAdminUsers() {
        val repo = repository ?: return
        if (!isCurrentUserAdmin()) return
        adminUsersJob?.cancel()
        adminUsersJob = viewModelScope.launch {
            repo.observeAllUsersForAdmin().collect { usersList ->
                val enriched = usersList.map { applySurveillanceToProfile(it) }
                _uiState.update { it.copy(adminUsers = enriched) }
            }
        }
    }

    private fun startObservingOwnUserProfile(userId: String) {
        val repo = repository ?: return
        if (isCurrentUserAdmin() || userId.isBlank()) return
        ownUserProfileJob?.cancel()
        ownUserProfileJob = viewModelScope.launch {
            repo.observeOwnUserProfile(userId).collect { remote ->
                if (remote != null) {
                    val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
                    _uiState.update { state ->
                        val isRejected = remote.certificationStatus == "REJECTED"
                        val updated = state.userProfile.copy(
                            isProAccount = remote.isProAccount || remote.isProSubscribed,
                            isProSubscribed = remote.isProSubscribed,
                            isPremium = remote.isPremium,
                            subscriptionProductId = remote.subscriptionProductId,
                            isCertifiedMaster = remote.isCertifiedMaster,
                            certificationStatus = remote.certificationStatus,
                            certificationPhotoUri = if (isRejected) null else (remote.certificationPhotoUri ?: state.userProfile.certificationPhotoUri),
                            certificationText = if (isRejected) "" else remote.certificationText.ifBlank { state.userProfile.certificationText },
                            proBusinessName = remote.proBusinessName.ifBlank { state.userProfile.proBusinessName }
                        )
                        saveUserProfileToPrefs(prefs, updated)
                        state.copy(userProfile = updated)
                    }
                }
            }
        }
    }

    private fun startObservingProfilesRealTime() {
        val repo = repository ?: return
        profilesRealtimeJob?.cancel()
        profilesRealtimeJob = viewModelScope.launch {
            repo.observeAllDatingProfiles().collect { list ->
                val validProfiles = list
                    .filterNot { isIgnoredOrAdminProfile(it) }
                    .map { applySurveillanceToProfile(it) }

                val currentUserId = _uiState.value.firebaseUserId
                val notifyEnabled = _uiState.value.userProfile.notifyOnNewNearbyProfile

                if (!isFirstProfilesEmission && notifyEnabled) {
                    for (profile in validProfiles) {
                        val isSelf = currentUserId != null && (profile.id == currentUserId || profile.human.id == currentUserId)
                        if (!isSelf && !knownProfileIds.contains(profile.id)) {
                            DogDatingNotificationHelper.showNewNearbyDogNotification(
                                context = getApplication(),
                                partnerName = profile.human.name,
                                dogName = if (profile.human.hasPet && profile.dog.name.isNotBlank()) profile.dog.name else "Amoureux des animaux",
                                dogBreed = if (profile.human.hasPet) profile.dog.displayBreed else "Sans animal",
                                sector = profile.human.city
                            )
                        }
                    }
                }

                isFirstProfilesEmission = false
                knownProfileIds.clear()
                validProfiles.forEach { knownProfileIds.add(it.id) }

                _uiState.update { state ->
                    val distancedProfiles = applyUserGpsDistances(
                        validProfiles,
                        state.userLatitude,
                        state.userLongitude
                    )
                    val nextFiltered = DiscoveryFilterHelper.filterProfiles(
                        profiles = distancedProfiles,
                        criteria = state.filterCriteria,
                        userPreferences = state.userProfile,
                        currentUserId = state.firebaseUserId,
                        isIgnoredOrAdmin = ::isIgnoredOrAdminProfile
                    ).profiles
                    state.copy(
                        profiles = distancedProfiles,
                        currentIndex = DiscoveryFilterHelper.clampDeckIndex(state.currentIndex, nextFiltered.size)
                    )
                }
            }
        }
    }

    private fun startObservingParkCheckIns() {
        val repo = repository ?: return
        parkCheckInsJob?.cancel()
        parkCheckInsJob = viewModelScope.launch {
            repo.observeParkCheckIns().collect { checkIns ->
                _uiState.update { state ->
                    val myUserId = getEffectiveUserId()
                    val myActive = checkIns.find { it.userId == myUserId } ?: state.activeParkCheckIn
                    state.copy(
                        liveParkCheckIns = checkIns,
                        activeParkCheckIn = myActive
                    )
                }
            }
        }
    }

    private fun startObservingCollectiveWalks() {
        val repo = repository ?: return
        collectiveWalksJob?.cancel()
        collectiveWalksJob = viewModelScope.launch {
            repo.observeCollectiveWalks().collect { walks ->
                val effectiveWalks = if (walks.isEmpty()) {
                    DogDatingData.INITIAL_COLLECTIVE_WALKS
                } else {
                    walks
                }
                _uiState.update { state ->
                    val activeWalkId = state.activeGroupChatWalk?.id
                    val updatedActive = effectiveWalks.find { it.id == activeWalkId } ?: state.activeGroupChatWalk
                    state.copy(
                        collectiveWalks = effectiveWalks,
                        activeGroupChatWalk = updatedActive
                    )
                }
            }
        }
    }

    private fun startObservingCollectiveChatMessages() {
        val repo = repository ?: return
        collectiveChatJob?.cancel()
        collectiveChatJob = viewModelScope.launch {
            repo.observeCollectiveChatMessages().collect { chatMap ->
                if (chatMap.isNotEmpty()) {
                    _uiState.update { state ->
                        state.copy(collectiveChatMessages = state.collectiveChatMessages + chatMap)
                    }
                }
            }
        }
    }

    private fun startObservingLostDogAlerts() {
        val repo = repository ?: return
        lostDogsJob?.cancel()
        lostDogsJob = viewModelScope.launch {
            repo.observeLostDogAlerts().collect { alerts ->
                if (alerts.isNotEmpty()) {
                    _uiState.update { it.copy(lostDogAlerts = alerts) }
                }
            }
        }
    }

    private fun startObservingCommunityEnhancements() {
        val repo = repository ?: return
        photoReactionsJob?.cancel()
        photoReactionsJob = viewModelScope.launch {
            repo.observePhotoReactions().collect { list ->
                _uiState.update { it.copy(photoReactions = list) }
            }
        }
        routeReviewsJob?.cancel()
        routeReviewsJob = viewModelScope.launch {
            repo.observeWalkRouteReviews().collect { reviews ->
                val baseRoutes = DogDatingData.FRANCE_WALK_ROUTES.map { route ->
                    val routeSpecific = reviews.filter { it.routeId == route.id }
                    if (routeSpecific.isEmpty()) route
                    else {
                        val avg = (route.rating * route.reviewCount + routeSpecific.sumOf { it.rating }) /
                            (route.reviewCount + routeSpecific.size)
                        val latestMud = routeSpecific.first().mudLevel
                        route.copy(
                            rating = (avg * 10f).toInt() / 10f,
                            reviewCount = route.reviewCount + routeSpecific.size,
                            mudLevel = latestMud
                        )
                    }
                }
                _uiState.update { it.copy(routeReviews = reviews, walkRoutes = baseRoutes) }
            }
        }
        affinityClubsJob?.cancel()
        affinityClubsJob = viewModelScope.launch {
            repo.observeAffinityClubs().collect { remoteClubs ->
                _uiState.update { it.copy(affinityClubs = remoteClubs) }
            }
        }
        clubPostsJob?.cancel()
        clubPostsJob = viewModelScope.launch {
            repo.observeClubPosts().collect { posts ->
                _uiState.update { it.copy(clubPosts = posts) }
            }
        }
        accessorySwapsJob?.cancel()
        accessorySwapsJob = viewModelScope.launch {
            repo.observeAccessorySwaps().collect { items ->
                _uiState.update { it.copy(accessorySwaps = items) }
            }
        }
        solidarityWalksJob?.cancel()
        solidarityWalksJob = viewModelScope.launch {
            repo.observeSolidarityWalks().collect { remoteEvents ->
                _uiState.update { it.copy(solidarityWalks = remoteEvents) }
            }
        }
        liveSittingReportsJob?.cancel()
        liveSittingReportsJob = viewModelScope.launch {
            repo.observeLiveSittingReports().collect { reports ->
                _uiState.update { it.copy(liveSittingReports = reports) }
            }
        }
        localProfessionalsJob?.cancel()
        localProfessionalsJob = viewModelScope.launch {
            repo.observeRecommendedProfessionals().collect { remotePros ->
                _uiState.update { it.copy(dogProfessionals = remotePros) }
            }
        }
    }

    private data class ParsedAdminAnnouncement(
        val id: String,
        val title: String,
        val body: String,
        val createdAt: Long
    )

    private fun startObservingAdminAnnouncements() {
        val repo = repository ?: return
        adminAnnouncementsJob?.cancel()
        adminAnnouncementsJob = viewModelScope.launch {
            repo.observeAdminAnnouncements().collect { announcements ->
                if (announcements.isEmpty()) return@collect

                val context = getApplication<Application>()
                val prefs = context.getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
                val isAdminDevice = isCurrentUserAdmin()
                if (isAdminDevice) {
                    // L'appareil administrateur ne doit jamais recevoir ni notifier ses propres annonces comme entrantes
                    return@collect
                }

                val myEffectiveUid = getEffectiveUserId()
                val myFirebaseUid = _uiState.value.firebaseUserId ?: ""
                val myProfileUid = _uiState.value.userProfile.id
                val myEmail = (_uiState.value.userProfile.email.ifBlank { _uiState.value.firebaseAuthEmail ?: "" }).trim()

                val matchingAnnouncements = announcements.filter { map ->
                    val targetUid = (map["targetUserId"] as? String)?.trim().orEmpty()
                    val targetEmail = (map["targetEmail"] as? String)?.trim().orEmpty()
                    targetUid.isBlank() ||
                        targetUid.equals("ALL", ignoreCase = true) ||
                        targetUid == myEffectiveUid ||
                        (myFirebaseUid.isNotBlank() && targetUid == myFirebaseUid) ||
                        (myProfileUid.isNotBlank() && targetUid == myProfileUid) ||
                        (myEmail.isNotBlank() && (targetUid.equals(myEmail, ignoreCase = true) || targetEmail.equals(myEmail, ignoreCase = true)))
                }

                if (matchingAnnouncements.isEmpty()) return@collect

                val parsedList = matchingAnnouncements.map { map ->
                    val createdAt = (map["createdAt"] as? Number)?.toLong()
                        ?: (map["timestamp"] as? com.google.firebase.Timestamp)?.toDate()?.time
                        ?: System.currentTimeMillis()
                    val title = (map["title"] as? String)?.takeIf { it.isNotBlank() } ?: "Annonce Officielle"
                    val content = (map["message"] as? String)?.takeIf { it.isNotBlank() }
                        ?: (map["content"] as? String)
                        ?: ""
                    val id = (map["id"] as? String)?.takeIf { it.isNotBlank() }
                        ?: (map["docId"] as? String)
                        ?: "admin_msg_$createdAt"
                    ParsedAdminAnnouncement(id = id, title = title, body = content, createdAt = createdAt)
                }.sortedBy { it.createdAt }

                val seenIds = prefs.getStringSet("seen_admin_announcement_ids", emptySet())?.toMutableSet() ?: mutableSetOf()
                val unseen = parsedList.filter { it.id !in seenIds }
                if (unseen.isNotEmpty()) {
                    seenIds.addAll(unseen.map { it.id })
                    prefs.edit().putStringSet("seen_admin_announcement_ids", seenIds).apply()
                }

                val newChatMessages = parsedList.map { ann ->
                    ChatMessage(
                        id = ann.id,
                        sender = "THEM",
                        text = "📢 ${ann.title}\n\n${ann.body}",
                        timestamp = SimpleDateFormat("dd/MM • HH:mm", Locale.FRANCE).format(Date(ann.createdAt))
                    )
                }

                val latestUnseen = unseen.lastOrNull()
                if (latestUnseen != null && _uiState.value.activeChatMatch?.id != "match_admin_official") {
                    DogDatingNotificationHelper.showAdminAnnouncementNotification(
                        context = context,
                        title = latestUnseen.title,
                        messageText = latestUnseen.body
                    )
                }

                _uiState.update { state ->
                    val hasUnseen = unseen.isNotEmpty() && state.activeChatMatch?.id != "match_admin_official"
                    val updatedMatches = state.matches.map { m ->
                        if (m.id == "match_admin_official") {
                            val merged = (m.messages + newChatMessages).distinctBy { it.id }
                            saveAdminMessages(prefs, merged)
                            m.copy(messages = merged, hasUnread = m.hasUnread || hasUnseen)
                        } else m
                    }
                    val updatedActive = state.activeChatMatch?.let { ac ->
                        if (ac.id == "match_admin_official") {
                            val merged = (ac.messages + newChatMessages).distinctBy { it.id }
                            ac.copy(messages = merged, hasUnread = false)
                        } else ac
                    }
                    state.copy(matches = updatedMatches, activeChatMatch = updatedActive)
                }
            }
        }
    }

    private fun startObservingUserConversations() {
        val repo = repository ?: return
        val myUid = getEffectiveUserId()
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        val seenIncomingKeys = prefs.getStringSet("seen_incoming_conv_msg_ids", emptySet())?.toMutableSet() ?: mutableSetOf()

        userConversationsJob?.cancel()
        userConversationsJob = viewModelScope.launch {
            repo.observeUserConversations(myUid).collect { convDocs ->
                val ownIds = getAllOwnUserIds() + myUid
                val hiddenIds = _uiState.value.hiddenConversationIds
                for (doc in convDocs) {
                    val convId = (doc["docId"] as? String) ?: (doc["id"] as? String) ?: continue
                    if (convId == "match_admin_official" || convId in hiddenIds) continue
                    @Suppress("UNCHECKED_CAST")
                    val participantIds = (doc["participantIds"] as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                    val partnerId = participantIds.firstOrNull { it !in ownIds } ?: continue
                    val lastMessage = (doc["lastMessage"] as? String) ?: ""
                    val lastSenderId = (doc["lastSenderId"] as? String) ?: ""
                    val lastMessageId = (doc["lastMessageId"] as? String) ?: ""
                    val lastTs = (doc["lastSentAtMillis"] as? Number)?.toLong()
                        ?: (doc["lastTimestamp"] as? com.google.firebase.Timestamp)?.toDate()?.time
                        ?: (doc["updatedAt"] as? com.google.firebase.Timestamp)?.toDate()?.time
                        ?: 0L

                    val isFromSelf = lastSenderId.isBlank() || lastSenderId in ownIds
                    val msgDedupKey = if (lastMessageId.isNotBlank()) {
                        "${convId}_$lastMessageId"
                    } else {
                        "${convId}_${lastTs}_${lastMessage.hashCode()}"
                    }

                    val existingTimestamp = knownConvMessageTimestamps[convId] ?: 0L
                    val isNewerTimestamp = lastTs > existingTimestamp || lastTs == 0L
                    val isIncomingNew = lastMessage.isNotBlank() &&
                        !isFromSelf &&
                        isNewerTimestamp &&
                        msgDedupKey !in seenIncomingKeys

                    if (lastTs > existingTimestamp) {
                        knownConvMessageTimestamps[convId] = lastTs
                    }
                    if (isIncomingNew) {
                        seenIncomingKeys.add(msgDedupKey)
                        prefs.edit().putStringSet("seen_incoming_conv_msg_ids", seenIncomingKeys).apply()
                    }

                    @Suppress("UNCHECKED_CAST")
                    val participantNames = doc["participantNames"] as? Map<String, String> ?: emptyMap()
                    val partnerNameFallback = participantNames[partnerId] ?: "Maître DogDate"

                    @Suppress("UNCHECKED_CAST")
                    val scheduledWalkMap = doc["scheduledWalk"] as? Map<String, Any>
                    val remoteScheduledWalk = scheduledWalkMap?.let { sw ->
                        val statusName = sw["status"] as? String ?: WalkStatus.PROPOSEE.name
                        val status = WalkStatus.entries.firstOrNull { it.name == statusName } ?: WalkStatus.PROPOSEE
                        DuoWalkInvitation(
                            id = sw["id"] as? String ?: "walk_${convId}",
                            profileId = (sw["profileId"] as? String).orEmpty().ifBlank { partnerId },
                            partnerName = (sw["partnerName"] as? String).orEmpty().ifBlank { partnerNameFallback },
                            dogName = (sw["dogName"] as? String).orEmpty().ifBlank { "Toutou" },
                            dogBreed = (sw["dogBreed"] as? String).orEmpty(),
                            location = sw["location"] as? String ?: "Parc à proximité",
                            dateTime = sw["dateTime"] as? String ?: "À convenir",
                            notes = sw["notes"] as? String ?: "",
                            status = status,
                            proposerId = sw["proposerId"] as? String ?: ""
                        )
                    }

                    _uiState.update { state ->
                        val existingMatch = state.matches.find {
                            it.id == convId || it.profile.id == partnerId
                        }
                        val isCurrentlyOpen = state.activeChatMatch?.id == convId || state.activeChatMatch?.profile?.id == partnerId
                        val partnerProfile = existingMatch?.profile
                            ?: state.profiles.find { it.id == partnerId }
                            ?: DatingProfile(
                                id = partnerId,
                                human = HumanProfile(
                                    id = "human_$partnerId",
                                    name = partnerNameFallback,
                                    age = 28,
                                    profession = "Maître DogDate",
                                    city = "France",
                                    distanceKm = 2.0,
                                    bio = "",
                                    favoriteSpots = listOf("Parc à proximité"),
                                    walkHabits = "En balade près de chez vous"
                                ),
                                dog = DogProfile(
                                    name = "Toutou",
                                    breed = DogBreed.GOLDEN_RETRIEVER,
                                    ageYears = 2,
                                    size = DogSize.MOYEN,
                                    energy = DogEnergy.EQUILIBRE
                                ),
                                compatibilityPercentage = 90
                            )

                        val previewTime = SimpleDateFormat("HH:mm", Locale.FRANCE)
                            .format(Date(if (lastTs > 0L) lastTs else System.currentTimeMillis()))
                        val previewId = lastMessageId.ifBlank { "preview_${lastTs}_${lastMessage.hashCode()}" }
                        val previewMsg = if (lastMessage.isNotBlank() && lastSenderId.isNotBlank()) {
                            ChatMessage(
                                id = previewId,
                                sender = if (isFromSelf) "ME" else "THEM",
                                text = lastMessage,
                                timestamp = previewTime
                            )
                        } else null

                        val resolvedScheduledWalk = remoteScheduledWalk?.let { rWalk ->
                            if (rWalk.dogName == "Toutou" && partnerProfile.dog.name.isNotBlank()) {
                                rWalk.copy(
                                    partnerName = partnerProfile.human.name,
                                    dogName = partnerProfile.dog.name,
                                    dogBreed = partnerProfile.dog.breed.displayName
                                )
                            } else rWalk
                        } ?: existingMatch?.scheduledWalk

                        val updatedMatch = if (existingMatch != null) {
                            val updatedMsgs = if (previewMsg != null && !isCurrentlyOpen && existingMatch.messages.none { it.id == previewId || it.text == lastMessage }) {
                                existingMatch.messages + previewMsg
                            } else {
                                existingMatch.messages
                            }
                            existingMatch.copy(
                                id = convId,
                                messages = updatedMsgs,
                                hasUnread = if (isIncomingNew && !isCurrentlyOpen) true else existingMatch.hasUnread,
                                scheduledWalk = resolvedScheduledWalk
                            )
                        } else {
                            MatchItem(
                                id = convId,
                                profile = partnerProfile,
                                matchedDate = "Nouveau 🐾",
                                hasUnread = isIncomingNew && !isCurrentlyOpen,
                                messages = if (previewMsg != null) listOf(previewMsg) else emptyList(),
                                scheduledWalk = resolvedScheduledWalk
                            )
                        }

                        val remaining = state.matches.filterNot { it.id == convId || it.profile.id == partnerId }
                        val newMatches = if (existingMatch != null) {
                            state.matches.map { if (it.id == existingMatch.id) updatedMatch else it }
                        } else {
                            listOf(updatedMatch) + remaining
                        }
                        state.copy(matches = newMatches)
                    }

                    val activeId = _uiState.value.activeChatMatch?.id
                    val activePartnerId = _uiState.value.activeChatMatch?.profile?.id
                    val isCurrentlyOpen = activeId == convId || activePartnerId == partnerId
                    if (isIncomingNew && !isCurrentlyOpen && _uiState.value.areMessageAlertsEnabled) {
                        val partner = _uiState.value.profiles.find { it.id == partnerId }
                        DogDatingNotificationHelper.showPendingMessageNotification(
                            context = getApplication(),
                            partnerName = partner?.human?.name ?: partnerNameFallback,
                            dogName = partner?.dog?.name ?: "son toutou",
                            messageText = lastMessage,
                            matchId = convId
                        )
                    }
                }
            }
        }
    }

    private fun startObservingModerationReports() {
        val repo = repository ?: return
        moderationReportsJob?.cancel()
        moderationReportsJob = viewModelScope.launch {
            repo.observeModerationReports().collect { reports ->
                _uiState.update { it.copy(moderationReports = reports) }
            }
        }
    }

    private fun startObservingPetSittingOffers() {
        val repo = repository ?: return
        petSittingOffersJob?.cancel()
        petSittingOffersJob = viewModelScope.launch {
            repo.observePetSittingOffers().collect { offers ->
                _uiState.update { it.copy(petSittingOffers = offers) }
            }
        }
    }

    private fun startObservingProAppointments() {
        val repo = repository ?: return
        val myUid = getEffectiveUserId()
        val isPro = _uiState.value.userProfile.isProAccount
        val isAdmin = isCurrentUserAdmin()
        proAppointmentsJob?.cancel()
        proAppointmentsJob = viewModelScope.launch {
            repo.observeProAppointments(myUid, isPro, isAdmin).collect { appts ->
                _uiState.update { it.copy(proAppointments = appts) }
            }
        }
    }

    private fun startObservingExtendedFeatures() {
        val repo = repository ?: return
        wazeReportsJob?.cancel()
        wazeReportsJob = viewModelScope.launch {
            repo.observeWazeMapReports().collect { remote ->
                if (remote.isNotEmpty()) {
                    _uiState.update { it.copy(wazeReports = remote) }
                }
            }
        }
        walkPollsJob?.cancel()
        walkPollsJob = viewModelScope.launch {
            repo.observeWalkPolls().collect { polls ->
                _uiState.update { it.copy(walkPolls = polls) }
            }
        }
        sharedPhotosJob?.cancel()
        sharedPhotosJob = viewModelScope.launch {
            repo.observeSharedWalkPhotos().collect { photos ->
                _uiState.update { it.copy(sharedWalkPhotos = photos) }
            }
        }
        neighborhoodCoWalksJob?.cancel()
        neighborhoodCoWalksJob = viewModelScope.launch {
            repo.observeNeighborhoodCoWalks().collect { remote ->
                val ownIds = getAllOwnUserIds() + getEffectiveUserId()
                if (isFirstCoWalkEmission) {
                    seenSittingCoWalkIds.addAll(remote.map { it.id })
                    isFirstCoWalkEmission = false
                } else {
                    val newRemoteSitting = remote.firstOrNull { req ->
                        req.id !in seenSittingCoWalkIds &&
                            !req.isMatched &&
                            req.requesterId.isNotBlank() &&
                            req.requesterId !in ownIds &&
                            (req.reasonBadge.contains("Garde", ignoreCase = true) ||
                                req.reasonBadge.contains("Soir", ignoreCase = true) ||
                                req.reasonBadge.contains("Week-end", ignoreCase = true) ||
                                req.reasonBadge.contains("Propose", ignoreCase = true))
                    }
                    seenSittingCoWalkIds.addAll(remote.map { it.id })
                    if (newRemoteSitting != null && _uiState.value.areMessageAlertsEnabled) {
                        DogDatingNotificationHelper.showSittingHelpNotification(
                            context = getApplication(),
                            authorName = newRemoteSitting.requesterName,
                            dogName = newRemoteSitting.dogName,
                            sector = newRemoteSitting.sector,
                            scheduleText = newRemoteSitting.scheduleText,
                            requestId = newRemoteSitting.id
                        )
                    }
                }
                if (remote.isNotEmpty()) {
                    _uiState.update { it.copy(coWalkRequests = remote) }
                }
            }
        }
        proReviewsJob?.cancel()
        proReviewsJob = viewModelScope.launch {
            repo.observeProClientReviews().collect { reviews ->
                _uiState.update { it.copy(proReviews = reviews) }
            }
        }
    }

    fun setRepository(repo: FirestoreDogDatingRepository) {
        this.repository = repo
        checkExistingFirebaseSession()
        startAllRealtimeObservers()
    }

    private fun loadProfilesFromFirestore() {
        viewModelScope.launch {
            val repo = repository ?: return@launch
            repo.cleanupDemoAndTestProfiles()
            val remoteProfiles = repo.fetchProfilesFromFirestore().filterNot { isIgnoredOrAdminProfile(it) }
            _uiState.update { state ->
                val isCurrentProfileMichel = state.userProfile.firstName.equals("Michel", ignoreCase = true) ||
                        state.userProfile.dogName.equals("Rocky", ignoreCase = true)
                val distancedProfiles = applyUserGpsDistances(
                    remoteProfiles,
                    state.userLatitude,
                    state.userLongitude
                )
                val effectiveProfile = if (isCurrentProfileMichel) UserProfileData() else state.userProfile
                val nextFiltered = DiscoveryFilterHelper.filterProfiles(
                    profiles = distancedProfiles,
                    criteria = state.filterCriteria,
                    userPreferences = effectiveProfile,
                    currentUserId = state.firebaseUserId,
                    isIgnoredOrAdmin = ::isIgnoredOrAdminProfile
                ).profiles
                state.copy(
                    profiles = distancedProfiles,
                    userProfile = effectiveProfile,
                    isLoggedIn = if (isCurrentProfileMichel) false else state.isLoggedIn,
                    currentIndex = DiscoveryFilterHelper.clampDeckIndex(state.currentIndex, nextFiltered.size)
                )
            }
            restartNearbyObservation()
        }
    }

    fun setNearbyRadius(radius: Double) {
        _uiState.update { it.copy(nearbyRadiusKm = radius) }
        restartNearbyObservation()
    }

    fun setNearbyBreedFilter(breed: DogBreed?) {
        _uiState.update { it.copy(nearbyBreedFilter = breed) }
        restartNearbyObservation()
    }

    fun setNearbyDogAgeRange(min: Int?, max: Int?) {
        _uiState.update { it.copy(nearbyMinDogAge = min, nearbyMaxDogAge = max) }
        restartNearbyObservation()
    }

    fun restartNearbyObservation() {
        val repo = repository ?: return
        nearbyJob?.cancel()
        val lat = _uiState.value.userLatitude ?: _uiState.value.userProfile.latitude
        val lon = _uiState.value.userLongitude ?: _uiState.value.userProfile.longitude
        val radius = _uiState.value.nearbyRadiusKm
        val breed = _uiState.value.nearbyBreedFilter
        val minAge = _uiState.value.nearbyMinDogAge
        val maxAge = _uiState.value.nearbyMaxDogAge

        _uiState.update { it.copy(isNearbyLoading = true) }

        nearbyJob = viewModelScope.launch {
            repo.observeNearbyProfiles(
                centerLat = lat,
                centerLon = lon,
                radiusKm = radius,
                breedPreference = breed,
                minDogAge = minAge,
                maxDogAge = maxAge
            ).collect { list ->
                val ownIds = getAllOwnUserIds()
                val myEmail = _uiState.value.userProfile.email
                val filteredNearby = list
                    .filterNot { profile ->
                        isIgnoredOrAdminProfile(profile) ||
                            profile.human.isProAccount ||
                            profile.human.isIncognitoPaused ||
                            profile.id in ownIds ||
                            profile.human.id in ownIds ||
                            (myEmail.isNotBlank() && profile.human.email.equals(myEmail, ignoreCase = true))
                    }
                    .map { applySurveillanceToProfile(it) }
                _uiState.update { it.copy(nearbyProfiles = filteredNearby, isNearbyLoading = false) }
            }
        }
    }

    private fun checkExistingFirebaseSession() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            viewModelScope.launch {
                val isAdminUser = BackgroundEmailHelper.isAuthenticatedSupervisor(currentUser)
                val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
                val savedPhone = prefs.getString("prof_phone", "") ?: ""
                if (!isAdminUser) {
                    val banStatus = repository?.checkIfBanned(
                        userId = currentUser.uid,
                        email = currentUser.email,
                        phoneNumber = savedPhone
                    )
                    if (banStatus != null && banStatus.isBanned) {
                        cancelAllRealtimeObservers()
                        GoogleAuthHelper.signOut()
                        prefs.edit().putBoolean("is_logged_in", false).apply()
                        _uiState.update {
                            it.copy(
                                isLoggedIn = false,
                                firebaseUserId = null,
                                firebaseAuthEmail = null,
                                loginBanErrorMessage = "Accès refusé : compte, e-mail ou numéro banni définitivement (${banStatus.reason}).",
                                firebaseStatusMessage = "Compte banni"
                            )
                        }
                        return@launch
                    }
                }

                _uiState.update {
                    it.copy(
                        firebaseUserId = currentUser.uid,
                        firebaseAuthEmail = currentUser.email,
                        firebaseStatusMessage = "Connecté à Firebase (France)",
                        loginBanErrorMessage = null
                    )
                }

                repository?.getUserProfile(currentUser.uid)?.let { remoteProfile ->
                    if (!isAdminUser && remoteProfile.phoneNumber.isNotBlank()) {
                        val phoneBan = repository?.checkIfBanned(phoneNumber = remoteProfile.phoneNumber)
                        if (phoneBan != null && phoneBan.isBanned) {
                            cancelAllRealtimeObservers()
                            GoogleAuthHelper.signOut()
                            prefs.edit().putBoolean("is_logged_in", false).apply()
                            _uiState.update {
                                it.copy(
                                    isLoggedIn = false,
                                    firebaseUserId = null,
                                    firebaseAuthEmail = null,
                                    loginBanErrorMessage = "Accès refusé : ce numéro de téléphone est banni (${phoneBan.reason}).",
                                    firebaseStatusMessage = "Compte banni"
                                )
                            }
                            return@launch
                        }
                    }
                    if (isAdminUser) {
                        DogDatingNotificationHelper.cancelSwipeReminder(getApplication())
                    }
                    val verifiedBirthAge = if (remoteProfile.birthDate.isNotBlank()) {
                        calculateAge(remoteProfile.birthDate)
                    } else {
                        remoteProfile.calculatedAge
                    }
                    val isRemoteAdultEligible = isAdminUser || (verifiedBirthAge >= 18 && remoteProfile.isAdultVerified)
                    _uiState.update {
                        val mergedPremium = if (isAdminUser) false else remoteProfile.isPremium
                        val mergedProSub = if (isAdminUser) false else remoteProfile.isProSubscribed
                        val mergedProAccount = if (isAdminUser) false else (remoteProfile.isProAccount || mergedProSub)
                        it.copy(
                            userProfile = remoteProfile.copy(
                                id = currentUser.uid,
                                calculatedAge = verifiedBirthAge,
                                isAdultVerified = isRemoteAdultEligible,
                                isAdmin = isAdminUser,
                                isProAccount = mergedProAccount,
                                isPremium = mergedPremium,
                                isProSubscribed = mergedProSub,
                                subscriptionProductId = remoteProfile.subscriptionProductId.ifBlank { it.userProfile.subscriptionProductId },
                                subscriptionExpiresAtMillis = maxOf(remoteProfile.subscriptionExpiresAtMillis, it.userProfile.subscriptionExpiresAtMillis),
                                hasPet = if (isAdminUser) false else remoteProfile.hasPet,
                                dogName = if (isAdminUser) "" else remoteProfile.dogName,
                                dogs = if (isAdminUser) emptyList() else remoteProfile.dogs
                            ),
                            isLoggedIn = isRemoteAdultEligible,
                            areSwipeRemindersEnabled = if (isAdminUser) false else it.areSwipeRemindersEnabled
                        )
                    }
                    if (!isRemoteAdultEligible) {
                        prefs.edit().putBoolean("is_logged_in", false).apply()
                    }
                }
                startListeningToIncomingSwipes(currentUser.uid)
                startObservingAdminAnnouncements()
                startObservingUserConversations()
            }
        }
    }

    fun clearLoginBanError() {
        _uiState.update { it.copy(loginBanErrorMessage = null) }
    }

    suspend fun isIdentifierBanned(email: String?, phoneNumber: String?): BannedAccountStatus? {
        return repository?.checkIfBanned(
            userId = FirebaseAuth.getInstance().currentUser?.uid,
            email = email,
            phoneNumber = phoneNumber
        )
    }

    val filteredDiscoveryResult: DiscoveryFilterResult
        get() = DiscoveryFilterHelper.filterProfiles(
            profiles = _uiState.value.profiles,
            criteria = _uiState.value.filterCriteria,
            userPreferences = _uiState.value.userProfile,
            currentUserId = _uiState.value.firebaseUserId,
            isIgnoredOrAdmin = ::isIgnoredOrAdminProfile
        )

    // Calculated filtered list of profiles (sorted by energy, kids, proximity, etc.)
    val filteredProfiles: List<DatingProfile>
        get() = filteredDiscoveryResult.profiles

    val currentVisibleProfile: DatingProfile?
        get() {
            val list = filteredProfiles
            val idx = _uiState.value.currentIndex
            return if (idx in list.indices) list[idx] else null
        }

    val scheduledWalks: List<DuoWalkInvitation>
        get() {
            return _uiState.value.matches.mapNotNull { it.scheduledWalk }
        }

    fun onSwipeRight(profile: DatingProfile) {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        refreshDailyQuotasFromPrefs(prefs)
        val stateBefore = _uiState.value
        val user = stateBefore.userProfile
        if (!isCurrentUserAdmin() && !user.isPremium && stateBefore.dailyLikesUsed >= FREE_DAILY_LIKES_LIMIT) {
            _uiState.update {
                it.copy(
                    isSubscriptionDialogOpen = true,
                    subscriptionDialogInitialTab = 0,
                    subscriptionStatusNotice = "Limite quotidienne atteinte ($FREE_DAILY_LIKES_LIMIT likes/jour gratuits). Passez à DogDate Premium pour des likes illimités !"
                )
            }
            return
        }
        incrementDailyQuota(prefs, likesDelta = 1)

        val currentUserId = getEffectiveUserId()
        val currentUserName = _uiState.value.userProfile.firstName.ifBlank { "Moi" }
        val convId = FirestoreDogDatingRepository.canonicalConversationId(currentUserId, profile.id)

        _uiState.update { current ->
            val nextHistory = (current.swipeHistory + SwipeHistoryEntry(
                profileId = profile.id,
                previousIndex = current.currentIndex,
                wasRightSwipe = true,
                wasSuperWoof = false
            )).takeLast(20)
            current.copy(
                currentIndex = current.currentIndex + 1,
                swipeHistory = nextHistory
            )
        }
        registerDiscoverySwipeAndMaybeShowSponsorAd(prefs)
        logSelfSurveillanceActivity("SWIPE_LIKE", "Like envoyé à ${profile.human.name}")

        // Enregistrement dans Firestore : le match ne se déclenche QUE si l'autre utilisateur a réellement liké aussi
        viewModelScope.launch {
            val repo = repository ?: return@launch
            val isMutualMatch = repo.recordSwipeInteraction(
                fromUserId = currentUserId,
                toUserId = profile.id,
                isLike = true,
                targetProfile = profile
            )

            if (isMutualMatch) {
                repo.ensureConversation(
                    conversationId = convId,
                    currentUserId = currentUserId,
                    partnerId = profile.id,
                    currentUserName = currentUserName,
                    partnerName = profile.human.name,
                    profileId = profile.id
                )
                _uiState.update { current ->
                    val updatedMatches = if (current.matches.none { it.profile.id == profile.id || it.id == convId }) {
                        val newMatch = MatchItem(
                            id = convId,
                            profile = profile,
                            matchedDate = "Match mutuel 🐾",
                            hasUnread = false,
                            messages = emptyList()
                        )
                        listOf(newMatch) + current.matches
                    } else {
                        current.matches
                    }
                    current.copy(
                        matches = updatedMatches,
                        currentMatchCelebration = profile
                    )
                }
                if (_uiState.value.areMessageAlertsEnabled) {
                    DogDatingNotificationHelper.showNewMatchNotification(
                        context = getApplication(),
                        partnerName = profile.human.name,
                        dogName = profile.dog.name,
                        matchId = convId
                    )
                }
            }
        }
    }

    fun onSwipeLeft(profile: DatingProfile) {
        val currentUserId = getEffectiveUserId()
        _uiState.update { current ->
            val nextHistory = (current.swipeHistory + SwipeHistoryEntry(
                profileId = profile.id,
                previousIndex = current.currentIndex,
                wasRightSwipe = false,
                wasSuperWoof = false
            )).takeLast(20)
            current.copy(
                currentIndex = current.currentIndex + 1,
                swipeHistory = nextHistory
            )
        }
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        registerDiscoverySwipeAndMaybeShowSponsorAd(prefs)
        logSelfSurveillanceActivity("SWIPE_PASS", "Profil passé : ${profile.human.name}")

        // Enregistre le dislike dans Firebase Firestore
        viewModelScope.launch {
            repository?.recordSwipeInteraction(
                fromUserId = currentUserId,
                toUserId = profile.id,
                isLike = false,
                targetProfile = profile
            )
        }
    }

    fun undoLastSwipe() {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        refreshDailyQuotasFromPrefs(prefs)
        val currentState = _uiState.value
        val lastEntry = currentState.swipeHistory.lastOrNull() ?: return
        if (!isCurrentUserAdmin() && !currentState.userProfile.isPremium && currentState.dailyUndoUsed >= FREE_DAILY_UNDO_LIMIT) {
            _uiState.update {
                it.copy(
                    isSubscriptionDialogOpen = true,
                    subscriptionDialogInitialTab = 0,
                    subscriptionStatusNotice = "1 retour arrière gratuit par jour utilisé. Passez à DogDate Premium pour des retours illimités !"
                )
            }
            return
        }
        incrementDailyQuota(prefs, undoDelta = 1)
        val maxValidIdx = (filteredProfiles.size - 1).coerceAtLeast(0)
        val restoredIndex = lastEntry.previousIndex.coerceIn(0, maxValidIdx)

        _uiState.update { state ->
            state.copy(
                currentIndex = restoredIndex,
                swipeHistory = state.swipeHistory.dropLast(1)
            )
        }
        logSelfSurveillanceActivity("SWIPE_UNDO", "Retour sur le profil précédent")

        val myUid = getEffectiveUserId()
        val alreadyMatched = currentState.matches.any { it.profile.id == lastEntry.profileId }
        if (!lastEntry.wasSuperWoof && !alreadyMatched) {
            viewModelScope.launch {
                repository?.deleteSwipeInteraction(myUid, lastEntry.profileId)
            }
        }
    }

    fun onSuperWoof(profile: DatingProfile) {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        refreshDailyQuotasFromPrefs(prefs)
        val stateBefore = _uiState.value
        val currentUser = stateBefore.userProfile
        val maxSuperWoofs = if (currentUser.isPremium) PREMIUM_DAILY_SUPER_WOOF_LIMIT else FREE_DAILY_SUPER_WOOF_LIMIT
        if (!isCurrentUserAdmin() && stateBefore.dailySuperWoofsUsed >= maxSuperWoofs) {
            val msg = if (currentUser.isPremium) {
                "Vous avez utilisé vos $PREMIUM_DAILY_SUPER_WOOF_LIMIT Coups de cœur du jour."
            } else {
                "Coup de cœur gratuit du jour déjà utilisé ($FREE_DAILY_SUPER_WOOF_LIMIT/jour). Passez à DogDate Premium pour en envoyer $PREMIUM_DAILY_SUPER_WOOF_LIMIT/jour !"
            }
            _uiState.update {
                it.copy(
                    isSubscriptionDialogOpen = !currentUser.isPremium,
                    subscriptionDialogInitialTab = 0,
                    subscriptionStatusNotice = msg
                )
            }
            return
        }
        incrementDailyQuota(prefs, superWoofDelta = 1)

        val currentUserId = getEffectiveUserId()
        val currentUserName = currentUser.firstName.ifBlank { "Moi" }
        val myDogName = currentUser.dogName.ifBlank { "mon toutou" }
        val convId = FirestoreDogDatingRepository.canonicalConversationId(currentUserId, profile.id)
        val superWoofText = if (currentUser.hasPet) {
            "⚡ Super Woof envoyé par $currentUserName & $myDogName ! Envie d'une balade bientôt ?"
        } else {
            "⚡ Super Woof envoyé par $currentUserName (amoureux des animaux) ! Envie d'une balade ou d'un café bientôt ?"
        }
        logSelfSurveillanceActivity("SUPER_WOOF", "Super Woof envoyé à ${profile.human.name}")

        _uiState.update { current ->
            val nextIdx = current.currentIndex + 1
            val nextHistory = (current.swipeHistory + SwipeHistoryEntry(
                profileId = profile.id,
                previousIndex = current.currentIndex,
                wasRightSwipe = true,
                wasSuperWoof = true
            )).takeLast(20)
            val existing = current.matches.find { it.profile.id == profile.id || it.id == convId }
            val sentMsg = ChatMessage(
                id = "super_me_${System.currentTimeMillis()}",
                sender = "ME",
                text = superWoofText,
                timestamp = getCurrentTimeString()
            )
            val newMatch = (existing ?: MatchItem(
                id = convId,
                profile = profile,
                matchedDate = "Super Woof ⚡",
                hasUnread = false
            )).let {
                it.copy(
                    id = convId,
                    hasUnread = false,
                    messages = it.messages + sentMsg
                )
            }
            val updatedMatches = listOf(newMatch) + current.matches.filter { it.profile.id != profile.id && it.id != convId }
            current.copy(
                currentIndex = nextIdx,
                swipeHistory = nextHistory,
                matches = updatedMatches
            )
        }
        registerDiscoverySwipeAndMaybeShowSponsorAd(prefs)

        // Envoie réellement le Super Woof dans Firestore pour notifier le destinataire (jamais l'expéditeur !)
        viewModelScope.launch {
            val repo = repository ?: return@launch
            repo.recordSwipeInteraction(
                fromUserId = currentUserId,
                toUserId = profile.id,
                isLike = true,
                targetProfile = profile
            )
            repo.ensureConversation(
                conversationId = convId,
                currentUserId = currentUserId,
                partnerId = profile.id,
                currentUserName = currentUserName,
                partnerName = profile.human.name,
                profileId = profile.id
            )
            repo.sendMessage(
                conversationId = convId,
                senderId = currentUserId,
                senderName = currentUserName,
                text = superWoofText
            )
        }
    }

    /**
     * Génère un message d'accroche personnalisé via l'IA Gemini (gemini-3.5-flash)
     */
    fun generateAiIcebreaker(
        targetProfile: DatingProfile,
        tone: AiMessageTone = AiMessageTone.COMPLIMENT,
        customInstruction: String? = null,
        onGenerated: (String) -> Unit
    ) {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        refreshDailyQuotasFromPrefs(prefs)
        val stateBefore = _uiState.value
        if (!isCurrentUserAdmin() && !stateBefore.userProfile.isPremium && stateBefore.dailyAiIcebreakersUsed >= FREE_DAILY_AI_ICEBREAKER_LIMIT) {
            _uiState.update {
                it.copy(
                    isSubscriptionDialogOpen = true,
                    subscriptionDialogInitialTab = 0,
                    subscriptionStatusNotice = "Limite quotidienne d'accroches IA atteinte ($FREE_DAILY_AI_ICEBREAKER_LIMIT/jour en gratuit). Passez à DogDate Premium pour une rédaction IA illimitée !"
                )
            }
            return
        }
        incrementDailyQuota(prefs, aiDelta = 1)

        _uiState.update { it.copy(isGeneratingAiMessage = true) }
        viewModelScope.launch {
            val user = _uiState.value.userProfile
            val result = geminiService.generateIcebreaker(
                partnerHumanName = targetProfile.human.name,
                partnerDogName = targetProfile.dog.name,
                partnerDogBreed = targetProfile.dog.breed.displayName,
                partnerDogEnergy = targetProfile.dog.energy.label,
                favoriteWalkSpot = targetProfile.human.favoriteSpots.firstOrNull() ?: targetProfile.dog.favoriteWalkType,
                myDogName = user.dogName,
                myDogBreed = user.dogBreed.displayName,
                tone = tone,
                customInstruction = customInstruction
            )
            _uiState.update { it.copy(isGeneratingAiMessage = false) }
            result.onSuccess { text ->
                _uiState.update { it.copy(lastGeneratedAiMessage = text) }
                onGenerated(text)
            }
        }
    }

    fun resetDeck() {
        _uiState.update { it.copy(currentIndex = 0) }
    }

    fun openFilterDialog() {
        _uiState.update { it.copy(isFilterDialogVisible = true) }
    }

    fun closeFilterDialog() {
        _uiState.update { it.copy(isFilterDialogVisible = false) }
    }

    fun applyFilters(newCriteria: FilterCriteria) {
        _uiState.update {
            it.copy(
                filterCriteria = newCriteria,
                currentIndex = 0,
                isFilterDialogVisible = false
            )
        }
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                filterCriteria = FilterCriteria(),
                currentIndex = 0,
                isFilterDialogVisible = false
            )
        }
    }

    fun openProfileDetails(profile: DatingProfile) {
        _uiState.update { it.copy(viewingProfileDetails = profile) }
    }

    fun closeProfileDetails() {
        _uiState.update { it.copy(viewingProfileDetails = null) }
    }

    fun openDogProfile(dog: DogProfile) {
        _uiState.update { it.copy(viewingDogProfile = dog) }
    }

    fun closeDogProfile() {
        _uiState.update { it.copy(viewingDogProfile = null) }
    }

    // ==========================================
    // 🗺️ CARTE DES PARCS EN FRANCE & DÉTAILS
    // ==========================================
    fun openSpotDetail(spot: DogParkSpot) {
        _uiState.update { it.copy(selectedSpotForDetail = spot) }
    }

    fun closeSpotDetail() {
        _uiState.update { it.copy(selectedSpotForDetail = null) }
    }

    // ==========================================
    // 🐕‍🦺 BALADES COLLECTIVES & CHAT DE GROUPE
    // ==========================================
    fun openCreateCollectiveWalk() {
        _uiState.update { it.copy(isCreateCollectiveWalkOpen = true) }
    }

    fun closeCreateCollectiveWalk() {
        _uiState.update { it.copy(isCreateCollectiveWalkOpen = false) }
    }

    fun createCollectiveWalk(
        title: String,
        description: String,
        locationName: String,
        sector: String,
        dateTimeDisplay: String,
        maxDogs: Int = 6,
        acceptedRibbons: List<YellowRibbonStatus> = listOf(YellowRibbonStatus.TRES_SOCIABLE, YellowRibbonStatus.SENSIBLE, YellowRibbonStatus.DISTANCE)
    ) {
        val user = _uiState.value.userProfile
        val userId = getEffectiveUserId()
        val spot = DogDatingData.FRANCE_PARK_SPOTS.find {
            it.name.contains(locationName, ignoreCase = true) || locationName.contains(it.name, ignoreCase = true)
        }
        val fallbackLat = if (user.latitude != 0.0) user.latitude else LocationHelper.DEFAULT_FRANCE_LAT
        val fallbackLon = if (user.longitude != 0.0) user.longitude else LocationHelper.DEFAULT_FRANCE_LON
        val (lat, lon) = (spot?.latitude ?: fallbackLat) to (spot?.longitude ?: fallbackLon)

        val newWalk = CollectiveWalk(
            id = "walk_${System.currentTimeMillis()}",
            title = title,
            description = description,
            locationName = locationName,
            sector = sector,
            latitude = lat,
            longitude = lon,
            dateTimeDisplay = dateTimeDisplay,
            organizerId = userId,
            organizerName = user.firstName.ifBlank { "Organisateur" },
            organizerDogName = user.dogName.ifBlank { "Mon toutou" },
            organizerDogBreed = user.dogBreed.displayName,
            maxDogs = maxDogs,
            registeredUserIds = listOf(userId),
            registeredDogNames = listOf("${user.dogName.ifBlank { "Toutou" }} (${user.firstName.ifBlank { "Moi" }})"),
            acceptedRibbons = acceptedRibbons
        )
        _uiState.update {
            it.copy(
                collectiveWalks = listOf(newWalk) + it.collectiveWalks.filter { w -> w.id != newWalk.id },
                isCreateCollectiveWalkOpen = false
            )
        }
        viewModelScope.launch {
            repository?.saveCollectiveWalk(newWalk)
        }
        logSelfSurveillanceActivity("BALADE_COLLECTIVE", "Création balade collective : $title ($locationName)")
    }

    fun joinCollectiveWalk(walkId: String) {
        val user = _uiState.value.userProfile
        val userId = getEffectiveUserId()
        val dogLabel = "${user.dogName.ifBlank { "Toutou" }} (${user.firstName.ifBlank { "Moi" }})"
        _uiState.update { state ->
            val updatedWalks = state.collectiveWalks.map { walk ->
                if (walk.id == walkId && !walk.registeredUserIds.contains(userId)) {
                    walk.copy(
                        registeredUserIds = walk.registeredUserIds + userId,
                        registeredDogNames = walk.registeredDogNames + dogLabel
                    )
                } else walk
            }
            state.copy(
                collectiveWalks = updatedWalks,
                activeGroupChatWalk = updatedWalks.find { it.id == walkId } ?: state.activeGroupChatWalk
            )
        }
        logSelfSurveillanceActivity("REJOINDRE_BALADE", "Inscription balade collective $walkId")
        viewModelScope.launch {
            repository?.joinCollectiveWalk(walkId, userId, dogLabel)
            val targetWalk = _uiState.value.collectiveWalks.find { it.id == walkId }
            if (targetWalk != null && user.email.isNotBlank()) {
                GmailEmailService.sendWalkRegistrationConfirmation(
                    context = getApplication(),
                    userEmail = user.email,
                    userName = user.firstName.ifBlank { "Maître" },
                    dogName = user.dogName.ifBlank { "Toutou" },
                    walkTitle = targetWalk.title,
                    dateTimeDisplay = targetWalk.dateTimeDisplay,
                    locationName = targetWalk.locationName
                )
            }
        }
    }

    fun leaveCollectiveWalk(walkId: String) {
        val user = _uiState.value.userProfile
        val userId = getEffectiveUserId()
        val dogLabel = "${user.dogName.ifBlank { "Toutou" }} (${user.firstName.ifBlank { "Moi" }})"
        _uiState.update { state ->
            val updatedWalks = state.collectiveWalks.map { walk ->
                if (walk.id == walkId) {
                    walk.copy(
                        registeredUserIds = walk.registeredUserIds.filter { it != userId },
                        registeredDogNames = walk.registeredDogNames.filter { it != dogLabel && !it.contains(user.firstName) }
                    )
                } else walk
            }
            state.copy(
                collectiveWalks = updatedWalks,
                activeGroupChatWalk = updatedWalks.find { it.id == walkId } ?: state.activeGroupChatWalk
            )
        }
        viewModelScope.launch {
            repository?.leaveCollectiveWalk(walkId, userId, dogLabel)
        }
    }

    fun openCollectiveChat(walk: CollectiveWalk) {
        _uiState.update { it.copy(activeGroupChatWalk = walk) }
    }

    fun closeCollectiveChat() {
        _uiState.update { it.copy(activeGroupChatWalk = null) }
    }

    fun sendCollectiveChatMessage(walkId: String, text: String) {
        if (text.isBlank()) return
        val user = _uiState.value.userProfile
        val userId = getEffectiveUserId()
        val timeNow = java.text.SimpleDateFormat("HH:mm", java.util.Locale.FRANCE).format(java.util.Date())
        val newMsg = CollectiveChatMessage(
            id = "cmsg_${System.currentTimeMillis()}",
            walkId = walkId,
            senderId = userId,
            senderName = user.firstName.ifBlank { "Membre" },
            senderDogName = user.dogName.ifBlank { "Toutou" },
            text = text,
            timestampDisplay = "Aujourd'hui $timeNow",
            isOrganizer = _uiState.value.activeGroupChatWalk?.organizerId == userId
        )
        _uiState.update { state ->
            val currentList = state.collectiveChatMessages[walkId] ?: emptyList()
            state.copy(
                collectiveChatMessages = state.collectiveChatMessages + (walkId to (currentList + newMsg))
            )
        }
        viewModelScope.launch {
            repository?.sendCollectiveChatMessage(newMsg)
        }
    }

    // ==========================================
    // ⚠️ VIGILANCE, DANGERS & SOS CHIEN PERDU
    // ==========================================
    fun openReportDanger() {
        _uiState.update { it.copy(isReportDangerOpen = true) }
    }

    fun closeReportDanger() {
        _uiState.update { it.copy(isReportDangerOpen = false) }
    }

    private fun startObservingDangerAlerts() {
        val repo = repository ?: return
        dangerAlertsJob?.cancel()
        dangerAlertsJob = viewModelScope.launch {
            repo.observeDangerAlerts().collect { remoteAlerts ->
                if (remoteAlerts.isNotEmpty()) {
                    _uiState.update { state ->
                        val remoteIds = remoteAlerts.map { it.id }.toSet()
                        val localOnly = state.dangerAlerts.filter { it.id !in remoteIds }
                        state.copy(dangerAlerts = remoteAlerts + localOnly)
                    }
                }
            }
        }
    }

    fun reportDanger(
        type: DangerType,
        title: String,
        sector: String,
        locationDetails: String,
        description: String
    ) {
        val state = _uiState.value
        val user = state.userProfile
        val cleanTitle = title.trim().ifBlank { type.label }
        val cleanSector = sector.trim().ifBlank { user.locality.ifBlank { "France" } }
        val cleanDetails = locationDetails.trim().ifBlank { "Secteur signalé par la communauté" }
        val cleanDescription = description.trim().ifBlank { "Prudence recommandée dans cette zone avec votre chien." }

        val matchedSpot = DogDatingData.FRANCE_PARK_SPOTS.firstOrNull { spot ->
            cleanSector.contains(spot.sector, ignoreCase = true) ||
                cleanDetails.contains(spot.name, ignoreCase = true) ||
                spot.name.contains(cleanDetails, ignoreCase = true)
        }
        val resolvedLat = state.userLatitude?.takeIf { it != 0.0 }
            ?: user.latitude.takeIf { it != 0.0 }
            ?: matchedSpot?.latitude
            ?: LocationHelper.DEFAULT_FRANCE_LAT
        val resolvedLon = state.userLongitude?.takeIf { it != 0.0 }
            ?: user.longitude.takeIf { it != 0.0 }
            ?: matchedSpot?.longitude
            ?: LocationHelper.DEFAULT_FRANCE_LON

        val timeNow = java.text.SimpleDateFormat("HH:mm", java.util.Locale.FRANCE).format(java.util.Date())
        val newAlert = DangerAlert(
            type = type,
            title = cleanTitle,
            sector = cleanSector,
            locationDetails = cleanDetails,
            description = cleanDescription,
            authorName = "${user.firstName.ifBlank { "Membre" }} & ${user.dogName.ifBlank { "Toutou" }}",
            timestampDisplay = "Signalé à $timeNow",
            confirmationsCount = 1,
            latitude = resolvedLat,
            longitude = resolvedLon
        )
        _uiState.update {
            it.copy(
                dangerAlerts = listOf(newAlert) + it.dangerAlerts,
                isReportDangerOpen = false
            )
        }
        viewModelScope.launch {
            repository?.saveDangerAlert(newAlert)
        }
        logSelfSurveillanceActivity("ALERTE_DANGER", "Signalement danger : $cleanTitle ($cleanSector)")
    }

    fun confirmDanger(alertId: String) {
        _uiState.update { state ->
            state.copy(
                dangerAlerts = state.dangerAlerts.map { alert ->
                    if (alert.id == alertId) alert.copy(confirmationsCount = alert.confirmationsCount + 1)
                    else alert
                }
            )
        }
        viewModelScope.launch {
            repository?.confirmDangerAlert(alertId)
        }
    }

    fun resolveDangerAlert(alertId: String) {
        val resolverId = getEffectiveUserId()
        _uiState.update { state ->
            state.copy(
                dangerAlerts = state.dangerAlerts.map { alert ->
                    if (alert.id == alertId) alert.copy(isResolved = true) else alert
                }
            )
        }
        viewModelScope.launch {
            repository?.resolveDangerAlert(alertId, resolverId)
        }
    }

    fun openReportLostDog() {
        _uiState.update { it.copy(isReportLostDogOpen = true) }
    }

    fun closeReportLostDog() {
        _uiState.update { it.copy(isReportLostDogOpen = false) }
    }

    fun reportLostDog(
        dogName: String,
        breed: String,
        sector: String,
        timeDisplay: String,
        description: String,
        signs: String,
        phone: String,
        photoUri: String? = null,
        alertType: LostOrFoundType = LostOrFoundType.PERDU,
        radiusKm: Double = 5.0
    ) {
        val user = _uiState.value.userProfile
        val effectivePhone = phone.ifBlank { user.phoneNumber.ifBlank { "Contact via messagerie DogDate" } }
        val newLost = LostDogAlert(
            dogName = dogName,
            breed = breed,
            lastSeenSector = sector,
            lastSeenTimeDisplay = timeDisplay,
            description = description,
            distinctiveSigns = signs,
            photoUri = photoUri,
            ownerName = user.firstName.ifBlank { "Maître" },
            ownerPhone = effectivePhone,
            isUrgent = true,
            isFound = false,
            alertType = alertType,
            radiusKm = radiusKm
        )
        _uiState.update {
            it.copy(
                lostDogAlerts = listOf(newLost) + it.lostDogAlerts,
                isReportLostDogOpen = false,
                selectedLostDogForPoster = newLost
            )
        }

        // Déclenche une alerte push d'urgence haute priorité dans un rayon de 5 km
        DogDatingNotificationHelper.showSosLostDogNotification(
            context = getApplication(),
            dogName = dogName,
            breed = breed,
            sector = "$sector (Rayon ${radiusKm.toInt()} km)",
            phone = effectivePhone
        )
        logSelfSurveillanceActivity("ALERTE_SOS", "Publication SOS chien ($dogName - $sector)")

        viewModelScope.launch {
            repository?.saveLostDogAlert(newLost)
        }
    }

    fun openSosPoster(alert: LostDogAlert) {
        _uiState.update { it.copy(selectedLostDogForPoster = alert) }
    }

    fun closeSosPoster() {
        _uiState.update { it.copy(selectedLostDogForPoster = null) }
    }

    fun markLostDogFound(alertId: String) {
        var resolvedAlert: LostDogAlert? = null
        _uiState.update { state ->
            state.copy(
                lostDogAlerts = state.lostDogAlerts.map { lost ->
                    if (lost.id == alertId) {
                        lost.copy(isFound = true).also { resolvedAlert = it }
                    } else lost
                }
            )
        }
        resolvedAlert?.let { updated ->
            viewModelScope.launch {
                repository?.saveLostDogAlert(updated)
            }
        }
    }

    fun toggleFavoriteSpot(spotId: String) {
        _uiState.update { state ->
            val isFav = state.favoriteSpotIds.contains(spotId)
            val updated = if (isFav) state.favoriteSpotIds - spotId else state.favoriteSpotIds + spotId
            state.copy(favoriteSpotIds = updated)
        }
    }

    fun toggleFavoriteRoute(routeId: String) {
        _uiState.update { state ->
            val isFav = state.favoriteRouteIds.contains(routeId)
            val updated = if (isFav) state.favoriteRouteIds - routeId else state.favoriteRouteIds + routeId
            state.copy(favoriteRouteIds = updated)
        }
    }

    fun updateYellowRibbon(status: YellowRibbonStatus) {
        _uiState.update { state ->
            val updatedUser = state.userProfile.copy(yellowRibbon = status)
            state.copy(userProfile = updatedUser)
        }
        viewModelScope.launch {
            val uid = getEffectiveUserId()
            repository?.saveUserProfile(uid, _uiState.value.userProfile)
        }
    }

    fun dismissMatchCelebration() {
        _uiState.update { it.copy(currentMatchCelebration = null) }
    }

    fun openWalkInviteModal(profile: DatingProfile) {
        _uiState.update { it.copy(walkInviteTarget = profile, currentMatchCelebration = null) }
    }

    fun closeWalkInviteModal() {
        _uiState.update { it.copy(walkInviteTarget = null) }
    }

    fun openChat(match: MatchItem) {
        val myUid = getEffectiveUserId()
        val ownIds = getAllOwnUserIds() + myUid
        val isAdminThread = match.id == "match_admin_official" || match.profile.id == "admin_official_support"
        val resolvedConvId = when {
            isAdminThread -> "match_admin_official"
            match.id.startsWith("conv_") -> match.id
            else -> FirestoreDogDatingRepository.canonicalConversationId(myUid, match.profile.id)
        }
        val openedMatch = match.copy(id = resolvedConvId, hasUnread = false)

        if (!isAdminThread && resolvedConvId in _uiState.value.hiddenConversationIds) {
            val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
            val nextHidden = _uiState.value.hiddenConversationIds - resolvedConvId
            prefs.edit().putStringSet("hidden_conversation_ids", nextHidden).apply()
            _uiState.update { state ->
                val updatedMatches = state.matches.map {
                    if (it.id == match.id || it.id == resolvedConvId) openedMatch else it
                }
                state.copy(
                    matches = updatedMatches,
                    activeChatMatch = openedMatch,
                    hiddenConversationIds = nextHidden
                )
            }
        } else {
            _uiState.update { state ->
                val updatedMatches = state.matches.map {
                    if (it.id == match.id || it.id == resolvedConvId) openedMatch else it
                }
                state.copy(matches = updatedMatches, activeChatMatch = openedMatch)
            }
        }

        if (isAdminThread) {
            chatMessagesJob?.cancel()
            return
        }

        // Start listening to real-time Firestore messages for this canonical conversation
        chatMessagesJob?.cancel()
        val repo = repository ?: return

        chatMessagesJob = viewModelScope.launch {
            repo.observeMessages(resolvedConvId, myUid, ownIds).collect { firestoreMessages ->
                if (firestoreMessages.isNotEmpty()) {
                    _uiState.update { state ->
                        val baseMatch = state.matches.find { it.id == resolvedConvId || it.id == match.id } ?: openedMatch
                        val updatedMatch = baseMatch.copy(id = resolvedConvId, messages = firestoreMessages, hasUnread = false)
                        val updatedMatches = state.matches.map {
                            if (it.id == resolvedConvId || it.id == match.id) updatedMatch else it
                        }
                        val currentActive = if (state.activeChatMatch?.id == resolvedConvId || state.activeChatMatch?.id == match.id) updatedMatch else state.activeChatMatch
                        state.copy(matches = updatedMatches, activeChatMatch = currentActive)
                    }
                }
            }
        }
    }

    fun closeChat() {
        chatMessagesJob?.cancel()
        chatMessagesJob = null
        _uiState.update { it.copy(activeChatMatch = null) }
    }

    fun archiveOrDeleteConversation(match: MatchItem) {
        if (match.id == "match_admin_official" || match.profile.id == "admin_official_support") return
        val myUid = getEffectiveUserId()
        val resolvedConvId = if (match.id.startsWith("conv_")) {
            match.id
        } else {
            FirestoreDogDatingRepository.canonicalConversationId(myUid, match.profile.id)
        }
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        val nextHidden = _uiState.value.hiddenConversationIds + setOf(match.id, resolvedConvId)
        prefs.edit().putStringSet("hidden_conversation_ids", nextHidden).apply()

        _uiState.update { state ->
            val clearActive = state.activeChatMatch?.id == match.id || state.activeChatMatch?.id == resolvedConvId
            state.copy(
                matches = state.matches.filterNot { it.id == match.id || it.id == resolvedConvId || it.profile.id == match.profile.id },
                activeChatMatch = if (clearActive) null else state.activeChatMatch,
                hiddenConversationIds = nextHidden
            )
        }
        viewModelScope.launch {
            repository?.deleteConversation(resolvedConvId)
        }
    }

    fun sendMessage(
        text: String,
        type: ChatMessageType = ChatMessageType.TEXT,
        mediaUri: String? = null,
        audioDurationSec: Int? = null,
        walkAppointment: WalkAppointment? = null,
        locationData: String? = null
    ) {
        val activeMatch = _uiState.value.activeChatMatch ?: return
        val currentUserId = getEffectiveUserId()
        val currentUserName = _uiState.value.userProfile.firstName.ifBlank { "Moi" }

        // 1. Local optimistic update
        val newMsg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            sender = "ME",
            text = text,
            timestamp = getCurrentTimeString(),
            type = type,
            mediaUri = mediaUri,
            audioDurationSec = audioDurationSec,
            walkAppointment = walkAppointment,
            locationData = locationData
        )
        val updatedMessages = activeMatch.messages + newMsg
        val updatedMatch = activeMatch.copy(messages = updatedMessages, hasUnread = false)

        _uiState.update { state ->
            val newMatches = state.matches.map { if (it.id == activeMatch.id) updatedMatch else it }
            state.copy(matches = newMatches, activeChatMatch = updatedMatch)
        }

        if (activeMatch.id == "match_admin_official" || activeMatch.profile.id == "admin_official_support") {
            val context = getApplication<Application>()
            val prefs = context.getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
            saveAdminMessages(prefs, updatedMessages)

            // Transmet réellement le message de l'utilisateur vers la Boîte Support Firestore + API Gmail officielle (sans fausse réponse auto IA)
            if (!isCurrentUserAdmin()) {
                val user = _uiState.value.userProfile
                val lat = _uiState.value.userLatitude ?: user.latitude.takeIf { it != 0.0 }
                val lon = _uiState.value.userLongitude ?: user.longitude.takeIf { it != 0.0 }
                com.example.utils.BackgroundEmailHelper.sendHumanVerificationRequest(
                    context = context,
                    userName = user.firstName.ifBlank { "Utilisateur Dogdate" },
                    userEmail = user.email.ifBlank { _uiState.value.firebaseAuthEmail ?: "utilisateur@dogdate.fr" },
                    dogName = user.dogName,
                    senderUserId = currentUserId,
                    requestType = "MESSAGE_SUPPORT",
                    subject = "Message Canal Officiel de ${user.firstName.ifBlank { "Utilisateur" }}",
                    messageDetails = text,
                    photoUri = mediaUri,
                    showFeedbackToast = false,
                    locality = user.locality,
                    latitude = lat,
                    longitude = lon
                )
            }
            return
        }

        // 2. Persist to Firebase Firestore using canonical conversation ID
        val convId = if (activeMatch.id.startsWith("conv_")) {
            activeMatch.id
        } else {
            FirestoreDogDatingRepository.canonicalConversationId(currentUserId, activeMatch.profile.id)
        }

        viewModelScope.launch {
            val textToPersist = when (type) {
                ChatMessageType.IMAGE -> "📷 Photo de mon toutou"
                ChatMessageType.AUDIO -> "🎤 Mémo vocal (${audioDurationSec ?: 12}s)"
                ChatMessageType.WALK_APPOINTMENT -> "📅 Rendez-vous de balade : ${walkAppointment?.locationName} (${walkAppointment?.dateTimeStr})"
                ChatMessageType.LOCATION_SHARE -> "📍 Point de rendez-vous : $text"
                else -> text
            }

            repository?.ensureConversation(
                conversationId = convId,
                currentUserId = currentUserId,
                partnerId = activeMatch.profile.id,
                currentUserName = currentUserName,
                partnerName = activeMatch.profile.human.name,
                profileId = activeMatch.profile.id
            )
            repository?.sendMessage(
                conversationId = convId,
                senderId = currentUserId,
                senderName = currentUserName,
                text = textToPersist,
                type = type,
                mediaUri = mediaUri,
                audioDurationSec = audioDurationSec,
                walkAppointment = walkAppointment,
                locationData = locationData
            )
        }
        logSelfSurveillanceActivity("MESSAGE_CHAT", "Message (${type.name}) vers ${activeMatch.profile.human.name} : ${text.take(80)}")
    }

    fun logUserAdminTicketToChat(subject: String, body: String) {
        val context = getApplication<Application>()
        val prefs = context.getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        val newMsg = ChatMessage(
            id = "msg_ticket_${System.currentTimeMillis()}",
            sender = "ME",
            text = "📋 [$subject]\n$body",
            timestamp = getCurrentTimeString()
        )
        _uiState.update { state ->
            val updatedMatches = state.matches.map { match ->
                if (match.id == "match_admin_official" || match.profile.id == "admin_official_support") {
                    val updatedMsgs = match.messages + newMsg
                    saveAdminMessages(prefs, updatedMsgs)
                    match.copy(messages = updatedMsgs)
                } else match
            }
            val updatedActive = state.activeChatMatch?.let { ac ->
                if (ac.id == "match_admin_official" || ac.profile.id == "admin_official_support") {
                    ac.copy(messages = ac.messages + newMsg)
                } else ac
            }
            state.copy(matches = updatedMatches, activeChatMatch = updatedActive)
        }
    }

    fun sendPhotoMessage(photoUri: String) {
        sendMessage(
            text = "📷 Photo",
            type = ChatMessageType.IMAGE,
            mediaUri = photoUri
        )
    }

    fun sendVoiceMemo(durationSec: Int = 12) {
        sendMessage(
            text = "🎤 Mémo vocal",
            type = ChatMessageType.AUDIO,
            audioDurationSec = durationSec
        )
    }

    fun sendWalkAppointment(location: String, dateTime: String, note: String) {
        val currentUserId = getEffectiveUserId()
        val activeMatch = _uiState.value.activeChatMatch
        val appointment = WalkAppointment(
            locationName = location,
            dateTimeStr = dateTime,
            note = note,
            isConfirmed = false,
            status = WalkStatus.PROPOSEE,
            proposerId = currentUserId
        )
        val pendingWalk = activeMatch?.let { match ->
            DuoWalkInvitation(
                id = appointment.id,
                profileId = match.profile.id,
                partnerName = match.profile.human.name,
                dogName = match.profile.dog.name,
                dogBreed = match.profile.dog.breed.displayName,
                location = location,
                dateTime = dateTime,
                notes = note,
                status = WalkStatus.PROPOSEE,
                proposerId = currentUserId
            )
        }
        if (pendingWalk != null && activeMatch != null) {
            _uiState.update { state ->
                val updatedMatches = state.matches.map {
                    if (it.id == activeMatch.id) it.copy(scheduledWalk = pendingWalk) else it
                }
                val updatedActive = if (state.activeChatMatch?.id == activeMatch.id) {
                    state.activeChatMatch.copy(scheduledWalk = pendingWalk)
                } else state.activeChatMatch
                state.copy(matches = updatedMatches, activeChatMatch = updatedActive)
            }
        }
        sendMessage(
            text = "📅 Proposition de balade au $location ($dateTime) — en attente de validation",
            type = ChatMessageType.WALK_APPOINTMENT,
            walkAppointment = appointment
        )
    }

    fun respondToWalkProposal(
        matchId: String,
        messageId: String?,
        walkOrApptId: String?,
        accept: Boolean
    ) {
        val responderId = getEffectiveUserId()
        val responderName = _uiState.value.userProfile.firstName.ifBlank { "Moi" }
        val newStatus = if (accept) WalkStatus.CONFIRMEE else WalkStatus.ANNULEE
        val match = _uiState.value.matches.find { it.id == matchId }
            ?: _uiState.value.activeChatMatch?.takeIf { it.id == matchId }
            ?: return

        val resolvedConvId = if (match.id.startsWith("conv_")) {
            match.id
        } else {
            FirestoreDogDatingRepository.canonicalConversationId(responderId, match.profile.id)
        }

        val targetMsg = match.messages.find { msg ->
            (messageId != null && msg.id == messageId) ||
                (walkOrApptId != null && (msg.walkInvite?.id == walkOrApptId || msg.walkAppointment?.id == walkOrApptId))
        }
        val locLabel = targetMsg?.walkInvite?.location
            ?: targetMsg?.walkAppointment?.locationName
            ?: match.scheduledWalk?.location
            ?: "ce lieu"
        val dtLabel = targetMsg?.walkInvite?.dateTime
            ?: targetMsg?.walkAppointment?.dateTimeStr
            ?: match.scheduledWalk?.dateTime
            ?: ""

        val replyText = if (accept) {
            "✅ Balade acceptée pour $locLabel${if (dtLabel.isNotBlank()) " ($dtLabel)" else ""} ! À bientôt 🐾"
        } else {
            "❌ Proposition de balade refusée pour $locLabel. Proposons un autre créneau !"
        }
        val replyMsg = ChatMessage(
            id = "msg_resp_${System.currentTimeMillis()}",
            sender = "ME",
            text = replyText,
            timestamp = getCurrentTimeString()
        )

        _uiState.update { state ->
            val updatedMatches = state.matches.map { m ->
                if (m.id == match.id || m.id == resolvedConvId) {
                    val updatedMsgs = m.messages.map { msg ->
                        val matchesTarget = (messageId != null && msg.id == messageId) ||
                            (walkOrApptId != null && (msg.walkInvite?.id == walkOrApptId || msg.walkAppointment?.id == walkOrApptId))
                        if (matchesTarget) {
                            msg.copy(
                                walkInvite = msg.walkInvite?.copy(status = newStatus),
                                walkAppointment = msg.walkAppointment?.copy(
                                    status = newStatus,
                                    isConfirmed = accept
                                )
                            )
                        } else msg
                    } + replyMsg
                    val updatedWalk = m.scheduledWalk?.let { sw ->
                        if (walkOrApptId == null || sw.id == walkOrApptId) sw.copy(status = newStatus) else sw
                    }
                    m.copy(messages = updatedMsgs, scheduledWalk = updatedWalk)
                } else m
            }
            val updatedActive = state.activeChatMatch?.let { ac ->
                if (ac.id == match.id || ac.id == resolvedConvId) {
                    updatedMatches.find { it.id == ac.id || it.id == resolvedConvId } ?: ac
                } else ac
            }
            state.copy(matches = updatedMatches, activeChatMatch = updatedActive)
        }

        if (match.id != "match_admin_official" && match.profile.id != "admin_official_support") {
            viewModelScope.launch {
                repository?.updateWalkProposalStatus(
                    conversationId = resolvedConvId,
                    messageId = messageId,
                    walkOrApptId = walkOrApptId,
                    newStatus = newStatus,
                    responderId = responderId
                )
                repository?.sendMessage(
                    conversationId = resolvedConvId,
                    senderId = responderId,
                    senderName = responderName,
                    text = replyText
                )
            }
        }
        if (accept) {
            val stateSnap = _uiState.value
            val weather = stateSnap.canineWeather
            val weatherLine = "${weather.conditionEmoji} ${weather.airTempC}°C (${weather.condition})"
            val walkId = walkOrApptId ?: targetMsg?.walkInvite?.id ?: targetMsg?.walkAppointment?.id ?: match.scheduledWalk?.id ?: "walk_${System.currentTimeMillis()}"
            val dogLabel = match.profile.dog.name.ifBlank { "son toutou" }
            val triggerAt = WalkTimeParser.computePreWalkReminderTriggerMillis(dtLabel)
            DogDatingNotificationHelper.schedulePreWalkReminder(
                context = getApplication(),
                walkId = walkId,
                partnerName = match.profile.human.name,
                dogName = dogLabel,
                spotName = locLabel,
                dateTimeText = dtLabel.ifBlank { "Aujourd'hui" },
                weatherSummary = weatherLine,
                triggerAtMillis = triggerAt
            )
        }
        logSelfSurveillanceActivity(
            if (accept) "BALADE_ACCEPTEE" else "BALADE_REFUSEE",
            "${if (accept) "Acceptation" else "Refus"} balade avec ${match.profile.human.name} ($locLabel)"
        )
    }

    fun shareLiveLocation(parkName: String, lat: Double, lon: Double) {
        sendMessage(
            text = parkName,
            type = ChatMessageType.LOCATION_SHARE,
            locationData = "$parkName|$lat|$lon"
        )
    }

    // Check-in "En balade maintenant"
    fun openCheckInDialog() {
        _uiState.update { it.copy(isCheckInDialogOpen = true) }
    }

    fun closeCheckInDialog() {
        _uiState.update { it.copy(isCheckInDialogOpen = false) }
    }

    fun startParkCheckIn(
        parkName: String,
        durationMinutes: Int = 45,
        note: String = "Viens nous rejoindre pour faire jouer les toutous !",
        latitude: Double? = null,
        longitude: Double? = null,
        isGoogleLocationVerified: Boolean = false,
        detectedDistanceMeters: Int? = null
    ) {
        val user = _uiState.value.userProfile
        val (resolvedLat, resolvedLon) = if (latitude != null && longitude != null && latitude != 0.0 && longitude != 0.0) {
            latitude to longitude
        } else {
            val spot = DogDatingData.FRANCE_PARK_SPOTS.find {
                it.name.contains(parkName, ignoreCase = true) || parkName.contains(it.name, ignoreCase = true)
            }
            val fallbackLat = if (user.latitude != 0.0) user.latitude else LocationHelper.DEFAULT_FRANCE_LAT
            val fallbackLon = if (user.longitude != 0.0) user.longitude else LocationHelper.DEFAULT_FRANCE_LON
            (spot?.latitude ?: fallbackLat) to (spot?.longitude ?: fallbackLon)
        }

        val currentUserId = getEffectiveUserId()
        val now = System.currentTimeMillis()
        val expiresAt = now + durationMinutes * 60 * 1000L

        val activeDog = user.activeWalkDog
        val resolvedDogName = activeDog?.name?.ifBlank { user.dogName } ?: user.dogName.ifBlank { "Mon toutou" }
        val resolvedDogBreed = activeDog?.let {
            if (it.breed == DogBreed.NON_REPERTORIE && it.customBreedName.isNotBlank()) it.customBreedName else it.breed.displayName
        } ?: user.dogBreed.displayName
        val checkIn = DogWalkCheckIn(
            id = "checkin_${currentUserId}_${now}",
            userId = currentUserId,
            humanName = user.firstName.ifBlank { "Moi" },
            dogName = resolvedDogName,
            dogBreed = resolvedDogBreed,
            dogPhotoUri = activeDog?.photoUris?.firstOrNull() ?: user.dogPhotos.firstOrNull(),
            parkName = parkName,
            latitude = resolvedLat,
            longitude = resolvedLon,
            remainingMinutes = durationMinutes,
            startedAtMillis = now,
            expiresAtMillis = expiresAt,
            note = note,
            isGoogleLocationVerified = isGoogleLocationVerified,
            detectedDistanceMeters = detectedDistanceMeters
        )
        _uiState.update { state ->
            val updatedStamps = state.parkStamps.toMutableMap()
            val normalizedPark = parkName.lowercase()
            if (normalizedPark.contains("bois") || normalizedPark.contains("forêt") || normalizedPark.contains("foret") || normalizedPark.contains("gayeulles") || normalizedPark.contains("vincennes")) {
                updatedStamps["foret"] = (updatedStamps["foret"] ?: 0) + 1
            }
            if (normalizedPark.contains("lac") || normalizedPark.contains("étang") || normalizedPark.contains("etang") || normalizedPark.contains("rivière") || normalizedPark.contains("canal") || normalizedPark.contains("berges") || normalizedPark.contains("erdre") || normalizedPark.contains("rhône") || normalizedPark.contains("garonne") || normalizedPark.contains("vilaine") || normalizedPark.contains("prairies") || normalizedPark.contains("apign") || normalizedPark.contains("plage") || normalizedPark.contains("mer") || normalizedPark.contains("eau")) {
                updatedStamps["eau"] = (updatedStamps["eau"] ?: 0) + 1
            }
            updatedStamps["parc"] = (updatedStamps["parc"] ?: 0) + 1
            updatedStamps["france_explorer"] = (updatedStamps["france_explorer"] ?: 0) + 1
            updatedStamps["SHARED_WALKS"] = (updatedStamps["SHARED_WALKS"] ?: 0) + 1
            saveParkStampsToPrefs(updatedStamps)
            val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
            prefs.edit().putLong("last_walk_at_millis", now).putString("last_walk_spot", parkName).apply()

            state.copy(
                activeParkCheckIn = checkIn,
                liveParkCheckIns = listOf(checkIn) + state.liveParkCheckIns.filter { it.userId != checkIn.userId },
                isCheckInDialogOpen = false,
                userLatitude = if (isGoogleLocationVerified && latitude != null) latitude else state.userLatitude,
                userLongitude = if (isGoogleLocationVerified && longitude != null) longitude else state.userLongitude,
                parkStamps = updatedStamps,
                lastWalkTracker = LastWalkTracker(lastWalkAtMillis = now, lastSpotName = parkName)
            )
        }
        viewModelScope.launch {
            repository?.saveParkCheckIn(checkIn)
        }
        logSelfSurveillanceActivity("CHECK_IN_PARC", "Check-in parc : $parkName ($durationMinutes min)")
    }

    fun stopParkCheckIn() {
        val currentUserId = getEffectiveUserId()
        val myId = _uiState.value.activeParkCheckIn?.userId ?: currentUserId
        _uiState.update { state ->
            state.copy(
                activeParkCheckIn = null,
                liveParkCheckIns = state.liveParkCheckIns.filter { it.userId != myId }
            )
        }
        viewModelScope.launch {
            repository?.deleteParkCheckIn(myId)
        }
    }

    // Rappels de santé automatiques (Vaccins, Vermifuges, Antiparasitaires, Visites véto)
    fun addHealthReminder(
        title: String,
        dueDate: String,
        frequency: String = "Annuel",
        category: String = "VACCIN",
        notes: String = "",
        dueDateMillis: Long? = null
    ) {
        val calculatedMillis = dueDateMillis ?: calculateMillisFromDueDate(dueDate, frequency)
        val reminder = HealthReminderItem(
            title = title,
            dueDate = dueDate,
            dueDateMillis = calculatedMillis,
            frequency = frequency,
            category = category,
            notes = notes,
            isNotificationScheduled = true
        )
        _uiState.update { state ->
            val updated = state.healthReminders + reminder
            val updatedRecord = state.userProfile.dogHealthRecord.copy(reminders = updated)
            state.copy(
                healthReminders = updated,
                userProfile = state.userProfile.copy(dogHealthRecord = updatedRecord)
            )
        }
        // Programmation du rappel local AlarmManager
        val dogName = _uiState.value.userProfile.dogName.ifBlank { "votre chien" }
        DogDatingNotificationHelper.scheduleHealthReminder(
            context = getApplication(),
            reminderId = reminder.id,
            title = reminder.title,
            dogName = dogName,
            dueDate = reminder.dueDate,
            category = reminder.category,
            triggerAtMillis = calculatedMillis
        )
    }

    fun toggleHealthReminder(id: String) {
        val todayStr = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.FRANCE).format(java.util.Date())
        _uiState.update { state ->
            val updatedReminders = state.healthReminders.map { item ->
                if (item.id == id) {
                    val newCompleted = !item.isCompleted
                    val newHistory = if (newCompleted) {
                        listOf(todayStr) + item.administeredHistory
                    } else {
                        item.administeredHistory
                    }
                    item.copy(isCompleted = newCompleted, administeredHistory = newHistory)
                } else item
            }
            val updatedRecord = state.userProfile.dogHealthRecord.copy(reminders = updatedReminders)
            state.copy(
                healthReminders = updatedReminders,
                userProfile = state.userProfile.copy(dogHealthRecord = updatedRecord)
            )
        }
    }

    fun toggleReminderNotification(id: String, enabled: Boolean) {
        val reminder = _uiState.value.healthReminders.find { it.id == id } ?: return
        val dogName = _uiState.value.userProfile.dogName.ifBlank { "votre toutou" }
        if (enabled) {
            DogDatingNotificationHelper.scheduleHealthReminder(
                context = getApplication(),
                reminderId = reminder.id,
                title = reminder.title,
                dogName = dogName,
                dueDate = reminder.dueDate,
                category = reminder.category,
                triggerAtMillis = reminder.dueDateMillis
            )
        } else {
            DogDatingNotificationHelper.cancelHealthReminder(
                context = getApplication(),
                reminderId = reminder.id
            )
        }
        _uiState.update { state ->
            val updated = state.healthReminders.map {
                if (it.id == id) it.copy(isNotificationScheduled = enabled) else it
            }
            val updatedRecord = state.userProfile.dogHealthRecord.copy(reminders = updated)
            state.copy(healthReminders = updated, userProfile = state.userProfile.copy(dogHealthRecord = updatedRecord))
        }
    }

    fun deleteHealthReminder(id: String) {
        DogDatingNotificationHelper.cancelHealthReminder(getApplication(), id)
        _uiState.update { state ->
            val updated = state.healthReminders.filter { it.id != id }
            val updatedRecord = state.userProfile.dogHealthRecord.copy(reminders = updated)
            state.copy(healthReminders = updated, userProfile = state.userProfile.copy(dogHealthRecord = updatedRecord))
        }
    }

    fun triggerHealthReminderNotification(reminder: HealthReminderItem) {
        DogDatingNotificationHelper.showHealthReminderNotification(
            context = getApplication(),
            reminderTitle = reminder.title,
            dogName = _uiState.value.userProfile.dogName.ifBlank { "votre toutou" },
            dueDate = reminder.dueDate,
            category = reminder.category,
            notificationId = (reminder.id.hashCode() and 0x7FFFFFFF) % 10000 + 3000
        )
    }

    private fun calculateMillisFromDueDate(dueDateStr: String, frequency: String): Long {
        return try {
            val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.FRANCE)
            val date = sdf.parse(dueDateStr)
            date?.time ?: (System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000L)
        } catch (e: Exception) {
            val offsetDays = when (frequency.lowercase()) {
                "mensuel" -> 30L
                "trimestriel" -> 90L
                "semestriel" -> 180L
                "annuel" -> 365L
                else -> 14L
            }
            System.currentTimeMillis() + offsetDays * 24 * 60 * 60 * 1000L
        }
    }

    fun createDuoWalk(
        profile: DatingProfile,
        location: String,
        dateTime: String,
        notes: String
    ) {
        val currentUserId = getEffectiveUserId()
        val walk = DuoWalkInvitation(
            id = "walk_${System.currentTimeMillis()}",
            profileId = profile.id,
            partnerName = profile.human.name,
            dogName = profile.dog.name,
            dogBreed = "${profile.dog.breed.displayName} (${profile.dog.displayAge})",
            location = location,
            dateTime = dateTime,
            notes = notes,
            status = WalkStatus.PROPOSEE,
            proposerId = currentUserId
        )

        val currentUserName = _uiState.value.userProfile.firstName.ifBlank { "Moi" }
        val activeMatchId = FirestoreDogDatingRepository.canonicalConversationId(currentUserId, profile.id)

        _uiState.update { state ->
            val existingMatch = state.matches.find { it.profile.id == profile.id || it.id == activeMatchId }
            val walkMessage = ChatMessage(
                id = "invite_${System.currentTimeMillis()}",
                sender = "ME",
                text = "Invitation de balade en duo envoyée !",
                timestamp = getCurrentTimeString(),
                walkInvite = walk
            )

            val updatedMatches = if (existingMatch != null) {
                state.matches.map {
                    if (it.id == existingMatch.id) {
                        it.copy(
                            id = activeMatchId,
                            scheduledWalk = walk,
                            messages = it.messages + walkMessage
                        )
                    } else it
                }
            } else {
                val newMatch = MatchItem(
                    id = activeMatchId,
                    profile = profile,
                    matchedDate = "À l'instant",
                    scheduledWalk = walk,
                    messages = listOf(walkMessage)
                )
                listOf(newMatch) + state.matches
            }

            state.copy(
                matches = updatedMatches,
                walkInviteTarget = null,
                activeChatMatch = updatedMatches.find { it.profile.id == profile.id || it.id == activeMatchId }
            )
        }

        // Store into Firestore
        viewModelScope.launch {
            repository?.ensureConversation(
                conversationId = activeMatchId,
                currentUserId = currentUserId,
                partnerId = profile.id,
                currentUserName = currentUserName,
                partnerName = profile.human.name,
                profileId = profile.id
            )
            repository?.sendMessage(
                conversationId = activeMatchId,
                senderId = currentUserId,
                senderName = currentUserName,
                text = "🐾 Proposition de balade en duo : $location le $dateTime",
                walkInvite = walk
            )
        }
        logSelfSurveillanceActivity("INVITATION_DUO", "Invitation balade duo à ${profile.human.name} ($location)")
    }

    fun openCreateAccountDialog() {
        if (isCurrentUserAdmin()) return
        _uiState.update { it.copy(isCreateAccountOpen = true) }
    }

    fun closeCreateAccountDialog() {
        _uiState.update { it.copy(isCreateAccountOpen = false) }
    }

    fun login(account: UserProfileData) {
        val isAdminUser = BackgroundEmailHelper.isAuthenticatedSupervisor()
        val userId = getEffectiveUserId()
        val computedAge = if (account.birthDate.isNotBlank()) calculateAge(account.birthDate) else account.calculatedAge
        if (!isAdminUser && (computedAge < 18 || !account.isAdultVerified)) {
            _uiState.update {
                it.copy(
                    isFirebaseSyncing = false,
                    loginBanErrorMessage = "Accès interdit aux mineurs : vous devez avoir au moins 18 ans et certifier votre majorité pour utiliser DogDate."
                )
            }
            return
        }
        val verifiedAt = if (account.adultVerifiedAtMillis > 0L) account.adultVerifiedAtMillis else System.currentTimeMillis()
        val completedAccount = if (isAdminUser) {
            DogDatingNotificationHelper.cancelSwipeReminder(getApplication())
            account.copy(
                id = userId,
                firstName = account.firstName.ifBlank { "Superviseur" },
                lastName = account.lastName.ifBlank { "DogDate" },
                calculatedAge = if (computedAge >= 18) computedAge else 30,
                isAdultVerified = true,
                adultVerifiedAtMillis = verifiedAt,
                isAccountCreated = true,
                isAdmin = true,
                isProAccount = false,
                hasPet = false,
                dogName = "",
                dogs = emptyList(),
                locality = account.locality.ifBlank { "France" }
            )
        } else {
            account.copy(
                id = userId,
                calculatedAge = computedAge,
                isAdultVerified = true,
                adultVerifiedAtMillis = verifiedAt,
                isAccountCreated = true,
                isAdmin = false
            )
        }

        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        _uiState.update { it.copy(isFirebaseSyncing = true, loginBanErrorMessage = null) }

        viewModelScope.launch {
            if (!isAdminUser) {
                val banStatus = repository?.checkIfBanned(
                    userId = userId,
                    email = completedAccount.email,
                    phoneNumber = completedAccount.phoneNumber
                )
                if (banStatus != null && banStatus.isBanned) {
                    cancelAllRealtimeObservers()
                    GoogleAuthHelper.signOut()
                    prefs.edit().putBoolean("is_logged_in", false).apply()
                    _uiState.update {
                        it.copy(
                            isLoggedIn = false,
                            isFirebaseSyncing = false,
                            firebaseUserId = null,
                            firebaseAuthEmail = null,
                            loginBanErrorMessage = "Accès refusé : votre compte, adresse e-mail ou numéro de téléphone est banni définitivement (${banStatus.reason}).",
                            firebaseStatusMessage = "Compte banni"
                        )
                    }
                    return@launch
                }
            }

            prefs.edit()
                .putBoolean("is_logged_in", true)
                .putString("user_id", userId)
                .putString("user_email", completedAccount.email)
                .apply()
            saveUserProfileToPrefs(prefs, completedAccount)

            val alreadySeenTutorial = prefs.getBoolean("has_seen_tutorial", false)
            val hasPersonalizedInitialUi = prefs.getBoolean("has_personalized_initial_ui", false)
            _uiState.update {
                it.copy(
                    userProfile = completedAccount,
                    isLoggedIn = true,
                    firebaseUserId = userId,
                    currentIndex = 0,
                    isFirebaseSyncing = true,
                    isFirstUsePersonalizationOpen = !isAdminUser && !hasPersonalizedInitialUi,
                    isTutorialOpen = !isAdminUser && hasPersonalizedInitialUi && !alreadySeenTutorial,
                    shouldRequestPermissionsAfterRegistration = !isAdminUser,
                    areSwipeRemindersEnabled = if (isAdminUser) false else it.areSwipeRemindersEnabled,
                    loginBanErrorMessage = null,
                    firebaseStatusMessage = if (isAdminUser) "Session Superviseur activée" else "Enregistrement direct dans Firestore..."
                )
            }

            val success = repository?.saveUserProfile(userId, completedAccount) ?: false
            _uiState.update {
                it.copy(
                    isFirebaseSyncing = false,
                    firebaseStatusMessage = if (success) "Profil directement enregistré dans Firebase" else "Synchronisation en cours"
                )
            }
            startAllRealtimeObservers()
        }
    }

    fun onPermissionsRequestedAfterRegistration() {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("has_requested_permissions_post_tutorial", true).apply()
        _uiState.update { it.copy(shouldRequestPermissionsAfterRegistration = false) }
    }

    fun setNotifyOnNewNearbyProfile(enabled: Boolean) {
        val updatedProfile = _uiState.value.userProfile.copy(notifyOnNewNearbyProfile = enabled)
        _uiState.update { it.copy(userProfile = updatedProfile) }
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        saveUserProfileToPrefs(prefs, updatedProfile)
        val userId = _uiState.value.firebaseUserId
        if (userId != null) {
            viewModelScope.launch {
                repository?.saveUserProfile(userId, updatedProfile)
            }
        }
    }

    fun logout() {
        val currentUid = getEffectiveUserId()
        viewModelScope.launch {
            withContext(NonCancellable) {
                repository?.updateUserPresence(currentUid, isOnline = false, lastActiveAtMillis = System.currentTimeMillis())
                cancelAllRealtimeObservers()
                GoogleAuthHelper.signOut()
                val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
                prefs.edit().putBoolean("is_logged_in", false).apply()
            }
            _uiState.update {
                it.copy(
                    isLoggedIn = false,
                    firebaseUserId = null,
                    firebaseAuthEmail = null,
                    firebaseStatusMessage = null
                )
            }
        }
    }

    fun deleteAccount(onComplete: () -> Unit = {}) {
        val userId = _uiState.value.firebaseUserId ?: FirebaseAuth.getInstance().currentUser?.uid ?: "user_default"
        viewModelScope.launch {
            withContext(NonCancellable) {
                cancelAllRealtimeObservers()
                repository?.deleteUserProfile(userId)
                GoogleAuthHelper.signOut()
                val context = getApplication<Application>()
                val prefs = context.getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
                prefs.edit().clear().apply()
            }

            _uiState.update {
                it.copy(
                    isLoggedIn = false,
                    firebaseUserId = null,
                    firebaseAuthEmail = null,
                    userProfile = UserProfileData(),
                    matches = emptyList(),
                    favorites = emptyList(),
                    currentIndex = 0,
                    firebaseStatusMessage = "Compte et données supprimés de Firebase."
                )
            }
            onComplete()
        }
    }

    fun createOrUpdateAccount(account: UserProfileData) {
        val isAdminUser = BackgroundEmailHelper.isAuthenticatedSupervisor()
        val userId = getEffectiveUserId()
        val computedAge = if (account.birthDate.isNotBlank()) calculateAge(account.birthDate) else account.calculatedAge
        if (!isAdminUser && (computedAge < 18 || !account.isAdultVerified)) {
            _uiState.update {
                it.copy(
                    isFirebaseSyncing = false,
                    loginBanErrorMessage = "Accès interdit aux mineurs : vous devez avoir au moins 18 ans et certifier votre majorité pour créer ou modifier un compte."
                )
            }
            return
        }
        val verifiedAt = if (account.adultVerifiedAtMillis > 0L) account.adultVerifiedAtMillis else System.currentTimeMillis()
        val completedAccount = if (isAdminUser) {
            DogDatingNotificationHelper.cancelSwipeReminder(getApplication())
            account.copy(
                id = userId,
                firstName = account.firstName.ifBlank { "Superviseur" },
                calculatedAge = if (computedAge >= 18) computedAge else 30,
                isAdultVerified = true,
                adultVerifiedAtMillis = verifiedAt,
                isAccountCreated = true,
                isAdmin = true,
                isProAccount = false,
                hasPet = false,
                dogName = "",
                dogs = emptyList()
            )
        } else {
            account.copy(
                id = userId,
                calculatedAge = computedAge,
                isAdultVerified = true,
                adultVerifiedAtMillis = verifiedAt,
                isAccountCreated = true,
                isAdmin = false
            )
        }

        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        _uiState.update { it.copy(isFirebaseSyncing = true, loginBanErrorMessage = null) }

        viewModelScope.launch {
            if (!isAdminUser) {
                val banStatus = repository?.checkIfBanned(
                    userId = userId,
                    email = completedAccount.email,
                    phoneNumber = completedAccount.phoneNumber
                )
                if (banStatus != null && banStatus.isBanned) {
                    cancelAllRealtimeObservers()
                    GoogleAuthHelper.signOut()
                    prefs.edit().putBoolean("is_logged_in", false).apply()
                    _uiState.update {
                        it.copy(
                            isLoggedIn = false,
                            isFirebaseSyncing = false,
                            isCreateAccountOpen = false,
                            firebaseUserId = null,
                            firebaseAuthEmail = null,
                            loginBanErrorMessage = "Accès refusé : votre compte, adresse e-mail ou numéro de téléphone est banni définitivement (${banStatus.reason}).",
                            firebaseStatusMessage = "Compte banni"
                        )
                    }
                    return@launch
                }
            }

            prefs.edit()
                .putBoolean("is_logged_in", true)
                .putString("user_id", userId)
                .putString("user_email", completedAccount.email)
                .apply()
            saveUserProfileToPrefs(prefs, completedAccount)

            val alreadySeenTutorial = prefs.getBoolean("has_seen_tutorial", false)
            val hasPersonalizedInitialUi = prefs.getBoolean("has_personalized_initial_ui", false)
            _uiState.update {
                it.copy(
                    userProfile = completedAccount,
                    isCreateAccountOpen = false,
                    isLoggedIn = true,
                    isFirebaseSyncing = false,
                    firebaseUserId = userId,
                    currentIndex = 0,
                    isFirstUsePersonalizationOpen = !isAdminUser && !hasPersonalizedInitialUi,
                    isTutorialOpen = !isAdminUser && hasPersonalizedInitialUi && !alreadySeenTutorial,
                    shouldRequestPermissionsAfterRegistration = !isAdminUser,
                    areSwipeRemindersEnabled = if (isAdminUser) false else it.areSwipeRemindersEnabled,
                    loginBanErrorMessage = null,
                    firebaseStatusMessage = "Compte synchronisé avec Firestore"
                )
            }
            repository?.saveUserProfile(userId, completedAccount)
            startAllRealtimeObservers()
        }
    }

    fun openEditProfile() {
        _uiState.update { it.copy(isEditProfileOpen = true) }
    }

    fun closeEditProfile() {
        _uiState.update { it.copy(isEditProfileOpen = false) }
    }

    fun updateUserProfile(updated: UserProfileData) {
        val isAdminUser = BackgroundEmailHelper.isAuthenticatedSupervisor()
        val computedAge = if (updated.birthDate.isNotBlank()) calculateAge(updated.birthDate) else updated.calculatedAge
        if (!isAdminUser && computedAge < 18) {
            android.widget.Toast.makeText(
                getApplication(),
                "Date de naissance invalide ou mineur : 18 ans minimum requis.",
                android.widget.Toast.LENGTH_LONG
            ).show()
            return
        }
        val userId = getEffectiveUserId()
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        val stableUpdated = updated.copy(
            id = userId,
            calculatedAge = if (isAdminUser && computedAge < 18) 30 else computedAge,
            isAdultVerified = isAdminUser || (computedAge >= 18 && updated.isAdultVerified),
            adultVerifiedAtMillis = if (updated.adultVerifiedAtMillis > 0L) updated.adultVerifiedAtMillis else System.currentTimeMillis()
        )
        saveUserProfileToPrefs(prefs, stableUpdated)
        _uiState.update { it.copy(userProfile = stableUpdated, firebaseUserId = userId, isEditProfileOpen = false) }
        logSelfSurveillanceActivity("MODIF_PROFIL", "Mise à jour du profil (${stableUpdated.firstName}, ${stableUpdated.locality})")
        viewModelScope.launch {
            repository?.saveUserProfile(userId, stableUpdated)
        }
    }

    fun updateLocality(newLocality: String, lat: Double? = null, lon: Double? = null) {
        val updated = _uiState.value.userProfile.copy(
            locality = newLocality,
            latitude = lat ?: _uiState.value.userProfile.latitude,
            longitude = lon ?: _uiState.value.userProfile.longitude
        )
        updateUserProfile(updated)
        restartNearbyObservation()
    }

    fun openLogoSelection() {
        _uiState.update { it.copy(isLogoSelectionOpen = true) }
    }

    fun closeLogoSelection() {
        _uiState.update { it.copy(isLogoSelectionOpen = false) }
    }

    fun selectLogo(logoId: String) {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("selected_app_logo", logoId).apply()
        val applied = LauncherIconHelper.applyLauncherIcon(getApplication(), logoId)
        _uiState.update { it.copy(selectedLogoId = logoId, isLogoSelectionOpen = false) }
        val toastText = if (applied) {
            "Logo mis à jour dans l'application et sur l'icône du téléphone !"
        } else {
            "Logo mis à jour dans l'application !"
        }
        android.widget.Toast.makeText(getApplication(), toastText, android.widget.Toast.LENGTH_SHORT).show()
    }

    fun setMenuLayoutStyle(style: com.example.ui.components.MenuLayoutStyle) {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("menu_layout_style", style.name).apply()
        _uiState.update { it.copy(menuLayoutStyle = style) }
    }

    fun setAppExperienceMode(mode: com.example.ui.components.AppExperienceMode) {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("app_experience_mode", mode.name).apply()
        _uiState.update { it.copy(appExperienceMode = mode) }
    }

    fun openWelcomeRecap() {
        _uiState.update { it.copy(isWelcomeRecapOpen = true) }
    }

    fun dismissWelcomeRecap(selectedMode: com.example.ui.components.AppExperienceMode) {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean("has_seen_welcome_recap", true)
            .putString("app_experience_mode", selectedMode.name)
            .apply()
        _uiState.update {
            it.copy(
                isWelcomeRecapOpen = false,
                appExperienceMode = selectedMode
            )
        }
    }

    fun completeFirstUsePersonalization(
        logoId: String,
        style: com.example.ui.components.MenuLayoutStyle
    ) {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean("has_personalized_initial_ui", true)
            .putString("selected_app_logo", logoId)
            .putString("menu_layout_style", style.name)
            .apply()
        LauncherIconHelper.applyLauncherIcon(getApplication(), logoId)
        val hasSeenTutorial = prefs.getBoolean("has_seen_tutorial", false)
        val shouldAskPermsNow = !isCurrentUserAdmin() &&
            hasSeenTutorial &&
            !prefs.getBoolean("has_requested_permissions_post_tutorial", false)
        _uiState.update { state ->
            state.copy(
                selectedLogoId = logoId,
                menuLayoutStyle = style,
                isFirstUsePersonalizationOpen = false,
                isTutorialOpen = state.isTutorialOpen || (!hasSeenTutorial && !isCurrentUserAdmin()),
                shouldRequestPermissionsAfterRegistration = state.shouldRequestPermissionsAfterRegistration ||
                    (shouldAskPermsNow && state.isLoggedIn && state.userProfile.isAccountCreated)
            )
        }
    }

    fun dismissFirstUsePersonalization() {
        val current = _uiState.value
        completeFirstUsePersonalization(current.selectedLogoId, current.menuLayoutStyle)
    }

    private fun getCurrentTimeString(): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.FRANCE)
        return sdf.format(Date())
    }

    // ==========================================
    // PHOTOS DU CHIEN (CAMÉRA & GALERIE)
    // ==========================================
    fun addDogPhoto(photoUri: String) {
        _uiState.update { state ->
            val currentPhotos = state.userProfile.dogPhotos
            if (!currentPhotos.contains(photoUri)) {
                val updatedPhotos = currentPhotos + photoUri
                val updatedProfile = state.userProfile.copy(dogPhotos = updatedPhotos)
                state.copy(userProfile = updatedProfile)
            } else state
        }
        val userId = getEffectiveUserId()
        viewModelScope.launch {
            repository?.saveUserProfile(userId, _uiState.value.userProfile)
        }
    }

    fun removeDogPhoto(photoUri: String) {
        _uiState.update { state ->
            val updatedPhotos = state.userProfile.dogPhotos.filter { it != photoUri }
            val updatedProfile = state.userProfile.copy(dogPhotos = updatedPhotos)
            state.copy(userProfile = updatedProfile)
        }
        val userId = getEffectiveUserId()
        viewModelScope.launch {
            repository?.saveUserProfile(userId, _uiState.value.userProfile)
        }
    }

    fun setSelfieDuoPhoto(photoUri: String?) {
        _uiState.update { state ->
            val updatedProfile = state.userProfile.copy(selfieDuoPhotoUri = photoUri)
            state.copy(userProfile = updatedProfile)
        }
        val userId = getEffectiveUserId()
        viewModelScope.launch {
            repository?.saveUserProfile(userId, _uiState.value.userProfile)
        }
    }

    fun setPersonPhoto(photoUri: String?) {
        _uiState.update { state ->
            val updatedProfile = state.userProfile.copy(personPhotoUri = photoUri)
            state.copy(userProfile = updatedProfile)
        }
        val userId = getEffectiveUserId()
        viewModelScope.launch {
            repository?.saveUserProfile(userId, _uiState.value.userProfile)
        }
    }

    fun updateUserDogs(dogs: List<DogProfile>) {
        _uiState.update { state ->
            val first = dogs.firstOrNull()
            val updatedProfile = state.userProfile.copy(
                dogs = dogs,
                dogName = first?.name ?: state.userProfile.dogName,
                dogBreed = first?.breed ?: state.userProfile.dogBreed,
                customBreedName = first?.customBreedName ?: state.userProfile.customBreedName,
                dogAgeYears = first?.ageYears ?: state.userProfile.dogAgeYears,
                dogAgeMonths = first?.ageMonths ?: state.userProfile.dogAgeMonths,
                dogGender = first?.gender ?: state.userProfile.dogGender,
                dogSize = first?.size ?: state.userProfile.dogSize,
                dogEnergy = first?.energy ?: state.userProfile.dogEnergy,
                dogPhotos = first?.photoUris ?: state.userProfile.dogPhotos
            )
            state.copy(userProfile = updatedProfile)
        }
        val userId = getEffectiveUserId()
        viewModelScope.launch {
            repository?.saveUserProfile(userId, _uiState.value.userProfile)
        }
    }
    // BADGE MAÎTRE CERTIFIÉ (SELFIE + TEXTE)
    // ==========================================
    fun openMasterCertification() {
        _uiState.update { it.copy(isMasterCertifOpen = true) }
    }

    fun closeMasterCertification() {
        _uiState.update { it.copy(isMasterCertifOpen = false) }
    }

    fun saveMasterCertification(photoUri: String, text: String) {
        _uiState.update { state ->
            val updatedUser = state.userProfile.copy(
                isCertifiedMaster = false,
                certificationStatus = "PENDING_VERIFICATION",
                certificationPhotoUri = photoUri,
                certificationText = text
            )
            state.copy(userProfile = updatedUser, isMasterCertifOpen = false)
        }
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        saveUserProfileToPrefs(prefs, _uiState.value.userProfile)
        val userId = getEffectiveUserId()
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val previewB64 = com.example.utils.BackgroundEmailHelper.encodePhotoPreviewBase64(getApplication(), photoUri)
            repository?.saveUserProfile(userId, _uiState.value.userProfile)
            repository?.saveCertificationPhotoPreview(userId, previewB64)
            repository?.updateCertification(userId, isCertified = false, status = "PENDING_VERIFICATION")
        }
    }

    // ==========================================
    // CONSOLE SUPERVISEUR / ADMIN (servicesp12345@gmail.com)
    // ==========================================
    fun openAdminDialog(tab: com.example.ui.components.AdminTab = com.example.ui.components.AdminTab.OVERVIEW) {
        _uiState.update { it.copy(isAdminDialogOpen = true, initialAdminTab = tab) }
    }

    fun closeAdminDialog() {
        _uiState.update { it.copy(isAdminDialogOpen = false) }
    }

    fun cleanupDemoProfilesAdmin() {
        if (!_uiState.value.userProfile.isAdmin || !BackgroundEmailHelper.isAuthenticatedSupervisor()) return
        val repo = repository ?: return
        viewModelScope.launch {
            repo.cleanupDemoAndTestProfiles()
            loadProfilesFromFirestore()
            android.widget.Toast.makeText(
                getApplication(),
                "Nettoyage des profils de test / démo effectué 🧹",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun approveCertification(userId: String, onResult: ((Boolean, String) -> Unit)? = null) {
        if (!isCurrentUserAdmin()) {
            onResult?.invoke(false, "Action refusée : session superviseur Gmail non vérifiée.")
            return
        }
        val previousSnapshot = AdminAccountHelper.mergeProfilesAndAdminUsers(_uiState.value.profiles, _uiState.value.adminUsers)
            .find { it.id == userId || it.human.email.equals(userId, ignoreCase = true) }
        val targetName = previousSnapshot?.human?.name ?: "Ce membre"

        _uiState.update { state ->
            val updateList = { list: List<DatingProfile> ->
                list.map { p ->
                    if (p.id == userId || p.human.email.equals(userId, ignoreCase = true)) {
                        p.copy(human = p.human.copy(isCertifiedMaster = true, certificationStatus = "CERTIFIED"))
                    } else p
                }
            }
            val isSelf = state.userProfile.id == userId ||
                state.firebaseUserId == userId ||
                (userId.contains("@") && state.userProfile.email.equals(userId, ignoreCase = true))
            val updatedUser = if (isSelf) {
                state.userProfile.copy(isCertifiedMaster = true, certificationStatus = "CERTIFIED")
            } else state.userProfile
            state.copy(
                profiles = updateList(state.profiles),
                adminUsers = updateList(state.adminUsers),
                userProfile = updatedUser
            )
        }
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        saveUserProfileToPrefs(prefs, _uiState.value.userProfile)
        val repo = repository
        if (repo == null) {
            onResult?.invoke(false, "Connexion Cloud Firestore indisponible.")
            return
        }
        viewModelScope.launch {
            val res = repo.updateCertificationAdmin(userId, isCertified = true, status = "CERTIFIED")
            res.onSuccess {
                onResult?.invoke(true, "Badge Maître Certifié 🛡️ accordé à $targetName !")
            }.onFailure { err ->
                if (previousSnapshot != null) {
                    _uiState.update { state ->
                        val revert = { list: List<DatingProfile> ->
                            list.map { p -> if (p.id == previousSnapshot.id) previousSnapshot else p }
                        }
                        state.copy(
                            profiles = revert(state.profiles),
                            adminUsers = revert(state.adminUsers)
                        )
                    }
                }
                onResult?.invoke(false, "Échec validation : ${err.localizedMessage ?: "erreur Firestore"}")
            }
        }
    }

    fun rejectCertification(userId: String, onResult: ((Boolean, String) -> Unit)? = null) {
        if (!isCurrentUserAdmin()) {
            onResult?.invoke(false, "Action refusée : session superviseur Gmail non vérifiée.")
            return
        }
        val previousSnapshot = AdminAccountHelper.mergeProfilesAndAdminUsers(_uiState.value.profiles, _uiState.value.adminUsers)
            .find { it.id == userId || it.human.email.equals(userId, ignoreCase = true) }
        val targetName = previousSnapshot?.human?.name ?: "Ce membre"

        _uiState.update { state ->
            val updateList = { list: List<DatingProfile> ->
                list.map { p ->
                    if (p.id == userId || p.human.email.equals(userId, ignoreCase = true)) {
                        p.copy(
                            human = p.human.copy(
                                isCertifiedMaster = false,
                                certificationStatus = "REJECTED",
                                certificationPhotoUri = null,
                                certificationPhotoBase64 = null,
                                certificationText = ""
                            )
                        )
                    } else p
                }
            }
            val isSelf = state.userProfile.id == userId ||
                state.firebaseUserId == userId ||
                (userId.contains("@") && state.userProfile.email.equals(userId, ignoreCase = true))
            val updatedUser = if (isSelf) {
                state.userProfile.copy(
                    isCertifiedMaster = false,
                    certificationStatus = "REJECTED",
                    certificationPhotoUri = null,
                    certificationText = ""
                )
            } else state.userProfile
            state.copy(
                profiles = updateList(state.profiles),
                adminUsers = updateList(state.adminUsers),
                userProfile = updatedUser
            )
        }
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        saveUserProfileToPrefs(prefs, _uiState.value.userProfile)
        val repo = repository
        if (repo == null) {
            onResult?.invoke(false, "Connexion Cloud Firestore indisponible.")
            return
        }
        viewModelScope.launch {
            val res = repo.updateCertificationAdmin(userId, isCertified = false, status = "REJECTED")
            res.onSuccess {
                onResult?.invoke(true, "Demande refusée pour $targetName ✕")
            }.onFailure { err ->
                if (previousSnapshot != null) {
                    _uiState.update { state ->
                        val revert = { list: List<DatingProfile> ->
                            list.map { p -> if (p.id == previousSnapshot.id) previousSnapshot else p }
                        }
                        state.copy(
                            profiles = revert(state.profiles),
                            adminUsers = revert(state.adminUsers)
                        )
                    }
                }
                onResult?.invoke(false, "Échec du refus : ${err.localizedMessage ?: "erreur Firestore"}")
            }
        }
    }

    fun sendAdminBroadcastMessage(title: String, message: String, targetUserId: String?) {
        val now = SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date())
        val targetProfile = if (!targetUserId.isNullOrBlank()) {
            (_uiState.value.profiles + _uiState.value.adminUsers).find {
                it.id == targetUserId || it.human.email.equals(targetUserId, ignoreCase = true)
            }
        } else null
        val resolvedTargetEmail = when {
            targetUserId?.contains("@") == true -> targetUserId.trim()
            !targetProfile?.human?.email.isNullOrBlank() -> targetProfile!!.human.email
            else -> null
        }
        val targetLabel = targetProfile?.human?.name ?: targetUserId ?: "Tous les utilisateurs"

        val outgoingLogMessage = ChatMessage(
            id = "admin_sent_${System.currentTimeMillis()}",
            sender = "ME",
            text = "📤 Envoyé à $targetLabel : $title\n\n$message",
            timestamp = now
        )

        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)

        // Sur l'appareil de l'administrateur, on consigne simplement l'envoi en "ME" (sans notification ni badge non lu)
        _uiState.update { state ->
            val existingAdminMatch = state.matches.find { it.id == "match_admin_official" || it.profile.id == "admin_official_support" }
            val currentMessages = existingAdminMatch?.messages ?: emptyList()
            val newMessages = currentMessages + outgoingLogMessage
            saveAdminMessages(prefs, newMessages)

            val updatedAdminMatch = MatchItem(
                id = "match_admin_official",
                profile = ADMIN_OFFICIAL_PROFILE,
                matchedDate = "Officiel",
                messages = newMessages,
                hasUnread = false
            )
            val otherMatches = state.matches.filterNot { it.id == "match_admin_official" || it.profile.id == "admin_official_support" }
            state.copy(matches = listOf(updatedAdminMatch) + otherMatches)
        }

        // Diffusion réelle vers Firestore (/admin_announcements) pour livraison sur le(s) téléphone(s) destinataire(s)
        viewModelScope.launch {
            repository?.sendAdminBroadcast(
                title = title,
                message = message,
                targetUserId = targetUserId,
                targetEmail = resolvedTargetEmail
            )
        }
    }

    fun deleteUserAdmin(userId: String) {
        _uiState.update { state ->
            state.copy(
                profiles = state.profiles.filterNot { it.id == userId },
                adminUsers = state.adminUsers.filterNot { it.id == userId }
            )
        }
        viewModelScope.launch {
            repository?.deleteUserProfile(userId)
        }
    }

    fun takeModerationAction(reportId: String, decision: String, details: String) {
        val report = _uiState.value.moderationReports.find { it.id == reportId }
        _uiState.update { state ->
            val updated = state.moderationReports.map { r ->
                if (r.id == reportId) r.copy(status = decision, actionTaken = details) else r
            }
            state.copy(moderationReports = updated)
        }

        viewModelScope.launch {
            repository?.updateModerationReport(
                reportId = reportId,
                status = decision,
                actionTaken = details,
                aiAdvice = report?.aiRecommendation
            )
            if (decision == "BANNED" && report != null) {
                val targetProfile = _uiState.value.profiles.find {
                    it.id == report.reportedUserId || it.human.id == report.reportedUserId
                }
                repository?.banUser(
                    userId = report.reportedUserId,
                    reason = details,
                    knownEmail = targetProfile?.human?.email.orEmpty(),
                    knownPhone = ""
                )
                _uiState.update { state ->
                    state.copy(
                        profiles = state.profiles.filterNot { it.id == report.reportedUserId || it.human.id == report.reportedUserId },
                        nearbyProfiles = state.nearbyProfiles.filterNot { it.id == report.reportedUserId || it.human.id == report.reportedUserId }
                    )
                }
            }
        }
    }

    fun banUserAdmin(profile: DatingProfile, reason: String) {
        val targetId = profile.id.removePrefix("human_")
        val cleanReason = reason.trim().ifBlank { "Bannissement définitif suite à signalement confirmé." }
        viewModelScope.launch {
            repository?.banUser(
                userId = targetId,
                reason = cleanReason,
                knownEmail = profile.human.email,
                knownPhone = ""
            )
            _uiState.update { state ->
                state.copy(
                    profiles = state.profiles.filterNot { it.id == targetId || it.id == profile.id },
                    nearbyProfiles = state.nearbyProfiles.filterNot { it.id == targetId || it.id == profile.id }
                )
            }
            android.widget.Toast.makeText(
                getApplication(),
                "${profile.human.name} banni définitivement (UID + Email + Tél) 🔴",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    fun reportAndMonitorUser(targetProfile: DatingProfile, reason: String, details: String) {
        val targetId = targetProfile.id.removePrefix("human_")
        val reporterName = _uiState.value.userProfile.firstName.ifBlank { "Membre DogDate" }
        val reporterEmail = _uiState.value.userProfile.email.ifBlank {
            _uiState.value.firebaseAuthEmail ?: BackgroundEmailHelper.DOGDATE_SUPPORT_EMAIL
        }
        val reporterId = getEffectiveUserId()
        val fullReason = if (details.isNotBlank()) "$reason — $details" else reason
        val now = System.currentTimeMillis()

        val report = com.example.model.ModerationReport(
            reportedUserId = targetId,
            reportedUserName = targetProfile.human.name,
            reportedDogName = targetProfile.dog.name.ifBlank { "Sans animal" },
            reporterName = reporterName,
            reason = reason,
            details = details.ifBlank { "Signalé avec placement immédiat du profil sous surveillance." },
            status = "SURVEILLANCE"
        )

        val currentStatus = latestSurveillanceMap[targetId]
        val nextCount = (currentStatus?.reportCount ?: targetProfile.human.surveillanceReportCount) + 1
        val nextSince = currentStatus?.sinceMillis?.takeIf { it > 0L }
            ?: targetProfile.human.surveillanceSinceMillis.takeIf { it > 0L }
            ?: now
        val nextUntil = SurveillanceWindowHelper.computeUntilMillis(nextSince)
        latestSurveillanceMap[targetId] = com.example.data.ProfileSurveillanceStatus(
            userId = targetId,
            isUnderSurveillance = true,
            reason = fullReason,
            sinceMillis = nextSince,
            untilMillis = nextUntil,
            reportCount = nextCount
        )

        _uiState.update { state ->
            state.copy(
                moderationReports = listOf(report) + state.moderationReports,
                profiles = state.profiles.map { applySurveillanceToProfile(it) },
                nearbyProfiles = state.nearbyProfiles.map { applySurveillanceToProfile(it) }
            )
        }

        viewModelScope.launch {
            repository?.saveModerationReport(report)
            repository?.setUserSurveillance(
                userId = targetId,
                underSurveillance = true,
                reason = fullReason,
                incrementReportCount = true
            )
            runFullSurveillanceAiAudit(targetId)
        }

        val stateNow = _uiState.value
        val currentLoc = stateNow.userProfile.locality
        val currentLat = stateNow.userLatitude ?: stateNow.userProfile.latitude.takeIf { it != 0.0 }
        val currentLon = stateNow.userLongitude ?: stateNow.userProfile.longitude.takeIf { it != 0.0 }
        BackgroundEmailHelper.sendHumanVerificationRequest(
            context = getApplication(),
            userName = reporterName,
            userEmail = reporterEmail,
            dogName = targetProfile.dog.name,
            senderUserId = reporterId,
            requestType = "SIGNALEMENT_SURVEILLANCE",
            subject = "Signalement & surveillance : ${targetProfile.human.name}",
            messageDetails = buildString {
                append("Profil signalé et placé sous surveillance (14 jours) : ${targetProfile.human.name} (ID: $targetId)\n")
                if (targetProfile.dog.name.isNotBlank()) append("Chien : ${targetProfile.dog.name}\n")
                append("Motif : $reason\n")
                if (details.isNotBlank()) append("Précisions : $details\n")
                append("Signalé par : $reporterName ($reporterEmail)")
            },
            showFeedbackToast = false,
            category = "SIGNALEMENT",
            priority = "URGENTE",
            locality = currentLoc,
            latitude = currentLat,
            longitude = currentLon
        )

        android.widget.Toast.makeText(
            getApplication(),
            "Profil de ${targetProfile.human.name} signalé, notifié et placé sous surveillance IA (14 jours).",
            android.widget.Toast.LENGTH_LONG
        ).show()
    }

    fun setProfileSurveillanceAdmin(userId: String, underSurveillance: Boolean, reason: String = "") {
        val cleanId = userId.removePrefix("human_")
        val prev = latestSurveillanceMap[cleanId]
        val nextReason = if (underSurveillance) {
            reason.trim().ifBlank { prev?.reason ?: "Placé sous surveillance par le superviseur" }
        } else ""
        val nextSince = if (underSurveillance) {
            prev?.sinceMillis?.takeIf { it > 0L } ?: System.currentTimeMillis()
        } else 0L
        val nextUntil = if (underSurveillance) SurveillanceWindowHelper.computeUntilMillis(nextSince) else 0L
        val nextCount = if (underSurveillance) maxOf(1, prev?.reportCount ?: 0) else (prev?.reportCount ?: 0)

        latestSurveillanceMap[cleanId] = com.example.data.ProfileSurveillanceStatus(
            userId = cleanId,
            isUnderSurveillance = underSurveillance,
            reason = nextReason,
            sinceMillis = nextSince,
            untilMillis = nextUntil,
            reportCount = nextCount
        )

        _uiState.update { state ->
            state.copy(
                profiles = state.profiles.map { applySurveillanceToProfile(it) },
                nearbyProfiles = state.nearbyProfiles.map { applySurveillanceToProfile(it) }
            )
        }

        viewModelScope.launch {
            repository?.setUserSurveillance(
                userId = cleanId,
                underSurveillance = underSurveillance,
                reason = nextReason,
                incrementReportCount = false
            )
            if (underSurveillance) {
                runFullSurveillanceAiAudit(cleanId)
            }
        }
    }

    fun loadSurveillanceActivityLogs(userId: String) {
        val cleanId = userId.removePrefix("human_")
        val since = latestSurveillanceMap[cleanId]?.sinceMillis ?: 0L
        viewModelScope.launch {
            val logs = repository?.getSurveillanceActivityLogs(cleanId, since) ?: emptyList()
            _uiState.update { state ->
                state.copy(surveillanceActivityLogsMap = state.surveillanceActivityLogsMap + (cleanId to logs))
            }
        }
    }

    fun runFullSurveillanceAiAudit(
        userId: String,
        onComplete: ((Result<String>) -> Unit)? = null
    ) {
        val cleanId = userId.removePrefix("human_")
        val targetProfile = _uiState.value.profiles.find {
            it.id == cleanId || it.human.id.removePrefix("human_") == cleanId
        } ?: run {
            onComplete?.invoke(Result.failure(IllegalStateException("Profil introuvable")))
            return
        }
        val status = latestSurveillanceMap[cleanId] ?: com.example.data.ProfileSurveillanceStatus(
            userId = cleanId,
            isUnderSurveillance = targetProfile.human.isUnderSurveillance,
            reason = targetProfile.human.surveillanceReason,
            sinceMillis = targetProfile.human.surveillanceSinceMillis,
            untilMillis = targetProfile.human.surveillanceUntilMillis,
            reportCount = targetProfile.human.surveillanceReportCount
        )

        viewModelScope.launch {
            _uiState.update { it.copy(auditingUserId = cleanId) }
            val activityLogs = repository?.getSurveillanceActivityLogs(cleanId, status.sinceMillis) ?: emptyList()
            _uiState.update { state ->
                state.copy(surveillanceActivityLogsMap = state.surveillanceActivityLogsMap + (cleanId to activityLogs))
            }
            val relatedReports = _uiState.value.moderationReports.filter {
                it.reportedUserId == cleanId || it.reportedUserName.equals(targetProfile.human.name, ignoreCase = true)
            }
            val auditResult = geminiService.auditMonitoredAccount14Days(
                profile = targetProfile,
                status = status,
                activityLogs = activityLogs,
                reports = relatedReports
            )
            auditResult.onSuccess { res ->
                val formatted = buildString {
                    append("${res.summary}\n")
                    if (res.behavioralFindings.isNotBlank()) {
                        append("• Actions 14j : ${res.behavioralFindings}\n")
                    }
                    append("⚖️ Décision IA recommandée : ${res.recommendedAction}")
                }.trim()
                val auditTime = System.currentTimeMillis()
                repository?.saveSurveillanceAiAudit(cleanId, res.riskLevel, formatted)
                latestSurveillanceMap[cleanId] = status.copy(
                    aiAuditSummary = formatted,
                    aiAuditRiskLevel = res.riskLevel,
                    aiAuditAtMillis = auditTime
                )
                _uiState.update { state ->
                    state.copy(
                        auditingUserId = null,
                        profiles = state.profiles.map { applySurveillanceToProfile(it) },
                        nearbyProfiles = state.nearbyProfiles.map { applySurveillanceToProfile(it) }
                    )
                }
                onComplete?.invoke(Result.success(formatted))
            }.onFailure { err ->
                _uiState.update { it.copy(auditingUserId = null) }
                onComplete?.invoke(Result.failure(err))
            }
        }
    }

    fun requestAiModerationAdvice(report: com.example.model.ModerationReport, onAdviceReady: (String) -> Unit) {
        viewModelScope.launch {
            val adviceResult = geminiService.analyzeModerationReport(
                reportedUser = report.reportedUserName,
                dogName = report.reportedDogName,
                reason = report.reason,
                details = report.details
            )
            val advice = adviceResult.getOrElse {
                "🔍 Analyse DogDate : Examiner les antécédents de l'utilisateur.\n⚖️ Décision recommandée : Avertissement officiel ou RAS si malentendu."
            }
            _uiState.update { state ->
                val updated = state.moderationReports.map { r ->
                    if (r.id == report.id) r.copy(aiRecommendation = advice) else r
                }
                state.copy(moderationReports = updated)
            }
            repository?.updateModerationReport(
                reportId = report.id,
                status = report.status,
                actionTaken = report.actionTaken ?: "",
                aiAdvice = advice
            )
            onAdviceReady(advice)
        }
    }

    fun schedulePostWalkReview(partnerName: String, dogName: String, walkId: String, spotName: String, targetMillis: Long) {
        DogDatingNotificationHelper.schedulePostWalkReviewReminder(
            context = getApplication(),
            walkId = walkId,
            partnerName = partnerName,
            dogName = dogName,
            spotName = spotName,
            triggerAtMillis = targetMillis
        )
    }

    fun checkExistingGoogleAccount(email: String): UserProfileData? {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        val savedEmail = prefs.getString("prof_email", "") ?: ""
        val savedFirst = prefs.getString("prof_first_name", "") ?: ""
        if (savedEmail.equals(email, ignoreCase = true) && savedFirst.isNotBlank()) {
            val loaded = loadUserProfileFromPrefs(prefs)
            if (loaded != null && loaded.firstName.isNotBlank()) {
                val isAdmin = BackgroundEmailHelper.isAuthenticatedSupervisor() &&
                    email.equals(BackgroundEmailHelper.ADMIN_GMAIL_ACCOUNT, ignoreCase = true)
                return loaded.copy(
                    email = email,
                    isAdmin = isAdmin,
                    isProAccount = if (isAdmin) false else loaded.isProAccount,
                    hasPet = if (isAdmin) false else loaded.hasPet,
                    dogName = if (isAdmin) "" else loaded.dogName,
                    dogs = if (isAdmin) emptyList() else loaded.dogs
                )
            }
        }
        if (BackgroundEmailHelper.isAuthenticatedSupervisor() &&
            email.equals(BackgroundEmailHelper.ADMIN_GMAIL_ACCOUNT, ignoreCase = true)
        ) {
            val loaded = loadUserProfileFromPrefs(prefs)
            if (loaded != null && loaded.firstName.isNotBlank()) {
                return loaded.copy(
                    email = email,
                    isAdmin = true,
                    isProAccount = false,
                    hasPet = false,
                    dogName = "",
                    dogs = emptyList()
                )
            }
            return UserProfileData(
                email = email,
                firstName = "Superviseur",
                lastName = "DogDate",
                dogName = "",
                hasPet = false,
                isProAccount = false,
                locality = "France",
                isAdmin = true,
                isAccountCreated = true
            )
        }
        return null
    }

    // ==========================================
    // FAVORIS & ENVOI ALÉATOIRE SANS STRESS
    // ==========================================
    fun openFavoriteDialog(profile: DatingProfile) {
        _uiState.update { it.copy(favoriteDialogTarget = profile) }
    }

    fun closeFavoriteDialog() {
        _uiState.update { it.copy(favoriteDialogTarget = null) }
    }

    fun addFavorite(item: FavoriteProfileItem) {
        _uiState.update { state ->
            val updatedFavorites = state.favorites.filter { it.profile.id != item.profile.id } + item
            // Marque le profil comme favorited dans la liste
            val updatedProfiles = state.profiles.map {
                if (it.id == item.profile.id) it.copy(isFavorited = true) else it
            }
            state.copy(
                favorites = updatedFavorites,
                profiles = updatedProfiles,
                favoriteDialogTarget = null
            )
        }

        // Cycle secret anti-stress :
        // 1. Envoi en coulisses à l'insu de l'expéditeur (AUCUN avertissement d'envoi)
        // 2. L'expéditeur est prévenu UNIQUEMENT à la réponse du destinataire
        scheduleSecretFavoriteResponse(item)
    }

    private fun scheduleSecretFavoriteResponse(item: FavoriteProfileItem) {
        viewModelScope.launch {
            // Délai secret (30s) pour permettre d'expérimenter la réponse dans l'application
            delay(30_000)
            val currentFav = _uiState.value.favorites.find { it.id == item.id }
            if (currentFav != null && !currentFav.hasReplied) {
                deliverPartnerReplyForFavorite(currentFav)
            }
        }
    }

    fun removeFavorite(item: FavoriteProfileItem) {
        _uiState.update { state ->
            val updatedFavorites = state.favorites.filter { it.id != item.id }
            val updatedProfiles = state.profiles.map {
                if (it.id == item.profile.id) it.copy(isFavorited = false) else it
            }
            state.copy(favorites = updatedFavorites, profiles = updatedProfiles)
        }
    }

    /**
     * Envoie immédiatement le message du favori ou déclenche la réponse du destinataire
     */
    fun triggerInstantSendFavorite(item: FavoriteProfileItem) {
        val existingMatch = _uiState.value.matches.find { it.profile.id == item.profile.id }
        if (item.hasReplied && existingMatch != null) {
            // Ouvre directement le chat si la réponse est déjà reçue
            openChat(existingMatch)
        } else {
            // Déclenche la réponse du destinataire (aucun avertissement sur l'envoi, notification seulement sur la réponse)
            deliverPartnerReplyForFavorite(item)
        }
    }

    private fun deliverPartnerReplyForFavorite(item: FavoriteProfileItem) {
        val partnerReplies = listOf(
            "Coucou ! ${item.profile.dog.name} a tellement hâte de faire la connaissance de ton chien ! On va souvent courir au parc près de chez nous 🐾",
            "Hello ! Avec grand plaisir pour une balade canine ensemble ! ${item.profile.dog.name} est super sociable et adore les copains de jeu.",
            "Salut ! Super idée, on est ravis que tu nous aies écrit ! Quel jour serais-tu dispo pour une première rencontre dans un parc du secteur ?",
            "Bonjour ! C'est un grand oui ! ${item.profile.dog.name} cherchait justement un compagnon de balade pour ce week-end 🐕"
        )
        val replyText = partnerReplies.random()
        val matchId = "match_${item.profile.id}"
        val currentTime = getCurrentTimeString()

        val questionMsg = ChatMessage(
            id = "msg_q_${System.currentTimeMillis()}",
            sender = "ME",
            text = item.secretQuestion,
            timestamp = currentTime
        )
        val replyMsg = ChatMessage(
            id = "msg_r_${System.currentTimeMillis() + 10}",
            sender = "partner_${item.profile.id}",
            text = replyText,
            timestamp = currentTime
        )

        _uiState.update { state ->
            val updatedFavorites = state.favorites.map { fav ->
                if (fav.id == item.id) {
                    fav.copy(
                        isSent = true,
                        hasReplied = true,
                        replyText = replyText,
                        repliedAtMillis = System.currentTimeMillis()
                    )
                } else fav
            }

            val existingMatch = state.matches.find { it.profile.id == item.profile.id }
            val updatedMatch = if (existingMatch != null) {
                existingMatch.copy(
                    hasUnread = true,
                    messages = existingMatch.messages + listOf(questionMsg, replyMsg)
                )
            } else {
                MatchItem(
                    id = matchId,
                    profile = item.profile,
                    matchedDate = "À l'instant 🐾",
                    hasUnread = true,
                    messages = listOf(questionMsg, replyMsg)
                )
            }

            val updatedMatches = if (existingMatch != null) {
                state.matches.map { if (it.id == existingMatch.id) updatedMatch else it }
            } else {
                listOf(updatedMatch) + state.matches
            }

            state.copy(
                favorites = updatedFavorites,
                matches = updatedMatches
            )
        }

        // L'expéditeur est prévenu UNIQUEMENT à la réponse du destinataire !
        DogDatingNotificationHelper.showPendingMessageNotification(
            context = getApplication(),
            partnerName = item.profile.human.name,
            dogName = item.profile.dog.name,
            messageText = replyText,
            matchId = matchId
        )
    }

    // ==========================================
    // COMPTE-RENDU DE BALADE & PHOTO SOUVENIR
    // ==========================================
    fun openWalkReviewDialog(walk: DuoWalkInvitation) {
        _uiState.update { it.copy(walkReviewTarget = walk) }
    }

    fun closeWalkReviewDialog() {
        _uiState.update { it.copy(walkReviewTarget = null) }
    }

    fun saveWalkReview(walkId: String, report: WalkReviewReport, souvenirPhotoUri: String?) {
        _uiState.update { state ->
            val targetMatch = state.matches.firstOrNull { it.scheduledWalk?.id == walkId }
            val updatedMatches = state.matches.map { match ->
                if (match.scheduledWalk?.id == walkId) {
                    val updatedWalk = match.scheduledWalk.copy(
                        status = WalkStatus.TERMINEE,
                        reviewReport = report,
                        souvenirPhotoUri = souvenirPhotoUri ?: match.scheduledWalk.souvenirPhotoUri
                    )
                    val updatedPartner = match.profile.human.copy(
                        trustRating = ((match.profile.human.trustRating * match.profile.human.reviewCount + report.stars) / (match.profile.human.reviewCount + 1)),
                        reviewCount = match.profile.human.reviewCount + 1
                    )
                    match.copy(
                        scheduledWalk = updatedWalk,
                        profile = match.profile.copy(human = updatedPartner)
                    )
                } else match
            }

            // Ajout automatique au Journal de Bord avec avis séparés (animaux vs humain)
            val newLogEntry = targetMatch?.let { m ->
                val walk = m.scheduledWalk
                WalkLogEntry(
                    id = "log_${System.currentTimeMillis()}",
                    partnerId = m.profile.id,
                    partnerHumanName = m.profile.human.name,
                    partnerDogName = m.profile.dog.name,
                    partnerDogBreed = m.profile.dog.displayBreed,
                    dateDisplay = walk?.dateTime ?: "Récemment",
                    spotName = walk?.location ?: "Parc à proximité",
                    durationMinutes = 45,
                    distanceKm = 3.2,
                    photoSouvenirUri = souvenirPhotoUri ?: walk?.souvenirPhotoUri,
                    starsRating = report.stars,
                    dogCompatibilityStars = report.dogCompatibilityStars,
                    dogMoodTag = report.dogMoodTag,
                    humanExperienceStars = report.humanExperienceStars,
                    humanTags = report.humanTags,
                    feedbackNote = report.userNote.ifBlank { report.aiSummary },
                    dogBehaviorSummary = report.dogBehaviorQcm,
                    wouldWalkAgain = report.wouldWalkAgainQcm.contains("Oui", ignoreCase = true)
                )
            }
            val updatedLogbook = if (newLogEntry != null) listOf(newLogEntry) + state.walkLogbook else state.walkLogbook
            val updatedStamps = state.parkStamps.toMutableMap().apply {
                this["SHARED_WALKS"] = (this["SHARED_WALKS"] ?: 0) + 1
            }
            saveParkStampsToPrefs(updatedStamps)

            state.copy(
                matches = updatedMatches,
                walkLogbook = updatedLogbook,
                walkReviewTarget = null,
                parkStamps = updatedStamps
            )
        }
    }

    fun addWalkLogEntry(entry: WalkLogEntry) {
        _uiState.update { state ->
            state.copy(walkLogbook = listOf(entry) + state.walkLogbook)
        }
    }

    fun updateWalkLogRating(logId: String, stars: Int, note: String) {
        _uiState.update { state ->
            val updated = state.walkLogbook.map { log ->
                if (log.id == logId) {
                    log.copy(starsRating = stars, feedbackNote = note)
                } else log
            }
            state.copy(walkLogbook = updated)
        }
    }

    fun deleteWalkLogEntry(logId: String) {
        _uiState.update { state ->
            state.copy(walkLogbook = state.walkLogbook.filterNot { it.id == logId })
        }
    }

    fun updateDogHealthRecord(record: DogHealthRecord) {
        _uiState.update { state ->
            val updatedUser = state.userProfile.copy(
                isDogVaccinated = record.isVaccinated,
                dogIcadNumber = record.icadNumber,
                dogWeightKg = record.weightKg,
                dogHealthRecord = record
            )
            state.copy(userProfile = updatedUser)
        }
    }

    fun updateSocialNetworks(
        instagram: String,
        tiktok: String,
        facebook: String,
        petInstagram: String
    ) {
        _uiState.update { state ->
            val updatedUser = state.userProfile.copy(
                instagram = instagram.trim(),
                tiktok = tiktok.trim(),
                facebook = facebook.trim(),
                petInstagram = petInstagram.trim()
            )
            state.copy(userProfile = updatedUser)
        }
        val userId = getEffectiveUserId()
        viewModelScope.launch {
            repository?.saveUserProfile(userId, _uiState.value.userProfile)
        }
    }

    fun publishSittingHelpRequest(
        helpType: DogHelpType,
        sector: String,
        dateDisplay: String,
        message: String
    ) {
        val user = _uiState.value.userProfile
        val effectiveUid = getEffectiveUserId()
        val effectiveAuthor = user.firstName.ifBlank { "Maître DogDate" }
        val effectiveDogName = if (helpType == DogHelpType.PROPOSITION_AIDE && !user.hasPet) {
            "Garde bienveillante proposée"
        } else {
            user.dogName.ifBlank { "Mon chien" }
        }
        val effectiveDogBreed = if (helpType == DogHelpType.PROPOSITION_AIDE && !user.hasPet) {
            "Membre sans chien"
        } else {
            user.dogBreed.displayName
        }

        val newReq = DogSittingHelpRequest(
            authorId = effectiveUid,
            authorName = effectiveAuthor,
            authorPhone = user.phoneNumber,
            dogName = effectiveDogName,
            dogBreed = effectiveDogBreed,
            helpType = helpType,
            sector = sector,
            dateDisplay = dateDisplay,
            message = message
        )
        _uiState.update { state ->
            state.copy(dogSittingRequests = listOf(newReq) + state.dogSittingRequests)
        }

        if (helpType in setOf(
                DogHelpType.GARDE_SOIREE,
                DogHelpType.GARDE_JOURNEE,
                DogHelpType.WEEKEND_VACANCES,
                DogHelpType.PROPOSITION_AIDE
            )
        ) {
            val coWalkMirror = NeighborhoodCoWalkRequest(
                id = newReq.id,
                requesterId = effectiveUid,
                requesterName = effectiveAuthor,
                reasonBadge = "${helpType.emoji} ${helpType.label}",
                dogName = effectiveDogName,
                dogBreed = effectiveDogBreed,
                dogSize = if (user.hasPet) user.dogSize.label else "Tous gabarits",
                sector = sector,
                scheduleText = dateDisplay,
                notes = message
            )
            _uiState.update { state ->
                state.copy(coWalkRequests = listOf(coWalkMirror) + state.coWalkRequests)
            }
            viewModelScope.launch {
                repository?.saveNeighborhoodCoWalk(coWalkMirror)
            }
        }
    }

    fun contactSittingHelpAuthor(request: DogSittingHelpRequest) {
        val myUid = getEffectiveUserId()
        val myName = _uiState.value.userProfile.firstName.ifBlank { "Moi" }
        val partnerId = request.authorId.ifBlank { return }
        if (partnerId == myUid) return

        val convId = FirestoreDogDatingRepository.canonicalConversationId(myUid, partnerId)
        val existingMatch = _uiState.value.matches.find {
            it.id == convId || it.profile.id == partnerId
        }
        val partnerProfile = existingMatch?.profile
            ?: _uiState.value.profiles.find { it.id == partnerId }
            ?: DatingProfile(
                id = partnerId,
                human = HumanProfile(
                    id = "human_$partnerId",
                    name = request.authorName.ifBlank { "Maître DogDate" },
                    age = 30,
                    profession = "Voisin DogDate 🤝",
                    city = request.sector,
                    distanceKm = 1.5,
                    bio = request.message,
                    favoriteSpots = listOf(request.sector),
                    walkHabits = request.dateDisplay
                ),
                dog = DogProfile(
                    name = request.dogName.ifBlank { "Toutou" },
                    breed = DogBreed.GOLDEN_RETRIEVER,
                    ageYears = 3,
                    size = DogSize.MOYEN,
                    energy = DogEnergy.EQUILIBRE
                ),
                compatibilityPercentage = 92
            )

        val matchToOpen = existingMatch ?: MatchItem(
            id = convId,
            profile = partnerProfile,
            matchedDate = "${request.helpType.emoji} ${request.helpType.label}",
            hasUnread = false,
            messages = listOf(
                ChatMessage(
                    id = "sitting_intro_${request.id}",
                    sender = "THEM",
                    text = "${request.helpType.emoji} ${request.helpType.label} (${request.dateDisplay} • ${request.sector}) : « ${request.message} »",
                    timestamp = getCurrentTimeString()
                )
            )
        )

        if (existingMatch == null) {
            _uiState.update { state ->
                state.copy(matches = listOf(matchToOpen) + state.matches)
            }
        }

        viewModelScope.launch {
            repository?.ensureConversation(
                conversationId = convId,
                currentUserId = myUid,
                partnerId = partnerId,
                currentUserName = myName,
                partnerName = request.authorName.ifBlank { "Voisin DogDate" },
                profileId = partnerId
            )
        }
        openChat(matchToOpen)
    }

    fun markSittingHelpFulfilled(requestId: String) {
        val rawId = requestId.removePrefix("cowalk_")
        val candidateIds = setOf(requestId, rawId, "cowalk_$rawId")
        val uid = getEffectiveUserId()
        val helperName = _uiState.value.userProfile.firstName.ifBlank { "Membre DogDate" }
        _uiState.update { state ->
            val updatedSitting = state.dogSittingRequests.map { req ->
                if (req.id in candidateIds) req.copy(isFulfilled = true) else req
            }
            val updatedCoWalks = state.coWalkRequests.map { cw ->
                if (cw.id in candidateIds) cw.copy(isMatched = true, helperId = uid, helperName = helperName) else cw
            }
            state.copy(
                dogSittingRequests = updatedSitting,
                coWalkRequests = updatedCoWalks
            )
        }
        viewModelScope.launch {
            repository?.markNeighborhoodCoWalkFulfilled(rawId, uid, helperName)
        }
    }

    fun deleteSittingHelpRequest(requestId: String) {
        val rawId = requestId.removePrefix("cowalk_")
        val candidateIds = setOf(requestId, rawId, "cowalk_$rawId")
        _uiState.update { state ->
            state.copy(
                dogSittingRequests = state.dogSittingRequests.filterNot { it.id in candidateIds },
                coWalkRequests = state.coWalkRequests.filterNot { it.id in candidateIds }
            )
        }
        viewModelScope.launch {
            repository?.deleteNeighborhoodCoWalk(rawId)
        }
    }

    fun setProAccountStatus(isPro: Boolean, businessName: String = _uiState.value.userProfile.proBusinessName) {
        if (isCurrentUserAdmin()) return
        val updated = _uiState.value.userProfile.copy(
            isProAccount = isPro,
            proBusinessName = businessName.trim()
        )
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        saveUserProfileToPrefs(prefs, updated)
        _uiState.update { it.copy(userProfile = updated) }
        val userId = getEffectiveUserId()
        viewModelScope.launch {
            repository?.updateProAccountStatus(userId, isPro, businessName)
        }
    }

    fun toggleUserProStatusAdmin(
        userId: String,
        isPro: Boolean,
        onResult: ((Boolean, String) -> Unit)? = null
    ) {
        val currentTarget = AdminAccountHelper.mergeProfilesAndAdminUsers(_uiState.value.profiles, _uiState.value.adminUsers)
            .find { it.id == userId }
        val currentPreset = currentTarget?.human?.let { AdminAccountHelper.resolvePlanPreset(it) }
        val nextPreset = when {
            isPro && currentPreset == AdminUserPlanPreset.PREMIUM -> AdminUserPlanPreset.PRO_PREMIUM
            isPro && currentPreset == AdminUserPlanPreset.PRO_PLUS -> AdminUserPlanPreset.PRO_PLUS
            isPro && currentPreset == AdminUserPlanPreset.PRO_PREMIUM -> AdminUserPlanPreset.PRO_PREMIUM
            isPro -> AdminUserPlanPreset.PRO
            !isPro && (currentTarget?.human?.isPremium == true) -> AdminUserPlanPreset.PREMIUM
            else -> AdminUserPlanPreset.STANDARD
        }
        setUserPlanPresetAdmin(userId, nextPreset, onResult)
    }

    fun publishPetSittingOffer(
        serviceType: PetSittingServiceType,
        title: String,
        businessName: String,
        sector: String,
        priceDisplay: String,
        availabilityDisplay: String,
        acceptedDogSizes: List<String>,
        description: String,
        priceWalk30Min: String = "",
        priceHomeVisit: String = "",
        priceHomeSitting: String = "",
        availableTimeSlots: List<String> = emptyList()
    ) {
        val user = _uiState.value.userProfile
        // Seul un Compte Pro est autorisé à publier une proposition de pet-sitting
        if (!user.isProAccount) return

        val myUid = getEffectiveUserId()
        val myActiveOffers = _uiState.value.petSittingOffers.count { it.providerId == myUid && it.isActive }
        if (!isCurrentUserAdmin() && !user.isProSubscribed && myActiveOffers >= FREE_PRO_MAX_ACTIVE_OFFERS) {
            _uiState.update {
                it.copy(
                    isSubscriptionDialogOpen = true,
                    subscriptionDialogInitialTab = 1,
                    subscriptionStatusNotice = "Votre compte Pro gratuit inclut $FREE_PRO_MAX_ACTIVE_OFFERS offre active. Passez à DogDate Pro Payant pour publier en illimité et apparaître en tête des résultats !"
                )
            }
            return
        }

        val effectiveBusiness = businessName.trim().ifBlank {
            user.proBusinessName.ifBlank { "${user.firstName.ifBlank { "Pro" }} Pet-Sitting" }
        }
        if (businessName.isNotBlank() && businessName.trim() != user.proBusinessName) {
            setProAccountStatus(true, businessName.trim())
        }

        val offer = PetSittingOffer(
            providerId = myUid,
            providerName = user.firstName.ifBlank { "Maître Pro" },
            providerEmail = user.email.ifBlank { _uiState.value.firebaseAuthEmail ?: "" },
            providerPhone = user.phoneNumber,
            businessName = effectiveBusiness,
            isCertifiedPro = user.isCertifiedMaster,
            serviceType = serviceType,
            title = title.trim(),
            description = description.trim(),
            sector = sector,
            priceDisplay = priceDisplay.trim(),
            availabilityDisplay = availabilityDisplay.trim(),
            acceptedDogSizes = acceptedDogSizes.ifEmpty { listOf("Petit", "Moyen", "Grand") },
            priceWalk30Min = priceWalk30Min.trim(),
            priceHomeVisit = priceHomeVisit.trim(),
            priceHomeSitting = priceHomeSitting.trim(),
            availableTimeSlots = availableTimeSlots,
            isActive = true,
            isPriorityPro = user.isProSubscribed,
            createdAt = System.currentTimeMillis()
        )

        _uiState.update { state ->
            state.copy(petSittingOffers = listOf(offer) + state.petSittingOffers)
        }

        viewModelScope.launch {
            repository?.savePetSittingOffer(offer)
        }
    }

    fun togglePetSittingOfferActive(offerId: String, isActive: Boolean) {
        val myUid = getEffectiveUserId()
        val target = _uiState.value.petSittingOffers.find { it.id == offerId } ?: return
        if (target.providerId != myUid && !isCurrentUserAdmin()) return

        _uiState.update { state ->
            state.copy(
                petSittingOffers = state.petSittingOffers.map {
                    if (it.id == offerId) it.copy(isActive = isActive) else it
                }
            )
        }
        viewModelScope.launch {
            repository?.togglePetSittingOfferActive(offerId, isActive)
        }
    }

    fun deletePetSittingOffer(offerId: String) {
        val myUid = getEffectiveUserId()
        val target = _uiState.value.petSittingOffers.find { it.id == offerId } ?: return
        if (target.providerId != myUid && !isCurrentUserAdmin()) return

        _uiState.update { state ->
            state.copy(petSittingOffers = state.petSittingOffers.filterNot { it.id == offerId })
        }
        viewModelScope.launch {
            repository?.deletePetSittingOffer(offerId)
        }
    }

    fun contactPetSitter(offer: PetSittingOffer) {
        val myUid = getEffectiveUserId()
        val myName = _uiState.value.userProfile.firstName.ifBlank { "Moi" }
        val partnerId = offer.providerId.ifBlank { return }
        if (partnerId == myUid) return

        val convId = FirestoreDogDatingRepository.canonicalConversationId(myUid, partnerId)
        val existingMatch = _uiState.value.matches.find {
            it.id == convId || it.profile.id == partnerId
        }
        val partnerProfile = existingMatch?.profile
            ?: _uiState.value.profiles.find { it.id == partnerId }
            ?: DatingProfile(
                id = partnerId,
                human = HumanProfile(
                    id = "human_$partnerId",
                    name = offer.businessName.ifBlank { offer.providerName },
                    age = 30,
                    profession = "Pet-Sitter Pro 💼",
                    city = offer.sector,
                    distanceKm = 1.5,
                    bio = offer.description,
                    favoriteSpots = listOf(offer.sector),
                    walkHabits = offer.availabilityDisplay,
                    isCertifiedMaster = offer.isCertifiedPro,
                    isProAccount = true,
                    proBusinessName = offer.businessName
                ),
                dog = DogProfile(
                    name = "Pet-Sitting Pro",
                    breed = DogBreed.GOLDEN_RETRIEVER,
                    ageYears = 3,
                    size = DogSize.MOYEN,
                    energy = DogEnergy.EQUILIBRE
                ),
                compatibilityPercentage = 95
            )

        val matchToOpen = existingMatch ?: MatchItem(
            id = convId,
            profile = partnerProfile,
            matchedDate = "Pet-Sitting Pro 💼",
            hasUnread = false,
            messages = listOf(
                ChatMessage(
                    id = "petsit_intro_${offer.id}",
                    sender = "THEM",
                    text = "💼 Offre « ${offer.title} » (${offer.serviceType.label} • ${offer.priceDisplay}). Posez vos questions pour votre toutou !",
                    timestamp = getCurrentTimeString()
                )
            )
        )

        if (existingMatch == null) {
            _uiState.update { state ->
                state.copy(matches = listOf(matchToOpen) + state.matches)
            }
        }

        viewModelScope.launch {
            repository?.ensureConversation(
                conversationId = convId,
                currentUserId = myUid,
                partnerId = partnerId,
                currentUserName = myName,
                partnerName = offer.businessName.ifBlank { offer.providerName },
                profileId = partnerId
            )
        }
        openChat(matchToOpen)
    }

    /**
     * Remise à zéro de la base de données Firestore et des données locales de l'application
     */
    fun resetAllDatabaseData(onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val success = repository?.resetAllDatabaseData() ?: true
            _uiState.update { state ->
                state.copy(
                    matches = emptyList(),
                    favorites = emptyList(),
                    collectiveWalks = DogDatingData.INITIAL_COLLECTIVE_WALKS,
                    dangerAlerts = DogDatingData.INITIAL_DANGER_ALERTS,
                    lostDogAlerts = DogDatingData.INITIAL_LOST_DOG_ALERTS,
                    walkLogbook = emptyList(),
                    userProfile = UserProfileData(),
                    isLoggedIn = false,
                    firebaseUserId = null,
                    currentIndex = 0
                )
            }
            onComplete(success)
        }
    }

    fun saveWalkSouvenirPhoto(walkId: String, photoUri: String) {
        _uiState.update { state ->
            val updatedMatches = state.matches.map { match ->
                if (match.scheduledWalk?.id == walkId) {
                    match.copy(scheduledWalk = match.scheduledWalk.copy(souvenirPhotoUri = photoUri))
                } else match
            }
            state.copy(matches = updatedMatches)
        }
    }

    fun toggleDailySwipeReminders(enabled: Boolean) {
        val effectiveEnabled = if (isCurrentUserAdmin()) false else enabled
        _uiState.update { it.copy(areSwipeRemindersEnabled = effectiveEnabled) }
        if (effectiveEnabled) {
            DogDatingNotificationHelper.scheduleDailySwipeReminder(getApplication())
        } else {
            DogDatingNotificationHelper.cancelSwipeReminder(getApplication())
        }
    }

    fun toggleMessageAlerts(enabled: Boolean) {
        _uiState.update { it.copy(areMessageAlertsEnabled = enabled) }
    }

    fun openTutorial() {
        _uiState.update { it.copy(isTutorialOpen = true) }
    }

    fun closeTutorial() {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("has_seen_tutorial", true).apply()
        val shouldAskPermsNow = !isCurrentUserAdmin() &&
            !prefs.getBoolean("has_requested_permissions_post_tutorial", false)
        _uiState.update { state ->
            state.copy(
                isTutorialOpen = false,
                shouldRequestPermissionsAfterRegistration = state.shouldRequestPermissionsAfterRegistration ||
                    (shouldAskPermsNow && state.isLoggedIn && state.userProfile.isAccountCreated)
            )
        }
    }

    fun openDogReadinessQuiz() {
        _uiState.update { it.copy(isDogReadinessQuizOpen = true) }
    }

    fun closeDogReadinessQuiz() {
        _uiState.update { it.copy(isDogReadinessQuizOpen = false) }
    }

    fun updateLocationPermission(granted: Boolean) {
        _uiState.update { it.copy(isLocationPermissionGranted = granted) }
    }

    /**
     * Met à jour la position GPS réelle de l'utilisateur et recalcule les distances
     * de tous les profils avec Google Play Location Services
     */
    fun updateUserLocation(latitude: Double, longitude: Double) {
        _uiState.update { state ->
            val updatedProfiles = applyUserGpsDistances(state.profiles, latitude, longitude)
            val nextFiltered = DiscoveryFilterHelper.filterProfiles(
                profiles = updatedProfiles,
                criteria = state.filterCriteria,
                userPreferences = state.userProfile,
                currentUserId = state.firebaseUserId,
                isIgnoredOrAdmin = ::isIgnoredOrAdminProfile
            ).profiles
            state.copy(
                userLatitude = latitude,
                userLongitude = longitude,
                isLocationPermissionGranted = true,
                profiles = updatedProfiles,
                userProfile = state.userProfile.copy(latitude = latitude, longitude = longitude),
                currentIndex = DiscoveryFilterHelper.clampDeckIndex(state.currentIndex, nextFiltered.size)
            )
        }
        restartNearbyObservation()
    }

    /**
     * Écoute en temps réel les interactions de swipe reçues pour l'utilisateur dans Firestore
     * et envoie une notification immédiate
     */
    fun startListeningToIncomingSwipes(userId: String) {
        incomingSwipesJob?.cancel()
        val repo = repository ?: return
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)

        incomingSwipesJob = viewModelScope.launch {
            repo.observeIncomingSwipes(userId).collect { swipes ->
                val ownIds = getAllOwnUserIds() + userId
                val likedMeIds = swipes
                    .filter { (fromUser, type) -> fromUser !in ownIds && type == "LIKE" }
                    .map { it.first }
                    .distinct()
                _uiState.update { it.copy(incomingLikeUserIds = likedMeIds) }

                var addedAny = false
                for ((fromUser, type) in swipes) {
                    if (fromUser in ownIds) continue // Jamais d'auto-notification
                    val swipeKey = "${fromUser}_${userId}_$type"
                    if (!notifiedSwipeIds.contains(swipeKey)) {
                        notifiedSwipeIds.add(swipeKey)
                        addedAny = true
                        if (type == "LIKE" && _uiState.value.areMessageAlertsEnabled) {
                            val swiperProfile = _uiState.value.profiles.find { it.id == fromUser }
                            val swiperName = swiperProfile?.human?.name ?: "Un maître"
                            val dogName = swiperProfile?.dog?.name ?: "son toutou"
                            DogDatingNotificationHelper.showIncomingSwipeNotification(
                                context = getApplication(),
                                swiperName = swiperName,
                                dogName = dogName
                            )
                        }
                    }
                }
                if (addedAny) {
                    prefs.edit().putStringSet("notified_swipe_ids", notifiedSwipeIds.toSet()).apply()
                }
            }
        }
    }

    // ==========================================
    // MODE SOMBRE & ASSISTANCE IA EN DIRECT
    // ==========================================
    fun toggleDarkMode() {
        _uiState.update { it.copy(isDarkMode = !(it.isDarkMode ?: false)) }
    }

    fun setDarkMode(enabled: Boolean) {
        _uiState.update { it.copy(isDarkMode = enabled) }
    }

    fun setWallpaperStyle(style: com.example.ui.components.AppWallpaperStyle) {
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("wallpaper_style", style.name).apply()
        _uiState.update { it.copy(wallpaperStyle = style) }
    }

    fun updateOwnPresence(isOnline: Boolean) {
        if (!_uiState.value.isLoggedIn) return
        val uid = getEffectiveUserId()
        viewModelScope.launch {
            repository?.updateUserPresence(
                userId = uid,
                isOnline = isOnline,
                lastActiveAtMillis = System.currentTimeMillis()
            )
        }
    }

    fun openAiSupport(page: String) {
        _uiState.update { it.copy(aiSupportTargetPage = page) }
    }

    fun closeAiSupport() {
        _uiState.update { it.copy(aiSupportTargetPage = null) }
    }

    suspend fun askAiSupport(
        question: String,
        history: List<com.example.ui.components.SupportChatMessage>
    ): String {
        val state = _uiState.value
        val page = state.aiSupportTargetPage ?: "PROFILE"
        val lat = state.userLatitude ?: state.userProfile.latitude.takeIf { it != 0.0 }
        val lon = state.userLongitude ?: state.userProfile.longitude.takeIf { it != 0.0 }
        val contactSummary = BackgroundEmailHelper.formatSupportContactSummary(
            locality = state.userProfile.locality,
            latitude = lat,
            longitude = lon
        )
        val historyPairs = history.map { (if (it.sender == "USER") "Utilisateur" else "Support IA") to it.text }
        val result = geminiService.generateSupportResponse(
            contextPage = page,
            userQuestion = question,
            recentHistory = historyPairs,
            supportContactSummary = contactSummary
        )
        return result.getOrDefault("Je ne peux pas répondre directement à cette demande pour le moment. Vous pouvez nous envoyer un mail directement à : $contactSummary")
    }

    suspend fun suggestAdminSupportReply(
        item: AdminInboxItem,
        supervisorHint: String
    ): Result<String> {
        val threadContext = item.threadMessages.takeLast(6).joinToString("\n") { msg ->
            "${if (msg.senderRole == "ADMIN") "Superviseur" else item.userName}: ${msg.text}"
        }
        return geminiService.generateAdminSupportReply(
            userName = item.userName,
            dogName = item.dogName,
            subject = item.subject,
            userMessage = item.message,
            category = com.example.ui.components.UserAdminMessagingHelper.categoryLabel(item.category),
            threadContext = threadContext,
            supervisorHint = supervisorHint
        )
    }

    suspend fun suggestAdminPrivateMessage(
        recipientName: String,
        dogName: String,
        city: String,
        topicHint: String
    ): Result<Pair<String, String>> {
        return geminiService.generateAdminPrivateMessage(
            recipientName = recipientName,
            dogName = dogName,
            city = city,
            topicHint = topicHint
        )
    }

    suspend fun suggestAdminAnnouncement(
        topicHint: String
    ): Result<Pair<String, String>> {
        return geminiService.generateAdminAnnouncement(topicHint = topicHint)
    }

    // ==========================================
    // NOUVELLES FONCTIONNALITÉS (FLASH WALK, RÉACTIONS, DÉCOUVERTE, SÉCURITÉ, CLUBS, TROC, CROISSANCE, RAPPORTS PRO, MODE 1 MAIN)
    // ==========================================

    fun toggleFlashWalk(active: Boolean, durationHours: Int = 1, note: String = "") {
        val now = System.currentTimeMillis()
        val expiresAt = if (active) now + durationHours * 3600L * 1000L else 0L
        val effectiveNote = if (active) note.ifBlank { "Je sors dans mon quartier, qui veut se joindre à nous ?" } else ""
        val updated = _uiState.value.userProfile.copy(
            flashWalkExpiresAtMillis = expiresAt,
            flashWalkNote = effectiveNote
        )
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        saveUserProfileToPrefs(prefs, updated)
        _uiState.update { it.copy(userProfile = updated) }
        val uid = getEffectiveUserId()
        viewModelScope.launch {
            repository?.updateFlashWalkStatus(uid, expiresAt, effectiveNote)
        }
    }

    fun sendPhotoReaction(profile: DatingProfile, photoLabel: String, emoji: String, comment: String) {
        val user = _uiState.value.userProfile
        val myUid = getEffectiveUserId()
        val reaction = PhotoDetailReaction(
            targetProfileId = profile.id,
            targetPhotoLabel = photoLabel,
            emoji = emoji,
            comment = comment.trim(),
            authorId = myUid,
            authorName = user.firstName.ifBlank { "Membre DogDate" }
        )
        _uiState.update { state ->
            state.copy(photoReactions = listOf(reaction) + state.photoReactions)
        }
        viewModelScope.launch {
            repository?.savePhotoReaction(reaction)
            // Ouvre aussi ou alimente la conversation si c'est déjà un match
            val convId = FirestoreDogDatingRepository.canonicalConversationId(myUid, profile.id)
            val existingMatch = _uiState.value.matches.find { it.id == convId || it.profile.id == profile.id }
            if (existingMatch != null) {
                val msgText = if (comment.isNotBlank()) "$emoji sur « $photoLabel » : $comment" else "$emoji a réagi à « $photoLabel »"
                val senderName = user.firstName.ifBlank { "Membre DogDate" }
                repository?.sendMessage(
                    conversationId = existingMatch.id,
                    senderId = myUid,
                    senderName = senderName,
                    text = msgText
                )
            }
        }
    }

    fun openDiscoveryWalkDialog(profile: DatingProfile) {
        _uiState.update { it.copy(discoveryWalkTarget = profile) }
    }

    fun closeDiscoveryWalkDialog() {
        _uiState.update { it.copy(discoveryWalkTarget = null) }
    }

    fun proposeDiscoveryWalk(profile: DatingProfile, note: String) {
        val myUid = getEffectiveUserId()
        val myName = _uiState.value.userProfile.firstName.ifBlank { "Moi" }
        val convId = FirestoreDogDatingRepository.canonicalConversationId(myUid, profile.id)
        val existingMatch = _uiState.value.matches.find { it.id == convId || it.profile.id == profile.id }
        val introText = "💚 Co-balade « Découverte » proposée par $myName : ${note.ifBlank { "Bonjour ! J'adore les chiens et j'aimerais beaucoup vous accompagner lors d'une promenade." }}"

        val targetMatch = existingMatch ?: MatchItem(
            id = convId,
            profile = profile,
            matchedDate = "Co-balade Découverte 💚",
            messages = listOf(
                ChatMessage(
                    id = "disc_${System.currentTimeMillis()}",
                    sender = "ME",
                    text = introText,
                    timestamp = getCurrentTimeString()
                )
            )
        )
        _uiState.update { state ->
            val updatedMatches = if (existingMatch == null) {
                listOf(targetMatch) + state.matches
            } else {
                state.matches.map {
                    if (it.id == targetMatch.id) it.copy(
                        messages = it.messages + ChatMessage(
                            id = "disc_${System.currentTimeMillis()}",
                            sender = "ME",
                            text = introText,
                            timestamp = getCurrentTimeString()
                        )
                    ) else it
                }
            }
            state.copy(
                matches = updatedMatches,
                discoveryWalkTarget = null,
                activeChatMatch = updatedMatches.find { it.id == targetMatch.id }
            )
        }
        viewModelScope.launch {
            repository?.ensureConversation(
                conversationId = convId,
                currentUserId = myUid,
                partnerId = profile.id,
                currentUserName = myName,
                partnerName = profile.human.name,
                profileId = profile.id
            )
            repository?.sendMessage(
                conversationId = convId,
                senderId = myUid,
                senderName = myName,
                text = introText
            )
        }
    }

    fun addWalkRouteReview(routeId: String, rating: Int, mudLevel: String, comment: String) {
        val author = _uiState.value.userProfile.firstName.ifBlank { "Membre DogDate" }
        val review = WalkRouteReview(
            routeId = routeId,
            authorName = author,
            rating = rating,
            mudLevel = mudLevel,
            comment = comment.trim()
        )
        _uiState.update { state ->
            val updatedReviews = listOf(review) + state.routeReviews
            val updatedRoutes = state.walkRoutes.map { route ->
                if (route.id == routeId) {
                    val newCount = route.reviewCount + 1
                    val newAvg = ((route.rating * route.reviewCount + rating) / newCount * 10f).toInt() / 10f
                    route.copy(rating = newAvg, reviewCount = newCount, mudLevel = mudLevel)
                } else route
            }
            state.copy(routeReviews = updatedReviews, walkRoutes = updatedRoutes)
        }
        viewModelScope.launch {
            repository?.saveWalkRouteReview(review)
        }
    }

    fun updateTrustedSafetyContact(name: String, phone: String) {
        val updated = _uiState.value.userProfile.copy(
            trustedSafetyContact = TrustedSafetyContact(name.trim(), phone.trim())
        )
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        saveUserProfileToPrefs(prefs, updated)
        _uiState.update { it.copy(userProfile = updated) }
    }

    fun startSafetyWalkSession(
        partnerName: String,
        location: String,
        dateTime: String,
        contactName: String,
        contactPhone: String,
        expectedDurationMinutes: Int = 90
    ) {
        val now = System.currentTimeMillis()
        val deadline = now + expectedDurationMinutes.coerceAtLeast(15) * 60_000L
        val sdf = SimpleDateFormat("HH:mm", Locale.FRANCE)
        val deadlineDisplay = sdf.format(Date(deadline))
        val session = SafetyWalkSession(
            partnerName = partnerName,
            location = location,
            dateTime = dateTime,
            contactName = contactName,
            contactPhone = contactPhone,
            returnedSafely = false,
            expectedReturnMillis = deadline,
            expectedReturnDisplay = deadlineDisplay,
            deadManAlertTriggered = false
        )
        _uiState.update { state ->
            state.copy(safetyWalkSessions = listOf(session) + state.safetyWalkSessions)
        }
        if (contactName.isNotBlank() || contactPhone.isNotBlank()) {
            updateTrustedSafetyContact(contactName, contactPhone)
        }
    }

    fun confirmReturnedSafely(sessionId: String) {
        _uiState.update { state ->
            state.copy(
                safetyWalkSessions = state.safetyWalkSessions.map { s ->
                    if (s.id == sessionId) s.copy(returnedSafely = true, deadManAlertTriggered = false) else s
                }
            )
        }
    }

    fun triggerDeadManAlert(sessionId: String) {
        _uiState.update { state ->
            state.copy(
                safetyWalkSessions = state.safetyWalkSessions.map { s ->
                    if (s.id == sessionId) s.copy(deadManAlertTriggered = true) else s
                }
            )
        }
    }

    fun toggleJoinClub(clubId: String) {
        val uid = getEffectiveUserId()
        var targetClub: AffinityClub? = null
        _uiState.update { state ->
            val updated = state.affinityClubs.map { club ->
                if (club.id == clubId) {
                    val isMember = uid in club.memberIds
                    val newMembers = if (isMember) club.memberIds - uid else club.memberIds + uid
                    club.copy(memberIds = newMembers).also { targetClub = it }
                } else club
            }
            state.copy(affinityClubs = updated)
        }
        targetClub?.let { club ->
            viewModelScope.launch { repository?.saveClubMembership(club) }
        }
    }

    fun postToClub(clubId: String, text: String) {
        if (text.isBlank()) return
        val user = _uiState.value.userProfile
        val post = ClubPost(
            clubId = clubId,
            authorId = getEffectiveUserId(),
            authorName = user.firstName.ifBlank { "Membre" },
            dogName = if (user.hasPet) user.dogName else "Sans animal 💚",
            text = text.trim(),
            createdAtDisplay = getCurrentTimeString()
        )
        _uiState.update { state ->
            state.copy(clubPosts = listOf(post) + state.clubPosts)
        }
        viewModelScope.launch { repository?.saveClubPost(post) }
    }

    fun publishAccessorySwap(
        title: String,
        category: String,
        condition: String,
        priceLabel: String,
        isFreeDonation: Boolean,
        sector: String,
        description: String,
        photoUri: String?
    ) {
        val user = _uiState.value.userProfile
        val item = AccessorySwapItem(
            sellerId = getEffectiveUserId(),
            sellerName = user.firstName.ifBlank { "Voisin DogDate" },
            sellerPhone = user.phoneNumber,
            title = title.trim(),
            category = category,
            condition = condition,
            priceLabel = if (isFreeDonation) "Gratuit (Don) 🎁" else priceLabel.trim().ifBlank { "Petit prix" },
            isFreeDonation = isFreeDonation,
            sector = sector,
            description = description.trim(),
            photoUri = photoUri
        )
        _uiState.update { state ->
            state.copy(accessorySwaps = listOf(item) + state.accessorySwaps)
        }
        viewModelScope.launch { repository?.saveAccessorySwap(item) }
    }

    fun claimAccessorySwap(itemId: String) {
        val myName = _uiState.value.userProfile.firstName.ifBlank { "Un membre" }
        var updatedItem: AccessorySwapItem? = null
        _uiState.update { state ->
            val updated = state.accessorySwaps.map { item ->
                if (item.id == itemId && !item.isClaimed) {
                    item.copy(isClaimed = true, claimedByName = myName).also { updatedItem = it }
                } else item
            }
            state.copy(accessorySwaps = updated)
        }
        updatedItem?.let { item ->
            viewModelScope.launch { repository?.saveAccessorySwap(item) }
        }
    }

    fun toggleJoinSolidarityWalk(eventId: String) {
        val uid = getEffectiveUserId()
        var targetEvent: SolidarityWalkEvent? = null
        _uiState.update { state ->
            val updated = state.solidarityWalks.map { ev ->
                if (ev.id == eventId) {
                    val isGoing = uid in ev.participantIds
                    val nextList = if (isGoing) ev.participantIds - uid else ev.participantIds + uid
                    ev.copy(participantIds = nextList).also { targetEvent = it }
                } else ev
            }
            state.copy(solidarityWalks = updated)
        }
        targetEvent?.let { ev ->
            viewModelScope.launch { repository?.saveSolidarityWalk(ev) }
        }
    }

    fun addDogGrowthEntry(monthLabel: String, weightKg: Double, heightCm: Int, milestone: String, note: String, photoUri: String?) {
        val entry = DogGrowthEntry(
            monthLabel = monthLabel.trim(),
            weightKg = weightKg,
            heightCm = heightCm,
            milestone = milestone.trim(),
            note = note.trim(),
            photoUri = photoUri
        )
        _uiState.update { state ->
            state.copy(dogGrowthEntries = listOf(entry) + state.dogGrowthEntries)
        }
    }

    fun publishLiveSittingReport(
        dogName: String,
        mealTaken: Boolean,
        walkDone: Boolean,
        pottyOk: Boolean,
        moodNote: String,
        photoUri: String?
    ) {
        val user = _uiState.value.userProfile
        if (!user.isProAccount) return
        if (!isCurrentUserAdmin() && !user.isProSubscribed) {
            _uiState.update {
                it.copy(
                    isSubscriptionDialogOpen = true,
                    subscriptionDialogInitialTab = 1,
                    subscriptionStatusNotice = "Les rapports de garde en direct sont réservés au Compte Pro Payant."
                )
            }
            return
        }
        val report = LiveSittingReport(
            sitterId = getEffectiveUserId(),
            sitterName = user.proBusinessName.ifBlank { user.firstName.ifBlank { "Pet-Sitter Pro" } },
            dogName = dogName.trim().ifBlank { "Toutou" },
            mealTaken = mealTaken,
            walkDone = walkDone,
            pottyOk = pottyOk,
            moodNote = moodNote.trim(),
            photoUri = photoUri,
            timestampDisplay = getCurrentTimeString()
        )
        _uiState.update { state ->
            state.copy(liveSittingReports = listOf(report) + state.liveSittingReports)
        }
        viewModelScope.launch { repository?.saveLiveSittingReport(report) }
    }

    fun addRecommendedProfessional(
        name: String,
        category: String,
        sector: String,
        phone: String,
        address: String,
        description: String,
        rating: Float
    ) {
        val user = _uiState.value.userProfile
        val pro = DogProfessional(
            id = "pro_user_${System.currentTimeMillis()}",
            name = name.trim(),
            category = category,
            sector = sector,
            rating = rating,
            reviewCount = 1,
            phone = phone.trim(),
            address = address.trim().ifBlank { sector },
            description = description.trim(),
            tags = listOf("Recommandé par la communauté", "Bienveillant"),
            isCertifiedDogDate = true,
            recommendedByName = user.firstName.ifBlank { "Membre DogDate" }
        )
        _uiState.update { state ->
            state.copy(dogProfessionals = listOf(pro) + state.dogProfessionals)
        }
        viewModelScope.launch { repository?.saveRecommendedProfessional(pro) }
    }

    fun recordLastWalkNow(spotName: String = _uiState.value.userProfile.favoriteWalkSpot) {
        val now = System.currentTimeMillis()
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        prefs.edit().putLong("last_walk_at_millis", now).putString("last_walk_spot", spotName).apply()
        _uiState.update { state ->
            state.copy(lastWalkTracker = LastWalkTracker(lastWalkAtMillis = now, lastSpotName = spotName))
        }
    }

    fun openOneHandWalkMode() {
        _uiState.update { it.copy(isOneHandWalkModeOpen = true) }
    }

    fun closeOneHandWalkMode() {
        _uiState.update { it.copy(isOneHandWalkModeOpen = false) }
    }

    // ==========================================
    // CARNET DE RDV PRO & RÉSERVATIONS PET-SITTING
    // ==========================================

    fun createProAppointment(
        clientName: String,
        clientPhone: String,
        dogName: String,
        dogBreed: String,
        serviceType: PetSittingServiceType,
        dateDisplay: String,
        timeSlot: String,
        sector: String,
        priceLabel: String,
        notes: String
    ) {
        val user = _uiState.value.userProfile
        val myUid = getEffectiveUserId()
        val appointment = ProAppointment(
            proId = myUid,
            proName = user.firstName.ifBlank { "Pet-Sitter Pro" },
            proBusinessName = user.proBusinessName.ifBlank { "${user.firstName} Pet-Sitting" },
            clientId = "",
            clientName = clientName.trim(),
            clientPhone = clientPhone.trim(),
            dogName = dogName.trim(),
            dogBreed = dogBreed.trim(),
            serviceType = serviceType,
            dateDisplay = dateDisplay.trim(),
            timeSlot = timeSlot.trim(),
            sector = sector.trim(),
            priceLabel = priceLabel.trim(),
            notes = notes.trim(),
            status = ProAppointmentStatus.CONFIRME
        )
        _uiState.update { state ->
            state.copy(proAppointments = listOf(appointment) + state.proAppointments)
        }
        viewModelScope.launch {
            repository?.saveProAppointment(appointment)
        }
    }

    fun bookPetSittingAppointment(
        offer: PetSittingOffer,
        dogName: String,
        dogBreed: String,
        dateDisplay: String,
        timeSlot: String,
        notes: String,
        contractAccepted: Boolean = true,
        emergencyVetAuthorized: Boolean = true
    ) {
        val user = _uiState.value.userProfile
        val myUid = getEffectiveUserId()
        val myName = user.firstName.ifBlank { "Client DogDate" }
        val passport = user.carePassport
        val icad = passport.icadNumber.ifBlank { user.activeWalkDog?.icadNumber ?: user.dogIcadNumber }
        val passportText = buildString {
            append("🏥 Véto : ${passport.vetName.ifBlank { "À préciser" }} (${passport.vetPhone.ifBlank { "—" }})\n")
            if (icad.isNotBlank()) append("🏷️ ICAD : $icad\n")
            append("🥣 Repas : ${passport.kibbleGramsPerDay}\n")
            append("⚠️ Allergies : ${passport.allergies} • Peurs : ${passport.fearsAndTriggers}\n")
            append("🎓 Commandes connues : ${passport.knownCommands}")
        }
        val appointment = ProAppointment(
            proId = offer.providerId,
            proName = offer.providerName,
            proBusinessName = offer.businessName.ifBlank { offer.providerName },
            clientId = myUid,
            clientName = myName,
            clientPhone = user.phoneNumber,
            dogName = dogName.trim(),
            dogBreed = dogBreed.trim(),
            serviceType = offer.serviceType,
            dateDisplay = dateDisplay.trim(),
            timeSlot = timeSlot.trim(),
            sector = offer.sector,
            priceLabel = offer.priceDisplay,
            notes = notes.trim(),
            status = ProAppointmentStatus.DEMANDE,
            passportSummary = passportText,
            clientConfirmedContract = contractAccepted,
            emergencyVetAuthorized = emergencyVetAuthorized
        )
        _uiState.update { state ->
            state.copy(proAppointments = listOf(appointment) + state.proAppointments)
        }
        viewModelScope.launch {
            repository?.saveProAppointment(appointment)
            if (offer.providerId.isNotBlank() && offer.providerId != myUid) {
                val convId = FirestoreDogDatingRepository.canonicalConversationId(myUid, offer.providerId)
                repository?.ensureConversation(
                    conversationId = convId,
                    currentUserId = myUid,
                    partnerId = offer.providerId,
                    currentUserName = myName,
                    partnerName = offer.businessName.ifBlank { offer.providerName },
                    profileId = offer.providerId
                )
                val summaryMsg = "📅 Demande de RDV Pet-Sitting (${offer.serviceType.label}) pour $dogName le $dateDisplay ($timeSlot). ${if (notes.isNotBlank()) "Consignes : $notes" else ""}".trim()
                repository?.sendMessage(
                    conversationId = convId,
                    senderId = myUid,
                    senderName = myName,
                    text = summaryMsg
                )
            }
        }
    }

    fun updateProAppointmentStatus(appointmentId: String, newStatus: ProAppointmentStatus) {
        _uiState.update { state ->
            state.copy(
                proAppointments = state.proAppointments.map { appt ->
                    if (appt.id == appointmentId) appt.copy(status = newStatus) else appt
                }
            )
        }
        viewModelScope.launch {
            repository?.updateProAppointmentStatus(appointmentId, newStatus)
        }
    }

    fun deleteProAppointment(appointmentId: String) {
        _uiState.update { state ->
            state.copy(proAppointments = state.proAppointments.filterNot { it.id == appointmentId })
        }
        viewModelScope.launch {
            repository?.deleteProAppointment(appointmentId)
        }
    }

    fun openChatFromProAppointment(appointment: ProAppointment) {
        val partnerId = appointment.clientId.ifBlank { return }
        val myUid = getEffectiveUserId()
        val myName = _uiState.value.userProfile.proBusinessName.ifBlank {
            _uiState.value.userProfile.firstName.ifBlank { "Pro" }
        }
        val convId = FirestoreDogDatingRepository.canonicalConversationId(myUid, partnerId)
        val existingMatch = _uiState.value.matches.find { it.id == convId || it.profile.id == partnerId }
        val targetMatch = existingMatch ?: MatchItem(
            id = convId,
            profile = DatingProfile(
                id = partnerId,
                human = HumanProfile(
                    id = "human_$partnerId",
                    name = appointment.clientName,
                    age = 30,
                    profession = "Client Pet-Sitting",
                    city = appointment.sector,
                    distanceKm = 1.0,
                    bio = "Réservation ${appointment.serviceType.label} pour ${appointment.dogName}",
                    favoriteSpots = listOf(appointment.sector),
                    walkHabits = appointment.timeSlot
                ),
                dog = DogProfile(
                    name = appointment.dogName.ifBlank { "Toutou" },
                    breed = DogBreed.GOLDEN_RETRIEVER,
                    customBreedName = appointment.dogBreed,
                    ageYears = 3,
                    size = DogSize.MOYEN,
                    energy = DogEnergy.EQUILIBRE
                ),
                compatibilityPercentage = 95
            ),
            matchedDate = "RDV ${appointment.dateDisplay} 📅",
            messages = emptyList()
        )
        if (existingMatch == null) {
            _uiState.update { it.copy(matches = listOf(targetMatch) + it.matches) }
        }
        viewModelScope.launch {
            repository?.ensureConversation(
                conversationId = convId,
                currentUserId = myUid,
                partnerId = partnerId,
                currentUserName = myName,
                partnerName = appointment.clientName,
                profileId = partnerId
            )
        }
        openChat(targetMatch)
    }

    // ============================================================
    // ACTIONS DES 26 NOUVELLES FONCTIONNALITÉS ÉTENDUES
    // ============================================================

    fun openIdealDogQuiz() {
        _uiState.update { it.copy(isIdealDogQuizOpen = true) }
    }

    fun closeIdealDogQuiz() {
        _uiState.update { it.copy(isIdealDogQuizOpen = false) }
    }

    fun toggleIncognitoPause(paused: Boolean, reason: String = "") {
        val updated = _uiState.value.userProfile.copy(
            isIncognitoPaused = paused,
            incognitoReason = if (paused) reason.trim() else ""
        )
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        saveUserProfileToPrefs(prefs, updated)
        _uiState.update { it.copy(userProfile = updated) }
        viewModelScope.launch {
            repository?.saveUserProfile(getEffectiveUserId(), updated)
        }
    }

    fun selectActiveWalkDog(dogId: String) {
        val updated = _uiState.value.userProfile.copy(activeWalkDogId = dogId)
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        saveUserProfileToPrefs(prefs, updated)
        _uiState.update { it.copy(userProfile = updated) }
    }

    fun updateCarePassport(passport: DogCarePassport) {
        val updated = _uiState.value.userProfile.copy(carePassport = passport)
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        saveUserProfileToPrefs(prefs, updated)
        _uiState.update { it.copy(userProfile = updated) }
    }

    fun toggleProBlockedSlot(slotKey: String) {
        val current = _uiState.value.userProfile.proBlockedSlots
        val next = if (slotKey in current) current - slotKey else current + slotKey
        val updated = _uiState.value.userProfile.copy(proBlockedSlots = next)
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        saveUserProfileToPrefs(prefs, updated)
        _uiState.update { it.copy(userProfile = updated) }
    }

    fun publishNeighborhoodCoWalkRequest(
        reasonBadge: String,
        dogName: String,
        dogBreed: String,
        dogSize: String,
        sector: String,
        scheduleText: String,
        notes: String
    ) {
        val user = _uiState.value.userProfile
        val req = NeighborhoodCoWalkRequest(
            requesterId = getEffectiveUserId(),
            requesterName = user.firstName.ifBlank { "Maître DogDate" },
            reasonBadge = reasonBadge,
            dogName = dogName.trim(),
            dogBreed = dogBreed.trim(),
            dogSize = dogSize.trim(),
            sector = sector,
            scheduleText = scheduleText.trim(),
            notes = notes.trim()
        )
        _uiState.update { it.copy(coWalkRequests = listOf(req) + it.coWalkRequests) }
        viewModelScope.launch { repository?.saveNeighborhoodCoWalk(req) }
    }

    fun volunteerForNeighborhoodCoWalk(requestId: String) {
        val uid = getEffectiveUserId()
        val helperName = _uiState.value.userProfile.firstName.ifBlank { "Bénévole DogDate" }
        var updatedReq: NeighborhoodCoWalkRequest? = null
        val tx = TimeCreditTransaction(
            title = "Co-promenade de quartier acceptée (+15 Crédits)",
            deltaPoints = 15,
            partnerName = helperName,
            timestampDisplay = getCurrentTimeString()
        )
        val newBalance = _uiState.value.userProfile.timeCreditsBalance + 15
        val updatedProfile = _uiState.value.userProfile.copy(timeCreditsBalance = newBalance)
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        saveUserProfileToPrefs(prefs, updatedProfile)

        _uiState.update { state ->
            state.copy(
                userProfile = updatedProfile,
                coWalkRequests = state.coWalkRequests.map { item ->
                    if (item.id == requestId) {
                        item.copy(helperId = uid, helperName = helperName, isMatched = true).also { updatedReq = it }
                    } else item
                },
                timeCreditTransactions = listOf(tx) + state.timeCreditTransactions
            )
        }
        updatedReq?.let { req -> viewModelScope.launch { repository?.saveNeighborhoodCoWalk(req) } }
    }

    fun spendTimeCreditForHelp(title: String, costPoints: Int = 10) {
        val current = _uiState.value.userProfile.timeCreditsBalance
        if (current < costPoints) return
        val newBalance = current - costPoints
        val updatedProfile = _uiState.value.userProfile.copy(timeCreditsBalance = newBalance)
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        saveUserProfileToPrefs(prefs, updatedProfile)
        val tx = TimeCreditTransaction(
            title = title,
            deltaPoints = -costPoints,
            partnerName = "Entraide DogDate",
            timestampDisplay = getCurrentTimeString()
        )
        _uiState.update {
            it.copy(
                userProfile = updatedProfile,
                timeCreditTransactions = listOf(tx) + it.timeCreditTransactions
            )
        }
    }

    fun sendWouldYouRatherInChat(question: WouldYouRatherQuestion, chosenOptionLabel: String) {
        val text = "🎲 Jeu « Tu préfères… » ${question.categoryEmoji}\nChoix : $chosenOptionLabel\nEt toi, tu préfères :\n• A) ${question.optionA}\n• B) ${question.optionB} ?"
        sendMessage(text)
    }

    fun createWalkPoll(walkId: String, question: String, optionLabels: List<String>) {
        if (question.isBlank() || optionLabels.size < 2) return
        val author = _uiState.value.userProfile.firstName.ifBlank { "Participant" }
        val poll = WalkPoll(
            walkId = walkId,
            question = question.trim(),
            authorName = author,
            options = optionLabels.mapIndexed { idx, lbl ->
                WalkPollOption(id = "opt_$idx", label = lbl.trim())
            }
        )
        _uiState.update { it.copy(walkPolls = listOf(poll) + it.walkPolls) }
        viewModelScope.launch { repository?.saveWalkPoll(poll) }
    }

    fun voteWalkPoll(pollId: String, optionId: String) {
        val uid = getEffectiveUserId()
        var updatedPoll: WalkPoll? = null
        _uiState.update { state ->
            state.copy(
                walkPolls = state.walkPolls.map { poll ->
                    if (poll.id == pollId) {
                        val nextOpts = poll.options.map { opt ->
                            val withoutMe = opt.voterIds.filterNot { it == uid }
                            if (opt.id == optionId) opt.copy(voterIds = withoutMe + uid)
                            else opt.copy(voterIds = withoutMe)
                        }
                        poll.copy(options = nextOpts).also { updatedPoll = it }
                    } else poll
                }
            )
        }
        updatedPoll?.let { p -> viewModelScope.launch { repository?.saveWalkPoll(p) } }
    }

    fun addSharedWalkPhoto(walkId: String, walkTitle: String, photoUri: String, caption: String) {
        val user = _uiState.value.userProfile
        val photo = SharedWalkPhoto(
            walkId = walkId,
            walkTitle = walkTitle,
            authorName = user.firstName.ifBlank { "Membre DogDate" },
            dogName = user.activeWalkDog?.name ?: user.dogName,
            photoUri = photoUri,
            caption = caption.trim(),
            timestampDisplay = getCurrentTimeString()
        )
        _uiState.update { it.copy(sharedWalkPhotos = listOf(photo) + it.sharedWalkPhotos) }
        viewModelScope.launch { repository?.saveSharedWalkPhoto(photo) }
    }

    fun saveWalkGpsTrack(spotName: String, distanceKm: Double, durationMinutes: Int) {
        val dogName = _uiState.value.userProfile.activeWalkDog?.name
            ?: _uiState.value.userProfile.dogName.ifBlank { "Mon chien" }
        val calories = (distanceKm * 55).toInt().coerceAtLeast(15)
        val sdf = SimpleDateFormat("dd/MM HH:mm", Locale.FRANCE)
        val track = WalkGpsTrack(
            spotName = spotName.ifBlank { "Balade à proximité" },
            dogName = dogName,
            distanceKm = (distanceKm * 10.0).toInt() / 10.0,
            durationMinutes = durationMinutes.coerceAtLeast(1),
            estimatedDogCalories = calories,
            dateDisplay = sdf.format(Date())
        )
        _uiState.update { state ->
            val updatedChallenges = state.monthlyChallenges.map { ch ->
                if (ch.id == "chal_km") {
                    ch.copy(currentProgress = (ch.currentProgress + distanceKm.toInt().coerceAtLeast(1)).coerceAtMost(ch.targetCount))
                } else ch
            }
            state.copy(
                walkGpsTracks = listOf(track) + state.walkGpsTracks,
                monthlyChallenges = updatedChallenges
            )
        }
        recordLastWalkNow(spotName)
    }

    fun addWazeMapReport(type: WazeReportType, locationName: String, sector: String, note: String) {
        val reporter = _uiState.value.userProfile.firstName.ifBlank { "Maître local" }
        val report = WazeMapReport(
            type = type,
            locationName = locationName.trim().ifBlank { sector },
            sector = sector,
            note = note.trim(),
            reporterName = reporter,
            confirmations = 1,
            timestampDisplay = "À l'instant"
        )
        _uiState.update { state ->
            val updatedChallenges = state.monthlyChallenges.map { ch ->
                if (ch.id == "chal_waze") {
                    ch.copy(currentProgress = (ch.currentProgress + 1).coerceAtMost(ch.targetCount))
                } else ch
            }
            state.copy(
                wazeReports = listOf(report) + state.wazeReports,
                monthlyChallenges = updatedChallenges
            )
        }
        viewModelScope.launch { repository?.saveWazeMapReport(report) }
    }

    fun confirmWazeMapReport(reportId: String) {
        _uiState.update { state ->
            state.copy(
                wazeReports = state.wazeReports.map { r ->
                    if (r.id == reportId) r.copy(confirmations = r.confirmations + 1) else r
                }
            )
        }
        viewModelScope.launch { repository?.confirmWazeMapReport(reportId) }
    }

    fun submitVerifiedProReview(appointmentId: String, proId: String, stars: Int, comment: String) {
        val user = _uiState.value.userProfile
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
        val review = ProClientReview(
            proId = proId,
            appointmentId = appointmentId,
            authorName = user.firstName.ifBlank { "Client vérifié" },
            dogName = user.activeWalkDog?.name ?: user.dogName.ifBlank { "Toutou" },
            stars = stars.coerceIn(1, 5),
            comment = comment.trim(),
            dateDisplay = sdf.format(Date())
        )
        _uiState.update { state ->
            state.copy(
                proReviews = listOf(review) + state.proReviews,
                proAppointments = state.proAppointments.map { a ->
                    if (a.id == appointmentId) a.copy(reviewSubmitted = true) else a
                }
            )
        }
        viewModelScope.launch {
            repository?.saveProClientReview(review)
            _uiState.value.proAppointments.find { it.id == appointmentId }?.let { updatedAppt ->
                repository?.saveProAppointment(updatedAppt)
            }
        }
    }

    fun toggleTrainingStep(stepId: String) {
        _uiState.update { state ->
            val next = if (stepId in state.completedTrainingSteps) {
                state.completedTrainingSteps - stepId
            } else {
                state.completedTrainingSteps + stepId
            }
            state.copy(completedTrainingSteps = next)
        }
    }

    fun toggleTravelChecklistItem(itemId: String) {
        _uiState.update { state ->
            val next = if (itemId in state.travelChecklistIdsChecked) {
                state.travelChecklistIdsChecked - itemId
            } else {
                state.travelChecklistIdsChecked + itemId
            }
            state.copy(travelChecklistIdsChecked = next)
        }
    }

    fun analyzeFoodToxicityWithAi(query: String, photoUri: String?, onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val res = geminiService.analyzeFoodOrPlantToxicity(getApplication(), query, photoUri)
            onResult(res)
        }
    }

    fun analyzeCalmingSignalsWithAi(photoUri: String?, notes: String, onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val res = geminiService.analyzeCalmingSignals(getApplication(), photoUri, notes)
            onResult(res)
        }
    }

    // ==========================================
    // GOOGLE PLAY BILLING, QUOTAS & ABONNEMENTS
    // ==========================================

    private fun initPlayBilling(application: Application) {
        try {
            val manager = PlayBillingManager(application) { activeSkus, latestSku ->
                applyPlayEntitlements(activeSkus, latestSku)
            }
            playBillingManager = manager
            viewModelScope.launch {
                manager.state.collect { billingUiState ->
                    _uiState.update { it.copy(billingState = billingUiState) }
                }
            }
            manager.startConnection()
        } catch (e: Exception) {
            android.util.Log.w("DogDatingViewModel", "PlayBillingManager init skipped: ${e.message}")
        }
    }

    private fun applyPlayEntitlements(activeSkus: Set<String>, latestSku: String?) {
        val hasPlayPremium = activeSkus.any { it in SubscriptionCatalog.PREMIUM_SKUS }
        val hasPlayPro = activeSkus.any { it in SubscriptionCatalog.PRO_SKUS }
        if (!hasPlayPremium && !hasPlayPro) return

        val currentUser = _uiState.value.userProfile
        if (isCurrentUserAdmin()) return

        val nextPremium = currentUser.isPremium || hasPlayPremium
        val nextProSubscribed = currentUser.isProSubscribed || hasPlayPro
        val nextProAccount = currentUser.isProAccount || hasPlayPro
        val nextProductId = latestSku ?: activeSkus.firstOrNull() ?: currentUser.subscriptionProductId

        if (nextPremium == currentUser.isPremium &&
            nextProSubscribed == currentUser.isProSubscribed &&
            nextProAccount == currentUser.isProAccount &&
            nextProductId == currentUser.subscriptionProductId
        ) {
            return
        }

        val updated = currentUser.copy(
            isPremium = nextPremium,
            isProSubscribed = nextProSubscribed,
            isProAccount = nextProAccount,
            subscriptionProductId = nextProductId
        )
        val prefs = getApplication<Application>().getSharedPreferences("dog_dating_prefs", Context.MODE_PRIVATE)
        saveUserProfileToPrefs(prefs, updated)
        _uiState.update {
            it.copy(
                userProfile = updated,
                subscriptionStatusNotice = when {
                    hasPlayPro -> "Compte Pro Payant activé ! Vos offres sont prioritaires."
                    hasPlayPremium -> "DogDate Premium activé ! Profitez de tous vos avantages illimités."
                    else -> it.subscriptionStatusNotice
                }
            )
        }
        val uid = getEffectiveUserId()
        viewModelScope.launch {
            if (nextProAccount != currentUser.isProAccount) {
                repository?.updateProAccountStatus(uid, nextProAccount, updated.proBusinessName)
            }
            repository?.updateSubscriptionStatus(
                userId = uid,
                isPremium = nextPremium,
                isProSubscribed = nextProSubscribed,
                productId = nextProductId,
                expiresAtMillis = updated.subscriptionExpiresAtMillis
            )
        }
    }

    fun refreshPlayBilling() {
        playBillingManager?.startConnection()
    }

    fun launchSubscriptionPurchase(activity: android.app.Activity, productId: String) {
        playBillingManager?.launchSubscriptionFlow(activity, productId)
    }

    fun restorePlayPurchases() {
        playBillingManager?.queryActiveSubscriptions(userTriggered = true)
    }

    fun openSubscriptionDialog(initialTab: Int = 0, notice: String? = null) {
        playBillingManager?.clearNotices()
        _uiState.update {
            it.copy(
                isSubscriptionDialogOpen = true,
                subscriptionDialogInitialTab = initialTab.coerceIn(0, 1),
                subscriptionStatusNotice = notice
            )
        }
    }

    fun closeSubscriptionDialog() {
        playBillingManager?.clearNotices()
        _uiState.update {
            it.copy(
                isSubscriptionDialogOpen = false,
                subscriptionStatusNotice = null
            )
        }
    }

    fun setUserPlanPresetAdmin(
        userId: String,
        preset: AdminUserPlanPreset,
        onResult: ((Boolean, String) -> Unit)? = null
    ) {
        if (!isCurrentUserAdmin()) {
            onResult?.invoke(false, "Action refusée : session superviseur Gmail non vérifiée.")
            return
        }
        if (userId == getEffectiveUserId()) {
            onResult?.invoke(false, "Le compte Superviseur système conserve son rôle administrateur.")
            return
        }
        val repo = repository
        if (repo == null) {
            onResult?.invoke(false, "Connexion Cloud Firestore indisponible.")
            return
        }

        val allMerged = AdminAccountHelper.mergeProfilesAndAdminUsers(_uiState.value.profiles, _uiState.value.adminUsers)
        val previousProfile = allMerged.find { it.id == userId }
        val targetName = previousProfile?.human?.name ?: "Ce membre"

        _uiState.update { state ->
            val patch: (List<DatingProfile>) -> List<DatingProfile> = { list ->
                list.map { p ->
                    if (p.id == userId) AdminAccountHelper.applyPlanToProfile(p, preset) else p
                }
            }
            state.copy(
                profiles = patch(state.profiles),
                adminUsers = patch(state.adminUsers)
            )
        }

        viewModelScope.launch {
            val res = repo.updateUserPlanAdmin(
                userIdOrEmail = userId,
                isProAccount = preset.isProAccount,
                isProSubscribed = preset.isProSubscribed,
                isPremium = preset.isPremium
            )
            res.onSuccess {
                onResult?.invoke(true, "$targetName est désormais en formule ${preset.emoji} ${preset.label}")
            }.onFailure { err ->
                if (previousProfile != null) {
                    _uiState.update { state ->
                        val revert: (List<DatingProfile>) -> List<DatingProfile> = { list ->
                            list.map { p -> if (p.id == userId) previousProfile else p }
                        }
                        state.copy(
                            profiles = revert(state.profiles),
                            adminUsers = revert(state.adminUsers)
                        )
                    }
                }
                onResult?.invoke(false, "Échec de mise à jour : ${err.localizedMessage ?: "erreur Firestore"}")
            }
        }
    }

    fun toggleUserPremiumAdmin(
        userId: String,
        isPremium: Boolean,
        onResult: ((Boolean, String) -> Unit)? = null
    ) {
        val currentTarget = AdminAccountHelper.mergeProfilesAndAdminUsers(_uiState.value.profiles, _uiState.value.adminUsers)
            .find { it.id == userId }
        val hasProSub = currentTarget?.human?.isProSubscribed == true
        val hasPro = currentTarget?.human?.isProAccount == true
        val nextPreset = when {
            isPremium && (hasProSub || hasPro) -> AdminUserPlanPreset.PRO_PREMIUM
            isPremium -> AdminUserPlanPreset.PREMIUM
            hasProSub -> AdminUserPlanPreset.PRO_PLUS
            hasPro -> AdminUserPlanPreset.PRO
            else -> AdminUserPlanPreset.STANDARD
        }
        setUserPlanPresetAdmin(userId, nextPreset, onResult)
    }

    fun toggleUserProSubscribedAdmin(
        userId: String,
        isProSubscribed: Boolean,
        onResult: ((Boolean, String) -> Unit)? = null
    ) {
        val currentTarget = AdminAccountHelper.mergeProfilesAndAdminUsers(_uiState.value.profiles, _uiState.value.adminUsers)
            .find { it.id == userId }
        val hasPremium = currentTarget?.human?.isPremium == true
        val hasPro = currentTarget?.human?.isProAccount == true
        val nextPreset = when {
            isProSubscribed && hasPremium -> AdminUserPlanPreset.PRO_PREMIUM
            isProSubscribed -> AdminUserPlanPreset.PRO_PLUS
            hasPremium && hasPro -> AdminUserPlanPreset.PRO_PREMIUM
            hasPremium -> AdminUserPlanPreset.PREMIUM
            hasPro -> AdminUserPlanPreset.PRO
            else -> AdminUserPlanPreset.STANDARD
        }
        setUserPlanPresetAdmin(userId, nextPreset, onResult)
    }

    private fun currentQuotaDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun refreshDailyQuotasFromPrefs(prefs: android.content.SharedPreferences) {
        val today = currentQuotaDateKey()
        val savedDate = prefs.getString("quota_date", null)
        if (savedDate != today) {
            prefs.edit()
                .putString("quota_date", today)
                .putInt("quota_likes_used", 0)
                .putInt("quota_superwoofs_used", 0)
                .putInt("quota_undo_used", 0)
                .putInt("quota_ai_used", 0)
                .apply()
            _uiState.update {
                it.copy(
                    dailyLikesUsed = 0,
                    dailySuperWoofsUsed = 0,
                    dailyUndoUsed = 0,
                    dailyAiIcebreakersUsed = 0
                )
            }
        } else {
            val likes = prefs.getInt("quota_likes_used", 0)
            val superWoofs = prefs.getInt("quota_superwoofs_used", 0)
            val undo = prefs.getInt("quota_undo_used", 0)
            val ai = prefs.getInt("quota_ai_used", 0)
            _uiState.update {
                it.copy(
                    dailyLikesUsed = likes,
                    dailySuperWoofsUsed = superWoofs,
                    dailyUndoUsed = undo,
                    dailyAiIcebreakersUsed = ai
                )
            }
        }
    }

    private fun incrementDailyQuota(
        prefs: android.content.SharedPreferences,
        likesDelta: Int = 0,
        superWoofDelta: Int = 0,
        undoDelta: Int = 0,
        aiDelta: Int = 0
    ) {
        val state = _uiState.value
        val nextLikes = state.dailyLikesUsed + likesDelta
        val nextSuper = state.dailySuperWoofsUsed + superWoofDelta
        val nextUndo = state.dailyUndoUsed + undoDelta
        val nextAi = state.dailyAiIcebreakersUsed + aiDelta
        prefs.edit()
            .putString("quota_date", currentQuotaDateKey())
            .putInt("quota_likes_used", nextLikes)
            .putInt("quota_superwoofs_used", nextSuper)
            .putInt("quota_undo_used", nextUndo)
            .putInt("quota_ai_used", nextAi)
            .apply()
        _uiState.update {
            it.copy(
                dailyLikesUsed = nextLikes,
                dailySuperWoofsUsed = nextSuper,
                dailyUndoUsed = nextUndo,
                dailyAiIcebreakersUsed = nextAi
            )
        }
    }

    private fun registerDiscoverySwipeAndMaybeShowSponsorAd(prefs: android.content.SharedPreferences) {
        val currentState = _uiState.value
        val nextTotal = currentState.totalSwipesCount + 1
        prefs.edit().putInt("total_swipes_count", nextTotal).apply()

        val shouldShow = DiscoveryFilterHelper.shouldShowSponsorAdForSwipeCount(
            newTotalSwipesCount = nextTotal,
            isAdmin = isCurrentUserAdmin(),
            isPremium = currentState.userProfile.isPremium
        )
        if (!shouldShow) {
            _uiState.update { it.copy(totalSwipesCount = nextTotal) }
            return
        }

        val selectedAd = SponsorAdSelector.selectAdForSwipe(currentState.sponsorAds, nextTotal)
        _uiState.update {
            it.copy(
                totalSwipesCount = nextTotal,
                activeSponsorAdModal = selectedAd,
                isSponsorPartnerFallbackModalOpen = selectedAd == null
            )
        }
        if (selectedAd != null) {
            viewModelScope.launch {
                repository?.incrementSponsorAdMetric(selectedAd.id, isClick = false)
            }
        }
    }

    fun dismissSponsorAdModal() {
        _uiState.update {
            it.copy(
                activeSponsorAdModal = null,
                isSponsorPartnerFallbackModalOpen = false
            )
        }
    }

    fun onSponsorAdCtaClicked(ad: SponsorAd) {
        viewModelScope.launch {
            repository?.incrementSponsorAdMetric(ad.id, isClick = true)
        }
    }

    fun saveSponsorAdAdmin(
        sponsorName: String,
        title: String,
        description: String,
        category: String,
        promoCode: String,
        ctaLabel: String,
        targetUrl: String
    ) {
        if (!isCurrentUserAdmin()) return
        val ad = SponsorAd(
            id = "sponsor_${System.currentTimeMillis()}",
            sponsorName = sponsorName.trim(),
            title = title.trim(),
            description = description.trim(),
            category = category.trim().ifBlank { "Partenaire Local" },
            promoCode = promoCode.trim(),
            ctaLabel = ctaLabel.trim().ifBlank { "Découvrir l'offre" },
            targetUrl = targetUrl.trim(),
            badgeText = "Publicité Sponsorisée",
            isActive = true,
            impressionsCount = 0L,
            clicksCount = 0L,
            createdAtMillis = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository?.saveSponsorAd(ad)
        }
    }

    fun toggleSponsorAdActiveAdmin(adId: String, isActive: Boolean) {
        if (!isCurrentUserAdmin()) return
        viewModelScope.launch {
            repository?.toggleSponsorAdActive(adId, isActive)
        }
    }

    fun deleteSponsorAdAdmin(adId: String) {
        if (!isCurrentUserAdmin()) return
        viewModelScope.launch {
            repository?.deleteSponsorAd(adId)
        }
    }

    override fun onCleared() {
        playBillingManager?.endConnection()
        super.onCleared()
    }
}
