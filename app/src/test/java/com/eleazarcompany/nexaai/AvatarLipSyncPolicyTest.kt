package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarLipSyncPolicyTest {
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
