package com.eleazarcompany.nexaai

/**
 * Evidence-bounded local reasoning and response composition.
 * It organizes retrieved knowledge into useful answer shapes; it never fabricates
 * missing facts or pretends to be a general-purpose generative language model.
 */
internal object LocalCognitionEngine {
    enum class Intent {
        DEFINE, EXPLAIN, COMPARE, STEPS, EXAMPLE, SUMMARY,
        ADVANTAGES, DISADVANTAGES, CHECKLIST, GENERAL
    }

    fun classify(question: String): Intent {
        val q = LocalQueryLanguage.normalize(question)
        return when {
            listOf("diferencia", "compara", "comparar", "cual es mejor", "en que se parecen").any(q::contains) -> Intent.COMPARE
            listOf("ventajas", "beneficios", "puntos a favor", "lo bueno").any(q::contains) -> Intent.ADVANTAGES
            listOf("desventajas", "riesgos", "inconvenientes", "puntos en contra", "lo malo").any(q::contains) -> Intent.DISADVANTAGES
            q.startsWith("haz una lista") || q.startsWith("dame una lista") || q.contains("lista") || q.contains("que necesito") || q.contains("que debo revisar") || q.contains("verificar") -> Intent.CHECKLIST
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
        val related = matches.drop(1).take(5).filter {
            LocalConceptGraph.sharedConceptCount(
                primary.entry.title + " " + primary.entry.body + " " + primary.entry.keywords.joinToString(" "),
                it.entry.title + " " + it.entry.body + " " + it.entry.keywords.joinToString(" ")
            ) >= 1
        }.distinctBy { it.entry.title }
        val facts = (listOf(primary) + related).distinctBy { it.entry.title }
        val evidence = facts.joinToString("\n") { "• ${it.entry.title}: ${it.entry.body}" }
        return when (intent) {
            Intent.COMPARE -> if (facts.size < 2) {
                "Encontré información sobre ${primary.entry.title}, pero no una segunda ficha suficientemente relacionada para comparar con fiabilidad. ${primary.entry.body}"
            } else "Comparación basada en mi biblioteca local:\n$evidence\n\nEstas fichas describen características; no bastan por sí solas para decidir cuál es mejor en tu caso."
            Intent.STEPS -> "Guía local sobre ${primary.entry.title}:\n${primary.entry.body}\n\nNo tengo datos suficientes para convertirlo en un procedimiento específico y seguro. Dime el equipo, objetivo o situación concreta para precisar los pasos."
            Intent.EXAMPLE -> "${primary.entry.title}: ${primary.entry.body}\n\nPuedo revisar un ejemplo concreto si me das los datos del caso; no inventaré resultados ni condiciones."
            Intent.SUMMARY -> "En pocas palabras: ${primary.entry.title}. ${primary.entry.body}"
            Intent.DEFINE -> "${primary.entry.title}: ${primary.entry.body}"
            Intent.ADVANTAGES -> "Sobre ${primary.entry.title}, mi biblioteca contiene esta información:\n$evidence\n\nNo atribuiré ventajas que estas fuentes locales no describan explícitamente."
            Intent.DISADVANTAGES -> "Sobre ${primary.entry.title}, mi biblioteca contiene esta información:\n$evidence\n\nNo atribuiré riesgos o desventajas que estas fuentes locales no describan explícitamente."
            Intent.CHECKLIST -> "Puntos que puedo respaldar sobre ${primary.entry.title}:\n$evidence\n\nEsta no es una lista exhaustiva; puedo ampliarla con información concreta del caso."
            Intent.EXPLAIN -> buildString {
                append("${primary.entry.title}: ${primary.entry.body}")
                if (related.isNotEmpty()) {
                    append("\n\nTambién relacionado:")
                    related.forEach { append("\n• ${it.entry.title}: ${it.entry.body}") }
                }
            }
            // A normal question gets one direct answer, not an unsolicited mini-article.
            Intent.GENERAL -> "${primary.entry.title}: ${primary.entry.body}"
        }.trim()
    }
}
