package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceRetryPolicyTest {
    @Test fun increasesDelayAfterRepeatedSpeechProviderFailures() {
        val policy = VoiceRetryPolicy(initialDelayMs = 100L, maxDelayMs = 400L)
        assertEquals(100L, policy.nextDelayMs())
        assertEquals(200L, policy.nextDelayMs())
        assertEquals(400L, policy.nextDelayMs())
        assertEquals(400L, policy.nextDelayMs())
    }

    @Test fun resetsAfterAValidWakePhraseOrUserCommand() {
        val policy = VoiceRetryPolicy(initialDelayMs = 100L, maxDelayMs = 400L)
        policy.nextDelayMs()
        policy.nextDelayMs()
        policy.reset()
        assertEquals(100L, policy.nextDelayMs())
    }
}
