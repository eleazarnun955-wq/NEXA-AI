package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Test

class CasaNetworkDiscoveryTest {
    @Test fun recognizesAdvertisedServiceCategories() {
        assertEquals("Google Cast", CasaNetworkService("Living room", "_googlecast._tcp.", null, null).category)
        assertEquals("AirPlay", CasaNetworkService("Speaker", "_airplay._tcp.", null, null).category)
        assertEquals("Impresora", CasaNetworkService("Printer", "_ipp._tcp.", null, null).category)
        assertEquals("Accesorio HomeKit", CasaNetworkService("Accessory", "_hap._tcp.", null, null).category)
        assertEquals("Matter", CasaNetworkService("Device", "_matter._tcp.", null, null).category)
    }

    @Test fun unknownServiceIsNotMisidentified() {
        assertEquals("Servicio de red", CasaNetworkService("Unknown", "_other._tcp.", null, null).category)
    }
}
