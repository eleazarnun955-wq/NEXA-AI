package com.eleazarcompany.nexaai

import java.text.Normalizer
import java.util.Locale

/** Pure phrase matcher, isolated so wake-word behavior can be tested without Android services. */
internal object WakePhraseMatcher {
    data class Match(val name: String, val command: String)

    fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[^a-z0-9 ]"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")

    fun match(recognized: String, configuredNames: List<String>): Match? {
        val spoken = normalize(recognized)
        if (spoken.isBlank()) return null
        val names = configuredNames.map(::normalize).filter { it.length >= 2 }.distinct()
            .sortedByDescending { it.length }
        val name = names.firstOrNull { candidate ->
            spoken == candidate || spoken.startsWith("$candidate ") || spoken.contains(" $candidate ")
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
