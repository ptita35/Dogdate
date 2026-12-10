package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class WalkReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val partnerName = intent.getStringExtra(EXTRA_PARTNER_NAME) ?: "votre binôme"
        val dogName = intent.getStringExtra(EXTRA_DOG_NAME) ?: "son toutou"
        val walkId = intent.getStringExtra(EXTRA_WALK_ID) ?: "walk_${System.currentTimeMillis()}"
        val spotName = intent.getStringExtra(EXTRA_SPOT_NAME) ?: "Lieu de RDV"
        val dateTimeText = intent.getStringExtra(EXTRA_DATE_TIME) ?: "Dans 1 heure"
        val weatherSummary = intent.getStringExtra(EXTRA_WEATHER) ?: "Météo douce"

        DogDatingNotificationHelper.showPreWalkReminderNotification(
            context = context,
            walkId = walkId,
            partnerName = partnerName,
            dogName = dogName,
            spotName = spotName,
            dateTimeText = dateTimeText,
            weatherSummary = weatherSummary
        )
    }

    companion object {
        const val EXTRA_PARTNER_NAME = "extra_partner_name"
        const val EXTRA_DOG_NAME = "extra_dog_name"
        const val EXTRA_WALK_ID = "extra_walk_id"
        const val EXTRA_SPOT_NAME = "extra_spot_name"
        const val EXTRA_DATE_TIME = "extra_date_time"
        const val EXTRA_WEATHER = "extra_weather"
    }
}
