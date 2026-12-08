package com.example.ui.components

import android.widget.Toast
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
import com.example.model.PetSittingServiceType
import com.example.ui.theme.DogTealSecondary

@Composable
fun CreatePetSittingOfferDialog(
    defaultBusinessName: String,
    defaultSector: String,
    initialServiceType: PetSittingServiceType = PetSittingServiceType.GARDE_DOMICILE,
    onDismiss: () -> Unit,
    onPublish: (
        serviceType: PetSittingServiceType,
        title: String,
        businessName: String,
        sector: String,
        priceDisplay: String,
        availabilityDisplay: String,
        acceptedDogSizes: List<String>,
        description: String,
        priceWalk30Min: String,
        priceHomeVisit: String,
        priceHomeSitting: String,
        availableTimeSlots: List<String>
    ) -> Unit
) {
    val context = LocalContext.current
    var serviceType by remember(initialServiceType) { mutableStateOf(initialServiceType) }
    var businessName by remember { mutableStateOf(defaultBusinessName) }
    var title by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf(defaultSector.ifBlank { "France" }) }
    var priceDisplay by remember(initialServiceType) {
        mutableStateOf(if (initialServiceType == PetSittingServiceType.GARDE_SOIREE) "25 € / soirée" else "22 € / jour")
    }
    var priceWalk30Min by remember { mutableStateOf("12 €") }
    var priceHomeVisit by remember { mutableStateOf("15 €") }
    var priceHomeSitting by remember { mutableStateOf("28 €") }
    var availabilityDisplay by remember(initialServiceType) {
        mutableStateOf(if (initialServiceType == PetSittingServiceType.GARDE_SOIREE) "Soirées, week-ends & imprévus" else "Semaine & Week-end")
    }
    var selectedTimeSlots by remember(initialServiceType) {
        mutableStateOf(
            if (initialServiceType == PetSittingServiceType.GARDE_SOIREE) {
                setOf("Soirée (18h-22h)", "Soirée tardive (20h-01h)", "Imprévu / Sortie resto")
            } else {
                setOf("Matin (8h-12h)", "Après-midi (14h-18h)", "Week-end")
            }
        )
    }
    var selectedSizes by remember { mutableStateOf(setOf("Petit", "Moyen", "Grand")) }
    var description by remember { mutableStateOf("") }
    val slotOptions = listOf(
        "Matin (8h-12h)",
        "Midi (12h-14h)",
        "Après-midi (14h-18h)",
        "Soirée (18h-22h)",
        "Soirée tardive (20h-01h)",
        "Nuit / Retour tardif",
        "Imprévu / Sortie resto",
        "Week-end"
    )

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

    val dogSizes = listOf("Petit", "Moyen", "Grand")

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
                .testTag("create_petsitting_offer_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "💼 Proposer un service Pet-Sitting",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Réservé aux Comptes Pro • Visible par tous les maîtres",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Type de prestation :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PetSittingServiceType.entries) { type ->
                            FilterChip(
                                selected = serviceType == type,
                                onClick = { serviceType = type },
                                label = { Text("${type.emoji} ${type.label}", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(type.colorHex).copy(alpha = 0.18f),
                                    selectedLabelColor = Color(type.colorHex)
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = businessName,
                        onValueChange = { businessName = it },
                        label = { Text("Nom pro / Enseigne (optionnel)") },
                        placeholder = { Text("Ex: Les Pattes Heureuses • Lucas Pro") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("petsit_business_input")
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Titre de votre proposition *") },
                        placeholder = { Text("Ex: Garde familiale avec jardin clos près du parc") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("petsit_title_input")
                    )

                    Text("Ville / Secteur d'intervention :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = sector,
                        onValueChange = { sector = it },
                        label = { Text("Ville et/ou quartier *") },
                        placeholder = { Text("Ex: Lyon 6e, Paris 12e, Bordeaux...") },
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = priceDisplay,
                            onValueChange = { priceDisplay = it },
                            label = { Text("Tarif principal *") },
                            placeholder = { Text("22 € / jour") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("petsit_price_input")
                        )
                        OutlinedTextField(
                            value = availabilityDisplay,
                            onValueChange = { availabilityDisplay = it },
                            label = { Text("Disponibilités *") },
                            placeholder = { Text("7j/7, Vacances...") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("petsit_availability_input")
                        )
                    }

                    Text("Tarifs détaillés affichés :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = priceWalk30Min,
                            onValueChange = { priceWalk30Min = it },
                            label = { Text("Balade 30m") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = priceHomeVisit,
                            onValueChange = { priceHomeVisit = it },
                            label = { Text("Visite") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = priceHomeSitting,
                            onValueChange = { priceHomeSitting = it },
                            label = { Text("Garde dom.") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("Créneaux libres habituels :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(slotOptions) { slot ->
                            val isSel = slot in selectedTimeSlots
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    selectedTimeSlots = if (isSel) selectedTimeSlots - slot else selectedTimeSlots + slot
                                },
                                label = { Text(slot, fontSize = 11.sp) }
                            )
                        }
                    }

                    Text("Gabarits acceptés :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        dogSizes.forEach { size ->
                            val selected = size in selectedSizes
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedSizes = if (selected && selectedSizes.size > 1) {
                                        selectedSizes - size
                                    } else {
                                        selectedSizes + size
                                    }
                                },
                                label = { Text(size, fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Présentation, expérience & conditions *") },
                        placeholder = {
                            Text("Ex: Titulaire de l'ACACED, promenades quotidiennes de 1h30, photos envoyées chaque jour aux maîtres...")
                        },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("petsit_description_input")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                            if (title.isBlank() || description.isBlank()) {
                                Toast.makeText(
                                    context,
                                    "Veuillez renseigner un titre et une description",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@Button
                            }
                            onPublish(
                                serviceType,
                                title.trim(),
                                businessName.trim(),
                                sector,
                                priceDisplay.trim().ifBlank { "Sur devis" },
                                availabilityDisplay.trim().ifBlank { "À convenir" },
                                selectedSizes.toList(),
                                description.trim(),
                                priceWalk30Min.trim(),
                                priceHomeVisit.trim(),
                                priceHomeSitting.trim(),
                                selectedTimeSlots.toList()
                            )
                            Toast.makeText(context, "Offre de Pet-Sitting publiée 💼🐾", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("publish_petsit_offer_button")
                    ) {
                        Text("Publier l'offre", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
