package com.example.resq.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.resq.model.PoliceAssignmentItem
import com.example.resq.model.PoliceAssignmentsModel
import com.example.resq.model.ResqUiStateStore
import com.example.resq.repository.PoliceAssignmentsRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.PoliceAssignmentsViewModel

class PoliceIncidentDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val assignmentId = intent.getStringExtra("ASSIGNMENT_ID").orEmpty()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqLightSlateBg
                ) {
                    PoliceIncidentDetailScreen(
                        assignmentId = assignmentId,
                        onBackClick = { finish() }
                    )
                }
            }
        }
    }
}

@Composable
fun PoliceIncidentDetailScreen(
    assignmentId: String = "",
    viewModel: PoliceAssignmentsViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { PoliceAssignmentsViewModel(PoliceAssignmentsRepoImpl()) }.getOrNull()
    },
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var assignmentsModel by remember { mutableStateOf(PoliceAssignmentsModel(ResqUiStateStore.policeAssignments.toList())) }
    var noteInput by remember { mutableStateOf("") }
    var showResolveDialog by remember { mutableStateOf(false) }
    var resolutionSummary by remember { mutableStateOf("") }

    LaunchedEffect(viewModel) {
        viewModel?.getAssignments { ok, m, _ -> if (ok) assignmentsModel = m }
    }

    val target: PoliceAssignmentItem? = assignmentsModel.assignments.firstOrNull {
        assignmentId.isNotBlank() && it.assignmentId == assignmentId
    } ?: assignmentsModel.assignments.firstOrNull()

    val steps = listOf("ACCEPTED", "ON THE WAY", "ARRIVED", "RESOLVED")
    val currentStepIndex = steps.indexOf(target?.status ?: "ACCEPTED").coerceAtLeast(0)

    Scaffold(
        topBar = {
            ResqDarkNavyTopBar(
                title = "Incident Detail",
                subtitle = target?.assignmentId ?: "#RQ",
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        if (target == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Assignment not found", color = ResqTextMuted)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ResqLightSlateBg)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Summary Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ResqStatusChip(target.status, Color(0xFFEFF6FF), Color(0xFF1D4ED8))
                        Text(target.etaText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(target.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(target.location, fontSize = 13.sp, color = ResqTextMuted)
                    Text("Citizen: ${target.citizenName} (${target.citizenPhone})", fontSize = 12.sp, color = ResqTextMuted)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(target.description, fontSize = 13.sp, color = Color(0xFF334155))

                    if (target.evidenceUriString.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        AsyncImage(
                            model = target.evidenceUriString,
                            contentDescription = "Evidence Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val intent = Intent(context, PoliceNavigationMapActivity::class.java).apply {
                                    putExtra("ASSIGNMENT_ID", target.assignmentId)
                                    putExtra("INCIDENT_TITLE", target.title)
                                    putExtra("DEST_LABEL", target.location)
                                    putExtra("DEST_LAT", target.latitude)
                                    putExtra("DEST_LNG", target.longitude)
                                }
                                context.startActivity(intent)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Route Map", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                launchDirectGoogleMapsNavigation(
                                    context = context,
                                    latitude = target.latitude,
                                    longitude = target.longitude,
                                    label = target.location
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(16.dp), tint = ResqRedAccent)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Google Maps", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                        }
                    }
                }
            }

            // Response Status Stepper (S6-T03)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("RESPONSE LIFECYCLE STEPPER", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        steps.forEachIndexed { idx, step ->
                            val reached = idx <= currentStepIndex
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (reached) ResqSuccessGreen else Color(0xFFE2E8F0),
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (reached) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        } else {
                                            Text("${idx + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ResqTextMuted)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = step,
                                    fontSize = 9.sp,
                                    fontWeight = if (reached) FontWeight.Bold else FontWeight.Medium,
                                    color = if (reached) ResqDarkNavy else ResqTextMuted
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel?.updateResponseStatus(target.assignmentId, "ON THE WAY") { ok, msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    if (ok) viewModel.getAssignments { s, m, _ -> if (s) assignmentsModel = m }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Text("On Way", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                viewModel?.updateResponseStatus(target.assignmentId, "ARRIVED") { ok, msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    if (ok) viewModel.getAssignments { s, m, _ -> if (s) assignmentsModel = m }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Text("Arrived", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { showResolveDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = ResqRedAccent),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Text("Resolve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Append-Only Progress Notes (S6-T03 / S6-T04)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("PROGRESS NOTES LOG", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (target.notes.isBlank()) {
                        Text("No progress notes logged yet.", fontSize = 12.sp, color = ResqTextMuted)
                    } else {
                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = target.notes,
                                fontSize = 12.sp,
                                color = ResqDarkNavy,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        placeholder = { Text("Add timestamped note...", fontSize = 12.sp) },
                        minLines = 2,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            viewModel?.saveProgressNote(target.assignmentId, noteInput) { ok, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                if (ok) {
                                    noteInput = ""
                                    viewModel.getAssignments { s, m, _ -> if (s) assignmentsModel = m }
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Append Progress Note", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showResolveDialog && target != null) {
        AlertDialog(
            onDismissRequest = { showResolveDialog = false },
            title = { Text("Confirm Case Resolution", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Closing ${target.assignmentId} archives the case and stops active live tracking.", fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = resolutionSummary,
                        onValueChange = { resolutionSummary = it },
                        label = { Text("Resolution Summary") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel?.resolveAssignment(target.assignmentId, resolutionSummary) { ok, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (ok) {
                                showResolveDialog = false
                                viewModel.getAssignments { s, m, _ -> if (s) assignmentsModel = m }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ResqRedAccent)
                ) {
                    Text("Resolve & Archive")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResolveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
