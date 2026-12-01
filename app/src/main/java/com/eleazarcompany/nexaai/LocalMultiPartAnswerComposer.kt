package com.eleazarcompany.nexaai

/**
 * Deterministic fallback composer for compound questions.
 * Each requested clause is answered from its own retrieved evidence instead of
 * allowing the first matching fact to stand in for the whole request.
 */
internal object LocalMultiPartAnswerComposer {
    fun compose(plan: LocalQuestionPlan, matchesByPart: List<List<KnowledgeMatch>>): String? {
        if (!plan.isMultiPart) return null
        val sections = plan.subQuestions.mapIndexed { index, part ->
            val evidence = matchesByPart.getOrNull(index).orEmpty()
            val answer = LocalCognitionEngine.compose(part, evidence)
                ?: "No encontré evidencia local suficiente para esta parte. Prefiero pedirte más contexto antes que inventar una respuesta."
            "${index + 1}. ${part.trim()}\n$answer"
        }
        return "Voy por partes para no dejar ninguna pregunta sin atender:\n\n" +
            sections.joinToString("\n\n")
    }
}
