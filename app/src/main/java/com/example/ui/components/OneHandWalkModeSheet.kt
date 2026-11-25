package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.LastWalkTracker
import com.example.ui.theme.*

@Composable
fun LastWalkTimerCard(
    tracker: LastWalkTracker,
    onRecordWalkNow: () -> Unit,
    onOpenOneHandMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val now = System.currentTimeMillis()
    val elapsedMillis = (now - tracker.lastWalkAtMillis).coerceAtLeast(0L)
    val totalMinutes = (elapsedMillis / 60000L).toInt()
    val hours = totalMinutes / 60
    val mins = totalMinutes % 60
    val elapsedLabel = when {
        totalMinutes < 5 -> "À l'instant ✨"
        hours == 0 -> "Il y a $mins min"
        else -> "Il y a ${hours}h${mins.toString().padStart(2, '0')}"
    }
    val needsWalkSoon = hours >= 5

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (needsWalkSoon) Color(0xFFFFF3E0) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (needsWalkSoon) DogAmberTertiary else MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth().testTag("last_walk_timer_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Minuteur dernière sortie",
                        tint = if (needsWalkSoon) DogAmberDark else DogTealSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Dernière sortie", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = elapsedLabel,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (needsWalkSoon) DogAmberDark else MaterialTheme.colorScheme.onSurface
                        )
                        Text("📍 ${tracker.lastSpotName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Button(
                    onClick = onRecordWalkNow,
                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("record_walk_now_button")
                ) {
                    Text("Sortie faite ✓", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = onOpenOneHandMode,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_one_hand_mode_button")
            ) {
                Icon(Icons.Default.PanTool, contentDescription = null, modifier = Modifier.size(18.dp), tint = DogCoralPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Mode « Laisse en main » (gros boutons)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DogCoralPrimary)
            }
        }
    }
}

@Composable
fun OneHandWalkModeDialog(
    favoriteSpot: String,
    hasActiveSafetyWalk: Boolean,
    onQuickCheckIn: () -> Unit,
    onQuickDangerAlert: () -> Unit,
    onRecordWalkDone: () -> Unit,
    onConfirmSafeReturn: () -> Unit,
    onQuickVoiceStatus: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("🦮 Mode « Laisse en main »", fontWeight = FontWeight.Black, fontSize = 20.sp)
                        Text(
                            text = "Gros boutons accessibles au pouce sans quitter votre chien des yeux",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Quitter le mode une main")
                    }
                }

                Spacer(modifier = Modifier.weight(0.2f))

                Button(
                    onClick = {
                        onQuickCheckIn()
                        Toast.makeText(context, "Check-in activé à $favoriteSpot 📍", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().height(74.dp).testTag("one_hand_checkin_button")
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("CHECK-IN PARC RAPIDE", fontSize = 16.sp, fontWeight = FontWeight.Black)
                }

                Button(
                    onClick = {
                        onQuickVoiceStatus("🎙️ En balade actuellement vers $favoriteSpot — disponible pour se croiser !")
                        Toast.makeText(context, "Statut vocal / Balade Éclair envoyé 🎙️", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogAmberTertiary),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().height(74.dp).testTag("one_hand_voice_status_button")
                ) {
                    Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("STATUT VOCAL / DISPO 1H", fontSize = 16.sp, fontWeight = FontWeight.Black)
                }

                Button(
                    onClick = {
                        onDismiss()
                        onQuickDangerAlert()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PassRed),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().height(74.dp).testTag("one_hand_danger_button")
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("SIGNALER UN DANGER ⚠️", fontSize = 16.sp, fontWeight = FontWeight.Black)
                }

                Button(
                    onClick = {
                        onRecordWalkDone()
                        if (hasActiveSafetyWalk) onConfirmSafeReturn()
                        Toast.makeText(context, "Sortie enregistrée & retour confirmé ✅", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().height(74.dp).testTag("one_hand_walk_done_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("BALADE TERMINÉE / BIEN RENTRÉ", fontSize = 15.sp, fontWeight = FontWeight.Black)
                }

                Spacer(modifier = Modifier.weight(0.5f))
            }
        }
    }
}
