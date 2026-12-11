package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResponsePersonalityPolicyTest {
    @Test fun manualModeIsPreserved() {
        assertEquals("CHOLO", ResponsePersonalityPolicy.resolve("CHOLO", "por favor, ayúdame"))
    }

    @Test fun chameleonDetectsMexicanCasualRegister() {
        assertEquals("CHOLO", ResponsePersonalityPolicy.resolve("CAMALEON", "Qué onda, mano, ayúdame"))
    }

    @Test fun chameleonDetectsProfanity() {
        assertEquals("GROsero", ResponsePersonalityPolicy.resolve("CAMALEON", "No manches, qué chingados pasó"))
    }

    @Test fun chameleonDetectsFormalRegister() {
        assertEquals("EDUCADO", ResponsePersonalityPolicy.resolve("CAMALEON", "¿Podría ayudarme, por favor?"))
    }

    @Test fun chameleonDetectsTechnicalRegister() {
        assertEquals("INTELECTUAL", ResponsePersonalityPolicy.resolve("CAMALEON", "Explícame la arquitectura del protocolo"))
    }

    @Test fun chameleonDetectsReflectiveRequests() {
        assertEquals("SABIO", ResponsePersonalityPolicy.resolve("CAMALEON", "Dame un consejo para una decisión importante"))
    }

    @Test fun instantAnswersKeepTheirContent() {
        val source = "Hay 3 dispositivos detectados."
        val result = ResponsePersonalityPolicy.apply(source, "CHOLO")
        assertTrue(result.contains(source))
    }

    @Test fun seriousGroseroModeAvoidsCrudePrefix() {
        val result = ResponsePersonalityPolicy.apply("Ante un sangrado intenso, llama a emergencias.", "GROsero")
        assertTrue(result.startsWith("Te lo explico directo:"))
    }
}
