package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.DatingProfile
import com.example.model.FavoriteDelayOption
import com.example.model.FavoriteProfileItem
import com.example.ui.theme.*

import kotlin.math.roundToInt

@Composable
fun AddToFavoritesDialog(
    targetProfile: DatingProfile,
    onDismiss: () -> Unit,
    onConfirmFavorite: (FavoriteProfileItem) -> Unit
) {
    val context = LocalContext.current
    var selectedDays by remember { mutableIntStateOf(2) }
    var secretQuestion by remember {
        mutableStateOf("Bonjour ${targetProfile.human.name} ! ${targetProfile.dog.name} a l'air adorable, ça vous dirait une balade canine ensemble un de ces jours ?")
    }

    val quickQuestions = listOf(
        "Bonjour ! Quel est le spot de balade préféré de ${targetProfile.dog.name} à Rennes ?",
        "Hello ! Votre toutou est-il joueur avec les autres chiens lors des sorties ?",
        "Salut ${targetProfile.human.name} ! Ça vous dirait une balade ensemble aux Prairies Saint-Martin ?"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f)
                .clip(RoundedCornerShape(24.dp))
                .testTag("add_to_favorites_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(DogAmberLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⭐", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Mettre en Favoris Secret",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "avec ${targetProfile.human.name} & ${targetProfile.dog.name}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_favorites_dialog")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Explication bienveillante anti-stress
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DogAmberLight.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🤫", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Envoi mystère et 100% sans anxiété",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = DogAmberDark
                                )
                            }
                            Text(
                                text = "Ce profil vous plaît mais vous appréhendez un refus ? Gardez-le en favoris avec une question secrète.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "🔒 Protection contre le stress :",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = DogTealDark
                                    )
                                    Text(
                                        text = "• Vous ne serez PAS prévenu(e) lors de l'envoi du message.",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "• Vous serez notifié(e) UNIQUEMENT si ${targetProfile.human.name} vous répond !",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DogTealDark
                                    )
                                }
                            }
                        }
                    }

                    // 1. Choix du délai d'envoi entre 2 jours et 1 semaine
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Schedule, contentDescription = null, tint = DogTealSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Délai d'envoi secret :",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        // Résumé du délai sélectionné
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DogTealContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = if (selectedDays == 7) "Délai : 1 semaine (7 jours)" else "Délai : $selectedDays jours",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = DogTealDark
                                    )
                                    Text(
                                        text = "Envoi aléatoire d'ici ${if (selectedDays == 7) "7 jours" else "$selectedDays jours"}",
                                        fontSize = 11.sp,
                                        color = DogTealDark.copy(alpha = 0.8f)
                                    )
                                }
                                Text("🎲", fontSize = 22.sp)
                            }
                        }

                        // Slider entre 2 jours et 7 jours (1 semaine)
                        Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                            Slider(
                                value = selectedDays.toFloat(),
                                onValueChange = { selectedDays = it.roundToInt() },
                                valueRange = 2f..7f,
                                steps = 4,
                                colors = SliderDefaults.colors(
                                    thumbColor = DogTealSecondary,
                                    activeTrackColor = DogTealSecondary,
                                    inactiveTrackColor = DogTealContainer
                                ),
                                modifier = Modifier.testTag("delay_slider")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("2 jours", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("1 semaine", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DogTealSecondary)
                            }
                        }

                        // Boutons rapides de sélection
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                2 to "2 jours",
                                3 to "3j",
                                4 to "4j",
                                5 to "5j",
                                7 to "1 sem"
                            ).forEach { (days, label) ->
                                val isSelected = selectedDays == days
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) DogTealDark else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedDays = days }
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 2. Question / Message d'accroche
                    Column {
                        Text("Votre question secrète :", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = secretQuestion,
                            onValueChange = { secretQuestion = it },
                            label = { Text("Question ou premier mot") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("favorite_question_input"),
                            minLines = 3,
                            maxLines = 5
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Suggestions d'accroches adaptées :", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        quickQuestions.forEach { suggestion ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable { secretQuestion = suggestion }
                            ) {
                                Text(
                                    text = "💬 $suggestion",
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(8.dp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Actions Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Annuler")
                    }

                    Button(
                        onClick = {
                            if (secretQuestion.isBlank()) {
                                Toast.makeText(context, "Veuillez poser une question", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            // Calcule une heure secrète aléatoire entre 2 jours et la fin du délai
                            val now = System.currentTimeMillis()
                            val maxMillis = selectedDays * 24L * 3600L * 1000L
                            val minMillis = 2L * 24L * 3600L * 1000L
                            val randomOffset = if (maxMillis > minMillis) (minMillis..maxMillis).random() else minMillis
                            val scheduledSend = now + randomOffset

                            val favoriteItem = FavoriteProfileItem(
                                id = "fav_${System.currentTimeMillis()}",
                                profile = targetProfile.copy(isFavorited = true),
                                secretQuestion = secretQuestion,
                                delayOption = FavoriteDelayOption.fromDays(selectedDays),
                                selectedDays = selectedDays,
                                scheduledSendTimeMillis = scheduledSend,
                                savedAtMillis = now,
                                isSent = false,
                                hasReplied = false
                            )

                            onConfirmFavorite(favoriteItem)
                            Toast.makeText(
                                context,
                                "Profil en favoris ⭐ Envoi secret programmé sous $selectedDays jours. Vous serez prévenu(e) uniquement si ${targetProfile.human.name} répond !",
                                Toast.LENGTH_LONG
                            ).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DogAmberTertiary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_favorite_button")
                    ) {
                        Text("Enregistrer ⭐", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
