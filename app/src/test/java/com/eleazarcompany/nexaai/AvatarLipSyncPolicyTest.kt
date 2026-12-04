package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarLipSyncPolicyTest {
    @Test
    fun smoothingMovesMouthTowardMeasuredAmplitude() {
        val next = AvatarLipSyncPolicy.smoothAmplitude(0.2f, 0.8f)
        assertTrue(next > 0.2f && next < 0.8f)
    }

    @Test
    fun smoothingIsBoundedAndClampsInput() {
        val high = AvatarLipSyncPolicy.smoothAmplitude(0.9f, 2f)
        val low = AvatarLipSyncPolicy.smoothAmplitude(0.1f, -1f)
        assertTrue(high in 0.9f..1f)
        assertTrue(low in 0f..0.1f)
    }

    @Test
    fun femaleMouthPlacementFitsPortrait() {
        val p = AvatarLipSyncPolicy.placement(AvatarGender.FEMALE)
        assertTrue(p.centerX in 0f..1f && p.centerY in 0f..1f)
        assertTrue(p.openHeight > p.closedHeight)
    }

    @Test
    fun maleMouthPlacementFitsPortrait() {
        val p = AvatarLipSyncPolicy.placement(AvatarGender.MALE)
        assertTrue(p.centerX in 0f..1f && p.centerY in 0f..1f)
        assertTrue(p.openHeight > p.closedHeight)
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
