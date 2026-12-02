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
        assertEquals("abre whatsapp", match?.command)
    }

    @Test fun acceptsPersonalizedNicknameAtEndAfterHey() {
        val match = WakePhraseMatcher.match("Hey Yiya", listOf("Yiya"))
        assertEquals("yiya", match?.name)
        assertEquals("", match?.command)
    }

    @Test fun acceptsPersonalizedNicknameAfterEhy() {
        val match = WakePhraseMatcher.match("Ehy Yiya, abre cámara", listOf("Yiya"))
        assertEquals("abre camara", match?.command)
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

    @Test fun rejectsNameMentionedInsideUnrelatedSentence() {
        assertNull(WakePhraseMatcher.match("mañana voy con Yiya", listOf("Yiya")))
    }

    @Test fun nameAloneActivatesWithoutACommand() {
        val match = WakePhraseMatcher.match("NEXA", listOf("NEXA"))
        assertEquals("", match?.command)
    }
}
