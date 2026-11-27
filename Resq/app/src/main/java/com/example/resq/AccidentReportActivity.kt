package com.example.resq

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.ui.theme.ResqTheme

class AccidentReportActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResqTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color(0xFFFAFAFA)
                ) { innerPadding ->
                    AccidentReportScreen(
                        modifier = Modifier.padding(innerPadding),
                        onBackClick = { finish() },
                        onContinueClick = {
                            Toast.makeText(this, "Proceeding to Step 2", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AccidentReportScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onContinueClick: () -> Unit = {}
) {
    var selectedIncident by remember { mutableStateOf("Collision") }
    var selectedSeverity by remember { mutableStateOf("Critical") }
    var peopleInjured by remember { mutableStateOf(3) }

    val incidentTypes = listOf("Collision", "Hit and run", "Vehicle fire", "Landslide", "Other")
    val severities = listOf("Minor", "Serious", "Critical")

    val darkNavy = Color(0xFF1A2A3A)
    val criticalRed = Color(0xFFEF4444)
    val lightBg = Color(0xFFF1F5F9)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBackClick),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    color = Color.White
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "‹",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = darkNavy
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Report an accident",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkNavy
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Step Indicator
            Text(
                text = "1 OF 2 · INCIDENT DETAILS",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF64748B)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFE2E8F0))
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(darkNavy)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(Color(0xFFE2E8F0))
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // What happened?
            Text(
                text = "What happened?",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = darkNavy
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Choose the closest match.",
                fontSize = 14.sp,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Incident type chips
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    incidentTypes.take(2).forEach { type ->
                        SelectableChip(
                            text = type,
                            isSelected = selectedIncident == type,
                            onClick = { selectedIncident = type },
                            modifier = Modifier.weight(1f),
                            darkNavy = darkNavy
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    incidentTypes.drop(2).take(2).forEach { type ->
                        SelectableChip(
                            text = type,
                            isSelected = selectedIncident == type,
                            onClick = { selectedIncident = type },
                            modifier = Modifier.weight(1f),
                            darkNavy = darkNavy
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SelectableChip(
                        text = incidentTypes[4],
                        isSelected = selectedIncident == incidentTypes[4],
                        onClick = { selectedIncident = incidentTypes[4] },
                        modifier = Modifier.fillMaxWidth(0.5f),
                        darkNavy = darkNavy
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // How serious is it?
            Text(
                text = "How serious is it?",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = darkNavy
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                severities.forEach { severity ->
                    val isSelected = selectedSeverity == severity
                    val backgroundColor = if (isSelected) {
                        if (severity == "Critical") criticalRed else darkNavy
                    } else {
                        Color.White
                    }
                    val textColor = if (isSelected) Color.White else darkNavy
                    val borderColor = if (isSelected) Color.Transparent else Color(0xFFE2E8F0)

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedSeverity = severity },
                        shape = RoundedCornerShape(12.dp),
                        color = backgroundColor,
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = severity,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // People injured counter card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "People injured",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = darkNavy
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Best estimate is okay",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Minus button
                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { if (peopleInjured > 0) peopleInjured-- },
                            shape = RoundedCornerShape(12.dp),
                            color = lightBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "-",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = darkNavy
                                )
                            }
                        }

                        Text(
                            text = peopleInjured.toString(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = darkNavy
                        )

                        // Plus button
                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { peopleInjured++ },
                            shape = RoundedCornerShape(12.dp),
                            color = darkNavy
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "+",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Footer Section
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Move to safety first. Don't enter traffic.",
                fontSize = 13.sp,
                color = Color(0xFF64748B)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onContinueClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = darkNavy)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Continue",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "→",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun SelectableChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkNavy: Color
) {
    val backgroundColor = if (isSelected) darkNavy else Color.White
    val textColor = if (isSelected) Color.White else darkNavy
    val borderColor = if (isSelected) Color.Transparent else Color(0xFFE2E8F0)

    Surface(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun AccidentReportScreenPreview() {
    ResqTheme {
        AccidentReportScreen()
    }
}
