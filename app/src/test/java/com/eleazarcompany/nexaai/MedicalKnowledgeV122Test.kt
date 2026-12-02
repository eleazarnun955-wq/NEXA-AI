package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MedicalKnowledgeV122Test {
    @Test fun containsExpectedMedicalLibrarySize() {
        assertEquals(44, medicalKnowledgeV122.size)
    }

    @Test fun titlesAreUniqueAndContentIsUsable() {
        assertEquals(medicalKnowledgeV122.size, medicalKnowledgeV122.map { it.title.lowercase() }.toSet().size)
        medicalKnowledgeV122.forEach {
            assertTrue(it.area.isNotBlank())
            assertTrue(it.title.isNotBlank())
            assertTrue(it.body.length >= 100)
            assertTrue(it.keywords.isNotEmpty())
        }
    }

    @Test fun medicalLibraryIncludesSafetyBoundaries() {
        val text = medicalKnowledgeV122.joinToString(" ") { it.body.lowercase() }
        assertTrue(text.contains("no diagnostica") || text.contains("no debe diagnosticar") || text.contains("no improvises"))
        assertTrue(text.contains("emergencias"))
        assertTrue(text.contains("prescripción") || text.contains("prescripcion"))
        assertFalse(medicalKnowledgeV122.any { it.body.contains("toma X mg") })
    }
}
