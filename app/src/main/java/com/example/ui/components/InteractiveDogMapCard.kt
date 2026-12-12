package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.view.MotionEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.delay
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.location.GoogleMapsHelper
import com.example.location.LocationHelper
import com.example.model.CollectiveWalk
import com.example.model.DangerAlert
import com.example.model.DangerType
import com.example.model.DatingProfile
import com.example.model.DogParkSpot
import com.example.model.DogWalkCheckIn
import com.example.model.WalkRoute
import com.example.model.YellowRibbonStatus
import com.example.ui.theme.DogTealSecondary
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker as OsmMarker
import org.osmdroid.views.overlay.Polygon as OsmPolygon
import org.osmdroid.views.overlay.Polyline as OsmPolyline
import java.io.File
import kotlin.math.abs

enum class MapTargetFilter(val label: String, val emoji: String) {
    CHECK_INS("En balade", "🟢"),
    DANGERS("Dangers", "⚠️"),
    MEUTE("Meute", "🐕‍🦺"),
    MAITRES("Maîtres", "🐕"),
    PARCS("Parcs", "🌳"),
    TOUT("Tout", "📍")
}

data class MapGeolocatedProfile(
    val profile: DatingProfile,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double
)

object MapConfigHelper {
    fun initialZoomForCoordinates(latitude: Double, longitude: Double): Float {
        val isDefaultFranceCenter =
            abs(latitude - LocationHelper.DEFAULT_FRANCE_LAT) < 0.05 &&
                abs(longitude - LocationHelper.DEFAULT_FRANCE_LON) < 0.05
        return if (isDefaultFranceCenter) 5.8f else 13.5f
    }
}

data class RealtimeMapSummary(
    val liveWalkersCount: Int,
    val collectiveWalksCount: Int,
    val nearbyUsersCount: Int,
    val activeDangersCount: Int
)

object NearbyMapHelper {
    /**
     * Retourne un centre GPS sûr (repli sur le centre de la France si non initialisé à 0,0).
     */
    fun resolveSafeMapCenter(latitude: Double?, longitude: Double?): Pair<Double, Double> {
        val lat = latitude ?: 0.0
        val lon = longitude ?: 0.0
        return if (lat == 0.0 && lon == 0.0) {
            LocationHelper.DEFAULT_FRANCE_LAT to LocationHelper.DEFAULT_FRANCE_LON
        } else {
            lat to lon
        }
    }

    /**
     * Distance Haversine pure Kotlin (testable hors Android) arrondie à 0.1 km.
     */
    fun haversineDistanceKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = kotlin.math.sin(dLat / 2.0) * kotlin.math.sin(dLat / 2.0) +
            kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
            kotlin.math.sin(dLon / 2.0) * kotlin.math.sin(dLon / 2.0)
        val c = 2.0 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt((1.0 - a).coerceAtLeast(0.0)))
        return (Math.round(earthRadiusKm * c * 10.0) / 10.0).coerceAtLeast(0.1)
    }

    /**
     * Filtre les check-ins expirés et recalcule en temps réel les minutes restantes.
     */
    fun filterLiveCheckIns(
        checkIns: List<DogWalkCheckIn>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<DogWalkCheckIn> {
        return checkIns.mapNotNull { checkIn ->
            if (checkIn.expiresAtMillis > 0L) {
                if (checkIn.expiresAtMillis <= nowMillis) {
                    null
                } else {
                    val freshMinutes = (((checkIn.expiresAtMillis - nowMillis) / 60_000L).toInt()).coerceAtLeast(1)
                    checkIn.copy(remainingMinutes = freshMinutes)
                }
            } else {
                checkIn
            }
        }
    }

    /**
     * Construit les compteurs affichés dans le bandeau temps réel de la carte.
     */
    fun buildMapSummary(
        liveCheckIns: List<DogWalkCheckIn>,
        collectiveWalks: List<CollectiveWalk>,
        geolocatedProfiles: List<MapGeolocatedProfile>,
        dangerAlerts: List<DangerAlert>,
        nowMillis: Long = System.currentTimeMillis()
    ): RealtimeMapSummary {
        val activeCheckIns = filterLiveCheckIns(liveCheckIns, nowMillis)
        val activeDangers = dangerAlerts.count { !it.isResolved && it.latitude != 0.0 && it.longitude != 0.0 }
        return RealtimeMapSummary(
            liveWalkersCount = activeCheckIns.size,
            collectiveWalksCount = collectiveWalks.count { it.latitude != 0.0 && it.longitude != 0.0 },
            nearbyUsersCount = geolocatedProfiles.size,
            activeDangersCount = activeDangers
        )
    }
}

@Composable
fun InteractiveDogMapCard(
    userLatitude: Double,
    userLongitude: Double,
    currentUserId: String,
    spots: List<DogParkSpot>,
    geolocatedProfiles: List<MapGeolocatedProfile>,
    liveParkCheckIns: List<DogWalkCheckIn>,
    collectiveWalks: List<CollectiveWalk>,
    favoriteSpotIds: Set<String>,
    selectedRoute: WalkRoute?,
    mapTargetFilter: MapTargetFilter,
    onMapTargetFilterChange: (MapTargetFilter) -> Unit,
    selectedProfileId: String?,
    selectedCheckInId: String?,
    selectedCollectiveWalkId: String?,
    activeParkCheckIn: DogWalkCheckIn?,
    onSelectSpot: (DogParkSpot) -> Unit,
    onSelectProfile: (DatingProfile) -> Unit,
    onSelectCheckIn: (DogWalkCheckIn) -> Unit,
    onSelectCollectiveWalk: (CollectiveWalk) -> Unit,
    dangerAlerts: List<DangerAlert> = emptyList(),
    selectedDangerId: String? = null,
    onSelectDanger: (DangerAlert) -> Unit = {},
    onRequestLocation: () -> Unit,
    onOpenCheckInModal: () -> Unit,
    cardHeight: Dp = 340.dp,
    fillAvailableHeight: Boolean = false,
    showLiveStatusBar: Boolean = false,
    modifier: Modifier = Modifier
) {
    var isFullscreen by remember { mutableStateOf(false) }
    val cardSizeModifier = if (fillAvailableHeight) {
        modifier.fillMaxSize()
    } else {
        modifier
            .fillMaxWidth()
            .height(cardHeight)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = cardSizeModifier
            .testTag("interactive_dog_map_card")
    ) {
        InteractiveDogMapContent(
            userLatitude = userLatitude,
            userLongitude = userLongitude,
            currentUserId = currentUserId,
            spots = spots,
            geolocatedProfiles = geolocatedProfiles,
            liveParkCheckIns = liveParkCheckIns,
            collectiveWalks = collectiveWalks,
            favoriteSpotIds = favoriteSpotIds,
            selectedRoute = selectedRoute,
            mapTargetFilter = mapTargetFilter,
            onMapTargetFilterChange = onMapTargetFilterChange,
            selectedProfileId = selectedProfileId,
            selectedCheckInId = selectedCheckInId,
            selectedCollectiveWalkId = selectedCollectiveWalkId,
            activeParkCheckIn = activeParkCheckIn,
            onSelectSpot = onSelectSpot,
            onSelectProfile = onSelectProfile,
            onSelectCheckIn = onSelectCheckIn,
            onSelectCollectiveWalk = onSelectCollectiveWalk,
            dangerAlerts = dangerAlerts,
            selectedDangerId = selectedDangerId,
            onSelectDanger = onSelectDanger,
            onRequestLocation = onRequestLocation,
            onOpenCheckInModal = onOpenCheckInModal,
            showLiveStatusBar = showLiveStatusBar,
            isFullscreen = false,
            onToggleFullscreen = { isFullscreen = true }
        )
    }

    if (isFullscreen) {
        Dialog(
            onDismissRequest = { isFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("interactive_dog_map_fullscreen_dialog"),
                color = MaterialTheme.colorScheme.surface
            ) {
                InteractiveDogMapContent(
                    userLatitude = userLatitude,
                    userLongitude = userLongitude,
                    currentUserId = currentUserId,
                    spots = spots,
                    geolocatedProfiles = geolocatedProfiles,
                    liveParkCheckIns = liveParkCheckIns,
                    collectiveWalks = collectiveWalks,
                    favoriteSpotIds = favoriteSpotIds,
                    selectedRoute = selectedRoute,
                    mapTargetFilter = mapTargetFilter,
                    onMapTargetFilterChange = onMapTargetFilterChange,
                    selectedProfileId = selectedProfileId,
                    selectedCheckInId = selectedCheckInId,
                    selectedCollectiveWalkId = selectedCollectiveWalkId,
                    activeParkCheckIn = activeParkCheckIn,
                    onSelectSpot = {
                        onSelectSpot(it)
                        isFullscreen = false
                    },
                    onSelectProfile = {
                        onSelectProfile(it)
                        isFullscreen = false
                    },
                    onSelectCheckIn = {
                        onSelectCheckIn(it)
                        isFullscreen = false
                    },
                    onSelectCollectiveWalk = {
                        onSelectCollectiveWalk(it)
                        isFullscreen = false
                    },
                    dangerAlerts = dangerAlerts,
                    selectedDangerId = selectedDangerId,
                    onSelectDanger = {
                        onSelectDanger(it)
                        isFullscreen = false
                    },
                    onRequestLocation = onRequestLocation,
                    onOpenCheckInModal = onOpenCheckInModal,
                    showLiveStatusBar = showLiveStatusBar,
                    isFullscreen = true,
                    onToggleFullscreen = { isFullscreen = false }
                )
            }
        }
    }
}

@Composable
private fun InteractiveDogMapContent(
    userLatitude: Double,
    userLongitude: Double,
    currentUserId: String,
    spots: List<DogParkSpot>,
    geolocatedProfiles: List<MapGeolocatedProfile>,
    liveParkCheckIns: List<DogWalkCheckIn>,
    collectiveWalks: List<CollectiveWalk>,
    favoriteSpotIds: Set<String>,
    selectedRoute: WalkRoute?,
    mapTargetFilter: MapTargetFilter,
    onMapTargetFilterChange: (MapTargetFilter) -> Unit,
    selectedProfileId: String?,
    selectedCheckInId: String?,
    selectedCollectiveWalkId: String?,
    activeParkCheckIn: DogWalkCheckIn?,
    onSelectSpot: (DogParkSpot) -> Unit,
    onSelectProfile: (DatingProfile) -> Unit,
    onSelectCheckIn: (DogWalkCheckIn) -> Unit,
    onSelectCollectiveWalk: (CollectiveWalk) -> Unit,
    dangerAlerts: List<DangerAlert>,
    selectedDangerId: String?,
    onSelectDanger: (DangerAlert) -> Unit,
    onRequestLocation: () -> Unit,
    onOpenCheckInModal: () -> Unit,
    showLiveStatusBar: Boolean,
    isFullscreen: Boolean,
    onToggleFullscreen: () -> Unit
) {
    val context = LocalContext.current
    val initialZoom = remember(userLatitude, userLongitude) {
        MapConfigHelper.initialZoomForCoordinates(userLatitude, userLongitude)
    }
    var zoomCommandNonce by remember { mutableIntStateOf(0) }
    var targetZoomDelta by remember { mutableFloatStateOf(0f) }
    var recenterNonce by remember { mutableIntStateOf(0) }
    var liveTickMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            liveTickMillis = System.currentTimeMillis()
        }
    }

    val freshLiveCheckIns = remember(liveParkCheckIns, liveTickMillis) {
        NearbyMapHelper.filterLiveCheckIns(liveParkCheckIns, liveTickMillis)
    }
    val liveSummary = remember(freshLiveCheckIns, collectiveWalks, geolocatedProfiles, dangerAlerts, liveTickMillis) {
        NearbyMapHelper.buildMapSummary(
            liveCheckIns = freshLiveCheckIns,
            collectiveWalks = collectiveWalks,
            geolocatedProfiles = geolocatedProfiles,
            dangerAlerts = dangerAlerts,
            nowMillis = liveTickMillis
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        OsmDogMapLayer(
            userLatitude = userLatitude,
            userLongitude = userLongitude,
            initialZoom = initialZoom,
            zoomCommandNonce = zoomCommandNonce,
            targetZoomDelta = targetZoomDelta,
            recenterNonce = recenterNonce,
            currentUserId = currentUserId,
            spots = spots,
            geolocatedProfiles = geolocatedProfiles,
            liveParkCheckIns = freshLiveCheckIns,
            collectiveWalks = collectiveWalks,
            favoriteSpotIds = favoriteSpotIds,
            selectedRoute = selectedRoute,
            mapTargetFilter = mapTargetFilter,
            selectedProfileId = selectedProfileId,
            selectedCheckInId = selectedCheckInId,
            selectedCollectiveWalkId = selectedCollectiveWalkId,
            activeParkCheckIn = activeParkCheckIn,
            onSelectSpot = onSelectSpot,
            onSelectProfile = onSelectProfile,
            onSelectCheckIn = onSelectCheckIn,
            onSelectCollectiveWalk = onSelectCollectiveWalk,
            dangerAlerts = dangerAlerts,
            selectedDangerId = selectedDangerId,
            onSelectDanger = onSelectDanger
        )

        // Filtres horizontaux + bandeau temps réel en haut à gauche
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 8.dp, top = 8.dp, end = 64.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shadowElevation = 3.dp
            ) {
                LazyRow(
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("map_filter_row"),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(MapTargetFilter.entries) { filter ->
                        val isSel = mapTargetFilter == filter
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            modifier = Modifier
                                .clickable { onMapTargetFilterChange(filter) }
                                .testTag("map_filter_${filter.name.lowercase()}")
                        ) {
                            Text(
                                text = "${filter.emoji} ${filter.label}",
                                fontSize = 10.5.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            if (showLiveStatusBar) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("map_live_status_bar")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "● DIRECT",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF2E7D32)
                        )
                        Text(
                            text = "🟢 ${liveSummary.liveWalkersCount} • 🐕‍🦺 ${liveSummary.collectiveWalksCount} • 🐕 ${liveSummary.nearbyUsersCount}" +
                                if (liveSummary.activeDangersCount > 0) " • ⚠️ ${liveSummary.activeDangersCount}" else "",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Contrôles zoom & plein écran en haut à droite
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                shadowElevation = 3.dp,
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(if (isFullscreen) "map_close_fullscreen_button" else "map_fullscreen_button")
                ) {
                    Icon(
                        imageVector = if (isFullscreen) Icons.Default.Close else Icons.Default.Fullscreen,
                        contentDescription = if (isFullscreen) "Fermer la carte plein écran" else "Agrandir la carte",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                shadowElevation = 3.dp,
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = {
                        targetZoomDelta = 1.2f
                        zoomCommandNonce++
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("map_zoom_in_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Zoomer sur la carte",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                shadowElevation = 3.dp,
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = {
                        targetZoomDelta = -1.2f
                        zoomCommandNonce++
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("map_zoom_out_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Dézoomer la carte",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Attribution OpenStreetMap
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color.Black.copy(alpha = 0.58f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 8.dp, bottom = 62.dp)
        ) {
            Text(
                text = "© OpenStreetMap",
                fontSize = 9.sp,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        // Barre d'actions inférieure : Ma Position • Check-in • Itinéraire externe
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(
                onClick = {
                    onRequestLocation()
                    recenterNonce++
                },
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("map_my_location_button")
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Centrer sur ma position GPS",
                    tint = Color(0xFF1976D2),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Ma Position",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1976D2),
                    maxLines = 1
                )
            }

            Button(
                onClick = onOpenCheckInModal,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeParkCheckIn != null) Color(0xFF2E7D32) else DogTealSecondary
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("map_checkin_button")
            ) {
                Text(
                    text = if (activeParkCheckIn != null) "🟢 En balade (${activeParkCheckIn.remainingMinutes}m)" else "📍 Check-in 🐾",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            FilledTonalButton(
                onClick = {
                    GoogleMapsHelper.openAreaMap(
                        context = context,
                        latitude = userLatitude,
                        longitude = userLongitude,
                        query = "parc canin à proximité"
                    )
                },
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("map_open_google_maps_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = "Ouvrir le GPS externe",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "GPS Externe",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
private fun OsmDogMapLayer(
    userLatitude: Double,
    userLongitude: Double,
    initialZoom: Float,
    zoomCommandNonce: Int,
    targetZoomDelta: Float,
    recenterNonce: Int,
    currentUserId: String,
    spots: List<DogParkSpot>,
    geolocatedProfiles: List<MapGeolocatedProfile>,
    liveParkCheckIns: List<DogWalkCheckIn>,
    collectiveWalks: List<CollectiveWalk>,
    favoriteSpotIds: Set<String>,
    selectedRoute: WalkRoute?,
    mapTargetFilter: MapTargetFilter,
    selectedProfileId: String?,
    selectedCheckInId: String?,
    selectedCollectiveWalkId: String?,
    activeParkCheckIn: DogWalkCheckIn?,
    onSelectSpot: (DogParkSpot) -> Unit,
    onSelectProfile: (DatingProfile) -> Unit,
    onSelectCheckIn: (DogWalkCheckIn) -> Unit,
    onSelectCollectiveWalk: (CollectiveWalk) -> Unit,
    dangerAlerts: List<DangerAlert>,
    selectedDangerId: String?,
    onSelectDanger: (DangerAlert) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    remember(context) {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            val osmBase = File(context.cacheDir, "osmdroid")
            val osmTiles = File(osmBase, "tiles")
            osmBase.mkdirs()
            osmTiles.mkdirs()
            osmdroidBasePath = osmBase
            osmdroidTileCache = osmTiles
        }
        true
    }

    val mapView = remember(context) {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setBuiltInZoomControls(false)
            isTilesScaledToDpi = true
            minZoomLevel = 4.5
            maxZoomLevel = 19.0
            controller.setZoom(initialZoom.toDouble())
            controller.setCenter(GeoPoint(userLatitude, userLongitude))
            setOnTouchListener { v, event ->
                val disallow = event.actionMasked != MotionEvent.ACTION_UP &&
                    event.actionMasked != MotionEvent.ACTION_CANCEL
                v.parent?.requestDisallowInterceptTouchEvent(disallow)
                false
            }
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    LaunchedEffect(userLatitude, userLongitude, recenterNonce) {
        val targetZoom = MapConfigHelper.initialZoomForCoordinates(userLatitude, userLongitude).toDouble()
        mapView.controller.animateTo(GeoPoint(userLatitude, userLongitude), targetZoom, 600L)
    }

    LaunchedEffect(zoomCommandNonce) {
        if (zoomCommandNonce > 0) {
            val nextZoom = (mapView.zoomLevelDouble + targetZoomDelta.toDouble()).coerceIn(4.5, 19.0)
            mapView.controller.setZoom(nextZoom)
        }
    }

    LaunchedEffect(selectedRoute?.id) {
        selectedRoute?.let { route ->
            mapView.controller.animateTo(
                GeoPoint(route.startLatitude, route.startLongitude),
                14.0,
                600L
            )
        }
    }

    AndroidView(
        factory = { mapView },
        update = { view ->
            view.overlays.clear()

            selectedRoute?.let { route ->
                val pts = if (route.waypoints.size > 1) {
                    route.waypoints.map { GeoPoint(it.first, it.second) }
                } else {
                    listOf(GeoPoint(route.startLatitude, route.startLongitude))
                }
                if (pts.size > 1) {
                    val polyline = OsmPolyline(view).apply {
                        setPoints(pts)
                        outlinePaint.color = android.graphics.Color.parseColor("#E65100")
                        outlinePaint.strokeWidth = 9f
                        outlinePaint.pathEffect = DashPathEffect(floatArrayOf(24f, 14f), 0f)
                    }
                    view.overlays.add(polyline)
                }
            }

            if (mapTargetFilter == MapTargetFilter.PARCS || mapTargetFilter == MapTargetFilter.TOUT) {
                spots.forEach { spot ->
                    val isFav = favoriteSpotIds.contains(spot.id)
                    val colorInt = if (isFav) android.graphics.Color.parseColor("#FF8F00") else spot.type.badgeColorHex.toInt()
                    val bmp = createCircularPinBitmap(
                        context = context,
                        fillColorInt = colorInt,
                        strokeColorInt = if (isFav) android.graphics.Color.parseColor("#FFE082") else android.graphics.Color.WHITE,
                        outerHaloColorInt = if (isFav) android.graphics.Color.argb(95, 255, 179, 0) else null,
                        sizeDp = if (isFav) 22f else 18f
                    )
                    val marker = OsmMarker(view).apply {
                        position = GeoPoint(spot.latitude, spot.longitude)
                        setAnchor(OsmMarker.ANCHOR_CENTER, OsmMarker.ANCHOR_CENTER)
                        icon = BitmapDrawable(context.resources, bmp)
                        title = "${spot.type.emoji} ${spot.name}"
                        snippet = spot.sector
                        setOnMarkerClickListener { m, _ ->
                            m.showInfoWindow()
                            onSelectSpot(spot)
                            true
                        }
                    }
                    view.overlays.add(marker)
                }
            }

            if (mapTargetFilter == MapTargetFilter.MAITRES || mapTargetFilter == MapTargetFilter.TOUT) {
                geolocatedProfiles.forEach { gp ->
                    val isSelected = selectedProfileId == gp.profile.id
                    val hasRibbon = gp.profile.dog.yellowRibbon != YellowRibbonStatus.TRES_SOCIABLE
                    val fillColor = if (hasRibbon) android.graphics.Color.parseColor("#FBC02D") else android.graphics.Color.parseColor("#FF5722")
                    val haloColor = when {
                        isSelected -> android.graphics.Color.argb(120, 255, 111, 0)
                        hasRibbon -> android.graphics.Color.argb(90, 255, 213, 79)
                        else -> android.graphics.Color.argb(70, 255, 87, 34)
                    }
                    val bmp = createCircularPinBitmap(
                        context = context,
                        fillColorInt = fillColor,
                        strokeColorInt = android.graphics.Color.WHITE,
                        outerHaloColorInt = haloColor,
                        sizeDp = if (isSelected) 28f else 22f
                    )
                    val marker = OsmMarker(view).apply {
                        position = GeoPoint(gp.latitude, gp.longitude)
                        setAnchor(OsmMarker.ANCHOR_CENTER, OsmMarker.ANCHOR_CENTER)
                        icon = BitmapDrawable(context.resources, bmp)
                        title = "${gp.profile.human.name} & ${gp.profile.dog.name}"
                        snippet = "${gp.profile.dog.displayBreed} • ${gp.profile.human.city}"
                        setOnMarkerClickListener { m, _ ->
                            m.showInfoWindow()
                            onSelectProfile(gp.profile)
                            true
                        }
                    }
                    view.overlays.add(marker)
                }
            }

            if (mapTargetFilter == MapTargetFilter.MEUTE || mapTargetFilter == MapTargetFilter.TOUT || mapTargetFilter == MapTargetFilter.CHECK_INS) {
                collectiveWalks.forEach { walk ->
                    val isSelected = selectedCollectiveWalkId == walk.id
                    val isParticipant = walk.registeredUserIds.contains(currentUserId) || walk.organizerId == currentUserId
                    val fillColor = if (isParticipant) android.graphics.Color.parseColor("#651FFF") else android.graphics.Color.parseColor("#7C4DFF")
                    val haloColor = android.graphics.Color.argb(if (isSelected) 130 else 80, 124, 77, 255)
                    val bmp = createCircularPinBitmap(
                        context = context,
                        fillColorInt = fillColor,
                        strokeColorInt = android.graphics.Color.WHITE,
                        outerHaloColorInt = haloColor,
                        sizeDp = if (isSelected) 28f else 24f
                    )
                    val marker = OsmMarker(view).apply {
                        position = GeoPoint(walk.latitude, walk.longitude)
                        setAnchor(OsmMarker.ANCHOR_CENTER, OsmMarker.ANCHOR_CENTER)
                        icon = BitmapDrawable(context.resources, bmp)
                        title = "🐕‍🦺 ${walk.title}"
                        snippet = "${walk.locationName} • ${walk.dateTimeDisplay}"
                        setOnMarkerClickListener { m, _ ->
                            m.showInfoWindow()
                            onSelectCollectiveWalk(walk)
                            true
                        }
                    }
                    view.overlays.add(marker)
                }
            }

            if (mapTargetFilter == MapTargetFilter.CHECK_INS || mapTargetFilter == MapTargetFilter.TOUT || mapTargetFilter == MapTargetFilter.PARCS) {
                liveParkCheckIns.forEach { checkIn ->
                    val isSelected = selectedCheckInId == checkIn.id
                    val isMyCheckIn = activeParkCheckIn?.id == checkIn.id
                    val fillColor = if (isMyCheckIn) android.graphics.Color.parseColor("#00C853") else android.graphics.Color.parseColor("#2E7D32")
                    val haloColor = android.graphics.Color.argb(if (isSelected) 135 else 85, 0, 230, 118)
                    val bmp = createCircularPinBitmap(
                        context = context,
                        fillColorInt = fillColor,
                        strokeColorInt = android.graphics.Color.WHITE,
                        outerHaloColorInt = haloColor,
                        sizeDp = if (isSelected) 30f else 25f
                    )
                    val marker = OsmMarker(view).apply {
                        position = GeoPoint(checkIn.latitude, checkIn.longitude)
                        setAnchor(OsmMarker.ANCHOR_CENTER, OsmMarker.ANCHOR_CENTER)
                        icon = BitmapDrawable(context.resources, bmp)
                        title = "🟢 ${checkIn.dogName} (${checkIn.dogBreed})"
                        snippet = "${checkIn.humanName} • ${checkIn.parkName}"
                        setOnMarkerClickListener { m, _ ->
                            m.showInfoWindow()
                            onSelectCheckIn(checkIn)
                            true
                        }
                    }
                    view.overlays.add(marker)
                }
            }

            if (mapTargetFilter == MapTargetFilter.DANGERS || mapTargetFilter == MapTargetFilter.TOUT || mapTargetFilter == MapTargetFilter.PARCS) {
                val activeDangers = dangerAlerts.filter { !it.isResolved && it.latitude != 0.0 && it.longitude != 0.0 }
                // 1. Cercles de périmètre de prudence (sous les marqueurs pour garder les clics libres)
                activeDangers.forEach { alert ->
                    val isSevere = alert.type == DangerType.CHENILLES_PROCESSIONNAIRES ||
                        alert.type == DangerType.CYANOBACTERIES ||
                        alert.type == DangerType.APPAATS_SUSPECTS
                    val perimeterRadiusMeters = if (isSevere) 260.0 else 180.0
                    val strokeColorInt = android.graphics.Color.parseColor(if (isSevere) "#D32F2F" else "#EF6C00")
                    val fillColorInt = if (isSevere) {
                        android.graphics.Color.argb(52, 211, 47, 47)
                    } else {
                        android.graphics.Color.argb(46, 239, 108, 0)
                    }
                    val polygon = OsmPolygon(view).apply {
                        points = OsmPolygon.pointsAsCircle(GeoPoint(alert.latitude, alert.longitude), perimeterRadiusMeters)
                        outlinePaint.color = strokeColorInt
                        outlinePaint.strokeWidth = 4f
                        outlinePaint.pathEffect = DashPathEffect(floatArrayOf(16f, 10f), 0f)
                        fillPaint.color = fillColorInt
                        title = "⚠️ Périmètre de prudence (${perimeterRadiusMeters.toInt()} m)"
                        snippet = alert.title
                        setOnClickListener { _, _, _ ->
                            onSelectDanger(alert)
                            true
                        }
                    }
                    view.overlays.add(polygon)
                }

                // 2. Marqueurs ⚠️ cliquables au centre de chaque alerte
                activeDangers.forEach { alert ->
                    val isSelected = selectedDangerId == alert.id
                    val isSevere = alert.type == DangerType.CHENILLES_PROCESSIONNAIRES ||
                        alert.type == DangerType.CYANOBACTERIES ||
                        alert.type == DangerType.APPAATS_SUSPECTS
                    val dangerBmp = createDangerPinBitmap(
                        context = context,
                        fillColorInt = android.graphics.Color.parseColor(if (isSevere) "#D32F2F" else "#EF6C00"),
                        sizeDp = if (isSelected) 34f else 28f
                    )
                    val dangerMarker = OsmMarker(view).apply {
                        position = GeoPoint(alert.latitude, alert.longitude)
                        setAnchor(OsmMarker.ANCHOR_CENTER, OsmMarker.ANCHOR_CENTER)
                        icon = BitmapDrawable(context.resources, dangerBmp)
                        title = "⚠️ ${alert.type.emoji} ${alert.title}"
                        snippet = "${alert.sector} • ${alert.confirmationsCount} confirmation(s)"
                        setOnMarkerClickListener { m, _ ->
                            m.showInfoWindow()
                            onSelectDanger(alert)
                            true
                        }
                    }
                    view.overlays.add(dangerMarker)
                }
            }

            val userBmp = createCircularPinBitmap(
                context = context,
                fillColorInt = android.graphics.Color.parseColor("#2979FF"),
                strokeColorInt = android.graphics.Color.WHITE,
                outerHaloColorInt = android.graphics.Color.argb(80, 25, 118, 210),
                sizeDp = 26f
            )
            val userMarker = OsmMarker(view).apply {
                position = GeoPoint(userLatitude, userLongitude)
                setAnchor(OsmMarker.ANCHOR_CENTER, OsmMarker.ANCHOR_CENTER)
                icon = BitmapDrawable(context.resources, userBmp)
                title = "🔵 Votre position"
            }
            view.overlays.add(userMarker)

            view.invalidate()
        },
        modifier = Modifier
            .fillMaxSize()
            .testTag("osm_map_view")
    )
}

private fun createDangerPinBitmap(
    context: Context,
    fillColorInt: Int,
    sizeDp: Float = 28f
): Bitmap {
    val density = context.resources.displayMetrics.density
    val px = (sizeDp * density).toInt().coerceAtLeast(24)
    val bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = px / 2f
    val cy = px / 2f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Halo d'alerte externe
    paint.style = Paint.Style.FILL
    paint.color = android.graphics.Color.argb(95, 211, 47, 47)
    canvas.drawCircle(cx, cy, px * 0.48f, paint)

    // Triangle d'avertissement
    val path = android.graphics.Path().apply {
        moveTo(cx, px * 0.14f)
        lineTo(px * 0.86f, px * 0.82f)
        lineTo(px * 0.14f, px * 0.82f)
        close()
    }
    paint.color = fillColorInt
    canvas.drawPath(path, paint)

    paint.style = Paint.Style.STROKE
    paint.color = android.graphics.Color.WHITE
    paint.strokeWidth = (2.2f * density).coerceAtLeast(2f)
    canvas.drawPath(path, paint)

    // Point d'exclamation blanc centré
    paint.style = Paint.Style.FILL
    paint.color = android.graphics.Color.WHITE
    paint.textAlign = Paint.Align.CENTER
    paint.textSize = px * 0.42f
    paint.isFakeBoldText = true
    canvas.drawText("!", cx, px * 0.72f, paint)

    return bitmap
}

private fun createCircularPinBitmap(
    context: Context,
    fillColorInt: Int,
    strokeColorInt: Int,
    outerHaloColorInt: Int? = null,
    sizeDp: Float = 22f
): Bitmap {
    val density = context.resources.displayMetrics.density
    val px = (sizeDp * density).toInt().coerceAtLeast(16)
    val bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = px / 2f
    val cy = px / 2f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    if (outerHaloColorInt != null) {
        paint.style = Paint.Style.FILL
        paint.color = outerHaloColorInt
        canvas.drawCircle(cx, cy, px * 0.48f, paint)
    }

    val coreRadius = if (outerHaloColorInt != null) px * 0.30f else px * 0.38f
    paint.style = Paint.Style.FILL
    paint.color = fillColorInt
    canvas.drawCircle(cx, cy, coreRadius, paint)

    paint.style = Paint.Style.STROKE
    paint.color = strokeColorInt
    paint.strokeWidth = (2.2f * density).coerceAtLeast(2f)
    canvas.drawCircle(cx, cy, coreRadius, paint)

    return bitmap
}
