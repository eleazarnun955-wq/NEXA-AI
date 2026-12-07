package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarLipSyncPolicyTest {
    @Test
    fun amplitudeSmoothingMovesTowardTargetWithoutOvershooting() {
        val opening = AvatarLipSyncPolicy.smoothAmplitude(0.2f, 1f)
        assertTrue(opening > 0.2f && opening < 1f)
        val closing = AvatarLipSyncPolicy.smoothAmplitude(opening, 0f)
        assertTrue(closing in 0f..opening)
    }

    @Test
    fun amplitudeSmoothingClampsInvalidLevels() {
        assertTrue(AvatarLipSyncPolicy.smoothAmplitude(0f, 2f) in 0f..1f)
        assertEquals(0f, AvatarLipSyncPolicy.smoothAmplitude(-1f, -2f), 0.0001f)
    }

    @Test
    fun femaleMouthPlacementIsOnTheFaceAndSizedForLips() {
        val p = AvatarLipSyncPolicy.placement(AvatarGender.FEMALE)
        assertEquals(0.505f, p.centerX, 0.001f)
        assertTrue("Female lip overlay must be around the mouth, not the chest", p.centerY in 0.36f..0.43f)
        assertEquals(0.12f, p.width, 0.001f)
        assertTrue(p.openHeight > p.closedHeight)
        assertTrue(p.openHeight <= 0.03f)
    }

    @Test
    fun maleMouthPlacementRemainsUnchanged() {
        val p = AvatarLipSyncPolicy.placement(AvatarGender.MALE)
        assertEquals(0.51f, p.centerX, 0.001f)
        assertEquals(0.59f, p.centerY, 0.001f)
        assertEquals(0.15f, p.width, 0.001f)
        assertTrue(p.openHeight > p.closedHeight)
    }

    @Test
    fun fitMappingAccountsForLetterboxingOnWideCanvas() {
        val point = AvatarLipSyncPolicy.mapToFit(
            normalizedX = 0.5f, normalizedY = 0.5f,
            canvasWidth = 300f, canvasHeight = 200f,
            sourceWidth = 100f, sourceHeight = 100f
        )
        assertEquals(150f, point.first, 0.001f)
        assertEquals(100f, point.second, 0.001f)
    }

    @Test
    fun fitMappingUsesRenderedImageBoundsOnTallCanvas() {
        val point = AvatarLipSyncPolicy.mapToFit(
            normalizedX = 1f, normalizedY = 0.5f,
            canvasWidth = 200f, canvasHeight = 300f,
            sourceWidth = 100f, sourceHeight = 100f
        )
        assertEquals(200f, point.first, 0.001f)
        assertEquals(150f, point.second, 0.001f)
    }

    @Test
    fun audioAmplitudeReturnsZeroForSilence() {
        assertEquals(0f, AvatarLipSyncPolicy.audioAmplitude(ByteArray(16)), 0.0001f)
    }

    @Test
    fun audioAmplitudeGrowsWithSignalLevel() {
        val quiet = ByteArray(64) { index -> if (index % 2 == 0) 0x10.toByte() else 0x00 }
        val loud = ByteArray(64) { index -> if (index % 2 == 0) 0x00 else 0x40 }
        assertTrue(AvatarLipSyncPolicy.audioAmplitude(loud) > AvatarLipSyncPolicy.audioAmplitude(quiet))
        assertTrue(AvatarLipSyncPolicy.audioAmplitude(loud) in 0f..1f)
    }
}
