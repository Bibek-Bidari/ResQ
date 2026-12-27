package com.example.resq.view

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.model.TrackReportModel
import com.example.resq.repository.TrackReportRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.TrackReportViewModel

class TrackReportActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val reportId = intent?.getStringExtra("REPORT_ID") ?: "#RQ-4821"
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF1F5F9)
                ) {
                    TrackReportScreen(
                        reportId = reportId,
                        onBackClick = { finish() }
                    )
                }
            }
        }
    }
}

@Composable
fun TrackReportScreen(
    reportId: String = "#RQ-4821",
    viewModel: TrackReportViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { TrackReportViewModel(TrackReportRepoImpl()) }.getOrNull()
    },
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var trackData by remember { mutableStateOf(TrackReportModel(reportId = reportId)) }

    LaunchedEffect(reportId, viewModel) {
        viewModel?.getReportTracking(reportId) { ok, model, _ ->
            if (ok) trackData = model
        }
    }

    val report = trackData

    Scaffold(
        topBar = {
            ResqDarkNavyTopBar(
                title = "Track Your Report",
                subtitle = report.reportId,
                onBackClick = onBackClick,
                showPhoneQuickDial = true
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
            // Card 1: Status + Title + Live Route Map Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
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
                        ResqStatusChip(
                            text = report.status.uppercase(),
                            bgColor = if (report.isActive) ResqWarningAmberBg else ResqSuccessGreenBg,
                            textColor = if (report.isActive) ResqWarningAmber else ResqSuccessGreen
                        )
                        Text(
                            text = report.etaText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ResqRedAccent
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = report.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ResqDarkNavy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Reported ${report.reportedAt} · Auto-dispatched to nearest patrol",
                        fontSize = 12.sp,
                        color = ResqTextMuted
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Route Visualization Box matching PDF
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF3F6FB))
                            .clickable {
                                context.startActivity(Intent(context, MapActivity::class.java))
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val roadPath = Path().apply {
                                moveTo(0f, h * 0.72f)
                                cubicTo(w * 0.35f, h * 0.90f, w * 0.58f, h * 0.45f, w, h * 0.52f)
                            }
                            drawPath(
                                path = roadPath,
                                color = Color(0xFFE1E9F6),
                                style = Stroke(width = 24f, cap = StrokeCap.Round)
                            )

                            drawLine(
                                color = Color(0xFFD31B39),
                                start = Offset(w * 0.25f, h * 0.68f),
                                end = Offset(w * 0.73f, h * 0.32f),
                                strokeWidth = 6f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
                            )
                        }

                        // Officer Shield Marker (Left)
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 62.dp, bottom = 26.dp)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(ResqDarkNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Officer Location",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        // Destination Incident Pin (Right)
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Emergency Location",
                            tint = ResqRedAccent,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 68.dp, top = 22.dp)
                                .size(32.dp)
                        )
                    }
                }
            }

            // Card 2: Assigned Officer Info
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(ResqDarkNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Officer",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = report.officerName,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = ResqDarkNavy
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${report.officerUnit} · ${report.officerDistance}",
                                fontSize = 12.sp,
                                color = ResqTextMuted
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDCFCE7))
                            .clickable {
                                context.startActivity(
                                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:${report.officerPhone}"))
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Call Officer",
                            tint = ResqSuccessGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Card 3: Response Timeline
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Response Timeline",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ResqDarkNavy
                    )

                    TimelineStepRow(
                        title = "Report Received",
                        subtitle = "GPS location and incident details logged.",
                        time = "10:42 AM",
                        state = TimelineStepState.DONE
                    )
                    TimelineStepRow(
                        title = "Nearest Officer Auto-Notified",
                        subtitle = "System automatically assigned ${report.officerName}.",
                        time = "10:42 AM",
                        state = TimelineStepState.DONE
                    )
                    TimelineStepRow(
                        title = "Officer En Route",
                        subtitle = if (report.isActive) "Approaching via Kantipath — 4 mins away." else "Response completed on scene.",
                        time = if (report.isActive) "Now" else "Done",
                        state = if (report.isActive) TimelineStepState.ACTIVE else TimelineStepState.DONE
                    )
                    TimelineStepRow(
                        title = "On Scene & Resolved",
                        subtitle = if (report.isActive) "Pending arrival confirmation." else report.summaryText,
                        time = if (report.isActive) "" else report.reportedAt,
                        state = if (report.isActive) TimelineStepState.PENDING else TimelineStepState.DONE
                    )
                }
            }
        }
    }
}

private enum class TimelineStepState { DONE, ACTIVE, PENDING }

@Composable
private fun TimelineStepRow(
    title: String,
    subtitle: String,
    time: String,
    state: TimelineStepState
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        val bgColor = when (state) {
            TimelineStepState.DONE -> Color(0xFF16A34A)
            TimelineStepState.ACTIVE -> ResqRedAccent
            TimelineStepState.PENDING -> Color(0xFFE2E8F0)
        }
        val iconTint = if (state == TimelineStepState.PENDING) Color(0xFF94A3B8) else Color.White
        val icon = when (state) {
            TimelineStepState.DONE -> Icons.Default.Check
            TimelineStepState.ACTIVE -> Icons.Default.DirectionsCar
            TimelineStepState.PENDING -> Icons.Default.Verified
        }

        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ResqDarkNavy
                )
                if (time.isNotBlank()) {
                    Text(
                        text = time,
                        fontSize = 11.sp,
                        fontWeight = if (state == TimelineStepState.ACTIVE) FontWeight.Bold else FontWeight.Medium,
                        color = if (state == TimelineStepState.ACTIVE) ResqRedAccent else ResqTextMuted
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = ResqTextMuted
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TrackReportScreenPreview() {
    ResQTheme {
        TrackReportScreen(viewModel = null)
    }
}
