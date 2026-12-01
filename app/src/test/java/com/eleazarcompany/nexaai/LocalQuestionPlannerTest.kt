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

    @Test fun splitsFollowUpQuestionsAboutRisksAndRequirements() {
        val risks = LocalQuestionPlanner.create("Explícame cómo funciona el alternador y qué riesgos tiene")
        assertTrue(risks.isMultiPart)
        assertEquals(2, risks.subQuestions.size)

        val requirements = LocalQuestionPlanner.create("Qué es una red doméstica y cuáles son sus requisitos y dónde se configura")
        assertTrue(requirements.isMultiPart)
        assertTrue(requirements.subQuestions.size >= 2)
    }

    @Test fun splitsRequestsJoinedWithYTambienAndPorOtraParte() {
        val plan = LocalQuestionPlanner.create(
            "Qué es el Wi-Fi, cómo funciona y también cómo puedo protegerlo y por otra parte cómo mejorar la señal"
        )
        assertTrue(plan.isMultiPart)
        assertTrue(plan.subQuestions.size >= 3)
        assertTrue(plan.subQuestions.any { it.contains("protegerlo") })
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
