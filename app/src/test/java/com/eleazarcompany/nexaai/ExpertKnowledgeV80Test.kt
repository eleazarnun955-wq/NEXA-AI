package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpertKnowledgeV80Test {
    @Test fun entriesAreCompleteAndUnique() {
        assertTrue(expertKnowledgeV80.size >= 25)
        expertKnowledgeV80.forEach { entry ->
            assertTrue("Blank area: ${entry.title}", entry.area.isNotBlank())
            assertTrue("Blank title", entry.title.isNotBlank())
            assertTrue("Body too short: ${entry.title}", entry.body.length >= 100)
            assertTrue("Missing keywords: ${entry.title}", entry.keywords.size >= 3)
            assertFalse("Blank keyword: ${entry.title}", entry.keywords.any { it.isBlank() })
        }
        assertEquals(expertKnowledgeV80.size, expertKnowledgeV80.map { it.title }.toSet().size)
    }

    @Test fun coversRequestedDomains() {
        val areas = expertKnowledgeV80.map { it.area }.toSet()
        listOf("Ciencia y tecnología", "Matemáticas", "Mundo DJ",
            "Sexualidad y salud sexual", "Salud y bienestar", "Vida cotidiana",
            "Finanzas personales", "Pensamiento crítico", "Educación e idiomas"
        ).forEach { assertTrue("Missing area: $it", it in areas) }
    }

    @Test fun healthEntriesUseCautiousLanguage() {
        val health = expertKnowledgeV80.filter {
            it.area == "Sexualidad y salud sexual" || it.area == "Salud y bienestar"
        }
        assertTrue(health.size >= 5)
        assertTrue(health.any { it.body.contains("consulta", ignoreCase = true) ||
            it.body.contains("atención", ignoreCase = true) })
        assertFalse(health.any { it.body.contains("garantizado", ignoreCase = true) })
    }
}
