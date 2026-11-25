package com.example.model

import java.util.UUID

// ==========================================
// 1. RENCONTRES & MATCHING AVANCÉ
// ==========================================

enum class WalkTimeSlot(
    val label: String,
    val shortLabel: String,
    val emoji: String
) {
    MATIN_7H("Lève-tôt (6h30 - 8h30)", "Matin 7h", "🌅"),
    MIDI("Pause déjeuner (12h - 14h)", "Midi 12h", "☀️"),
    SOIREE_19H("Fin de journée / Soirée (18h - 20h30)", "Soirée 19h", "🌆"),
    WEEKEND("Week-end & jours fériés", "Week-end", "🗓️")
}

data class ProfilePromptAnswer(
    val question: String,
    val answer: String
)

data class FlashWalkStatus(
    val isActive: Boolean = false,
    val durationHours: Int = 1,
    val expiresAtMillis: Long = 0L,
    val note: String = "",
    val maxRadiusKm: Double = 2.0
) {
    fun isCurrentlyValid(nowMillis: Long = System.currentTimeMillis()): Boolean =
        isActive && expiresAtMillis > nowMillis

    fun remainingMinutes(nowMillis: Long = System.currentTimeMillis()): Int {
        val diff = expiresAtMillis - nowMillis
        return if (diff <= 0L) 0 else (diff / 60000L).toInt().coerceAtLeast(1)
    }
}

data class PhotoDetailReaction(
    val id: String = UUID.randomUUID().toString(),
    val targetProfileId: String,
    val targetPhotoLabel: String, // ex: "Photo duo", "Portrait chien", "Prompt"
    val emoji: String,
    val comment: String = "",
    val authorId: String,
    val authorName: String,
    val createdAt: Long = System.currentTimeMillis()
)

// ==========================================
// 2. PASSEPORT DES PARCS, ITINÉRAIRES & MÉTÉO
// ==========================================

data class ParkBadge(
    val id: String,
    val title: String,
    val emoji: String,
    val description: String,
    val targetParkKey: String, // ex: "thabor", "gayeulles", "prairies", "SHARED_WALKS"
    val requiredCount: Int
)

data class WalkRouteReview(
    val id: String = UUID.randomUUID().toString(),
    val routeId: String,
    val authorName: String,
    val rating: Int = 5,
    val mudLevel: String = "Sec", // "Sec", "Humide", "Boueux"
    val comment: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class DogFriendlyIndoorSpot(
    val id: String,
    val name: String,
    val category: String, // "Café dog-friendly", "Tiers-lieu couvert", "Brasserie"
    val sector: String,
    val address: String,
    val perks: String // ex: "Gamelle d'eau offerte, friandises maison, plaid au chaud"
)

enum class LostOrFoundType(val label: String, val emoji: String, val badgeColorHex: Long) {
    PERDU("Animal perdu", "🚨", 0xFFC62828),
    TROUVE("Animal trouvé", "🛟", 0xFF00796B)
}

// ==========================================
// 3. SÉCURITÉ, CHECKLIST & AVIS POST-BALADE
// ==========================================

data class TrustedSafetyContact(
    val name: String = "",
    val phone: String = ""
)

data class SafetyWalkSession(
    val id: String = UUID.randomUUID().toString(),
    val partnerName: String,
    val location: String,
    val dateTime: String,
    val contactName: String,
    val contactPhone: String,
    val startedAtMillis: Long = System.currentTimeMillis(),
    val returnedSafely: Boolean = false,
    val expectedReturnMillis: Long? = null,
    val expectedReturnDisplay: String = "",
    val deadManAlertTriggered: Boolean = false
)

data class FirstMeetupChecklistItem(
    val id: String,
    val title: String,
    val tip: String,
    val emoji: String
)

// ==========================================
// 4. COMMUNAUTÉ, CLUBS, TROC & SOLIDAIRE
// ==========================================

data class AffinityClub(
    val id: String,
    val name: String,
    val emoji: String,
    val description: String,
    val categoryLabel: String,
    val memberIds: List<String> = emptyList()
)

data class ClubPost(
    val id: String = UUID.randomUUID().toString(),
    val clubId: String,
    val authorId: String,
    val authorName: String,
    val dogName: String = "",
    val text: String,
    val createdAtDisplay: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class AccessorySwapItem(
    val id: String = UUID.randomUUID().toString(),
    val sellerId: String,
    val sellerName: String,
    val sellerPhone: String = "",
    val title: String,
    val category: String, // "Harnais / Laisse", "Jouets", "Manteau / Panier", "Autre"
    val condition: String, // "Neuf", "Très bon état", "Bon état"
    val priceLabel: String, // "Gratuit (Don)" ou "8 €"
    val isFreeDonation: Boolean = true,
    val sector: String = "Rennes",
    val description: String = "",
    val photoUri: String? = null,
    val isClaimed: Boolean = false,
    val claimedByName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class SolidarityWalkEvent(
    val id: String,
    val shelterName: String,
    val title: String,
    val dateTimeDisplay: String,
    val location: String,
    val description: String,
    val openToPetlessMembers: Boolean = true,
    val participantIds: List<String> = emptyList()
)

data class DogGrowthEntry(
    val id: String = UUID.randomUUID().toString(),
    val monthLabel: String,
    val weightKg: Double,
    val heightCm: Int = 0,
    val milestone: String = "",
    val note: String = "",
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

// ==========================================
// 5. PET-SITTING PRO EN DIRECT & ERGONOMIE BALADE
// ==========================================

data class LiveSittingReport(
    val id: String = UUID.randomUUID().toString(),
    val offerId: String = "",
    val sitterId: String,
    val sitterName: String,
    val dogName: String,
    val mealTaken: Boolean = true,
    val walkDone: Boolean = true,
    val pottyOk: Boolean = true,
    val moodNote: String = "",
    val photoUri: String? = null,
    val timestampDisplay: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class LastWalkTracker(
    val lastWalkAtMillis: Long = System.currentTimeMillis() - 3L * 3600L * 1000L,
    val lastSpotName: String = "Quartier Rennes"
)

// ==========================================
// 6. CARNET DE RDV PRO PET-SITTING
// ==========================================

enum class ProAppointmentStatus(
    val label: String,
    val emoji: String,
    val badgeColorHex: Long
) {
    DEMANDE("En attente", "⏳", 0xFFF57C00),
    CONFIRME("Confirmé", "✅", 0xFF2E7D32),
    EN_COURS("Garde en cours", "🦮", 0xFF0F766E),
    TERMINE("Terminé", "🏁", 0xFF546E7A),
    ANNULE("Annulé", "❌", 0xFFC62828)
}

data class ProAppointment(
    val id: String = UUID.randomUUID().toString(),
    val proId: String = "",
    val proName: String = "",
    val proBusinessName: String = "",
    val clientId: String = "",
    val clientName: String = "",
    val clientPhone: String = "",
    val dogName: String = "",
    val dogBreed: String = "",
    val serviceType: PetSittingServiceType = PetSittingServiceType.PROMENADE_PRO,
    val dateDisplay: String = "",
    val timeSlot: String = "",
    val sector: String = "Rennes (Centre / Thabor)",
    val priceLabel: String = "",
    val notes: String = "",
    val status: ProAppointmentStatus = ProAppointmentStatus.CONFIRME,
    val liveReportSent: Boolean = false,
    val passportSummary: String = "",
    val clientConfirmedContract: Boolean = false,
    val emergencyVetAuthorized: Boolean = false,
    val reviewSubmitted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

