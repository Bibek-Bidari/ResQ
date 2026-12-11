package com.example.resq.repository

import com.example.resq.model.ReportIncidentModel

interface ReportIncidentRepo {
    fun submitIncidentReport(
        model: ReportIncidentModel,
        callback: (Boolean, String, String?) -> Unit
    )
}
