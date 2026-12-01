package com.eleazarcompany.nexaai

/** Bounded exponential retry policy for speech providers; isolated for JVM tests. */
internal class VoiceRetryPolicy(
    private val initialDelayMs: Long = 1_200L,
    private val maxDelayMs: Long = 8_000L
) {
    private var nextDelayMs = initialDelayMs

    fun nextDelayMs(): Long {
        val current = nextDelayMs
        nextDelayMs = (nextDelayMs * 2L).coerceAtMost(maxDelayMs)
        return current
    }

    fun reset() {
        nextDelayMs = initialDelayMs
    }
}
