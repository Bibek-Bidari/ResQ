package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.MyReportsModel
import com.example.resq.repository.MyReportsRepo
import com.example.resq.repository.MyReportsRepoImpl

class MyReportsViewModel(
    private val repository: MyReportsRepo = MyReportsRepoImpl()
) : ViewModel() {

    fun getMyReports(
        callback: (Boolean, MyReportsModel, String) -> Unit
    ) {
        repository.getMyReports(callback)
    }
}
