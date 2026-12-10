package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

object DogDatingNotificationHelper {

    private const val TAG = "DogDatingNotification"

    const val CHANNEL_ID_SWIPES = "dog_dating_swipes"
    const val CHANNEL_ID_MESSAGES = "dog_dating_messages"
    const val CHANNEL_ID_URGENT_SOS = "dog_dating_urgent_sos"
    const val CHANNEL_ID_HEALTH = "dog_dating_health_reminders"

    const val NOTIFICATION_ID_SWIPE_REMINDER = 1001
    const val NOTIFICATION_ID_PENDING_MESSAGE = 1002
    const val NOTIFICATION_ID_NEW_MATCH = 1003
    const val NOTIFICATION_ID_INCOMING_SWIPE = 1004
    const val NOTIFICATION_ID_NEW_NEARBY_DOG = 1005
    const val NOTIFICATION_ID_SOS_ALERT = 1006
    const val NOTIFICATION_ID_HEALTH_REMINDER = 1007
    const val NOTIFICATION_ID_ACTIVITY_TIMER = 1008
    const val NOTIFICATION_ID_SURVEILLANCE = 1009
    const val NOTIFICATION_ID_SITTING_HELP = 1010
    const val NOTIFICATION_ID_PRE_WALK = 1011

    const val EXTRA_TARGET_TAB = "target_tab"
    const val EXTRA_TARGET_MATCH_ID = "target_match_id"
    const val EXTRA_TARGET_SPOT = "target_spot"

    /**
     * Initialise les canaux de notifications pour Android 8.0 (API 26+)
     */
    fun initChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return

            // 1. Canal pour les rappels de swipe / profils
            val swipesChannel = NotificationChannel(
                CHANNEL_ID_SWIPES,
                "Rappels de Rencontres Canines",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Rappels quotidiens pour découvrir et swiper de nouveaux toutous en France"
                enableVibration(true)
            }

            // 2. Canal pour les messages et discussions en attente
            val messagesChannel = NotificationChannel(
                CHANNEL_ID_MESSAGES,
                "Discussions & Matchs en attente",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alertes de messages reçus et discussions en attente"
                enableVibration(true)
                setShowBadge(true)
            }

            // 3. Canal d'urgence haute priorité pour Chien Perdu (SOS)
            val sosChannel = NotificationChannel(
                CHANNEL_ID_URGENT_SOS,
                "🚨 Alertes SOS Chien Perdu (Urgences)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alertes communautaires immédiates lorsqu'un chien est perdu à proximité (5 km)"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 150, 300, 150, 300)
                setShowBadge(true)
            }

            // 4. Canal de rappels de santé (Vaccins, Vermifuges)
            val healthChannel = NotificationChannel(
                CHANNEL_ID_HEALTH,
                "🩺 Rappels Santé & Soins Canins",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Rappels de vaccins, vermifuges et visites vétérinaires de vos chiens"
                enableVibration(true)
            }

            notificationManager.createNotificationChannel(swipesChannel)
            notificationManager.createNotificationChannel(messagesChannel)
            notificationManager.createNotificationChannel(sosChannel)
            notificationManager.createNotificationChannel(healthChannel)
            Log.d(TAG, "Notification channels initialized successfully")
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    /**
     * Affiche une notification de rappel de swipe pour encourager la découverte de profils
     */
    fun showSwipeReminderNotification(
        context: Context,
        title: String = "🐾 Nouveaux toutous à découvrir !",
        message: String = "Des maîtres et toutous n'attendent que votre swipe près de chez vous pour organiser une balade. Venez les découvrir !"
    ) {
        if (!hasNotificationPermission(context)) {
            Log.w(TAG, "Cannot show swipe notification: permission not granted")
            return
        }

        initChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, "DISCOVERY")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_SWIPE_REMINDER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_SWIPES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_SWIPE_REMINDER, notification)
            Log.d(TAG, "Swipe reminder notification posted successfully")
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while posting swipe notification", e)
        }
    }

    /**
     * Affiche une notification lorsqu'une discussion ou un message est en attente
     */
    fun showPendingMessageNotification(
        context: Context,
        partnerName: String,
        dogName: String,
        messageText: String,
        matchId: String
    ) {
        if (!hasNotificationPermission(context)) {
            Log.w(TAG, "Cannot show message notification: permission not granted")
            return
        }

        initChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, "CHATS")
            putExtra(EXTRA_TARGET_MATCH_ID, matchId)
        }

        val requestCode = matchId.hashCode()
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "💬 Nouveau message de $partnerName & $dogName"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_MESSAGES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(messageText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(messageText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_PENDING_MESSAGE + requestCode % 100, notification)
            Log.d(TAG, "Pending message notification posted for match $matchId")
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while posting message notification", e)
        }
    }

    /**
     * Affiche une notification lorsqu'un message ou une annonce officielle est envoyé par l'administrateur
     */
    fun showAdminAnnouncementNotification(
        context: Context,
        title: String,
        messageText: String
    ) {
        if (!hasNotificationPermission(context)) return

        initChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, "CHATS")
            putExtra(EXTRA_TARGET_MATCH_ID, "match_admin_official")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            2026,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notifTitle = "📢 DogDate ⚡ $title"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_MESSAGES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(notifTitle)
            .setContentText(messageText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(messageText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(2026, notification)
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException posting admin notification", e)
        }
    }

    /**
     * Affiche une notification lors d'un nouveau Match mutuel
     */
    fun showNewMatchNotification(
        context: Context,
        partnerName: String,
        dogName: String,
        matchId: String
    ) {
        if (!hasNotificationPermission(context)) return

        initChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, "CHATS")
            putExtra(EXTRA_TARGET_MATCH_ID, matchId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_NEW_MATCH,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "❤️ Coup de foudre canin !"
        val text = "Vous et $partnerName ($dogName) avez matché ! Dites-lui wouaf ou préparez votre prochaine balade."

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_MESSAGES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_NEW_MATCH, notification)
            Log.d(TAG, "New match notification posted for $partnerName")
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while posting new match notification", e)
        }
    }

    /**
     * Affiche une notification lorsqu'un autre utilisateur like notre profil
     */
    fun showIncomingSwipeNotification(
        context: Context,
        swiperName: String = "Un maître",
        dogName: String = "son toutou"
    ) {
        if (!hasNotificationPermission(context)) return

        initChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, "DISCOVERY")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_INCOMING_SWIPE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "🐾 Quelqu'un a flashé sur vous !"
        val text = "$swiperName et $dogName ont liké votre profil ! Venez vite swiper pour voir si le feeling passe !"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_MESSAGES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_INCOMING_SWIPE, notification)
            Log.d(TAG, "Incoming swipe notification posted")
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while posting incoming swipe notification", e)
        }
    }

    /**
     * Affiche une notification lorsqu'un nouvel utilisateur à proximité s'inscrit
     */
    fun showNewNearbyDogNotification(
        context: Context,
        partnerName: String,
        dogName: String,
        dogBreed: String,
        sector: String
    ) {
        if (!hasNotificationPermission(context)) return

        initChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, "DISCOVERY")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_NEW_NEARBY_DOG,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "🐕 Nouveau toutou à proximité !"
        val message = "$partnerName & $dogName ($dogBreed) viennent d'arriver sur DogDate vers $sector ! Venez faire leur connaissance."

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_SWIPES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_NEW_NEARBY_DOG, notification)
            Log.d(TAG, "New nearby dog notification posted for $dogName in $sector")
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while posting new nearby dog notification", e)
        }
    }

    /**
     * Affiche une alerte push d'urgence lorsqu'un chien est perdu à proximité (5 km)
     */
    fun showSosLostDogNotification(
        context: Context,
        dogName: String,
        breed: String,
        sector: String,
        phone: String
    ) {
        if (!hasNotificationPermission(context)) return

        initChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, "DUO_WALKS")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_SOS_ALERT,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "🚨 ALERTE CHIEN PERDU : $dogName !"
        val message = "$dogName ($breed) a disparu vers $sector ! Ouvrez l'alerte pour voir sa photo, ses signes distinctifs ou joindre le maître au $phone."

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_URGENT_SOS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_SOS_ALERT, notification)
            Log.d(TAG, "Urgent SOS Lost dog notification posted for $dogName in $sector")
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while posting SOS notification", e)
        }
    }

    /**
     * Affiche un rappel de santé pour le chien (vaccin, vermifuge, antiparasitaire, visite véto)
     */
    fun showHealthReminderNotification(
        context: Context,
        reminderTitle: String,
        dogName: String,
        dueDate: String,
        category: String = "VACCIN",
        notificationId: Int = NOTIFICATION_ID_HEALTH_REMINDER
    ) {
        if (!hasNotificationPermission(context)) return

        initChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, "PROFILE")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val (title, advice) = when (category.uppercase()) {
            "VACCIN" -> "💉 Rappel Vaccinal : $dogName" to
                "Échéance prévue le $dueDate. Pensez à renouveler les vaccins (CHPLR, Rage, Toux du chenil) pour participer sereinement aux balades collectives !"
            "VERMIFUGE" -> "🪱 Traitement Vermifuge : $dogName" to
                "Échéance prévue le $dueDate. Administrez le vermifuge trimestriel pour préserver le système digestif de votre toutou."
            "ANTIPARASITAIRE" -> "🛡️ Protection Puces & Tiques : $dogName" to
                "Échéance prévue le $dueDate. Renouvelez la pipette ou le comprimé antiparasitaire externe avant les sorties en forêt ou sous-bois."
            "VETERINAIRE" -> "🩺 Visite Vétérinaire : $dogName" to
                "Rendez-vous ou bilan annuel chez le vétérinaire prévu pour le $dueDate."
            "MEDICAMENT" -> "💊 Traitement Médicamenteux : $dogName" to
                "N'oubliez pas d'administrer le traitement en cours prescrit pour le $dueDate."
            else -> "🩺 Rappel Santé Canin : $dogName" to
                "N'oubliez pas : $reminderTitle est programmé pour le $dueDate."
        }

        val fullMessage = "$reminderTitle\n$advice"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_HEALTH)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(advice)
            .setStyle(NotificationCompat.BigTextStyle().bigText(fullMessage))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            Log.d(TAG, "Health reminder notification posted for $dogName (cat: $category, id: $notificationId)")
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while posting health reminder notification", e)
        }
    }

    /**
     * Planifie une alarme pour déclencher la notification locale de rappel de soin
     */
    fun scheduleHealthReminder(
        context: Context,
        reminderId: String,
        title: String,
        dogName: String,
        dueDate: String,
        category: String,
        triggerAtMillis: Long
    ) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, HealthReminderReceiver::class.java).apply {
                putExtra(HealthReminderReceiver.EXTRA_REMINDER_ID, reminderId)
                putExtra(HealthReminderReceiver.EXTRA_REMINDER_TITLE, title)
                putExtra(HealthReminderReceiver.EXTRA_DOG_NAME, dogName)
                putExtra(HealthReminderReceiver.EXTRA_DUE_DATE, dueDate)
                putExtra(HealthReminderReceiver.EXTRA_CATEGORY, category)
            }

            val requestCode = (reminderId.hashCode() and 0x7FFFFFFF) % 10000 + 3000
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Si la date est déjà passée ou dans le passé proche, déclencher dans 10 secondes pour démonstration
            val targetTime = if (triggerAtMillis <= System.currentTimeMillis()) {
                System.currentTimeMillis() + 10_000L
            } else {
                triggerAtMillis
            }

            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                targetTime,
                pendingIntent
            )
            Log.d(TAG, "Scheduled health reminder alarm for $title at $targetTime (reqCode: $requestCode)")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule health reminder alarm", e)
        }
    }

    /**
     * Annule une alarme de rappel de santé programmée
     */
    fun cancelHealthReminder(context: Context, reminderId: String) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, HealthReminderReceiver::class.java)
            val requestCode = (reminderId.hashCode() and 0x7FFFFFFF) % 10000 + 3000
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                Log.d(TAG, "Cancelled health reminder alarm (reqCode: $requestCode)")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to cancel health reminder alarm", e)
        }
    }

    /**
     * Planifie un rappel quotidien pour inciter à swiper
     */
    fun scheduleDailySwipeReminder(context: Context) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, SwipeReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                2001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Déclenche chaque jour à 18h30
            val calendar = Calendar.getInstance().apply {
                timeInMillis = System.currentTimeMillis()
                set(Calendar.HOUR_OF_DAY, 18)
                set(Calendar.MINUTE, 30)
                set(Calendar.SECOND, 0)
                if (before(Calendar.getInstance())) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
            Log.d(TAG, "Daily swipe reminder scheduled for 18:30")
        } catch (e: Exception) {
            Log.e(TAG, "Error scheduling daily swipe reminder", e)
        }
    }

    fun cancelSwipeReminder(context: Context) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, SwipeReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                2001,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                Log.d(TAG, "Daily swipe reminder cancelled")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error cancelling swipe reminder", e)
        }
    }

    /**
     * Affiche une notification pour évaluer la balade 1h après le rendez-vous
     */
    fun showPostWalkReviewNotification(
        context: Context,
        partnerName: String,
        dogName: String,
        walkId: String,
        spotName: String
    ) {
        if (!hasNotificationPermission(context)) return
        initChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, "DUO_WALKS")
            putExtra("target_walk_review_id", walkId)
        }

        val requestCode = (walkId.hashCode() and 0x7FFFFFFF) % 10000 + 4000
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "⭐ Comment s'est passée votre balade avec $partnerName & $dogName ?"
        val message = "Votre balade à $spotName est terminée ! Notez la sortie (distance, durée, avis et note) pour enrichir votre journal de bord 🐾"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_MESSAGES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(requestCode, notification)
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while posting post walk review notification", e)
        }
    }

    /**
     * Planifie l'envoi de la notification d'avis de balade (ex: 1 heure après le rendez-vous)
     */
    fun schedulePostWalkReviewReminder(
        context: Context,
        walkId: String,
        partnerName: String,
        dogName: String,
        spotName: String,
        triggerAtMillis: Long
    ) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, PostWalkReviewReceiver::class.java).apply {
                putExtra(PostWalkReviewReceiver.EXTRA_PARTNER_NAME, partnerName)
                putExtra(PostWalkReviewReceiver.EXTRA_DOG_NAME, dogName)
                putExtra(PostWalkReviewReceiver.EXTRA_WALK_ID, walkId)
                putExtra(PostWalkReviewReceiver.EXTRA_SPOT_NAME, spotName)
            }

            val requestCode = (walkId.hashCode() and 0x7FFFFFFF) % 10000 + 4000
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Déclenche à l'heure cible (1h après le RDV)
            val effectiveTime = if (triggerAtMillis <= System.currentTimeMillis()) {
                System.currentTimeMillis() + 5_000L // Test immédiat si heure passée
            } else {
                triggerAtMillis
            }

            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                effectiveTime,
                pendingIntent
            )
            Log.d(TAG, "Scheduled post-walk review reminder for $partnerName & $dogName at $effectiveTime")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule post-walk review reminder", e)
        }
    }

    /**
     * Alerte de fin de séance pour le Chrono Activité & Flair
     */
    fun showActivityTimerFinishedNotification(
        context: Context,
        dogName: String,
        durationMinutes: Int
    ) {
        if (!hasNotificationPermission(context)) return
        initChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_ACTIVITY_TIMER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "⏱️ Séance terminée avec $dogName !"
        val message = "Bravo ! Votre séance activité / flair de $durationMinutes min est terminée. Pensez à lui proposer de l'eau fraîche 🐾"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_HEALTH)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_ACTIVITY_TIMER, notification)
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while posting timer notification", e)
        }
    }

    /**
     * Notifie l'utilisateur lorsque son compte est placé sous surveillance de modération (14 jours).
     */
    fun showAccountSurveillanceNotification(
        context: Context,
        reason: String,
        daysRemaining: Int = 14
    ) {
        if (!hasNotificationPermission(context)) return
        initChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, "CHATS")
            putExtra(EXTRA_TARGET_MATCH_ID, "match_admin_official")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_SURVEILLANCE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cleanReason = reason.trim().ifBlank { "Vérification de conformité suite à un signalement." }
        val title = "👁️ Compte placé sous surveillance (14 jours)"
        val message = "Votre profil DogDate fait l'objet d'un suivi automatisé et humain pendant $daysRemaining jour(s) ($cleanReason). Respectez la charte de bienveillance."

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_URGENT_SOS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_SURVEILLANCE, notification)
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while posting surveillance notification", e)
        }
    }

    /**
     * Alerte discrète lorsqu'une nouvelle demande/proposition de garde ou de soirée apparaît à proximité.
     */
    fun showSittingHelpNotification(
        context: Context,
        authorName: String,
        dogName: String,
        sector: String,
        scheduleText: String,
        requestId: String
    ) {
        if (!hasNotificationPermission(context)) return
        initChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, "DUO_WALKS")
        }
        val requestCode = (requestId.hashCode() and 0x7FFFFFFF) % 10000 + 6000
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "🌙 Garde & entraide à $sector"
        val cleanSchedule = scheduleText.ifBlank { "Créneau flexible" }
        val message = "$authorName (${dogName.ifBlank { "Toutou" }}) : $cleanSchedule. Touchez pour consulter ou proposer votre aide !"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_MESSAGES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_SITTING_HELP, notification)
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while posting sitting help notification", e)
        }
    }

    /**
     * Notification de rappel 1 heure avant une balade validée :
     * inclut le lieu de RDV, la météo prévue et un bouton direct pour activer le Check-in en arrivant.
     */
    fun showPreWalkReminderNotification(
        context: Context,
        walkId: String,
        partnerName: String,
        dogName: String,
        spotName: String,
        dateTimeText: String,
        weatherSummary: String
    ) {
        if (!hasNotificationPermission(context)) return
        initChannels(context)

        val checkInIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, "CHECKIN")
            putExtra(EXTRA_TARGET_SPOT, spotName)
        }
        val requestCode = (walkId.hashCode() and 0x7FFFFFFF) % 10000 + 7000
        val checkInPendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            checkInIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "🐾 Balade dans 1h : $spotName"
        val cleanWeather = weatherSummary.trim().ifBlank { "Météo douce prévue" }
        val message = "RDV ($dateTimeText) avec $partnerName & $dogName • $cleanWeather. Touchez pour activer votre Check-in en arrivant !"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_MESSAGES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(checkInPendingIntent)
            .addAction(
                R.mipmap.ic_launcher,
                "📍 Activer Check-in",
                checkInPendingIntent
            )
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(requestCode, notification)
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while posting pre-walk reminder notification", e)
        }
    }

    /**
     * Planifie le rappel local 1h avant une balade confirmée (sans permission exact-alarm requise).
     */
    fun schedulePreWalkReminder(
        context: Context,
        walkId: String,
        partnerName: String,
        dogName: String,
        spotName: String,
        dateTimeText: String,
        weatherSummary: String,
        triggerAtMillis: Long
    ) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, WalkReminderReceiver::class.java).apply {
                putExtra(WalkReminderReceiver.EXTRA_WALK_ID, walkId)
                putExtra(WalkReminderReceiver.EXTRA_PARTNER_NAME, partnerName)
                putExtra(WalkReminderReceiver.EXTRA_DOG_NAME, dogName)
                putExtra(WalkReminderReceiver.EXTRA_SPOT_NAME, spotName)
                putExtra(WalkReminderReceiver.EXTRA_DATE_TIME, dateTimeText)
                putExtra(WalkReminderReceiver.EXTRA_WEATHER, weatherSummary)
            }
            val requestCode = (walkId.hashCode() and 0x7FFFFFFF) % 10000 + 7000
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val now = System.currentTimeMillis()
            val effectiveTrigger = if (triggerAtMillis <= now + 3_000L) now + 10_000L else triggerAtMillis
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                effectiveTrigger,
                pendingIntent
            )
            Log.d(TAG, "Scheduled 1h pre-walk reminder for $walkId at $effectiveTrigger ($spotName)")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule pre-walk reminder", e)
        }
    }
}
