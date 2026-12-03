package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WakePhraseMatcherTest {
    @Test fun acceptsConfiguredNameWithAccentAndPrefix() {
        val match = WakePhraseMatcher.match("Oye NÉXA, ¿qué hora es?", listOf("NEXA"))
        assertEquals("nexa", match?.name)
        assertEquals("que hora es", match?.command)
    }

    @Test fun acceptsHeyPrefixAndKeepsTheCommand() {
        val match = WakePhraseMatcher.match("Hey NEXA abre WhatsApp", listOf("NEXA"))
        assertEquals("nexa", match?.name)
        assertEquals("abre whatsapp", match?.command)
    }

    @Test fun acceptsHeyYiyaAndMexicanSpanishRecognitionVariants() {
        for (phrase in listOf("Hey Yiya", "Ey Yiya", "Eyy Yiya", "Eii Yiya", "Ehy Yiya", "Oye Yiya")) {
            val match = WakePhraseMatcher.match(phrase, listOf("Yiya"))
            assertEquals("yiya", match?.name)
            assertEquals("", match?.command)
        }
    }

    @Test fun acceptsMoreSpeechRecognitionVariantsForConfiguredNickname() {
        for (phrase in listOf("Hey ya Yiya", "Eiii Yiya", "Oye, ehy, Yiya", "Buenas Yiya", "Oye ya Yiya", "Ey ya Yiya")) {
            assertEquals("yiya", WakePhraseMatcher.match(phrase, listOf("Yiya"))?.name)
        }
    }

    @Test fun stripsMultipleRecognitionFillersBeforeCustomName() {
        val match = WakePhraseMatcher.match("Oye, hey, Yiya, abre la cámara", listOf("Yiya"))
        assertEquals("yiya", match?.name)
        assertEquals("abre la camara", match?.command)
    }

    @Test fun acceptsWakeNameAtEndOfPhrase() {
        val match = WakePhraseMatcher.match("por favor Hey Yiya", listOf("Yiya"))
        assertEquals("yiya", match?.name)
    }

    @Test fun acceptsMultiWordNicknameAtWordBoundaries() {
        val match = WakePhraseMatcher.match("Hola Asistente Azul, dime la fecha", listOf("Asistente Azul"))
        assertEquals("asistente azul", match?.name)
        assertEquals("dime la fecha", match?.command)
    }

    @Test fun prefersLongestConfiguredName() {
        val match = WakePhraseMatcher.match("Nexa Pro, abre cámara", listOf("Nexa", "Nexa Pro"))
        assertEquals("nexa pro", match?.name)
    }

    @Test fun rejectsPartialWordAndUnconfiguredName() {
        assertNull(WakePhraseMatcher.match("conexa abre WhatsApp", listOf("NEXA")))
        assertNull(WakePhraseMatcher.match("oye asistente", listOf("NEXA")))
    }

    @Test fun nameAloneActivatesWithoutACommand() {
        val match = WakePhraseMatcher.match("NEXA", listOf("NEXA"))
        assertEquals("", match?.command)
    }
}
