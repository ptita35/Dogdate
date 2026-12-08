package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PetSittingServiceType
import com.example.ui.theme.DogTealContainer
import com.example.ui.theme.DogTealDark

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProOnboardingFieldsSection(
    businessName: String,
    onBusinessNameChange: (String) -> Unit,
    siretNumber: String,
    onSiretNumberChange: (String) -> Unit,
    hasAcaced: Boolean,
    onHasAcacedChange: (Boolean) -> Unit,
    acacedNumber: String,
    onAcacedNumberChange: (String) -> Unit,
    hasRcPro: Boolean,
    onHasRcProChange: (Boolean) -> Unit,
    hasVehicle: Boolean,
    onHasVehicleChange: (Boolean) -> Unit,
    experienceYears: String,
    onExperienceYearsChange: (String) -> Unit,
    selectedServices: Set<PetSittingServiceType>,
    onToggleService: (PetSittingServiceType) -> Unit,
    acceptedSizes: Set<String>,
    onToggleSize: (String) -> Unit,
    interventionSectors: String,
    onInterventionSectorsChange: (String) -> Unit,
    rateSummary: String,
    onRateSummaryChange: (String) -> Unit,
    proDescription: String,
    onProDescriptionChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val proTeal = Color(0xFF0F766E)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = proTeal.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, proTeal.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("pro_onboarding_fields_section")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("💼", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Fiche Professionnelle Pet-Sitter",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = proTeal
                    )
                    Text(
                        text = "Pas de swipe rencontre en compte Pro : vous accédez directement à votre Carnet de RDV, vos offres et vos suivis clients.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 14.sp
                    )
                }
            }

            OutlinedTextField(
                value = businessName,
                onValueChange = onBusinessNameChange,
                label = { Text("Nom commercial / Enseigne *") },
                placeholder = { Text("Ex: Les Balades de Lucas • Pet-Sitter") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_pro_business_input")
            )

            OutlinedTextField(
                value = siretNumber,
                onValueChange = onSiretNumberChange,
                label = { Text("N° SIRET ou Statut pro") },
                placeholder = { Text("Ex: 892 345 678 00014 ou Auto-entrepreneur") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_pro_siret_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = experienceYears,
                    onValueChange = { experienceYearsInput ->
                        onExperienceYearsChange(experienceYearsInput)
                    },
                    label = { Text("Expérience") },
                    placeholder = { Text("Ex: 4 ans") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("account_pro_experience_input")
                )
                OutlinedTextField(
                    value = rateSummary,
                    onValueChange = onRateSummaryChange,
                    label = { Text("Tarif indicatif") },
                    placeholder = { Text("Ex: 15€/30m • 28€/j") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("account_pro_rate_input")
                )
            }

            // Certifications & Assurances
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🎓 Certificat ACACED / Diplôme animalier", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Obligatoire en France pour la garde rémunérée", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = hasAcaced,
                            onCheckedChange = onHasAcacedChange,
                            modifier = Modifier.testTag("account_pro_acaced_switch")
                        )
                    }

                    if (hasAcaced) {
                        OutlinedTextField(
                            value = acacedNumber,
                            onValueChange = onAcacedNumberChange,
                            label = { Text("N° ACACED ou intitulé du diplôme") },
                            placeholder = { Text("Ex: ACACED Chien n° 2024-35-0812") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_pro_acaced_number_input")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🛡️ Assurance RC Pro Pet-Sitting", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Responsabilité civile professionnelle active", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = hasRcPro,
                            onCheckedChange = onHasRcProChange,
                            modifier = Modifier.testTag("account_pro_rcpro_switch")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🚗 Véhicule équipé transport canin", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Pour déplacements, parcs ou urgences vétérinaires", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = hasVehicle,
                            onCheckedChange = onHasVehicleChange,
                            modifier = Modifier.testTag("account_pro_vehicle_switch")
                        )
                    }
                }
            }

            // Services proposés
            Text("Prestations proposées :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PetSittingServiceType.entries.forEach { svc ->
                    val isSelected = svc in selectedServices
                    FilterChip(
                        selected = isSelected,
                        onClick = { onToggleService(svc) },
                        label = { Text("${svc.emoji} ${svc.label}", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DogTealContainer,
                            selectedLabelColor = DogTealDark
                        )
                    )
                }
            }

            // Gabarits acceptés
            Text("Gabarits de chiens acceptés :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Petit", "Moyen", "Grand").forEach { sz ->
                    val selected = sz in acceptedSizes
                    FilterChip(
                        selected = selected,
                        onClick = { onToggleSize(sz) },
                        label = { Text("🐾 $sz", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(
                value = interventionSectors,
                onValueChange = onInterventionSectorsChange,
                label = { Text("Villes / Secteurs d'intervention") },
                placeholder = { Text("Ex: Paris 12e, Lyon 6e, Bordeaux Centre, Nantes...") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_pro_sectors_input")
            )

            OutlinedTextField(
                value = proDescription,
                onValueChange = onProDescriptionChange,
                label = { Text("Présentation professionnelle & méthode") },
                placeholder = { Text("Ex: Éducateur & pet-sitter bienveillant, photos et suivi en direct après chaque visite, premier RDV de rencontre offert.") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_pro_description_input")
            )
        }
    }
}
