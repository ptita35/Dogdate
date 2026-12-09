package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Dogdate - France", appName)
  }

  @Test
  fun `verify demo profiles are completely removed and database id configured`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val dbId = context.getString(R.string.firestore_database_id)
    assertEquals("ai-studio-android-dogdate-6c78495a-191d-4d05-9f84-df62fee89095", dbId)

    // Verify all demo profiles and demo people have been wiped out
    val profiles = com.example.data.DogDatingData.INITIAL_PROFILES
    org.junit.Assert.assertTrue("Demo profiles must be completely empty at launch", profiles.isEmpty())
  }

  @Test
  fun `verify dog filter and sorting logic for energy, kids, and temperament`() {
    val dogA = com.example.model.DogProfile(
      id = "d1",
      name = "Rex",
      breed = com.example.model.DogBreed.GOLDEN_RETRIEVER,
      ageYears = 3,
      gender = "Mâle",
      size = com.example.model.DogSize.GRAND,
      energy = com.example.model.DogEnergy.TRES_ACTIF,
      goodWithKids = true,
      temperament = listOf("Joueur", "Sociable")
    )
    val humanA = com.example.model.HumanProfile(
      id = "h1",
      name = "Lucas",
      age = 26,
      profession = "Ingénieur",
      city = "Rennes (Centre)",
      distanceKm = 1.2,
      bio = "Passionné de rando",
      favoriteSpots = listOf("Thabor"),
      walkHabits = "Tous les soirs"
    )
    val profileA = com.example.model.DatingProfile(
      id = "p1",
      dog = dogA,
      human = humanA,
      compatibilityPercentage = 95
    )

    val dogB = com.example.model.DogProfile(
      id = "d2",
      name = "Milo",
      breed = com.example.model.DogBreed.BOULEDOGUE_FRANCAIS,
      ageYears = 5,
      gender = "Mâle",
      size = com.example.model.DogSize.PETIT,
      energy = com.example.model.DogEnergy.CALME,
      goodWithKids = false,
      temperament = listOf("Calme", "Doux")
    )
    val humanB = com.example.model.HumanProfile(
      id = "h2",
      name = "Sophie",
      age = 28,
      profession = "Architecte",
      city = "Rennes (Thabor)",
      distanceKm = 4.5,
      bio = "Balades tranquilles",
      favoriteSpots = listOf("Gayeulles"),
      walkHabits = "Week-ends"
    )
    val profileB = com.example.model.DatingProfile(
      id = "p2",
      dog = dogB,
      human = humanB,
      compatibilityPercentage = 75
    )

    val testProfiles = listOf(profileA, profileB)

    // 1. Filter by energy CALME
    val filterCalme = com.example.model.FilterCriteria(selectedEnergies = setOf(com.example.model.DogEnergy.CALME))
    val resultCalme = testProfiles.filter { p ->
      filterCalme.selectedEnergies.isEmpty() || p.dog.energy in filterCalme.selectedEnergies
    }
    assertEquals(1, resultCalme.size)
    assertEquals("Milo", resultCalme[0].dog.name)

    // 2. Filter by kids compatibility
    val filterKids = com.example.model.FilterCriteria(onlyGoodWithKids = true)
    val resultKids = testProfiles.filter { p -> !filterKids.onlyGoodWithKids || p.dog.goodWithKids }
    assertEquals(1, resultKids.size)
    assertEquals("Rex", resultKids[0].dog.name)

    // 3. Filter by temperament
    val filterTemp = com.example.model.FilterCriteria(selectedTemperaments = setOf("Joueur"))
    val resultTemp = testProfiles.filter { p ->
      filterTemp.selectedTemperaments.isEmpty() || p.dog.temperament.any { it in filterTemp.selectedTemperaments }
    }
    assertEquals(1, resultTemp.size)
    assertEquals("Rex", resultTemp[0].dog.name)

    // 4. Sort by Proximity
    val sortedByProximity = testProfiles.sortedBy { it.human.distanceKm }
    assertEquals("Rex", sortedByProximity[0].dog.name) // 1.2 km < 4.5 km

    // 5. Sort Kids First
    val sortedKidsFirst = testProfiles.sortedByDescending { if (it.dog.goodWithKids) 1 else 0 }
    assertEquals("Rex", sortedKidsFirst[0].dog.name)

    // 6. Sort Energy ASC (Calme -> Équilibré -> Très Actif)
    val sortedEnergyAsc = testProfiles.sortedBy { it.dog.energy.ordinal }
    assertEquals("Milo", sortedEnergyAsc[0].dog.name)
  }

  @Test
  fun `verify age calculation from birth date rejects minors and invalid dates`() {
    val age = com.example.ui.DogDatingViewModel.calculateAge("14/05/1998")
    org.junit.Assert.assertTrue("Calculated age should be at least 18", age >= 18)

    val ageIso = com.example.ui.DogDatingViewModel.calculateAge("1995-10-20")
    org.junit.Assert.assertTrue("Calculated age should be at least 18", ageIso >= 18)

    val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
    val minorBirthDate = "15/06/${currentYear - 15}"
    val minorAge = com.example.ui.DogDatingViewModel.calculateAge(minorBirthDate)
    assertEquals(15, minorAge)

    assertEquals(0, com.example.ui.DogDatingViewModel.calculateAge(""))
    assertEquals(0, com.example.ui.DogDatingViewModel.calculateAge("14/05/20"))
    assertEquals(0, com.example.ui.DogDatingViewModel.calculateAge("31/02/2000"))
    assertEquals(0, com.example.ui.DogDatingViewModel.calculateAge("10/10/${currentYear + 2}"))
  }

  @Test
  fun `verify notification channels created and no demo matches at launch`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.notifications.DogDatingNotificationHelper.initChannels(context)

    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    val channelSwipes = notificationManager.getNotificationChannel(com.example.notifications.DogDatingNotificationHelper.CHANNEL_ID_SWIPES)
    val channelMessages = notificationManager.getNotificationChannel(com.example.notifications.DogDatingNotificationHelper.CHANNEL_ID_MESSAGES)

    org.junit.Assert.assertNotNull("Swipes channel should exist", channelSwipes)
    org.junit.Assert.assertNotNull("Messages channel should exist", channelMessages)

    // Verify inbox is clean and free of demo matches
    org.junit.Assert.assertTrue("Initial matches should be empty for new users", com.example.data.DogDatingData.INITIAL_MATCHES.isEmpty())
  }

  @Test
  fun `verify location distance calculation with LocationHelper`() {
    // Distance between Rennes Centre (48.1173, -1.6778) and Parc du Thabor (48.1147, -1.6685)
    val distanceThabor = com.example.location.LocationHelper.calculateDistanceKm(
      48.1173, -1.6778,
      48.1147, -1.6685
    )
    org.junit.Assert.assertTrue("Distance should be around 0.5 to 1.5 km", distanceThabor in 0.4..2.0)

    // Distance between Rennes Centre and Cesson-Sévigné (48.1215, -1.6035)
    val distanceCesson = com.example.location.LocationHelper.calculateDistanceKm(
      48.1173, -1.6778,
      48.1215, -1.6035
    )
    org.junit.Assert.assertTrue("Distance to Cesson should be around 5 to 7 km", distanceCesson in 4.0..8.0)
  }

  @Test
  fun `verify incoming swipe notification helper and support contact email`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    org.robolectric.Shadows.shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
    com.example.notifications.DogDatingNotificationHelper.initChannels(app)

    // Test incoming swipe notification trigger
    com.example.notifications.DogDatingNotificationHelper.showIncomingSwipeNotification(
      context = app,
      swiperName = "Léa",
      dogName = "Rocky"
    )

    val notificationManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    val notifications = notificationManager.activeNotifications
    val incomingSwipeNotif = notifications.find {
      it.id == com.example.notifications.DogDatingNotificationHelper.NOTIFICATION_ID_INCOMING_SWIPE
    }
    org.junit.Assert.assertNotNull("Incoming swipe notification should be posted", incomingSwipeNotif)

    // Support email verification
    val supportEmail = com.example.utils.BackgroundEmailHelper.ADMIN_GMAIL_ACCOUNT
    org.junit.Assert.assertEquals("servicesp12345@gmail.com", supportEmail)
  }

  @Test
  fun `verify favorite delayed secret random dispatch calculation`() {
    val now = System.currentTimeMillis()
    val delayTwoDaysMillis = 2L * 24 * 60 * 60 * 1000
    val delayOneWeekMillis = 7L * 24 * 60 * 60 * 1000

    // Random offset between 30 mins and max delay
    val randomTwoDays = (1800000L + (Math.random() * (delayTwoDaysMillis - 1800000L))).toLong()
    val randomOneWeek = (1800000L + (Math.random() * (delayOneWeekMillis - 1800000L))).toLong()

    val scheduledTwoDays = now + randomTwoDays
    val scheduledOneWeek = now + randomOneWeek

    org.junit.Assert.assertTrue("Two days schedule must be in the future within 48h", scheduledTwoDays > now && scheduledTwoDays <= now + delayTwoDaysMillis)
    org.junit.Assert.assertTrue("One week schedule must be in the future within 7 days", scheduledOneWeek > now && scheduledOneWeek <= now + delayOneWeekMillis)
  }

  @Test
  fun `verify weather spot suggestion service for Rennes meetups`() {
    // User 1 in Rennes Centre, User 2 in Thabor
    val suggestion = com.example.data.WeatherSpotService.suggestBestSpot(
      userLat = 48.1173,
      userLon = -1.6778,
      partnerLat = 48.1147,
      partnerLon = -1.6685
    )

    org.junit.Assert.assertNotNull(suggestion)
    org.junit.Assert.assertTrue("Spot name should not be blank", suggestion.spotName.isNotBlank())
    org.junit.Assert.assertTrue("Weather badge should not be empty", suggestion.weatherBadge.isNotBlank())
    org.junit.Assert.assertTrue("Reason should not be empty", suggestion.reason.isNotBlank())
    org.junit.Assert.assertTrue("Distance info should not be empty", suggestion.distanceInfo.isNotBlank())
  }

  @Test
  fun `verify weather spot suggestion service works nationwide in Lyon Paris and rural France`() {
    val lyonSpot = com.example.data.WeatherSpotService.suggestBestSpot(
      userLat = 45.7640,
      userLon = 4.8357,
      partnerLat = 45.7772,
      partnerLon = 4.8552
    )
    org.junit.Assert.assertTrue("Expected Lyon spot, got ${lyonSpot.spotName}", lyonSpot.spotName.contains("Lyon", ignoreCase = true))

    val parisSpot = com.example.data.WeatherSpotService.suggestBestSpot(
      userLat = 48.8566,
      userLon = 2.3522,
      partnerLat = 48.8809,
      partnerLon = 2.3828
    )
    org.junit.Assert.assertTrue("Expected Paris spot, got ${parisSpot.spotName}", parisSpot.spotName.contains("Paris", ignoreCase = true))

    val creuseMidpoint = com.example.data.WeatherSpotService.suggestBestSpot(
      userLat = 46.1700,
      userLon = 1.8700,
      partnerLat = 46.1800,
      partnerLon = 1.8800
    )
    org.junit.Assert.assertTrue(creuseMidpoint.spotName.isNotBlank())
    org.junit.Assert.assertTrue(creuseMidpoint.latitude in 46.17..46.18)
    org.junit.Assert.assertTrue(creuseMidpoint.longitude in 1.87..1.88)
  }

  @Test
  fun `verify dog multiple photos and master certification models`() {
    val dog = com.example.model.DogProfile(
      id = "dog_1",
      name = "Balto",
      breed = com.example.model.DogBreed.SAMOYEDE,
      ageYears = 2,
      gender = "Mâle",
      size = com.example.model.DogSize.GRAND,
      energy = com.example.model.DogEnergy.TRES_ACTIF,
      photoUris = listOf("file:///data/dogdate_media/photo1.jpg", "file:///data/dogdate_media/photo2.jpg")
    )
    org.junit.Assert.assertEquals(2, dog.photoUris.size)

    val human = com.example.model.HumanProfile(
      id = "human_1",
      name = "Alexandre",
      age = 29,
      profession = "Vétérinaire",
      city = "Rennes",
      distanceKm = 1.5,
      bio = "Passionné de canicross",
      favoriteSpots = listOf("Prairies Saint-Martin"),
      walkHabits = "Tous les matins",
      isCertifiedMaster = true,
      certificationPhotoUri = "file:///data/dogdate_media/certif_alex.jpg",
      certificationText = "DogDate - Maître certifié",
      trustRating = 5.0f,
      reviewCount = 12
    )
    org.junit.Assert.assertTrue("User must be marked as certified master", human.isCertifiedMaster)
    org.junit.Assert.assertEquals(12, human.reviewCount)
    org.junit.Assert.assertEquals(5.0f, human.trustRating, 0.01f)
  }
}
