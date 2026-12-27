package com.example.resq.repository

import com.example.resq.model.MyReportsModel

interface MyReportsRepo {
    fun getMyReports(
        callback: (Boolean, MyReportsModel, String) -> Unit
    )
}
