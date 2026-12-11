package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Test

class DomainContextRouterTest {
    @Test fun dodgeNitroAcceleratorQuestionIsAutomotive() {
        assertEquals(
            DomainContextRouter.Domain.AUTOMOTIVE,
            DomainContextRouter.classify("¿Por qué mi Dodge Nitro no responde al pisar el acelerador?")
        )
    }

    @Test fun glucoseQuestionIsMedical() {
        assertEquals(
            DomainContextRouter.Domain.MEDICAL,
            DomainContextRouter.classify("¿Por qué tengo alta la glucosa?")
        )
    }

    @Test fun djQuestionIsAudio() {
        assertEquals(
            DomainContextRouter.Domain.DJ,
            DomainContextRouter.classify("¿Cómo igualo los BPM para mezclar dos pistas?")
        )
    }

    @Test fun openQuestionRemainsGeneral() {
        assertEquals(
            DomainContextRouter.Domain.GENERAL,
            DomainContextRouter.classify("Cuéntame algo interesante")
        )
    }
}
