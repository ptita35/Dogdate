package com.example.data

import android.util.Log
import com.example.model.*
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.math.*

/**
 * Boîte englobante géographique pour optimiser les requêtes géospatiales Firestore
 */
data class GeoBoundingBox(
    val minLat: Double,
    val maxLat: Double,
    val minLon: Double,
    val maxLon: Double
)

/**
 * Fonction utilitaire Firestore pour requêter les utilisateurs et leurs chiens dans un rayon géographique
 * défini (en kilomètres) à partir des coordonnées GPS stockées (latitude & longitude),
 * avec filtrage temps réel par race et par tranche d'âge (chien et maître).
 */
object FirestoreGeoQueryHelper {

    private const val TAG = "FirestoreGeoQueryHelper"
    private const val EARTH_RADIUS_KM = 6371.0
    private const val KM_PER_LATITUDE_DEGREE = 111.045

    /**
     * Calcule la distance orthodromique exacte (formule de Haversine) entre deux coordonnées GPS en kilomètres
     */
    fun calculateHaversineDistanceKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val distance = EARTH_RADIUS_KM * c
        return (round(distance * 10.0) / 10.0).coerceAtLeast(0.1)
    }

    /**
     * Calcule la boîte englobante (Bounding Box) latitude / longitude pour un rayon donné en kilomètres
     */
    fun getBoundingBox(centerLat: Double, centerLon: Double, radiusKm: Double): GeoBoundingBox {
        val latDelta = radiusKm / KM_PER_LATITUDE_DEGREE
        val minLat = (centerLat - latDelta).coerceIn(-90.0, 90.0)
        val maxLat = (centerLat + latDelta).coerceIn(-90.0, 90.0)

        val latRad = Math.toRadians(centerLat)
        val cosLat = cos(latRad).coerceAtLeast(0.01)
        val lonDelta = radiusKm / (KM_PER_LATITUDE_DEGREE * cosLat)
        val minLon = (centerLon - lonDelta).coerceIn(-180.0, 180.0)
        val maxLon = (centerLon + lonDelta).coerceIn(-180.0, 180.0)

        return GeoBoundingBox(minLat, maxLat, minLon, maxLon)
    }

    /**
     * Requête ponctuelle sur Firestore : interroge /dating_profiles dans le rayon géographique
     * spécifié avec filtrage par race et par âge.
     */
    suspend fun queryProfilesInRadius(
        db: FirebaseFirestore,
        centerLat: Double,
        centerLon: Double,
        radiusKm: Double,
        breedPreference: DogBreed? = null,
        minDogAge: Int? = null,
        maxDogAge: Int? = null,
        minHumanAge: Int? = null,
        maxHumanAge: Int? = null,
        excludeUserId: String? = null,
        limit: Long = 50
    ): List<DatingProfile> {
        return try {
            val boundingBox = getBoundingBox(centerLat, centerLon, radiusKm)

            // Requête Bounding Box sur Firestore
            val snapshot = db.collection("dating_profiles")
                .whereGreaterThanOrEqualTo("latitude", boundingBox.minLat)
                .whereLessThanOrEqualTo("latitude", boundingBox.maxLat)
                .limit(limit)
                .get()
                .await()

            val profiles = snapshot.documents.mapNotNull { doc ->
                parseAndFilterProfile(
                    doc = doc,
                    centerLat = centerLat,
                    centerLon = centerLon,
                    radiusKm = radiusKm,
                    boundingBox = boundingBox,
                    breedPreference = breedPreference,
                    minDogAge = minDogAge,
                    maxDogAge = maxDogAge,
                    minHumanAge = minHumanAge,
                    maxHumanAge = maxHumanAge,
                    excludeUserId = excludeUserId
                )
            }

            // Trier par proximité géographique ascendante
            profiles.sortedBy { it.human.distanceKm }
        } catch (e: Exception) {
            Log.e(TAG, "Error querying Firestore dating_profiles in radius $radiusKm km", e)
            // Fallback souple : si un index n'est pas encore disponible sur 'latitude', interroger toute la collection et filtrer
            fallbackScanAndFilter(
                db = db,
                centerLat = centerLat,
                centerLon = centerLon,
                radiusKm = radiusKm,
                breedPreference = breedPreference,
                minDogAge = minDogAge,
                maxDogAge = maxDogAge,
                minHumanAge = minHumanAge,
                maxHumanAge = maxHumanAge,
                excludeUserId = excludeUserId
            )
        }
    }

    /**
     * Écoute en temps réel les profils Firestore compatibles autour de la position GPS de l'utilisateur
     */
    fun observeProfilesInRadius(
        db: FirebaseFirestore,
        centerLat: Double,
        centerLon: Double,
        radiusKm: Double,
        breedPreference: DogBreed? = null,
        minDogAge: Int? = null,
        maxDogAge: Int? = null,
        minHumanAge: Int? = null,
        maxHumanAge: Int? = null,
        excludeUserId: String? = null
    ): Flow<List<DatingProfile>> {
        val boundingBox = getBoundingBox(centerLat, centerLon, radiusKm)

        return db.collection("dating_profiles")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    parseAndFilterProfile(
                        doc = doc,
                        centerLat = centerLat,
                        centerLon = centerLon,
                        radiusKm = radiusKm,
                        boundingBox = boundingBox,
                        breedPreference = breedPreference,
                        minDogAge = minDogAge,
                        maxDogAge = maxDogAge,
                        minHumanAge = minHumanAge,
                        maxHumanAge = maxHumanAge,
                        excludeUserId = excludeUserId
                    )
                }.sortedBy { it.human.distanceKm }
            }
    }

    /**
     * Analyse un document Firestore et applique les filtres de géolocalisation, race et âge
     */
    fun parseAndFilterProfile(
        doc: DocumentSnapshot,
        centerLat: Double,
        centerLon: Double,
        radiusKm: Double,
        boundingBox: GeoBoundingBox,
        breedPreference: DogBreed? = null,
        minDogAge: Int? = null,
        maxDogAge: Int? = null,
        minHumanAge: Int? = null,
        maxHumanAge: Int? = null,
        excludeUserId: String? = null
    ): DatingProfile? {
        if (!doc.exists()) return null
        val id = doc.id
        if (excludeUserId != null && id == excludeUserId) return null

        val hName = doc.getString("humanName") ?: ""
        val dName = doc.getString("dogName") ?: ""
        if (id == "user_prime_sascha" ||
            hName.equals("Michel", ignoreCase = true) ||
            hName.equals("PRIME Sascha", ignoreCase = true) ||
            dName.equals("Rocky", ignoreCase = true) ||
            id.contains("demo", ignoreCase = true) ||
            id.contains("michel", ignoreCase = true)
        ) {
            return null
        }

        // 1. Coordonnées géographiques stockées
        val docLat = doc.getDouble("latitude") ?: com.example.location.LocationHelper.DEFAULT_FRANCE_LAT
        val docLon = doc.getDouble("longitude") ?: com.example.location.LocationHelper.DEFAULT_FRANCE_LON

        // Vérification Bounding Box
        if (docLat < boundingBox.minLat || docLat > boundingBox.maxLat ||
            docLon < boundingBox.minLon || docLon > boundingBox.maxLon
        ) {
            return null
        }

        // Calcul de la distance réelle Haversine
        val distanceKm = calculateHaversineDistanceKm(centerLat, centerLon, docLat, docLon)
        if (distanceKm > radiusKm) return null

        // 2. Filtre d'âge humain (18+ obligatoire)
        val isAdminDoc = doc.getBoolean("isAdmin") ?: false
        val humanAge = (doc.getLong("humanAge") ?: 0L).toInt()
        if (!isAdminDoc && humanAge < 18) return null
        if (minHumanAge != null && humanAge < minHumanAge) return null
        if (maxHumanAge != null && humanAge > maxHumanAge) return null

        // 3. Parsing du / des chien(s)
        val dogName = doc.getString("dogName") ?: "Toutou"
        val dogBreedStr = doc.getString("dogBreed") ?: DogBreed.GOLDEN_RETRIEVER.name
        val dogBreed = DogBreed.entries.find { it.name == dogBreedStr } ?: DogBreed.GOLDEN_RETRIEVER
        val customBreedName = doc.getString("customBreedName") ?: ""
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
            photoUris = dogPhotos
        )

        @Suppress("UNCHECKED_CAST")
        val rawDogs = (doc.get("dogs") as? List<Map<String, Any?>>) ?: emptyList()
        val hasPetVal = doc.getBoolean("hasPet") ?: (!doc.getString("dogName").isNullOrBlank() || rawDogs.isNotEmpty())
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

        // 4. Filtre par Race de chien (sur le chien principal ou sur l'un des chiens du foyer)
        if (breedPreference != null) {
            if (!hasPetVal) return null
            val hasMatchingBreed = parsedDogs.any { it.breed == breedPreference }
            if (!hasMatchingBreed) return null
        }

        // 5. Filtre par Âge de chien
        val effectiveDogAge = parsedDogs.firstOrNull()?.ageYears ?: dogAgeYears
        if (minDogAge != null && (!hasPetVal || effectiveDogAge < minDogAge)) return null
        if (maxDogAge != null && (!hasPetVal || effectiveDogAge > maxDogAge)) return null

        // 6. Informations humaines & photos
        val humanName = doc.getString("humanName") ?: return null
        val humanGenderStr = doc.getString("humanGender") ?: UserGender.FEMME.name
        val humanGender = UserGender.entries.find { it.name == humanGenderStr } ?: UserGender.FEMME
        val humanProf = doc.getString("humanProfession") ?: ""
        val humanCity = doc.getString("humanCity") ?: "France"
        val datingIntentStr = doc.getString("datingIntent") ?: DatingIntent.COUPLE.name
        val datingIntent = DatingIntent.entries.find { it.name == datingIntentStr } ?: DatingIntent.COUPLE
        val petPrefStr = doc.getString("petPartnerPreference") ?: PetPartnerPreference.WITH_PET_OR_LOVES_ANIMALS.name
        val petPartnerPref = PetPartnerPreference.entries.find { it.name == petPrefStr }
            ?: PetPartnerPreference.WITH_PET_OR_LOVES_ANIMALS
        val selfieDuoUri = doc.getString("selfieDuoPhotoUri")
        val personPhotoUri = doc.getString("personPhotoUri")
        val email = doc.getString("email") ?: ""
        val isAdmin = doc.getBoolean("isAdmin") ?: email.equals("servicesp12345@gmail.com", ignoreCase = true)
        val isCertifiedMaster = doc.getBoolean("isCertifiedMaster") ?: false
        val certificationStatus = doc.getString("certificationStatus") ?: "NOT_REQUESTED"
        val isPremium = doc.getBoolean("isPremium") ?: false
        val isProAccount = doc.getBoolean("isProAccount") ?: false
        val isProSubscribed = doc.getBoolean("isProSubscribed") ?: false
        val isIncognitoPaused = doc.getBoolean("isIncognitoPaused") ?: false

        // Calcul dynamique du score de compatibilité incluant la proximité
        val baseCompatibility = (doc.getLong("compatibility") ?: 85L).toInt()
        val proximityBonus = if (distanceKm < 3.0) 8 else if (distanceKm < 7.0) 4 else 0
        val finalCompatibility = (baseCompatibility + proximityBonus).coerceIn(60, 99)

        return DatingProfile(
            id = id,
            human = HumanProfile(
                id = "human_$id",
                name = humanName,
                age = humanAge,
                gender = humanGender,
                datingIntent = datingIntent,
                hasPet = hasPetVal,
                petPartnerPreference = petPartnerPref,
                profession = humanProf,
                bio = doc.getString("humanBio") ?: "",
                city = humanCity,
                distanceKm = distanceKm,
                favoriteSpots = spots,
                walkHabits = doc.getString("walkHabits") ?: "En fin d'après-midi",
                avatarBgColorHex = doc.getLong("avatarBgColorHex") ?: 0xFF4A90E2,
                isCertifiedMaster = isCertifiedMaster,
                certificationStatus = certificationStatus,
                email = email,
                isAdmin = isAdmin,
                isPremium = isPremium,
                isProAccount = isProAccount,
                isProSubscribed = isProSubscribed,
                latitude = docLat,
                longitude = docLon,
                selfieDuoPhotoUri = if (selfieDuoUri.isNullOrBlank()) null else selfieDuoUri,
                personPhotoUri = if (personPhotoUri.isNullOrBlank()) null else personPhotoUri,
                flashWalkExpiresAtMillis = doc.getLong("flashWalkExpiresAtMillis") ?: 0L,
                flashWalkNote = doc.getString("flashWalkNote") ?: "",
                openForDiscoveryWalk = doc.getBoolean("openForDiscoveryWalk") ?: false,
                isIncognitoPaused = isIncognitoPaused,
                isUnderSurveillance = doc.getBoolean("isUnderSurveillance") ?: false,
                surveillanceReason = doc.getString("surveillanceReason") ?: ""
            ),
            dog = parsedDogs.firstOrNull() ?: firstDog,
            dogs = if (hasPetVal) parsedDogs else emptyList(),
            compatibilityPercentage = finalCompatibility,
            selfieDuoPhotoUri = if (selfieDuoUri.isNullOrBlank()) null else selfieDuoUri,
            personPhotoUri = if (personPhotoUri.isNullOrBlank()) null else personPhotoUri
        )
    }

    private suspend fun fallbackScanAndFilter(
        db: FirebaseFirestore,
        centerLat: Double,
        centerLon: Double,
        radiusKm: Double,
        breedPreference: DogBreed? = null,
        minDogAge: Int? = null,
        maxDogAge: Int? = null,
        minHumanAge: Int? = null,
        maxHumanAge: Int? = null,
        excludeUserId: String? = null
    ): List<DatingProfile> {
        return try {
            val boundingBox = getBoundingBox(centerLat, centerLon, radiusKm)
            val snapshot = db.collection("dating_profiles").get().await()
            snapshot.documents.mapNotNull { doc ->
                parseAndFilterProfile(
                    doc = doc,
                    centerLat = centerLat,
                    centerLon = centerLon,
                    radiusKm = radiusKm,
                    boundingBox = boundingBox,
                    breedPreference = breedPreference,
                    minDogAge = minDogAge,
                    maxDogAge = maxDogAge,
                    minHumanAge = minHumanAge,
                    maxHumanAge = maxHumanAge,
                    excludeUserId = excludeUserId
                )
            }.sortedBy { it.human.distanceKm }
        } catch (e: Exception) {
            Log.e(TAG, "Fallback scan failed", e)
            emptyList()
        }
    }
}
