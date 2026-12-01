package com.eleazarcompany.nexaai

/**
 * Evidence-bounded local reasoning and response composition.
 * It organizes retrieved knowledge into useful answer shapes; it never fabricates
 * missing facts or pretends to be a general-purpose generative language model.
 */
internal object LocalCognitionEngine {
    enum class Intent {
        DEFINE, PURPOSE, EXPLAIN, CAUSE_EFFECT, COMPARE, CHOOSE, STEPS,
        TROUBLESHOOT, EXAMPLE, SUMMARY, ADVANTAGES, DISADVANTAGES,
        CHECKLIST, REQUIREMENTS, CONFIGURATION, COMPATIBILITY, MAINTENANCE, COST, LOCATION, GENERAL
    }

    fun classify(question: String): Intent {
        val q = LocalQueryLanguage.normalize(question)
        return when {
            listOf("diferencia", "compara", "comparar", "en que se parecen").any(q::contains) -> Intent.COMPARE
            listOf("cual conviene", "cual me conviene", "cual me recomiendas", "cual elegir", "cual es mejor").any(q::contains) -> Intent.CHOOSE
            listOf("no funciona", "no prende", "no arranca", "dejo de funcionar", "falla", "fallo", "averia", "se descompuso", "marca error", "tiene un problema").any(q::contains) -> Intent.TROUBLESHOOT
            listOf("desventajas", "riesgos", "inconvenientes", "puntos en contra", "lo malo").any(q::contains) -> Intent.DISADVANTAGES
            listOf("ventajas", "beneficios", "puntos a favor", "lo bueno").any(q::contains) -> Intent.ADVANTAGES
            listOf("requisitos", "que necesito para", "que se necesita para", "que hace falta para").any(q::contains) -> Intent.REQUIREMENTS
            listOf("donde se configura", "como configuro", "donde encuentro la configuracion", "ajustes de").any(q::contains) -> Intent.CONFIGURATION
            listOf("es compatible", "compatibilidad", "funciona con", "se puede conectar con").any(q::contains) -> Intent.COMPATIBILITY
            listOf("mantenimiento", "cada cuanto se revisa", "como darle mantenimiento").any(q::contains) -> Intent.MAINTENANCE
            listOf("cuanto cuesta", "precio", "costo", "presupuesto").any(q::contains) -> Intent.COST
            listOf("donde esta", "donde se encuentra", "en que lugar").any(q::contains) -> Intent.LOCATION
            q.startsWith("haz una lista") || q.startsWith("dame una lista") || q.contains("lista") || q.contains("que necesito") || q.contains("que debo revisar") || q.contains("verificar") -> Intent.CHECKLIST
            listOf("paso a paso", "como se hace", "como puedo", "que pasos", "procedimiento").any(q::contains) -> Intent.STEPS
            listOf("ejemplo", "por ejemplo", "muestrame").any(q::contains) -> Intent.EXAMPLE
            listOf("resumen", "resume", "en pocas palabras", "resumeme").any(q::contains) -> Intent.SUMMARY
            listOf("para que sirve", "para que se usa", "cual es su funcion", "que utilidad tiene").any(q::contains) -> Intent.PURPOSE
            listOf("que pasa si", "que ocurre si", "que sucede si", "que ocurre cuando", "que pasa cuando").any(q::contains) -> Intent.CAUSE_EFFECT
            listOf("explica", "explicame", "por que", "porque", "como funciona", "detalla").any(q::contains) -> Intent.EXPLAIN
            listOf("que es", "quien es", "que significa", "define", "definicion").any(q::contains) -> Intent.DEFINE
            else -> Intent.GENERAL
        }
    }

    fun compose(question: String, matches: List<KnowledgeMatch>): String? {
        val primary = matches.firstOrNull() ?: return null
        val intent = classify(question)
        val primaryText = primary.entry.title + " " + primary.entry.body + " " + primary.entry.keywords.joinToString(" ")
        val related = matches.drop(1).take(5).filter { candidate ->
            candidate.score >= primary.score * 0.55 &&
                LocalConceptGraph.sharedConceptCount(
                    primaryText,
                    candidate.entry.title + " " + candidate.entry.body + " " + candidate.entry.keywords.joinToString(" ")
                ) >= 1
        }.distinctBy { it.entry.title }
        val facts = (listOf(primary) + related).distinctBy { it.entry.title }
        val evidence = facts.joinToString("\n") { "• ${it.entry.title}: ${it.entry.body}" }
        val title = primary.entry.title
        val body = primary.entry.body
        return when (intent) {
            Intent.COMPARE, Intent.CHOOSE -> if (facts.size < 2) {
                "Encontré información sobre $title, pero no una segunda ficha suficientemente relacionada para comparar con fiabilidad. $body"
            } else "Comparación basada en mi biblioteca local:\n$evidence\n\nLa información disponible no basta por sí sola para decidir qué opción te conviene; hacen falta tus condiciones y prioridades."
            Intent.STEPS -> "Guía local sobre $title:\n$body\n\nNo tengo datos suficientes para convertirlo en un procedimiento específico y seguro. Dime el equipo, objetivo o situación concreta para precisar los pasos."
            Intent.TROUBLESHOOT -> "Sobre el problema relacionado con $title:\n$body\n\nPara orientar una revisión segura necesito identificar el equipo o sistema, marca y modelo, qué ocurre exactamente y cuándo comenzó. No hagas pruebas que impliquen riesgo eléctrico, mecánico o para la salud."
            Intent.CAUSE_EFFECT -> "Lo que puedo respaldar sobre $title es lo siguiente:\n$body\n\nNo asumiré una causa ni un resultado que no estén descritos en la información disponible."
            Intent.PURPOSE -> "$title: $body\n\nEsta es la función que puedo respaldar con mi biblioteca local."
            Intent.EXAMPLE -> "$title: $body\n\nPuedo revisar un ejemplo concreto si me das los datos del caso; no inventaré resultados ni condiciones."
            Intent.SUMMARY -> "En pocas palabras: $title. $body"
            Intent.DEFINE -> "$title: $body"
            Intent.ADVANTAGES -> "Sobre $title, mi biblioteca contiene esta información:\n$evidence\n\nNo atribuiré ventajas que estas fichas no describan explícitamente."
            Intent.DISADVANTAGES -> "Sobre $title, mi biblioteca contiene esta información:\n$evidence\n\nNo atribuiré riesgos o desventajas que estas fichas no describan explícitamente."
            Intent.CHECKLIST -> "Puntos que puedo respaldar sobre $title:\n$evidence\n\nEsta no es una lista exhaustiva; puedo ampliarla con información concreta del caso."
            Intent.REQUIREMENTS -> "Requisitos que puedo respaldar sobre $title:\\n$evidence\\n\\nLa lista puede estar incompleta; confirma los requisitos exactos con el fabricante o la autoridad correspondiente."
            Intent.CONFIGURATION -> "Información local relacionada con la configuración de $title:\\n$evidence\\n\\nLos menús pueden variar según la marca, el modelo y la versión. Dime cuál utilizas para indicarte una ruta más precisa."
            Intent.COMPATIBILITY -> "Información disponible para evaluar compatibilidad con $title:\\n$evidence\\n\\nNo confirmaré compatibilidad sin conocer marca, modelo, versión y conexiones de ambos equipos."
            Intent.MAINTENANCE -> "Información local relacionada con el mantenimiento de $title:\\n$evidence\\n\\nLos intervalos y procedimientos dependen del fabricante y del uso; consulta el manual específico."
            Intent.COST -> "No tengo precios actuales verificados. Esto es lo que puedo explicar sobre $title:\\n$evidence\\n\\nSi me das país, marca y modelo, puedo ayudarte a identificar qué costos comparar."
            Intent.LOCATION -> "La información local relacionada con dónde se encuentra $title es:\\n$evidence\\n\\nSi preguntas por un menú o componente de un equipo, dime la marca y el modelo."
            Intent.EXPLAIN -> buildString {
                append("$title: $body")
                if (related.isNotEmpty()) {
                    append("\n\nTambién relacionado:")
                    related.forEach { append("\n• ${it.entry.title}: ${it.entry.body}") }
                }
            }
            // A normal question gets one direct answer, not an unsolicited mini-article.
            Intent.GENERAL -> "$title: $body"
        }.trim()
    }
}
