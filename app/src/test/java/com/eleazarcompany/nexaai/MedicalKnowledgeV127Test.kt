package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MedicalKnowledgeV127Test {
    @Test fun addsTenDistinctEducationalCards() {
        assertEquals(10, medicalKnowledgeV127.size)
        assertEquals(10, medicalKnowledgeV127.map { it.title }.distinct().size)
        assertTrue(medicalKnowledgeV127.all { it.body.length > 100 && it.keywords.isNotEmpty() })
    }
    @Test fun coversRespiratoryNeurologyFirstAidAndInfection() {
        assertTrue(medicalKnowledgeV127.any { it.title.contains("EPOC") })
        assertTrue(medicalKnowledgeV127.any { it.title.contains("Migraña") })
        assertTrue(medicalKnowledgeV127.any { it.title.contains("Quemaduras") })
        assertTrue(medicalKnowledgeV127.any { it.title.contains("Sepsis") })
    }
}
