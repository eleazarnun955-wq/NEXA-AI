package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CasaCommandParserTest {
    @Test fun recognizesLocalModemAdminRequests() {
        assertEquals(CasaIntent.OpenRouterAdmin, CasaCommandParser.parse("NEXA, abre la configuración del módem"))
        assertEquals(CasaIntent.OpenRouterAdmin, CasaCommandParser.parse("entra al router"))
    }

    @Test fun recognizesDeviceInventoryRequests() {
        assertEquals(CasaIntent.ListDevices, CasaCommandParser.parse("Hey Yiya, muéstrame los celulares conectados"))
        assertEquals(CasaIntent.ListDevices, CasaCommandParser.parse("NEXA, qué aparatos están conectados"))
        assertEquals(CasaIntent.ListDevices, CasaCommandParser.parse("Yiya, muéstrame qué está conectado en mi Wi-Fi"))
        assertEquals(CasaIntent.ListDevices, CasaCommandParser.parse("qué equipos hay en la red"))
        assertEquals(CasaIntent.ListDevices, CasaCommandParser.parse("NEXA, escanea mi Wi-Fi"))
    }

    @Test fun recognizesStreamingAppLaunchAndTitleSearch() {
        assertEquals(CasaIntent.OpenStreamingApp("Netflix", "television"), CasaCommandParser.parse("NEXA, abre Netflix en la TV"))
        assertEquals(CasaIntent.SearchAndPlay("Doctor house", "Netflix", "television"), CasaCommandParser.parse("pon Doctor House en Netflix en la TV"))
    }

    @Test fun doesNotTreatMaximumAsTheMaxStreamingApp() {
        assertTrue(CasaCommandParser.parse("abre el máximo volumen en la TV") is CasaIntent.Unknown)
    }

    @Test fun recognizesTelevisionPowerCommands() {
        assertEquals(CasaIntent.SetDevicePower("television", false), CasaCommandParser.parse("apaga la TV"))
        assertEquals(CasaIntent.SetDevicePower("television", true), CasaCommandParser.parse("enciende el televisor"))
    }

    @Test fun recognizesTemporaryNetworkBlockAndRestoreIntent() {
        val block = CasaCommandParser.parse("desconecta Samsung durante 2 horas")
        assertTrue(block is CasaIntent.BlockInternet)
        block as CasaIntent.BlockInternet
        assertEquals("samsung", block.targetName)
        assertEquals(7_200_000L, block.durationMillis)
        assertEquals(CasaIntent.RestoreInternet("samsung"), CasaCommandParser.parse("reconecta Samsung"))
    }

    @Test fun recognizesLightPowerAndBrightness() {
        assertEquals(CasaIntent.SetSmartHomePower("todos", "light", false), CasaCommandParser.parse("apaga todos los focos"))
        assertEquals(CasaIntent.SetLightBrightness(null, 30), CasaCommandParser.parse("baja la intensidad de las luces al 30 por ciento"))
        assertEquals(CasaIntent.SetSmartHomePower("todos", "light", true), CasaCommandParser.parse("enciende todas las luces"))
        assertEquals(CasaIntent.SetSmartHomePower("sala", "light", false), CasaCommandParser.parse("apaga las luces de la sala"))
    }

    @Test fun recognizesSmartHomePlugAndClimateCommands() {
        assertEquals(CasaIntent.SetSmartHomePower("todos", "switch", true), CasaCommandParser.parse("enciende todos los enchufes"))
        assertEquals(CasaIntent.SetClimateTemperature(null, 23.0), CasaCommandParser.parse("pon el aire a 23 grados"))
    }

    @Test fun doesNotInventAnIntentForUnclearRequests() {
        assertTrue(CasaCommandParser.parse("qué es Netflix") is CasaIntent.Unknown)
        assertTrue(CasaCommandParser.parse("desconecta") is CasaIntent.Unknown)
    }
}
