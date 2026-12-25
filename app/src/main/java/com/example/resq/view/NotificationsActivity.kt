package com.example.resq.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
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
import com.example.resq.model.NotificationsModel
import com.example.resq.repository.NotificationsRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.utils.NotificationDeepLinkHelper
import com.example.resq.viewmodel.NotificationsViewModel

class NotificationsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqLightSlateBg
                ) {
                    NotificationsScreen(onBackClick = { finish() })
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { NotificationsViewModel(NotificationsRepoImpl()) }.getOrNull()
    },
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var notificationsModel by remember { mutableStateOf(NotificationsModel()) }
    var selectedTab by remember { mutableStateOf("All") }

    LaunchedEffect(viewModel) {
        viewModel?.getNotifications { ok, model, _ ->
            if (ok) notificationsModel = model
        }
    }

    val items = notificationsModel.notifications
    val unreadCount = notificationsModel.unreadCount
    val filtered = remember(items, selectedTab) {
        when (selectedTab) {
            "Unread" -> items.filter { it.isUnread }
            "Emergencies" -> items.filter { it.isEmergency }
            else -> items.toList()
        }
    }

    Scaffold(
        topBar = {
            ResqDarkNavyTopBar(
                title = "Notifications",
                subtitle = "REAL-TIME ALERTS",
                onBackClick = onBackClick,
                trailingContent = {
                    Surface(
                        onClick = {
                            viewModel?.markAllAsRead { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                viewModel.getNotifications { ok, model, _ -> if (ok) notificationsModel = model }
                            }
                        },
                        shape = CircleShape,
                        color = ResqSecondaryNavy
                    ) {
                        Text(
                            text = "Mark all read",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ResqLightSlateBg)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color(0xFFE2E8F0))
                    .padding(4.dp)
            ) {
                listOf(
                    "All" to "All (${items.size})",
                    "Unread" to "Unread ($unreadCount)",
                    "Emergencies" to "Emergencies"
                ).forEach { (key, lbl) ->
                    val active = selectedTab == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (active) ResqDarkNavy else Color.Transparent)
                            .clickable { selectedTab = key }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lbl,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else ResqDarkNavy
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { notif ->
                    val (tagBg, tagFg) = when (notif.category) {
                        "EMERGENCY DISPATCH" -> ResqSoftRedBg to ResqRedAccent
                        "STATUS UPDATE" -> Color(0xFFDBEAFE) to Color(0xFF1E40AF)
                        "VERIFICATION" -> ResqSuccessGreenBg to ResqSuccessGreen
                        else -> ResqLightSlateBg to ResqDarkNavy
                    }
                    val borderCol = when {
                        notif.isUnread && notif.category == "EMERGENCY DISPATCH" -> Color(0xFFFECDD3)
                        notif.isUnread -> Color(0xFFBFDBFE)
                        else -> ResqBorderColor
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (notif.isUnread) {
                                    viewModel?.markAsRead(notif.id) { _, _ ->
                                        viewModel.getNotifications { ok, model, _ -> if (ok) notificationsModel = model }
                                    }
                                }
                                if (notif.targetScreen != "NOTIFICATIONS" && notif.incidentId.isNotBlank()) {
                                    context.startActivity(
                                        NotificationDeepLinkHelper.buildNotificationIntent(
                                            context = context,
                                            targetScreen = notif.targetScreen,
                                            incidentId = notif.incidentId
                                        )
                                    )
                                } else if (notif.title.contains("#RQ-")) {
                                    context.startActivity(
                                        NotificationDeepLinkHelper.buildNotificationIntent(
                                            context = context,
                                            targetScreen = "TRACK_REPORT",
                                            incidentId = "#RQ-4821"
                                        )
                                    )
                                }
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (notif.isUnread) Color(0xFFFFFDFD) else Color.White
                        ),
                        border = BorderStroke(if (notif.isUnread) 1.4.dp else 1.dp, borderCol)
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
                                ResqStatusChip(
                                    text = notif.category,
                                    bgColor = tagBg,
                                    textColor = tagFg
                                )
                                Text(
                                    text = if (notif.isUnread) "NEW · ${notif.timeAgo}" else notif.timeAgo,
                                    fontSize = 11.sp,
                                    fontWeight = if (notif.isUnread) FontWeight.Bold else FontWeight.Normal,
                                    color = if (notif.isUnread) ResqRedAccent else ResqTextMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = notif.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = ResqDarkNavy
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = notif.body,
                                fontSize = 12.sp,
                                color = ResqTextMuted,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotificationsScreenPreview() {
    ResQTheme {
        NotificationsScreen(viewModel = null)
    }
}