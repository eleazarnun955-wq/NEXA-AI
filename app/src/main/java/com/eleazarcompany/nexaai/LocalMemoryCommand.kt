package com.eleazarcompany.nexaai

/** Small deterministic parser for explicit requests to remove one saved memory. */
internal object LocalMemoryCommand {
    private val forgetPrefixes = listOf(
        "olvida que ", "olvida: ", "borra recuerdo ", "elimina recuerdo ",
        "quita de mi memoria "
    )

    fun forgetTarget(raw: String): String? {
        val command = raw.trim().replace(Regex("(?i)^nexa[, ]+"), "")
        val normalized = LocalQueryLanguage.normalize(command)
        val prefix = forgetPrefixes.firstOrNull(normalized::startsWith) ?: return null
        return command.substring(prefix.length.coerceAtMost(command.length)).trim()
            .takeIf(String::isNotBlank)
    }
}
