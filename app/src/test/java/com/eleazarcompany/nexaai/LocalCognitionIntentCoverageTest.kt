package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalCognitionIntentCoverageTest {
    @Test fun recognizesRequirementsAndConfigurationQuestions() {
        assertEquals(LocalCognitionEngine.Intent.REQUIREMENTS, LocalCognitionEngine.classify("¿Cuáles son los requisitos para instalarlo?"))
        assertEquals(LocalCognitionEngine.Intent.CONFIGURATION, LocalCognitionEngine.classify("¿Dónde se configura el router?"))
    }

    @Test fun recognizesCompatibilityMaintenanceCostAndLocation() {
        assertEquals(LocalCognitionEngine.Intent.COMPATIBILITY, LocalCognitionEngine.classify("¿Es compatible con Android?"))
        assertEquals(LocalCognitionEngine.Intent.MAINTENANCE, LocalCognitionEngine.classify("¿Cada cuánto necesita mantenimiento?"))
        assertEquals(LocalCognitionEngine.Intent.COST, LocalCognitionEngine.classify("¿Cuánto cuesta?"))
        assertEquals(LocalCognitionEngine.Intent.LOCATION, LocalCognitionEngine.classify("¿Dónde se encuentra?"))
    }

    @Test fun doesNotInventPricesWhenCostEvidenceIsMissing() {
        val knowledge = Knowledge("Tecnología", "Router", "Un router conecta dispositivos a una red.", listOf("router", "red"))
        val response = LocalCognitionEngine.compose("¿Cuánto cuesta un router?", listOf(KnowledgeMatch(knowledge, 1.0)))
        org.junit.Assert.assertTrue(response!!.contains("No tengo precios actuales verificados"))
    }
}