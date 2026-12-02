package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpertKnowledgeV121Test {
    @Test
    fun containsExactlyFiftyNewEntries() {
        assertEquals(50, expertKnowledgeV121.size)
    }

    @Test
    fun titlesAreUniqueAndAllFieldsAreUsable() {
        assertEquals(50, expertKnowledgeV121.map { it.title.trim().lowercase() }.distinct().size)
        expertKnowledgeV121.forEach { item ->
            assertTrue(item.area.isNotBlank())
            assertTrue(item.title.isNotBlank())
            assertTrue(item.body.length >= 100)
            assertTrue(item.keywords.isNotEmpty())
            assertTrue(item.keywords.all { it.isNotBlank() })
        }
    }
}
