package com.example.pocketscan.camera


import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class MainViewModel : ViewModel() {
    // Confirmed previews shown in the bottom sheet
    private val _images = MutableStateFlow<List<Bitmap>>(emptyList())
    val images = _images.asStateFlow()

    // Last captured image pending confirmation
    val pending = MutableStateFlow<File?>(null)


    // Handoff event: (imageId, imageUri) when user confirms
    val confirmedImageEvents = MutableSharedFlow<Pair<String, String>>()

    fun setPending(file: File) {
        pending.value = file
    }


    fun addConfirmedPreview(bitmap: Bitmap) {
        _images.value = _images.value + bitmap
    }

    fun clearPending() {
        pending.value = null
    }
}
