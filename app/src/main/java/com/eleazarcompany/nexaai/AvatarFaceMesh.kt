package com.eleazarcompany.nexaai

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.PointF
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceContour
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal data class EyeLandmarks(val centerX: Float, val centerY: Float, val width: Float, val height: Float)

internal data class AvatarFaceLandmarks(
    val mouthCenterX: Float,
    val upperLipEdgeY: Float,
    val lowerLipEdgeY: Float,
    val mouthWidth: Float,
    val faceLeft: Float,
    val faceRight: Float,
    val chinY: Float,
    val leftEye: EyeLandmarks?,
    val rightEye: EyeLandmarks?
)

/**
 * Detects contours on the original avatar bitmap using bundled ML Kit models.
 * Processing is local: no camera, upload, network request, or paid API.
 */
internal object AvatarFaceMeshDetector {
    suspend fun detect(context: Context, drawableId: Int): AvatarFaceLandmarks? {
        if (drawableId == 0) return null
        val bitmap = runCatching { BitmapFactory.decodeResource(context.resources, drawableId) }.getOrNull() ?: return null
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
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
                        val result = face?.let { fromFace(it, bitmap.width.toFloat(), bitmap.height.toFloat()) }
                        if (continuation.isActive) continuation.resume(result)
                    }
                    .addOnFailureListener { error ->
                        if (continuation.isActive) continuation.resumeWithException(error)
                    }
            }
        } catch (_: Exception) {
            null
        } finally {
            detector.close()
            if (!bitmap.isRecycled) bitmap.recycle()
        }
    }

    internal fun fromFace(face: Face, imageWidth: Float, imageHeight: Float): AvatarFaceLandmarks? {
        if (imageWidth <= 0f || imageHeight <= 0f) return null
        val upperBottom = face.getContour(FaceContour.UPPER_LIP_BOTTOM)?.points.orEmpty()
        val lowerTop = face.getContour(FaceContour.LOWER_LIP_TOP)?.points.orEmpty()
        val allLipPoints = upperBottom + lowerTop
        if (upperBottom.isEmpty() || lowerTop.isEmpty() || allLipPoints.size < 4) return null
        val mouthLeft = allLipPoints.minOf { it.x }
        val mouthRight = allLipPoints.maxOf { it.x }
        val width = mouthRight - mouthLeft
        if (width < imageWidth * 0.015f || width > imageWidth * 0.45f) return null
        val upperY = upperBottom.map { it.y }.average().toFloat()
        val lowerY = lowerTop.map { it.y }.average().toFloat()
        val centerX = (mouthLeft + mouthRight) / 2f
        val facePoints = face.getContour(FaceContour.FACE)?.points.orEmpty()
        val faceLeft = facePoints.minOfOrNull { it.x } ?: face.boundingBox.left.toFloat()
        val faceRight = facePoints.maxOfOrNull { it.x } ?: face.boundingBox.right.toFloat()
        val chinY = facePoints.maxOfOrNull { it.y } ?: face.boundingBox.bottom.toFloat()
        if (centerX !in 0f..imageWidth || upperY !in 0f..imageHeight ||
            lowerY !in 0f..imageHeight || faceRight <= faceLeft) return null
        return AvatarFaceLandmarks(
            mouthCenterX = centerX / imageWidth,
            upperLipEdgeY = upperY / imageHeight,
            lowerLipEdgeY = lowerY / imageHeight,
            mouthWidth = width / imageWidth,
            faceLeft = (faceLeft / imageWidth).coerceIn(0f, 1f),
            faceRight = (faceRight / imageWidth).coerceIn(0f, 1f),
            chinY = (chinY / imageHeight).coerceIn(0f, 1f),
            leftEye = eye(face.getContour(FaceContour.LEFT_EYE)?.points.orEmpty(), imageWidth, imageHeight),
            rightEye = eye(face.getContour(FaceContour.RIGHT_EYE)?.points.orEmpty(), imageWidth, imageHeight)
        )
    }

    private fun eye(points: List<PointF>, imageWidth: Float, imageHeight: Float): EyeLandmarks? {
        if (points.size < 4) return null
        val left = points.minOf { it.x }
        val right = points.maxOf { it.x }
        val top = points.minOf { it.y }
        val bottom = points.maxOf { it.y }
        if (right <= left || bottom <= top) return null
        return EyeLandmarks(
            centerX = (left + right) / (2f * imageWidth),
            centerY = (top + bottom) / (2f * imageHeight),
            width = (right - left) / imageWidth,
            height = (bottom - top) / imageHeight
        )
    }
}

/** Pure geometry used by the on-device bitmap mesh; original lip pixels are deformed, not redrawn. */
internal object AvatarFaceMeshPolicy {
    const val MESH_WIDTH = 96
    const val MESH_HEIGHT = 144

    fun warpedVertices(
        imageWidth: Int,
        imageHeight: Int,
        face: AvatarFaceLandmarks,
        mouthOpen: Float,
        blink: Float,
        viseme: AvatarViseme = AvatarViseme.REST
    ): FloatArray {
        val vertices = FloatArray((MESH_WIDTH + 1) * (MESH_HEIGHT + 1) * 2)
        val opening = mouthOpen.coerceIn(0f, 1f)
        val blinkAmount = blink.coerceIn(0f, 1f)
        val cx = face.mouthCenterX * imageWidth
        val upperY = face.upperLipEdgeY * imageHeight
        val lowerY = face.lowerLipEdgeY * imageHeight
        val mouthWidthPx = (face.mouthWidth * imageWidth).coerceAtLeast(1f)
        // Keep deformation proportional to the detected mouth, never to the whole portrait.
        // The previous 3%-of-image opening separated the lips by ~22 px and produced a dark oval.
        val openingPx = minOf(mouthWidthPx * 0.10f, imageHeight * 0.008f) * opening
        var index = 0
        for (row in 0..MESH_HEIGHT) {
            val y = imageHeight * row / MESH_HEIGHT.toFloat()
            for (column in 0..MESH_WIDTH) {
                val x = imageWidth * column / MESH_WIDTH.toFloat()
                var dx = 0f
                var dy = 0f
                val mouthX = gaussian(x - cx, mouthWidthPx * 0.42f)
                val upperWeight = mouthX * gaussian(y - upperY, imageHeight * 0.008f)
                val lowerWeight = mouthX * gaussian(y - lowerY, imageHeight * 0.009f)
                // Move only the original upper/lower lip contours by a few pixels.
                // No dark cavity, oval, mask, or replacement mouth is painted.
                dy -= openingPx * 0.34f * upperWeight
                dy += openingPx * 0.38f * lowerWeight
                val halfMouth = mouthWidthPx * 0.5f
                val shapeScale = when (viseme) {
                    AvatarViseme.O, AvatarViseme.U, AvatarViseme.W -> -0.075f
                    AvatarViseme.E, AvatarViseme.I, AvatarViseme.L, AvatarViseme.FV -> 0.055f
                    else -> 0f
                }
                dx += (x - cx) * shapeScale * mouthX * opening
                // A tiny lift at the corners gives E/I and conversational speech a living expression.
                val cornerDistance = kotlin.math.abs(x - cx)
                val cornerWeight = gaussian(cornerDistance - halfMouth * 0.82f, mouthWidthPx * 0.12f)
                val smile = if (viseme == AvatarViseme.E || viseme == AvatarViseme.I) 0.008f else 0.002f
                val cornerYWeight = gaussian(y - (upperY + lowerY) * 0.5f, imageHeight * 0.012f)
                dy -= imageHeight * smile * opening * cornerWeight * mouthX * cornerYWeight
                // A restrained jaw cue stays directly below the mouth; it cannot stretch the cheeks/chin.
                val jawX = gaussian(x - cx, mouthWidthPx * 0.72f)
                val jawY = gaussian(y - (lowerY + imageHeight * 0.026f), imageHeight * 0.030f)
                dy += openingPx * 0.16f * jawX * jawY
                // Do not rotate or shear the source head: preserve the original upright portrait.
                // Eye contours are animated independently below, so the face itself remains stable.
                // Compress each eye contour vertically during a natural blink.
                face.leftEye?.let { dy += eyeCompression(x, y, it, imageWidth, imageHeight, blinkAmount) }
                face.rightEye?.let { dy += eyeCompression(x, y, it, imageWidth, imageHeight, blinkAmount) }
                vertices[index++] = x + dx
                vertices[index++] = y + dy
            }
        }
        return vertices
    }

    private fun eyeCompression(x: Float, y: Float, eye: EyeLandmarks, width: Int, height: Int, blink: Float): Float {
        if (blink <= 0f) return 0f
        val eyeX = eye.centerX * width
        val eyeY = eye.centerY * height
        val xWeight = gaussian(x - eyeX, (eye.width * width * 0.62f).coerceAtLeast(1f))
        val yWeight = gaussian(y - eyeY, (eye.height * height * 1.1f).coerceAtLeast(1f))
        return (eyeY - y) * blink * 0.78f * xWeight * yWeight
    }

    private fun gaussian(distance: Float, sigma: Float): Float {
        val safeSigma = sigma.coerceAtLeast(0.001f)
        val scaled = distance / safeSigma
        return kotlin.math.exp((-0.5f * scaled * scaled).toDouble()).toFloat()
    }
}
