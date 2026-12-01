package com.eleazarcompany.nexaai

import java.text.Normalizer
import java.util.Locale

/**
 * Small deterministic concept graph for linking genuinely related local knowledge.
 * It is intentionally transparent and bounded: it does not invent facts or generate
 * explanations; it only recognizes curated aliases and shared concepts.
 */
internal object LocalConceptGraph {
    private data class Concept(val id: String, val aliases: Set<String>)

    private val concepts = listOf(
        Concept("audio-tempo", setOf("bpm", "beats por minuto", "tempo", "beatmatching", "pulso musical")),
        Concept("audio-mixing", setOf("mezcla", "mezclar", "mix", "transicion", "dj", "pista")),
        Concept("audio-levels", setOf("ganancia", "gain", "gain staging", "headroom", "clipping", "clip digital", "limitador", "limiter")),
        Concept("audio-eq", setOf("ecualizacion", "equalizer", "eq", "graves", "medios", "agudos", "frecuencia")),
        Concept("audio-effects", setOf("reverb", "reverberacion", "delay", "eco", "efectos")),
        Concept("sexual-consent", setOf("consentimiento", "permiso", "limites", "presion", "incapacitado")),
        Concept("sexual-protection", setOf("condon", "preservativo", "its", "infecciones de transmision sexual", "vih", "anticoncepcion")),
        Concept("sexual-cycle", setOf("menstruacion", "regla", "periodo menstrual", "ciclo menstrual", "ovulacion")),
        Concept("math-percent", setOf("porcentaje", "por ciento", "descuento", "interes simple", "interes compuesto")),
        Concept("math-statistics", setOf("promedio", "media", "mediana", "moda", "desviacion estandar")),
        Concept("networking", setOf("wifi", "inalambrico", "internet", "red", "router", "latencia", "ancho de banda")),
        Concept("cybersecurity", setOf("phishing", "contraseña", "contrasena", "cifrado", "https", "tls", "autenticacion")),
        Concept("biology-genetics", setOf("adn", "dna", "genes", "cromosomas", "herencia genetica")),
        Concept("climate-science", setOf("clima", "cambio climatico", "calentamiento global", "efecto invernadero")),
        Concept("personal-finance", setOf("presupuesto", "ahorro", "fondo de emergencia", "inflacion", "credito"))
    )

    private fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")

    private fun tokens(value: String): Set<String> =
        normalize(value).split(' ').filter { it.length >= 4 }.toSet()

    private fun conceptsIn(value: String): Set<String> {
        val normalized = " " + normalize(value) + " "
        return concepts.filter { concept ->
            concept.aliases.any { alias ->
                val needle = " " + normalize(alias) + " "
                normalized.contains(needle)
            }
        }.map { it.id }.toSet()
    }

    /** Counts distinct shared curated concepts plus a small exact-token overlap. */
    fun sharedConceptCount(first: String, second: String): Int {
        val sharedConcepts = conceptsIn(first).intersect(conceptsIn(second)).size
        val sharedTokens = tokens(first).intersect(tokens(second)).size
        return sharedConcepts + if (sharedTokens >= 3) 1 else 0
    }

    /** Returns stable IDs useful to tests and future explainable retrieval diagnostics. */
    fun sharedConceptIds(first: String, second: String): Set<String> =
        conceptsIn(first).intersect(conceptsIn(second))
}
