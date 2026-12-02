package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MedicalKnowledgeV124Test {
    @Test fun addsFifteenUniqueEducationalMedicalCards() {
        assertEquals(15, medicalKnowledgeV124.size)
        assertEquals(15, medicalKnowledgeV124.map { it.title }.distinct().size)
        assertTrue(medicalKnowledgeV124.all { it.body.length > 80 && it.keywords.isNotEmpty() })
    }

    @Test fun includesEmergencyAndMedicationSafetyTopics() {
        assertTrue(medicalKnowledgeV124.any { it.title.contains("Accidente cerebrovascular") })
        assertTrue(medicalKnowledgeV124.any { it.title.contains("RCP") })
        assertTrue(medicalKnowledgeV124.any { it.title.contains("Uso seguro de medicamentos") })
    }
}
