package com.example.model

import java.util.UUID

// ============================================================
// 1. ADOPTION RESPONSABLE & EXPÉRIENCE « SANS ANIMAL »
// ============================================================

data class IdealDogRecommendation(
    val title: String,
    val energyMatch: String,
    val recommendedSize: String,
    val recommendedAge: String,
    val suggestedProfiles: List<String>,
    val breedsToAvoid: List<String>,
    val explanation: String
)

data class ShelterAdoptableDog(
    val id: String,
    val name: String,
    val breed: String,
    val ageLabel: String,
    val sizeLabel: String,
    val gender: String,
    val shelterName: String,
    val city: String,
    val phone: String,
    val emoji: String,
    val energyLabel: String,
    val goodWithDogs: Boolean,
    val goodWithCats: Boolean,
    val goodWithKids: Boolean,
    val story: String,
    val idealFamily: String,
    val photoHintColorHex: Long
)

data class ShelterDirectoryEntry(
    val id: String,
    val name: String,
    val networkLabel: String,
    val city: String,
    val address: String,
    val servicesSummary: String,
    val phone: String?,
    val websiteUrl: String,
    val mapsQuery: String,
    val latitude: Double,
    val longitude: Double
)

enum class ShelterDialogTab(val label: String, val emoji: String) {
    ADOPTION("À adopter", "🐾"),
    DIRECTORY("Refuges SPA", "🏡"),
    VOLUNTEER("Bénévolat", "🤝")
}

data class NeighborhoodCoWalkRequest(
    val id: String = UUID.randomUUID().toString(),
    val requesterId: String,
    val requesterName: String,
    val reasonBadge: String, // ex: "Senior", "Convalescence", "Semaine chargée"
    val dogName: String,
    val dogBreed: String,
    val dogSize: String,
    val sector: String,
    val scheduleText: String,
    val notes: String,
    val helperId: String = "",
    val helperName: String = "",
    val isMatched: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class TimeCreditTransaction(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val deltaPoints: Int,
    val partnerName: String,
    val timestampDisplay: String,
    val createdAt: Long = System.currentTimeMillis()
)

// ============================================================
// 2. RENCONTRES, AFFINITÉS & MESSAGERIE
// ============================================================

data class AffinityBreakdown(
    val totalPercent: Int,
    val reasons: List<String>
)

data class WouldYouRatherQuestion(
    val id: String,
    val optionA: String,
    val optionB: String,
    val categoryEmoji: String
)

data class WalkPollOption(
    val id: String,
    val label: String,
    val voterIds: List<String> = emptyList()
)

data class WalkPoll(
    val id: String = UUID.randomUUID().toString(),
    val walkId: String,
    val question: String,
    val authorName: String,
    val options: List<WalkPollOption>,
    val createdAt: Long = System.currentTimeMillis()
)

data class SharedWalkPhoto(
    val id: String = UUID.randomUUID().toString(),
    val walkId: String,
    val walkTitle: String,
    val authorName: String,
    val dogName: String,
    val photoUri: String,
    val caption: String = "",
    val timestampDisplay: String,
    val createdAt: Long = System.currentTimeMillis()
)

// ============================================================
// 3. CARTE, BALADES & GAMIFICATION
// ============================================================

data class WalkGpsTrack(
    val id: String = UUID.randomUUID().toString(),
    val spotName: String,
    val dogName: String,
    val distanceKm: Double,
    val durationMinutes: Int,
    val estimatedDogCalories: Int,
    val dateDisplay: String,
    val createdAt: Long = System.currentTimeMillis()
)

enum class WazeReportType(val label: String, val emoji: String, val colorHex: Long) {
    FOUNTAIN_OFF("Fontaine coupée", "🚰", 0xFF0288D1),
    BAGS_EMPTY("Distributeur sacs vide", "🧻", 0xFFF57C00),
    MUDDY_FIELD("Parc très boueux", "🥾", 0xFF6D4C41),
    BROKEN_GATE("Portail / clôture cassé", "🚧", 0xFFD32F2F),
    NEW_AMENITY("Nouveau point d'eau / banc", "✨", 0xFF2E7D32)
}

data class WazeMapReport(
    val id: String = UUID.randomUUID().toString(),
    val type: WazeReportType,
    val locationName: String,
    val sector: String,
    val note: String,
    val reporterName: String,
    val confirmations: Int = 1,
    val timestampDisplay: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class SeasonalVigilanceZone(
    val id: String,
    val title: String,
    val emoji: String,
    val category: String, // "Chasse", "Tiques", "Nidification"
    val activePeriod: String,
    val sector: String,
    val riskLevel: String,
    val advice: String,
    val colorHex: Long
)

data class CustomLoopSuggestion(
    val title: String,
    val spotName: String,
    val durationMinutes: Int,
    val distanceKm: Double,
    val terrainSummary: String,
    val highlights: List<String>,
    val safetyTip: String
)

data class MonthlyChallenge(
    val id: String,
    val title: String,
    val emoji: String,
    val description: String,
    val targetCount: Int,
    val currentProgress: Int,
    val badgeReward: String,
    val rankSummary: String
)

// ============================================================
// 4. PET-SITTING PRO & ORGANISATION DES RDV
// ============================================================

data class DogCarePassport(
    val vetName: String = "",
    val vetPhone: String = "",
    val icadNumber: String = "",
    val kibbleGramsPerDay: String = "",
    val allergies: String = "",
    val fearsAndTriggers: String = "",
    val knownCommands: String = ""
)

data class ProClientReview(
    val id: String = UUID.randomUUID().toString(),
    val proId: String,
    val appointmentId: String,
    val authorName: String,
    val dogName: String,
    val stars: Int,
    val comment: String,
    val dateDisplay: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class ProRevenueSummary(
    val totalAppointments: Int,
    val completedCount: Int,
    val ongoingOrConfirmedCount: Int,
    val estimatedHours: Double,
    val estimatedRevenueEur: Int
)

// ============================================================
// 5. SANTÉ, ÉDUCATION & SÉCURITÉ QUOTIDIENNE
// ============================================================

enum class ToxicityLevel(val label: String, val emoji: String, val colorHex: Long) {
    SAFE("Sûr avec modération", "✅", 0xFF2E7D32),
    CAUTION("À éviter / Précaution", "⚠️", 0xFFF57C00),
    TOXIC_URGENT("TOXIQUE · Urgence Véto", "☠️", 0xFFC62828)
}

data class FoodToxicityItem(
    val id: String,
    val name: String,
    val category: String, // "Aliment", "Plante", "Produit"
    val level: ToxicityLevel,
    val symptoms: String,
    val actionAdvice: String
)

data class TrainingStepItem(
    val id: String,
    val title: String,
    val instruction: String
)

data class PositiveTrainingModule(
    val id: String,
    val title: String,
    val emoji: String,
    val difficulty: String,
    val durationTip: String,
    val goal: String,
    val steps: List<TrainingStepItem>
)

data class TravelChecklistItem(
    val id: String,
    val label: String,
    val categoryEmoji: String,
    val tip: String,
    val isChecked: Boolean = false
)
