package com.eleazarcompany.nexaai

import android.content.Context
import android.os.Handler
import android.os.Looper
import java.math.BigDecimal

/**
 * Lightweight on-device response engine coordinator.
 * No bundled or downloaded LLM is loaded in v54.
 * Answers are routed by MainActivity through deterministic math and the local knowledge index.
 */
class LocalAiManager(context: Context) {
    companion object {
        @Volatile private var sharedInstance: LocalAiManager? = null

        fun shared(context: Context): LocalAiManager = synchronized(this) {
            sharedInstance ?: LocalAiManager(context.applicationContext).also { sharedInstance = it }
        }
    }

    private val main = Handler(Looper.getMainLooper())
    @Synchronized fun retain() = Unit
    fun release() = Unit

    fun hasModel(): Boolean = true

    fun initialize(ready: () -> Unit, failed: (String) -> Unit) {
        main.post { ready() }
    }

    /**
     * Voice fallback for WakeWordService. Uses deterministic local rules only;
     * it never loads a remote or heavyweight language model.
     */
    fun send(prompt: String, update: (String) -> Unit, complete: (String) -> Unit, failed: (String) -> Unit) {
        val question = prompt.substringAfter("Pregunta actual:", prompt).trim()
        val normalized = question.lowercase()
        val arithmetic = Regex("""(-?\\d+(?:[.,]\\d+)?)\\s*(multiplicado por|dividido entre|dividido por|por|entre|x|×|÷|\\+|-)\\s*(-?\\d+(?:[.,]\\d+)?)""")
            .find(normalized)
        val answer = if (arithmetic != null) {
            runCatching {
                val a = BigDecimal(arithmetic.groupValues[1].replace(',', '.'))
                val b = BigDecimal(arithmetic.groupValues[3].replace(',', '.'))
                val op = arithmetic.groupValues[2]
                val result = when (op) {
                    "por", "x", "×", "multiplicado por" -> a.multiply(b)
                    "+", "mas" -> a.add(b)
                    "-" -> a.subtract(b)
                    else -> if (b.compareTo(BigDecimal.ZERO) == 0) null else a.divide(b, 6, java.math.RoundingMode.HALF_UP)
                }
                if (result == null) "No se puede dividir entre cero."
                else "${result.stripTrailingZeros().toPlainString()}."
            }.getOrElse { "No pude resolver esa operación." }
        } else when {
            listOf("bpm", "beatmatching", "mezcla dj", "rekordbox", "serato", "controladora").any { normalized.contains(it) } ->
                "Puedo ayudarte con técnicas DJ: BPM, beatmatching, ecualización, mezcla armónica, transiciones y producción. Dime qué técnica quieres aprender."
            listOf("sexo", "sexual", "sexologia", "intimidad", "anticonceptivo", "condon", "its", "orgasmo").any { normalized.contains(it) } ->
                "Puedo responder dudas de educación sexual y salud íntima sin juzgar. Priorizaré consentimiento, prevención y datos de salud fiables. Cuéntame tu pregunta."
            normalized.contains("hola") || normalized.contains("buenos dias") || normalized.contains("buenas tardes") ->
                "¡Hola! Soy NEXA. Estoy lista para ayudarte."
            else ->
                "Estoy usando mi cerebro local ligero. Aún no tengo una respuesta fiable para esa pregunta en mi biblioteca; prefiero no inventar información. Puedes ampliar mi conocimiento desde la biblioteca local."
        }
        main.post { complete(answer) }
    }

    fun download(progress: (Int) -> Unit, complete: () -> Unit, failed: (String) -> Unit) {
        main.post {
            progress(100)
            complete()
        }
    }
}
