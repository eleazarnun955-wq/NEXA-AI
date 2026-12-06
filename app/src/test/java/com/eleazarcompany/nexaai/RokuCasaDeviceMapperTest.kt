package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RokuCasaDeviceMapperTest {
    @Test fun mapsRokuTvIntoSharedCasaDeviceContract() {
        val mapped = RokuCasaDeviceMapper.toCasaDevice(
            RokuDevice("192.168.1.11", "Sala", "Hisense Roku TV", true)
        )
        assertEquals("Sala", mapped.displayName)
        assertEquals(CasaDeviceType.TV, mapped.type)
        assertEquals(CasaDiscoverySource.ROKU_ECP, mapped.discoverySource)
        assertEquals(CasaConnectionState.ONLINE, mapped.connectionState)
        assertTrue(mapped.capabilities.containsAll(setOf("app_launch", "power", "volume", "mute", "playback_keys")))
    }

    @Test fun playerDoesNotClaimTelevisionPowerCapabilities() {
        val mapped = RokuCasaDeviceMapper.toCasaDevice(
            RokuDevice("192.168.1.12", "Streaming Player", "Roku Express", false)
        )
        assertEquals(CasaDeviceType.UNKNOWN, mapped.type)
        assertTrue(!mapped.capabilities.contains("power"))
    }
}
