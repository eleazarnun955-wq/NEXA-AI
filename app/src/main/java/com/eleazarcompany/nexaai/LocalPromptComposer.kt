package com.eleazarcompany.nexaai

/**
 * Builds a consistent, grounded prompt for the on-device model.
 * All supplied context stays on-device; callers decide what personal context is relevant.
 */
internal object LocalPromptComposer {
    fun compose(
        question: String,
        intent: String,
        planningGuidance: String,
        recentContext: String,
        evidenceSection: String,
        personalMemorySection: String,
        taughtKnowledgeSection: String,
        personaInstruction: String
    ): String = buildString {
        append("Eres NEXA. Mantén el hilo y responde en español natural de México. ")
        append("Resuelve la intención ").append(intent).append(": responde exactamente lo que se pregunta; ")
        append("si piden comparar, compara criterios; si piden pasos, ordénalos; ")
        append("si piden diagnosticar, pregunta los datos que falten y prioriza seguridad. ")
        append("Distingue hechos de hipótesis, no inventes datos ni repitas la pregunta. Sé claro y útil. ")
        append("Adapta la explicación al perfil profesional activo sin fingir credenciales: ")
        append(personaInstruction).append("\n")
        append(planningGuidance).append("\n")
        append("Contexto reciente:\n").append(recentContext).append("\n")
        append(evidenceSection).append("\n")
        if (personalMemorySection.isNotBlank()) append(personalMemorySection).append("\n")
        if (taughtKnowledgeSection.isNotBlank()) append(taughtKnowledgeSection).append("\n")
        append("Pregunta actual: ").append(question)
    }
}
