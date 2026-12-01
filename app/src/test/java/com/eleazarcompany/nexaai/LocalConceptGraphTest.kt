package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalConceptGraphTest {
    @Test fun recognizesSpanishAccentAndAliasVariants() {
        val ids = LocalConceptGraph.sharedConceptIds(
            "BPM y tempo para mezclar canciones",
            "Los beats por minuto ayudan al beatmatching y la mezcla"
        )
        assertTrue(ids.contains("audio-tempo"))
        assertTrue(ids.contains("audio-mixing"))
    }

    @Test fun linksEquivalentAudioLevelTerms() {
        val ids = LocalConceptGraph.sharedConceptIds(
            "Ganancia y margen digital antes del limitador",
            "Gain staging, headroom y limiter evitan clipping"
        )
        assertTrue(ids.contains("audio-levels"))
    }

    @Test fun linksSexualHealthConceptsWithoutAssumingConsent() {
        val ids = LocalConceptGraph.sharedConceptIds(
            "Consentimiento, permiso y límites personales",
            "El consentimiento debe ser libre y reversible"
        )
        assertTrue(ids.contains("sexual-consent"))
        assertEquals(0, LocalConceptGraph.sharedConceptIds(
            "Consentimiento y límites",
            "Anticoncepción y preservativos"
        ).size)
    }

    @Test fun doesNotConnectUnrelatedTopics() {
        assertEquals(0, LocalConceptGraph.sharedConceptCount(
            "Cómo ajustar el ecualizador de una mezcladora DJ",
            "Cómo calcular el área de un triángulo"
        ))
    }

    @Test fun detectsMathAndNetworkConcepts() {
        assertTrue(LocalConceptGraph.sharedConceptIds(
            "Calcular porcentaje y descuento",
            "Un descuento se expresa como tanto por ciento"
        ).contains("math-percent"))
        assertTrue(LocalConceptGraph.sharedConceptIds(
            "Configurar wifi y router",
            "La red inalámbrica usa Wi-Fi"
        ).contains("networking"))
    }
}
