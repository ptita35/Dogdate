package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.data.ExtendedDogDateData
import com.example.model.DogHelpType
import com.example.model.SittingOccasionPreset
import com.example.ui.theme.DogCoralDark
import com.example.ui.theme.DogCoralLight
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealContainer
import com.example.ui.theme.DogTealDark
import com.example.ui.theme.DogTealSecondary

@Composable
fun CreateSittingHelpDialog(
    userDogName: String,
    initialType: DogHelpType = DogHelpType.DEPANNAGE_BALADE,
    onDismiss: () -> Unit,
    onCreate: (helpType: DogHelpType, sector: String, dateDisplay: String, message: String) -> Unit
) {
    val context = LocalContext.current
    var selectedType by remember(initialType) { mutableStateOf(initialType) }
    var sector by remember { mutableStateOf("") }
    var dateDisplay by remember(initialType) {
        mutableStateOf(
            when (initialType) {
                DogHelpType.GARDE_SOIREE -> "Ce soir 19h30 - 00h30"
                DogHelpType.PROPOSITION_AIDE -> "Soirées & week-ends (à convenir)"
                else -> "Demain après-midi"
            }
        )
    }
    var selectedOccasion by remember { mutableStateOf<SittingOccasionPreset?>(null) }
    var message by remember { mutableStateOf("") }

    val franceCities = listOf(
        "Paris",
        "Lyon",
        "Marseille",
        "Toulouse",
        "Bordeaux",
        "Nantes",
        "Lille",
        "Strasbourg",
        "Nice",
        "Montpellier",
        "Rennes"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.88f)
                .testTag("create_sitting_help_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedType == DogHelpType.PROPOSITION_AIDE) {
                                "🤝 Proposer une garde / aide"
                            } else {
                                "🌙 Garde de chien & Entraide"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Soirées, sorties, imprévus ou dépanne-balade entre voisins près de chez vous",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Accès rapide Demander une garde soirée vs Proposer de garder
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedType == DogHelpType.GARDE_SOIREE,
                            onClick = {
                                selectedType = DogHelpType.GARDE_SOIREE
                                if (dateDisplay == "Demain après-midi" || dateDisplay.startsWith("Soirées")) {
                                    dateDisplay = "Ce soir 19h30 - 00h30"
                                }
                            },
                            label = { Text("🌙 Besoin d'une garde", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("sitting_mode_request_evening")
                        )
                        FilterChip(
                            selected = selectedType == DogHelpType.PROPOSITION_AIDE,
                            onClick = {
                                selectedType = DogHelpType.PROPOSITION_AIDE
                                if (dateDisplay == "Demain après-midi") {
                                    dateDisplay = "Disponible ce soir / week-end"
                                }
                            },
                            label = { Text("🤝 Je propose de garder", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("sitting_mode_offer_help")
                        )
                    }

                    // 1. Choix précis du type
                    Text("Catégorie d'annonce :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DogHelpType.entries) { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                label = { Text("${type.emoji} ${type.label}", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(type.colorHex).copy(alpha = 0.18f),
                                    selectedLabelColor = Color(type.colorHex)
                                ),
                                modifier = Modifier.testTag("help_type_chip_${type.name.lowercase()}")
                            )
                        }
                    }

                    // 1bis. Occasions rapides d'absence (soirée, ciné, travail, imprévu...)
                    if (selectedType == DogHelpType.GARDE_SOIREE || selectedType == DogHelpType.PROPOSITION_AIDE) {
                        Text(
                            text = if (selectedType == DogHelpType.PROPOSITION_AIDE) {
                                "Créneaux où vous êtes disponible pour garder :"
                            } else {
                                "Motif d'absence (pré-remplit le créneau) :"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ExtendedDogDateData.EVENING_SITTING_OCCASIONS) { occasion ->
                                val isSel = selectedOccasion?.id == occasion.id
                                FilterChip(
                                    selected = isSel,
                                    onClick = {
                                        selectedOccasion = occasion
                                        dateDisplay = occasion.defaultSchedule
                                    },
                                    label = { Text("${occasion.emoji} ${occasion.label}", fontSize = 11.sp) },
                                    modifier = Modifier.testTag("evening_occasion_chip_${occasion.id}")
                                )
                            }
                        }
                        selectedOccasion?.let { occ ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = DogTealContainer.copy(alpha = 0.45f)
                            ) {
                                Text(
                                    text = "${occ.emoji} Conseil bien-être : ${occ.tip}",
                                    fontSize = 11.sp,
                                    color = DogTealDark,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }

                    // 2. Ville / Secteur
                    Text("Ville / Secteur en France :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = sector,
                        onValueChange = { sector = it },
                        label = { Text("Ville / Quartier *") },
                        placeholder = { Text("Ex: Paris 11e, Lyon, Bordeaux...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(franceCities) { sec ->
                            FilterChip(
                                selected = sector == sec,
                                onClick = { sector = sec },
                                label = { Text(sec, fontSize = 11.sp) }
                            )
                        }
                    }

                    // 3. Date et créneau
                    OutlinedTextField(
                        value = dateDisplay,
                        onValueChange = { dateDisplay = it },
                        label = { Text("Date ou créneau d'absence / disponibilité") },
                        placeholder = { Text("Ex: Ce soir 19h30 - 00h30, Vendredi soirée...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sitting_help_date_input"),
                        singleLine = true
                    )

                    // 4. Message / Précisions
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Votre message aux maîtres & voisins") },
                        placeholder = {
                            Text(
                                when (selectedType) {
                                    DogHelpType.PROPOSITION_AIDE ->
                                        "Ex: Je suis libre en soirée cette semaine et peux garder un chien calme à domicile ou chez vous (câlins, sortie tardive, nouvelles en photo) !"
                                    DogHelpType.GARDE_SOIREE ->
                                        "Ex: Sortie resto ce soir pour $userDogName : cherche une présence bienveillante de 19h30 à 23h30, repas déjà prêt et petite sortie hygiénique à 22h."
                                    else ->
                                        "Ex: Bloqué(e) au travail, besoin d'une balade de 30 min pour $userDogName. Entente parfaite avec les autres chiens."
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sitting_help_message_input"),
                        minLines = 3,
                        maxLines = 5
                    )

                    // 5. Rappel Bien-être animal & sérénité propriétaire
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DogCoralLight.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "💚 Bien-être de l'animal & sérénité",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = DogCoralDark
                            )
                            Text(
                                text = "• Pour l'animal : zéro solitude le soir, repas & sortie tardive préservés, présence rassurante.\n• Pour vous : soirée ou imprévu géré sans culpabilité, avec nouvelles en direct et entraide locale.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Annuler")
                    }

                    Button(
                        onClick = {
                            if (message.isBlank()) {
                                Toast.makeText(context, "Veuillez écrire un court message explicatif", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            onCreate(selectedType, sector, dateDisplay.trim(), message.trim())
                            Toast.makeText(context, "Annonce publiée avec succès ! 🤝", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedType == DogHelpType.PROPOSITION_AIDE) DogTealSecondary else DogCoralPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("publish_sitting_help_button")
                    ) {
                        Text(
                            text = if (selectedType == DogHelpType.PROPOSITION_AIDE) "Proposer ma garde" else "Publier l'annonce",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
