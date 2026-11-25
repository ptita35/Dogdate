package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DogHealthRecord
import com.example.model.DogProfile
import com.example.model.HeatCycleData
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealSecondary
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HeatCycleTrackerView(
    dog: DogProfile,
    healthRecord: DogHealthRecord,
    isOwner: Boolean = true,
    onUpdateRecord: (DogHealthRecord) -> Unit = {}
) {
    var heatData by remember { mutableStateOf(healthRecord.heatCycle) }
    var isSpayed by remember { mutableStateOf(heatData.isSpayed || dog.isSterilized) }
    var isInHeatNow by remember { mutableStateOf(heatData.isInHeatNow) }
    var lastHeatStartDate by remember { mutableStateOf(heatData.lastHeatStartDate) }
    var cycleIntervalMonths by remember { mutableStateOf(heatData.cycleIntervalMonths) }
    var isEditingDates by remember { mutableStateOf(false) }

    fun saveUpdates(newSpayed: Boolean, newInHeat: Boolean, newDate: String, newMonths: Int) {
        val updatedHeat = heatData.copy(
            isSpayed = newSpayed,
            isInHeatNow = newInHeat,
            lastHeatStartDate = newDate,
            cycleIntervalMonths = newMonths
        )
        heatData = updatedHeat
        onUpdateRecord(healthRecord.copy(heatCycle = updatedHeat))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // EN-TÊTE DU SUIVI DU CYCLE
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isInHeatNow) Color(0xFFFFEBEE) else DogCoralPrimary.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, if (isInHeatNow) Color(0xFFC62828) else DogCoralPrimary.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = if (isInHeatNow) Color(0xFFC62828) else DogCoralPrimary,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("♀️", fontSize = 18.sp, color = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Cycle des Chaleurs • ${dog.name}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isSpayed) "Chienne stérilisée" else "Calendrier prévisionnel semestriel",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (isOwner) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Stérilisée", fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Switch(
                                checked = isSpayed,
                                onCheckedChange = {
                                    isSpayed = it
                                    saveUpdates(it, if (it) false else isInHeatNow, lastHeatStartDate, cycleIntervalMonths)
                                },
                                modifier = Modifier.testTag("switch_spayed")
                            )
                        }
                    }
                }

                // Si chienne stérilisée
                if (isSpayed) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFE8F5E9),
                        border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("🌸", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Chienne stérilisée", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF2E7D32))
                                Text(
                                    text = "Votre chienne n'a aucun cycle de chaleurs. Aucun risque de saillie accidentelle ni d'attraction involontaire de mâles en balade.",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    // Statut actif des chaleurs
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isInHeatNow) Color(0xFFFFCDD2) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, if (isInHeatNow) Color(0xFFC62828) else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isInHeatNow) "🔴 En période de chaleurs actuellement" else "🟢 Période calme (hors chaleurs)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isInHeatNow) Color(0xFFC62828) else Color(0xFF2E7D32)
                                )
                                Text(
                                    text = if (isInHeatNow) "Durée moyenne ~3 semaines (21 jours). Vigilance accrue !"
                                    else "Dernières chaleurs : $lastHeatStartDate • Intervalle : tous les $cycleIntervalMonths mois",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (isOwner) {
                                Switch(
                                    checked = isInHeatNow,
                                    onCheckedChange = {
                                        isInHeatNow = it
                                        saveUpdates(isSpayed, it, lastHeatStartDate, cycleIntervalMonths)
                                    },
                                    modifier = Modifier.testTag("switch_in_heat_now")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Si non stérilisée, affichage complet du calendrier & alertes
        if (!isSpayed) {
            // ALERTE BALADES COLLECTIVES & CANIPARCS
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = if (isInHeatNow) Color(0xFFFFEBEE) else Color(0xFFFFF3E0)),
                border = BorderStroke(1.dp, if (isInHeatNow) Color(0xFFEF5350) else Color(0xFFFFB74D))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isInHeatNow) "🚨" else "ℹ️", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isInHeatNow) "Alerte Sécurité Balades Collectives (ACTIF)" else "Recommandations balades collectives",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isInHeatNow) Color(0xFFC62828) else Color(0xFFE65100)
                        )
                    }

                    Text(
                        text = if (isInHeatNow)
                            "Pendant toute la durée des chaleurs, les balades de groupe et les caniparcs (Thabor, Gayeulles) sont formellement déconseillés. Les phéromones féminines rendent les mâles entiers particulièrement excités et peuvent provoquer de violentes bagarres de meute."
                        else
                            "Les chaleurs surviennent généralement tous les 6 mois (au printemps et à l'automne). Pensez à tenir votre chienne en laisse courte dès l'apparition des premiers saignements.",
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // CALENDRIER PRÉVISIONNEL & PHASES
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.EventNote, contentDescription = null, tint = DogCoralPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Les 3 phases d'un cycle de chaleurs", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        if (isOwner) {
                            TextButton(
                                onClick = { isEditingDates = !isEditingDates },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(if (isEditingDates) "Fermer" else "Modifier date ✏️", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (isEditingDates) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = lastHeatStartDate,
                                onValueChange = {
                                    lastHeatStartDate = it
                                    saveUpdates(isSpayed, isInHeatNow, it, cycleIntervalMonths)
                                },
                                label = { Text("Date de début des dernières chaleurs") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Phase 1 : Proestrus
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("1️⃣ Proestrus (Jours 1 à 9)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = DogCoralPrimary)
                            }
                            Text(
                                text = "Pertes sanguines visibles, gonflement de la vulve. La chienne attire déjà les mâles de loin mais grogne et refuse catégoriquement l'accouplement.",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Phase 2 : Œstrus
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFFEBEE),
                        border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("2️⃣ Œstrus • Pic de fertilité (Jours 9 à 14)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFFC62828))
                            }
                            Text(
                                text = "Les pertes s'éclaircissent (rosées). Période d'ovulation maximale : la chienne dévie la queue sur le côté et accepte le mâle. Risque de gestation maximal en cas de contact.",
                                fontSize = 10.sp,
                                color = Color(0xFFB71C1C)
                            )
                        }
                    }

                    // Phase 3 : Metœstrus
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("3️⃣ Metœstrus (Jours 15 à 21)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = DogTealSecondary)
                            }
                            Text(
                                text = "Fin progressive des chaleurs. La chienne refuse à nouveau le mâle. Retour progressif à la normale sous imprégnation de progestérone.",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
