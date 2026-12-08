package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CaninePoisonDatabase
import com.example.model.ToxicSubstanceGuide

@Composable
fun SosPoisonEmergencyView(
    onDismiss: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("TOUS") }
    var expandedSubstanceId by remember { mutableStateOf<String?>(null) }

    val substances = remember(searchQuery, selectedCategory) {
        CaninePoisonDatabase.TOXIC_SUBSTANCES.filter { item ->
            val matchQuery = searchQuery.isBlank() ||
                    item.name.contains(searchQuery, ignoreCase = true) ||
                    item.symptoms.contains(searchQuery, ignoreCase = true) ||
                    item.firstAidReflexes.contains(searchQuery, ignoreCase = true)

            val matchCat = when (selectedCategory) {
                "ALIMENTS" -> item.category.contains("Aliment", ignoreCase = true)
                "EXTERIEUR" -> item.category.contains("Extérieur", ignoreCase = true) || item.category.contains("Végétaux", ignoreCase = true)
                "CHIMIE" -> item.category.contains("Produit", ignoreCase = true) || item.category.contains("Chimie", ignoreCase = true)
                else -> true
            }
            matchQuery && matchCat
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // BANDEAU D'URGENCE VITAL DIRECT AVEC LE CAPAE-OUEST
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFFFEBEE),
            border = BorderStroke(2.dp, Color(0xFFC62828)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFC62828),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🚨", fontSize = 18.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CENTRE ANTIPOISON VÉTÉRINAIRE",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = Color(0xFFC62828)
                        )
                        Text(
                            text = "CAPAE-Ouest (Oniris Nantes) • Couverture France 24h/24 & 7j/7",
                            fontSize = 10.sp,
                            color = Color(0xFFB71C1C)
                        )
                    }
                }

                Text(
                    text = "En cas d'ingestion suspecte, gardez votre calme. Notez le nom du produit, l'heure approximative et le poids de votre chien.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 14.sp
                )

                // BOUTON APPEL 1-CLIC CAPAE-OUEST
                Button(
                    onClick = {
                        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:${CaninePoisonDatabase.CAPAE_OUEST_PHONE.replace(" ", "")}")
                        }
                        context.startActivity(dialIntent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_call_poison_center")
                ) {
                    Icon(Icons.Default.PhoneInTalk, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "APPELER LE CAPAE-OUEST : 02 40 68 77 40",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Numéro secondaire de secours
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ligne de secours CNITV (Lyon) :", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(
                        onClick = {
                            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:${CaninePoisonDatabase.CNITV_LYON_PHONE.replace(" ", "")}")
                            }
                            context.startActivity(dialIntent)
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("📞 04 78 87 10 40", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                    }
                }
            }
        }

        // 3 RÈGLES D'OR DE PREMIERS SECOURS
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
            border = BorderStroke(1.dp, Color(0xFFFFB74D))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("⚠️ Les 3 réflexes vitaux absolus :", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFFE65100))
                Text("1. ⛔ NE FAITES PAS VOMIR sans ordre du vétérinaire (brûlures caustiques graves).", fontSize = 10.sp, color = Color(0xFFBF360C))
                Text("2. 🥛 NE DONNEZ PAS DE LAIT : c'est un mythe dangereux qui accélère l'absorption des toxines.", fontSize = 10.sp, color = Color(0xFFBF360C))
                Text("3. 📦 APPORTEZ L'EMBALLAGE ou le reste de l'aliment pour doser l'antidote exact.", fontSize = 10.sp, color = Color(0xFFBF360C))
            }
        }

        // BARRE DE RECHERCHE & FILTRES
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Rechercher un aliment, poison ou végétal...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFFC62828)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Effacer")
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("input_search_poison")
        )

        // Catégories rapides
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "TOUS" to "Tous",
                "ALIMENTS" to "🍫 Aliments",
                "EXTERIEUR" to "🐛 Extérieur",
                "CHIMIE" to "☠️ Chimie"
            ).forEach { (catKey, label) ->
                val isSelected = selectedCategory == catKey
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) Color(0xFFC62828) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedCategory = catKey }
                ) {
                    Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // LISTE DES SUBSTANCES TOXIQUES
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            substances.forEach { item ->
                val isExpanded = expandedSubstanceId == item.id

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isExpanded) 1.5.dp else 1.dp,
                        color = if (isExpanded) Color(item.dangerColorHex) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expandedSubstanceId = if (isExpanded) null else item.id
                        }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Text(item.emoji, fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = item.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(item.dangerColorHex).copy(alpha = 0.12f),
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        Text(
                                            text = item.dangerLevel,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(item.dangerColorHex),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                Column {
                                    Text("⚠️ Seuil toxique & Danger :", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(item.dangerColorHex))
                                    Text(item.toxicDoseOrDanger, fontSize = 11.sp, lineHeight = 14.sp)
                                }

                                Column {
                                    Text("🩺 Symptômes d'alerte :", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(item.symptoms, fontSize = 11.sp, lineHeight = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(item.dangerColorHex).copy(alpha = 0.08f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text("🚑 Réflexe d'urgence immédiat :", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(item.dangerColorHex))
                                        Text(item.firstAidReflexes, fontSize = 11.sp, fontWeight = FontWeight.Medium, lineHeight = 14.sp)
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
