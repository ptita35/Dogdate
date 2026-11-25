package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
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
import com.example.ui.theme.DogCoralDark
import com.example.ui.theme.DogCoralPrimary
import com.example.utils.SocialMediaHelper

/**
 * Modal d'édition rapide des réseaux sociaux du maître et du toutou
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditSocialNetworksDialog(
    initialInstagram: String,
    initialTiktok: String,
    initialFacebook: String,
    initialPetInstagram: String,
    onSave: (instagram: String, tiktok: String, facebook: String, petInstagram: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var instagram by remember { mutableStateOf(initialInstagram) }
    var tiktok by remember { mutableStateOf(initialTiktok) }
    var facebook by remember { mutableStateOf(initialFacebook) }
    var petInstagram by remember { mutableStateOf(initialPetInstagram) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 24.dp)
                .testTag("edit_social_networks_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🌐", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Réseaux Sociaux",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = DogCoralDark
                        )
                        Text(
                            text = "Visibles sur votre carte publique par les maîtres rennais",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // 1. Instagram Maître
                OutlinedTextField(
                    value = instagram,
                    onValueChange = { instagram = it.trim() },
                    label = { Text("Instagram Maître(sse)") },
                    placeholder = { Text("ex. @camille_rennes") },
                    leadingIcon = { Text("📷", fontSize = 16.sp, modifier = Modifier.padding(start = 12.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_edit_instagram")
                )

                // 2. Instagram Toutou
                OutlinedTextField(
                    value = petInstagram,
                    onValueChange = { petInstagram = it.trim() },
                    label = { Text("Instagram du Toutou (Petfluencer)") },
                    placeholder = { Text("ex. @maya_golden_rennes") },
                    leadingIcon = { Text("🐶", fontSize = 16.sp, modifier = Modifier.padding(start = 12.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_edit_pet_instagram")
                )

                // 3. TikTok
                OutlinedTextField(
                    value = tiktok,
                    onValueChange = { tiktok = it.trim() },
                    label = { Text("TikTok (Vidéos canines)") },
                    placeholder = { Text("ex. @toutou_breizh") },
                    leadingIcon = { Text("🎵", fontSize = 16.sp, modifier = Modifier.padding(start = 12.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_edit_tiktok")
                )

                // 4. Facebook
                OutlinedTextField(
                    value = facebook,
                    onValueChange = { facebook = it.trim() },
                    label = { Text("Facebook / Profil") },
                    placeholder = { Text("ex. facebook.com/mon.profil") },
                    leadingIcon = { Text("👥", fontSize = 16.sp, modifier = Modifier.padding(start = 12.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_edit_facebook")
                )

                // Aperçu des badges
                if (instagram.isNotBlank() || petInstagram.isNotBlank() || tiktok.isNotBlank() || facebook.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Aperçu de vos badges publics (Testez en cliquant) :",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (instagram.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFFCE4EC),
                                        border = BorderStroke(1.dp, Color(0xFFE91E63)),
                                        modifier = Modifier.clickable {
                                            SocialMediaHelper.openInstagram(context, instagram)
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("📷", fontSize = 12.sp)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = SocialMediaHelper.formatHandle(instagram),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFC2185B)
                                            )
                                        }
                                    }
                                }

                                if (petInstagram.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFFFF3E0),
                                        border = BorderStroke(1.dp, Color(0xFFFF9800)),
                                        modifier = Modifier.clickable {
                                            SocialMediaHelper.openInstagram(context, petInstagram)
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("🐶", fontSize = 12.sp)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = SocialMediaHelper.formatHandle(petInstagram),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFE65100)
                                            )
                                        }
                                    }
                                }

                                if (tiktok.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFE0F7FA),
                                        border = BorderStroke(1.dp, Color(0xFF00ACC1)),
                                        modifier = Modifier.clickable {
                                            SocialMediaHelper.openTikTok(context, tiktok)
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("🎵", fontSize = 12.sp)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = SocialMediaHelper.formatHandle(tiktok),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF00838F)
                                            )
                                        }
                                    }
                                }

                                if (facebook.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFE8EAF6),
                                        border = BorderStroke(1.dp, Color(0xFF3F51B5)),
                                        modifier = Modifier.clickable {
                                            SocialMediaHelper.openFacebook(context, facebook)
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("👥", fontSize = 12.sp)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Facebook",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF283593)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                            onSave(instagram, tiktok, facebook, petInstagram)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_social_networks_button")
                    ) {
                        Text("Enregistrer 💾", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
