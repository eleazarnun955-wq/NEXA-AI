package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalQueryLanguageTest {
    @Test fun removesAccentsAndNormalizesPunctuation() {
        assertEquals("ecualizacion de canciones", LocalQueryLanguage.normalize("ECUALIZACIÓN, de CANCIONES!"))
    }

    @Test fun normalizesCommonSpanishPluralsConservatively() {
        val tokens = LocalQueryLanguage.tokens("luces canciones bocinas claves")
        assertEquals(setOf("luz", "cancion", "bocina", "clave"), tokens)
    }

    @Test fun preservesEnglishWordsEndingInSs() {
        assertTrue("bass" in LocalQueryLanguage.tokens("bass"))
        assertTrue("class" in LocalQueryLanguage.tokens("class"))
    }

    @Test fun preservesNegationForEvidenceChecks() {
        assertEquals(setOf("no", "saturar"), LocalQueryLanguage.tokens("no saturar"))
    }

    @Test fun appliesStopWordsWithoutRemovingMeaningfulTerms() {
        val tokens = LocalQueryLanguage.tokens("cómo mezclar las canciones", setOf("como", "las"))
        assertEquals(setOf("mezclar", "cancion"), tokens)
    }

    @Test fun handlesEmptyAndPunctuationOnlyInput() {
        assertTrue(LocalQueryLanguage.tokens(" ¿¿!!! ").isEmpty())
    }
}
