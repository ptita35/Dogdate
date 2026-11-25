package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class HealthReminderReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "HealthReminderReceiver"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_REMINDER_TITLE = "extra_reminder_title"
        const val EXTRA_DOG_NAME = "extra_dog_name"
        const val EXTRA_DUE_DATE = "extra_due_date"
        const val EXTRA_CATEGORY = "extra_category"
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        val reminderId = intent.getStringExtra(EXTRA_REMINDER_ID) ?: "default_hr"
        val reminderTitle = intent.getStringExtra(EXTRA_REMINDER_TITLE) ?: "Rappel de soin canin"
        val dogName = intent.getStringExtra(EXTRA_DOG_NAME) ?: "votre chien"
        val dueDate = intent.getStringExtra(EXTRA_DUE_DATE) ?: "aujourd'hui"
        val category = intent.getStringExtra(EXTRA_CATEGORY) ?: "VACCIN"

        Log.d(TAG, "Alarm triggered for health reminder: $reminderTitle for $dogName (cat: $category)")

        DogDatingNotificationHelper.showHealthReminderNotification(
            context = context,
            reminderTitle = reminderTitle,
            dogName = dogName,
            dueDate = dueDate,
            category = category,
            notificationId = (reminderId.hashCode() and 0x7FFFFFFF) % 10000 + 3000
        )
    }
}
