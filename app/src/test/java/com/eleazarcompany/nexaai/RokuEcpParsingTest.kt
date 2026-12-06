package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RokuEcpParsingTest {
    @Test fun readsFriendlyDeviceNameAndTvFlagFromDeviceInfo() {
        val xml = "<device-info><friendly-device-name>Sala Hisense</friendly-device-name><vendor-name>Hisense</vendor-name><model-name>Roku TV</model-name><is-tv>true</is-tv></device-info>"
        val device = RokuEcpClient.parseDeviceInfo("192.168.1.11", xml)
        assertEquals("Sala Hisense", device.displayName)
        assertTrue(device.isTv)
        assertTrue(device.modelName.contains("Hisense"))
    }

    @Test fun mapsInstalledAppTitlesToTheirRokuIds() {
        val apps = RokuEcpClient.parseApps("<apps><app id=\"12\" type=\"appl\">Netflix</app><app id=\"837\">YouTube</app></apps>")
        assertEquals("Netflix", apps["12"])
        assertEquals("YouTube", apps["837"])
    }
}
