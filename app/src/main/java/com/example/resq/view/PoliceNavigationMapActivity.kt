package com.example.resq.view

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.resq.model.ResqUiStateStore
import com.example.resq.repository.RoadRouteResult
import com.example.resq.repository.RoutingService
import com.example.resq.ui.theme.ResQTheme
import com.google.android.gms.location.LocationServices
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.*
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import java.util.Locale

private const val POLICE_MAP_STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"
private const val ROUTE_SOURCE_ID = "police-route-source"
private const val ROUTE_LAYER_ID = "police-route-layer"
private const val ENDPOINTS_SOURCE_ID = "police-endpoints-source"
private const val OFFICER_LAYER_ID = "police-officer-point-layer"
private const val INCIDENT_LAYER_ID = "police-incident-point-layer"

class PoliceNavigationMapActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(applicationContext)
        enableEdgeToEdge()

        val assignmentId = intent.getStringExtra("ASSIGNMENT_ID").orEmpty()
        val assignment = ResqUiStateStore.policeAssignments.firstOrNull { it.assignmentId == assignmentId }
            ?: ResqUiStateStore.policeAssignments.firstOrNull()

        val destLat = intent.getDoubleExtra("DEST_LAT", assignment?.latitude ?: 27.7154)
        val destLng = intent.getDoubleExtra("DEST_LNG", assignment?.longitude ?: 85.3123)
        val label = intent.getStringExtra("DEST_LABEL") ?: assignment?.location ?: "Incident Scene"
        val title = intent.getStringExtra("INCIDENT_TITLE") ?: assignment?.title ?: "Active Dispatch"

        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqLightSlateBg
                ) {
                    PoliceNavigationMapScreen(
                        assignmentId = assignmentId.ifBlank { assignment?.assignmentId ?: "#RQ-4821" },
                        incidentTitle = title,
                        destinationLabel = label,
                        destLat = destLat,
                        destLng = destLng,
                        onBackClick = { finish() }
                    )
                }
            }
        }
    }
}

@Composable
fun PoliceNavigationMapScreen(
    assignmentId: String = "#RQ-4821",
    incidentTitle: String = "Road Accident — Thamel Marg",
    destinationLabel: String = "Thamel Marg, Kathmandu",
    destLat: Double = 27.7154,
    destLng: Double = 85.3123,
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var officerLat by remember { mutableDoubleStateOf(27.7089) }
    var officerLng by remember { mutableDoubleStateOf(85.3182) }
    var routeResult by remember { mutableStateOf<RoadRouteResult?>(null) }
    var isLoadingRoute by remember { mutableStateOf(false) }
    var mapLibreRef by remember { mutableStateOf<MapLibreMap?>(null) }

    fun refreshRoute(fromLat: Double, fromLng: Double) {
        isLoadingRoute = true
        RoutingService.fetchDrivingRoute(
            originLat = fromLat,
            originLng = fromLng,
            destLat = destLat,
            destLng = destLng
        ) { result ->
            isLoadingRoute = false
            routeResult = result
            mapLibreRef?.style?.let { style ->
                updateMapRouteAndMarkers(style, fromLat, fromLng, destLat, destLng, result)
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!isPreview) {
            val hasPerm = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                runCatching {
                    LocationServices.getFusedLocationProviderClient(context).lastLocation
                        .addOnSuccessListener { loc ->
                            if (loc != null) {
                                officerLat = loc.latitude
                                officerLng = loc.longitude
                            }
                            refreshRoute(officerLat, officerLng)
                        }
                        .addOnFailureListener { refreshRoute(officerLat, officerLng) }
                }.onFailure { refreshRoute(officerLat, officerLng) }
            } else {
                refreshRoute(officerLat, officerLng)
            }
        }
    }

    Scaffold(
        topBar = {
            ResqDarkNavyTopBar(
                title = "Police Route Map",
                subtitle = assignmentId,
                onBackClick = onBackClick,
                trailingContent = {
                    IconButton(onClick = { refreshRoute(officerLat, officerLng) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh Route", tint = Color.White)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ResqLightSlateBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (isPreview) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFE2E8F0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("MapLibre + OSRM Route Preview", color = ResqDarkNavy, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    val mapView = remember { MapView(context) }
                    DisposableEffect(lifecycleOwner, mapView) {
                        val observer = LifecycleEventObserver { _, event ->
                            when (event) {
                                Lifecycle.Event.ON_START -> mapView.onStart()
                                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                                Lifecycle.Event.ON_STOP -> mapView.onStop()
                                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                                else -> Unit
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                    }

                    AndroidView(
                        factory = {
                            mapView.apply {
                                getMapAsync { map ->
                                    mapLibreRef = map
                                    map.cameraPosition = CameraPosition.Builder()
                                        .target(LatLng((officerLat + destLat) / 2.0, (officerLng + destLng) / 2.0))
                                        .zoom(13.8)
                                        .build()
                                    map.setStyle(Style.Builder().fromUri(POLICE_MAP_STYLE_URL)) { style ->
                                        initPoliceRouteLayers(style)
                                        updateMapRouteAndMarkers(style, officerLat, officerLng, destLat, destLng, routeResult)
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Floating coordinates badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ResqDarkNavy.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = ResqRedAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = String.format(Locale.US, "Scene: %.4f, %.4f", destLat, destLng),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                FloatingActionButton(
                    onClick = {
                        mapLibreRef?.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(LatLng(destLat, destLng), 15.0)
                        )
                    },
                    containerColor = Color.White,
                    contentColor = ResqDarkNavy,
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp)
                        .size(44.dp)
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = "Center Incident")
                }
            }

            // Bottom route & navigation summary card
            Card(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(incidentTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(destinationLabel, fontSize = 12.sp, color = ResqTextMuted)
                    Spacer(modifier = Modifier.height(12.dp))

                    when {
                        isLoadingRoute -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ResqDarkNavy)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Fetching OSRM road route...", fontSize = 13.sp, color = ResqDarkNavy)
                            }
                        }
                        routeResult?.success == true -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = Color(0xFFECFDF5),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("ROAD ETA", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ResqSuccessGreen)
                                        Text("${routeResult?.etaMinutes ?: 0} mins", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = ResqDarkNavy)
                                    }
                                }
                                Surface(
                                    color = Color(0xFFEFF6FF),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("ROAD DISTANCE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D4ED8))
                                        Text(
                                            String.format(Locale.US, "%.2f km", routeResult?.distanceKm ?: 0.0),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ResqDarkNavy
                                        )
                                    }
                                }
                            }
                        }
                        routeResult != null -> {
                            Surface(
                                color = ResqWarningAmberBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ResqWarningAmber.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = ResqWarningAmber, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = routeResult?.errorMessage?.ifBlank {
                                            "Road route unavailable offline — no straight-line substitution shown."
                                        } ?: "Road route unavailable.",
                                        fontSize = 12.sp,
                                        color = Color(0xFF92400E)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                refreshRoute(officerLat, officerLng)
                                Toast.makeText(context, "Refreshing road route...", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text("Recalculate", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                        }

                        Button(
                            onClick = {
                                launchDirectGoogleMapsNavigation(
                                    context = context,
                                    latitude = destLat,
                                    longitude = destLng,
                                    label = destinationLabel
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ResqRedAccent),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Google Maps Nav", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun initPoliceRouteLayers(style: Style) {
    if (style.getSource(ROUTE_SOURCE_ID) == null) {
        style.addSource(GeoJsonSource(ROUTE_SOURCE_ID))
    }
    if (style.getSource(ENDPOINTS_SOURCE_ID) == null) {
        style.addSource(GeoJsonSource(ENDPOINTS_SOURCE_ID))
    }
    if (style.getLayer(ROUTE_LAYER_ID) == null) {
        style.addLayer(
            LineLayer(ROUTE_LAYER_ID, ROUTE_SOURCE_ID).withProperties(
                lineColor("#1D4ED8"),
                lineWidth(5.5f),
                lineCap(Property.LINE_CAP_ROUND),
                lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
    }
    if (style.getLayer(OFFICER_LAYER_ID) == null) {
        style.addLayer(
            CircleLayer(OFFICER_LAYER_ID, ENDPOINTS_SOURCE_ID).withProperties(
                circleRadius(8f),
                circleColor("#1D4ED8"),
                circleStrokeWidth(2.5f),
                circleStrokeColor("#FFFFFF")
            ).withFilter(org.maplibre.android.style.expressions.Expression.eq(
                org.maplibre.android.style.expressions.Expression.get("kind"),
                "officer"
            ))
        )
    }
    if (style.getLayer(INCIDENT_LAYER_ID) == null) {
        style.addLayer(
            CircleLayer(INCIDENT_LAYER_ID, ENDPOINTS_SOURCE_ID).withProperties(
                circleRadius(9f),
                circleColor("#E31B32"),
                circleStrokeWidth(2.5f),
                circleStrokeColor("#FFFFFF")
            ).withFilter(org.maplibre.android.style.expressions.Expression.eq(
                org.maplibre.android.style.expressions.Expression.get("kind"),
                "incident"
            ))
        )
    }
}

private fun updateMapRouteAndMarkers(
    style: Style,
    officerLat: Double,
    officerLng: Double,
    destLat: Double,
    destLng: Double,
    result: RoadRouteResult?
) {
    val officerFeature = Feature.fromGeometry(Point.fromLngLat(officerLng, officerLat)).apply {
        addStringProperty("kind", "officer")
    }
    val incidentFeature = Feature.fromGeometry(Point.fromLngLat(destLng, destLat)).apply {
        addStringProperty("kind", "incident")
    }
    style.getSourceAs<GeoJsonSource>(ENDPOINTS_SOURCE_ID)?.setGeoJson(
        FeatureCollection.fromFeatures(listOf(officerFeature, incidentFeature))
    )

    val routeSource = style.getSourceAs<GeoJsonSource>(ROUTE_SOURCE_ID)
    if (result != null && result.success && result.routePoints.size >= 2) {
        val points = result.routePoints.map { (lat, lng) -> Point.fromLngLat(lng, lat) }
        routeSource?.setGeoJson(Feature.fromGeometry(LineString.fromLngLats(points)))
    } else {
        routeSource?.setGeoJson(FeatureCollection.fromFeatures(emptyArray()))
    }
}
