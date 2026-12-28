package com.example.resq.view

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.model.SupervisorIncidentMonitorModel
import com.example.resq.repository.SupervisorIncidentMonitorRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.SupervisorIncidentMonitorViewModel

class SupervisorIncidentMonitorActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqScreenBg
                ) {
                    SupervisorIncidentMonitorScreen()
                }
            }
        }
    }
}

@Composable
fun SupervisorIncidentMonitorScreen(
    viewModel: SupervisorIncidentMonitorViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { SupervisorIncidentMonitorViewModel(SupervisorIncidentMonitorRepoImpl()) }.getOrNull()
    }
) {
    val context = LocalContext.current
    var monitorModel by remember { mutableStateOf(SupervisorIncidentMonitorModel()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf("All") }
    var selectedMonitorId by remember { mutableStateOf("INC-4821") }

    LaunchedEffect(viewModel) {
        viewModel?.getIncidents { ok, model, _ ->
            if (ok) monitorModel = model
        }
    }

    val incidents = monitorModel.incidents
    val filteredIncidents = remember(incidents, searchQuery, selectedTab) {
        incidents.filter { item ->
            val matchesTab = when (selectedTab) {
                "Active" -> item.isActive
                "Resolved" -> !item.isActive
                else -> true
            }
            val matchesSearch = searchQuery.isBlank() ||
                item.incidentId.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true) ||
                item.location.contains(searchQuery, ignoreCase = true)
            matchesTab && matchesSearch
        }
    }

    val monitoredIncident = incidents.find { it.incidentId == selectedMonitorId }
        ?: incidents.first()

    Scaffold(
        bottomBar = { SupervisorBottomNavBar(selectedTab = 1) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ResqScreenBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                ResqHeroBannerHeader(
                    userName = "Bibek Adhikari",
                    userRoleLabel = "Supervisor · Kathmandu Metropolitan HQ"
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .offset(y = (-20).dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Incidents",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ResqDarkNavy
                                )
                                Text(
                                    text = "Live incident monitoring · Auto-assigned",
                                    fontSize = 12.sp,
                                    color = ResqTextMuted
                                )
                            }
                            ResqStatusChip(
                                text = "● LIVE",
                                bgColor = ResqSuccessGreenBg,
                                textColor = ResqSuccessGreen
                            )
                        }

                        // Search Bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text("Search ID, category or location", fontSize = 13.sp, color = ResqTextMuted)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = "Search", tint = ResqTextMuted)
                            },
                            singleLine = true,
                            shape = CircleShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = ResqLightSlateBg,
                                unfocusedContainerColor = ResqLightSlateBg,
                                focusedBorderColor = ResqDarkNavy,
                                unfocusedBorderColor = ResqBorderColor
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Filter Tabs: All / Active / Resolved
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(ResqLightSlateBg)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("All", "Active", "Resolved").forEach { tab ->
                                val active = selectedTab == tab
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .background(if (active) ResqDarkNavy else Color.Transparent)
                                        .clickable { selectedTab = tab }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else ResqDarkNavy
                                    )
                                }
                            }
                        }

                        // Incident Cards List (list items other than or including items)
                        filteredIncidents.forEach { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedMonitorId = item.incidentId },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(
                                    width = if (item.incidentId == monitoredIncident.incidentId) 1.5.dp else 1.dp,
                                    color = if (item.incidentId == monitoredIncident.incidentId) ResqDarkNavy else ResqBorderColor
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${item.incidentId} · ${item.timeAgo}",
                                            fontSize = 12.sp,
                                            color = ResqTextMuted
                                        )
                                        ResqStatusChip(
                                            text = item.priority,
                                            bgColor = if (item.priority == "HIGH") ResqWarningAmberBg else ResqLightSlateBg,
                                            textColor = if (item.priority == "HIGH") ResqWarningAmber else ResqDarkNavy
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "${item.category} · ${item.location}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ResqDarkNavy
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.assignedOfficer,
                                            fontSize = 12.sp,
                                            color = ResqTextMuted
                                        )
                                        ResqStatusChip(
                                            text = item.status,
                                            bgColor = ResqSuccessGreenBg,
                                            textColor = ResqSuccessGreen
                                        )
                                    }
                                }
                            }
                        }

                        // Expanded Live Monitor Card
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
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Live Monitor: ${monitoredIncident.incidentId}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ResqDarkNavy
                                    )
                                    Text(
                                        text = monitoredIncident.etaText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ResqSuccessGreen
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "${monitoredIncident.description}\n${monitoredIncident.reporterSummary}",
                                    fontSize = 12.sp,
                                    color = ResqTextMuted,
                                    lineHeight = 17.sp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, ResqBorderColor),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "${monitoredIncident.assignedOfficer} · ${monitoredIncident.officerBadge}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ResqDarkNavy
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Location: ${monitoredIncident.officerLocation} · Status: ${monitoredIncident.status}",
                                            fontSize = 12.sp,
                                            color = ResqTextMuted
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(54.dp)
                                            .background(ResqDarkNavy)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        monitoredIncident.timelineEvents.forEach { (time, event) ->
                                            Text(
                                                text = "$time — $event",
                                                fontSize = 12.sp,
                                                color = ResqDarkNavy
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            context.startActivity(Intent(context, MapActivity::class.java))
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("View Location", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:100")))
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Contact Officer", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                                    }
                                    Button(
                                        onClick = {
                                            viewModel?.escalateIncident(monitoredIncident.incidentId) { _, msg ->
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                viewModel.getIncidents { ok, model, _ -> if (ok) monitorModel = model }
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ResqRedAccent),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                                        modifier = Modifier.weight(0.9f)
                                    ) {
                                        Text("Escalate", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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

@Preview(showBackground = true)
@Composable
fun SupervisorIncidentMonitorPreview() {
    ResQTheme {
        SupervisorIncidentMonitorScreen(viewModel = null)
    }
}
