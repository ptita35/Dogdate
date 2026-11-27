package com.example

import com.example.data.DogDatingData
import com.example.data.ExtendedDogDateData
import com.example.model.PetSittingServiceType
import com.example.model.ProAppointment
import com.example.model.ProAppointmentStatus
import com.example.model.WalkTimeSlot
import com.example.ui.UserProfileData
import com.example.ui.components.DogReadinessQuizBank
import com.example.ui.components.ReadinessVerdictLevel
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun `dog readiness quiz gives FULLY_READY for optimal answers`() {
    val bestAnswers = DogReadinessQuizBank.QUESTIONS.associate { q ->
      q.id to q.options.maxBy { it.points }
    }
    val result = DogReadinessQuizBank.evaluate(bestAnswers)
    assertEquals(100, result.totalPercent)
    assertTrue(result.redFlags.isEmpty())
    assertEquals(ReadinessVerdictLevel.FULLY_READY, result.verdict)
  }

  @Test
  fun `dog readiness quiz gives NOT_READY and red flags for risky answers`() {
    val worstAnswers = DogReadinessQuizBank.QUESTIONS.associate { q ->
      q.id to q.options.minBy { it.points }
    }
    val result = DogReadinessQuizBank.evaluate(worstAnswers)
    assertTrue(result.totalPercent < 45)
    assertTrue(result.redFlags.size >= 5)
    assertEquals(ReadinessVerdictLevel.NOT_READY, result.verdict)
  }

  @Test
  fun `dog readiness quiz caps verdict when multiple critical red flags exist`() {
    val answersWithTwoRedFlags = DogReadinessQuizBank.QUESTIONS.associate { q ->
      val chosen = if (q.id == 2 || q.id == 3) {
        q.options.minBy { it.points } // 0 pts + critical red flag each
      } else {
        q.options.maxBy { it.points }
      }
      q.id to chosen
    }
    val result = DogReadinessQuizBank.evaluate(answersWithTwoRedFlags)
    assertEquals(80, result.totalPercent)
    assertEquals(2, result.redFlags.size)
    assertEquals(ReadinessVerdictLevel.NEEDS_PREPARATION, result.verdict)
  }

  @Test
  fun `affinity breakdown stays within 60-99 and gives clear reasons`() {
    val target = com.example.model.DatingProfile(
      id = "fixture_target",
      human = com.example.model.HumanProfile(
        id = "h_target",
        name = "Test",
        gender = com.example.model.UserGender.FEMME,
        datingIntent = com.example.model.DatingIntent.AMITIE,
        age = 29,
        profession = "Architecte",
        city = "Rennes",
        distanceKm = 1.2,
        bio = "Balades canines",
        favoriteSpots = listOf("Parc du Thabor"),
        walkHabits = "Soir",
        walkTimeSlots = listOf(WalkTimeSlot.SOIREE_19H)
      ),
      dog = com.example.model.DogProfile(
        name = "Buddy",
        breed = com.example.model.DogBreed.GOLDEN_RETRIEVER,
        ageYears = 3,
        size = com.example.model.DogSize.MOYEN,
        energy = com.example.model.DogEnergy.EQUILIBRE,
        playStyle = com.example.model.DogPlayStyle.SPRINTER,
        goodWithKids = true,
        temperament = listOf("Joueur")
      ),
      compatibilityPercentage = 85
    )
    val user = UserProfileData(
      hasPet = true,
      dogPlayStyle = target.dog.playStyle,
      walkTimeSlots = target.human.walkTimeSlots.ifEmpty { listOf(WalkTimeSlot.SOIREE_19H) },
      favoriteWalkSpot = "Parc du Thabor"
    )
    val breakdown = ExtendedDogDateData.computeAffinityBreakdown(user, target)
    assertTrue(breakdown.totalPercent in 60..99)
    assertTrue(breakdown.reasons.isNotEmpty())
  }

  @Test
  fun `ideal dog profile recommends calm adult for calm apartment lifestyle`() {
    val rec = ExtendedDogDateData.computeIdealDogProfile(
      housing = "APPARTEMENT",
      dailyWalkMinutes = 30,
      activityLevel = "CALME",
      hasYoungKidsOrCats = true,
      isFirstDog = true
    )
    assertTrue(rec.title.contains("Calme", ignoreCase = true))
    assertTrue(rec.breedsToAvoid.isNotEmpty())
  }

  @Test
  fun `custom walk loop respects puppy duration cap`() {
    val loop = ExtendedDogDateData.generateCustomWalkLoop(
      durationMinutes = 75,
      dogProfileMode = "CHIOT"
    )
    assertTrue(loop.durationMinutes <= 35)
    assertTrue(loop.distanceKm <= 1.8)
  }

  @Test
  fun `pro revenue summary sums only completed appointments and builds csv`() {
    val appointments = listOf(
      ProAppointment(
        clientName = "Clara",
        dogName = "Milo",
        serviceType = PetSittingServiceType.PROMENADE_PRO,
        dateDisplay = "10/05/2026",
        timeSlot = "09h-10h",
        priceLabel = "20 €",
        status = ProAppointmentStatus.TERMINE
      ),
      ProAppointment(
        clientName = "Lucas",
        dogName = "Rex",
        serviceType = PetSittingServiceType.GARDE_DOMICILE,
        dateDisplay = "11/05/2026",
        timeSlot = "14h-18h",
        priceLabel = "35 €",
        status = ProAppointmentStatus.CONFIRME
      )
    )
    val summary = ExtendedDogDateData.computeProRevenueSummary(appointments)
    assertEquals(2, summary.totalAppointments)
    assertEquals(1, summary.completedCount)
    assertEquals(1, summary.ongoingOrConfirmedCount)
    assertEquals(20, summary.estimatedRevenueEur)

    val csv = ExtendedDogDateData.buildProRevenueCsv("Rennes Dog Care", appointments)
    assertTrue(csv.contains("Clara"))
    assertTrue(csv.contains("Milo"))
  }

  @Test
  fun `beta feedback helper validates rating and builds structured report with multi-select and next beta alerts`() {
    assertEquals("Pro Pet-Sitter", com.example.ui.components.BetaFeedbackHelper.defaultModeForProfile(UserProfileData(isProAccount = true)))
    assertEquals("Sans animal", com.example.ui.components.BetaFeedbackHelper.defaultModeForProfile(UserProfileData(hasPet = false, isProAccount = false)))

    val invalid = com.example.ui.components.BetaFeedbackSubmission(
      testedMode = "Maître avec chien",
      overallRating = 0,
      ergonomicsRating = "Très fluide ✨",
      favoriteFeatures = emptySet(),
      improvementAreas = emptySet(),
      bugStatuses = setOf("Aucun souci 🎉"),
      affectedScreens = emptySet(),
      improvementDetails = "",
      priorityNextFeatures = emptySet(),
      suggestionsText = "",
      npsScore = 8,
      allowFollowUp = false,
      participantUsername = "",
      followUpEmail = ""
    )
    assertFalse(com.example.ui.components.BetaFeedbackHelper.isSubmissionValid(invalid))

    val bugSet = com.example.ui.components.BetaFeedbackHelper.toggleBugStatus(
      setOf("Aucun souci 🎉"),
      "Problème visuel / mise en page"
    )
    val multiBugSet = com.example.ui.components.BetaFeedbackHelper.toggleBugStatus(
      bugSet,
      "Lenteur / blocage"
    )
    assertEquals(setOf("Problème visuel / mise en page", "Lenteur / blocage"), multiBugSet)
    assertEquals(
      setOf("Aucun souci 🎉"),
      com.example.ui.components.BetaFeedbackHelper.toggleBugStatus(multiBugSet, "Aucun souci 🎉")
    )

    val valid = invalid.copy(
      overallRating = 4,
      favoriteFeatures = setOf("Rencontres & Découverte", "Carte Rennes & Signalements", "Bien-être, Alimentation & Éduc"),
      improvementAreas = setOf("Interface trop dense", "Navigation entre onglets"),
      bugStatuses = multiBugSet,
      affectedScreens = setOf("Carte / Parcs", "Messages & Favoris"),
      improvementDetails = "Rendre les filtres plus compacts",
      priorityNextFeatures = setOf("Alléger les écrans", "Plus de filtres de recherche"),
      suggestionsText = "Ajouter un mode sombre automatique le soir",
      npsScore = 9,
      allowFollowUp = true,
      participantUsername = "CamilleRennes",
      followUpEmail = "test@rennes.fr",
      betaReleaseNotificationChannel = "Notification App + E-mail"
    )
    assertTrue(com.example.ui.components.BetaFeedbackHelper.isSubmissionValid(valid))
    val subject = com.example.ui.components.BetaFeedbackHelper.buildSubject(valid)
    assertTrue(subject.contains("4/5"))
    assertTrue(subject.contains("NPS 9/10"))

    val report = com.example.ui.components.BetaFeedbackHelper.buildFormattedReport(valid, "Camille", "Rennes Thabor")
    assertTrue(report.contains("CamilleRennes"))
    assertTrue(report.contains("Rennes Thabor"))
    assertTrue(report.contains("Carte Rennes & Signalements"))
    assertTrue(report.contains("Interface trop dense, Navigation entre onglets"))
    assertTrue(report.contains("Problème visuel / mise en page, Lenteur / blocage"))
    assertTrue(report.contains("Carte / Parcs, Messages & Favoris"))
    assertTrue(report.contains("Alléger les écrans, Plus de filtres de recherche"))
    assertTrue(report.contains("test@rennes.fr"))

    assertEquals("Google AI studio", com.example.utils.GoogleSheetsBetaHelper.BETA_DRIVE_FOLDER_NAME)
    val sheetRow = com.example.utils.GoogleSheetsBetaHelper.buildSheetRow(
      submission = valid,
      userName = "Camille",
      locality = "Rennes Thabor",
      userEmail = "fallback@rennes.fr",
      accountUid = "uid_test_123",
      dateDisplay = "27/11/2026 11:00"
    )
    assertEquals(com.example.utils.GoogleSheetsBetaHelper.headerRow.size, sheetRow.size)
    assertTrue(sheetRow.contains("CamilleRennes"))
    assertTrue(sheetRow.contains("test@rennes.fr"))
    assertTrue(sheetRow.contains("À notifier dès nouvelle version Bêta"))
  }

  @Test
  fun `admin messaging category inference and status display work correctly`() {
    assertEquals("BETA", com.example.utils.BackgroundEmailHelper.inferCategoryFromRequestType("QUESTIONNAIRE_BETA"))
    assertEquals("CERTIFICATION", com.example.utils.BackgroundEmailHelper.inferCategoryFromRequestType("CERTIFICATION"))
    assertEquals("GENERAL", com.example.utils.BackgroundEmailHelper.inferCategoryFromRequestType("MESSAGE_SUPPORT"))

    val replied = com.example.ui.components.UserAdminMessagingHelper.statusDisplay("REPONDU", false)
    assertTrue(replied.first.contains("Réponse"))

    val resolved = com.example.ui.components.UserAdminMessagingHelper.statusDisplay("", true)
    assertTrue(resolved.first.contains("Résolu"))
  }

  @Test
  fun `admin console analytics computes beta stats and filters inbox items`() {
    val items = listOf(
      com.example.model.AdminInboxItem(
        id = "1",
        userName = "Camille",
        senderEmail = "camille@rennes.fr",
        subject = "[Bêta DogDate] 5/5 · NPS 10/10",
        message = "Super appli!",
        requestType = "QUESTIONNAIRE_BETA",
        category = "BETA",
        priority = "NORMALE",
        isProcessed = false
      ),
      com.example.model.AdminInboxItem(
        id = "2",
        userName = "Lucas",
        senderEmail = "lucas@rennes.fr",
        subject = "[Bêta DogDate] 3/5 · NPS 6/10",
        message = "Un peu dense",
        requestType = "QUESTIONNAIRE_BETA",
        category = "BETA",
        priority = "NORMALE",
        isProcessed = true
      ),
      com.example.model.AdminInboxItem(
        id = "3",
        userName = "Claire",
        senderEmail = "claire@rennes.fr",
        subject = "Blocage urgent compte",
        message = "Impossible de modifier ma photo",
        requestType = "MESSAGE_SUPPORT",
        category = "BUG",
        priority = "URGENTE",
        isProcessed = false
      )
    )

    val stats = com.example.ui.components.AdminConsoleAnalytics.computeBetaStats(items)
    assertEquals(2, stats.totalCount)
    assertEquals(4.0, stats.averageRating, 0.01)
    assertEquals(8.0, stats.averageNps, 0.01)

    val urgent = com.example.ui.components.AdminConsoleAnalytics.filterInboxItems(items, "", "URGENT")
    assertEquals(1, urgent.size)
    assertEquals("3", urgent.first().id)

    val search = com.example.ui.components.AdminConsoleAnalytics.filterInboxItems(items, "camille", "ALL")
    assertEquals(1, search.size)
    assertEquals("1", search.first().id)
  }

  @Test
  fun `daily tools helper computes consecutive streak, nutrition and realistic dog age`() {
    // 1. Série consécutive : validation hier -> aujourd'hui incrémente la série
    val (incStreak, incDay) = com.example.data.DogDailyToolsHelper.computeUpdatedStreak(
      currentStreak = 3,
      lastStreakDay = "2026-11-23",
      todayKey = "2026-11-24",
      yesterdayKey = "2026-11-23",
      completedCount = 6,
      totalTasksCount = 6
    )
    assertEquals(4, incStreak)
    assertEquals("2026-11-24", incDay)

    // 2. Rupture de série (dernier jour il y a 3 jours) -> repart à 1
    val (resetStreak, resetDay) = com.example.data.DogDailyToolsHelper.computeUpdatedStreak(
      currentStreak = 5,
      lastStreakDay = "2026-11-20",
      todayKey = "2026-11-24",
      yesterdayKey = "2026-11-23",
      completedCount = 6,
      totalTasksCount = 6
    )
    assertEquals(1, resetStreak)
    assertEquals("2026-11-24", resetDay)

    // 3. Calculateur ration & eau
    val nutrition = com.example.data.DogDailyToolsHelper.computeDailyNutrition(
      weightKg = 20.0,
      lifeStage = "ADULTE",
      isSterilized = true,
      activityLevel = "MODERE"
    )
    assertTrue(nutrition.dailyKibbleGrams in 200..360)
    assertTrue(nutrition.dailyWaterMl >= 1000)
    assertEquals(2, nutrition.mealsPerDay)

    // 4. Convertisseur âge réel selon gabarit
    val smallSenior = com.example.data.DogDailyToolsHelper.computeHumanEquivalentAge(10, com.example.model.DogSize.PETIT)
    val largeSenior = com.example.data.DogDailyToolsHelper.computeHumanEquivalentAge(10, com.example.model.DogSize.GRAND)
    assertTrue(largeSenior.humanYears > smallSenior.humanYears)
  }

  @Test
  fun `menu layout style resolves storage keys and exposes multiple options`() {
    val entries = com.example.ui.components.MenuLayoutStyle.entries
    assertEquals(4, entries.size)
    entries.forEach { style ->
      assertEquals(style, com.example.ui.components.MenuLayoutStyle.fromStorageKey(style.name))
      assertTrue(style.title.isNotBlank())
      assertTrue(style.subtitle.isNotBlank())
    }
    assertEquals(
      com.example.ui.components.MenuLayoutStyle.BARRE_CENTRE,
      com.example.ui.components.MenuLayoutStyle.fromStorageKey("UNKNOWN_KEY")
    )
    assertEquals(
      com.example.ui.components.MenuLayoutStyle.BARRE_CENTRE,
      com.example.ui.components.MenuLayoutStyle.fromStorageKey(null)
    )
  }

  @Test
  fun `ban identifier helper normalizes email and french phone numbers with deterministic SHA-256 hashes`() {
    val normEmail = com.example.model.BanIdentifierHelper.normalizeEmail("  User.Name@Example.FR ")
    assertEquals("user.name@example.fr", normEmail)
    assertEquals("", com.example.model.BanIdentifierHelper.normalizeEmail("invalid-email"))

    val frPhoneLocal = com.example.model.BanIdentifierHelper.normalizePhoneNumber("06 12 34 56 78")
    val frPhoneIntl = com.example.model.BanIdentifierHelper.normalizePhoneNumber("+33 6 12 34 56 78")
    assertEquals("+33612345678", frPhoneLocal)
    assertEquals(frPhoneIntl, frPhoneLocal)

    val hash1 = com.example.model.BanIdentifierHelper.hashIdentifier("phone", frPhoneLocal)
    val hash2 = com.example.model.BanIdentifierHelper.hashIdentifier("phone", frPhoneIntl)
    assertEquals(64, hash1.length)
    assertEquals(hash1, hash2)
  }

  @Test
  fun `surveillance window helper computes 14 day window progress and remaining days`() {
    val start = 1_700_000_000_000L
    val until = com.example.model.SurveillanceWindowHelper.computeUntilMillis(start)
    assertEquals(start + 14L * 24L * 60L * 60L * 1000L, until)

    val (day1, rem1) = com.example.model.SurveillanceWindowHelper.computeProgress(start, until, start + 1_000L)
    assertEquals(1, day1)
    assertEquals(14, rem1)

    val (day8, rem8) = com.example.model.SurveillanceWindowHelper.computeProgress(
      start,
      until,
      start + 7L * 24L * 60L * 60L * 1000L
    )
    assertEquals(8, day8)
    assertEquals(7, rem8)

    val (day14, remEnd) = com.example.model.SurveillanceWindowHelper.computeProgress(start, until, until + 1000L)
    assertEquals(14, day14)
    assertEquals(0, remEnd)
  }

  @Test
  fun `evening sitting enums, revenue calculation, and wellbeing datasets are properly configured`() {
    assertTrue(com.example.model.DogHelpType.entries.contains(com.example.model.DogHelpType.GARDE_SOIREE))
    assertTrue(PetSittingServiceType.entries.contains(PetSittingServiceType.GARDE_SOIREE))

    val eveningAppt = ProAppointment(
      clientName = "Nadia",
      dogName = "Luna",
      serviceType = PetSittingServiceType.GARDE_SOIREE,
      dateDisplay = "27/11/2026",
      timeSlot = "19h30-23h30",
      priceLabel = "",
      status = ProAppointmentStatus.TERMINE
    )
    val summary = ExtendedDogDateData.computeProRevenueSummary(listOf(eveningAppt))
    assertEquals(1, summary.completedCount)
    assertEquals(25, summary.estimatedRevenueEur)
    assertEquals(3.5, summary.estimatedHours, 0.01)

    assertTrue(ExtendedDogDateData.EVENING_SITTING_OCCASIONS.size >= 4)
    assertTrue(ExtendedDogDateData.ANIMAL_WELLBEING_BENEFITS.size >= 3)
    assertTrue(ExtendedDogDateData.OWNER_WELLBEING_BENEFITS.size >= 3)
    assertTrue(ExtendedDogDateData.EVENING_CARE_CHECKLIST.size >= 4)
  }
}
