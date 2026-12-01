package com.eleazarcompany.nexaai

import kotlin.math.ln

/**
 * Cached lexical index for local knowledge retrieval.
 * The large knowledge corpus is tokenized once per content revision instead of
 * being tokenized again for every clause of every user question.
 */
internal object LocalKnowledgeSearchIndex {
    private val stopWords = setOf(
        "que", "como", "cuando", "donde", "quien", "cual", "cuales", "por", "para",
        "con", "una", "uno", "unos", "unas", "los", "las", "del", "al", "de", "la",
        "el", "en", "es", "son", "ser", "me", "mi", "mis", "te", "tu", "tus", "yo",
        "hay", "sobre", "acerca", "dime", "explica", "quiero", "saber", "puedes",
        "podrias", "favor", "porfa", "porfavor"
    )

    private val synonyms = mapOf(
        "cancion" to setOf("pista", "tema"), "pista" to setOf("cancion", "tema"),
        "tema" to setOf("cancion", "pista"), "mezclar" to setOf("mezcla", "mix"),
        "mezcla" to setOf("mezclar", "mix"), "condon" to setOf("preservativo"),
        "preservativo" to setOf("condon"), "its" to setOf("infeccion", "transmision"),
        "bpm" to setOf("tempo", "beats"), "tempo" to setOf("bpm", "velocidad"),
        "audifonos" to setOf("auriculares"), "auriculares" to setOf("audifonos"),
        "computadora" to setOf("ordenador", "pc"), "ordenador" to setOf("computadora", "pc"),
        "celular" to setOf("telefono", "movil"), "telefono" to setOf("celular", "movil"),
        "respaldo" to setOf("backup", "copia"), "backup" to setOf("respaldo", "copia"),
        "ahorrar" to setOf("ahorro"), "ahorro" to setOf("ahorrar"),
        "contrasena" to setOf("clave"), "clave" to setOf("contrasena"),
        "microfono" to setOf("micro"), "micro" to setOf("microfono"),
        "bocina" to setOf("altavoz", "parlante"), "altavoz" to setOf("bocina", "parlante"),
        "parlante" to setOf("bocina", "altavoz"), "mezcladora" to setOf("mixer", "controlador"),
        "mixer" to setOf("mezcladora"), "audicion" to setOf("oido", "escucha"),
        "oido" to setOf("audicion", "escucha"), "laptop" to setOf("portatil", "computadora"),
        "portatil" to setOf("laptop", "computadora"), "wifi" to setOf("inalambrico", "red"),
        "inalambrico" to setOf("wifi", "wireless"), "internet" to setOf("red", "web"),
        "web" to setOf("internet", "sitio"), "embarazo" to setOf("gestacion"),
        "gestacion" to setOf("embarazo"), "menstruacion" to setOf("regla", "periodo"),
        "regla" to setOf("menstruacion", "periodo"), "periodo" to setOf("menstruacion", "regla"),
        "vih" to setOf("sida"), "sida" to setOf("vih"), "presion" to setOf("tension"),
        "tension" to setOf("presion"), "temperatura" to setOf("calor", "frio"),
        "calor" to setOf("temperatura"), "velocidad" to setOf("rapidez"),
        "rapidez" to setOf("velocidad"), "promedio" to setOf("media"),
        "media" to setOf("promedio"), "porcentaje" to setOf("tanto por ciento"),
        "dinero" to setOf("finanzas", "efectivo"), "finanzas" to setOf("dinero", "economia"),
        "economia" to setOf("finanzas"), "copia" to setOf("respaldo", "backup"),
        "restaurar" to setOf("recuperar"), "recuperar" to setOf("restaurar")
    )

    private data class IndexedEntry(
        val entry: Knowledge,
        val titleTokens: Set<String>,
        val keywordTokens: Set<String>,
        val bodyTokens: Set<String>,
        val allTokens: Set<String>,
        val normalizedTitle: String,
        val normalizedKeywords: List<String>
    )

    private data class CachedIndex(val signature: Int, val entries: List<IndexedEntry>)
    @Volatile private var cached: CachedIndex? = null

    private fun index(entries: List<Knowledge>): List<IndexedEntry> {
        val signature = entries.hashCode()
        cached?.takeIf { it.signature == signature && it.entries.size == entries.size }?.let { return it.entries }
        return synchronized(this) {
            cached?.takeIf { it.signature == signature && it.entries.size == entries.size }?.entries
                ?: entries.map { entry ->
                    val titleTokens = LocalQueryLanguage.tokens(entry.title, stopWords)
                    val keywordTokens = LocalQueryLanguage.tokens(entry.keywords.joinToString(" "), stopWords)
                    val bodyTokens = LocalQueryLanguage.tokens(entry.body, stopWords)
                    IndexedEntry(
                        entry = entry,
                        titleTokens = titleTokens,
                        keywordTokens = keywordTokens,
                        bodyTokens = bodyTokens,
                        allTokens = titleTokens + keywordTokens + bodyTokens,
                        normalizedTitle = LocalQueryLanguage.normalize(entry.title),
                        normalizedKeywords = entry.keywords.map(LocalQueryLanguage::normalize)
                    )
                }.also { cached = CachedIndex(signature, it) }
        }
    }

    fun search(question: String, source: List<Knowledge>, limit: Int = 3): List<KnowledgeMatch> {
        val query = LocalQueryLanguage.normalize(question)
        val queryTokens = LocalQueryLanguage.tokens(question, stopWords)
        if (queryTokens.isEmpty() || source.isEmpty() || limit <= 0) return emptyList()
        val documents = index(source)
        val expandedTokens = queryTokens.flatMap { token -> setOf(token) + synonyms[token].orEmpty() }.toSet()
        val documentFrequency = expandedTokens.associateWith { token -> documents.count { token in it.allTokens } }
        fun idf(token: String): Double {
            val df = documentFrequency[token] ?: 0
            return ln(1.0 + (documents.size - df + 0.5) / (df + 0.5))
        }

        val ranked = documents.map { doc ->
            val matched = queryTokens.count { it in doc.allTokens }
            val originalTitleScore = queryTokens.filter { it in doc.titleTokens }.sumOf { idf(it) * 4.0 }
            val originalKeywordScore = queryTokens.filter { it in doc.keywordTokens }.sumOf { idf(it) * 4.5 }
            val originalBodyScore = queryTokens.filter { it in doc.bodyTokens }.sumOf { idf(it) * 0.65 }
            val expandedOnly = expandedTokens - queryTokens
            val synonymTitleScore = expandedOnly.filter { it in doc.titleTokens }.sumOf { idf(it) * 1.1 }
            val synonymKeywordScore = expandedOnly.filter { it in doc.keywordTokens }.sumOf { idf(it) * 1.25 }
            val synonymBodyScore = expandedOnly.filter { it in doc.bodyTokens }.sumOf { idf(it) * 0.18 }
            val exactTitle = query.contains(doc.normalizedTitle) ||
                (doc.normalizedTitle.isNotBlank() && doc.normalizedTitle in query)
            val exactKeyword = doc.normalizedKeywords.any { it.length >= 4 && query.contains(it) }
            val phraseBonus = (if (exactTitle) 9.0 else 0.0) + (if (exactKeyword) 6.0 else 0.0)
            val coverage = matched.toDouble() / queryTokens.size
            val score = originalTitleScore + originalKeywordScore + originalBodyScore +
                synonymTitleScore + synonymKeywordScore + synonymBodyScore + phraseBonus
            KnowledgeMatch(doc.entry, score * (0.55 + 0.45 * coverage), coverage)
        }.sortedByDescending { it.score }

        val best = ranked.firstOrNull() ?: return emptyList()
        val secondScore = ranked.getOrNull(1)?.score ?: 0.0
        val hasNegation = queryTokens.any { it in setOf("no", "nunca", "jamas", "tampoco", "sin") }
        val negationSupported = !hasNegation ||
            queryTokens.any { it in best.entry.let { entry ->
                LocalQueryLanguage.tokens(entry.title + " " + entry.keywords.joinToString(" ") + " " + entry.body, stopWords)
            } && it in setOf("no", "nunca", "jamas", "tampoco", "sin") }
        val hasFocusedMatch = queryTokens.any { it in best.entry.let { entry ->
            LocalQueryLanguage.tokens(entry.title + " " + entry.keywords.joinToString(" "), stopWords)
        } }
        val confidentPhrase = query.contains(LocalQueryLanguage.normalize(best.entry.title)) ||
            best.entry.keywords.any { it.length >= 4 && query.contains(LocalQueryLanguage.normalize(it)) }
        val decision = RetrievalEvidencePolicy.evaluate(
            score = best.score,
            coverage = best.coverage,
            queryTokenCount = queryTokens.size,
            secondScore = secondScore,
            hasFocusedMatch = hasFocusedMatch,
            negationSupported = negationSupported,
            confidentPhrase = confidentPhrase
        )
        if (decision != EvidenceDecision.ACCEPT) return emptyList()
        return ranked.filterIndexed { index, item ->
            index == 0 || (item.score >= best.score * 0.52 && item.coverage >= 0.25)
        }.take(limit)
    }
}
