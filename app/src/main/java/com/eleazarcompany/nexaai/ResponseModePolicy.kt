package com.eleazarcompany.nexaai

/**
 * Centralizes how NEXA delivers assistant replies.
 * VOICE always speaks, TEXT never speaks, and BOTH follows the user's audio toggle.
 */
internal object ResponseModePolicy {
    fun shouldSpeak(responseMode: String, audioEnabled: Boolean): Boolean = when (responseMode) {
        "VOICE" -> true
        "TEXT" -> false
        "BOTH" -> audioEnabled
        else -> false
    }
}
