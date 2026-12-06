package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RokuEcpParsingTest {
    @Test fun readsFriendlyDeviceNameAndTvFlag() {
        val xml = "<device-info><friendly-device-name>Sala Hisense</friendly-device-name><model-name>Roku TV</model-name><is-tv>true</is-tv></device-info>"
        assertEquals("Sala Hisense", RokuEcpTestAccess.deviceName(xml))
        assertTrue(RokuEcpTestAccess.isTv(xml))
    }
}
