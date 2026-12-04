package com.eleazarcompany.nexaai

import java.util.Locale

/** Chooses the closest Spanish voice locale actually installed on the device. */
internal object SpeechLanguagePolicy {
    private val preferredLocales = listOf(
        Locale("es", "MX"),
        Locale("es", "US"),
        Locale("es", "ES")
    )

    fun selectSpanish(availableLanguages: Set<Locale>): Locale? {
        if (availableLanguages.isEmpty()) return null
        return preferredLocales.firstOrNull { it in availableLanguages }
            ?: availableLanguages
                .filter { it.language.equals("es", ignoreCase = true) }
                .sortedWith(compareBy<Locale>({ it.country.isBlank() }, { it.country }))
                .firstOrNull()
    }
}
