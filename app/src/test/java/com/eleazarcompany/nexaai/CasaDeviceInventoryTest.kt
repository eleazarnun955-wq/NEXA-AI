package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CasaDeviceInventoryTest {
    @Test fun mergesDifferentDiscoverySourcesByIp() {
        val devices = CasaDeviceInventory.combine(
            listOf(RokuDevice("192.168.1.11", "Hisense Roku TV", "Hisense Roku TV", true)),
            listOf(CasaNetworkService("Hisense Roku TV", "_googlecast._tcp.", "192.168.1.11", 8060)),
            listOf(CasaLanScanner.Host("192.168.1.11", listOf(8060, 8080)))
        )
        assertEquals(1, devices.size)
        assertEquals("Hisense Roku TV", devices.single().name)
        assertEquals("192.168.1.11", devices.single().address)
        assertEquals(3, devices.single().details.size)
    }

    @Test fun doesNotInventMacAddressesOrNames() {
        val devices = CasaDeviceInventory.combine(
            emptyList(),
            emptyList(),
            listOf(CasaLanScanner.Host("192.168.1.25", listOf(80)))
        )
        assertEquals("Equipo sin nombre", devices.single().name)
        assertTrue(devices.single().details.none { it.contains("MAC", true) })
    }
}
