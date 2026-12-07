package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.DogDatingData
import com.example.data.ExtendedDogDateData
import com.example.location.GoogleMapsHelper
import com.example.location.LocationHelper
import com.example.model.*
import com.example.ui.UserProfileData
import com.example.ui.theme.*
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.example.ui.components.VetEmergenciesDialog
import com.example.ui.components.DogHealthRecordDialog
import com.example.ui.components.CreateSittingHelpDialog
import com.example.ui.components.PawAsphaltExplainerDialog
import com.example.ui.components.LostDogPosterDialog
import com.example.ui.components.GoogleWalkCheckInDialog
import com.example.ui.components.SosPoisonEmergencyDialog
import com.example.ui.components.AddLocalProfessionalDialog
import com.example.ui.components.CommunityClubsAndSwapTabContent
import com.example.ui.components.GrowthJournalAndSouvenirsSection
import com.example.ui.components.LiveSittingReportCard
import com.example.ui.components.ParkPassportDialog
import com.example.ui.components.PublishLiveSittingReportDialog
import com.example.ui.components.RainyIndoorSpotsCard
import com.example.ui.components.RouteReviewDialog
import com.example.ui.components.LiveGpsWalkTrackerCard
import com.example.ui.components.CustomLoopGeneratorCard
import com.example.ui.components.WazeMapReportsSection
import com.example.ui.components.SeasonalVigilanceSection
import com.example.ui.components.MonthlyChallengesSection
import com.example.ui.components.CollectiveWalkPollsAndAlbumSection

enum class MapTargetFilter(val label: String, val emoji: String) {
    CHECK_INS("En balade maintenant", "🟢"),
    MEUTE("Balades de Meute", "🐕‍🦺"),
    MAITRES("Maîtres à proximité", "🐕"),
    PARCS("Parcs & Espaces", "🌳"),
    TOUT("Tous les repères", "📍")
}

enum class CommunityTab(val label: String, val emoji: String) {
    MAP("Carte & Parcs", "🗺️"),
    COLLECTIVE_WALKS("Balades collectives", "🐕‍🦺"),
    DUO_WALKS("Balades en duo", "🦮"),
    CLUBS_AND_SWAP("Clubs & Troc", "🤝"),
    SERVICES("Garde & Pros", "💼"),
    LOGBOOK("Journal de bord", "📖"),
    SAFETY_ALERTS("Vigilance & Urgences", "⚠️")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DogMapAndCommunityScreen(
    userProfile: UserProfileData,
    currentUserId: String = userProfile.id,
    collectiveWalks: List<CollectiveWalk>,
    dangerAlerts: List<DangerAlert>,
    lostDogAlerts: List<LostDogAlert>,
    collectiveChatMessages: Map<String, List<CollectiveChatMessage>>,
    onJoinCollectiveWalk: (String) -> Unit,
    onLeaveCollectiveWalk: (String) -> Unit,
    onCreateCollectiveWalk: (title: String, desc: String, loc: String, sector: String, dateTime: String, maxDogs: Int, ribbons: List<YellowRibbonStatus>) -> Unit,
    onSendChatMessage: (walkId: String, text: String) -> Unit,
    onReportDanger: (type: DangerType, title: String, sector: String, details: String, desc: String) -> Unit,
    onConfirmDanger: (String) -> Unit,
    onReportLostDog: (dogName: String, breed: String, sector: String, timeDisplay: String, desc: String, signs: String, phone: String, photoUri: String?, alertType: LostOrFoundType, radiusKm: Double) -> Unit,
    onMarkLostDogFound: (String) -> Unit,
    onUpdateYellowRibbon: (YellowRibbonStatus) -> Unit,
    favoriteSpotIds: Set<String> = emptySet(),
    favoriteRouteIds: Set<String> = emptySet(),
    onToggleFavoriteSpot: (String) -> Unit = {},
    onToggleFavoriteRoute: (String) -> Unit = {},
    walkLogbook: List<WalkLogEntry> = emptyList(),
    onAddWalkLog: (WalkLogEntry) -> Unit = {},
    onUpdateWalkLogRating: (String, Int, String) -> Unit = { _, _, _ -> },
    onDeleteWalkLog: (String) -> Unit = {},
    matches: List<MatchItem> = emptyList(),
    onOpenChat: (MatchItem) -> Unit = {},
    onProposeWalk: (DatingProfile) -> Unit = {},
    onOpenWalkReview: (DuoWalkInvitation) -> Unit = {},
    onSaveWalkSouvenirPhoto: (String, String) -> Unit = { _, _ -> },
    canineWeather: CanineWeatherInfo = DogDatingData.DEFAULT_CANINE_WEATHER,
    dogSittingRequests: List<DogSittingHelpRequest> = emptyList(),
    petSittingOffers: List<PetSittingOffer> = emptyList(),
    dogProfessionals: List<DogProfessional> = emptyList(),
    vetEmergencies: List<VetEmergencyClinic> = DogDatingData.RENNES_VET_EMERGENCIES,
    onPublishSittingHelp: (DogHelpType, String, String, String) -> Unit = { _, _, _, _ -> },
    onContactSittingHelpAuthor: (DogSittingHelpRequest) -> Unit = {},
    onMarkSittingHelpFulfilled: (String) -> Unit = {},
    onDeleteSittingHelp: (String) -> Unit = {},
    onPublishPetSittingOffer: (PetSittingServiceType, String, String, String, String, String, List<String>, String, String, String, String, List<String>) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _ -> },
    onTogglePetSittingOfferActive: (String, Boolean) -> Unit = { _, _ -> },
    onDeletePetSittingOffer: (String) -> Unit = {},
    onContactPetSitter: (PetSittingOffer) -> Unit = {},
    onActivateProAccount: () -> Unit = {},
    nearbyProfiles: List<DatingProfile> = emptyList(),
    userLatitude: Double = LocationHelper.DEFAULT_RENNES_LAT,
    userLongitude: Double = LocationHelper.DEFAULT_RENNES_LON,
    onRequestLocation: () -> Unit = {},
    onOpenProfileDetails: (DatingProfile) -> Unit = {},
    activeParkCheckIn: DogWalkCheckIn? = null,
    liveParkCheckIns: List<DogWalkCheckIn> = emptyList(),
    onStartParkCheckIn: (parkName: String, durationMinutes: Int, note: String, latitude: Double?, longitude: Double?, isGoogleVerified: Boolean, distanceMeters: Int?) -> Unit = { _, _, _, _, _, _, _ -> },
    onStopParkCheckIn: () -> Unit = {},
    walkRoutes: List<WalkRoute> = DogDatingData.RENNES_WALK_ROUTES,
    routeReviews: List<WalkRouteReview> = emptyList(),
    parkStamps: Map<String, Int> = emptyMap(),
    onAddRouteReview: (WalkRoute, Int, String, String) -> Unit = { _, _, _, _ -> },
    onOpenOneHandWalkMode: () -> Unit = {},
    affinityClubs: List<AffinityClub> = emptyList(),
    clubPosts: List<ClubPost> = emptyList(),
    accessorySwaps: List<AccessorySwapItem> = emptyList(),
    solidarityWalks: List<SolidarityWalkEvent> = emptyList(),
    onToggleJoinClub: (String) -> Unit = {},
    onPostToClub: (String, String) -> Unit = { _, _ -> },
    onPublishSwap: (String, String, String, String, Boolean, String, String, String?) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onClaimSwap: (String) -> Unit = {},
    onToggleJoinSolidarity: (String) -> Unit = {},
    dogGrowthEntries: List<DogGrowthEntry> = emptyList(),
    onAddGrowthEntry: (String, Double, Int, String, String, String?) -> Unit = { _, _, _, _, _, _ -> },
    liveSittingReports: List<LiveSittingReport> = emptyList(),
    onPublishLiveSittingReport: (String, Boolean, Boolean, Boolean, String, String?) -> Unit = { _, _, _, _, _, _ -> },
    onAddRecommendedPro: (String, String, String, String, String, String, Float) -> Unit = { _, _, _, _, _, _, _ -> },
    proAppointments: List<ProAppointment> = emptyList(),
    onBookPetSitting: (offer: PetSittingOffer, dogName: String, dogBreed: String, dateDisplay: String, timeSlot: String, notes: String, contractAccepted: Boolean, emergencyVetAuthorized: Boolean) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onOpenDogReadinessQuiz: () -> Unit = {},
    onOpenIdealDogQuiz: () -> Unit = {},
    onOpenShelterShowcase: () -> Unit = {},
    coWalkRequests: List<NeighborhoodCoWalkRequest> = emptyList(),
    timeCreditTransactions: List<TimeCreditTransaction> = emptyList(),
    onPublishCoWalkRequest: (String, String, String, String, String, String, String) -> Unit = { _, _, _, _, _, _, _ -> },
    onVolunteerForCoWalk: (String) -> Unit = {},
    onSpendTimeCredit: (String, Int) -> Unit = { _, _ -> },
    walkPolls: List<WalkPoll> = emptyList(),
    sharedWalkPhotos: List<SharedWalkPhoto> = emptyList(),
    onCreateWalkPoll: (String, String, List<String>) -> Unit = { _, _, _ -> },
    onVoteWalkPoll: (String, String) -> Unit = { _, _ -> },
    onAddSharedWalkPhoto: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    walkGpsTracks: List<WalkGpsTrack> = emptyList(),
    onSaveWalkGpsTrack: (String, Double, Int) -> Unit = { _, _, _ -> },
    wazeReports: List<WazeMapReport> = emptyList(),
    onAddWazeMapReport: (WazeReportType, String, String, String) -> Unit = { _, _, _, _ -> },
    onConfirmWazeMapReport: (String) -> Unit = {},
    monthlyChallenges: List<MonthlyChallenge> = emptyList(),
    proReviews: List<ProClientReview> = emptyList(),
    onSubmitVerifiedProReview: (appointmentId: String, proId: String, stars: Int, comment: String) -> Unit = { _, _, _, _ -> },
    selectedTab: CommunityTab = CommunityTab.MAP,
    onSelectTab: (CommunityTab) -> Unit = {},
    onOpenSubscription: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(selectedTab) }
    val communityTabHistory = remember { mutableStateListOf<CommunityTab>() }
    LaunchedEffect(selectedTab) {
        if (currentTab != selectedTab) {
            currentTab = selectedTab
        }
    }
    val switchCommunityTab: (CommunityTab) -> Unit = { tab ->
        if (tab != currentTab) {
            communityTabHistory.add(currentTab)
            if (communityTabHistory.size > 10) communityTabHistory.removeAt(0)
            currentTab = tab
            onSelectTab(tab)
        }
    }
    BackHandler(enabled = communityTabHistory.isNotEmpty()) {
        val previous = communityTabHistory.removeAt(communityTabHistory.lastIndex)
        currentTab = previous
        onSelectTab(previous)
    }

    // Dialogs
    var selectedSpotForDetail by remember { mutableStateOf<DogParkSpot?>(null) }
    var activeGroupChatWalk by remember { mutableStateOf<CollectiveWalk?>(null) }
    var isCreateCollectiveWalkOpen by remember { mutableStateOf(false) }
    var isReportDangerOpen by remember { mutableStateOf(false) }
    var isReportLostDogOpen by remember { mutableStateOf(false) }
    var isYellowRibbonExplainerOpen by remember { mutableStateOf(false) }
    var isAddWalkLogOpen by remember { mutableStateOf(false) }
    var walkLogToEditReview by remember { mutableStateOf<WalkLogEntry?>(null) }
    var isCreateSittingHelpOpen by remember { mutableStateOf(false) }
    var sittingHelpInitialType by remember { mutableStateOf(DogHelpType.DEPANNAGE_BALADE) }
    var isCreatePetSittingOfferOpen by remember { mutableStateOf(false) }
    var petSittingOfferInitialType by remember { mutableStateOf(PetSittingServiceType.GARDE_DOMICILE) }
    var isPawExplainerOpen by remember { mutableStateOf(false) }
    var isVetEmergenciesOpen by remember { mutableStateOf(false) }
    var isSosPoisonDialogOpen by remember { mutableStateOf(false) }
    var lostDogForPoster by remember { mutableStateOf<LostDogAlert?>(null) }
    var isParkPassportOpen by remember { mutableStateOf(false) }
    var routeForReview by remember { mutableStateOf<WalkRoute?>(null) }
    var isPublishLiveSittingReportOpen by remember { mutableStateOf(false) }
    var isAddProOpen by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("dog_map_community_screen"),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                // Header titre avec compteur de chiens perdus ou dangers urgents
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(currentTab.emoji, fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = currentTab.label,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Communauté Rennes • Menu via le logo en haut ou la barre du bas",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Bouton Ruban Jaune
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(userProfile.yellowRibbon.badgeBgColorHex),
                        border = BorderStroke(1.dp, Color(userProfile.yellowRibbon.ribbonColorHex).copy(alpha = 0.5f)),
                        modifier = Modifier.clickable { isYellowRibbonExplainerOpen = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(userProfile.yellowRibbon.emoji, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = userProfile.yellowRibbon.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(userProfile.yellowRibbon.ribbonColorHex)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                CommunityTab.MAP -> {
                    RennesParksMapContent(
                        spots = DogDatingData.RENNES_PARK_SPOTS,
                        routes = walkRoutes,
                        nearbyProfiles = nearbyProfiles,
                        userLatitude = userLatitude,
                        userLongitude = userLongitude,
                        onRequestLocation = onRequestLocation,
                        onOpenProfileDetails = onOpenProfileDetails,
                        onProposeWalk = onProposeWalk,
                        favoriteSpotIds = favoriteSpotIds,
                        favoriteRouteIds = favoriteRouteIds,
                        onToggleFavoriteSpot = onToggleFavoriteSpot,
                        onToggleFavoriteRoute = onToggleFavoriteRoute,
                        onSelectSpot = { selectedSpotForDetail = it },
                        onCreateWalkAtSpot = { spot ->
                            isCreateCollectiveWalkOpen = true
                        },
                        canineWeather = canineWeather,
                        onOpenPawExplainer = { isPawExplainerOpen = true },
                        activeParkCheckIn = activeParkCheckIn,
                        liveParkCheckIns = liveParkCheckIns,
                        onStartParkCheckIn = onStartParkCheckIn,
                        onStopParkCheckIn = onStopParkCheckIn,
                        userProfile = userProfile,
                        collectiveWalks = collectiveWalks,
                        collectiveChatMessages = collectiveChatMessages,
                        onJoinCollectiveWalk = onJoinCollectiveWalk,
                        onLeaveCollectiveWalk = onLeaveCollectiveWalk,
                        onNavigateToCollectiveWalks = { switchCommunityTab(CommunityTab.COLLECTIVE_WALKS) },
                        parkStamps = parkStamps,
                        onOpenParkPassport = { isParkPassportOpen = true },
                        onOpenOneHandWalkMode = onOpenOneHandWalkMode,
                        onOpenRouteReview = { routeForReview = it },
                        walkGpsTracks = walkGpsTracks,
                        onSaveWalkGpsTrack = onSaveWalkGpsTrack,
                        wazeReports = wazeReports,
                        onAddWazeMapReport = onAddWazeMapReport,
                        onConfirmWazeMapReport = onConfirmWazeMapReport,
                        monthlyChallenges = monthlyChallenges
                    )
                }

                CommunityTab.COLLECTIVE_WALKS -> {
                    CollectiveWalksContent(
                        walks = collectiveWalks,
                        currentUserId = userProfile.id,
                        userDogName = userProfile.dogName,
                        onJoin = onJoinCollectiveWalk,
                        onLeave = onLeaveCollectiveWalk,
                        onOpenChat = { activeGroupChatWalk = it },
                        onOpenCreateWalk = { isCreateCollectiveWalkOpen = true },
                        onOpenRibbonExplainer = { isYellowRibbonExplainerOpen = true }
                    )
                }

                CommunityTab.DUO_WALKS -> {
                    DuoWalksScreen(
                        matches = matches,
                        onOpenChat = onOpenChat,
                        onProposeWalk = onProposeWalk,
                        onOpenWalkReview = onOpenWalkReview,
                        onSaveWalkSouvenirPhoto = onSaveWalkSouvenirPhoto
                    )
                }

                CommunityTab.CLUBS_AND_SWAP -> {
                    CommunityClubsAndSwapTabContent(
                        currentUserId = currentUserId,
                        clubs = affinityClubs,
                        clubPosts = clubPosts,
                        accessorySwaps = accessorySwaps,
                        solidarityWalks = solidarityWalks,
                        onToggleJoinClub = onToggleJoinClub,
                        onPostToClub = onPostToClub,
                        onPublishSwap = onPublishSwap,
                        onClaimSwap = onClaimSwap,
                        onToggleJoinSolidarity = onToggleJoinSolidarity,
                        onOpenDogReadinessQuiz = onOpenDogReadinessQuiz,
                        onOpenIdealDogQuiz = onOpenIdealDogQuiz,
                        onOpenShelterShowcase = onOpenShelterShowcase,
                        timeCreditsBalance = userProfile.timeCreditsBalance,
                        timeCreditTransactions = timeCreditTransactions,
                        coWalkRequests = coWalkRequests,
                        onPublishCoWalkRequest = onPublishCoWalkRequest,
                        onVolunteerForCoWalk = onVolunteerForCoWalk,
                        onSpendTimeCredit = onSpendTimeCredit
                    )
                }

                CommunityTab.SERVICES -> {
                    ServicesAndCommunityHelpContent(
                        petSittingOffers = petSittingOffers,
                        sittingRequests = dogSittingRequests,
                        coWalkRequests = coWalkRequests,
                        professionals = dogProfessionals,
                        liveSittingReports = liveSittingReports,
                        proAppointments = proAppointments,
                        proReviews = proReviews,
                        carePassport = userProfile.carePassport,
                        defaultDogName = userProfile.activeWalkDog?.name ?: userProfile.dogName,
                        defaultDogBreed = userProfile.activeWalkDog?.let { dog ->
                            if (dog.breed == DogBreed.NON_REPERTORIE && dog.customBreedName.isNotBlank()) dog.customBreedName
                            else dog.breed.displayName
                        } ?: if (userProfile.dogBreed == DogBreed.NON_REPERTORIE && userProfile.customBreedName.isNotBlank()) {
                            userProfile.customBreedName
                        } else if (userProfile.hasPet) {
                            userProfile.dogBreed.displayName
                        } else "",
                        currentUserId = currentUserId,
                        isProAccount = userProfile.isProAccount,
                        isProSubscribed = userProfile.isProSubscribed,
                        isSupervisor = userProfile.isAdmin && com.example.utils.BackgroundEmailHelper.isAuthenticatedSupervisor(),
                        proBusinessName = userProfile.proBusinessName,
                        onOpenCreatePetSittingOffer = { initialSvc ->
                            if (userProfile.isProAccount) {
                                petSittingOfferInitialType = initialSvc
                                isCreatePetSittingOfferOpen = true
                            } else {
                                Toast.makeText(
                                    context,
                                    "Réservé aux Comptes Pro : activez votre Compte Pro dans Mon Profil.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        onOpenPublishSittingReport = { isPublishLiveSittingReportOpen = true },
                        onOpenAddPro = { isAddProOpen = true },
                        onToggleOfferActive = onTogglePetSittingOfferActive,
                        onDeleteOffer = onDeletePetSittingOffer,
                        onContactPetSitter = onContactPetSitter,
                        onContactSittingHelpAuthor = onContactSittingHelpAuthor,
                        onBookPetSitting = onBookPetSitting,
                        onSubmitVerifiedProReview = onSubmitVerifiedProReview,
                        onActivateProAccount = onActivateProAccount,
                        onOpenProSubscription = { onOpenSubscription(1) },
                        onOpenCreateRequest = { initialHelp ->
                            sittingHelpInitialType = initialHelp
                            isCreateSittingHelpOpen = true
                        },
                        onMarkFulfilled = onMarkSittingHelpFulfilled,
                        onDeleteRequest = onDeleteSittingHelp
                    )
                }

                CommunityTab.LOGBOOK -> {
                    WalkLogbookContent(
                        logs = walkLogbook,
                        matches = matches,
                        growthEntries = dogGrowthEntries,
                        dogName = userProfile.activeWalkDog?.name ?: userProfile.dogName.ifBlank { "Mon chien" },
                        onOpenChat = onOpenChat,
                        onOpenAddLog = { isAddWalkLogOpen = true },
                        onEditReview = { walkLogToEditReview = it },
                        onDeleteLog = onDeleteWalkLog,
                        onAddGrowthEntry = onAddGrowthEntry
                    )
                }

                CommunityTab.SAFETY_ALERTS -> {
                    SafetyAlertsContent(
                        dangerAlerts = dangerAlerts,
                        lostDogAlerts = lostDogAlerts,
                        onConfirmDanger = onConfirmDanger,
                        onOpenReportDanger = { isReportDangerOpen = true },
                        onOpenReportLostDog = { isReportLostDogOpen = true },
                        onMarkFound = onMarkLostDogFound,
                        onOpenVetEmergencies = { isVetEmergenciesOpen = true },
                        onOpenPoisonGuide = { isSosPoisonDialogOpen = true },
                        onOpenPoster = { lostDogForPoster = it },
                        wazeReports = wazeReports,
                        onAddWazeMapReport = onAddWazeMapReport,
                        onConfirmWazeMapReport = onConfirmWazeMapReport
                    )
                }
            }
        }
    }

    // Modal 1: Détail d'un spot ou parc
    selectedSpotForDetail?.let { spot ->
        DogSpotDetailDialog(
            spot = spot,
            isFavorite = favoriteSpotIds.contains(spot.id),
            onToggleFavorite = { onToggleFavoriteSpot(spot.id) },
            onDismiss = { selectedSpotForDetail = null },
            onCreateWalkHere = {
                selectedSpotForDetail = null
                isCreateCollectiveWalkOpen = true
            }
        )
    }

    // Modal 2: Chat de groupe pour balade collective
    activeGroupChatWalk?.let { walk ->
        CollectiveGroupChatDialog(
            walk = walk,
            currentUserId = userProfile.id,
            currentUserName = userProfile.firstName.ifBlank { "Moi" },
            currentUserDogName = userProfile.activeWalkDog?.name ?: userProfile.dogName.ifBlank { "Toutou" },
            messages = collectiveChatMessages[walk.id] ?: emptyList(),
            walkPolls = walkPolls,
            sharedWalkPhotos = sharedWalkPhotos,
            onCreateWalkPoll = onCreateWalkPoll,
            onVoteWalkPoll = onVoteWalkPoll,
            onAddSharedWalkPhoto = onAddSharedWalkPhoto,
            onDismiss = { activeGroupChatWalk = null },
            onSendMessage = { text -> onSendChatMessage(walk.id, text) }
        )
    }

    // Modal 3: Créer une balade collective
    if (isCreateCollectiveWalkOpen) {
        CreateCollectiveWalkDialog(
            onDismiss = { isCreateCollectiveWalkOpen = false },
            onCreate = onCreateCollectiveWalk
        )
    }

    // Modal 4: Signaler un danger
    if (isReportDangerOpen) {
        ReportDangerDialog(
            onDismiss = { isReportDangerOpen = false },
            onReport = onReportDanger
        )
    }

    // Modal 5: Signaler un chien perdu
    if (isReportLostDogOpen) {
        ReportLostDogDialog(
            userPhone = userProfile.phoneNumber,
            onDismiss = { isReportLostDogOpen = false },
            onReport = onReportLostDog
        )
    }

    // Modal 6: Pédagogie du Ruban Jaune (Yellow Dog Project)
    if (isYellowRibbonExplainerOpen) {
        YellowRibbonExplainerDialog(
            currentStatus = userProfile.yellowRibbon,
            onDismiss = { isYellowRibbonExplainerOpen = false },
            onSelectStatus = {
                onUpdateYellowRibbon(it)
                isYellowRibbonExplainerOpen = false
            }
        )
    }

    // Modal 7: Ajouter une balade au journal de bord
    if (isAddWalkLogOpen) {
        AddWalkLogDialog(
            onDismiss = { isAddWalkLogOpen = false },
            onAdd = { entry ->
                onAddWalkLog(entry)
                isAddWalkLogOpen = false
            }
        )
    }

    // Modal 8: Noter ou modifier l'avis d'une balade
    walkLogToEditReview?.let { log ->
        EditWalkLogReviewDialog(
            log = log,
            onDismiss = { walkLogToEditReview = null },
            onSave = { stars, note ->
                onUpdateWalkLogRating(log.id, stars, note)
                walkLogToEditReview = null
            }
        )
    }

    // Modal 9: Demande d'entraide / garde soirée / proposition de garde
    if (isCreateSittingHelpOpen) {
        CreateSittingHelpDialog(
            userDogName = userProfile.dogName.ifBlank { "Mon chien" },
            initialType = sittingHelpInitialType,
            onDismiss = { isCreateSittingHelpOpen = false },
            onCreate = { type, sec, dt, msg ->
                onPublishSittingHelp(type, sec, dt, msg)
                isCreateSittingHelpOpen = false
            }
        )
    }

    // Modal 9bis: Proposer un service de Pet-Sitting (strictement Compte Pro)
    if (isCreatePetSittingOfferOpen && userProfile.isProAccount) {
        com.example.ui.components.CreatePetSittingOfferDialog(
            defaultBusinessName = userProfile.proBusinessName.ifBlank { "${userProfile.firstName} Pet-Sitting" },
            defaultSector = userProfile.locality,
            initialServiceType = petSittingOfferInitialType,
            onDismiss = { isCreatePetSittingOfferOpen = false },
            onPublish = { type, title, business, sec, price, avail, sizes, desc, p30, pVisit, pSit, slots ->
                onPublishPetSittingOffer(type, title, business, sec, price, avail, sizes, desc, p30, pVisit, pSit, slots)
                isCreatePetSittingOfferOpen = false
            }
        )
    }

    // Modal 10: Test des 7 secondes coussinets
    if (isPawExplainerOpen) {
        PawAsphaltExplainerDialog(
            currentRisk = canineWeather.asphaltRisk,
            onDismiss = { isPawExplainerOpen = false }
        )
    }

    // Modal 11: Urgences Vétérinaires Rennes 24/7
    if (isVetEmergenciesOpen) {
        VetEmergenciesDialog(
            clinics = vetEmergencies,
            onDismiss = { isVetEmergenciesOpen = false }
        )
    }

    // Modal 13: Centre Anti-Poison Vétérinaire & Toxiques
    if (isSosPoisonDialogOpen) {
        SosPoisonEmergencyDialog(
            onDismiss = { isSosPoisonDialogOpen = false }
        )
    }

    // Modal 12: Affiche officielle Chien Perdu
    lostDogForPoster?.let { alert ->
        LostDogPosterDialog(
            alert = alert,
            onDismiss = { lostDogForPoster = null }
        )
    }

    // Modal 14: Passeport des Parcs & Badges Rennes
    if (isParkPassportOpen) {
        ParkPassportDialog(
            parkStamps = parkStamps,
            onDismiss = { isParkPassportOpen = false }
        )
    }

    // Modal 15: Notation / Avis sur un itinéraire de balade
    routeForReview?.let { route ->
        RouteReviewDialog(
            route = route,
            existingReviews = routeReviews.filter { it.routeId == route.id },
            onSubmitReview = { rating, mud, comment ->
                onAddRouteReview(route, rating, mud, comment)
            },
            onDismiss = { routeForReview = null }
        )
    }

    // Modal 16: Rapport de garde en direct (Pro Pet-Sitting)
    if (isPublishLiveSittingReportOpen) {
        PublishLiveSittingReportDialog(
            onPublish = onPublishLiveSittingReport,
            onDismiss = { isPublishLiveSittingReportOpen = false }
        )
    }

    // Modal 17: Recommander un Pro local à l'annuaire collaboratif
    if (isAddProOpen) {
        AddLocalProfessionalDialog(
            onAdd = onAddRecommendedPro,
            onDismiss = { isAddProOpen = false }
        )
    }
}

// ==============================================================================
// 1. VUE CARTE DES PARCS & ITINÉRAIRES
// ==============================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RennesParksMapContent(
    spots: List<DogParkSpot>,
    routes: List<WalkRoute>,
    nearbyProfiles: List<DatingProfile>,
    userLatitude: Double,
    userLongitude: Double,
    onRequestLocation: () -> Unit,
    onOpenProfileDetails: (DatingProfile) -> Unit,
    onProposeWalk: (DatingProfile) -> Unit,
    favoriteSpotIds: Set<String>,
    favoriteRouteIds: Set<String>,
    onToggleFavoriteSpot: (String) -> Unit,
    onToggleFavoriteRoute: (String) -> Unit,
    onSelectSpot: (DogParkSpot) -> Unit,
    onCreateWalkAtSpot: (DogParkSpot) -> Unit,
    canineWeather: CanineWeatherInfo = DogDatingData.DEFAULT_CANINE_WEATHER,
    onOpenPawExplainer: () -> Unit = {},
    activeParkCheckIn: DogWalkCheckIn? = null,
    liveParkCheckIns: List<DogWalkCheckIn> = emptyList(),
    onStartParkCheckIn: (parkName: String, durationMinutes: Int, note: String, latitude: Double?, longitude: Double?, isGoogleVerified: Boolean, distanceMeters: Int?) -> Unit = { _, _, _, _, _, _, _ -> },
    onStopParkCheckIn: () -> Unit = {},
    userProfile: UserProfileData,
    collectiveWalks: List<CollectiveWalk> = emptyList(),
    collectiveChatMessages: Map<String, List<CollectiveChatMessage>> = emptyMap(),
    onJoinCollectiveWalk: (String) -> Unit = {},
    onLeaveCollectiveWalk: (String) -> Unit = {},
    onNavigateToCollectiveWalks: () -> Unit = {},
    parkStamps: Map<String, Int> = emptyMap(),
    onOpenParkPassport: () -> Unit = {},
    onOpenOneHandWalkMode: () -> Unit = {},
    onOpenRouteReview: (WalkRoute) -> Unit = {},
    walkGpsTracks: List<WalkGpsTrack> = emptyList(),
    onSaveWalkGpsTrack: (String, Double, Int) -> Unit = { _, _, _ -> },
    wazeReports: List<WazeMapReport> = emptyList(),
    onAddWazeMapReport: (WazeReportType, String, String, String) -> Unit = { _, _, _, _ -> },
    onConfirmWazeMapReport: (String) -> Unit = {},
    monthlyChallenges: List<MonthlyChallenge> = emptyList()
) {
    val context = LocalContext.current
    var mapTargetFilter by remember { mutableStateOf(MapTargetFilter.TOUT) }
    var isFavoritesOnlyFilter by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf<SpotType?>(null) }
    var selectedRoute by remember { mutableStateOf<WalkRoute?>(null) }
    var selectedProfileForMap by remember { mutableStateOf<DatingProfile?>(null) }
    var selectedCheckInForMap by remember { mutableStateOf<DogWalkCheckIn?>(null) }
    var selectedCollectiveWalkForMap by remember { mutableStateOf<CollectiveWalk?>(null) }
    var selectedRadiusKm by remember { mutableStateOf<Double?>(null) }
    var mapZoom by remember { mutableStateOf(1.0f) }
    var isCheckInModalOpen by remember { mutableStateOf(false) }

    // Profils à proximité avec coordonnées géographiques déterministes et distances réelles
    data class GeolocatedProfile(
        val profile: DatingProfile,
        val latitude: Double,
        val longitude: Double,
        val distanceKm: Double
    )

    val geolocatedProfiles = remember(nearbyProfiles, userLatitude, userLongitude, selectedRadiusKm) {
        nearbyProfiles.map { p ->
            val coords = LocationHelper.getProfileCoordinates(p.human.latitude, p.human.longitude, p.id)
            val dist = LocationHelper.calculateDistanceKm(userLatitude, userLongitude, coords.first, coords.second)
            GeolocatedProfile(
                profile = p,
                latitude = coords.first,
                longitude = coords.second,
                distanceKm = dist
            )
        }.filter { gp ->
            selectedRadiusKm == null || gp.distanceKm <= selectedRadiusKm!!
        }.sortedBy { it.distanceKm }
    }

    val filteredSpots = remember(isFavoritesOnlyFilter, selectedFilter, favoriteSpotIds, spots) {
        if (isFavoritesOnlyFilter) {
            spots.filter { favoriteSpotIds.contains(it.id) }
        } else if (selectedFilter != null) {
            spots.filter { it.type == selectedFilter }
        } else {
            spots
        }
    }

    val filteredRoutes = remember(isFavoritesOnlyFilter, favoriteRouteIds, routes) {
        if (isFavoritesOnlyFilter) {
            routes.filter { favoriteRouteIds.contains(it.id) }
        } else {
            routes
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("rennes_parks_map_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 🐾 Check-in "En balade maintenant"
        item {
            if (activeParkCheckIn != null) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    border = BorderStroke(2.dp, Color(0xFF2E7D32)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("active_walk_checkin_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(Color(0xFF2E7D32), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "🟢 EN BALADE : ${activeParkCheckIn.parkName}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF1B5E20)
                                )
                                Text(
                                    text = "${activeParkCheckIn.remainingMinutes} min restantes • \"${activeParkCheckIn.note}\"",
                                    fontSize = 11.sp,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onStopParkCheckIn,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                            border = BorderStroke(1.dp, Color(0xFFC62828)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Terminer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DogTealContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("walk_checkin_prompt_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Text("📍", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Check-in « En balade maintenant »",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = DogTealDark
                                )
                                Text(
                                    text = "Indiquez votre parc pour que d'autres chiens viennent jouer !",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { isCheckInModalOpen = true },
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Check-in 🐾", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Chiens actuellement en balade dans les parcs de Rennes
        if (liveParkCheckIns.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().testTag("live_park_checkins_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🐕", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "En balade dans les parcs en ce moment (${liveParkCheckIns.size})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        liveParkCheckIns.forEach { checkIn ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${checkIn.dogName} (${checkIn.dogBreed}) • 📍 ${checkIn.parkName}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${checkIn.humanName} : \"${checkIn.note}\" (~${checkIn.remainingMinutes} min)",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = {
                                        try {
                                            val gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode("${checkIn.parkName} Rennes"))
                                            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                            context.startActivity(mapIntent)
                                        } catch (e: Exception) {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode("${checkIn.parkName} Rennes"))))
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Rejoindre", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth().testTag("live_park_checkins_empty_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🌳", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "En balade dans les parcs",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Aucun toutou n'est actuellement signalé en balade. Faites votre Check-in en un clic pour prévenir les copains du secteur !",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // En-tête Météo canino-sensible avancée + Lieux couverts + Passeport & Mode Une Main
        item {
            CanineWeatherCard(
                weather = canineWeather,
                onOpenPawExplainer = onOpenPawExplainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            RainyIndoorSpotsCard()
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenParkPassport,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f, fill = true)
                        .widthIn(min = 140.dp)
                        .heightIn(min = 48.dp)
                        .testTag("map_open_passport_button")
                ) {
                    Text("🛂 Passeport (${parkStamps.values.sum()})", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                }
                Button(
                    onClick = onOpenOneHandWalkMode,
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f, fill = true)
                        .widthIn(min = 140.dp)
                        .heightIn(min = 48.dp)
                        .testTag("map_open_one_hand_button")
                ) {
                    Text("🦮 Laisse en main", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                }
            }
        }

        // CARTE INTERACTIVE GOOGLE MAPS & PLAY SERVICES (CANVAS AVEC MAÎTRES & PARCS)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Projection géographique dynamique avec zoom autour de la position utilisateur
                    val baseSpanLat = 0.07 / mapZoom
                    val baseSpanLon = 0.08 / mapZoom
                    val minLat = userLatitude - baseSpanLat * 0.5
                    val maxLat = userLatitude + baseSpanLat * 0.5
                    val minLon = userLongitude - baseSpanLon * 0.5
                    val maxLon = userLongitude + baseSpanLon * 0.5

                    // Carte stylisée Canvas
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val w = size.width
                                    val h = size.height

                                    fun projX(lon: Double): Float =
                                        (((lon - minLon) / (maxLon - minLon)).toFloat() * w).coerceIn(12f, w - 12f)
                                    fun projY(lat: Double): Float =
                                        ((1f - ((lat - minLat) / (maxLat - minLat)).toFloat()) * h).coerceIn(12f, h - 12f)

                                    // 0. Détection prioritaire des chiens en balade (Check-ins actifs)
                                    if (mapTargetFilter == MapTargetFilter.CHECK_INS || mapTargetFilter == MapTargetFilter.TOUT || mapTargetFilter == MapTargetFilter.PARCS) {
                                        var closestCheckIn: DogWalkCheckIn? = null
                                        var minDistCheckIn = 48f
                                        liveParkCheckIns.forEach { checkIn ->
                                            val cx = projX(checkIn.longitude)
                                            val cy = projY(checkIn.latitude)
                                            val dist = kotlin.math.hypot(offset.x - cx, offset.y - cy)
                                            if (dist < minDistCheckIn) {
                                                minDistCheckIn = dist
                                                closestCheckIn = checkIn
                                            }
                                        }
                                        if (closestCheckIn != null) {
                                            selectedCheckInForMap = closestCheckIn
                                            selectedCollectiveWalkForMap = null
                                            selectedProfileForMap = null
                                            return@detectTapGestures
                                        }
                                    }

                                    // 0b. Détection des balades de meute / balades communes
                                    if (mapTargetFilter == MapTargetFilter.MEUTE || mapTargetFilter == MapTargetFilter.TOUT || mapTargetFilter == MapTargetFilter.CHECK_INS) {
                                        var closestWalk: CollectiveWalk? = null
                                        var minDistWalk = 48f
                                        collectiveWalks.forEach { walk ->
                                            val wx = projX(walk.longitude)
                                            val wy = projY(walk.latitude)
                                            val dist = kotlin.math.hypot(offset.x - wx, offset.y - wy)
                                            if (dist < minDistWalk) {
                                                minDistWalk = dist
                                                closestWalk = walk
                                            }
                                        }
                                        if (closestWalk != null) {
                                            selectedCollectiveWalkForMap = closestWalk
                                            selectedCheckInForMap = null
                                            selectedProfileForMap = null
                                            return@detectTapGestures
                                        }
                                    }

                                    // 1. Détection des maîtres à proximité si activés
                                    if (mapTargetFilter == MapTargetFilter.MAITRES || mapTargetFilter == MapTargetFilter.TOUT) {
                                        var closestP: DatingProfile? = null
                                        var minDistP = 42f
                                        geolocatedProfiles.forEach { gp ->
                                            val px = projX(gp.longitude)
                                            val py = projY(gp.latitude)
                                            val dist = kotlin.math.hypot(offset.x - px, offset.y - py)
                                            if (dist < minDistP) {
                                                minDistP = dist
                                                closestP = gp.profile
                                            }
                                        }
                                        if (closestP != null) {
                                            selectedProfileForMap = closestP
                                            selectedCheckInForMap = null
                                            selectedCollectiveWalkForMap = null
                                            return@detectTapGestures
                                        }
                                    }

                                    // 2. Détection des parcs canins si activés
                                    if (mapTargetFilter == MapTargetFilter.PARCS || mapTargetFilter == MapTargetFilter.TOUT) {
                                        var closestS: DogParkSpot? = null
                                        var minDistS = 42f
                                        filteredSpots.forEach { spot ->
                                            val px = projX(spot.longitude)
                                            val py = projY(spot.latitude)
                                            val dist = kotlin.math.hypot(offset.x - px, offset.y - py)
                                            if (dist < minDistS) {
                                                minDistS = dist
                                                closestS = spot
                                            }
                                        }
                                        if (closestS != null) {
                                            selectedCollectiveWalkForMap = null
                                            onSelectSpot(closestS!!)
                                        }
                                    }
                                }
                            }
                    ) {
                        val w = size.width
                        val h = size.height

                        fun projX(lon: Double): Float =
                            (((lon - minLon) / (maxLon - minLon)).toFloat() * w).coerceIn(12f, w - 12f)
                        fun projY(lat: Double): Float =
                            ((1f - ((lat - minLat) / (maxLat - minLat)).toFloat()) * h).coerceIn(12f, h - 12f)

                        // Fond de carte
                        drawRect(color = Color(0xFFF2F6F4))

                        // Tracé stylisé de la Vilaine
                        val riverPath = androidx.compose.ui.graphics.Path().apply {
                            val rStart = projY(48.106)
                            val rMid = projY(48.110)
                            val rEnd = projY(48.113)
                            moveTo(0f, rStart)
                            cubicTo(w * 0.35f, rMid, w * 0.65f, rMid, w, rEnd)
                        }
                        drawPath(
                            path = riverPath,
                            color = Color(0xFFB3E5FC),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 14f)
                        )

                        // Canal d'Ille (venant du nord)
                        val canalPath = androidx.compose.ui.graphics.Path().apply {
                            val cStart = projX(-1.682)
                            val cEnd = projX(-1.678)
                            moveTo(cStart, 0f)
                            cubicTo(cStart + 20f, h * 0.30f, cEnd, h * 0.45f, cEnd, h * 0.55f)
                        }
                        drawPath(
                            path = canalPath,
                            color = Color(0xFFB3E5FC),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 10f)
                        )

                        // Itinéraire balisé sélectionné
                        selectedRoute?.let { route ->
                            if (route.waypoints.size > 1) {
                                val routePath = androidx.compose.ui.graphics.Path()
                                route.waypoints.forEachIndexed { i, wp ->
                                    val nx = projX(wp.second)
                                    val ny = projY(wp.first)
                                    if (i == 0) routePath.moveTo(nx, ny) else routePath.lineTo(nx, ny)
                                }
                                drawPath(
                                    path = routePath,
                                    color = Color(0xFFE65100),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                                        width = 6f,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                                    )
                                )
                            }
                        }

                        // 1. Repères des parcs (si activés)
                        if (mapTargetFilter == MapTargetFilter.PARCS || mapTargetFilter == MapTargetFilter.TOUT) {
                            filteredSpots.forEach { spot ->
                                val spotX = projX(spot.longitude)
                                val spotY = projY(spot.latitude)
                                val isFav = favoriteSpotIds.contains(spot.id)

                                if (isFav) {
                                    drawCircle(
                                        color = Color(0xFFFFB300).copy(alpha = 0.45f),
                                        radius = 24f,
                                        center = Offset(spotX, spotY)
                                    )
                                    drawCircle(
                                        color = Color(0xFFFF8F00),
                                        radius = 24f,
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f),
                                        center = Offset(spotX, spotY)
                                    )
                                }

                                drawCircle(
                                    color = Color(spot.type.badgeColorHex).copy(alpha = 0.25f),
                                    radius = 16f,
                                    center = Offset(spotX, spotY)
                                )
                                drawCircle(
                                    color = if (isFav) Color(0xFFFF8F00) else Color(spot.type.badgeColorHex),
                                    radius = 8f,
                                    center = Offset(spotX, spotY)
                                )
                            }
                        }

                        // 2. Repères des Maîtres & Chiens à proximité (si activés)
                        if (mapTargetFilter == MapTargetFilter.MAITRES || mapTargetFilter == MapTargetFilter.TOUT) {
                            geolocatedProfiles.forEach { gp ->
                                val px = projX(gp.longitude)
                                val py = projY(gp.latitude)
                                val isSelected = selectedProfileForMap?.id == gp.profile.id
                                val hasRibbon = gp.profile.dog.yellowRibbon != YellowRibbonStatus.TRES_SOCIABLE

                                if (isSelected) {
                                    drawCircle(
                                        color = Color(0xFFFF6F00).copy(alpha = 0.35f),
                                        radius = 32f,
                                        center = Offset(px, py)
                                    )
                                    drawCircle(
                                        color = Color(0xFFFF6F00),
                                        radius = 32f,
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.5f),
                                        center = Offset(px, py)
                                    )
                                }

                                // Halo du maître
                                drawCircle(
                                    color = if (hasRibbon) Color(0xFFFFD54F).copy(alpha = 0.40f) else Color(0xFFFF5722).copy(alpha = 0.25f),
                                    radius = 20f,
                                    center = Offset(px, py)
                                )

                                // Point principal
                                drawCircle(
                                    color = if (hasRibbon) Color(0xFFFBC02D) else Color(0xFFFF5722),
                                    radius = 10f,
                                    center = Offset(px, py)
                                )

                                // Point blanc central
                                drawCircle(
                                    color = Color.White,
                                    radius = 4f,
                                    center = Offset(px, py)
                                )
                            }
                        }

                        // 2b. Repères des Chiens EN BALADE MAINTENANT (Check-ins actifs via Google Location)
                        if (mapTargetFilter == MapTargetFilter.CHECK_INS || mapTargetFilter == MapTargetFilter.TOUT || mapTargetFilter == MapTargetFilter.PARCS) {
                            liveParkCheckIns.forEach { checkIn ->
                                val cx = projX(checkIn.longitude)
                                val cy = projY(checkIn.latitude)
                                val isSelected = selectedCheckInForMap?.id == checkIn.id
                                val isMyCheckIn = activeParkCheckIn?.id == checkIn.id

                                // Onde verte radar de balade
                                drawCircle(
                                    color = if (isMyCheckIn) Color(0xFF00E676).copy(alpha = 0.40f) else Color(0xFF4CAF50).copy(alpha = 0.30f),
                                    radius = if (isSelected) 36f else 26f,
                                    center = Offset(cx, cy)
                                )
                                // Anneau extérieur vert émeraude
                                drawCircle(
                                    color = if (isMyCheckIn) Color(0xFF00C853) else Color(0xFF2E7D32),
                                    radius = if (isSelected) 36f else 26f,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.5f),
                                    center = Offset(cx, cy)
                                )
                                // Disque blanc de contraste
                                drawCircle(
                                    color = Color.White,
                                    radius = 14f,
                                    center = Offset(cx, cy)
                                )
                                // Disque intérieur vert
                                drawCircle(
                                    color = if (isMyCheckIn) Color(0xFF00C853) else Color(0xFF2E7D32),
                                    radius = 8.5f,
                                    center = Offset(cx, cy)
                                )
                                // Point blanc central
                                drawCircle(
                                    color = Color.White,
                                    radius = 3.5f,
                                    center = Offset(cx, cy)
                                )
                            }
                        }

                        // 2c. Repères des Balades de Meute / Balades Communes
                        if (mapTargetFilter == MapTargetFilter.MEUTE || mapTargetFilter == MapTargetFilter.TOUT || mapTargetFilter == MapTargetFilter.CHECK_INS) {
                            collectiveWalks.forEach { walk ->
                                val wx = projX(walk.longitude)
                                val wy = projY(walk.latitude)
                                val isSelected = selectedCollectiveWalkForMap?.id == walk.id
                                val isParticipant = walk.registeredUserIds.contains(userProfile.id) || walk.organizerId == userProfile.id

                                // Anneau d'onde pourpre
                                drawCircle(
                                    color = if (isParticipant) Color(0xFF7C4DFF).copy(alpha = 0.40f) else Color(0xFF651FFF).copy(alpha = 0.25f),
                                    radius = if (isSelected) 36f else 26f,
                                    center = Offset(wx, wy)
                                )
                                // Anneau extérieur violet
                                drawCircle(
                                    color = if (isParticipant) Color(0xFF651FFF) else Color(0xFF7C4DFF),
                                    radius = if (isSelected) 36f else 26f,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.5f),
                                    center = Offset(wx, wy)
                                )
                                // Disque blanc de contraste
                                drawCircle(
                                    color = Color.White,
                                    radius = 14f,
                                    center = Offset(wx, wy)
                                )
                                // Disque intérieur violet
                                drawCircle(
                                    color = Color(0xFF651FFF),
                                    radius = 8.5f,
                                    center = Offset(wx, wy)
                                )
                                // Point blanc central
                                drawCircle(
                                    color = Color.White,
                                    radius = 3.5f,
                                    center = Offset(wx, wy)
                                )
                            }
                        }

                        // 3. Repère GPS de l'utilisateur (Play Services Location)
                        val userCenterX = projX(userLongitude)
                        val userCenterY = projY(userLatitude)

                        // Anneau d'onde GPS
                        drawCircle(
                            color = Color(0xFF1976D2).copy(alpha = 0.25f),
                            radius = 26f,
                            center = Offset(userCenterX, userCenterY)
                        )
                        drawCircle(
                            color = Color(0xFF2979FF),
                            radius = 9f,
                            center = Offset(userCenterX, userCenterY)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 4f,
                            center = Offset(userCenterX, userCenterY)
                        )
                    }

                    // En-tête : Sélecteur de filtres (Maîtres, Parcs, Tout)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.95f),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MapTargetFilter.entries.forEach { filter ->
                                val isSel = mapTargetFilter == filter
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                    modifier = Modifier.clickable { mapTargetFilter = filter }
                                ) {
                                    Text(
                                        text = "${filter.emoji} ${filter.label}",
                                        fontSize = 10.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Contrôles de zoom en haut à droite
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.95f),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .size(34.dp)
                                .clickable {
                                    mapZoom = (mapZoom + 0.3f).coerceAtMost(2.5f)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.95f),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .size(34.dp)
                                .clickable {
                                    mapZoom = (mapZoom - 0.3f).coerceAtLeast(0.6f)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("−", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    // Bas gauche : Bouton "Ma position GPS" (Play Services)
                    FilledTonalButton(
                        onClick = onRequestLocation,
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color.White.copy(alpha = 0.95f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "Position GPS",
                            tint = Color(0xFF1976D2),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Ma Position",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1976D2)
                        )
                    }

                    // Centre bas : Bouton Check-in Balade (Google Location)
                    Button(
                        onClick = { isCheckInModalOpen = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeParkCheckIn != null) Color(0xFF2E7D32) else DogTealSecondary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                            .testTag("map_checkin_button")
                    ) {
                        Text(
                            text = if (activeParkCheckIn != null) "🟢 En balade (${activeParkCheckIn.remainingMinutes}m)" else "📍 Check-in 🐾",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Bas droite : Bouton Ouvrir Google Maps
                    FilledTonalButton(
                        onClick = {
                            GoogleMapsHelper.openAreaMap(
                                context = context,
                                latitude = userLatitude,
                                longitude = userLongitude,
                                query = "parc canin rennes"
                            )
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color.White.copy(alpha = 0.95f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Map, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Google Maps 🗺️", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // LÉGENDE DE LA CARTE INTERACTIVE
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("map_legend_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🗺️ Légende de la carte",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("🔵 Votre position GPS", fontSize = 12.sp)
                        Text("🟠 Membre sociable", fontSize = 12.sp)
                        Text("🟡 Ruban Jaune (besoin d'espace)", fontSize = 12.sp)
                        Text("🟢 En balade maintenant", fontSize = 12.sp)
                        Text("🟣 Balade de meute", fontSize = 12.sp)
                        Text("🌳 Parc canin / ⭐ Favori", fontSize = 12.sp)
                        Text("〰️ Itinéraire balisé", fontSize = 12.sp)
                    }
                }
            }
        }

        // CARTE DE DÉTAIL DU CHIEN EN BALADE SÉLECTIONNÉ SUR LA CARTE
        selectedCheckInForMap?.let { checkIn ->
            val dist = LocationHelper.calculateDistanceKm(userLatitude, userLongitude, checkIn.latitude, checkIn.longitude)
            val distText = if (dist < 1.0) "${(dist * 1000).toInt()} m" else "$dist km"
            val isMyCheckIn = activeParkCheckIn?.id == checkIn.id

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, DogTealSecondary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("map_checkin_detail_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .background(DogTealSecondary, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isMyCheckIn) "🟢 VOTRE CHECK-IN ACTIF" else "🟢 EN BALADE MAINTENANT",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogTealSecondary
                                )
                            }
                            IconButton(onClick = { selectedCheckInForMap = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Fermer", modifier = Modifier.size(16.dp))
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🐾", fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${checkIn.dogName} (${checkIn.dogBreed})",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Maître : ${checkIn.humanName} • 📍 ${checkIn.parkName} (à $distText)",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "\"${checkIn.note}\"",
                                    fontSize = 12.sp,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "⏱️ Reste ~${checkIn.remainingMinutes} min sur place",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DogTealSecondary
                                    )
                                    if (checkIn.isGoogleLocationVerified) {
                                        Text(
                                            text = "🛰️ Position Google certifiée",
                                            fontSize = 10.sp,
                                            color = DogTealSecondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val gmmIntentUri = Uri.parse("geo:${checkIn.latitude},${checkIn.longitude}?q=" + Uri.encode("${checkIn.parkName} Rennes"))
                                    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                    context.startActivity(mapIntent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Rejoindre (GPS Maps)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            if (isMyCheckIn) {
                                OutlinedButton(
                                    onClick = {
                                        onStopParkCheckIn()
                                        selectedCheckInForMap = null
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                                    border = BorderStroke(1.dp, Color(0xFFC62828)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Terminer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // CARTE DE DÉTAIL DE LA BALADE DE MEUTE SÉLECTIONNÉE SUR LA CARTE
        selectedCollectiveWalkForMap?.let { walk ->
            val isParticipant = walk.registeredUserIds.contains(userProfile.id) || walk.organizerId == userProfile.id
            val isFull = walk.registeredUserIds.size >= walk.maxDogs
            val dist = LocationHelper.calculateDistanceKm(userLatitude, userLongitude, walk.latitude, walk.longitude)
            val distText = if (dist < 1.0) "${(dist * 1000).toInt()} m" else "$dist km"

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, Color(0xFF7C4DFF)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("map_collective_walk_detail_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🐕‍🦺", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "BALADE DE MEUTE • ${walk.dateTimeDisplay}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF7C4DFF)
                                )
                            }
                            IconButton(onClick = { selectedCollectiveWalkForMap = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Fermer", modifier = Modifier.size(16.dp))
                            }
                        }

                        Text(
                            text = walk.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "📍 ${walk.locationName} (${walk.sector}) • à $distText",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (walk.description.isNotBlank()) {
                            Text(
                                text = walk.description,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (walk.registeredDogNames.isNotEmpty()) {
                            Text(
                                text = "🐾 Chiens inscrits : ${walk.registeredDogNames.joinToString(", ")}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isParticipant) {
                                OutlinedButton(
                                    onClick = { onLeaveCollectiveWalk(walk.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Se désinscrire", fontSize = 11.sp)
                                }
                            } else {
                                Button(
                                    onClick = { onJoinCollectiveWalk(walk.id) },
                                    enabled = !isFull,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C4DFF)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (isFull) "Complet" else "Rejoindre la meute 🐾", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            FilledTonalButton(
                                onClick = {
                                    onNavigateToCollectiveWalks()
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Chat (${collectiveChatMessages[walk.id]?.size ?: 0})", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // CARTE DE DÉTAIL DU MAÎTRE SÉLECTIONNÉ SUR LA CARTE
        selectedProfileForMap?.let { selected ->
            val coords = LocationHelper.getProfileCoordinates(selected.human.latitude, selected.human.longitude, selected.id)
            val dist = LocationHelper.calculateDistanceKm(userLatitude, userLongitude, coords.first, coords.second)
            val distText = if (dist < 1.0) "${(dist * 1000).toInt()} m" else "$dist km"
            val photoModel = selected.allCardPhotos.firstOrNull()?.first ?: selected.selfieDuoPhotoUri ?: selected.human.selfieDuoPhotoUri ?: selected.dog.photoUris.firstOrNull()

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AsyncImage(
                                    model = photoModel,
                                    contentDescription = selected.dog.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                )
                                Column {
                                    Text(
                                        text = "${selected.human.name} & ${selected.dog.name} 🐕",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "${selected.dog.displayBreed} • ${selected.dog.displayAge} • 📍 à $distText de vous",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = { selectedProfileForMap = null },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Fermer", modifier = Modifier.size(18.dp))
                            }
                        }

                        // Ruban Jaune si réactif
                        if (selected.dog.yellowRibbon != YellowRibbonStatus.TRES_SOCIABLE) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFFF9C4),
                                border = BorderStroke(1.dp, Color(0xFFFBC02D))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text("🎗️ ${selected.dog.yellowRibbon.emoji} ${selected.dog.yellowRibbon.label}", fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7F6000))
                                    Text(selected.dog.yellowRibbon.description, fontSize = 10.sp, lineHeight = 13.sp, color = Color(0xFF7F6000), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }

                        // Boutons d'action pour la rencontre
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onProposeWalk(selected) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("🐾 Proposer rencontre", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            FilledTonalButton(
                                onClick = {
                                    GoogleMapsHelper.openNavigation(
                                        context = context,
                                        latitude = coords.first,
                                        longitude = coords.second,
                                        label = "${selected.human.name} & ${selected.dog.name}"
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Itinéraire Maps", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // SECTION RENCONTRES : MAÎTRES À PROXIMITÉ (PLAY SERVICES & GPS)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🐕 Maîtres à proximité pour balades (${geolocatedProfiles.size}) :",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                if (selectedRadiusKm != null) {
                    Text(
                        text = "Rayon < ${selectedRadiusKm!!.toInt()} km",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedRadiusKm == null,
                        onClick = { selectedRadiusKm = null },
                        label = { Text("Tous (${nearbyProfiles.size})", fontSize = 11.sp) }
                    )
                }
                listOf(1.0, 3.0, 5.0, 10.0).forEach { radius ->
                    item {
                        FilterChip(
                            selected = selectedRadiusKm == radius,
                            onClick = {
                                selectedRadiusKm = if (selectedRadiusKm == radius) null else radius
                            },
                            label = { Text("< ${radius.toInt()} km", fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        // CARTE HORIZONTALE DES DUOS MAÎTRE + CHIEN À PROXIMITÉ
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(geolocatedProfiles) { gp ->
                    val distText = if (gp.distanceKm < 1.0) "${(gp.distanceKm * 1000).toInt()} m" else "${gp.distanceKm} km"
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .width(220.dp)
                            .clickable { selectedProfileForMap = gp.profile }
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val duoPhoto = gp.profile.allCardPhotos.firstOrNull()?.first ?: gp.profile.selfieDuoPhotoUri ?: gp.profile.human.selfieDuoPhotoUri ?: gp.profile.dog.photoUris.firstOrNull()
                                AsyncImage(
                                    model = duoPhoto,
                                    contentDescription = gp.profile.dog.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                )
                                Column {
                                    Text(
                                        text = "${gp.profile.human.name} & ${gp.profile.dog.name}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        lineHeight = 15.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "📍 à $distText",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "${gp.profile.dog.displayBreed} • ${gp.profile.dog.displayAge}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { onProposeWalk(gp.profile) },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 36.dp)
                                ) {
                                    Text("Rencontrer", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                                }
                                IconButton(
                                    onClick = {
                                        GoogleMapsHelper.openNavigation(
                                            context = context,
                                            latitude = gp.latitude,
                                            longitude = gp.longitude,
                                            label = "${gp.profile.human.name} & ${gp.profile.dog.name}"
                                        )
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Navigation,
                                        contentDescription = "Itinéraire Maps",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Filtres par type de spot & Favoris
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filtrer les espaces canins :",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                if (favoriteSpotIds.isNotEmpty() || favoriteRouteIds.isNotEmpty()) {
                    Text(
                        text = "⭐ ${favoriteSpotIds.size + favoriteRouteIds.size} favori(s)",
                        fontSize = 11.sp,
                        color = Color(0xFFE65100),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Chip Favoris
                item {
                    val totalFavs = favoriteSpotIds.size + favoriteRouteIds.size
                    FilterChip(
                        selected = isFavoritesOnlyFilter,
                        onClick = {
                            isFavoritesOnlyFilter = !isFavoritesOnlyFilter
                            if (isFavoritesOnlyFilter) selectedFilter = null
                        },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (isFavoritesOnlyFilter) "⭐" else "☆", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Mes Favoris ($totalFavs)",
                                    fontSize = 11.sp,
                                    fontWeight = if (isFavoritesOnlyFilter) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFFF8E1),
                            selectedLabelColor = Color(0xFFE65100)
                        )
                    )
                }
                // Chip Tous
                item {
                    FilterChip(
                        selected = !isFavoritesOnlyFilter && selectedFilter == null,
                        onClick = {
                            isFavoritesOnlyFilter = false
                            selectedFilter = null
                        },
                        label = { Text("Tous les spots (${spots.size})", fontSize = 11.sp) }
                    )
                }
                items(SpotType.entries) { type ->
                    val isSel = !isFavoritesOnlyFilter && selectedFilter == type
                    FilterChip(
                        selected = isSel,
                        onClick = {
                            isFavoritesOnlyFilter = false
                            selectedFilter = if (isSel) null else type
                        },
                        label = { Text("${type.emoji} ${type.label}", fontSize = 11.sp) }
                    )
                }
            }
        }

        // Empty state lorsque le filtre favoris ne renvoie aucun résultat
        if (isFavoritesOnlyFilter && filteredSpots.isEmpty() && filteredRoutes.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("⭐", fontSize = 36.sp)
                        Text(
                            text = "Aucun parc ou itinéraire en favori",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Cliquez sur l'étoile ⭐ présente sur n'importe quel parc ou parcours pour l'enregistrer directement et le retrouver ici en un clin d'œil !",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { isFavoritesOnlyFilter = false },
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Découvrir tous les espaces canins", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // LISTE DES ITINÉRAIRES BALISÉS DE BALADE
        if (filteredRoutes.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isFavoritesOnlyFilter) "🥾 Vos Itinéraires favoris :" else "🥾 Itinéraires balisés à Rennes :",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "${filteredRoutes.size} parcours",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(filteredRoutes) { route ->
                val isSelected = selectedRoute?.id == route.id
                val isRouteFav = favoriteRouteIds.contains(route.id)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) DogAmberLight.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, if (isSelected) DogAmberTertiary else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedRoute = if (isSelected) null else route
                        }
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Text(
                                    text = route.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${route.distanceKm} km • ~${route.durationMinutes} min",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = {
                                        onToggleFavoriteRoute(route.id)
                                        Toast.makeText(
                                            context,
                                            if (isRouteFav) "Itinéraire retiré des favoris" else "Itinéraire enregistré dans vos favoris ⭐",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isRouteFav) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                        contentDescription = if (isRouteFav) "Retirer des favoris" else "Ajouter aux favoris",
                                        tint = if (isRouteFav) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = "📍 ${route.sector} • Difficulté : ${route.difficulty} • ⭐ ${String.format(java.util.Locale.FRENCH, "%.1f", route.rating)}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = route.highlights,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (route.hasWaterPoint) {
                                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE1F5FE)) {
                                    Text("💧 Eau", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0277BD), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                            if (route.hasShade) {
                                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE8F5E9)) {
                                    Text("🌳 Ombragé", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                            if (route.isOffLeash) {
                                Surface(shape = RoundedCornerShape(8.dp), color = DogCoralLight) {
                                    Text("🐕 Sans laisse", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DogCoralDark, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                Text("🌧️ Sol : ${route.mudLevel}", fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { onOpenRouteReview(route) }
                            ) {
                                Text("⭐ Noter / Avis (${route.reviewCount})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(
                                onClick = {
                                    val uri = Uri.parse("geo:${route.startLatitude},${route.startLongitude}?q=${Uri.encode(route.name)}")
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                }
                            ) {
                                Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Démarrer le parcours GPS", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // LISTE DES PARCS & CANIPARCS
        if (filteredSpots.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isFavoritesOnlyFilter) "⭐ Vos Parcs favoris (${filteredSpots.size}) :" else "🌳 Fiches des Parcs & Caniparcs (${filteredSpots.size}) :",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            items(filteredSpots) { spot ->
                val isSpotFav = favoriteSpotIds.contains(spot.id)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectSpot(spot) }
                        .testTag("spot_card_${spot.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Text(spot.type.emoji, fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = spot.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    lineHeight = 18.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(spot.type.badgeColorHex).copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = spot.type.label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(spot.type.badgeColorHex),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = {
                                        onToggleFavoriteSpot(spot.id)
                                        Toast.makeText(
                                            context,
                                            if (isSpotFav) "Parc retiré des favoris" else "Parc enregistré dans vos favoris ⭐",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSpotFav) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                        contentDescription = if (isSpotFav) "Retirer des favoris" else "Ajouter aux favoris",
                                        tint = if (isSpotFav) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                    Text(
                        text = "📍 ${spot.sector} • ⭐ ${spot.rating} (${spot.reviewCount} avis de toutous)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = spot.shortDesc,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Tags équipements
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (spot.isOffLeashAllowed) {
                            AssistChip(
                                onClick = {},
                                label = { Text("🐾 Sans laisse", fontSize = 10.sp) },
                                modifier = Modifier.heightIn(min = 32.dp)
                            )
                        } else {
                            AssistChip(
                                onClick = {},
                                label = { Text("🦮 Laisse requise", fontSize = 10.sp) },
                                modifier = Modifier.heightIn(min = 32.dp)
                            )
                        }
                        if (spot.isEnclosed) {
                            AssistChip(
                                onClick = {},
                                label = { Text("🛡️ Clôturé", fontSize = 10.sp) },
                                modifier = Modifier.heightIn(min = 32.dp)
                            )
                        }
                        if (spot.hasWaterPoint) {
                            AssistChip(
                                onClick = {},
                                label = { Text("💧 Point d'eau", fontSize = 10.sp) },
                                modifier = Modifier.heightIn(min = 32.dp)
                            )
                        }
                        if (spot.hasAgility) {
                            AssistChip(
                                onClick = {},
                                label = { Text("🎪 Agility", fontSize = 10.sp) },
                                modifier = Modifier.heightIn(min = 32.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                GoogleMapsHelper.openNavigation(
                                    context = context,
                                    latitude = spot.latitude,
                                    longitude = spot.longitude,
                                    label = spot.name
                                )
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("spot_navigate_btn_${spot.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Directions,
                                contentDescription = "Itinéraire Google Maps vers ${spot.name}",
                                tint = DogTealSecondary
                            )
                        }
                        TextButton(onClick = { onSelectSpot(spot) }) {
                            Text("Voir détails & avis", fontSize = 11.sp)
                        }
                        Button(
                            onClick = { onCreateWalkAtSpot(spot) },
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Text("Balade collective ici", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // #11 Traceur GPS, #14 Générateur de boucle, #12 Waze des Maîtres, #13 Vigilance saisonnière & #15 Défis mensuels
        item {
            LiveGpsWalkTrackerCard(
                activeDogName = userProfile.activeWalkDog?.name ?: userProfile.dogName.ifBlank { "Mon chien" },
                recentTracks = walkGpsTracks,
                onSaveTrack = onSaveWalkGpsTrack
            )
        }
        item {
            CustomLoopGeneratorCard(
                onStartWalkWithSuggestion = { spotName ->
                    onStartParkCheckIn(spotName, 35, "Boucle sur mesure DogDate 🧭", userLatitude, userLongitude, false, null)
                    Toast.makeText(context, "Check-in lancé à $spotName 📍", Toast.LENGTH_SHORT).show()
                }
            )
        }
        item {
            WazeMapReportsSection(
                reports = wazeReports,
                onAddReport = onAddWazeMapReport,
                onConfirmReport = onConfirmWazeMapReport
            )
        }
        item {
            SeasonalVigilanceSection()
        }
        item {
            MonthlyChallengesSection(challenges = monthlyChallenges)
        }
    }
    }

    if (isCheckInModalOpen) {
        GoogleWalkCheckInDialog(
            userDogName = userProfile.dogName.ifBlank { "mon toutou" },
            initialLatitude = userLatitude,
            initialLongitude = userLongitude,
            onDismiss = { isCheckInModalOpen = false },
            onConfirmCheckIn = { park, duration, note, lat, lon, isGoogle, distMeters ->
                onStartParkCheckIn(park, duration, note, lat, lon, isGoogle, distMeters)
                isCheckInModalOpen = false
            }
        )
    }
}

// ==============================================================================
// 2. VUE BALADES COLLECTIVES & CHAT DE GROUPE
// ==============================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CollectiveWalksContent(
    walks: List<CollectiveWalk>,
    currentUserId: String,
    userDogName: String,
    onJoin: (String) -> Unit,
    onLeave: (String) -> Unit,
    onOpenChat: (CollectiveWalk) -> Unit,
    onOpenCreateWalk: () -> Unit,
    onOpenRibbonExplainer: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("collective_walks_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // En-tête avec appel à l'action
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = DogCoralLight.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("🐕‍🦺 Sorties de Meute à Rennes", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DogCoralDark)
                            Text("Socialisez votre chien et partagez un moment convivial", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = onOpenCreateWalk,
                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Créer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Bandeau Ruban Jaune
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFFFDE7),
                        border = BorderStroke(1.dp, Color(0xFFF57F17).copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenRibbonExplainer() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🎗️", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Code de bonne conduite : respect du Ruban Jaune pour les chiens sensibles (Cliquez pour en savoir plus)",
                                fontSize = 11.sp,
                                color = Color(0xFFE65100),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Prochaines balades collectives programmées (${walks.size}) :",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        items(walks) { walk ->
            val isUserRegistered = walk.registeredUserIds.contains(currentUserId)
            val isFull = walk.registeredUserIds.size >= walk.maxDogs && !isUserRegistered

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth().testTag("collective_walk_item_${walk.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Date & statut
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DogTealContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = DogTealDark, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(walk.dateTimeDisplay, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = DogTealDark)
                            }
                        }

                        // Jauge de participants
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isFull) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "${walk.registeredUserIds.size} / ${walk.maxDogs} chiens",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (isFull) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Titre & lieu
                    Text(text = walk.title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Place, contentDescription = null, tint = DogCoralPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "${walk.locationName} • ${walk.sector}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Text(text = walk.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)

                    // Organisateur & Chiens inscrits
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Organisé par ${walk.organizerName} & ${walk.organizerDogName} (${walk.organizerDogBreed})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (walk.registeredDogNames.isNotEmpty()) {
                                Text(
                                    text = "Toutous inscrits : ${walk.registeredDogNames.joinToString(", ")}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Rubans acceptés
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Rubans bienvenus : ", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        walk.acceptedRibbons.forEach { ribbon ->
                            Text(ribbon.emoji, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                    }

                    // Boutons d'action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Bouton Chat de groupe
                        OutlinedButton(
                            onClick = { onOpenChat(walk) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Chat groupe", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        // Bouton S'inscrire / Se désinscrire
                        if (isUserRegistered) {
                            OutlinedButton(
                                onClick = { onLeave(walk.id) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Text("Inscrit ✅ (Se désister)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { onJoin(walk.id) },
                                enabled = !isFull,
                                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Text(
                                    if (isFull) "Complet (8 max)" else "M'inscrire avec $userDogName",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==============================================================================
// 3. VUE VIGILANCE, DANGERS & SOS CHIEN PERDU
// ==============================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SafetyAlertsContent(
    dangerAlerts: List<DangerAlert>,
    lostDogAlerts: List<LostDogAlert>,
    onConfirmDanger: (String) -> Unit,
    onOpenReportDanger: () -> Unit,
    onOpenReportLostDog: () -> Unit,
    onMarkFound: (String) -> Unit,
    onOpenVetEmergencies: () -> Unit = {},
    onOpenPoisonGuide: () -> Unit = {},
    onOpenPoster: (LostDogAlert) -> Unit = {},
    wazeReports: List<WazeMapReport> = emptyList(),
    onAddWazeMapReport: (WazeReportType, String, String, String) -> Unit = { _, _, _, _ -> },
    onConfirmWazeMapReport: (String) -> Unit = {}
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("safety_alerts_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // SECTION 0 : URGENCES VÉTÉRINAIRES 24/7 RENNES
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFC62828)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenVetEmergencies() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Text("🚨", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Urgences Vétérinaires 24h/24 Rennes",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Text(
                                text = "SOS Vétérinaires, CHV Oniris, Cliniques de garde",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Button(
                        onClick = onOpenVetEmergencies,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFFC62828)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Voir ➔", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        // SECTION 0.5 : CENTRE ANTIPOISON VÉTÉRINAIRE CAPAE-OUEST
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFFEBEE),
                border = BorderStroke(1.5.dp, Color(0xFFC62828)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Text("⚠️", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Centre Anti-Poison Vétérinaire",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFFC62828)
                            )
                            Text(
                                text = "CAPAE-Ouest (Nantes/Rennes) • 02 40 68 77 40 (24/7)",
                                fontSize = 10.sp,
                                color = Color(0xFFB71C1C)
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:0240687740")
                                }
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 40.dp).testTag("btn_map_call_capae")
                        ) {
                            Icon(Icons.Default.PhoneInTalk, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Appeler", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onOpenPoisonGuide,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFC62828)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 40.dp).testTag("btn_map_poison_guide")
                        ) {
                            Text("Guide 📖", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                        }
                    }
                }
            }
        }
        // SECTION 1 : CHIENS PERDUS (URGENCES)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                border = BorderStroke(1.5.dp, Color(0xFFD32F2F)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🚨", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "SOS Toutou Rennes (Urgences)",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = Color(0xFFC62828)
                                )
                                Text("Avis de recherche de chiens égarés", fontSize = 11.sp, color = Color(0xFFB71C1C))
                            }
                        }
                        Button(
                            onClick = onOpenReportLostDog,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Signaler égaré", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Fiches des chiens perdus
        val activeLostDogs = lostDogAlerts.filter { !it.isFound }
        if (activeLostDogs.isNotEmpty()) {
            items(activeLostDogs) { lost ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, Color(0xFFD32F2F)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🐕", fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "${lost.alertType.emoji} ${lost.dogName} (${lost.breed})",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp,
                                        color = Color(0xFFC62828)
                                    )
                                    Text("Vu pour la dernière fois : ${lost.lastSeenTimeDisplay}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (lost.alertType == LostOrFoundType.PERDU) Color(0xFFD32F2F) else Color(0xFF0F766E)
                                ) {
                                    Text("${lost.alertType.label} • URGENT", color = Color.White, fontWeight = FontWeight.Black, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                                Text("📡 Rayon ${lost.radiusKm.toInt()} km", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                            }
                        }

                        if (!lost.photoUri.isNullOrBlank()) {
                            AsyncImage(
                                model = lost.photoUri,
                                contentDescription = "Photo de ${lost.dogName}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }

                        Text(text = "📍 Secteur : ${lost.lastSeenSector}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DogTealDark)
                        Text(text = lost.description, fontSize = 12.sp)
                        if (lost.distinctiveSigns.isNotBlank()) {
                            Text(text = "Signes distinctifs : ${lost.distinctiveSigns}", fontSize = 11.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Maître : ${lost.ownerName}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Tél : ${lost.ownerPhone}", fontSize = 11.sp, color = DogTealDark)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onOpenPoster(lost) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                                    border = BorderStroke(1.dp, Color(0xFFC62828)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("open_poster_button_${lost.id}")
                                ) {
                                    Text("Affiche 📄", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${lost.ownerPhone}"))
                                        context.startActivity(intent)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Appeler", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { onMarkFound(lost.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Retrouvé ?", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "✅ Aucun chien n'est actuellement signalé perdu à Rennes.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // SECTION 2 : SIGNALEMENT DE DANGERS EN DIRECT
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "⚠️ Vigilance Dangers en Temps Réel",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Chenilles, cyanobactéries, verre, appâts...",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onOpenReportDanger,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Signaler", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(dangerAlerts) { alert ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color(alert.type.badgeColorHex).copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth().testTag("danger_alert_item_${alert.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(alert.type.badgeColorHex).copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(alert.type.emoji, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = alert.type.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(alert.type.badgeColorHex)
                                )
                            }
                        }

                        Text(
                            text = alert.timestampDisplay,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(text = alert.title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "📍 ${alert.sector} • ${alert.locationDetails}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = DogTealDark
                    )
                    Text(text = alert.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Signalé par ${alert.authorName}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FilledTonalButton(
                            onClick = { onConfirmDanger(alert.id) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("👍 Vu / Confirmer (${alert.confirmationsCount})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            SeasonalVigilanceSection()
        }
        item {
            WazeMapReportsSection(
                reports = wazeReports,
                onAddReport = onAddWazeMapReport,
                onConfirmReport = onConfirmWazeMapReport
            )
        }
    }
}

// ==============================================================================
// 4. DIALOGUES (SPOT DETAIL, CHAT GROUPE, AJOUT BALADE, SIGNALEMENT, RUBAN)
// ==============================================================================

@Composable
fun DogSpotDetailDialog(
    spot: DogParkSpot,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {},
    onDismiss: () -> Unit,
    onCreateWalkHere: () -> Unit
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Text(spot.type.emoji, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(spot.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 20.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            onToggleFavorite()
                            Toast.makeText(
                                context,
                                if (isFavorite) "Parc retiré des favoris" else "Parc enregistré dans vos favoris ⭐",
                                Toast.LENGTH_SHORT
                            ).show()
                        }) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = if (isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
                                tint = if (isFavorite) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Fermer")
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(spot.type.badgeColorHex).copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "${spot.type.label} • ${spot.sector}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(spot.type.badgeColorHex),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isFavorite) Color(0xFFFFF8E1) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, if (isFavorite) Color(0xFFFFB300) else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.clickable {
                            onToggleFavorite()
                            Toast.makeText(
                                context,
                                if (isFavorite) "Parc retiré des favoris" else "Parc enregistré dans vos favoris ⭐",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isFavorite) "⭐" else "☆", fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isFavorite) "En favori" else "Favori",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isFavorite) Color(0xFFE65100) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text(text = spot.fullDesc, fontSize = 13.sp, lineHeight = 19.sp)

                // Équipements
                Text("Équipements & Règles sur place :", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (spot.isOffLeashAllowed) "✅" else "⚠️", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (spot.isOffLeashAllowed) "Chiens autorisés sans laisse (sous rappel)" else "Tenue en laisse obligatoire", fontSize = 12.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (spot.isEnclosed) "🛡️" else "🌳", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (spot.isEnclosed) "Espace 100% clôturé et sécurisé" else "Espace ouvert sur le parc", fontSize = 12.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (spot.hasWaterPoint) "💧" else "❌", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (spot.hasWaterPoint) "Point d'eau potable / fontaine disponible" else "Pas de point d'eau direct (apportez une gourde)", fontSize = 12.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (spot.hasAgility) "🎪" else "🐾", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (spot.hasAgility) "Agrès agility / troncs pour l'équilibre" else "Parcours naturel sans agrès", fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val uri = Uri.parse("geo:${spot.latitude},${spot.longitude}?q=${Uri.encode(spot.name)}")
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Itinéraire GPS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onCreateWalkHere,
                        colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text("Proposer balade ici", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CollectiveGroupChatDialog(
    walk: CollectiveWalk,
    currentUserId: String,
    currentUserName: String,
    currentUserDogName: String,
    messages: List<CollectiveChatMessage>,
    walkPolls: List<WalkPoll> = emptyList(),
    sharedWalkPhotos: List<SharedWalkPhoto> = emptyList(),
    onCreateWalkPoll: (String, String, List<String>) -> Unit = { _, _, _ -> },
    onVoteWalkPoll: (String, String) -> Unit = { _, _ -> },
    onAddSharedWalkPhoto: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onDismiss: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header du chat
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DogTealContainer)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "💬 Chat de la Meute : ${walk.title}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = DogTealDark,
                            maxLines = 2,
                            lineHeight = 18.sp,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${walk.dateTimeDisplay} • ${walk.registeredUserIds.size} maîtres connectés",
                            fontSize = 11.sp,
                            color = DogTealDark.copy(alpha = 0.8f)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                // Messages + Sondages & Album Photo partagé
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🐾 Salon de coordination de la balade collective. Échangez sur le point de rendez-vous exact et préparez les toutous !",
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    item {
                        CollectiveWalkPollsAndAlbumSection(
                            walk = walk,
                            currentUserId = currentUserId,
                            polls = walkPolls,
                            photos = sharedWalkPhotos,
                            onCreatePoll = onCreateWalkPoll,
                            onVotePoll = onVoteWalkPoll,
                            onAddSharedPhoto = onAddSharedWalkPhoto
                        )
                    }

                    items(messages) { msg ->
                        val isMe = msg.senderId == currentUserId
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 14.dp,
                                    topEnd = 14.dp,
                                    bottomStart = if (isMe) 14.dp else 2.dp,
                                    bottomEnd = if (isMe) 2.dp else 14.dp
                                ),
                                color = if (isMe) DogCoralPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    if (!isMe) {
                                        Text(
                                            text = "${msg.senderName} & ${msg.senderDogName} ${if (msg.isOrganizer) "⭐ (Orga)" else ""}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (msg.isOrganizer) DogAmberTertiary else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = msg.text,
                                        fontSize = 13.sp,
                                        color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = msg.timestampDisplay,
                                        fontSize = 9.sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth(),
                                        color = if (isMe) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Input bar
                Surface(
                    tonalElevation = 4.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("Écrire au groupe...", fontSize = 12.sp) },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.weight(1f),
                            maxLines = 3
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledIconButton(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    onSendMessage(inputText.trim())
                                    inputText = ""
                                }
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = DogCoralPrimary)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Envoyer")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreateCollectiveWalkDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, desc: String, loc: String, sector: String, dateTime: String, maxDogs: Int, ribbons: List<YellowRibbonStatus>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var locationName by remember { mutableStateOf("Parc des Gayeulles") }
    var sector by remember { mutableStateOf("Rennes (Gayeulles)") }
    var dateTime by remember { mutableStateOf("Samedi prochain • 15h00") }
    var description by remember { mutableStateOf("Petite balade conviviale et jeux d'eau.") }
    var maxDogs by remember { mutableStateOf(6) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("🐕‍🦺 Proposer une Balade de Meute", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Titre de la balade") },
                    placeholder = { Text("Ex: Ronde des toutous aux Prairies St-Martin") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = locationName,
                    onValueChange = { locationName = it },
                    label = { Text("Lieu et point de RDV") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = dateTime,
                    onValueChange = { dateTime = it },
                    label = { Text("Date et Heure") },
                    placeholder = { Text("Ex: Dimanche 14h30") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description & type de balade") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Nombre max de chiens : $maxDogs", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row {
                        IconButton(onClick = { if (maxDogs > 3) maxDogs-- }) { Text("➖", fontSize = 14.sp) }
                        IconButton(onClick = { if (maxDogs < 12) maxDogs++ }) { Text("➕", fontSize = 14.sp) }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Annuler") }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onCreate(title, description, locationName, sector, dateTime, maxDogs, listOf(YellowRibbonStatus.TRES_SOCIABLE, YellowRibbonStatus.SENSIBLE, YellowRibbonStatus.DISTANCE))
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary)
                    ) {
                        Text("Publier la sortie", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ReportDangerDialog(
    onDismiss: () -> Unit,
    onReport: (type: DangerType, title: String, sector: String, details: String, desc: String) -> Unit
) {
    var selectedType by remember { mutableStateOf(DangerType.CHENILLES_PROCESSIONNAIRES) }
    var title by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf("Rennes (Gayeulles)") }
    var locationDetails by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("⚠️ Signaler un Danger pour Toutous", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFC62828))

                Text("Type de danger :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(DangerType.entries) { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text("${type.emoji} ${type.label}", fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Titre du danger") },
                    placeholder = { Text("Ex: Chenilles au pied des pins") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = sector,
                    onValueChange = { sector = it },
                    label = { Text("Quartier / Secteur rennais") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = locationDetails,
                    onValueChange = { locationDetails = it },
                    label = { Text("Précision de l'emplacement") },
                    placeholder = { Text("Ex: Près du pont en bois de l'étang") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description & précautions") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Annuler") }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onReport(selectedType, title, sector, locationDetails, description)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                    ) {
                        Text("Alerter la communauté", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ReportLostDogDialog(
    userPhone: String,
    onDismiss: () -> Unit,
    onReport: (dogName: String, breed: String, sector: String, timeDisplay: String, desc: String, signs: String, phone: String, photoUri: String?, alertType: LostOrFoundType, radiusKm: Double) -> Unit
) {
    var alertType by remember { mutableStateOf(LostOrFoundType.PERDU) }
    var dogName by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("Berger Australien") }
    var sector by remember { mutableStateOf("Rennes (Gayeulles)") }
    var timeDisplay by remember { mutableStateOf("Aujourd'hui vers 14h") }
    var description by remember { mutableStateOf("") }
    var signs by remember { mutableStateOf("Porte un collier rouge avec médaille") }
    var phone by remember { mutableStateOf(userPhone.ifBlank { "06 " }) }
    var photoUri by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("🚨 SOS Animal Perdu / Trouvé", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFFC62828))
                Text("Alerte d'urgence envoyée dans un rayon de 5 km avec photo et contact rapide.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LostOrFoundType.entries.forEach { t ->
                        FilterChip(
                            selected = alertType == t,
                            onClick = { alertType = t },
                            label = { Text("${t.emoji} ${t.label}", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (photoUri != null) "Photo sélectionnée ✅" else "Ajouter une photo de l'animal 📸", fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = dogName,
                    onValueChange = { dogName = it },
                    label = { Text("Nom du chien (ou inconnu) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = breed,
                    onValueChange = { breed = it },
                    label = { Text("Race du chien") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = sector,
                    onValueChange = { sector = it },
                    label = { Text("Dernier endroit vu") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Téléphone de contact rapide *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = signs,
                    onValueChange = { signs = it },
                    label = { Text("Signes distinctifs & équipement") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description & comportement") },
                    placeholder = { Text("Ex: Apeuré par un bruit, ne pas courir après...") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Annuler") }
                    Button(
                        onClick = {
                            if (dogName.isNotBlank() && phone.isNotBlank()) {
                                onReport(dogName, breed, sector, timeDisplay, description, signs, phone, photoUri, alertType, 5.0)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                    ) {
                        Text("Lancer l'alerte SOS (5 km)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun YellowRibbonExplainerDialog(
    currentStatus: YellowRibbonStatus,
    onDismiss: () -> Unit,
    onSelectStatus: (YellowRibbonStatus) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🎗️", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Le Code du Ruban Jaune (Yellow Dog)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Text(
                    text = "Initié par le Yellow Dog Project mondial, ce code visuel aide les maîtres à communiquer bienveillamment les besoins de leur toutou lors des balades :",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Les 3 options
                YellowRibbonStatus.entries.forEach { status ->
                    val isSelected = currentStatus == status
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(status.badgeBgColorHex),
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, Color(status.ribbonColorHex)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectStatus(status) }
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(status.emoji, fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = status.label,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(status.ribbonColorHex)
                                )
                                Text(
                                    text = status.description,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (isSelected) {
                                Text("✅", fontSize = 16.sp)
                            }
                        }
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Fermer", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==============================================================================
// 5. VUE JOURNAL DE BORD (HISTORIQUE DES BALADES)
// ==============================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalkLogbookContent(
    logs: List<WalkLogEntry>,
    matches: List<MatchItem>,
    growthEntries: List<DogGrowthEntry> = emptyList(),
    dogName: String = "Mon chien",
    onOpenChat: (MatchItem) -> Unit,
    onOpenAddLog: () -> Unit,
    onEditReview: (WalkLogEntry) -> Unit,
    onDeleteLog: (String) -> Unit,
    onAddGrowthEntry: (String, Double, Int, String, String, String?) -> Unit = { _, _, _, _, _, _ -> }
) {
    val totalKm = remember(logs) {
        String.format(java.util.Locale.FRENCH, "%.1f", logs.sumOf { it.distanceKm })
    }
    val avgStars = remember(logs) {
        if (logs.isEmpty()) "5.0" else String.format(java.util.Locale.FRENCH, "%.1f", logs.map { it.starsRating }.average())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("walk_logbook_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // En-tête statistique
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("📖", fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Mon Journal de Bord",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = "Historique de vos balades canines & avis",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = onOpenAddLog,
                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("add_walk_log_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Noter balade", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Stat cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🐾 ${logs.size}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DogCoralPrimary)
                                Text("Balades", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("📏 $totalKm km", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DogTealDark)
                                Text("Parcourus", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("⭐ $avgStars / 5", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFE65100))
                                Text("Confiance", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        if (logs.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("🐕‍🦺", fontSize = 36.sp)
                        Text(
                            text = "Votre journal est encore vierge",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Notez vos balades en duo ou entre copains pour conserver vos meilleurs souvenirs, vos statistiques kilométriques et recontacter vos acolytes préférés !",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onOpenAddLog,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary)
                        ) {
                            Text("Enregistrer ma première balade", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        items(logs, key = { it.id }) { log ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("walk_log_card_${log.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Header de la fiche balade
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "📍 ${log.spotName}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 2,
                                lineHeight = 18.sp,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "📅 ${log.dateDisplay}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Étoiles de confiance
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFFF8E1),
                            border = BorderStroke(1.dp, Color(0xFFFFD54F))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("⭐", fontSize = 11.sp)
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${log.starsRating} / 5",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE65100)
                                )
                            }
                        }
                    }

                    // Partenaire & Chien
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🦮", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Avec ${log.partnerHumanName} & son toutou ${log.partnerDogName}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                if (log.partnerDogBreed.isNotBlank()) {
                                    Text(
                                        text = "Race : ${log.partnerDogBreed}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Métriques
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${log.distanceKm} km",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = DogTealDark
                                )
                                Text(
                                    text = "~${log.durationMinutes} min",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Avis ou souvenir
                    if (log.feedbackNote.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF9FBE7),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                                Text("💬", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Avis sur l'expérience :", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color(0xFF558B2F))
                                    Text(text = log.feedbackNote, fontSize = 12.sp, color = Color(0xFF33691E), lineHeight = 16.sp)
                                }
                            }
                        }
                    }

                    // Tag comportement chien + Notes séparées (Entente & Humain)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = "🐾 Entente ${log.dogCompatibilityStars}/5 • ${log.dogBehaviorSummary}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DogTealContainer
                        ) {
                            Text(
                                text = "🤝 Humain ${log.humanExperienceStars}/5",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = DogTealDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Boutons d'action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onDeleteLog(log.id) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Supprimer de l'historique", tint = MaterialTheme.colorScheme.error)
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onEditReview(log) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.heightIn(min = 40.dp)
                            ) {
                                Icon(Icons.Default.StarRate, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Modifier la note", fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    val matched = matches.firstOrNull { it.profile.id == log.partnerId || it.profile.human.name.equals(log.partnerHumanName, ignoreCase = true) }
                                    if (matched != null) {
                                        onOpenChat(matched)
                                    } else {
                                        // Crée un match direct vers cette personne
                                        val fallbackMatch = MatchItem(
                                            id = "recontact_${log.partnerId.ifBlank { log.id }}",
                                            profile = DatingProfile(
                                                id = log.partnerId.ifBlank { "partner_${log.id}" },
                                                human = HumanProfile(
                                                    id = log.partnerId.ifBlank { "partner_${log.id}" },
                                                    name = log.partnerHumanName,
                                                    age = 28,
                                                    profession = "Ami(e) de balade",
                                                    city = "Rennes",
                                                    distanceKm = 1.5,
                                                    bio = "Ami(e) de balade enregistré(e) dans le journal de bord",
                                                    favoriteSpots = listOf(log.spotName),
                                                    walkHabits = "Balades régulières"
                                                ),
                                                dog = DogProfile(
                                                    name = log.partnerDogName,
                                                    breed = DogBreed.GOLDEN_RETRIEVER,
                                                    customBreedName = log.partnerDogBreed,
                                                    ageYears = 3,
                                                    size = DogSize.MOYEN,
                                                    energy = DogEnergy.EQUILIBRE
                                                ),
                                                compatibilityPercentage = 95
                                            ),
                                            matchedDate = "Journal de bord 📖",
                                            messages = listOf(
                                                ChatMessage(
                                                    id = "m1",
                                                    sender = "THEM",
                                                    text = "Salut ! C'était top notre balade à ${log.spotName} avec ${log.partnerDogName} ! On remet ça quand ?",
                                                    timestamp = "10:00"
                                                )
                                            )
                                        )
                                        onOpenChat(fallbackMatch)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                modifier = Modifier.heightIn(min = 40.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Recontacter", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            GrowthJournalAndSouvenirsSection(
                entries = growthEntries,
                walkLogs = logs,
                onAddGrowthEntry = onAddGrowthEntry
            )
        }
    }
}

@Composable
fun AddWalkLogDialog(
    onDismiss: () -> Unit,
    onAdd: (WalkLogEntry) -> Unit
) {
    var partnerHumanName by remember { mutableStateOf("") }
    var partnerDogName by remember { mutableStateOf("") }
    var partnerDogBreed by remember { mutableStateOf("") }
    var spotName by remember { mutableStateOf("Prairies Saint-Martin (Rennes)") }
    var distanceKmText by remember { mutableStateOf("3.5") }
    var durationMinutesText by remember { mutableStateOf("45") }
    var stars by remember { mutableStateOf(5) }
    var note by remember { mutableStateOf("") }
    var dogBehavior by remember { mutableStateOf("Très complices et joueurs") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.85f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📖", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ajouter une balade passée", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                Text(
                    text = "Enregistrez une balade que vous avez effectuée avec un maître et son chien pour enrichir votre historique et le recontacter en 1 clic !",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = partnerHumanName,
                    onValueChange = { partnerHumanName = it },
                    label = { Text("Prénom du maître / partenaire") },
                    placeholder = { Text("ex: Alexandre, Sophie, Léa...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = partnerDogName,
                        onValueChange = { partnerDogName = it },
                        label = { Text("Nom du chien") },
                        placeholder = { Text("ex: Rocky, Luna...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = partnerDogBreed,
                        onValueChange = { partnerDogBreed = it },
                        label = { Text("Race") },
                        placeholder = { Text("ex: Berger, Golden...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = spotName,
                    onValueChange = { spotName = it },
                    label = { Text("Lieu / Parc à Rennes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = distanceKmText,
                        onValueChange = { distanceKmText = it },
                        label = { Text("Distance (km)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = durationMinutesText,
                        onValueChange = { durationMinutesText = it },
                        label = { Text("Durée (min)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Note en étoiles
                Text("Note de l'expérience :", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..5).forEach { starIndex ->
                        IconButton(onClick = { stars = starIndex }) {
                            Text(
                                text = if (starIndex <= stars) "⭐" else "☆",
                                fontSize = 28.sp
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Votre avis / Souvenir de marche") },
                    placeholder = { Text("Comportement des toutous, ambiance de la promenade...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        if (partnerHumanName.isNotBlank() && partnerDogName.isNotBlank()) {
                            val entry = WalkLogEntry(
                                partnerHumanName = partnerHumanName.trim(),
                                partnerDogName = partnerDogName.trim(),
                                partnerDogBreed = partnerDogBreed.trim(),
                                dateDisplay = "Récemment",
                                spotName = spotName.trim(),
                                durationMinutes = durationMinutesText.toIntOrNull() ?: 45,
                                distanceKm = distanceKmText.replace(",", ".").toDoubleOrNull() ?: 3.5,
                                starsRating = stars,
                                feedbackNote = note.trim(),
                                dogBehaviorSummary = dogBehavior
                            )
                            onAdd(entry)
                        }
                    },
                    enabled = partnerHumanName.isNotBlank() && partnerDogName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enregistrer dans mon journal 📖", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EditWalkLogReviewDialog(
    log: WalkLogEntry,
    onDismiss: () -> Unit,
    onSave: (stars: Int, note: String) -> Unit
) {
    var stars by remember { mutableStateOf(log.starsRating) }
    var note by remember { mutableStateOf(log.feedbackNote) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Modifier la note & l'avis", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                Text(
                    text = "Balade avec ${log.partnerHumanName} & ${log.partnerDogName} à ${log.spotName}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Étoiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    (1..5).forEach { starIndex ->
                        IconButton(onClick = { stars = starIndex }) {
                            Text(
                                text = if (starIndex <= stars) "⭐" else "☆",
                                fontSize = 28.sp
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Votre avis sur cette balade") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Annuler")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(stars, note.trim()) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary)
                    ) {
                        Text("Enregistrer")
                    }
                }
            }
        }
    }
}

// ==============================================================================
// 5. CARTE MÉTÉO CANINO-SENSIBLE & CHECKLIST BALADE
// ==============================================================================
@Composable
private fun CanineWeatherCard(
    weather: CanineWeatherInfo,
    onOpenPawExplainer: () -> Unit
) {
    var checkedItems by remember { mutableStateOf(setOf("Gourde d'eau fraîche 💧", "Sacs à déjections 💩")) }
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        border = BorderStroke(1.dp, Color(weather.asphaltRisk.colorHex).copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (weather.asphaltRisk != PawAsphaltRisk.SAFE || weather.airTempC >= 24) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFEBEE),
                    border = BorderStroke(1.dp, Color(0xFFD32F2F)),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenPawExplainer() }
                ) {
                    Text(
                        text = "🔥 Alerte Coussinets & Coup de chaleur (${weather.groundEstimatedTempC}°C au sol) : privilégiez l'ombre et l'herbe !",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC62828),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(weather.conditionEmoji, fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Météo Rennes : ${weather.airTempC}°C",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "• Sol : ~${weather.groundEstimatedTempC}°C",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(weather.asphaltRisk.colorHex)
                            )
                        }
                        Text(
                            text = weather.condition,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Badge de risque pour coussinets
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(weather.asphaltRisk.bgHex),
                    border = BorderStroke(1.dp, Color(weather.asphaltRisk.colorHex).copy(alpha = 0.5f)),
                    modifier = Modifier.clickable { onOpenPawExplainer() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(weather.asphaltRisk.emoji, fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = weather.asphaltRisk.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(weather.asphaltRisk.colorHex)
                        )
                    }
                }
            }

            // Bouton test des 7 secondes et conseil coussinets
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPawExplainer() }
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Text("✋", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Test des 7 secondes coussinets : posez le dos de votre main 7s sur le bitume avant de marcher au soleil.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Guide ➔",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DogCoralPrimary
                    )
                }
            }

            // Alertes Environnementales Rennaises : Qualité de l'Air, Poussières & Cyanobactéries
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Carte Air & Poussières
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F5E9),
                    border = BorderStroke(1.dp, Color(0xFF81C784)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🍃", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Qualité de l'Air",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${weather.airQualityLabel} (Indice ${weather.airQualityIndex}/5 Rennes)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1B5E20)
                        )
                        Text(
                            text = weather.pollenDustAlert,
                            fontSize = 9.sp,
                            lineHeight = 12.sp,
                            color = Color(0xFF388E3C),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Carte Baignade & Cyanobactéries
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (weather.cyanobacteriaWarning) Color(0xFFFFEBEE) else Color(0xFFE1F5FE),
                    border = BorderStroke(1.dp, if (weather.cyanobacteriaWarning) Color(0xFFE57373) else Color(0xFF81D4FA)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (weather.cyanobacteriaWarning) "⚠️" else "💧", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Plans d'eau Rennes",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (weather.cyanobacteriaWarning) Color(0xFFC62828) else Color(0xFF0277BD)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (weather.cyanobacteriaWarning) "Alerte Cyanobactéries" else "Baignade : Eau saine",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (weather.cyanobacteriaWarning) Color(0xFFB71C1C) else Color(0xFF01579B)
                        )
                        Text(
                            text = "Apigné, Vilaine, Gayeulles",
                            fontSize = 9.sp,
                            lineHeight = 12.sp,
                            color = if (weather.cyanobacteriaWarning) Color(0xFFC62828) else Color(0xFF0288D1),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "💧 Hydratation : ${weather.recommendedWaterMl} ml d'eau conseillés pour 45 min",
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DogTealSecondary,
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = { isExpanded = !isExpanded },
                    modifier = Modifier.heightIn(min = 36.dp)
                ) {
                    Text(
                        text = if (isExpanded) "Masquer checklist ✕" else "Checklist balade 📋",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (isExpanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                Text("Checklist pour une balade sereine :", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                weather.checklist.forEach { item ->
                    val isChecked = checkedItems.contains(item)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                checkedItems = if (isChecked) checkedItems - item else checkedItems + item
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = {
                                checkedItems = if (isChecked) checkedItems - item else checkedItems + item
                            },
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item,
                            fontSize = 12.sp,
                            color = if (isChecked) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

// ==============================================================================
// 6. VUE ENTRAIDE & SERVICES ENTRE MAÎTRES
// ==============================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServicesAndCommunityHelpContent(
    petSittingOffers: List<PetSittingOffer>,
    sittingRequests: List<DogSittingHelpRequest>,
    coWalkRequests: List<NeighborhoodCoWalkRequest> = emptyList(),
    professionals: List<DogProfessional>,
    liveSittingReports: List<LiveSittingReport> = emptyList(),
    proAppointments: List<ProAppointment> = emptyList(),
    proReviews: List<ProClientReview> = emptyList(),
    carePassport: DogCarePassport = DogCarePassport(),
    defaultDogName: String = "",
    defaultDogBreed: String = "",
    currentUserId: String,
    isProAccount: Boolean,
    isProSubscribed: Boolean = false,
    isSupervisor: Boolean = false,
    proBusinessName: String,
    onOpenCreatePetSittingOffer: (PetSittingServiceType) -> Unit,
    onOpenPublishSittingReport: () -> Unit = {},
    onOpenAddPro: () -> Unit = {},
    onToggleOfferActive: (String, Boolean) -> Unit,
    onDeleteOffer: (String) -> Unit,
    onContactPetSitter: (PetSittingOffer) -> Unit,
    onContactSittingHelpAuthor: (DogSittingHelpRequest) -> Unit = {},
    onBookPetSitting: (PetSittingOffer, String, String, String, String, String, Boolean, Boolean) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onSubmitVerifiedProReview: (appointmentId: String, proId: String, stars: Int, comment: String) -> Unit = { _, _, _, _ -> },
    onActivateProAccount: () -> Unit,
    onOpenProSubscription: () -> Unit = {},
    onOpenCreateRequest: (DogHelpType) -> Unit,
    onMarkFulfilled: (String) -> Unit,
    onDeleteRequest: (String) -> Unit
) {
    val context = LocalContext.current
    var subTab by remember { mutableStateOf(0) } // 0: Pet-Sitting Pro, 1: Entraide & Gardes, 2: Pros Canins
    var petSitFilter by remember { mutableStateOf<PetSittingServiceType?>(null) }
    var helpFilter by remember { mutableStateOf<DogHelpType?>(null) }
    var timeFilter by remember { mutableStateOf(SittingTimeFilter.TOUTES) }
    var sectorFilter by remember { mutableStateOf<String?>(null) }
    var proCategoryFilter by remember { mutableStateOf<String?>(null) }
    var offerToBook by remember { mutableStateOf<PetSittingOffer?>(null) }
    var appointmentToReview by remember { mutableStateOf<ProAppointment?>(null) }
    var isWellbeingExpanded by remember { mutableStateOf(true) }

    val visibleOffers = remember(petSitFilter, petSittingOffers, currentUserId) {
        petSittingOffers.filter { offer ->
            val canSee = offer.isActive || offer.providerId == currentUserId
            val matchesFilter = petSitFilter == null || offer.serviceType == petSitFilter
            canSee && matchesFilter
        }.sortedWith(
            compareByDescending<PetSittingOffer> { it.isPriorityPro }
                .thenByDescending { it.createdAt }
        )
    }

    val mergedRequests = remember(sittingRequests, coWalkRequests) {
        val existingIds = sittingRequests.map { it.id }.toSet()
        val remoteSittingRequests = coWalkRequests
            .filter { cw -> cw.id !in existingIds }
            .map { cw ->
                val resolvedType = when {
                    cw.reasonBadge.contains("soirée", ignoreCase = true) ||
                        cw.reasonBadge.contains("Absence", ignoreCase = true) ||
                        cw.reasonBadge.contains("🌙") -> DogHelpType.GARDE_SOIREE
                    cw.reasonBadge.contains("propose", ignoreCase = true) ||
                        cw.reasonBadge.contains("🤝") -> DogHelpType.PROPOSITION_AIDE
                    cw.reasonBadge.contains("journée", ignoreCase = true) -> DogHelpType.GARDE_JOURNEE
                    cw.reasonBadge.contains("Week-end", ignoreCase = true) ||
                        cw.reasonBadge.contains("Vacances", ignoreCase = true) -> DogHelpType.WEEKEND_VACANCES
                    else -> DogHelpType.DEPANNAGE_BALADE
                }
                DogSittingHelpRequest(
                    id = cw.id,
                    authorId = cw.requesterId,
                    authorName = cw.requesterName,
                    authorPhone = "",
                    dogName = cw.dogName,
                    dogBreed = cw.dogBreed,
                    helpType = resolvedType,
                    sector = cw.sector,
                    dateDisplay = cw.scheduleText,
                    message = cw.notes,
                    isFulfilled = cw.isMatched,
                    createdAt = cw.createdAt
                )
            }
        (sittingRequests + remoteSittingRequests).sortedByDescending { it.createdAt }
    }

    val filteredRequests = remember(helpFilter, timeFilter, sectorFilter, mergedRequests) {
        SittingFilterHelper.filterRequests(
            requests = mergedRequests,
            helpTypeFilter = helpFilter,
            timeFilter = timeFilter,
            sectorFilter = sectorFilter
        )
    }

    val availableSectors = remember(mergedRequests) {
        (listOf("Thabor", "Saint-Martin", "Gayeulles", "Villejean", "Gare", "Bréquigny", "Beaulieu") +
            mergedRequests.mapNotNull { req -> req.sector.takeIf { it.isNotBlank() } })
            .distinct()
    }

    val categories = listOf("Tous", "Éducateurs", "Toiletteurs", "Ostéos", "Pensions")
    val filteredPros = remember(proCategoryFilter, professionals) {
        if (proCategoryFilter != null && proCategoryFilter != "Tous") {
            professionals.filter { it.category.contains(proCategoryFilter!!, ignoreCase = true) }
        } else professionals
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("services_community_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // En-tête sélecteur de 3 sous-onglets
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (subTab == 0) Color(0xFF0F766E) else Color.Transparent,
                        modifier = Modifier
                            .weight(1.1f)
                            .clickable { subTab = 0 }
                            .testTag("services_tab_petsitting")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)) {
                            Text(
                                text = "💼 Pet-Sitting (${petSittingOffers.count { it.isActive }})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (subTab == 0) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (subTab == 1) DogCoralPrimary else Color.Transparent,
                        modifier = Modifier
                            .weight(0.9f)
                            .clickable { subTab = 1 }
                            .testTag("services_tab_entraide")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)) {
                            Text(
                                text = "🤝 Entraide",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (subTab == 1) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (subTab == 2) DogTealSecondary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { subTab = 2 }
                            .testTag("services_tab_pros")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)) {
                            Text(
                                text = "🎖️ Pros Rennes",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (subTab == 2) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        if (subTab == 0) {
            // ==========================================
            // SOUS-ONGLET 0 : PET-SITTING PRO (PUBLICATION PRO UNIQUEMENT, VISIBLE PAR TOUS)
            // ==========================================
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isProAccount) Color(0xFF0F766E).copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isProAccount) Color(0xFF0F766E) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isProAccount) "💼 Espace Pet-Sitter Pro Actif" else "💼 Propositions de Pet-Sitting Pro",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isProAccount) {
                                        val label = proBusinessName.ifBlank { "Votre Compte Pro" }
                                        "$label • Publiez vos offres de garde, visites ou promenades visibles par tous les maîtres."
                                    } else {
                                        "Découvrez les services proposés par les Comptes Pro. La publication d'offres est réservée aux Comptes Pro."
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 15.sp
                                )
                            }
                        }

                        if (isProAccount) {
                            Button(
                                onClick = { onOpenCreatePetSittingOffer(PetSittingServiceType.GARDE_DOMICILE) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF0F766E),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("open_create_petsit_offer_button")
                            ) {
                                Text("Proposer un service de Pet-Sitting ➕", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onOpenCreatePetSittingOffer(PetSittingServiceType.GARDE_SOIREE) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF3949AB)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("open_create_evening_petsit_offer_button")
                            ) {
                                Text("🌙 Proposer une garde de soirée / absence", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3949AB))
                            }
                            OutlinedButton(
                                onClick = onOpenPublishSittingReport,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF0F766E)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("open_live_sitting_report_button")
                            ) {
                                Text("📋 Envoyer un rapport de garde en direct", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F766E))
                            }
                            if (!isProSubscribed) {
                                OutlinedButton(
                                    onClick = onOpenProSubscription,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("community_upgrade_pro_paid_btn")
                                ) {
                                    Text(
                                        text = "⭐ Passer Pro Payant (Offres illimitées & priorité)",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFB45309)
                                    )
                                }
                            }
                        } else if (!isSupervisor) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onOpenCreateRequest(DogHelpType.GARDE_SOIREE) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3949AB)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("petsit_request_evening_button")
                                ) {
                                    Text("🌙 Garde soirée", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onOpenCreateRequest(DogHelpType.PROPOSITION_AIDE) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFF0F766E)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("petsit_offer_neighbor_sitting_button")
                                ) {
                                    Text("🤝 Garder un chien", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F766E))
                                }
                            }
                            OutlinedButton(
                                onClick = onActivateProAccount,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF0F766E)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("switch_to_pro_prompt_button")
                            ) {
                                Text(
                                    text = "Passer en Compte Pro pour proposer vos services 💼",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Carte Bien-être de l'animal & ce que ça vous procure
            item {
                SittingWellbeingBenefitsCard(
                    expanded = isWellbeingExpanded,
                    onToggleExpand = { isWellbeingExpanded = !isWellbeingExpanded }
                )
            }

            // Filtres par type de service pet-sitting
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = petSitFilter == null,
                            onClick = { petSitFilter = null },
                            label = { Text("Toutes (${petSittingOffers.count { it.isActive || it.providerId == currentUserId }})", fontSize = 11.sp) }
                        )
                    }
                    items(PetSittingServiceType.entries) { type ->
                        FilterChip(
                            selected = petSitFilter == type,
                            onClick = { petSitFilter = if (petSitFilter == type) null else type },
                            label = { Text("${type.emoji} ${type.label}", fontSize = 11.sp) }
                        )
                    }
                }
            }

            // Demandes de RDV envoyées par le membre
            val myClientBookings = proAppointments.filter { it.clientId == currentUserId }
            if (!isProAccount && myClientBookings.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DogTealContainer.copy(alpha = 0.45f)),
                        border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "📅 Mes Demandes & RDV Pet-Sitting (${myClientBookings.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = DogTealDark
                            )
                            myClientBookings.take(4).forEach { booking ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${booking.proBusinessName.ifBlank { booking.proName }} • ${booking.dateDisplay} (${booking.timeSlot})",
                                        fontSize = 11.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(booking.status.badgeColorHex).copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "${booking.status.emoji} ${booking.status.label}",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(booking.status.badgeColorHex),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (booking.status == ProAppointmentStatus.TERMINE && !booking.reviewSubmitted) {
                                            OutlinedButton(
                                                onClick = { appointmentToReview = booking },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                modifier = Modifier.heightIn(min = 36.dp)
                                            ) {
                                                Text("⭐ Avis", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DogAmberDark)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (visibleOffers.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("💼🐾", fontSize = 32.sp)
                            Text(
                                text = "Aucune proposition de pet-sitting pour le moment",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isProAccount) "Cliquez sur le bouton ci-dessus pour publier votre première offre Pro !"
                                else "Les propositions publiées par les Comptes Pro apparaîtront ici en temps réel.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(visibleOffers, key = { it.id }) { offer ->
                    val isMyOffer = offer.providerId == currentUserId
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(offer.serviceType.colorHex).copy(alpha = 0.35f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("petsit_offer_card_${offer.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (offer.isPriorityPro) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFF59E0B)
                                        ) {
                                            Text(
                                                text = "⭐ PRO PRIORITAIRE",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFF1E293B),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFF0F766E)
                                    ) {
                                        Text(
                                            text = "💼 COMPTE PRO",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(offer.serviceType.colorHex).copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "${offer.serviceType.emoji} ${offer.serviceType.label}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = offer.priceDisplay.ifBlank { "Sur devis" },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = offer.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = buildString {
                                        append(offer.businessName.ifBlank { offer.providerName })
                                        if (offer.businessName.isNotBlank() && offer.providerName.isNotBlank() && !offer.businessName.contains(offer.providerName, ignoreCase = true)) {
                                            append(" (${offer.providerName})")
                                        }
                                        if (offer.isCertifiedPro) append(" 🛡️")
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "📍 ${offer.sector}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "📅 ${offer.availabilityDisplay}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = offer.description,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 17.sp
                            )

                            if (offer.priceWalk30Min.isNotBlank() || offer.priceHomeVisit.isNotBlank() || offer.priceHomeSitting.isNotBlank()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (offer.priceWalk30Min.isNotBlank()) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = DogTealContainer) {
                                            Text("🦮 Balade 30 min : ${offer.priceWalk30Min}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DogTealDark, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                    if (offer.priceHomeVisit.isNotBlank()) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = DogTealContainer) {
                                            Text("🏠 Visite : ${offer.priceHomeVisit}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DogTealDark, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                    if (offer.priceHomeSitting.isNotBlank()) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = DogTealContainer) {
                                            Text("🛏️ Garde : ${offer.priceHomeSitting}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DogTealDark, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                }
                            }

                            if (offer.availableTimeSlots.isNotEmpty()) {
                                Text(
                                    text = "⏰ Créneaux libres : ${offer.availableTimeSlots.joinToString(", ")}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF0F766E),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            val offerReviews = proReviews.filter { it.proId == offer.providerId }
                            if (offerReviews.isNotEmpty()) {
                                val avg = offerReviews.map { it.stars }.average()
                                val latest = offerReviews.first()
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = DogAmberTertiary.copy(alpha = 0.12f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "⭐ ${String.format("%.1f", avg)}/5 (${offerReviews.size} avis vérifié(s) après RDV)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DogAmberDark
                                        )
                                        if (latest.comment.isNotBlank()) {
                                            Text(
                                                text = "« ${latest.comment} » — ${latest.authorName}",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                offer.acceptedDogSizes.forEach { size ->
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = "🐾 $size",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (!offer.isActive) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.errorContainer
                                    ) {
                                        Text(
                                            text = "En pause",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isMyOffer) {
                                    TextButton(onClick = { onDeleteOffer(offer.id) }) {
                                        Text("Supprimer", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Button(
                                        onClick = { onToggleOfferActive(offer.id, !offer.isActive) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (offer.isActive) MaterialTheme.colorScheme.surfaceVariant else Color(0xFF0F766E),
                                            contentColor = if (offer.isActive) MaterialTheme.colorScheme.onSurface else Color.White
                                        ),
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    ) {
                                        Text(
                                            text = if (offer.isActive) "Mettre en pause" else "Réactiver",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (offer.providerPhone.isNotBlank()) {
                                            OutlinedButton(
                                                onClick = {
                                                    try {
                                                        val intent = Intent(Intent.ACTION_DIAL).apply {
                                                            data = Uri.parse("tel:${offer.providerPhone.replace(" ", "")}")
                                                        }
                                                        context.startActivity(intent)
                                                    } catch (_: Exception) {
                                                        Toast.makeText(context, "Tél : ${offer.providerPhone}", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.heightIn(min = 38.dp)
                                            ) {
                                                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Appeler", fontSize = 11.sp)
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = { offerToBook = offer },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, Color(0xFF0F766E)),
                                            modifier = Modifier
                                                .heightIn(min = 38.dp)
                                                .testTag("book_petsitter_${offer.id}")
                                        ) {
                                            Icon(Icons.Default.EventAvailable, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF0F766E))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("📅 RDV", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F766E))
                                        }
                                        Button(
                                            onClick = { onContactPetSitter(offer) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF0F766E),
                                                contentColor = Color.White
                                            ),
                                            modifier = Modifier
                                                .heightIn(min = 38.dp)
                                                .testTag("contact_petsitter_${offer.id}")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Contacter 💬", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (liveSittingReports.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "📋 Rapports de garde en direct",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF0F766E)
                    )
                }
                items(liveSittingReports, key = { it.id }) { report ->
                    LiveSittingReportCard(report = report)
                }
            }
        } else if (subTab == 1) {
            // ==========================================
            // SOUS-ONGLET 1 : GARDE SOIRÉES, ABSENCES & ENTRAIDE
            // ==========================================
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DogCoralLight.copy(alpha = 0.4f)),
                    border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "🌙 Garde de chien en soirée, absences & entraide",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = DogCoralDark
                        )
                        Text(
                            text = "Resto, ciné, concert, travail tardif ou imprévu : demandez une garde bienveillante ou proposez de garder le chien d'un voisin rennais.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onOpenCreateRequest(DogHelpType.GARDE_SOIREE) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3949AB)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("entraide_request_evening_sitting_button")
                            ) {
                                Text("🌙 Demander garde", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onOpenCreateRequest(DogHelpType.PROPOSITION_AIDE) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("entraide_offer_dog_sitting_button")
                            ) {
                                Text("🤝 Proposer de garder", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Carte Bien-être de l'animal & ce que ça vous procure
            item {
                SittingWellbeingBenefitsCard(
                    expanded = isWellbeingExpanded,
                    onToggleExpand = { isWellbeingExpanded = !isWellbeingExpanded }
                )
            }

            // Filtres par type d'entraide, créneau horaire & secteur Rennes
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = helpFilter == null,
                                onClick = { helpFilter = null },
                                label = { Text("Toutes (${mergedRequests.size})", fontSize = 11.sp) }
                            )
                        }
                        items(DogHelpType.entries) { type ->
                            FilterChip(
                                selected = helpFilter == type,
                                onClick = { helpFilter = if (helpFilter == type) null else type },
                                label = { Text("${type.emoji} ${type.label}", fontSize = 11.sp) }
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(SittingTimeFilter.entries) { slot ->
                            FilterChip(
                                selected = timeFilter == slot,
                                onClick = { timeFilter = slot },
                                label = { Text(slot.label, fontSize = 11.sp) },
                                modifier = Modifier.testTag("sitting_time_filter_${slot.name}")
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = sectorFilter == null,
                                onClick = { sectorFilter = null },
                                label = { Text("📍 Tous secteurs", fontSize = 11.sp) }
                            )
                        }
                        items(availableSectors) { sec ->
                            FilterChip(
                                selected = sectorFilter == sec,
                                onClick = { sectorFilter = if (sectorFilter == sec) null else sec },
                                label = { Text(sec, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }

            // Liste des demandes & propositions
            if (filteredRequests.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("🌙🐾", fontSize = 30.sp)
                            Text(
                                text = "Aucune annonce dans cette catégorie pour le moment",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Publiez une demande de garde pour votre soirée ou proposez votre aide aux propriétaires du quartier !",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredRequests, key = { it.id }) { req ->
                    val isMyRequest = req.authorId == currentUserId
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(req.helpType.colorHex).copy(alpha = 0.25f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sitting_help_card_${req.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(req.helpType.colorHex).copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "${req.helpType.emoji} ${req.helpType.label}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(req.helpType.colorHex),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }

                                if (req.isFulfilled) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFE0E0E0)
                                    ) {
                                        Text(
                                            text = "Pourvue ✓",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF616161),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "📍 ${req.sector}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (req.helpType == DogHelpType.PROPOSITION_AIDE) "🤝" else "🐕", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (req.helpType == DogHelpType.PROPOSITION_AIDE) {
                                        "Proposé par ${req.authorName} • ${req.dogName}"
                                    } else {
                                        "${req.dogName} (${req.dogBreed}) • Maître : ${req.authorName}"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("📅", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = req.dateDisplay,
                                    fontSize = 11.sp,
                                    color = DogCoralDark,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Text(
                                text = req.message,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 16.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isMyRequest) {
                                    TextButton(
                                        onClick = { onDeleteRequest(req.id) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Supprimer", fontSize = 11.sp, color = Color(0xFFC62828))
                                    }
                                    if (!req.isFulfilled) {
                                        Button(
                                            onClick = { onMarkFulfilled(req.id) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("Marquer comme trouvé ✓", fontSize = 11.sp)
                                        }
                                    }
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (req.authorPhone.isNotBlank()) {
                                            OutlinedButton(
                                                onClick = {
                                                    try {
                                                        val intent = Intent(Intent.ACTION_DIAL).apply {
                                                            data = Uri.parse("tel:${req.authorPhone}")
                                                        }
                                                        context.startActivity(intent)
                                                    } catch (_: Exception) {
                                                        Toast.makeText(context, "Contact : ${req.authorPhone}", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Icon(Icons.Default.Phone, contentDescription = "Appeler", modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Appeler", fontSize = 11.sp)
                                            }
                                        }
                                        Button(
                                            onClick = { onContactSittingHelpAuthor(req) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("contact_sitting_help_${req.id}")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (req.helpType == DogHelpType.PROPOSITION_AIDE) "Réserver / Écrire 💬" else "Proposer mon aide 💬",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // ==========================================
            // SOUS-ONGLET 2 : PROFESSIONNELS CANINS
            // ==========================================
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DogTealContainer.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎖️", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Annuaire Pros Canins DogDate Rennes",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = DogTealDark
                            )
                        }
                        Text(
                            text = "Professionnels bienveillants certifiés par la communauté canine rennaise (méthodes positives, respect du bien-être animal).",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onOpenAddPro,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("add_local_pro_button")
                        ) {
                            Text("+ Recommander un Vétérinaire / Ostéo / Toiletteur / Éducateur", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Filtre par catégorie
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = (proCategoryFilter == null && cat == "Tous") || (proCategoryFilter == cat),
                            onClick = { proCategoryFilter = if (cat == "Tous") null else cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }
            }

            items(filteredPros) { pro ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pro.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${pro.category} • 📍 ${pro.sector}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DogAmberTertiary.copy(alpha = 0.15f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("⭐", fontSize = 11.sp)
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${pro.rating} (${pro.reviewCount})",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE65100)
                                    )
                                }
                            }
                        }

                        Text(
                            text = pro.description,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp
                        )

                        // Tags
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            pro.tags.forEach { tag ->
                                AssistChip(
                                    onClick = {},
                                    label = { Text(tag, fontSize = 10.sp) },
                                    modifier = Modifier.heightIn(min = 30.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📍 ${pro.address}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )

                            Button(
                                onClick = {
                                    try {
                                        val intent = Intent(Intent.ACTION_DIAL).apply {
                                            data = Uri.parse("tel:${pro.phone.replace(" ", "")}")
                                        }
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Numéro : ${pro.phone}", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                modifier = Modifier.heightIn(min = 40.dp)
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Appeler", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    offerToBook?.let { offer ->
        BookPetSittingDialog(
            offer = offer,
            defaultDogName = defaultDogName,
            defaultDogBreed = defaultDogBreed,
            carePassport = carePassport,
            onConfirmBooking = { dogName, dogBreed, dateDisplay, timeSlot, notes, contractAccepted, emergencyVetAuthorized ->
                onBookPetSitting(offer, dogName, dogBreed, dateDisplay, timeSlot, notes, contractAccepted, emergencyVetAuthorized)
                Toast.makeText(
                    context,
                    "Demande de RDV + Passeport envoyés à ${offer.businessName.ifBlank { offer.providerName }} 📅",
                    Toast.LENGTH_LONG
                ).show()
            },
            onDismiss = { offerToBook = null }
        )
    }

    appointmentToReview?.let { appt ->
        var stars by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { appointmentToReview = null },
            title = { Text("⭐ Avis client vérifié", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Prestation terminée avec ${appt.proBusinessName.ifBlank { appt.proName }} (${appt.dateDisplay})",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { s ->
                            FilterChip(
                                selected = stars >= s,
                                onClick = { stars = s },
                                label = { Text("⭐ $s", fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Votre retour d'expérience") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitVerifiedProReview(appt.id, appt.proId, stars, comment.ifBlank { "Garde sérieuse et rassurante !" })
                        appointmentToReview = null
                        Toast.makeText(context, "Merci pour votre avis vérifié ! ⭐", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E))
                ) { Text("Publier l'avis") }
            },
            dismissButton = {
                TextButton(onClick = { appointmentToReview = null }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun SittingWellbeingBenefitsCard(
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.38f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sitting_wellbeing_benefits_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleExpand)
                    .padding(vertical = 4.dp)
                    .testTag("toggle_sitting_wellbeing_card"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "💚 Le bien-être de l'animal domestique",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = DogTealDark
                    )
                    Text(
                        text = "Ce que ça vous procure • Ce que ça procure à votre chien",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Réduire les bienfaits" else "Afficher les bienfaits",
                    tint = DogTealDark
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DogTealContainer.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "🐾 Ce que ça procure à l'animal domestique",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = DogTealDark
                            )
                            ExtendedDogDateData.ANIMAL_WELLBEING_BENEFITS.forEach { item ->
                                Text(
                                    text = "${item.emoji} ${item.title} — ${item.description}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DogCoralLight.copy(alpha = 0.42f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "💛 Ce que ça vous procure",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = DogCoralDark
                            )
                            ExtendedDogDateData.OWNER_WELLBEING_BENEFITS.forEach { item ->
                                Text(
                                    text = "${item.emoji} ${item.title} — ${item.description}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

enum class SittingTimeFilter(val label: String) {
    TOUTES("Tous créneaux"),
    SOIREE("🌙 Soirée"),
    WEEKEND("🧳 Week-end / Journée"),
    PROPOSITION("🤝 Offres dispo")
}

object SittingFilterHelper {
    fun filterRequests(
        requests: List<DogSittingHelpRequest>,
        helpTypeFilter: DogHelpType?,
        timeFilter: SittingTimeFilter,
        sectorFilter: String?
    ): List<DogSittingHelpRequest> {
        return requests.filter { req ->
            val matchesType = helpTypeFilter == null || req.helpType == helpTypeFilter
            val matchesTime = when (timeFilter) {
                SittingTimeFilter.TOUTES -> true
                SittingTimeFilter.SOIREE -> req.helpType == DogHelpType.GARDE_SOIREE ||
                    req.dateDisplay.contains("soir", ignoreCase = true) ||
                    req.dateDisplay.contains("19h", ignoreCase = true) ||
                    req.dateDisplay.contains("20h", ignoreCase = true) ||
                    req.dateDisplay.contains("21h", ignoreCase = true) ||
                    req.dateDisplay.contains("nuit", ignoreCase = true)
                SittingTimeFilter.WEEKEND -> req.helpType == DogHelpType.WEEKEND_VACANCES ||
                    req.helpType == DogHelpType.GARDE_JOURNEE ||
                    req.dateDisplay.contains("week", ignoreCase = true) ||
                    req.dateDisplay.contains("samedi", ignoreCase = true) ||
                    req.dateDisplay.contains("dimanche", ignoreCase = true)
                SittingTimeFilter.PROPOSITION -> req.helpType == DogHelpType.PROPOSITION_AIDE
            }
            val matchesSector = sectorFilter.isNullOrBlank() ||
                sectorFilter == "Tous secteurs" ||
                req.sector.contains(sectorFilter, ignoreCase = true)
            matchesType && matchesTime && matchesSector
        }
    }
}


