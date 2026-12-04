package com.vghost.dairysathiapp.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.vghost.dairysathiapp.domain.model.AnimalId
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface PhotoCompressor {
    suspend fun compressAndSave(sourceUri: Uri, animalId: AnimalId): Result<String>
}

class LocalPhotoCompressor(
    private val context: Context,
    private val photosDir: File = File(context.filesDir, "animal_photos")
) : PhotoCompressor {

    override suspend fun compressAndSave(sourceUri: Uri, animalId: AnimalId): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (!photosDir.exists()) photosDir.mkdirs()

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                openBytesStream(sourceUri).use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                }
                require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Invalid image source" }

                val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DIMENSION_PX)
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                var bitmap = openBytesStream(sourceUri).use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: error("Failed to decode bitmap")

                bitmap = scaleDownIfNeeded(bitmap, MAX_DIMENSION_PX)

                val compressedBytes = compressWithinBudget(bitmap)
                bitmap.recycle()
                require(compressedBytes.size <= HARD_CAP_BYTES) {
                    "Compressed photo exceeds 500 KB hard cap (${compressedBytes.size} bytes)"
                }

                val targetFile = File(photosDir, "${animalId.value}.jpg")
                val tmpFile = File(photosDir, "${animalId.value}.jpg.tmp")
                FileOutputStream(tmpFile).use { out ->
                    out.write(compressedBytes)
                    out.flush()
                }
                stripAllExifTags(tmpFile)
                if (targetFile.exists()) targetFile.delete()
                check(tmpFile.renameTo(targetFile)) { "Failed to finalize photo file" }
                targetFile.absolutePath
            }
        }

    private fun openBytesStream(uri: Uri) =
        context.contentResolver.openInputStream(uri)
            ?: error("Unable to open image URI: $uri")

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var sample = 1
        val largest = maxOf(width, height)
        while (largest / (sample * 2) >= maxDim) {
            sample *= 2
        }
        return sample
    }

    private fun scaleDownIfNeeded(source: Bitmap, maxDim: Int): Bitmap {
        val w = source.width
        val h = source.height
        val maxSide = maxOf(w, h)
        if (maxSide <= maxDim) return source
        val scale = maxDim.toFloat() / maxSide.toFloat()
        val targetW = (w * scale).toInt().coerceAtLeast(1)
        val targetH = (h * scale).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(source, targetW, targetH, true)
        if (scaled !== source) source.recycle()
        return scaled
    }

    private fun compressWithinBudget(initialBitmap: Bitmap): ByteArray {
        var current = initialBitmap
        val baos = ByteArrayOutputStream()
        val qualities = intArrayOf(85, 72, 60, 48, 36, 25)
        for (attempt in 0 until 4) {
            for (q in qualities) {
                baos.reset()
                current.compress(Bitmap.CompressFormat.JPEG, q, baos)
                if (baos.size() <= TARGET_BYTES) {
                    if (current !== initialBitmap) current.recycle()
                    return baos.toByteArray()
                }
            }
            val nextW = (current.width * 0.72f).toInt().coerceAtLeast(160)
            val nextH = (current.height * 0.72f).toInt().coerceAtLeast(160)
            if (nextW == current.width && nextH == current.height) break
            val next = Bitmap.createScaledBitmap(current, nextW, nextH, true)
            if (current !== initialBitmap) current.recycle()
            current = next
        }
        if (current !== initialBitmap) current.recycle()
        return baos.toByteArray()
    }

    private fun stripAllExifTags(file: File) {
        val exif = ExifInterface(file.absolutePath)
        val tagsToClear = listOf(
            ExifInterface.TAG_MAKE,
            ExifInterface.TAG_MODEL,
            ExifInterface.TAG_SOFTWARE,
            ExifInterface.TAG_DATETIME,
            ExifInterface.TAG_DATETIME_ORIGINAL,
            ExifInterface.TAG_DATETIME_DIGITIZED,
            ExifInterface.TAG_GPS_LATITUDE,
            ExifInterface.TAG_GPS_LATITUDE_REF,
            ExifInterface.TAG_GPS_LONGITUDE,
            ExifInterface.TAG_GPS_LONGITUDE_REF,
            ExifInterface.TAG_GPS_ALTITUDE,
            ExifInterface.TAG_GPS_ALTITUDE_REF,
            ExifInterface.TAG_GPS_TIMESTAMP,
            ExifInterface.TAG_GPS_DATESTAMP,
            ExifInterface.TAG_USER_COMMENT,
            ExifInterface.TAG_IMAGE_DESCRIPTION,
            ExifInterface.TAG_ARTIST,
            ExifInterface.TAG_COPYRIGHT
        )
        tagsToClear.forEach { exif.setAttribute(it, null) }
        exif.saveAttributes()
    }

    companion object {
        const val TARGET_BYTES = 200 * 1024
        const val HARD_CAP_BYTES = 500 * 1024
        private const val MAX_DIMENSION_PX = 1024
    }
}
