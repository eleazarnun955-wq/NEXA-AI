package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpertKnowledgeV81Test {
    @Test fun entriesAreCompleteAndUnique() {
        assertTrue(expertKnowledgeV81.size >= 25)
        expertKnowledgeV81.forEach { entry ->
            assertTrue("Blank area: ${entry.title}", entry.area.isNotBlank())
            assertTrue("Blank title", entry.title.isNotBlank())
            assertTrue("Body too short: ${entry.title}", entry.body.length >= 100)
            assertTrue("Missing keywords: ${entry.title}", entry.keywords.size >= 3)
            assertFalse("Blank keyword: ${entry.title}", entry.keywords.any { it.isBlank() })
        }
        assertEquals(expertKnowledgeV81.size, expertKnowledgeV81.map { it.title }.toSet().size)
    }

    @Test fun coversReasoningLearningTechnologyAndDailyLife() {
        val areas = expertKnowledgeV81.map { it.area }.toSet()
        listOf("Pensamiento crítico", "Aprendizaje", "Ciencia y tecnología",
            "Computación", "Seguridad digital", "Redes", "Mundo DJ",
            "Finanzas personales", "Vida cotidiana", "Salud y bienestar",
            "Educación e idiomas", "Creatividad"
        ).forEach { assertTrue("Missing area: $it", it in areas) }
    }

    @Test fun safetyTopicsAvoidAbsoluteGuarantees() {
        val sensitive = expertKnowledgeV81.filter {
            it.area == "Salud y bienestar" || it.area == "Seguridad digital"
        }
        assertTrue(sensitive.size >= 3)
        assertFalse(sensitive.any { it.body.contains("garantizado", ignoreCase = true) })
    }
}
