package com.example.resq.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import com.example.resq.repository.ImageRepo
import com.example.resq.repository.ImageRepoImpl

class ImageViewModel(
    val repo: ImageRepo = ImageRepoImpl()
) : ViewModel() {

    fun uploadImage(
        context: Context,
        imageUri: Uri,
        callback: (String?) -> Unit
    ) {
        repo.uploadImage(context, imageUri, callback)
    }
}
