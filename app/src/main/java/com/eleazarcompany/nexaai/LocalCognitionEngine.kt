package com.eleazarcompany.nexaai

/** Evidence-bounded local reasoning and response composition. */
internal object LocalCognitionEngine {
    enum class Intent { DEFINE, EXPLAIN, COMPARE, STEPS, EXAMPLE, SUMMARY, GENERAL }

    fun classify(question: String): Intent {
        val q = LocalQueryLanguage.normalize(question)
        return when {
            listOf("diferencia", "compara", "comparar", "cual es mejor", "en que se parecen").any(q::contains) -> Intent.COMPARE
            listOf("paso a paso", "como se hace", "como puedo", "que pasos", "procedimiento").any(q::contains) -> Intent.STEPS
            listOf("ejemplo", "por ejemplo", "muestrame").any(q::contains) -> Intent.EXAMPLE
            listOf("resumen", "resume", "en pocas palabras", "resumeme").any(q::contains) -> Intent.SUMMARY
            listOf("explica", "explicame", "por que", "porque", "como funciona", "detalla").any(q::contains) -> Intent.EXPLAIN
            listOf("que es", "quien es", "que significa", "define", "definicion").any(q::contains) -> Intent.DEFINE
            else -> Intent.GENERAL
        }
    }

    fun compose(question: String, matches: List<KnowledgeMatch>): String? {
        val primary = matches.firstOrNull() ?: return null
        val intent = classify(question)
        val related = matches.drop(1).take(3).filter {
            LocalConceptGraph.sharedConceptCount(
                primary.entry.title + " " + primary.entry.body + " " + primary.entry.keywords.joinToString(" "),
                it.entry.title + " " + it.entry.body + " " + it.entry.keywords.joinToString(" ")
            ) >= 1
        }.distinctBy { it.entry.title }
        val facts = (listOf(primary) + related).distinctBy { it.entry.title }
        return when (intent) {
            Intent.COMPARE -> if (facts.size < 2) {
                "Encontré información sobre ${primary.entry.title}, pero no una segunda ficha suficientemente relacionada para comparar con fiabilidad. ${primary.entry.body}"
            } else buildString {
                append("Comparación basada en mi biblioteca local:\\n")
                facts.take(2).forEach { append("• ${it.entry.title}: ${it.entry.body}\\n") }
                append("Estas fichas describen características; no bastan por sí solas para decidir cuál es mejor en tu caso.")
            }
            Intent.STEPS -> "Guía local sobre ${primary.entry.title}: ${primary.entry.body}\\n\\nPara convertirla en pasos específicos, dime el equipo o la situación concreta."
            Intent.EXAMPLE -> "${primary.entry.title}: ${primary.entry.body}\\n\\nPuedo aplicar esta idea a un ejemplo concreto si me das los datos del caso; no asumiré información que no tengo."
            Intent.SUMMARY -> "En pocas palabras: ${primary.entry.title}. ${primary.entry.body}"
            Intent.DEFINE -> "${primary.entry.title}: ${primary.entry.body}"
            Intent.EXPLAIN, Intent.GENERAL -> buildString {
                append("${primary.entry.title}: ${primary.entry.body}")
                if (related.isNotEmpty()) {
                    append("\\n\\nConceptos relacionados:")
                    related.forEach { append("\\n• ${it.entry.title}: ${it.entry.body}") }
                }
            }
        }.trim()
    }
}
