package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalAnswerSanitizerTest {
    @Test fun detectsInternalModelDiagnostics() {
        assertTrue(LocalAnswerSanitizer.isInternalFailure("internal failed incomplete 4"))
        assertTrue(LocalAnswerSanitizer.isInternalFailure("Tool call failed"))
    }

    @Test fun preservesNormalSpanishAnswers() {
        val answer = "La fotosíntesis convierte energía luminosa en energía química."
        assertFalse(LocalAnswerSanitizer.isInternalFailure(answer))
        assertEquals(answer, LocalAnswerSanitizer.answerOrFallback(answer, "respaldo"))
    }

    @Test fun replacesInternalDiagnosticWithGroundedKnowledge() {
        assertEquals(
            "La fotosíntesis usa luz para producir azúcares.",
            LocalAnswerSanitizer.answerOrFallback(
                "internal failed incomplete 4",
                "La fotosíntesis usa luz para producir azúcares."
            )
        )
    }
}
