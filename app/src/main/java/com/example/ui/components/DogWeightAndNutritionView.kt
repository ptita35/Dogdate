package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CanineNutritionAndHealthHelper
import com.example.model.DogHealthRecord
import com.example.model.DogProfile
import com.example.model.WeightEntry
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealSecondary
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DogWeightAndNutritionView(
    dog: DogProfile,
    healthRecord: DogHealthRecord,
    isOwner: Boolean = true,
    onUpdateRecord: (DogHealthRecord) -> Unit = {}
) {
    var weightEntries by remember { mutableStateOf(healthRecord.weightHistory.sortedBy { it.date }) }
    var targetWeightKg by remember { mutableStateOf(if (healthRecord.targetWeightKg > 0) healthRecord.targetWeightKg else if (dog.weightKg > 0) dog.weightKg else 18.5) }
    var currentWeightKg by remember { mutableStateOf(if (dog.weightKg > 0) dog.weightKg else if (healthRecord.weightKg > 0) healthRecord.weightKg else 18.5) }
    var selectedActivityLevel by remember { mutableStateOf(healthRecord.activityLevel) }
    var selectedFoodType by remember { mutableStateOf(healthRecord.foodPreference) } // "Croquettes", "Ration ménagère", "Mixte"

    var isAddWeightDialogOpen by remember { mutableStateOf(false) }

    // Calculs de nutrition automatique
    val dailyCalories = remember(targetWeightKg, selectedActivityLevel) {
        CanineNutritionAndHealthHelper.calculateDailyCalories(targetWeightKg, selectedActivityLevel)
    }
    val kibbleGrams = remember(dailyCalories) {
        CanineNutritionAndHealthHelper.calculateKibbleGrams(dailyCalories)
    }
    val homeCooked = remember(targetWeightKg, dailyCalories) {
        CanineNutritionAndHealthHelper.calculateHomeCookedRation(targetWeightKg, dailyCalories)
    }
    val dosageAdvice = remember(currentWeightKg) {
        CanineNutritionAndHealthHelper.getDosageAdviceForWeight(currentWeightKg)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. CARTE RÉSUMÉ POIDS ACTUEL & OBJECTIF
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DogCoralPrimary.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⚖️", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Morphologie & Courbe de Poids",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Gabarit : ${dog.size.label} (${dog.breed.displayName})",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (isOwner) {
                        Button(
                            onClick = { isAddWeightDialogOpen = true },
                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("btn_add_weight_entry")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Pesée +", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f).padding(end = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Dernière pesée", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$currentWeightKg kg", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DogCoralPrimary)
                            Text(weightEntries.lastOrNull()?.date ?: "À jour", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f).padding(start = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Poids de forme cible", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$targetWeightKg kg", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DogTealSecondary)
                            val diff = currentWeightKg - targetWeightKg
                            val diffText = when {
                                Math.abs(diff) < 0.3 -> "✨ Poids idéal stable"
                                diff > 0 -> "+${String.format(Locale.US, "%.1f", diff)} kg (à surveiller)"
                                else -> "${String.format(Locale.US, "%.1f", diff)} kg (léger déficit)"
                            }
                            Text(diffText, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = if (Math.abs(diff) < 0.3) Color(0xFF2E7D32) else Color(0xFFE65100))
                        }
                    }
                }
            }
        }

        // 2. GRAPHIQUE CANVAS DE LA COURBE DE POIDS
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = null, tint = DogTealSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Évolution chronologique du poids", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Text("${weightEntries.size} pesées", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                // Canvas Chart
                if (weightEntries.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            val minW = (weightEntries.minOfOrNull { it.weightKg } ?: 10.0) - 1.0
                            val maxW = (weightEntries.maxOfOrNull { it.weightKg } ?: 25.0) + 1.0
                            val range = if (maxW - minW <= 0.0) 1.0 else (maxW - minW)

                            val stepX = if (weightEntries.size > 1) w / (weightEntries.size - 1) else w / 2

                            val points = weightEntries.mapIndexed { idx, entry ->
                                val x = if (weightEntries.size > 1) idx * stepX else w / 2
                                val normY = (entry.weightKg - minW) / range
                                val y = (h - (normY * (h - 20))).toFloat().coerceIn(10f, h - 10f)
                                Offset(x, y)
                            }

                            // Ligne de l'objectif (pointillée)
                            val targetNormY = (targetWeightKg - minW) / range
                            val targetY = (h - (targetNormY * (h - 20))).toFloat().coerceIn(10f, h - 10f)
                            drawLine(
                                color = Color(0xFF2E7D32).copy(alpha = 0.5f),
                                start = Offset(0f, targetY),
                                end = Offset(w, targetY),
                                strokeWidth = 2f
                            )

                            // Tracé avec gradient sous la courbe
                            if (points.size >= 2) {
                                val path = Path().apply {
                                    moveTo(points.first().x, points.first().y)
                                    for (i in 1 until points.size) {
                                        lineTo(points[i].x, points[i].y)
                                    }
                                }

                                val fillPath = Path().apply {
                                    addPath(path)
                                    lineTo(points.last().x, h)
                                    lineTo(points.first().x, h)
                                    close()
                                }

                                drawPath(
                                    path = fillPath,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(DogCoralPrimary.copy(alpha = 0.35f), Color.Transparent)
                                    )
                                )

                                drawPath(
                                    path = path,
                                    color = DogCoralPrimary,
                                    style = Stroke(width = 4f)
                                )
                            }

                            // Points et cercles
                            points.forEachIndexed { i, pt ->
                                drawCircle(
                                    color = Color.White,
                                    radius = 7f,
                                    center = pt
                                )
                                drawCircle(
                                    color = DogCoralPrimary,
                                    radius = 5f,
                                    center = pt
                                )
                            }
                        }
                    }

                    // Dates en bas de la courbe
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weightEntries.take(4).forEach { entry ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(entry.date, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${entry.weightKg}kg", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 3. CALCULATEUR AUTOMATIQUE DE RATION QUOTIDIENNE
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🥣", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Calculateur de Ration Vétérinaire", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Besoin énergétique d'entretien (MER = RER × Activité)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Niveau d'activité
                Text("Niveau d'activité physique habituel :", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "Calme" to "🛋️ Calme",
                        "Modéré" to "🐕 Modéré",
                        "Très actif" to "⚡ Très actif"
                    ).forEach { (key, label) ->
                        val isSelected = selectedActivityLevel.contains(key, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) DogCoralPrimary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (isSelected) DogCoralPrimary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    selectedActivityLevel = key
                                    onUpdateRecord(healthRecord.copy(activityLevel = key))
                                }
                        ) {
                            Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Type de nourriture
                Text("Type d'alimentation du chien :", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Croquettes", "Ration ménagère", "Mixte").forEach { food ->
                        val isSelected = selectedFoodType.equals(food, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) DogTealSecondary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (isSelected) DogTealSecondary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    selectedFoodType = food
                                    onUpdateRecord(healthRecord.copy(foodPreference = food))
                                }
                        ) {
                            Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = food,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) DogTealSecondary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Résultat du calcul de ration
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F5E9),
                    border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Besoins totaux :", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            Text("$dailyCalories kcal / jour", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        }

                        HorizontalDivider(color = Color(0xFFA5D6A7))

                        if (selectedFoodType.contains("Croquette", ignoreCase = true) || selectedFoodType.contains("Mixte", ignoreCase = true)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("🥣 Croquettes sèches (~370 kcal/100g) :", fontSize = 11.sp)
                                Text("$kibbleGrams g / jour", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Text(
                                text = "Soit 2 repas de ${kibbleGrams / 2} g (Matin & Soir). Veillez à laisser une gamelle d'eau fraîche à volonté.",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (selectedFoodType.contains("Ménagère", ignoreCase = true) || selectedFoodType.contains("Mixte", ignoreCase = true)) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("🥩 Composition Ration Ménagère Équilibrée :", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.padding(start = 6.dp)) {
                                Text("• Viande maigre / Poisson : ${homeCooked.meatGrams} g / jour", fontSize = 10.sp)
                                Text("• Légumes cuits (courgettes, haricots) : ${homeCooked.vegetableGrams} g / jour", fontSize = 10.sp)
                                Text("• Féculents cuits (riz, patate douce) : ${homeCooked.carbGrams} g / jour", fontSize = 10.sp)
                                Text("• Huile de colza (Oméga 3/6) : ${homeCooked.oilMl} ml / jour (~1 cuillère à soupe)", fontSize = 10.sp)
                                Text("• Complément minéral-vitaminé (CMV) : ${homeCooked.mineralCalciumGram} g", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        // 4. AJUSTEMENT AUTOMATIQUE DE LA POSOLOGIE (VERMIFUGE & PIPETTE)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💊", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Posologie & Antiparasitaires personnalisés", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Calculé pour un poids réel de $currentWeightKg kg (${dosageAdvice.weightCategory})", fontSize = 10.sp, color = DogTealSecondary)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🪱", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text("Vermifuge recommandé :", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${dosageAdvice.dewormerProduct} • ${dosageAdvice.dewormerDosage}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text("Fréquence : ${dosageAdvice.dewormerFrequency}", fontSize = 10.sp, color = Color(0xFF2E7D32))
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("💧", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text("Pipette puces & tiques :", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(dosageAdvice.antiparasitePipette, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text("Fréquence : ${dosageAdvice.pipetteFrequency}", fontSize = 10.sp, color = Color(0xFF2E7D32))
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Text(
                            text = "💡 Conseil vétérinaire : ${dosageAdvice.expertTip}",
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 12.sp
                        )
                    }
                }
            }
        }
    }

    // Modal Ajout Pesée
    if (isAddWeightDialogOpen) {
        var inputWeight by remember { mutableStateOf(currentWeightKg.toString()) }
        var inputDate by remember { mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date())) }
        var inputNote by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { isAddWeightDialogOpen = false },
            title = { Text("Nouvelle pesée pour ${dog.name}", fontSize = 15.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = inputWeight,
                        onValueChange = { inputWeight = it },
                        label = { Text("Poids en kg (ex: 18.5)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth().testTag("input_weight_kg")
                    )

                    OutlinedTextField(
                        value = inputDate,
                        onValueChange = { inputDate = it },
                        label = { Text("Date de la pesée (JJ/MM/AAAA)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = inputNote,
                        onValueChange = { inputNote = it },
                        label = { Text("Note facultative (ex: Clinique des Gayeulles)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsedWeight = inputWeight.replace(",", ".").toDoubleOrNull() ?: currentWeightKg
                        val newEntry = WeightEntry(date = inputDate, weightKg = parsedWeight, note = inputNote)
                        val updatedList = weightEntries + newEntry
                        weightEntries = updatedList
                        currentWeightKg = parsedWeight
                        onUpdateRecord(
                            healthRecord.copy(
                                weightKg = parsedWeight,
                                weightHistory = updatedList
                            )
                        )
                        isAddWeightDialogOpen = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    modifier = Modifier.testTag("btn_confirm_add_weight")
                ) {
                    Text("Enregistrer")
                }
            },
            dismissButton = {
                TextButton(onClick = { isAddWeightDialogOpen = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}
