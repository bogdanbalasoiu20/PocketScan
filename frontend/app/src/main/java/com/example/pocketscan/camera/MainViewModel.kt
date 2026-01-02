package com.example.pocketscan.camera


import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class MainViewModel : ViewModel() {
    val pending = MutableStateFlow<File?>(null)


    fun setPending(file: File) {
        pending.value = file
    }


    fun clearPending() {
        pending.value = null
    }
}
