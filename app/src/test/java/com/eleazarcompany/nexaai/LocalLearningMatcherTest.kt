package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalLearningMatcherTest {
    private fun entry(title: String, body: String, keywords: List<String>) =
        Knowledge("Aprendizaje del usuario", title, body, keywords)

    @Test fun prioritizesMatchingQuestionAndKeywordsOverIncidentalBodyWords() {
        val unrelated = entry(
            "Consejos para organizar archivos",
            "La memoria del teléfono puede guardar muchos documentos.",
            listOf("archivos", "organizacion")
        )
        val matching = entry(
            "Cómo configurar Bluetooth",
            "Activa Bluetooth y vincula el dispositivo desde ajustes.",
            listOf("bluetooth", "emparejar", "dispositivo")
        )

        val result = LocalLearningMatcher.relevant(
            "¿Cómo conecto mi dispositivo por Bluetooth?",
            listOf(unrelated, matching),
            limit = 2
        )

        assertEquals("Cómo configurar Bluetooth", result.first().title)
    }

    @Test fun doesNotReturnUnrelatedTeaching() {
        val knowledge = listOf(
            entry("Receta de arroz", "Lava y cocina el arroz.", listOf("arroz", "cocina")),
            entry("Historia de México", "Resumen histórico.", listOf("historia", "México"))
        )

        assertTrue(LocalLearningMatcher.relevant("cómo reparar una bicicleta", knowledge).isEmpty())
    }

    @Test fun honorsLimitAndEmptyQueries() {
        val knowledge = listOf(
            entry("Bluetooth del teléfono", "Conecta dispositivos.", listOf("bluetooth")),
            entry("Bluetooth de la laptop", "Empareja accesorios.", listOf("bluetooth"))
        )

        assertEquals(1, LocalLearningMatcher.relevant("bluetooth", knowledge, limit = 1).size)
        assertTrue(LocalLearningMatcher.relevant("!!!", knowledge).isEmpty())
        assertTrue(LocalLearningMatcher.relevant("bluetooth", knowledge, limit = 0).isEmpty())
    }
}
