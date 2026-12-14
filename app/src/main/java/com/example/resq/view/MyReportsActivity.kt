package com.example.resq.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.example.resq.model.CitizenReportItem
import com.example.resq.model.MyReportsModel
import com.example.resq.repository.MyReportsRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.MyReportsViewModel

class MyReportsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF1F5F9)
                ) {
                    MyReportsScreen()
                }
            }
        }
    }
}

@Composable
fun MyReportsScreen(
    viewModel: MyReportsViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { MyReportsViewModel(MyReportsRepoImpl()) }.getOrNull()
    }
) {
    val context = LocalContext.current
    var myReportsData by remember { mutableStateOf(MyReportsModel()) }
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedSummaryReport by remember { mutableStateOf<CitizenReportItem?>(null) }

    LaunchedEffect(viewModel) {
        viewModel?.getMyReports { ok, model, _ ->
            if (ok) myReportsData = model
        }
    }

    val reports = myReportsData.reports
    val activeCount = myReportsData.activeCount
    val resolvedCount = myReportsData.resolvedCount
    val filteredReports = remember(reports.size, selectedFilter) {
        when (selectedFilter) {
            "Active" -> reports.filter { it.isActive }
            "Resolved" -> reports.filter { !it.isActive }
            else -> reports.toList()
        }
    }

    Scaffold(
        topBar = {
            ResqDarkNavyTopBar(
                title = "My Reports",
                subtitle = "CITIZEN ACTIVITY",
                trailingContent = {
                    Button(
                        onClick = {
                            context.startActivity(Intent(context, ReportIncidentActivity::class.java))
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ResqRedAccent,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New Report",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "New Report",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        },
        bottomBar = {
            DashboardBottomNavBar(
                selectedTab = 1,
                onTabSelected = { tabIndex ->
                    navigateCitizenTab(context, currentTab = 1, targetTab = tabIndex)
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFEFF3F9))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Segmented Filter Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    "All" to "All (${reports.size})",
                    "Active" to "Active ($activeCount)",
                    "Resolved" to "Resolved ($resolvedCount)"
                )
                tabs.forEach { (key, label) ->
                    val isSelected = selectedFilter == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (isSelected) ResqDarkNavy else Color.Transparent)
                            .clickable { selectedFilter = key }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else ResqDarkNavy
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredReports, key = { it.reportId }) { item ->
                    val isActive = item.isActive
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isActive) {
                                    context.startActivity(
                                        Intent(context, TrackReportActivity::class.java).apply {
                                            putExtra("REPORT_ID", item.reportId)
                                        }
                                    )
                                } else {
                                    selectedSummaryReport = item
                                }
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) Color(0xFFFFFBFB) else Color.White
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isActive) Color(0xFFFECDD3) else ResqBorderColor
                        ),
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
                                    text = item.reportId,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ResqTextMuted
                                )
                                ResqStatusChip(
                                    text = item.status,
                                    bgColor = if (isActive) ResqWarningAmberBg else ResqSuccessGreenBg,
                                    textColor = if (isActive) ResqWarningAmber else ResqSuccessGreen
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = item.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = ResqDarkNavy
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = item.summaryText,
                                fontSize = 12.sp,
                                color = ResqTextMuted
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.reportedAt,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ResqDarkNavy
                                )
                                Text(
                                    text = if (isActive) "Track Live >" else "View Summary >",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) ResqRedAccent else ResqDarkNavy
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedSummaryReport?.let { summary ->
        AlertDialog(
            onDismissRequest = { selectedSummaryReport = null },
            title = {
                Text("${summary.reportId} · ${summary.status}", fontWeight = FontWeight.Bold, color = ResqDarkNavy)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(summary.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ResqDarkNavy)
                    Text("Reported: ${summary.reportedAt}", fontSize = 12.sp, color = ResqTextMuted)
                    Text("Unit: ${summary.assignedOfficer}", fontSize = 12.sp, color = ResqTextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(summary.description.ifBlank { summary.summaryText }, fontSize = 13.sp, color = ResqDarkNavy)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedSummaryReport = null
                        context.startActivity(
                            Intent(context, TrackReportActivity::class.java).apply {
                                putExtra("REPORT_ID", summary.reportId)
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy)
                ) {
                    Text("Open Timeline")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedSummaryReport = null }) { Text("Close") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MyReportsScreenPreview() {
    ResQTheme {
        MyReportsScreen(viewModel = null)
    }
}
