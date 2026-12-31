package com.example.resq.model

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf

data class CitizenReportItem(
    val reportId: String,
    val title: String,
    val category: String,
    val location: String,
    val status: String, // "Officer En Route", "Assigned", "Submitted", "Resolved"
    val isActive: Boolean,
    val assignedOfficer: String,
    val officerUnit: String,
    val officerPhone: String,
    val etaText: String,
    val distanceKm: String,
    val reportedAt: String,
    val summaryText: String,
    val description: String = "",
    val evidenceAttached: Boolean = false,
    val evidenceUriString: String = ""
)

data class NearbyPoliceStationItem(
    val id: String,
    val name: String,
    val address: String,
    val distanceKm: Double,
    val phone: String,
    val isOpen247: Boolean = true,
    val latitude: Double = 27.7172,
    val longitude: Double = 85.3240,
    val hasPhotoPlaceholder: Boolean = false
)

data class SupervisorIncidentItem(
    val incidentId: String,
    val category: String,
    val location: String,
    val priority: String, // "HIGH", "MEDIUM", "LOW"
    val status: String, // "ARRIVED", "RESOLVED", "EN ROUTE", "ASSIGNED"
    val timeAgo: String,
    val assignedOfficer: String,
    val officerBadge: String,
    val officerLocation: String,
    val reporterSummary: String,
    val description: String,
    val etaText: String,
    val isActive: Boolean,
    val timelineEvents: List<Pair<String, String>>,
    val supportingOfficers: List<String> = emptyList(),
    val assignedAtMillis: Long = System.currentTimeMillis(),
    val slaBreached: Boolean = false
)

data class SupervisorOfficerVerificationItem(
    val id: String,
    val officerName: String,
    val badgeId: String,
    val rangeOrStation: String,
    val appliedDate: String,
    val phone: String,
    val email: String,
    val address: String,
    val status: String // "Pending", "Approved", "Rejected"
)

data class SuperAdminSupervisorItem(
    val id: String,
    val initials: String,
    val fullName: String,
    val supervisorCode: String,
    val email: String,
    val station: String,
    val jurisdiction: String,
    val phone: String,
    val isActive: Boolean
)

data class SuperAdminActivityItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val timeAgo: String,
    val category: String // "INVITED", "REGISTERED", "ACTIVATED"
)

data class PoliceAssignmentItem(
    val assignmentId: String,
    val title: String,
    val category: String,
    val location: String,
    val distanceKm: String,
    val etaText: String,
    val severity: String, // "HIGH", "MEDIUM"
    val status: String, // "PENDING", "ACCEPTED", "ON THE WAY", "ARRIVED", "RESOLVED"
    val timeAgo: String,
    val citizenName: String,
    val citizenPhone: String,
    val coordinatesText: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val notes: String = "",
    val evidenceUriString: String = ""
)

data class ResqNotificationItem(
    val id: String,
    val category: String, // "EMERGENCY DISPATCH", "STATUS UPDATE", "VERIFICATION", "SAFETY NOTICE"
    val title: String,
    val body: String,
    val timeAgo: String,
    val isUnread: Boolean,
    val isEmergency: Boolean = false,
    val targetScreen: String = "NOTIFICATIONS",
    val incidentId: String = "",
    val deliveryStatus: String = "DELIVERED"
)

/**
 * Shared in-memory UI state store supporting interactive screen flows across
 * Citizen, Police Officer, Supervisor, and Super Admin UI activities.
 */
object ResqUiStateStore {
    val citizenReports = mutableStateListOf(
        CitizenReportItem(
            reportId = "#RQ-4821",
            title = "Road Accident — Thamel Marg",
            category = "Road Accident",
            location = "Thamel Marg, Kathmandu 44600",
            status = "Officer En Route",
            isActive = true,
            assignedOfficer = "SI Bikram Thapa",
            officerUnit = "Unit Ktm-04",
            officerPhone = "100",
            etaText = "ETA 4 mins",
            distanceKm = "0.9 km away",
            reportedAt = "Today, 10:42 AM",
            summaryText = "Assigned to SI Bikram Thapa · ETA 4 mins",
            description = "Two-wheeler collision near Thamel Chowk. One rider injured and needs traffic control."
        ),
        CitizenReportItem(
            reportId = "#RQ-4790",
            title = "Ambulance Request — Durbar Marg",
            category = "Road Accident",
            location = "Durbar Marg, Kathmandu",
            status = "Resolved",
            isActive = false,
            assignedOfficer = "Bir Hospital ALS Unit 02",
            officerUnit = "EMS Unit 02",
            officerPhone = "102",
            etaText = "Completed",
            distanceKm = "1.8 km away",
            reportedAt = "Nov 28, 04:15 PM",
            summaryText = "Bir Hospital ALS Unit 02 · Patient transported",
            description = "Emergency medical response completed and patient transported safely."
        ),
        CitizenReportItem(
            reportId = "#RQ-4712",
            title = "Streetlight Hazard — Patan Dhoka",
            category = "Other",
            location = "Lalitpur Metro Ward 11",
            status = "Resolved",
            isActive = false,
            assignedOfficer = "Lalitpur Metro Ward 11",
            officerUnit = "Ward Patrol",
            officerPhone = "100",
            etaText = "Cleared",
            distanceKm = "2.4 km away",
            reportedAt = "Nov 21, 08:30 PM",
            summaryText = "Lalitpur Metro Ward 11 · Cleared",
            description = "Fallen streetlight pole cleared from main road."
        )
    )

    val nearbyStations = listOf(
        NearbyPoliceStationItem(
            id = "ST-01",
            name = "District Police Office",
            address = "Bhadrakali, Kathmandu",
            distanceKm = 2.1,
            phone = "01-4261945",
            latitude = 27.6989,
            longitude = 85.3198,
            hasPhotoPlaceholder = true
        ),
        NearbyPoliceStationItem(
            id = "ST-02",
            name = "Metropolitan Police Circle",
            address = "Lainchaur, Kathmandu",
            distanceKm = 1.4,
            phone = "01-4411829",
            latitude = 27.7179,
            longitude = 85.3145
        ),
        NearbyPoliceStationItem(
            id = "ST-03",
            name = "Tourist Police Circle Thamel",
            address = "Thamel Marg, Kathmandu",
            distanceKm = 0.9,
            phone = "01-4247041",
            latitude = 27.7154,
            longitude = 85.3123
        )
    )

    val supervisorVerifications = mutableStateListOf(
        SupervisorOfficerVerificationItem(
            id = "VER-01",
            officerName = "ASI Bikram Magar",
            badgeId = "NP-2614",
            rangeOrStation = "Lalitpur Range",
            appliedDate = "30 Nov 2026",
            phone = "+977-9849-118204",
            email = "bikram.magar@nepalpolice.gov.np",
            address = "Jawalakhel, Lalitpur",
            status = "Pending"
        ),
        SupervisorOfficerVerificationItem(
            id = "VER-02",
            officerName = "SI Priya Rai",
            badgeId = "NP-2708",
            rangeOrStation = "Kathmandu Metropolitan HQ",
            appliedDate = "01 Dec 2026",
            phone = "+977-9841-662310",
            email = "priya.rai@nepalpolice.gov.np",
            address = "Maharajgunj, Kathmandu",
            status = "Pending"
        ),
        SupervisorOfficerVerificationItem(
            id = "VER-03",
            officerName = "Insp. Ramesh Thapa",
            badgeId = "NP-2041",
            rangeOrStation = "Lazimpat Circle",
            appliedDate = "18 Nov 2026",
            phone = "+977-9851-334455",
            email = "ramesh.thapa@nepalpolice.gov.np",
            address = "Lazimpat, Kathmandu",
            status = "Approved"
        )
    )

    val supervisorIncidents = mutableStateListOf(
        SupervisorIncidentItem(
            incidentId = "INC-4821",
            category = "Two-wheeler collision",
            location = "Thamel Chowk",
            priority = "HIGH",
            status = "EN ROUTE",
            timeAgo = "2m ago",
            assignedOfficer = "Insp. Ramesh Thapa",
            officerBadge = "NP-2041",
            officerLocation = "Lazimpat Rd (0.8 km)",
            reporterSummary = "Reported by Suman Karki (+977-9841-220194).",
            description = "Two-wheeler collision at Thamel Chowk.",
            etaText = "ETA: 3 MINS",
            isActive = true,
            timelineEvents = listOf(
                "22:08" to "Citizen SOS Reported",
                "22:08" to "Auto-Assigned Nearest Officer",
                "22:09" to "Officer En Route"
            )
        ),
        SupervisorIncidentItem(
            incidentId = "INC-4819",
            category = "Medical Support",
            location = "Kalanki",
            priority = "HIGH",
            status = "ARRIVED",
            timeAgo = "9m ago",
            assignedOfficer = "ASI Prakash Shrestha (Auto)",
            officerBadge = "NP-2311",
            officerLocation = "Kalanki Chowk",
            reporterSummary = "Reported by Dipak Lama (+977-9841-551109).",
            description = "Medical support requested near Kalanki underpass.",
            etaText = "ON SCENE",
            isActive = true,
            timelineEvents = listOf(
                "21:58" to "Citizen SOS Reported",
                "21:59" to "Auto-Assigned Nearest Officer",
                "22:05" to "Officer Arrived at Location"
            )
        ),
        SupervisorIncidentItem(
            incidentId = "INC-4812",
            category = "Traffic Issue",
            location = "Suryabinayak",
            priority = "MEDIUM",
            status = "RESOLVED",
            timeAgo = "28m ago",
            assignedOfficer = "Sgt. Sita Gurung (Auto)",
            officerBadge = "NP-1984",
            officerLocation = "Suryabinayak Hwy",
            reporterSummary = "Reported by Hari Bahadur (+977-9813-442210).",
            description = "Disabled truck cleared from Suryabinayak highway lane.",
            etaText = "CLOSED",
            isActive = false,
            timelineEvents = listOf(
                "21:35" to "Citizen Report Logged",
                "21:36" to "Sgt. Sita Gurung Accepted",
                "21:55" to "Traffic Cleared & Resolved"
            )
        )
    )

    val supervisors = mutableStateListOf(
        SuperAdminSupervisorItem(
            id = "SUP-1",
            initials = "BA",
            fullName = "Bibek Adhikari",
            supervisorCode = "SUP-1042",
            email = "bibek.adhikari@resq.gov.np",
            station = "Kathmandu Metropolitan HQ",
            jurisdiction = "Kathmandu Valley",
            phone = "+977-98511-44210",
            isActive = true
        ),
        SuperAdminSupervisorItem(
            id = "SUP-2",
            initials = "SG",
            fullName = "Sunita Gurung",
            supervisorCode = "SUP-1038",
            email = "sunita.gurung@resq.gov.np",
            station = "Pokhara Metro Police Circle",
            jurisdiction = "Kaski District",
            phone = "+977-98560-22114",
            isActive = true
        ),
        SuperAdminSupervisorItem(
            id = "SUP-3",
            initials = "PT",
            fullName = "Prakash Tamang",
            supervisorCode = "SUP-1029",
            email = "prakash.tamang@resq.gov.np",
            station = "Lalitpur District Police Office",
            jurisdiction = "Lalitpur — Patan Zone",
            phone = "+977-98412-88771",
            isActive = false
        )
    )

    val adminActivities = mutableStateListOf(
        SuperAdminActivityItem(
            id = "ACT-1",
            title = "New Supervisor Invited",
            subtitle = "anita.basnet@resq.gov.np · Patan",
            timeAgo = "12m ago",
            category = "INVITED"
        ),
        SuperAdminActivityItem(
            id = "ACT-2",
            title = "Supervisor Registration Completed",
            subtitle = "Bibek Adhikari · Kathmandu HQ",
            timeAgo = "2h ago",
            category = "REGISTERED"
        ),
        SuperAdminActivityItem(
            id = "ACT-3",
            title = "Supervisor Account Activated",
            subtitle = "Sunita Gurung · Pokhara Circle",
            timeAgo = "Yesterday",
            category = "ACTIVATED"
        )
    )

    val issuedInviteCodes = mutableStateListOf("RESQ-SUP-8492")

    val policeAssignments = mutableStateListOf(
        PoliceAssignmentItem(
            assignmentId = "#RQ-4821",
            title = "Road Accident — Thamel Marg",
            category = "Road Accident",
            location = "Thamel Marg, Kathmandu",
            distanceKm = "0.9 km",
            etaText = "ETA 4m",
            severity = "HIGH",
            status = "PENDING",
            timeAgo = "2m ago",
            citizenName = "Aarav Shrestha",
            citizenPhone = "+977-9841-234567",
            coordinatesText = "27.7154, 85.3123 (GPS Verified)",
            description = "Two-wheeler collision near Thamel Chowk, 1 person injured.",
            latitude = 27.7154,
            longitude = 85.3123
        ),
        PoliceAssignmentItem(
            assignmentId = "#RQ-4818",
            title = "Theft / Crime — Lazimpat Chowk",
            category = "Theft / Crime",
            location = "Lazimpat Rd, Kathmandu",
            distanceKm = "1.3 km",
            etaText = "ETA 6m",
            severity = "HIGH",
            status = "ON THE WAY",
            timeAgo = "11m ago",
            citizenName = "Suman Karki",
            citizenPhone = "+977-9841-220194",
            coordinatesText = "27.7212, 85.3192 (GPS Verified)",
            description = "Purse snatching incident reported near Lazimpat bus stop.",
            latitude = 27.7212,
            longitude = 85.3192
        ),
        PoliceAssignmentItem(
            assignmentId = "#RQ-4805",
            title = "Disaster / Fallen Pole — Patan",
            category = "Disaster",
            location = "Patan Dhoka, Lalitpur",
            distanceKm = "3.4 km",
            etaText = "Closed",
            severity = "MEDIUM",
            status = "RESOLVED",
            timeAgo = "2h ago",
            citizenName = "Nisha Maharjan",
            citizenPhone = "+977-9849-550112",
            coordinatesText = "27.6772, 85.3210",
            description = "Fallen streetlight cleared in coordination with ward team.",
            latitude = 27.6772,
            longitude = 85.3210,
            notes = "Hazard cleared and traffic restored."
        )
    )

    val officerOnDuty = mutableStateOf(true)

    val notifications = mutableStateListOf(
        ResqNotificationItem(
            id = "N-1",
            category = "EMERGENCY DISPATCH",
            title = "Officer En Route — #RQ-4821",
            body = "SI Bikram Thapa (Unit Ktm-04) accepted your Road Accident report at Thamel Marg. ETA 4 mins.",
            timeAgo = "2m ago",
            isUnread = true,
            isEmergency = true
        ),
        ResqNotificationItem(
            id = "N-2",
            category = "STATUS UPDATE",
            title = "Report Confirmed — #RQ-4821",
            body = "GPS coordinates logged and smart dispatch notified the nearest available Nepal Police unit.",
            timeAgo = "14m ago",
            isUnread = true,
            isEmergency = true
        ),
        ResqNotificationItem(
            id = "N-3",
            category = "VERIFICATION",
            title = "Officer Account Verified",
            body = "Kathmandu Metropolitan HQ Supervisor approved officer credential verification review.",
            timeAgo = "Yesterday",
            isUnread = false,
            isEmergency = false
        ),
        ResqNotificationItem(
            id = "N-4",
            category = "SAFETY NOTICE",
            title = "Kathmandu Traffic Advisory",
            body = "Heavy congestion reported along Ring Road Kalanki section. Emergency lanes remain clear.",
            timeAgo = "2 days ago",
            isUnread = false,
            isEmergency = false
        )
    )
}