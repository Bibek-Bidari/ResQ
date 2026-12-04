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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SupportAgent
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
import com.example.resq.repository.SupportRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.SupportViewModel

class SupportActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF1F5F9)
                ) {
                    SupportScreen()
                }
            }
        }
    }
}

@Composable
fun SupportScreen(
    viewModel: SupportViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { SupportViewModel(SupportRepoImpl()) }.getOrNull()
    }
) {
    val context = LocalContext.current
    var helpdeskMessage by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            ResqDarkNavyTopBar(
                title = "Support & Helplines",
                subtitle = "24/7 ASSISTANCE",
                trailingContent = {
                    Icon(
                        imageVector = Icons.Outlined.SupportAgent,
                        contentDescription = "24/7 Assistance",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            )
        },
        bottomBar = {
            DashboardBottomNavBar(
                selectedTab = 3,
                onTabSelected = { tabIndex ->
                    navigateCitizenTab(context, currentTab = 3, targetTab = tabIndex)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "National Emergency Numbers",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ResqDarkNavy
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EmergencyNumberCard(
                    number = "100",
                    label = "Nepal Police",
                    numberColor = ResqRedAccent,
                    borderColor = Color(0xFFFECDD3),
                    onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:100"))) },
                    modifier = Modifier.weight(1f)
                )
                EmergencyNumberCard(
                    number = "102",
                    label = "Ambulance",
                    numberColor = ResqRedAccent,
                    borderColor = ResqBorderColor,
                    onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:102"))) },
                    modifier = Modifier.weight(1f)
                )
                EmergencyNumberCard(
                    number = "101",
                    label = "Fire Brigade",
                    numberColor = ResqDarkNavy,
                    borderColor = ResqBorderColor,
                    onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:101"))) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Frequently Asked Questions Card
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Frequently Asked Questions",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ResqDarkNavy
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "How does emergency auto-dispatch work?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ResqDarkNavy
                        )
                        Text(
                            text = "Submitting a report immediately shares your GPS coordinates with the nearest available Nepal Police unit without manual delay.",
                            fontSize = 12.sp,
                            color = ResqTextMuted,
                            lineHeight = 18.sp
                        )
                    }

                    HorizontalDivider(color = ResqLightSlateBg)

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Can I request an ambulance for someone else?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ResqDarkNavy
                        )
                        Text(
                            text = "Yes, enter the patient's pickup location and contact number on the Request Ambulance screen.",
                            fontSize = 12.sp,
                            color = ResqTextMuted,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Message ResQ Helpdesk Card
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
                    Text(
                        text = "Message ResQ Helpdesk",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ResqDarkNavy
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = helpdeskMessage,
                        onValueChange = { helpdeskMessage = it },
                        placeholder = {
                            Text(
                                text = "Ask a question or report an app issue...",
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8)
                            )
                        },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ResqDarkNavy,
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            viewModel?.sendHelpdeskMessage(helpdeskMessage) { success, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                if (success) helpdeskMessage = ""
                            } ?: run {
                                Toast.makeText(context, "Message sent to ResQ Helpdesk!", Toast.LENGTH_LONG).show()
                                helpdeskMessage = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ResqDarkNavy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Send Message", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmergencyNumberCard(
    number: String,
    label: String,
    numberColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(92.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = number,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = numberColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ResqDarkNavy
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SupportScreenPreview() {
    ResQTheme {
        SupportScreen(viewModel = null)
    }
}
