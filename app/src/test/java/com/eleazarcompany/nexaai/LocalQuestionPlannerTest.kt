package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalQuestionPlannerTest {
    @Test fun splitsDefinitionAndPurposeIntoSeparateTasks() {
        val plan = LocalQuestionPlanner.create("¿Qué es el alternador y para qué sirve?")
        assertTrue(plan.isMultiPart)
        assertEquals(2, plan.subQuestions.size)
        assertTrue(plan.toPromptSection().contains("Responde todas"))
    }

    @Test fun splitsSeveralRequestedExplanations() {
        val plan = LocalQuestionPlanner.create("Explícame qué es el ABS y cómo funciona y cuándo se activa")
        assertTrue(plan.isMultiPart)
        assertTrue(plan.subQuestions.size >= 2)
    }

    @Test fun doesNotSplitAnOrdinarySingleQuestion() {
        val plan = LocalQuestionPlanner.create("¿Cómo funciona el sistema de refrigeración de un motor?")
        assertFalse(plan.isMultiPart)
        assertEquals(1, plan.subQuestions.size)
    }

    @Test fun recognizesRequestedOutputFormat() {
        assertEquals("lista", LocalQuestionPlanner.create("Haz una lista de los componentes").requestedFormat)
        assertEquals("pasos", LocalQuestionPlanner.create("Explícame paso a paso cómo revisar").requestedFormat)
        assertEquals("breve", LocalQuestionPlanner.create("Dame un resumen breve").requestedFormat)
    }

    @Test fun preservesComparisonIntent() {
        val plan = LocalQuestionPlanner.create("Compara ABS y frenos convencionales en una tabla")
        assertEquals(LocalCognitionEngine.Intent.COMPARE, plan.intent)
        assertEquals("tabla", plan.requestedFormat)
    }
}
