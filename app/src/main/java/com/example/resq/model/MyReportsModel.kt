package com.example.resq.model

data class MyReportsModel(
    val reports: List<CitizenReportItem> = emptyList(),
    val allCount: Int = 0,
    val activeCount: Int = 0,
    val resolvedCount: Int = 0
)
