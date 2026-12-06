package com.example.resq.view

import android.os.Bundle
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
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.ui.theme.ResQTheme

class ReportIncidentActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = ResqLightSlateBg) {
                    ReportIncidentScreen(onBackClick = { finish() })
                }
            }
        }
    }
}

private data class IncidentCategoryOption(
    val id: String,
    val label: String,
    val icon: ImageVector? = null,
    val badgeText: String? = null,
    val iconTint: Color = ResqDarkNavy
)

@Composable
fun ReportIncidentScreen(onBackClick: () -> Unit = {}) {
    val categories = remember {
        listOf(
            IncidentCategoryOption("Road Accident", "Road Accident", Icons.Default.DirectionsCar, iconTint = Color(0xFF1D4ED8)),
            IncidentCategoryOption("Theft / Crime", "Theft / Crime", Icons.Default.Gavel, iconTint = Color(0xFFB45309)),
            IncidentCategoryOption("Harassment", "Harassment", null, badgeText = "SOS", iconTint = ResqRedAccent),
            IncidentCategoryOption("Disaster", "Disaster", Icons.Default.WarningAmber, iconTint = Color(0xFFEA580C)),
            IncidentCategoryOption("Other", "Other", Icons.Default.MoreHoriz, iconTint = ResqTextMuted)
        )
    }
    var selectedCategory by remember { mutableStateOf("Road Accident") }

    Scaffold(
        topBar = { ResqDarkNavyTopBar(title = "Report Emergency", subtitle = "RAPID INCIDENT DISPATCH", onBackClick = onBackClick) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ResqLightSlateBg)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, ResqBorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Incident Category", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        categories.take(3).forEach { cat ->
                            IncidentCategoryTile(cat, selectedCategory == cat.id, { selectedCategory = cat.id }, Modifier.weight(1f))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        categories.drop(3).forEach { cat ->
                            IncidentCategoryTile(cat, selectedCategory == cat.id, { selectedCategory = cat.id }, Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun IncidentCategoryTile(
    option: IncidentCategoryOption,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) ResqSoftRedBg else Color(0xFFF8FAFC),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) ResqRedAccent else ResqBorderColor),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (option.icon != null) {
                Icon(option.icon, contentDescription = option.label, tint = option.iconTint, modifier = Modifier.size(22.dp))
            } else {
                Text(option.badgeText.orEmpty(), color = option.iconTint, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(option.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = ResqDarkNavy)
        }
    }
}
