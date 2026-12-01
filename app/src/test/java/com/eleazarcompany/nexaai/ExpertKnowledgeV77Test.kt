package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpertKnowledgeV77Test {
    @Test fun everyEntryHasUsableContent() {
        assertTrue(expertKnowledgeV77.isNotEmpty())
        expertKnowledgeV77.forEach { entry ->
            assertTrue("Blank area in ${entry.title}", entry.area.isNotBlank())
            assertTrue("Blank title", entry.title.isNotBlank())
            assertTrue("Blank body in ${entry.title}", entry.body.length >= 80)
            assertTrue("Missing keywords in ${entry.title}", entry.keywords.isNotEmpty())
            assertTrue("Blank keyword in ${entry.title}", entry.keywords.none { it.isBlank() })
        }
    }

    @Test fun titlesAreUniqueWithinTheNewLibrary() {
        val titles = expertKnowledgeV77.map { it.title }
        assertEquals(titles.size, titles.toSet().size)
    }

    @Test fun coversTheIntendedKnowledgeAreas() {
        val areas = expertKnowledgeV77.map { it.area }.toSet()
        listOf("Ciencia", "Tecnología", "Matemáticas", "Historia", "Geografía",
            "Mundo DJ", "Sexualidad y salud sexual", "Aprendizaje").forEach {
            assertFalse("Missing knowledge area: $it", it !in areas)
        }
    }
}
