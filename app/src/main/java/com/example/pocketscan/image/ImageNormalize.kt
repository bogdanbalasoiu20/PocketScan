package com.example.pocketscan.image

import android.graphics.*
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ImageNormalize {

    /**
     * Applies EXIF-like orientation: rotate by [rotationDeg] and mirror if [isFront] camera.
     */
    fun applyOrientation(src: Bitmap, rotationDeg: Int, isFront: Boolean): Bitmap {
        val m = Matrix().apply {
            postRotate(rotationDeg.toFloat())
            if (isFront) postScale(-1f, 1f)
        }
        return Bitmap.createBitmap(src, 0, 0, src.width, src.height, m, true)
    }

    /**
     * Auto-crops almost-black borders.
     * @param threshold Darkness threshold [0..255]; higher trims dark gray too (default 12).
     */
    fun autoCropBlackBorders(src: Bitmap, threshold: Int = 12): Bitmap {
        val w = src.width; val h = src.height
        val line = IntArray(w)
        var top = 0; var bottom = h - 1; var left = 0; var right = w - 1

        fun dark(c: Int): Boolean {
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF
            return (r + g + b) / 3 <= threshold
        }

        while (top < h) {
            src.getPixels(line, 0, w, 0, top, w, 1)
            if (line.any { !dark(it) }) break
            top++
        }
        while (bottom > top) {
            src.getPixels(line, 0, w, 0, bottom, w, 1)
            if (line.any { !dark(it) }) break
            bottom--
        }
        while (left < w) {
            var allDark = true
            var y = top
            while (y <= bottom) { if (!dark(src.getPixel(left, y))) { allDark = false; break }; y++ }
            if (!allDark) break
            left++
        }
        while (right > left) {
            var allDark = true
            var y = top
            while (y <= bottom) { if (!dark(src.getPixel(right, y))) { allDark = false; break }; y++ }
            if (!allDark) break
            right--
        }

        val cw = max(1, right - left + 1)
        val ch = max(1, bottom - top + 1)
        return Bitmap.createBitmap(src, left, top, cw, ch)
    }

    /**
     * Compresses JPEG adaptively towards [targetBytes] using quality down-step and fallback downscale.
     * @param targetBytes  Size target (e.g., 1_500_000 for ~1.5 MB)
     * @param minQ         Minimum JPEG quality to try before downscaling (default 60)
     * @return             Compressed JPEG bytes (<= target, or as small as possible)
     */
    fun compressJpegAdaptive(src: Bitmap, targetBytes: Int = 1_500_000, minQ: Int = 60): ByteArray {
        var q = 95
        var data: ByteArray
        do {
            val bos = ByteArrayOutputStream()
            src.compress(Bitmap.CompressFormat.JPEG, q, bos)
            data = bos.toByteArray()
            q -= 5
        } while (data.size > targetBytes && q >= minQ)

        if (data.size > targetBytes) {
            val scaled = Bitmap.createScaledBitmap(
                src,
                (src.width * 0.85).toInt(),
                (src.height * 0.85).toInt(),
                true
            )
            return compressJpegAdaptive(scaled, targetBytes, minQ)
        }
        return data
    }
}


