package com.eleazarcompany.nexaai

/**
 * Deterministic planner for compound Spanish requests. It does not answer questions:
 * it makes each requested part explicit so retrieval and the local model can cover them.
 */
internal data class LocalQuestionPlan(
    val intent: LocalCognitionEngine.Intent,
    val subQuestions: List<String>,
    val requestedFormat: String?
) {
    val isMultiPart: Boolean get() = subQuestions.size > 1

    fun toPromptSection(): String {
        val formatInstruction = when (requestedFormat) {
            "lista" -> "El usuario pidió una lista: organiza los puntos con viñetas."
            "tabla" -> "El usuario pidió una comparación o tabla: usa columnas claras si los datos lo permiten."
            "pasos" -> "El usuario pidió un procedimiento: numera los pasos en orden y señala precauciones."
            "breve" -> "El usuario pidió brevedad: prioriza la respuesta directa y elimina relleno."
            "pros_contras" -> "El usuario pidió ventajas y desventajas: presenta ambos lados por separado y con equilibrio."
            "ejemplos" -> "El usuario pidió ejemplos: incluye ejemplos concretos y aclara cuándo aplican."
            "resumen" -> "El usuario pidió un resumen: destaca las ideas principales sin inventar detalles."
            else -> "Ajusta la estructura al tipo de pregunta; no agregues secciones innecesarias."
        }
        val parts = if (isMultiPart) {
            "La solicitud contiene varias partes. Responde todas, sin omitir ninguna, y conserva el tema común:\n" +
                subQuestions.mapIndexed { index, part -> "${index + 1}. ${part.trim()}" }.joinToString("\n")
        } else {
            "La solicitud contiene una pregunta principal; contéstala directamente."
        }
        return "Plan de respuesta: $parts $formatInstruction"
    }
}

internal object LocalQuestionPlanner {
    private val compoundSeparators = Regex(
        "\\s+(?=(?:y\\s+(?:adem[aá]s|para qu[eé]|por qu[eé]|c[oó]mo|cu[aá]ndo|cu[aá]les|qu[eé]|qui[eé]n|d[oó]nde|cu[aá]nto|cu[aá]ntos|cu[aá]ntas)|adem[aá]s|tambi[eé]n|por otro lado))",
        RegexOption.IGNORE_CASE
    )

    fun create(question: String): LocalQuestionPlan {
        val normalized = LocalQueryLanguage.normalize(question)
        val parts = compoundSeparators.split(question.trim())
            .map { it.trim().trim(',', ';', ' ') }
            .filter { part -> LocalQueryLanguage.tokens(part).size >= 2 }
            .distinct()
        val subQuestions = if (parts.size > 1) parts.take(4) else listOf(question.trim())
        val format = when {
            normalized.contains("en una tabla") || normalized.contains("formato de tabla") -> "tabla"
            normalized.contains("lista") || normalized.contains("puntos") -> "lista"
            normalized.contains("paso a paso") || normalized.contains("por pasos") -> "pasos"
            normalized.contains("pros y contras") || normalized.contains("ventajas y desventajas") || normalized.contains("ventajas e inconvenientes") -> "pros_contras"
            normalized.contains("ejemplo") || normalized.contains("con ejemplos") -> "ejemplos"
            normalized.contains("resumen") || normalized.contains("resumido") || normalized.contains("en pocas palabras") -> "resumen"
            else -> null
        }
        return LocalQuestionPlan(
            intent = LocalCognitionEngine.classify(question),
            subQuestions = subQuestions.ifEmpty { listOf(question.trim()) },
            requestedFormat = format
        )
    }
}
