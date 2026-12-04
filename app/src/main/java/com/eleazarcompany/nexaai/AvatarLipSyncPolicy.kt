package com.eleazarcompany.nexaai

internal data class LipPlacement(
    val centerX: Float,
    val centerY: Float,
    val width: Float,
    val closedHeight: Float,
    val openHeight: Float
)

internal object AvatarLipSyncPolicy {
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

    fun placement(gender: AvatarGender): LipPlacement = when (gender) {
        // Coordinates are relative to the square 96x96 source portraits.
        AvatarGender.FEMALE -> LipPlacement(0.51f, 0.78f, 0.14f, 0.010f, 0.065f)
        // In the current male portrait the mouth is in the lower half of the face, not near the eyes.
        AvatarGender.MALE -> LipPlacement(0.51f, 0.59f, 0.15f, 0.010f, 0.065f)
    }
}
