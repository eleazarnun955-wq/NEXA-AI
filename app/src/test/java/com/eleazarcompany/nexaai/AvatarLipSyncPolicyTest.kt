package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarLipSyncPolicyTest {
    @Test
    fun v158MouthTiltIsOppositeAndThreeTimesStrongerThanPreviousSixDegrees() {
        assertEquals(-18f, AvatarLipSyncPolicy.mouthTiltDegrees, 0.001f)
    }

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
    fun bothOriginalPortraitsPlaceTheOverlayOnTheMouthNotTheChest() {
        for (gender in AvatarGender.values()) {
            val p = AvatarLipSyncPolicy.placement(gender)
            assertTrue("$gender mouth must be in the face region", p.centerY in 0.36f..0.43f)
            assertTrue("$gender mouth width must stay compact", p.width in 0.09f..0.12f)
            assertTrue("$gender mouth opening must stay subtle", p.openHeight in 0.015f..0.025f)
            assertTrue(p.openHeight > p.closedHeight)
        }
    }

    @Test
    fun maleAndFemalePortraitsHaveIndependentMouthCalibration() {
        val female = AvatarLipSyncPolicy.placement(AvatarGender.FEMALE)
        val male = AvatarLipSyncPolicy.placement(AvatarGender.MALE)
        assertEquals(0.386f, female.centerY, 0.001f)
        assertEquals(0.402f, male.centerY, 0.001f)
        assertEquals(0.505f, female.centerX, 0.001f)
        assertEquals(0.505f, male.centerX, 0.001f)
    }

    @Test
    fun fitMappingAccountsForLetterboxingOnWideCanvas() {
        val point = AvatarLipSyncPolicy.mapToFit(0.5f, 0.5f, 300f, 200f, 100f, 100f)
        assertEquals(150f, point.first, 0.001f)
        assertEquals(100f, point.second, 0.001f)
    }

    @Test
    fun fitMappingUsesRenderedImageBoundsOnTallCanvas() {
        val point = AvatarLipSyncPolicy.mapToFit(1f, 0.5f, 200f, 300f, 100f, 100f)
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

    @Test
    fun ttsWordRangesSelectDistinctVowelVisemes() {
        assertEquals(AvatarViseme.A, AvatarLipSyncPolicy.visemeForTextRange("casa"))
        assertEquals(AvatarViseme.E, AvatarLipSyncPolicy.visemeForTextRange("mesa"))
        assertEquals(AvatarViseme.I, AvatarLipSyncPolicy.visemeForTextRange("vida"))
        assertEquals(AvatarViseme.O, AvatarLipSyncPolicy.visemeForTextRange("hola"))
        assertEquals(AvatarViseme.U, AvatarLipSyncPolicy.visemeForTextRange("luna"))
        assertEquals(AvatarViseme.A, AvatarLipSyncPolicy.visemeForTextRange("árbol"))
    }

    @Test
    fun closedLipConsonantsAndNonVowelRangesAreHandled() {
        assertEquals(AvatarViseme.A, AvatarLipSyncPolicy.visemeForTextRange("mamá"))
        assertEquals(AvatarViseme.A, AvatarLipSyncPolicy.visemeForTextRange("papá"))
        assertEquals(AvatarViseme.CLOSED, AvatarLipSyncPolicy.visemeForTextRange("mmm"))
        assertEquals(AvatarViseme.CLOSED, AvatarLipSyncPolicy.visemeForTextRange("ppp"))
        assertEquals(AvatarViseme.REST, AvatarLipSyncPolicy.visemeForTextRange("shh"))
        assertEquals(AvatarViseme.REST, AvatarLipSyncPolicy.visemeForTextRange(""))
    }
    @Test
    fun spanishVisemeSequenceModelsConsonantsAndReturnsToRest() {
        val sequence = AvatarLipSyncPolicy.visemeSequenceForTextRange("FAVOR")
        assertTrue(sequence.contains(AvatarViseme.FV))
        assertTrue(sequence.contains(AvatarViseme.A))
        assertTrue(sequence.contains(AvatarViseme.O))
        assertEquals(AvatarViseme.REST, sequence.last())
    }

    @Test
    fun spanishVisemeSequenceClosesLipsForBilabialSounds() {
        val sequence = AvatarLipSyncPolicy.visemeSequenceForTextRange("mamá")
        assertTrue(sequence.contains(AvatarViseme.CLOSED))
        assertTrue(sequence.contains(AvatarViseme.A))
    }

}
