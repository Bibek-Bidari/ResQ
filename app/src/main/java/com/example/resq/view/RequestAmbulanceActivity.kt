package com.example.resq.view

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.R
import com.example.resq.model.HospitalOption
import com.example.resq.model.RequestAmbulanceModel
import com.example.resq.repository.RequestAmbulanceRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.RequestAmbulanceViewModel

class RequestAmbulanceActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF1F5F9)
                ) {
                    RequestAmbulanceScreen(
                        onBackClick = { finish() }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestAmbulanceScreen(
    viewModel: RequestAmbulanceViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { RequestAmbulanceViewModel(RequestAmbulanceRepoImpl()) }.getOrNull()
    },
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current

    var selectedEmergencyType by remember { mutableStateOf("Trauma / Accident") }
    var pickupLocation by remember { mutableStateOf("Durbar Marg, Near Narayanhiti Gate, Kathmandu") }
    var selectedPatientCount by remember { mutableStateOf("1 Patient") }
    var contactPhone by remember { mutableStateOf("+977-") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedHospitalId by remember { mutableStateOf("1") }
    var isLoading by remember { mutableStateOf(false) }

    var isLocationSuggestionsVisible by remember { mutableStateOf(false) }
    var isPatientDropdownExpanded by remember { mutableStateOf(false) }
    var hospitals by remember { mutableStateOf<List<HospitalOption>>(emptyList()) }

    val locationPredictions = listOf(
        "Durbar Marg, Near Narayanhiti Gate, Kathmandu",
        "Thamel Marg, Kathmandu",
        "New Road, Kathmandu",
        "Maitighar Mandala, Kathmandu",
        "Baneshwor, Kathmandu",
        "Patan Dhoka, Lalitpur",
        "Jawalakhel, Lalitpur",
        "Bhaktapur Durbar Square, Bhaktapur",
        "Kalanki Chowk, Kathmandu",
        "Chabahil Chowk, Kathmandu",
        "Koteshwor, Kathmandu",
        "Lainchaur, Kathmandu",
        "Tripureshwor, Kathmandu",
        "Gongabu Buspark, Kathmandu",
        "Boudhanath Stupa Area, Kathmandu"
    )

    val filteredLocationSuggestions = locationPredictions.filter {
        it.contains(pickupLocation, ignoreCase = true) && it != pickupLocation
    }

    val emergencyTypes = listOf(
        "Trauma / Accident",
        "Cardiac / Chest Pain",
        "Breathing Difficulty",
        "Maternity / Other"
    )

    val patientOptions = listOf("1 Patient", "2 Patients", "3+ Patients")

    LaunchedEffect(Unit) {
        viewModel?.getHospitals { success, list, _ ->
            if (success) {
                hospitals = list
            }
        }
    }

    val handleConfirmDispatch = {
        isLoading = true
        val selectedHospitalObj = hospitals.find { it.id == selectedHospitalId }
        val model = RequestAmbulanceModel(
            emergencyType = selectedEmergencyType,
            pickupLocation = pickupLocation,
            patientCount = selectedPatientCount.filter { it.isDigit() }.toIntOrNull() ?: 1,
            contactPhone = contactPhone,
            selectedHospital = selectedHospitalObj?.name ?: "Bir Hospital Trauma Center"
        )

        viewModel?.confirmAmbulanceDispatch(model) { success, message ->
            isLoading = false
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            if (success) {
                (context as? ComponentActivity)?.finish()
            }
        }
    }

    Scaffold(
        topBar = {
            // Dark Navy Top Header Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                            .clickable {
                                if (onBackClick != {}) {
                                    onBackClick()
                                } else {
                                    (context as? ComponentActivity)?.finish()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = "Request Ambulance",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    // Red Badge 102 (Dials Hotline 102)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFD31B39))
                            .clickable {
                                val intent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:102")
                                }
                                context.startActivity(intent)
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "102",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF1F5F9))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Ambulance Info Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Ambulance Image Thumbnail
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF1F5F9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_ambulance),
                                contentDescription = "Ambulance Vehicle",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(54.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Available Now Pill
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFDCFCE7))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Available Now",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF166534)
                                    )
                                }

                                Text(
                                    text = "1.8 km away",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD31B39)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Bir Hospital ALS Unit 02",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = "Estimated arrival: 5–7 mins",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }

                // Main Options Form Card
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
                        // Emergency Type Section
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Emergency Type",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // 2x2 Emergency Type Chips Grid
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    EmergencyChip(
                                        label = emergencyTypes[0],
                                        isSelected = selectedEmergencyType == emergencyTypes[0],
                                        onClick = { selectedEmergencyType = emergencyTypes[0] },
                                        modifier = Modifier.weight(1f)
                                    )

                                    EmergencyChip(
                                        label = emergencyTypes[1],
                                        isSelected = selectedEmergencyType == emergencyTypes[1],
                                        onClick = { selectedEmergencyType = emergencyTypes[1] },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    EmergencyChip(
                                        label = emergencyTypes[2],
                                        isSelected = selectedEmergencyType == emergencyTypes[2],
                                        onClick = { selectedEmergencyType = emergencyTypes[2] },
                                        modifier = Modifier.weight(1f)
                                    )

                                    EmergencyChip(
                                        label = emergencyTypes[3],
                                        isSelected = selectedEmergencyType == emergencyTypes[3],
                                        onClick = { selectedEmergencyType = emergencyTypes[3] },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Pickup Location Field with Auto-Detect GPS & Google Maps Style Autocomplete
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Pickup Location",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )

                                // Auto-Detect Location Button
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable {
                                        pickupLocation = "Durbar Marg, Near Narayanhiti Gate, Kathmandu"
                                        isLocationSuggestionsVisible = false
                                        Toast.makeText(context, "GPS Location Auto-Detected!", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.MyLocation,
                                        contentDescription = "GPS Auto-Detect",
                                        tint = Color(0xFFD31B39),
                                        modifier = Modifier.size(14.dp)
                                    )

                                    Spacer(modifier = Modifier.width(4.dp))

                                    Text(
                                        text = "Auto-Detect GPS",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD31B39)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = pickupLocation,
                                onValueChange = { newValue ->
                                    pickupLocation = newValue
                                    isLocationSuggestionsVisible = true
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = "Location Pin",
                                        tint = Color(0xFFD31B39)
                                    )
                                },
                                trailingIcon = {
                                    if (pickupLocation.isNotEmpty()) {
                                        IconButton(onClick = { pickupLocation = "" }) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Clear",
                                                tint = Color(0xFF64748B),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                },
                                placeholder = {
                                    Text(
                                        "Start typing location...",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 13.sp
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFD31B39),
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedContainerColor = Color(0xFFF8FAFC),
                                    unfocusedContainerColor = Color(0xFFF8FAFC)
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Google Maps Autocomplete Location Suggestions Dropdown
                            if (isLocationSuggestionsVisible && filteredLocationSuggestions.isNotEmpty()) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        filteredLocationSuggestions.take(4).forEach { suggestion ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        pickupLocation = suggestion
                                                        isLocationSuggestionsVisible = false
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Place,
                                                    contentDescription = "Location Suggestion",
                                                    tint = Color(0xFFD31B39),
                                                    modifier = Modifier.size(18.dp)
                                                )

                                                Spacer(modifier = Modifier.width(10.dp))

                                                Text(
                                                    text = suggestion,
                                                    fontSize = 12.sp,
                                                    color = Color(0xFF1E293B),
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                            HorizontalDivider(color = Color(0xFFF1F5F9))
                                        }
                                    }
                                }
                            }
                        }

                        // Patients & Contact Phone Row (2 Columns)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Patients Dropdown (Weight 1f)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Patients",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                ExposedDropdownMenuBox(
                                    expanded = isPatientDropdownExpanded,
                                    onExpandedChange = { isPatientDropdownExpanded = !isPatientDropdownExpanded }
                                ) {
                                    OutlinedTextField(
                                        value = selectedPatientCount,
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = isPatientDropdownExpanded)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFFD31B39),
                                            unfocusedBorderColor = Color(0xFFCBD5E1),
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .menuAnchor()
                                            .fillMaxWidth()
                                    )

                                    ExposedDropdownMenu(
                                        expanded = isPatientDropdownExpanded,
                                        onDismissRequest = { isPatientDropdownExpanded = false }
                                    ) {
                                        patientOptions.forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(option, fontSize = 13.sp) },
                                                onClick = {
                                                    selectedPatientCount = option
                                                    isPatientDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            // Contact Phone Field (Weight 1.2f)
                            Column(modifier = Modifier.weight(1.2f)) {
                                Text(
                                    text = "Contact Phone",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                OutlinedTextField(
                                    value = contactPhone,
                                    onValueChange = { newValue ->
                                        contactPhone = if (newValue.startsWith("+977-")) {
                                            newValue
                                        } else if (newValue.startsWith("+977")) {
                                            "+977-"
                                        } else {
                                            "+977-" + newValue.filter { it.isDigit() }
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFFD31B39),
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White
                                    ),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Phone,
                                        imeAction = ImeAction.Done
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Destination Hospital Card Section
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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Header Row with Medical Icon & Title + Nearby Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF0F172A)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocalHospital,
                                        contentDescription = "Hospital Icon",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Text(
                                    text = "Destination Hospital",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFDBEAFE))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Nearby",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1D4ED8)
                                )
                            }
                        }

                        // Hospital Search Field
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    "Search hospital name or area...",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 13.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = "Search",
                                    tint = Color(0xFF64748B)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFD31B39),
                                unfocusedBorderColor = Color(0xFFCBD5E1),
                                focusedContainerColor = Color(0xFFF8FAFC),
                                unfocusedContainerColor = Color(0xFFF8FAFC)
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Hospital Options List Cards
                        val filteredHospitals = hospitals.filter {
                            it.name.contains(searchQuery, ignoreCase = true) || it.location.contains(searchQuery, ignoreCase = true)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filteredHospitals.forEach { hospital ->
                                HospitalOptionCard(
                                    hospital = hospital,
                                    isSelected = selectedHospitalId == hospital.id,
                                    onSelect = { selectedHospitalId = hospital.id }
                                )
                            }
                        }
                    }
                }

                // Confirm Ambulance Dispatch Action Button
                Button(
                    onClick = { handleConfirmDispatch() },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD31B39),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Confirm Ambulance Dispatch",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Confirm Arrow",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmergencyChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = 1.dp,
                color = if (isSelected) Color(0xFFD31B39) else Color(0xFFCBD5E1),
                shape = RoundedCornerShape(12.dp)
            )
            .background(if (isSelected) Color(0xFFFFF1F2) else Color.White)
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color(0xFFD31B39) else Color(0xFF1E293B)
        )
    }
}

@Composable
fun HospitalOptionCard(
    hospital: HospitalOption,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) Color(0xFFD31B39) else Color(0xFFE2E8F0)
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFFFF1F2) else Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = hospital.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    if (hospital.isNearest) {
                        Spacer(modifier = Modifier.width(6.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFDCFCE7))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Nearest",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF166534)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${hospital.location} · ${hospital.distanceKm} km away · 24/7 ER",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }

            Icon(
                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = "Selected",
                tint = if (isSelected) Color(0xFFD31B39) else Color(0xFFCBD5E1),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RequestAmbulanceScreenPreview() {
    ResQTheme {
        RequestAmbulanceScreen(
            viewModel = null
        )
    }
}
