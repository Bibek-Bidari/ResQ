package com.example.resq.repository

import com.example.resq.model.TrackReportModel

interface TrackReportRepo {
    fun getReportTracking(
        reportId: String,
        callback: (Boolean, TrackReportModel, String) -> Unit
    )
}
