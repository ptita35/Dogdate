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
      favoriteFeatures = setOf("Rencontres & Découverte", "Carte France & Signalements", "Bien-être, Alimentation & Éduc"),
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
    assertTrue(report.contains("Carte France & Signalements"))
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

  @Test
  fun `waze freshness helper formats relative timestamps accurately`() {
    val now = 1_750_000_000_000L
    assertEquals("À l'instant", com.example.ui.components.WazeFreshnessHelper.formatRelativeAge(now - 20_000L, now))
    assertEquals("il y a 15 min", com.example.ui.components.WazeFreshnessHelper.formatRelativeAge(now - 15 * 60_000L, now))
    assertEquals("il y a 3 h", com.example.ui.components.WazeFreshnessHelper.formatRelativeAge(now - 3 * 60 * 60_000L, now))
    assertEquals("il y a 2 j", com.example.ui.components.WazeFreshnessHelper.formatRelativeAge(now - 2 * 24 * 60 * 60_000L, now))
  }

  @Test
  fun `sitting filter helper filters by type, time slot, and sector`() {
    val items = listOf(
      com.example.model.DogSittingHelpRequest(
        id = "s1",
        authorId = "u1",
        authorName = "Camille",
        authorPhone = "",
        dogName = "Rex",
        dogBreed = "Labrador",
        helpType = com.example.model.DogHelpType.GARDE_SOIREE,
        sector = "Rennes (Centre / Thabor)",
        dateDisplay = "Vendredi soir 20h",
        message = "Resto"
      ),
      com.example.model.DogSittingHelpRequest(
        id = "s2",
        authorId = "u2",
        authorName = "Lucas",
        authorPhone = "",
        dogName = "Milo",
        dogBreed = "Beagle",
        helpType = com.example.model.DogHelpType.WEEKEND_VACANCES,
        sector = "Rennes (Villejean)",
        dateDisplay = "Samedi - Dimanche",
        message = "Week-end"
      ),
      com.example.model.DogSittingHelpRequest(
        id = "s3",
        authorId = "u3",
        authorName = "Nadia",
        authorPhone = "",
        dogName = "Luna",
        dogBreed = "Cocker",
        helpType = com.example.model.DogHelpType.PROPOSITION_AIDE,
        sector = "Rennes (Gayeulles)",
        dateDisplay = "Disponible en soirée",
        message = "Je peux garder"
      )
    )

    val evening = com.example.ui.screens.SittingFilterHelper.filterRequests(
      requests = items,
      helpTypeFilter = null,
      timeFilter = com.example.ui.screens.SittingTimeFilter.SOIREE,
      sectorFilter = null
    )
    assertEquals(listOf("s1", "s3"), evening.map { it.id })

    val thabor = com.example.ui.screens.SittingFilterHelper.filterRequests(
      requests = items,
      helpTypeFilter = null,
      timeFilter = com.example.ui.screens.SittingTimeFilter.TOUTES,
      sectorFilter = "Thabor"
    )
    assertEquals(listOf("s1"), thabor.map { it.id })

    val offers = com.example.ui.screens.SittingFilterHelper.filterRequests(
      requests = items,
      helpTypeFilter = null,
      timeFilter = com.example.ui.screens.SittingTimeFilter.PROPOSITION,
      sectorFilter = null
    )
    assertEquals(listOf("s3"), offers.map { it.id })
  }

  @Test
  fun `chat filter helper filters matches by human name, dog name, city, or message text`() {
    val profileA = com.example.model.DatingProfile(
      id = "p1",
      human = com.example.model.HumanProfile(
        id = "h1", name = "Claire", gender = com.example.model.UserGender.FEMME,
        datingIntent = com.example.model.DatingIntent.AMITIE, age = 28, profession = "Designer",
        city = "Rennes Thabor", distanceKm = 1.0, bio = "", favoriteSpots = emptyList(), walkHabits = ""
      ),
      dog = com.example.model.DogProfile(
        name = "Pixel", breed = com.example.model.DogBreed.BORDER_COLLIE, ageYears = 2,
        size = com.example.model.DogSize.MOYEN, energy = com.example.model.DogEnergy.TRES_ACTIF,
        playStyle = com.example.model.DogPlayStyle.SPRINTER, goodWithKids = true, temperament = emptyList()
      ),
      compatibilityPercentage = 90
    )
    val profileB = profileA.copy(
      id = "p2",
      human = profileA.human.copy(id = "h2", name = "Thomas", city = "Beaulieu"),
      dog = profileA.dog.copy(name = "Oscar")
    )
    val m1 = com.example.model.MatchItem(
      id = "m1",
      profile = profileA,
      matchedDate = "Aujourd'hui",
      messages = listOf(com.example.model.ChatMessage(id = "msg1", sender = "THEM", text = "Dispo pour la garde soirée vendredi ?", timestamp = "19:30"))
    )
    val m2 = com.example.model.MatchItem(
      id = "m2",
      profile = profileB,
      matchedDate = "Hier",
      messages = listOf(com.example.model.ChatMessage(id = "msg2", sender = "THEM", text = "Balade aux Gayeulles demain ?", timestamp = "10:15"))
    )

    assertEquals(2, com.example.ui.screens.ChatFilterHelper.filterMatches(listOf(m1, m2), "").size)
    assertEquals(listOf("m1"), com.example.ui.screens.ChatFilterHelper.filterMatches(listOf(m1, m2), "pixel").map { it.id })
    assertEquals(listOf("m1"), com.example.ui.screens.ChatFilterHelper.filterMatches(listOf(m1, m2), "soirée").map { it.id })
    assertEquals(listOf("m2"), com.example.ui.screens.ChatFilterHelper.filterMatches(listOf(m1, m2), "beaulieu").map { it.id })
  }

  @Test
  fun `shelter data defaults are empty of demo data and directory filter matches city`() {
    assertTrue(ExtendedDogDateData.ILLE_ET_VILAINE_SHELTERS.isEmpty())
    assertTrue(ExtendedDogDateData.SHELTER_ADOPTABLE_DOGS.isEmpty())

    val fixtures = listOf(
      com.example.model.ShelterDirectoryEntry(
        id = "f1",
        name = "Refuge Test Rennes",
        networkLabel = "Partenaire",
        city = "Rennes",
        address = "Secteur Rennes",
        servicesSummary = "Adoption",
        phone = null,
        websiteUrl = "https://example.org",
        mapsQuery = "Refuge SPA",
        latitude = 48.1,
        longitude = -1.6
      ),
      com.example.model.ShelterDirectoryEntry(
        id = "f2",
        name = "Refuge Test Malo",
        networkLabel = "Partenaire",
        city = "Saint-Malo",
        address = "Secteur Saint-Malo",
        servicesSummary = "Bénévolat",
        phone = null,
        websiteUrl = "https://example.org",
        mapsQuery = "Refuge SPA",
        latitude = 48.6,
        longitude = -2.0
      )
    )
    assertEquals(listOf("f1"), com.example.ui.components.ShelterFilterHelper.filterDirectory(fixtures, "Rennes").map { it.id })
    assertEquals(listOf("f2"), com.example.ui.components.ShelterFilterHelper.filterDirectory(fixtures, "Saint-Malo").map { it.id })
  }

  @Test
  fun `shelter filter helper filters dogs by query, compatibility, size, and favorites`() {
    val d1 = com.example.model.ShelterAdoptableDog(
      id = "sd1",
      name = "Bounty",
      breed = "Croisé Épagneul",
      ageLabel = "4 ans",
      sizeLabel = "Moyen (16 kg)",
      gender = "Mâle",
      shelterName = "Refuge SPA de Rennes",
      city = "Rennes",
      phone = "",
      emoji = "🐕",
      energyLabel = "Calme",
      goodWithDogs = true,
      goodWithCats = true,
      goodWithKids = true,
      story = "Doux en balade",
      idealFamily = "Appartement calme",
      photoHintColorHex = 0xFFE8F5E9
    )
    val d2 = d1.copy(
      id = "sd2",
      name = "Rex",
      breed = "Malinois",
      sizeLabel = "Grand (30 kg)",
      energyLabel = "Sportif",
      goodWithCats = false,
      goodWithDogs = false,
      goodWithKids = false
    )
    val all = listOf(d1, d2)

    assertEquals(listOf("sd1"), com.example.ui.components.ShelterFilterHelper.filterDogs(all, calmOnly = true, goodWithCats = true).map { it.id })
    assertEquals(listOf("sd2"), com.example.ui.components.ShelterFilterHelper.filterDogs(all, sizeFilter = "Grand").map { it.id })
    assertEquals(listOf("sd1"), com.example.ui.components.ShelterFilterHelper.filterDogs(all, query = "épagneul").map { it.id })
    assertEquals(listOf("sd2"), com.example.ui.components.ShelterFilterHelper.filterDogs(all, favoritesOnlyIds = setOf("sd2")).map { it.id })

    val subj = com.example.ui.components.ShelterFilterHelper.buildInquirySubject("Demande d'adoption", "Refuge SPA de Rennes", "Bounty")
    assertEquals("Demande d'adoption · Refuge SPA de Rennes (Bounty)", subj)
  }

  @Test
  fun `subscription catalog maps premium and pro SKUs and free tier limits consistently`() {
    assertEquals(4, com.example.billing.SubscriptionCatalog.ALL_SUBSCRIPTION_SKUS.size)
    assertTrue(com.example.billing.SubscriptionCatalog.SKU_PREMIUM_MONTHLY in com.example.billing.SubscriptionCatalog.PREMIUM_SKUS)
    assertTrue(com.example.billing.SubscriptionCatalog.SKU_PREMIUM_YEARLY in com.example.billing.SubscriptionCatalog.PREMIUM_SKUS)
    assertFalse(com.example.billing.SubscriptionCatalog.SKU_PRO_MONTHLY in com.example.billing.SubscriptionCatalog.PREMIUM_SKUS)

    assertTrue(com.example.billing.SubscriptionCatalog.SKU_PRO_MONTHLY in com.example.billing.SubscriptionCatalog.PRO_SKUS)
    assertTrue(com.example.billing.SubscriptionCatalog.SKU_PRO_YEARLY in com.example.billing.SubscriptionCatalog.PRO_SKUS)
    assertFalse(com.example.billing.SubscriptionCatalog.SKU_PREMIUM_MONTHLY in com.example.billing.SubscriptionCatalog.PRO_SKUS)

    assertEquals(15, com.example.ui.DogDatingViewModel.FREE_DAILY_LIKES_LIMIT)
    assertEquals(1, com.example.ui.DogDatingViewModel.FREE_DAILY_SUPER_WOOF_LIMIT)
    assertEquals(5, com.example.ui.DogDatingViewModel.PREMIUM_DAILY_SUPER_WOOF_LIMIT)
    assertEquals(1, com.example.ui.DogDatingViewModel.FREE_PRO_MAX_ACTIVE_OFFERS)

    val defaultUser = UserProfileData()
    assertFalse(defaultUser.isPremium)
    assertFalse(defaultUser.isProSubscribed)
  }

  @Test
  fun `priority paid pro pet sitting offers sort ahead of newer standard pro offers`() {
    val newerStandard = com.example.model.PetSittingOffer(
      id = "offer_std",
      providerId = "u1",
      providerName = "Paul",
      businessName = "Balades Rennes",
      serviceType = PetSittingServiceType.PROMENADE_PRO,
      title = "Promenade 45 min",
      sector = "Thabor",
      priceDisplay = "15 €",
      isPriorityPro = false,
      createdAt = 2_000_000L
    )
    val olderPriority = newerStandard.copy(
      id = "offer_prio",
      providerId = "u2",
      businessName = "Elite Dog Care",
      isPriorityPro = true,
      createdAt = 1_000_000L
    )

    val sorted = listOf(newerStandard, olderPriority).sortedWith(
      compareByDescending<com.example.model.PetSittingOffer> { it.isPriorityPro }
        .thenByDescending { it.createdAt }
    )
    assertEquals(listOf("offer_prio", "offer_std"), sorted.map { it.id })
  }

  @Test
  fun `discovery filter helper falls back to wider distance when default 50km radius yields zero matches`() {
    val farProfile = com.example.model.DatingProfile(
      id = "user_far_1",
      human = com.example.model.HumanProfile(
        id = "h_far_1",
        name = "Camille",
        gender = com.example.model.UserGender.FEMME,
        datingIntent = com.example.model.DatingIntent.AMITIE,
        age = 28,
        profession = "Vétérinaire",
        city = "Rennes",
        distanceKm = 8200.0,
        bio = "Passionnée d'animaux",
        favoriteSpots = listOf("Parc du Thabor"),
        walkHabits = "Matin et soir",
        hasPet = false
      ),
      dog = com.example.model.DogProfile(
        name = "Sans animal",
        breed = com.example.model.DogBreed.GOLDEN_RETRIEVER,
        ageYears = 0,
        size = com.example.model.DogSize.PETIT,
        energy = com.example.model.DogEnergy.CALME
      ),
      compatibilityPercentage = 85
    )

    val defaultResult = com.example.ui.DiscoveryFilterHelper.filterProfiles(
      profiles = listOf(farProfile),
      criteria = com.example.model.FilterCriteria(maxDistanceKm = 50f),
      userPreferences = UserProfileData(isAccountCreated = false),
      currentUserId = "me_123",
      isIgnoredOrAdmin = { false }
    )
    assertTrue(defaultResult.usedDistanceFallback)
    assertEquals(listOf("user_far_1"), defaultResult.profiles.map { it.id })

    val strictResult = com.example.ui.DiscoveryFilterHelper.filterProfiles(
      profiles = listOf(farProfile),
      criteria = com.example.model.FilterCriteria(maxDistanceKm = 10f),
      userPreferences = UserProfileData(isAccountCreated = false),
      currentUserId = "me_123",
      isIgnoredOrAdmin = { false }
    )
    assertFalse(strictResult.usedDistanceFallback)
    assertTrue(strictResult.profiles.isEmpty())

    assertEquals(0, com.example.ui.DiscoveryFilterHelper.clampDeckIndex(4, 0))
    assertEquals(2, com.example.ui.DiscoveryFilterHelper.clampDeckIndex(5, 2))
    assertEquals(1, com.example.ui.DiscoveryFilterHelper.clampDeckIndex(1, 3))
  }

  @Test
  fun `sponsor ad triggers every 20 swipes for non-premium non-admin users and rotates active ads`() {
    assertFalse(com.example.ui.DiscoveryFilterHelper.shouldShowSponsorAdForSwipeCount(0, isAdmin = false, isPremium = false))
    assertFalse(com.example.ui.DiscoveryFilterHelper.shouldShowSponsorAdForSwipeCount(19, isAdmin = false, isPremium = false))
    assertTrue(com.example.ui.DiscoveryFilterHelper.shouldShowSponsorAdForSwipeCount(20, isAdmin = false, isPremium = false))
    assertFalse(com.example.ui.DiscoveryFilterHelper.shouldShowSponsorAdForSwipeCount(21, isAdmin = false, isPremium = false))
    assertTrue(com.example.ui.DiscoveryFilterHelper.shouldShowSponsorAdForSwipeCount(40, isAdmin = false, isPremium = false))
    assertTrue(com.example.ui.DiscoveryFilterHelper.shouldShowSponsorAdForSwipeCount(60, isAdmin = false, isPremium = false))

    assertFalse(com.example.ui.DiscoveryFilterHelper.shouldShowSponsorAdForSwipeCount(20, isAdmin = true, isPremium = false))
    assertFalse(com.example.ui.DiscoveryFilterHelper.shouldShowSponsorAdForSwipeCount(20, isAdmin = false, isPremium = true))

    val ad1 = com.example.model.SponsorAd(id = "ad_1", sponsorName = "Partner A", title = "Offre 1", isActive = true)
    val adInactive = com.example.model.SponsorAd(id = "ad_2", sponsorName = "Partner B", title = "Offre 2", isActive = false)
    val ad3 = com.example.model.SponsorAd(id = "ad_3", sponsorName = "Partner C", title = "Offre 3", isActive = true)

    assertEquals("ad_1", com.example.ui.SponsorAdSelector.selectAdForSwipe(listOf(ad1, adInactive, ad3), 20)?.id)
    assertEquals("ad_3", com.example.ui.SponsorAdSelector.selectAdForSwipe(listOf(ad1, adInactive, ad3), 40)?.id)
    assertEquals("ad_1", com.example.ui.SponsorAdSelector.selectAdForSwipe(listOf(ad1, adInactive, ad3), 60)?.id)
    assertNull(com.example.ui.SponsorAdSelector.selectAdForSwipe(listOf(adInactive), 20))
    assertNull(com.example.ui.SponsorAdSelector.selectAdForSwipe(emptyList(), 20))
  }

  @Test
  fun `neighborhood helper covers major french cities nationwide`() {
    val names = com.example.location.NeighborhoodHelper.ALL_NEIGHBORHOODS.map { it.name }
    val expectedCities = listOf("Paris", "Lyon", "Marseille", "Toulouse", "Bordeaux", "Nantes", "Lille", "Nice", "Strasbourg", "Rennes")
    expectedCities.forEach { city ->
      assertTrue("NeighborhoodHelper should include $city", city in names)
    }
    assertTrue(com.example.data.DogDatingData.CITIES.first() == "Toute la France")
    assertTrue(com.example.data.DogDatingData.CITIES.containsAll(listOf("Paris", "Lyon", "Marseille", "Bordeaux")))
  }

  @Test
  fun `discovery filter helper matches Toute la France across cities and filters specific French cities`() {
    val lyonProfile = com.example.model.DatingProfile(
      id = "user_lyon",
      human = com.example.model.HumanProfile(
        id = "h_lyon",
        name = "Chloé",
        gender = com.example.model.UserGender.FEMME,
        datingIntent = com.example.model.DatingIntent.AMITIE,
        age = 27,
        profession = "Illustratrice",
        city = "Lyon",
        distanceKm = 2.0,
        bio = "Balades au Parc de la Tête d'Or",
        favoriteSpots = listOf("Parc de la Tête d'Or"),
        walkHabits = "Matin",
        hasPet = true
      ),
      dog = com.example.model.DogProfile(
        name = "Nala",
        breed = com.example.model.DogBreed.GOLDEN_RETRIEVER,
        ageYears = 3,
        size = com.example.model.DogSize.MOYEN,
        energy = com.example.model.DogEnergy.TRES_ACTIF
      ),
      compatibilityPercentage = 92
    )
    val parisProfile = lyonProfile.copy(
      id = "user_paris",
      human = lyonProfile.human.copy(id = "h_paris", name = "Julien", gender = com.example.model.UserGender.HOMME, city = "Paris"),
      dog = lyonProfile.dog.copy(name = "Rocky")
    )
    val allFrance = com.example.ui.DiscoveryFilterHelper.filterProfiles(
      profiles = listOf(lyonProfile, parisProfile),
      criteria = com.example.model.FilterCriteria(selectedCity = "Toute la France", maxDistanceKm = 50f),
      userPreferences = UserProfileData(isAccountCreated = false),
      currentUserId = "me_fr",
      isIgnoredOrAdmin = { false }
    )
    assertEquals(listOf("user_lyon", "user_paris"), allFrance.profiles.map { it.id })

    val lyonOnly = com.example.ui.DiscoveryFilterHelper.filterProfiles(
      profiles = listOf(lyonProfile, parisProfile),
      criteria = com.example.model.FilterCriteria(selectedCity = "Lyon", maxDistanceKm = 50f),
      userPreferences = UserProfileData(isAccountCreated = false),
      currentUserId = "me_fr",
      isIgnoredOrAdmin = { false }
    )
    assertEquals(listOf("user_lyon"), lyonOnly.profiles.map { it.id })
  }

  @Test
  fun `new user profiles default to unverified 18 plus status without hardcoded birthdate`() {
    val freshProfile = UserProfileData()
    assertEquals("", freshProfile.birthDate)
    assertEquals(0, freshProfile.calculatedAge)
    assertFalse(freshProfile.isAdultVerified)
    assertEquals(0L, freshProfile.adultVerifiedAtMillis)

    val freshHuman = com.example.model.HumanProfile(
      id = "h_test",
      name = "Test",
      age = 24,
      profession = "Test",
      city = "Paris",
      distanceKm = 1.0,
      bio = "",
      favoriteSpots = emptyList(),
      walkHabits = ""
    )
    assertEquals("", freshHuman.birthDate)
    assertFalse(freshHuman.isAdultVerified)
  }

  @Test
  fun `map config helper picks smart initial zoom for France vs local city`() {
    // Default France center -> country overview zoom
    val franceZoom = com.example.ui.components.MapConfigHelper.initialZoomForCoordinates(
      com.example.location.LocationHelper.DEFAULT_FRANCE_LAT,
      com.example.location.LocationHelper.DEFAULT_FRANCE_LON
    )
    assertTrue(franceZoom < 7.0f)

    // Specific city (Paris / Lyon) -> street & park detail zoom
    val parisZoom = com.example.ui.components.MapConfigHelper.initialZoomForCoordinates(48.8566, 2.3522)
    assertTrue(parisZoom >= 13.0f)
  }

  @Test
  fun `avatar studio helper encodes decodes and randomizes custom avatars`() {
    assertFalse(com.example.ui.components.AvatarStudioHelper.isAvatarUri(null))
    assertFalse(com.example.ui.components.AvatarStudioHelper.isAvatarUri("content://media/external/images/12"))

    val config = com.example.ui.components.CustomAvatarConfig(
      mainEmoji = "🐕",
      primaryColorHex = 0xFFFF6B6B,
      secondaryColorHex = 0xFFFFB347,
      bgStyle = com.example.ui.components.AvatarBgStyle.RADIAL,
      frameStyle = com.example.ui.components.AvatarFrameStyle.PAW,
      accentBadge = "🐾"
    )
    val encoded = com.example.ui.components.AvatarStudioHelper.encode(config)
    assertTrue(com.example.ui.components.AvatarStudioHelper.isAvatarUri(encoded))

    val decoded = com.example.ui.components.AvatarStudioHelper.decode(encoded)
    assertNotNull(decoded)
    assertEquals(config.mainEmoji, decoded?.mainEmoji)
    assertEquals(config.primaryColorHex, decoded?.primaryColorHex)
    assertEquals(config.secondaryColorHex, decoded?.secondaryColorHex)
    assertEquals(config.bgStyle, decoded?.bgStyle)
    assertEquals(config.frameStyle, decoded?.frameStyle)
    assertEquals(config.accentBadge, decoded?.accentBadge)

    val randomDog = com.example.ui.components.AvatarStudioHelper.randomAvatar(isDogMode = true)
    assertTrue(com.example.ui.components.AvatarStudioHelper.DOG_EMOJIS.contains(randomDog.mainEmoji))

    val defaultHuman = com.example.ui.components.AvatarStudioHelper.defaultConfig(isDogMode = false)
    assertTrue(defaultHuman.mainEmoji.isNotBlank())
  }

  @Test
  fun `regional support email routes Rennes to dogdate-rennes, France to dogdate-france, and shows all three when unknown`() {
    val rennesGps = com.example.utils.BackgroundEmailHelper.resolveSupportChannelForLocation(
      locality = "",
      latitude = 48.1173,
      longitude = -1.6778
    )
    assertEquals("dogdate-rennes@netc.fr", rennesGps?.email)
    assertEquals("Dogdate - Rennes", rennesGps?.label)

    val parisGps = com.example.utils.BackgroundEmailHelper.resolveSupportChannelForLocation(
      locality = "",
      latitude = 48.8566,
      longitude = 2.3522
    )
    assertEquals("dogdate-france@netc.fr", parisGps?.email)
    assertEquals("Dogdate - France_communauté", parisGps?.label)

    val rennesLocality = com.example.utils.BackgroundEmailHelper.resolveSupportChannelForLocation(
      locality = "Cesson-Sévigné",
      latitude = null,
      longitude = null
    )
    assertEquals("dogdate-rennes@netc.fr", rennesLocality?.email)

    val lyonLocality = com.example.utils.BackgroundEmailHelper.resolveSupportChannelForLocation(
      locality = "Lyon",
      latitude = com.example.location.LocationHelper.DEFAULT_FRANCE_LAT,
      longitude = com.example.location.LocationHelper.DEFAULT_FRANCE_LON
    )
    assertEquals("dogdate-france@netc.fr", lyonLocality?.email)

    val unknown = com.example.utils.BackgroundEmailHelper.resolveSupportChannelForLocation(
      locality = "France",
      latitude = com.example.location.LocationHelper.DEFAULT_FRANCE_LAT,
      longitude = com.example.location.LocationHelper.DEFAULT_FRANCE_LON
    )
    assertNull(unknown)

    val allSummary = com.example.utils.BackgroundEmailHelper.formatSupportContactSummary(
      locality = "",
      latitude = 0.0,
      longitude = 0.0
    )
    assertTrue(allSummary.contains("dogdate@netc.fr"))
    assertTrue(allSummary.contains("dogdate-assistance@netc.fr"))
    assertTrue(allSummary.contains("dogdate-france-pro@netc.fr"))
    assertTrue(allSummary.contains("Dogdate - Rennes : dogdate-rennes@netc.fr"))
    assertTrue(allSummary.contains("Dogdate - France_communauté : dogdate-france@netc.fr"))

    assertTrue(com.example.utils.BackgroundEmailHelper.isSupportMailboxEmail("dogdate@netc.fr"))
    assertTrue(com.example.utils.BackgroundEmailHelper.isSupportMailboxEmail("dogdate-assistance@netc.fr"))
    assertTrue(com.example.utils.BackgroundEmailHelper.isSupportMailboxEmail("dogdate-france-pro@netc.fr"))
    assertTrue(com.example.utils.BackgroundEmailHelper.isSupportMailboxEmail("dogdate-rennes@netc.fr"))
    assertTrue(com.example.utils.BackgroundEmailHelper.isSupportMailboxEmail("dogdate-france@netc.fr"))
    assertFalse(com.example.utils.BackgroundEmailHelper.isSupportMailboxEmail("noreply-dogdate@netc.fr"))
    assertEquals("noreply-dogdate@netc.fr", com.example.utils.BackgroundEmailHelper.DOGDATE_NOREPLY_EMAIL)
    assertTrue(com.example.utils.BackgroundEmailHelper.DOGDATE_NOREPLY_PURPOSE.contains("validation de compte"))
    assertTrue(com.example.utils.BackgroundEmailHelper.DOGDATE_NOREPLY_PURPOSE.contains("mot de passe"))
    assertTrue(com.example.utils.BackgroundEmailHelper.DOGDATE_NOREPLY_PURPOSE.contains("changement d'e-mail"))
    assertTrue(com.example.utils.BackgroundEmailHelper.DOGDATE_NOREPLY_PURPOSE.contains("2FA"))
    assertTrue(com.example.utils.BackgroundEmailHelper.isSystemNoReplyEmail("noreply-dogdate@netc.fr"))
    assertFalse(com.example.utils.BackgroundEmailHelper.isSystemNoReplyEmail("dogdate@netc.fr"))

    val directory = com.example.utils.BackgroundEmailHelper.OFFICIAL_EMAIL_DIRECTORY
    assertEquals(6, directory.size)
    assertTrue(directory.all { it.description.isNotBlank() })
    assertEquals("Dogdate", directory.firstOrNull { it.email == "dogdate@netc.fr" }?.label)
    assertEquals("Assistance Dogdate", directory.firstOrNull { it.email == "dogdate-assistance@netc.fr" }?.label)
    assertEquals("Dogdate - France_Pro & partenaires", directory.firstOrNull { it.email == "dogdate-france-pro@netc.fr" }?.label)
    assertEquals("Dogdate - Rennes", directory.firstOrNull { it.email == "dogdate-rennes@netc.fr" }?.label)
    assertEquals("Dogdate - France_communauté", directory.firstOrNull { it.email == "dogdate-france@netc.fr" }?.label)
    assertEquals("Dogdate - France_système", directory.firstOrNull { it.email == "noreply-dogdate@netc.fr" }?.label)
    assertEquals(true, directory.firstOrNull { it.email == "noreply-dogdate@netc.fr" }?.isNoReply)
    assertEquals(5, directory.count { !it.isNoReply })
  }

  @Test
  fun `walk proposals default to PROPOSEE awaiting validation instead of CONFIRMEE`() {
    val invitation = com.example.model.DuoWalkInvitation(
      id = "walk_test_1",
      profileId = "profile_camille",
      partnerName = "Camille",
      dogName = "Milo",
      dogBreed = "Golden Retriever",
      location = "Parc du Thabor",
      dateTime = "Samedi à 15h00"
    )
    assertEquals(com.example.model.WalkStatus.PROPOSEE, invitation.status)
    assertEquals("", invitation.proposerId)

    val appointment = com.example.model.WalkAppointment(
      locationName = "Parc de la Tête d'Or",
      dateTimeStr = "Demain à 11h00",
      note = "On se retrouve à l'entrée Sud"
    )
    assertEquals(com.example.model.WalkStatus.PROPOSEE, appointment.status)
    assertFalse(appointment.isConfirmed)
    assertEquals("", appointment.proposerId)
  }

  @Test
  fun `danger alerts start active and can be resolved while simplified mode highlights check-in`() {
    val danger = com.example.model.DangerAlert(
      type = com.example.model.DangerType.CHENILLES_PROCESSIONNAIRES,
      title = "Nid au pied d'un pin",
      sector = "Rennes (Gayeulles)",
      locationDetails = "Allée Nord",
      description = "Tenir en laisse",
      authorName = "Lucas",
      timestampDisplay = "14:20",
      latitude = 48.13,
      longitude = -1.64
    )
    assertFalse(danger.isResolved)
    assertTrue(danger.latitude != 0.0)
    val resolved = danger.copy(isResolved = true)
    assertTrue(resolved.isResolved)

    val simplifiedSubtitle = com.example.ui.components.AppExperienceMode.SIMPLIFIED.subtitle
    assertTrue(simplifiedSubtitle.contains("Check-in", ignoreCase = true))
    assertTrue(simplifiedSubtitle.contains("Balade", ignoreCase = true))
  }

  @Test
  fun `presence helper formats online and relative last connection times cleanly`() {
    val now = 1_800_000_000_000L
    assertEquals("🟢 En ligne", com.example.model.PresenceHelper.formatPresence(now - 60_000L, true, now))
    assertFalse(com.example.model.PresenceHelper.isRecentlyOnline(now - 10 * 60_000L, true, now))
    assertEquals(
      "🕒 Dernière connexion, il y a 10 min",
      com.example.model.PresenceHelper.formatPresence(now - 10 * 60_000L, false, now)
    )
    assertEquals(
      "🕒 Dernière connexion, il y a 3 h",
      com.example.model.PresenceHelper.formatPresence(now - 3 * 60 * 60_000L, false, now)
    )
    assertEquals(
      "🕒 Dernière connexion, il y a 2 j",
      com.example.model.PresenceHelper.formatPresence(now - 2 * 24 * 60 * 60_000L, false, now)
    )
    assertNull(com.example.model.PresenceHelper.formatPresence(0L, false, now))
  }

  @Test
  fun `paw heat check helper classifies safe warning and danger ground temperatures`() {
    val safeWeather = com.example.model.CanineWeatherInfo(
      airTempC = 17,
      groundEstimatedTempC = 19,
      asphaltRisk = com.example.model.PawAsphaltRisk.SAFE,
      recommendedWaterMl = 400
    )
    assertEquals(com.example.model.PawHeatAlertLevel.NONE, com.example.model.PawHeatCheckHelper.evaluate(safeWeather).level)

    val warmWeather = safeWeather.copy(
      airTempC = 25,
      groundEstimatedTempC = 29,
      asphaltRisk = com.example.model.PawAsphaltRisk.CAUTION
    )
    val warmRes = com.example.model.PawHeatCheckHelper.evaluate(warmWeather)
    assertEquals(com.example.model.PawHeatAlertLevel.WARNING, warmRes.level)
    assertTrue(warmRes.headline.contains("Sol chaud"))

    val hotWeather = safeWeather.copy(
      airTempC = 32,
      groundEstimatedTempC = 43,
      asphaltRisk = com.example.model.PawAsphaltRisk.DANGER,
      recommendedWaterMl = 800
    )
    val hotRes = com.example.model.PawHeatCheckHelper.evaluate(hotWeather)
    assertEquals(com.example.model.PawHeatAlertLevel.DANGER, hotRes.level)
    assertTrue(hotRes.advice.contains("7 secondes"))
    assertTrue(hotRes.advice.contains("800 ml"))
  }

  @Test
  fun `walk time parser schedules 1h pre-walk reminder before future walk and wallpaper styles resolve properly`() {
    val nowCal = java.util.Calendar.getInstance().apply {
      set(2026, java.util.Calendar.DECEMBER, 10, 9, 0, 0)
      set(java.util.Calendar.MILLISECOND, 0)
    }
    val nowMs = nowCal.timeInMillis
    val parsedTomorrow = com.example.model.WalkTimeParser.parseWalkStartMillis("Demain à 15h30", nowMs)
    assertNotNull(parsedTomorrow)
    val expectedCal = java.util.Calendar.getInstance().apply {
      timeInMillis = parsedTomorrow!!
    }
    assertEquals(11, expectedCal.get(java.util.Calendar.DAY_OF_MONTH))
    assertEquals(15, expectedCal.get(java.util.Calendar.HOUR_OF_DAY))
    assertEquals(30, expectedCal.get(java.util.Calendar.MINUTE))

    val trigger = com.example.model.WalkTimeParser.computePreWalkReminderTriggerMillis("Demain à 15h30", nowMs)
    assertEquals(parsedTomorrow!! - 3_600_000L, trigger)

    val styles = com.example.ui.components.AppWallpaperStyle.entries
    assertEquals(4, styles.size)
    styles.forEach { style ->
      assertEquals(style, com.example.ui.components.AppWallpaperStyle.fromStorageKey(style.name))
    }
    assertEquals(
      com.example.ui.components.AppWallpaperStyle.PARC_ENSOLEILLE,
      com.example.ui.components.AppWallpaperStyle.fromStorageKey("UNKNOWN")
    )
  }

  @Test
  fun `match safety helper excludes official admin and DogDate France accounts from walk lists`() {
    val regularProfile = com.example.model.DatingProfile(
      id = "user_claire",
      human = com.example.model.HumanProfile(
        id = "h_claire",
        name = "Claire",
        age = 28,
        profession = "Archéologue",
        city = "Rennes",
        distanceKm = 1.5,
        bio = "",
        favoriteSpots = emptyList(),
        walkHabits = ""
      ),
      dog = com.example.model.DogProfile(
        name = "Paco",
        breed = com.example.model.DogBreed.BEAGLE,
        ageYears = 3,
        size = com.example.model.DogSize.MOYEN,
        energy = com.example.model.DogEnergy.EQUILIBRE
      ),
      compatibilityPercentage = 88
    )
    val officialAdminMatch = com.example.model.MatchItem(
      id = "match_admin_official",
      profile = regularProfile.copy(
        id = "admin_official_support",
        human = regularProfile.human.copy(id = "admin_official_support", name = "Équipe DogDate ⚡ (Admin)", isAdmin = true)
      ),
      matchedDate = "Officiel"
    )
    val dogDateFranceAdminMatch = com.example.model.MatchItem(
      id = "match_dogdate_france",
      profile = regularProfile.copy(
        id = "uid_admin_fr",
        human = regularProfile.human.copy(id = "uid_admin_fr", name = "DogDate France", isAdmin = true)
      ),
      matchedDate = "Aujourd'hui"
    )
    val normalMatch = com.example.model.MatchItem(
      id = "match_claire",
      profile = regularProfile,
      matchedDate = "Aujourd'hui"
    )

    val filtered = com.example.model.MatchSafetyHelper.filterWalkEligibleMatches(
      listOf(officialAdminMatch, dogDateFranceAdminMatch, normalMatch)
    )
    assertEquals(listOf("match_claire"), filtered.map { it.id })
  }

  @Test
  fun `support ticket auto-purge expires only processed tickets older than 7 days`() {
    val now = 2_000_000_000_000L
    val sevenDaysMs = com.example.utils.BackgroundEmailHelper.PROCESSED_TICKET_RETENTION_MILLIS
    val baseTicket = com.example.model.AdminInboxItem(
      id = "t1",
      userName = "Camille",
      senderEmail = "camille@rennes.fr",
      subject = "Question",
      message = "Bonjour",
      timestampMillis = now - (10L * 24L * 60L * 60L * 1000L),
      isProcessed = false
    )

    // Non traité même > 10 jours -> conservé
    assertFalse(com.example.utils.BackgroundEmailHelper.isExpiredProcessedTicket(baseTicket, now))

    // Traité récemment (il y a 2 jours) même si ticket créé il y a 10 jours -> conservé
    val recentlyProcessed = baseTicket.copy(
      isProcessed = true,
      adminRepliedAtMillis = now - (2L * 24L * 60L * 60L * 1000L)
    )
    assertEquals(
      now - (2L * 24L * 60L * 60L * 1000L),
      com.example.utils.BackgroundEmailHelper.processedReferenceTimestampMillis(recentlyProcessed)
    )
    assertFalse(com.example.utils.BackgroundEmailHelper.isExpiredProcessedTicket(recentlyProcessed, now))

    // Traité il y a exactement 7 jours -> expiré
    val expiredByReply = baseTicket.copy(
      isProcessed = true,
      adminRepliedAtMillis = now - sevenDaysMs
    )
    assertTrue(com.example.utils.BackgroundEmailHelper.isExpiredProcessedTicket(expiredByReply, now))

    // Traité sans adminRepliedAtMillis renseigné -> fallback sur timestampMillis (10 jours -> expiré)
    val expiredByTimestamp = baseTicket.copy(isProcessed = true, adminRepliedAtMillis = 0L)
    assertEquals(
      baseTicket.timestampMillis,
      com.example.utils.BackgroundEmailHelper.processedReferenceTimestampMillis(expiredByTimestamp)
    )
    assertTrue(com.example.utils.BackgroundEmailHelper.isExpiredProcessedTicket(expiredByTimestamp, now))
  }

  @Test
  fun `admin account helper resolves presets applies plans and merges private users with public profiles`() {
    val baseProfile = com.example.model.DatingProfile(
      id = "user_42",
      human = com.example.model.HumanProfile(
        id = "user_42",
        name = "Lucas",
        age = 31,
        profession = "Éducateur",
        city = "Rennes",
        distanceKm = 2.0,
        bio = "",
        favoriteSpots = emptyList(),
        walkHabits = ""
      ),
      dog = com.example.model.DogProfile(
        name = "Milo",
        breed = com.example.model.DogBreed.BORDER_COLLIE,
        ageYears = 4,
        size = com.example.model.DogSize.MOYEN,
        energy = com.example.model.DogEnergy.TRES_ACTIF
      ),
      compatibilityPercentage = 90
    )

    assertEquals(
      com.example.model.AdminUserPlanPreset.STANDARD,
      com.example.model.AdminAccountHelper.resolvePlanPreset(baseProfile.human)
    )

    val proPlusProfile = com.example.model.AdminAccountHelper.applyPlanToProfile(
      baseProfile,
      com.example.model.AdminUserPlanPreset.PRO_PLUS
    )
    assertTrue(proPlusProfile.human.isProAccount)
    assertTrue(proPlusProfile.human.isProSubscribed)
    assertFalse(proPlusProfile.human.isPremium)
    assertEquals(
      com.example.model.AdminUserPlanPreset.PRO_PLUS,
      com.example.model.AdminAccountHelper.resolvePlanPreset(proPlusProfile.human)
    )

    val proPremiumProfile = com.example.model.AdminAccountHelper.applyPlanToProfile(
      proPlusProfile,
      com.example.model.AdminUserPlanPreset.PRO_PREMIUM
    )
    assertTrue(proPremiumProfile.human.isProAccount)
    assertTrue(proPremiumProfile.human.isProSubscribed)
    assertTrue(proPremiumProfile.human.isPremium)
    assertEquals(
      com.example.model.AdminUserPlanPreset.PRO_PREMIUM,
      com.example.model.AdminAccountHelper.resolvePlanPreset(proPremiumProfile.human)
    )

    val onlyInUsersAccount = baseProfile.copy(
      id = "user_only_private",
      human = baseProfile.human.copy(
        id = "user_only_private",
        name = "Sophie",
        email = "sophie@dogdate.fr",
        hasPet = false,
        isPremium = true
      )
    )
    val privateUpdatedPublic = baseProfile.copy(
      human = baseProfile.human.copy(
        email = "lucas@rennes.fr",
        isProAccount = true,
        isPremium = true,
        isProSubscribed = false
      )
    )

    val merged = com.example.model.AdminAccountHelper.mergeProfilesAndAdminUsers(
      datingProfiles = listOf(baseProfile),
      adminUsers = listOf(privateUpdatedPublic, onlyInUsersAccount)
    )
    assertEquals(2, merged.size)
    val mergedLucas = merged.first { it.id == "user_42" }
    assertEquals("lucas@rennes.fr", mergedLucas.human.email)
    assertTrue(mergedLucas.human.isProAccount)
    assertTrue(mergedLucas.human.isPremium)
    assertEquals(
      com.example.model.AdminUserPlanPreset.PRO_PREMIUM,
      com.example.model.AdminAccountHelper.resolvePlanPreset(mergedLucas.human)
    )
    assertTrue(merged.any { it.id == "user_only_private" && it.human.email == "sophie@dogdate.fr" })
  }

  @Test
  fun `admin certification helper excludes rejected and certified accounts even when stale photos remain`() {
    val pendingHuman = com.example.model.HumanProfile(
      id = "u_pending",
      name = "Nina",
      age = 27,
      profession = "Photographe",
      city = "Rennes",
      distanceKm = 1.0,
      bio = "",
      favoriteSpots = emptyList(),
      walkHabits = "",
      isCertifiedMaster = false,
      certificationStatus = "PENDING_VERIFICATION",
      certificationPhotoBase64 = "abc123",
      certificationText = "CODE-99"
    )
    assertTrue(com.example.model.AdminAccountHelper.isPendingCertification(pendingHuman))

    val rejectedWithStalePhoto = pendingHuman.copy(certificationStatus = "REJECTED")
    assertFalse(com.example.model.AdminAccountHelper.isPendingCertification(rejectedWithStalePhoto))

    val certifiedEvenIfStatusLagging = pendingHuman.copy(isCertifiedMaster = true, certificationStatus = "PENDING_VERIFICATION")
    assertFalse(com.example.model.AdminAccountHelper.isPendingCertification(certifiedEvenIfStatusLagging))

    val publicProfileWithStalePhoto = com.example.model.DatingProfile(
      id = "u_pending",
      human = pendingHuman,
      dog = com.example.model.DogProfile(
        name = "Rex",
        breed = com.example.model.DogBreed.LABRADOR,
        ageYears = 3,
        size = com.example.model.DogSize.MOYEN,
        energy = com.example.model.DogEnergy.EQUILIBRE
      ),
      compatibilityPercentage = 85
    )
    val rejectedPrivateUser = publicProfileWithStalePhoto.copy(
      human = pendingHuman.copy(
        isCertifiedMaster = false,
        certificationStatus = "REJECTED",
        certificationPhotoBase64 = null,
        certificationPhotoUri = null,
        certificationText = ""
      )
    )
    val merged = com.example.model.AdminAccountHelper.mergeProfilesAndAdminUsers(
      datingProfiles = listOf(publicProfileWithStalePhoto),
      adminUsers = listOf(rejectedPrivateUser)
    )
    val mergedNina = merged.first { it.id == "u_pending" }
    assertEquals("REJECTED", mergedNina.human.certificationStatus)
    assertFalse(mergedNina.human.isCertifiedMaster)
    assertNull(mergedNina.human.certificationPhotoBase64)
    assertNull(mergedNina.human.certificationPhotoUri)
    assertEquals("", mergedNina.human.certificationText)
    assertFalse(com.example.model.AdminAccountHelper.isPendingCertification(mergedNina.human))
  }

  @Test
  fun `nearby map helper resolves safe center, filters expired check-ins, and computes realtime summary`() {
    val defaultCenter = com.example.ui.components.NearbyMapHelper.resolveSafeMapCenter(0.0, 0.0)
    assertEquals(com.example.location.LocationHelper.DEFAULT_FRANCE_LAT, defaultCenter.first, 0.0001)
    assertEquals(com.example.location.LocationHelper.DEFAULT_FRANCE_LON, defaultCenter.second, 0.0001)

    val rennesCenter = com.example.ui.components.NearbyMapHelper.resolveSafeMapCenter(48.1173, -1.6778)
    assertEquals(48.1173, rennesCenter.first, 0.0001)
    assertEquals(-1.6778, rennesCenter.second, 0.0001)

    val distRennesToThabor = com.example.ui.components.NearbyMapHelper.haversineDistanceKm(
      48.1173, -1.6778, 48.1144, -1.6700
    )
    assertTrue(distRennesToThabor in 0.4..1.2)

    val now = 1_800_000_000_000L
    val activeCheckIn = com.example.model.DogWalkCheckIn(
      id = "ci_active",
      userId = "u1",
      humanName = "Claire",
      dogName = "Paco",
      dogBreed = "Beagle",
      parkName = "Parc du Thabor",
      latitude = 48.1144,
      longitude = -1.6700,
      remainingMinutes = 45,
      startedAtMillis = now - 10 * 60_000L,
      expiresAtMillis = now + 20 * 60_000L
    )
    val expiredCheckIn = activeCheckIn.copy(
      id = "ci_expired",
      expiresAtMillis = now - 5 * 60_000L
    )

    val live = com.example.ui.components.NearbyMapHelper.filterLiveCheckIns(
      listOf(activeCheckIn, expiredCheckIn),
      nowMillis = now
    )
    assertEquals(listOf("ci_active"), live.map { it.id })
    assertEquals(20, live.first().remainingMinutes)

    val walk = com.example.model.CollectiveWalk(
      id = "w1",
      title = "Balade Thabor",
      description = "",
      organizerId = "u1",
      organizerName = "Claire",
      organizerDogName = "Paco",
      locationName = "Parc du Thabor",
      sector = "Rennes",
      dateTimeDisplay = "Demain 10h",
      latitude = 48.1144,
      longitude = -1.6700
    )
    val activeDanger = com.example.model.DangerAlert(
      id = "d1",
      type = com.example.model.DangerType.VERRE_BRISE,
      title = "Verre allée nord",
      sector = "Rennes",
      locationDetails = "Entrée nord",
      description = "Attention",
      authorName = "Lucas",
      timestampDisplay = "10:00",
      latitude = 48.1145,
      longitude = -1.6701,
      isResolved = false
    )
    val resolvedDanger = activeDanger.copy(id = "d2", isResolved = true)

    val summary = com.example.ui.components.NearbyMapHelper.buildMapSummary(
      liveCheckIns = listOf(activeCheckIn, expiredCheckIn),
      collectiveWalks = listOf(walk),
      geolocatedProfiles = emptyList(),
      dangerAlerts = listOf(activeDanger, resolvedDanger),
      nowMillis = now
    )
    assertEquals(1, summary.liveWalkersCount)
    assertEquals(1, summary.collectiveWalksCount)
    assertEquals(0, summary.nearbyUsersCount)
    assertEquals(1, summary.activeDangersCount)
  }
}
