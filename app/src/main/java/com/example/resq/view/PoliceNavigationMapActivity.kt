package com.example.resq.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.resq.model.ResqUiStateStore
import com.example.resq.ui.theme.ResQTheme
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import java.util.Locale

private const val POLICE_MAP_STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"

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
                Surface(modifier = Modifier.fillMaxSize(), color = ResqLightSlateBg) {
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
    var mapLibreRef by remember { mutableStateOf<MapLibreMap?>(null) }

    Scaffold(
        topBar = {
            ResqDarkNavyTopBar(title = "Police Route Map", subtitle = assignmentId, onBackClick = onBackClick)
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ResqLightSlateBg)
        ) {
            if (isPreview) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("MapLibre Police Route Preview", color = ResqDarkNavy, fontWeight = FontWeight.SemiBold)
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
                                    .target(LatLng(destLat, destLng))
                                    .zoom(13.8)
                                    .build()
                                map.setStyle(Style.Builder().fromUri(POLICE_MAP_STYLE_URL))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ResqDarkNavy.copy(alpha = 0.92f),
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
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
                onClick = { mapLibreRef?.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(destLat, destLng), 15.0)) },
                containerColor = Color.White,
                contentColor = ResqDarkNavy,
                shape = CircleShape,
                modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp).size(44.dp)
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Center Incident")
            }
        }
    }
}
