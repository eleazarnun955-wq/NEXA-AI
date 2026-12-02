package com.eleazarcompany.nexaai

/**
 * Selects only explicit user-saved memories that share meaningful terms with the
 * current question. It never promotes ordinary chat history into personal facts.
 */
internal object ExplicitMemoryMatcher {
    private val stopWords = setOf(
        "que", "como", "cuando", "donde", "por", "para", "mi", "mis", "tengo",
        "quiero", "recuerdas", "recuerda", "nexa", "dime", "cual", "es", "el",
        "la", "los", "las", "de", "del", "un", "una", "unos", "unas", "sobre",
        "acerca", "yo", "me", "tu", "te", "hay", "al", "en", "y", "o", "con",
        "esto", "esa", "ese", "aqui", "ahi", "ser", "estar"
    )

    fun relevant(query: String, memories: List<String>, limit: Int = 5): List<String> {
        if (limit <= 0 || memories.isEmpty()) return emptyList()
        val queryTokens = LocalQueryLanguage.tokens(query, stopWords)
        if (queryTokens.isEmpty()) return emptyList()

        data class Ranked(val memory: String, val overlap: Int, val originalIndex: Int)
        return memories.mapIndexedNotNull { index, memory ->
            val memoryTokens = LocalQueryLanguage.tokens(memory, stopWords)
            val overlap = queryTokens.intersect(memoryTokens).size
            if (overlap == 0) null else Ranked(memory, overlap, index)
        }.sortedWith(
            compareByDescending<Ranked> { it.overlap }.thenByDescending { it.originalIndex }
        ).take(limit).map { it.memory }
    }
}
