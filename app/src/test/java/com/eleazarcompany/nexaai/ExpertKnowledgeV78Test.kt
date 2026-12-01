package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpertKnowledgeV78Test {
    @Test
    fun entriesAreCompleteAndTitlesAreUnique() {
        assertTrue(expertKnowledgeV78.isNotEmpty())
        expertKnowledgeV78.forEach { entry ->
            assertTrue("Blank area: ${entry.title}", entry.area.isNotBlank())
            assertTrue("Blank title", entry.title.isNotBlank())
            assertTrue("Blank body: ${entry.title}", entry.body.length >= 100)
            assertTrue("Missing keywords: ${entry.title}", entry.keywords.isNotEmpty())
            assertTrue("Blank keyword: ${entry.title}", entry.keywords.all { it.isNotBlank() })
        }
        assertEquals(expertKnowledgeV78.size, expertKnowledgeV78.map { it.title }.toSet().size)
    }

    @Test
    fun coversRequestedKnowledgeDomains() {
        val areas = expertKnowledgeV78.map { it.area }.toSet()
        listOf("Ciencia", "Tecnología", "Matemáticas", "Mundo DJ",
            "Sexualidad y salud sexual", "Bienestar", "Finanzas", "Pensamiento crítico"
        ).forEach { assertTrue("Missing knowledge area: $it", it in areas) }
    }

    @Test
    fun sexualHealthEntriesAvoidAbsoluteOrDiagnosticClaims() {
        val sexualEntries = expertKnowledgeV78.filter { it.area == "Sexualidad y salud sexual" }
        assertTrue(sexualEntries.size >= 5)
        assertFalse(sexualEntries.any { it.body.contains("siempre cura", ignoreCase = true) })
        assertTrue(sexualEntries.any { it.body.contains("consulta", ignoreCase = true) })
    }
}
