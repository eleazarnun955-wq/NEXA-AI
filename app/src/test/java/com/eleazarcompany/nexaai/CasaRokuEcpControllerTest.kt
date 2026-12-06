package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CasaRokuEcpControllerTest {
    @Test fun mapsOnlyExplicitlySupportedStreamingApps() {
        assertEquals("12", CasaRokuEcpController.appIdFor("Netflix"))
        assertEquals("837", CasaRokuEcpController.appIdFor("YouTube"))
        assertEquals("13", CasaRokuEcpController.appIdFor("Prime Video"))
        assertNull(CasaRokuEcpController.appIdFor("Max"))
    }
}
