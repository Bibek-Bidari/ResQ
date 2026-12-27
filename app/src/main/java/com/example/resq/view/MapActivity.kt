package com.example.resq.view

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.resq.R
import com.example.resq.model.MapMarkerItem
import com.example.resq.model.MapStateModel
import com.example.resq.repository.MapRepositoryImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.MapViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.*
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import java.util.Locale
import kotlin.math.roundToInt

private const val OPENFREEMAP_STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"

private const val USER_LOCATION_SOURCE_ID = "resq-user-location-source"
private const val USER_LOCATION_HALO_LAYER_ID = "resq-user-location-halo-layer"
private const val USER_LOCATION_DOT_LAYER_ID = "resq-user-location-dot-layer"

private const val MARKERS_SOURCE_ID = "resq-markers-source"
private const val MARKERS_LAYER_ID = "resq-markers-layer"

private const val SELECTED_POINT_SOURCE_ID = "resq-selected-point-source"
private const val SELECTED_POINT_LAYER_ID = "resq-selected-point-layer"

private const val ICON_POLICE = "resq-icon-police"
private const val ICON_POLICE_SELECTED = "resq-icon-police-selected"
private const val ICON_AMBULANCE = "resq-icon-ambulance"
private const val ICON_AMBULANCE_SELECTED = "resq-icon-ambulance-selected"
private const val ICON_HOSPITAL = "resq-icon-hospital"
private const val ICON_HOSPITAL_SELECTED = "resq-icon-hospital-selected"
private const val ICON_ALERT = "resq-icon-alert"
private const val ICON_ALERT_SELECTED = "resq-icon-alert-selected"
private const val ICON_SELECTED_LOCATION = "resq-icon-selected-location"

private val ResqNavy = Color(0xFF10264A)
private val ResqNavySecondary = Color(0xFF233B63)
private val ResqRed = Color(0xFFE31B32)
private val ResqBackground = Color(0xFFF5F8FC)

private const val HEX_NAVY = "#10264A"
private const val HEX_RED = "#E31B32"
private const val HEX_ORANGE = "#C2410C"

class MapActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        val pickForReport = intent.getBooleanExtra("PICK_FOR_REPORT", false)
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqBackground
                ) {
                    MapScreen(
                        pickForReport = pickForReport,
                        onConfirmReportLocation = { latLng ->
                            val resultIntent = Intent().apply {
                                putExtra("PICKED_LAT", latLng.latitude)
                                putExtra("PICKED_LNG", latLng.longitude)
                                putExtra(
                                    "PICKED_ADDRESS",
                                    String.format(
                                        Locale.US,
                                        "Pinned Location (%.4f, %.4f)",
                                        latLng.latitude,
                                        latLng.longitude
                                    )
                                )
                            }
                            setResult(Activity.RESULT_OK, resultIntent)
                            finish()
                        },
                        onNavigateToHome = {
                            val intent = Intent(this, DashboardActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            }
                            startActivity(intent)
                            finish()
                        },
                        onNavigateToSettings = {
                            val intent = Intent(this, SettingsActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MapScreen(
    viewModel: MapViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { MapViewModel(MapRepositoryImpl()) }.getOrNull()
    },
    pickForReport: Boolean = false,
    onConfirmReportLocation: ((LatLng) -> Unit)? = null,
    onNavigateToHome: (() -> Unit)? = null,
    onNavigateToSettings: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val density = LocalDensity.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var mapState by remember { mutableStateOf(MapStateModel()) }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedMarkerId by remember { mutableStateOf<String?>("a1") }
    var selectedMapPoint by remember { mutableStateOf<LatLng?>(null) }
    var selectedTab by remember { mutableIntStateOf(2) } // Index 2 = Map
    var latestGpsCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var hasLocationPermission by remember {
        mutableStateOf(isPreview || hasAnyLocationPermission(context))
    }

    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var activeStyle by remember { mutableStateOf<Style?>(null) }
    var isMapLoading by remember { mutableStateOf(!isPreview) }
    var mapLoadError by remember { mutableStateOf<String?>(null) }
    var styleReloadKey by remember { mutableIntStateOf(0) }

    val fusedLocationClient = remember(context, isPreview) {
        if (isPreview) null else LocationServices.getFusedLocationProviderClient(context)
    }

    val animateMapTo: (Double, Double, Double?) -> Unit = { lat, lng, zoom ->
        val map = mapLibreMap
        if (map != null) {
            val update = if (zoom != null) {
                CameraUpdateFactory.newLatLngZoom(LatLng(lat, lng), zoom)
            } else {
                CameraUpdateFactory.newLatLng(LatLng(lat, lng))
            }
            map.animateCamera(update, 450)
        }
    }

    val applyLocationToState: (Double, Double, Boolean) -> Unit = { lat, lng, animateCamera ->
        latestGpsCoords = lat to lng
        val currentMarkers = mapState.markers
        val updatedMarkers = if (currentMarkers.isNotEmpty()) {
            viewModel?.recalculateMarkerDistances(lat, lng, currentMarkers) ?: currentMarkers
        } else {
            currentMarkers
        }
        mapState = mapState.copy(
            userLatitude = lat,
            userLongitude = lng,
            userLocationName = "Current Location",
            markers = updatedMarkers
        )
        if (animateCamera) {
            animateMapTo(lat, lng, 15.0)
        }
    }

    val requestFreshLocation: (Boolean) -> Unit = { animateCamera ->
        if (!isPreview && fusedLocationClient != null && hasAnyLocationPermission(context)) {
            fetchCurrentGpsLocation(
                fusedLocationClient = fusedLocationClient,
                onSuccess = { lat, lng ->
                    applyLocationToState(lat, lng, animateCamera)
                },
                onFallback = {
                    if (animateCamera) {
                        animateMapTo(mapState.userLatitude, mapState.userLongitude, 14.5)
                        Toast.makeText(
                            context,
                            "Showing ${mapState.userLocationName}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) {
            requestFreshLocation(true)
        } else {
            Toast.makeText(
                context,
                "Location permission denied. Showing Kathmandu center.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LaunchedEffect(Unit) {
        viewModel?.getMapData { success, model, _ ->
            if (success) {
                val gps = latestGpsCoords
                val resolvedLat = gps?.first ?: model.userLatitude
                val resolvedLng = gps?.second ?: model.userLongitude
                val resolvedMarkers = if (gps != null) {
                    viewModel.recalculateMarkerDistances(resolvedLat, resolvedLng, model.markers)
                } else {
                    model.markers
                }
                mapState = model.copy(
                    userLatitude = resolvedLat,
                    userLongitude = resolvedLng,
                    markers = resolvedMarkers
                )
                if (selectedMapPoint == null) {
                    val currentValid = resolvedMarkers.any { it.id == selectedMarkerId }
                    if (!currentValid) {
                        selectedMarkerId = model.selectedMarkerId ?: resolvedMarkers.firstOrNull()?.id
                    }
                }
                if (!isPreview && gps == null) {
                    mapLibreMap?.moveCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(resolvedLat, resolvedLng),
                            14.2
                        )
                    )
                }
            }
        }

        if (!isPreview) {
            if (hasAnyLocationPermission(context)) {
                hasLocationPermission = true
                requestFreshLocation(false)
            } else {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    val policeCount = mapState.markers.count { it.category.equals("Police", ignoreCase = true) }
    val ambulanceCount = mapState.markers.count { it.category.equals("Ambulance", ignoreCase = true) }
    val alertCount = mapState.markers.count { it.category.equals("Alert", ignoreCase = true) }

    val filteredMarkers = remember(mapState.markers, selectedCategory) {
        mapState.markers.filter { marker ->
            when (selectedCategory) {
                "Police" -> marker.category.equals("Police", ignoreCase = true)
                "Ambulance" -> marker.category.equals("Ambulance", ignoreCase = true)
                "Alert" -> marker.category.equals("Alert", ignoreCase = true)
                "Hospital" -> marker.category.equals("Hospital", ignoreCase = true)
                else -> true
            }
        }
    }

    val selectedMarker = if (selectedMapPoint == null) {
        mapState.markers.find { it.id == selectedMarkerId } ?: filteredMarkers.firstOrNull()
    } else {
        null
    }

    val currentFilteredMarkers by rememberUpdatedState(filteredMarkers)
    val currentActiveStyle by rememberUpdatedState(activeStyle)

    // Keep MapLibre GeoJSON sources synchronized with reactive Compose state
    LaunchedEffect(filteredMarkers, selectedMarker?.id, activeStyle) {
        val style = activeStyle ?: return@LaunchedEffect
        updateMarkersSource(style, filteredMarkers, selectedMarker?.id)
    }

    LaunchedEffect(mapState.userLatitude, mapState.userLongitude, activeStyle) {
        val style = activeStyle ?: return@LaunchedEffect
        updateUserLocationSource(style, mapState.userLatitude, mapState.userLongitude)
    }

    LaunchedEffect(selectedMapPoint, activeStyle) {
        val style = activeStyle ?: return@LaunchedEffect
        updateSelectedPointSource(style, selectedMapPoint)
    }

    Scaffold(
        topBar = {
            // Dark Navy Header matching ResQ & Figma "Kathmandu Safety Map"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ResqNavy)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kathmandu Safety Map",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    )

                    Button(
                        onClick = {
                            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:100")
                            }
                            context.startActivity(dialIntent)
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ResqRed,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Call 100",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Call 100",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Filter Tabs Row matching Figma
                val filterTabs = listOf(
                    "All" to "All Services",
                    "Police" to "Police ($policeCount)",
                    "Ambulance" to "Ambulances ($ambulanceCount)",
                    "Alert" to "Alerts ($alertCount)"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    filterTabs.forEach { (categoryKey, label) ->
                        val isSelected = selectedCategory == categoryKey
                        Surface(
                            onClick = {
                                selectedCategory = categoryKey
                                selectedMapPoint = null
                                val matching = mapState.markers.filter {
                                    categoryKey == "All" || it.category.equals(categoryKey, ignoreCase = true)
                                }
                                val nearest = matching.minByOrNull { it.distanceKm } ?: matching.firstOrNull()
                                if (nearest != null) {
                                    selectedMarkerId = nearest.id
                                    animateMapTo(nearest.latitude, nearest.longitude, 15.0)
                                    if (categoryKey.equals("Police", ignoreCase = true)) {
                                        Toast.makeText(
                                            context,
                                            "Nearest Police Station: ${nearest.name} (${nearest.distanceKm} km)",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            shape = CircleShape,
                            color = if (isSelected) Color.White else ResqNavySecondary
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) ResqNavy else Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            DashboardBottomNavBar(
                selectedTab = selectedTab,
                onTabSelected = { tabIndex ->
                    selectedTab = tabIndex
                    when (tabIndex) {
                        0 -> {
                            onNavigateToHome?.invoke() ?: run {
                                val intent = Intent(context, DashboardActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                }
                                context.startActivity(intent)
                                (context as? ComponentActivity)?.finish()
                            }
                        }
                        1 -> {
                            context.startActivity(Intent(context, MyReportsActivity::class.java))
                            (context as? ComponentActivity)?.finish()
                        }
                        3 -> {
                            context.startActivity(Intent(context, SupportActivity::class.java))
                            (context as? ComponentActivity)?.finish()
                        }
                        4 -> {
                            onNavigateToSettings?.invoke() ?: run {
                                val intent = Intent(context, SettingsActivity::class.java)
                                context.startActivity(intent)
                                (context as? ComponentActivity)?.finish()
                            }
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ResqBackground)
        ) {
            if (isPreview) {
                MapPreviewBackdrop()
            } else {
                val mapView = remember(context) {
                    MapLibre.getInstance(context.applicationContext)
                    MapView(context).apply {
                        onCreate(null)
                    }
                }

                DisposableEffect(lifecycleOwner, mapView) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_START -> mapView.onStart()
                            Lifecycle.Event.ON_RESUME -> mapView.onResume()
                            Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                            Lifecycle.Event.ON_STOP -> mapView.onStop()
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                        mapView.onStart()
                    }
                    if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                        mapView.onResume()
                    }
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                        mapView.onPause()
                        mapView.onStop()
                        mapView.onDestroy()
                    }
                }

                LaunchedEffect(mapView, styleReloadKey) {
                    isMapLoading = true
                    mapLoadError = null

                    mapView.addOnDidFailLoadingMapListener { errorMessage ->
                        isMapLoading = false
                        mapLoadError = errorMessage.ifBlank {
                            "Unable to load OpenFreeMap tiles. Check your internet connection."
                        }
                    }

                    mapView.getMapAsync { map ->
                        mapLibreMap = map

                        val attributionBottomPx = with(density) { 112.dp.roundToPx() }
                        val attributionStartPx = with(density) { 12.dp.roundToPx() }
                        val compassTopPx = with(density) { 148.dp.roundToPx() }
                        val compassEndPx = with(density) { 12.dp.roundToPx() }

                        map.uiSettings.apply {
                            isZoomGesturesEnabled = true
                            isScrollGesturesEnabled = true
                            isRotateGesturesEnabled = true
                            isTiltGesturesEnabled = true
                            isCompassEnabled = true
                            isAttributionEnabled = true
                            isLogoEnabled = false
                            setAttributionMargins(attributionStartPx, 0, 0, attributionBottomPx)
                            setCompassMargins(0, compassTopPx, compassEndPx, 0)
                        }

                        if (map.cameraPosition.target == null || map.cameraPosition.zoom < 2.0) {
                            map.cameraPosition = CameraPosition.Builder()
                                .target(LatLng(mapState.userLatitude, mapState.userLongitude))
                                .zoom(14.2)
                                .build()
                        }

                        map.addOnMapClickListener { latLng ->
                            val screenPoint = map.projection.toScreenLocation(latLng)
                            val hitBox = RectF(
                                screenPoint.x - 28f,
                                screenPoint.y - 28f,
                                screenPoint.x + 28f,
                                screenPoint.y + 28f
                            )
                            val hitFeatures = map.queryRenderedFeatures(hitBox, MARKERS_LAYER_ID)
                            if (hitFeatures.isNotEmpty()) {
                                val clickedId = hitFeatures.first().getStringProperty("id")
                                val matched = currentFilteredMarkers.find { it.id == clickedId }
                                if (matched != null) {
                                    selectedMapPoint = null
                                    selectedMarkerId = matched.id
                                    map.animateCamera(
                                        CameraUpdateFactory.newLatLng(
                                            LatLng(matched.latitude, matched.longitude)
                                        ),
                                        350
                                    )
                                    return@addOnMapClickListener true
                                }
                            }

                            // Allow selecting any location by tapping directly on the map
                            selectedMapPoint = latLng
                            selectedMarkerId = null
                            if (currentActiveStyle != null) {
                                map.animateCamera(CameraUpdateFactory.newLatLng(latLng), 300)
                            }
                            true
                        }

                        map.setStyle(Style.Builder().fromUri(OPENFREEMAP_STYLE_URL)) { style ->
                            activeStyle = style
                            isMapLoading = false
                            mapLoadError = null

                            registerResqMarkerBitmaps(context, style)
                            setupMapLayers(style)
                            updateUserLocationSource(style, mapState.userLatitude, mapState.userLongitude)
                            updateMarkersSource(style, currentFilteredMarkers, selectedMarker?.id)
                            updateSelectedPointSource(style, selectedMapPoint)
                        }
                    }
                }

                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Top-Left Legend Pill ("Hospital" & "Police station") matching Figma
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 12.dp, top = 12.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.clickable {
                            selectedMapPoint = null
                            selectedCategory = if (selectedCategory == "Hospital") "All" else "Hospital"
                            val firstHospital = mapState.markers.firstOrNull {
                                selectedCategory == "All" || it.category.equals("Hospital", ignoreCase = true)
                            }
                            if (firstHospital != null) {
                                selectedMarkerId = firstHospital.id
                                animateMapTo(firstHospital.latitude, firstHospital.longitude, 14.5)
                            }
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(ResqRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MedicalServices,
                                contentDescription = "Hospital Legend",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Hospital",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedCategory == "Hospital") ResqRed else ResqNavy
                        )
                    }

                    Row(
                        modifier = Modifier.clickable {
                            selectedMapPoint = null
                            selectedCategory = if (selectedCategory == "Police") "All" else "Police"
                            val firstPolice = mapState.markers.firstOrNull {
                                selectedCategory == "All" || it.category.equals("Police", ignoreCase = true)
                            }
                            if (firstPolice != null) {
                                selectedMarkerId = firstPolice.id
                                animateMapTo(firstPolice.latitude, firstPolice.longitude, 14.5)
                            }
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(ResqNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Police Legend",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Police station",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedCategory == "Police") ResqRed else ResqNavy
                        )
                    }
                }
            }

            // Loading / Error indicator pill below legend when loading or on network error
            if (isMapLoading) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 12.dp, top = 58.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = ResqRed
                        )
                        Text(
                            text = "Loading OpenFreeMap...",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = ResqNavy
                        )
                    }
                }
            } else if (mapLoadError != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 16.dp, vertical = 60.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFFF1F2),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Map Load Error",
                            tint = ResqRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = mapLoadError ?: "Map unavailable offline",
                            fontSize = 11.sp,
                            color = ResqNavy,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Retry",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ResqRed,
                            modifier = Modifier.clickable {
                                styleReloadKey++
                            }
                        )
                    }
                }
            }

            // Top-Right Controls: GPS Recenter & Zoom (+/-) Pill matching Figma
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 12.dp, top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    onClick = {
                        selectedMapPoint = null
                        if (hasAnyLocationPermission(context)) {
                            requestFreshLocation(true)
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.MyLocation,
                            contentDescription = "Recenter Location",
                            tint = ResqNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    shadowElevation = 4.dp,
                    modifier = Modifier.width(42.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .clickable {
                                    mapLibreMap?.animateCamera(CameraUpdateFactory.zoomIn(), 250)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Zoom In",
                                tint = ResqNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        HorizontalDivider(color = Color(0xFFE2E8F0))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .clickable {
                                    mapLibreMap?.animateCamera(CameraUpdateFactory.zoomOut(), 250)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Zoom Out",
                                tint = ResqNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Pick-on-Map Instruction Banner
            if (pickForReport && selectedMapPoint == null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 12.dp, top = 12.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = ResqNavy,
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = "Tap map to pick incident location",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            // Bottom Floating Card: either Tapped Map Location or Selected Emergency Service
            val tappedPoint = selectedMapPoint
            if (tappedPoint != null) {
                val distanceFromUserKm = remember(tappedPoint, mapState.userLatitude, mapState.userLongitude) {
                    calculateDistanceKm(
                        mapState.userLatitude,
                        mapState.userLongitude,
                        tappedPoint.latitude,
                        tappedPoint.longitude
                    )
                }
                SelectedMapPointCard(
                    latLng = tappedPoint,
                    distanceKm = distanceFromUserKm,
                    actionLabel = if (pickForReport) "Confirm" else "Request",
                    onPrimaryAction = {
                        if (pickForReport && onConfirmReportLocation != null) {
                            onConfirmReportLocation(tappedPoint)
                        } else {
                            val intent = Intent(context, RequestAmbulanceActivity::class.java).apply {
                                putExtra(
                                    "PICKUP_ADDRESS",
                                    String.format(
                                        Locale.US,
                                        "Pinned Location (%.4f, %.4f)",
                                        tappedPoint.latitude,
                                        tappedPoint.longitude
                                    )
                                )
                            }
                            context.startActivity(intent)
                        }
                    },
                    onDismiss = {
                        selectedMapPoint = null
                        if (selectedMarkerId == null) {
                            selectedMarkerId = filteredMarkers.firstOrNull()?.id
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                )
            } else if (selectedMarker != null) {
                FigmaBottomMarkerCard(
                    marker = selectedMarker,
                    onActionClick = {
                        when {
                            selectedMarker.category.equals("Ambulance", ignoreCase = true) -> {
                                val intent = Intent(context, RequestAmbulanceActivity::class.java).apply {
                                    putExtra("AMBULANCE_UNIT", selectedMarker.name)
                                    putExtra("PICKUP_ADDRESS", selectedMarker.address)
                                }
                                context.startActivity(intent)
                            }
                            selectedMarker.category.equals("Alert", ignoreCase = true) -> {
                                val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:${selectedMarker.phone}")
                                }
                                context.startActivity(dialIntent)
                            }
                            else -> {
                                val navUri = Uri.parse(
                                    "google.navigation:q=${selectedMarker.latitude},${selectedMarker.longitude}&mode=d"
                                )
                                val mapIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
                                    setPackage("com.google.android.apps.maps")
                                }
                                try {
                                    context.startActivity(mapIntent)
                                } catch (_: Exception) {
                                    val geoUri = Uri.parse(
                                        "geo:${selectedMarker.latitude},${selectedMarker.longitude}?q=${
                                            Uri.encode("${selectedMarker.name}, ${selectedMarker.address}")
                                        }"
                                    )
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
                                    } catch (_: Exception) {
                                        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                            data = Uri.parse("tel:${selectedMarker.phone}")
                                        }
                                        context.startActivity(dialIntent)
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }
        }
    }
}

private fun setupMapLayers(style: Style) {
    if (style.getSource(USER_LOCATION_SOURCE_ID) == null) {
        style.addSource(GeoJsonSource(USER_LOCATION_SOURCE_ID))
    }
    if (style.getLayer(USER_LOCATION_HALO_LAYER_ID) == null) {
        style.addLayer(
            CircleLayer(USER_LOCATION_HALO_LAYER_ID, USER_LOCATION_SOURCE_ID).withProperties(
                circleRadius(18f),
                circleColor(android.graphics.Color.parseColor("#3B82F6")),
                circleOpacity(0.25f),
                circlePitchAlignment(Property.CIRCLE_PITCH_ALIGNMENT_MAP)
            )
        )
    }
    if (style.getLayer(USER_LOCATION_DOT_LAYER_ID) == null) {
        style.addLayer(
            CircleLayer(USER_LOCATION_DOT_LAYER_ID, USER_LOCATION_SOURCE_ID).withProperties(
                circleRadius(7.5f),
                circleColor(android.graphics.Color.parseColor("#2563EB")),
                circleStrokeColor(android.graphics.Color.WHITE),
                circleStrokeWidth(2.5f),
                circlePitchAlignment(Property.CIRCLE_PITCH_ALIGNMENT_MAP)
            )
        )
    }

    if (style.getSource(MARKERS_SOURCE_ID) == null) {
        style.addSource(GeoJsonSource(MARKERS_SOURCE_ID))
    }
    if (style.getLayer(MARKERS_LAYER_ID) == null) {
        style.addLayer(
            SymbolLayer(MARKERS_LAYER_ID, MARKERS_SOURCE_ID).withProperties(
                iconImage(Expression.get("icon")),
                iconAllowOverlap(true),
                iconIgnorePlacement(true),
                textField(Expression.get("name")),
                textFont(arrayOf("Noto Sans Bold")),
                textSize(11f),
                textOffset(arrayOf(0f, 1.85f)),
                textAnchor(Property.TEXT_ANCHOR_TOP),
                textColor(Expression.get("textColor")),
                textHaloColor(android.graphics.Color.WHITE),
                textHaloWidth(2.2f),
                textOptional(true),
                textAllowOverlap(false)
            )
        )
    }

    if (style.getSource(SELECTED_POINT_SOURCE_ID) == null) {
        style.addSource(GeoJsonSource(SELECTED_POINT_SOURCE_ID))
    }
    if (style.getLayer(SELECTED_POINT_LAYER_ID) == null) {
        style.addLayer(
            SymbolLayer(SELECTED_POINT_LAYER_ID, SELECTED_POINT_SOURCE_ID).withProperties(
                iconImage(ICON_SELECTED_LOCATION),
                iconAllowOverlap(true),
                iconIgnorePlacement(true),
                iconAnchor(Property.ICON_ANCHOR_BOTTOM)
            )
        )
    }
}

private fun updateUserLocationSource(style: Style, lat: Double, lng: Double) {
    val source = style.getSourceAs<GeoJsonSource>(USER_LOCATION_SOURCE_ID) ?: return
    val feature = Feature.fromGeometry(Point.fromLngLat(lng, lat))
    source.setGeoJson(FeatureCollection.fromFeature(feature))
}

private fun updateSelectedPointSource(style: Style, selectedPoint: LatLng?) {
    val source = style.getSourceAs<GeoJsonSource>(SELECTED_POINT_SOURCE_ID) ?: return
    if (selectedPoint == null) {
        source.setGeoJson(FeatureCollection.fromFeatures(emptyArray()))
    } else {
        val feature = Feature.fromGeometry(
            Point.fromLngLat(selectedPoint.longitude, selectedPoint.latitude)
        )
        source.setGeoJson(FeatureCollection.fromFeature(feature))
    }
}

private fun updateMarkersSource(
    style: Style,
    markers: List<MapMarkerItem>,
    selectedMarkerId: String?
) {
    val source = style.getSourceAs<GeoJsonSource>(MARKERS_SOURCE_ID) ?: return
    val ordered = markers.sortedBy { if (it.id == selectedMarkerId) 1 else 0 }
    val features = ordered.map { marker ->
        val isSelected = marker.id == selectedMarkerId
        val iconKey = when {
            marker.category.equals("Police", ignoreCase = true) ->
                if (isSelected) ICON_POLICE_SELECTED else ICON_POLICE
            marker.category.equals("Ambulance", ignoreCase = true) ->
                if (isSelected) ICON_AMBULANCE_SELECTED else ICON_AMBULANCE
            marker.category.equals("Alert", ignoreCase = true) ->
                if (isSelected) ICON_ALERT_SELECTED else ICON_ALERT
            else ->
                if (isSelected) ICON_HOSPITAL_SELECTED else ICON_HOSPITAL
        }
        val textColorHex = when {
            marker.category.equals("Police", ignoreCase = true) -> HEX_NAVY
            marker.category.equals("Alert", ignoreCase = true) -> HEX_ORANGE
            else -> HEX_RED
        }
        Feature.fromGeometry(Point.fromLngLat(marker.longitude, marker.latitude)).apply {
            addStringProperty("id", marker.id)
            addStringProperty("name", marker.name)
            addStringProperty("category", marker.category)
            addStringProperty("icon", iconKey)
            addStringProperty("textColor", textColorHex)
        }
    }
    source.setGeoJson(FeatureCollection.fromFeatures(features))
}

private fun registerResqMarkerBitmaps(context: Context, style: Style) {
    val density = context.resources.displayMetrics.density
    val navyInt = android.graphics.Color.parseColor(HEX_NAVY)
    val redInt = android.graphics.Color.parseColor(HEX_RED)
    val orangeInt = android.graphics.Color.parseColor("#EA580C")

    style.addImage(ICON_POLICE, createCircleMarkerBitmap(density, navyInt, "Police", false))
    style.addImage(ICON_POLICE_SELECTED, createCircleMarkerBitmap(density, navyInt, "Police", true))
    style.addImage(ICON_AMBULANCE, createCircleMarkerBitmap(density, redInt, "Ambulance", false))
    style.addImage(ICON_AMBULANCE_SELECTED, createCircleMarkerBitmap(density, redInt, "Ambulance", true))
    style.addImage(ICON_HOSPITAL, createCircleMarkerBitmap(density, redInt, "Hospital", false))
    style.addImage(ICON_HOSPITAL_SELECTED, createCircleMarkerBitmap(density, redInt, "Hospital", true))
    style.addImage(ICON_ALERT, createCircleMarkerBitmap(density, orangeInt, "Alert", false))
    style.addImage(ICON_ALERT_SELECTED, createCircleMarkerBitmap(density, orangeInt, "Alert", true))
    style.addImage(ICON_SELECTED_LOCATION, createDroppedPinBitmap(density, navyInt, redInt))
}

private fun createCircleMarkerBitmap(
    density: Float,
    fillColorInt: Int,
    category: String,
    isSelected: Boolean
): Bitmap {
    val dpSize = if (isSelected) 40f else 34f
    val pxSize = (dpSize * density).roundToInt().coerceAtLeast(36)
    val bitmap = Bitmap.createBitmap(pxSize, pxSize, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val center = pxSize / 2f
    val borderWidth = if (isSelected) 3f * density else 2.2f * density
    val radius = center - borderWidth - 1.5f * density

    // Shadow halo
    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(48, 16, 38, 74)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(center, center + 1f * density, radius + borderWidth * 0.6f, shadowPaint)

    // Outer white ring
    val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawCircle(center, center, radius + borderWidth, ringPaint)

    // Inner colored badge
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillColorInt
        style = Paint.Style.FILL
    }
    canvas.drawCircle(center, center, radius, fillPaint)

    val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }

    val glyphScale = radius * 0.56f
    when (category) {
        "Police" -> {
            val shieldPath = AndroidPath().apply {
                moveTo(center, center - glyphScale)
                lineTo(center + glyphScale * 0.85f, center - glyphScale * 0.55f)
                lineTo(center + glyphScale * 0.72f, center + glyphScale * 0.25f)
                cubicTo(
                    center + glyphScale * 0.5f, center + glyphScale * 0.7f,
                    center + glyphScale * 0.15f, center + glyphScale * 0.9f,
                    center, center + glyphScale
                )
                cubicTo(
                    center - glyphScale * 0.15f, center + glyphScale * 0.9f,
                    center - glyphScale * 0.5f, center + glyphScale * 0.7f,
                    center - glyphScale * 0.72f, center + glyphScale * 0.25f
                )
                lineTo(center - glyphScale * 0.85f, center - glyphScale * 0.55f)
                close()
            }
            canvas.drawPath(shieldPath, whitePaint)
            val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fillColorInt
                style = Paint.Style.FILL
            }
            canvas.drawCircle(center, center - glyphScale * 0.05f, glyphScale * 0.22f, starPaint)
        }

        "Ambulance" -> {
            val barLong = glyphScale * 1.1f
            val barThick = glyphScale * 0.42f
            canvas.drawRoundRect(
                RectF(center - barLong / 2f, center - barThick / 2f, center + barLong / 2f, center + barThick / 2f),
                2f * density,
                2f * density,
                whitePaint
            )
            canvas.drawRoundRect(
                RectF(center - barThick / 2f, center - barLong / 2f, center + barThick / 2f, center + barLong / 2f),
                2f * density,
                2f * density,
                whitePaint
            )
        }

        "Alert" -> {
            val triPath = AndroidPath().apply {
                moveTo(center, center - glyphScale * 0.9f)
                lineTo(center + glyphScale * 0.92f, center + glyphScale * 0.75f)
                lineTo(center - glyphScale * 0.92f, center + glyphScale * 0.75f)
                close()
            }
            canvas.drawPath(triPath, whitePaint)
            val markPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fillColorInt
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(
                RectF(center - 1.2f * density, center - glyphScale * 0.35f, center + 1.2f * density, center + glyphScale * 0.25f),
                1f * density,
                1f * density,
                markPaint
            )
            canvas.drawCircle(center, center + glyphScale * 0.48f, 1.3f * density, markPaint)
        }

        else -> {
            // Hospital medical bag + cross
            val bagRect = RectF(
                center - glyphScale * 0.85f,
                center - glyphScale * 0.55f,
                center + glyphScale * 0.85f,
                center + glyphScale * 0.75f
            )
            canvas.drawRoundRect(bagRect, 2.5f * density, 2.5f * density, whitePaint)
            val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                style = Paint.Style.STROKE
                strokeWidth = 1.6f * density
            }
            canvas.drawRoundRect(
                RectF(
                    center - glyphScale * 0.38f,
                    center - glyphScale * 0.88f,
                    center + glyphScale * 0.38f,
                    center - glyphScale * 0.48f
                ),
                1.5f * density,
                1.5f * density,
                handlePaint
            )
            val crossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fillColorInt
                style = Paint.Style.FILL
            }
            val crossLen = glyphScale * 0.78f
            val crossThick = glyphScale * 0.26f
            val cy = center + glyphScale * 0.1f
            canvas.drawRect(center - crossLen / 2f, cy - crossThick / 2f, center + crossLen / 2f, cy + crossThick / 2f, crossPaint)
            canvas.drawRect(center - crossThick / 2f, cy - crossLen / 2f, center + crossThick / 2f, cy + crossLen / 2f, crossPaint)
        }
    }

    return bitmap
}

private fun createDroppedPinBitmap(
    density: Float,
    navyColorInt: Int,
    redColorInt: Int
): Bitmap {
    val width = (32f * density).roundToInt().coerceAtLeast(32)
    val height = (42f * density).roundToInt().coerceAtLeast(42)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val cx = width / 2f
    val topRadius = 11f * density
    val cy = topRadius + 2f * density

    val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = navyColorInt
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2f * density
    }

    val pinPath = AndroidPath().apply {
        moveTo(cx, height - 2f * density)
        lineTo(cx - topRadius * 0.75f, cy + topRadius * 0.55f)
        lineTo(cx + topRadius * 0.75f, cy + topRadius * 0.55f)
        close()
    }
    canvas.drawPath(pinPath, pinPaint)
    canvas.drawCircle(cx, cy, topRadius, pinPaint)
    canvas.drawCircle(cx, cy, topRadius, borderPaint)

    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = redColorInt
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, topRadius * 0.42f, dotPaint)
    return bitmap
}

@Composable
private fun SelectedMapPointCard(
    latLng: LatLng,
    distanceKm: Double,
    actionLabel: String = "Request",
    onPrimaryAction: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ResqNavy),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Selected Location",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = "$distanceKm km from your GPS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF15803D)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Selected Map Location",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = ResqNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = String.format(Locale.US, "%.4f, %.4f", latLng.latitude, latLng.longitude),
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }

            Button(
                onClick = onPrimaryAction,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ResqRed,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text(
                    text = actionLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear Pin",
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun FigmaBottomMarkerCard(
    marker: MapMarkerItem,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAmbulance = marker.category.equals("Ambulance", ignoreCase = true)
    val isPolice = marker.category.equals("Police", ignoreCase = true)
    val isAlert = marker.category.equals("Alert", ignoreCase = true)

    val statusLabel = when {
        isAlert -> "Active Alert"
        marker.isAvailable -> "Available"
        marker.isOpen247 -> "Open 24/7"
        else -> "Standby"
    }
    val statusColor = if (isAlert) Color(0xFFC2410C) else Color(0xFF15803D)
    val ctaLabel = when {
        isAmbulance -> "Request"
        isAlert -> "Call"
        else -> "Directions"
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        when {
                            isPolice -> ResqNavy
                            isAlert -> Color(0xFFFFF7ED)
                            else -> Color(0xFFF1F5F9)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isAmbulance) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_ambulance),
                        contentDescription = marker.name,
                        modifier = Modifier.size(34.dp)
                    )
                } else {
                    Icon(
                        imageVector = when {
                            isPolice -> Icons.Default.Shield
                            isAlert -> Icons.Default.Warning
                            else -> Icons.Default.LocalHospital
                        },
                        contentDescription = marker.category,
                        tint = when {
                            isPolice -> Color.White
                            isAlert -> Color(0xFFEA580C)
                            else -> ResqRed
                        },
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = "${marker.distanceKm} km away · $statusLabel",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = marker.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = ResqNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = marker.address,
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onActionClick,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ResqRed,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Text(
                    text = ctaLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MapPreviewBackdrop() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(color = Color(0xFFF5F8FC))
        val parkPath = Path().apply {
            moveTo(w * 0.25f, h * 0.4f)
            lineTo(w * 0.5f, h * 0.4f)
            lineTo(w * 0.5f, h * 0.72f)
            lineTo(w * 0.25f, h * 0.72f)
            close()
        }
        drawPath(path = parkPath, color = Color(0xFFD1FAE5))
        drawLine(Color(0xFFFDE68A), Offset(w * 0.35f, 0f), Offset(w * 0.28f, h), strokeWidth = 24f)
        drawLine(Color(0xFFFDE68A), Offset(w * 0.62f, 0f), Offset(w * 0.52f, h), strokeWidth = 22f)
        drawLine(Color.White, Offset(0f, h * 0.52f), Offset(w, h * 0.58f), strokeWidth = 14f)
        drawCircle(
            color = Color(0xFF3B82F6).copy(alpha = 0.22f),
            radius = 52f,
            center = Offset(w * 0.5f, h * 0.5f)
        )
        drawCircle(
            color = Color(0xFF2563EB),
            radius = 18f,
            center = Offset(w * 0.5f, h * 0.5f)
        )
        drawCircle(
            color = Color.White,
            radius = 18f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = 5f)
        )
    }
}

private fun calculateDistanceKm(
    lat1: Double,
    lng1: Double,
    lat2: Double,
    lng2: Double
): Double {
    val results = FloatArray(1)
    Location.distanceBetween(lat1, lng1, lat2, lng2, results)
    return ((results[0] / 1000.0) * 10.0).roundToInt() / 10.0
}

private fun hasAnyLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
}

@SuppressLint("MissingPermission")
private fun fetchCurrentGpsLocation(
    fusedLocationClient: FusedLocationProviderClient,
    onSuccess: (Double, Double) -> Unit,
    onFallback: () -> Unit,
) {
    val tokenSource = CancellationTokenSource()
    fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
        .addOnSuccessListener { location ->
            if (location != null) {
                onSuccess(location.latitude, location.longitude)
            } else {
                fusedLocationClient.lastLocation
                    .addOnSuccessListener { lastLoc ->
                        if (lastLoc != null) {
                            onSuccess(lastLoc.latitude, lastLoc.longitude)
                        } else {
                            onFallback()
                        }
                    }
                    .addOnFailureListener { onFallback() }
            }
        }
        .addOnFailureListener {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { lastLoc ->
                    if (lastLoc != null) {
                        onSuccess(lastLoc.latitude, lastLoc.longitude)
                    } else {
                        onFallback()
                    }
                }
                .addOnFailureListener { onFallback() }
        }
}

@Preview(showBackground = true)
@Composable
fun MapScreenPreview() {
    ResQTheme {
        MapScreen(
            viewModel = null
        )
    }
}
