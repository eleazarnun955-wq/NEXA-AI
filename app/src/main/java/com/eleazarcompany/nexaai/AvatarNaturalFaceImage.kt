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
 * Warps only the original avatar bitmap pixels using detected lip, jaw and eye contours.
 * No synthetic mouth, dark cavity, oval, or replacement lip artwork is painted.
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
            AvatarViseme.FV -> 0.34f
            AvatarViseme.L -> 0.42f
            AvatarViseme.W -> 0.68f
            AvatarViseme.REST -> 0.35f
        }
        val opening = (mouthOpen * vowelFactor).coerceIn(0f, 1f)
        val vertices = AvatarFaceMeshPolicy.warpedVertices(bitmap.width, bitmap.height, face, opening, blink, mouthViseme)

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
            canvas.restoreToCount(checkpoint)
        }
    }
}
