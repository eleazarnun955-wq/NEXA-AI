package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CasaCommandRouterTest {
    @Test fun listDevicesPhraseIsParsed() {
        assertEquals(CasaIntent.ListDevices, CasaCommandParser.parse("Yiya, muestra los celulares conectados"))
    }

    @Test fun routerBlockIntentKeepsDuration() {
        val intent = CasaCommandParser.parse("desconecta el Samsung durante 2 horas")
        assertTrue(intent is CasaIntent.BlockInternet)
        assertEquals(7_200_000L, (intent as CasaIntent.BlockInternet).durationMillis)
    }

    @Test fun streamingTitleAndAppAreParsed() {
        val intent = CasaCommandParser.parse("pon Doctor House en Netflix en la TV")
        assertTrue(intent is CasaIntent.SearchAndPlay)
        assertEquals("Netflix", (intent as CasaIntent.SearchAndPlay).appName)
    }

    @Test fun tvVolumeCommandIsParsed() {
        assertEquals(CasaIntent.ControlTv("television", CasaTvAction.VOLUME_UP), CasaCommandParser.parse("sube el volumen de la TV"))
    }

    @Test fun explicitHisenseTargetIsPreservedForTvControls() {
        assertEquals(CasaIntent.ControlTv("Hisense", CasaTvAction.VOLUME_UP), CasaCommandParser.parse("sube el volumen de Hisense"))
    }

    @Test fun tvPlaybackCommandIsParsed() {
        assertEquals(CasaIntent.ControlTv("television", CasaTvAction.PLAY), CasaCommandParser.parse("continúa viendo en la televisión"))
    }

    @Test fun multipleRokuDevicesRequireAnUnambiguousTarget() {
        val devices = listOf(
            RokuDevice("192.168.1.11", "Sala", "Hisense Roku TV", true),
            RokuDevice("192.168.1.12", "Cuarto", "TCL Roku TV", true)
        )
        assertEquals(null, CasaCommandRouter.selectUniqueRoku(devices, "television"))
        assertEquals("192.168.1.11", CasaCommandRouter.selectUniqueRoku(devices, "Hisense")?.host)
    }

    @Test fun unrelatedQuestionFallsThroughToExistingBrain() {
        assertTrue(CasaCommandParser.parse("¿Cómo funciona la fotosíntesis?") is CasaIntent.Unknown)
    }
}
