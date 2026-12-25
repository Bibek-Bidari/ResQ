package com.example.resq.view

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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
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
import com.example.resq.repository.PoliceSettingsRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.PoliceSettingsViewModel

class PoliceSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqScreenBg
                ) {
                    PoliceSettingsScreen()
                }
            }
        }
    }
}

@Composable
fun PoliceSettingsScreen(
    viewModel: PoliceSettingsViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { PoliceSettingsViewModel(PoliceSettingsRepoImpl()) }.getOrNull()
    }
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("SI Bikram Thapa") }
    var phone by remember { mutableStateOf("+977-9841-998877") }
    var soundAlerts by remember { mutableStateOf(true) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showChangePassword by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel?.getSettings { ok, model, _ ->
            if (ok) {
                name = model.fullName
                phone = model.phone
                soundAlerts = model.dispatchSoundAlerts
            }
        }
    }

    Scaffold(
        bottomBar = { PoliceBottomNavBar(selectedTab = 3) }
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
                    userName = name,
                    userRoleLabel = "Nepal Police · NP-2041",
                    initials = "BT"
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
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column {
                            Text(
                                text = "Settings",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ResqDarkNavy
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Officer badge, station assignment & preferences",
                                fontSize = 12.sp,
                                color = ResqTextMuted
                            )
                        }

                        // Dark Navy Police Officer Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = ResqDarkNavy)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(ResqRedAccent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "BT",
                                                color = Color.White,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = name,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "BADGE: NP-2041",
                                                fontSize = 12.sp,
                                                color = Color(0xFFCBD5E1)
                                            )
                                        }
                                    }
                                    ResqStatusChip(
                                        text = "VERIFIED",
                                        bgColor = ResqSuccessGreenBg,
                                        textColor = ResqSuccessGreen
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                HorizontalDivider(color = Color(0xFF1E293B))
                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "bikram.thapa@nepalpolice.gov.np · $phone",
                                    fontSize = 12.sp,
                                    color = Color(0xFFCBD5E1)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Station: Metropolitan Police Circle, Thamel",
                                    fontSize = 12.sp,
                                    color = Color(0xFFCBD5E1)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Unit: Ktm-04 Quick Response Team",
                                    fontSize = 12.sp,
                                    color = Color(0xFFCBD5E1)
                                )
                            }
                        }

                        // Settings Menu Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, ResqBorderColor)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ResqSettingsMenuItemRow(
                                    icon = Icons.Outlined.Edit,
                                    label = "Edit Officer Profile",
                                    onClick = { showEditProfile = true }
                                )
                                HorizontalDivider(color = ResqLightSlateBg)
                                ResqSettingsMenuItemRow(
                                    icon = Icons.Outlined.Lock,
                                    label = "Change Password",
                                    onClick = { showChangePassword = true }
                                )
                                HorizontalDivider(color = ResqLightSlateBg)
                                ResqSettingsMenuItemRow(
                                    icon = Icons.Outlined.Notifications,
                                    label = "Dispatch Sound Alerts",
                                    onClick = { soundAlerts = !soundAlerts },
                                    trailing = {
                                        Checkbox(
                                            checked = soundAlerts,
                                            onCheckedChange = { soundAlerts = it },
                                            colors = CheckboxDefaults.colors(checkedColor = ResqDarkNavy)
                                        )
                                    }
                                )
                                HorizontalDivider(color = ResqLightSlateBg)
                                ResqSettingsMenuItemRow(
                                    icon = Icons.Outlined.Info,
                                    label = "About ResQ",
                                    onClick = { showAbout = true }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                viewModel?.signOut { _, _ -> }
                                performRoleLogout(context)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ResqSoftRedBg,
                                contentColor = ResqRedAccent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Logout,
                                contentDescription = "Logout",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Logout", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showEditProfile) {
        ResqEditProfileDialog(
            initialName = name,
            initialPhone = phone,
            onDismiss = { showEditProfile = false },
            onSave = { newName, newPhone ->
                if (newName.isNotBlank()) name = newName
                if (newPhone.isNotBlank()) phone = newPhone
                showEditProfile = false
                viewModel?.updateProfile(name, phone) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (showChangePassword) {
        ResqRoleChangePasswordDialog(
            onDismiss = { showChangePassword = false },
            onConfirm = { curPw, newPw ->
                showChangePassword = false
                viewModel?.updatePassword(curPw, newPw) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (showAbout) {
        ResqAboutDialog(onDismiss = { showAbout = false })
    }
}

@Preview(showBackground = true)
@Composable
fun PoliceSettingsPreview() {
    ResQTheme {
        PoliceSettingsScreen(viewModel = null)
    }
}
