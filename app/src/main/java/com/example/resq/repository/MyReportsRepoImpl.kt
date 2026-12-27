package com.example.resq.repository

import com.example.resq.model.MyReportsModel
import com.example.resq.model.ResqUiStateStore

class MyReportsRepoImpl : MyReportsRepo {
    override fun getMyReports(callback: (Boolean, MyReportsModel, String) -> Unit) {
        val reports = ResqUiStateStore.citizenReports.toList()
        val activeCount = reports.count { it.isActive }
        val resolvedCount = reports.count { !it.isActive }
        callback(
            true,
            MyReportsModel(
                reports = reports,
                allCount = reports.size,
                activeCount = activeCount,
                resolvedCount = resolvedCount
            ),
            "Reports loaded"
        )
    }
}
