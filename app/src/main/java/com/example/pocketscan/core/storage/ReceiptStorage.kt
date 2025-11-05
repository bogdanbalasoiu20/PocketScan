package com.example.pocketscan.core.storage

import android.net.Uri
import androidx.camera.core.ImageCapture

interface ReceiptStorage {
    /**
     * Pregătește un Uri în MediaStore unde vom salva JPEG-ul camerei.
     * Exemplu RELATIVE_PATH: Pictures/PocketScan
     */
    suspend fun createImageEntry(displayName: String): Uri

    /**
     * După captură, finalizează și întoarce Uri-ul final (ex. scoate IS_PENDING pe API 29+).
     * Dacă ImageCapture a scris direct în Uri, returnează același Uri.
     */
    suspend fun finalizeCapture(result: ImageCapture.OutputFileResults): Uri

    /** Șterge imaginea din MediaStore (best effort). */
    suspend fun delete(uri: Uri): Boolean
}