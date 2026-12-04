package com.eleazarcompany.nexaai

internal data class LipPlacement(
    val centerX: Float,
    val centerY: Float,
    val width: Float,
    val closedHeight: Float,
    val openHeight: Float
)

internal object AvatarLipSyncPolicy {
    fun placement(gender: AvatarGender): LipPlacement = when (gender) {
        // Coordinates are relative to the square 96x96 source portraits.
        AvatarGender.FEMALE -> LipPlacement(0.51f, 0.80f, 0.14f, 0.012f, 0.075f)
        AvatarGender.MALE -> LipPlacement(0.51f, 0.34f, 0.075f, 0.008f, 0.043f)
    }
}
