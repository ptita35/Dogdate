package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.example.billing.SubscriptionCatalog
import com.example.model.*
import com.example.ui.UserProfileData
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

data class ProfileSurveillanceStatus(
    val userId: String,
    val isUnderSurveillance: Boolean = false,
    val reason: String = "",
    val sinceMillis: Long = 0L,
    val untilMillis: Long = 0L,
    val reportCount: Int = 0,
    val aiAuditSummary: String = "",
    val aiAuditRiskLevel: String = "",
    val aiAuditAtMillis: Long = 0L
)

class FirestoreDogDatingRepository(
    val db: FirebaseFirestore,
    val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    companion object {
        private const val TAG = "FirestoreDogDatingRepo"

        fun create(context: Context): FirestoreDogDatingRepository {
            val databaseId = context.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            return FirestoreDogDatingRepository(db)
        }

        fun canonicalConversationId(userA: String, userB: String): String {
            if (userA == "admin_official_support" || userB == "admin_official_support") {
                return "match_admin_official"
            }
            val cleanA = userA.trim()
            val cleanB = userB.trim()
            return "conv_" + listOf(cleanA, cleanB).sorted().joinToString("_")
        }
    }

    val currentUserId: String
        get() = auth.currentUser?.uid ?: "user_dogdate_guest"

    val isUserAuthenticated: Boolean
        get() = auth.currentUser != null

    /**
     * Enregistre ou met à jour le profil utilisateur sur Firebase Firestore (/users/{userId})
     */
    suspend fun saveUserProfile(userId: String, profile: UserProfileData): Boolean {
        return try {
            val docRef = db.collection("users").document(userId)

            val dogsData = profile.allDogs.map { d ->
                mapOf(
                    "id" to d.id,
                    "name" to d.name,
                    "breed" to d.breed.name,
                    "customBreedName" to d.customBreedName,
                    "ageYears" to d.ageYears,
                    "ageMonths" to d.ageMonths,
                    "gender" to d.gender,
                    "size" to d.size.name,
                    "energy" to d.energy.name,
                    "goodWithKids" to d.goodWithKids,
                    "temperament" to d.temperament,
                    "favoriteWalkType" to d.favoriteWalkType,
                    "photoUris" to d.photoUris
                )
            }

            val isSupervisor = com.example.utils.BackgroundEmailHelper.isAuthenticatedSupervisor(auth.currentUser)
            val effectiveHasPet = if (isSupervisor) false else profile.hasPet
            val effectiveIsPro = if (isSupervisor) false else profile.isProAccount
            val verifiedAge = if (profile.birthDate.isNotBlank()) {
                com.example.ui.DogDatingViewModel.calculateAge(profile.birthDate)
            } else {
                profile.calculatedAge
            }
            if (!isSupervisor && verifiedAge < 18) {
                Log.w(TAG, "Refused saving user profile under 18 for $userId")
                return false
            }
            val effectiveAdultVerified = isSupervisor || (verifiedAge >= 18 && profile.isAdultVerified)
            val effectiveVerifiedAt = if (profile.adultVerifiedAtMillis > 0L) profile.adultVerifiedAtMillis else System.currentTimeMillis()

            val data = mapOf(
                "userId" to userId,
                "email" to profile.email,
                "phoneNumber" to profile.phoneNumber,
                "authProvider" to profile.authProvider,
                "lastName" to profile.lastName,
                "firstName" to profile.firstName,
                "gender" to profile.gender.name,
                "datingIntent" to profile.datingIntent.name,
                "lookingForGender" to profile.lookingForGender.name,
                "hasPet" to effectiveHasPet,
                "petPartnerPreference" to profile.petPartnerPreference.name,
                "locality" to profile.locality,
                "latitude" to profile.latitude,
                "longitude" to profile.longitude,
                "birthDate" to profile.birthDate,
                "calculatedAge" to if (isSupervisor && verifiedAge < 18) 30 else verifiedAge,
                "isAdultVerified" to effectiveAdultVerified,
                "adultVerifiedAtMillis" to effectiveVerifiedAt,
                "profession" to profile.profession,
                "bio" to profile.bio,
                "selfieDuoPhotoUri" to (profile.selfieDuoPhotoUri ?: ""),
                "personPhotoUri" to (profile.personPhotoUri ?: ""),
                "dogName" to if (effectiveHasPet) profile.dogName else "",
                "dogBreed" to profile.dogBreed.name,
                "customBreedName" to profile.customBreedName,
                "dogAgeYears" to profile.dogAgeYears,
                "dogAgeMonths" to profile.dogAgeMonths,
                "dogGender" to profile.dogGender,
                "dogSize" to profile.dogSize.name,
                "dogEnergy" to profile.dogEnergy.name,
                "goodWithKids" to profile.goodWithKids,
                "dogTemperament" to profile.dogTemperament,
                "favoriteWalkSpot" to profile.favoriteWalkSpot,
                "isCertifiedMaster" to profile.isCertifiedMaster,
                "certificationStatus" to profile.certificationStatus,
                "certificationPhotoUri" to (profile.certificationPhotoUri ?: ""),
                "certificationText" to profile.certificationText,
                "isAdmin" to isSupervisor,
                "isPremium" to (if (isSupervisor) false else profile.isPremium),
                "isProAccount" to effectiveIsPro,
                "isProSubscribed" to (if (isSupervisor) false else profile.isProSubscribed),
                "subscriptionProductId" to profile.subscriptionProductId,
                "subscriptionExpiresAtMillis" to profile.subscriptionExpiresAtMillis,
                "proBusinessName" to profile.proBusinessName,
                "proSiretNumber" to profile.proSiretNumber,
                "proHasAcaced" to profile.proHasAcaced,
                "proAcacedNumber" to profile.proAcacedNumber,
                "proHasRcProInsurance" to profile.proHasRcProInsurance,
                "proExperienceYears" to profile.proExperienceYears,
                "proServiceTypes" to profile.proServiceTypes.map { it.name },
                "proInterventionSectors" to profile.proInterventionSectors,
                "proRateSummary" to profile.proRateSummary,
                "proDescription" to profile.proDescription,
                "proHasVehicle" to profile.proHasVehicle,
                "proAcceptedDogSizes" to profile.proAcceptedDogSizes,
                "trustRating" to profile.trustRating,
                "reviewCount" to profile.reviewCount,
                "dogPhotos" to if (effectiveHasPet) profile.dogPhotos else emptyList(),
                "instagram" to profile.instagram,
                "tiktok" to profile.tiktok,
                "facebook" to profile.facebook,
                "petInstagram" to profile.petInstagram,
                "prompts" to profile.prompts.map { mapOf("question" to it.question, "answer" to it.answer) },
                "walkTimeSlots" to profile.walkTimeSlots.map { it.name },
                "flashWalkExpiresAtMillis" to profile.flashWalkExpiresAtMillis,
                "flashWalkNote" to profile.flashWalkNote,
                "openForDiscoveryWalk" to profile.openForDiscoveryWalk,
                "isIncognitoPaused" to profile.isIncognitoPaused,
                "dogs" to if (effectiveHasPet) dogsData else emptyList<Map<String, Any>>(),
                "lastActiveAtMillis" to System.currentTimeMillis(),
                "isOnline" to true,
                "dogAllergiesNote" to profile.carePassport.allergies,
                "leashReactivityNote" to profile.carePassport.fearsAndTriggers,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(data, SetOptions.merge()).await()

            // Publication automatique dans dating_profiles (catalogue public strictement sans PII ni preuves d'identité)
            if (!isSupervisor &&
                profile.firstName.isNotBlank() && (!effectiveHasPet || profile.dogName.isNotBlank() || profile.dogs.isNotEmpty() || effectiveIsPro)) {
                val primaryDog = profile.allDogs.firstOrNull()
                // Coordonnées publiques arrondies (~1,1 km) pour préserver l'adresse exacte du domicile
                val approxLat = kotlin.math.round(profile.latitude * 100.0) / 100.0
                val approxLon = kotlin.math.round(profile.longitude * 100.0) / 100.0
                val datingDoc = mapOf(
                    "id" to userId,
                    "isAdmin" to false,
                    "isPremium" to profile.isPremium,
                    "isProAccount" to effectiveIsPro,
                    "isProSubscribed" to profile.isProSubscribed,
                    "proBusinessName" to profile.proBusinessName,
                    "proSiretNumber" to profile.proSiretNumber,
                    "proHasAcaced" to profile.proHasAcaced,
                    "proAcacedNumber" to profile.proAcacedNumber,
                    "proHasRcProInsurance" to profile.proHasRcProInsurance,
                    "proExperienceYears" to profile.proExperienceYears,
                    "proServiceTypes" to profile.proServiceTypes.map { it.name },
                    "proInterventionSectors" to profile.proInterventionSectors,
                    "proRateSummary" to profile.proRateSummary,
                    "proDescription" to profile.proDescription,
                    "proHasVehicle" to profile.proHasVehicle,
                    "proAcceptedDogSizes" to profile.proAcceptedDogSizes,
                    "hasPet" to profile.hasPet,
                    "petPartnerPreference" to profile.petPartnerPreference.name,
                    "humanName" to profile.firstName,
                    "humanAge" to verifiedAge,
                    "isAdultVerified" to effectiveAdultVerified,
                    "humanGender" to profile.gender.name,
                    "humanProfession" to profile.profession,
                    "humanBio" to profile.bio,
                    "humanCity" to profile.locality,
                    "latitude" to approxLat,
                    "longitude" to approxLon,
                    "humanDistanceKm" to 1.2,
                    "datingIntent" to profile.datingIntent.name,
                    "avatarBgColorHex" to 0xFFFF7043,
                    "favoriteSpots" to listOf(profile.favoriteWalkSpot),
                    "isCertifiedMaster" to profile.isCertifiedMaster,
                    "certificationStatus" to profile.certificationStatus,
                    "trustRating" to profile.trustRating,
                    "reviewCount" to profile.reviewCount,
                    "selfieDuoPhotoUri" to (profile.selfieDuoPhotoUri ?: ""),
                    "personPhotoUri" to (profile.personPhotoUri ?: ""),
                    "dogName" to if (profile.hasPet) (primaryDog?.name ?: profile.dogName) else "",
                    "dogBreed" to (primaryDog?.breed?.name ?: profile.dogBreed.name),
                    "customBreedName" to (primaryDog?.customBreedName ?: profile.customBreedName),
                    "dogAgeYears" to (primaryDog?.ageYears ?: profile.dogAgeYears),
                    "dogAgeMonths" to (primaryDog?.ageMonths ?: profile.dogAgeMonths),
                    "dogGender" to (primaryDog?.gender ?: profile.dogGender),
                    "dogSize" to (primaryDog?.size?.name ?: profile.dogSize.name),
                    "dogEnergy" to (primaryDog?.energy?.name ?: profile.dogEnergy.name),
                    "dogIsSterilized" to true,
                    "goodWithKids" to (primaryDog?.goodWithKids ?: profile.goodWithKids),
                    "dogTemperament" to (primaryDog?.temperament ?: profile.dogTemperament),
                    "favoriteWalkType" to "Balade ${profile.favoriteWalkSpot}",
                    "compatibility" to 95,
                    "dogPhotos" to if (profile.hasPet) (primaryDog?.photoUris ?: profile.dogPhotos) else emptyList(),
                    "instagram" to profile.instagram,
                    "tiktok" to profile.tiktok,
                    "facebook" to profile.facebook,
                    "petInstagram" to profile.petInstagram,
                    "prompts" to profile.prompts.map { mapOf("question" to it.question, "answer" to it.answer) },
                    "walkTimeSlots" to profile.walkTimeSlots.map { it.name },
                    "flashWalkExpiresAtMillis" to profile.flashWalkExpiresAtMillis,
                    "flashWalkNote" to profile.flashWalkNote,
                    "openForDiscoveryWalk" to profile.openForDiscoveryWalk,
                    "isIncognitoPaused" to profile.isIncognitoPaused,
                    "dogs" to dogsData,
                    "lastActiveAtMillis" to System.currentTimeMillis(),
                    "isOnline" to true,
                    "dogAllergiesNote" to profile.carePassport.allergies,
                    "leashReactivityNote" to profile.carePassport.fearsAndTriggers,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection("dating_profiles").document(userId).set(datingDoc, SetOptions.merge()).await()
            }

            Log.d(TAG, "User profile saved successfully to Firestore: $userId")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving user profile to Firestore", e)
            false
        }
    }

    /**
     * Met à jour l'état de présence ("En ligne" / "Dernière connexion") sans toucher aux autres champs du profil.
     */
    suspend fun updateUserPresence(
        userId: String,
        isOnline: Boolean,
        lastActiveAtMillis: Long = System.currentTimeMillis()
    ) {
        if (userId.isBlank() || userId == "current_user" || userId == "user_dogdate_guest" || auth.currentUser == null) return
        val payload = mapOf(
            "isOnline" to isOnline,
            "lastActiveAtMillis" to lastActiveAtMillis
        )
        try {
            db.collection("users").document(userId).set(payload, SetOptions.merge()).await()
        } catch (_: Exception) {}
        try {
            db.collection("dating_profiles").document(userId).update(payload).await()
        } catch (_: Exception) {}
    }

    /**
     * Supprime définitivement le compte utilisateur et ses données de Firebase Firestore
     */
    suspend fun deleteUserProfile(userId: String): Boolean {
        return try {
            // 1. Suppression du document utilisateur dans /users/{userId}
            db.collection("users").document(userId).delete().await()
            // 2. Suppression du profil public dans /dating_profiles/{userId}
            db.collection("dating_profiles").document(userId).delete().await()
            // 3. Suppression des swipes associés
            try {
                db.collection("swipes").document(userId).delete().await()
            } catch (e: Exception) {
                Log.w(TAG, "Swipes deletion ignored: ${e.message}")
            }
            // 4. Déconnexion / suppression Firebase Auth uniquement si l'utilisateur supprime son propre compte
            val currentUser = auth.currentUser
            if (currentUser != null && currentUser.uid == userId) {
                try {
                    currentUser.delete().await()
                } catch (e: Exception) {
                    Log.w(TAG, "Firebase Auth account delete deferred, signing out: ${e.message}")
                    auth.signOut()
                }
            }
            Log.d(TAG, "User profile deleted from Firestore: $userId")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting user profile from Firestore", e)
            false
        }
    }

    /**
     * Récupère le profil utilisateur depuis Firestore (/users/{userId})
     */
    suspend fun getUserProfile(userId: String): UserProfileData? {
        return try {
            val snapshot = db.collection("users").document(userId).get().await()
            if (!snapshot.exists()) return null
            val data = snapshot.data ?: return null
            parseUserProfileData(userId, data)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching user profile from Firestore", e)
            null
        }
    }

    /**
     * Écoute en temps réel le document privé /users/{userId} pour refléter immédiatement
     * les changements d'abonnement (Pro, Pro+, Premium) ou de certification validés par le Superviseur.
     */
    fun observeOwnUserProfile(userId: String): Flow<UserProfileData?> = callbackFlow {
        if (userId.isBlank() || userId == "current_user" || userId == "user_dogdate_guest" || auth.currentUser == null) {
            close()
            return@callbackFlow
        }
        val listener = db.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing own user profile $userId", error)
                    return@addSnapshotListener
                }
                val data = snapshot?.data
                if (snapshot != null && snapshot.exists() && data != null) {
                    trySend(parseUserProfileData(userId, data))
                }
            }
        awaitClose { listener.remove() }
    }

    /**
     * Écoute en temps réel la collection /users (réservé au Superviseur) afin de voir et gérer
     * l'ensemble des comptes inscrits, même sans profil public dans /dating_profiles.
     */
    fun observeAllUsersForAdmin(): Flow<List<DatingProfile>> = callbackFlow {
        if (!com.example.utils.BackgroundEmailHelper.isAuthenticatedSupervisor(auth.currentUser)) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = db.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing /users for admin", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val user = parseUserProfileData(doc.id, data) ?: return@mapNotNull null
                    if (isDemoOrTestProfile(doc.id, user.firstName, user.dogName)) return@mapNotNull null
                    if (user.isAdmin || user.email.equals(com.example.utils.BackgroundEmailHelper.ADMIN_GMAIL_ACCOUNT, ignoreCase = true)) {
                        return@mapNotNull null
                    }
                    val primaryDog = user.allDogs.firstOrNull() ?: DogProfile(
                        name = user.dogName,
                        breed = user.dogBreed,
                        customBreedName = user.customBreedName,
                        ageYears = user.dogAgeYears,
                        ageMonths = user.dogAgeMonths,
                        gender = user.dogGender,
                        size = user.dogSize,
                        energy = user.dogEnergy,
                        goodWithKids = user.goodWithKids,
                        temperament = user.dogTemperament,
                        favoriteWalkType = user.favoriteWalkSpot,
                        photoUris = user.dogPhotos
                    )
                    DatingProfile(
                        id = doc.id,
                        human = HumanProfile(
                            id = "human_${doc.id}",
                            name = user.firstName.ifBlank { user.email.substringBefore("@").ifBlank { "Membre" } },
                            age = user.calculatedAge.coerceAtLeast(18),
                            isAdultVerified = user.isAdultVerified,
                            gender = user.gender,
                            datingIntent = user.datingIntent,
                            hasPet = user.hasPet,
                            petPartnerPreference = user.petPartnerPreference,
                            profession = user.profession,
                            bio = user.bio,
                            city = user.locality.ifBlank { "France" },
                            distanceKm = 0.0,
                            latitude = user.latitude,
                            longitude = user.longitude,
                            favoriteSpots = listOf(user.favoriteWalkSpot),
                            walkHabits = data["walkHabits"] as? String ?: "",
                            isCertifiedMaster = user.isCertifiedMaster,
                            certificationStatus = user.certificationStatus,
                            certificationPhotoUri = user.certificationPhotoUri,
                            certificationPhotoBase64 = data["certificationPhotoBase64"] as? String,
                            certificationText = user.certificationText,
                            email = user.email,
                            isAdmin = user.isAdmin,
                            isPremium = user.isPremium,
                            isProAccount = user.isProAccount,
                            isProSubscribed = user.isProSubscribed,
                            proBusinessName = user.proBusinessName,
                            proSiretNumber = user.proSiretNumber,
                            proHasAcaced = user.proHasAcaced,
                            proAcacedNumber = user.proAcacedNumber,
                            proHasRcProInsurance = user.proHasRcProInsurance,
                            proExperienceYears = user.proExperienceYears,
                            proServiceTypes = user.proServiceTypes,
                            proInterventionSectors = user.proInterventionSectors,
                            proRateSummary = user.proRateSummary,
                            proDescription = user.proDescription,
                            proHasVehicle = user.proHasVehicle,
                            proAcceptedDogSizes = user.proAcceptedDogSizes,
                            selfieDuoPhotoUri = user.selfieDuoPhotoUri,
                            personPhotoUri = user.personPhotoUri,
                            isUnderSurveillance = data["isUnderSurveillance"] as? Boolean ?: false,
                            surveillanceReason = data["surveillanceReason"] as? String ?: "",
                            surveillanceSinceMillis = (data["surveillanceSinceMillis"] as? Number)?.toLong() ?: 0L,
                            surveillanceUntilMillis = (data["surveillanceUntilMillis"] as? Number)?.toLong() ?: 0L,
                            surveillanceReportCount = (data["surveillanceReportCount"] as? Number)?.toInt() ?: 0,
                            lastActiveAtMillis = (data["lastActiveAtMillis"] as? Number)?.toLong() ?: 0L,
                            isOnline = data["isOnline"] as? Boolean ?: false
                        ),
                        dog = primaryDog,
                        dogs = if (user.hasPet) user.allDogs else emptyList(),
                        compatibilityPercentage = 95,
                        selfieDuoPhotoUri = user.selfieDuoPhotoUri,
                        personPhotoUri = user.personPhotoUri
                    )
                }.orEmpty()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    private fun parseUserProfileData(userId: String, data: Map<String, Any>): UserProfileData? {
        return try {
            val breedName = data["dogBreed"] as? String ?: DogBreed.GOLDEN_RETRIEVER.name
            val dogBreed = DogBreed.entries.find { it.name == breedName } ?: DogBreed.GOLDEN_RETRIEVER
            val customBreedName = data["customBreedName"] as? String ?: ""
            val genderName = data["gender"] as? String ?: UserGender.HOMME.name
            val gender = UserGender.entries.find { it.name == genderName } ?: UserGender.HOMME
            val intentName = data["datingIntent"] as? String ?: DatingIntent.LES_DEUX.name
            val datingIntent = DatingIntent.entries.find { it.name == intentName } ?: DatingIntent.LES_DEUX
            val lookingName = data["lookingForGender"] as? String ?: LookingForGender.TOUS.name
            val lookingFor = LookingForGender.entries.find { it.name == lookingName } ?: LookingForGender.TOUS
            val hasPetVal = data["hasPet"] as? Boolean ?: true
            val petPrefName = data["petPartnerPreference"] as? String ?: PetPartnerPreference.WITH_PET_OR_LOVES_ANIMALS.name
            val petPartnerPref = PetPartnerPreference.entries.find { it.name == petPrefName }
                ?: PetPartnerPreference.WITH_PET_OR_LOVES_ANIMALS
            val sizeName = data["dogSize"] as? String ?: DogSize.GRAND.name
            val size = DogSize.entries.find { it.name == sizeName } ?: DogSize.GRAND
            val energyName = data["dogEnergy"] as? String ?: DogEnergy.TRES_ACTIF.name
            val energy = DogEnergy.entries.find { it.name == energyName } ?: DogEnergy.TRES_ACTIF

            @Suppress("UNCHECKED_CAST")
            val temperament = data["dogTemperament"] as? List<String> ?: listOf("Joueur", "Sociable")

            @Suppress("UNCHECKED_CAST")
            val dogPhotos = data["dogPhotos"] as? List<String> ?: emptyList()

            @Suppress("UNCHECKED_CAST")
            val rawDogs = data["dogs"] as? List<Map<String, Any?>> ?: emptyList()
            val parsedDogs = rawDogs.mapNotNull { dMap ->
                try {
                    val dName = dMap["name"] as? String ?: return@mapNotNull null
                    val dBreedStr = dMap["breed"] as? String ?: DogBreed.GOLDEN_RETRIEVER.name
                    val dBreed = DogBreed.entries.find { it.name == dBreedStr } ?: DogBreed.GOLDEN_RETRIEVER
                    val dCustomBreed = dMap["customBreedName"] as? String ?: ""
                    val dAgeY = (dMap["ageYears"] as? Number)?.toInt() ?: 2
                    val dAgeM = (dMap["ageMonths"] as? Number)?.toInt() ?: 0
                    val dGender = dMap["gender"] as? String ?: "Mâle"
                    val dSizeStr = dMap["size"] as? String ?: DogSize.MOYEN.name
                    val dSize = DogSize.entries.find { it.name == dSizeStr } ?: DogSize.MOYEN
                    val dEnergyStr = dMap["energy"] as? String ?: DogEnergy.EQUILIBRE.name
                    val dEnergy = DogEnergy.entries.find { it.name == dEnergyStr } ?: DogEnergy.EQUILIBRE
                    val dKids = dMap["goodWithKids"] as? Boolean ?: true
                    val dTemp = (dMap["temperament"] as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                    val dWalkType = dMap["favoriteWalkType"] as? String ?: ""
                    val dPhotos = (dMap["photoUris"] as? List<*>)?.filterIsInstance<String>() ?: emptyList()

                    DogProfile(
                        id = dMap["id"] as? String ?: UUID.randomUUID().toString(),
                        name = dName,
                        breed = dBreed,
                        customBreedName = dCustomBreed,
                        ageYears = dAgeY,
                        ageMonths = dAgeM,
                        gender = dGender,
                        size = dSize,
                        energy = dEnergy,
                        goodWithKids = dKids,
                        temperament = dTemp,
                        favoriteWalkType = dWalkType,
                        photoUris = dPhotos
                    )
                } catch (e: Exception) {
                    null
                }
            }

            val selfieDuoUri = data["selfieDuoPhotoUri"] as? String
            val personPhotoUri = data["personPhotoUri"] as? String

            val parsedPrompts = ((data["prompts"] as? List<*>) ?: emptyList<Any>()).mapNotNull { item ->
                val map = item as? Map<*, *> ?: return@mapNotNull null
                val q = map["question"] as? String ?: return@mapNotNull null
                val a = map["answer"] as? String ?: ""
                if (q.isNotBlank() && a.isNotBlank()) ProfilePromptAnswer(q, a) else null
            }
            val parsedSlots = ((data["walkTimeSlots"] as? List<*>) ?: emptyList<Any>())
                .filterIsInstance<String>()
                .mapNotNull { slotName -> WalkTimeSlot.entries.firstOrNull { it.name == slotName } }

            UserProfileData(
                id = (data["userId"] as? String)?.takeIf { it.isNotBlank() } ?: userId,
                email = data["email"] as? String ?: "",
                phoneNumber = data["phoneNumber"] as? String ?: "",
                authProvider = data["authProvider"] as? String ?: "",
                lastName = data["lastName"] as? String ?: "",
                firstName = data["firstName"] as? String ?: "Utilisateur",
                gender = gender,
                datingIntent = datingIntent,
                lookingForGender = lookingFor,
                hasPet = hasPetVal,
                petPartnerPreference = petPartnerPref,
                locality = data["locality"] as? String ?: "France",
                latitude = (data["latitude"] as? Number)?.toDouble() ?: com.example.location.LocationHelper.DEFAULT_FRANCE_LAT,
                longitude = (data["longitude"] as? Number)?.toDouble() ?: com.example.location.LocationHelper.DEFAULT_FRANCE_LON,
                birthDate = (data["birthDate"] as? String ?: "").also { },
                calculatedAge = ((data["birthDate"] as? String)?.takeIf { it.isNotBlank() }?.let {
                    com.example.ui.DogDatingViewModel.calculateAge(it)
                } ?: (data["calculatedAge"] as? Number)?.toInt() ?: 0),
                isAdultVerified = data["isAdultVerified"] as? Boolean ?: (((data["calculatedAge"] as? Number)?.toInt() ?: 0) >= 18),
                adultVerifiedAtMillis = (data["adultVerifiedAtMillis"] as? Number)?.toLong() ?: 0L,
                profession = data["profession"] as? String ?: "Passionné(e) de nature",
                bio = data["bio"] as? String ?: "",
                isCertifiedMaster = data["isCertifiedMaster"] as? Boolean ?: false,
                certificationStatus = data["certificationStatus"] as? String ?: "NOT_REQUESTED",
                certificationPhotoUri = data["certificationPhotoUri"] as? String,
                certificationText = data["certificationText"] as? String ?: "",
                isAdmin = data["isAdmin"] as? Boolean ?: false,
                isPremium = data["isPremium"] as? Boolean ?: false,
                isProAccount = data["isProAccount"] as? Boolean ?: false,
                isProSubscribed = data["isProSubscribed"] as? Boolean ?: false,
                subscriptionProductId = data["subscriptionProductId"] as? String ?: "",
                subscriptionExpiresAtMillis = (data["subscriptionExpiresAtMillis"] as? Number)?.toLong() ?: 0L,
                proBusinessName = data["proBusinessName"] as? String ?: "",
                proSiretNumber = data["proSiretNumber"] as? String ?: "",
                proHasAcaced = data["proHasAcaced"] as? Boolean ?: false,
                proAcacedNumber = data["proAcacedNumber"] as? String ?: "",
                proHasRcProInsurance = data["proHasRcProInsurance"] as? Boolean ?: false,
                proExperienceYears = data["proExperienceYears"] as? String ?: "",
                proServiceTypes = ((data["proServiceTypes"] as? List<*>) ?: emptyList<Any>())
                    .filterIsInstance<String>()
                    .mapNotNull { n -> PetSittingServiceType.entries.firstOrNull { it.name == n } },
                proInterventionSectors = data["proInterventionSectors"] as? String ?: "",
                proRateSummary = data["proRateSummary"] as? String ?: "",
                proDescription = data["proDescription"] as? String ?: "",
                proHasVehicle = data["proHasVehicle"] as? Boolean ?: false,
                proAcceptedDogSizes = ((data["proAcceptedDogSizes"] as? List<*>) ?: emptyList<Any>())
                    .filterIsInstance<String>()
                    .ifEmpty { listOf("Petit", "Moyen", "Grand") },
                trustRating = (data["trustRating"] as? Number)?.toFloat() ?: 4.9f,
                reviewCount = (data["reviewCount"] as? Number)?.toInt() ?: 0,
                selfieDuoPhotoUri = if (selfieDuoUri.isNullOrBlank()) null else selfieDuoUri,
                personPhotoUri = if (personPhotoUri.isNullOrBlank()) null else personPhotoUri,
                dogName = if (hasPetVal) (data["dogName"] as? String ?: "Toutou") else (data["dogName"] as? String ?: ""),
                dogBreed = dogBreed,
                customBreedName = customBreedName,
                dogAgeYears = (data["dogAgeYears"] as? Number)?.toInt() ?: 2,
                dogAgeMonths = (data["dogAgeMonths"] as? Number)?.toInt() ?: 0,
                dogGender = data["dogGender"] as? String ?: "Mâle",
                dogSize = size,
                dogEnergy = energy,
                goodWithKids = data["goodWithKids"] as? Boolean ?: true,
                dogTemperament = temperament,
                favoriteWalkSpot = data["favoriteWalkSpot"] as? String ?: "Parc local",
                isAccountCreated = true,
                dogPhotos = dogPhotos,
                instagram = data["instagram"] as? String ?: "",
                tiktok = data["tiktok"] as? String ?: "",
                facebook = data["facebook"] as? String ?: "",
                petInstagram = data["petInstagram"] as? String ?: "",
                prompts = parsedPrompts,
                walkTimeSlots = parsedSlots,
                flashWalkExpiresAtMillis = (data["flashWalkExpiresAtMillis"] as? Number)?.toLong() ?: 0L,
                flashWalkNote = data["flashWalkNote"] as? String ?: "",
                openForDiscoveryWalk = data["openForDiscoveryWalk"] as? Boolean ?: false,
                dogs = parsedDogs
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing user profile $userId from Firestore", e)
            null
        }
    }

    /**
     * Initialise ou s'assure de l'existence d'une conversation dans Firestore
     */
    suspend fun ensureConversation(
        conversationId: String,
        currentUserId: String,
        partnerId: String,
        currentUserName: String,
        partnerName: String,
        profileId: String
    ) {
        try {
            val convRef = db.collection("conversations").document(conversationId)
            val convData = mapOf(
                "id" to conversationId,
                "participantIds" to listOf(currentUserId, partnerId),
                "participantNames" to mapOf(currentUserId to currentUserName, partnerId to partnerName),
                "profileId" to profileId,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            convRef.set(convData, SetOptions.merge()).await()
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing conversation in Firestore", e)
        }
    }

    /**
     * Écoute en temps réel les conversations où l'utilisateur est participant
     */
    fun observeUserConversations(myUserId: String): Flow<List<Map<String, Any>>> = callbackFlow {
        val listener = db.collection("conversations")
            .whereArrayContains("participantIds", myUserId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing user conversations for $myUserId", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data?.toMutableMap() ?: return@mapNotNull null
                    data["docId"] = doc.id
                    data
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Écoute en temps réel les messages d'une conversation Firestore
     * (/conversations/{conversationId}/messages)
     */
    fun observeMessages(
        conversationId: String,
        myUserId: String = currentUserId,
        myUserIds: Set<String> = emptySet()
    ): Flow<List<ChatMessage>> = callbackFlow {
        val messagesRef = db.collection("conversations")
            .document(conversationId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)

        val listener = messagesRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Error observing messages for conversation $conversationId", error)
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val authUid = auth.currentUser?.uid
                val messages = snapshot.documents.mapNotNull { doc ->
                    try {
                        val senderId = doc.getString("senderId") ?: ""
                        val text = doc.getString("text") ?: ""
                        val isFromMe = senderId.isNotBlank() && (
                            senderId == myUserId ||
                            senderId in myUserIds ||
                            (authUid != null && senderId == authUid)
                        )

                        val timestampStr = formatTimestamp(doc.getTimestamp("timestamp"))
                        val typeName = doc.getString("type") ?: ChatMessageType.TEXT.name
                        val msgType = ChatMessageType.entries.firstOrNull { it.name == typeName } ?: ChatMessageType.TEXT
                        val mediaUri = doc.getString("mediaUri")
                        val audioDurationSec = (doc.get("audioDurationSec") as? Number)?.toInt()
                        val locationData = doc.getString("locationData")
                        val proposerId = doc.getString("walkProposerId") ?: senderId

                        // Duo walk invitation parsed if exists
                        val walkInviteId = doc.getString("walkInviteId")
                        val walkInvite = if (!walkInviteId.isNullOrEmpty()) {
                            val statusName = doc.getString("walkStatus") ?: WalkStatus.PROPOSEE.name
                            val status = WalkStatus.entries.find { it.name == statusName } ?: WalkStatus.PROPOSEE
                            DuoWalkInvitation(
                                id = walkInviteId,
                                profileId = doc.getString("profileId") ?: "",
                                partnerName = doc.getString("walkPartnerName") ?: "",
                                dogName = doc.getString("walkDogName") ?: "",
                                dogBreed = doc.getString("walkDogBreed") ?: "",
                                location = doc.getString("walkLocation") ?: "Parc local",
                                dateTime = doc.getString("walkDateTime") ?: "Ce samedi",
                                notes = doc.getString("walkNotes") ?: "",
                                status = status,
                                proposerId = proposerId
                            )
                        } else null

                        val apptId = doc.getString("apptId")
                        val walkAppointment = if (msgType == ChatMessageType.WALK_APPOINTMENT || !apptId.isNullOrEmpty()) {
                            val statusName = doc.getString("walkStatus") ?: WalkStatus.PROPOSEE.name
                            val status = WalkStatus.entries.find { it.name == statusName } ?: WalkStatus.PROPOSEE
                            val locName = doc.getString("apptLocation") ?: doc.getString("walkLocation") ?: "Parc local"
                            val dtStr = doc.getString("apptDateTime") ?: doc.getString("walkDateTime") ?: ""
                            if (locName.isNotBlank() || dtStr.isNotBlank()) {
                                WalkAppointment(
                                    id = apptId ?: doc.id,
                                    locationName = locName,
                                    dateTimeStr = dtStr,
                                    note = doc.getString("apptNote") ?: doc.getString("walkNotes") ?: "",
                                    isConfirmed = status == WalkStatus.CONFIRMEE,
                                    status = status,
                                    proposerId = proposerId
                                )
                            } else null
                        } else null

                        ChatMessage(
                            id = doc.id,
                            sender = if (isFromMe) "ME" else "THEM",
                            text = text,
                            timestamp = timestampStr,
                            walkInvite = walkInvite,
                            type = msgType,
                            mediaUri = mediaUri,
                            audioDurationSec = audioDurationSec,
                            walkAppointment = walkAppointment,
                            locationData = locationData
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing message document", e)
                        null
                    }
                }
                trySend(messages)
            }
        }

        awaitClose { listener.remove() }
    }

    /**
     * Envoie un message dans Firestore (/conversations/{conversationId}/messages/{messageId})
     * et met à jour le dernier message de la conversation.
     */
    suspend fun sendMessage(
        conversationId: String,
        senderId: String,
        senderName: String,
        text: String,
        walkInvite: DuoWalkInvitation? = null,
        type: ChatMessageType = ChatMessageType.TEXT,
        mediaUri: String? = null,
        audioDurationSec: Int? = null,
        walkAppointment: WalkAppointment? = null,
        locationData: String? = null
    ): String? {
        return try {
            val messagesRef = db.collection("conversations")
                .document(conversationId)
                .collection("messages")

            val messageDoc = messagesRef.document()
            val msgId = messageDoc.id
            val sentAtMillis = System.currentTimeMillis()

            val msgData = mutableMapOf<String, Any>(
                "id" to msgId,
                "conversationId" to conversationId,
                "senderId" to senderId,
                "senderName" to senderName,
                "text" to text,
                "type" to type.name,
                "sentAtMillis" to sentAtMillis,
                "timestamp" to FieldValue.serverTimestamp()
            )
            if (!mediaUri.isNullOrBlank()) {
                msgData["mediaUri"] = mediaUri
            }
            if (audioDurationSec != null) {
                msgData["audioDurationSec"] = audioDurationSec
            }
            if (!locationData.isNullOrBlank()) {
                msgData["locationData"] = locationData
            }

            if (walkInvite != null) {
                msgData["walkInviteId"] = walkInvite.id
                msgData["profileId"] = walkInvite.profileId
                msgData["walkPartnerName"] = walkInvite.partnerName
                msgData["walkDogName"] = walkInvite.dogName
                msgData["walkDogBreed"] = walkInvite.dogBreed
                msgData["walkLocation"] = walkInvite.location
                msgData["walkDateTime"] = walkInvite.dateTime
                msgData["walkNotes"] = walkInvite.notes
                msgData["walkStatus"] = walkInvite.status.name
                msgData["walkProposerId"] = walkInvite.proposerId.ifBlank { senderId }
            }

            if (walkAppointment != null) {
                msgData["apptId"] = walkAppointment.id
                msgData["apptLocation"] = walkAppointment.locationName
                msgData["apptDateTime"] = walkAppointment.dateTimeStr
                msgData["apptNote"] = walkAppointment.note
                msgData["walkStatus"] = walkAppointment.status.name
                msgData["walkProposerId"] = walkAppointment.proposerId.ifBlank { senderId }
            }

            messageDoc.set(msgData).await()

            val convUpdates = mutableMapOf<String, Any>(
                "lastMessageId" to msgId,
                "lastMessage" to text,
                "lastSenderId" to senderId,
                "lastSentAtMillis" to sentAtMillis,
                "lastTimestamp" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (walkInvite != null) {
                convUpdates["scheduledWalk"] = mapOf(
                    "id" to walkInvite.id,
                    "profileId" to walkInvite.profileId,
                    "partnerName" to walkInvite.partnerName,
                    "dogName" to walkInvite.dogName,
                    "dogBreed" to walkInvite.dogBreed,
                    "location" to walkInvite.location,
                    "dateTime" to walkInvite.dateTime,
                    "notes" to walkInvite.notes,
                    "status" to walkInvite.status.name,
                    "proposerId" to walkInvite.proposerId.ifBlank { senderId }
                )
            } else if (walkAppointment != null) {
                convUpdates["scheduledWalk"] = mapOf(
                    "id" to walkAppointment.id,
                    "profileId" to "",
                    "partnerName" to "",
                    "dogName" to "",
                    "dogBreed" to "",
                    "location" to walkAppointment.locationName,
                    "dateTime" to walkAppointment.dateTimeStr,
                    "notes" to walkAppointment.note,
                    "status" to walkAppointment.status.name,
                    "proposerId" to walkAppointment.proposerId.ifBlank { senderId }
                )
            }

            // Update parent conversation avec ID et horodatage client fiable + timestamp serveur
            db.collection("conversations").document(conversationId).set(
                convUpdates,
                SetOptions.merge()
            ).await()

            Log.d(TAG, "Message sent to Firestore: $msgId in $conversationId")
            msgId
        } catch (e: Exception) {
            Log.e(TAG, "Error sending message to Firestore", e)
            null
        }
    }

    /**
     * Met à jour le statut d'une proposition de balade / RDV (CONFIRMEE ou ANNULEE)
     * côté destinataire dans le message et dans la conversation parente.
     */
    suspend fun updateWalkProposalStatus(
        conversationId: String,
        messageId: String?,
        walkOrApptId: String?,
        newStatus: WalkStatus,
        responderId: String
    ): Result<Unit> {
        return try {
            val convRef = db.collection("conversations").document(conversationId)
            val messagesRef = convRef.collection("messages")
            val statusUpdate = mapOf(
                "walkStatus" to newStatus.name,
                "walkRespondedBy" to responderId,
                "walkRespondedAtMillis" to System.currentTimeMillis()
            )
            var updatedAnyMsg = false
            if (!messageId.isNullOrBlank() &&
                !messageId.startsWith("msg_") &&
                !messageId.startsWith("invite_") &&
                !messageId.startsWith("preview_")
            ) {
                try {
                    messagesRef.document(messageId).update(statusUpdate).await()
                    updatedAnyMsg = true
                } catch (_: Exception) {}
            }
            if (!updatedAnyMsg && !walkOrApptId.isNullOrBlank()) {
                val byWalk = messagesRef.whereEqualTo("walkInviteId", walkOrApptId).get().await()
                byWalk.documents.forEach { it.reference.update(statusUpdate).await() }
                val byAppt = messagesRef.whereEqualTo("apptId", walkOrApptId).get().await()
                byAppt.documents.forEach { it.reference.update(statusUpdate).await() }
            }
            val convSnap = convRef.get().await()
            @Suppress("UNCHECKED_CAST")
            val existingWalk = convSnap.get("scheduledWalk") as? Map<String, Any>
            if (existingWalk != null) {
                val updatedWalkMap = existingWalk.toMutableMap().apply {
                    put("status", newStatus.name)
                }
                convRef.update(
                    mapOf(
                        "scheduledWalk" to updatedWalkMap,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.e(TAG, "Error updating walk proposal status in $conversationId", e)
            Result.failure(e)
        }
    }

    /**
     * Enregistre un like ou dislike dans Firestore (/swipes/{fromUserId}_{toUserId})
     * et vérifie uniquement s'il existe un vrai like réciproque du destinataire.
     */
    suspend fun recordSwipeInteraction(
        fromUserId: String,
        toUserId: String,
        isLike: Boolean,
        targetProfile: DatingProfile? = null
    ): Boolean {
        return try {
            if (fromUserId.isBlank() || toUserId.isBlank() || fromUserId == toUserId) {
                return false
            }
            val swipeId = "${fromUserId}_${toUserId}"
            val swipeData = mapOf(
                "fromUserId" to fromUserId,
                "toUserId" to toUserId,
                "type" to if (isLike) "LIKE" else "DISLIKE",
                "createdAtMillis" to System.currentTimeMillis(),
                "timestamp" to FieldValue.serverTimestamp()
            )
            db.collection("swipes").document(swipeId).set(swipeData, SetOptions.merge()).await()
            Log.d(TAG, "Swipe $swipeId ($isLike) recorded in Firestore")

            if (!isLike) {
                return false
            }

            // Vérifie uniquement si l'autre utilisateur a réellement liké notre profil au préalable
            val reciprocalDocId = "${toUserId}_${fromUserId}"
            val reciprocalDoc = db.collection("swipes").document(reciprocalDocId).get().await()
            reciprocalDoc.exists() && reciprocalDoc.getString("type") == "LIKE"
        } catch (e: Exception) {
            Log.e(TAG, "Error recording swipe interaction in Firestore", e)
            false
        }
    }

    /**
     * Supprime une interaction de swipe (/swipes/{fromUserId}_{toUserId}) lors d'un Retour (Undo).
     */
    suspend fun deleteSwipeInteraction(fromUserId: String, toUserId: String): Result<Unit> {
        return try {
            if (auth.currentUser == null || fromUserId.isBlank() || toUserId.isBlank()) {
                return Result.success(Unit)
            }
            val swipeId = "${fromUserId}_${toUserId}"
            db.collection("swipes").document(swipeId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.w(TAG, "Error deleting swipe interaction $fromUserId -> $toUserId", e)
            Result.failure(e)
        }
    }

    /**
     * Supprime / archive une conversation pour le participant courant (/conversations/{conversationId}).
     */
    suspend fun deleteConversation(conversationId: String): Result<Unit> {
        return try {
            if (auth.currentUser == null || conversationId.isBlank() || conversationId == "match_admin_official") {
                return Result.success(Unit)
            }
            db.collection("conversations").document(conversationId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.w(TAG, "Error deleting conversation $conversationId", e)
            Result.failure(e)
        }
    }

    /**
     * Écoute en temps réel les interactions de swipe reçues pour l'utilisateur
     */
    fun observeIncomingSwipes(targetUserId: String): Flow<List<Pair<String, String>>> = callbackFlow {
        val query = db.collection("swipes")
            .whereEqualTo("toUserId", targetUserId)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Error observing incoming swipes for $targetUserId", error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val list = snapshot.documents.mapNotNull { doc ->
                    val from = doc.getString("fromUserId") ?: return@mapNotNull null
                    val type = doc.getString("type") ?: "LIKE"
                    Pair(from, type)
                }
                trySend(list)
            }
        }
        awaitClose { listener.remove() }
    }

    private fun isDemoOrTestProfile(id: String, humanName: String, dogName: String): Boolean {
        return id == "user_prime_sascha" ||
                humanName.equals("PRIME Sascha", ignoreCase = true) ||
                humanName.equals("Michel", ignoreCase = true) ||
                dogName.equals("Rocky", ignoreCase = true) ||
                id.contains("demo", ignoreCase = true) ||
                id.contains("michel", ignoreCase = true) ||
                id.contains("rocky", ignoreCase = true) ||
                id.startsWith("near_rennes_") ||
                (id.startsWith("p") && id.length <= 4 && id.drop(1).all { it.isDigit() })
    }

    /**
     * Supprime définitivement de Firebase Firestore les profils de test et de démonstration (réservé au Superviseur)
     */
    suspend fun cleanupDemoAndTestProfiles() {
        if (!com.example.utils.BackgroundEmailHelper.isAuthenticatedSupervisor(auth.currentUser)) return
        try {
            val datingSnapshot = db.collection("dating_profiles").get().await()
            for (doc in datingSnapshot.documents) {
                val hName = doc.getString("humanName") ?: ""
                val dName = doc.getString("dogName") ?: ""
                val id = doc.id
                if (isDemoOrTestProfile(id, hName, dName)) {
                    try {
                        db.collection("dating_profiles").document(id).delete().await()
                        db.collection("users").document(id).delete().await()
                    } catch (e: Exception) {
                        Log.w(TAG, "Erreur suppression test doc $id", e)
                    }
                }
            }

            val usersSnapshot = db.collection("users").get().await()
            for (doc in usersSnapshot.documents) {
                val fName = doc.getString("firstName") ?: ""
                val dName = doc.getString("dogName") ?: ""
                val id = doc.id
                if (isDemoOrTestProfile(id, fName, dName)) {
                    try {
                        db.collection("users").document(id).delete().await()
                        db.collection("dating_profiles").document(id).delete().await()
                    } catch (e: Exception) {
                        Log.w(TAG, "Erreur suppression test user $id", e)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors du nettoyage des données de démo et de test", e)
        }
    }

    /**
     * Remise à zéro complète de la base de données Firestore (réservée au Superviseur) :
     */
    suspend fun resetAllDatabaseData(): Boolean {
        if (!com.example.utils.BackgroundEmailHelper.isAuthenticatedSupervisor(auth.currentUser)) return false
        return try {
            val collections = listOf("dating_profiles", "users", "swipes", "conversations")
            for (colName in collections) {
                val snapshot = db.collection(colName).get().await()
                for (doc in snapshot.documents) {
                    try {
                        db.collection(colName).document(doc.id).delete().await()
                    } catch (e: Exception) {
                        Log.w(TAG, "Erreur suppression doc ${doc.id} dans $colName", e)
                    }
                }
            }
            Log.d(TAG, "Remise à zéro complète de la base de données Firestore effectuée avec succès.")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors de la remise à zéro de la base de données", e)
            false
        }
    }

    /**
     * Analyse et convertit un document Firestore en DatingProfile
     */
    fun parseDatingProfile(doc: com.google.firebase.firestore.DocumentSnapshot): DatingProfile? {
        try {
            val id = doc.id
            val humanName = doc.getString("humanName") ?: return null
            val dogName = doc.getString("dogName") ?: "Toutou"

            if (isDemoOrTestProfile(id, humanName, dogName)) {
                return null
            }

            val emailForAdminCheck = doc.getString("email") ?: ""
            val isAdminDoc = doc.getBoolean("isAdmin") ?: emailForAdminCheck.equals("servicesp12345@gmail.com", ignoreCase = true)
            val humanAge = (doc.getLong("humanAge") ?: 0L).toInt()
            if (!isAdminDoc && humanAge < 18) {
                return null
            }
            val humanGenderStr = doc.getString("humanGender") ?: UserGender.FEMME.name
            val humanGender = UserGender.entries.find { it.name == humanGenderStr } ?: UserGender.FEMME
            val humanProf = doc.getString("humanProfession") ?: ""
            val humanCity = doc.getString("humanCity") ?: "France"
            val docLat = doc.getDouble("latitude") ?: com.example.location.LocationHelper.DEFAULT_FRANCE_LAT
            val docLon = doc.getDouble("longitude") ?: com.example.location.LocationHelper.DEFAULT_FRANCE_LON
            val humanDistance = doc.getDouble("humanDistanceKm") ?: 2.0
            val datingIntentStr = doc.getString("datingIntent") ?: DatingIntent.COUPLE.name
            val datingIntent = DatingIntent.entries.find { it.name == datingIntentStr } ?: DatingIntent.COUPLE

            val selfieDuoUri = doc.getString("selfieDuoPhotoUri")
            val personPhotoUri = doc.getString("personPhotoUri")
            val customBreedName = doc.getString("customBreedName") ?: ""

            val dogBreedStr = doc.getString("dogBreed") ?: DogBreed.GOLDEN_RETRIEVER.name
            val dogBreed = DogBreed.entries.find { it.name == dogBreedStr } ?: DogBreed.GOLDEN_RETRIEVER
            val dogAgeYears = (doc.getLong("dogAgeYears") ?: 2L).toInt()
            val dogAgeMonths = (doc.getLong("dogAgeMonths") ?: 0L).toInt()
            val dogGender = doc.getString("dogGender") ?: "Mâle"
            val dogSizeStr = doc.getString("dogSize") ?: DogSize.MOYEN.name
            val dogSize = DogSize.entries.find { it.name == dogSizeStr } ?: DogSize.MOYEN
            val dogEnergyStr = doc.getString("dogEnergy") ?: DogEnergy.TRES_ACTIF.name
            val dogEnergy = DogEnergy.entries.find { it.name == dogEnergyStr } ?: DogEnergy.TRES_ACTIF
            val isSterilized = doc.getBoolean("dogIsSterilized") ?: true
            val goodWithKids = doc.getBoolean("goodWithKids") ?: true
            val favoriteWalkType = doc.getString("favoriteWalkType") ?: "Parc et espaces verts"
            val compatibility = (doc.getLong("compatibility") ?: 85L).toInt()

            @Suppress("UNCHECKED_CAST")
            val dogTemperament = (doc.get("dogTemperament") as? List<String>) ?: listOf("Joueur", "Sociable")
            @Suppress("UNCHECKED_CAST")
            val dogPhotos = (doc.get("dogPhotos") as? List<String>) ?: emptyList()
            @Suppress("UNCHECKED_CAST")
            val spots = (doc.get("favoriteSpots") as? List<String>) ?: emptyList()

            val firstDog = DogProfile(
                id = "dog_$id",
                name = dogName,
                breed = dogBreed,
                customBreedName = customBreedName,
                ageYears = dogAgeYears,
                ageMonths = dogAgeMonths,
                gender = dogGender,
                size = dogSize,
                energy = dogEnergy,
                temperament = dogTemperament,
                isSterilized = isSterilized,
                goodWithKids = goodWithKids,
                favoriteWalkType = favoriteWalkType,
                photoUris = dogPhotos,
                imageResId = null
            )

            @Suppress("UNCHECKED_CAST")
            val rawDogs = (doc.get("dogs") as? List<Map<String, Any?>>) ?: emptyList()
            val parsedDogs = if (rawDogs.isNotEmpty()) {
                rawDogs.mapNotNull { dMap ->
                    try {
                        val dName = dMap["name"] as? String ?: return@mapNotNull null
                        val dBreedStr = dMap["breed"] as? String ?: DogBreed.GOLDEN_RETRIEVER.name
                        val dBreed = DogBreed.entries.find { it.name == dBreedStr } ?: DogBreed.GOLDEN_RETRIEVER
                        val dCustomBreed = dMap["customBreedName"] as? String ?: ""
                        val dAgeY = (dMap["ageYears"] as? Number)?.toInt() ?: 2
                        val dAgeM = (dMap["ageMonths"] as? Number)?.toInt() ?: 0
                        val dGender = dMap["gender"] as? String ?: "Mâle"
                        val dSizeStr = dMap["size"] as? String ?: DogSize.MOYEN.name
                        val dSize = DogSize.entries.find { it.name == dSizeStr } ?: DogSize.MOYEN
                        val dEnergyStr = dMap["energy"] as? String ?: DogEnergy.EQUILIBRE.name
                        val dEnergy = DogEnergy.entries.find { it.name == dEnergyStr } ?: DogEnergy.EQUILIBRE
                        val dKids = dMap["goodWithKids"] as? Boolean ?: true
                        val dTemp = (dMap["temperament"] as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                        val dWalkType = dMap["favoriteWalkType"] as? String ?: ""
                        val dPhotos = (dMap["photoUris"] as? List<*>)?.filterIsInstance<String>() ?: emptyList()

                        DogProfile(
                            id = dMap["id"] as? String ?: UUID.randomUUID().toString(),
                            name = dName,
                            breed = dBreed,
                            customBreedName = dCustomBreed,
                            ageYears = dAgeY,
                            ageMonths = dAgeM,
                            gender = dGender,
                            size = dSize,
                            energy = dEnergy,
                            goodWithKids = dKids,
                            temperament = dTemp,
                            favoriteWalkType = dWalkType,
                            photoUris = dPhotos
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
            } else listOf(firstDog)

            val isCertifiedMaster = doc.getBoolean("isCertifiedMaster") ?: false
            val certificationStatus = doc.getString("certificationStatus") ?: "NOT_REQUESTED"
            val certificationPhotoUri = doc.getString("certificationPhotoUri")?.takeIf { it.isNotBlank() }
            val certificationPhotoBase64 = doc.getString("certificationPhotoBase64")?.takeIf { it.isNotBlank() }
            val certificationText = doc.getString("certificationText") ?: ""
            val email = doc.getString("email") ?: ""
            val isAdmin = doc.getBoolean("isAdmin") ?: email.equals("servicesp12345@gmail.com", ignoreCase = true)
            val isPremium = doc.getBoolean("isPremium") ?: false
            val isProAccount = doc.getBoolean("isProAccount") ?: false
            val isProSubscribed = doc.getBoolean("isProSubscribed") ?: false
            val proBusinessName = doc.getString("proBusinessName") ?: ""
            val hasPetVal = doc.getBoolean("hasPet") ?: (dogName.isNotBlank() || rawDogs.isNotEmpty())
            val petPrefStr = doc.getString("petPartnerPreference") ?: PetPartnerPreference.WITH_PET_OR_LOVES_ANIMALS.name
            val petPartnerPref = PetPartnerPreference.entries.find { it.name == petPrefStr }
                ?: PetPartnerPreference.WITH_PET_OR_LOVES_ANIMALS

            return DatingProfile(
                id = id,
                human = HumanProfile(
                    id = "human_$id",
                    name = humanName,
                    age = humanAge,
                    isAdultVerified = doc.getBoolean("isAdultVerified") ?: (humanAge >= 18),
                    gender = humanGender,
                    datingIntent = datingIntent,
                    hasPet = hasPetVal,
                    petPartnerPreference = petPartnerPref,
                    profession = humanProf,
                    bio = doc.getString("humanBio") ?: "",
                    city = humanCity,
                    distanceKm = humanDistance,
                    latitude = docLat,
                    longitude = docLon,
                    favoriteSpots = spots,
                    walkHabits = doc.getString("walkHabits") ?: "En fin d'après-midi",
                    avatarBgColorHex = doc.getLong("avatarBgColorHex") ?: 0xFF4A90E2,
                    isCertifiedMaster = isCertifiedMaster,
                    certificationStatus = certificationStatus,
                    certificationPhotoUri = certificationPhotoUri,
                    certificationPhotoBase64 = certificationPhotoBase64,
                    certificationText = certificationText,
                    email = email,
                    isAdmin = isAdmin,
                    isPremium = isPremium,
                    isProAccount = isProAccount,
                    isProSubscribed = isProSubscribed,
                    proBusinessName = proBusinessName,
                    proSiretNumber = doc.getString("proSiretNumber") ?: "",
                    proHasAcaced = doc.getBoolean("proHasAcaced") ?: false,
                    proAcacedNumber = doc.getString("proAcacedNumber") ?: "",
                    proHasRcProInsurance = doc.getBoolean("proHasRcProInsurance") ?: false,
                    proExperienceYears = doc.getString("proExperienceYears") ?: "",
                    proServiceTypes = ((doc.get("proServiceTypes") as? List<*>) ?: emptyList<Any>())
                        .filterIsInstance<String>()
                        .mapNotNull { n -> PetSittingServiceType.entries.firstOrNull { it.name == n } },
                    proInterventionSectors = doc.getString("proInterventionSectors") ?: "",
                    proRateSummary = doc.getString("proRateSummary") ?: "",
                    proDescription = doc.getString("proDescription") ?: "",
                    proHasVehicle = doc.getBoolean("proHasVehicle") ?: false,
                    proAcceptedDogSizes = ((doc.get("proAcceptedDogSizes") as? List<*>) ?: emptyList<Any>())
                        .filterIsInstance<String>()
                        .ifEmpty { listOf("Petit", "Moyen", "Grand") },
                    selfieDuoPhotoUri = if (selfieDuoUri.isNullOrBlank()) null else selfieDuoUri,
                    personPhotoUri = if (personPhotoUri.isNullOrBlank()) null else personPhotoUri,
                    prompts = ((doc.get("prompts") as? List<*>) ?: emptyList<Any>()).mapNotNull { item ->
                        val map = item as? Map<*, *> ?: return@mapNotNull null
                        val q = map["question"] as? String ?: return@mapNotNull null
                        val a = map["answer"] as? String ?: ""
                        if (q.isNotBlank() && a.isNotBlank()) ProfilePromptAnswer(q, a) else null
                    },
                    walkTimeSlots = ((doc.get("walkTimeSlots") as? List<*>) ?: emptyList<Any>())
                        .filterIsInstance<String>()
                        .mapNotNull { slotName -> WalkTimeSlot.entries.firstOrNull { it.name == slotName } },
                    flashWalkExpiresAtMillis = doc.getLong("flashWalkExpiresAtMillis") ?: 0L,
                    flashWalkNote = doc.getString("flashWalkNote") ?: "",
                    openForDiscoveryWalk = doc.getBoolean("openForDiscoveryWalk") ?: false,
                    isIncognitoPaused = doc.getBoolean("isIncognitoPaused") ?: false,
                    isUnderSurveillance = doc.getBoolean("isUnderSurveillance") ?: false,
                    surveillanceReason = doc.getString("surveillanceReason") ?: "",
                    surveillanceSinceMillis = doc.getLong("surveillanceSinceMillis") ?: 0L,
                    surveillanceUntilMillis = doc.getLong("surveillanceUntilMillis") ?: 0L,
                    surveillanceReportCount = (doc.getLong("surveillanceReportCount") ?: 0L).toInt(),
                    surveillanceAiAuditSummary = doc.getString("surveillanceAiAuditSummary") ?: "",
                    surveillanceAiAuditRiskLevel = doc.getString("surveillanceAiAuditRiskLevel") ?: "",
                    surveillanceAiAuditAtMillis = doc.getLong("surveillanceAiAuditAtMillis") ?: 0L,
                    lastActiveAtMillis = doc.getLong("lastActiveAtMillis")
                        ?: doc.getTimestamp("updatedAt")?.toDate()?.time
                        ?: 0L,
                    isOnline = doc.getBoolean("isOnline") ?: false,
                    dogAllergiesNote = doc.getString("dogAllergiesNote") ?: "",
                    leashReactivityNote = doc.getString("leashReactivityNote") ?: ""
                ),
                dog = parsedDogs.firstOrNull() ?: firstDog,
                dogs = if (hasPetVal) parsedDogs else emptyList(),
                compatibilityPercentage = compatibility,
                selfieDuoPhotoUri = if (selfieDuoUri.isNullOrBlank()) null else selfieDuoUri,
                personPhotoUri = if (personPhotoUri.isNullOrBlank()) null else personPhotoUri
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing profile document ${doc.id}", e)
            return null
        }
    }

    /**
     * Écoute en direct et en temps réel tous les profils de maîtres et toutous depuis Firebase Firestore
     */
    fun observeAllDatingProfiles(): Flow<List<DatingProfile>> = callbackFlow {
        val listener = db.collection("dating_profiles")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing all dating profiles in real time", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { parseDatingProfile(it) }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    /**
     * Récupère la liste des profils de maîtres et toutous depuis Firebase Firestore (/dating_profiles)
     */
    suspend fun fetchProfilesFromFirestore(): List<DatingProfile> {
        return try {
            val snapshot = db.collection("dating_profiles").get().await()
            snapshot.documents.mapNotNull { parseDatingProfile(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching dating profiles from Firestore", e)
            emptyList()
        }
    }

    /**
     * Requête utilitaire Firestore géospatiale : recherche les profils compatibles dans un rayon
     * géographique en kilomètres, filtrée par race et par tranche d'âge
     */
    suspend fun queryNearbyProfiles(
        centerLat: Double,
        centerLon: Double,
        radiusKm: Double,
        breedPreference: DogBreed? = null,
        minDogAge: Int? = null,
        maxDogAge: Int? = null,
        minHumanAge: Int? = null,
        maxHumanAge: Int? = null,
        limit: Long = 50
    ): List<DatingProfile> {
        return FirestoreGeoQueryHelper.queryProfilesInRadius(
            db = db,
            centerLat = centerLat,
            centerLon = centerLon,
            radiusKm = radiusKm,
            breedPreference = breedPreference,
            minDogAge = minDogAge,
            maxDogAge = maxDogAge,
            minHumanAge = minHumanAge,
            maxHumanAge = maxHumanAge,
            excludeUserId = currentUserId,
            limit = limit
        )
    }

    /**
     * Écoute en temps réel via Firestore les profils compatibles dans un rayon géographique
     */
    fun observeNearbyProfiles(
        centerLat: Double,
        centerLon: Double,
        radiusKm: Double,
        breedPreference: DogBreed? = null,
        minDogAge: Int? = null,
        maxDogAge: Int? = null,
        minHumanAge: Int? = null,
        maxHumanAge: Int? = null
    ): Flow<List<DatingProfile>> {
        return FirestoreGeoQueryHelper.observeProfilesInRadius(
            db = db,
            centerLat = centerLat,
            centerLon = centerLon,
            radiusKm = radiusKm,
            breedPreference = breedPreference,
            minDogAge = minDogAge,
            maxDogAge = maxDogAge,
            minHumanAge = minHumanAge,
            maxHumanAge = maxHumanAge,
            excludeUserId = currentUserId
        )
    }

    // Pas de seeding de démo automatique
    private suspend fun seedDatingProfiles(profiles: List<DatingProfile>) {}
/*
            profiles.forEach { profile ->
                val data = mapOf(
                    "id" to profile.id,
                    "humanName" to profile.human.name,
                    "humanAge" to profile.human.age,
                    "humanGender" to profile.human.gender.name,
                    "humanProfession" to profile.human.profession,
                    "humanBio" to profile.human.bio,
                    "humanCity" to profile.human.city,
                    "humanDistanceKm" to profile.human.distanceKm,
                    "datingIntent" to profile.human.datingIntent.name,
                    "avatarBgColorHex" to profile.human.avatarBgColorHex,
                    "favoriteSpots" to profile.human.favoriteSpots,
                    "dogName" to profile.dog.name,
                    "dogBreed" to profile.dog.breed.name,
                    "dogAgeYears" to profile.dog.ageYears,
                    "dogAgeMonths" to profile.dog.ageMonths,
                    "dogGender" to profile.dog.gender,
                    "dogSize" to profile.dog.size.name,
                    "dogEnergy" to profile.dog.energy.name,
                    "dogIsSterilized" to profile.dog.isSterilized,
                    "favoriteWalkType" to profile.dog.favoriteWalkType,
                    "compatibility" to profile.compatibilityPercentage,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("dating_profiles").document(profile.id).set(data, SetOptions.merge()).await()
            }
            Log.d(TAG, "Seeded ${profiles.size} profiles to Firestore /dating_profiles")
        } catch (e: Exception) {
            Log.e(TAG, "Error seeding dating profiles to Firestore", e)
        }
    }
*/

    suspend fun saveCertificationPhotoPreview(userId: String, photoBase64: String?): Boolean {
        if (photoBase64.isNullOrBlank()) return false
        return try {
            val privatePayload = mapOf(
                "certificationPhotoBase64" to photoBase64,
                "certificationStatus" to "PENDING_VERIFICATION",
                "isCertifiedMaster" to false
            )
            val publicStatusPayload = mutableMapOf<String, Any>(
                "certificationStatus" to "PENDING_VERIFICATION",
                "isCertifiedMaster" to false
            )
            db.collection("users").document(userId).set(privatePayload, SetOptions.merge()).await()
            val datingRef = db.collection("dating_profiles").document(userId)
            val datingSnap = try { datingRef.get().await() } catch (_: Exception) { null }
            if (datingSnap != null && datingSnap.exists()) {
                val legacyKeys = listOf("email", "phoneNumber", "certificationPhotoUri", "certificationPhotoBase64", "certificationText")
                legacyKeys.forEach { key ->
                    if (datingSnap.contains(key)) publicStatusPayload[key] = FieldValue.delete()
                }
                datingRef.set(publicStatusPayload, SetOptions.merge()).await()
            }
            true
        } catch (e: Exception) {
            Log.w(TAG, "Error saving certification preview for $userId: ${e.message}")
            false
        }
    }

    suspend fun updateCertificationAdmin(
        userIdOrEmail: String,
        isCertified: Boolean,
        status: String
    ): Result<Unit> {
        if (!com.example.utils.BackgroundEmailHelper.isAuthenticatedSupervisor(auth.currentUser)) {
            return Result.failure(IllegalStateException("Session superviseur Gmail non vérifiée."))
        }
        val rawKey = userIdOrEmail.trim()
        if (rawKey.isBlank()) {
            return Result.failure(IllegalArgumentException("Identifiant utilisateur vide."))
        }
        return try {
            val resolvedIds = mutableSetOf<String>()
            if (!rawKey.contains("@")) {
                resolvedIds.add(rawKey)
            } else {
                val usersSnap = db.collection("users").whereEqualTo("email", rawKey).get().await()
                usersSnap.documents.forEach { resolvedIds.add(it.id) }
            }
            if (resolvedIds.isEmpty()) {
                return Result.failure(IllegalStateException("Aucun compte trouvé pour $rawKey."))
            }

            val privateUpdates = mutableMapOf<String, Any>(
                "isCertifiedMaster" to isCertified,
                "certificationStatus" to status,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (status == "REJECTED") {
                privateUpdates["certificationPhotoUri"] = ""
                privateUpdates["certificationPhotoBase64"] = FieldValue.delete()
                privateUpdates["certificationText"] = ""
            }

            val legacyKeys = listOf("email", "phoneNumber", "certificationPhotoUri", "certificationPhotoBase64", "certificationText")
            for (uid in resolvedIds) {
                db.collection("users").document(uid).set(privateUpdates, SetOptions.merge()).await()
                val datingRef = db.collection("dating_profiles").document(uid)
                val datingSnap = try { datingRef.get().await() } catch (_: Exception) { null }
                if (datingSnap != null && datingSnap.exists()) {
                    val publicUpdates = mutableMapOf<String, Any>(
                        "isCertifiedMaster" to isCertified,
                        "certificationStatus" to status,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    legacyKeys.forEach { key ->
                        if (datingSnap.contains(key)) publicUpdates[key] = FieldValue.delete()
                    }
                    datingRef.set(publicUpdates, SetOptions.merge()).await()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating certification", e)
            Result.failure(e)
        }
    }

    suspend fun updateCertification(userIdOrEmail: String, isCertified: Boolean, status: String): Boolean {
        return updateCertificationAdmin(userIdOrEmail, isCertified, status).isSuccess
    }

    suspend fun sendAdminBroadcast(
        title: String,
        message: String,
        targetUserId: String? = null,
        targetEmail: String? = null
    ): Boolean {
        return try {
            val nowMillis = System.currentTimeMillis()
            val announcement = hashMapOf(
                "id" to "admin_${nowMillis}",
                "title" to title,
                "message" to message,
                "content" to message,
                "targetUserId" to (targetUserId ?: "ALL"),
                "targetEmail" to (targetEmail ?: if (targetUserId?.contains("@") == true) targetUserId else ""),
                "sender" to com.example.utils.BackgroundEmailHelper.DOGDATE_SUPPORT_EMAIL,
                "createdAt" to nowMillis,
                "timestamp" to FieldValue.serverTimestamp()
            )
            db.collection("admin_announcements").add(announcement).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error sending admin announcement", e)
            false
        }
    }

    fun observeAdminAnnouncements(): Flow<List<Map<String, Any>>> = callbackFlow {
        val listener = db.collection("admin_announcements")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing admin announcements", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data?.toMutableMap() ?: return@mapNotNull null
                    data["docId"] = doc.id
                    data
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveParkCheckIn(checkIn: DogWalkCheckIn): Boolean {
        return try {
            val data = mapOf(
                "id" to checkIn.id,
                "userId" to checkIn.userId,
                "humanName" to checkIn.humanName,
                "dogName" to checkIn.dogName,
                "dogBreed" to checkIn.dogBreed,
                "dogPhotoUri" to (checkIn.dogPhotoUri ?: ""),
                "parkName" to checkIn.parkName,
                "latitude" to checkIn.latitude,
                "longitude" to checkIn.longitude,
                "remainingMinutes" to checkIn.remainingMinutes,
                "startedAtMillis" to checkIn.startedAtMillis,
                "expiresAtMillis" to checkIn.expiresAtMillis,
                "note" to checkIn.note,
                "isGoogleLocationVerified" to checkIn.isGoogleLocationVerified,
                "detectedDistanceMeters" to (checkIn.detectedDistanceMeters ?: 0)
            )
            db.collection("park_checkins").document(checkIn.userId).set(data).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving park check-in", e)
            false
        }
    }

    suspend fun deleteParkCheckIn(userId: String): Boolean {
        return try {
            db.collection("park_checkins").document(userId).delete().await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting park check-in", e)
            false
        }
    }

    fun observeParkCheckIns(): Flow<List<DogWalkCheckIn>> = callbackFlow {
        val listener = db.collection("park_checkins")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing park check-ins", error)
                    return@addSnapshotListener
                }
                val now = System.currentTimeMillis()
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val expiresAt = (data["expiresAtMillis"] as? Number)?.toLong() ?: 0L
                    if (expiresAt > 0 && expiresAt < now) {
                        return@mapNotNull null
                    }
                    val remainingMins = if (expiresAt > now) {
                        (((expiresAt - now) / 60000L).toInt()).coerceAtLeast(1)
                    } else {
                        (data["remainingMinutes"] as? Number)?.toInt() ?: 45
                    }
                    DogWalkCheckIn(
                        id = data["id"] as? String ?: doc.id,
                        userId = data["userId"] as? String ?: doc.id,
                        humanName = data["humanName"] as? String ?: "Maître",
                        dogName = data["dogName"] as? String ?: "Toutou",
                        dogBreed = data["dogBreed"] as? String ?: "Chien",
                        dogPhotoUri = (data["dogPhotoUri"] as? String)?.takeIf { it.isNotBlank() },
                        parkName = data["parkName"] as? String ?: "Parc canin",
                        latitude = (data["latitude"] as? Number)?.toDouble() ?: com.example.location.LocationHelper.DEFAULT_FRANCE_LAT,
                        longitude = (data["longitude"] as? Number)?.toDouble() ?: com.example.location.LocationHelper.DEFAULT_FRANCE_LON,
                        remainingMinutes = remainingMins,
                        startedAtMillis = (data["startedAtMillis"] as? Number)?.toLong() ?: now,
                        expiresAtMillis = expiresAt,
                        note = data["note"] as? String ?: "",
                        isGoogleLocationVerified = data["isGoogleLocationVerified"] as? Boolean ?: false,
                        detectedDistanceMeters = (data["detectedDistanceMeters"] as? Number)?.toInt()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveCollectiveWalk(walk: CollectiveWalk): Boolean {
        return try {
            val data = mapOf(
                "id" to walk.id,
                "title" to walk.title,
                "description" to walk.description,
                "locationName" to walk.locationName,
                "sector" to walk.sector,
                "latitude" to walk.latitude,
                "longitude" to walk.longitude,
                "dateTimeDisplay" to walk.dateTimeDisplay,
                "organizerId" to walk.organizerId,
                "organizerName" to walk.organizerName,
                "organizerDogName" to walk.organizerDogName,
                "organizerDogBreed" to walk.organizerDogBreed,
                "maxDogs" to walk.maxDogs,
                "registeredUserIds" to walk.registeredUserIds,
                "registeredDogNames" to walk.registeredDogNames,
                "acceptedRibbons" to walk.acceptedRibbons.map { it.name },
                "isCancelled" to walk.isCancelled,
                "createdAt" to walk.createdAt
            )
            db.collection("collective_walks").document(walk.id).set(data).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving collective walk", e)
            false
        }
    }

    suspend fun joinCollectiveWalk(walkId: String, userId: String, dogName: String): Boolean {
        return try {
            val docRef = db.collection("collective_walks").document(walkId)
            docRef.update(
                "registeredUserIds", FieldValue.arrayUnion(userId),
                "registeredDogNames", FieldValue.arrayUnion(dogName)
            ).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error joining collective walk", e)
            false
        }
    }

    suspend fun leaveCollectiveWalk(walkId: String, userId: String, dogName: String): Boolean {
        return try {
            val docRef = db.collection("collective_walks").document(walkId)
            docRef.update(
                "registeredUserIds", FieldValue.arrayRemove(userId),
                "registeredDogNames", FieldValue.arrayRemove(dogName)
            ).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error leaving collective walk", e)
            false
        }
    }

    fun observeCollectiveWalks(): Flow<List<CollectiveWalk>> = callbackFlow {
        val listener = db.collection("collective_walks")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing collective walks", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val ribbonNames = (data["acceptedRibbons"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                    val ribbons = ribbonNames.mapNotNull { name ->
                        try { YellowRibbonStatus.valueOf(name) } catch (e: Exception) { null }
                    }.ifEmpty {
                        listOf(YellowRibbonStatus.TRES_SOCIABLE, YellowRibbonStatus.SENSIBLE, YellowRibbonStatus.DISTANCE)
                    }

                    CollectiveWalk(
                        id = data["id"] as? String ?: doc.id,
                        title = data["title"] as? String ?: "Balade de meute",
                        description = data["description"] as? String ?: "",
                        locationName = data["locationName"] as? String ?: "Parc canin",
                        sector = data["sector"] as? String ?: "France",
                        latitude = (data["latitude"] as? Number)?.toDouble() ?: com.example.location.LocationHelper.DEFAULT_FRANCE_LAT,
                        longitude = (data["longitude"] as? Number)?.toDouble() ?: com.example.location.LocationHelper.DEFAULT_FRANCE_LON,
                        dateTimeDisplay = data["dateTimeDisplay"] as? String ?: "Aujourd'hui",
                        organizerId = data["organizerId"] as? String ?: "",
                        organizerName = data["organizerName"] as? String ?: "Organisateur",
                        organizerDogName = data["organizerDogName"] as? String ?: "Chien",
                        organizerDogBreed = data["organizerDogBreed"] as? String ?: "Chien",
                        maxDogs = (data["maxDogs"] as? Number)?.toInt() ?: 6,
                        registeredUserIds = (data["registeredUserIds"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                        registeredDogNames = (data["registeredDogNames"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                        acceptedRibbons = ribbons,
                        isCancelled = data["isCancelled"] as? Boolean ?: false,
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun sendCollectiveChatMessage(msg: CollectiveChatMessage): Boolean {
        return try {
            val data = mapOf(
                "id" to msg.id,
                "walkId" to msg.walkId,
                "senderId" to msg.senderId,
                "senderName" to msg.senderName,
                "senderDogName" to msg.senderDogName,
                "text" to msg.text,
                "timestampDisplay" to msg.timestampDisplay,
                "isOrganizer" to msg.isOrganizer,
                "createdAt" to System.currentTimeMillis()
            )
            db.collection("collective_chat_messages").document(msg.id).set(data).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error sending collective chat message", e)
            false
        }
    }

    fun observeCollectiveChatMessages(): Flow<Map<String, List<CollectiveChatMessage>>> = callbackFlow {
        val listener = db.collection("collective_chat_messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing collective chat messages", error)
                    return@addSnapshotListener
                }
                val messages = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    CollectiveChatMessage(
                        id = data["id"] as? String ?: doc.id,
                        walkId = data["walkId"] as? String ?: "",
                        senderId = data["senderId"] as? String ?: "",
                        senderName = data["senderName"] as? String ?: "Participant",
                        senderDogName = data["senderDogName"] as? String ?: "Chien",
                        text = data["text"] as? String ?: "",
                        timestampDisplay = data["timestampDisplay"] as? String ?: "À l'instant",
                        isOrganizer = data["isOrganizer"] as? Boolean ?: false
                    )
                } ?: emptyList()
                val grouped = messages.groupBy { it.walkId }
                trySend(grouped)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveLostDogAlert(alert: LostDogAlert): Boolean {
        return try {
            val data = mapOf(
                "id" to alert.id,
                "dogName" to alert.dogName,
                "breed" to alert.breed,
                "lastSeenSector" to alert.lastSeenSector,
                "lastSeenTimeDisplay" to alert.lastSeenTimeDisplay,
                "description" to alert.description,
                "distinctiveSigns" to alert.distinctiveSigns,
                "photoUri" to (alert.photoUri ?: ""),
                "ownerName" to alert.ownerName,
                "ownerPhone" to alert.ownerPhone,
                "isUrgent" to alert.isUrgent,
                "isFound" to alert.isFound,
                "alertType" to alert.alertType.name,
                "radiusKm" to alert.radiusKm,
                "createdAt" to alert.createdAt
            )
            db.collection("lost_dog_alerts").document(alert.id).set(data).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving lost dog alert", e)
            false
        }
    }

    fun observeLostDogAlerts(): Flow<List<LostDogAlert>> = callbackFlow {
        val listener = db.collection("lost_dog_alerts")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing lost dog alerts", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val typeStr = data["alertType"] as? String ?: LostOrFoundType.PERDU.name
                    val alertType = LostOrFoundType.entries.firstOrNull { it.name == typeStr } ?: LostOrFoundType.PERDU
                    LostDogAlert(
                        id = data["id"] as? String ?: doc.id,
                        dogName = data["dogName"] as? String ?: "Chien",
                        breed = data["breed"] as? String ?: "",
                        lastSeenSector = data["lastSeenSector"] as? String ?: "France",
                        lastSeenTimeDisplay = data["lastSeenTimeDisplay"] as? String ?: "Aujourd'hui",
                        description = data["description"] as? String ?: "",
                        distinctiveSigns = data["distinctiveSigns"] as? String ?: "",
                        photoUri = (data["photoUri"] as? String)?.takeIf { it.isNotBlank() },
                        ownerName = data["ownerName"] as? String ?: "Propriétaire",
                        ownerPhone = data["ownerPhone"] as? String ?: "",
                        isUrgent = data["isUrgent"] as? Boolean ?: true,
                        isFound = data["isFound"] as? Boolean ?: false,
                        alertType = alertType,
                        radiusKm = (data["radiusKm"] as? Number)?.toDouble() ?: 5.0,
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                }?.sortedByDescending { it.createdAt } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveModerationReport(report: ModerationReport): Boolean {
        return try {
            val data = mapOf(
                "id" to report.id,
                "reportedUserId" to report.reportedUserId,
                "reportedUserName" to report.reportedUserName,
                "reportedDogName" to report.reportedDogName,
                "reporterId" to report.reporterId,
                "reporterName" to report.reporterName,
                "reason" to report.reason,
                "details" to report.details,
                "status" to report.status,
                "timestampMillis" to report.timestampMillis,
                "aiRecommendation" to (report.aiRecommendation ?: ""),
                "actionTaken" to (report.actionTaken ?: "")
            )
            db.collection("moderation_reports").document(report.id).set(data).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving moderation report", e)
            false
        }
    }

    suspend fun updateModerationReport(reportId: String, status: String, actionTaken: String, aiAdvice: String? = null): Boolean {
        return try {
            val updates = mutableMapOf<String, Any>(
                "status" to status,
                "actionTaken" to actionTaken
            )
            if (aiAdvice != null) updates["aiRecommendation"] = aiAdvice
            db.collection("moderation_reports").document(reportId).set(updates, SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error updating moderation report", e)
            false
        }
    }

    fun observeModerationReports(): Flow<List<ModerationReport>> = callbackFlow {
        val listener = db.collection("moderation_reports")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing moderation reports", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    ModerationReport(
                        id = data["id"] as? String ?: doc.id,
                        reportedUserId = data["reportedUserId"] as? String ?: "",
                        reportedUserName = data["reportedUserName"] as? String ?: "Utilisateur",
                        reportedDogName = data["reportedDogName"] as? String ?: "",
                        reporterId = data["reporterId"] as? String ?: "",
                        reporterName = data["reporterName"] as? String ?: "Utilisateur",
                        reason = data["reason"] as? String ?: "COMPORTEMENT_INAPPROPRIE",
                        details = data["details"] as? String ?: "",
                        status = data["status"] as? String ?: "PENDING",
                        timestampMillis = (data["timestampMillis"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                        aiRecommendation = (data["aiRecommendation"] as? String)?.takeIf { it.isNotBlank() },
                        actionTaken = (data["actionTaken"] as? String)?.takeIf { it.isNotBlank() }
                    )
                }?.sortedByDescending { it.timestampMillis } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun banUser(
        userId: String,
        reason: String,
        knownEmail: String = "",
        knownPhone: String = ""
    ): Boolean {
        return try {
            var resolvedEmail = knownEmail
            var resolvedPhone = knownPhone
            if (userId.isNotBlank() && (resolvedEmail.isBlank() || resolvedPhone.isBlank())) {
                try {
                    val userSnap = db.collection("users").document(userId).get().await()
                    if (userSnap.exists()) {
                        if (resolvedEmail.isBlank()) resolvedEmail = userSnap.getString("email").orEmpty()
                        if (resolvedPhone.isBlank()) resolvedPhone = userSnap.getString("phoneNumber").orEmpty()
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Impossible de lire /users/$userId avant bannissement: ${e.message}")
                }
            }

            val normEmail = BanIdentifierHelper.normalizeEmail(resolvedEmail)
            val normPhone = BanIdentifierHelper.normalizePhoneNumber(resolvedPhone)
            val bannedAt = System.currentTimeMillis()
            val cleanReason = reason.trim().ifBlank { "Bannissement définitif suite à un signalement confirmé." }

            if (userId.isNotBlank()) {
                db.collection("banned_users").document(userId).set(
                    mapOf(
                        "userId" to userId,
                        "email" to normEmail,
                        "phoneNumber" to normPhone,
                        "reason" to cleanReason,
                        "bannedAt" to bannedAt
                    )
                ).await()
            }

            if (normEmail.isNotBlank()) {
                val emailHash = BanIdentifierHelper.hashIdentifier("email", normEmail)
                if (emailHash.isNotBlank()) {
                    db.collection("banned_identifiers").document(emailHash).set(
                        mapOf(
                            "idHash" to emailHash,
                            "type" to "EMAIL",
                            "userId" to userId,
                            "reason" to cleanReason,
                            "bannedAt" to bannedAt
                        )
                    ).await()
                }
            }

            if (normPhone.isNotBlank()) {
                val phoneHash = BanIdentifierHelper.hashIdentifier("phone", normPhone)
                if (phoneHash.isNotBlank()) {
                    db.collection("banned_identifiers").document(phoneHash).set(
                        mapOf(
                            "idHash" to phoneHash,
                            "type" to "PHONE",
                            "userId" to userId,
                            "reason" to cleanReason,
                            "bannedAt" to bannedAt
                        )
                    ).await()
                }
            }

            if (userId.isNotBlank()) {
                try {
                    db.collection("surveillance_profiles").document(userId).delete().await()
                } catch (_: Exception) {}
                deleteUserProfile(userId)
            }
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error banning user", e)
            false
        }
    }

    suspend fun checkIfBanned(
        userId: String? = null,
        email: String? = null,
        phoneNumber: String? = null
    ): BannedAccountStatus? {
        return try {
            val cleanUid = userId?.trim().orEmpty()
            if (cleanUid.isNotBlank() && auth.currentUser?.uid == cleanUid) {
                try {
                    val uidDoc = db.collection("banned_users").document(cleanUid).get().await()
                    if (uidDoc.exists()) {
                        return BannedAccountStatus(
                            isBanned = true,
                            reason = uidDoc.getString("reason") ?: "Compte banni définitivement",
                            bannedAtMillis = uidDoc.getLong("bannedAt") ?: 0L,
                            matchedBy = "UID"
                        )
                    }
                } catch (_: Exception) {}
            }

            val normEmail = BanIdentifierHelper.normalizeEmail(email.orEmpty())
            if (normEmail.isNotBlank() && auth.currentUser != null) {
                val emailHash = BanIdentifierHelper.hashIdentifier("email", normEmail)
                if (emailHash.isNotBlank()) {
                    try {
                        val doc = db.collection("banned_identifiers").document(emailHash).get().await()
                        if (doc.exists()) {
                            return BannedAccountStatus(
                                isBanned = true,
                                reason = doc.getString("reason") ?: "Adresse e-mail bannie définitivement",
                                bannedAtMillis = doc.getLong("bannedAt") ?: 0L,
                                matchedBy = "EMAIL"
                            )
                        }
                    } catch (_: Exception) {}
                }
            }

            val normPhone = BanIdentifierHelper.normalizePhoneNumber(phoneNumber.orEmpty())
            if (normPhone.isNotBlank() && auth.currentUser != null) {
                val phoneHash = BanIdentifierHelper.hashIdentifier("phone", normPhone)
                if (phoneHash.isNotBlank()) {
                    try {
                        val doc = db.collection("banned_identifiers").document(phoneHash).get().await()
                        if (doc.exists()) {
                            return BannedAccountStatus(
                                isBanned = true,
                                reason = doc.getString("reason") ?: "Numéro de téléphone banni définitivement",
                                bannedAtMillis = doc.getLong("bannedAt") ?: 0L,
                                matchedBy = "PHONE"
                            )
                        }
                    } catch (_: Exception) {}
                }
            }
            null
        } catch (e: Exception) {
            Log.w(TAG, "Error checking ban status", e)
            null
        }
    }

    suspend fun updateUserPlanAdmin(
        userIdOrEmail: String,
        isProAccount: Boolean,
        isProSubscribed: Boolean,
        isPremium: Boolean,
        businessName: String? = null
    ): Result<Unit> {
        if (!com.example.utils.BackgroundEmailHelper.isAuthenticatedSupervisor(auth.currentUser)) {
            return Result.failure(IllegalStateException("Session superviseur Gmail non vérifiée."))
        }
        val rawKey = userIdOrEmail.trim()
        if (rawKey.isBlank()) {
            return Result.failure(IllegalArgumentException("Identifiant utilisateur vide."))
        }
        return try {
            val targetIds = mutableSetOf<String>()
            if (rawKey.contains("@")) {
                val usersSnap = db.collection("users").whereEqualTo("email", rawKey).get().await()
                usersSnap.documents.forEach { targetIds.add(it.id) }
            } else {
                targetIds.add(rawKey)
            }
            if (targetIds.isEmpty()) {
                return Result.failure(IllegalStateException("Aucun compte trouvé pour $rawKey."))
            }

            val effectiveProAccount = isProAccount || isProSubscribed
            val productId = when {
                isProSubscribed && isPremium -> "${SubscriptionCatalog.SKU_PRO_MONTHLY},${SubscriptionCatalog.SKU_PREMIUM_MONTHLY}"
                isProSubscribed -> SubscriptionCatalog.SKU_PRO_MONTHLY
                isPremium -> SubscriptionCatalog.SKU_PREMIUM_MONTHLY
                else -> ""
            }
            val userUpdates = mutableMapOf<String, Any>(
                "isProAccount" to effectiveProAccount,
                "isProSubscribed" to isProSubscribed,
                "isPremium" to isPremium,
                "subscriptionProductId" to productId,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val publicUpdates = mutableMapOf<String, Any>(
                "isProAccount" to effectiveProAccount,
                "isProSubscribed" to isProSubscribed,
                "isPremium" to isPremium,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (businessName != null) {
                val cleanBiz = businessName.trim()
                userUpdates["proBusinessName"] = cleanBiz
                publicUpdates["proBusinessName"] = cleanBiz
            }

            val legacyKeys = listOf("email", "phoneNumber", "certificationPhotoUri", "certificationPhotoBase64", "certificationText")
            for (uid in targetIds) {
                db.collection("users").document(uid).set(userUpdates, SetOptions.merge()).await()
                val datingRef = db.collection("dating_profiles").document(uid)
                val datingSnap = try {
                    datingRef.get().await()
                } catch (_: Exception) {
                    null
                }
                if (datingSnap != null && datingSnap.exists()) {
                    val scrubbedPublicUpdates = publicUpdates.toMutableMap()
                    legacyKeys.forEach { key ->
                        if (datingSnap.contains(key)) scrubbedPublicUpdates[key] = FieldValue.delete()
                    }
                    datingRef.set(scrubbedPublicUpdates, SetOptions.merge()).await()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating user plan via admin", e)
            Result.failure(e)
        }
    }

    suspend fun updateProAccountStatus(userId: String, isPro: Boolean, businessName: String): Boolean {
        return try {
            val updates = mapOf(
                "isProAccount" to isPro,
                "proBusinessName" to businessName.trim(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(userId).set(updates, SetOptions.merge()).await()
            try {
                val datingRef = db.collection("dating_profiles").document(userId)
                if (datingRef.get().await().exists()) {
                    datingRef.set(updates, SetOptions.merge()).await()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Sync dating_profiles Pro status skipped for $userId", e)
            }
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error updating Pro account status", e)
            false
        }
    }

    suspend fun updateSubscriptionStatus(
        userId: String,
        isPremium: Boolean,
        isProSubscribed: Boolean,
        productId: String,
        expiresAtMillis: Long = 0L
    ): Boolean {
        return try {
            val updates = mapOf(
                "isPremium" to isPremium,
                "isProSubscribed" to isProSubscribed,
                "subscriptionProductId" to productId,
                "subscriptionExpiresAtMillis" to expiresAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(userId).set(updates, SetOptions.merge()).await()
            try {
                val datingRef = db.collection("dating_profiles").document(userId)
                if (datingRef.get().await().exists()) {
                    val publicUpdates = mapOf(
                        "isPremium" to isPremium,
                        "isProSubscribed" to isProSubscribed,
                        "isProAccount" to isProSubscribed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    datingRef.set(publicUpdates, SetOptions.merge()).await()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Sync dating_profiles subscription skipped for $userId", e)
            }
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error updating subscription status", e)
            false
        }
    }

    suspend fun savePetSittingOffer(offer: PetSittingOffer): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to offer.id,
                "providerId" to offer.providerId,
                "providerName" to offer.providerName,
                "providerEmail" to offer.providerEmail,
                "providerPhone" to offer.providerPhone,
                "businessName" to offer.businessName,
                "isCertifiedPro" to offer.isCertifiedPro,
                "serviceType" to offer.serviceType.name,
                "title" to offer.title,
                "description" to offer.description,
                "sector" to offer.sector,
                "priceDisplay" to offer.priceDisplay,
                "availabilityDisplay" to offer.availabilityDisplay,
                "acceptedDogSizes" to offer.acceptedDogSizes,
                "priceWalk30Min" to offer.priceWalk30Min,
                "priceHomeVisit" to offer.priceHomeVisit,
                "priceHomeSitting" to offer.priceHomeSitting,
                "availableTimeSlots" to offer.availableTimeSlots,
                "isActive" to offer.isActive,
                "isPriorityPro" to offer.isPriorityPro,
                "createdAt" to offer.createdAt
            )
            db.collection("pet_sitting_offers").document(offer.id).set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving pet-sitting offer", e)
            Result.failure(e)
        }
    }

    suspend fun togglePetSittingOfferActive(offerId: String, isActive: Boolean): Result<Unit> {
        return try {
            db.collection("pet_sitting_offers").document(offerId)
                .set(mapOf("isActive" to isActive), SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error toggling pet-sitting offer status", e)
            Result.failure(e)
        }
    }

    suspend fun deletePetSittingOffer(offerId: String): Result<Unit> {
        return try {
            db.collection("pet_sitting_offers").document(offerId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting pet-sitting offer", e)
            Result.failure(e)
        }
    }

    fun observePetSittingOffers(): Flow<List<PetSittingOffer>> = callbackFlow {
        val listener = db.collection("pet_sitting_offers")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing pet-sitting offers", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val typeName = data["serviceType"] as? String ?: PetSittingServiceType.GARDE_DOMICILE.name
                    val serviceType = PetSittingServiceType.entries.firstOrNull { it.name == typeName }
                        ?: PetSittingServiceType.GARDE_DOMICILE
                    val sizes = (data["acceptedDogSizes"] as? List<*>)?.filterIsInstance<String>()
                        ?.ifEmpty { listOf("Petit", "Moyen", "Grand") }
                        ?: listOf("Petit", "Moyen", "Grand")
                    val slots = (data["availableTimeSlots"] as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                    PetSittingOffer(
                        id = data["id"] as? String ?: doc.id,
                        providerId = data["providerId"] as? String ?: "",
                        providerName = data["providerName"] as? String ?: "Pro DogDate",
                        providerEmail = data["providerEmail"] as? String ?: "",
                        providerPhone = data["providerPhone"] as? String ?: "",
                        businessName = data["businessName"] as? String ?: "",
                        isCertifiedPro = data["isCertifiedPro"] as? Boolean ?: false,
                        serviceType = serviceType,
                        title = data["title"] as? String ?: "Service de pet-sitting",
                        description = data["description"] as? String ?: "",
                        sector = data["sector"] as? String ?: "France",
                        priceDisplay = data["priceDisplay"] as? String ?: "Sur devis",
                        availabilityDisplay = data["availabilityDisplay"] as? String ?: "À convenir",
                        acceptedDogSizes = sizes,
                        priceWalk30Min = data["priceWalk30Min"] as? String ?: "",
                        priceHomeVisit = data["priceHomeVisit"] as? String ?: "",
                        priceHomeSitting = data["priceHomeSitting"] as? String ?: "",
                        availableTimeSlots = slots,
                        isActive = data["isActive"] as? Boolean ?: true,
                        isPriorityPro = data["isPriorityPro"] as? Boolean ?: false,
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    // ==========================================
    // FLASH WALK, RÉACTIONS PHOTO, AVIS ITINÉRAIRES, CLUBS, TROC, SOLIDAIRE, RAPPORTS PRO
    // ==========================================

    suspend fun updateFlashWalkStatus(userId: String, expiresAtMillis: Long, note: String): Boolean {
        return try {
            val updates = mapOf(
                "flashWalkExpiresAtMillis" to expiresAtMillis,
                "flashWalkNote" to note,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(userId).set(updates, SetOptions.merge()).await()
            try {
                db.collection("dating_profiles").document(userId).set(updates, SetOptions.merge()).await()
            } catch (_: Exception) {}
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error updating Flash Walk status", e)
            false
        }
    }

    suspend fun savePhotoReaction(reaction: PhotoDetailReaction): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to reaction.id,
                "targetProfileId" to reaction.targetProfileId,
                "targetPhotoLabel" to reaction.targetPhotoLabel,
                "emoji" to reaction.emoji,
                "comment" to reaction.comment,
                "authorId" to reaction.authorId,
                "authorName" to reaction.authorName,
                "createdAt" to reaction.createdAt
            )
            db.collection("photo_reactions").document(reaction.id).set(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving photo reaction", e)
            Result.failure(e)
        }
    }

    fun observePhotoReactions(): Flow<List<PhotoDetailReaction>> = callbackFlow {
        val listener = db.collection("photo_reactions")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing photo reactions", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    PhotoDetailReaction(
                        id = data["id"] as? String ?: doc.id,
                        targetProfileId = data["targetProfileId"] as? String ?: "",
                        targetPhotoLabel = data["targetPhotoLabel"] as? String ?: "Photo",
                        emoji = data["emoji"] as? String ?: "❤️",
                        comment = data["comment"] as? String ?: "",
                        authorId = data["authorId"] as? String ?: "",
                        authorName = data["authorName"] as? String ?: "Membre",
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveWalkRouteReview(review: WalkRouteReview): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to review.id,
                "routeId" to review.routeId,
                "authorName" to review.authorName,
                "rating" to review.rating,
                "mudLevel" to review.mudLevel,
                "comment" to review.comment,
                "createdAt" to review.createdAt
            )
            db.collection("route_reviews").document(review.id).set(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving route review", e)
            Result.failure(e)
        }
    }

    fun observeWalkRouteReviews(): Flow<List<WalkRouteReview>> = callbackFlow {
        val listener = db.collection("route_reviews")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing route reviews", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    WalkRouteReview(
                        id = data["id"] as? String ?: doc.id,
                        routeId = data["routeId"] as? String ?: "",
                        authorName = data["authorName"] as? String ?: "Membre DogDate",
                        rating = (data["rating"] as? Number)?.toInt() ?: 5,
                        mudLevel = data["mudLevel"] as? String ?: "Sec",
                        comment = data["comment"] as? String ?: "",
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveClubMembership(club: AffinityClub): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to club.id,
                "name" to club.name,
                "emoji" to club.emoji,
                "description" to club.description,
                "categoryLabel" to club.categoryLabel,
                "memberIds" to club.memberIds
            )
            db.collection("affinity_clubs").document(club.id).set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving club membership", e)
            Result.failure(e)
        }
    }

    fun observeAffinityClubs(): Flow<List<AffinityClub>> = callbackFlow {
        val listener = db.collection("affinity_clubs")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing affinity clubs", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    AffinityClub(
                        id = data["id"] as? String ?: doc.id,
                        name = data["name"] as? String ?: return@mapNotNull null,
                        emoji = data["emoji"] as? String ?: "🐾",
                        description = data["description"] as? String ?: "",
                        categoryLabel = data["categoryLabel"] as? String ?: "Club",
                        memberIds = (data["memberIds"] as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveClubPost(post: ClubPost): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to post.id,
                "clubId" to post.clubId,
                "authorId" to post.authorId,
                "authorName" to post.authorName,
                "dogName" to post.dogName,
                "text" to post.text,
                "createdAtDisplay" to post.createdAtDisplay,
                "createdAt" to post.createdAt
            )
            db.collection("club_posts").document(post.id).set(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving club post", e)
            Result.failure(e)
        }
    }

    fun observeClubPosts(): Flow<List<ClubPost>> = callbackFlow {
        val listener = db.collection("club_posts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing club posts", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    ClubPost(
                        id = data["id"] as? String ?: doc.id,
                        clubId = data["clubId"] as? String ?: "",
                        authorId = data["authorId"] as? String ?: "",
                        authorName = data["authorName"] as? String ?: "Membre",
                        dogName = data["dogName"] as? String ?: "",
                        text = data["text"] as? String ?: "",
                        createdAtDisplay = data["createdAtDisplay"] as? String ?: "Aujourd'hui",
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveAccessorySwap(item: AccessorySwapItem): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to item.id,
                "sellerId" to item.sellerId,
                "sellerName" to item.sellerName,
                "sellerPhone" to item.sellerPhone,
                "title" to item.title,
                "category" to item.category,
                "condition" to item.condition,
                "priceLabel" to item.priceLabel,
                "isFreeDonation" to item.isFreeDonation,
                "sector" to item.sector,
                "description" to item.description,
                "photoUri" to (item.photoUri ?: ""),
                "isClaimed" to item.isClaimed,
                "claimedByName" to item.claimedByName,
                "createdAt" to item.createdAt
            )
            db.collection("accessory_swaps").document(item.id).set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving accessory swap", e)
            Result.failure(e)
        }
    }

    fun observeAccessorySwaps(): Flow<List<AccessorySwapItem>> = callbackFlow {
        val listener = db.collection("accessory_swaps")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing accessory swaps", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    AccessorySwapItem(
                        id = data["id"] as? String ?: doc.id,
                        sellerId = data["sellerId"] as? String ?: "",
                        sellerName = data["sellerName"] as? String ?: "Voisin",
                        sellerPhone = data["sellerPhone"] as? String ?: "",
                        title = data["title"] as? String ?: "",
                        category = data["category"] as? String ?: "Autre",
                        condition = data["condition"] as? String ?: "Bon état",
                        priceLabel = data["priceLabel"] as? String ?: "Gratuit (Don)",
                        isFreeDonation = data["isFreeDonation"] as? Boolean ?: true,
                        sector = data["sector"] as? String ?: "France",
                        description = data["description"] as? String ?: "",
                        photoUri = (data["photoUri"] as? String)?.takeIf { it.isNotBlank() },
                        isClaimed = data["isClaimed"] as? Boolean ?: false,
                        claimedByName = data["claimedByName"] as? String ?: "",
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveSolidarityWalk(event: SolidarityWalkEvent): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to event.id,
                "shelterName" to event.shelterName,
                "title" to event.title,
                "dateTimeDisplay" to event.dateTimeDisplay,
                "location" to event.location,
                "description" to event.description,
                "openToPetlessMembers" to event.openToPetlessMembers,
                "participantIds" to event.participantIds
            )
            db.collection("solidarity_walks").document(event.id).set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving solidarity walk", e)
            Result.failure(e)
        }
    }

    fun observeSolidarityWalks(): Flow<List<SolidarityWalkEvent>> = callbackFlow {
        val listener = db.collection("solidarity_walks")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing solidarity walks", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    SolidarityWalkEvent(
                        id = data["id"] as? String ?: doc.id,
                        shelterName = data["shelterName"] as? String ?: "Refuge local",
                        title = data["title"] as? String ?: return@mapNotNull null,
                        dateTimeDisplay = data["dateTimeDisplay"] as? String ?: "",
                        location = data["location"] as? String ?: "France",
                        description = data["description"] as? String ?: "",
                        openToPetlessMembers = data["openToPetlessMembers"] as? Boolean ?: true,
                        participantIds = (data["participantIds"] as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveLiveSittingReport(report: LiveSittingReport): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to report.id,
                "offerId" to report.offerId,
                "sitterId" to report.sitterId,
                "sitterName" to report.sitterName,
                "dogName" to report.dogName,
                "mealTaken" to report.mealTaken,
                "walkDone" to report.walkDone,
                "pottyOk" to report.pottyOk,
                "moodNote" to report.moodNote,
                "photoUri" to (report.photoUri ?: ""),
                "timestampDisplay" to report.timestampDisplay,
                "createdAt" to report.createdAt
            )
            db.collection("live_sitting_reports").document(report.id).set(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving live sitting report", e)
            Result.failure(e)
        }
    }

    fun observeLiveSittingReports(): Flow<List<LiveSittingReport>> = callbackFlow {
        val listener = db.collection("live_sitting_reports")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing live sitting reports", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    LiveSittingReport(
                        id = data["id"] as? String ?: doc.id,
                        offerId = data["offerId"] as? String ?: "",
                        sitterId = data["sitterId"] as? String ?: "",
                        sitterName = data["sitterName"] as? String ?: "Pet-Sitter Pro",
                        dogName = data["dogName"] as? String ?: "Toutou",
                        mealTaken = data["mealTaken"] as? Boolean ?: true,
                        walkDone = data["walkDone"] as? Boolean ?: true,
                        pottyOk = data["pottyOk"] as? Boolean ?: true,
                        moodNote = data["moodNote"] as? String ?: "",
                        photoUri = (data["photoUri"] as? String)?.takeIf { it.isNotBlank() },
                        timestampDisplay = data["timestampDisplay"] as? String ?: "À l'instant",
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveRecommendedProfessional(pro: DogProfessional): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to pro.id,
                "name" to pro.name,
                "category" to pro.category,
                "sector" to pro.sector,
                "rating" to pro.rating,
                "reviewCount" to pro.reviewCount,
                "phone" to pro.phone,
                "address" to pro.address,
                "description" to pro.description,
                "tags" to pro.tags,
                "isCertifiedDogDate" to pro.isCertifiedDogDate,
                "recommendedByName" to pro.recommendedByName
            )
            db.collection("local_professionals").document(pro.id).set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving local professional", e)
            Result.failure(e)
        }
    }

    fun observeRecommendedProfessionals(): Flow<List<DogProfessional>> = callbackFlow {
        val listener = db.collection("local_professionals")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing local professionals", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    DogProfessional(
                        id = data["id"] as? String ?: doc.id,
                        name = data["name"] as? String ?: return@mapNotNull null,
                        category = data["category"] as? String ?: "Vétérinaire",
                        sector = data["sector"] as? String ?: "France",
                        rating = (data["rating"] as? Number)?.toFloat() ?: 4.8f,
                        reviewCount = (data["reviewCount"] as? Number)?.toInt() ?: 1,
                        phone = data["phone"] as? String ?: "",
                        address = data["address"] as? String ?: "France",
                        description = data["description"] as? String ?: "",
                        tags = (data["tags"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                        isCertifiedDogDate = data["isCertifiedDogDate"] as? Boolean ?: true,
                        recommendedByName = data["recommendedByName"] as? String ?: "Membre DogDate"
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    // ==========================================
    // CARNET DE RDV PRO (PRO APPOINTMENTS)
    // ==========================================

    suspend fun saveProAppointment(appointment: ProAppointment): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to appointment.id,
                "proId" to appointment.proId,
                "proName" to appointment.proName,
                "proBusinessName" to appointment.proBusinessName,
                "clientId" to appointment.clientId,
                "clientName" to appointment.clientName,
                "clientPhone" to appointment.clientPhone,
                "dogName" to appointment.dogName,
                "dogBreed" to appointment.dogBreed,
                "serviceType" to appointment.serviceType.name,
                "dateDisplay" to appointment.dateDisplay,
                "timeSlot" to appointment.timeSlot,
                "sector" to appointment.sector,
                "priceLabel" to appointment.priceLabel,
                "notes" to appointment.notes,
                "status" to appointment.status.name,
                "liveReportSent" to appointment.liveReportSent,
                "passportSummary" to appointment.passportSummary,
                "clientConfirmedContract" to appointment.clientConfirmedContract,
                "emergencyVetAuthorized" to appointment.emergencyVetAuthorized,
                "reviewSubmitted" to appointment.reviewSubmitted,
                "createdAt" to appointment.createdAt
            )
            db.collection("pro_appointments").document(appointment.id).set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving pro appointment", e)
            Result.failure(e)
        }
    }

    suspend fun updateProAppointmentStatus(appointmentId: String, status: ProAppointmentStatus): Result<Unit> {
        return try {
            db.collection("pro_appointments").document(appointmentId)
                .set(mapOf("status" to status.name), SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating pro appointment status", e)
            Result.failure(e)
        }
    }

    suspend fun deleteProAppointment(appointmentId: String): Result<Unit> {
        return try {
            db.collection("pro_appointments").document(appointmentId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting pro appointment", e)
            Result.failure(e)
        }
    }

    fun observeProAppointments(
        userId: String,
        isPro: Boolean,
        isAdmin: Boolean
    ): Flow<List<ProAppointment>> = callbackFlow {
        val query = when {
            isAdmin -> db.collection("pro_appointments")
            isPro -> db.collection("pro_appointments").whereEqualTo("proId", userId)
            else -> db.collection("pro_appointments").whereEqualTo("clientId", userId)
        }
        val listener = query
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing pro appointments", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val svcName = data["serviceType"] as? String ?: PetSittingServiceType.PROMENADE_PRO.name
                    val serviceType = PetSittingServiceType.entries.firstOrNull { it.name == svcName }
                        ?: PetSittingServiceType.PROMENADE_PRO
                    val statusName = data["status"] as? String ?: ProAppointmentStatus.CONFIRME.name
                    val status = ProAppointmentStatus.entries.firstOrNull { it.name == statusName }
                        ?: ProAppointmentStatus.CONFIRME
                    ProAppointment(
                        id = data["id"] as? String ?: doc.id,
                        proId = data["proId"] as? String ?: "",
                        proName = data["proName"] as? String ?: "",
                        proBusinessName = data["proBusinessName"] as? String ?: "",
                        clientId = data["clientId"] as? String ?: "",
                        clientName = data["clientName"] as? String ?: "Client DogDate",
                        clientPhone = data["clientPhone"] as? String ?: "",
                        dogName = data["dogName"] as? String ?: "Toutou",
                        dogBreed = data["dogBreed"] as? String ?: "",
                        serviceType = serviceType,
                        dateDisplay = data["dateDisplay"] as? String ?: "",
                        timeSlot = data["timeSlot"] as? String ?: "",
                        sector = data["sector"] as? String ?: "France",
                        priceLabel = data["priceLabel"] as? String ?: "",
                        notes = data["notes"] as? String ?: "",
                        status = status,
                        liveReportSent = data["liveReportSent"] as? Boolean ?: false,
                        passportSummary = data["passportSummary"] as? String ?: "",
                        clientConfirmedContract = data["clientConfirmedContract"] as? Boolean ?: false,
                        emergencyVetAuthorized = data["emergencyVetAuthorized"] as? Boolean ?: false,
                        reviewSubmitted = data["reviewSubmitted"] as? Boolean ?: false,
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                }?.sortedByDescending { it.createdAt } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    // ==========================================
    // WAZE DES MAÎTRES, SONDAGES, ALBUMS, CO-BALADES & AVIS PRO
    // ==========================================

    suspend fun saveWazeMapReport(report: WazeMapReport): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to report.id,
                "type" to report.type.name,
                "locationName" to report.locationName,
                "sector" to report.sector,
                "note" to report.note,
                "reporterName" to report.reporterName,
                "confirmations" to report.confirmations,
                "timestampDisplay" to report.timestampDisplay,
                "createdAt" to report.createdAt
            )
            db.collection("waze_map_reports").document(report.id).set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving waze report", e)
            Result.failure(e)
        }
    }

    suspend fun confirmWazeMapReport(reportId: String): Result<Unit> {
        return try {
            db.collection("waze_map_reports").document(reportId)
                .update("confirmations", com.google.firebase.firestore.FieldValue.increment(1)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error confirming waze report", e)
            Result.failure(e)
        }
    }

    fun observeWazeMapReports(): Flow<List<WazeMapReport>> = callbackFlow {
        val listener = db.collection("waze_map_reports")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val typeName = data["type"] as? String ?: WazeReportType.MUDDY_FIELD.name
                    val type = WazeReportType.entries.firstOrNull { it.name == typeName } ?: WazeReportType.MUDDY_FIELD
                    WazeMapReport(
                        id = data["id"] as? String ?: doc.id,
                        type = type,
                        locationName = data["locationName"] as? String ?: "Parc local",
                        sector = data["sector"] as? String ?: "France",
                        note = data["note"] as? String ?: "",
                        reporterName = data["reporterName"] as? String ?: "Membre",
                        confirmations = (data["confirmations"] as? Number)?.toInt() ?: 1,
                        timestampDisplay = data["timestampDisplay"] as? String ?: "Récent",
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveWalkPoll(poll: WalkPoll): Result<Unit> {
        return try {
            val serializedOptions = poll.options.map { opt ->
                mapOf(
                    "id" to opt.id,
                    "label" to opt.label,
                    "voterIds" to opt.voterIds
                )
            }
            val data = mapOf(
                "id" to poll.id,
                "walkId" to poll.walkId,
                "question" to poll.question,
                "authorName" to poll.authorName,
                "options" to serializedOptions,
                "createdAt" to poll.createdAt
            )
            db.collection("walk_polls").document(poll.id).set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving walk poll", e)
            Result.failure(e)
        }
    }

    fun observeWalkPolls(): Flow<List<WalkPoll>> = callbackFlow {
        val listener = db.collection("walk_polls")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    @Suppress("UNCHECKED_CAST")
                    val rawOpts = data["options"] as? List<Map<String, Any>> ?: emptyList()
                    val opts = rawOpts.map { m ->
                        @Suppress("UNCHECKED_CAST")
                        WalkPollOption(
                            id = m["id"] as? String ?: "",
                            label = m["label"] as? String ?: "",
                            voterIds = m["voterIds"] as? List<String> ?: emptyList()
                        )
                    }
                    WalkPoll(
                        id = data["id"] as? String ?: doc.id,
                        walkId = data["walkId"] as? String ?: "",
                        question = data["question"] as? String ?: "",
                        authorName = data["authorName"] as? String ?: "Organisateur",
                        options = opts,
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveSharedWalkPhoto(photo: SharedWalkPhoto): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to photo.id,
                "walkId" to photo.walkId,
                "walkTitle" to photo.walkTitle,
                "authorName" to photo.authorName,
                "dogName" to photo.dogName,
                "photoUri" to photo.photoUri,
                "caption" to photo.caption,
                "timestampDisplay" to photo.timestampDisplay,
                "createdAt" to photo.createdAt
            )
            db.collection("shared_walk_photos").document(photo.id).set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving shared walk photo", e)
            Result.failure(e)
        }
    }

    fun observeSharedWalkPhotos(): Flow<List<SharedWalkPhoto>> = callbackFlow {
        val listener = db.collection("shared_walk_photos")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    SharedWalkPhoto(
                        id = data["id"] as? String ?: doc.id,
                        walkId = data["walkId"] as? String ?: "",
                        walkTitle = data["walkTitle"] as? String ?: "Balade DogDate",
                        authorName = data["authorName"] as? String ?: "Membre",
                        dogName = data["dogName"] as? String ?: "",
                        photoUri = data["photoUri"] as? String ?: "",
                        caption = data["caption"] as? String ?: "",
                        timestampDisplay = data["timestampDisplay"] as? String ?: "Récent",
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveNeighborhoodCoWalk(request: NeighborhoodCoWalkRequest): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to request.id,
                "requesterId" to request.requesterId,
                "requesterName" to request.requesterName,
                "reasonBadge" to request.reasonBadge,
                "dogName" to request.dogName,
                "dogBreed" to request.dogBreed,
                "dogSize" to request.dogSize,
                "sector" to request.sector,
                "scheduleText" to request.scheduleText,
                "notes" to request.notes,
                "helperId" to request.helperId,
                "helperName" to request.helperName,
                "isMatched" to request.isMatched,
                "createdAt" to request.createdAt
            )
            db.collection("neighborhood_cowalks").document(request.id).set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving neighborhood cowalk", e)
            Result.failure(e)
        }
    }

    fun observeNeighborhoodCoWalks(): Flow<List<NeighborhoodCoWalkRequest>> = callbackFlow {
        val listener = db.collection("neighborhood_cowalks")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    NeighborhoodCoWalkRequest(
                        id = data["id"] as? String ?: doc.id,
                        requesterId = data["requesterId"] as? String ?: "",
                        requesterName = data["requesterName"] as? String ?: "Maître",
                        reasonBadge = data["reasonBadge"] as? String ?: "Entraide",
                        dogName = data["dogName"] as? String ?: "Chien",
                        dogBreed = data["dogBreed"] as? String ?: "",
                        dogSize = data["dogSize"] as? String ?: "",
                        sector = data["sector"] as? String ?: "France",
                        scheduleText = data["scheduleText"] as? String ?: "",
                        notes = data["notes"] as? String ?: "",
                        helperId = data["helperId"] as? String ?: "",
                        helperName = data["helperName"] as? String ?: "",
                        isMatched = data["isMatched"] as? Boolean ?: false,
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun markNeighborhoodCoWalkFulfilled(
        requestId: String,
        helperId: String,
        helperName: String
    ): Result<Unit> {
        return try {
            if (auth.currentUser == null || requestId.isBlank()) {
                return Result.success(Unit)
            }
            val candidateIds = listOf(requestId, requestId.removePrefix("cowalk_"), "cowalk_${requestId.removePrefix("cowalk_")}").distinct()
            for (docId in candidateIds) {
                val docRef = db.collection("neighborhood_cowalks").document(docId)
                val snap = docRef.get().await()
                if (snap.exists()) {
                    docRef.update(
                        mapOf(
                            "helperId" to helperId,
                            "helperName" to helperName,
                            "isMatched" to true
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.w(TAG, "Error marking neighborhood_cowalk fulfilled for $requestId", e)
            Result.failure(e)
        }
    }

    suspend fun deleteNeighborhoodCoWalk(requestId: String): Result<Unit> {
        return try {
            if (auth.currentUser == null || requestId.isBlank()) {
                return Result.success(Unit)
            }
            val candidateIds = listOf(requestId, requestId.removePrefix("cowalk_"), "cowalk_${requestId.removePrefix("cowalk_")}").distinct()
            for (docId in candidateIds) {
                val docRef = db.collection("neighborhood_cowalks").document(docId)
                val snap = docRef.get().await()
                if (snap.exists()) {
                    docRef.delete().await()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.w(TAG, "Error deleting neighborhood_cowalk $requestId", e)
            Result.failure(e)
        }
    }

    suspend fun saveProClientReview(review: ProClientReview): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to review.id,
                "proId" to review.proId,
                "appointmentId" to review.appointmentId,
                "authorName" to review.authorName,
                "dogName" to review.dogName,
                "stars" to review.stars,
                "comment" to review.comment,
                "dateDisplay" to review.dateDisplay,
                "createdAt" to review.createdAt
            )
            db.collection("pro_reviews").document(review.id).set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving pro review", e)
            Result.failure(e)
        }
    }

    fun observeProClientReviews(): Flow<List<ProClientReview>> = callbackFlow {
        val listener = db.collection("pro_reviews")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    ProClientReview(
                        id = data["id"] as? String ?: doc.id,
                        proId = data["proId"] as? String ?: "",
                        appointmentId = data["appointmentId"] as? String ?: "",
                        authorName = data["authorName"] as? String ?: "Client",
                        dogName = data["dogName"] as? String ?: "Chien",
                        stars = (data["stars"] as? Number)?.toInt() ?: 5,
                        comment = data["comment"] as? String ?: "",
                        dateDisplay = data["dateDisplay"] as? String ?: "Récent",
                        createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun setUserSurveillance(
        userId: String,
        underSurveillance: Boolean,
        reason: String = "",
        incrementReportCount: Boolean = false
    ): Boolean {
        return try {
            val now = System.currentTimeMillis()
            val cleanReason = reason.trim()
            val survRef = db.collection("surveillance_profiles").document(userId)
            val existingSnap = survRef.get().await()
            val prevCount = (existingSnap.getLong("reportCount") ?: 0L).toInt()
            val nextCount = if (incrementReportCount) prevCount + 1 else if (underSurveillance) maxOf(1, prevCount) else prevCount
            val since = if (underSurveillance) {
                (existingSnap.getLong("sinceMillis") ?: 0L).takeIf { it > 0L } ?: now
            } else 0L
            val until = if (underSurveillance) {
                SurveillanceWindowHelper.computeUntilMillis(since)
            } else 0L

            val payload = hashMapOf(
                "userId" to userId,
                "isUnderSurveillance" to underSurveillance,
                "surveillanceReason" to cleanReason,
                "sinceMillis" to since,
                "untilMillis" to until,
                "reportCount" to nextCount,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!underSurveillance) {
                payload["aiAuditSummary"] = ""
                payload["aiAuditRiskLevel"] = ""
                payload["aiAuditAtMillis"] = 0L
            }
            survRef.set(payload, SetOptions.merge()).await()

            val userFields = mutableMapOf<String, Any>(
                "isUnderSurveillance" to underSurveillance,
                "surveillanceReason" to cleanReason,
                "surveillanceSinceMillis" to since,
                "surveillanceUntilMillis" to until,
                "surveillanceReportCount" to nextCount
            )
            if (!underSurveillance) {
                userFields["surveillanceAiAuditSummary"] = ""
                userFields["surveillanceAiAuditRiskLevel"] = ""
                userFields["surveillanceAiAuditAtMillis"] = 0L
            }
            try { db.collection("users").document(userId).set(userFields, SetOptions.merge()).await() } catch (_: Exception) {}
            try { db.collection("dating_profiles").document(userId).set(userFields, SetOptions.merge()).await() } catch (_: Exception) {}
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error updating user surveillance", e)
            false
        }
    }

    suspend fun saveSurveillanceAiAudit(
        userId: String,
        riskLevel: String,
        summary: String
    ): Boolean {
        return try {
            val now = System.currentTimeMillis()
            val survPayload = mapOf(
                "userId" to userId,
                "aiAuditRiskLevel" to riskLevel,
                "aiAuditSummary" to summary,
                "aiAuditAtMillis" to now,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("surveillance_profiles").document(userId).set(survPayload, SetOptions.merge()).await()
            val profileFields = mapOf(
                "surveillanceAiAuditRiskLevel" to riskLevel,
                "surveillanceAiAuditSummary" to summary,
                "surveillanceAiAuditAtMillis" to now
            )
            try { db.collection("users").document(userId).set(profileFields, SetOptions.merge()).await() } catch (_: Exception) {}
            try { db.collection("dating_profiles").document(userId).set(profileFields, SetOptions.merge()).await() } catch (_: Exception) {}
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving surveillance AI audit", e)
            false
        }
    }

    suspend fun logSurveillanceActivity(
        userId: String,
        actionType: String,
        summary: String
    ): Boolean {
        return try {
            if (userId.isBlank()) return false
            val now = System.currentTimeMillis()
            val logId = "act_${now}_${UUID.randomUUID().toString().take(6)}"
            val payload = mapOf(
                "id" to logId,
                "userId" to userId,
                "actionType" to actionType.take(60),
                "summary" to summary.take(400),
                "timestampMillis" to now
            )
            db.collection("surveillance_profiles")
                .document(userId)
                .collection("activity_logs")
                .document(logId)
                .set(payload)
                .await()
            true
        } catch (e: Exception) {
            Log.w(TAG, "Could not log surveillance activity: ${e.message}")
            false
        }
    }

    suspend fun getSurveillanceActivityLogs(
        userId: String,
        sinceMillis: Long = 0L
    ): List<SurveillanceActivityEntry> {
        return try {
            val snap = db.collection("surveillance_profiles")
                .document(userId)
                .collection("activity_logs")
                .orderBy("timestampMillis", Query.Direction.DESCENDING)
                .limit(100)
                .get()
                .await()
            val cutoff = if (sinceMillis > 0L) sinceMillis else (System.currentTimeMillis() - SurveillanceWindowHelper.SURVEILLANCE_DURATION_MILLIS)
            snap.documents.mapNotNull { doc ->
                val ts = doc.getLong("timestampMillis") ?: 0L
                if (ts < cutoff) return@mapNotNull null
                SurveillanceActivityEntry(
                    id = doc.getString("id") ?: doc.id,
                    userId = doc.getString("userId") ?: userId,
                    actionType = doc.getString("actionType") ?: "",
                    summary = doc.getString("summary") ?: "",
                    timestampMillis = ts
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error fetching surveillance activity logs: ${e.message}")
            emptyList()
        }
    }

    fun observeSurveillanceActivityLogs(userId: String): Flow<List<SurveillanceActivityEntry>> = callbackFlow {
        val listener = db.collection("surveillance_profiles")
            .document(userId)
            .collection("activity_logs")
            .orderBy("timestampMillis", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val list = snapshot?.documents?.mapNotNull { doc ->
                    SurveillanceActivityEntry(
                        id = doc.getString("id") ?: doc.id,
                        userId = doc.getString("userId") ?: userId,
                        actionType = doc.getString("actionType") ?: "",
                        summary = doc.getString("summary") ?: "",
                        timestampMillis = doc.getLong("timestampMillis") ?: 0L
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    fun observeSurveillanceMap(): Flow<Map<String, ProfileSurveillanceStatus>> = callbackFlow {
        val listener = db.collection("surveillance_profiles")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val map = mutableMapOf<String, ProfileSurveillanceStatus>()
                snapshot?.documents?.forEach { doc ->
                    val uid = doc.getString("userId")?.takeIf { it.isNotBlank() } ?: doc.id
                    val since = doc.getLong("sinceMillis") ?: 0L
                    val storedUntil = doc.getLong("untilMillis") ?: 0L
                    map[uid] = ProfileSurveillanceStatus(
                        userId = uid,
                        isUnderSurveillance = doc.getBoolean("isUnderSurveillance") ?: false,
                        reason = doc.getString("surveillanceReason") ?: "",
                        sinceMillis = since,
                        untilMillis = if (storedUntil > 0L) storedUntil else SurveillanceWindowHelper.computeUntilMillis(since),
                        reportCount = (doc.getLong("reportCount") ?: 0L).toInt(),
                        aiAuditSummary = doc.getString("aiAuditSummary") ?: "",
                        aiAuditRiskLevel = doc.getString("aiAuditRiskLevel") ?: "",
                        aiAuditAtMillis = doc.getLong("aiAuditAtMillis") ?: 0L
                    )
                }
                trySend(map)
            }
        awaitClose { listener.remove() }
    }

    // =========================================================================
    // CAMPAGNES SPONSORS (PUBLICITÉS SPONSORISÉES TOUS LES 20 SWIPES)
    // =========================================================================

    fun observeSponsorAds(): Flow<List<SponsorAd>> = callbackFlow {
        val listener = db.collection("sponsor_ads")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing sponsor_ads", error)
                    return@addSnapshotListener
                }
                val ads = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        val name = doc.getString("sponsorName") ?: return@mapNotNull null
                        val title = doc.getString("title") ?: ""
                        if (name.isBlank() || title.isBlank()) return@mapNotNull null
                        SponsorAd(
                            id = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id,
                            sponsorName = name,
                            title = title,
                            description = doc.getString("description") ?: "",
                            category = doc.getString("category") ?: "Partenaire Local",
                            promoCode = doc.getString("promoCode") ?: "",
                            ctaLabel = doc.getString("ctaLabel") ?: "Découvrir l'offre",
                            targetUrl = doc.getString("targetUrl") ?: "",
                            badgeText = doc.getString("badgeText") ?: "Publicité Sponsorisée",
                            isActive = doc.getBoolean("isActive") ?: true,
                            impressionsCount = (doc.get("impressionsCount") as? Number)?.toLong() ?: 0L,
                            clicksCount = (doc.get("clicksCount") as? Number)?.toLong() ?: 0L,
                            createdAtMillis = (doc.get("createdAtMillis") as? Number)?.toLong() ?: 0L
                        )
                    } catch (e: Exception) {
                        Log.w(TAG, "Error parsing sponsor_ad ${doc.id}", e)
                        null
                    }
                }?.sortedByDescending { it.createdAtMillis } ?: emptyList()
                trySend(ads)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveSponsorAd(ad: SponsorAd): Result<Unit> {
        return try {
            if (!com.example.utils.BackgroundEmailHelper.isAuthenticatedSupervisor(auth.currentUser)) {
                return Result.failure(SecurityException("Réservé au Superviseur"))
            }
            val safeId = ad.id.trim().replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifBlank {
                "sponsor_${System.currentTimeMillis()}"
            }
            val payload = mapOf(
                "id" to safeId,
                "sponsorName" to ad.sponsorName.trim().take(120),
                "title" to ad.title.trim().take(180),
                "description" to ad.description.trim().take(1200),
                "category" to ad.category.trim().take(80),
                "promoCode" to ad.promoCode.trim().take(40),
                "ctaLabel" to ad.ctaLabel.trim().ifBlank { "Découvrir l'offre" }.take(60),
                "targetUrl" to ad.targetUrl.trim().take(400),
                "badgeText" to ad.badgeText.trim().ifBlank { "Publicité Sponsorisée" }.take(60),
                "isActive" to ad.isActive,
                "impressionsCount" to ad.impressionsCount,
                "clicksCount" to ad.clicksCount,
                "createdAtMillis" to ad.createdAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("sponsor_ads").document(safeId).set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.e(TAG, "Error saving sponsor ad", e)
            Result.failure(e)
        }
    }

    suspend fun toggleSponsorAdActive(adId: String, isActive: Boolean): Result<Unit> {
        return try {
            if (!com.example.utils.BackgroundEmailHelper.isAuthenticatedSupervisor(auth.currentUser)) {
                return Result.failure(SecurityException("Réservé au Superviseur"))
            }
            db.collection("sponsor_ads").document(adId).update(
                mapOf(
                    "isActive" to isActive,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.e(TAG, "Error toggling sponsor ad $adId", e)
            Result.failure(e)
        }
    }

    suspend fun deleteSponsorAd(adId: String): Result<Unit> {
        return try {
            if (!com.example.utils.BackgroundEmailHelper.isAuthenticatedSupervisor(auth.currentUser)) {
                return Result.failure(SecurityException("Réservé au Superviseur"))
            }
            db.collection("sponsor_ads").document(adId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.e(TAG, "Error deleting sponsor ad $adId", e)
            Result.failure(e)
        }
    }

    suspend fun incrementSponsorAdMetric(adId: String, isClick: Boolean) {
        if (auth.currentUser == null || adId.isBlank()) return
        try {
            val field = if (isClick) "clicksCount" else "impressionsCount"
            db.collection("sponsor_ads").document(adId)
                .update(field, FieldValue.increment(1L))
                .await()
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.w(TAG, "Ignoring sponsor metric increment error for $adId: ${e.message}")
        }
    }

    // ==========================================
    // ALERTES DANGERS EN TEMPS RÉEL (/danger_alerts)
    // ==========================================

    suspend fun saveDangerAlert(alert: DangerAlert): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to alert.id,
                "type" to alert.type.name,
                "title" to alert.title,
                "sector" to alert.sector,
                "locationDetails" to alert.locationDetails,
                "description" to alert.description,
                "authorName" to alert.authorName,
                "timestampDisplay" to alert.timestampDisplay,
                "confirmationsCount" to alert.confirmationsCount,
                "isResolved" to alert.isResolved,
                "latitude" to alert.latitude,
                "longitude" to alert.longitude,
                "createdAt" to System.currentTimeMillis()
            )
            db.collection("danger_alerts").document(alert.id).set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.e(TAG, "Error saving danger alert ${alert.id}", e)
            Result.failure(e)
        }
    }

    suspend fun confirmDangerAlert(alertId: String): Result<Unit> {
        return try {
            db.collection("danger_alerts").document(alertId)
                .update("confirmationsCount", FieldValue.increment(1L))
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.e(TAG, "Error confirming danger alert $alertId", e)
            Result.failure(e)
        }
    }

    suspend fun resolveDangerAlert(alertId: String, resolverId: String): Result<Unit> {
        return try {
            db.collection("danger_alerts").document(alertId)
                .update(
                    mapOf(
                        "isResolved" to true,
                        "resolvedAtMillis" to System.currentTimeMillis(),
                        "resolvedByUserId" to resolverId
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.e(TAG, "Error resolving danger alert $alertId", e)
            Result.failure(e)
        }
    }

    fun observeDangerAlerts(): Flow<List<DangerAlert>> = callbackFlow {
        val listener = db.collection("danger_alerts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error observing danger alerts", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val typeName = data["type"] as? String ?: DangerType.AUTRE_DANGER.name
                    val type = DangerType.entries.firstOrNull { it.name == typeName } ?: DangerType.AUTRE_DANGER
                    DangerAlert(
                        id = data["id"] as? String ?: doc.id,
                        type = type,
                        title = data["title"] as? String ?: "Alerte vigilance",
                        sector = data["sector"] as? String ?: "France",
                        locationDetails = data["locationDetails"] as? String ?: "",
                        description = data["description"] as? String ?: "",
                        authorName = data["authorName"] as? String ?: "Membre DogDate",
                        timestampDisplay = data["timestampDisplay"] as? String ?: "Récent",
                        confirmationsCount = (data["confirmationsCount"] as? Number)?.toInt() ?: 1,
                        isResolved = data["isResolved"] as? Boolean ?: false,
                        latitude = (data["latitude"] as? Number)?.toDouble() ?: com.example.location.LocationHelper.DEFAULT_FRANCE_LAT,
                        longitude = (data["longitude"] as? Number)?.toDouble() ?: com.example.location.LocationHelper.DEFAULT_FRANCE_LON
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    private fun formatTimestamp(timestamp: Timestamp?): String {
        if (timestamp == null) {
            val sdf = SimpleDateFormat("HH:mm", Locale.FRANCE)
            return sdf.format(Date())
        }
        val date = timestamp.toDate()
        val sdf = SimpleDateFormat("HH:mm", Locale.FRANCE)
        return sdf.format(date)
    }
}
