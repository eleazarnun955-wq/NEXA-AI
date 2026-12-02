package com.eleazarcompany.nexaai

import java.text.Normalizer
import java.util.Locale

/** Phrase matcher for the user's own assistant name or nickname. */
internal object WakePhraseMatcher {
    data class Match(val name: String, val command: String)

    private val wakePrefixes = setOf("hey", "ey", "ehy", "oye", "hola")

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

        for (candidate in names) {
            var from = 0
            while (from <= spoken.length - candidate.length) {
                val index = spoken.indexOf(candidate, from)
                if (index < 0) break
                val end = index + candidate.length
                val leftBoundary = index == 0 || spoken[index - 1] == ' '
                val rightBoundary = end == spoken.length || spoken[end] == ' '
                val prefix = spoken.substring(0, index).trim()
                val allowedPrefix = prefix.isEmpty() ||
                    prefix.split(' ').all { it in wakePrefixes }
                if (leftBoundary && rightBoundary && allowedPrefix) {
                    val command = spoken.substring(end).trim()
                    return Match(candidate, command)
                }
                from = index + 1
            }
        }
        return null
    }
}
