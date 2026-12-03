package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MedicalKnowledgeV128Test {
    @Test fun addsTenDistinctEducationalCards() {
        assertEquals(10, medicalKnowledgeV128.size)
        assertEquals(10, medicalKnowledgeV128.map { it.title }.distinct().size)
        assertTrue(medicalKnowledgeV128.all { it.body.length > 100 && it.keywords.isNotEmpty() })
    }

    @Test fun coversChronicCarePediatricsAndFirstAid() {
        assertTrue(medicalKnowledgeV128.any { it.title.contains("Colesterol") })
        assertTrue(medicalKnowledgeV128.any { it.title.contains("Diabetes") })
        assertTrue(medicalKnowledgeV128.any { it.title.contains("Fiebre") })
        assertTrue(medicalKnowledgeV128.any { it.title.contains("Convulsiones") })
        assertTrue(medicalKnowledgeV128.any { it.title.contains("Hemorragia") })
    }
}
