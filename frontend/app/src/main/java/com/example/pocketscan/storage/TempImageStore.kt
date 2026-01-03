package com.example.pocketscan.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import android.graphics.Matrix
import android.media.ExifInterface


/** Represents a locally saved image with a unique ID and file URI. */
data class ImageId(val id: String, val uri: Uri)

/** Defines a simple temporary image store API (mock/local cache). */
interface TempImageStore {
    /** Saves JPEG bytes into a temporary cache file and returns its unique ID. */
    suspend fun writeJpeg(bytes: ByteArray): ImageId

    /** Loads a bitmap from cache by ID, or returns null if not found. */
    fun read(id: String): Bitmap?

    /** Deletes an image file by ID; returns true if successfully deleted. */
    fun delete(id: String): Boolean

    /** Cleans up old files and limits the total number of cached images. */
    fun cleanup(maxAgeHours: Long = 24, maxFiles: Int = 50)
}

/** Implementation using app's cache directory (/cache/temp_images). */
class TempImageStoreImpl(private val context: Context) : TempImageStore {

    // Directory for storing temporary image files, created lazily.
    private val dir: File by lazy {
        File(context.cacheDir, "temp_images").apply { mkdirs() }
    }

    /** Writes JPEG bytes to a new cache file and returns its generated ImageId. */
    override suspend fun writeJpeg(bytes: ByteArray): ImageId {
        val id = UUID.randomUUID().toString()
        val file = File(dir, "$id.jpg")
        FileOutputStream(file).use { it.write(bytes) } // safely writes small files
        return ImageId(id, Uri.fromFile(file))
    }

    /** Decodes a JPEG file from cache into a Bitmap, or null if it doesn't exist. */
    override fun read(id: String): Bitmap? {
        val file = File(dir, "$id.jpg")
        if (!file.exists()) return null

        val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return null

        val exif = ExifInterface(file.absolutePath)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        }

        return Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            matrix,
            true
        )
    }


    /** Deletes the JPEG file corresponding to the given ID. */
    override fun delete(id: String): Boolean {
        val file = File(dir, "$id.jpg")
        return file.delete()
    }

    /**
     * Performs cleanup by:
     * 1) Removing files older than `maxAgeHours`.
     * 2) Keeping only the most recent `maxFiles` entries.
     */
    override fun cleanup(maxAgeHours: Long, maxFiles: Int) {
        val files = dir.listFiles()?.sortedByDescending { it.lastModified() } ?: return
        val now = System.currentTimeMillis()

        // Step 1: Delete old files by age
        files.filter { now - it.lastModified() > maxAgeHours * 3_600_000 }
            .forEach { it.delete() }

        // Step 2: Recheck and trim if exceeding the file count limit
        val refreshed = dir.listFiles()?.sortedByDescending { it.lastModified() } ?: return
        if (refreshed.size > maxFiles) refreshed.drop(maxFiles).forEach { it.delete() }
    }
}
