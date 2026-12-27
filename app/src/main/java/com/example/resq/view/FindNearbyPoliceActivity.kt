package com.example.resq.view

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.R
import com.example.resq.model.FindNearbyPoliceModel
import com.example.resq.repository.FindNearbyPoliceRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.FindNearbyPoliceViewModel

class FindNearbyPoliceActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF1F5F9)
                ) {
                    FindNearbyPoliceScreen(onBackClick = { finish() })
                }
            }
        }
    }
}

@Composable
fun FindNearbyPoliceScreen(
    viewModel: FindNearbyPoliceViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { FindNearbyPoliceViewModel(FindNearbyPoliceRepoImpl()) }.getOrNull()
    },
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var stationModel by remember { mutableStateOf(FindNearbyPoliceModel()) }

    LaunchedEffect(searchQuery, viewModel) {
        viewModel?.getNearbyPoliceStations(searchQuery) { ok, model, _ ->
            if (ok) stationModel = model
        }
    }

    val filteredStations = stationModel.stations

    Scaffold(
        topBar = {
            ResqDarkNavyTopBar(
                title = "Find Nearby Police",
                onBackClick = onBackClick,
                trailingContent = {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                            .clickable {
                                context.startActivity(Intent(context, MapActivity::class.java))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Map,
                            contentDescription = "Open Full Map",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFEFF3F9))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Search Kathmandu police stations or wards...",
                        fontSize = 13.sp,
                        color = ResqTextMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = ResqTextMuted
                    )
                },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = ResqDarkNavy,
                    unfocusedBorderColor = ResqBorderColor
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Interactive Station Map Preview Card matching PDF
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clickable {
                        context.startActivity(Intent(context, MapActivity::class.java))
                    },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F6FB)),
                border = BorderStroke(1.dp, ResqBorderColor)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        drawLine(Color.White, Offset(0f, h * 0.45f), Offset(w, h * 0.55f), strokeWidth = 10f)
                        drawLine(Color.White, Offset(w * 0.32f, 0f), Offset(w * 0.42f, h), strokeWidth = 10f)
                        drawLine(Color.White, Offset(w * 0.70f, 0f), Offset(w * 0.64f, h), strokeWidth = 8f)
                        val river = Path().apply {
                            moveTo(0f, h * 0.74f)
                            cubicTo(w * 0.35f, h * 0.88f, w * 0.65f, h * 0.62f, w, h * 0.68f)
                        }
                        drawPath(river, Color(0xFFE0EAFA), style = Stroke(width = 22f, cap = StrokeCap.Round))
                    }

                    // Center blue user dot
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF3B82F6).copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(ResqDarkNavy)
                            )
                        }
                    }

                    StationMapPin(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 66.dp, top = 26.dp)
                    )
                    StationMapPin(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 52.dp, top = 48.dp)
                    )
                    StationMapPin(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 92.dp, bottom = 26.dp)
                    )
                }
            }

            // Section Title Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nearest Police Stations",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ResqDarkNavy
                )
                Text(
                    text = "${filteredStations.size} within 5 km",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = ResqTextMuted
                )
            }

            // Station Cards
            filteredStations.forEach { station ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ResqBorderColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFCFE0F8)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (station.hasPhotoPlaceholder) {
                                    Image(
                                        painter = painterResource(id = R.drawable.police_banner),
                                        contentDescription = station.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(ResqDarkNavy),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = station.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ResqDarkNavy
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${station.address} · ${station.distanceKm} km away",
                                    fontSize = 12.sp,
                                    color = ResqTextMuted
                                )
                            }

                            ResqStatusChip(
                                text = "Open 24/7",
                                bgColor = ResqSuccessGreenBg,
                                textColor = ResqSuccessGreen
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    context.startActivity(
                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:${station.phone}"))
                                    )
                                },
                                shape = CircleShape,
                                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = ResqDarkNavy
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call Station", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    context.startActivity(Intent(context, MapActivity::class.java))
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ResqDarkNavy,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Directions,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Get Directions", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StationMapPin(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(ResqDarkNavy),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = "Station Pin",
            tint = Color.White,
            modifier = Modifier.size(15.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FindNearbyPoliceScreenPreview() {
    ResQTheme {
        FindNearbyPoliceScreen(viewModel = null)
    }
}
