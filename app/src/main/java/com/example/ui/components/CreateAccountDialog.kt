package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DogDatingData
import com.example.model.*
import com.example.ui.DogDatingViewModel
import com.example.ui.UserProfileData
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateAccountDialog(
    initialData: UserProfileData,
    onDismiss: () -> Unit,
    onAccountCreated: (UserProfileData) -> Unit
) {
    var lastName by remember { mutableStateOf(initialData.lastName) }
    var firstName by remember { mutableStateOf(initialData.firstName) }
    var selectedGender by remember { mutableStateOf(initialData.gender) }
    var selectedIntent by remember { mutableStateOf(initialData.datingIntent) }
    var selectedLookingFor by remember { mutableStateOf(initialData.lookingForGender) }
    var hasPet by remember { mutableStateOf(initialData.hasPet) }
    var selectedPetPreference by remember { mutableStateOf(initialData.petPartnerPreference) }
    var locality by remember { mutableStateOf(initialData.locality) }
    var userLat by remember { mutableStateOf(initialData.latitude) }
    var userLon by remember { mutableStateOf(initialData.longitude) }
    var instagram by remember { mutableStateOf(initialData.instagram) }
    var tiktok by remember { mutableStateOf(initialData.tiktok) }
    var facebook by remember { mutableStateOf(initialData.facebook) }
    var petInstagram by remember { mutableStateOf(initialData.petInstagram) }
    var notifyOnNewNearbyProfile by remember { mutableStateOf(initialData.notifyOnNewNearbyProfile) }
    var isProAccount by remember { mutableStateOf(initialData.isProAccount) }
    var proBusinessName by remember { mutableStateOf(initialData.proBusinessName) }
    var proSiretNumber by remember { mutableStateOf(initialData.proSiretNumber) }
    var proHasAcaced by remember { mutableStateOf(initialData.proHasAcaced) }
    var proAcacedNumber by remember { mutableStateOf(initialData.proAcacedNumber) }
    var proHasRcProInsurance by remember { mutableStateOf(initialData.proHasRcProInsurance) }
    var proExperienceYears by remember { mutableStateOf(initialData.proExperienceYears) }
    var proServiceTypes by remember {
        mutableStateOf(
            if (initialData.proServiceTypes.isNotEmpty()) initialData.proServiceTypes.toSet()
            else setOf(PetSittingServiceType.PROMENADE_PRO)
        )
    }
    var proAcceptedDogSizes by remember {
        mutableStateOf(
            if (initialData.proAcceptedDogSizes.isNotEmpty()) initialData.proAcceptedDogSizes.toSet()
            else setOf("Petit", "Moyen", "Grand")
        )
    }
    var proInterventionSectors by remember {
        mutableStateOf(initialData.proInterventionSectors.ifBlank { initialData.locality })
    }
    var proRateSummary by remember { mutableStateOf(initialData.proRateSummary) }
    var proDescription by remember { mutableStateOf(initialData.proDescription) }
    var proHasVehicle by remember { mutableStateOf(initialData.proHasVehicle) }
    var selectedWalkTimeSlots by remember { mutableStateOf(initialData.walkTimeSlots.toSet()) }
    var openForDiscoveryWalk by remember { mutableStateOf(initialData.openForDiscoveryWalk) }
    var prompt1Question by remember {
        mutableStateOf(initialData.prompts.getOrNull(0)?.question ?: DogDatingData.PROFILE_PROMPT_TEMPLATES[0])
    }
    var prompt1Answer by remember { mutableStateOf(initialData.prompts.getOrNull(0)?.answer ?: "") }
    var prompt2Question by remember {
        mutableStateOf(initialData.prompts.getOrNull(1)?.question ?: DogDatingData.PROFILE_PROMPT_TEMPLATES[1])
    }
    var prompt2Answer by remember { mutableStateOf(initialData.prompts.getOrNull(1)?.answer ?: "") }

    // Date of birth: Day, Month, Year input
    val birthParts = remember(initialData.birthDate) {
        if (initialData.birthDate.isNotBlank()) initialData.birthDate.split("/", "-") else emptyList()
    }
    var birthDay by remember { mutableStateOf(birthParts.getOrNull(0) ?: "") }
    var birthMonth by remember { mutableStateOf(birthParts.getOrNull(1) ?: "") }
    var birthYear by remember { mutableStateOf(birthParts.getOrNull(2) ?: "") }

    // Dynamic calculated age (strict 4-digit year)
    val fullBirthDate = if (birthDay.length in 1..2 && birthMonth.length in 1..2 && birthYear.length == 4) {
        "${birthDay.padStart(2, '0')}/${birthMonth.padStart(2, '0')}/$birthYear"
    } else ""
    val calculatedAge = remember(fullBirthDate) {
        if (fullBirthDate.isNotBlank()) DogDatingViewModel.calculateAge(fullBirthDate) else 0
    }
    var isAdultConfirmed by remember {
        mutableStateOf(initialData.isAccountCreated && initialData.calculatedAge >= 18 && initialData.isAdultVerified)
    }

    // Dog info
    var dogName by remember { mutableStateOf(initialData.dogName) }
    var dogBreed by remember { mutableStateOf(initialData.dogBreed) }
    var customBreedName by remember { mutableStateOf(initialData.customBreedName ?: "") }
    var dogAgeYears by remember { mutableStateOf(initialData.dogAgeYears.toString()) }
    var dogSize by remember { mutableStateOf(initialData.dogSize) }
    var dogEnergy by remember { mutableStateOf(initialData.dogEnergy) }
    var dogPlayStyle by remember { mutableStateOf(initialData.dogPlayStyle) }
    var goodWithKids by remember { mutableStateOf(initialData.goodWithKids) }
    var selectedTemperaments by remember { mutableStateOf(initialData.dogTemperament.toSet()) }
    var dogPhotos by remember { mutableStateOf(initialData.dogPhotos) }

    // Multi-dogs support
    var additionalDogs by remember {
        mutableStateOf(if (initialData.dogs.size > 1) initialData.dogs.drop(1) else emptyList())
    }
    var showAddDogDialog by remember { mutableStateOf(false) }

    // 3 Photo categories: Selfie duo, Person alone, Dogs
    var selfieDuoPhotoUri by remember { mutableStateOf(initialData.selfieDuoPhotoUri ?: "") }
    var personPhotoUri by remember { mutableStateOf(initialData.personPhotoUri ?: "") }
    var activeAvatarTarget by remember { mutableStateOf<String?>(null) }

    val context = androidx.compose.ui.platform.LocalContext.current

    // Launchers for Selfie Duo
    val selfieCameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview()
    ) { bitmap: android.graphics.Bitmap? ->
        if (bitmap != null) {
            val savedUri = com.example.utils.ImageStorageHelper.saveBitmapToInternalStorage(context, bitmap, prefix = "selfie_duo_acc")
            if (savedUri != null) selfieDuoPhotoUri = savedUri
        }
    }
    val selfieGalleryLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            val savedUri = com.example.utils.ImageStorageHelper.copyUriToInternalStorage(context, uri, prefix = "selfie_duo_acc")
            if (savedUri != null) selfieDuoPhotoUri = savedUri
        }
    }

    // Launchers for Person Alone
    val personCameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview()
    ) { bitmap: android.graphics.Bitmap? ->
        if (bitmap != null) {
            val savedUri = com.example.utils.ImageStorageHelper.saveBitmapToInternalStorage(context, bitmap, prefix = "person_acc")
            if (savedUri != null) personPhotoUri = savedUri
        }
    }
    val personGalleryLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            val savedUri = com.example.utils.ImageStorageHelper.copyUriToInternalStorage(context, uri, prefix = "person_acc")
            if (savedUri != null) personPhotoUri = savedUri
        }
    }

    // Camera launcher for Dog photos
    val cameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview()
    ) { bitmap: android.graphics.Bitmap? ->
        if (bitmap != null) {
            val savedUri = com.example.utils.ImageStorageHelper.saveBitmapToInternalStorage(context, bitmap, prefix = "dog_acc_cam")
            if (savedUri != null) {
                dogPhotos = dogPhotos + savedUri
            }
        }
    }

    // Gallery launcher for Dog photos
    val galleryLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris: List<android.net.Uri> ->
        uris.forEach { uri ->
            val savedUri = com.example.utils.ImageStorageHelper.copyUriToInternalStorage(context, uri, prefix = "dog_acc_gal")
            if (savedUri != null && !dogPhotos.contains(savedUri)) {
                dogPhotos = dogPhotos + savedUri
            }
        }
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.94f)
                .clip(RoundedCornerShape(26.dp))
                .testTag("create_account_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(DogCoralLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🐾", fontSize = 22.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Créer mon Compte",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "DogDate Rencontres & Balades",
                                fontSize = 12.sp,
                                color = DogCoralDark
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_create_account_button")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Scrollable Form
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PassRed.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = PassRed)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = errorMessage ?: "",
                                    color = PassRed,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // ==========================================
                    // SECTION 1: IDENTITÉ DU MAÎTRE
                    // ==========================================
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("👤", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Identité du Maître",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Nom de famille
                        OutlinedTextField(
                            value = lastName,
                            onValueChange = { lastName = it },
                            label = { Text("Nom de famille") },
                            placeholder = { Text("Ex: Dubois") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_lastname_input"),
                            supportingText = {
                                Text(
                                    text = "🔒 Restreint à votre compte. Ne sera pas affiché lors des recherches.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )

                        // Prénom (seul affiché lors de la recherche)
                        OutlinedTextField(
                            value = firstName,
                            onValueChange = { firstName = it },
                            label = { Text("Prénom *") },
                            placeholder = { Text("Ex: Lucas") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_firstname_input"),
                            supportingText = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = DogTealSecondary, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Juste le prénom sera visible sur votre profil de recherche.",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DogTealDark
                                    )
                                }
                            }
                        )

                        // Date de naissance & calcul de l'âge
                        Column {
                            Text(
                                text = "Date de naissance :",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = birthDay,
                                    onValueChange = { if (it.length <= 2) birthDay = it.filter { c -> c.isDigit() } },
                                    label = { Text("Jour") },
                                    placeholder = { Text("14") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("account_birthday_input")
                                )
                                OutlinedTextField(
                                    value = birthMonth,
                                    onValueChange = { if (it.length <= 2) birthMonth = it.filter { c -> c.isDigit() } },
                                    label = { Text("Mois") },
                                    placeholder = { Text("05") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("account_birthmonth_input")
                                )
                                OutlinedTextField(
                                    value = birthYear,
                                    onValueChange = { if (it.length <= 4) birthYear = it.filter { c -> c.isDigit() } },
                                    label = { Text("Année") },
                                    placeholder = { Text("1998") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1.3f).testTag("account_birthyear_input")
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Age preview pill
                            val isDateInvalid = birthYear.length == 4 && birthDay.isNotBlank() && birthMonth.isNotBlank() && calculatedAge == 0
                            val isMinor = birthYear.length == 4 && calculatedAge in 1..17
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    isDateInvalid || isMinor -> PassRed.copy(alpha = 0.12f)
                                    calculatedAge >= 18 -> DogAmberLight
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (isDateInvalid || isMinor) "🔞" else "🎂", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    when {
                                        isDateInvalid -> {
                                            Text(
                                                text = "Date invalide : vérifiez le jour, le mois et l'année.",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PassRed
                                            )
                                        }
                                        isMinor -> {
                                            Text(
                                                text = "Accès interdit aux mineurs ($calculatedAge ans). 18 ans minimum.",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PassRed
                                            )
                                        }
                                        calculatedAge >= 18 -> {
                                            Text(
                                                text = "Âge vérifié et affiché publiquement : ",
                                                fontSize = 12.sp,
                                                color = DogCoralDark
                                            )
                                            Text(
                                                text = "$calculatedAge ans",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DogCoralDark
                                            )
                                        }
                                        else -> {
                                            Text(
                                                text = "Veuillez renseigner votre date de naissance complète (18+ ans)",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isAdultConfirmed) DogTealContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isAdultConfirmed) DogTealSecondary.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { isAdultConfirmed = !isAdultConfirmed }
                                    .testTag("dialog_adult_confirm_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isAdultConfirmed,
                                        onCheckedChange = { isAdultConfirmed = it },
                                        modifier = Modifier.testTag("dialog_adult_confirm_checkbox")
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "🔞 Je certifie avoir au moins 18 ans *",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "DogDate est strictement réservé aux personnes majeures (18+).",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Sexe (Genre du maître)
                        Column {
                            Text(
                                text = "Votre Sexe :",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (gender in UserGender.entries) {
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

                        // Type de compte : Particulier vs Compte Pro (Pet-Sitting)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Type de compte :",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = !isProAccount,
                                    onClick = { isProAccount = false },
                                    label = { Text("🐾 Particulier", fontSize = 12.sp) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("account_type_personal_chip")
                                )
                                FilterChip(
                                    selected = isProAccount,
                                    onClick = {
                                        isProAccount = true
                                        if (dogName.isBlank() && !initialData.isAccountCreated) {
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
                                        .testTag("account_type_pro_chip")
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
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // ==========================================
                    // SECTION 2: LOCALITÉ & PRÉFÉRENCES (RENCONTRES UNIQUEMENT SI PARTICULIER)
                    // ==========================================
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!isProAccount) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("❤️", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Type de Rencontre & Préférences",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Type de rencontre recherché
                        Text("Que recherchez-vous sur DogDate ?", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (intent in DatingIntent.entries) {
                                val isSelected = selectedIntent == intent
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) Color(intent.badgeColorHex).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, Color(intent.badgeColorHex)) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedIntent = intent }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(intent.emoji, fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = intent.label,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color(intent.badgeColorHex) else MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color(intent.badgeColorHex),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Type de sexe recherché
                        Text("Type de sexe recherché :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (lookingFor in LookingForGender.entries) {
                                val isSelected = selectedLookingFor == lookingFor
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedLookingFor = lookingFor },
                                    label = { Text("${lookingFor.emoji} ${lookingFor.label.substringBefore(" ")}", fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DogTealContainer,
                                        selectedLabelColor = DogTealDark
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Situation avec les animaux (A un animal ou non)
                        Text("🐾 Votre situation avec les animaux * :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (hasPet) DogCoralLight else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = if (hasPet) androidx.compose.foundation.BorderStroke(1.5.dp, DogCoralPrimary) else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { hasPet = true }
                                    .testTag("dialog_has_pet_yes")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("🐾", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "J'ai un animal",
                                        fontSize = 12.sp,
                                        fontWeight = if (hasPet) FontWeight.Bold else FontWeight.Medium,
                                        color = if (hasPet) DogCoralDark else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (!hasPet) DogTealContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = if (!hasPet) androidx.compose.foundation.BorderStroke(1.5.dp, DogTealSecondary) else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { hasPet = false }
                                    .testTag("dialog_has_pet_no")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("💚", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Pas d'animal",
                                        fontSize = 12.sp,
                                        fontWeight = if (!hasPet) FontWeight.Bold else FontWeight.Medium,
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

                        Spacer(modifier = Modifier.height(4.dp))

                        // Qui souhaitez-vous rencontrer ?
                        Text("💛 Qui souhaitez-vous rencontrer ? * :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (pref in PetPartnerPreference.entries) {
                                val isSelected = selectedPetPreference == pref
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) DogTealContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, DogTealSecondary) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedPetPreference = pref }
                                        .testTag("dialog_pet_pref_${pref.name}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(pref.emoji, fontSize = 18.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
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
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = DogTealDark,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        } // Fin if (!isProAccount) préférences de rencontre

                        // Localité / Quartier de balade (toujours affiché, y compris pour Compte Pro)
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

                        if (!isProAccount) {
                        Spacer(modifier = Modifier.height(6.dp))

                        // Compatibilité d'horaires de vie
                        Text("⏰ Vos créneaux habituels de balade :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WalkTimeSlot.entries.forEach { slot ->
                                val isSlotSelected = slot in selectedWalkTimeSlots
                                FilterChip(
                                    selected = isSlotSelected,
                                    onClick = {
                                        selectedWalkTimeSlots = if (isSlotSelected) {
                                            selectedWalkTimeSlots - slot
                                        } else {
                                            selectedWalkTimeSlots + slot
                                        }
                                    },
                                    label = { Text("${slot.emoji} ${slot.shortLabel}", fontSize = 11.sp) },
                                    modifier = Modifier.testTag("dialog_walk_slot_${slot.name}")
                                )
                            }
                        }

                        // Co-balade Découverte (si propriétaire d'animal)
                        if (hasPet) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFE8F5E9),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "💚 Co-balades « Découverte »",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = Color(0xFF1B5E20)
                                        )
                                        Text(
                                            text = "Accepter qu'un passionné sans chien vous accompagne en balade.",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = openForDiscoveryWalk,
                                        onCheckedChange = { openForDiscoveryWalk = it },
                                        modifier = Modifier.testTag("dialog_open_discovery_walk_switch")
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Phrases brise-glace
                        Text("💬 2 Phrases brise-glace sur votre carte :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = prompt1Answer,
                            onValueChange = { prompt1Answer = it },
                            label = { Text(prompt1Question, fontSize = 11.sp) },
                            placeholder = { Text("Ex: Il rapporte toutes les pommes de pin...") },
                            singleLine = false,
                            maxLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("dialog_prompt_1_input")
                        )
                        OutlinedTextField(
                            value = prompt2Answer,
                            onValueChange = { prompt2Answer = it },
                            label = { Text(prompt2Question, fontSize = 11.sp) },
                            placeholder = { Text("Ex: Un grand tour au parc puis café en terrasse !") },
                            singleLine = false,
                            maxLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("dialog_prompt_2_input")
                        )
                        } // Fin if (!isProAccount) créneaux & brise-glace
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // ==========================================
                    // SECTION 3: COMPAGNON CANIN (OU SANS ANIMAL / PRO)
                    // ==========================================
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!hasPet) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isProAccount) Color(0xFF0F766E).copy(alpha = 0.08f) else DogTealContainer.copy(alpha = 0.55f),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isProAccount) Color(0xFF0F766E).copy(alpha = 0.45f) else DogTealSecondary.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(if (isProAccount) "💼" else "💚", fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isProAccount) "Fiche animal personnelle (facultative en Compte Pro)" else "Profil Sans Animal (Passionné d'animaux)",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isProAccount) Color(0xFF0F766E) else DogTealDark
                                        )
                                    }
                                    Text(
                                        text = if (isProAccount) {
                                            "En compte Pro Pet-Sitter, vous n'avez pas besoin de fiche chien personnelle pour accéder à votre Carnet de RDV et publier vos offres."
                                        } else {
                                            "Aucune fiche animal requise. Votre profil sera mis en avant auprès des membres compatibles selon votre choix ci-dessus."
                                        },
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    TextButton(
                                        onClick = { hasPet = true },
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text("🐾 J'ai aussi un chien personnel → Ajouter sa fiche", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DogTealDark)
                                    }
                                }
                            }
                        } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🐕", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Votre Chien",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = dogName,
                                onValueChange = { dogName = it },
                                label = { Text("Nom du chien *") },
                                placeholder = { Text("Ex: Simba") },
                                singleLine = true,
                                modifier = Modifier.weight(1.3f).testTag("account_dogname_input")
                            )

                            OutlinedTextField(
                                value = dogAgeYears,
                                onValueChange = { dogAgeYears = it.filter { c -> c.isDigit() } },
                                label = { Text("Âge (ans)") },
                                placeholder = { Text("2") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(0.7f).testTag("account_dogage_input")
                            )
                        }

                        // Dog Breed
                        Text("Race du chien :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(DogBreed.entries) { breed ->
                                FilterChip(
                                    selected = dogBreed == breed,
                                    onClick = { dogBreed = breed },
                                    label = { Text("${breed.emoji} ${breed.displayName}", fontSize = 11.sp) }
                                )
                            }
                        }

                        if (dogBreed == DogBreed.NON_REPERTORIE) {
                            OutlinedTextField(
                                value = customBreedName,
                                onValueChange = { customBreedName = it },
                                label = { Text("Nom de la race personnalisée *") },
                                placeholder = { Text("Ex: Labradoodle, Berger Australien croisé...") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_breed_input")
                            )
                        }

                        // Gabarit
                        Text("Gabarit du chien :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (size in DogSize.entries) {
                                FilterChip(
                                    selected = dogSize == size,
                                    onClick = { dogSize = size },
                                    label = { Text("${size.label} (${size.weightInfo})", fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Niveau d'énergie
                        Text("Niveau d'énergie :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (energy in DogEnergy.entries) {
                                FilterChip(
                                    selected = dogEnergy == energy,
                                    onClick = { dogEnergy = energy },
                                    label = { Text("${energy.emoji} ${energy.label}", fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Style de jeu du toutou (Évite les mauvaises surprises en balade)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🎮 Style de jeu du chien :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Text(
                                text = "Évite les mauvaises surprises lors des rencontres où un chien très vif effraie un chien réservé.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (style in DogPlayStyle.entries) {
                                    val isSelected = dogPlayStyle == style
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) Color(style.badgeColorHex).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, Color(style.badgeColorHex)) else null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { dogPlayStyle = style }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(style.emoji, fontSize = 18.sp)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = style.label,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) Color(style.badgeColorHex) else MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = style.description,
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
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

                        // Compatibilité enfants
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (goodWithKids) DogTealContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { goodWithKids = !goodWithKids }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Text("👶", fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Compatible avec les enfants",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (goodWithKids) "Chien joueur et doux avec les plus jeunes" else "Non recommandé avec de jeunes enfants",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = goodWithKids,
                                    onCheckedChange = { goodWithKids = it }
                                )
                            }
                        }

                        // Tempérament du chien
                        Text("Tempérament(s) du chien :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(DogDatingData.COMMON_TEMPERAMENTS) { temp ->
                                val isSelected = selectedTemperaments.contains(temp)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedTemperaments = if (isSelected) {
                                            selectedTemperaments - temp
                                        } else {
                                            selectedTemperaments + temp
                                        }
                                    },
                                    label = { Text(temp, fontSize = 11.sp) }
                                )
                            }
                        }

                        // ==========================================
                        // CHIENS ADDITIONNELS (MULTI-CHIENS)
                        // ==========================================
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Autres chiens du foyer 🐾", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Avez-vous plusieurs chiens ?", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedButton(
                                onClick = { showAddDogDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ajouter un chien", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (additionalDogs.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                additionalDogs.forEachIndexed { index, dog ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = DogTealContainer.copy(alpha = 0.4f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("🐶", fontSize = 20.sp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(dog.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text("${dog.displayBreed} • ${dog.ageYears} ans • ${dog.size.label}", fontSize = 11.sp, color = DogTealDark)
                                                }
                                            }
                                            IconButton(
                                                onClick = {
                                                    additionalDogs = additionalDogs.toMutableList().apply { removeAt(index) }
                                                },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Supprimer ce chien", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        } // Fin else (hasPet) Section 3 chien

                        // ==========================================
                        // LES 3 CATÉGORIES DE PHOTOS
                        // ==========================================
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text(
                            text = "📸 Photos ou Avatar Emoji (sans photo possible)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DogCoralDark
                        )
                        Text(
                            text = "Vous ne souhaitez pas mettre de photo ? Choisissez un emoji ou créez un avatar à la place.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (hasPet) {
                        // 1. Selfie Duo (Photo Principale de la carte)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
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
                                            fontSize = 12.sp,
                                            color = DogCoralDark
                                        )
                                        Text(
                                            "Cette photo apparaît en premier sur votre carte de rencontre !",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (selfieDuoPhotoUri.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .size(90.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    ) {
                                        AvatarOrPhotoImage(
                                            model = selfieDuoPhotoUri,
                                            contentDescription = "Selfie Duo ou Avatar",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        IconButton(
                                            onClick = { selfieDuoPhotoUri = "" },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(22.dp)
                                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                        ) {
                                            Icon(imageVector = Icons.Default.Close, contentDescription = "Supprimer", tint = Color.White, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { selfieCameraLauncher.launch(null) },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .widthIn(min = 100.dp)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Caméra 📸", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            selfieGalleryLauncher.launch(
                                                androidx.activity.result.PickVisualMediaRequest(
                                                    androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                                                )
                                            )
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .widthIn(min = 100.dp)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Galerie 🖼️", fontSize = 11.sp)
                                    }
                                    FilledTonalButton(
                                        onClick = { activeAvatarTarget = "DUO" },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("create_account_duo_avatar_btn")
                                    ) {
                                        Text("🎨 Choisir un Emoji ou créer un Avatar", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        } // Fin if (hasPet) Selfie Duo

                        // 2. Photo de la Personne Seule
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("👤", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            if (hasPet) "2. Photo de Vous Seul(e)" else "🌟 Photo Principale de Profil (Vous)",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            if (hasPet) "Pour que les maîtres puissent mieux vous identifier lors des balades" else "Cette photo apparaît sur votre carte de rencontre",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (personPhotoUri.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .size(90.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    ) {
                                        AvatarOrPhotoImage(
                                            model = personPhotoUri,
                                            contentDescription = "Photo ou Avatar Maître",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        IconButton(
                                            onClick = { personPhotoUri = "" },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(22.dp)
                                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                        ) {
                                            Icon(imageVector = Icons.Default.Close, contentDescription = "Supprimer", tint = Color.White, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { personCameraLauncher.launch(null) },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .widthIn(min = 100.dp)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Caméra 📸", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            personGalleryLauncher.launch(
                                                androidx.activity.result.PickVisualMediaRequest(
                                                    androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                                                )
                                            )
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .widthIn(min = 100.dp)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Galerie 🖼️", fontSize = 11.sp)
                                    }
                                    FilledTonalButton(
                                        onClick = { activeAvatarTarget = "PERSON" },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("create_account_person_avatar_btn")
                                    ) {
                                        Text("🎨 Choisir un Emoji ou créer un Avatar", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        if (hasPet) {
                        // 3. Photos du / des Toutous Seuls
                        Surface(
                            shape = RoundedCornerShape(12.dp),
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
                                            fontSize = 12.sp,
                                            color = DogTealDark
                                        )
                                        Text(
                                            "Ajoutez de belles photos de vos chiens en gros plan ou en action",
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
                                    OutlinedButton(
                                        onClick = { cameraLauncher.launch(null) },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .widthIn(min = 100.dp)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Caméra 📸", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            galleryLauncher.launch(
                                                androidx.activity.result.PickVisualMediaRequest(
                                                    androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                                                )
                                            )
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .widthIn(min = 100.dp)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Galerie 🖼️", fontSize = 11.sp)
                                    }
                                    FilledTonalButton(
                                        onClick = { activeAvatarTarget = "DOG" },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("create_account_dog_avatar_btn")
                                    ) {
                                        Text("🎨 Ajouter un Emoji ou Avatar Chien", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                if (dogPhotos.isNotEmpty()) {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(dogPhotos) { uri ->
                                            Box(
                                                modifier = Modifier
                                                    .size(70.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                            ) {
                                                AvatarOrPhotoImage(
                                                    model = uri,
                                                    contentDescription = "Photo ou Avatar toutou",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                IconButton(
                                                    onClick = { dogPhotos = dogPhotos - uri },
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .size(20.dp)
                                                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                                ) {
                                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Supprimer", tint = Color.White, modifier = Modifier.size(12.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        } // Fin if (hasPet) photos chien
                    } // Fin Column Section 3

                    // ==========================================
                    // APERÇU DE LA CARTE EN RECHERCHE
                    // Prénom, Âge, Secteur/Quartier, Nom toutou, Âge toutou, Race toutou
                    // ==========================================
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isProAccount) "💼 APERÇU FICHE PRO PET-SITTER :" else "👀 APERÇU EN RECHERCHE :",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isProAccount) Color(0xFF0F766E) else DogCoralPrimary
                            )

                            if (isProAccount) {
                                Text(
                                    text = proBusinessName.ifBlank { "${firstName.ifBlank { "Votre Enseigne" }} Pet-Sitting" },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F766E)
                                )
                                Text(
                                    text = "📍 ${proInterventionSectors.ifBlank { locality.ifBlank { "France" } }} • ${proRateSummary.ifBlank { "Tarifs sur devis" }}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = buildList {
                                        if (proHasAcaced) add("🎓 ACACED")
                                        if (proHasRcProInsurance) add("🛡️ RC Pro")
                                        if (proHasVehicle) add("🚗 Véhiculé")
                                        if (proExperienceYears.isNotBlank()) add("⭐ $proExperienceYears")
                                    }.joinToString(" • ").ifBlank { "Compte Professionnel Pet-Sitting (Sans swipe rencontre)" },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DogTealDark
                                )
                            } else {
                            // 1. Prénom, Âge
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${firstName.ifBlank { "Prénom" }}, ${if (calculatedAge > 0) "$calculatedAge ans" else "âge"}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(selectedGender.emoji, fontSize = 14.sp)
                            }

                            // 2. Secteur / Quartier
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("📍", fontSize = 11.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Secteur : ${locality.ifBlank { "Non renseigné" }}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }

                            // 3. Situation animaux / Nom toutou + préférence
                            val displayBreed = if (dogBreed == DogBreed.NON_REPERTORIE && customBreedName.isNotBlank()) customBreedName else dogBreed.displayName
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (hasPet) "🐕" else "💚", fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (hasPet) {
                                            "${dogName.ifBlank { "Nom toutou" }}, $dogAgeYears ans, $displayBreed ${dogBreed.emoji}"
                                        } else {
                                            "Sans animal • Adore les animaux"
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Text(
                                text = "${selectedPetPreference.emoji} Recherche : ${selectedPetPreference.shortLabel}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DogTealDark
                            )
                            }
                        }
                    }
                }

                // Réseaux Sociaux (Optionnel)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth().testTag("dialog_social_networks_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🌐", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Réseaux Sociaux & Petfluencer", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Partagez vos profils publics pour faciliter le contact", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                            modifier = Modifier.fillMaxWidth().testTag("dialog_input_instagram")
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
                            modifier = Modifier.fillMaxWidth().testTag("dialog_input_pet_instagram")
                        )

                        // TikTok
                        OutlinedTextField(
                            value = tiktok,
                            onValueChange = { tiktok = it.trim() },
                            label = { Text("TikTok") },
                            placeholder = { Text("ex. @toutou_duo_fr") },
                            leadingIcon = { Text("🎵", fontSize = 16.sp, modifier = Modifier.padding(start = 12.dp)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("dialog_input_tiktok")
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
                            modifier = Modifier.fillMaxWidth().testTag("dialog_input_facebook")
                        )
                    }
                }

                // Préférence de Notification de Proximité
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth().testTag("dialog_notify_nearby_card")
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
                                    text = "Recevoir une notification dès qu'un nouveau maître s'inscrit près de chez vous.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = notifyOnNewNearbyProfile,
                            onCheckedChange = { notifyOnNewNearbyProfile = it },
                            modifier = Modifier.testTag("dialog_switch_notify_nearby")
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Footer Submit Button
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PassRed.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth().testTag("dialog_bottom_error_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = PassRed, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = errorMessage ?: "",
                                    color = PassRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            errorMessage = null
                            if (firstName.isBlank()) {
                                errorMessage = "Veuillez renseigner votre prénom."
                                return@Button
                            }
                            if (fullBirthDate.isBlank()) {
                                errorMessage = "Veuillez renseigner votre date de naissance complète (JJ/MM/AAAA)."
                                return@Button
                            }
                            if (calculatedAge == 0) {
                                errorMessage = "Date de naissance invalide. Vérifiez le jour, le mois et l'année."
                                return@Button
                            }
                            if (calculatedAge < 18) {
                                errorMessage = "Accès interdit aux mineurs : vous devez avoir au moins 18 ans pour utiliser DogDate."
                                return@Button
                            }
                            if (!isAdultConfirmed) {
                                errorMessage = "Veuillez cocher la case certifiant que vous avez au moins 18 ans."
                                return@Button
                            }
                            if (locality.isBlank()) {
                                errorMessage = "Veuillez renseigner votre localité."
                                return@Button
                            }
                            if (isProAccount && proBusinessName.isBlank()) {
                                errorMessage = "Veuillez renseigner votre nom commercial / enseigne Pet-Sitting."
                                return@Button
                            }
                            if (!isProAccount && hasPet && dogName.isBlank()) {
                                errorMessage = "Veuillez renseigner le nom de votre chien."
                                return@Button
                            }
                            if (hasPet && dogName.isNotBlank() && dogBreed == DogBreed.NON_REPERTORIE && customBreedName.isBlank()) {
                                errorMessage = "Veuillez renseigner le nom de la race personnalisée."
                                return@Button
                            }

                            val effectiveHasPet = hasPet && (!isProAccount || dogName.isNotBlank())
                            val primaryDog = if (effectiveHasPet) {
                                DogProfile(
                                    name = dogName.trim(),
                                    breed = dogBreed,
                                    customBreedName = customBreedName.trim(),
                                    ageYears = dogAgeYears.toIntOrNull() ?: 2,
                                    size = dogSize,
                                    energy = dogEnergy,
                                    playStyle = dogPlayStyle,
                                    goodWithKids = goodWithKids,
                                    temperament = selectedTemperaments.toList(),
                                    photoUris = dogPhotos
                                )
                            } else {
                                DogProfile(
                                    name = "",
                                    breed = DogBreed.NON_REPERTORIE,
                                    ageYears = 0,
                                    size = DogSize.MOYEN,
                                    energy = DogEnergy.EQUILIBRE
                                )
                            }
                            val allDogsList = if (effectiveHasPet) listOf(primaryDog) + additionalDogs else emptyList()

                            val newAccount = initialData.copy(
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
                                adultVerifiedAtMillis = if (initialData.adultVerifiedAtMillis > 0L) initialData.adultVerifiedAtMillis else System.currentTimeMillis(),
                                instagram = instagram.trim(),
                                tiktok = tiktok.trim(),
                                facebook = facebook.trim(),
                                petInstagram = if (effectiveHasPet) petInstagram.trim() else "",
                                dogName = if (effectiveHasPet) primaryDog.name else "",
                                dogBreed = primaryDog.breed,
                                customBreedName = if (effectiveHasPet) primaryDog.customBreedName else "",
                                dogAgeYears = if (effectiveHasPet) primaryDog.ageYears else 0,
                                dogSize = primaryDog.size,
                                dogEnergy = primaryDog.energy,
                                dogPlayStyle = dogPlayStyle,
                                goodWithKids = primaryDog.goodWithKids,
                                dogTemperament = if (effectiveHasPet) primaryDog.temperament else emptyList(),
                                dogPhotos = if (effectiveHasPet) dogPhotos else emptyList(),
                                selfieDuoPhotoUri = if (effectiveHasPet) selfieDuoPhotoUri else "",
                                personPhotoUri = personPhotoUri,
                                dogs = allDogsList,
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
                                walkTimeSlots = selectedWalkTimeSlots.toList().ifEmpty { listOf(WalkTimeSlot.WEEKEND) },
                                openForDiscoveryWalk = openForDiscoveryWalk,
                                prompts = buildList {
                                    if (prompt1Answer.isNotBlank()) add(ProfilePromptAnswer(prompt1Question, prompt1Answer.trim()))
                                    if (prompt2Answer.isNotBlank()) add(ProfilePromptAnswer(prompt2Question, prompt2Answer.trim()))
                                },
                                isAccountCreated = true
                            )
                            onAccountCreated(newAccount)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isProAccount) Color(0xFF0F766E) else DogCoralPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_create_account_button")
                    ) {
                        Text(
                            text = if (isProAccount) "Valider mon Compte Pro & Carnet RDV 💼" else "Enregistrer et Valider mon Compte 🐾",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // Modal d'ajout d'un chien additionnel
        if (showAddDogDialog) {
            AddAdditionalDogModal(
                onDismiss = { showAddDogDialog = false },
                onAddDog = { newDog ->
                    additionalDogs = additionalDogs + newDog
                    showAddDogDialog = false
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
                    else -> dogPhotos.lastOrNull()
                },
                isDogMode = target == "DOG",
                isDuoMode = target == "DUO",
                onDismiss = { activeAvatarTarget = null },
                onConfirm = { encoded ->
                    when (target) {
                        "DUO" -> selfieDuoPhotoUri = encoded
                        "PERSON" -> personPhotoUri = encoded
                        "DOG" -> dogPhotos = dogPhotos + encoded
                    }
                    activeAvatarTarget = null
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAdditionalDogModal(
    onDismiss: () -> Unit,
    onAddDog: (DogProfile) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf(DogBreed.GOLDEN_RETRIEVER) }
    var customBreed by remember { mutableStateOf("") }
    var ageStr by remember { mutableStateOf("2") }
    var size by remember { mutableStateOf(DogSize.MOYEN) }
    var energy by remember { mutableStateOf(DogEnergy.EQUILIBRE) }
    var playStyle by remember { mutableStateOf(DogPlayStyle.SPRINTER) }
    var goodWithKids by remember { mutableStateOf(true) }
    var selectedTemps by remember { mutableStateOf(setOf("Joueur", "Sociable")) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajouter un autre chien 🐶", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom du toutou *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ageStr,
                    onValueChange = { ageStr = it.filter { c -> c.isDigit() } },
                    label = { Text("Âge (ans)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Race :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(DogBreed.entries) { b ->
                        FilterChip(
                            selected = breed == b,
                            onClick = { breed = b },
                            label = { Text("${b.emoji} ${b.displayName}", fontSize = 10.sp) }
                        )
                    }
                }
                if (breed == DogBreed.NON_REPERTORIE) {
                    OutlinedTextField(
                        value = customBreed,
                        onValueChange = { customBreed = it },
                        label = { Text("Nom de la race personnalisée *") },
                        placeholder = { Text("Ex: Croisé Epagneul...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text("Gabarit :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DogSize.entries.forEach { s ->
                        FilterChip(
                            selected = size == s,
                            onClick = { size = s },
                            label = { Text(s.label, fontSize = 10.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text("Énergie :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DogEnergy.entries.forEach { e ->
                        FilterChip(
                            selected = energy == e,
                            onClick = { energy = e },
                            label = { Text("${e.emoji} ${e.label.substringBefore(" /")}", fontSize = 10.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text("Style de jeu :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(DogPlayStyle.entries) { ps ->
                        FilterChip(
                            selected = playStyle == ps,
                            onClick = { playStyle = ps },
                            label = { Text("${ps.emoji} ${ps.label}", fontSize = 10.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        error = "Veuillez renseigner le nom du chien"
                        return@Button
                    }
                    if (breed == DogBreed.NON_REPERTORIE && customBreed.isBlank()) {
                        error = "Veuillez préciser la race personnalisée"
                        return@Button
                    }
                    onAddDog(
                        DogProfile(
                            name = name.trim(),
                            breed = breed,
                            customBreedName = customBreed.trim(),
                            ageYears = ageStr.toIntOrNull() ?: 2,
                            size = size,
                            energy = energy,
                            playStyle = playStyle,
                            goodWithKids = goodWithKids,
                            temperament = selectedTemps.toList()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary)
            ) {
                Text("Ajouter")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
