package com.example.resq.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.model.SupervisorDashboardModel
import com.example.resq.repository.SupervisorDashboardRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.SupervisorDashboardViewModel

class SupervisorDashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val supName = intent?.getStringExtra("USER_NAME") ?: "Bibek Adhikari"
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqScreenBg
                ) {
                    SupervisorDashboardScreen(supervisorName = supName)
                }
            }
        }
    }
}

@Composable
fun SupervisorDashboardScreen(
    supervisorName: String = "Bibek Adhikari",
    viewModel: SupervisorDashboardViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { SupervisorDashboardViewModel(SupervisorDashboardRepoImpl()) }.getOrNull()
    }
) {
    val context = LocalContext.current
    var dashboardData by remember { mutableStateOf(SupervisorDashboardModel(supervisorName = supervisorName)) }

    LaunchedEffect(supervisorName, viewModel) {
        viewModel?.getSupervisorDashboardData(supervisorName) { ok, model, _ ->
            if (ok) dashboardData = model
        }
    }

    val pendingVerificationCount = dashboardData.pendingVerificationCount
    val verifiedCount = dashboardData.verifiedOfficersCount
    val activeIncidentsCount = dashboardData.activeEmergenciesCount

    Scaffold(
        bottomBar = { SupervisorBottomNavBar(selectedTab = 0) }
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
                    userName = supervisorName,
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
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Good Morning, Supervisor",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ResqDarkNavy
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${supervisorName.ifBlank { "Bibek Adhikari" }} · Kathmandu Metropolitan HQ",
                            fontSize = 12.sp,
                            color = ResqTextMuted
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ResqKpiGridCard(
                                value = "$activeIncidentsCount",
                                label = "Active Emergencies",
                                badgeLabel = "LIVE",
                                icon = Icons.Outlined.CrisisAlert,
                                iconTint = ResqRedAccent,
                                iconBg = ResqSoftRedBg,
                                badgeBg = ResqSoftRedBg,
                                badgeTextColor = ResqRedAccent,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    context.startActivity(Intent(context, SupervisorIncidentMonitorActivity::class.java))
                                }
                            )
                            ResqKpiGridCard(
                                value = "$pendingVerificationCount",
                                label = "Pending Verification",
                                badgeLabel = "REVIEW",
                                icon = Icons.AutoMirrored.Outlined.FactCheck,
                                iconTint = ResqWarningAmber,
                                iconBg = ResqWarningAmberBg,
                                badgeBg = ResqWarningAmberBg,
                                badgeTextColor = ResqWarningAmber,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    context.startActivity(Intent(context, SupervisorOfficerVerificationActivity::class.java))
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ResqKpiGridCard(
                                value = "$verifiedCount",
                                label = "Verified Officers",
                                badgeLabel = "ELIGIBLE",
                                icon = Icons.Outlined.VerifiedUser,
                                iconTint = ResqSuccessGreen,
                                iconBg = ResqSuccessGreenBg,
                                badgeBg = ResqSuccessGreenBg,
                                badgeTextColor = ResqSuccessGreen,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    context.startActivity(Intent(context, SupervisorOfficerVerificationActivity::class.java))
                                }
                            )
                            ResqKpiGridCard(
                                value = "42",
                                label = "Available Officers",
                                badgeLabel = "ON DUTY",
                                icon = Icons.Default.Shield,
                                iconTint = ResqDarkNavy,
                                iconBg = Color(0xFFE2E8F0),
                                badgeBg = ResqSuccessGreenBg,
                                badgeTextColor = ResqSuccessGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Dark Navy Police Verification Callout Banner
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = ResqDarkNavy)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "POLICE VERIFICATION",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFCBD5E1),
                                        letterSpacing = 0.6.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "$pendingVerificationCount Pending\nApplications",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        lineHeight = 24.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Verify officers to enable automatic dispatch.",
                                        fontSize = 12.sp,
                                        color = Color(0xFF94A3B8),
                                        lineHeight = 16.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Button(
                                    onClick = {
                                        context.startActivity(Intent(context, SupervisorOfficerVerificationActivity::class.java))
                                    },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ResqRedAccent,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "View Applications",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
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

@Preview(showBackground = true)
@Composable
fun SupervisorDashboardPreview() {
    ResQTheme {
        SupervisorDashboardScreen(viewModel = null)
    }
}
