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
        Concept("personal-finance", setOf("presupuesto", "ahorro", "fondo de emergencia", "inflacion", "credito")),
        Concept("automotive-engine", setOf("motor", "combustion interna", "cilindro", "piston", "bujia", "torque", "caballos de fuerza")),
        Concept("automotive-charging", setOf("alternador", "bateria", "acumulador", "carga electrica", "voltaje")),
        Concept("automotive-cooling", setOf("radiador", "refrigerante", "anticongelante", "termostato", "sobrecalentamiento")),
        Concept("automotive-brakes", setOf("frenos", "abs", "discos", "balatas", "pastillas", "liquido de frenos")),
        Concept("automotive-transmission", setOf("transmision", "caja de cambios", "embrague", "clutch", "engranajes")),
        Concept("electricity-safety", setOf("electricidad", "voltaje", "corriente electrica", "amperaje", "cortocircuito", "fusible", "interruptor")),
        Concept("software-development", setOf("programacion", "codigo", "software", "aplicacion", "depuracion", "algoritmo")),
        Concept("artificial-intelligence", setOf("inteligencia artificial", "modelo de lenguaje", "aprendizaje automatico", "red neuronal", "ia")),
        Concept("agriculture-soil", setOf("agricultura", "cultivo", "suelo", "fertilizante", "riego", "cosecha")),
        Concept("cooking-food-safety", setOf("cocina", "coccion", "temperatura interna", "refrigeracion de alimentos", "contaminacion cruzada")),
        Concept("construction-materials", setOf("construccion", "concreto", "cemento", "mortero", "varilla", "block", "ladrillo")),
        Concept("first-aid", setOf("primeros auxilios", "hemorragia", "quemadura", "atragantamiento", "reanimacion cardiopulmonar", "rcp")),
        Concept("legal-jurisdiction", setOf("ley", "legislacion", "jurisdiccion", "reglamento", "derechos", "obligaciones")),
        Concept("home-network-security", setOf("router", "firewall", "cortafuegos", "red domestica", "malware", "virus informatico")),
        Concept("renewable-energy", setOf("energia solar", "panel solar", "fotovoltaica", "energia eolica", "aerogenerador", "turbina eolica", "energia renovable")),
        Concept("computer-hardware", setOf("procesador", "cpu", "memoria ram", "ram", "tarjeta grafica", "gpu", "disco solido", "ssd", "placa madre", "motherboard")),
        Concept("water-quality", setOf("agua potable", "potabilizacion", "filtracion de agua", "desinfeccion de agua", "cloro residual", "turbidez", "contaminacion del agua")),
        Concept("astronomy-space", setOf("astronomia", "sistema solar", "galaxia", "agujero negro", "estrella", "orbita", "telescopio", "planeta")),
        Concept("plumbing-water-systems", setOf("plomeria", "fontaneria", "tuberia", "fuga de agua", "drenaje", "presion de agua", "valvula", "sifon")),
        Concept("hvac-climate-control", setOf("aire acondicionado", "refrigeracion", "calefaccion", "compresor", "evaporador", "condensador", "termostato")),
        Concept("robotics-control", setOf("robotica", "robot", "sensor", "actuador", "servomotor", "microcontrolador", "arduino")),
        Concept("chemistry-fundamentals", setOf("quimica", "atomo", "molecula", "enlace quimico", "reaccion quimica", "ph", "mol")),
        Concept("geography-mapping", setOf("geografia", "latitud", "longitud", "coordenadas", "relieve", "continente", "cuenca hidrografica")),
        Concept("project-management", setOf("gestion de proyectos", "cronograma", "alcance", "entregable", "riesgo del proyecto", "metodologia agil", "scrum")),
        Concept("data-science", setOf("ciencia de datos", "conjunto de datos", "base de datos", "analisis de datos", "visualizacion de datos", "estadistica"))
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

    /**
     * Adds carefully curated cross-domain aliases to a query while preserving every
     * original token. Retrieval gives these expanded-only terms a lower weight, so
     * synonyms improve recall without outranking exact evidence.
     */
    fun expandTokens(originalTokens: Set<String>): Set<String> {
        if (originalTokens.isEmpty()) return emptySet()
        val expanded = originalTokens.toMutableSet()
        // Query tokens already pass through LocalQueryLanguage, which removes
        // Spanish stop words and canonicalizes common plurals. Apply the same
        // rules to aliases so phrases such as "beats por minuto" and
        // "caja de cambios" can actually match after normalization.
        val aliasStopWords = setOf("por", "para", "con", "una", "uno", "unos", "unas", "los", "las", "del", "al", "de", "la", "el", "en", "es", "son")
        concepts.forEach { concept ->
            val normalizedAliases = concept.aliases.map { alias ->
                LocalQueryLanguage.tokens(alias, aliasStopWords)
            }.filter { it.isNotEmpty() }
            // Multi-word aliases must match as a whole. A single generic word such
            // as "red" must not activate every concept containing "red doméstica".
            // Single-word aliases remain valid exact triggers.
            val queryTouchesConcept = normalizedAliases.any { aliasTokens ->
                originalTokens.containsAll(aliasTokens)
            }
            if (queryTouchesConcept) normalizedAliases.forEach(expanded::addAll)
        }
        return expanded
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
