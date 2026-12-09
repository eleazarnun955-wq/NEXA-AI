package com.eleazarcompany.nexaai

import android.content.Context
import android.graphics.BitmapFactory
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.atan2
import kotlin.math.hypot
import kotlinx.coroutines.suspendCancellableCoroutine

internal data class DetectedLipPlacement(val placement: LipPlacement, val tiltDegrees: Float)

/** Offline landmark detection on NEXA avatar drawables; no camera or network is used. */
internal object AvatarMouthLandmarkDetector {
    suspend fun detect(context: Context, drawableId: Int): DetectedLipPlacement? {
        if (drawableId == 0) return null
        val bitmap = runCatching { BitmapFactory.decodeResource(context.resources, drawableId) }.getOrNull() ?: return null
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            .setMinFaceSize(0.10f)
            .build()
        val detector = FaceDetection.getClient(options)
        return try {
            suspendCancellableCoroutine { continuation ->
                continuation.invokeOnCancellation {
                    detector.close()
                    if (!bitmap.isRecycled) bitmap.recycle()
                }
                detector.process(InputImage.fromBitmap(bitmap, 0))
                    .addOnSuccessListener { faces ->
                        val face = faces.maxByOrNull { it.boundingBox.width() * it.boundingBox.height() }
                        val left = face?.getLandmark(FaceLandmark.MOUTH_LEFT)?.position
                        val right = face?.getLandmark(FaceLandmark.MOUTH_RIGHT)?.position
                        val bottom = face?.getLandmark(FaceLandmark.MOUTH_BOTTOM)?.position
                        val result = if (left != null && right != null && bottom != null) {
                            fromLandmarks(left.x, left.y, right.x, right.y, bottom.x, bottom.y, bitmap.width.toFloat(), bitmap.height.toFloat())
                        } else null
                        if (continuation.isActive) continuation.resume(result)
                    }
                    .addOnFailureListener { error -> if (continuation.isActive) continuation.resumeWithException(error) }
            }
        } catch (_: Exception) {
            null
        } finally {
            detector.close()
            if (!bitmap.isRecycled) bitmap.recycle()
        }
    }

    /** Converts detected source-image points into normalized placement and rotation. */
    fun fromLandmarks(
        leftX: Float, leftY: Float, rightX: Float, rightY: Float, bottomX: Float, bottomY: Float,
        imageWidth: Float, imageHeight: Float
    ): DetectedLipPlacement? {
        if (imageWidth <= 0f || imageHeight <= 0f) return null
        val dx = rightX - leftX
        val dy = rightY - leftY
        val widthPx = hypot(dx, dy)
        if (widthPx < imageWidth * 0.015f || widthPx > imageWidth * 0.45f) return null
        val centerX = (leftX + rightX) / 2f
        // Mouth corners define the lip center more reliably than the lower-lip landmark.
        // The old 50/50 average pulled the overlay downward; v161 weights the corners 70% and
        // applies a tiny upward calibration while retaining the detected mouth tilt.
        val cornerCenterY = (leftY + rightY) / 2f
        val centerY = cornerCenterY * 0.70f + bottomY * 0.30f - imageHeight * 0.003f
        if (centerX !in 0f..imageWidth || centerY !in 0f..imageHeight) return null
        val tilt = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat().coerceIn(-35f, 35f)
        val width = (widthPx / imageWidth).coerceIn(0.025f, 0.30f)
        val openHeight = (widthPx / imageHeight * 0.22f).coerceIn(0.004f, 0.035f)
        return DetectedLipPlacement(LipPlacement(centerX / imageWidth, centerY / imageHeight, width, 0.0015f, openHeight), tilt)
    }
}