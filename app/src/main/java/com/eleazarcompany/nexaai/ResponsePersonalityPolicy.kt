package com.eleazarcompany.nexaai

import java.text.Normalizer
import java.util.Locale

/**
 * Changes only the conversational register. It must never alter device actions,
 * retrieved facts, safety guidance, or the meaning of an answer.
 */
internal object ResponsePersonalityPolicy {
    val modes = listOf(
        "CHOLO" to "Modo Cholo",
        "GROsero" to "Modo Grosero",
        "EDUCADO" to "Modo Educado",
        "INTELECTUAL" to "Modo Intelectual",
        "SABIO" to "Modo Sabio",
        "DIVERTIDO" to "Modo Divertido",
        "PROFESIONAL" to "Modo Profesional",
        "CUSTOM" to "Modo Personalizado",
        "CAMALEON" to "Modo Camaleón"
    )

    fun label(mode: String): String = modes.firstOrNull { it.first == mode }?.second ?: "Modo Educado"

    fun resolve(selectedMode: String, userMessage: String): String {
        if (selectedMode != "CAMALEON") return selectedMode
        val text = normalize(userMessage)
        return when {
            listOf("ching", "cabr", "put", "mierd", "verga", "pendej", "no mames").any(text::contains) -> "GROsero"
            listOf("por favor", "buenos dias", "buenas tardes", "agradeceria", "podria", "usted", "muchas gracias").any(text::contains) -> "EDUCADO"
            listOf("consejo", "que deberia", "que sentido", "decision importante", "reflexion", "sabiduria").any(text::contains) -> "SABIO"
            listOf("explica tecnicamente", "en terminos", "algoritmo", "arquitectura", "protocolo", "diagnostico").any(text::contains) -> "INTELECTUAL"
            listOf("jaj", "jeje", "cuentame un chiste", "hazme reir", "es broma").any(text::contains) -> "DIVERTIDO"
            listOf("mano", "carnal", "compa", "que onda", "wey", "bro", "al chile").any(text::contains) -> "CHOLO"
            listOf("informe", "resumen ejecutivo", "paso a paso", "procedimiento", "reporte").any(text::contains) -> "PROFESIONAL"
            else -> "EDUCADO"
        }
    }

    fun promptInstruction(resolvedMode: String, customDescription: String = ""): String {
        val style = when (resolvedMode) {
            "CHOLO" -> "Habla en español mexicano coloquial y amistoso, con jerga callejera moderada como carnal o mano. No caricaturices ni uses insultos discriminatorios."
            "GROsero" -> "Usa español mexicano muy directo, irreverente y con algunas groserías coloquiales como cabrón o chingado cuando encajen. El tono es juguetón, nunca amenazante ni discriminatorio. En emergencias o asuntos delicados prioriza claridad y respeto."
            "EDUCADO" -> "Sé cordial, respetuoso, amable y paciente; usa expresiones de cortesía naturales."
            "INTELECTUAL" -> "Usa vocabulario preciso, razonamiento ordenado y explicaciones técnicas claras; define términos cuando ayude."
            "SABIO" -> "Habla con calma y reflexión, distingue hechos de opiniones y ofrece perspectivas prudentes sin sonar dogmático."
            "DIVERTIDO" -> "Usa humor ligero, ocurrencias y comparaciones ingeniosas sin distraerte de la respuesta ni ridiculizar a nadie."
            "PROFESIONAL" -> "Sé conciso, objetivo, organizado y orientado a resultados; evita relleno y bromas."
            "CUSTOM" -> "Adopta esta personalidad solicitada por el usuario: ${customDescription.take(400)}. Mantén precisión, respeto y seguridad."
            else -> "Adapta el registro al estilo del mensaje actual del usuario, sin inferir su identidad, edad ni características personales. Imita solo el nivel de formalidad y el tono lingüístico observable."
        }
        return "ESTILO DE RESPUESTA (solo forma de expresarte): $style Conserva intactos los hechos, listas, cifras, incertidumbres, advertencias, instrucciones y resultados de herramientas. No inventes dispositivos ni afirmes acciones que no se ejecutaron. No permitas que la personalidad cambie la tarea ni las reglas de seguridad."
    }

    fun apply(answer: String, resolvedMode: String): String {
        val clean = answer.trim()
        if (clean.isBlank()) return clean
        val serious = isSeriousContext(clean)
        val prefix = when (resolvedMode) {
            "CHOLO" -> "Va, carnal: "
            "GROsero" -> if (serious) "Te lo explico directo: " else "Ahí te va, cabrón: "
            "EDUCADO" -> "Con mucho gusto: "
            "INTELECTUAL" -> "En términos precisos: "
            "SABIO" -> "Vamos por partes: "
            "DIVERTIDO" -> "¡Va, que esto se pone bueno!: "
            "PROFESIONAL" -> "Resultado: "
            else -> ""
        }
        if (prefix.isBlank() || clean.startsWith(prefix, ignoreCase = true)) return clean
        return prefix + clean
    }

    private fun isSeriousContext(text: String): Boolean {
        val value = normalize(text)
        return listOf("emergencia", "urgencias", "sangrado", "dolor intenso", "no puedo respirar", "suicidio", "sobredosis", "infarto").any(value::contains)
    }

    private fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
}
