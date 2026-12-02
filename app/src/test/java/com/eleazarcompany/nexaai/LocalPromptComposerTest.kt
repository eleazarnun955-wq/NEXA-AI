package com.eleazarcompany.nexaai

import org.junit.Assert.assertTrue
import org.junit.Test

class LocalPromptComposerTest {
    @Test fun includesProfessionalContextAndGrounding() {
        val prompt = LocalPromptComposer.compose(
            question = "¿Cómo reviso el motor?",
            intent = "TROUBLESHOOT",
            planningGuidance = "Divide en pasos",
            recentContext = "Usuario: el auto no arranca",
            evidenceSection = "Evidencia local",
            personalMemorySection = "",
            taughtKnowledgeSection = "Dato aprendido",
            personaInstruction = "Prioriza seguridad mecánica"
        )
        assertTrue(prompt.contains("español natural de México"))
        assertTrue(prompt.contains("Prioriza seguridad mecánica"))
        assertTrue(prompt.contains("Evidencia local"))
        assertTrue(prompt.contains("Dato aprendido"))
        assertTrue(prompt.contains("¿Cómo reviso el motor?"))
    }
}
