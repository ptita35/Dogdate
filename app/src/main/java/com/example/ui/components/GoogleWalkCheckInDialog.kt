package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.DogDatingData
import com.example.location.LocationHelper
import com.example.model.CanineWeatherInfo
import com.example.model.DogParkSpot
import com.example.ui.theme.DogTealDark
import com.example.ui.theme.DogTealSecondary
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

/**
 * Modale de Check-in « En balade maintenant » propulsée par l'API de localisation Google Play Services.
 * Détecte le parc canin le plus proche partout en France, calcule les distances réelles et signale la présence en temps réel sur la carte.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoogleWalkCheckInDialog(
    userDogName: String,
    initialLatitude: Double? = null,
    initialLongitude: Double? = null,
    canineWeather: CanineWeatherInfo = DogDatingData.DEFAULT_CANINE_WEATHER,
    preselectedSpotName: String? = null,
    onDismiss: () -> Unit,
    onConfirmCheckIn: (
        parkName: String,
        durationMinutes: Int,
        note: String,
        latitude: Double,
        longitude: Double,
        isGoogleVerified: Boolean,
        distanceMeters: Int?
    ) -> Unit
) {
    val context = LocalContext.current
    val allSpots = remember { DogDatingData.FRANCE_PARK_SPOTS }

    // État de la géolocalisation Google Play Services
    var isLocating by remember { mutableStateOf(false) }
    var userGpsLocation by remember {
        mutableStateOf(
            if (initialLatitude != null && initialLongitude != null && initialLatitude != 0.0) {
                initialLatitude to initialLongitude
            } else {
                LocationHelper.DEFAULT_FRANCE_LAT to LocationHelper.DEFAULT_FRANCE_LON
            }
        )
    }
    var isGoogleVerified by remember { mutableStateOf(false) }
    var locationStatusMessage by remember { mutableStateOf("Recherche de votre position GPS...") }

    val prematchedSpot = remember(preselectedSpotName) {
        val target = preselectedSpotName?.trim().orEmpty()
        if (target.isBlank()) null
        else allSpots.firstOrNull {
            it.name.equals(target, ignoreCase = true) ||
                target.contains(it.name, ignoreCase = true) ||
                it.name.contains(target, ignoreCase = true)
        }
    }

    // Spot sélectionné et distance
    var selectedSpot by remember(prematchedSpot) { mutableStateOf(prematchedSpot ?: allSpots.first()) }
    var customParkName by remember(preselectedSpotName, prematchedSpot) {
        mutableStateOf(
            if (!preselectedSpotName.isNullOrBlank() && prematchedSpot == null) preselectedSpotName.trim()
            else ""
        )
    }
    var selectedDuration by remember { mutableIntStateOf(45) }
    var userNote by remember { mutableStateOf("Viens nous rejoindre pour faire jouer les toutous !") }
    val isDarkSurface = MaterialTheme.colorScheme.surface.let {
        (it.red * 0.299f + it.green * 0.587f + it.blue * 0.114f) < 0.5f
    }

    val durations = remember { listOf(15, 30, 45, 60, 90) }
    val suggestedNotes = remember {
        listOf(
            "🎾 En train de jouer à la balle",
            "🐾 Marche tranquille & reniflage",
            "⚡ Plein d'énergie cherche copains !",
            "💧 Trempette au bord de l'eau",
            "🦮 En longe, socialisation douce"
        )
    }

    // Fonction de récupération de la position via Google Location API
    @SuppressLint("MissingPermission")
    fun fetchGoogleLocation() {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            locationStatusMessage = "Autorisation de localisation requise pour la détection automatique."
            isGoogleVerified = false
            return
        }

        isLocating = true
        locationStatusMessage = "Connexion aux satellites Google Play Services..."

        try {
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()

            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                .addOnSuccessListener { loc: Location? ->
                    isLocating = false
                    if (loc != null) {
                        userGpsLocation = loc.latitude to loc.longitude
                        isGoogleVerified = true

                        // Trouver le parc le plus proche
                        val closest = allSpots.minByOrNull { spot ->
                            LocationHelper.calculateDistanceKm(
                                loc.latitude, loc.longitude,
                                spot.latitude, spot.longitude
                            )
                        }

                        if (closest != null) {
                            if (preselectedSpotName.isNullOrBlank()) {
                                selectedSpot = closest
                            }
                            val distKm = LocationHelper.calculateDistanceKm(
                                loc.latitude, loc.longitude,
                                closest.latitude, closest.longitude
                            )
                            val distMeters = (distKm * 1000).toInt()
                            locationStatusMessage = if (distMeters < 500) {
                                "📍 Vous êtes à $distMeters m de ${closest.name}"
                            } else {
                                "📍 Parc le plus proche : ${closest.name} ($distKm km)"
                            }
                        } else {
                            locationStatusMessage = "Position Google reçue (${String.format("%.4f", loc.latitude)}°, ${String.format("%.4f", loc.longitude)}°)"
                        }
                    } else {
                        // Essai avec lastLocation
                        fusedClient.lastLocation.addOnSuccessListener { lastLoc: Location? ->
                            if (lastLoc != null) {
                                userGpsLocation = lastLoc.latitude to lastLoc.longitude
                                isGoogleVerified = true
                                val closest = allSpots.minByOrNull { spot ->
                                    LocationHelper.calculateDistanceKm(
                                        lastLoc.latitude, lastLoc.longitude,
                                        spot.latitude, spot.longitude
                                    )
                                }
                                if (closest != null) {
                                    if (preselectedSpotName.isNullOrBlank()) {
                                        selectedSpot = closest
                                    }
                                    val distKm = LocationHelper.calculateDistanceKm(
                                        lastLoc.latitude, lastLoc.longitude,
                                        closest.latitude, closest.longitude
                                    )
                                    locationStatusMessage = "📍 Parc le plus proche : ${closest.name} (${(distKm * 1000).toInt()} m)"
                                }
                            } else {
                                isGoogleVerified = false
                                locationStatusMessage = "Signal GPS indisponible. Vous pouvez choisir ou saisir un parc manuellement."
                            }
                        }
                    }
                }
                .addOnFailureListener {
                    isLocating = false
                    isGoogleVerified = false
                    locationStatusMessage = "Impossible d'obtenir la position Google. Vous pouvez choisir un parc manuellement."
                }
        } catch (e: Exception) {
            isLocating = false
            isGoogleVerified = false
            locationStatusMessage = "Erreur de géolocalisation Google."
        }
    }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            fetchGoogleLocation()
        } else {
            locationStatusMessage = "Permission refusée. Choix manuel du parc."
        }
    }

    // Déclenchement automatique de la géolocalisation à l'ouverture
    LaunchedEffect(Unit) {
        if (LocationHelper.hasLocationPermission(context)) {
            fetchGoogleLocation()
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
            .testTag("google_walk_checkin_dialog"),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFE8F5E9), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📍", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Check-in Balade",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Google Play Location API",
                            fontSize = 11.sp,
                            color = DogTealDark,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Fermer")
                }
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // CARTOUCHE DE GÉOLOCALISATION GOOGLE
                item {
                    val verifiedBg = if (isDarkSurface) Color(0xFF193524) else Color(0xFFE8F5E9)
                    val verifiedFg = if (isDarkSurface) Color(0xFFA5D6A7) else Color(0xFF1B5E20)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isGoogleVerified) verifiedBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isGoogleVerified) Color(0xFF66BB6A) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (isLocating) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    } else if (isGoogleVerified) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = verifiedFg,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.MyLocation,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isGoogleVerified) "Localisation Google certifiée 🛰️" else "Localisation Google",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isGoogleVerified) verifiedFg else MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        if (LocationHelper.hasLocationPermission(context)) {
                                            fetchGoogleLocation()
                                        } else {
                                            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                    modifier = Modifier.heightIn(min = 36.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Actualiser", fontSize = 11.sp)
                                }
                            }

                            if (isLocating) {
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = locationStatusMessage,
                                fontSize = 11.sp,
                                color = if (isGoogleVerified) verifiedFg else MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (isGoogleVerified) {
                                val latHem = if (userGpsLocation.first >= 0) "N" else "S"
                                val lonHem = if (userGpsLocation.second >= 0) "E" else "O"
                                Text(
                                    text = "Coordonnées GPS : ${String.format("%.4f", kotlin.math.abs(userGpsLocation.first))}° $latHem, ${String.format("%.4f", kotlin.math.abs(userGpsLocation.second))}° $lonHem",
                                    fontSize = 10.sp,
                                    color = verifiedFg,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // ALERTE CANICULE & COUSSINETS AUTOMATIQUE AVANT LE CHECK-IN
                item {
                    PawHeatCheckBanner(canineWeather = canineWeather)
                }

                // SÉLECTION DU PARC CANIN OU LIEU PERSONNALISÉ
                item {
                    Text(
                        text = "🌳 Parc ou lieu de rendez-vous :",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Sélectionnez un parc ou saisissez le lieu où vous vous trouvez avec ${userDogName.ifBlank { "votre chien" }} :",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = customParkName,
                        onValueChange = { customParkName = it },
                        label = { Text("Ou saisir un parc / lieu de RDV") },
                        placeholder = { Text("Ex: Square de la Paix, Quai du Canal...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkin_custom_park_input")
                    )
                }

                items(allSpots) { spot ->
                    val isSelected = selectedSpot.id == spot.id
                    val distKm = LocationHelper.calculateDistanceKm(
                        userGpsLocation.first,
                        userGpsLocation.second,
                        spot.latitude,
                        spot.longitude
                    )
                    val distText = if (distKm < 1.0) "${(distKm * 1000).toInt()} m" else "$distKm km"
                    val isVeryClose = distKm <= 0.4

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedSpot = spot }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedSpot = spot },
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = spot.name,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                        if (isVeryClose && isGoogleVerified) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                color = Color(0xFFE8F5E9),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = "📍 SUR PLACE",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF2E7D32),
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${spot.sector} • ${spot.type.label}",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Distance GPS
                            Text(
                                text = distText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isVeryClose) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // DURÉE ESTIMÉE SUR PLACE
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "⏱️ Combien de temps restez-vous ?",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        durations.forEach { d ->
                            FilterChip(
                                selected = selectedDuration == d,
                                onClick = { selectedDuration = d },
                                label = { Text("$d min", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DogTealSecondary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                // MESSAGE / HUMEUR POUR LES AUTRES MAÎTRES
                item {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "💬 Message pour les autres toutous :",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        suggestedNotes.forEach { suggestion ->
                            FilterChip(
                                selected = userNote == suggestion,
                                onClick = { userNote = suggestion },
                                label = { Text(suggestion, fontSize = 10.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = userNote,
                        onValueChange = { userNote = it },
                        label = { Text("Personnaliser votre message") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkin_custom_note_input")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val chosenName = customParkName.trim().ifBlank { selectedSpot.name }
                    val finalLat = if (isGoogleVerified) userGpsLocation.first else selectedSpot.latitude
                    val finalLon = if (isGoogleVerified) userGpsLocation.second else selectedSpot.longitude
                    val distKm = LocationHelper.calculateDistanceKm(
                        userGpsLocation.first,
                        userGpsLocation.second,
                        selectedSpot.latitude,
                        selectedSpot.longitude
                    )
                    val distMeters = (distKm * 1000).toInt()

                    onConfirmCheckIn(
                        chosenName,
                        selectedDuration,
                        userNote,
                        finalLat,
                        finalLon,
                        isGoogleVerified,
                        distMeters
                    )
                    Toast.makeText(
                        context,
                        "🟢 Check-in activé à $chosenName ! Visible sur la carte canine 🐾",
                        Toast.LENGTH_LONG
                    ).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = DogTealSecondary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("confirm_google_checkin_button")
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Valider mon Check-in 🐾", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
