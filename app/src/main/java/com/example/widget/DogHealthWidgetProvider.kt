package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

class DogHealthWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val dogName = prefs.getString(KEY_DOG_NAME, "Mon Toutou") ?: "Mon Toutou"
        val isVaccinated = prefs.getBoolean(KEY_IS_VACCINATED, true)
        val nextReminder = prefs.getString(KEY_NEXT_REMINDER, "⏰ Aucun rappel programmé") ?: "⏰ Aucun rappel programmé"
        val weatherInfo = prefs.getString(KEY_WEATHER_INFO, "🌤️ Rennes • Météo canine") ?: "🌤️ Rennes • Météo canine"

        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId, dogName, isVaccinated, nextReminder, weatherInfo)
        }
    }

    companion object {
        private const val PREFS_NAME = "dog_health_widget_prefs"
        private const val KEY_DOG_NAME = "pref_dog_name"
        private const val KEY_IS_VACCINATED = "pref_is_vaccinated"
        private const val KEY_NEXT_REMINDER = "pref_next_reminder"
        private const val KEY_WEATHER_INFO = "pref_weather_info"

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            dogName: String,
            isVaccinated: Boolean,
            nextReminder: String,
            weatherInfo: String
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_dog_health)

            // Informations du chien
            views.setTextViewText(R.id.widget_dog_name, dogName)
            views.setTextViewText(
                R.id.widget_vaccine_status,
                if (isVaccinated) "Vaccins à jour 💉" else "Rappel requis ⚠️"
            )

            // Rappel de santé
            views.setTextViewText(R.id.widget_next_reminder, nextReminder)

            // Météo canino-sensible
            views.setTextViewText(R.id.widget_weather_info, weatherInfo)

            // Clic sur le widget -> ouvre MainActivity
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun updateWidgetData(
            context: Context,
            dogName: String,
            isVaccinated: Boolean,
            nextReminder: String,
            weatherInfo: String
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putString(KEY_DOG_NAME, dogName)
                .putBoolean(KEY_IS_VACCINATED, isVaccinated)
                .putString(KEY_NEXT_REMINDER, nextReminder)
                .putString(KEY_WEATHER_INFO, weatherInfo)
                .apply()

            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, DogHealthWidgetProvider::class.java)
            val allWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)

            for (appWidgetId in allWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId, dogName, isVaccinated, nextReminder, weatherInfo)
            }
        }
    }
}
