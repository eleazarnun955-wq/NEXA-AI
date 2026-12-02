package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MedicalKnowledgeV123Test {
    @Test fun containsExactlyFiftyFiveNewCards() {
        assertEquals(55, medicalKnowledgeV123.size)
    }

    @Test fun titlesDoNotDuplicateV122AndContentIsComplete() {
        val priorTitles = medicalKnowledgeV122.map { it.title.lowercase() }.toSet()
        assertEquals(medicalKnowledgeV123.size, medicalKnowledgeV123.map { it.title.lowercase() }.toSet().size)
        medicalKnowledgeV123.forEach {
            assertTrue(it.title.lowercase() !in priorTitles)
            assertTrue(it.area.isNotBlank())
            assertTrue(it.body.length >= 100)
            assertTrue(it.keywords.isNotEmpty())
        }
    }
}
