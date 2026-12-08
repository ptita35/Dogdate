package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Star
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
import com.example.data.DogDatingData
import com.example.model.DogFriendlyIndoorSpot
import com.example.model.WalkRoute
import com.example.model.WalkRouteReview
import com.example.ui.theme.*

@Composable
fun ParkPassportDialog(
    parkStamps: Map<String, Int>,
    onDismiss: () -> Unit
) {
    val badges = DogDatingData.PARK_BADGES
    val unlockedCount = badges.count { badge ->
        (parkStamps[badge.targetParkKey] ?: 0) >= badge.requiredCount
    }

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
                    Column {
                        Text("🛂 Passeport des Parcs", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            text = "$unlockedCount / ${badges.size} badges débloqués en France",
                            fontSize = 12.sp,
                            color = DogTealDark,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                badges.forEach { badge ->
                    val current = parkStamps[badge.targetParkKey] ?: 0
                    val unlocked = current >= badge.requiredCount
                    val progress = (current.toFloat() / badge.requiredCount.toFloat()).coerceIn(0f, 1f)

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (unlocked) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(
                            1.dp,
                            if (unlocked) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(badge.emoji, fontSize = 22.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = badge.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = if (unlocked) Color(0xFF1B5E20) else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = badge.description,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = if (unlocked) "Débloqué ✅" else "$current/${badge.requiredCount}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (unlocked) Color(0xFF2E7D32) else DogCoralPrimary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                color = if (unlocked) Color(0xFF2E7D32) else DogCoralPrimary,
                                modifier = Modifier.fillMaxWidth().height(6.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    modifier = Modifier.fillMaxWidth().testTag("close_park_passport_button")
                ) {
                    Text("Fermer le Passeport", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RouteReviewDialog(
    route: WalkRoute,
    existingReviews: List<WalkRouteReview>,
    onSubmitReview: (rating: Int, mudLevel: String, comment: String) -> Unit,
    onDismiss: () -> Unit
) {
    var stars by remember { mutableIntStateOf(5) }
    var mudLevel by remember { mutableStateOf("Sec") }
    var comment by remember { mutableStateOf("") }
    val mudOptions = listOf("Sec", "Humide après pluie", "Boueux")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🥾 Avis sur ${route.name}", fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                Text("Note de la boucle :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { s ->
                        IconButton(onClick = { stars = s }) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "$s étoiles",
                                tint = if (s <= stars) MatchGold else MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                    }
                }

                Text("État du chemin (boue) :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    mudOptions.forEach { option ->
                        FilterChip(
                            selected = mudLevel == option,
                            onClick = { mudLevel = option },
                            label = { Text(option, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Info pratique (eau, ombre, chiens croisés...)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("route_review_comment_input")
                )

                Button(
                    onClick = {
                        onSubmitReview(stars, mudLevel, comment)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("submit_route_review_button")
                ) {
                    Text("Publier mon retour ⭐", fontWeight = FontWeight.Bold)
                }

                if (existingReviews.isNotEmpty()) {
                    HorizontalDivider()
                    Text("Derniers avis communauté :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    existingReviews.take(3).forEach { r ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "${r.authorName} • ${"⭐".repeat(r.rating)} • Sol : ${r.mudLevel}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (r.comment.isNotBlank()) {
                                    Text(r.comment, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RainyIndoorSpotsCard(
    spots: List<DogFriendlyIndoorSpot> = emptyList(),
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
        border = BorderStroke(1.dp, Color(0xFF1976D2).copy(alpha = 0.3f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.LocalCafe, contentDescription = null, tint = Color(0xFF1565C0))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "☔ Pluie ou forte chaleur ? Lieux couverts dog-friendly",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF0D47A1)
                        )
                        Text(
                            text = if (spots.isEmpty()) "Aucun lieu couvert référencé" else "${spots.size} adresses abritées référencées",
                            fontSize = 11.sp,
                            color = Color(0xFF1565C0)
                        )
                    }
                }
                TextButton(onClick = { expanded = !expanded }) {
                    Text(if (expanded) "Masquer" else "Voir", fontWeight = FontWeight.Bold)
                }
            }

            if (expanded) {
                if (spots.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Aucun lieu couvert référencé pour le moment.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    spots.forEach { spot ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("${spot.name} • ${spot.category}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("📍 ${spot.address} (${spot.sector})", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("🐾 ${spot.perks}", fontSize = 11.sp, color = DogTealDark)
                            }
                        }
                    }
                }
            }
        }
    }
}
