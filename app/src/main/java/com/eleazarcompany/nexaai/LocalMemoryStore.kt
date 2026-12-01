package com.eleazarcompany.nexaai

import android.content.SharedPreferences
import org.json.JSONArray

/** Explicit, bounded memory stored only in this app's private preferences. */
internal class LocalMemoryStore(private val prefs: SharedPreferences) {
    companion object {
        private const val KEY = "nexa_explicit_local_memory_v1"
        private const val KEY_CLEAR_ALL_PENDING = "nexa_memory_clear_all_pending"
        private const val MAX_ITEMS = 100
        private const val MAX_LENGTH = 1000
    }

    @Synchronized
    fun handleCommand(rawQuestion: String): String? {
        val q = rawQuestion.trim().replace(Regex("(?i)^nexa[, ]+"), "")
        val normalized = LocalQueryLanguage.normalize(q)
        val prefixes = listOf("recuerda que ", "recuerda: ", "anota que ", "guarda que ", "aprende que ")
        val prefix = prefixes.firstOrNull { normalized.startsWith(it) }
        if (prefix != null) {
            val fact = q.substring(prefix.length.coerceAtMost(q.length)).trim().take(MAX_LENGTH)
            if (fact.isBlank()) return "Dime qué dato quieres que recuerde."
            val items = read().filterNot { it.equals(fact, ignoreCase = true) } + fact
            write(items.takeLast(MAX_ITEMS))
            return "Guardé este dato en la memoria privada de este teléfono: $fact"
        }
        if (listOf("que recuerdas", "que recuerdas de mi", "lee mis recuerdos", "mis recuerdos").any(normalized::contains)) {
            val items = read()
            return if (items.isEmpty()) "Todavía no me has pedido guardar recuerdos. Puedes decir: «NEXA, recuerda que…»."
            else "Estos son los datos que me pediste guardar en este teléfono:\n" +
                items.takeLast(20).mapIndexed { index, item -> "${index + 1}. $item" }.joinToString("\n")
        }
        if (LocalMemoryCommand.isClearAllCancellation(q)) {
            prefs.edit().putBoolean(KEY_CLEAR_ALL_PENDING, false).apply()
            return "Cancelé el borrado. Tus recuerdos siguen guardados."
        }
        if (LocalMemoryCommand.isClearAllConfirmation(q)) {
            if (!prefs.getBoolean(KEY_CLEAR_ALL_PENDING, false)) {
                return "No hay ningún borrado total pendiente. Tus recuerdos siguen intactos."
            }
            write(emptyList())
            prefs.edit().putBoolean(KEY_CLEAR_ALL_PENDING, false).apply()
            return "Confirmado. Borré todos los recuerdos explícitos guardados por NEXA en este teléfono."
        }
        if (LocalMemoryCommand.isClearAllRequest(q)) {
            prefs.edit().putBoolean(KEY_CLEAR_ALL_PENDING, true).apply()
            return "Esto borrará todos los recuerdos explícitos guardados en este teléfono. Para continuar di: «NEXA, confirmo borrar todos mis recuerdos». Para conservarlos di: «NEXA, cancelar borrado de memoria»."
        }
        val forgetTarget = LocalMemoryCommand.forgetTarget(q)
        if (forgetTarget != null) {
            val current = read()
            val updated = current.filterNot {
                LocalQueryLanguage.normalize(it) == LocalQueryLanguage.normalize(forgetTarget)
            }
            if (updated.size == current.size) {
                return "No encontré ese recuerdo exacto. Di «NEXA, ¿qué recuerdas?» para revisar los datos guardados."
            }
            write(updated)
            return "Eliminé de la memoria privada este recuerdo: $forgetTarget"
        }
        if (normalized in listOf("olvida que", "olvida", "borra recuerdo", "elimina recuerdo", "quita de mi memoria")) {
            return "Dime exactamente qué recuerdo quieres eliminar."
        }
        return null
    }

    @Synchronized
    private fun read(): List<String> = runCatching {
        val array = JSONArray(prefs.getString(KEY, "[]") ?: "[]")
        List(array.length()) { array.getString(it).take(MAX_LENGTH) }
    }.getOrDefault(emptyList())

    private fun write(items: List<String>) {
        val array = JSONArray()
        items.takeLast(MAX_ITEMS).forEach { array.put(it.take(MAX_LENGTH)) }
        prefs.edit().putString(KEY, array.toString()).apply()
    }
}
