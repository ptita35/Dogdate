package com.example.data

import android.content.Context
import com.example.model.DogSize
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.pow
import kotlin.math.roundToInt

data class DailyRoutineTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val emoji: String = "🐾",
    val timeHint: String = "Dans la journée",
    val isCustom: Boolean = false
)

data class RoutineDayState(
    val tasks: List<DailyRoutineTask>,
    val completedIdsToday: Set<String>,
    val streakDays: Int,
    val todayKey: String
)

data class CanineNutritionResult(
    val dailyKibbleGrams: Int,
    val dailyWaterMl: Int,
    val mealsPerDay: Int,
    val note: String
)

data class HumanAgeEquivalentResult(
    val humanYears: Int,
    val lifeStage: String,
    val vetAdvice: String
)

object DogDailyToolsHelper {

    val DEFAULT_ROUTINE_TASKS = listOf(
        DailyRoutineTask("r_morning_walk", "Sortie hygiénique du matin", "🌅", "Matin", isCustom = false),
        DailyRoutineTask("r_meal_water", "Gamelle & renouvellement eau fraîche", "🥣", "Matin & soir", isCustom = false),
        DailyRoutineTask("r_main_walk", "Grande balade & dépense physique", "🐕‍🦺", "Journée", isCustom = false),
        DailyRoutineTask("r_enrichment", "Jeu d'enrichissement / flair / éducation", "🧠", "5–20 min", isCustom = false),
        DailyRoutineTask("r_care_check", "Entretien pattes, poils & brossage", "🪥", "Retour balade", isCustom = false),
        DailyRoutineTask("r_evening_walk", "Dernière sortie calme du soir", "🌙", "Soir", isCustom = false)
    )

    fun currentDayKey(nowMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(nowMillis))
    }

    fun previousDayKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(cal.time)
    }

    /**
     * Calcule la nouvelle série de jours complets consécutifs.
     */
    fun computeUpdatedStreak(
        currentStreak: Int,
        lastStreakDay: String,
        todayKey: String,
        yesterdayKey: String,
        completedCount: Int,
        totalTasksCount: Int
    ): Pair<Int, String> {
        val effectiveActiveStreak = when (lastStreakDay) {
            todayKey, yesterdayKey -> currentStreak.coerceAtLeast(0)
            else -> 0
        }
        if (totalTasksCount <= 0 || completedCount < totalTasksCount) {
            return effectiveActiveStreak to lastStreakDay
        }
        if (lastStreakDay == todayKey) {
            return effectiveActiveStreak.coerceAtLeast(1) to todayKey
        }
        val nextStreak = if (lastStreakDay == yesterdayKey) effectiveActiveStreak + 1 else 1
        return nextStreak to todayKey
    }

    /**
     * Calcul vétérinaire estimatif RER = 70 * (poids^0.75) ajusté selon âge, stérilisation et activité.
     * Base énergétique croquettes standard : ~3.7 kcal / gramme.
     */
    fun computeDailyNutrition(
        weightKg: Double,
        lifeStage: String, // "CHIOT", "ADULTE", "SENIOR"
        isSterilized: Boolean,
        activityLevel: String // "CALME", "MODERE", "SPORTIF"
    ): CanineNutritionResult {
        val safeWeight = weightKg.coerceIn(1.0, 90.0)
        val rer = 70.0 * safeWeight.pow(0.75)

        val factor = when (lifeStage) {
            "CHIOT" -> when (activityLevel) {
                "SPORTIF" -> 2.3
                else -> 2.0
            }
            "SENIOR" -> when (activityLevel) {
                "CALME" -> if (isSterilized) 1.15 else 1.25
                "SPORTIF" -> 1.5
                else -> 1.3
            }
            else -> {
                val base = if (isSterilized) 1.4 else 1.6
                when (activityLevel) {
                    "CALME" -> base - 0.15
                    "SPORTIF" -> base + 0.45
                    else -> base
                }
            }
        }

        val dailyKcal = rer * factor
        val kibbleGrams = (dailyKcal / 3.7).roundToInt().coerceAtLeast(35)
        val waterFactor = when (activityLevel) {
            "SPORTIF" -> 68.0
            "CALME" -> 50.0
            else -> 57.0
        }
        val waterMl = (safeWeight * waterFactor).roundToInt().coerceAtLeast(150)
        val meals = if (lifeStage == "CHIOT") 3 else 2

        val note = when (lifeStage) {
            "CHIOT" -> "À fractionner en 3 petits repas. Ajustez selon les courbes de croissance et le sachet."
            "SENIOR" -> "Surveillez la silhouette et gardez toujours de l'eau fraîche accessible."
            else -> "Répartissez en 2 repas espacés pour faciliter la digestion et limiter les torsions."
        }
        return CanineNutritionResult(
            dailyKibbleGrams = kibbleGrams,
            dailyWaterMl = waterMl,
            mealsPerDay = meals,
            note = note
        )
    }

    /**
     * Conversion réaliste âge chien -> âge humain tenant compte du gabarit (AVMA / AAHA).
     */
    fun computeHumanEquivalentAge(dogAgeYears: Int, size: DogSize): HumanAgeEquivalentResult {
        val age = dogAgeYears.coerceIn(1, 22)
        val humanYears = when {
            age == 1 -> 15
            age == 2 -> 24
            else -> {
                val extraYears = age - 2
                val perYear = when (size) {
                    DogSize.PETIT -> 4.0
                    DogSize.MOYEN -> 4.9
                    DogSize.GRAND -> 6.2
                }
                (24 + extraYears * perYear).roundToInt()
            }
        }

        val (stage, advice) = when {
            humanYears < 25 -> "Jeune adulte plein d'élan" to "Séances courtes et régulières, travail du rappel et socialisation positive."
            humanYears < 55 -> "Âge adulte actif" to "Bilan vaccinal annuel, entretien dentaire et contrôle régulier du poids."
            humanYears < 75 -> "Début séniorité" to "Privilégiez des sorties plus douces, surveillez les articulations et le confort au chaud."
            else -> "Senior précieux" to "Contrôle vétérinaire semestriel recommandé, gamelles surélevées et balades à son rythme."
        }
        return HumanAgeEquivalentResult(
            humanYears = humanYears,
            lifeStage = stage,
            vetAdvice = advice
        )
    }
}

object DogDailyToolsStorage {

    private fun prefs(context: Context, userId: String) =
        context.getSharedPreferences("dogdate_daily_tools_${userId.ifBlank { "default" }}", Context.MODE_PRIVATE)

    fun loadRoutineState(context: Context, userId: String, nowMillis: Long = System.currentTimeMillis()): RoutineDayState {
        val p = prefs(context, userId)
        val today = DogDailyToolsHelper.currentDayKey(nowMillis)
        val yesterday = DogDailyToolsHelper.previousDayKey(nowMillis)
        val customTasksRaw = p.getString("custom_routine_tasks_json", null)
        val customTasks = if (customTasksRaw.isNullOrBlank()) emptyList() else try {
            val arr = JSONArray(customTasksRaw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val title = obj.optString("title", "")
                if (title.isBlank()) return@mapNotNull null
                DailyRoutineTask(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    title = title,
                    emoji = obj.optString("emoji", "🐾"),
                    timeHint = obj.optString("timeHint", "Perso"),
                    isCustom = true
                )
            }
        } catch (_: Exception) {
            emptyList()
        }

        val allTasks = DogDailyToolsHelper.DEFAULT_ROUTINE_TASKS + customTasks
        val savedDay = p.getString("routine_day_key", "") ?: ""
        val completedToday = if (savedDay == today) {
            (p.getStringSet("routine_completed_ids", emptySet()) ?: emptySet()).toSet()
        } else {
            emptySet()
        }
        val rawStreak = p.getInt("routine_streak_days", 0)
        val lastStreakDay = p.getString("routine_last_streak_day", "") ?: ""
        val effectiveStreak = if (lastStreakDay == today || lastStreakDay == yesterday) rawStreak else 0

        return RoutineDayState(
            tasks = allTasks,
            completedIdsToday = completedToday,
            streakDays = effectiveStreak,
            todayKey = today
        )
    }

    fun saveCustomTasks(context: Context, userId: String, tasks: List<DailyRoutineTask>) {
        val arr = JSONArray()
        tasks.filter { it.isCustom }.forEach { t ->
            arr.put(JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("emoji", t.emoji)
                put("timeHint", t.timeHint)
            })
        }
        prefs(context, userId).edit().putString("custom_routine_tasks_json", arr.toString()).apply()
    }

    fun saveCompletedRoutineToday(
        context: Context,
        userId: String,
        todayKey: String,
        completedIds: Set<String>,
        totalTasksCount: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Int {
        val p = prefs(context, userId)
        val yesterday = DogDailyToolsHelper.previousDayKey(nowMillis)
        val prevStreakDay = p.getString("routine_last_streak_day", "") ?: ""
        val currentStreak = p.getInt("routine_streak_days", 0)
        val (nextStreak, nextStreakDay) = DogDailyToolsHelper.computeUpdatedStreak(
            currentStreak = currentStreak,
            lastStreakDay = prevStreakDay,
            todayKey = todayKey,
            yesterdayKey = yesterday,
            completedCount = completedIds.size,
            totalTasksCount = totalTasksCount
        )
        p.edit()
            .putInt("routine_streak_days", nextStreak)
            .putString("routine_last_streak_day", nextStreakDay)
            .putString("routine_day_key", todayKey)
            .putStringSet("routine_completed_ids", completedIds)
            .apply()
        return nextStreak
    }
}
