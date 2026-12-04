package com.example.resq.view

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.R
import com.example.resq.model.ResqUiStateStore
import com.google.firebase.auth.FirebaseAuth

val ResqDarkNavy = Color(0xFF0F172A)
val ResqSecondaryNavy = Color(0xFF1E293B)
val ResqRedAccent = Color(0xFFD31B39)
val ResqScreenBg = Color(0xFFEBEFF5)
val ResqLightSlateBg = Color(0xFFF1F5F9)
val ResqBorderColor = Color(0xFFE2E8F0)
val ResqTextMuted = Color(0xFF64748B)
val ResqSuccessGreen = Color(0xFF15803D)
val ResqSuccessGreenBg = Color(0xFFDCFCE7)
val ResqWarningAmber = Color(0xFFB45309)
val ResqWarningAmberBg = Color(0xFFFEF3C7)
val ResqSoftRedBg = Color(0xFFFFE4E6)

@Composable
fun ResqDarkNavyTopBar(
    title: String,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    showPhoneQuickDial: Boolean = false,
    trailingContent: @Composable (() -> Unit)? = null
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ResqDarkNavy)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (onBackClick != null) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                            .clickable { onBackClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column {
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8),
                            letterSpacing = 0.6.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    Text(
                        text = title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (trailingContent != null) {
                trailingContent()
            } else if (showPhoneQuickDial) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(ResqRedAccent)
                        .clickable {
                            context.startActivity(
                                Intent(Intent.ACTION_DIAL, Uri.parse("tel:100"))
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Emergency Call 100",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ResqHeroBannerHeader(
    userName: String,
    userRoleLabel: String,
    initials: String? = null,
    isVerified: Boolean = true,
    onNotificationsClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }
    val unreadCount = ResqUiStateStore.notifications.count { it.isUnread }

    Box(modifier = Modifier.fillMaxWidth()) {
        Image(
            painter = painterResource(id = R.drawable.police_banner),
            contentDescription = "ResQ Header Banner",
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth()
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.96f),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        IconButton(
                            onClick = {
                                if (onNotificationsClick != null) {
                                    onNotificationsClick()
                                } else {
                                    context.startActivity(Intent(context, NotificationsActivity::class.java))
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifications",
                                tint = ResqDarkNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-3).dp, y = 4.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(ResqRedAccent)
                                    .border(1.5.dp, Color.White, CircleShape)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Box {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (initials != null) ResqDarkNavy else Color(0xFFF1F5F9))
                                .clickable { menuExpanded = true },
                            contentAlignment = Alignment.Center
                        ) {
                            if (initials != null) {
                                Text(
                                    text = initials,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = "Profile",
                                    tint = ResqDarkNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        if (isVerified) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF16A34A))
                                    .border(1.5.dp, Color.White, CircleShape)
                            )
                        }

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = userName.ifBlank { userRoleLabel },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = ResqDarkNavy
                                        )
                                        Text(
                                            text = userRoleLabel,
                                            fontSize = 12.sp,
                                            color = ResqTextMuted
                                        )
                                    }
                                },
                                onClick = { menuExpanded = false }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Logout",
                                        color = ResqRedAccent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    performRoleLogout(context)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

fun clearResqRememberMeSession(context: Context) {
    context.getSharedPreferences("resq_auth_prefs", Context.MODE_PRIVATE)
        .edit()
        .putBoolean("remember_me", false)
        .remove("saved_uid")
        .remove("saved_name")
        .remove("saved_role")
        .apply()
}

fun performRoleLogout(context: android.content.Context) {
    runCatching { FirebaseAuth.getInstance().signOut() }
    clearResqRememberMeSession(context)
    val intent = Intent(context, ResqLoginActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        putExtra("FROM_LOGOUT", true)
    }
    context.startActivity(intent)
    (context as? ComponentActivity)?.finish()
}

fun navigateCitizenTab(context: android.content.Context, currentTab: Int, targetTab: Int) {
    if (currentTab == targetTab) return
    val targetActivity = when (targetTab) {
        0 -> DashboardActivity::class.java
        1 -> MyReportsActivity::class.java
        2 -> MapActivity::class.java
        3 -> SupportActivity::class.java
        4 -> SettingsActivity::class.java
        else -> null
    } ?: return
    val intent = Intent(context, targetActivity).apply {
        if (targetTab == 0) {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
    }
    context.startActivity(intent)
    if (currentTab != 0) {
        (context as? Activity)?.finish()
    }
}

@Composable
fun SupervisorBottomNavBar(selectedTab: Int) {
    val context = LocalContext.current
    val activeIncidentCount = ResqUiStateStore.supervisorIncidents.count { it.isActive } + 10
    ResqRoleBottomNavBar(
        selectedTab = selectedTab,
        includeFooterStrip = false,
        items = listOf(
            RoleNavItem("Home", Icons.Outlined.Home, Icons.Filled.Home),
            RoleNavItem("Incidents", Icons.Outlined.Notifications, Icons.Filled.Notifications, badgeCount = activeIncidentCount),
            RoleNavItem("Officers", Icons.Outlined.Group, Icons.Filled.Group),
            RoleNavItem("Settings", Icons.Outlined.Settings, Icons.Filled.Settings)
        ),
        onTabClick = { idx ->
            if (idx == selectedTab) return@ResqRoleBottomNavBar
            val cls = when (idx) {
                0 -> SupervisorDashboardActivity::class.java
                1 -> SupervisorIncidentMonitorActivity::class.java
                2 -> SupervisorOfficerVerificationActivity::class.java
                else -> SupervisorSettingsActivity::class.java
            }
            val intent = Intent(context, cls).apply {
                if (idx == 0) flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            context.startActivity(intent)
            if (selectedTab != 0) (context as? Activity)?.finish()
        }
    )
}

@Composable
fun SuperAdminBottomNavBar(selectedTab: Int) {
    val context = LocalContext.current
    ResqRoleBottomNavBar(
        selectedTab = selectedTab,
        includeFooterStrip = true,
        items = listOf(
            RoleNavItem("Home", Icons.Outlined.Home, Icons.Filled.Home),
            RoleNavItem("Supervisors", Icons.Outlined.Group, Icons.Filled.Group),
            RoleNavItem("Invite", Icons.Outlined.PersonAdd, Icons.Filled.PersonAdd),
            RoleNavItem("History", Icons.Outlined.History, Icons.Filled.History),
            RoleNavItem("Settings", Icons.Outlined.Settings, Icons.Filled.Settings)
        ),
        onTabClick = { idx ->
            if (idx == selectedTab) return@ResqRoleBottomNavBar
            val cls = when (idx) {
                0 -> SuperAdminHomeActivity::class.java
                1 -> SuperAdminSupervisorsActivity::class.java
                2 -> SuperAdminInviteActivity::class.java
                3 -> SuperAdminHistoryActivity::class.java
                else -> SuperAdminSettingsActivity::class.java
            }
            val intent = Intent(context, cls).apply {
                if (idx == 0) flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            context.startActivity(intent)
            if (selectedTab != 0) (context as? Activity)?.finish()
        }
    )
}

@Composable
fun PoliceBottomNavBar(selectedTab: Int) {
    val context = LocalContext.current
    val pendingOrActiveCount = ResqUiStateStore.policeAssignments.count { it.status != "RESOLVED" }
    ResqRoleBottomNavBar(
        selectedTab = selectedTab,
        includeFooterStrip = true,
        items = listOf(
            RoleNavItem("Home", Icons.Outlined.Home, Icons.Filled.Home),
            RoleNavItem("Assignments", Icons.AutoMirrored.Outlined.Assignment, Icons.AutoMirrored.Filled.Assignment, badgeCount = pendingOrActiveCount),
            RoleNavItem("Map", Icons.Outlined.LocationOn, Icons.Filled.LocationOn),
            RoleNavItem("Settings", Icons.Outlined.Settings, Icons.Filled.Settings)
        ),
        onTabClick = { idx ->
            if (idx == selectedTab && idx != 2) return@ResqRoleBottomNavBar
            val cls = when (idx) {
                0 -> PoliceDashboardActivity::class.java
                1 -> PoliceAssignmentsActivity::class.java
                2 -> MapActivity::class.java
                else -> PoliceSettingsActivity::class.java
            }
            val intent = Intent(context, cls).apply {
                if (idx == 0) flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            context.startActivity(intent)
            if (selectedTab != 0 && idx != 2) (context as? Activity)?.finish()
        }
    )
}

data class RoleNavItem(
    val label: String,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
private fun ResqRoleBottomNavBar(
    selectedTab: Int,
    includeFooterStrip: Boolean,
    items: List<RoleNavItem>,
    onTabClick: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        NavigationBar(
            containerColor = Color.White,
            tonalElevation = 8.dp,
            modifier = Modifier.height(66.dp)
        ) {
            items.forEachIndexed { index, item ->
                val selected = selectedTab == index
                NavigationBarItem(
                    selected = selected,
                    onClick = { onTabClick(index) },
                    icon = {
                        Box(contentAlignment = Alignment.TopCenter) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .width(26.dp)
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(ResqDarkNavy)
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                } else {
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                    tint = if (selected) ResqDarkNavy else ResqTextMuted,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            if (item.badgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 12.dp, y = 2.dp)
                                        .clip(CircleShape)
                                        .background(ResqRedAccent)
                                        .padding(horizontal = 5.dp, vertical = 1.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${item.badgeCount}",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    },
                    label = {
                        Text(
                            text = item.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) ResqDarkNavy else ResqTextMuted,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
        if (includeFooterStrip) {
            Image(
                painter = painterResource(id = R.drawable.footer_banner),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
            )
        }
    }
}

@Composable
fun ResqKpiGridCard(
    value: String,
    label: String,
    badgeLabel: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    badgeBg: Color,
    badgeTextColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ResqBorderColor),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(badgeBg)
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeTextColor
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = value,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ResqDarkNavy
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = ResqTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ResqStatusChip(
    text: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
fun ResqSettingsMenuItemRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = ResqDarkNavy,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = ResqDarkNavy
            )
        }
        if (trailing != null) {
            trailing()
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun ResqEditProfileDialog(
    initialName: String,
    initialPhone: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile", fontWeight = FontWeight.Bold, color = ResqDarkNavy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim(), phone.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ResqRoleChangePasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    val context = LocalContext.current
    var currentPw by remember { mutableStateOf("") }
    var newPw by remember { mutableStateOf("") }
    var confirmPw by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Password", fontWeight = FontWeight.Bold, color = ResqDarkNavy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = currentPw,
                    onValueChange = { currentPw = it },
                    label = { Text("Current Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPw,
                    onValueChange = { newPw = it },
                    label = { Text("New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPw,
                    onValueChange = { confirmPw = it },
                    label = { Text("Confirm New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        currentPw.isBlank() || newPw.length < 6 -> {
                            Toast.makeText(context, "Enter current password and 6+ char new password", Toast.LENGTH_SHORT).show()
                        }
                        newPw != confirmPw -> {
                            Toast.makeText(context, "New passwords do not match", Toast.LENGTH_SHORT).show()
                        }
                        else -> onConfirm(currentPw, newPw)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ResqRedAccent)
            ) {
                Text("Update", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ResqAboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("About ResQ", fontWeight = FontWeight.Bold, color = ResqDarkNavy) },
        text = {
            Text(
                text = "ResQ – Together for a Safer Nepal\n\nEmergency Accident Reporting and Police Response Management System connecting Citizens, Police Officers, Supervisors, and Super Admins across Nepal.",
                fontSize = 13.sp,
                color = ResqTextMuted,
                lineHeight = 19.sp
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy)
            ) {
                Text("Close")
            }
        }
    )
}

/**
 * Opens Google Maps directly in turn-by-turn navigation mode to the incident coordinates
 * without requiring the officer to choose or tap Start manually.
 */
fun launchDirectGoogleMapsNavigation(
    context: Context,
    latitude: Double,
    longitude: Double,
    label: String = ""
) {
    val navUri = Uri.parse("google.navigation:q=$latitude,$longitude&mode=d")
    val mapsIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
        setPackage("com.google.android.apps.maps")
    }
    try {
        context.startActivity(mapsIntent)
    } catch (_: Exception) {
        val fallbackUri = Uri.parse(
            "https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude&travelmode=driving"
        )
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, fallbackUri))
        } catch (_: Exception) {
            val geoLabel = label.ifBlank { "$latitude, $longitude" }
            Toast.makeText(context, "Unable to open navigation for $geoLabel", Toast.LENGTH_SHORT).show()
        }
    }
}
