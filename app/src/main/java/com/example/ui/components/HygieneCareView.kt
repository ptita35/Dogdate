package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DogHealthRecord
import com.example.model.DogProfile
import com.example.model.HygieneCareItem
import com.example.model.HygieneCareType
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealSecondary
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HygieneCareView(
    dog: DogProfile,
    healthRecord: DogHealthRecord,
    isOwner: Boolean = true,
    onUpdateRecord: (DogHealthRecord) -> Unit = {}
) {
    var items by remember { mutableStateOf(healthRecord.hygieneItems) }
    var expandedItemId by remember { mutableStateOf<String?>(null) }

    fun markItemDone(item: HygieneCareItem) {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
        val todayStr = sdf.format(Date())

        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, item.type.defaultIntervalDays)
        val nextDueStr = sdf.format(cal.time)

        val updatedList = items.map { current ->
            if (current.id == item.id) {
                current.copy(
                    lastDoneDate = todayStr,
                    nextDueDate = nextDueStr,
                    isCompleted = true
                )
            } else current
        }
        items = updatedList
        onUpdateRecord(healthRecord.copy(hygieneItems = updatedList))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // EN-TÊTE HYGIÈNE & BIEN-ÊTRE
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DogTealSecondary.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = DogTealSecondary,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("🦷", fontSize = 20.sp)
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hygiène Préventive & Bien-être",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Dents, griffes, oreilles et glandes anales • ${dog.name}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // CARTE D'INFO RACES SPÉCIFIQUES (ex: oreilles tombantes)
        val isFlappyEars = remember(dog.breed) {
            dog.breed.displayName.contains("Cocker", ignoreCase = true) ||
                    dog.breed.displayName.contains("Cavalier", ignoreCase = true) ||
                    dog.breed.displayName.contains("Golden", ignoreCase = true) ||
                    dog.breed.displayName.contains("Beagle", ignoreCase = true) ||
                    dog.breed.displayName.contains("Labrador", ignoreCase = true)
        }

        if (isFlappyEars) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFFF3E0),
                border = BorderStroke(1.dp, Color(0xFFFFB74D)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("💡", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Oreilles tombantes détectées (${dog.breed.displayName})", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFFE65100))
                        Text(
                            text = "Le conduit auditif respire mal sous le pavillon tombant. Un nettoyage régulier prévient les otites bactériennes et levures.",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // LES 4 SOINS D'HYGIÈNE
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEach { item ->
                val isExpanded = expandedItemId == item.id

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isExpanded) 1.5.dp else 1.dp,
                        color = if (isExpanded) DogTealSecondary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Text(item.type.emoji, fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = item.type.label,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "Fréquence : ${item.type.shortFrequencyDesc}",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (isOwner) {
                                Button(
                                    onClick = { markItemDone(item) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.heightIn(min = 38.dp).testTag("btn_done_${item.type.name.lowercase()}")
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Fait ✅", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Dates de suivi
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Dernière fois : ${item.lastDoneDate}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Prochaine : ${item.nextDueDate}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DogTealSecondary)
                        }

                        // Bouton déroulant Conseil Véto
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedItemId = if (isExpanded) null else item.id }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Conseil vétérinaire & signes d'alerte",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = DogCoralPrimary
                            )
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = DogCoralPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = DogCoralPrimary.copy(alpha = 0.06f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text("🩺 Gestes recommandés :", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DogCoralPrimary)
                                        Text(item.type.veterinaryAdvice, fontSize = 10.sp, lineHeight = 13.sp)
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFFFEBEE),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text("⚠️ Signal d'alerte :", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                                        Text(item.type.warningSign, fontSize = 10.sp, lineHeight = 13.sp, color = Color(0xFFB71C1C))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
