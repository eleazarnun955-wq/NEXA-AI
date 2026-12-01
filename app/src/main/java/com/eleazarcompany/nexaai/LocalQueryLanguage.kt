package com.eleazarcompany.nexaai

import java.text.Normalizer
import java.util.Locale

/**
 * Deterministic Spanish-first query normalization shared by local retrieval and UI text.
 * This is a lexical utility, not a language model: it preserves negation and avoids
 * aggressive stemming so unrelated concepts are not silently merged.
 */
internal object LocalQueryLanguage {
    fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace('ñ', 'n')
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")

    fun canonicalToken(token: String): String = when {
        token.length >= 5 && token.endsWith("ces") -> token.dropLast(3) + "z"
        token.length > 7 && token.endsWith("iones") -> token.dropLast(5) + "ion"
        token.length > 4 && token.endsWith("ss") -> token
        token.length > 4 && token.endsWith("s") && token[token.lastIndex - 1] in "aeiou" -> token.dropLast(1)
        else -> token
    }

    fun tokens(value: String, stopWords: Set<String> = emptySet()): Set<String> =
        normalize(value).split(' ')
            .filter(String::isNotBlank)
            .map(::canonicalToken)
            .filter { (it.length >= 3 || it == "no") && it !in stopWords }
            .toSet()
}
