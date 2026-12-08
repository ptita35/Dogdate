package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.DatingProfile
import com.example.model.ProfilePromptAnswer
import com.example.model.WalkTimeSlot
import com.example.ui.theme.*

@Composable
fun FlashWalkQuickBanner(
    isActive: Boolean,
    expiresAtMillis: Long,
    note: String,
    onOpenConfig: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val now = System.currentTimeMillis()
    val remainingMins = if (isActive && expiresAtMillis > now) {
        ((expiresAtMillis - now) / 60000L).toInt().coerceAtLeast(1)
    } else 0

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (remainingMins > 0) Color(0xFFFFF8E1) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
            1.dp,
            if (remainingMins > 0) DogAmberTertiary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenConfig() }
            .testTag("flash_walk_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (remainingMins > 0) DogAmberTertiary else DogCoralLight,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Mode Balade Éclair",
                            tint = if (remainingMins > 0) Color.White else DogCoralPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (remainingMins > 0) {
                            "⚡ Dispo balade maintenant (${remainingMins} min)"
                        } else {
                            "⚡ Mode Balade Éclair (dispo 1h / 2h)"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (remainingMins > 0) DogAmberDark else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (remainingMins > 0 && note.isNotBlank()) {
                            "« $note » • Visible dans un rayon de 2 km"
                        } else {
                            "Signalez aux profils à moins de 2 km que vous sortez !"
                        },
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }
            if (remainingMins > 0) {
                TextButton(
                    onClick = onStop,
                    modifier = Modifier.testTag("stop_flash_walk_button")
                ) {
                    Text("Arrêter", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PassRed)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DogCoralPrimary
                ) {
                    Text(
                        text = "Activer",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FlashWalkToggleDialog(
    currentNote: String,
    onActivate: (durationHours: Int, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedHours by remember { mutableIntStateOf(1) }
    var noteText by remember {
        mutableStateOf(
            currentNote.ifBlank { "Je sors dans mon quartier, qui veut se joindre à nous ?" }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(Icons.Default.Bolt, contentDescription = null, tint = DogAmberTertiary, modifier = Modifier.size(32.dp))
        },
        title = {
            Text("⚡ Dispo pour une balade maintenant", fontWeight = FontWeight.Bold, fontSize = 17.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Votre statut sera mis en avant pendant 1h ou 2h auprès des matchs et profils compatibles à moins de 2 km.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 2).forEach { hrs ->
                        FilterChip(
                            selected = selectedHours == hrs,
                            onClick = { selectedHours = hrs },
                            label = { Text("Pendant ${hrs}h", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("flash_walk_${hrs}h_chip")
                        )
                    }
                }
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Message rapide") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("flash_walk_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onActivate(selectedHours, noteText)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                modifier = Modifier.testTag("confirm_flash_walk_button")
            ) {
                Text("Activer maintenant ⚡", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@Composable
fun PhotoReactionDialog(
    profile: DatingProfile,
    initialTargetLabel: String,
    onSendReaction: (photoLabel: String, emoji: String, comment: String) -> Unit,
    onDismiss: () -> Unit
) {
    val photoTargets = remember(profile) {
        buildList {
            add("Selfie duo")
            if (profile.human.hasPet && profile.dog.name.isNotBlank()) add("Portrait de ${profile.dog.name}")
            add("Photo de ${profile.human.name}")
            if (profile.human.prompts.isNotEmpty()) add("Réponse brise-glace")
        }
    }
    var selectedTarget by remember { mutableStateOf(initialTargetLabel.ifBlank { photoTargets.first() }) }
    var selectedEmoji by remember { mutableStateOf("😍") }
    var comment by remember { mutableStateOf("") }
    val emojis = listOf("😍", "🐾", "😂", "🔥", "💚", "👋")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Réagir au profil de ${profile.human.name}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                Text("Quel élément vous a tapé dans l'œil ?", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                FlowRowCompat(items = photoTargets) { target ->
                    FilterChip(
                        selected = selectedTarget == target,
                        onClick = { selectedTarget = target },
                        label = { Text(target, fontSize = 11.sp) }
                    )
                }

                Text("Choisissez une réaction :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    emojis.forEach { emoji ->
                        Surface(
                            shape = CircleShape,
                            color = if (selectedEmoji == emoji) DogCoralLight else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (selectedEmoji == emoji) BorderStroke(1.5.dp, DogCoralPrimary) else null,
                            modifier = Modifier
                                .size(44.dp)
                                .clickable { selectedEmoji = emoji }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(emoji, fontSize = 20.sp)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Petit mot pour briser la glace (optionnel)") },
                    placeholder = { Text("Ex: Trop craquant sur cette photo !") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("photo_reaction_comment_input")
                )

                Button(
                    onClick = {
                        onSendReaction(selectedTarget, selectedEmoji, comment)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("send_photo_reaction_button")
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Envoyer ma réaction $selectedEmoji", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DiscoveryWalkProposalDialog(
    profile: DatingProfile,
    onConfirm: (note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var message by remember {
        mutableStateOf(
            if (profile.human.hasPet) {
                "Bonjour ${profile.human.name} ! Je n'ai pas de chien mais j'adore les animaux : ça vous dirait une co-balade découverte avec ${profile.dog.name} ?"
            } else {
                "Bonjour ${profile.human.name} ! Partant(e) pour une balade découverte conviviale dans un parc près de chez nous ?"
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("💚 Co-balade « Découverte »", fontWeight = FontWeight.Bold, fontSize = 17.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Permet de faire connaissance naturellement au grand air, même sans posséder d'animal.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Votre invitation") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("discovery_walk_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(message) },
                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                modifier = Modifier.testTag("confirm_discovery_walk_button")
            ) {
                Text("Proposer la co-balade 🐾", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalkTimeSlotsAndPromptsSection(
    walkTimeSlots: List<WalkTimeSlot>,
    prompts: List<ProfilePromptAnswer>,
    userWalkTimeSlots: List<WalkTimeSlot> = emptyList(),
    modifier: Modifier = Modifier
) {
    if (walkTimeSlots.isEmpty() && prompts.isEmpty()) return

    val sharedSlotsCount = remember(walkTimeSlots, userWalkTimeSlots) {
        walkTimeSlots.intersect(userWalkTimeSlots.toSet()).size
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (walkTimeSlots.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = DogTealSecondary, modifier = Modifier.size(16.dp))
                Text(
                    text = if (sharedSlotsCount > 0) {
                        "Créneaux de balade ($sharedSlotsCount en commun ✨)"
                    } else {
                        "Horaires de balade habituels"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                walkTimeSlots.forEach { slot ->
                    val isCommon = slot in userWalkTimeSlots
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCommon) DogTealContainer else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "${slot.emoji} ${slot.shortLabel}",
                            fontSize = 11.sp,
                            fontWeight = if (isCommon) FontWeight.Bold else FontWeight.Medium,
                            color = if (isCommon) DogTealDark else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        prompts.forEach { prompt ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DogCoralLight.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "💬 ${prompt.question}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DogCoralDark
                    )
                    Text(
                        text = prompt.answer,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowCompat(
    items: List<String>,
    itemContent: @Composable (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items.forEach { itemContent(it) }
    }
}
