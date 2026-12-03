package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalCognitionEngineTest {
    private fun match(title: String, body: String, score: Double = 10.0) =
        KnowledgeMatch(Knowledge("Test", title, body, listOf("test")), score, 1.0)

    @Test fun classifiesCommonSpanishQuestionForms() {
        assertEquals(LocalCognitionEngine.Intent.COMPARE, LocalCognitionEngine.classify("Compara estas opciones"))
        assertEquals(LocalCognitionEngine.Intent.STEPS, LocalCognitionEngine.classify("Explícame paso a paso cómo se hace"))
        assertEquals(LocalCognitionEngine.Intent.STEPS, LocalCognitionEngine.classify("Enséñame a configurar mi teléfono"))
        assertEquals(LocalCognitionEngine.Intent.STEPS, LocalCognitionEngine.classify("Dime cómo hacerlo paso a paso"))
        assertEquals(LocalCognitionEngine.Intent.ADVANTAGES, LocalCognitionEngine.classify("Dime las ventajas"))
        assertEquals(LocalCognitionEngine.Intent.DISADVANTAGES, LocalCognitionEngine.classify("Cuáles son los riesgos y desventajas"))
        assertEquals(LocalCognitionEngine.Intent.CHECKLIST, LocalCognitionEngine.classify("Haz una lista de lo que necesito"))
        assertEquals(LocalCognitionEngine.Intent.PURPOSE, LocalCognitionEngine.classify("¿Para qué sirve el alternador?"))
        assertEquals(LocalCognitionEngine.Intent.CAUSE_EFFECT, LocalCognitionEngine.classify("¿Qué pasa si se sobrecalienta?"))
        assertEquals(LocalCognitionEngine.Intent.TROUBLESHOOT, LocalCognitionEngine.classify("Mi automóvil no arranca"))
        assertEquals(LocalCognitionEngine.Intent.CHOOSE, LocalCognitionEngine.classify("¿Cuál me conviene elegir?"))
        assertEquals(LocalCognitionEngine.Intent.CHOOSE, LocalCognitionEngine.classify("¿Qué me aconsejas?"))
        assertEquals(LocalCognitionEngine.Intent.CHOOSE, LocalCognitionEngine.classify("¿Qué opción me sugieres?"))
    }

    @Test fun composesGroundedDefinition() {
        val answer = LocalCognitionEngine.compose("¿Qué es la fotosíntesis?", listOf(
            match("Fotosíntesis", "Proceso por el que las plantas convierten energía luminosa en energía química.")
        ))
        assertNotNull(answer)
        assertTrue(answer!!.contains("energía luminosa"))
    }

    @Test fun ordinaryQuestionGetsOneDirectAnswer() {
        val answer = LocalCognitionEngine.compose("¿Qué es la fotosíntesis?", listOf(
            match("Fotosíntesis", "Las plantas convierten energía luminosa en energía química."),
            match("Geografía", "La latitud mide posición al norte o sur.")
        ))
        assertNotNull(answer)
        assertTrue(answer!!.startsWith("Fotosíntesis:"))
        org.junit.Assert.assertFalse(answer.contains("Conceptos relacionados"))
    }

    @Test fun refusesUnsupportedComparison() {
        val answer = LocalCognitionEngine.compose("Compara dos métodos", listOf(
            match("Método A", "Descripción disponible del método A.")
        ))
        assertTrue(answer!!.contains("no una segunda ficha"))
    }

    @Test fun usesOnlyConceptuallyRelatedSecondaryFacts() {
        val first = match("Ecualización", "Ajusta graves, medios y agudos al mezclar audio.")
        val related = match("Frecuencias de audio", "Las frecuencias se perciben como graves, medios y agudos.")
        val unrelated = match("Geografía", "La latitud mide posición al norte o sur.")
        val answer = LocalCognitionEngine.compose("Explica la ecualización", listOf(first, related, unrelated))
        assertTrue(answer!!.contains("Frecuencias de audio"))
        org.junit.Assert.assertFalse(answer.contains("Geografía"))
    }

    @Test fun refusesWeaklyRankedRelatedFact() {
        val first = match("Ecualización", "Ajusta graves, medios y agudos al mezclar audio.")
        val weak = match("Frecuencias", "Las frecuencias se perciben como graves, medios y agudos.", 4.0)
        val answer = LocalCognitionEngine.compose("Explica la ecualización", listOf(first, weak))
        org.junit.Assert.assertFalse(answer!!.contains("Frecuencias:"))
    }

    @Test fun troubleshootingAsksForMissingDiagnosticContext() {
        val answer = LocalCognitionEngine.compose("Mi automóvil no arranca", listOf(
            match("Sistema de arranque", "La batería y el motor de arranque participan en el encendido del motor.")
        ))
        assertTrue(answer!!.contains("marca y modelo"))
        assertTrue(answer.contains("revisión segura"))
    }
    @Test fun recognizesMoreNaturalSpanishExplanationAndStepRequests() {
        assertEquals(LocalCognitionEngine.Intent.EXPLAIN, LocalCognitionEngine.classify("Desglosa este concepto"))
        assertEquals(LocalCognitionEngine.Intent.EXPLAIN, LocalCognitionEngine.classify("Aclárame cómo funciona"))
        assertEquals(LocalCognitionEngine.Intent.STEPS, LocalCognitionEngine.classify("Explícame los pasos para hacerlo"))
        assertEquals(LocalCognitionEngine.Intent.EXAMPLE, LocalCognitionEngine.classify("Ponme un ejemplo"))
    }

}
