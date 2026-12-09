package com.eleazarcompany.nexaai

import android.graphics.Bitmap
import android.graphics.BitmapFactory

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Full-screen composition: soft backdrop fills the display; foreground keeps its proportions. */
@Composable
internal fun AvatarPortrait(
    visual: AvatarVisualSpec,
    fallback: String,
    mouthOpen: Float = 0f,
    mouthViseme: AvatarViseme = AvatarViseme.REST,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = context.resources
    val packageName = context.packageName
    val portraitId = remember(visual.portraitResourceName) {
        resources.getIdentifier(visual.portraitResourceName, "drawable", packageName)
    }
    val outfitId = remember(visual.outfitResourceName) {
        resources.getIdentifier(visual.outfitResourceName, "drawable", packageName)
    }
    val sceneId = remember(visual.backgroundResourceName) {
        resources.getIdentifier(visual.backgroundResourceName, "drawable", packageName)
    }

    // The portrait itself stays still; only the small status indicator may pulse.
    val motion = rememberInfiniteTransition(label = "nexa-avatar-status")
    val statusPulse = motion.animateFloat(
        initialValue = 0.38f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (visual.motionState == AvatarMotionState.SPEAKING) 420 else 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "avatar-live-status-pulse"
    ).value
    val fallbackMouth = AvatarLipSyncPolicy.placement(visual.gender)
    var detectedMouth by remember(portraitId) { mutableStateOf<DetectedLipPlacement?>(null) }
    var detectedFace by remember(portraitId) { mutableStateOf<AvatarFaceLandmarks?>(null) }
    LaunchedEffect(portraitId) {
        detectedMouth = if (portraitId != 0) {
            withContext(Dispatchers.IO) { AvatarMouthLandmarkDetector.detect(context, portraitId) }
        } else null
        detectedFace = if (portraitId != 0) {
            withContext(Dispatchers.IO) { AvatarFaceMeshDetector.detect(context, portraitId) }
        } else null
    }
    val portraitBitmap = remember(portraitId) {
        if (portraitId != 0) runCatching { BitmapFactory.decodeResource(resources, portraitId) }.getOrNull() else null
    }
    DisposableEffect(portraitBitmap) {
        onDispose { if (portraitBitmap != null && !portraitBitmap.isRecycled) portraitBitmap.recycle() }
    }
    val mouth = detectedMouth?.placement ?: fallbackMouth
    val mouthTilt = detectedMouth?.tiltDegrees ?: AvatarLipSyncPolicy.mouthTiltDegrees
    val portraitPainter = if (portraitId != 0) painterResource(id = portraitId) else null
    val statusLabel = when (visual.motionState) {
        AvatarMotionState.IDLE -> "En espera"
        AvatarMotionState.LISTENING -> "Escuchando"
        AvatarMotionState.THINKING -> "Pensando"
        AvatarMotionState.SPEAKING -> "Hablando"
    }

    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier = modifier.clip(shape).border(
            1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f), shape
        ),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (sceneId != 0) {
                Image(
                    painter = painterResource(id = sceneId),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            if (portraitId != 0) {
                Image(
                    painter = painterResource(id = portraitId),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        alpha = 0.24f
                        scaleX = 1.18f
                        scaleY = 1.18f
                    },
                    contentScale = ContentScale.Crop
                )
            }
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (portraitId != 0) {
                    if (portraitBitmap != null && detectedFace != null) {
                        AvatarNaturalFaceImage(
                            bitmap = portraitBitmap,
                            face = detectedFace!!,
                            mouthOpen = mouthOpen,
                            mouthViseme = mouthViseme,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = portraitPainter!!,
                            contentDescription = "Retrato ${visual.gender.key} de NEXA; identidad ${visual.identityKey}; estado ${visual.motionState.name.lowercase()}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                } else {
                    Text(
                        text = fallback,
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics {
                            contentDescription = "Falta integrar el retrato ${visual.gender.key}; identidad reservada ${visual.identityKey}"
                        }
                    )
                }
                if (outfitId != 0) {
                    Image(
                        painter = painterResource(id = outfitId),
                        contentDescription = "Vestuario contextual: ${visual.professionKey}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
                // v159: draw a compact lip contour with vowel-specific visemes, driven by TTS word ranges and PCM loudness.
                if (portraitPainter != null && detectedFace == null) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val intrinsic = portraitPainter.intrinsicSize
                        val sourceWidth = if (intrinsic.width.isFinite() && intrinsic.width > 0f) intrinsic.width else 96f
                        val sourceHeight = if (intrinsic.height.isFinite() && intrinsic.height > 0f) intrinsic.height else 96f
                        val center = AvatarLipSyncPolicy.mapToFit(
                            mouth.centerX, mouth.centerY, size.width, size.height, sourceWidth, sourceHeight
                        )
                        val fitScale = minOf(size.width / sourceWidth, size.height / sourceHeight)
                        val openness = mouthOpen.coerceIn(0f, 1f)
                        val viseme = mouthViseme
                        val widthFactor = when (viseme) {
                            AvatarViseme.I, AvatarViseme.E -> 0.92f
                            AvatarViseme.O -> 0.72f
                            AvatarViseme.U -> 0.58f
                            else -> 1f
                        }
                        val heightFactor = when (viseme) {
                            AvatarViseme.A -> 1.25f
                            AvatarViseme.E -> 0.68f
                            AvatarViseme.I -> 0.42f
                            AvatarViseme.O -> 1.02f
                            AvatarViseme.U -> 0.78f
                            else -> 0.12f
                        }
                        val mouthWidth = mouth.width * sourceWidth * fitScale * widthFactor
                        val mouthHeight = (sourceHeight * fitScale * (0.0045f + 0.017f * openness) * heightFactor)
                            .coerceAtLeast(1.5f * fitScale)
                        val cx = center.first
                        val cy = center.second
                        val left = cx - mouthWidth / 2f
                        val right = cx + mouthWidth / 2f
                        val pivot = androidx.compose.ui.geometry.Offset(cx, cy)
                        rotate(degrees = mouthTilt, pivot = pivot) {
                            if (viseme == AvatarViseme.REST || viseme == AvatarViseme.CLOSED || openness < 0.08f) {
                                val closed = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(left, cy)
                                    cubicTo(left + mouthWidth * 0.22f, cy - mouthHeight * 0.22f, cx - mouthWidth * 0.12f, cy - mouthHeight * 0.10f, cx, cy)
                                    cubicTo(cx + mouthWidth * 0.12f, cy - mouthHeight * 0.10f, right - mouthWidth * 0.22f, cy - mouthHeight * 0.22f, right, cy)
                                }
                                drawPath(closed, Color(0xFF92505B), style = Stroke(width = (1.4f * fitScale).coerceAtLeast(1f)))
                            } else {
                                val lipContour = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(left, cy)
                                    cubicTo(left + mouthWidth * 0.18f, cy - mouthHeight * 0.95f, cx - mouthWidth * 0.18f, cy - mouthHeight * 0.92f, cx, cy - mouthHeight * 0.50f)
                                    cubicTo(cx + mouthWidth * 0.18f, cy - mouthHeight * 0.92f, right - mouthWidth * 0.18f, cy - mouthHeight * 0.95f, right, cy)
                                    cubicTo(right - mouthWidth * 0.18f, cy + mouthHeight * 0.92f, cx + mouthWidth * 0.18f, cy + mouthHeight * 0.90f, cx, cy + mouthHeight * 0.50f)
                                    cubicTo(cx - mouthWidth * 0.18f, cy + mouthHeight * 0.90f, left + mouthWidth * 0.18f, cy + mouthHeight * 0.92f, left, cy)
                                    close()
                                }
                                drawPath(lipContour, Color(0xFF985260))
                                val cavity = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(left + mouthWidth * 0.13f, cy)
                                    cubicTo(left + mouthWidth * 0.28f, cy - mouthHeight * 0.58f, cx - mouthWidth * 0.18f, cy - mouthHeight * 0.52f, cx, cy - mouthHeight * 0.30f)
                                    cubicTo(cx + mouthWidth * 0.18f, cy - mouthHeight * 0.52f, right - mouthWidth * 0.28f, cy - mouthHeight * 0.58f, right - mouthWidth * 0.13f, cy)
                                    cubicTo(right - mouthWidth * 0.28f, cy + mouthHeight * 0.52f, cx + mouthWidth * 0.18f, cy + mouthHeight * 0.52f, cx, cy + mouthHeight * 0.30f)
                                    cubicTo(cx - mouthWidth * 0.18f, cy + mouthHeight * 0.52f, left + mouthWidth * 0.28f, cy + mouthHeight * 0.52f, left + mouthWidth * 0.13f, cy)
                                    close()
                                }
                                drawPath(cavity, Color(0xFF241018))
                            }
                        }
                    }
                }
            }
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp).semantics {
                    contentDescription = "Estado del avatar: $statusLabel"
                    liveRegion = LiveRegionMode.Polite
                },
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .graphicsLayer { alpha = if (visual.motionState == AvatarMotionState.IDLE) 0.65f else statusPulse }
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(statusLabel, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
