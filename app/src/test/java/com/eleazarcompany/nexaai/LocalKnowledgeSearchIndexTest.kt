package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalKnowledgeSearchIndexTest {
    private val corpus = listOf(
        Knowledge("Mundo DJ", "Qué son los BPM", "BPM significa beats por minuto y mide el tempo de una canción.", listOf("bpm", "beats", "tempo")),
        Knowledge("Mundo DJ", "Beatmatching", "Consiste en sincronizar el tempo y los golpes de dos canciones.", listOf("mezclar", "sincronizar", "tempo")),
        Knowledge("Ciencia", "Fotosíntesis", "Las plantas convierten energía luminosa en energía química.", listOf("plantas", "luz"))
    )

    @Test fun findsExactConceptWithCachedIndex() {
        val first = LocalKnowledgeSearchIndex.search("¿Qué son los BPM?", corpus)
        val second = LocalKnowledgeSearchIndex.search("¿Qué son los BPM?", corpus)
        assertFalse(first.isEmpty())
        assertEquals("Qué son los BPM", first.first().entry.title)
        assertEquals(first.map { it.entry.title }, second.map { it.entry.title })
    }

    @Test fun expandsEverydaySynonyms() {
        val matches = LocalKnowledgeSearchIndex.search("tempo de una canción", corpus)
        assertTrue(matches.any { it.entry.title == "Qué son los BPM" })
    }

    @Test fun rejectsUnrelatedQueriesInsteadOfGuessing() {
        val matches = LocalKnowledgeSearchIndex.search("¿Cómo se construye una galaxia?", corpus)
        assertTrue(matches.isEmpty())
    }

    @Test fun rebuildsIndexWhenLearnedKnowledgeChanges() {
        val expanded = corpus + Knowledge(
            "Ciencia", "Órbita planetaria",
            "Una órbita describe el recorrido de un cuerpo alrededor de otro.",
            listOf("planeta", "astronomía", "órbita")
        )
        val matches = LocalKnowledgeSearchIndex.search("órbita planetaria", expanded)
        assertTrue(matches.any { it.entry.title == "Órbita planetaria" })
    }
}
