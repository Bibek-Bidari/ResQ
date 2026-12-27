package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.ReportIncidentModel
import com.example.resq.repository.ReportIncidentRepo
import com.example.resq.repository.ReportIncidentRepoImpl

class ReportIncidentViewModel(
    private val repository: ReportIncidentRepo = ReportIncidentRepoImpl()
) : ViewModel() {

    fun submitIncidentReport(
        model: ReportIncidentModel,
        callback: (Boolean, String, String?) -> Unit
    ) {
        if (model.location.isBlank()) {
            callback(false, "Please specify incident location", null)
            return
        }
        if (model.description.isBlank()) {
            callback(false, "Please describe the emergency", null)
            return
        }
        repository.submitIncidentReport(model, callback)
    }
}
