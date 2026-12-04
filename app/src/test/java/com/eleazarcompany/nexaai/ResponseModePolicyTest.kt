package com.eleazarcompany.nexaai

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResponseModePolicyTest {
    @Test fun voiceModeAlwaysSpeaksEvenIfGeneralAudioToggleIsOff() {
        assertTrue(ResponseModePolicy.shouldSpeak("VOICE", false))
        assertTrue(ResponseModePolicy.shouldSpeak("VOICE", true))
    }

    @Test fun textModeNeverSpeaks() {
        assertFalse(ResponseModePolicy.shouldSpeak("TEXT", false))
        assertFalse(ResponseModePolicy.shouldSpeak("TEXT", true))
    }

    @Test fun bothModeFollowsTheAudioToggle() {
        assertFalse(ResponseModePolicy.shouldSpeak("BOTH", false))
        assertTrue(ResponseModePolicy.shouldSpeak("BOTH", true))
    }

    @Test fun unknownModeFailsClosedToTextOnly() {
        assertFalse(ResponseModePolicy.shouldSpeak("UNKNOWN", true))
    }
}
