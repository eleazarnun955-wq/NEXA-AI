package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MedicalKnowledgeV126Test {
    @Test fun addsTenDistinctEducationalCards() {
        assertEquals(10, medicalKnowledgeV126.size)
        assertEquals(10, medicalKnowledgeV126.map { it.title }.distinct().size)
        assertTrue(medicalKnowledgeV126.all { it.body.length > 100 && it.keywords.isNotEmpty() })
    }
    @Test fun includesMedicationEmergencyAndPreventionTopics() {
        assertTrue(medicalKnowledgeV126.any { it.title.contains("Antibióticos") })
        assertTrue(medicalKnowledgeV126.any { it.title.contains("embarazo") })
        assertTrue(medicalKnowledgeV126.any { it.title.contains("Intoxicación") })
        assertTrue(medicalKnowledgeV126.any { it.title.contains("RCP") })
    }
}
