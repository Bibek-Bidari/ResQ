package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.TrackReportModel
import com.example.resq.repository.TrackReportRepo
import com.example.resq.repository.TrackReportRepoImpl

class TrackReportViewModel(
    private val repository: TrackReportRepo = TrackReportRepoImpl()
) : ViewModel() {

    fun getReportTracking(
        reportId: String,
        callback: (Boolean, TrackReportModel, String) -> Unit
    ) {
        repository.getReportTracking(reportId, callback)
    }
}
