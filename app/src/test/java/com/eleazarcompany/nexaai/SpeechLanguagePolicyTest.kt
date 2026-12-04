package com.eleazarcompany.nexaai

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpeechLanguagePolicyTest {
    @Test
    fun prefersMexicanSpanishWhenInstalled() {
        val available = setOf(Locale("es", "ES"), Locale("es", "MX"), Locale.US)
        assertEquals(Locale("es", "MX"), SpeechLanguagePolicy.selectSpanish(available))
    }

    @Test
    fun fallsBackToOtherSpanishLocale() {
        val available = setOf(Locale("es", "AR"), Locale.US)
        assertEquals(Locale("es", "AR"), SpeechLanguagePolicy.selectSpanish(available))
    }

    @Test
    fun doesNotChooseNonSpanishLocale() {
        assertNull(SpeechLanguagePolicy.selectSpanish(setOf(Locale.US, Locale("en", "GB"))))
    }

    @Test
    fun returnsNullWhenNoVoiceLocalesAreReported() {
        assertNull(SpeechLanguagePolicy.selectSpanish(emptySet()))
    }
}
