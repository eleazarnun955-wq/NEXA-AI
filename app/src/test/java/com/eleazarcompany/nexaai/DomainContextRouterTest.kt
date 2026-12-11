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

    @Test fun generalQuestionsDoNotRetrieveMedicalOrSexualHealthCards() {
        assertEquals(false, DomainContextRouter.isCompatible(DomainContextRouter.Domain.GENERAL, "Salud y bienestar"))
        assertEquals(false, DomainContextRouter.isCompatible(DomainContextRouter.Domain.GENERAL, "Sexualidad y salud sexual"))
        assertEquals(true, DomainContextRouter.isCompatible(DomainContextRouter.Domain.GENERAL, "Ciencia"))
        assertEquals(true, DomainContextRouter.isCompatible(DomainContextRouter.Domain.GENERAL, "Historia y sociedad"))
    }

    @Test fun explicitSexualHealthQuestionIsMedical() {
        assertEquals(
            DomainContextRouter.Domain.MEDICAL,
            DomainContextRouter.classify("¿Qué es la respuesta sexual humana?")
        )
    }

    @Test fun urgentMedicalTriageOnlyRunsForMedicalDomain() {
        assertEquals(
            DomainContextRouter.Domain.MEDICAL,
            DomainContextRouter.classify("Tengo dolor de pecho y me falta el aire")
        )
        assertEquals(
            DomainContextRouter.Domain.GENERAL,
            DomainContextRouter.classify("Cuéntame algo interesante sobre la historia")
        )
    }
}
