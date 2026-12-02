package com.eleazarcompany.nexaai

import java.text.Normalizer
import java.util.Locale

/** Parsed 24-hour time for a user-confirmed Android alarm intent. */
internal data class AlarmTime(val hour: Int, val minute: Int)

internal object AlarmTimeParser {
    private val pattern = Regex(
        """^(?:(?:pon(?:me)?|programa|crea|establece|configura|activa) (?:una )?alarma|despiertame) (?:a las|para las) (\d{1,2})(?::(\d{2}))?\s*(am|pm|de la manana|de la tarde|de la noche)?$"""
    )

    fun parse(command: String): AlarmTime? {
        var normalized = Normalizer.normalize(
            command.trim().lowercase(Locale.ROOT),
            Normalizer.Form.NFD
        ).replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[,!?;]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        // Accept courtesy words and the configured wake name in either order.
        repeat(2) {
            normalized = normalized.removePrefix("por favor ").trim()
                .removePrefix("nexa ").trim()
        }
        normalized = normalized.removeSuffix(" por favor").trim()

        val match = pattern.matchEntire(normalized) ?: return null
        var hour = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].ifBlank { "0" }.toIntOrNull() ?: return null
        val period = match.groupValues[3]

        if (minute !in 0..59) return null
        if (period.isBlank()) {
            if (hour !in 0..23) return null
        } else {
            if (hour !in 1..12) return null
            if (period == "pm" || period == "de la tarde" || period == "de la noche") {
                if (hour < 12) hour += 12
            } else if (period == "am" || period == "de la manana") {
                if (hour == 12) hour = 0
            }
        }
        return AlarmTime(hour, minute)
    }
}
