package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import com.example.utils.ImageStorageHelper
import com.example.ui.theme.*
import com.example.ui.UserProfileData
import com.example.model.*

import com.example.ui.components.AvatarAndEmojiPickerDialog
import com.example.ui.components.AvatarOrPhotoImage
import com.example.ui.components.NeighborhoodSectorPicker
import com.example.ui.components.AppLogoCatalog
import com.example.ui.components.AppLogoOption
import com.example.ui.components.DogProfileCard
import com.example.ui.components.DogProfileDialog
import com.example.ui.components.DogHealthRecordDialog
import com.example.ui.components.HealthDialogTab
import com.example.ui.components.WidgetPreviewDialog
import com.example.ui.components.VetEmergenciesDialog
import com.example.ui.components.EditSocialNetworksDialog
import com.example.ui.components.FlashWalkQuickBanner
import com.example.ui.components.FlashWalkToggleDialog
import com.example.ui.components.LastWalkTimerCard
import com.example.ui.components.ParkPassportDialog
import com.example.ui.components.WalkTimeSlotsAndPromptsSection
import com.example.ui.components.AppExperienceMode
import com.example.ui.components.AppWallpaperStyle
import com.example.utils.SocialMediaHelper
import com.example.data.DogDatingData

private enum class ProfileSectionTab(val label: String, val emoji: String) {
    PROFIL_DUO("Profil & Duo", "🐾"),
    SANTE_OUTILS("Santé & Outils", "🩺"),
    APPARENCE("Apparence", "🎨"),
    AIDE_COMPTE("Aide & Compte", "🛡️")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyProfileScreen(
    userProfile: UserProfileData,
    onOpenCreateAccount: () -> Unit,
    onLogout: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    areSwipeRemindersEnabled: Boolean = true,
    areMessageAlertsEnabled: Boolean = true,
    onToggleSwipeReminders: (Boolean) -> Unit = {},
    onToggleMessageAlerts: (Boolean) -> Unit = {},
    onToggleNotifyOnNewNearbyProfile: (Boolean) -> Unit = {},
    onOpenMasterCertification: () -> Unit = {},
    onAddDogPhoto: (String) -> Unit = {},
    onRemoveDogPhoto: (String) -> Unit = {},
    onSetSelfieDuoPhoto: (String) -> Unit = {},
    onSetPersonPhoto: (String) -> Unit = {},
    onOpenTutorial: () -> Unit = {},
    isDarkMode: Boolean = false,
    onToggleDarkMode: () -> Unit = {},
    wallpaperStyle: AppWallpaperStyle = AppWallpaperStyle.PARC_ENSOLEILLE,
    onSelectWallpaperStyle: (AppWallpaperStyle) -> Unit = {},
    onOpenAiSupport: () -> Unit = {},
    selectedLogoId: String = "crest_dating",
    onOpenLogoSelection: () -> Unit = {},
    onUpdateLocality: (String, Double?, Double?) -> Unit = { _, _, _ -> },
    onOpenDogProfile: ((DogProfile) -> Unit)? = null,
    onUpdateDogHealthRecord: (DogHealthRecord) -> Unit = {},
    healthReminders: List<HealthReminderItem> = emptyList(),
    onAddHealthReminder: (title: String, dueDate: String, frequency: String, category: String, notes: String) -> Unit = { _, _, _, _, _ -> },
    onToggleHealthReminder: (String) -> Unit = {},
    onToggleReminderNotification: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteHealthReminder: (String) -> Unit = {},
    onTriggerTestHealthNotification: (HealthReminderItem) -> Unit = {},
    onUpdateSocialNetworks: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onToggleProStatus: (Boolean, String) -> Unit = { _, _ -> },
    onOpenProWorkspace: () -> Unit = {},
    onOpenAdminDashboard: () -> Unit = {},
    adminTotalMembers: Int = 0,
    adminPendingTickets: Int = 0,
    adminPendingCertifs: Int = 0,
    adminOpenAlerts: Int = 0,
    onOpenAdminTab: (com.example.ui.components.AdminTab) -> Unit = { onOpenAdminDashboard() },
    onCleanupDemoProfiles: () -> Unit = {},
    lastWalkTracker: LastWalkTracker = LastWalkTracker(),
    parkStamps: Map<String, Int> = emptyMap(),
    onRecordLastWalkNow: () -> Unit = {},
    onOpenOneHandWalkMode: () -> Unit = {},
    onToggleFlashWalk: (Boolean, Int, String) -> Unit = { _, _, _ -> },
    onUpdateTrustedSafetyContact: (String, String) -> Unit = { _, _ -> },
    onOpenDogReadinessQuiz: () -> Unit = {},
    onToggleIncognitoPause: (Boolean, String) -> Unit = { _, _ -> },
    onSelectActiveWalkDog: (String) -> Unit = {},
    onOpenHealthHub: (com.example.ui.components.HealthHubTab) -> Unit = {},
    onOpenDailyTools: (com.example.ui.components.DailyToolsTab) -> Unit = {},
    onOpenIdealDogQuiz: () -> Unit = {},
    onOpenShelterShowcase: () -> Unit = {},
    onOpenBetaFeedback: () -> Unit = {},
    menuLayoutStyle: com.example.ui.components.MenuLayoutStyle = com.example.ui.components.MenuLayoutStyle.BARRE_CENTRE,
    onOpenMenuLayoutPicker: () -> Unit = {},
    onOpenAdminSupportCenter: (initialTab: Int, initialCategory: String) -> Unit = { _, _ -> },
    appExperienceMode: AppExperienceMode = AppExperienceMode.BASIC,
    onSetExperienceMode: (AppExperienceMode) -> Unit = {},
    onOpenSubscription: (Int) -> Unit = {},
    userLatitude: Double? = null,
    userLongitude: Double? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isDeleteAccountDialogVisible by remember { mutableStateOf(false) }
    var isMyDogHealthRecordOpen by remember { mutableStateOf(false) }
    var healthRecordInitialTab by remember { mutableStateOf(HealthDialogTab.CARNET) }
    var isWidgetPreviewOpen by remember { mutableStateOf(false) }
    var isVetEmergenciesOpen by remember { mutableStateOf(false) }
    var isEditSocialNetworksOpen by remember { mutableStateOf(false) }
    var isCguDialogOpen by remember { mutableStateOf(false) }
    var isParkPassportOpen by remember { mutableStateOf(false) }
    var isFlashWalkDialogOpen by remember { mutableStateOf(false) }

    // Launcher pour Selfie Duo (Caméra)
    val selfieCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val savedUri = ImageStorageHelper.saveBitmapToInternalStorage(context, bitmap, prefix = "selfie_duo_prof")
            if (savedUri != null) {
                onSetSelfieDuoPhoto(savedUri)
                Toast.makeText(context, "Selfie duo enregistré pour la carte principale ! 📸", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Launcher pour Selfie Duo (Galerie)
    val selfieGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedUri = ImageStorageHelper.copyUriToInternalStorage(context, uri, prefix = "selfie_duo_prof")
            if (savedUri != null) {
                onSetSelfieDuoPhoto(savedUri)
                Toast.makeText(context, "Selfie duo mis à jour ! 📸", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Launcher pour Photo du Maître seul (Caméra)
    val personCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val savedUri = ImageStorageHelper.saveBitmapToInternalStorage(context, bitmap, prefix = "person_prof")
            if (savedUri != null) {
                onSetPersonPhoto(savedUri)
                Toast.makeText(context, "Photo de profil maître enregistrée ! 👤", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Launcher pour Photo du Maître seul (Galerie)
    val personGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedUri = ImageStorageHelper.copyUriToInternalStorage(context, uri, prefix = "person_prof")
            if (savedUri != null) {
                onSetPersonPhoto(savedUri)
                Toast.makeText(context, "Photo maître mise à jour ! 👤", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Launcher pour prendre une photo du chien à la caméra
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val savedUri = ImageStorageHelper.saveBitmapToInternalStorage(context, bitmap, prefix = "dog_camera")
            if (savedUri != null) {
                onAddDogPhoto(savedUri)
                Toast.makeText(context, "Nouvelle photo ajoutée ! 📸", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Launcher pour choisir des photos du chien dans la galerie locale
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris: List<Uri> ->
        uris.forEach { uri ->
            val savedUri = ImageStorageHelper.copyUriToInternalStorage(context, uri, prefix = "dog_gallery")
            if (savedUri != null) {
                onAddDogPhoto(savedUri)
            }
        }
        if (uris.isNotEmpty()) {
            Toast.makeText(context, "${uris.size} photo(s) ajoutée(s) ! 🖼️", Toast.LENGTH_SHORT).show()
        }
    }

    var dogToViewInDetail by remember { mutableStateOf<DogProfile?>(null) }
    var activeAvatarTarget by remember { mutableStateOf<String?>(null) }

    val isSupervisor = userProfile.isAdmin && com.example.utils.BackgroundEmailHelper.isAuthenticatedSupervisor()
    val availableTabs = remember(isSupervisor) {
        if (isSupervisor) listOf(ProfileSectionTab.APPARENCE, ProfileSectionTab.AIDE_COMPTE)
        else ProfileSectionTab.entries
    }
    var selectedProfileTab by remember(isSupervisor) { mutableStateOf(availableTabs.first()) }
    val scrollState = rememberScrollState()
    LaunchedEffect(selectedProfileTab) {
        scrollState.scrollTo(0)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("my_profile_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header (adaptatif aux grandes polices système)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = 200.dp)
            ) {
                Text(
                    text = when {
                        isSupervisor -> "Paramètres / Espace Superviseur 🛡️"
                        userProfile.isProAccount -> "Paramètres / Profil Pro"
                        else -> "Paramètres / Profil"
                    },
                    fontSize = 22.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = when {
                        isSupervisor -> "Administration et supervision de la communauté DogDate"
                        userProfile.isProAccount -> "Gérez votre activité Pet-Sitting, vos RDV et votre fiche pro"
                        else -> "Vos réglages, votre profil de rencontre et vos infos compagnon"
                    },
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!isSupervisor) {
                Button(
                    onClick = onOpenCreateAccount,
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("edit_account_button")
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Modifier", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // ==========================================
        // ⚡ CONSOLE SUPERVISEUR ADMIN (servicesp12345@gmail.com)
        // ==========================================
        if (isSupervisor) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_supervisor_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFF59E0B),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("⚡", fontSize = 20.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "CONSOLE SUPERVISEUR ADMIN",
                                    color = Color(0xFFF59E0B),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "${com.example.utils.BackgroundEmailHelper.DOGDATE_FRANCE_EMAIL} • ${com.example.utils.BackgroundEmailHelper.DOGDATE_RENNES_EMAIL}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF59E0B).copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "ACTIF",
                                color = Color(0xFFF59E0B),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Bandeau KPI temps réel (FlowRow pour grandes polices)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("Membres", "$adminTotalMembers", Color(0xFF38BDF8)),
                            Triple("Tickets", "$adminPendingTickets", if (adminPendingTickets > 0) Color(0xFFFBBF24) else Color(0xFF34D399)),
                            Triple("Certifs", "$adminPendingCertifs", if (adminPendingCertifs > 0) Color(0xFFFB923C) else Color(0xFF34D399)),
                            Triple("Alertes", "$adminOpenAlerts", if (adminOpenAlerts > 0) Color(0xFFF87171) else Color(0xFF34D399))
                        ).forEach { (label, countText, accent) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF1E293B),
                                border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .widthIn(min = 72.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = countText,
                                        color = accent,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = label,
                                        color = Color(0xFFCBD5E1),
                                        fontSize = 10.sp,
                                        lineHeight = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    // Raccourcis directs par onglet
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val shortcuts = listOf(
                            Triple("📊 Pilotage", com.example.ui.components.AdminTab.OVERVIEW, Color(0xFF38BDF8)),
                            Triple("📩 Support", com.example.ui.components.AdminTab.INBOX, Color(0xFFFBBF24)),
                            Triple("🛡️ Certifs", com.example.ui.components.AdminTab.CERTIFICATIONS, Color(0xFFFB923C)),
                            Triple("🚨 Modér.", com.example.ui.components.AdminTab.REPORTS, Color(0xFFF87171))
                        )
                        shortcuts.forEach { (title, tab, accent) ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = accent.copy(alpha = 0.14f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .widthIn(min = 76.dp)
                                    .heightIn(min = 48.dp)
                                    .clickable { onOpenAdminTab(tab) }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = title,
                                        color = Color.White,
                                        fontSize = 10.5.sp,
                                        lineHeight = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onOpenAdminDashboard,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF59E0B),
                            contentColor = Color(0xFF0F172A)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("open_admin_dashboard_button")
                    ) {
                        Icon(imageVector = Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ouvrir la Console Superviseur 🛡️", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = onCleanupDemoProfiles,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF475569)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "🧹 Nettoyer les profils test / démo",
                            color = Color(0xFFE2E8F0),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // ==========================================
        // SÉLECTEUR DE MODE : BASIQUE (COMPLET) VS SIMPLIFIÉ (ESSENTIEL)
        // ==========================================
        if (!isSupervisor) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (appExperienceMode == AppExperienceMode.SIMPLIFIED) {
                        DogTealContainer.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    if (appExperienceMode == AppExperienceMode.SIMPLIFIED) DogTealSecondary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("experience_mode_selector_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🧭", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mode d'affichage de l'application",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Choisissez entre toutes les fonctionnalités ou une interface épurée très simple.",
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val basicSelected = appExperienceMode == AppExperienceMode.BASIC
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (basicSelected) DogCoralPrimary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                if (basicSelected) 2.dp else 1.dp,
                                if (basicSelected) DogCoralPrimary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(min = 135.dp)
                                .heightIn(min = 56.dp)
                                .clickable { onSetExperienceMode(AppExperienceMode.BASIC) }
                                .testTag("mode_basic_option")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "🌟 Mode Basique",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (basicSelected) DogCoralPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Complet : carte, clubs, carnet santé & outils",
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        val simplifiedSelected = appExperienceMode == AppExperienceMode.SIMPLIFIED
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (simplifiedSelected) DogTealSecondary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                if (simplifiedSelected) 2.dp else 1.dp,
                                if (simplifiedSelected) DogTealSecondary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(min = 135.dp)
                                .heightIn(min = 56.dp)
                                .clickable { onSetExperienceMode(AppExperienceMode.SIMPLIFIED) }
                                .testTag("mode_simplified_option")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "🤍 Mode Simplifié",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (simplifiedSelected) DogTealDark else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Essentiel & lisible : rencontres, proximité, check-in & balade, messages",
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // FICHE COMPLÈTE DU CHIEN (MATERIAL 3)
        // ==========================================
        dogToViewInDetail?.let { dog ->
            DogProfileDialog(
                dog = dog,
                ownerName = userProfile.firstName,
                ownerCity = userProfile.locality,
                onDismiss = { dogToViewInDetail = null }
            )
        }

        if (!isSupervisor && appExperienceMode == AppExperienceMode.SIMPLIFIED) {
            // ==========================================
            // VUE MODE SIMPLIFIÉ (ESSENTIEL & LISIBLE)
            // ==========================================
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (userProfile.isPremium || userProfile.isProSubscribed) {
                        DogAmberLight.copy(alpha = 0.25f)
                    } else {
                        DogCoralLight.copy(alpha = 0.25f)
                    }
                ),
                border = BorderStroke(1.dp, if (userProfile.isPremium || userProfile.isProSubscribed) DogAmberDark else DogCoralPrimary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("simplified_subscription_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = when {
                            userProfile.isProSubscribed && userProfile.isPremium -> "✨ Premium & ⭐ Pro Payant actifs"
                            userProfile.isProSubscribed -> "⭐ Compte Pro Payant actif"
                            userProfile.isPremium -> "✨ DogDate Premium actif"
                            else -> "✨ DogDate Premium & Compte Pro"
                        },
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                    Text(
                        text = if (userProfile.isPremium || userProfile.isProSubscribed) {
                            "Vos avantages Google Play sont activés sur votre compte."
                        } else {
                            "Likes illimités, voir qui vous a liké, accroches IA illimitées ou mise en avant Pro."
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { onOpenSubscription(if (userProfile.isProAccount) 1 else 0) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (userProfile.isProAccount) Color(0xFF0F766E) else DogCoralPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("simplified_open_subscription_btn")
                    ) {
                        Text(
                            text = if (userProfile.isPremium || userProfile.isProSubscribed) "Gérer mon abonnement" else "Découvrir les offres ✨",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("simplified_profile_summary_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "👤 Votre profil de rencontre",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val ageLabel = if (userProfile.calculatedAge > 0) ", ${userProfile.calculatedAge} ans" else ""
                    Text(
                        text = "${userProfile.firstName.ifBlank { "Membre" }}$ageLabel • ${userProfile.locality.ifBlank { "France" }}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = DogCoralPrimary
                    )
                    val breedDisplay = userProfile.customBreedName.ifBlank { userProfile.dogBreed.displayName }
                    Text(
                        text = if (userProfile.hasPet) {
                            "Compagnon : ${userProfile.dogName.ifBlank { "Mon chien" }} ($breedDisplay)"
                        } else {
                            "Profil ami(e) des chiens sans chien actuellement"
                        },
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (userProfile.bio.isNotBlank()) {
                        Text(
                            text = userProfile.bio,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Button(
                        onClick = onOpenCreateAccount,
                        colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("simplified_edit_profile_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Modifier mon profil & mes infos", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { personCameraLauncher.launch(null) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(min = 130.dp)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("📷 Ma photo", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = {
                                personGalleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(min = 130.dp)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("🖼️ Galerie photo", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            var simplifiedSector by remember(userProfile.locality) { mutableStateOf(userProfile.locality) }
            var simplifiedLat by remember(userProfile.latitude) { mutableStateOf<Double?>(userProfile.latitude) }
            var simplifiedLon by remember(userProfile.longitude) { mutableStateOf<Double?>(userProfile.longitude) }
            var simplifiedSectorSaved by remember { mutableStateOf(false) }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("simplified_sector_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "📍 Mon quartier pour les rencontres",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    NeighborhoodSectorPicker(
                        selectedSector = simplifiedSector,
                        onSectorSelected = {
                            simplifiedSector = it
                            simplifiedSectorSaved = false
                        },
                        onCoordinatesDetected = { lat, lon ->
                            simplifiedLat = lat
                            simplifiedLon = lon
                        }
                    )
                    if (simplifiedSectorSaved) {
                        Text(
                            text = "✅ Quartier mis à jour !",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DogTealSecondary
                        )
                    }
                    Button(
                        onClick = {
                            onUpdateLocality(simplifiedSector, simplifiedLat, simplifiedLon)
                            simplifiedSectorSaved = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Enregistrer mon quartier", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("simplified_essentials_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "⚙️ Préférences essentielles",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mode Sombre 🌙", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Fond sombre plus reposant le soir", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = isDarkMode, onCheckedChange = { onToggleDarkMode() })
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    WallpaperPickerSection(
                        selectedStyle = wallpaperStyle,
                        onSelectStyle = onSelectWallpaperStyle
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Alertes de nouveaux messages 💬", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Être prévenu(e) dès qu'une personne répond", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = areMessageAlertsEnabled, onCheckedChange = onToggleMessageAlerts)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Rappel quotidien de découverte 🔔", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Un petit rappel chaque soir à 18h30", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = areSwipeRemindersEnabled, onCheckedChange = onToggleSwipeReminders)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("simplified_help_account_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "🆘 Aide & Gestion du compte",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    OutlinedButton(
                        onClick = onOpenTutorial,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("📖 Revoir le guide d'utilisation", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = onOpenAiSupport,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("💬 Contacter le support", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = { onSetExperienceMode(AppExperienceMode.BASIC) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("🌟 Afficher toutes les fonctions (Mode Basique)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    TextButton(
                        onClick = onLogout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = PassRed)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Se déconnecter", color = PassRed, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                    }
                    Button(
                        onClick = { isDeleteAccountDialogVisible = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PassRed, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("delete_account_button")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Supprimer mon compte", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        } else {
        // Onglets organisés pour éviter un défilement interminable (Mode Basique / Superviseur)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_section_tabs_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(availableTabs, key = { it.name }) { tab ->
                FilterChip(
                    selected = selectedProfileTab == tab,
                    onClick = { selectedProfileTab = tab },
                    label = {
                        Text(
                            text = "${tab.emoji} ${tab.label}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("profile_tab_${tab.name.lowercase()}")
                )
            }
        }

        // Sections de configuration perso et pro masquées pour le Superviseur
        if (!isSupervisor && selectedProfileTab == ProfileSectionTab.PROFIL_DUO) {
        // Carte statut Premium / Abonnement Google Play
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (userProfile.isPremium || userProfile.isProSubscribed) {
                    DogAmberLight.copy(alpha = 0.25f)
                } else {
                    DogCoralLight.copy(alpha = 0.28f)
                }
            ),
            border = BorderStroke(
                1.dp,
                if (userProfile.isPremium || userProfile.isProSubscribed) DogAmberDark else DogCoralPrimary.copy(alpha = 0.45f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_subscription_banner_card")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            userProfile.isPremium && userProfile.isProSubscribed -> "✨ Premium & ⭐ Pro+ actifs"
                            userProfile.isPremium -> "✨ DogDate Premium actif"
                            userProfile.isProSubscribed -> "⭐ Compte Pro Payant actif"
                            else -> "✨ DogDate Premium"
                        },
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (userProfile.isPremium || userProfile.isProSubscribed) Color(0xFFF59E0B) else DogCoralPrimary
                    ) {
                        Text(
                            text = if (userProfile.isPremium || userProfile.isProSubscribed) "ACTIF" else "DÈS 49,99€/AN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = if (userProfile.isPremium) {
                        "Likes illimités, annulations illimitées, voir qui vous a liké, 5 Super Coups de Cœur/jour et accroches IA illimitées."
                    } else {
                        "Débloquez les likes illimités, voyez qui vous a liké et rédigez des accroches IA sans limite."
                    },
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                )
                Button(
                    onClick = { onOpenSubscription(if (userProfile.isProAccount && !userProfile.isProSubscribed) 1 else 0) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("profile_open_subscription_btn")
                ) {
                    Text(
                        text = if (userProfile.isPremium || userProfile.isProSubscribed) "Gérer mes abonnements Google Play" else "Passer Premium / Pro Payant ✨",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // ==========================================
        // 0. TABLEAU DE BORD BALADE : MINUTEUR & FLASH WALK
        // ==========================================
        LastWalkTimerCard(
            tracker = lastWalkTracker,
            onRecordWalkNow = {
                onRecordLastWalkNow()
                Toast.makeText(context, "Sortie enregistrée à l'instant ✅", Toast.LENGTH_SHORT).show()
            },
            onOpenOneHandMode = onOpenOneHandWalkMode
        )

        FlashWalkQuickBanner(
            isActive = userProfile.isFlashWalkActive(),
            expiresAtMillis = userProfile.flashWalkExpiresAtMillis,
            note = userProfile.flashWalkNote,
            onOpenConfig = { isFlashWalkDialogOpen = true },
            onStop = { onToggleFlashWalk(false, 1, "") }
        )

        // #9 Mode Pause / Vacances (Incognito)
        if (!userProfile.isProAccount) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (userProfile.isIncognitoPaused) {
                        DogAmberTertiary.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    if (userProfile.isIncognitoPaused) DogAmberDark else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("incognito_pause_profile_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Text("🌴", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (userProfile.isIncognitoPaused) "Mode Pause / Vacances ACTIVÉ" else "Mode Pause / Vacances (Incognito)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                                Text(
                                    text = if (userProfile.isIncognitoPaused) {
                                        "Votre carte est masquée du swipe sans perdre vos matchs (${userProfile.incognitoReason.ifBlank { "En pause" }})"
                                    } else {
                                        "Masquer temporairement ma carte (chaleurs, convalescence, vacances)"
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = userProfile.isIncognitoPaused,
                            onCheckedChange = { paused ->
                                onToggleIncognitoPause(
                                    paused,
                                    userProfile.incognitoReason.ifBlank { "Vacances" }
                                )
                            }
                        )
                    }
                    if (userProfile.isIncognitoPaused) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Vacances", "Convalescence", "Chaleurs").forEach { reason ->
                                FilterChip(
                                    selected = userProfile.incognitoReason == reason,
                                    onClick = { onToggleIncognitoPause(true, reason) },
                                    label = { Text(reason, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // #10 Sélecteur multi-chiens « Avec quel chien je sors aujourd'hui ? »
        val myDogs = userProfile.allDogs
        if (myDogs.size > 1) {
            val activeDogId = userProfile.activeWalkDog?.id ?: myDogs.first().id
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DogTealContainer.copy(alpha = 0.42f)),
                border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth().testTag("active_walk_dog_profile_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "🐾 Avec quel chien je sors aujourd'hui ?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = DogTealDark
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        myDogs.forEach { dog ->
                            FilterChip(
                                selected = dog.id == activeDogId,
                                onClick = { onSelectActiveWalkDog(dog.id) },
                                label = { Text("${dog.name} (${dog.displayAge})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }
                }
            }
        }

        } // Fin section tableau de bord balade PROFIL_DUO

        if (!isSupervisor && selectedProfileTab == ProfileSectionTab.SANTE_OUTILS) {
        val unlockedBadges = DogDatingData.PARK_BADGES.count { badge ->
            (parkStamps[badge.targetParkKey] ?: 0) >= badge.requiredCount
        }
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isParkPassportOpen = true }
                .testTag("open_park_passport_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text("🛂", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Passeport des Parcs & Badges",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "$unlockedBadges/${DogDatingData.PARK_BADGES.size} badges débloqués • ${parkStamps.values.sum()} check-in(s)",
                            fontSize = 11.sp,
                            color = DogTealDark
                        )
                    }
                }
                Text("Ouvrir ➔", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DogCoralPrimary)
            }
        }
        }

        if (!isSupervisor && selectedProfileTab == ProfileSectionTab.PROFIL_DUO) {
        // ==========================================
        // 1. CARTE COMPTE UTILISATEUR (DONNÉES OFFICIELLES DU COMPTE)
        // ==========================================
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DogCoralLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👤", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Informations du Compte",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Profil vérifié pour les rencontres canines",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (userProfile.isProAccount) Color(0xFF0F766E) else DogTealContainer
                    ) {
                        Text(
                            text = if (userProfile.isProAccount) "💼 Compte Pro" else "Compte Actif ✅",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (userProfile.isProAccount) Color.White else DogTealDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                if (userProfile.email.isNotBlank() || userProfile.authProvider.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Méthode de connexion :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "${userProfile.authProvider.ifBlank { "Google" }} ${if (userProfile.email.isNotBlank()) "(${userProfile.email})" else ""}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DogCoralDark
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                // Nom & Prénom
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Prénom (Visible en recherche) :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = userProfile.firstName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DogCoralDark
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Nom (Privé / Compte) :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = userProfile.lastName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("🔒", fontSize = 12.sp)
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Téléphone de contact (Privé par défaut)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Téléphone de contact :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (userProfile.phoneNumber.isNotBlank()) userProfile.phoneNumber else "Non renseigné",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (userProfile.phoneNumber.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DogTealContainer
                        ) {
                            Text(
                                text = "🔒 Privé (partageable en chat)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = DogTealDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Date de naissance & Âge calculé affiché
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Date de naissance :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = userProfile.birthDate.ifBlank { "Non renseignée" },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Âge affiché publiquement :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = if (userProfile.calculatedAge >= 18) "${userProfile.calculatedAge} ans 🎂" else "Non vérifié (18+ requis)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (userProfile.calculatedAge >= 18) DogAmberTertiary else MaterialTheme.colorScheme.error
                        )
                    }
                }
                val isAdultOk = userProfile.calculatedAge >= 18 && userProfile.isAdultVerified
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isAdultOk) DogTealSecondary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_adult_verification_badge")
                ) {
                    Text(
                        text = if (isAdultOk) {
                            "🔞 Majorité 18+ vérifiée • Accès autorisé à la communauté"
                        } else {
                            "⚠️ Vérification 18+ requise : complétez votre date de naissance dans « Modifier mon profil »"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isAdultOk) DogTealDark else MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Sexe & Préférence de sexe recherché (masqué pour Compte Pro sans swipe)
                if (!userProfile.isProAccount) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Votre Sexe :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${userProfile.gender.emoji} ${userProfile.gender.label}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Sexe recherché :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${userProfile.lookingForGender.emoji} ${userProfile.lookingForGender.label}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DogTealSecondary
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Type de rencontre & Localité
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Type de rencontre :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(userProfile.datingIntent.badgeColorHex).copy(alpha = 0.15f),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = "${userProfile.datingIntent.emoji} ${userProfile.datingIntent.label}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(userProfile.datingIntent.badgeColorHex),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Localité :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                            Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = DogCoralPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = userProfile.locality,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Situation animaux & Type de personne recherchée
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Situation animaux :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = if (userProfile.hasPet) "🐾 J'ai un animal" else "💚 Sans animal (aime les animaux)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (userProfile.hasPet) DogCoralDark else DogTealDark,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Personne recherchée :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${userProfile.petPartnerPreference.emoji} ${userProfile.petPartnerPreference.label}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Statut :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "💼 Pet-Sitter Pro (Mode Rendez-vous, sans swipe)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F766E),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Secteur principal :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF0F766E), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = userProfile.locality,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                if (userProfile.walkTimeSlots.isNotEmpty() || userProfile.prompts.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    WalkTimeSlotsAndPromptsSection(
                        walkTimeSlots = userProfile.walkTimeSlots,
                        prompts = userProfile.prompts
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                // Proche de confiance (Balade en sécurité)
                var safetyContactName by remember(userProfile.trustedSafetyContact.name) {
                    mutableStateOf(userProfile.trustedSafetyContact.name)
                }
                var safetyContactPhone by remember(userProfile.trustedSafetyContact.phone) {
                    mutableStateOf(userProfile.trustedSafetyContact.phone)
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "🛡️ Proche de confiance (Balade en sécurité)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = DogTealDark
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = safetyContactName,
                            onValueChange = { safetyContactName = it },
                            label = { Text("Prénom", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = safetyContactPhone,
                            onValueChange = { safetyContactPhone = it },
                            label = { Text("Téléphone", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            onUpdateTrustedSafetyContact(safetyContactName, safetyContactPhone)
                            Toast.makeText(context, "Contact de confiance enregistré 🛡️", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Enregistrer le contact", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Espace Compte : Accès rapide Site Web & Formulaire complet de retour test
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "🌐 Site Web & Retour test complet (App + Site)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = DogTealDark
                    )
                    Text(
                        text = "Accédez au site DogDate ou partagez un rapport complet de votre test (application Android + site web) :",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                try {
                                    context.startActivity(
                                        android.content.Intent(
                                            android.content.Intent.ACTION_VIEW,
                                            android.net.Uri.parse(com.example.ui.components.BetaFeedbackHelper.DOGDATE_WEBSITE_URL)
                                        )
                                    )
                                } catch (_: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Site : ${com.example.ui.components.BetaFeedbackHelper.DOGDATE_WEBSITE_URL}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("account_open_website_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = "Ouvrir le site Web DogDate",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Site Web",
                                fontSize = 12.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                        Button(
                            onClick = {
                                try {
                                    context.startActivity(
                                        android.content.Intent(
                                            android.content.Intent.ACTION_VIEW,
                                            android.net.Uri.parse(com.example.ui.components.BetaFeedbackHelper.DOGDATE_TEST_FORM_URL)
                                        )
                                    )
                                } catch (_: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Formulaire : ${com.example.ui.components.BetaFeedbackHelper.DOGDATE_TEST_FORM_URL}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.25f)
                                .heightIn(min = 48.dp)
                                .testTag("account_complete_test_form_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = "Ouvrir le formulaire de retour test",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Retour test App+Site",
                                fontSize = 11.5.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }

        // ==========================================
        // 1 BIS. COMPTE PRO & SERVICES DE PET-SITTING
        // ==========================================
        var businessInput by remember(userProfile.proBusinessName) { mutableStateOf(userProfile.proBusinessName) }
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(
                1.dp,
                if (userProfile.isProAccount) Color(0xFF0F766E) else MaterialTheme.colorScheme.outlineVariant
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_pro_account_card")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0F766E).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("💼", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Compte Pro (Pet-Sitting)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (userProfile.isProAccount) {
                                    "Activé • Mode Pro sans swipe : Carnet de RDV, offres & suivis clients"
                                } else {
                                    "Activez ce statut pour proposer vos services de pet-sitting aux membres"
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = userProfile.isProAccount,
                        onCheckedChange = { checked ->
                            onToggleProStatus(checked, businessInput)
                            Toast.makeText(
                                context,
                                if (checked) "Compte Pro activé ! Accès au Carnet de RDV & offres Pet-Sitting 💼"
                                else "Compte repassé en Particulier 🐾",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier.testTag("profile_pro_switch")
                    )
                }

                if (userProfile.isProAccount) {
                    val proTeal = Color(0xFF0F766E)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (userProfile.proHasAcaced) {
                            Surface(shape = RoundedCornerShape(8.dp), color = DogTealContainer) {
                                Text(
                                    text = if (userProfile.proAcacedNumber.isNotBlank()) "🎓 ACACED (${userProfile.proAcacedNumber})" else "🎓 ACACED Vérifié",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogTealDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (userProfile.proHasRcProInsurance) {
                            Surface(shape = RoundedCornerShape(8.dp), color = DogTealContainer) {
                                Text("🛡️ RC Pro", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DogTealDark, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                        if (userProfile.proHasVehicle) {
                            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                Text("🚗 Véhiculé", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                        if (userProfile.proSiretNumber.isNotBlank()) {
                            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                Text("🏢 SIRET ${userProfile.proSiretNumber}", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                        if (userProfile.proExperienceYears.isNotBlank()) {
                            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                Text("⭐ ${userProfile.proExperienceYears} d'exp.", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                    }

                    if (userProfile.proRateSummary.isNotBlank() || userProfile.proInterventionSectors.isNotBlank()) {
                        Text(
                            text = "💶 ${userProfile.proRateSummary.ifBlank { "Tarifs sur devis" }} • 📍 ${userProfile.proInterventionSectors.ifBlank { userProfile.locality }}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = proTeal
                        )
                    }
                    if (userProfile.proServiceTypes.isNotEmpty()) {
                        Text(
                            text = "Prestations : ${userProfile.proServiceTypes.joinToString(", ") { "${it.emoji} ${it.label}" }}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (userProfile.proDescription.isNotBlank()) {
                        Text(
                            text = userProfile.proDescription,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    OutlinedTextField(
                        value = businessInput,
                        onValueChange = { businessInput = it },
                        label = { Text("Nom commercial / Enseigne") },
                        placeholder = { Text("Ex: Les Pattes Heureuses") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenCreateAccount,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Fiche Pro complète ✏️", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                onToggleProStatus(true, businessInput)
                                Toast.makeText(context, "Informations Pro enregistrées ✅", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = proTeal,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Enregistrer ✅", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = onOpenProWorkspace,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = proTeal, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("profile_open_pro_workspace_btn")
                    ) {
                        Icon(Icons.Default.EventNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ouvrir mon Carnet de RDV 📅", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    if (userProfile.isProSubscribed) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⭐ Abonnement Compte Pro Payant actif : offres illimitées, badge prioritaire et rapports en direct activés.",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onOpenSubscription(1) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("profile_upgrade_pro_paid_btn")
                        ) {
                            Text(
                                text = "⭐ Passer Compte Pro Payant (Offres illimitées & priorité)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309)
                            )
                        }
                    }
                }
            }
        }

        // ==========================================
        // 1. BIS RÉSEAUX SOCIAUX DU MAÎTRE & TOUTOU
        // ==========================================
        val hasSocials = userProfile.instagram.isNotBlank() || userProfile.tiktok.isNotBlank() ||
                userProfile.facebook.isNotBlank() || userProfile.petInstagram.isNotBlank()

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().testTag("profile_social_networks_section")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🌐", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mes Réseaux Sociaux",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Affichés sur votre profil pour briser la glace",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { isEditSocialNetworksOpen = true },
                        colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("edit_social_networks_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (hasSocials) "Modifier" else "+ Ajouter", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                if (hasSocials) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (userProfile.instagram.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFFCE4EC),
                                border = BorderStroke(1.dp, Color(0xFFE91E63)),
                                modifier = Modifier.clickable {
                                    SocialMediaHelper.openInstagram(context, userProfile.instagram)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("📷", fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text("Instagram Maître(sse)", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = SocialMediaHelper.formatHandle(userProfile.instagram),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFC2185B)
                                        )
                                    }
                                }
                            }
                        }

                        if (userProfile.petInstagram.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFFFF3E0),
                                border = BorderStroke(1.dp, Color(0xFFFF9800)),
                                modifier = Modifier.clickable {
                                    SocialMediaHelper.openInstagram(context, userProfile.petInstagram)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🐶", fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text("Instagram du Toutou", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = SocialMediaHelper.formatHandle(userProfile.petInstagram),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFE65100)
                                        )
                                    }
                                }
                            }
                        }

                        if (userProfile.tiktok.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFE0F7FA),
                                border = BorderStroke(1.dp, Color(0xFF00ACC1)),
                                modifier = Modifier.clickable {
                                    SocialMediaHelper.openTikTok(context, userProfile.tiktok)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🎵", fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text("TikTok", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = SocialMediaHelper.formatHandle(userProfile.tiktok),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF00838F)
                                        )
                                    }
                                }
                            }
                        }

                        if (userProfile.facebook.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFE8EAF6),
                                border = BorderStroke(1.dp, Color(0xFF3F51B5)),
                                modifier = Modifier.clickable {
                                    SocialMediaHelper.openFacebook(context, userProfile.facebook)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("👥", fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text("Facebook", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = "Voir le profil",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF283593)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isEditSocialNetworksOpen = true }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💡", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ajoutez vos réseaux (Instagram, TikTok, Facebook) pour faire découvrir votre univers et vos aventures canines aux autres maîtres !",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // ==========================================
        // 2. APERÇU PUBLIC VU LORS DES RECHERCHES / FICHE PRO
        // ==========================================
        Text(
            text = if (userProfile.isProAccount) "APERÇU DE VOTRE PROFIL PET-SITTER PRO" else "APERÇU DE VOTRE CARTE EN RECHERCHE",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    if (userProfile.hasPet && !userProfile.selfieDuoPhotoUri.isNullOrBlank()) {
                        AvatarOrPhotoImage(
                            model = userProfile.selfieDuoPhotoUri,
                            contentDescription = "Selfie Duo (Maître et chien)",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (!userProfile.hasPet && !userProfile.personPhotoUri.isNullOrBlank()) {
                        AvatarOrPhotoImage(
                            model = userProfile.personPhotoUri,
                            contentDescription = "Photo de profil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (userProfile.hasPet && userProfile.dogPhotos.isNotEmpty()) {
                        AvatarOrPhotoImage(
                            model = userProfile.dogPhotos.first(),
                            contentDescription = "Photo de couverture chien",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (!userProfile.personPhotoUri.isNullOrBlank()) {
                        AvatarOrPhotoImage(
                            model = userProfile.personPhotoUri,
                            contentDescription = "Photo de profil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_dog_walk_hero),
                            contentDescription = "Mon profil DogDate",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                                )
                            )
                    )

                    // Badge top end indiquant que c'est la photo de carte principale
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.65f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = if (!userProfile.hasPet) {
                                "👤 Photo Profil"
                            } else if (!userProfile.selfieDuoPhotoUri.isNullOrBlank()) {
                                "📸 Selfie Duo (Carte)"
                            } else {
                                "🐾 Photo Carte"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Overlay info
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(if (userProfile.hasPet) DogCoralPrimary else DogTealSecondary)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (userProfile.hasPet) "🐶" else "💚", fontSize = 26.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            if (userProfile.hasPet) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (userProfile.allDogs.size > 1) {
                                            "Toutous (${userProfile.allDogs.size}) : ${userProfile.allDogs.joinToString(", ") { it.name }}"
                                        } else {
                                            userProfile.dogName
                                        },
                                        fontSize = if (userProfile.allDogs.size > 1) 16.sp else 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = DogAmberTertiary
                                    ) {
                                        Text(
                                            text = "${userProfile.dogAgeYears} ans",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                val displayBreedText = if (userProfile.dogBreed == DogBreed.NON_REPERTORIE && !userProfile.customBreedName.isNullOrBlank()) {
                                    "${userProfile.dogBreed.emoji} ${userProfile.customBreedName}"
                                } else {
                                    "${userProfile.dogBreed.emoji} ${userProfile.dogBreed.displayName}"
                                }
                                Text(
                                    text = displayBreedText,
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            } else {
                                Text(
                                    text = "${userProfile.firstName}, ${userProfile.calculatedAge} ans",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "💚 Sans animal • Adore les animaux",
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                }

                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (userProfile.hasPet) {
                        // Dog stats
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Gabarit", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(userProfile.dogSize.label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            VerticalDivider(modifier = Modifier.height(30.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Énergie", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${userProfile.dogEnergy.emoji} ${userProfile.dogEnergy.label.substringBefore(" /")}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            VerticalDivider(modifier = Modifier.height(30.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Sexe", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(userProfile.dogGender, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Situation", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("💚 Sans animal", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            VerticalDivider(modifier = Modifier.height(30.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Recherche", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${userProfile.petPartnerPreference.emoji} ${userProfile.petPartnerPreference.shortLabel}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // APERÇU DE LA CARTE EN RECHERCHE :
                    // 1. Prénom, Âge
                    // 2. Ville / Secteur (Paris, Lyon, Bordeaux, etc.)
                    // 3. Nom toutou, Âge toutou, Race toutou
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // 1. Prénom, Âge
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${userProfile.firstName}, ${userProfile.calculatedAge} ans",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(userProfile.gender.emoji, fontSize = 16.sp)
                            Spacer(modifier = Modifier.weight(1f))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(userProfile.datingIntent.badgeColorHex)
                            ) {
                                Text(
                                    text = "${userProfile.datingIntent.emoji} ${userProfile.datingIntent.label.substringBefore(" (")}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        // 2. Secteur / Quartier
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("📍", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Secteur : ${userProfile.locality}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        // 3. Situation animaux / Nom toutou
                        val displayBreedText = if (userProfile.dogBreed == DogBreed.NON_REPERTORIE && !userProfile.customBreedName.isNullOrBlank()) {
                            "${userProfile.dogBreed.emoji} ${userProfile.customBreedName}"
                        } else {
                            "${userProfile.dogBreed.emoji} ${userProfile.dogBreed.displayName}"
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(if (userProfile.hasPet) "🐕" else "💚", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (userProfile.hasPet) {
                                        "${userProfile.dogName}, ${userProfile.dogAgeYears} ans, $displayBreedText"
                                    } else {
                                        "Sans animal • Adore les animaux"
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Text(
                            text = "${userProfile.petPartnerPreference.emoji} Recherche : ${userProfile.petPartnerPreference.label}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DogTealDark
                        )

                        if (userProfile.hasPet) {
                            // Style de jeu du toutou
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(userProfile.dogPlayStyle.badgeColorHex).copy(alpha = 0.15f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(userProfile.dogPlayStyle.badgeColorHex).copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(userProfile.dogPlayStyle.emoji, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = "Style de jeu : ${userProfile.dogPlayStyle.label}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(userProfile.dogPlayStyle.badgeColorHex)
                                        )
                                        Text(
                                            text = userProfile.dogPlayStyle.description,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        if (userProfile.bio.isNotBlank()) {
                            Text(
                                text = userProfile.bio,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (userProfile.hasPet) {
                            // Badge Ruban Jaune
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(userProfile.yellowRibbon.badgeBgColorHex),
                                border = BorderStroke(1.dp, Color(userProfile.yellowRibbon.ribbonColorHex).copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(userProfile.yellowRibbon.emoji, fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Code Ruban Jaune : ${userProfile.yellowRibbon.label}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = Color(userProfile.yellowRibbon.ribbonColorHex)
                                        )
                                        Text(
                                            text = userProfile.yellowRibbon.description,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            // Bouton d'ouverture de la fiche complète Material 3
                            OutlinedButton(
                                onClick = {
                                    val dogObj = DogProfile(
                                        name = userProfile.dogName.ifBlank { "Mon Toutou" },
                                        breed = userProfile.dogBreed,
                                        customBreedName = userProfile.customBreedName,
                                        ageYears = userProfile.dogAgeYears,
                                        ageMonths = userProfile.dogAgeMonths,
                                        gender = userProfile.dogGender,
                                        size = userProfile.dogSize,
                                        energy = userProfile.dogEnergy,
                                        goodWithKids = userProfile.goodWithKids,
                                        temperament = userProfile.dogTemperament,
                                        favoriteWalkType = userProfile.favoriteWalkSpot,
                                        photoUris = userProfile.dogPhotos,
                                        yellowRibbon = userProfile.yellowRibbon,
                                        isVaccinated = userProfile.isDogVaccinated,
                                        icadNumber = userProfile.dogIcadNumber,
                                        weightKg = userProfile.dogWeightKg,
                                        healthRecord = userProfile.dogHealthRecord
                                    )
                                    if (onOpenDogProfile != null) {
                                        onOpenDogProfile(dogObj)
                                    } else {
                                        dogToViewInDetail = dogObj
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DogCoralPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_view_full_dog_profile_m3")
                            ) {
                                Text("🐾 Voir la fiche profil Material 3 de ${userProfile.dogName.ifBlank { "mon toutou" }}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (userProfile.hasPet) {
                        // Bouton Carnet de santé
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (userProfile.isDogVaccinated) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                            border = BorderStroke(1.dp, if (userProfile.isDogVaccinated) Color(0xFF2E7D32).copy(alpha = 0.4f) else Color(0xFFF57C00).copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isMyDogHealthRecordOpen = true }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (userProfile.isDogVaccinated) "💉" else "⚠️", fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = if (userProfile.isDogVaccinated) "Carnet de Santé & Vaccins à jour" else "Carnet de Santé (Rappels à prévoir)",
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (userProfile.isDogVaccinated) Color(0xFF2E7D32) else Color(0xFFE65100)
                                        )
                                        Text(
                                            text = "Puce : ${userProfile.dogIcadNumber} • Poids : ${userProfile.dogWeightKg} kg",
                                            fontSize = 10.sp,
                                            lineHeight = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                TextButton(
                                    onClick = {
                                        healthRecordInitialTab = HealthDialogTab.CARNET
                                        isMyDogHealthRecordOpen = true
                                    },
                                    modifier = Modifier.heightIn(min = 40.dp)
                                ) {
                                    Text("Gérer 🩺", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Raccourcis Soins & Urgences Spécifiques
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Soins, Nutrition & Sécurité :",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = DogCoralPrimary.copy(alpha = 0.12f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .widthIn(min = 98.dp)
                                        .heightIn(min = 42.dp)
                                        .clickable {
                                            healthRecordInitialTab = HealthDialogTab.POIDS_RATION
                                            isMyDogHealthRecordOpen = true
                                        }
                                        .testTag("shortcut_weight")
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                        Text("📈 Poids & Ration", fontSize = 10.5.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold, color = DogCoralPrimary, textAlign = TextAlign.Center)
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFFFEBEE),
                                    border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .widthIn(min = 98.dp)
                                        .heightIn(min = 42.dp)
                                        .clickable {
                                            healthRecordInitialTab = HealthDialogTab.SOS_TOXIQUE
                                            isMyDogHealthRecordOpen = true
                                        }
                                        .testTag("shortcut_sos_poison")
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                        Text("⚠️ SOS Anti-Poison", fontSize = 10.5.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828), textAlign = TextAlign.Center)
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = DogTealSecondary.copy(alpha = 0.12f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .widthIn(min = 98.dp)
                                        .heightIn(min = 42.dp)
                                        .clickable {
                                            healthRecordInitialTab = HealthDialogTab.HYGIENE
                                            isMyDogHealthRecordOpen = true
                                        }
                                        .testTag("shortcut_hygiene")
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                        Text("🦷 Hygiène Soins", fontSize = 10.5.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold, color = DogTealSecondary, textAlign = TextAlign.Center)
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .widthIn(min = 98.dp)
                                        .heightIn(min = 42.dp)
                                        .clickable {
                                            healthRecordInitialTab = HealthDialogTab.CHALEURS
                                            isMyDogHealthRecordOpen = true
                                        }
                                        .testTag("shortcut_heat_cycle")
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                        Text("♀️ Chaleurs", fontSize = 10.5.sp, lineHeight = 13.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .widthIn(min = 98.dp)
                                        .heightIn(min = 42.dp)
                                        .clickable {
                                            healthRecordInitialTab = HealthDialogTab.RAPPELS
                                            isMyDogHealthRecordOpen = true
                                        }
                                        .testTag("shortcut_reminders")
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                        Text("🔔 Rappels Auto", fontSize = 10.5.sp, lineHeight = 13.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFE0F2F1),
                                    border = BorderStroke(1.dp, Color(0xFFB2DFDB)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .widthIn(min = 98.dp)
                                        .heightIn(min = 42.dp)
                                        .clickable { isWidgetPreviewOpen = true }
                                        .testTag("shortcut_widget_preview")
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                        Text("📱 Widget Bureau", fontSize = 10.5.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00796B), textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }
                        } // Fin if (userProfile.hasPet) carnet & raccourcis
                    }
                }
            }
        }

        // ==========================================
        // GESTION DU QUARTIER / SECTEUR (AUTO-FILL GOOGLE MAPS)
        // ==========================================
        var editableSector by remember(userProfile.locality) { mutableStateOf(userProfile.locality) }
        var editableLat by remember(userProfile.latitude) { mutableStateOf<Double?>(userProfile.latitude) }
        var editableLon by remember(userProfile.longitude) { mutableStateOf<Double?>(userProfile.longitude) }
        var sectorSavedSuccess by remember { mutableStateOf(false) }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().testTag("sector_selection_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DogTealContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📍", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Mon Secteur / Quartier de Balade",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Paris, Lyon, Marseille, Bordeaux, Nantes, Rennes... (avec auto-fill GPS)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                NeighborhoodSectorPicker(
                    selectedSector = editableSector,
                    onSectorSelected = {
                        editableSector = it
                        sectorSavedSuccess = false
                    },
                    onCoordinatesDetected = { lat, lon ->
                        editableLat = lat
                        editableLon = lon
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (sectorSavedSuccess) {
                        Text(
                            text = "✅ Secteur enregistré sur Firebase !",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DogTealSecondary
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Button(
                        onClick = {
                            onUpdateLocality(editableSector, editableLat, editableLon)
                            sectorSavedSuccess = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("btn_save_sector_profile")
                    ) {
                        Text("Enregistrer le quartier", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        } // Fin if (!isSupervisor && PROFIL_DUO) configuration perso/pro avant Logo

        if (selectedProfileTab == ProfileSectionTab.APPARENCE) {
        // ==========================================
        // GESTION DU LOGO DE L'APPLICATION
        // ==========================================
        val activeLogo = remember(selectedLogoId) {
            AppLogoCatalog.LOGO_OPTIONS.find { it.id == selectedLogoId } ?: AppLogoCatalog.LOGO_OPTIONS.first()
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().testTag("app_logo_customization_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DogCoralLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🎨", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Logo de l'Application",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "7 propositions exclusives conçues pour DogDate",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Aperçu du logo actif
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .shadow(2.dp, RoundedCornerShape(14.dp))
                    ) {
                        Image(
                            painter = painterResource(id = activeLogo.drawableResId),
                            contentDescription = activeLogo.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(activeLogo.primaryColorHex),
                            contentColor = Color.White
                        ) {
                            Text(
                                text = "Logo Actif • ${activeLogo.tag}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activeLogo.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = activeLogo.subtitle,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOpenLogoSelection,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DogCoralPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_logo_selection_from_profile_button")
                ) {
                    Text("🎨 Choisir parmi les 7 propositions de logos DogDate", fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }
        } // Fin APPARENCE logo
        }

        if (!isSupervisor && selectedProfileTab == ProfileSectionTab.PROFIL_DUO) {
        // ==========================================
        // 3. PHOTOS DU PROFIL & DE RENCONTRE (LES 3 CATÉGORIES)
        // ==========================================
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().testTag("profile_photos_card")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DogCoralLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📸", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Photos ou Avatars Emoji de votre Profil",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Vous préférez éviter les photos ? Choisissez un emoji ou créez votre avatar.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                if (userProfile.hasPet) {
                // CATÉGORIE 1 : SELFIE DUO (MAÎTRE + CHIEN) - CARTE PRINCIPALE
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DogCoralLight.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🌟", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    "1. Selfie Duo (Vous + Toutou) — Carte Principale",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = DogCoralDark
                                )
                                Text(
                                    "Cette photo est affichée en premier sur votre carte de rencontre !",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (!userProfile.selfieDuoPhotoUri.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(2.dp, DogCoralPrimary, RoundedCornerShape(12.dp))
                            ) {
                                AvatarOrPhotoImage(
                                    model = userProfile.selfieDuoPhotoUri,
                                    contentDescription = "Selfie Duo ou Avatar",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                IconButton(
                                    onClick = { onSetSelfieDuoPhoto("") },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(24.dp)
                                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Supprimer", tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Ajoutez un selfie ou choisissez un avatar emoji personnalisé !",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { selfieCameraLauncher.launch(null) },
                                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .widthIn(min = 120.dp)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Selfie 📸", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    selfieGalleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .widthIn(min = 120.dp)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Galerie 🖼️", fontSize = 11.sp)
                            }
                            FilledTonalButton(
                                onClick = { activeAvatarTarget = "DUO" },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_duo_avatar_btn")
                            ) {
                                Text("🎨 Choisir un Emoji ou créer un Avatar", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                } // Fin if (userProfile.hasPet) selfie duo

                // CATÉGORIE 2 : PHOTO DU MAÎTRE SEUL(E)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("👤", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    if (userProfile.hasPet) "2. Photo de Vous Seul(e)" else "🌟 Photo Principale de Profil (Vous)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    if (userProfile.hasPet) "Pour que les maîtres puissent vous reconnaître au point de rendez-vous" else "Cette photo apparaît sur votre carte de rencontre",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (!userProfile.personPhotoUri.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                            ) {
                                AvatarOrPhotoImage(
                                    model = userProfile.personPhotoUri,
                                    contentDescription = "Photo ou Avatar Maître",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                IconButton(
                                    onClick = { onSetPersonPhoto("") },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(24.dp)
                                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Supprimer", tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { personCameraLauncher.launch(null) },
                                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .widthIn(min = 120.dp)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Prendre photo 📸", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    personGalleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .widthIn(min = 120.dp)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Galerie 🖼️", fontSize = 11.sp)
                            }
                            FilledTonalButton(
                                onClick = { activeAvatarTarget = "PERSON" },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_person_avatar_btn")
                            ) {
                                Text("🎨 Choisir un Emoji ou créer un Avatar", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (userProfile.hasPet) {
                // CATÉGORIE 3 : PHOTOS DU / DES TOUTOU(S)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DogTealContainer.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🐕", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    "3. Photos du / des Toutou(s) Seul(s)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = DogTealDark
                                )
                                Text(
                                    "${userProfile.dogPhotos.size} photo(s) ajoutée(s)",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { cameraLauncher.launch(null) },
                                colors = ButtonDefaults.buttonColors(containerColor = DogAmberTertiary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .widthIn(min = 120.dp)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Prendre photo 📸", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    galleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .widthIn(min = 120.dp)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Galerie 🖼️", fontSize = 11.sp)
                            }
                            FilledTonalButton(
                                onClick = { activeAvatarTarget = "DOG" },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_dog_avatar_btn")
                            ) {
                                Text("🎨 Ajouter un Emoji ou Avatar Chien", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (userProfile.dogPhotos.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(userProfile.dogPhotos) { photoUri ->
                                    Box(
                                        modifier = Modifier
                                            .size(100.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                    ) {
                                        AvatarOrPhotoImage(
                                            model = photoUri,
                                            contentDescription = "Photo ou Avatar toutou",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        IconButton(
                                            onClick = { onRemoveDogPhoto(photoUri) },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(24.dp)
                                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Supprimer", tint = Color.White, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                } // Fin if (userProfile.hasPet) photos chien
            }
        }

        // ==========================================
        // VOS TOUTOUS (MULTI-CHIENS DU FOYER)
        // ==========================================
        if (userProfile.hasPet && userProfile.allDogs.size > 1) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🐾", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Vos Toutous du Foyer (${userProfile.allDogs.size})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    userProfile.allDogs.forEachIndexed { idx, dog ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DogTealContainer.copy(alpha = 0.35f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(DogTealSecondary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🐶", fontSize = 20.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${dog.name} ${if (idx == 0) "(Chien Principal)" else ""}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "${dog.displayBreed} • ${dog.ageYears} ans • ${dog.size.label} • ${dog.energy.label.substringBefore(" /")}",
                                        fontSize = 11.sp,
                                        color = DogTealDark
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        } // Fin if (!isSupervisor && PROFIL_DUO) photos & foyer

        if (!isSupervisor && selectedProfileTab == ProfileSectionTab.AIDE_COMPTE) {
        // ==========================================
        // 4. BADGE MAÎTRE CERTIFIÉ (OPTIONNEL) & CONFIANCE
        // ==========================================
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().testTag("certified_master_card")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(DogTealContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🛡️", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Statut Maître Certifié",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Vérification par photo & confiance mutuelle",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (userProfile.isCertifiedMaster) DogTealContainer else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (userProfile.isCertifiedMaster) "Certifié 🛡️" else "Non certifié",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (userProfile.isCertifiedMaster) DogTealDark else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (userProfile.isCertifiedMaster) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DogTealContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!userProfile.certificationPhotoUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = userProfile.certificationPhotoUri,
                                    contentDescription = "Selfie certifié",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, DogTealSecondary, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            }
                            Column {
                                Text(
                                    text = "Votre profil est certifié conforme ✅",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = DogTealDark
                                )
                                if (userProfile.certificationText.isNotBlank()) {
                                    Text(
                                        text = "\"${userProfile.certificationText}\"",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                } else if (userProfile.certificationStatus == "PENDING_VERIFICATION") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFF7ED),
                        border = BorderStroke(1.dp, Color(0xFFFDBA74)),
                        modifier = Modifier.fillMaxWidth().testTag("certif_pending_card")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("⏳", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Certification en cours d'examen",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFFC2410C)
                                )
                            }
                            val certContactSummary = com.example.utils.BackgroundEmailHelper.formatSupportContactSummary(
                                locality = userProfile.locality,
                                latitude = userLatitude ?: userProfile.latitude.takeIf { it != 0.0 },
                                longitude = userLongitude ?: userProfile.longitude.takeIf { it != 0.0 }
                            )
                            Text(
                                text = "Votre photo et votre engagement ont bien été transmis au support officiel ($certContactSummary) pour vérification humaine. Nous vous répondrons sous quelques jours par mail (ou depuis la messagerie intégrée).",
                                fontSize = 11.sp,
                                color = Color(0xFF9A3412)
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Validez votre compte en vous prenant en photo avec votre chien ou un mot manuscrit 'DogDate' pour rassurer les autres membres (non obligatoire).",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = onOpenMasterCertification,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                        modifier = Modifier.fillMaxWidth().testTag("open_master_certif_button")
                    ) {
                        Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Obtenir le badge Maître Certifié 🛡️", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Note de confiance et avis reçus
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Note de confiance de vos balades :", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⭐", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${userProfile.trustRating} / 5 (${userProfile.reviewCount} balade(s) évaluée(s))",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = DogAmberDark
                        )
                    }
                }
            }
        }

        } // Fin if (!isSupervisor && AIDE_COMPTE) certification

        if (selectedProfileTab == ProfileSectionTab.APPARENCE) {
        // ==========================================
        // 5. NOTIFICATIONS PUSH & RAPPELS DE BALADES
        // ==========================================
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().testTag("notifications_settings_card")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DogCoralLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🔔", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Notifications & Rappels Push",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Alertes de messages en attente et rappels pour swiper",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (!isSupervisor) {
                // Switch 1: Rappels de swipe
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Rappel quotidien pour swiper", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(
                            "Rappel quotidien à 18h30 pour découvrir de nouveaux toutous",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = areSwipeRemindersEnabled,
                        onCheckedChange = onToggleSwipeReminders,
                        modifier = Modifier.testTag("switch_swipe_reminders")
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                // Switch 2: Discussions et messages en attente
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Alertes de discussions en attente", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(
                            "Notification instantanée lorsqu'un maître vous répond ou matche",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = areMessageAlertsEnabled,
                        onCheckedChange = onToggleMessageAlerts,
                        modifier = Modifier.testTag("switch_message_alerts")
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                if (!isSupervisor) {
                // Switch 3: Alerte nouveaux profils à proximité
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Alerte nouveaux toutous à proximité 🐕", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(
                            "Recevoir une notification directe lorsqu'un nouveau maître ou toutou s'inscrit près de chez vous",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = userProfile.notifyOnNewNearbyProfile,
                        onCheckedChange = { onToggleNotifyOnNewNearbyProfile(it) },
                        modifier = Modifier.testTag("switch_new_nearby_profile")
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                // Commutateur Mode Sombre
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mode Sombre 🌙", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(
                            "Affichage sombre et reposant pour les sorties et balades du soir",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = { onToggleDarkMode() },
                        modifier = Modifier.testTag("switch_dark_mode")
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Sélecteur de disposition du menu & barre du bas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenMenuLayoutPicker() }
                        .testTag("profile_menu_layout_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Disposition du menu ${menuLayoutStyle.emoji}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "${menuLayoutStyle.title} • Barre du bas personnalisable",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledTonalButton(
                        onClick = onOpenMenuLayoutPicker,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Choisir", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                WallpaperPickerSection(
                    selectedStyle = wallpaperStyle,
                    onSelectStyle = onSelectWallpaperStyle
                )
            }
        }
        } // Fin APPARENCE notifications

        if (selectedProfileTab == ProfileSectionTab.AIDE_COMPTE) {
        // ==========================================
        // 4bis. QUESTIONNAIRE PÉRIODE DE TEST BÊTA & SUGGESTIONS
        // ==========================================
        val betaFeedbackSentCount = remember { com.example.ui.components.BetaFeedbackHelper.getSubmittedCount(context) }
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DogAmberLight.copy(alpha = 0.55f)),
            border = BorderStroke(1.5.dp, DogAmberDark.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("beta_feedback_profile_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(DogAmberDark.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🧪", fontSize = 19.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Période de test Bêta",
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = DogAmberDark
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = DogAmberDark
                            ) {
                                Text(
                                    text = "VOTRE AVIS",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Ce qui peut être amélioré, bugs, suggestions et idées pour la suite",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (betaFeedbackSentCount > 0) {
                    Text(
                        text = "✅ Merci ! Vous avez déjà envoyé $betaFeedbackSentCount questionnaire${if (betaFeedbackSentCount > 1) "s" else ""} Bêta.",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DogTealDark
                    )
                }

                Button(
                    onClick = onOpenBetaFeedback,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DogAmberDark,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_beta_feedback_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.RateReview,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Remplir le questionnaire d'amélioration",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                OutlinedButton(
                    onClick = {
                        try {
                            context.startActivity(
                                android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(com.example.ui.components.BetaFeedbackHelper.DOGDATE_TEST_FORM_URL)
                                )
                            )
                        } catch (_: Exception) {
                            Toast.makeText(
                                context,
                                "Formulaire : ${com.example.ui.components.BetaFeedbackHelper.DOGDATE_TEST_FORM_URL}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DogAmberDark.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("beta_complete_forms_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Ouvrir le formulaire complet App et Site",
                        tint = DogAmberDark,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Rapport complet App + Site (Google Forms)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = DogAmberDark
                    )
                }
            }
        }

        // ==========================================
        // 5. SUPPORT & ASSISTANCE DOGDATE
        // ==========================================
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().testTag("support_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DogTealContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🎧", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Support & Assistance",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Une question ou un problème ? Notre équipe & l'IA vous répondent",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Assistant Support IA en direct Button Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DogCoralLight.copy(alpha = 0.5f),
                    border = BorderStroke(1.5.dp, DogCoralPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenAiSupport() }
                        .testTag("profile_ai_support_button")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(DogCoralPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🤖", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Chat Support IA en Direct",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = DogCoralDark
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("✨", fontSize = 12.sp)
                            }
                            Text(
                                text = "Résolvez en direct un problème sur votre profil, vos photos, votre certification ou vos balades",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "Ouvrir",
                            tint = DogCoralDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                val effectiveLat = userLatitude ?: userProfile.latitude.takeIf { it != 0.0 }
                val effectiveLon = userLongitude ?: userProfile.longitude.takeIf { it != 0.0 }
                val resolvedSupportChannel = remember(userProfile.locality, effectiveLat, effectiveLon) {
                    com.example.utils.BackgroundEmailHelper.resolveSupportChannelForLocation(
                        locality = userProfile.locality,
                        latitude = effectiveLat,
                        longitude = effectiveLon
                    )
                }
                var showAllSupportChannels by remember { mutableStateOf(false) }
                val channelsToDisplay = remember(resolvedSupportChannel, showAllSupportChannels) {
                    if (resolvedSupportChannel == null || showAllSupportChannels) {
                        com.example.utils.BackgroundEmailHelper.ALL_SUPPORT_CHANNELS
                    } else {
                        listOf(resolvedSupportChannel)
                    }
                }

                Text(
                    text = if (resolvedSupportChannel != null) {
                        "Besoin d'aide, signalement d'un bug ou suggestion ? Contact détecté selon votre position (${resolvedSupportChannel.label}) :"
                    } else {
                        "Besoin d'aide, signalement d'un bug ou suggestion ? Choisissez votre boîte selon votre secteur :"
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                channelsToDisplay.forEach { channel ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = DogTealSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = channel.label,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = DogTealSecondary
                                    )
                                    Text(
                                        text = channel.email,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        val clip = ClipData.newPlainText(channel.label, channel.email)
                                        clipboard?.setPrimaryClip(clip)
                                        Toast.makeText(context, "Email copié : ${channel.email}", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("copy_support_email_button_${if (channel.isRennesLocal) "rennes" else "france"}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copier ${channel.label}",
                                        tint = DogTealSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        try {
                                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                                data = Uri.parse("mailto:${channel.email}")
                                                putExtra(Intent.EXTRA_SUBJECT, "Demande Support ${channel.label} - ${userProfile.firstName}${if (userProfile.hasPet && userProfile.dogName.isNotBlank()) " & ${userProfile.dogName}" else ""}")
                                                putExtra(Intent.EXTRA_TEXT, "Bonjour l'équipe ${channel.label},\n\n[Expliquez votre problème ou suggestion ici]\n\nCordialement,\n${userProfile.firstName} (${userProfile.locality})")
                                            }
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "${channel.label} : ${channel.email}", Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("open_external_mail_support_button_${if (channel.isRennesLocal) "rennes" else "france"}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MailOutline,
                                        contentDescription = "Écrire à ${channel.label}",
                                        tint = DogCoralPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (resolvedSupportChannel != null) {
                    TextButton(
                        onClick = { showAllSupportChannels = !showAllSupportChannels },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            text = if (showAllSupportChannels) {
                                "Masquer l'autre adresse régionale"
                            } else {
                                "Voir les deux adresses (Rennes & France)"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DogTealSecondary
                        )
                    }
                }

                Button(
                    onClick = { onOpenAdminSupportCenter(0, "GENERAL") },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("send_support_email_button")
                ) {
                    Icon(imageVector = Icons.Default.MailOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Envoyer un message à l'Administration", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                FilledTonalButton(
                    onClick = { onOpenAdminSupportCenter(1, "GENERAL") },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = DogAmberLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_admin_tickets_history_button")
                ) {
                    Icon(imageVector = Icons.Default.Forum, contentDescription = null, tint = DogAmberDark, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("📋 Mes échanges & Réponses Admin", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DogAmberDark)
                }

                val primaryMailChannel = resolvedSupportChannel ?: com.example.utils.BackgroundEmailHelper.FRANCE_CHANNEL
                OutlinedButton(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:${primaryMailChannel.email}")
                                putExtra(Intent.EXTRA_SUBJECT, "Demande Support ${primaryMailChannel.label} - ${userProfile.firstName}${if (userProfile.hasPet && userProfile.dogName.isNotBlank()) " & ${userProfile.dogName}" else ""}")
                                putExtra(Intent.EXTRA_TEXT, "Bonjour l'équipe ${primaryMailChannel.label},\n\n[Expliquez votre problème ou suggestion ici]\n\nCordialement,\n${userProfile.firstName} (${userProfile.locality})")
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Général : ${com.example.utils.BackgroundEmailHelper.DOGDATE_GENERAL_EMAIL} • Rennes : ${com.example.utils.BackgroundEmailHelper.DOGDATE_RENNES_EMAIL} • France : ${com.example.utils.BackgroundEmailHelper.DOGDATE_FRANCE_EMAIL}", Toast.LENGTH_LONG).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_external_mail_support_button")
                ) {
                    Text(
                        text = if (resolvedSupportChannel != null) {
                            "Ouvrir mon app e-mail (${resolvedSupportChannel.label})"
                        } else {
                            "Ouvrir mon application e-mail externe"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        } // Fin AIDE_COMPTE bêta & support

        if (selectedProfileTab == ProfileSectionTab.SANTE_OUTILS) {
        // ==========================================
        // 5bis. HUB SANTÉ, TOXICITÉ IA, SIGNAUX, ÉDUCATION & ADOPTION RESPONSABLE
        // ==========================================
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_health_hub_card")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🩺 Santé, Toxicité IA, Signaux & Passeport",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.5.sp,
                            color = DogTealDark
                        )
                        Text(
                            text = "Scanner aliments/plantes, analyse IA des signaux d'apaisement, éducation +, carte d'ID & valise",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    com.example.ui.components.HealthHubTab.entries.forEach { tab ->
                        AssistChip(
                            onClick = { onOpenHealthHub(tab) },
                            label = { Text("${tab.emoji} ${tab.label}", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.heightIn(min = 40.dp)
                        )
                    }
                }
            }
        }

        if (!isSupervisor && !userProfile.isProAccount) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_daily_tools_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "✅ Routine Quotidienne, Chrono & Calculateurs",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.5.sp,
                        color = DogCoralDark
                    )
                    Text(
                        text = "Cochez la routine du jour, lancez un chrono activité/flair ou calculez sa ration et son âge réel",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        com.example.ui.components.DailyToolsTab.entries.forEach { tab ->
                            AssistChip(
                                onClick = { onOpenDailyTools(tab) },
                                label = { Text("${tab.emoji} ${tab.label}", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.heightIn(min = 40.dp)
                            )
                        }
                    }
                }
            }
        }

        // ==========================================
        // 6. GUIDE, QUIZZ ADOPTION, REFUGES SPA & TUTORIEL D'UTILISATION
        // ==========================================
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onOpenIdealDogQuiz,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = 140.dp)
                    .heightIn(min = 48.dp)
                    .testTag("profile_open_ideal_dog_quiz_button"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DogTealDark)
            ) {
                Text("🎯 Chien idéal ?", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = onOpenShelterShowcase,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = 140.dp)
                    .heightIn(min = 48.dp)
                    .testTag("profile_open_shelter_showcase_button"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DogCoralDark)
            ) {
                Text("🏡 Refuges SPA", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        OutlinedButton(
            onClick = onOpenDogReadinessQuiz,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, DogAmberDark.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("profile_open_readiness_quiz_button"),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = DogAmberDark
            )
        ) {
            Text("🐶", fontSize = 16.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Test : Suis-je fait pour avoir un chien ? (Anti-SPA)", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
        } // Fin SANTE_OUTILS quiz préparation
        }

        if (selectedProfileTab == ProfileSectionTab.AIDE_COMPTE) {
        OutlinedButton(
            onClick = onOpenTutorial,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("open_tutorial_button"),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = DogCoralPrimary
            )
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Help, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Guide d'utilisation & Tutoriel complet 🐾", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        if (!isSupervisor) {
            // Button to trigger account creation / reset
            OutlinedButton(
                onClick = onOpenCreateAccount,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("recreate_account_button")
            ) {
                Icon(imageVector = Icons.Default.AccountCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Modifier ou Reconfigurer mon Compte")
            }
        }

        // Button to return to Login Page
        TextButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().testTag("logout_button")
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = PassRed)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Se déconnecter (Retour à la page de connexion)", color = PassRed, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Zone de danger : Suppression définitive du compte (non applicable au compte Superviseur)
        if (!isSupervisor) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = PassRed.copy(alpha = 0.08f)
            ),
            border = BorderStroke(1.dp, PassRed.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = null,
                        tint = PassRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Zone de Sécurité & Données personnelles",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = PassRed
                    )
                }
                Text(
                    text = "Conformément au RGPD, vous pouvez supprimer définitivement votre compte, vos toutous et tous vos messages de la base Firebase Firestore.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { isDeleteAccountDialogVisible = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PassRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_account_button")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Supprimer le compte", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
        }

        // ==========================================
        // 7. CONDITIONS GÉNÉRALES D'UTILISATION (CGU)
        // ==========================================
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Gavel,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Informations Légales & CGU",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Consultez les Conditions Générales d'Utilisation (CGU), les règles de sécurité canine, la gestion RGPD des données et les engagements des Comptes Pro Pet-Sitting.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { isCguDialogOpen = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_cgu_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Lire les Conditions Générales d'Utilisation (CGU)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                com.example.ui.components.OfficialEmailsDirectoryList(
                    title = "Nos adresses e-mail officielles (touchez pour copier)"
                )
            }
        }

        // ==========================================
        // 7bis. SITE WEB OFFICIEL DOGDATE
        // ==========================================
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = DogTealSecondary.copy(alpha = 0.09f)
            ),
            border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("website_profile_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = DogTealDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Site Web officiel DogDate",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = DogTealDark
                    )
                }
                Text(
                    text = "Utilisez DogDate depuis votre navigateur ou comparez l'application et le site web :",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = com.example.ui.components.BetaFeedbackHelper.DOGDATE_WEBSITE_URL,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DogTealDark
                )
                OutlinedButton(
                    onClick = {
                        try {
                            context.startActivity(
                                android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(com.example.ui.components.BetaFeedbackHelper.DOGDATE_WEBSITE_URL)
                                )
                            )
                        } catch (_: Exception) {
                            Toast.makeText(
                                context,
                                "Site Web : ${com.example.ui.components.BetaFeedbackHelper.DOGDATE_WEBSITE_URL}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("profile_open_website_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Ouvrir le site Web DogDate",
                        tint = DogTealDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ouvrir le site Web DogDate",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = DogTealDark
                    )
                }
            }
        }

        // ==========================================
        // 8. LIEN VERS LE PROJET GITHUB DOGDATE
        // ==========================================
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("github_project_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Code source & Projet GitHub",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Retrouvez les dépôts officiels DogDate sur GitHub :",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Application Android : https://github.com/ptita35/Dogdate",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedButton(
                    onClick = {
                        try {
                            val intent = android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse("https://github.com/ptita35/Dogdate")
                            )
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            Toast.makeText(
                                context,
                                "Lien GitHub : https://github.com/ptita35/Dogdate",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("github_project_link_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Ouvrir le dépôt GitHub DogDate",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ouvrir le GitHub de l'app",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                Text(
                    text = "Site Web Dogdate - France : https://github.com/ptita35/Site-Dogdate-France",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedButton(
                    onClick = {
                        try {
                            val intent = android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse("https://github.com/ptita35/Site-Dogdate-France")
                            )
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            Toast.makeText(
                                context,
                                "Lien GitHub site : https://github.com/ptita35/Site-Dogdate-France",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("github_website_link_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Ouvrir le dépôt GitHub du site Web Dogdate - France",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ouvrir le GitHub du site Web",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
            }
        }
        } // Fin AIDE_COMPTE
        } // Fin mode Basique / Superviseur
    }

    // Dialogue de confirmation de suppression de compte
    if (isDeleteAccountDialogVisible) {
        AlertDialog(
            onDismissRequest = { isDeleteAccountDialogVisible = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.DeleteForever,
                    contentDescription = null,
                    tint = PassRed,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "Supprimer définitivement votre compte ?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Cette action est irréversible. Toutes vos données seront immédiatement et définitivement effacées de la base de données Firebase Firestore :",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("• Vos informations de profil et localisation", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("• Vos toutous (${userProfile.dogName.ifBlank { "vos chiens" }})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("• Vos selfies et photos", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("• Vos messages et vos matchs", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isDeleteAccountDialogVisible = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PassRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text("Oui, supprimer tout")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { isDeleteAccountDialogVisible = false },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Annuler")
                }
            }
        )
    }

    // Modal Carnet de Santé personnel
    if (isMyDogHealthRecordOpen) {
        val currentDog = DogProfile(
            name = userProfile.dogName.ifBlank { "Mon Toutou" },
            breed = userProfile.dogBreed,
            customBreedName = userProfile.customBreedName,
            ageYears = userProfile.dogAgeYears,
            ageMonths = userProfile.dogAgeMonths,
            gender = userProfile.dogGender,
            size = userProfile.dogSize,
            energy = userProfile.dogEnergy,
            goodWithKids = userProfile.goodWithKids,
            temperament = userProfile.dogTemperament,
            favoriteWalkType = userProfile.favoriteWalkSpot,
            photoUris = userProfile.dogPhotos,
            yellowRibbon = userProfile.yellowRibbon,
            isVaccinated = userProfile.isDogVaccinated,
            icadNumber = userProfile.dogIcadNumber,
            weightKg = userProfile.dogWeightKg,
            healthRecord = userProfile.dogHealthRecord
        )

        DogHealthRecordDialog(
            dog = currentDog,
            healthRecord = userProfile.dogHealthRecord,
            reminders = healthReminders,
            isOwner = true,
            initialTab = healthRecordInitialTab,
            onSave = { updatedRecord ->
                onUpdateDogHealthRecord(updatedRecord)
            },
            onAddReminder = onAddHealthReminder,
            onToggleReminder = onToggleHealthReminder,
            onToggleReminderNotification = onToggleReminderNotification,
            onDeleteReminder = onDeleteHealthReminder,
            onTriggerTestNotification = onTriggerTestHealthNotification,
            onOpenEmergencies = {
                isMyDogHealthRecordOpen = false
                isVetEmergenciesOpen = true
            },
            onDismiss = { isMyDogHealthRecordOpen = false }
        )
    }

    // Modal Prévisualisation & Synchronisation Widget Bureau
    if (isWidgetPreviewOpen) {
        val currentDog = DogProfile(
            name = userProfile.dogName.ifBlank { "Mon Toutou" },
            breed = userProfile.dogBreed,
            ageYears = userProfile.dogAgeYears,
            size = userProfile.dogSize,
            energy = userProfile.dogEnergy,
            weightKg = userProfile.dogWeightKg
        )
        WidgetPreviewDialog(
            dog = currentDog,
            isVaccinated = userProfile.isDogVaccinated,
            nextReminder = healthReminders.firstOrNull { !it.isCompleted },
            weatherText = "🌤️ 19°C • Coussinets OK 🟢",
            onDismiss = { isWidgetPreviewOpen = false }
        )
    }

    // Modal Urgences Vétérinaires 24/7 France
    if (isVetEmergenciesOpen) {
        VetEmergenciesDialog(
            clinics = DogDatingData.RENNES_VET_EMERGENCIES,
            onDismiss = { isVetEmergenciesOpen = false }
        )
    }

    // Modal Édition Réseaux Sociaux
    if (isEditSocialNetworksOpen) {
        EditSocialNetworksDialog(
            initialInstagram = userProfile.instagram,
            initialTiktok = userProfile.tiktok,
            initialFacebook = userProfile.facebook,
            initialPetInstagram = userProfile.petInstagram,
            onSave = { ig, tt, fb, petIg ->
                onUpdateSocialNetworks(ig, tt, fb, petIg)
            },
            onDismiss = { isEditSocialNetworksOpen = false }
        )
    }

    // Modal Conditions Générales d'Utilisation (CGU)
    if (isCguDialogOpen) {
        AlertDialog(
            onDismissRequest = { isCguDialogOpen = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Gavel,
                    contentDescription = null,
                    tint = DogCoralPrimary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Conditions Générales d'Utilisation (CGU)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CguSection(
                        title = "1. Objet de l'application DogDate",
                        body = "DogDate met en relation les propriétaires et passionnés de chiens partout en France pour organiser des balades conviviales, suivre le carnet de santé canin, signaler les dangers locaux et consulter des offres de pet-sitting."
                    )
                    CguSection(
                        title = "2. Compte utilisateur & Âge minimum",
                        body = "L'inscription est réservée aux personnes majeures (18 ans minimum). Vous vous engagez à fournir des informations exactes concernant votre identité, votre localisation et votre chien (race, tempérament, statut vaccinal)."
                    )
                    CguSection(
                        title = "3. Responsabilité & Sécurité lors des balades",
                        body = "Chaque maître demeure seul et entièrement responsable du comportement et de la garde de son chien conformément à la législation en vigueur. Le code couleur « Ruban Jaune » indique les besoins d'espace ou de vigilance d'un chien : respectez toujours la distance demandée et privilégiez la laisse hors zones autorisées."
                    )
                    CguSection(
                        title = "4. Badge Maître Certifié & Modération",
                        body = "La demande de certification avec selfie vise à renforcer la confiance entre membres. Tout comportement inapproprié, harcèlement, fausse annonce ou négligence envers un animal peut entraîner une suspension ou un bannissement définitif après examen."
                    )
                    CguSection(
                        title = "5. Comptes Pro & Pet-Sitting",
                        body = "Seuls les utilisateurs ayant activé un Compte Pro peuvent publier des propositions commerciales ou professionnelles de pet-sitting. DogDate agit exclusivement comme plateforme de mise en relation et n'est pas partie aux prestations convenues entre les maîtres et les prestataires."
                    )
                    CguSection(
                        title = "6. Données personnelles (RGPD) & Géolocalisation",
                        body = "Vos données (profil, messages, carnet, localisation approximative) sont hébergées sur Firebase Firestore afin d'assurer le fonctionnement temps réel de l'application. Vous pouvez à tout moment modifier vos informations ou supprimer définitivement votre compte depuis la Zone de Sécurité."
                    )
                    CguSection(
                        title = "7. Contact & Réclamations",
                        body = "Pour toute question, choisissez l'adresse adaptée :\n• dogdate@netc.fr : contact général\n• dogdate-assistance@netc.fr : bugs, aide technique et gestion des comptes\n• dogdate-france-pro@netc.fr : professionnels, partenaires, sponsors et refuges\n• dogdate-rennes@netc.fr : communauté et demandes locales à Rennes\n• dogdate-france@netc.fr : communauté et demandes locales hors Rennes\n• noreply-dogdate@netc.fr : messages système automatiques (validation de compte, mot de passe, changement d'e-mail, activation 2FA) — merci de ne pas y répondre."
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { isCguDialogOpen = false },
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    modifier = Modifier.testTag("close_cgu_dialog_button")
                ) {
                    Text("J'ai compris", fontWeight = FontWeight.Bold)
                }
            },
            modifier = Modifier.testTag("cgu_dialog")
        )
    }

    if (isParkPassportOpen) {
        ParkPassportDialog(
            parkStamps = parkStamps,
            onDismiss = { isParkPassportOpen = false }
        )
    }

    if (isFlashWalkDialogOpen) {
        FlashWalkToggleDialog(
            currentNote = userProfile.flashWalkNote,
            onActivate = { hours, note -> onToggleFlashWalk(true, hours, note) },
            onDismiss = { isFlashWalkDialogOpen = false }
        )
    }

    activeAvatarTarget?.let { target ->
        AvatarAndEmojiPickerDialog(
            title = when (target) {
                "DUO" -> "🎨 Avatar Carte Duo"
                "DOG" -> "🐕 Avatar du Toutou"
                else -> "👤 Avatar Maître"
            },
            initialUri = when (target) {
                "DUO" -> userProfile.selfieDuoPhotoUri
                "PERSON" -> userProfile.personPhotoUri
                else -> userProfile.dogPhotos.lastOrNull()
            },
            isDogMode = target == "DOG",
            isDuoMode = target == "DUO",
            onDismiss = { activeAvatarTarget = null },
            onConfirm = { encoded ->
                when (target) {
                    "DUO" -> {
                        onSetSelfieDuoPhoto(encoded)
                        Toast.makeText(context, "Avatar Duo enregistré ! 🎨", Toast.LENGTH_SHORT).show()
                    }
                    "PERSON" -> {
                        onSetPersonPhoto(encoded)
                        Toast.makeText(context, "Avatar Maître enregistré ! 👤", Toast.LENGTH_SHORT).show()
                    }
                    "DOG" -> {
                        onAddDogPhoto(encoded)
                        Toast.makeText(context, "Avatar Toutou ajouté ! 🐕", Toast.LENGTH_SHORT).show()
                    }
                }
                activeAvatarTarget = null
            }
        )
    }
}

@Composable
private fun WallpaperPickerSection(
    selectedStyle: AppWallpaperStyle,
    onSelectStyle: (AppWallpaperStyle) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wallpaper_picker_section")
    ) {
        Column {
            Text(
                text = "🖼️ Ambiance & Fond d'écran",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp
            )
            Text(
                text = "Choisissez parmi 4 ambiances pour l'arrière-plan de l'application",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(AppWallpaperStyle.entries) { style ->
                val isSelected = selectedStyle == style
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) DogTealContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) DogTealSecondary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .width(126.dp)
                        .clickable { onSelectStyle(style) }
                        .testTag("wallpaper_option_${style.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            val resId = style.drawableResId
                            if (resId != null) {
                                Image(
                                    painter = painterResource(id = resId),
                                    contentDescription = style.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0xFFFFF8F2), Color(0xFFE7F3EF))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("✨", fontSize = 24.sp)
                                }
                            }
                            if (isSelected) {
                                Surface(
                                    shape = CircleShape,
                                    color = DogTealSecondary,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(20.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("✓", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                        Text(
                            text = "${style.emoji} ${style.title}",
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isSelected) DogTealDark else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CguSection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
