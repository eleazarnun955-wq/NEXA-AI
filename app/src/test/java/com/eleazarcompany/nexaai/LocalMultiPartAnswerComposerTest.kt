package com.eleazarcompany.nexaai

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalMultiPartAnswerComposerTest {
    private fun match(title: String, body: String) =
        KnowledgeMatch(Knowledge("Test", title, body, listOf("alternador")), 12.0, 1.0)

    @Test fun answersEveryRequestedPartWithItsOwnEvidence() {
        val plan = LocalQuestionPlanner.create("¿Qué es el alternador y para qué sirve?")
        val result = LocalMultiPartAnswerComposer.compose(
            plan,
            listOf(
                listOf(match("Alternador", "Es un generador eléctrico accionado por el motor.")),
                listOf(match("Función del alternador", "Suministra energía eléctrica y recarga la batería durante la marcha."))
            )
        )
        assertTrue(result!!.contains("1. ¿Qué es el alternador"))
        assertTrue(result.contains("2. para qué sirve"))
        assertTrue(result.contains("generador eléctrico"))
        assertTrue(result.contains("recarga la batería"))
    }

    @Test fun marksAnUnsupportedPartInsteadOfInventingIt() {
        val plan = LocalQuestionPlanner.create("¿Qué es el alternador y cuáles son sus requisitos?")
        val result = LocalMultiPartAnswerComposer.compose(
            plan,
            listOf(listOf(match("Alternador", "Es un generador eléctrico.")), emptyList())
        )
        assertTrue(result!!.contains("No encontré evidencia local suficiente"))
        assertTrue(result.contains("1."))
        assertTrue(result.contains("2."))
    }

    @Test fun doesNotReplaceSingleQuestionComposer() {
        val plan = LocalQuestionPlanner.create("¿Qué es el alternador?")
        assertFalse(plan.isMultiPart)
        assertNull(LocalMultiPartAnswerComposer.compose(plan, listOf(listOf(match("Alternador", "Generador eléctrico.")))))
    }
}
