package com.example.resq.model

data class TrackTimelineStep(
    val title: String = "",
    val subtitle: String = "",
    val timeText: String = "",
    val state: String = "DONE" // "DONE", "ACTIVE", "PENDING"
)

data class TrackReportModel(
    val reportId: String = "#RQ-4821",
    val title: String = "Road Accident — Thamel Marg",
    val status: String = "OFFICER EN ROUTE",
    val etaText: String = "ETA 4 mins",
    val reportedAt: String = "Today, 10:42 AM",
    val isActive: Boolean = true,
    val officerName: String = "SI Bikram Thapa",
    val officerUnit: String = "Unit Ktm-04",
    val officerDistance: String = "0.9 km away",
    val officerPhone: String = "100",
    val summaryText: String = "",
    val evidenceUriString: String = "",
    val timelineSteps: List<TrackTimelineStep> = emptyList()
)
