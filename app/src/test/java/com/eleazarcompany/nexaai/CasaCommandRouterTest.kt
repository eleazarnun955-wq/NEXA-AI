package com.eleazarcompany.nexaai

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CasaCommandRouterTest {
    @Test fun listDevicesIsRecognizedWithoutInventingResults() {
        val reply = CasaCommandRouter.reply("Yiya, muestra los celulares conectados")
        assertNotNull(reply)
        assertTrue(reply!!.contains("no voy a inventar una lista"))
    }
    @Test fun routerBlockIsNeverReportedAsAlreadyApplied() {
        val reply = CasaCommandRouter.reply("desconecta el Samsung durante 2 horas")
        assertNotNull(reply)
        assertTrue(reply!!.contains("todavía no se ha aplicado"))
    }
    @Test fun rokuAndStreamingRequestExplainsMissingAdapter() {
        val reply = CasaCommandRouter.reply("pon Doctor House en Netflix en la TV")
        assertNotNull(reply)
        assertTrue(reply!!.contains("adaptador"))
    }
    @Test fun unrelatedQuestionFallsThroughToExistingBrain() {
        assertTrue(CasaCommandRouter.reply("¿Cómo funciona la fotosíntesis?") == null)
    }
}
