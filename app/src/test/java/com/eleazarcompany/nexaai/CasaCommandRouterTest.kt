package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class CasaCommandRouterTest {
    @Test fun selectsTheOnlyMatchingRokuByFriendlyName() {
        val sala = RokuDevice("192.168.1.11", "Hisense Sala", "Roku TV", true)
        val cuarto = RokuDevice("192.168.1.12", "Roku Cuarto", "Roku TV", true)
        assertSame(sala, CasaCommandRouter.selectUniqueRoku(listOf(sala, cuarto), "Hisense"))
        assertSame(cuarto, CasaCommandRouter.selectUniqueRoku(listOf(sala, cuarto), "Cuarto"))
    }

    @Test fun refusesAmbiguousOrMissingTargetsInsteadOfControllingTheWrongTv() {
        val sala = RokuDevice("192.168.1.11", "Roku Sala", "Roku TV", true)
        val cuarto = RokuDevice("192.168.1.12", "Roku Cuarto", "Roku TV", true)
        assertNull(CasaCommandRouter.selectUniqueRoku(listOf(sala, cuarto), "television"))
        assertNull(CasaCommandRouter.selectUniqueRoku(listOf(sala), "cocina"))
        assertNull(CasaCommandRouter.selectUniqueRoku(emptyList(), "television"))
    }

    @Test fun acceptsAnExactHostAsTarget() {
        val sala = RokuDevice("192.168.1.11", "Hisense Sala", "Roku TV", true)
        assertSame(sala, CasaCommandRouter.selectUniqueRoku(listOf(sala), "192.168.1.11"))
    }
}
