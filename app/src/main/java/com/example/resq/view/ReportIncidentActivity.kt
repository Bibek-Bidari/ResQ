package com.example.resq.view

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import java.util.Locale
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.resq.model.ReportIncidentModel
import com.example.resq.repository.ImageRepoImpl
import com.example.resq.repository.ReportIncidentRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.ImageViewModel
import com.example.resq.viewmodel.ReportIncidentViewModel

class ReportIncidentActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF1F5F9)
                ) {
                    ReportIncidentScreen(onBackClick = { finish() })
                }
            }
        }
    }
}

private data class IncidentCategoryOption(
    val id: String,
    val label: String,
    val icon: ImageVector?,
    val badgeText: String? = null,
    val iconTint: Color = ResqDarkNavy
)

@Composable
fun ReportIncidentScreen(
    viewModel: ReportIncidentViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { ReportIncidentViewModel(ReportIncidentRepoImpl()) }.getOrNull()
    },
    imageViewModel: ImageViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { ImageViewModel(ImageRepoImpl()) }.getOrNull()
    },
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current

    val categories = remember {
        listOf(
            IncidentCategoryOption("Road Accident", "Road Accident", Icons.Default.DirectionsCar, iconTint = ResqRedAccent),
            IncidentCategoryOption("Theft / Crime", "Theft / Crime", Icons.Default.Gavel, iconTint = ResqDarkNavy),
            IncidentCategoryOption("Harassment", "Harassment", null, badgeText = "SOS", iconTint = ResqDarkNavy),
            IncidentCategoryOption("Disaster", "Disaster", Icons.Default.WarningAmber, iconTint = Color(0xFFD97706)),
            IncidentCategoryOption("Other", "Other", Icons.Default.MoreHoriz, iconTint = ResqDarkNavy)
        )
    }

    var selectedCategory by remember { mutableStateOf("Road Accident") }
    var incidentLocation by remember { mutableStateOf("Thamel Marg, Kathmandu 44600") }
    var selectedLatitude by remember { mutableDoubleStateOf(27.7172) }
    var selectedLongitude by remember { mutableDoubleStateOf(85.3240) }
    var description by remember { mutableStateOf("") }
    var selectedEvidenceUri by remember { mutableStateOf<Uri?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val mapPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val pickedLat = result.data?.getDoubleExtra("PICKED_LAT", selectedLatitude) ?: selectedLatitude
            val pickedLng = result.data?.getDoubleExtra("PICKED_LNG", selectedLongitude) ?: selectedLongitude
            val pickedAddress = result.data?.getStringExtra("PICKED_ADDRESS")
                ?.takeIf { it.isNotBlank() }
                ?: String.format(Locale.US, "Pinned Location (%.4f, %.4f)", pickedLat, pickedLng)
            selectedLatitude = pickedLat
            selectedLongitude = pickedLng
            incidentLocation = pickedAddress
            Toast.makeText(context, "Map location selected", Toast.LENGTH_SHORT).show()
        }
    }

    val evidencePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedEvidenceUri = uri
            Toast.makeText(context, "Evidence attached", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            ResqDarkNavyTopBar(
                title = "Report Incident",
                onBackClick = onBackClick,
                showPhoneQuickDial = true
            )
        },
        bottomBar = {
            Surface(
                color = Color(0xFFF1F5F9),
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = {
                            if (isSubmitting) return@Button
                            if (incidentLocation.isBlank()) {
                                Toast.makeText(context, "Please specify incident location", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (description.isBlank()) {
                                Toast.makeText(context, "Please describe the emergency", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            isSubmitting = true
                            val submitWithUrl: (String) -> Unit = { evidenceUrl ->
                                val reportModel = ReportIncidentModel(
                                    category = selectedCategory,
                                    location = incidentLocation.trim(),
                                    description = description.trim(),
                                    evidenceUriString = evidenceUrl,
                                    latitude = selectedLatitude,
                                    longitude = selectedLongitude
                                )
                                viewModel?.submitIncidentReport(reportModel) { success, message, reportRef ->
                                    isSubmitting = false
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                    if (success && !reportRef.isNullOrBlank()) {
                                        val intent = Intent(context, TrackReportActivity::class.java).apply {
                                            putExtra("REPORT_ID", reportRef)
                                        }
                                        context.startActivity(intent)
                                        onBackClick()
                                    }
                                } ?: run {
                                    isSubmitting = false
                                }
                            }
                            val pickedUri = selectedEvidenceUri
                            if (pickedUri != null && imageViewModel != null) {
                                imageViewModel.uploadImage(context, pickedUri) { cloudUrl ->
                                    if (cloudUrl.isNullOrBlank()) {
                                        Toast.makeText(
                                            context,
                                            "Cloud image upload failed; submitting emergency report",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    submitWithUrl(cloudUrl ?: pickedUri.toString())
                                }
                            } else {
                                submitWithUrl(pickedUri?.toString().orEmpty())
                            }
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ResqRedAccent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text(
                            text = if (isSubmitting) "Submitting..." else "Submit Incident Report",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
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
            // Card 1: Incident Type Selector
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
                        text = "Incident Type",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ResqDarkNavy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select the category that best matches the situation.",
                        fontSize = 12.sp,
                        color = ResqTextMuted
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Row 1: 3 options
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        categories.take(3).forEach { cat ->
                            IncidentCategoryTile(
                                option = cat,
                                isSelected = selectedCategory == cat.id,
                                onClick = { selectedCategory = cat.id },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Row 2: 2 options + spacer column
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        categories.drop(3).forEach { cat ->
                            IncidentCategoryTile(
                                option = cat,
                                isSelected = selectedCategory == cat.id,
                                onClick = { selectedCategory = cat.id },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Card 2: Location, Description, Evidence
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
                        text = "Incident Location",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = incidentLocation,
                        onValueChange = { incidentLocation = it },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Location",
                                tint = ResqRedAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            Surface(
                                onClick = {
                                    val hasFine = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    val hasCoarse = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasFine || hasCoarse) {
                                        @SuppressLint("MissingPermission")
                                        val task = LocationServices.getFusedLocationProviderClient(context).lastLocation
                                        task.addOnSuccessListener { loc ->
                                            if (loc != null) {
                                                selectedLatitude = loc.latitude
                                                selectedLongitude = loc.longitude
                                                incidentLocation = String.format(
                                                    Locale.US,
                                                    "Current GPS (%.4f, %.4f)",
                                                    loc.latitude,
                                                    loc.longitude
                                                )
                                                Toast.makeText(context, "Current GPS captured", Toast.LENGTH_SHORT).show()
                                            } else {
                                                incidentLocation = "Thamel Marg, Kathmandu 44600 (GPS)"
                                                Toast.makeText(context, "Using fallback GPS coordinates", Toast.LENGTH_SHORT).show()
                                            }
                                        }.addOnFailureListener {
                                            incidentLocation = "Thamel Marg, Kathmandu 44600 (GPS)"
                                            Toast.makeText(context, "Using fallback GPS coordinates", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        incidentLocation = "Thamel Marg, Kathmandu 44600 (GPS)"
                                        Toast.makeText(context, "Tap 'Pick on Map' to choose exact location", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF1F5F9),
                                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Text(
                                    text = "Use GPS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ResqDarkNavy,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ResqDarkNavy,
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = String.format(Locale.US, "Pin: %.4f, %.4f", selectedLatitude, selectedLongitude),
                            fontSize = 11.sp,
                            color = ResqTextMuted
                        )
                        OutlinedButton(
                            onClick = {
                                val pickIntent = Intent(context, MapActivity::class.java).apply {
                                    putExtra("PICK_FOR_REPORT", true)
                                }
                                mapPickerLauncher.launch(pickIntent)
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ResqDarkNavy),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Map,
                                contentDescription = "Pick on Map",
                                tint = ResqDarkNavy,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pick on Map",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ResqDarkNavy
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Description",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        placeholder = {
                            Text(
                                text = "Describe what happened, number of people involved, or vehicle details...",
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8)
                            )
                        },
                        minLines = 4,
                        maxLines = 6,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ResqDarkNavy,
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Attach Evidence (Optional)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF8FAFC))
                            .clickable { evidencePicker.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRoundRect(
                                color = Color(0xFFCBD5E1),
                                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                                style = Stroke(
                                    width = 1.5.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                )
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (selectedEvidenceUri != null) Icons.Default.CheckCircle else Icons.Outlined.AddPhotoAlternate,
                                contentDescription = "Upload Evidence",
                                tint = if (selectedEvidenceUri != null) ResqSuccessGreen else ResqDarkNavy,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (selectedEvidenceUri != null) "Photo Attached (Tap to Change)" else "Upload Photo (Cloudinary)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ResqDarkNavy
                            )
                        }
                    }

                    if (selectedEvidenceUri != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        AsyncImage(
                            model = selectedEvidenceUri,
                            contentDescription = "Selected Evidence Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF1F5F9))
                        )
                    }
                }
            }

            // Info Callout Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3ECFA)),
                border = BorderStroke(1.dp, Color(0xFFCBDCF5))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = ResqDarkNavy,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Submitting automatically alerts the nearest available Nepal Police officer for immediate response.",
                        fontSize = 12.sp,
                        color = ResqDarkNavy,
                        lineHeight = 18.sp
                    )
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
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) Color(0xFFFFF8F8) else Color.White,
        border = BorderStroke(
            width = if (isSelected) 1.6.dp else 1.dp,
            color = if (isSelected) ResqRedAccent else Color(0xFFE2E8F0)
        ),
        modifier = modifier.height(76.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (option.badgeText != null) {
                Text(
                    text = option.badgeText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ResqDarkNavy
                )
            } else if (option.icon != null) {
                Icon(
                    imageVector = option.icon,
                    contentDescription = option.label,
                    tint = option.iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = option.label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ResqDarkNavy,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ReportIncidentScreenPreview() {
    ResQTheme {
        ReportIncidentScreen(viewModel = null)
    }
}
