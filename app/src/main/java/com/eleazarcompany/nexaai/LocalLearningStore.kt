package com.eleazarcompany.nexaai

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Explicit user-directed learning. NEXA only promotes facts the user deliberately
 * teaches in a structured question => answer form; ordinary conversation is never
 * silently treated as truth.
 */
internal class LocalLearningStore(private val prefs: SharedPreferences) {
    companion object {
        private const val KEY = "nexa_verified_learning_v1"
        private const val MAX_ITEMS = 300
        private const val MAX_TEXT = 4000
    }

    @Synchronized
    fun handleTeachingCommand(raw: String): String? {
        val trimmed = raw.trim().replace(Regex("(?i)^nexa[, ]+"), "")
        val match = Regex(
            "^(?:ens[eé]ñame|ensena|ens[eé]ñale a nexa|aprende|guarda conocimiento)\\s*:?\\s*(.+)$",
            RegexOption.IGNORE_CASE
        ).find(trimmed) ?: return null
        val payload = match.groupValues[1].trim()
        val separator = listOf("=>", "=", " es ").firstOrNull { payload.contains(it) }
            ?: return "Para enseñarme algo, usa este formato: «NEXA, aprende: ¿Qué es X? => X es…». Necesito una pregunta y una respuesta verificable."
        val parts = payload.split(separator, limit = 2)
        if (parts.size != 2) return "No pude separar la pregunta de la respuesta. Usa «pregunta => respuesta»."
        val question = parts[0].trim().take(MAX_TEXT)
        val answer = parts[1].trim().take(MAX_TEXT)
        if (question.length < 4 || answer.length < 12) {
            return "La enseñanza es demasiado corta. Incluye una pregunta clara y una respuesta con suficiente contexto."
        }
        val records = readRecords().filterNot { it.first.equals(question, true) }.toMutableList()
        records.add(question to answer)
        writeRecords(records.takeLast(MAX_ITEMS))
        return "Aprendizaje guardado en este teléfono. Cuando me preguntes «$question», usaré la respuesta que me enseñaste. Puedes corregirla enseñándome otra vez la misma pregunta."
    }

    @Synchronized
    fun readKnowledge(): List<Knowledge> = readRecords().mapIndexed { index, pair ->
        val question = pair.first
        val answer = pair.second
        Knowledge(
            area = "Aprendizaje del usuario",
            title = question.removePrefix("¿").removeSuffix("?").take(160),
            body = answer,
            keywords = LocalQueryLanguage.tokens(question + " " + answer).toList().take(40)
        )
    }

    @Synchronized
    fun relevantKnowledge(query: String, limit: Int = 5): List<Knowledge> =
        LocalLearningMatcher.relevant(query, readKnowledge(), limit)

    @Synchronized
    fun clear(): Int {
        val count = readRecords().size
        prefs.edit().remove(KEY).apply()
        return count
    }

    private fun readRecords(): List<Pair<String, String>> = runCatching {
        val array = JSONArray(prefs.getString(KEY, "[]") ?: "[]")
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            item.optString("question").take(MAX_TEXT) to item.optString("answer").take(MAX_TEXT)
        }.filter { it.first.isNotBlank() && it.second.isNotBlank() }
    }.getOrDefault(emptyList())

    private fun writeRecords(records: List<Pair<String, String>>) {
        val array = JSONArray()
        records.takeLast(MAX_ITEMS).forEach { (question, answer) ->
            array.put(JSONObject().put("question", question.take(MAX_TEXT)).put("answer", answer.take(MAX_TEXT)))
        }
        prefs.edit().putString(KEY, array.toString()).apply()
    }
}
