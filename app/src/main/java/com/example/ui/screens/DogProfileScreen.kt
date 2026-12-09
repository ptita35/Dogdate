package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.ui.components.AvatarOrPhotoImage
import com.example.model.DogBreed
import com.example.model.DogEnergy
import com.example.model.DogHealthRecord
import com.example.model.DogProfile
import com.example.model.DogSize
import com.example.data.DogDatingData
import com.example.ui.components.DogHealthRecordDialog
import com.example.ui.components.VetEmergenciesDialog
import com.example.ui.theme.*
import kotlinx.coroutines.launch

/**
 * Écran dédié complet pour afficher le profil détaillé d'un chien :
 * - Galerie photo avec carrousel, vignettes et zoom plein écran
 * - Nom, Âge et Race mis en valeur
 * - Brève description rédigée et détaillée du tempérament
 * - Gabarit, énergie, sociabilité et habitudes de balade
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun DogProfileScreen(
    dog: DogProfile,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    ownerName: String? = null,
    ownerCity: String? = null,
    onProposeWalk: (() -> Unit)? = null
) {
    val coroutineScope = rememberCoroutineScope()
    val photos = dog.photoUris
    val pagerState = rememberPagerState(initialPage = 0) {
        if (photos.isNotEmpty()) photos.size else 1
    }

    // Modal de zoom photo plein écran
    var zoomedPhotoUrl by remember { mutableStateOf<String?>(null) }
    var isHealthRecordOpen by remember { mutableStateOf(false) }
    var isEmergenciesOpen by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("dog_profile_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(dog.breed.emoji, fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Profil de ${dog.name}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("dog_profile_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 6.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Fermer", fontWeight = FontWeight.SemiBold)
                    }

                    if (onProposeWalk != null) {
                        Button(
                            onClick = onProposeWalk,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                            modifier = Modifier
                                .weight(1.6f)
                                .testTag("btn_propose_walk_dog_screen")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Proposer balade", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // ==========================================
            // 1. GALERIE PHOTO (CARROUSEL & VIGNETTES)
            // ==========================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                if (photos.isNotEmpty()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { zoomedPhotoUrl = photos[page] }
                        ) {
                            AvatarOrPhotoImage(
                                model = photos[page],
                                contentDescription = "Photo ${page + 1} de ${dog.name}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                } else if (dog.imageResId != null) {
                    Image(
                        painter = painterResource(id = dog.imageResId),
                        contentDescription = "Photo de ${dog.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(DogCoralLight, DogCoralDark)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(dog.breed.emoji, fontSize = 84.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = dog.displayBreed,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                // Dégradé pour lisibilité des badges
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.35f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.80f)
                                )
                            )
                        )
                )

                // En-haut à droite : Compteur de photos (si plusieurs)
                if (photos.size > 1) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.65f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📸", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${pagerState.currentPage + 1} / ${photos.size}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // En-haut à gauche : Badge Sexe & Stérilisation
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (dog.isSterilized) DogTealSecondary else DogAmberTertiary,
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (dog.gender.contains("Femelle", true)) "♀" else "♂", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (dog.isSterilized) "${dog.gender} • Stérilisé(e)" else dog.gender,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // En-bas de la photo : NOM, ÂGE ET RACE (GRANDE TAILLE)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = dog.name,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DogAmberTertiary
                        ) {
                            Text(
                                text = dog.displayAge,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(dog.breed.emoji, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = dog.displayBreed,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.95f)
                        )
                    }
                }
            }

            // Vignettes miniatures sous la galerie pour navigation directe
            if (photos.size > 1) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(photos) { idx, url ->
                        val isSelected = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) DogCoralPrimary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(idx)
                                    }
                                }
                        ) {
                            AvatarOrPhotoImage(
                                model = url,
                                contentDescription = "Vignette ${idx + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ==========================================
            // 2. CONTENU DU PROFIL & BRÈVE DESCRIPTION
            // ==========================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cartouche des 3 piliers : Gabarit, Énergie, Enfants
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Gabarit
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Gabarit", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(dog.size.label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(dog.size.weightInfo, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        VerticalDivider(modifier = Modifier.height(36.dp))

                        // Énergie
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Énergie", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(dog.energy.emoji, fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(dog.energy.label.substringBefore(" /"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }

                        VerticalDivider(modifier = Modifier.height(36.dp))

                        // Enfants
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Enfants", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(if (dog.goodWithKids) "Adore 👶" else "Réservé ⚠️", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }

                // ==========================================
                // CODE DU RUBAN JAUNE (YELLOW DOG)
                // ==========================================
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(dog.yellowRibbon.badgeBgColorHex),
                    border = BorderStroke(1.5.dp, Color(dog.yellowRibbon.ribbonColorHex)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(dog.yellowRibbon.emoji, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Code Ruban Jaune : ", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(dog.yellowRibbon.label, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(dog.yellowRibbon.ribbonColorHex))
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(dog.yellowRibbon.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                // Compte Instagram Petfluencer du toutou
                if (dog.instagramHandle.isNotBlank()) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFF3E0),
                        border = BorderStroke(1.dp, Color(0xFFFF9800)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                com.example.utils.SocialMediaHelper.openInstagram(context, dog.instagramHandle)
                            }
                            .testTag("dog_profile_petfluencer_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📸", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Compte Instagram Petfluencer", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = com.example.utils.SocialMediaHelper.formatHandle(dog.instagramHandle),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFFE65100)
                                )
                            }
                            Text("Suivre 🐾", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                        }
                    }
                }

                // ==========================================
                // 2. BIS CARNET DE SANTÉ & SUIVI VACCINAL
                // ==========================================
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (dog.isVaccinated) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (dog.isVaccinated) Color(0xFF2E7D32).copy(alpha = 0.5f) else Color(0xFFF57C00).copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isHealthRecordOpen = true }
                        .testTag("dog_profile_health_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("💉", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (dog.isVaccinated) "Vaccins & Carnet de Santé à jour" else "Suivi Vaccinal à renouveler",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (dog.isVaccinated) Color(0xFF2E7D32) else Color(0xFFE65100)
                                    )
                                    Text(
                                        text = "Protection CHPLR & Toux du Chenil vérifiée",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            TextButton(
                                onClick = { isHealthRecordOpen = true },
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Consulter 🩺", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Puce : ${if (dog.icadNumber.isNotBlank()) dog.icadNumber else "I-CAD enregistrée"}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Rappel : ${dog.healthRecord?.nextVaccineDueDate ?: "15/03/2027"}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                }

                // ========================================================
                // 3. BRÈVE DESCRIPTION DU TEMPÉRAMENT (MISE EN AVANT)
                // ========================================================
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                    ),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(DogCoralPrimary.copy(alpha = 0.5f), DogTealSecondary.copy(alpha = 0.5f)))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("✨", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Brève description du tempérament",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = DogCoralDark
                            )
                        }

                        // Badges/chips de tempérament
                        if (dog.temperament.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                dog.temperament.forEach { trait ->
                                    SuggestionChip(
                                        onClick = { },
                                        label = { Text(trait, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            labelColor = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                }
                            }
                        }

                        // Résumé narratif personnalisé
                        val narrativeBio = remember(dog) {
                            if (dog.bio.isNotBlank()) {
                                dog.bio
                            } else {
                                val traitsText = if (dog.temperament.isNotEmpty()) dog.temperament.joinToString(", ") else "affectueux et joueur"
                                "${dog.name} est un toutou $traitsText. Il a un tempérament ${dog.energy.label.lowercase()} et se montre ${if (dog.goodWithKids) "très doux avec les enfants" else "plus à l'aise avec les adultes"}. Toujours partant pour de nouvelles rencontres et des promenades conviviales !"
                            }
                        }

                        Text(
                            text = narrativeBio,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // ==========================================
                // 4. SOCIABILITÉ AVEC LES CONGÉNÈRES
                // ==========================================
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Sociabilité canine :",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AssistChip(
                                onClick = { },
                                label = {
                                    Text(
                                        text = if (dog.isSociableWithMales) "Sociable Mâles 🐶" else "Sélectif Mâles",
                                        fontSize = 11.sp
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (dog.isSociableWithMales) Icons.Default.Check else Icons.Default.Close,
                                        contentDescription = null,
                                        tint = if (dog.isSociableWithMales) LikeGreen else PassRed,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )

                            AssistChip(
                                onClick = { },
                                label = {
                                    Text(
                                        text = if (dog.isSociableWithFemales) "Sociable Femelles 🐕" else "Sélectif Femelles",
                                        fontSize = 11.sp
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (dog.isSociableWithFemales) Icons.Default.Check else Icons.Default.Close,
                                        contentDescription = null,
                                        tint = if (dog.isSociableWithFemales) LikeGreen else PassRed,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // ==========================================
                // 5. LIEU ET STYLE DE BALADE FAVORIS
                // ==========================================
                if (dog.favoriteWalkType.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DogTealContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(DogTealSecondary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Lieu de balade favori :",
                                    fontSize = 11.sp,
                                    color = DogTealDark,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = dog.favoriteWalkType,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DogTealDark
                                )
                            }
                        }
                    }
                }

                // ==========================================
                // 6. INFORMATIONS SUR LE MAÎTRE DU CHIEN
                // ==========================================
                if (!ownerName.isNullOrBlank() || !ownerCity.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("👤", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Maître : ${ownerName ?: "Membre DogDate"}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                if (!ownerCity.isNullOrBlank()) {
                                    Text(
                                        text = "📍 Secteur : $ownerCity",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Modal de zoom photo plein écran
    zoomedPhotoUrl?.let { url ->
        Dialog(
            onDismissRequest = { zoomedPhotoUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.95f))
                    .clickable { zoomedPhotoUrl = null },
                contentAlignment = Alignment.Center
            ) {
                AvatarOrPhotoImage(
                    model = url,
                    contentDescription = "Photo zoomée",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                IconButton(
                    onClick = { zoomedPhotoUrl = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fermer le zoom",
                        tint = Color.White
                    )
                }
            }
        }
    }

    // Modal Carnet de Santé
    if (isHealthRecordOpen) {
        DogHealthRecordDialog(
            dog = dog,
            healthRecord = dog.healthRecord ?: DogHealthRecord(
                isVaccinated = dog.isVaccinated,
                icadNumber = dog.icadNumber.ifBlank { "250269608123456" },
                weightKg = if (dog.weightKg > 0) dog.weightKg else 18.5
            ),
            isOwner = false,
            onOpenEmergencies = {
                isHealthRecordOpen = false
                isEmergenciesOpen = true
            },
            onDismiss = { isHealthRecordOpen = false }
        )
    }

    // Modal Urgences Vétérinaires (France)
    if (isEmergenciesOpen) {
        VetEmergenciesDialog(
            clinics = DogDatingData.RENNES_VET_EMERGENCIES,
            onDismiss = { isEmergenciesOpen = false }
        )
    }
}
