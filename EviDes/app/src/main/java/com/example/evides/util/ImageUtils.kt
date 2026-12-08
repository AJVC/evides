package com.example.evides.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import com.example.evides.domain.model.Evidence
import com.example.evides.domain.model.EvidenceType

object ImageUtils {

    fun loadEvidenceImage(evidence: Evidence, maxSize: Int): Bitmap? {
        if (evidence.uri.isBlank()) return null
        if (evidence.type == EvidenceType.VIDEO) {
            return loadVideoFrame(evidence.uri, maxSize)
        }
        return loadPhoto(evidence.uri, maxSize)
    }

    fun loadVideoFrame(path: String, maxSize: Int): Bitmap? {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(path)
            val frame = retriever.getFrameAtTime(0) ?: return null
            val ratio = maxSize.toFloat() / maxOf(frame.width, frame.height)
            if (ratio >= 1f) return frame
            return Bitmap.createScaledBitmap(
                frame,
                (frame.width * ratio).toInt(),
                (frame.height * ratio).toInt(),
                true
            )
        } catch (e: Exception) {
            return null
        } finally {
            retriever.release()
        }
    }

    fun loadPhoto(path: String, maxSize: Int): Bitmap? {
        val bounds = BitmapFactory.Options()
        bounds.inJustDecodeBounds = true
        BitmapFactory.decodeFile(path, bounds)

        var sample = 1
        while (bounds.outWidth / sample > maxSize || bounds.outHeight / sample > maxSize) {
            sample *= 2
        }

        val options = BitmapFactory.Options()
        options.inSampleSize = sample
        val bitmap = BitmapFactory.decodeFile(path, options) ?: return null

        val orientation = ExifInterface(path).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return bitmap

        val matrix = Matrix()
        matrix.postRotate(degrees)
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}