package com.example.resq.repository

import com.example.resq.model.ResqUiStateStore
import com.example.resq.model.TrackReportModel
import com.example.resq.model.TrackTimelineStep

class TrackReportRepoImpl : TrackReportRepo {
    override fun getReportTracking(
        reportId: String,
        callback: (Boolean, TrackReportModel, String) -> Unit
    ) {
        val report = ResqUiStateStore.citizenReports.find { it.reportId == reportId }
            ?: ResqUiStateStore.citizenReports.first()

        val steps = listOf(
            TrackTimelineStep(
                title = "Report Received",
                subtitle = "GPS location and incident details logged.",
                timeText = "10:42 AM",
                state = "DONE"
            ),
            TrackTimelineStep(
                title = "Nearest Officer Auto-Notified",
                subtitle = "System automatically assigned ${report.assignedOfficer}.",
                timeText = "10:42 AM",
                state = "DONE"
            ),
            TrackTimelineStep(
                title = "Officer En Route",
                subtitle = if (report.isActive) "Approaching via Kantipath — 4 mins away." else "Response completed on scene.",
                timeText = if (report.isActive) "Now" else "Done",
                state = if (report.isActive) "ACTIVE" else "DONE"
            ),
            TrackTimelineStep(
                title = "On Scene & Resolved",
                subtitle = if (report.isActive) "Pending arrival confirmation." else report.summaryText,
                timeText = if (report.isActive) "" else report.reportedAt,
                state = if (report.isActive) "PENDING" else "DONE"
            )
        )

        val model = TrackReportModel(
            reportId = report.reportId,
            title = report.title,
            status = report.status.uppercase(),
            etaText = report.etaText,
            reportedAt = report.reportedAt,
            isActive = report.isActive,
            officerName = report.assignedOfficer,
            officerUnit = report.officerUnit,
            officerDistance = report.distanceKm,
            officerPhone = report.officerPhone,
            summaryText = report.summaryText,
            evidenceUriString = report.evidenceUriString,
            timelineSteps = steps
        )
        callback(true, model, "Tracking status loaded")
    }
}
