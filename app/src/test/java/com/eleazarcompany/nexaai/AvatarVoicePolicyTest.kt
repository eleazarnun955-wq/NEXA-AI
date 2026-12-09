package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarVoicePolicyTest {
    @Test fun femaleVoiceNameDoesNotAccidentallyMatchMaleSubstring() {
        assertTrue(AvatarVoicePolicy.matchesVoiceName("es-female-natural", AvatarGender.FEMALE))
        assertFalse(AvatarVoicePolicy.matchesVoiceName("es-female-natural", AvatarGender.MALE))
    }

    @Test fun explicitMaleAndFemaleNamesRouteToTheirOwnAvatar() {
        assertTrue(AvatarVoicePolicy.matchesVoiceName("es-male-natural", AvatarGender.MALE))
        assertFalse(AvatarVoicePolicy.matchesVoiceName("es-male-natural", AvatarGender.FEMALE))
        assertTrue(AvatarVoicePolicy.matchesVoiceName("es-woman-voice", AvatarGender.FEMALE))
        assertFalse(AvatarVoicePolicy.matchesVoiceName("es-man-voice", AvatarGender.FEMALE))
    }

    @Test fun fallbackPitchIsLowerForMaleAndHigherForFemale() {
        assertTrue(AvatarVoicePolicy.fallbackPitch(AvatarGender.MALE) < AvatarVoicePolicy.fallbackPitch(AvatarGender.FEMALE))
        assertEquals(0.86f, AvatarVoicePolicy.fallbackPitch(AvatarGender.MALE), 0.001f)
        assertEquals(1.04f, AvatarVoicePolicy.fallbackPitch(AvatarGender.FEMALE), 0.001f)
    }
}