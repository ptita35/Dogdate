package com.example

import android.app.Application
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.DatingProfile
import com.example.ui.DogDatingViewModel
import com.example.ui.components.AddToFavoritesDialog
import com.example.ui.components.AiSupportChatDialog
import com.example.ui.components.CreateAccountDialog
import com.example.ui.components.DiscoveryWalkProposalDialog
import com.example.ui.components.DuoWalkInviteDialog
import com.example.ui.components.FilterDialog
import com.example.ui.components.FlashWalkToggleDialog
import com.example.ui.components.MatchCelebrationDialog
import com.example.ui.components.LogoSelectionDialog
import com.example.ui.components.MasterCertificationDialog
import com.example.ui.components.OnboardingTutorialDialog
import com.example.ui.components.DogReadinessQuizDialog
import com.example.ui.components.OneHandWalkModeDialog
import com.example.ui.components.PhotoReactionDialog
import com.example.ui.components.ProfileDetailDialog
import com.example.ui.components.ReportAndSurveillanceDialog
import com.example.ui.components.SosDogPosterDialog
import com.example.ui.components.WalkReviewDialog
import com.example.ui.components.HealthHubTab
import com.example.ui.components.DogHealthAndEducationHubDialog
import com.example.ui.components.DailyToolsTab
import com.example.ui.components.DogDailyToolsHubDialog
import com.example.ui.components.IdealDogQuizDialog
import com.example.ui.components.BetaFeedbackDialog
import com.example.ui.components.BetaFeedbackHelper
import com.example.ui.components.ShelterAdoptableDogsDialog
import com.example.ui.components.UserAdminMessagingDialog
import com.example.ui.components.DogDateLogoTopBar
import com.example.ui.components.DogDateBottomNavigationBar
import com.example.ui.components.CenterMenuFullScreenDialog
import com.example.ui.components.FirstUsePersonalizationDialog
import com.example.ui.components.WelcomeAppRecapDialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.components.MenuLayoutPickerDialog
import com.example.ui.components.MenuLayoutStyle
import com.example.ui.components.SponsorAdInterstitialDialog
import com.example.ui.components.SubscriptionPlansDialog
import com.example.ui.components.DogDateWallpaperBackground
import com.example.ui.components.GoogleWalkCheckInDialog
import com.example.ui.screens.CommunityTab
import com.example.ui.screens.DiscoveryScreen
import com.example.ui.screens.DogMapAndCommunityScreen
import com.example.ui.screens.DogProfileScreen
import com.example.ui.screens.DuoWalksScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MatchesAndChatScreen
import com.example.ui.screens.MyProfileScreen
import com.example.ui.screens.NearbyDogsScreen
import com.example.ui.screens.ProWorkspaceScreen
import com.example.ui.screens.ReportDangerDialog
import com.example.ui.screens.SimplifiedWalkAndCheckInScreen
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealSecondary
import com.example.ui.theme.MyApplicationTheme
import com.example.location.LocationHelper

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.compose.ui.res.stringResource
import com.example.data.FirestoreDogDatingRepository
import com.example.model.ChatMessageType
import com.example.model.ProAppointmentStatus
import com.example.model.WalkStatus
import com.example.notifications.DogDatingNotificationHelper
import com.google.firebase.firestore.FirebaseFirestore

enum class MainNavTab(val label: String) {
    DISCOVERY("Découverte"),
    PRO_AGENDA("Rendez-vous"),
    NEARBY("À proximité"),
    DUO_WALKS("Explorer"),
    CHATS("Messages"),
    PROFILE("Paramètres / Profil")
}

class MainActivity : ComponentActivity() {
    private var currentActivityIntent by mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check before UI or Firebase operations
        com.example.data.configureAppCheck(this, intent)
        currentActivityIntent = intent
        enableEdgeToEdge()
        setContent {
            DogDatingApp(activityIntent = currentActivityIntent)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        currentActivityIntent = intent
    }
}

@Composable
fun DogDatingApp(activityIntent: Intent? = null) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val databaseId = stringResource(R.string.firestore_database_id)
    val viewModel: DogDatingViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val db = FirebaseFirestore.getInstance(databaseId)
                val repo = FirestoreDogDatingRepository(db)
                return DogDatingViewModel(application, repo) as T
            }
        }
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by remember {
        mutableStateOf(if (uiState.userProfile.isProAccount) MainNavTab.PRO_AGENDA else MainNavTab.DISCOVERY)
    }
    var photoReactionModalState by remember { mutableStateOf<Pair<DatingProfile, String>?>(null) }
    var healthHubInitialTab by remember { mutableStateOf<HealthHubTab?>(null) }
    var dailyToolsInitialTab by remember { mutableStateOf<DailyToolsTab?>(null) }
    var isShelterShowcaseOpen by remember { mutableStateOf(false) }
    var bookmarkedShelterDogIds by remember { mutableStateOf(setOf<String>()) }
    var isBetaFeedbackOpen by remember { mutableStateOf(false) }
    var adminMessagingState by remember { mutableStateOf<Pair<Int, String>?>(null) }
    var reportSurveillanceTarget by remember { mutableStateOf<DatingProfile?>(null) }
    var isAdvancedSearchMode by remember { mutableStateOf(false) }
    var selectedCommunityTab by remember { mutableStateOf(CommunityTab.MAP) }
    var isCenterNavMenuOpen by remember { mutableStateOf(false) }
    var isFlashWalkModalOpen by remember { mutableStateOf(false) }
    var isMenuLayoutPickerOpen by remember { mutableStateOf(false) }
    var preWalkCheckInSpot by remember { mutableStateOf<String?>(null) }
    val isSupervisor = uiState.userProfile.isAdmin && com.example.utils.BackgroundEmailHelper.isAuthenticatedSupervisor()

    LaunchedEffect(uiState.userProfile.isProAccount, uiState.isLoggedIn) {
        if (uiState.userProfile.isProAccount && currentTab == MainNavTab.DISCOVERY) {
            currentTab = MainNavTab.PRO_AGENDA
        } else if (!uiState.userProfile.isProAccount && currentTab == MainNavTab.PRO_AGENDA) {
            currentTab = MainNavTab.DISCOVERY
        }
    }

    BackHandler(enabled = uiState.isLoggedIn && (isAdvancedSearchMode || currentTab != MainNavTab.DISCOVERY)) {
        if (isAdvancedSearchMode && currentTab == MainNavTab.DISCOVERY) {
            isAdvancedSearchMode = false
        } else {
            currentTab = if (uiState.userProfile.isProAccount) MainNavTab.PRO_AGENDA else MainNavTab.DISCOVERY
        }
    }

    var pendingLocationPermissionAfterNotif by remember { mutableStateOf(false) }

    // Demande les permissions de localisation Google Play (Fine & Coarse)
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            viewModel.updateLocationPermission(true)
            LocationHelper.requestUserLocation(context) { lat, lon ->
                viewModel.updateUserLocation(lat, lon)
            }
        }
    }

    // Demande la permission de notification sous Android 13+ (POST_NOTIFICATIONS)
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted && !isSupervisor) {
            DogDatingNotificationHelper.scheduleDailySwipeReminder(context)
        }
        if (pendingLocationPermissionAfterNotif) {
            pendingLocationPermissionAfterNotif = false
            if (!LocationHelper.hasLocationPermission(context)) {
                locationPermissionLauncher.launch(
                    arrayOf(
                        android.Manifest.permission.ACCESS_FINE_LOCATION,
                        android.Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    // Lanceur pour le consentement OAuth Gmail (envoi en arrière-plan via API Gmail avec PJ)
    val pendingGmailIntent by com.example.utils.BackgroundEmailHelper.pendingGmailAuthIntent.collectAsStateWithLifecycle()
    val gmailConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        com.example.utils.BackgroundEmailHelper.onGmailConsentResult(context, result.resultCode, result.data)
    }

    LaunchedEffect(pendingGmailIntent) {
        val intent = pendingGmailIntent ?: return@LaunchedEffect
        try {
            gmailConsentLauncher.launch(IntentSenderRequest.Builder(intent.intentSender).build())
        } catch (_: Exception) {}
    }

    // Lanceur pour le consentement OAuth Google Sheets & Drive (export tableau Avis Bêta)
    val pendingSheetsIntent by com.example.utils.GoogleSheetsBetaHelper.pendingSheetsAuthIntent.collectAsStateWithLifecycle()
    val sheetsConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        com.example.utils.GoogleSheetsBetaHelper.handleAuthorizationResult(context, result.resultCode, result.data)
    }

    LaunchedEffect(pendingSheetsIntent) {
        val intent = pendingSheetsIntent ?: return@LaunchedEffect
        try {
            sheetsConsentLauncher.launch(IntentSenderRequest.Builder(intent.intentSender).build())
        } catch (_: Exception) {
            com.example.utils.GoogleSheetsBetaHelper.clearPendingAuthIntent()
        }
    }

    // Si la localisation était déjà accordée précédemment, rafraîchir silencieusement sans popup système au lancement
    LaunchedEffect(Unit) {
        if (LocationHelper.hasLocationPermission(context)) {
            viewModel.updateLocationPermission(true)
            LocationHelper.requestUserLocation(context) { lat, lon ->
                viewModel.updateUserLocation(lat, lon)
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    viewModel.refreshPlayBilling()
                    viewModel.updateOwnPresence(true)
                }
                Lifecycle.Event.ON_PAUSE -> {
                    viewModel.updateOwnPresence(false)
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Demande les autorisations système (Notifications puis Localisation) uniquement après création du compte ET fermeture du tutoriel
    LaunchedEffect(
        uiState.shouldRequestPermissionsAfterRegistration,
        uiState.isLoggedIn,
        uiState.userProfile.isAccountCreated,
        uiState.isFirstUsePersonalizationOpen,
        uiState.isTutorialOpen,
        uiState.isCreateAccountOpen,
        isSupervisor
    ) {
        if (uiState.shouldRequestPermissionsAfterRegistration &&
            uiState.isLoggedIn &&
            uiState.userProfile.isAccountCreated &&
            !uiState.isFirstUsePersonalizationOpen &&
            !uiState.isTutorialOpen &&
            !uiState.isCreateAccountOpen &&
            !isSupervisor
        ) {
            viewModel.onPermissionsRequestedAfterRegistration()
            val needsNotif = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !DogDatingNotificationHelper.hasNotificationPermission(context)
            val needsLocation = !LocationHelper.hasLocationPermission(context)
            if (needsNotif) {
                pendingLocationPermissionAfterNotif = needsLocation
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            } else if (needsLocation) {
                locationPermissionLauncher.launch(
                    arrayOf(
                        android.Manifest.permission.ACCESS_FINE_LOCATION,
                        android.Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    // Gestion du clic sur les notifications (Redirection vers le bon onglet / conversation)
    LaunchedEffect(activityIntent) {
        val targetTab = activityIntent?.getStringExtra(DogDatingNotificationHelper.EXTRA_TARGET_TAB)
        val targetMatchId = activityIntent?.getStringExtra(DogDatingNotificationHelper.EXTRA_TARGET_MATCH_ID)

        if (targetTab == "CHATS") {
            currentTab = MainNavTab.CHATS
            if (!targetMatchId.isNullOrEmpty()) {
                val match = uiState.matches.find { it.id == targetMatchId }
                if (match != null) {
                    viewModel.openChat(match)
                }
            }
        } else if (targetTab == "DISCOVERY") {
            currentTab = if (uiState.userProfile.isProAccount) MainNavTab.PRO_AGENDA else MainNavTab.DISCOVERY
        } else if (targetTab == "CHECKIN") {
            val targetSpot = activityIntent.getStringExtra(DogDatingNotificationHelper.EXTRA_TARGET_SPOT)
            preWalkCheckInSpot = targetSpot
            currentTab = MainNavTab.DUO_WALKS
            selectedCommunityTab = CommunityTab.MAP
            viewModel.openCheckInDialog()
        }
    }

    val filteredList = viewModel.filteredProfiles
    val currentProfile = viewModel.currentVisibleProfile
    val nextProfile = if (uiState.currentIndex + 1 < filteredList.size) filteredList[uiState.currentIndex + 1] else null
    val remainingCount = (filteredList.size - uiState.currentIndex).coerceAtLeast(0)

    val unreadMatchCount = uiState.matches.count { it.hasUnread }
    val effectiveUidForProposals = viewModel.getEffectiveUserId()
    val pendingWalkProposalsCount = remember(uiState.matches, effectiveUidForProposals) {
        uiState.matches.count { match ->
            if (com.example.model.MatchSafetyHelper.isAdminOrOfficialMatch(match)) return@count false
            val sw = match.scheduledWalk
            val hasPendingScheduledWalk = sw != null &&
                sw.status == WalkStatus.PROPOSEE &&
                sw.proposerId.isNotBlank() &&
                sw.proposerId != effectiveUidForProposals
            val hasPendingIncomingChatProposal = match.messages.any { msg ->
                msg.sender != "ME" && (
                    (msg.type == ChatMessageType.WALK_APPOINTMENT &&
                        msg.walkAppointment != null &&
                        msg.walkAppointment.status == WalkStatus.PROPOSEE &&
                        !msg.walkAppointment.isConfirmed) ||
                        (msg.walkInvite != null && msg.walkInvite.status == WalkStatus.PROPOSEE)
                    )
            }
            hasPendingScheduledWalk || hasPendingIncomingChatProposal
        }
    }
    val isDark = uiState.isDarkMode ?: isSystemInDarkTheme()

    MyApplicationTheme(darkTheme = isDark) {
        if (!uiState.isLoggedIn) {
            LoginScreen(
                currentData = uiState.userProfile,
                onLogin = { account -> viewModel.login(account) },
                onOpenAiSupport = { viewModel.openAiSupport("LOGIN") },
                onOpenDogReadinessQuiz = { viewModel.openDogReadinessQuiz() },
                isDarkMode = isDark,
                onToggleDarkMode = { viewModel.toggleDarkMode() },
                wallpaperStyle = uiState.wallpaperStyle,
                externalErrorMessage = uiState.loginBanErrorMessage,
                onDismissExternalError = { viewModel.clearLoginBanError() },
                onCheckBanned = { email, phone -> viewModel.isIdentifierBanned(email, phone) }
            )
        } else {
            DogDateWallpaperBackground(
                isDark = isDark,
                wallpaperStyle = uiState.wallpaperStyle
            ) {
            val isProAccount = uiState.userProfile.isProAccount
            val hasLostDogAlert = uiState.lostDogAlerts.any { !it.isFound }
            val pendingProCount = if (isProAccount) {
                uiState.proAppointments.count {
                    (it.proId == viewModel.getEffectiveUserId() || it.proId.isBlank()) &&
                        it.status == ProAppointmentStatus.DEMANDE
                }
            } else {
                0
            }
            val adminPendingTickets = remember(isSupervisor, uiState.isAdminDialogOpen, currentTab) {
                if (isSupervisor) {
                    com.example.utils.BackgroundEmailHelper.loadInboxItems(context).count { !it.isProcessed }
                } else 0
            }
            val adminPendingCertifs = com.example.model.AdminAccountHelper
                .mergeProfilesAndAdminUsers(uiState.profiles, uiState.adminUsers)
                .count { com.example.model.AdminAccountHelper.isPendingCertification(it.human) }
            val adminOpenAlerts = uiState.moderationReports.count { it.status == "PENDING" || it.status.isBlank() } +
                uiState.lostDogAlerts.count { !it.isFound } +
                uiState.profiles.count { it.human.isUnderSurveillance }
            Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                if (uiState.activeChatMatch == null) {
                    DogDateLogoTopBar(
                        selectedLogoId = uiState.selectedLogoId,
                        menuLayoutStyle = uiState.menuLayoutStyle,
                        appExperienceMode = uiState.appExperienceMode,
                        currentTab = currentTab,
                        selectedCommunityTab = selectedCommunityTab,
                        isAdvancedSearchMode = isAdvancedSearchMode,
                        isProAccount = isProAccount,
                        isSupervisor = isSupervisor,
                        hasPet = uiState.userProfile.hasPet,
                        isDarkMode = isDark,
                        unreadMatchCount = unreadMatchCount,
                        hasLostDogAlert = hasLostDogAlert,
                        shelterDirectoryCount = com.example.data.ExtendedDogDateData.ILLE_ET_VILAINE_SHELTERS.size,
                        shelterAdoptableCount = uiState.shelterAdoptableDogs.size,
                        solidarityWalkCount = uiState.solidarityWalks.size,
                        activeFilterCount = uiState.filterCriteria.activeFilterCount,
                        onSelectMainTab = { targetTab -> currentTab = targetTab },
                        onSelectAdvancedSearch = { active -> isAdvancedSearchMode = active },
                        onSelectCommunityTab = { cTab -> selectedCommunityTab = cTab },
                        onSelectMenuLayout = { style -> viewModel.setMenuLayoutStyle(style) },
                        onSetExperienceMode = { mode -> viewModel.setAppExperienceMode(mode) },
                        onOpenMenuLayoutPicker = { isMenuLayoutPickerOpen = true },
                        onOpenFilters = { viewModel.openFilterDialog() },
                        onOpenHealthTools = { healthHubInitialTab = HealthHubTab.TOXICITY },
                        onOpenDailyTools = { dailyToolsInitialTab = DailyToolsTab.ROUTINE },
                        onOpenFlashWalk = { isFlashWalkModalOpen = true },
                        onOpenIdealDogQuiz = { viewModel.openIdealDogQuiz() },
                        onOpenShelterShowcase = { isShelterShowcaseOpen = true },
                        onOpenLogoSelection = { viewModel.openLogoSelection() },
                        onToggleDarkMode = { viewModel.toggleDarkMode() },
                        onOpenBetaFeedback = { isBetaFeedbackOpen = true },
                        onOpenTutorial = { viewModel.openTutorial() },
                        isPremium = uiState.userProfile.isPremium,
                        isProSubscribed = uiState.userProfile.isProSubscribed,
                        onOpenSubscription = { tab -> viewModel.openSubscriptionDialog(tab) }
                    )
                }
            },
            bottomBar = {
                // Only show bottom navigation if we are not deep in an active chat
                if (uiState.activeChatMatch == null) {
                    DogDateBottomNavigationBar(
                        menuLayoutStyle = uiState.menuLayoutStyle,
                        appExperienceMode = uiState.appExperienceMode,
                        currentTab = currentTab,
                        isProAccount = isProAccount,
                        isSupervisor = isSupervisor,
                        pendingProCount = pendingProCount,
                        unreadMatchCount = unreadMatchCount,
                        hasLostDogAlert = hasLostDogAlert,
                        isCenterNavMenuOpen = isCenterNavMenuOpen,
                        onToggleCenterMenu = { open -> isCenterNavMenuOpen = open },
                        onSelectMainTab = { targetTab -> currentTab = targetTab },
                        onSelectAdvancedSearch = { active -> isAdvancedSearchMode = active }
                    )
                }
            }
        ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                MainNavTab.PRO_AGENDA -> {
                    val myUid = viewModel.getEffectiveUserId()
                    ProWorkspaceScreen(
                        userProfile = uiState.userProfile,
                        currentUserId = myUid,
                        appointments = uiState.proAppointments.filter { it.proId == myUid || it.proId.isBlank() },
                        myOffers = uiState.petSittingOffers.filter { it.providerId == myUid },
                        liveSittingReports = uiState.liveSittingReports,
                        onCreateAppointment = { client, phone, dog, breed, svc, date, slot, sec, price, notes ->
                            viewModel.createProAppointment(client, phone, dog, breed, svc, date, slot, sec, price, notes)
                        },
                        onUpdateAppointmentStatus = { id, status ->
                            viewModel.updateProAppointmentStatus(id, status)
                        },
                        onDeleteAppointment = { id ->
                            viewModel.deleteProAppointment(id)
                        },
                        onOpenClientChat = { appt ->
                            viewModel.openChatFromProAppointment(appt)
                            currentTab = MainNavTab.CHATS
                        },
                        onPublishPetSittingOffer = { type, title, business, sec, price, avail, sizes, desc, p30, pVisit, pSit, slots ->
                            viewModel.publishPetSittingOffer(type, title, business, sec, price, avail, sizes, desc, p30, pVisit, pSit, slots)
                        },
                        onToggleOfferActive = { offerId, active ->
                            viewModel.togglePetSittingOfferActive(offerId, active)
                        },
                        onDeleteOffer = { offerId ->
                            viewModel.deletePetSittingOffer(offerId)
                        },
                        onPublishLiveSittingReport = { dog, meal, walk, potty, mood, photo ->
                            viewModel.publishLiveSittingReport(dog, meal, walk, potty, mood, photo)
                        },
                        onOpenOneHandWalkMode = { viewModel.openOneHandWalkMode() },
                        onEditProProfile = { viewModel.openCreateAccountDialog() },
                        onOpenTutorial = { viewModel.openTutorial() },
                        onOpenBetaFeedback = { isBetaFeedbackOpen = true },
                        onToggleBlockedSlot = { slotKey -> viewModel.toggleProBlockedSlot(slotKey) },
                        onOpenProSubscription = { viewModel.openSubscriptionDialog(1) }
                    )
                }

                MainNavTab.DISCOVERY -> {
                    DiscoveryScreen(
                        currentProfile = currentProfile,
                        nextProfile = nextProfile,
                        remainingCount = remainingCount,
                        filterCriteria = uiState.filterCriteria,
                        allProfiles = filteredList,
                        onSwipeRight = { profile -> viewModel.onSwipeRight(profile) },
                        onSwipeLeft = { profile -> viewModel.onSwipeLeft(profile) },
                        onSuperWoof = { profile -> viewModel.onSuperWoof(profile) },
                        onAddToFavorites = { profile -> viewModel.openFavoriteDialog(profile) },
                        onOpenDetails = { profile -> viewModel.openProfileDetails(profile) },
                        onOpenFilters = { viewModel.openFilterDialog() },
                        onResetFilters = { viewModel.resetFilters() },
                        onResetDeck = { viewModel.resetDeck() },
                        onOpenAccount = { viewModel.openCreateAccountDialog() },
                        onOpenTutorial = { viewModel.openTutorial() },
                        onApplyFilters = { criteria -> viewModel.applyFilters(criteria) },
                        onProposeWalk = { profile -> viewModel.openWalkInviteModal(profile) },
                        isDarkMode = isDark,
                        onToggleDarkMode = { viewModel.toggleDarkMode() },
                        isLocationActive = uiState.isLocationPermissionGranted,
                        onOpenNearby = { currentTab = MainNavTab.NEARBY },
                        selectedLogoId = uiState.selectedLogoId,
                        onOpenLogoSelection = { viewModel.openLogoSelection() },
                        userProfile = uiState.userProfile,
                        onToggleFlashWalk = { active, hours, note -> viewModel.toggleFlashWalk(active, hours, note) },
                        onReactToPhoto = { profile, label, emoji, comment ->
                            viewModel.sendPhotoReaction(profile, label, emoji, comment)
                        },
                        onProposeDiscoveryWalk = { profile -> viewModel.openDiscoveryWalkDialog(profile) },
                        onToggleIncognitoPause = { paused, reason -> viewModel.toggleIncognitoPause(paused, reason) },
                        onSelectActiveWalkDog = { dogId -> viewModel.selectActiveWalkDog(dogId) },
                        onOpenHealthTools = { healthHubInitialTab = HealthHubTab.TOXICITY },
                        onOpenIdealDogQuiz = { viewModel.openIdealDogQuiz() },
                        onOpenBetaFeedback = { isBetaFeedbackOpen = true },
                        isAdvancedSearchActive = isAdvancedSearchMode,
                        onSetAdvancedSearchActive = { isAdvancedSearchMode = it },
                        canUndoSwipe = uiState.swipeHistory.isNotEmpty(),
                        onUndoSwipe = { viewModel.undoLastSwipe() },
                        appExperienceMode = uiState.appExperienceMode,
                        onSetExperienceMode = { viewModel.setAppExperienceMode(it) },
                        isPremium = uiState.userProfile.isPremium,
                        incomingLikesCount = uiState.incomingLikeUserIds.count { uid ->
                            uiState.matches.none { it.profile.id == uid }
                        },
                        dailyLikesRemaining = if (uiState.userProfile.isPremium || isSupervisor) null else {
                            (DogDatingViewModel.FREE_DAILY_LIKES_LIMIT - uiState.dailyLikesUsed).coerceAtLeast(0)
                        },
                        dailySuperWoofsRemaining = (
                            (if (uiState.userProfile.isPremium) DogDatingViewModel.PREMIUM_DAILY_SUPER_WOOF_LIMIT else DogDatingViewModel.FREE_DAILY_SUPER_WOOF_LIMIT) -
                                uiState.dailySuperWoofsUsed
                            ).coerceAtLeast(0),
                        onOpenSubscription = { tab -> viewModel.openSubscriptionDialog(tab) },
                        isDistanceFallbackActive = viewModel.filteredDiscoveryResult.usedDistanceFallback,
                        pendingWalkProposalsCount = pendingWalkProposalsCount,
                        unreadChatsCount = unreadMatchCount,
                        onOpenChats = { currentTab = MainNavTab.CHATS }
                    )
                }

                MainNavTab.NEARBY -> {
                    val ownIds = viewModel.getAllOwnUserIds()
                    val fallbackNearbyProfiles = remember(uiState.profiles, ownIds) {
                        uiState.profiles
                            .filter { profile ->
                                profile.id !in ownIds &&
                                    !profile.human.isAdmin &&
                                    !profile.human.isProAccount &&
                                    !profile.human.isIncognitoPaused
                            }
                            .sortedBy { it.human.distanceKm }
                    }
                    NearbyDogsScreen(
                        nearbyProfiles = uiState.nearbyProfiles,
                        isLoading = uiState.isNearbyLoading,
                        currentRadiusKm = uiState.nearbyRadiusKm,
                        selectedBreedFilter = uiState.nearbyBreedFilter,
                        minDogAge = uiState.nearbyMinDogAge,
                        maxDogAge = uiState.nearbyMaxDogAge,
                        userLatitude = uiState.userLatitude ?: uiState.userProfile.latitude,
                        userLongitude = uiState.userLongitude ?: uiState.userProfile.longitude,
                        onRadiusChange = { radius -> viewModel.setNearbyRadius(radius) },
                        onBreedFilterChange = { breed -> viewModel.setNearbyBreedFilter(breed) },
                        onDogAgeRangeChange = { minAge, maxAge -> viewModel.setNearbyDogAgeRange(minAge, maxAge) },
                        onLikeProfile = { profile -> viewModel.onSwipeRight(profile) },
                        onOpenDetails = { profile -> viewModel.openProfileDetails(profile) },
                        onProposeWalk = { profile -> viewModel.openWalkInviteModal(profile) },
                        onAddToFavorites = { profile -> viewModel.openFavoriteDialog(profile) },
                        fallbackProfiles = fallbackNearbyProfiles,
                        showMapToggle = uiState.appExperienceMode == com.example.ui.components.AppExperienceMode.BASIC,
                        currentUserId = viewModel.getEffectiveUserId(),
                        userProfile = uiState.userProfile,
                        liveParkCheckIns = uiState.liveParkCheckIns,
                        collectiveWalks = uiState.collectiveWalks,
                        dangerAlerts = uiState.dangerAlerts,
                        activeParkCheckIn = uiState.activeParkCheckIn,
                        favoriteSpotIds = uiState.favoriteSpotIds,
                        canineWeather = uiState.canineWeather,
                        onRequestLocation = {
                            com.example.location.LocationHelper.requestUserLocation(context) { lat, lon ->
                                viewModel.updateUserLocation(lat, lon)
                            }
                        },
                        onStartParkCheckIn = { park, dur, note, lat, lon, isGoogle, distMeters ->
                            viewModel.startParkCheckIn(park, dur, note, lat, lon, isGoogle, distMeters)
                        },
                        onJoinCollectiveWalk = { viewModel.joinCollectiveWalk(it) },
                        onLeaveCollectiveWalk = { viewModel.leaveCollectiveWalk(it) },
                        onConfirmDanger = { viewModel.confirmDanger(it) },
                        onResolveDanger = { viewModel.resolveDangerAlert(it) }
                    )
                }

                MainNavTab.DUO_WALKS -> {
                    if (uiState.appExperienceMode == com.example.ui.components.AppExperienceMode.SIMPLIFIED) {
                        SimplifiedWalkAndCheckInScreen(
                            userProfile = uiState.userProfile,
                            currentUserId = viewModel.getEffectiveUserId(),
                            activeParkCheckIn = uiState.activeParkCheckIn,
                            liveParkCheckIns = uiState.liveParkCheckIns,
                            matches = uiState.matches,
                            collectiveWalks = uiState.collectiveWalks,
                            dangerAlerts = uiState.dangerAlerts,
                            userLatitude = uiState.userLatitude ?: uiState.userProfile.latitude,
                            userLongitude = uiState.userLongitude ?: uiState.userProfile.longitude,
                            canineWeather = uiState.canineWeather,
                            pendingWalkProposalsCount = pendingWalkProposalsCount,
                            unreadChatsCount = unreadMatchCount,
                            onOpenChats = { currentTab = MainNavTab.CHATS },
                            onStartParkCheckIn = { park, dur, note, lat, lon, isGoogle, distMeters ->
                                viewModel.startParkCheckIn(park, dur, note, lat, lon, isGoogle, distMeters)
                            },
                            onStopParkCheckIn = { viewModel.stopParkCheckIn() },
                            onProposeWalk = { profile -> viewModel.openWalkInviteModal(profile) },
                            onRespondToWalkProposal = { matchId, walkId, accept ->
                                viewModel.respondToWalkProposal(matchId, null, walkId, accept)
                            },
                            onOpenChat = { match ->
                                currentTab = MainNavTab.CHATS
                                viewModel.openChat(match)
                            },
                            onJoinCollectiveWalk = { viewModel.joinCollectiveWalk(it) },
                            onLeaveCollectiveWalk = { viewModel.leaveCollectiveWalk(it) },
                            onOpenReportDanger = { viewModel.openReportDanger() },
                            onConfirmDanger = { viewModel.confirmDanger(it) },
                            onResolveDanger = { viewModel.resolveDangerAlert(it) }
                        )
                    } else {
                    DogMapAndCommunityScreen(
                        userProfile = uiState.userProfile,
                        currentUserId = viewModel.getEffectiveUserId(),
                        collectiveWalks = uiState.collectiveWalks,
                        dangerAlerts = uiState.dangerAlerts,
                        lostDogAlerts = uiState.lostDogAlerts,
                        collectiveChatMessages = uiState.collectiveChatMessages,
                        onJoinCollectiveWalk = { viewModel.joinCollectiveWalk(it) },
                        onLeaveCollectiveWalk = { viewModel.leaveCollectiveWalk(it) },
                        onCreateCollectiveWalk = { title, desc, loc, sector, dt, max, ribbons ->
                            viewModel.createCollectiveWalk(title, desc, loc, sector, dt, max, ribbons)
                        },
                        onSendChatMessage = { walkId, text -> viewModel.sendCollectiveChatMessage(walkId, text) },
                        onReportDanger = { type, title, sector, details, desc ->
                            viewModel.reportDanger(type, title, sector, details, desc)
                        },
                        onConfirmDanger = { viewModel.confirmDanger(it) },
                        onResolveDanger = { viewModel.resolveDangerAlert(it) },
                        onRespondToWalkProposal = { matchId, walkId, accept ->
                            viewModel.respondToWalkProposal(matchId, null, walkId, accept)
                        },
                        onReportLostDog = { name, breed, sector, time, desc, signs, phone, photo, alertType, radiusKm ->
                            viewModel.reportLostDog(name, breed, sector, time, desc, signs, phone, photo, alertType, radiusKm)
                        },
                        onMarkLostDogFound = { viewModel.markLostDogFound(it) },
                        onUpdateYellowRibbon = { viewModel.updateYellowRibbon(it) },
                        favoriteSpotIds = uiState.favoriteSpotIds,
                        favoriteRouteIds = uiState.favoriteRouteIds,
                        onToggleFavoriteSpot = { viewModel.toggleFavoriteSpot(it) },
                        onToggleFavoriteRoute = { viewModel.toggleFavoriteRoute(it) },
                        walkLogbook = uiState.walkLogbook,
                        onAddWalkLog = { viewModel.addWalkLogEntry(it) },
                        onUpdateWalkLogRating = { id, stars, note -> viewModel.updateWalkLogRating(id, stars, note) },
                        onDeleteWalkLog = { viewModel.deleteWalkLogEntry(it) },
                        canineWeather = uiState.canineWeather,
                        dogSittingRequests = uiState.dogSittingRequests,
                        petSittingOffers = uiState.petSittingOffers,
                        dogProfessionals = uiState.dogProfessionals,
                        vetEmergencies = uiState.vetEmergencies,
                        onPublishSittingHelp = { type, sec, dt, msg ->
                            viewModel.publishSittingHelpRequest(type, sec, dt, msg)
                        },
                        onContactSittingHelpAuthor = { req ->
                            viewModel.contactSittingHelpAuthor(req)
                            currentTab = MainNavTab.CHATS
                        },
                        onMarkSittingHelpFulfilled = { viewModel.markSittingHelpFulfilled(it) },
                        onDeleteSittingHelp = { viewModel.deleteSittingHelpRequest(it) },
                        onPublishPetSittingOffer = { type, title, business, sec, price, avail, sizes, desc, p30, pVisit, pSit, slots ->
                            viewModel.publishPetSittingOffer(type, title, business, sec, price, avail, sizes, desc, p30, pVisit, pSit, slots)
                        },
                        onTogglePetSittingOfferActive = { offerId, active ->
                            viewModel.togglePetSittingOfferActive(offerId, active)
                        },
                        onDeletePetSittingOffer = { offerId ->
                            viewModel.deletePetSittingOffer(offerId)
                        },
                        onContactPetSitter = { offer ->
                            viewModel.contactPetSitter(offer)
                            currentTab = MainNavTab.CHATS
                        },
                        onActivateProAccount = { viewModel.openCreateAccountDialog() },
                        matches = uiState.matches,
                        onOpenChat = { match ->
                            currentTab = MainNavTab.CHATS
                            viewModel.openChat(match)
                        },
                        onProposeWalk = { profile -> viewModel.openWalkInviteModal(profile) },
                        onOpenWalkReview = { walk -> viewModel.openWalkReviewDialog(walk) },
                        onSaveWalkSouvenirPhoto = { walkId, photoUri ->
                            viewModel.saveWalkSouvenirPhoto(walkId, photoUri)
                        },
                        nearbyProfiles = if (uiState.nearbyProfiles.isNotEmpty()) uiState.nearbyProfiles else uiState.profiles,
                        userLatitude = uiState.userLatitude ?: uiState.userProfile.latitude,
                        userLongitude = uiState.userLongitude ?: uiState.userProfile.longitude,
                        onRequestLocation = {
                            com.example.location.LocationHelper.requestUserLocation(context) { lat, lon ->
                                viewModel.updateUserLocation(lat, lon)
                            }
                        },
                        onOpenProfileDetails = { profile -> viewModel.openProfileDetails(profile) },
                        activeParkCheckIn = uiState.activeParkCheckIn,
                        liveParkCheckIns = uiState.liveParkCheckIns,
                        onStartParkCheckIn = { park, dur, note, lat, lon, isGoogle, distMeters ->
                            viewModel.startParkCheckIn(park, dur, note, lat, lon, isGoogle, distMeters)
                        },
                        onStopParkCheckIn = { viewModel.stopParkCheckIn() },
                        walkRoutes = uiState.walkRoutes,
                        routeReviews = uiState.routeReviews,
                        parkStamps = uiState.parkStamps,
                        onAddRouteReview = { route, rating, mud, comment ->
                            viewModel.addWalkRouteReview(route.id, rating, mud, comment)
                        },
                        onOpenOneHandWalkMode = { viewModel.openOneHandWalkMode() },
                        affinityClubs = uiState.affinityClubs,
                        clubPosts = uiState.clubPosts,
                        accessorySwaps = uiState.accessorySwaps,
                        solidarityWalks = uiState.solidarityWalks,
                        onToggleJoinClub = { viewModel.toggleJoinClub(it) },
                        onPostToClub = { clubId, text -> viewModel.postToClub(clubId, text) },
                        onPublishSwap = { title, cat, cond, price, isFree, sec, desc, photo ->
                            viewModel.publishAccessorySwap(title, cat, cond, price, isFree, sec, desc, photo)
                        },
                        onClaimSwap = { viewModel.claimAccessorySwap(it) },
                        onToggleJoinSolidarity = { viewModel.toggleJoinSolidarityWalk(it) },
                        dogGrowthEntries = uiState.dogGrowthEntries,
                        onAddGrowthEntry = { month, kg, cm, milestone, note, photo ->
                            viewModel.addDogGrowthEntry(month, kg, cm, milestone, note, photo)
                        },
                        liveSittingReports = uiState.liveSittingReports,
                        onPublishLiveSittingReport = { dog, meal, walk, potty, mood, photo ->
                            viewModel.publishLiveSittingReport(dog, meal, walk, potty, mood, photo)
                        },
                        onAddRecommendedPro = { name, cat, sec, phone, addr, desc, rating ->
                            viewModel.addRecommendedProfessional(name, cat, sec, phone, addr, desc, rating)
                        },
                        proAppointments = uiState.proAppointments,
                        onBookPetSitting = { offer, dogName, dogBreed, dateDisplay, timeSlot, notes, contractAccepted, emergencyVetAuthorized ->
                            viewModel.bookPetSittingAppointment(offer, dogName, dogBreed, dateDisplay, timeSlot, notes, contractAccepted, emergencyVetAuthorized)
                        },
                        onOpenDogReadinessQuiz = { viewModel.openDogReadinessQuiz() },
                        onOpenIdealDogQuiz = { viewModel.openIdealDogQuiz() },
                        onOpenShelterShowcase = { isShelterShowcaseOpen = true },
                        coWalkRequests = uiState.coWalkRequests,
                        timeCreditTransactions = uiState.timeCreditTransactions,
                        onPublishCoWalkRequest = { reason, dogName, breed, size, sec, sched, notes ->
                            viewModel.publishNeighborhoodCoWalkRequest(reason, dogName, breed, size, sec, sched, notes)
                        },
                        onVolunteerForCoWalk = { viewModel.volunteerForNeighborhoodCoWalk(it) },
                        onSpendTimeCredit = { title, pts -> viewModel.spendTimeCreditForHelp(title, pts) },
                        walkPolls = uiState.walkPolls,
                        sharedWalkPhotos = uiState.sharedWalkPhotos,
                        onCreateWalkPoll = { walkId, q, opts -> viewModel.createWalkPoll(walkId, q, opts) },
                        onVoteWalkPoll = { pollId, optId -> viewModel.voteWalkPoll(pollId, optId) },
                        onAddSharedWalkPhoto = { walkId, title, uri, cap -> viewModel.addSharedWalkPhoto(walkId, title, uri, cap) },
                        walkGpsTracks = uiState.walkGpsTracks,
                        onSaveWalkGpsTrack = { spot, km, mins -> viewModel.saveWalkGpsTrack(spot, km, mins) },
                        wazeReports = uiState.wazeReports,
                        onAddWazeMapReport = { t, loc, sec, note -> viewModel.addWazeMapReport(t, loc, sec, note) },
                        onConfirmWazeMapReport = { viewModel.confirmWazeMapReport(it) },
                        monthlyChallenges = uiState.monthlyChallenges,
                        proReviews = uiState.proReviews,
                        onSubmitVerifiedProReview = { apptId, proId, stars, comment ->
                            viewModel.submitVerifiedProReview(apptId, proId, stars, comment)
                        },
                        selectedTab = selectedCommunityTab,
                        onSelectTab = { selectedCommunityTab = it },
                        onOpenSubscription = { tab -> viewModel.openSubscriptionDialog(tab) }
                    )
                    }
                }

                MainNavTab.CHATS -> {
                    MatchesAndChatScreen(
                        matches = uiState.matches,
                        activeChat = uiState.activeChatMatch,
                        favorites = uiState.favorites,
                        onSelectMatch = { match -> viewModel.openChat(match) },
                        onBackFromChat = { viewModel.closeChat() },
                        onSendMessage = { text -> viewModel.sendMessage(text) },
                        onProposeWalk = { profile -> viewModel.openWalkInviteModal(profile) },
                        onRemoveFavorite = { fav -> viewModel.removeFavorite(fav) },
                        onSendFavoriteNow = { fav -> viewModel.triggerInstantSendFavorite(fav) },
                        onGenerateAiMessage = { profile, tone, instruction, onResult ->
                            viewModel.generateAiIcebreaker(profile, tone, instruction, onResult)
                        },
                        isGeneratingAi = uiState.isGeneratingAiMessage,
                        userPhoneNumber = uiState.userProfile.phoneNumber,
                        onSendPhotoMessage = { photoUri -> viewModel.sendPhotoMessage(photoUri) },
                        onSendVoiceMemo = { sec -> viewModel.sendVoiceMemo(sec) },
                        onSendWalkAppointment = { loc, dt, note -> viewModel.sendWalkAppointment(loc, dt, note) },
                        onRespondToWalkProposal = { matchId, messageId, walkOrApptId, accept ->
                            viewModel.respondToWalkProposal(matchId, messageId, walkOrApptId, accept)
                        },
                        onShareLocation = { name, lat, lon -> viewModel.shareLiveLocation(name, lat, lon) },
                        trustedSafetyContact = uiState.userProfile.trustedSafetyContact,
                        safetyWalkSessions = uiState.safetyWalkSessions,
                        onStartSafetyWalk = { partner, loc, dt, contactName, contactPhone, expectedMins ->
                            viewModel.startSafetyWalkSession(partner, loc, dt, contactName, contactPhone, expectedMins)
                        },
                        onConfirmReturnedSafely = { sessionId ->
                            viewModel.confirmReturnedSafely(sessionId)
                        },
                        onTriggerDeadManAlert = { sessionId ->
                            viewModel.triggerDeadManAlert(sessionId)
                        },
                        onSendWouldYouRather = { question, chosen ->
                            viewModel.sendWouldYouRatherInChat(question, chosen)
                        },
                        isProAccount = uiState.userProfile.isProAccount,
                        onOpenAdminSupportCenter = { initialTab, initialCategory ->
                            adminMessagingState = initialTab to initialCategory
                        },
                        onReportAndMonitorUser = { targetProfile ->
                            reportSurveillanceTarget = targetProfile
                        },
                        onArchiveOrDeleteConversation = { match ->
                            viewModel.archiveOrDeleteConversation(match)
                        },
                        allProfiles = uiState.profiles,
                        incomingLikeUserIds = uiState.incomingLikeUserIds,
                        isPremium = uiState.userProfile.isPremium || isSupervisor,
                        dailyAiRemaining = (DogDatingViewModel.FREE_DAILY_AI_ICEBREAKER_LIMIT - uiState.dailyAiIcebreakersUsed).coerceAtLeast(0),
                        onOpenSubscription = { tab -> viewModel.openSubscriptionDialog(tab) },
                        onOpenProfileDetails = { profile -> viewModel.openProfileDetails(profile) },
                        onLikeBack = { profile -> viewModel.onSwipeRight(profile) },
                        userProfile = uiState.userProfile
                    )
                }

                MainNavTab.PROFILE -> {
                    MyProfileScreen(
                        userProfile = uiState.userProfile,
                        onOpenCreateAccount = { viewModel.openCreateAccountDialog() },
                        onLogout = { viewModel.logout() },
                        onDeleteAccount = { viewModel.deleteAccount() },
                        onOpenMasterCertification = { viewModel.openMasterCertification() },
                        onAddDogPhoto = { uri -> viewModel.addDogPhoto(uri) },
                        onRemoveDogPhoto = { uri -> viewModel.removeDogPhoto(uri) },
                        onSetSelfieDuoPhoto = { uri -> viewModel.setSelfieDuoPhoto(uri) },
                        onSetPersonPhoto = { uri -> viewModel.setPersonPhoto(uri) },
                        areSwipeRemindersEnabled = uiState.areSwipeRemindersEnabled,
                        areMessageAlertsEnabled = uiState.areMessageAlertsEnabled,
                        onToggleSwipeReminders = { viewModel.toggleDailySwipeReminders(it) },
                        onToggleMessageAlerts = { viewModel.toggleMessageAlerts(it) },
                        onToggleNotifyOnNewNearbyProfile = { viewModel.setNotifyOnNewNearbyProfile(it) },
                        onOpenTutorial = { viewModel.openTutorial() },
                        isDarkMode = isDark,
                        onToggleDarkMode = { viewModel.toggleDarkMode() },
                        wallpaperStyle = uiState.wallpaperStyle,
                        onSelectWallpaperStyle = { viewModel.setWallpaperStyle(it) },
                        onOpenAiSupport = { viewModel.openAiSupport("PROFILE") },
                        selectedLogoId = uiState.selectedLogoId,
                        onOpenLogoSelection = { viewModel.openLogoSelection() },
                        onUpdateLocality = { newLoc, lat, lon -> viewModel.updateLocality(newLoc, lat, lon) },
                        onOpenDogProfile = { dog -> viewModel.openDogProfile(dog) },
                        onUpdateDogHealthRecord = { viewModel.updateDogHealthRecord(it) },
                        healthReminders = uiState.healthReminders,
                        onAddHealthReminder = { title, due, freq, cat, notes -> viewModel.addHealthReminder(title, due, freq, cat, notes) },
                        onToggleHealthReminder = { viewModel.toggleHealthReminder(it) },
                        onToggleReminderNotification = { id, enabled -> viewModel.toggleReminderNotification(id, enabled) },
                        onDeleteHealthReminder = { viewModel.deleteHealthReminder(it) },
                        onTriggerTestHealthNotification = { viewModel.triggerHealthReminderNotification(it) },
                        onUpdateSocialNetworks = { ig, tt, fb, petIg -> viewModel.updateSocialNetworks(ig, tt, fb, petIg) },
                        onToggleProStatus = { isPro, businessName -> viewModel.setProAccountStatus(isPro, businessName) },
                        onOpenProWorkspace = { currentTab = MainNavTab.PRO_AGENDA },
                        onOpenAdminDashboard = { viewModel.openAdminDialog() },
                        adminTotalMembers = uiState.profiles.size,
                        adminPendingTickets = adminPendingTickets,
                        adminPendingCertifs = adminPendingCertifs,
                        adminOpenAlerts = adminOpenAlerts,
                        onOpenAdminTab = { tab -> viewModel.openAdminDialog(tab) },
                        onCleanupDemoProfiles = { viewModel.cleanupDemoProfilesAdmin() },
                        lastWalkTracker = uiState.lastWalkTracker,
                        parkStamps = uiState.parkStamps,
                        onRecordLastWalkNow = { viewModel.recordLastWalkNow() },
                        onOpenOneHandWalkMode = { viewModel.openOneHandWalkMode() },
                        onToggleFlashWalk = { active, hours, note -> viewModel.toggleFlashWalk(active, hours, note) },
                        onUpdateTrustedSafetyContact = { name, phone -> viewModel.updateTrustedSafetyContact(name, phone) },
                        onOpenDogReadinessQuiz = { viewModel.openDogReadinessQuiz() },
                        onToggleIncognitoPause = { paused, reason -> viewModel.toggleIncognitoPause(paused, reason) },
                        onSelectActiveWalkDog = { dogId -> viewModel.selectActiveWalkDog(dogId) },
                        onOpenHealthHub = { tab -> healthHubInitialTab = tab },
                        onOpenDailyTools = { tab -> dailyToolsInitialTab = tab },
                        onOpenIdealDogQuiz = { viewModel.openIdealDogQuiz() },
                        onOpenShelterShowcase = { isShelterShowcaseOpen = true },
                        onOpenBetaFeedback = { isBetaFeedbackOpen = true },
                        menuLayoutStyle = uiState.menuLayoutStyle,
                        onOpenMenuLayoutPicker = { isMenuLayoutPickerOpen = true },
                        onOpenAdminSupportCenter = { initialTab, initialCategory ->
                            adminMessagingState = initialTab to initialCategory
                        },
                        appExperienceMode = uiState.appExperienceMode,
                        onSetExperienceMode = { viewModel.setAppExperienceMode(it) },
                        onOpenSubscription = { tab -> viewModel.openSubscriptionDialog(tab) },
                        userLatitude = uiState.userLatitude,
                        userLongitude = uiState.userLongitude
                    )
                }
            }
        }
    }
    }

    // Modal 1: Filter Dialog
    if (uiState.isFilterDialogVisible) {
        FilterDialog(
            currentCriteria = uiState.filterCriteria,
            totalMatchingProfiles = filteredList.size,
            allProfiles = uiState.profiles,
            onDismiss = { viewModel.closeFilterDialog() },
            onApply = { newCriteria -> viewModel.applyFilters(newCriteria) },
            onReset = { viewModel.resetFilters() }
        )
    }

    // Modal 2: Match Celebration Dialog
    uiState.currentMatchCelebration?.let { profile ->
        MatchCelebrationDialog(
            matchedProfile = profile,
            userDogName = uiState.userProfile.dogName,
            onProposeWalk = {
                viewModel.openWalkInviteModal(profile)
            },
            onSendMessage = {
                viewModel.dismissMatchCelebration()
                currentTab = MainNavTab.CHATS
                val match = uiState.matches.find { it.profile.id == profile.id }
                if (match != null) {
                    viewModel.openChat(match)
                }
            },
            onDismiss = { viewModel.dismissMatchCelebration() }
        )
    }

    // Modal 3: Profile Detail Dialog
    uiState.viewingProfileDetails?.let { profile ->
        ProfileDetailDialog(
            profile = profile,
            onDismiss = { viewModel.closeProfileDetails() },
            onLike = { viewModel.onSwipeRight(profile) },
            onPass = { viewModel.onSwipeLeft(profile) },
            onSuperWoof = { viewModel.onSuperWoof(profile) },
            onAddToFavorites = { viewModel.openFavoriteDialog(profile) },
            onOpenDogProfile = { dog -> viewModel.openDogProfile(dog) },
            userWalkTimeSlots = uiState.userProfile.walkTimeSlots,
            currentUserHasPet = uiState.userProfile.hasPet,
            userProfile = uiState.userProfile,
            onReactToPhoto = { targetLabel -> photoReactionModalState = profile to targetLabel },
            onProposeDiscoveryWalk = {
                viewModel.closeProfileDetails()
                viewModel.openDiscoveryWalkDialog(profile)
            },
            onReportAndMonitor = {
                viewModel.closeProfileDetails()
                reportSurveillanceTarget = profile
            }
        )
    }

    // Modal 4: Duo Walk Invitation Dialog
    uiState.walkInviteTarget?.let { profile ->
        DuoWalkInviteDialog(
            targetProfile = profile,
            userLat = uiState.userLatitude,
            userLon = uiState.userLongitude,
            onDismiss = { viewModel.closeWalkInviteModal() },
            onConfirmWalk = { location, dateTime, notes ->
                viewModel.createDuoWalk(profile, location, dateTime, notes)
                currentTab = MainNavTab.CHATS
            }
        )
    }

    // Modal 5: Create / Edit Account Dialog
    if (uiState.isCreateAccountOpen) {
        CreateAccountDialog(
            initialData = uiState.userProfile,
            onDismiss = { viewModel.closeCreateAccountDialog() },
            onAccountCreated = { updated -> viewModel.createOrUpdateAccount(updated) }
        )
    }

    // Modal 5ter: Récapitulatif & explication à la toute première ouverture (avant création de compte)
    if (uiState.isWelcomeRecapOpen) {
        WelcomeAppRecapDialog(
            initialExperienceMode = uiState.appExperienceMode,
            onContinue = { selectedMode ->
                viewModel.dismissWelcomeRecap(selectedMode)
            }
        )
    }

    // Modal 5bis: Personnalisation après création du compte (Disposition du menu & Logo)
    if (uiState.isFirstUsePersonalizationOpen) {
        FirstUsePersonalizationDialog(
            initialLogoId = uiState.selectedLogoId,
            initialMenuLayoutStyle = uiState.menuLayoutStyle,
            onApplyPersonalization = { logoId, style ->
                viewModel.completeFirstUsePersonalization(logoId, style)
            },
            onSkip = { viewModel.dismissFirstUsePersonalization() }
        )
    }

    // Modal 6: Onboarding Tutorial (Premier lancement ou révision)
    if (!uiState.isWelcomeRecapOpen && !uiState.isFirstUsePersonalizationOpen && uiState.isTutorialOpen) {
        OnboardingTutorialDialog(
            onDismiss = { viewModel.closeTutorial() },
            isProAccount = uiState.userProfile.isProAccount
        )
    }

    // Modal 7: Add To Favorites Dialog (Secret delayed question)
    uiState.favoriteDialogTarget?.let { profile ->
        AddToFavoritesDialog(
            targetProfile = profile,
            onDismiss = { viewModel.closeFavoriteDialog() },
            onConfirmFavorite = { favoriteItem ->
                viewModel.addFavorite(favoriteItem)
            }
        )
    }

    // Modal 8: Walk Review & Rating Dialog (Souvenir photo, QCM, Stars, AI assistance)
    uiState.walkReviewTarget?.let { walk ->
        WalkReviewDialog(
            walk = walk,
            onDismiss = { viewModel.closeWalkReviewDialog() },
            onSaveReview = { report, souvenirPhotoUri ->
                viewModel.saveWalkReview(walk.id, report, souvenirPhotoUri)
            }
        )
    }

    // Modal 9: Certified Master Dialog (Selfie verification + code)
    if (uiState.isMasterCertifOpen) {
        MasterCertificationDialog(
            currentPhotoUri = uiState.userProfile.certificationPhotoUri,
            currentText = uiState.userProfile.certificationText,
            userName = "${uiState.userProfile.firstName} ${uiState.userProfile.lastName}".trim().ifBlank { "Maître DogDate" },
            userEmail = uiState.userProfile.email.ifBlank { uiState.firebaseAuthEmail ?: "" },
            dogName = uiState.userProfile.dogName,
            senderUserId = viewModel.getEffectiveUserId(),
            userLocality = uiState.userProfile.locality,
            userLatitude = uiState.userLatitude ?: uiState.userProfile.latitude.takeIf { it != 0.0 },
            userLongitude = uiState.userLongitude ?: uiState.userProfile.longitude.takeIf { it != 0.0 },
            onDismiss = { viewModel.closeMasterCertification() },
            onConfirmCertification = { photoUri, verificationText ->
                viewModel.saveMasterCertification(photoUri, verificationText)
            }
        )
    }

    // Modal 12: Admin Supervisor Dashboard
    if (uiState.isAdminDialogOpen && isSupervisor) {
        val mergedAdminProfiles = remember(uiState.profiles, uiState.adminUsers) {
            com.example.model.AdminAccountHelper.mergeProfilesAndAdminUsers(
                datingProfiles = uiState.profiles,
                adminUsers = uiState.adminUsers
            )
        }
        com.example.ui.components.AdminDashboardDialog(
            adminEmail = uiState.userProfile.email.ifBlank { uiState.firebaseAuthEmail ?: com.example.utils.BackgroundEmailHelper.DOGDATE_SUPPORT_EMAIL },
            profiles = mergedAdminProfiles,
            liveCheckIns = uiState.liveParkCheckIns,
            reports = uiState.moderationReports,
            lostDogAlerts = uiState.lostDogAlerts,
            initialTab = uiState.initialAdminTab,
            onApproveCertification = { userId -> viewModel.approveCertification(userId) },
            onRejectCertification = { userId -> viewModel.rejectCertification(userId) },
            onSetCertificationStatus = { userId, approve, onResult ->
                if (approve) viewModel.approveCertification(userId, onResult)
                else viewModel.rejectCertification(userId, onResult)
            },
            onSendBroadcastMessage = { title, message, targetUserId -> viewModel.sendAdminBroadcastMessage(title, message, targetUserId) },
            onDeleteUser = { userId -> viewModel.deleteUserAdmin(userId) },
            onTakeModerationAction = { reportId, decision, details ->
                viewModel.takeModerationAction(reportId, decision, details)
            },
            onRequestAiReportAdvice = { report, onAdviceReady ->
                viewModel.requestAiModerationAdvice(report, onAdviceReady)
            },
            onToggleUserProStatus = { userId, isPro ->
                viewModel.toggleUserProStatusAdmin(userId, isPro)
            },
            onResolveLostDogAlert = { alertId ->
                viewModel.markLostDogFound(alertId)
            },
            onToggleSurveillance = { userId, underSurveillance, reason ->
                viewModel.setProfileSurveillanceAdmin(userId, underSurveillance, reason)
            },
            surveillanceActivityLogsMap = uiState.surveillanceActivityLogsMap,
            auditingUserId = uiState.auditingUserId,
            onLoadSurveillanceLogs = { userId -> viewModel.loadSurveillanceActivityLogs(userId) },
            onRunSurveillanceAiAudit = { userId -> viewModel.runFullSurveillanceAiAudit(userId) },
            onBanUser = { profile, reason -> viewModel.banUserAdmin(profile, reason) },
            onCleanupDemoProfiles = { viewModel.cleanupDemoProfilesAdmin() },
            onSuggestAiSupportReply = { item, hint -> viewModel.suggestAdminSupportReply(item, hint) },
            onSuggestAiPrivateMessage = { name, dog, city, hint -> viewModel.suggestAdminPrivateMessage(name, dog, city, hint) },
            onSuggestAiAnnouncement = { hint -> viewModel.suggestAdminAnnouncement(hint) },
            onToggleUserPremium = { userId, isPrem -> viewModel.toggleUserPremiumAdmin(userId, isPrem) },
            onToggleUserProSubscribed = { userId, isProSub -> viewModel.toggleUserProSubscribedAdmin(userId, isProSub) },
            onSetUserPlanPreset = { userId, preset, onResult ->
                viewModel.setUserPlanPresetAdmin(userId, preset, onResult)
            },
            sponsorAds = uiState.sponsorAds,
            onSaveSponsorAd = { sponsorName, title, desc, category, promoCode, ctaLabel, targetUrl ->
                viewModel.saveSponsorAdAdmin(sponsorName, title, desc, category, promoCode, ctaLabel, targetUrl)
            },
            onToggleSponsorAdActive = { adId, isActive ->
                viewModel.toggleSponsorAdActiveAdmin(adId, isActive)
            },
            onDeleteSponsorAd = { adId ->
                viewModel.deleteSponsorAdAdmin(adId)
            },
            onDismiss = { viewModel.closeAdminDialog() }
        )
    }

    // Modal 10: AI Support Live Chat
    uiState.aiSupportTargetPage?.let { contextPage ->
        AiSupportChatDialog(
            contextPage = contextPage,
            userName = "${uiState.userProfile.firstName} ${uiState.userProfile.lastName}".trim().ifBlank { "Utilisateur DogDate" },
            userEmail = uiState.userProfile.email.ifBlank { uiState.firebaseAuthEmail ?: "" },
            dogName = uiState.userProfile.dogName,
            senderUserId = viewModel.getEffectiveUserId(),
            userLocality = uiState.userProfile.locality,
            userLatitude = uiState.userLatitude ?: uiState.userProfile.latitude.takeIf { it != 0.0 },
            userLongitude = uiState.userLongitude ?: uiState.userProfile.longitude.takeIf { it != 0.0 },
            onDismiss = { viewModel.closeAiSupport() },
            onAskAi = { question, history ->
                viewModel.askAiSupport(question, history)
            }
        )
    }

    // Modal 11: Logo Selection Dialog (7 propositions de logos)
    if (uiState.isLogoSelectionOpen) {
        LogoSelectionDialog(
            selectedLogoId = uiState.selectedLogoId,
            onSelectLogo = { logo -> viewModel.selectLogo(logo.id) },
            onDismiss = { viewModel.closeLogoSelection() }
        )
    }

    // Modal 12: Écran dédié au Profil du Chien (Galerie photo, nom, âge, race, tempérament)
    uiState.viewingDogProfile?.let { dog ->
        DogProfileScreen(
            dog = dog,
            ownerName = uiState.viewingProfileDetails?.human?.name ?: uiState.userProfile.firstName,
            ownerCity = uiState.viewingProfileDetails?.human?.city ?: uiState.userProfile.locality,
            onBack = { viewModel.closeDogProfile() },
            onProposeWalk = {
                val profile = uiState.viewingProfileDetails
                if (profile != null) {
                    viewModel.closeDogProfile()
                    viewModel.openWalkInviteModal(profile)
                }
            }
        )
    }

    // Modal 13: Affiche officielle SOS Chien Perdu (Partage, Appel d'urgence, Impression)
    uiState.selectedLostDogForPoster?.let { alert ->
        SosDogPosterDialog(
            alert = alert,
            onDismiss = { viewModel.closeSosPoster() }
        )
    }

    // Modal 14: Réaction directe sur une photo ou un élément de profil
    photoReactionModalState?.let { (profile, initialLabel) ->
        PhotoReactionDialog(
            profile = profile,
            initialTargetLabel = initialLabel,
            onSendReaction = { photoLabel, emoji, comment ->
                viewModel.sendPhotoReaction(profile, photoLabel, emoji, comment)
            },
            onDismiss = { photoReactionModalState = null }
        )
    }

    // Modal 15: Proposition de Co-balade « Découverte » (pour profils sans animal)
    uiState.discoveryWalkTarget?.let { profile ->
        DiscoveryWalkProposalDialog(
            profile = profile,
            onConfirm = { note ->
                viewModel.proposeDiscoveryWalk(profile, note)
                currentTab = MainNavTab.CHATS
            },
            onDismiss = { viewModel.closeDiscoveryWalkDialog() }
        )
    }

    // Modal 16: Mode « Une main / Laisse en main »
    if (uiState.isOneHandWalkModeOpen) {
        val spot = uiState.userProfile.favoriteWalkSpot.ifBlank { "Parc à proximité" }
        OneHandWalkModeDialog(
            favoriteSpot = spot,
            hasActiveSafetyWalk = uiState.safetyWalkSessions.any { !it.returnedSafely },
            onQuickCheckIn = {
                viewModel.startParkCheckIn(
                    parkName = spot,
                    durationMinutes = 45,
                    note = "En balade maintenant (Mode Laisse en main) 🦮"
                )
            },
            onQuickDangerAlert = { viewModel.openReportDanger() },
            onRecordWalkDone = { viewModel.recordLastWalkNow(spot) },
            onConfirmSafeReturn = {
                uiState.safetyWalkSessions.filter { !it.returnedSafely }.forEach {
                    viewModel.confirmReturnedSafely(it.id)
                }
            },
            onQuickVoiceStatus = { msg -> viewModel.toggleFlashWalk(true, 1, msg) },
            onDismiss = { viewModel.closeOneHandWalkMode() }
        )
    }

    // Modal 17: Signalement de danger rapide depuis le Mode Laisse en main ou Simplifié
    if (uiState.isReportDangerOpen) {
        ReportDangerDialog(
            initialSector = uiState.userProfile.locality,
            onDismiss = { viewModel.closeReportDanger() },
            onReport = { type, title, sector, details, desc ->
                viewModel.reportDanger(type, title, sector, details, desc)
            }
        )
    }

    // Modal 18: Test d'adoption responsable ("Suis-je fait pour avoir un chien avant qu'il finisse à la SPA !!")
    if (uiState.isDogReadinessQuizOpen) {
        DogReadinessQuizDialog(
            onDismiss = { viewModel.closeDogReadinessQuiz() },
            isLoggedIn = uiState.isLoggedIn,
            onChoosePetlessSignup = if (!uiState.isLoggedIn) {
                { viewModel.closeDogReadinessQuiz() }
            } else null,
            onOpenSolidarityWalks = if (uiState.isLoggedIn) {
                { currentTab = MainNavTab.DUO_WALKS }
            } else null
        )
    }

    // Modal 19: Quiz « Quel type de chien est fait pour moi ? »
    if (uiState.isIdealDogQuizOpen) {
        IdealDogQuizDialog(
            onDismiss = { viewModel.closeIdealDogQuiz() },
            onOpenShelterShowcase = {
                viewModel.closeIdealDogQuiz()
                isShelterShowcaseOpen = true
            }
        )
    }

    // Modal 20: Espace Refuges SPA & Adoption responsable (France)
    if (isShelterShowcaseOpen) {
        ShelterAdoptableDogsDialog(
            onDismiss = { isShelterShowcaseOpen = false },
            shelterDogs = uiState.shelterAdoptableDogs,
            solidarityWalks = uiState.solidarityWalks,
            currentUserId = viewModel.getEffectiveUserId(),
            userLatitude = uiState.userLatitude ?: uiState.userProfile.latitude,
            userLongitude = uiState.userLongitude ?: uiState.userProfile.longitude,
            bookmarkedDogIds = bookmarkedShelterDogIds,
            onToggleBookmarkDog = { dogId ->
                bookmarkedShelterDogIds = if (dogId in bookmarkedShelterDogIds) {
                    bookmarkedShelterDogIds - dogId
                } else {
                    bookmarkedShelterDogIds + dogId
                }
            },
            onToggleJoinSolidarityWalk = { eventId ->
                viewModel.toggleJoinSolidarityWalk(eventId)
            },
            onOpenSolidarityCommunityTab = {
                selectedCommunityTab = CommunityTab.CLUBS_AND_SWAP
                currentTab = MainNavTab.DUO_WALKS
            },
            onRequestAdoptionOrPartnership = { subject, details ->
                val fullName = "${uiState.userProfile.firstName} ${uiState.userProfile.lastName}"
                    .trim()
                    .ifBlank { "Membre DogDate" }
                val effectiveEmail = uiState.userProfile.email.takeIf { it.contains("@") }
                    ?: uiState.firebaseAuthEmail
                    ?: com.example.utils.BackgroundEmailHelper.DOGDATE_SUPPORT_EMAIL
                com.example.utils.BackgroundEmailHelper.sendHumanVerificationRequest(
                    context = context,
                    userName = fullName,
                    userEmail = effectiveEmail,
                    dogName = uiState.userProfile.dogName,
                    senderUserId = viewModel.getEffectiveUserId(),
                    requestType = "REFUGE_SPA",
                    subject = subject,
                    messageDetails = details,
                    showFeedbackToast = false,
                    locality = uiState.userProfile.locality,
                    latitude = uiState.userLatitude ?: uiState.userProfile.latitude.takeIf { it != 0.0 },
                    longitude = uiState.userLongitude ?: uiState.userProfile.longitude.takeIf { it != 0.0 }
                )
                viewModel.logUserAdminTicketToChat(subject, details)
            },
            onOpenReadinessQuiz = {
                isShelterShowcaseOpen = false
                viewModel.openDogReadinessQuiz()
            },
            onOpenIdealDogQuiz = {
                isShelterShowcaseOpen = false
                viewModel.openIdealDogQuiz()
            }
        )
    }

    // Modal 21: Hub Santé, Toxicité IA, Signaux d'apaisement IA, Éducation +, ID & Valise
    healthHubInitialTab?.let { initialTab ->
        DogHealthAndEducationHubDialog(
            initialTab = initialTab,
            userProfile = uiState.userProfile,
            completedTrainingSteps = uiState.completedTrainingSteps,
            travelChecklistIdsChecked = uiState.travelChecklistIdsChecked,
            onToggleTrainingStep = { viewModel.toggleTrainingStep(it) },
            onToggleTravelItem = { viewModel.toggleTravelChecklistItem(it) },
            onUpdateCarePassport = { viewModel.updateCarePassport(it) },
            onAnalyzeFoodWithAi = { query, photoUri, onResult ->
                viewModel.analyzeFoodToxicityWithAi(query, photoUri, onResult)
            },
            onAnalyzeCalmingWithAi = { photoUri, notes, onResult ->
                viewModel.analyzeCalmingSignalsWithAi(photoUri, notes, onResult)
            },
            onDismiss = { healthHubInitialTab = null }
        )
    }

    // Modal 22: Questionnaire Période de Test Bêta & Suggestions d'amélioration
    if (isBetaFeedbackOpen) {
        BetaFeedbackDialog(
            userProfile = uiState.userProfile,
            onSubmitFeedback = { submission ->
                val fullName = "${uiState.userProfile.firstName} ${uiState.userProfile.lastName}"
                    .trim()
                    .ifBlank { "Testeur DogDate" }
                val effectiveEmail = submission.followUpEmail
                    .takeIf { it.contains("@") }
                    ?: uiState.userProfile.email.takeIf { it.contains("@") }
                    ?: uiState.firebaseAuthEmail
                    ?: com.example.utils.BackgroundEmailHelper.DOGDATE_SUPPORT_EMAIL
                com.example.utils.BackgroundEmailHelper.sendHumanVerificationRequest(
                    context = context,
                    userName = fullName,
                    userEmail = effectiveEmail,
                    dogName = uiState.userProfile.dogName,
                    senderUserId = viewModel.getEffectiveUserId(),
                    requestType = "QUESTIONNAIRE_BETA",
                    subject = BetaFeedbackHelper.buildSubject(submission),
                    messageDetails = BetaFeedbackHelper.buildFormattedReport(
                        submission = submission,
                        userName = fullName,
                        locality = uiState.userProfile.locality
                    ),
                    showFeedbackToast = true,
                    locality = uiState.userProfile.locality,
                    latitude = uiState.userLatitude ?: uiState.userProfile.latitude.takeIf { it != 0.0 },
                    longitude = uiState.userLongitude ?: uiState.userProfile.longitude.takeIf { it != 0.0 }
                )
                com.example.utils.GoogleSheetsBetaHelper.appendBetaFeedbackRow(
                    context = context,
                    submission = submission,
                    userName = fullName,
                    locality = uiState.userProfile.locality,
                    userEmail = effectiveEmail
                )
            },
            onDismiss = { isBetaFeedbackOpen = false }
        )
    }

    // Modal 23: Messagerie Administration & Suivi des Tickets Utilisateur
    adminMessagingState?.let { (initialTab, initialCategory) ->
        UserAdminMessagingDialog(
            userProfile = uiState.userProfile,
            currentUserId = viewModel.getEffectiveUserId(),
            initialTab = initialTab,
            initialCategory = initialCategory,
            userLatitude = uiState.userLatitude,
            userLongitude = uiState.userLongitude,
            onMessageLoggedToChat = { subj, body ->
                viewModel.logUserAdminTicketToChat(subj, body)
            },
            onDismiss = { adminMessagingState = null }
        )
    }

    // Modal 24: Signalement utilisateur & mise sous surveillance du profil
    reportSurveillanceTarget?.let { target ->
        ReportAndSurveillanceDialog(
            targetProfile = target,
            onConfirmReport = { reason, details ->
                viewModel.reportAndMonitorUser(target, reason, details)
            },
            onDismiss = { reportSurveillanceTarget = null }
        )
    }

    // Modal 25: Balade Éclair ouverte depuis le menu central
    if (isFlashWalkModalOpen) {
        FlashWalkToggleDialog(
            currentNote = uiState.userProfile.flashWalkNote,
            onActivate = { hours, note -> viewModel.toggleFlashWalk(true, hours, note) },
            onDismiss = { isFlashWalkModalOpen = false }
        )
    }

    // Modal 26: Hub Outils Quotidiens (Budget Toutou, Routine & Chrono, Calculateurs)
    dailyToolsInitialTab?.let { initialTab ->
        DogDailyToolsHubDialog(
            initialTab = initialTab,
            userId = viewModel.getEffectiveUserId(),
            userProfile = uiState.userProfile,
            onOpenEveningSitting = {
                dailyToolsInitialTab = null
                currentTab = MainNavTab.DUO_WALKS
                selectedCommunityTab = CommunityTab.SERVICES
            },
            onDismiss = { dailyToolsInitialTab = null }
        )
    }

    // Modal 27: Sélecteur visuel de disposition du menu & barre du bas
    if (isMenuLayoutPickerOpen) {
        MenuLayoutPickerDialog(
            currentStyle = uiState.menuLayoutStyle,
            onSelectStyle = { style -> viewModel.setMenuLayoutStyle(style) },
            onDismiss = { isMenuLayoutPickerOpen = false }
        )
    }

    // Modal 28: Menu plein écran déclenché par les 9 carrés en bas au centre
    if (isCenterNavMenuOpen) {
        val sittingIds = uiState.dogSittingRequests.map { it.id }.toSet()
        val pendingSittingCount = uiState.dogSittingRequests.count { !it.isFulfilled } +
            uiState.coWalkRequests.count { cw ->
                !cw.isMatched && cw.id !in sittingIds && (
                    cw.reasonBadge.contains("soirée", ignoreCase = true) ||
                        cw.reasonBadge.contains("garde", ignoreCase = true) ||
                        cw.reasonBadge.contains("propose", ignoreCase = true) ||
                        cw.reasonBadge.contains("🌙") ||
                        cw.reasonBadge.contains("🤝")
                    )
            }
        CenterMenuFullScreenDialog(
            selectedLogoId = uiState.selectedLogoId,
            menuLayoutStyle = uiState.menuLayoutStyle,
            appExperienceMode = uiState.appExperienceMode,
            currentTab = currentTab,
            selectedCommunityTab = selectedCommunityTab,
            isAdvancedSearchMode = isAdvancedSearchMode,
            isProAccount = uiState.userProfile.isProAccount,
            isSupervisor = isSupervisor,
            hasPet = uiState.userProfile.hasPet,
            isDarkMode = isDark,
            unreadMatchCount = unreadMatchCount,
            hasLostDogAlert = uiState.lostDogAlerts.any { !it.isFound },
            activeFilterCount = uiState.filterCriteria.activeFilterCount,
            pendingSittingCount = pendingSittingCount,
            shelterDirectoryCount = com.example.data.ExtendedDogDateData.ILLE_ET_VILAINE_SHELTERS.size,
            shelterAdoptableCount = uiState.shelterAdoptableDogs.size,
            solidarityWalkCount = uiState.solidarityWalks.size,
            onDismiss = { isCenterNavMenuOpen = false },
            onSelectMainTab = { targetTab -> currentTab = targetTab },
            onSelectAdvancedSearch = { active -> isAdvancedSearchMode = active },
            onSelectCommunityTab = { cTab -> selectedCommunityTab = cTab },
            onSetExperienceMode = { mode -> viewModel.setAppExperienceMode(mode) },
            onOpenFilters = { viewModel.openFilterDialog() },
            onOpenHealthTools = { healthHubInitialTab = HealthHubTab.TOXICITY },
            onOpenDailyTools = { dailyToolsInitialTab = DailyToolsTab.ROUTINE },
            onOpenFlashWalk = { isFlashWalkModalOpen = true },
            onOpenIdealDogQuiz = { viewModel.openIdealDogQuiz() },
            onOpenShelterShowcase = { isShelterShowcaseOpen = true },
            onOpenMenuLayoutPicker = { isMenuLayoutPickerOpen = true },
            onOpenBetaFeedback = { isBetaFeedbackOpen = true },
            onOpenLogoSelection = { viewModel.openLogoSelection() },
            onToggleDarkMode = { viewModel.toggleDarkMode() },
            onOpenTutorial = { viewModel.openTutorial() },
            onOpenAdminDashboard = { viewModel.openAdminDialog() },
            isPremium = uiState.userProfile.isPremium,
            isProSubscribed = uiState.userProfile.isProSubscribed,
            onOpenSubscription = { tab -> viewModel.openSubscriptionDialog(tab) }
        )
    }

    // Modal 29: Abonnements DogDate Premium & Compte Pro Payant (Google Play Billing)
    if (uiState.isSubscriptionDialogOpen && !isSupervisor) {
        SubscriptionPlansDialog(
            initialTab = uiState.subscriptionDialogInitialTab,
            userProfile = uiState.userProfile,
            billingState = uiState.billingState,
            statusNotice = uiState.subscriptionStatusNotice,
            dailyLikesUsed = uiState.dailyLikesUsed,
            dailyLikesLimit = DogDatingViewModel.FREE_DAILY_LIKES_LIMIT,
            dailySuperWoofsUsed = uiState.dailySuperWoofsUsed,
            dailySuperWoofsLimit = if (uiState.userProfile.isPremium) {
                DogDatingViewModel.PREMIUM_DAILY_SUPER_WOOF_LIMIT
            } else {
                DogDatingViewModel.FREE_DAILY_SUPER_WOOF_LIMIT
            },
            incomingLikesCount = uiState.incomingLikeUserIds.count { uid ->
                uiState.matches.none { it.profile.id == uid }
            },
            onPurchaseSku = { sku ->
                val activity = context as? android.app.Activity
                if (activity != null) {
                    viewModel.launchSubscriptionPurchase(activity, sku)
                }
            },
            onRestorePurchases = { viewModel.restorePlayPurchases() },
            onDismiss = { viewModel.closeSubscriptionDialog() }
        )
    }

    // Modal 30: Publicité Sponsorisée (tous les 20 swipes pour les utilisateurs non Premium)
    if ((uiState.activeSponsorAdModal != null || uiState.isSponsorPartnerFallbackModalOpen) && !isSupervisor) {
        SponsorAdInterstitialDialog(
            sponsorAd = uiState.activeSponsorAdModal,
            totalSwipesCount = uiState.totalSwipesCount,
            onDismiss = { viewModel.dismissSponsorAdModal() },
            onSponsorCtaClick = { ad -> viewModel.onSponsorAdCtaClicked(ad) },
            onOpenPremium = { viewModel.openSubscriptionDialog(0) },
            onBecomeSponsorClick = { adminMessagingState = 0 to "SPONSOR" }
        )
    }

    // Modal 31: Check-in Balade global (ex. depuis la notification 1h avant la balade)
    if (uiState.isCheckInDialogOpen) {
        GoogleWalkCheckInDialog(
            userDogName = uiState.userProfile.activeWalkDog?.name ?: uiState.userProfile.dogName.ifBlank { "mon toutou" },
            initialLatitude = uiState.userLatitude ?: uiState.userProfile.latitude.takeIf { it != 0.0 },
            initialLongitude = uiState.userLongitude ?: uiState.userProfile.longitude.takeIf { it != 0.0 },
            canineWeather = uiState.canineWeather,
            preselectedSpotName = preWalkCheckInSpot,
            onDismiss = {
                viewModel.closeCheckInDialog()
                preWalkCheckInSpot = null
            },
            onConfirmCheckIn = { park, duration, note, lat, lon, isGoogle, distMeters ->
                viewModel.startParkCheckIn(park, duration, note, lat, lon, isGoogle, distMeters)
                preWalkCheckInSpot = null
            }
        )
    }
    }
    }
}
