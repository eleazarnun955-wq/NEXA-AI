package com.eleazarcompany.nexaai

import java.text.Normalizer
import java.util.Locale

/** Phrase matcher with tolerant Spanish wake prefixes and word-boundary matching. */
internal object WakePhraseMatcher {
    data class Match(val name: String, val command: String)

    fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[^a-z0-9 ]"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")

    fun match(recognized: String, configuredNames: List<String>): Match? {
        var spoken = normalize(recognized)
        if (spoken.isBlank()) return null

        // Speech-to-text may hear "hey" as "ey" or "ehy" in Mexican Spanish.
        val prefixes = listOf("hey ", "hei ", "ehi ", "heyi ", "ey ", "eyy ", "ehy ", "eh ", "eii ", "ei ", "oye ", "hola ", "buenas ", "hi ", "hiya ", "hey ya ", "oye ya ", "eiii ", "ey ya ", "ya ")
        // ASR may prepend more than one courtesy/wake filler (e.g. "oye, hey Yiya").
        // Strip a bounded sequence so the user's configured nickname remains matchable.
        repeat(3) {
            val prefix = prefixes.firstOrNull { spoken.startsWith(it) } ?: return@repeat
            spoken = spoken.removePrefix(prefix).trim()
        }

        val names = configuredNames.map(::normalize).filter { it.length >= 2 }.distinct()
            .sortedByDescending { it.length }
        val name = names.firstOrNull { candidate ->
            spoken == candidate || spoken.startsWith("$candidate ") ||
                spoken.endsWith(" $candidate") || spoken.contains(" $candidate ")
        } ?: return null

        val position = spoken.indexOf(name)
        val command = spoken.substring(position + name.length)
            .trim()
            .removePrefix("oye ")
            .removePrefix("por favor ")
            .trim()
        return Match(name, command)
    }
}
