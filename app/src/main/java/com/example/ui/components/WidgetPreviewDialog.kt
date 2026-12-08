package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.DogProfile
import com.example.model.HealthReminderItem
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealSecondary
import com.example.widget.DogHealthWidgetProvider

@Composable
fun WidgetPreviewDialog(
    dog: DogProfile,
    isVaccinated: Boolean,
    nextReminder: HealthReminderItem?,
    weatherText: String = "🌤️ 19°C • Coussinets OK 🟢",
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val dogName = dog.name.ifBlank { "Mon Toutou" }
    val reminderText = nextReminder?.let { "⏰ Prochain rappel : ${it.title} (${it.dueDate})" }
        ?: "⏰ Vermifuge dans 5 jours"

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .testTag("widget_preview_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Widgets, contentDescription = null, tint = DogCoralPrimary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Widget Écran d'accueil", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Aperçu en direct & Synchronisation", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                Text(
                    text = "Ce widget compact reste affiché sur l'écran d'accueil de votre téléphone pour vérifier d'un coup d'œil la santé de votre chien et la sécurité des balades.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                )

                // APERÇU DU WIDGET RÉEL
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFFFFBF9),
                    border = BorderStroke(1.5.dp, Color(0xFFFFDACF)),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🐾 DogDate • Santé Canin", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFFE64A19))
                            Text("France 📍", fontSize = 10.sp, color = Color(0xFF78909C))
                        }

                        HorizontalDivider(color = Color(0xFFFFE0B2), thickness = 1.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(dogName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF263238))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isVaccinated) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                border = BorderStroke(1.dp, if (isVaccinated) Color(0xFFC8E6C9) else Color(0xFFFFCDD2))
                            ) {
                                Text(
                                    text = if (isVaccinated) "Vaccins à jour 💉" else "Rappel requis ⚠️",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isVaccinated) Color(0xFF2E7D32) else Color(0xFFC62828),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = reminderText,
                            fontSize = 11.sp,
                            color = Color(0xFF37474F)
                        )

                        Text(
                            text = weatherText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00695C)
                        )
                    }
                }

                // Guide d'installation sur Android
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("📲 Comment ajouter ce widget sur Android :", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text("1. Retournez sur votre écran d'accueil Android.", fontSize = 10.sp)
                        Text("2. Appuyez longuement sur un espace vide.", fontSize = 10.sp)
                        Text("3. Touchez 'Widgets' puis cherchez 'DogDate'.", fontSize = 10.sp)
                        Text("4. Glissez-déposez le widget sur votre bureau !", fontSize = 10.sp)
                    }
                }

                // Bouton de synchronisation
                Button(
                    onClick = {
                        DogHealthWidgetProvider.updateWidgetData(
                            context = context,
                            dogName = dogName,
                            isVaccinated = isVaccinated,
                            nextReminder = reminderText,
                            weatherInfo = weatherText
                        )
                        Toast.makeText(context, "Données synchronisées avec le widget Android ! 📲✨", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("btn_sync_widget")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Synchroniser les données du Widget 🔄", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
