package com.eleazarcompany.nexaai

/** Small deterministic parser for explicit requests to remove saved memories. */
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

    fun searchTarget(raw: String): String? {
        val command = raw.trim().replace(Regex("(?i)^nexa[, ]+"), "")
        val normalized = LocalQueryLanguage.normalize(command)
        val prefixes = listOf("busca en mis recuerdos ", "busca en mi memoria ", "que recuerdas sobre ", "que recuerdas de ")
        val prefix = prefixes.firstOrNull(normalized::startsWith) ?: return null
        val prefixWordCount = prefix.trim().split(Regex("\\s+")).size
        val rawPrefix = Regex("^(?:\\S+\\s+){" + prefixWordCount + "}").find(command)?.value
            ?: return null
        return command.removePrefix(rawPrefix).trim().trimEnd('?', '!', '.', ',', ':', ';')
            .takeIf { it.length >= 2 }
    }

    fun isClearAllRequest(raw: String): Boolean {
        val normalized = LocalQueryLanguage.normalize(raw.trim().replace(Regex("(?i)^nexa[, ]+"), ""))
        return normalized in setOf(
            "olvida mis recuerdos", "borra mis recuerdos",
            "olvida todo lo que recuerdas", "borra toda mi memoria",
            "elimina todos mis recuerdos", "olvida todos mis recuerdos",
            "borra todos mis recuerdos", "elimina toda mi memoria"
        )
    }

    fun isClearAllConfirmation(raw: String): Boolean {
        val normalized = LocalQueryLanguage.normalize(raw.trim().replace(Regex("(?i)^nexa[, ]+"), ""))
        return normalized in setOf(
            "confirmo borrar todos mis recuerdos",
            "si confirmo borrar todos mis recuerdos",
            "confirmar borrado total de memoria",
            "si borra todos mis recuerdos"
        )
    }

    fun isClearAllCancellation(raw: String): Boolean {
        val normalized = LocalQueryLanguage.normalize(raw.trim().replace(Regex("(?i)^nexa[, ]+"), ""))
        return normalized in setOf("cancelar borrado de memoria", "no cancelar", "cancela", "mejor no")
    }
}
