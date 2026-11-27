package com.example.ui.components

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.model.DogSize
import com.example.notifications.DogDatingNotificationHelper
import com.example.ui.UserProfileData
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.util.*
import kotlin.math.roundToInt

enum class DailyToolsTab(val label: String, val emoji: String) {
    ROUTINE("Routine & Chrono", "✅"),
    CALCULATORS("Calculateurs Canins", "🧮"),
    WELLBEING("Bien-être & Garde", "💚")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DogDailyToolsHubDialog(
    initialTab: DailyToolsTab = DailyToolsTab.ROUTINE,
    userId: String,
    userProfile: UserProfileData,
    onOpenEveningSitting: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var currentTab by remember(initialTab) { mutableStateOf(initialTab) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .widthIn(max = 620.dp)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(26.dp))
                .testTag("dog_daily_tools_hub_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DogTealContainer.copy(alpha = 0.6f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🐾 Routine & Calculateurs Canins",
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "Tâches du jour, chrono d'activité & repères ration / âge",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                // Tabs
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(DailyToolsTab.entries) { tab ->
                        FilterChip(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            label = {
                                Text(
                                    text = "${tab.emoji} ${tab.label}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier.testTag("daily_tools_tab_${tab.name.lowercase()}")
                        )
                    }
                }

                HorizontalDivider()

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        DailyToolsTab.ROUTINE -> DailyRoutineAndTimerTab(
                            context = context,
                            userId = userId,
                            dogName = userProfile.dogName.ifBlank { "mon chien" }
                        )
                        DailyToolsTab.CALCULATORS -> CanineCalculatorsTab(userProfile = userProfile)
                        DailyToolsTab.WELLBEING -> WellbeingAndSittingBenefitsTab(
                            dogName = userProfile.dogName.ifBlank { "votre animal" },
                            onOpenEveningSitting = {
                                onDismiss()
                                onOpenEveningSitting()
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun triggerSessionEndAlert(context: Context, dogName: String, presetMinutes: Int) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(450L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v?.vibrate(VibrationEffect.createOneShot(450L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v?.vibrate(450L)
            }
        }
    } catch (_: Exception) {}

    DogDatingNotificationHelper.showActivityTimerFinishedNotification(
        context = context,
        dogName = dogName,
        durationMinutes = presetMinutes
    )
    Toast.makeText(context, "⏱️ Séance de $presetMinutes min terminée avec $dogName ! 🎉", Toast.LENGTH_LONG).show()
}

@Composable
private fun DailyRoutineAndTimerTab(
    context: Context,
    userId: String,
    dogName: String
) {
    var routineState by remember(userId) { mutableStateOf(DogDailyToolsStorage.loadRoutineState(context, userId)) }
    var customTaskInput by remember { mutableStateOf("") }

    // Chrono Activité & Flair (5, 10, 15, 20 min)
    var presetMinutes by remember { mutableIntStateOf(10) }
    var remainingSeconds by remember { mutableIntStateOf(10 * 60) }
    var timerRunning by remember { mutableStateOf(false) }
    var sessionCompletedAlert by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning) {
        while (timerRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                timerRunning = false
                sessionCompletedAlert = true
                triggerSessionEndAlert(context, dogName, presetMinutes)
            }
        }
    }

    val doneCount = routineState.tasks.count { it.id in routineState.completedIdsToday }
    val totalCount = routineState.tasks.size.coerceAtLeast(1)
    val progress = doneCount.toFloat() / totalCount.toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Chrono Activité & Flair
        item {
            val mm = remainingSeconds / 60
            val ss = remainingSeconds % 60
            val totalSecs = (presetMinutes * 60).coerceAtLeast(1)
            val timerProgress = 1f - (remainingSeconds.toFloat() / totalSecs.toFloat())

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = DogTealContainer.copy(alpha = 0.42f)),
                border = BorderStroke(1.dp, if (sessionCompletedAlert) Color(0xFF2E7D32) else DogTealSecondary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().testTag("activity_timer_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("⏱️ Chrono Activité & Flair", fontWeight = FontWeight.Black, fontSize = 15.sp, color = DogTealDark)
                            Text("10 min de flair dépensent autant qu'1h de marche !", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = String.format(Locale.FRANCE, "%02d:%02d", mm, ss),
                            fontWeight = FontWeight.Black,
                            fontSize = 23.sp,
                            color = if (sessionCompletedAlert) Color(0xFF2E7D32) else DogTealDark
                        )
                    }

                    LinearProgressIndicator(
                        progress = { timerProgress.coerceIn(0f, 1f) },
                        color = if (sessionCompletedAlert) Color(0xFF2E7D32) else DogTealSecondary,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )

                    AnimatedVisibility(visible = sessionCompletedAlert) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFE8F5E9),
                            border = BorderStroke(1.dp, Color(0xFF2E7D32)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🎉 Séance de $presetMinutes min terminée !",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF1B5E20),
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        val nextSet = routineState.completedIdsToday + "r_enrichment"
                                        val nextStreak = DogDailyToolsStorage.saveCompletedRoutineToday(
                                            context, userId, routineState.todayKey, nextSet, routineState.tasks.size
                                        )
                                        routineState = routineState.copy(completedIdsToday = nextSet, streakDays = nextStreak)
                                        sessionCompletedAlert = false
                                        remainingSeconds = presetMinutes * 60
                                    }
                                ) {
                                    Text("Valider jeu ✓", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(5, 10, 15, 20).forEach { mins ->
                            FilterChip(
                                selected = presetMinutes == mins,
                                onClick = {
                                    timerRunning = false
                                    sessionCompletedAlert = false
                                    presetMinutes = mins
                                    remainingSeconds = mins * 60
                                },
                                label = { Text("$mins min", fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (remainingSeconds == 0) {
                                    remainingSeconds = presetMinutes * 60
                                }
                                sessionCompletedAlert = false
                                timerRunning = !timerRunning
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = if (timerRunning) DogAmberDark else DogTealSecondary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(if (timerRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (timerRunning) "Pause" else "Lancer", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                timerRunning = false
                                sessionCompletedAlert = false
                                remainingSeconds = presetMinutes * 60
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Réinitialiser")
                        }
                    }
                }
            }
        }

        // Daily progress header
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("📅 Routine d'aujourd'hui ($doneCount/$totalCount)", fontWeight = FontWeight.Black, fontSize = 15.sp)
                            Text("Réinitialisée automatiquement chaque jour", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = DogAmberLight.copy(alpha = 0.5f)) {
                            Text(
                                text = "🔥 Série : ${routineState.streakDays} j",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DogAmberDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (doneCount == totalCount) Color(0xFF2E7D32) else DogCoralPrimary,
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }

        // Checklist items
        items(routineState.tasks, key = { it.id }) { task ->
            val checked = task.id in routineState.completedIdsToday
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (checked) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, if (checked) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        val nextSet = if (checked) routineState.completedIdsToday - task.id else routineState.completedIdsToday + task.id
                        val nextStreak = DogDailyToolsStorage.saveCompletedRoutineToday(
                            context, userId, routineState.todayKey, nextSet, routineState.tasks.size
                        )
                        routineState = routineState.copy(completedIdsToday = nextSet, streakDays = nextStreak)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = {
                            val nextSet = if (checked) routineState.completedIdsToday - task.id else routineState.completedIdsToday + task.id
                            val nextStreak = DogDailyToolsStorage.saveCompletedRoutineToday(
                                context, userId, routineState.todayKey, nextSet, routineState.tasks.size
                            )
                            routineState = routineState.copy(completedIdsToday = nextSet, streakDays = nextStreak)
                        }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${task.emoji} ${task.title}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(task.timeHint, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (task.isCustom) {
                        IconButton(
                            onClick = {
                                val nextTasks = routineState.tasks.filterNot { it.id == task.id }
                                val nextCompleted = routineState.completedIdsToday - task.id
                                DogDailyToolsStorage.saveCustomTasks(context, userId, nextTasks)
                                val nextStreak = DogDailyToolsStorage.saveCompletedRoutineToday(
                                    context, userId, routineState.todayKey, nextCompleted, nextTasks.size
                                )
                                routineState = routineState.copy(
                                    tasks = nextTasks,
                                    completedIdsToday = nextCompleted,
                                    streakDays = nextStreak
                                )
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Supprimer cette tâche")
                        }
                    }
                }
            }
        }

        // Add custom routine task
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customTaskInput,
                    onValueChange = { customTaskInput = it },
                    label = { Text("Tâche perso (ex: Traitement 20h)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("custom_routine_input")
                )
                Button(
                    onClick = {
                        val clean = customTaskInput.trim()
                        if (clean.isNotBlank()) {
                            val newTask = DailyRoutineTask(title = clean, emoji = "⭐", timeHint = "Personnalisé", isCustom = true)
                            val nextTasks = routineState.tasks + newTask
                            DogDailyToolsStorage.saveCustomTasks(context, userId, nextTasks)
                            routineState = routineState.copy(tasks = nextTasks)
                            customTaskInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("add_custom_routine_button")
                ) {
                    Text("Ajouter")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CanineCalculatorsTab(userProfile: UserProfileData) {
    val activeDog = userProfile.activeWalkDog ?: userProfile.allDogs.firstOrNull()
    val defaultAgeYears = (activeDog?.ageYears ?: userProfile.dogAgeYears).coerceIn(1, 18)
    val defaultSize = activeDog?.size ?: userProfile.dogSize
    val defaultWeight = when (defaultSize) {
        DogSize.PETIT -> 7f
        DogSize.MOYEN -> 18f
        DogSize.GRAND -> 32f
    }

    var weightKg by remember { mutableFloatStateOf(defaultWeight) }
    var lifeStage by remember { mutableStateOf(if (defaultAgeYears <= 1) "CHIOT" else if (defaultAgeYears >= 8) "SENIOR" else "ADULTE") }
    var isSterilized by remember { mutableStateOf(true) }
    var activityLevel by remember { mutableStateOf("MODERE") }

    val nutrition = remember(weightKg, lifeStage, isSterilized, activityLevel) {
        DogDailyToolsHelper.computeDailyNutrition(
            weightKg = weightKg.toDouble(),
            lifeStage = lifeStage,
            isSterilized = isSterilized,
            activityLevel = activityLevel
        )
    }

    var dogAgeYears by remember { mutableIntStateOf(defaultAgeYears) }
    var selectedSize by remember { mutableStateOf(defaultSize) }
    val humanAge = remember(dogAgeYears, selectedSize) {
        DogDailyToolsHelper.computeHumanEquivalentAge(dogAgeYears, selectedSize)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Ration & Eau
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().testTag("nutrition_calculator_card")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🥣 Ration Quotidienne & Hydratation", fontWeight = FontWeight.Black, fontSize = 15.sp, color = DogTealDark)
                Text("Poids du chien : ${weightKg.roundToInt()} kg", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Slider(
                    value = weightKg,
                    onValueChange = { weightKg = it },
                    valueRange = 2f..65f
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("CHIOT" to "🐶 Chiot", "ADULTE" to "🐕 Adulte", "SENIOR" to "🧓 Senior").forEach { (k, lbl) ->
                        FilterChip(selected = lifeStage == k, onClick = { lifeStage = k }, label = { Text(lbl, fontSize = 11.sp) })
                    }
                    FilterChip(
                        selected = isSterilized,
                        onClick = { isSterilized = !isSterilized },
                        label = { Text(if (isSterilized) "✓ Stérilisé" else "Non stérilisé", fontSize = 11.sp) }
                    )
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("CALME" to "🛋️ Calme", "MODERE" to "🚶 Modéré", "SPORTIF" to "⚡ Sportif").forEach { (k, lbl) ->
                        FilterChip(selected = activityLevel == k, onClick = { activityLevel = k }, label = { Text(lbl, fontSize = 11.sp) })
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DogTealContainer.copy(alpha = 0.5f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${nutrition.dailyKibbleGrams} g / jour", fontWeight = FontWeight.Black, fontSize = 17.sp, color = DogTealDark)
                            Text("Croquettes (${nutrition.mealsPerDay} repas)", fontSize = 11.sp)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DogCoralLight.copy(alpha = 0.75f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${nutrition.dailyWaterMl} ml / jour", fontWeight = FontWeight.Black, fontSize = 17.sp, color = DogCoralDark)
                            Text("Eau fraîche conseillée", fontSize = 11.sp)
                        }
                    }
                }
                Text("💡 ${nutrition.note}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // 2. Convertisseur âge réel
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().testTag("human_age_converter_card")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🎂 Convertisseur Âge Réel en Équivalent Humain", fontWeight = FontWeight.Black, fontSize = 15.sp, color = DogCoralDark)
                Text("Âge du chien : $dogAgeYears an(s)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Slider(
                    value = dogAgeYears.toFloat(),
                    onValueChange = { dogAgeYears = it.roundToInt().coerceIn(1, 18) },
                    valueRange = 1f..18f,
                    steps = 16
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DogSize.entries.forEach { size ->
                        FilterChip(
                            selected = selectedSize == size,
                            onClick = { selectedSize = size },
                            label = { Text(size.label, fontSize = 11.sp) }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DogCoralLight.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "≈ ${humanAge.humanYears} ans en âge humain",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = DogCoralDark
                        )
                        Text("Stade : ${humanAge.lifeStage}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("🩺 ${humanAge.vetAdvice}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun WellbeingAndSittingBenefitsTab(
    dogName: String,
    onOpenEveningSitting: () -> Unit
) {
    var checkedPrepItems by remember { mutableStateOf(setOf<String>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("wellbeing_sitting_tab_content"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Bannière introductive
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = DogTealContainer.copy(alpha = 0.55f)),
            border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "🌙 Garde en soirée & Bien-être de l'animal",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = DogTealDark
                )
                Text(
                    text = "Sortie resto, ciné, travail tardif ou imprévu : confier ou accueillir un chien dans un cadre bienveillant protège son équilibre émotionnel et votre sérénité.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
                Button(
                    onClick = onOpenEveningSitting,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("wellbeing_open_evening_sitting_button")
                ) {
                    Text("🌙 Trouver ou proposer une garde de soirée", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Section 1 : Ce que ça procure à l'animal domestique
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("animal_wellbeing_benefits_card")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "🐾 Ce que ça procure à l'animal domestique ($dogName)",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = DogTealDark
                )
                ExtendedDogDateData.ANIMAL_WELLBEING_BENEFITS.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DogTealContainer.copy(alpha = 0.28f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(item.emoji, fontSize = 18.sp)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text(item.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 15.sp)
                            }
                        }
                    }
                }
            }
        }

        // Section 2 : Ce que ça vous procure
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("owner_wellbeing_benefits_card")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "💛 Ce que ça vous procure",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = DogCoralDark
                )
                ExtendedDogDateData.OWNER_WELLBEING_BENEFITS.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DogCoralLight.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(item.emoji, fontSize = 18.sp)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text(item.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 15.sp)
                            }
                        }
                    }
                }
            }
        }

        // Section 3 : Checklist Sérénité avant de confier son chien
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("evening_care_checklist_card")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "✅ Checklist Sérénité avant votre absence (${checkedPrepItems.size}/${ExtendedDogDateData.EVENING_CARE_CHECKLIST.size})",
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                )
                ExtendedDogDateData.EVENING_CARE_CHECKLIST.forEach { step ->
                    val isChecked = step in checkedPrepItems
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isChecked) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (isChecked) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                checkedPrepItems = if (isChecked) checkedPrepItems - step else checkedPrepItems + step
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .heightIn(min = 48.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = {
                                    checkedPrepItems = if (isChecked) checkedPrepItems - step else checkedPrepItems + step
                                }
                            )
                            Text(step, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

