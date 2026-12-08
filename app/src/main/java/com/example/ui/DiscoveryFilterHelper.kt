package com.example.ui

import com.example.model.DatingProfile
import com.example.model.DogSortOption
import com.example.model.FilterCriteria
import com.example.model.LookingForGender
import com.example.model.PetOwnershipFilter
import com.example.model.PetPartnerPreference
import com.example.model.SponsorAd
import com.example.model.UserGender
import com.example.model.YellowRibbonStatus

data class DiscoveryFilterResult(
    val profiles: List<DatingProfile>,
    val usedDistanceFallback: Boolean = false
)

object DiscoveryFilterHelper {

    const val SWIPES_PER_SPONSOR_AD = 20
    const val DEFAULT_MAX_DISTANCE_KM = 50f

    fun filterProfiles(
        profiles: List<DatingProfile>,
        criteria: FilterCriteria,
        userPreferences: UserProfileData,
        currentUserId: String?,
        isIgnoredOrAdmin: (DatingProfile) -> Boolean
    ): DiscoveryFilterResult {
        if (userPreferences.isProAccount) {
            return DiscoveryFilterResult(emptyList(), usedDistanceFallback = false)
        }

        val eligibleWithoutDistance = profiles.filter { profile ->
            if (isIgnoredOrAdmin(profile) || profile.human.isProAccount || profile.human.isIncognitoPaused) {
                return@filter false
            }

            val isOwnProfile = (currentUserId != null && (
                profile.id == currentUserId ||
                    profile.human.id == currentUserId ||
                    profile.human.id == "human_$currentUserId"
                )) ||
                (userPreferences.email.isNotBlank() && profile.human.email.equals(userPreferences.email, ignoreCase = true)) ||
                (userPreferences.firstName.isNotBlank() &&
                    profile.human.name.equals(userPreferences.firstName, ignoreCase = true) &&
                    userPreferences.hasPet &&
                    userPreferences.dogName.isNotBlank() &&
                    profile.dog.name.equals(userPreferences.dogName, ignoreCase = true))

            if (isOwnProfile) return@filter false

            val userPrefPetMatch = when (userPreferences.petPartnerPreference) {
                PetPartnerPreference.WITH_PET_ONLY -> profile.human.hasPet
                PetPartnerPreference.WITH_PET_OR_LOVES_ANIMALS -> true
                PetPartnerPreference.LOVES_ANIMALS_WITHOUT_PET -> !profile.human.hasPet
            }
            val partnerMutualMatch = !userPreferences.isAccountCreated || when (profile.human.petPartnerPreference) {
                PetPartnerPreference.WITH_PET_ONLY -> userPreferences.hasPet
                PetPartnerPreference.WITH_PET_OR_LOVES_ANIMALS -> true
                PetPartnerPreference.LOVES_ANIMALS_WITHOUT_PET -> !userPreferences.hasPet
            }
            val filterOwnershipMatch = when (criteria.petOwnershipFilter) {
                PetOwnershipFilter.TOUS -> true
                PetOwnershipFilter.AVEC_ANIMAL -> profile.human.hasPet
                PetOwnershipFilter.SANS_ANIMAL -> !profile.human.hasPet
            }
            if (!userPrefPetMatch || !partnerMutualMatch || !filterOwnershipMatch) return@filter false

            val hasDogSpecificFilters = criteria.selectedBreeds.isNotEmpty() ||
                criteria.minDogAge > 0f || criteria.maxDogAge < 15f ||
                criteria.selectedSizes.isNotEmpty() ||
                criteria.selectedEnergies.isNotEmpty() ||
                criteria.onlySterilized ||
                criteria.onlySociableWithMales ||
                criteria.onlySociableWithFemales ||
                criteria.onlySociableWithBigDogs ||
                criteria.onlySociableWithSmallDogs ||
                criteria.onlyNonReactive ||
                criteria.onlyGoodWithKids ||
                criteria.selectedTemperaments.isNotEmpty() ||
                criteria.selectedPlayStyles.isNotEmpty()

            val dogFiltersMatch = if (!profile.human.hasPet) {
                !hasDogSpecificFilters
            } else {
                val breedMatch = criteria.selectedBreeds.isEmpty() || profile.dog.breed in criteria.selectedBreeds
                val ageYears = profile.dog.ageYears.toFloat()
                val ageMatch = ageYears >= criteria.minDogAge && ageYears <= criteria.maxDogAge
                val sizeMatch = criteria.selectedSizes.isEmpty() || profile.dog.size in criteria.selectedSizes
                val energyMatch = criteria.selectedEnergies.isEmpty() || profile.dog.energy in criteria.selectedEnergies
                val sterilMatch = !criteria.onlySterilized || profile.dog.isSterilized
                val maleMatch = !criteria.onlySociableWithMales || profile.dog.isSociableWithMales
                val femaleMatch = !criteria.onlySociableWithFemales || profile.dog.isSociableWithFemales
                val bigDogMatch = !criteria.onlySociableWithBigDogs || profile.dog.isSociableWithBigDogs
                val smallDogMatch = !criteria.onlySociableWithSmallDogs || profile.dog.isSociableWithSmallDogs
                val nonReactiveMatch = !criteria.onlyNonReactive || profile.dog.yellowRibbon == YellowRibbonStatus.TRES_SOCIABLE
                val kidsMatch = !criteria.onlyGoodWithKids || profile.dog.goodWithKids
                val temperamentMatch = criteria.selectedTemperaments.isEmpty() ||
                    profile.dog.temperament.any { it in criteria.selectedTemperaments }
                val playStyleMatch = criteria.selectedPlayStyles.isEmpty() || profile.dog.playStyle in criteria.selectedPlayStyles

                breedMatch && ageMatch && sizeMatch && energyMatch && sterilMatch &&
                    maleMatch && femaleMatch && bigDogMatch && smallDogMatch && nonReactiveMatch &&
                    kidsMatch && temperamentMatch && playStyleMatch
            }

            val cityMatch = criteria.selectedCity == "Toute la France" ||
                criteria.selectedCity == "Tous les secteurs" ||
                profile.human.city.contains(criteria.selectedCity.substringBefore(" ("), ignoreCase = true) ||
                criteria.selectedCity.contains(profile.human.city.substringBefore(" ("), ignoreCase = true)

            val genderMatch = when (userPreferences.lookingForGender) {
                LookingForGender.TOUS -> true
                LookingForGender.FEMMES -> profile.human.gender == UserGender.FEMME
                LookingForGender.HOMMES -> profile.human.gender == UserGender.HOMME
            }

            val intentMatch = criteria.filterByIntent == null || profile.human.datingIntent == criteria.filterByIntent

            dogFiltersMatch && cityMatch && genderMatch && intentMatch
        }

        val withinDistance = eligibleWithoutDistance.filter { it.human.distanceKm <= criteria.maxDistanceKm }
        val usedFallback = withinDistance.isEmpty() &&
            eligibleWithoutDistance.isNotEmpty() &&
            criteria.maxDistanceKm >= DEFAULT_MAX_DISTANCE_KM

        val baseList = if (usedFallback) eligibleWithoutDistance else withinDistance

        val enriched = baseList.map { profile ->
            val sharedSlots = profile.human.walkTimeSlots.intersect(userPreferences.walkTimeSlots.toSet()).size
            val boost = (sharedSlots * 4) +
                (if (profile.human.isFlashWalkActive() && profile.human.distanceKm <= 2.0) 5 else 0) +
                (if (profile.human.isPremium) 3 else 0)
            val adjustedCompat = (profile.compatibilityPercentage + boost).coerceAtMost(99)
            profile.copy(compatibilityPercentage = adjustedCompat)
        }

        val sorted = when (criteria.sortBy) {
            DogSortOption.PROXIMITY -> enriched.sortedWith(
                compareByDescending<DatingProfile> { it.human.isFlashWalkActive() && it.human.distanceKm <= 2.0 }
                    .thenBy { it.human.distanceKm }
            )
            DogSortOption.ENERGY_ASC -> enriched.sortedBy { if (it.human.hasPet) it.dog.energy.ordinal else 99 }
            DogSortOption.ENERGY_DESC -> enriched.sortedByDescending { if (it.human.hasPet) it.dog.energy.ordinal else -1 }
            DogSortOption.KIDS_FIRST -> enriched.sortedByDescending { if (it.human.hasPet) it.dog.goodWithKids else false }
            DogSortOption.COMPATIBILITY -> enriched.sortedByDescending { it.compatibilityPercentage }
        }

        return DiscoveryFilterResult(
            profiles = sorted,
            usedDistanceFallback = usedFallback
        )
    }

    fun clampDeckIndex(currentIndex: Int, listSize: Int): Int {
        if (listSize <= 0) return 0
        return currentIndex.coerceIn(0, listSize)
    }

    fun shouldShowSponsorAdForSwipeCount(
        newTotalSwipesCount: Int,
        isAdmin: Boolean,
        isPremium: Boolean
    ): Boolean {
        if (isAdmin || isPremium) return false
        return newTotalSwipesCount > 0 && newTotalSwipesCount % SWIPES_PER_SPONSOR_AD == 0
    }

    fun swipesUntilNextSponsorAd(totalSwipesCount: Int): Int {
        val mod = totalSwipesCount.coerceAtLeast(0) % SWIPES_PER_SPONSOR_AD
        return if (mod == 0 && totalSwipesCount > 0) 0 else SWIPES_PER_SPONSOR_AD - mod
    }
}

object SponsorAdSelector {
    fun selectAdForSwipe(ads: List<SponsorAd>, totalSwipesCount: Int): SponsorAd? {
        val activeAds = ads.filter { it.isActive }
        if (activeAds.isEmpty()) return null
        val cycleIndex = ((totalSwipesCount / DiscoveryFilterHelper.SWIPES_PER_SPONSOR_AD) - 1)
            .coerceAtLeast(0)
        return activeAds[cycleIndex % activeAds.size]
    }
}
