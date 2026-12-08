package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ExtendedDogDateData
import com.example.location.GoogleMapsHelper
import com.example.model.ShelterAdoptableDog
import com.example.model.ShelterDialogTab
import com.example.model.ShelterDirectoryEntry
import com.example.model.SolidarityWalkEvent
import com.example.ui.theme.DogAmberDark
import com.example.ui.theme.DogCoralDark
import com.example.ui.theme.DogCoralLight
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealContainer
import com.example.ui.theme.DogTealDark
import com.example.ui.theme.DogTealSecondary

object ShelterFilterHelper {

    fun filterDogs(
        dogs: List<ShelterAdoptableDog>,
        query: String = "",
        calmOnly: Boolean = false,
        goodWithCats: Boolean = false,
        goodWithDogs: Boolean = false,
        goodWithKids: Boolean = false,
        sizeFilter: String? = null,
        favoritesOnlyIds: Set<String>? = null
    ): List<ShelterAdoptableDog> {
        val q = query.trim()
        return dogs.filter { dog ->
            val queryOk = q.isBlank() ||
                dog.name.contains(q, ignoreCase = true) ||
                dog.breed.contains(q, ignoreCase = true) ||
                dog.shelterName.contains(q, ignoreCase = true) ||
                dog.city.contains(q, ignoreCase = true) ||
                dog.story.contains(q, ignoreCase = true)
            val calmOk = !calmOnly ||
                dog.energyLabel.contains("Calme", ignoreCase = true) ||
                dog.energyLabel.contains("Équilibr", ignoreCase = true)
            val catOk = !goodWithCats || dog.goodWithCats
            val dogOk = !goodWithDogs || dog.goodWithDogs
            val kidOk = !goodWithKids || dog.goodWithKids
            val sizeOk = sizeFilter.isNullOrBlank() ||
                dog.sizeLabel.contains(sizeFilter, ignoreCase = true)
            val favOk = favoritesOnlyIds == null || dog.id in favoritesOnlyIds
            queryOk && calmOk && catOk && dogOk && kidOk && sizeOk && favOk
        }
    }

    fun filterDirectory(
        entries: List<ShelterDirectoryEntry>,
        query: String = ""
    ): List<ShelterDirectoryEntry> {
        val q = query.trim()
        if (q.isBlank()) return entries
        return entries.filter { entry ->
            entry.name.contains(q, ignoreCase = true) ||
                entry.city.contains(q, ignoreCase = true) ||
                entry.address.contains(q, ignoreCase = true) ||
                entry.networkLabel.contains(q, ignoreCase = true) ||
                entry.servicesSummary.contains(q, ignoreCase = true)
        }
    }

    fun buildInquirySubject(
        requestType: String,
        shelterName: String?,
        dogName: String?
    ): String {
        val cleanType = requestType.trim().ifBlank { "Demande Refuge SPA" }
        return buildString {
            append(cleanType)
            if (!shelterName.isNullOrBlank()) {
                append(" · ")
                append(shelterName.trim())
            }
            if (!dogName.isNullOrBlank()) {
                append(" (")
                append(dogName.trim())
                append(")")
            }
        }
    }
}

// =========================================================================
// HUB REFUGES SPA & ADOPTION RESPONSABLE (FRANCE)
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShelterAdoptableDogsDialog(
    onDismiss: () -> Unit,
    shelterDogs: List<ShelterAdoptableDog> = ExtendedDogDateData.SHELTER_ADOPTABLE_DOGS,
    shelterDirectory: List<ShelterDirectoryEntry> = ExtendedDogDateData.FRANCE_SHELTERS,
    solidarityWalks: List<SolidarityWalkEvent> = emptyList(),
    currentUserId: String = "",
    userLatitude: Double = com.example.location.LocationHelper.DEFAULT_FRANCE_LAT,
    userLongitude: Double = com.example.location.LocationHelper.DEFAULT_FRANCE_LON,
    bookmarkedDogIds: Set<String> = emptySet(),
    onToggleBookmarkDog: (String) -> Unit = {},
    onToggleJoinSolidarityWalk: (String) -> Unit = {},
    onOpenSolidarityCommunityTab: () -> Unit = {},
    onRequestAdoptionOrPartnership: (subject: String, details: String) -> Unit = { _, _ -> },
    onOpenReadinessQuiz: () -> Unit = {},
    onOpenIdealDogQuiz: () -> Unit = {},
    initialTab: ShelterDialogTab = ShelterDialogTab.ADOPTION
) {
    val context = LocalContext.current
    val shelterGreen = Color(0xFF2E7D32)
    val shelterGreenDark = Color(0xFF1B5E20)

    var selectedTab by remember { mutableStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var filterCalmOnly by remember { mutableStateOf(false) }
    var filterCatFriendly by remember { mutableStateOf(false) }
    var filterDogFriendly by remember { mutableStateOf(false) }
    var filterKidFriendly by remember { mutableStateOf(false) }
    var filterFavoritesOnly by remember { mutableStateOf(false) }
    var selectedSizeFilter by remember { mutableStateOf<String?>(null) }

    // Formulaire inline de demande d'adoption / bénévolat / partenariat
    var inquiryTargetShelter by remember { mutableStateOf<String?>(null) }
    var inquiryTargetDog by remember { mutableStateOf<String?>(null) }
    var isInquiryDialogOpen by remember { mutableStateOf(false) }
    var inquiryType by remember { mutableStateOf("Demande d'adoption") }

    val filteredDogs = remember(
        shelterDogs,
        searchQuery,
        filterCalmOnly,
        filterCatFriendly,
        filterDogFriendly,
        filterKidFriendly,
        selectedSizeFilter,
        filterFavoritesOnly,
        bookmarkedDogIds
    ) {
        ShelterFilterHelper.filterDogs(
            dogs = shelterDogs,
            query = searchQuery,
            calmOnly = filterCalmOnly,
            goodWithCats = filterCatFriendly,
            goodWithDogs = filterDogFriendly,
            goodWithKids = filterKidFriendly,
            sizeFilter = selectedSizeFilter,
            favoritesOnlyIds = if (filterFavoritesOnly) bookmarkedDogIds else null
        )
    }

    val filteredDirectory = remember(shelterDirectory, searchQuery) {
        ShelterFilterHelper.filterDirectory(
            entries = shelterDirectory,
            query = searchQuery
        )
    }

    fun openInquirySheet(
        defaultType: String,
        shelterName: String? = null,
        dogName: String? = null
    ) {
        inquiryType = defaultType
        inquiryTargetShelter = shelterName
        inquiryTargetDog = dogName
        isInquiryDialogOpen = true
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 640.dp)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(26.dp))
                .testTag("shelter_dogs_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // En-tête dégradé Refuges SPA
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    shelterGreen.copy(alpha = 0.16f),
                                    DogTealSecondary.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🏡 Espace Refuges SPA",
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Adoption responsable, recherche Google Maps, bénévolat & marches solidaires",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_shelter_dialog_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Fermer l'espace refuges")
                        }
                    }

                    // Sélecteur 3 onglets : À adopter / Refuges / Bénévolat
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shelter_dialog_tabs"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ShelterDialogTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            val countBadge = when (tab) {
                                ShelterDialogTab.ADOPTION -> shelterDogs.size
                                ShelterDialogTab.DIRECTORY -> shelterDirectory.size
                                ShelterDialogTab.VOLUNTEER -> solidarityWalks.size
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) shelterGreen else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) shelterGreen else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedTab = tab }
                                    .testTag("shelter_tab_${tab.name}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(tab.emoji, fontSize = 13.sp)
                                        if (countBadge > 0) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Surface(
                                                shape = CircleShape,
                                                color = if (isSelected) Color.White.copy(alpha = 0.24f) else shelterGreen.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = countBadge.toString(),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = if (isSelected) Color.White else shelterGreenDark,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.sp,
                                        lineHeight = 13.sp,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }

                // Barre de recherche pour Adoption et Annuaire
                if (selectedTab != ShelterDialogTab.VOLUNTEER) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = if (selectedTab == ShelterDialogTab.ADOPTION)
                                    "Rechercher un chien, une race, un refuge..."
                                else
                                    "Filtrer par ville ou refuge (Paris, Lyon, Bordeaux...)",
                                fontSize = 12.5.sp
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Effacer la recherche", modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("shelter_search_input")
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        ShelterDialogTab.ADOPTION -> {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        FilterChip(
                                            selected = filterCalmOnly,
                                            onClick = { filterCalmOnly = !filterCalmOnly },
                                            label = { Text("🛋️ Calme / Équilibré") }
                                        )
                                        FilterChip(
                                            selected = filterCatFriendly,
                                            onClick = { filterCatFriendly = !filterCatFriendly },
                                            label = { Text("🐱 OK Chats") }
                                        )
                                        FilterChip(
                                            selected = filterDogFriendly,
                                            onClick = { filterDogFriendly = !filterDogFriendly },
                                            label = { Text("🐕 OK Chiens") }
                                        )
                                        FilterChip(
                                            selected = filterKidFriendly,
                                            onClick = { filterKidFriendly = !filterKidFriendly },
                                            label = { Text("👶 OK Enfants") }
                                        )
                                        if (bookmarkedDogIds.isNotEmpty()) {
                                            FilterChip(
                                                selected = filterFavoritesOnly,
                                                onClick = { filterFavoritesOnly = !filterFavoritesOnly },
                                                label = { Text("❤️ Favoris (${bookmarkedDogIds.size})") }
                                            )
                                        }
                                    }

                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        val sizes = listOf<String?>(null, "Petit", "Moyen", "Grand")
                                        items(sizes) { sizeOpt ->
                                            FilterChip(
                                                selected = selectedSizeFilter == sizeOpt,
                                                onClick = { selectedSizeFilter = sizeOpt },
                                                label = { Text(sizeOpt ?: "Tous gabarits", fontSize = 11.sp) }
                                            )
                                        }
                                    }
                                }
                            }

                            if (filteredDogs.isEmpty()) {
                                item {
                                    Card(
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        ),
                                        border = BorderStroke(1.dp, shelterGreen.copy(alpha = 0.25f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("shelter_empty_adoption_card")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(18.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text("🏡", fontSize = 32.sp)
                                            Text(
                                                text = if (shelterDogs.isEmpty())
                                                    "Aucune fiche chien en direct pour le moment"
                                                else
                                                    "Aucun chien ne correspond à vos filtres",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.5.sp
                                            )
                                            Text(
                                                text = if (shelterDogs.isEmpty())
                                                    "Aucune donnée de démonstration ou fictive n'est affichée. Recherchez un refuge SPA réel autour de vous sur Google Maps ou préparez votre projet d'adoption ci-dessous."
                                                else
                                                    "Essayez d'élargir vos filtres de compatibilité ou recherchez un refuge sur Google Maps.",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = {
                                                        GoogleMapsHelper.openAreaMap(
                                                            context = context,
                                                            latitude = userLatitude,
                                                            longitude = userLongitude,
                                                            query = "Refuge SPA"
                                                        )
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = shelterGreen),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                ) {
                                                    Text("🗺️ Refuges SPA", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                                }
                                                OutlinedButton(
                                                    onClick = { selectedTab = ShelterDialogTab.VOLUNTEER },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                ) {
                                                    Text("🤝 Bénévolat", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(
                                                    onClick = {
                                                        onDismiss()
                                                        onOpenIdealDogQuiz()
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                ) {
                                                    Text("🎯 Profil idéal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        onDismiss()
                                                        onOpenReadinessQuiz()
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                ) {
                                                    Text("🛡️ Test Anti-SPA", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            items(filteredDogs, key = { it.id }) { dog ->
                                val isBookmarked = dog.id in bookmarkedDogIds
                                ShelterAdoptableDogCard(
                                    dog = dog,
                                    isBookmarked = isBookmarked,
                                    shelterGreen = shelterGreen,
                                    onToggleBookmark = { onToggleBookmarkDog(dog.id) },
                                    onCallShelter = {
                                        try {
                                            context.startActivity(
                                                Intent(Intent.ACTION_DIAL, Uri.parse("tel:${dog.phone.replace(" ", "")}"))
                                            )
                                        } catch (_: Exception) {
                                            Toast.makeText(context, "Contact refuge : ${dog.phone}", Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    onOpenMaps = {
                                        GoogleMapsHelper.openAreaMap(
                                            context = context,
                                            latitude = userLatitude,
                                            longitude = userLongitude,
                                            query = "${dog.shelterName} ${dog.city}"
                                        )
                                    },
                                    onRequestMeeting = {
                                        openInquirySheet(
                                            defaultType = "Demande d'adoption",
                                            shelterName = dog.shelterName,
                                            dogName = dog.name
                                        )
                                    }
                                )
                            }
                        }

                        ShelterDialogTab.DIRECTORY -> {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "🧭 Préparez votre venue en refuge",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Text(
                                            text = "Avant de déposer un dossier ou prendre rendez-vous, évaluez votre disponibilité et identifiez le tempérament idéal.",
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = {
                                                    onDismiss()
                                                    onOpenReadinessQuiz()
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                            ) {
                                                Text("🛡️ Test Anti-SPA", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    onDismiss()
                                                    onOpenIdealDogQuiz()
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                            ) {
                                                Text("🎯 Chien idéal ?", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = shelterGreen.copy(alpha = 0.08f)
                                    ),
                                    border = BorderStroke(1.dp, shelterGreen.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "🗺️ Rechercher un refuge SPA en temps réel",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 14.sp,
                                            color = shelterGreenDark
                                        )
                                        Text(
                                            text = "Ouvrez Google Maps centré sur votre position pour consulter les vrais refuges SPA, horaires et avis officiels.",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Button(
                                            onClick = {
                                                GoogleMapsHelper.openAreaMap(
                                                    context = context,
                                                    latitude = userLatitude,
                                                    longitude = userLongitude,
                                                    query = "Refuge SPA"
                                                )
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = shelterGreen),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("shelter_open_google_maps_button")
                                        ) {
                                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Chercher les refuges SPA sur Google Maps", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }

                            if (filteredDirectory.isEmpty()) {
                                item {
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("shelter_empty_directory_card")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Aucun refuge partenaire connecté dans l'app",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp
                                            )
                                            Text(
                                                text = "Aucune donnée de démonstration ou fictive n'est affichée. Utilisez la recherche Google Maps ci-dessus ou proposez un partenariat ci-dessous.",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(filteredDirectory, key = { it.id }) { entry ->
                                    ShelterDirectoryCard(
                                        entry = entry,
                                        shelterGreen = shelterGreen,
                                        shelterGreenDark = shelterGreenDark,
                                        onOpenMaps = {
                                            GoogleMapsHelper.openAreaMap(
                                                context = context,
                                                latitude = entry.latitude,
                                                longitude = entry.longitude,
                                                query = entry.mapsQuery
                                            )
                                        },
                                        onOpenWebsite = {
                                            try {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(entry.websiteUrl))
                                                )
                                            } catch (_: Exception) {
                                                Toast.makeText(context, entry.websiteUrl, Toast.LENGTH_LONG).show()
                                            }
                                        },
                                        onCall = entry.phone?.let { phone ->
                                            {
                                                try {
                                                    context.startActivity(
                                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.replace(" ", "")}"))
                                                    )
                                                } catch (_: Exception) {
                                                    Toast.makeText(context, "Téléphone : $phone", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        },
                                        onInquiry = {
                                            openInquirySheet(
                                                defaultType = "Demande d'adoption",
                                                shelterName = entry.name,
                                                dogName = null
                                            )
                                        }
                                    )
                                }
                            }

                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = DogCoralLight.copy(alpha = 0.25f)
                                    ),
                                    border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "🤝 Connecter un refuge partenaire SPA",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = DogCoralDark
                                        )
                                        Text(
                                            text = "Vous êtes bénévole ou responsable d'un refuge en France ? Transmettez vos coordonnées à l'équipe DogDate pour publier des fiches chiens à l'adoption.",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Button(
                                            onClick = {
                                                openInquirySheet(
                                                    defaultType = "Partenariat refuge SPA",
                                                    shelterName = null,
                                                    dogName = null
                                                )
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("shelter_propose_partnership_button")
                                        ) {
                                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Proposer un partenariat refuge", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }

                        ShelterDialogTab.VOLUNTEER -> {
                            item {
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = shelterGreen.copy(alpha = 0.08f)
                                    ),
                                    border = BorderStroke(1.dp, shelterGreen.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "🤝 Comment aider les refuges SPA (même sans chien)",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 14.sp,
                                            color = shelterGreenDark
                                        )
                                        VolunteerTipRow("🦮", "Promeneur bénévole", "Sortez les chiens du chenil après une session d'accueil au refuge.")
                                        VolunteerTipRow("🏡", "Famille relais / d'accueil", "Hébergez temporairement un chien senior, convalescent ou un chiot.")
                                        VolunteerTipRow("🥣", "Dons & collectes locales", "Couvertures, laisses, jouets solides et alimentation validée par le refuge.")
                                        Button(
                                            onClick = {
                                                openInquirySheet(
                                                    defaultType = "Candidature bénévole SPA",
                                                    shelterName = null,
                                                    dogName = null
                                                )
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = shelterGreen),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("shelter_volunteer_request_button")
                                        ) {
                                            Text("Me proposer comme bénévole / famille relais", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }

                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "💚 Marches solidaires (${solidarityWalks.size})",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.5.sp
                                    )
                                    TextButton(
                                        onClick = {
                                            onDismiss()
                                            onOpenSolidarityCommunityTab()
                                        }
                                    ) {
                                        Text("Ouvrir Solidarité →", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DogTealDark)
                                    }
                                }
                            }

                            if (solidarityWalks.isEmpty()) {
                                item {
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "Aucune marche solidaire planifiée actuellement",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp
                                            )
                                            Text(
                                                text = "Retrouvez bientôt ici les sorties collectives organisées avec les associations locales, ou rejoignez l'espace Solidarité & Parrainages.",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            OutlinedButton(
                                                onClick = {
                                                    onDismiss()
                                                    onOpenSolidarityCommunityTab()
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                            ) {
                                                Text("Explorer Parcs & Solidarité", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            } else {
                                items(solidarityWalks, key = { it.id }) { event ->
                                    val isGoing = currentUserId.isNotBlank() && currentUserId in event.participantIds
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isGoing) shelterGreen.copy(alpha = 0.6f)
                                            else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(event.shelterName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DogTealDark)
                                            Text(event.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                            Text("📅 ${event.dateTimeDisplay} • 📍 ${event.location}", fontSize = 12.sp, color = DogCoralDark, fontWeight = FontWeight.SemiBold)
                                            Text(event.description, fontSize = 12.sp)
                                            if (event.openToPetlessMembers) {
                                                ShelterCompatBadge("🐾 Ouvert sans animal", DogTealContainer, DogTealDark)
                                            }
                                            Button(
                                                onClick = { onToggleJoinSolidarityWalk(event.id) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isGoing) MaterialTheme.colorScheme.surfaceVariant else shelterGreen,
                                                    contentColor = if (isGoing) MaterialTheme.colorScheme.onSurface else Color.White
                                                ),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                            ) {
                                                Text(
                                                    text = if (isGoing) "Inscrit(e) ✅ (${event.participantIds.size} participant(s))" else "Je participe (${event.participantIds.size})",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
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
    }

    if (isInquiryDialogOpen) {
        ShelterInquiryDialog(
            initialType = inquiryType,
            initialShelterName = inquiryTargetShelter,
            initialDogName = inquiryTargetDog,
            onDismiss = { isInquiryDialogOpen = false },
            onSubmit = { subject, details ->
                onRequestAdoptionOrPartnership(subject, details)
                isInquiryDialogOpen = false
                Toast.makeText(context, "Demande transmise au support DogDate ! 📩", Toast.LENGTH_LONG).show()
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShelterAdoptableDogCard(
    dog: ShelterAdoptableDog,
    isBookmarked: Boolean,
    shelterGreen: Color,
    onToggleBookmark: () -> Unit,
    onCallShelter: () -> Unit,
    onOpenMaps: () -> Unit,
    onRequestMeeting: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, shelterGreen.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shelter_dog_card_${dog.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(dog.photoHintColorHex)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(dog.emoji, fontSize = 26.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("${dog.name} • ${dog.ageLabel}", fontWeight = FontWeight.Black, fontSize = 15.sp)
                    Text("${dog.breed} • ${dog.sizeLabel}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("📍 ${dog.shelterName} (${dog.city})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = shelterGreen)
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("bookmark_shelter_dog_${dog.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isBookmarked) "Retirer des favoris" else "Ajouter aux favoris",
                        tint = if (isBookmarked) DogCoralPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(dog.story, fontSize = 12.sp)

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ShelterCompatBadge("⚡ ${dog.energyLabel}", DogTealContainer, DogTealDark)
                ShelterCompatBadge(if (dog.goodWithDogs) "🐕 OK Chiens" else "🐕 Chien unique", Color(0xFFE8F5E9), Color(0xFF1B5E20))
                ShelterCompatBadge(if (dog.goodWithCats) "🐱 OK Chats" else "🐱 Sans chat", if (dog.goodWithCats) Color(0xFFE8F5E9) else Color(0xFFFFEBEE), if (dog.goodWithCats) Color(0xFF1B5E20) else Color(0xFFB71C1C))
                ShelterCompatBadge(if (dog.goodWithKids) "👶 OK Enfants" else "👶 Foyer calme", Color(0xFFFFF8E1), DogAmberDark)
            }

            Text("🏡 Foyer recherché : ${dog.idealFamily}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (dog.phone.isNotBlank()) {
                    Button(
                        onClick = onCallShelter,
                        colors = ButtonDefaults.buttonColors(containerColor = shelterGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Appeler", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }
                }
                OutlinedButton(
                    onClick = onOpenMaps,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = "Itinéraire Google Maps", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Carte", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                }
                FilledTonalButton(
                    onClick = onRequestMeeting,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("📩 RDV", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                }
            }
        }
    }
}

@Composable
private fun ShelterDirectoryCard(
    entry: ShelterDirectoryEntry,
    shelterGreen: Color,
    shelterGreenDark: Color,
    onOpenMaps: () -> Unit,
    onOpenWebsite: () -> Unit,
    onCall: (() -> Unit)?,
    onInquiry: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, shelterGreen.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shelter_directory_card_${entry.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = shelterGreen.copy(alpha = 0.14f)) {
                    Text(
                        text = entry.networkLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = shelterGreenDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "📍 ${entry.city}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(entry.name, fontWeight = FontWeight.Black, fontSize = 15.sp)
            Text(entry.address, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(entry.servicesSummary, fontSize = 11.5.sp, color = DogTealDark, fontWeight = FontWeight.Medium)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpenWebsite,
                    colors = ButtonDefaults.buttonColors(containerColor = shelterGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Site officiel", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                }
                OutlinedButton(
                    onClick = onOpenMaps,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = "Ouvrir sur Google Maps", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Maps", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                }
                if (onCall != null && entry.phone != null) {
                    FilledTonalButton(
                        onClick = onCall,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = "Appeler ${entry.name}", modifier = Modifier.size(16.dp))
                    }
                }
            }

            TextButton(
                onClick = onInquiry,
                modifier = Modifier
                    .align(Alignment.End)
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text("📩 Préparer une demande via DogDate", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = DogCoralDark)
            }
        }
    }
}

@Composable
private fun VolunteerTipRow(emoji: String, title: String, desc: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Text(emoji, fontSize = 16.sp)
        Column {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            Text(desc, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ShelterInquiryDialog(
    initialType: String,
    initialShelterName: String?,
    initialDogName: String?,
    onDismiss: () -> Unit,
    onSubmit: (subject: String, details: String) -> Unit
) {
    var requestType by remember { mutableStateOf(initialType) }
    var shelterName by remember { mutableStateOf(initialShelterName ?: "") }
    var dogName by remember { mutableStateOf(initialDogName ?: "") }
    var contactInfo by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    val types = listOf("Demande d'adoption", "Candidature bénévole SPA", "Partenariat refuge SPA")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("📩 Contacter l'espace SPA", fontWeight = FontWeight.Black, fontSize = 16.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(types) { typeOption ->
                        FilterChip(
                            selected = requestType == typeOption,
                            onClick = { requestType = typeOption },
                            label = { Text(typeOption, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = shelterName,
                    onValueChange = { shelterName = it },
                    label = { Text("Refuge concerné (ex: SPA Lyon, Gennevilliers...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (requestType == "Demande d'adoption") {
                    OutlinedTextField(
                        value = dogName,
                        onValueChange = { dogName = it },
                        label = { Text("Chien ou profil souhaité (optionnel)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = contactInfo,
                    onValueChange = { contactInfo = it },
                    label = { Text("Téléphone ou e-mail de contact") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Votre foyer, disponibilités ou message *") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shelter_inquiry_details_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val subject = ShelterFilterHelper.buildInquirySubject(
                        requestType = requestType,
                        shelterName = shelterName.ifBlank { null },
                        dogName = dogName.ifBlank { null }
                    )
                    val fullBody = buildString {
                        appendLine("Type : $requestType")
                        if (shelterName.isNotBlank()) appendLine("Refuge : ${shelterName.trim()}")
                        if (dogName.isNotBlank()) appendLine("Chien / Profil : ${dogName.trim()}")
                        if (contactInfo.isNotBlank()) appendLine("Contact : ${contactInfo.trim()}")
                        appendLine("Message : ${details.trim().ifBlank { "Demande d'information SPA 35" }}")
                    }
                    onSubmit(subject, fullBody)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("submit_shelter_inquiry_button")
            ) {
                Text("Envoyer", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Annuler")
            }
        }
    )
}

@Composable
private fun ShelterCompatBadge(text: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
