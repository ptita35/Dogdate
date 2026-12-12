package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import coil.compose.AsyncImage
import com.example.ui.components.AppWallpaperStyle
import com.example.ui.components.DogDateWallpaperBackground
import com.example.utils.BackgroundEmailHelper
import com.example.utils.ImageStorageHelper
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DogDatingData
import com.example.data.GitHubSignInResult
import com.example.data.GoogleAuthHelper
import com.example.data.GoogleSignInResult
import com.example.data.PendingOAuthResult
import com.example.model.*
import com.example.ui.DogDatingViewModel
import com.example.ui.UserProfileData
import com.example.ui.components.AvatarAndEmojiPickerDialog
import com.example.ui.components.AvatarOrPhotoImage
import com.example.ui.components.NeighborhoodSectorPicker
import com.example.ui.components.ProOnboardingFieldsSection
import com.example.ui.theme.*
import com.example.utils.GmailEmailService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await
import android.util.Log
import kotlinx.coroutines.launch

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

enum class LoginScreenStep {
    AUTHENTICATION, // Choix de la méthode : Google, Facebook ou Email/MDP
    PROFILE_SETUP    // Renseignement / validation des informations publiques sur l'application
}

enum class EmailAuthMode {
    SIGN_IN,
    SIGN_UP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    currentData: UserProfileData,
    onLogin: (UserProfileData) -> Unit,
    onOpenAiSupport: () -> Unit = {},
    onOpenDogReadinessQuiz: () -> Unit = {},
    isDarkMode: Boolean = false,
    onToggleDarkMode: () -> Unit = {},
    wallpaperStyle: AppWallpaperStyle = AppWallpaperStyle.PARC_ENSOLEILLE,
    externalErrorMessage: String? = null,
    onDismissExternalError: () -> Unit = {},
    onCheckBanned: (suspend (email: String, phone: String) -> BannedAccountStatus?)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Étape courante de l'onboarding
    var currentStep by remember {
        mutableStateOf(
            if (FirebaseAuth.getInstance().currentUser != null && currentData.isAccountCreated && currentData.calculatedAge < 18) {
                LoginScreenStep.PROFILE_SETUP
            } else {
                LoginScreenStep.AUTHENTICATION
            }
        )
    }

    // État d'authentification Email & Mot de passe
    var emailAuthMode by remember { mutableStateOf(EmailAuthMode.SIGN_UP) }
    var inputEmail by remember { mutableStateOf(currentData.email.ifBlank { "" }) }
    var inputPassword by remember { mutableStateOf("") }
    var inputConfirmPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }
    var authenticatedProvider by remember { mutableStateOf(currentData.authProvider.ifBlank { "Google" }) }

    // État des informations du Maître
    var lastName by remember { mutableStateOf(currentData.lastName) }
    var firstName by remember { mutableStateOf(currentData.firstName) }
    var phoneNumber by remember { mutableStateOf(currentData.phoneNumber) }
    var selectedGender by remember { mutableStateOf(currentData.gender) }
    var selectedIntent by remember { mutableStateOf(currentData.datingIntent) }
    var selectedLookingFor by remember { mutableStateOf(currentData.lookingForGender) }
    var hasPet by remember { mutableStateOf(currentData.hasPet) }
    var selectedPetPreference by remember { mutableStateOf(currentData.petPartnerPreference) }
    var locality by remember { mutableStateOf(currentData.locality.ifBlank { "France" }) }
    var userLat by remember { mutableStateOf(currentData.latitude) }
    var userLon by remember { mutableStateOf(currentData.longitude) }
    var profession by remember { mutableStateOf(currentData.profession) }
    var bio by remember { mutableStateOf(currentData.bio) }
    var instagram by remember { mutableStateOf(currentData.instagram) }
    var tiktok by remember { mutableStateOf(currentData.tiktok) }
    var facebook by remember { mutableStateOf(currentData.facebook) }
    var petInstagram by remember { mutableStateOf(currentData.petInstagram) }
    var isProAccount by remember { mutableStateOf(currentData.isProAccount) }
    var proBusinessName by remember { mutableStateOf(currentData.proBusinessName) }
    var proSiretNumber by remember { mutableStateOf(currentData.proSiretNumber) }
    var proHasAcaced by remember { mutableStateOf(currentData.proHasAcaced) }
    var proAcacedNumber by remember { mutableStateOf(currentData.proAcacedNumber) }
    var proHasRcProInsurance by remember { mutableStateOf(currentData.proHasRcProInsurance) }
    var proExperienceYears by remember { mutableStateOf(currentData.proExperienceYears) }
    var proServiceTypes by remember {
        mutableStateOf(
            if (currentData.proServiceTypes.isNotEmpty()) currentData.proServiceTypes.toSet()
            else setOf(PetSittingServiceType.PROMENADE_PRO)
        )
    }
    var proAcceptedDogSizes by remember {
        mutableStateOf(
            if (currentData.proAcceptedDogSizes.isNotEmpty()) currentData.proAcceptedDogSizes.toSet()
            else setOf("Petit", "Moyen", "Grand")
        )
    }
    var proInterventionSectors by remember {
        mutableStateOf(currentData.proInterventionSectors.ifBlank { currentData.locality })
    }
    var proRateSummary by remember { mutableStateOf(currentData.proRateSummary) }
    var proDescription by remember { mutableStateOf(currentData.proDescription) }
    var proHasVehicle by remember { mutableStateOf(currentData.proHasVehicle) }

    // Date de naissance
    val birthParts = remember(currentData.birthDate) {
        if (currentData.birthDate.isNotBlank()) currentData.birthDate.split("/", "-") else emptyList()
    }
    var birthDay by remember { mutableStateOf(birthParts.getOrNull(0) ?: "") }
    var birthMonth by remember { mutableStateOf(birthParts.getOrNull(1) ?: "") }
    var birthYear by remember { mutableStateOf(birthParts.getOrNull(2) ?: "") }

    val fullBirthDate = if (birthDay.length in 1..2 && birthMonth.length in 1..2 && birthYear.length == 4) {
        "${birthDay.padStart(2, '0')}/${birthMonth.padStart(2, '0')}/$birthYear"
    } else ""
    val calculatedAge = remember(fullBirthDate) {
        if (fullBirthDate.isNotBlank()) DogDatingViewModel.calculateAge(fullBirthDate) else 0
    }
    var isAdultConfirmed by remember {
        mutableStateOf(currentData.isAccountCreated && currentData.calculatedAge >= 18 && currentData.isAdultVerified)
    }

    // Informations du Chien
    // Informations du Chien principal
    var dogName by remember { mutableStateOf(currentData.dogName) }
    var dogBreed by remember { mutableStateOf(currentData.dogBreed) }
    var customBreedName by remember { mutableStateOf(currentData.customBreedName) }
    var dogAgeYears by remember { mutableStateOf(if (currentData.dogAgeYears > 0) currentData.dogAgeYears.toString() else "") }
    var dogAgeMonths by remember { mutableStateOf(if (currentData.dogAgeMonths > 0) currentData.dogAgeMonths.toString() else "0") }
    var dogGender by remember { mutableStateOf(currentData.dogGender) }
    var dogSize by remember { mutableStateOf(currentData.dogSize) }
    var dogEnergy by remember { mutableStateOf(currentData.dogEnergy) }
    var dogPlayStyle by remember { mutableStateOf(currentData.dogPlayStyle) }
    var goodWithKids by remember { mutableStateOf(currentData.goodWithKids) }
    var selectedTemperaments by remember { mutableStateOf(currentData.dogTemperament.toSet()) }
    var favoriteWalkSpot by remember { mutableStateOf(currentData.favoriteWalkSpot) }
    var dogYellowRibbon by remember { mutableStateOf(currentData.yellowRibbon) }

    // Multi-chiens dans le même profil
    var additionalDogs by remember { mutableStateOf<List<DogProfile>>(if (currentData.dogs.size > 1) currentData.dogs.drop(1) else emptyList()) }
    var isAddingDogDialogVisible by remember { mutableStateOf(false) }

    // Photos du profil (1. Selfie duo - principale, 2. Personne seule, 3. Chien seul)
    var selfieDuoPhotoUri by remember { mutableStateOf<String?>(currentData.selfieDuoPhotoUri) }
    var personPhotoUri by remember { mutableStateOf<String?>(currentData.personPhotoUri) }
    var dogPhotosList by remember { mutableStateOf<List<String>>(currentData.dogPhotos) }
    var activeAvatarTarget by remember { mutableStateOf<String?>(null) }
    var notifyOnNewNearbyProfile by remember { mutableStateOf(currentData.notifyOnNewNearbyProfile) }

    // Launchers Photos
    val selfieDuoCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val uri = ImageStorageHelper.saveBitmapToInternalStorage(context, bitmap, prefix = "selfie_duo_cam")
            if (uri != null) selfieDuoPhotoUri = uri
        }
    }

    val selfieDuoGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            val saved = ImageStorageHelper.copyUriToInternalStorage(context, uri, prefix = "selfie_duo_gal")
            if (saved != null) selfieDuoPhotoUri = saved
        }
    }

    val personCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val uri = ImageStorageHelper.saveBitmapToInternalStorage(context, bitmap, prefix = "person_cam")
            if (uri != null) personPhotoUri = uri
        }
    }

    val personGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            val saved = ImageStorageHelper.copyUriToInternalStorage(context, uri, prefix = "person_gal")
            if (saved != null) personPhotoUri = saved
        }
    }

    val dogCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val uri = ImageStorageHelper.saveBitmapToInternalStorage(context, bitmap, prefix = "dog_cam")
            if (uri != null) dogPhotosList = dogPhotosList + uri
        }
    }

    val dogGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris: List<android.net.Uri> ->
        uris.forEach { u ->
            val saved = ImageStorageHelper.copyUriToInternalStorage(context, u, prefix = "dog_gal")
            if (saved != null && !dogPhotosList.contains(saved)) {
                dogPhotosList = dogPhotosList + saved
            }
        }
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var isGitHubLoading by remember { mutableStateOf(false) }
    var isEmailLoading by remember { mutableStateOf(false) }

    suspend fun handleExternalOAuthSuccess(
        user: FirebaseUser,
        providerName: String,
        fallbackDisplayName: String? = null
    ) {
        val email = user.email ?: ""
        authenticatedProvider = providerName
        if (email.isNotBlank()) inputEmail = email

        val prefs = context.getSharedPreferences("dog_dating_prefs", android.content.Context.MODE_PRIVATE)
        val savedEmail = prefs.getString("prof_email", "") ?: ""
        val savedFirst = prefs.getString("prof_first_name", "") ?: ""
        val savedDog = prefs.getString("prof_dog_name", "") ?: ""
        val savedPhone = prefs.getString("prof_phone", "") ?: ""
        val isAdmin = BackgroundEmailHelper.isAuthenticatedSupervisor(user)
        if (!isAdmin) {
            val banStatus = onCheckBanned?.invoke(email, phoneNumber.ifBlank { savedPhone })
            if (banStatus != null && banStatus.isBanned) {
                GoogleAuthHelper.signOut()
                errorMessage = "Accès refusé : votre compte, adresse e-mail ou numéro est banni définitivement (${banStatus.reason})."
                return
            }
        }

        val savedBirthDate = prefs.getString("prof_birth_date", "") ?: ""
        val savedCalculatedAge = if (savedBirthDate.isNotBlank()) {
            DogDatingViewModel.calculateAge(savedBirthDate)
        } else {
            prefs.getInt("prof_age", 0)
        }
        val savedAdultVerified = prefs.getBoolean("prof_adult_verified", false)
        val hasCurrentProfileMatch = email.isNotBlank() &&
            currentData.email.equals(email, ignoreCase = true) &&
            currentData.firstName.isNotBlank() &&
            currentData.calculatedAge >= 18 &&
            currentData.isAdultVerified
        val hasPrefsProfileMatch = email.isNotBlank() &&
            savedEmail.equals(email, ignoreCase = true) &&
            savedFirst.isNotBlank() &&
            savedCalculatedAge >= 18 &&
            savedAdultVerified

        if (isAdmin || hasCurrentProfileMatch || hasPrefsProfileMatch) {
            Toast.makeText(context, "Ravi de vous revoir ! Connexion réussie via $providerName ✨", Toast.LENGTH_SHORT).show()
            val existingAccount = if (isAdmin) {
                UserProfileData(
                    email = email,
                    firstName = "Superviseur",
                    lastName = "DogDate",
                    calculatedAge = 30,
                    isAdultVerified = true,
                    adultVerifiedAtMillis = System.currentTimeMillis(),
                    dogName = "",
                    hasPet = false,
                    isProAccount = false,
                    locality = "France",
                    authProvider = providerName,
                    isAdmin = true,
                    isAccountCreated = true
                )
            } else if (hasCurrentProfileMatch) {
                currentData.copy(authProvider = providerName, isAdmin = false)
            } else {
                UserProfileData(
                    email = email,
                    phoneNumber = savedPhone,
                    firstName = savedFirst,
                    lastName = prefs.getString("prof_last_name", "") ?: (user.displayName?.split(" ")?.drop(1)?.joinToString(" ") ?: ""),
                    birthDate = savedBirthDate,
                    calculatedAge = savedCalculatedAge,
                    isAdultVerified = savedAdultVerified,
                    adultVerifiedAtMillis = prefs.getLong("prof_adult_verified_at", 0L),
                    hasPet = prefs.getBoolean("prof_has_pet", true),
                    isProAccount = prefs.getBoolean("prof_is_pro", false),
                    isPremium = prefs.getBoolean("prof_is_premium", false),
                    isProSubscribed = prefs.getBoolean("prof_is_pro_subscribed", false),
                    dogName = savedDog,
                    locality = prefs.getString("prof_locality", "France") ?: "France",
                    authProvider = providerName,
                    isAdmin = false,
                    isAccountCreated = true
                )
            }
            onLogin(existingAccount)
            return
        }

        val displayName = user.displayName?.takeIf { it.isNotBlank() } ?: fallbackDisplayName.orEmpty()
        if (displayName.isNotBlank()) {
            val parts = displayName.trim().split(" ")
            if (firstName.isBlank()) firstName = parts.firstOrNull() ?: ""
            if (lastName.isBlank() && parts.size > 1) lastName = parts.drop(1).joinToString(" ")
        }
        val label = email.ifBlank { fallbackDisplayName ?: providerName }
        Toast.makeText(context, "Connecté avec $providerName ($label)", Toast.LENGTH_SHORT).show()
        currentStep = LoginScreenStep.PROFILE_SETUP
    }

    LaunchedEffect(Unit) {
        when (val pending = GoogleAuthHelper.checkPendingOAuthSignIn()) {
            is PendingOAuthResult.GoogleSuccess -> handleExternalOAuthSuccess(
                user = pending.user,
                providerName = "Google"
            )
            is PendingOAuthResult.GitHubSuccess -> handleExternalOAuthSuccess(
                user = pending.user,
                providerName = "GitHub",
                fallbackDisplayName = pending.githubUsername
            )
            is PendingOAuthResult.Error -> errorMessage = pending.message
            else -> Unit
        }
    }

    DogDateWallpaperBackground(
        isDark = isDarkMode,
        wallpaperStyle = wallpaperStyle,
        modifier = modifier
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .testTag("login_screen")
    ) {
        // En-tête Hero (hauteur flexible pour grandes polices système)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 220.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_dog_walk_hero),
                contentDescription = "Dogdate - France",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.35f), Color.Black.copy(alpha = 0.88f))
                        )
                    )
            )

            // Boutons d'en-tête (Support IA & Mode Sombre)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Support IA
                FilledTonalIconButton(
                    onClick = onOpenAiSupport,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color.Black.copy(alpha = 0.45f),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("top_login_ai_support_button")
                ) {
                    Text("🤖", fontSize = 18.sp)
                }

                // Dark mode toggle
                FilledTonalIconButton(
                    onClick = onToggleDarkMode,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color.Black.copy(alpha = 0.45f),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("top_login_dark_mode_button")
                ) {
                    Text(if (isDarkMode) "☀️" else "🌙", fontSize = 16.sp)
                }
            }

            // Titre & badge étape
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 20.dp, end = 20.dp, top = 74.dp, bottom = 20.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DogCoralPrimary
                ) {
                    Text(
                        text = if (currentStep == LoginScreenStep.AUTHENTICATION) {
                            "❤️ ÉTAPE 1/2 • CONNEXION"
                        } else {
                            "🐾 ÉTAPE 2/2 • VOTRE PROFIL"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (currentStep == LoginScreenStep.AUTHENTICATION) {
                        "Bienvenue sur Dogdate - France"
                    } else {
                        "Présentez-vous pour vos rencontres"
                    },
                    fontSize = 25.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (currentStep == LoginScreenStep.AUTHENTICATION) {
                        "Rencontrez des personnes qui partagent votre amour des chiens et des animaux"
                    } else {
                        "Ces informations aident les autres membres à vous découvrir"
                    },
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }

        // Corps du formulaire
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Affichage d'erreur éventuelle (locale ou bannissement serveur)
            val displayedError = errorMessage ?: externalErrorMessage
            if (displayedError != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PassRed.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, PassRed.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().testTag("login_error_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = PassRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = displayedError,
                            color = PassRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                errorMessage = null
                                onDismissExternalError()
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer l'alerte", tint = PassRed, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // ==============================================================
            // ÉTAPE 1 : CHOIX DU MODE D'AUTHENTIFICATION (Google, FB, Email)
            // ==============================================================
            if (currentStep == LoginScreenStep.AUTHENTICATION) {

                // 1. Bouton GOOGLE SIGN-IN (Firebase Authentication via CredentialManager)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔐", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Connexion rapide et sécurisée",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        // Bouton Google officiel
                        Button(
                            onClick = {
                                if (isGoogleLoading) return@Button
                                isGoogleLoading = true
                                errorMessage = null
                                coroutineScope.launch {
                                    when (val result = GoogleAuthHelper.signInWithGoogle(context)) {
                                        is GoogleSignInResult.Success -> {
                                            isGoogleLoading = false
                                            handleExternalOAuthSuccess(
                                                user = result.user,
                                                providerName = "Google"
                                            )
                                        }
                                        is GoogleSignInResult.Cancelled -> {
                                            isGoogleLoading = false
                                        }
                                        is GoogleSignInResult.NoCredential -> {
                                            isGoogleLoading = false
                                            errorMessage = result.message
                                        }
                                        is GoogleSignInResult.Error -> {
                                            isGoogleLoading = false
                                            errorMessage = result.message
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DogCoralPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("google_signin_button")
                        ) {
                            if (isGoogleLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Connexion Google...")
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("G", fontWeight = FontWeight.Black, fontSize = 14.sp, color = DogCoralPrimary)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Continuer avec Google",
                                    fontWeight = FontWeight.Bold,
                                     fontSize = 14.sp
                                 )
                             }
                         }

                        // Bouton GitHub OAuth (Firebase Auth)
                        Button(
                            onClick = {
                                val activity = context.findActivity()
                                if (activity == null) {
                                    errorMessage = "Impossible d'ouvrir la fenêtre de connexion GitHub depuis cet écran."
                                    return@Button
                                }
                                isGitHubLoading = true
                                errorMessage = null
                                coroutineScope.launch {
                                    val result = GoogleAuthHelper.signInWithGitHub(activity)
                                    isGitHubLoading = false
                                    when (result) {
                                        is GitHubSignInResult.Success -> {
                                            handleExternalOAuthSuccess(
                                                user = result.user,
                                                providerName = "GitHub",
                                                fallbackDisplayName = result.githubUsername
                                            )
                                        }
                                        is GitHubSignInResult.Error -> {
                                            errorMessage = result.message
                                        }
                                        GitHubSignInResult.Cancelled -> Unit
                                    }
                                }
                            },
                            enabled = !isGoogleLoading && !isGitHubLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF24292E),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("github_signin_button")
                        ) {
                            if (isGitHubLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Connexion GitHub...")
                            } else {
                                GitHubLogoBadge(modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Continuer avec GitHub",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }

                // Séparateur
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = " OU PAR EMAIL & MOT DE PASSE ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                }

                // 2. Formulaire EMAIL + MOT DE PASSE
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Toggle S'inscrire / Se connecter
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(3.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (emailAuthMode == EmailAuthMode.SIGN_UP) DogCoralPrimary else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            emailAuthMode = EmailAuthMode.SIGN_UP
                                            errorMessage = null
                                        }
                                        .testTag("tab_email_signup")
                                ) {
                                    Text(
                                        text = "Créer un compte",
                                        fontWeight = if (emailAuthMode == EmailAuthMode.SIGN_UP) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 12.sp,
                                        color = if (emailAuthMode == EmailAuthMode.SIGN_UP) Color.White else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (emailAuthMode == EmailAuthMode.SIGN_IN) DogCoralPrimary else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            emailAuthMode = EmailAuthMode.SIGN_IN
                                            errorMessage = null
                                        }
                                        .testTag("tab_email_signin")
                                ) {
                                    Text(
                                        text = "Se connecter",
                                        fontWeight = if (emailAuthMode == EmailAuthMode.SIGN_IN) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 12.sp,
                                        color = if (emailAuthMode == EmailAuthMode.SIGN_IN) Color.White else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        // Champ Email
                        OutlinedTextField(
                            value = inputEmail,
                            onValueChange = {
                                inputEmail = it.trim()
                                errorMessage = null
                            },
                            label = { Text("Adresse email *") },
                            placeholder = { Text("ex. monchien@email.fr") },
                            leadingIcon = {
                                Icon(Icons.Default.Email, contentDescription = null, tint = DogCoralPrimary)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("email_input_field")
                        )

                        // Champ Mot de passe
                        OutlinedTextField(
                            value = inputPassword,
                            onValueChange = {
                                inputPassword = it
                                errorMessage = null
                            },
                            label = { Text("Mot de passe *") },
                            placeholder = { Text("Minimum 6 caractères") },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = DogCoralPrimary)
                            },
                            trailingIcon = {
                                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                    Icon(
                                        imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Afficher mot de passe"
                                    )
                                }
                            },
                            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("password_input_field")
                        )

                        // Confirmation mot de passe (mode Inscription uniquement)
                        if (emailAuthMode == EmailAuthMode.SIGN_UP) {
                            OutlinedTextField(
                                value = inputConfirmPassword,
                                onValueChange = {
                                    inputConfirmPassword = it
                                    errorMessage = null
                                },
                                label = { Text("Confirmer le mot de passe *") },
                                placeholder = { Text("Répétez votre mot de passe") },
                                leadingIcon = {
                                    Icon(Icons.Default.LockReset, contentDescription = null, tint = DogCoralPrimary)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                                        Icon(
                                            imageVector = if (isConfirmPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = "Afficher confirmation mot de passe"
                                        )
                                    }
                                },
                                visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("confirm_password_input_field")
                            )
                        } else {
                            TextButton(
                                onClick = {
                                    if (inputEmail.isBlank() || !inputEmail.contains("@")) {
                                        Toast.makeText(context, "Veuillez indiquer votre email ci-dessus pour recevoir le code de réinitialisation.", Toast.LENGTH_LONG).show()
                                        return@TextButton
                                    }
                                    coroutineScope.launch {
                                        GmailEmailService.sendPasswordResetOrVerificationCode(context, inputEmail)
                                    }
                                },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Code / mot de passe oublié ?", fontSize = 11.sp, color = DogCoralDark)
                            }
                        }

                        // Indicateur simple de confirmation par e-mail
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("✉️", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Dogdate (dogdate@netc.fr) • Assistance (dogdate-assistance@netc.fr) • Pro (dogdate-france-pro@netc.fr) • Rennes (dogdate-rennes@netc.fr) • France (dogdate-france@netc.fr)",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Bouton d'action Email
                        Button(
                            onClick = {
                                if (inputEmail.isBlank() || !inputEmail.contains("@") || !inputEmail.contains(".")) {
                                    errorMessage = "Veuillez entrer une adresse email valide."
                                    return@Button
                                }
                                if (inputPassword.length < 6) {
                                    errorMessage = "Le mot de passe doit comporter au moins 6 caractères."
                                    return@Button
                                }
                                if (emailAuthMode == EmailAuthMode.SIGN_UP && inputPassword != inputConfirmPassword) {
                                    errorMessage = "Les mots de passe ne correspondent pas."
                                    return@Button
                                }

                                isEmailLoading = true
                                coroutineScope.launch {
                                    try {
                                        val auth = FirebaseAuth.getInstance()
                                        val isAdminEmail = inputEmail.equals("servicesp12345@gmail.com", ignoreCase = true)
                                        val completeAdminLogin: () -> Unit = {
                                            Toast.makeText(context, "Connexion Superviseur réussie 🛡️", Toast.LENGTH_SHORT).show()
                                            onLogin(
                                                UserProfileData(
                                                    email = inputEmail.trim(),
                                                    firstName = "Superviseur",
                                                    lastName = "DogDate",
                                                    dogName = "",
                                                    hasPet = false,
                                                    isProAccount = false,
                                                    locality = "France",
                                                    authProvider = "Email",
                                                    isAdmin = true,
                                                    isAccountCreated = true
                                                )
                                            )
                                        }
                                        if (emailAuthMode == EmailAuthMode.SIGN_UP) {
                                            try {
                                                val authResult = auth.createUserWithEmailAndPassword(inputEmail, inputPassword).await()
                                                // Envoi du mail de vérification Firebase Auth
                                                try {
                                                    authResult.user?.sendEmailVerification()?.await()
                                                    Toast.makeText(
                                                        context,
                                                        "Compte créé ! Un e-mail de confirmation vient de vous être envoyé ✉️",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                } catch (eAuthMail: Exception) {
                                                    Log.w("LoginScreen", "sendEmailVerification: ${eAuthMail.message}")
                                                }
                                                authenticatedProvider = "Email"
                                                if (isAdminEmail) {
                                                    if (auth.currentUser?.isEmailVerified == true) {
                                                        completeAdminLogin()
                                                    } else {
                                                        auth.signOut()
                                                        errorMessage = "L'accès Superviseur requiert une adresse vérifiée. Veuillez valider l'email reçu ou utiliser Google Sign-In."
                                                    }
                                                    return@launch
                                                }
                                                val banStatus = onCheckBanned?.invoke(inputEmail, phoneNumber)
                                                if (banStatus != null && banStatus.isBanned) {
                                                    auth.signOut()
                                                    errorMessage = "Accès refusé : cette adresse e-mail ou ce compte est banni définitivement (${banStatus.reason})."
                                                    return@launch
                                                }
                                                currentStep = LoginScreenStep.PROFILE_SETUP
                                            } catch (e: Exception) {
                                                val msg = e.localizedMessage ?: "Erreur"
                                                if (msg.contains("already in use", ignoreCase = true) || msg.contains("existe déjà", ignoreCase = true)) {
                                                    // Le compte existe déjà, tentative de connexion directe
                                                    val signInRes = auth.signInWithEmailAndPassword(inputEmail, inputPassword).await()
                                                    authenticatedProvider = "Email"
                                                    if (isAdminEmail) {
                                                        if (signInRes.user?.isEmailVerified == true) {
                                                            completeAdminLogin()
                                                        } else {
                                                            auth.signOut()
                                                            errorMessage = "L'accès Superviseur requiert un email vérifié. Utilisez Google Sign-In."
                                                        }
                                                        return@launch
                                                    }
                                                    val banStatus = onCheckBanned?.invoke(inputEmail, phoneNumber)
                                                    if (banStatus != null && banStatus.isBanned) {
                                                        auth.signOut()
                                                        errorMessage = "Accès refusé : ce compte ou cette adresse e-mail est banni définitivement (${banStatus.reason})."
                                                        return@launch
                                                    }
                                                    Toast.makeText(context, "Compte reconnu ! Connexion réussie.", Toast.LENGTH_SHORT).show()
                                                    currentStep = LoginScreenStep.PROFILE_SETUP
                                                } else {
                                                    errorMessage = msg
                                                }
                                            }
                                        } else {
                                            val signInRes = auth.signInWithEmailAndPassword(inputEmail, inputPassword).await()
                                            authenticatedProvider = "Email"
                                            if (isAdminEmail) {
                                                if (signInRes.user?.isEmailVerified == true) {
                                                    completeAdminLogin()
                                                } else {
                                                    auth.signOut()
                                                    errorMessage = "L'accès Superviseur requiert un email vérifié. Utilisez Google Sign-In."
                                                }
                                                return@launch
                                            }
                                            val banStatus = onCheckBanned?.invoke(inputEmail, phoneNumber)
                                            if (banStatus != null && banStatus.isBanned) {
                                                auth.signOut()
                                                errorMessage = "Accès refusé : ce compte ou cette adresse e-mail est banni définitivement (${banStatus.reason})."
                                                return@launch
                                            }
                                            Toast.makeText(context, "Connexion réussie !", Toast.LENGTH_SHORT).show()
                                            currentStep = LoginScreenStep.PROFILE_SETUP
                                        }
                                    } catch (ex: Exception) {
                                        errorMessage = ex.localizedMessage ?: "Erreur de connexion. Vérifiez votre mot de passe."
                                    } finally {
                                        isEmailLoading = false
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("email_auth_submit_button")
                        ) {
                            if (isEmailLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Traitement...")
                            } else {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (emailAuthMode == EmailAuthMode.SIGN_UP) {
                                        "Valider mon email et continuer 🐾"
                                    } else {
                                        "Se connecter et continuer 🐾"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // Test Anti-SPA : Suis-je fait pour avoir un chien ?
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DogAmberDark.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, DogAmberDark.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenDogReadinessQuiz() }
                        .testTag("login_readiness_quiz_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(DogAmberDark.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🐶", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Suis-je fait pour avoir un chien avant qu'il finisse à la SPA !!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = DogAmberDark
                            )
                            Text(
                                text = "Faites notre test honnête en 10 questions (temps, budget, vacances, patience)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Lancer le test d'adoption",
                            tint = DogAmberDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Assistant Support IA Direct Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenAiSupport() }
                        .testTag("login_ai_support_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(DogCoralLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🤖", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Besoin d'aide pour vous connecter ?",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = DogCoralDark
                            )
                            Text(
                                text = "Discutez en direct avec notre IA pour résoudre un problème de connexion",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            tint = DogCoralPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // ==============================================================
            // ÉTAPE 2 : RENTRER OU VALIDER LES INFORMATIONS DE L'APPLICATION
            // ==============================================================
            if (currentStep == LoginScreenStep.PROFILE_SETUP) {

                // Bandeau récapitulatif du compte connecté avec possibilité de revenir en arrière
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DogTealContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("✅", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Authentifié via $authenticatedProvider",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DogTealDark
                            )
                            if (inputEmail.isNotBlank()) {
                                Text(
                                    text = inputEmail,
                                    fontSize = 11.sp,
                                    color = DogTealDark.copy(alpha = 0.8f)
                                )
                            }
                        }
                        TextButton(
                            onClick = { currentStep = LoginScreenStep.AUTHENTICATION },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Changer", fontSize = 11.sp, color = DogTealDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // ----------------------------------------------------------
                // SECTION 1 : INFORMATIONS DU MAÎTRE (DISPONIBLES SUR L'APP)
                // ----------------------------------------------------------
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("👤", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("1. Identité du Maître (Profil Public)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }

                        // Nom de famille (confidentiel)
                        OutlinedTextField(
                            value = lastName,
                            onValueChange = { lastName = it },
                            label = { Text("Nom de famille *") },
                            placeholder = { Text("Ex: Dubois") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_lastname_input"),
                            supportingText = {
                                Text(
                                    "🔒 Restreint à votre compte personnel (jamais affiché aux autres membres)",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )

                        // Prénom (affiché publiquement)
                        OutlinedTextField(
                            value = firstName,
                            onValueChange = { firstName = it },
                            label = { Text("Prénom public *") },
                            placeholder = { Text("Ex: Lucas") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_firstname_input"),
                            supportingText = {
                                Text(
                                    "👁️ Mis en avant lors des recherches avec votre âge",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogTealDark
                                )
                            }
                        )

                        // Numéro de téléphone (Privé par défaut, facilite la prise de contact pour les balades)
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = { Text("Numéro de téléphone") },
                            placeholder = { Text("06 12 34 56 78") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = null,
                                    tint = DogCoralPrimary
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_phone_input"),
                            supportingText = {
                                Text(
                                    "🔒 Privé par défaut : non affiché sur votre profil public. Vous aurez un bouton dédié dans vos conversations pour le partager à vos matchs.",
                                    fontSize = 11.sp,
                                    color = DogCoralDark,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        )

                        // Sexe du maître
                        Column {
                            Text("Votre sexe :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                UserGender.entries.forEach { gender ->
                                    val isSelected = selectedGender == gender
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedGender = gender },
                                        label = { Text("${gender.emoji} ${gender.label}", fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DogCoralLight,
                                            selectedLabelColor = DogCoralDark
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Date de naissance & Calcul de l'âge
                        Column {
                            Text("Date de naissance (pour calculer votre âge) :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = birthDay,
                                    onValueChange = { if (it.length <= 2) birthDay = it.filter { c -> c.isDigit() } },
                                    label = { Text("Jour") },
                                    placeholder = { Text("14") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("login_bday_input")
                                )
                                OutlinedTextField(
                                    value = birthMonth,
                                    onValueChange = { if (it.length <= 2) birthMonth = it.filter { c -> c.isDigit() } },
                                    label = { Text("Mois") },
                                    placeholder = { Text("05") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("login_bmonth_input")
                                )
                                OutlinedTextField(
                                    value = birthYear,
                                    onValueChange = { if (it.length <= 4) birthYear = it.filter { c -> c.isDigit() } },
                                    label = { Text("Année") },
                                    placeholder = { Text("1998") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .testTag("login_byear_input")
                                )
                            }
                            if (birthYear.length == 4 && birthDay.isNotBlank() && birthMonth.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                when {
                                    calculatedAge == 0 -> {
                                        Text(
                                            text = "❌ Date de naissance invalide. Vérifiez le jour, le mois et l'année.",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PassRed
                                        )
                                    }
                                    calculatedAge < 18 -> {
                                        Text(
                                            text = "🔞 Accès refusé aux mineurs ($calculatedAge ans). Vous devez avoir au moins 18 ans.",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PassRed
                                        )
                                    }
                                    else -> {
                                        Text(
                                            text = "✅ Âge vérifié : $calculatedAge ans (majorité 18+ respectée)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DogTealDark
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isAdultConfirmed) DogTealContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, if (isAdultConfirmed) DogTealSecondary.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { isAdultConfirmed = !isAdultConfirmed }
                                    .testTag("login_adult_confirm_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isAdultConfirmed,
                                        onCheckedChange = { isAdultConfirmed = it },
                                        modifier = Modifier.testTag("login_adult_confirm_checkbox")
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "🔞 J'ai au moins 18 ans révolus *",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Je certifie sur l'honneur être majeur(e). DogDate est strictement réservé aux adultes (18+).",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Type de compte (Particulier vs Compte Pro Pet-Sitting)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Statut du compte :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                FilterChip(
                                    selected = !isProAccount,
                                    onClick = { isProAccount = false },
                                    label = { Text("🐾 Particulier", fontSize = 12.sp) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("login_account_personal_chip")
                                )
                                FilterChip(
                                    selected = isProAccount,
                                    onClick = {
                                        isProAccount = true
                                        if (dogName.isBlank()) {
                                            hasPet = false
                                        }
                                    },
                                    label = { Text("💼 Compte Pro", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF0F766E).copy(alpha = 0.18f),
                                        selectedLabelColor = Color(0xFF0F766E)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("login_account_pro_chip")
                                )
                            }
                            if (isProAccount) {
                                ProOnboardingFieldsSection(
                                    businessName = proBusinessName,
                                    onBusinessNameChange = { proBusinessName = it },
                                    siretNumber = proSiretNumber,
                                    onSiretNumberChange = { proSiretNumber = it },
                                    hasAcaced = proHasAcaced,
                                    onHasAcacedChange = { proHasAcaced = it },
                                    acacedNumber = proAcacedNumber,
                                    onAcacedNumberChange = { proAcacedNumber = it },
                                    hasRcPro = proHasRcProInsurance,
                                    onHasRcProChange = { proHasRcProInsurance = it },
                                    hasVehicle = proHasVehicle,
                                    onHasVehicleChange = { proHasVehicle = it },
                                    experienceYears = proExperienceYears,
                                    onExperienceYearsChange = { proExperienceYears = it },
                                    selectedServices = proServiceTypes,
                                    onToggleService = { svc ->
                                        proServiceTypes = if (svc in proServiceTypes && proServiceTypes.size > 1) {
                                            proServiceTypes - svc
                                        } else {
                                            proServiceTypes + svc
                                        }
                                    },
                                    acceptedSizes = proAcceptedDogSizes,
                                    onToggleSize = { sz ->
                                        proAcceptedDogSizes = if (sz in proAcceptedDogSizes && proAcceptedDogSizes.size > 1) {
                                            proAcceptedDogSizes - sz
                                        } else {
                                            proAcceptedDogSizes + sz
                                        }
                                    },
                                    interventionSectors = proInterventionSectors,
                                    onInterventionSectorsChange = { proInterventionSectors = it },
                                    rateSummary = proRateSummary,
                                    onRateSummaryChange = { proRateSummary = it },
                                    proDescription = proDescription,
                                    onProDescriptionChange = { proDescription = it }
                                )
                            }
                        }

                        if (!isProAccount) {
                        // Type de rencontre souhaitée (Intention)
                        Column {
                            Text("Type de rencontre souhaitée :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                DatingIntent.entries.forEach { intent ->
                                    val isSelected = selectedIntent == intent
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) DogCoralLight else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = if (isSelected) BorderStroke(1.5.dp, DogCoralPrimary) else null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedIntent = intent }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(intent.emoji, fontSize = 16.sp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = intent.label,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) DogCoralDark else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { selectedIntent = intent },
                                                colors = RadioButtonDefaults.colors(selectedColor = DogCoralPrimary)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Situation avec les animaux & Personne recherchée
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("🐾 Votre situation avec les animaux * :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (hasPet) DogCoralLight else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = if (hasPet) BorderStroke(1.5.dp, DogCoralPrimary) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { hasPet = true }
                                        .testTag("login_has_pet_yes")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text("🐾", fontSize = 18.sp)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "J'ai un animal",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (hasPet) DogCoralDark else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (!hasPet) DogTealContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = if (!hasPet) BorderStroke(1.5.dp, DogTealSecondary) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { hasPet = false }
                                        .testTag("login_has_pet_no")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text("💚", fontSize = 18.sp)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Pas d'animal",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (!hasPet) DogTealDark else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "J'adore les animaux",
                                            fontSize = 10.sp,
                                            color = if (!hasPet) DogTealDark else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = onOpenDogReadinessQuiz,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, DogAmberDark.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("login_step2_readiness_quiz_button")
                            ) {
                                Text(
                                    text = "🐶 Vous hésitez à adopter ? Faire le test Anti-SPA (2 min)",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogAmberDark
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "💛 Qui souhaitez-vous rencontrer ? *",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                PetPartnerPreference.entries.forEach { pref ->
                                    val isSelected = selectedPetPreference == pref
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) DogTealContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = if (isSelected) BorderStroke(1.5.dp, DogTealSecondary) else null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedPetPreference = pref }
                                            .testTag("login_pet_pref_${pref.name}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(pref.emoji, fontSize = 16.sp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = pref.label,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) DogTealDark else MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = pref.description,
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { selectedPetPreference = pref },
                                                colors = RadioButtonDefaults.colors(selectedColor = DogTealSecondary)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        } // Fin if (!isProAccount) intention & situation animaux

                        // Quartier / Secteur de balade (avec autocomplétion & auto-remplissage Google Maps GPS)
                        NeighborhoodSectorPicker(
                            selectedSector = locality,
                            onSectorSelected = {
                                locality = it
                                if (proInterventionSectors.isBlank()) proInterventionSectors = it
                            },
                            onCoordinatesDetected = { lat, lon ->
                                userLat = lat
                                userLon = lon
                            }
                        )

                        // Profession & Bio
                        OutlinedTextField(
                            value = profession,
                            onValueChange = { profession = it },
                            label = { Text("Profession / Activité") },
                            placeholder = { Text("Ex: Développeur, Vétérinaire, Étudiant...") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it },
                            label = { Text("Présentation personnelle") },
                            placeholder = { Text("Une courte présentation de vous et de vos balades préférées...") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // ----------------------------------------------------------
                // SECTION 2 : FICHE DU TOUTOU (SI L'UTILISATEUR A UN ANIMAL)
                // ----------------------------------------------------------
                if (!hasPet) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isProAccount) Color(0xFF0F766E).copy(alpha = 0.08f) else DogTealContainer.copy(alpha = 0.55f)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isProAccount) Color(0xFF0F766E).copy(alpha = 0.45f) else DogTealSecondary.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("login_no_pet_info_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (isProAccount) "💼" else "💚", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isProAccount) "2. Animal personnel (facultatif pour les Pros)" else "2. Profil Sans Animal (Passionné d'animaux)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isProAccount) Color(0xFF0F766E) else DogTealDark
                                )
                            }
                            Text(
                                text = if (isProAccount) {
                                    "En Compte Pro Pet-Sitter, vous accédez directement à votre Carnet de RDV et aux offres sans avoir besoin d'enregistrer un chien personnel."
                                } else {
                                    "Vous n'avez pas d'animal actuellement : aucune fiche chien n'est nécessaire ! Votre profil indiquera que vous aimez les animaux (${selectedPetPreference.shortLabel.lowercase()})."
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TextButton(
                                onClick = { hasPet = true },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("🐾 J'ai aussi un animal personnel à ajouter", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DogTealDark)
                            }
                        }
                    }
                } else {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🐕", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("2. Fiche de votre Animal (Profil Public)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }

                        // Nom du chien
                        OutlinedTextField(
                            value = dogName,
                            onValueChange = { dogName = it },
                            label = { Text("Nom du chien *") },
                            placeholder = { Text("Ex: Nala, Max, Rocky...") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_dogname_input")
                        )

                        // Race du chien (Sélecteur complet avec emojis)
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Race du chien :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                // Bouton direct "Non répertorié"
                                FilterChip(
                                    selected = dogBreed == DogBreed.NON_REPERTORIE,
                                    onClick = { dogBreed = DogBreed.NON_REPERTORIE },
                                    leadingIcon = { Text("🐾", fontSize = 12.sp) },
                                    label = { Text("Non répertorié", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DogTealContainer,
                                        selectedLabelColor = DogTealDark
                                    ),
                                    modifier = Modifier.testTag("login_breed_non_repertorie_btn")
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(DogBreed.entries) { breed ->
                                    val isSelected = dogBreed == breed
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { dogBreed = breed },
                                        leadingIcon = { Text(breed.emoji, fontSize = 12.sp) },
                                        label = { Text(breed.displayName, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DogCoralLight,
                                            selectedLabelColor = DogCoralDark
                                        ),
                                        modifier = Modifier.testTag("login_breed_${breed.name}")
                                    )
                                }
                            }

                            // Champ personnalisé si "Non répertorié"
                            if (dogBreed == DogBreed.NON_REPERTORIE) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = customBreedName,
                                    onValueChange = { customBreedName = it },
                                    label = { Text("Précisez la race de votre chien *") },
                                    placeholder = { Text("Ex: Braque de Weimar, Husky, Dogue...") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_custom_breed_input")
                                )
                            }
                        }

                        // Âge et Sexe du chien
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = dogAgeYears,
                                onValueChange = { if (it.length <= 2) dogAgeYears = it.filter { c -> c.isDigit() } },
                                label = { Text("Âge (ans) *") },
                                placeholder = { Text("Ex: 2") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("login_dogage_input")
                            )

                            // Sexe du chien
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Sexe du toutou :", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf("Mâle", "Femelle").forEach { g ->
                                        FilterChip(
                                            selected = dogGender == g,
                                            onClick = { dogGender = g },
                                            label = { Text(g, fontSize = 11.sp) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        // Gabarit
                        Column {
                            Text("Gabarit du chien :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DogSize.entries.forEach { size ->
                                    val isSelected = dogSize == size
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { dogSize = size },
                                        label = { Text("${size.label} (${size.weightInfo})", fontSize = 10.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Niveau d'énergie
                        Column {
                            Text("Niveau d'énergie :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DogEnergy.entries.forEach { energy ->
                                    val isSelected = dogEnergy == energy
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { dogEnergy = energy },
                                        label = { Text("${energy.emoji} ${energy.label.substringBefore(" /")}", fontSize = 10.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Style de jeu du toutou (Évite les mauvaises surprises)
                        Column {
                            Text("🎮 Style de jeu du toutou :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "Évite les mauvaises surprises (ex: chien vif qui effraie un chien timide)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                DogPlayStyle.entries.forEach { style ->
                                    val isSelected = dogPlayStyle == style
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) Color(style.badgeColorHex).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        border = if (isSelected) BorderStroke(1.5.dp, Color(style.badgeColorHex)) else null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { dogPlayStyle = style }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(style.emoji, fontSize = 16.sp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = style.label,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) Color(style.badgeColorHex) else MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(style.description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            if (isSelected) {
                                                Icon(
                                                    Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color(style.badgeColorHex),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Sociabilité enfants
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { goodWithKids = !goodWithKids }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("👶 Sociable avec les enfants", fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Switch(
                                checked = goodWithKids,
                                onCheckedChange = { goodWithKids = it }
                            )
                        }

                        // Tempéraments
                        Column {
                            Text("Caractère & Tempéraments :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(DogDatingData.COMMON_TEMPERAMENTS) { temp ->
                                    val isSelected = temp in selectedTemperaments
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            selectedTemperaments = if (isSelected) selectedTemperaments - temp else selectedTemperaments + temp
                                        },
                                        label = { Text(temp, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }

                        // Code du Ruban Jaune (Yellow Dog)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🎗️", fontSize = 15.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Code du Ruban Jaune (Sensibilité en balade) :",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = "Aide les autres maîtres à adopter la bonne distance en croisement",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                YellowRibbonStatus.entries.forEach { status ->
                                    val isSelected = dogYellowRibbon == status
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { dogYellowRibbon = status },
                                        label = { Text("${status.emoji} ${status.label}", fontSize = 10.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(status.badgeBgColorHex),
                                            selectedLabelColor = Color(status.ribbonColorHex)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Lieu de promenade favori
                        OutlinedTextField(
                            value = favoriteWalkSpot,
                            onValueChange = { favoriteWalkSpot = it },
                            label = { Text("Lieu de promenade favori") },
                            placeholder = { Text("Ex: Bois de Vincennes, Parc de la Tête d'Or...") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // --------------------------------------------------
                        // MULTI-CHIENS : AUTRES CHIENS DANS LE MÊME PROFIL
                        // --------------------------------------------------
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        if (additionalDogs.isNotEmpty()) {
                            Text(
                                text = "Autres toutous associés au profil (${additionalDogs.size}) :",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = DogCoralDark
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                additionalDogs.forEachIndexed { idx, extraDog ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(extraDog.breed.emoji, fontSize = 24.sp)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${extraDog.name} (${extraDog.displayBreed})",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                                Text(
                                                    text = "${extraDog.displayAge} • ${extraDog.gender} • ${extraDog.size.label}",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    additionalDogs = additionalDogs.filterIndexed { i, _ -> i != idx }
                                                }
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "Supprimer ce chien", tint = PassRed)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Bouton Ajouter un autre chien
                        OutlinedButton(
                            onClick = { isAddingDogDialogVisible = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DogCoralPrimary),
                            border = BorderStroke(1.5.dp, DogCoralPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_another_dog_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ajouter un autre chien au profil 🐾", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
                } // Fin du bloc if (hasPet)

                // ----------------------------------------------------------
                // SECTION 3 : PHOTOS DU PROFIL (CARTE DE RENCONTRE)
                // ----------------------------------------------------------
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📸", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("3. Photos ou Avatar Emoji (sans photo possible)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Text(
                            text = "Vous préférez rester discret(e) ? Choisissez un emoji ou créez un avatar à la place des photos.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // 1. SELFIE DUO (PERSONNE + CHIEN) - UNIQUEMENT SI L'UTILISATEUR A UN ANIMAL
                        if (hasPet) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = BorderStroke(1.5.dp, DogCoralPrimary.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🌟 Photo Principale : Selfie Duo (Vous + Toutou)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DogCoralDark)
                                }
                                Text(
                                    text = "Cette photo s'affiche en premier sur votre carte lors des swipes.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (selfieDuoPhotoUri != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(160.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    ) {
                                        AvatarOrPhotoImage(
                                            model = selfieDuoPhotoUri,
                                            contentDescription = "Selfie Duo ou Avatar",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        IconButton(
                                            onClick = { selfieDuoPhotoUri = null },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Supprimer", tint = Color.White)
                                        }
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            Button(
                                                onClick = { selfieDuoCameraLauncher.launch(null) },
                                                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f).testTag("selfie_duo_camera_btn")
                                            ) {
                                                Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Selfie Caméra 📸", fontSize = 11.sp)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    selfieDuoGalleryLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f).testTag("selfie_duo_gallery_btn")
                                            ) {
                                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Galerie 🖼️", fontSize = 11.sp)
                                            }
                                        }
                                        FilledTonalButton(
                                            onClick = { activeAvatarTarget = "DUO" },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("selfie_duo_avatar_btn")
                                        ) {
                                            Text("🎨 Choisir un Emoji ou créer un Avatar", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                        } // Fin selfie duo si hasPet

                        // 2. PHOTO DU MAÎTRE SEUL (ou Photo Principale si sans animal)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (hasPet) "👤 Photo de Vous Seul(e)" else "🌟 Photo Principale de Profil (Vous)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = DogTealDark
                                )
                                Text(
                                    text = if (hasPet) {
                                        "Votre photo individuelle pour les personnes souhaitant mieux vous découvrir."
                                    } else {
                                        "Cette photo s'affichera en premier sur votre carte de rencontre."
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (personPhotoUri != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    ) {
                                        AvatarOrPhotoImage(
                                            model = personPhotoUri,
                                            contentDescription = "Photo ou Avatar du Maître",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        IconButton(
                                            onClick = { personPhotoUri = null },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Supprimer", tint = Color.White)
                                        }
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            Button(
                                                onClick = { personCameraLauncher.launch(null) },
                                                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f).testTag("person_camera_btn")
                                            ) {
                                                Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Prendre Photo 📸", fontSize = 11.sp)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    personGalleryLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f).testTag("person_gallery_btn")
                                            ) {
                                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Galerie 🖼️", fontSize = 11.sp)
                                            }
                                        }
                                        FilledTonalButton(
                                            onClick = { activeAvatarTarget = "PERSON" },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("person_avatar_btn")
                                        ) {
                                            Text("🎨 Choisir un Emoji ou créer un Avatar", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        // 3. PHOTOS DU TOUTOU SEUL (si hasPet)
                        if (hasPet) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, DogAmberTertiary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("🐕 Photos du / des Toutou(s) Seul(s)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DogAmberTertiary)
                                Text(
                                    text = "Ajoutez plusieurs photos de votre ou vos chiens en balade ou au repos (${dogPhotosList.size} photo(s)).",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = { dogCameraLauncher.launch(null) },
                                            colors = ButtonDefaults.buttonColors(containerColor = DogAmberTertiary),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).testTag("dog_photos_camera_btn")
                                        ) {
                                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Photo Chien 📸", fontSize = 11.sp)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                dogGalleryLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).testTag("dog_photos_gallery_btn")
                                        ) {
                                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Galerie Chien 🖼️", fontSize = 11.sp)
                                        }
                                    }
                                    FilledTonalButton(
                                        onClick = { activeAvatarTarget = "DOG" },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("dog_photos_avatar_btn")
                                    ) {
                                        Text("🎨 Ajouter un Emoji ou Avatar Chien", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                if (dogPhotosList.isNotEmpty()) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        items(dogPhotosList) { uri ->
                                            Box(
                                                modifier = Modifier
                                                    .size(70.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                            ) {
                                                AvatarOrPhotoImage(
                                                    model = uri,
                                                    contentDescription = "Photo ou Avatar Chien",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                IconButton(
                                                    onClick = { dogPhotosList = dogPhotosList - uri },
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .align(Alignment.TopEnd)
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
                        } // Fin photos chien si hasPet
                    }
                }

                // ----------------------------------------------------------
                // SECTION 3 BIS : RÉSEAUX SOCIAUX & PETFLUENCER (OPTIONNEL)
                // ----------------------------------------------------------
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("social_networks_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🌐", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Réseaux Sociaux & Petfluencer",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Optionnel • Partagez vos comptes pour faciliter le contact",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Instagram Maître
                        OutlinedTextField(
                            value = instagram,
                            onValueChange = { instagram = it.trim() },
                            label = { Text("Instagram Maître(sse)") },
                            placeholder = { Text("ex. @camille_dogdate") },
                            leadingIcon = { Text("📷", fontSize = 16.sp, modifier = Modifier.padding(start = 12.dp)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("input_instagram")
                        )

                        // Instagram Toutou (Petfluencer)
                        OutlinedTextField(
                            value = petInstagram,
                            onValueChange = { petInstagram = it.trim() },
                            label = { Text("Instagram du Toutou (Petfluencer)") },
                            placeholder = { Text("ex. @maya_golden") },
                            leadingIcon = { Text("🐶", fontSize = 16.sp, modifier = Modifier.padding(start = 12.dp)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("input_pet_instagram")
                        )

                        // TikTok
                        OutlinedTextField(
                            value = tiktok,
                            onValueChange = { tiktok = it.trim() },
                            label = { Text("TikTok (Vidéos canines)") },
                            placeholder = { Text("ex. @toutou_duo_fr") },
                            leadingIcon = { Text("🎵", fontSize = 16.sp, modifier = Modifier.padding(start = 12.dp)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("input_tiktok")
                        )

                        // Facebook
                        OutlinedTextField(
                            value = facebook,
                            onValueChange = { facebook = it.trim() },
                            label = { Text("Facebook / Profil") },
                            placeholder = { Text("ex. facebook.com/mon.profil") },
                            leadingIcon = { Text("👥", fontSize = 16.sp, modifier = Modifier.padding(start = 12.dp)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("input_facebook")
                        )
                    }
                }

                // ----------------------------------------------------------
                // SECTION 4 : APERÇU EN DIRECT DU PROFIL PUBLIC
                // ----------------------------------------------------------
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("✨", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Aperçu de votre carte publique",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = DogCoralDark
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val previewPhoto = if (hasPet) (selfieDuoPhotoUri ?: personPhotoUri) else (personPhotoUri ?: selfieDuoPhotoUri)
                                if (previewPhoto != null) {
                                    AvatarOrPhotoImage(
                                        model = previewPhoto,
                                        contentDescription = "Aperçu Profil",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .border(1.5.dp, DogCoralPrimary, CircleShape)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(if (hasPet) DogCoralLight else DogTealContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(if (hasPet) dogBreed.emoji else "💚", fontSize = 26.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    if (isProAccount) {
                                        Text(
                                            text = proBusinessName.ifBlank { "${firstName.ifBlank { "Votre Enseigne" }} Pet-Sitting" },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color(0xFF0F766E)
                                        )
                                        Text(
                                            text = "📍 ${proInterventionSectors.ifBlank { locality }} • ${proRateSummary.ifBlank { "Tarifs sur devis" }}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = buildList {
                                                if (proHasAcaced) add("🎓 ACACED")
                                                if (proHasRcProInsurance) add("🛡️ RC Pro")
                                                if (proHasVehicle) add("🚗 Véhiculé")
                                                add("📅 Carnet RDV Pro")
                                            }.joinToString(" • "),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = DogTealDark
                                        )
                                    } else {
                                        val allDogNames = listOf(dogName.ifBlank { "Votre Toutou" }) + additionalDogs.map { it.name }
                                        Text(
                                            text = if (hasPet) {
                                                "${firstName.ifBlank { "Votre Prénom" }}, ${if (calculatedAge > 0) "$calculatedAge ans" else ""} • ${allDogNames.joinToString(" & ")}"
                                            } else {
                                                "${firstName.ifBlank { "Votre Prénom" }}${if (calculatedAge > 0) ", $calculatedAge ans" else ""} • 💚 Sans animal"
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        val breedDisplay = if (dogBreed == DogBreed.NON_REPERTORIE && customBreedName.isNotBlank()) {
                                            customBreedName
                                        } else dogBreed.displayName
                                        Text(
                                            text = if (hasPet) "$breedDisplay • $locality" else "Aime les animaux • $locality",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${selectedIntent.emoji} ${selectedIntent.label} • ${selectedPetPreference.emoji} ${selectedPetPreference.shortLabel}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = DogCoralPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ==========================================================
                // PRÉFÉRENCE NOTIFICATION TOUTOUS À PROXIMITÉ
                // ==========================================================
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth().testTag("login_notify_nearby_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Text("🔔", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Alerte nouveau toutou à proximité",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Recevoir une notification directe lorsqu'un nouveau maître s'inscrit près de chez vous (modifiable dans votre profil).",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = notifyOnNewNearbyProfile,
                            onCheckedChange = { notifyOnNewNearbyProfile = it },
                            modifier = Modifier.testTag("login_switch_notify_nearby")
                        )
                    }
                }

                // ==========================================================
                // BOUTON FINAL : VALIDER ET ACCÉDER À L'APPLICATION
                // ==========================================================
                val bottomError = errorMessage ?: externalErrorMessage
                if (bottomError != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PassRed.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, PassRed.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().testTag("login_bottom_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = PassRed)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = bottomError,
                                color = PassRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        errorMessage = null
                        if (firstName.isBlank()) {
                            errorMessage = "Veuillez renseigner votre prénom public."
                            return@Button
                        }
                        if (fullBirthDate.isBlank()) {
                            errorMessage = "Veuillez saisir votre date de naissance complète (JJ/MM/AAAA)."
                            return@Button
                        }
                        if (calculatedAge == 0) {
                            errorMessage = "Date de naissance invalide. Vérifiez le jour, le mois et l'année."
                            return@Button
                        }
                        if (calculatedAge < 18) {
                            errorMessage = "Accès interdit aux mineurs : vous devez avoir au moins 18 ans pour vous inscrire."
                            return@Button
                        }
                        if (!isAdultConfirmed) {
                            errorMessage = "Veuillez cocher la case certifiant que vous avez au moins 18 ans."
                            return@Button
                        }
                        if (locality.isBlank()) {
                            errorMessage = "Veuillez choisir votre ville / secteur en France."
                            return@Button
                        }
                        if (isProAccount && proBusinessName.isBlank()) {
                            errorMessage = "Veuillez renseigner votre nom commercial / enseigne Pet-Sitting."
                            return@Button
                        }
                        if (!isProAccount && hasPet && dogName.isBlank()) {
                            errorMessage = "Veuillez renseigner le nom de votre animal."
                            return@Button
                        }
                        if (hasPet && dogName.isNotBlank() && dogBreed == DogBreed.NON_REPERTORIE && customBreedName.isBlank()) {
                            errorMessage = "Veuillez préciser le nom de la race personnalisée."
                            return@Button
                        }

                        val effectiveHasPet = hasPet && (!isProAccount || dogName.isNotBlank())
                        val allProfileDogs = if (effectiveHasPet) {
                            val primaryDog = DogProfile(
                                name = dogName.trim(),
                                breed = dogBreed,
                                customBreedName = if (dogBreed == DogBreed.NON_REPERTORIE) customBreedName.trim() else "",
                                ageYears = dogAgeYears.toIntOrNull() ?: 2,
                                ageMonths = dogAgeMonths.toIntOrNull() ?: 0,
                                gender = dogGender,
                                size = dogSize,
                                energy = dogEnergy,
                                playStyle = dogPlayStyle,
                                goodWithKids = goodWithKids,
                                temperament = selectedTemperaments.toList(),
                                favoriteWalkType = favoriteWalkSpot.trim().ifBlank { locality.ifBlank { "Parc à proximité" } },
                                photoUris = dogPhotosList
                            )
                            listOf(primaryDog) + additionalDogs
                        } else {
                            emptyList()
                        }

                        val account = currentData.copy(
                            email = inputEmail.trim(),
                            phoneNumber = phoneNumber.trim(),
                            authProvider = authenticatedProvider,
                            lastName = lastName.trim(),
                            firstName = firstName.trim(),
                            gender = selectedGender,
                            datingIntent = selectedIntent,
                            lookingForGender = selectedLookingFor,
                            hasPet = effectiveHasPet,
                            petPartnerPreference = selectedPetPreference,
                            locality = locality.trim(),
                            latitude = userLat,
                            longitude = userLon,
                            birthDate = fullBirthDate,
                            calculatedAge = calculatedAge,
                            isAdultVerified = true,
                            adultVerifiedAtMillis = System.currentTimeMillis(),
                            profession = profession.trim(),
                            bio = bio.trim(),
                            selfieDuoPhotoUri = if (effectiveHasPet) selfieDuoPhotoUri else null,
                            personPhotoUri = personPhotoUri,
                            instagram = instagram.trim(),
                            tiktok = tiktok.trim(),
                            facebook = facebook.trim(),
                            petInstagram = if (effectiveHasPet) petInstagram.trim() else "",
                            dogName = if (effectiveHasPet) dogName.trim() else "",
                            dogBreed = dogBreed,
                            customBreedName = if (effectiveHasPet && dogBreed == DogBreed.NON_REPERTORIE) customBreedName.trim() else "",
                            dogAgeYears = dogAgeYears.toIntOrNull() ?: 2,
                            dogAgeMonths = dogAgeMonths.toIntOrNull() ?: 0,
                            dogGender = dogGender,
                            dogSize = dogSize,
                            dogEnergy = dogEnergy,
                            dogPlayStyle = dogPlayStyle,
                            goodWithKids = goodWithKids,
                            dogTemperament = if (effectiveHasPet) selectedTemperaments.toList() else emptyList(),
                            favoriteWalkSpot = favoriteWalkSpot.trim().ifBlank { locality.ifBlank { "Parc à proximité" } },
                            dogPhotos = if (effectiveHasPet) dogPhotosList else emptyList(),
                            yellowRibbon = dogYellowRibbon,
                            dogs = allProfileDogs,
                            notifyOnNewNearbyProfile = notifyOnNewNearbyProfile,
                            isProAccount = isProAccount,
                            proBusinessName = proBusinessName.trim(),
                            proSiretNumber = proSiretNumber.trim(),
                            proHasAcaced = proHasAcaced,
                            proAcacedNumber = proAcacedNumber.trim(),
                            proHasRcProInsurance = proHasRcProInsurance,
                            proExperienceYears = proExperienceYears.trim(),
                            proServiceTypes = proServiceTypes.toList(),
                            proInterventionSectors = proInterventionSectors.trim().ifBlank { locality.trim() },
                            proRateSummary = proRateSummary.trim(),
                            proDescription = proDescription.trim(),
                            proHasVehicle = proHasVehicle,
                            proAcceptedDogSizes = proAcceptedDogSizes.toList(),
                            isAccountCreated = true
                        )
                        coroutineScope.launch {
                            val isSupervisor = BackgroundEmailHelper.isAuthenticatedSupervisor()
                            if (!isSupervisor) {
                                val banStatus = onCheckBanned?.invoke(account.email, account.phoneNumber)
                                if (banStatus != null && banStatus.isBanned) {
                                    GoogleAuthHelper.signOut()
                                    errorMessage = "Accès refusé : compte, adresse e-mail ou numéro de téléphone banni définitivement (${banStatus.reason})."
                                    currentStep = LoginScreenStep.AUTHENTICATION
                                    return@launch
                                }
                            }
                            Toast.makeText(
                                context,
                                if (isProAccount) "Compte Pro validé ! Bienvenue dans votre Carnet de RDV 💼" else "Informations validées ! Bienvenue sur DogDate ❤️🐾",
                                Toast.LENGTH_LONG
                            ).show()
                            onLogin(account)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isProAccount) Color(0xFF0F766E) else DogCoralPrimary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("submit_login_button")
                ) {
                    Text(
                        text = if (isProAccount) "Valider mon Compte Pro & Carnet de RDV 💼" else "Valider et Découvrir les Profils ❤️🐾",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                // Bouton secondaire pour revenir au choix d'authentification
                OutlinedButton(
                    onClick = { currentStep = LoginScreenStep.AUTHENTICATION },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Revenir au choix du compte", fontSize = 12.sp)
                }
            }
        }
    }

    // Dialog pour ajouter un chien supplémentaire
    if (isAddingDogDialogVisible) {
        var extraName by remember { mutableStateOf("") }
        var extraBreed by remember { mutableStateOf(DogBreed.BORDER_COLLIE) }
        var extraCustomBreed by remember { mutableStateOf("") }
        var extraAgeYears by remember { mutableStateOf("2") }
        var extraGender by remember { mutableStateOf("Femelle") }
        var extraSize by remember { mutableStateOf(DogSize.MOYEN) }
        var extraEnergy by remember { mutableStateOf(DogEnergy.EQUILIBRE) }

        AlertDialog(
            onDismissRequest = { isAddingDogDialogVisible = false },
            title = {
                Text("Ajouter un autre chien au profil 🐾", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = extraName,
                        onValueChange = { extraName = it },
                        label = { Text("Nom du chien *") },
                        placeholder = { Text("Ex: Bella, Toby...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Race du chien :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(DogBreed.entries) { b ->
                            FilterChip(
                                selected = extraBreed == b,
                                onClick = { extraBreed = b },
                                label = { Text("${b.emoji} ${b.displayName}", fontSize = 10.sp) }
                            )
                        }
                    }

                    if (extraBreed == DogBreed.NON_REPERTORIE) {
                        OutlinedTextField(
                            value = extraCustomBreed,
                            onValueChange = { extraCustomBreed = it },
                            label = { Text("Précisez la race *") },
                            placeholder = { Text("Ex: Whippet, Akita...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = extraAgeYears,
                            onValueChange = { extraAgeYears = it.filter { c -> c.isDigit() } },
                            label = { Text("Âge (ans)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        Row(modifier = Modifier.weight(1.4f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("Mâle", "Femelle").forEach { g ->
                                FilterChip(
                                    selected = extraGender == g,
                                    onClick = { extraGender = g },
                                    label = { Text(g, fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (extraName.isNotBlank()) {
                            val newDog = DogProfile(
                                name = extraName.trim(),
                                breed = extraBreed,
                                customBreedName = if (extraBreed == DogBreed.NON_REPERTORIE) extraCustomBreed.trim() else "",
                                ageYears = extraAgeYears.toIntOrNull() ?: 2,
                                gender = extraGender,
                                size = extraSize,
                                energy = extraEnergy
                            )
                            additionalDogs = additionalDogs + newDog
                            isAddingDogDialogVisible = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary)
                ) {
                    Text("Ajouter ce chien")
                }
            },
            dismissButton = {
                TextButton(onClick = { isAddingDogDialogVisible = false }) {
                    Text("Annuler")
                }
            }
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
                "DUO" -> selfieDuoPhotoUri
                "PERSON" -> personPhotoUri
                else -> dogPhotosList.lastOrNull()
            },
            isDogMode = target == "DOG",
            isDuoMode = target == "DUO",
            onDismiss = { activeAvatarTarget = null },
            onConfirm = { encoded ->
                when (target) {
                    "DUO" -> selfieDuoPhotoUri = encoded
                    "PERSON" -> personPhotoUri = encoded
                    "DOG" -> dogPhotosList = dogPhotosList + encoded
                }
                activeAvatarTarget = null
            }
        )
    }
    }
}

@Composable
private fun GitHubLogoBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            val w = size.width
            val h = size.height
            val silhouette = Path().apply {
                // Silhouette stylisée du badge GitHub (tête avec oreilles + épaules)
                moveTo(w * 0.50f, h * 0.12f)
                cubicTo(w * 0.36f, h * 0.12f, w * 0.25f, h * 0.17f, w * 0.23f, h * 0.24f)
                lineTo(w * 0.16f, h * 0.12f)
                lineTo(w * 0.12f, h * 0.30f)
                cubicTo(w * 0.08f, h * 0.38f, w * 0.08f, h * 0.52f, w * 0.16f, h * 0.62f)
                cubicTo(w * 0.21f, h * 0.68f, w * 0.29f, h * 0.72f, w * 0.37f, h * 0.74f)
                lineTo(w * 0.37f, h * 0.94f)
                lineTo(w * 0.63f, h * 0.94f)
                lineTo(w * 0.63f, h * 0.74f)
                cubicTo(w * 0.71f, h * 0.72f, w * 0.79f, h * 0.68f, w * 0.84f, h * 0.62f)
                cubicTo(w * 0.92f, h * 0.52f, w * 0.92f, h * 0.38f, w * 0.88f, h * 0.30f)
                lineTo(w * 0.84f, h * 0.12f)
                lineTo(w * 0.77f, h * 0.24f)
                cubicTo(w * 0.75f, h * 0.17f, w * 0.64f, h * 0.12f, w * 0.50f, h * 0.12f)
                close()
            }
            drawPath(path = silhouette, color = Color(0xFF24292E))
        }
    }
}

