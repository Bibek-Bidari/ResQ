package com.example.resq.view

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
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Shield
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
import com.example.resq.model.SupervisorOfficerVerificationModel
import com.example.resq.repository.SupervisorOfficerVerificationRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.SupervisorOfficerVerificationViewModel

class SupervisorOfficerVerificationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqScreenBg
                ) {
                    SupervisorOfficerVerificationScreen()
                }
            }
        }
    }
}

@Composable
fun SupervisorOfficerVerificationScreen(
    viewModel: SupervisorOfficerVerificationViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { SupervisorOfficerVerificationViewModel(SupervisorOfficerVerificationRepoImpl()) }.getOrNull()
    }
) {
    val context = LocalContext.current
    var verificationModel by remember { mutableStateOf(SupervisorOfficerVerificationModel()) }
    var selectedFilter by remember { mutableStateOf("Pending") }
    var selectedReviewId by remember { mutableStateOf("VER-01") }
    var showIdCardDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel?.getApplications { ok, model, _ ->
            if (ok) verificationModel = model
        }
    }

    val items = verificationModel.applications
    val pendingCount = verificationModel.pendingCount
    val approvedCount = verificationModel.approvedCount
    val rejectedCount = verificationModel.rejectedCount

    val filtered = remember(items, selectedFilter) {
        items.filter { it.status.equals(selectedFilter, ignoreCase = true) }
    }
    val reviewedItem = filtered.find { it.id == selectedReviewId } ?: filtered.firstOrNull()

    Scaffold(
        bottomBar = { SupervisorBottomNavBar(selectedTab = 2) }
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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column {
                            Text(
                                text = "Police Verification",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ResqDarkNavy
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Approved officers qualify for auto-dispatch",
                                fontSize = 12.sp,
                                color = ResqTextMuted
                            )
                        }

                        // 3 Summary Colored Tiles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VerificationSummaryTile("$pendingCount", "Pending", ResqWarningAmberBg, ResqWarningAmber, Modifier.weight(1f))
                            VerificationSummaryTile("$approvedCount", "Approved", ResqSuccessGreenBg, ResqSuccessGreen, Modifier.weight(1f))
                            VerificationSummaryTile("$rejectedCount", "Rejected", ResqSoftRedBg, ResqRedAccent, Modifier.weight(1f))
                        }

                        // Filter Tabs
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(ResqLightSlateBg)
                                .padding(4.dp)
                        ) {
                            listOf("Pending", "Approved", "Rejected").forEach { tab ->
                                val active = selectedFilter == tab
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .background(if (active) ResqDarkNavy else Color.Transparent)
                                        .clickable { selectedFilter = tab }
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

                        // List items
                        if (filtered.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFF8FAFC),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No $selectedFilter verification applications.",
                                    fontSize = 13.sp,
                                    color = ResqTextMuted,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        } else {
                            filtered.forEach { officer ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedReviewId = officer.id },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(
                                        1.dp,
                                        if (officer.id == reviewedItem?.id) ResqDarkNavy else ResqBorderColor
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(CircleShape)
                                                        .background(ResqDarkNavy),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = officer.officerName,
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = ResqDarkNavy
                                                    )
                                                    Text(
                                                        text = "${officer.badgeId} · ${officer.rangeOrStation}",
                                                        fontSize = 12.sp,
                                                        color = ResqTextMuted
                                                    )
                                                }
                                            }
                                            ResqStatusChip(
                                                text = officer.status.uppercase(),
                                                bgColor = when (officer.status) {
                                                    "Approved" -> ResqSuccessGreenBg
                                                    "Rejected" -> ResqSoftRedBg
                                                    else -> ResqWarningAmberBg
                                                },
                                                textColor = when (officer.status) {
                                                    "Approved" -> ResqSuccessGreen
                                                    "Rejected" -> ResqRedAccent
                                                    else -> ResqWarningAmber
                                                }
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Applied: ${officer.appliedDate}",
                                                fontSize = 12.sp,
                                                color = ResqTextMuted
                                            )
                                            Text(
                                                text = if (officer.id == reviewedItem?.id) "Reviewing Below" else "Tap to Review",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ResqDarkNavy
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Detailed Application Review Card
                        reviewedItem?.let { app ->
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
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Application Review: ${app.officerName}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ResqDarkNavy,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0xFFF8FAFC),
                                        border = BorderStroke(1.dp, ResqBorderColor),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = "PERSONAL & PROFESSIONAL",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = ResqDarkNavy,
                                                letterSpacing = 0.5.sp
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Contact: ${app.phone} · ${app.email}",
                                                fontSize = 12.sp,
                                                color = ResqDarkNavy,
                                                lineHeight = 17.sp
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Address: ${app.address} · Badge #${app.badgeId}",
                                                fontSize = 12.sp,
                                                color = ResqTextMuted
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedButton(
                                        onClick = { showIdCardDialog = true },
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                                    ) {
                                        Icon(Icons.Default.Badge, contentDescription = null, tint = ResqDarkNavy, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Police ID Card", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                viewModel?.updateOfficerStatus(app.id, "Approved") { _, msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    viewModel.getApplications { ok, model, _ -> if (ok) verificationModel = model }
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                        ) {
                                            Text("Approve", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Button(
                                            onClick = {
                                                viewModel?.updateOfficerStatus(app.id, "Rejected") { _, msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    viewModel.getApplications { ok, model, _ -> if (ok) verificationModel = model }
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ResqSoftRedBg,
                                                contentColor = ResqRedAccent
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                        ) {
                                            Text("Reject", fontSize = 13.sp, fontWeight = FontWeight.Bold)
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

    if (showIdCardDialog && reviewedItem != null) {
        AlertDialog(
            onDismissRequest = { showIdCardDialog = false },
            title = { Text("Police Credential Card", fontWeight = FontWeight.Bold, color = ResqDarkNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Officer: ${reviewedItem.officerName}", fontWeight = FontWeight.Bold)
                    Text("Badge ID: ${reviewedItem.badgeId}")
                    Text("Station: ${reviewedItem.rangeOrStation}")
                    Text("Status: ${reviewedItem.status}")
                }
            },
            confirmButton = {
                Button(
                    onClick = { showIdCardDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy)
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun VerificationSummaryTile(
    count: String,
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = count, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = fg)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = fg)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SupervisorOfficerVerificationPreview() {
    ResQTheme {
        SupervisorOfficerVerificationScreen(viewModel = null)
    }
}
