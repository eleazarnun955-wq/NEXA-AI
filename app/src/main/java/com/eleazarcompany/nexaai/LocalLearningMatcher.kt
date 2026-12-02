package com.eleazarcompany.nexaai

/**
 * Ranks explicitly taught knowledge for a question. Titles and declared keywords
 * carry more weight than incidental words in long answer bodies.
 */
internal object LocalLearningMatcher {
    private val stopWords = setOf(
        "que", "como", "cuando", "donde", "por", "para", "mi", "mis", "tengo",
        "quiero", "recuerdas", "recuerda", "nexa", "dime", "cual", "es", "el",
        "la", "los", "las", "de", "del", "un", "una", "unos", "unas", "sobre",
        "acerca", "yo", "me", "tu", "te", "hay", "al", "en", "y", "o", "con",
        "esto", "esa", "ese", "aqui", "ahi", "ser", "estar"
    )

    fun relevant(query: String, knowledge: List<Knowledge>, limit: Int = 5): List<Knowledge> {
        if (limit <= 0 || knowledge.isEmpty()) return emptyList()
        val queryTokens = LocalQueryLanguage.tokens(query, stopWords)
        if (queryTokens.isEmpty()) return emptyList()

        data class Ranked(
            val entry: Knowledge,
            val score: Int,
            val titleOverlap: Int,
            val originalIndex: Int
        )

        return knowledge.mapIndexedNotNull { index, entry ->
            val titleOverlap = queryTokens.intersect(
                LocalQueryLanguage.tokens(entry.title, stopWords)
            ).size
            val keywordOverlap = queryTokens.intersect(
                LocalQueryLanguage.tokens(entry.keywords.joinToString(" "), stopWords)
            ).size
            val bodyOverlap = queryTokens.intersect(
                LocalQueryLanguage.tokens(entry.body, stopWords)
            ).size
            val score = titleOverlap * 4 + keywordOverlap * 2 + bodyOverlap
            if (score == 0) null else Ranked(entry, score, titleOverlap, index)
        }.sortedWith(
            compareByDescending<Ranked> { it.score }
                .thenByDescending { it.titleOverlap }
                .thenByDescending { it.originalIndex }
        ).take(limit).map { it.entry }
    }
}
