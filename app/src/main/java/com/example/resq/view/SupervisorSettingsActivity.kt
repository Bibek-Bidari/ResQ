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
import androidx.compose.material.icons.filled.Shield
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
import com.example.resq.repository.SupervisorSettingsRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.SupervisorSettingsViewModel

class SupervisorSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqScreenBg
                ) {
                    SupervisorSettingsScreen()
                }
            }
        }
    }
}

@Composable
fun SupervisorSettingsScreen(
    viewModel: SupervisorSettingsViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { SupervisorSettingsViewModel(SupervisorSettingsRepoImpl()) }.getOrNull()
    }
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("Bibek Adhikari") }
    var phone by remember { mutableStateOf("+977-98511-44210") }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showChangePassword by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel?.getSettings { ok, model, _ ->
            if (ok) {
                name = model.fullName
                phone = model.phone
                notificationsEnabled = model.notificationsEnabled
            }
        }
    }

    Scaffold(
        bottomBar = { SupervisorBottomNavBar(selectedTab = 3) }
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
                    userRoleLabel = "Supervisor · SUP-NP-014"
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
                                text = "Profile, jurisdiction & preferences",
                                fontSize = 12.sp,
                                color = ResqTextMuted
                            )
                        }

                        // Dark Navy Supervisor ID Card matching PDF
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
                                            Icon(
                                                imageVector = Icons.Default.Shield,
                                                contentDescription = "Supervisor Badge",
                                                tint = Color.White,
                                                modifier = Modifier.size(22.dp)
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
                                                text = "SUP-NP-014",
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
                                    text = "bibek.adhikari@resq.gov.np · $phone",
                                    fontSize = 12.sp,
                                    color = Color(0xFFCBD5E1)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Station: Kathmandu Metropolitan HQ",
                                    fontSize = 12.sp,
                                    color = Color(0xFFCBD5E1)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Jurisdiction: Kathmandu Valley",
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
                                    label = "Edit Profile",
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
                                    label = "Notifications",
                                    onClick = { notificationsEnabled = !notificationsEnabled },
                                    trailing = {
                                        Checkbox(
                                            checked = notificationsEnabled,
                                            onCheckedChange = { notificationsEnabled = it },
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

                        // Logout Button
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
fun SupervisorSettingsPreview() {
    ResQTheme {
        SupervisorSettingsScreen(viewModel = null)
    }
}
