package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class PostWalkReviewReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val partnerName = intent.getStringExtra(EXTRA_PARTNER_NAME) ?: "votre binôme"
        val dogName = intent.getStringExtra(EXTRA_DOG_NAME) ?: "son chien"
        val walkId = intent.getStringExtra(EXTRA_WALK_ID) ?: "walk_${System.currentTimeMillis()}"
        val spotName = intent.getStringExtra(EXTRA_SPOT_NAME) ?: "Parc de balade"

        DogDatingNotificationHelper.showPostWalkReviewNotification(
            context = context,
            partnerName = partnerName,
            dogName = dogName,
            walkId = walkId,
            spotName = spotName
        )
    }

    companion object {
        const val EXTRA_PARTNER_NAME = "extra_partner_name"
        const val EXTRA_DOG_NAME = "extra_dog_name"
        const val EXTRA_WALK_ID = "extra_walk_id"
        const val EXTRA_SPOT_NAME = "extra_spot_name"
    }
}
