package com.eleazarcompany.nexaai

internal enum class AvatarViseme { REST, CLOSED, FV, L, W, A, E, I, O, U }

internal data class LipPlacement(
    val centerX: Float,
    val centerY: Float,
    val width: Float,
    val closedHeight: Float,
    val openHeight: Float
)

internal object AvatarLipSyncPolicy {
    /** v159: preserve the requested opposite-direction triple tilt (-18° versus the prior +6°). */
    const val mouthTiltDegrees: Float = -18f

    /** Maps source-image normalized coordinates into the centered ContentScale.Fit image rectangle. */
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
        return Pair(
            offsetX + normalizedX.coerceIn(0f, 1f) * renderedWidth,
            offsetY + normalizedY.coerceIn(0f, 1f) * renderedHeight
        )
    }


    /** Selects a mouth pose from the word range reported by Android TTS (API 26+). */
    fun visemeForTextRange(text: String): AvatarViseme {
        val normalized = java.text.Normalizer.normalize(text.lowercase(), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
        if (normalized.isBlank()) return AvatarViseme.REST
        if (normalized.all { it in "bmp" }) return AvatarViseme.CLOSED
        val vowel = normalized.firstOrNull { it in "aeiou" } ?: return AvatarViseme.REST
        return when (vowel) {
            'a' -> AvatarViseme.A
            'e' -> AvatarViseme.E
            'i' -> AvatarViseme.I
            'o' -> AvatarViseme.O
            'u' -> AvatarViseme.U
            else -> AvatarViseme.REST
        }
    }


    /** Expanded Spanish articulation classes, collapsed to avoid one-frame consonant flicker. */
    fun visemeSequenceForTextRange(text: String): List<AvatarViseme> {
        val normalized = java.text.Normalizer.normalize(text.lowercase(), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\\\p{Mn}+"), "")
        val frames = normalized.mapNotNull { ch ->
            when (ch) {
                'a' -> AvatarViseme.A
                'e' -> AvatarViseme.E
                'i' -> AvatarViseme.I
                'o' -> AvatarViseme.O
                'u' -> AvatarViseme.U
                'b', 'm', 'p' -> AvatarViseme.CLOSED
                'f', 'v' -> AvatarViseme.FV
                'w' -> AvatarViseme.W
                'l', 't', 'd', 'n', 'r', 's', 'c', 'g', 'j', 'x', 'z', 'y', 'h', 'q' -> AvatarViseme.L
                else -> null
            }
        }
        val compact = frames.fold(mutableListOf<AvatarViseme>()) { acc, frame ->
            if (acc.lastOrNull() != frame) acc += frame
            acc
        }
        if (compact.isNotEmpty() && compact.last() != AvatarViseme.REST) compact += AvatarViseme.REST
        return compact
    }

    /** RMS-derived normalized loudness from Android TTS PCM16 little-endian chunks. */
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

    /** Smooths frame-to-frame loudness to avoid harsh mouth jitter. */
    fun smoothAmplitude(previous: Float, target: Float): Float {
        val from = previous.coerceIn(0f, 1f)
        val to = target.coerceIn(0f, 1f)
        val factor = if (to > from) 0.62f else 0.30f
        return from + (to - from) * factor
    }

    /** Coordinates are measured against the actual 480x717 original portrait assets. */
    fun placement(gender: AvatarGender): LipPlacement = when (gender) {
        // Female original: visible lip center is approximately y=0.386 of source portrait.
        AvatarGender.FEMALE -> LipPlacement(0.505f, 0.386f, 0.105f, 0.0015f, 0.020f)
        // Male original: visible lip center is approximately y=0.402; prior 0.59 value landed on the chest.
        AvatarGender.MALE -> LipPlacement(0.505f, 0.402f, 0.105f, 0.0015f, 0.020f)
    }
}
