package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class SwipeReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null) return
        Log.d("SwipeReminderReceiver", "Alarm fired: triggering swipe reminder notification")
        DogDatingNotificationHelper.showSwipeReminderNotification(
            context = context,
            title = "🐾 De nouveaux toutous vous attendent près de chez vous !",
            message = "Des maîtres ont ajouté leurs profils aujourd'hui. Venez swiper pour trouver de nouveaux amis de balade !"
        )
    }
}
