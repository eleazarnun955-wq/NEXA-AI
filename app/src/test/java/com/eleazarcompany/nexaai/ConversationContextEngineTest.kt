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

    @Test fun independentQuestionStartingWithLaIsNotMistakenForFollowUp() {
        val question = "La fotosíntesis convierte la luz en energía química, ¿cómo funciona?"
        assertEquals(question, ConversationContextEngine.contextualize(
            question,
            listOf("Tú: ¿Qué es la refrigeración del motor?", "NEXA: Es el sistema que disipa calor.")
        ))
    }

    @Test fun independentQuestionStartingWithLoIsNotMistakenForFollowUp() {
        val question = "Lo que necesito saber es cómo funciona una batería."
        assertEquals(question, ConversationContextEngine.contextualize(
            question,
            listOf("Tú: ¿Qué es la refrigeración del motor?", "NEXA: Es el sistema que disipa calor.")
        ))
    }

    @Test fun explicitReferenceToTheOtherOptionKeepsTheCurrentTopic() {
        val result = ConversationContextEngine.contextualize(
            "La otra opción, ¿cuál sería?",
            listOf("Tú: Compara dos tipos de batería.", "NEXA: Una opción es la batería AGM.")
        )
        assertTrue(result.contains("Tema original: Compara dos tipos de batería."))
    }

    @Test fun explicitWhyFollowUpKeepsTheCurrentTopic() {
        val result = ConversationContextEngine.contextualize(
            "¿Y eso por qué importa?",
            listOf("Tú: Explícame qué es la presión arterial.", "NEXA: Es la fuerza de la sangre sobre las arterias.")
        )
        assertTrue(result.contains("Tema original: Explícame qué es la presión arterial."))
    }

    @Test fun ignoresTopicsOutsideTheRecentConversationWindow() {
        val oldConversation = listOf(
            "Tú: Explícame cómo funciona un motor.",
            "NEXA: Convierte energía en movimiento.",
            "NEXA: Resumen de la conversación anterior.",
            "NEXA: Puedo ayudarte con otra consulta.",
            "NEXA: No hay una pregunta nueva del usuario.",
            "NEXA: Mantengo el contexto reciente limitado.",
            "NEXA: Este mensaje no introduce un tema.",
            "NEXA: Continúo disponible para ayudarte.",
            "NEXA: El historial reciente ya no contiene la pregunta original.",
            "NEXA: Listo para una nueva consulta.",
            "Tú: ¿Y cuánto cuesta?"
        )
        assertEquals("¿Y cuánto cuesta?", ConversationContextEngine.contextualize("¿Y cuánto cuesta?", oldConversation))
    }

    @Test fun doesNotInventTopicWhenThereIsNoPreviousQuestion() {
        val question = "¿Y cuánto cuesta?"
        assertEquals(question, ConversationContextEngine.contextualize(question, emptyList()))
    }
}
