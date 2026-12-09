package com.eleazarcompany.nexaai

import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.IntSize

/**
 * Warps the avatar's own bitmap pixels using detected lip, jaw and eye contours.
 * No replacement lip artwork is drawn. A small inner-mouth shadow only fills the
 * gap exposed when the original upper/lower lip pixels move apart.
 */
@Composable
internal fun AvatarNaturalFaceImage(
    bitmap: Bitmap,
    face: AvatarFaceLandmarks,
    mouthOpen: Float,
    mouthViseme: AvatarViseme,
    modifier: Modifier = Modifier
) {
    val blinkTransition = rememberInfiniteTransition(label = "nexa-natural-blink")
    val blink by blinkTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 4600
                0f at 0
                1f at 95
                1f at 155
                0f at 255
                0f at 4600
            }
        ),
        label = "natural-avatar-blink"
    )
    val bitmapPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    }
    val cavityPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.argb(220, 30, 12, 20) }
    }

    Canvas(modifier = modifier) {
        val scale = minOf(size.width / bitmap.width.toFloat(), size.height / bitmap.height.toFloat())
        val offsetX = (size.width - bitmap.width * scale) / 2f
        val offsetY = (size.height - bitmap.height * scale) / 2f
        val vowelFactor = when (mouthViseme) {
            AvatarViseme.A -> 1.08f
            AvatarViseme.E -> 0.78f
            AvatarViseme.I -> 0.52f
            AvatarViseme.O -> 0.98f
            AvatarViseme.U -> 0.68f
            AvatarViseme.CLOSED -> 0.08f
            AvatarViseme.REST -> 0.35f
        }
        val opening = (mouthOpen * vowelFactor).coerceIn(0f, 1f)
        val vertices = AvatarFaceMeshPolicy.warpedVertices(bitmap.width, bitmap.height, face, opening, blink)

        drawIntoCanvas { composeCanvas ->
            val canvas = composeCanvas.nativeCanvas
            val checkpoint = canvas.save()
            canvas.translate(offsetX, offsetY)
            canvas.scale(scale, scale)
            canvas.drawBitmapMesh(
                bitmap,
                AvatarFaceMeshPolicy.MESH_WIDTH,
                AvatarFaceMeshPolicy.MESH_HEIGHT,
                vertices,
                0,
                null,
                0,
                bitmapPaint
            )
            if (opening > 0.10f) {
                val cx = face.mouthCenterX * bitmap.width
                val upper = face.upperLipEdgeY * bitmap.height
                val lower = face.lowerLipEdgeY * bitmap.height
                val gap = bitmap.height * (0.003f + 0.024f * opening)
                val halfWidth = face.mouthWidth * bitmap.width * 0.25f
                // A tapered, lip-following oral cavity avoids the detached black-oval look.
                // Its upper and lower curves track the detected lip edges and narrow at the corners.
                val left = cx - halfWidth
                val right = cx + halfWidth
                val top = upper - gap * 0.30f
                val bottom = lower + gap * 0.42f
                val cavity = android.graphics.Path().apply {
                    moveTo(left, (top + bottom) * 0.5f)
                    cubicTo(left + halfWidth * 0.48f, top - gap * 0.08f,
                        right - halfWidth * 0.48f, top - gap * 0.08f,
                        right, (top + bottom) * 0.5f)
                    cubicTo(right - halfWidth * 0.48f, bottom + gap * 0.08f,
                        left + halfWidth * 0.48f, bottom + gap * 0.08f,
                        left, (top + bottom) * 0.5f)
                    close()
                }
                canvas.drawPath(cavity, cavityPaint)
            }
            canvas.restoreToCount(checkpoint)
        }
    }
}
