package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversationContextEngineTest {
    @Test fun attachesShortYFollowUpToOriginalTopic() {
        val result = ConversationContextEngine.contextualize(
            "¿Y en un automóvil?",
            listOf("Tú: ¿Cómo funciona la refrigeración de un motor?", "NEXA: El sistema disipa el calor del motor.")
        )
        assertTrue(result.contains("Tema original: ¿Cómo funciona la refrigeración de un motor?"))
        assertTrue(result.contains("Pregunta de seguimiento: ¿Y en un automóvil?"))
        assertTrue(result.contains("Respuesta anterior relevante: El sistema disipa el calor"))
    }

    @Test fun followsTheOriginalTopicAcrossSeveralFollowUps() {
        val result = ConversationContextEngine.contextualize(
            "Dame otro ejemplo",
            listOf(
                "Tú: Explícame qué es la presión arterial.",
                "NEXA: Es la fuerza que ejerce la sangre sobre las arterias.",
                "Tú: ¿Y eso por qué importa?",
                "NEXA: Ayuda a evaluar el esfuerzo del sistema cardiovascular."
            )
        )
        assertTrue(result.contains("Tema original: Explícame qué es la presión arterial."))
        assertTrue(result.contains("Pregunta de seguimiento: Dame otro ejemplo"))
    }

    @Test fun leavesIndependentQuestionsUntouched() {
        val question = "¿Cuáles son las capitales de México y Canadá?"
        assertEquals(question, ConversationContextEngine.contextualize(
            question,
            listOf("Tú: ¿Cómo funciona un motor?", "NEXA: Convierte energía.")
        ))
    }

    @Test fun standaloneHowQuestionIsNotMistakenForFollowUp() {
        val question = "¿Cómo se hace el mantenimiento preventivo?"
        assertEquals(question, ConversationContextEngine.contextualize(
            question,
            listOf("Tú: ¿Qué es la refrigeración del motor?", "NEXA: Es el sistema que disipa calor.")
        ))
    }

    @Test fun standaloneWhyQuestionIsNotMistakenForFollowUp() {
        val question = "¿Por qué llueve en verano?"
        assertEquals(question, ConversationContextEngine.contextualize(
            question,
            listOf("Tú: ¿Qué es la refrigeración del motor?", "NEXA: Es el sistema que disipa calor.")
        ))
    }

    @Test fun explicitWhyFollowUpKeepsTheCurrentTopic() {
        val result = ConversationContextEngine.contextualize(
            "¿Y eso por qué importa?",
            listOf("Tú: Explícame qué es la presión arterial.", "NEXA: Es la fuerza de la sangre sobre las arterias.")
        )
        assertTrue(result.contains("Tema original: Explícame qué es la presión arterial."))
    }

    @Test fun doesNotInventTopicWhenThereIsNoPreviousQuestion() {
        val question = "¿Y cuánto cuesta?"
        assertEquals(question, ConversationContextEngine.contextualize(question, emptyList()))
    }
}
