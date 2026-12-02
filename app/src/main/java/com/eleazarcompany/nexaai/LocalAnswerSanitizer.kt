package com.eleazarcompany.nexaai

/**
 * Prevents implementation/provider diagnostics emitted by a small local model
 * from being shown as if they were an answer to the user.
 */
internal object LocalAnswerSanitizer {
    private val internalFailurePatterns = listOf(
        Regex("""\\binternal\\s+failed\\b""", RegexOption.IGNORE_CASE),
        Regex("""\\bincomplete\\s+\\d+\\b""", RegexOption.IGNORE_CASE),
        Regex("""\\btool\\s+(call\\s+)?failed\\b""", RegexOption.IGNORE_CASE),
        Regex("""\\bexception\\s+in\\s+.*(model|inference|generation)""", RegexOption.IGNORE_CASE)
    )

    fun isInternalFailure(answer: String): Boolean =
        internalFailurePatterns.any { it.containsMatchIn(answer) }

    fun answerOrFallback(answer: String, groundedFallback: String): String {
        val cleaned = answer.trim()
        if (cleaned.isNotBlank() && !isInternalFailure(cleaned)) return cleaned
        return groundedFallback.trim().ifBlank {
            "El cerebro local tuvo un problema al generar la respuesta. Inténtalo de nuevo o consulta la información local disponible."
        }
    }

    fun friendlyFailure(@Suppress("UNUSED_PARAMETER") detail: String): String =
        "El cerebro local tuvo un problema al generar la respuesta. Tu información guardada sigue disponible; inténtalo de nuevo."
}
