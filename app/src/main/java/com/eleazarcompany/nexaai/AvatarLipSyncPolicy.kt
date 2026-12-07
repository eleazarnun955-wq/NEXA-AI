package com.eleazarcompany.nexaai

internal data class LipPlacement(
    val centerX: Float,
    val centerY: Float,
    val width: Float,
    val closedHeight: Float,
    val openHeight: Float
)

internal object AvatarLipSyncPolicy {
    /** Maps source-image normalized coordinates into a centered ContentScale.Fit image rectangle. */
    fun mapToFit(
        normalizedX: Float,
        normalizedY: Float,
        canvasWidth: Float,
        canvasHeight: Float,
        sourceWidth: Float,
        sourceHeight: Float
    ): Pair<Float, Float> {
        if (canvasWidth <= 0f || canvasHeight <= 0f || sourceWidth <= 0f || sourceHeight <= 0f) {
            return Pair(0f, 0f)
        }
        val scale = minOf(canvasWidth / sourceWidth, canvasHeight / sourceHeight)
        val renderedWidth = sourceWidth * scale
        val renderedHeight = sourceHeight * scale
        val offsetX = (canvasWidth - renderedWidth) / 2f
        val offsetY = (canvasHeight - renderedHeight) / 2f
        return Pair(offsetX + normalizedX.coerceIn(0f, 1f) * renderedWidth,
            offsetY + normalizedY.coerceIn(0f, 1f) * renderedHeight)
    }

    /** Estimates normalized loudness from Android TTS PCM16 little-endian audio chunks. */
    fun audioAmplitude(audio: ByteArray): Float {
        if (audio.size < 2) return 0f
        var sumSquares = 0.0
        var samples = 0
        var index = 0
        while (index + 1 < audio.size) {
            val sample = ((audio[index + 1].toInt() shl 8) or (audio[index].toInt() and 0xFF)).toShort().toInt()
            sumSquares += sample.toDouble() * sample.toDouble()
            samples++
            index += 2
        }
        if (samples == 0) return 0f
        val rms = kotlin.math.sqrt(sumSquares / samples).toFloat()
        return kotlin.math.sqrt((rms / 10500f).coerceIn(0f, 1f))
    }

    /** Smooths frame-to-frame loudness so the mouth follows speech without harsh jitter. */
    fun smoothAmplitude(previous: Float, target: Float): Float {
        val from = previous.coerceIn(0f, 1f)
        val to = target.coerceIn(0f, 1f)
        val factor = if (to > from) 0.62f else 0.30f
        return from + (to - from) * factor
    }

    fun placement(gender: AvatarGender): LipPlacement = when (gender) {
        // Calibrated to the original female portrait: lips sit just below the nose,
        // centered on the visible lips of the original 480x717 portrait; keep the overlay confined to the mouth, never the chest.
        AvatarGender.FEMALE -> LipPlacement(0.505f, 0.39f, 0.12f, 0.0025f, 0.026f)
        // Keep the male portrait calibration unchanged in this targeted female fix.
        AvatarGender.MALE -> LipPlacement(0.51f, 0.59f, 0.15f, 0.010f, 0.065f)
    }
}
