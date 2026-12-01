package com.eleazarcompany.nexaai

/**
 * Keeps short follow-up questions attached to the active topic without polluting
 * unrelated new questions with stale conversation history.
 */
internal object ConversationContextEngine {
    private val continuationPrefixes = listOf(
        "y ", "eso ", "ese ", "esa ", "esos ", "esas ", "lo ", "la ",
        "ellos ", "ellas ", "tambien ", "ademas ", "entonces "
    )
    private val continuationCues = listOf(
        "por que", "porque", "y eso", "que hay de", "y si", "y cuando",
        "y como", "y donde", "explica mas", "mas detalles", "dame un ejemplo",
        "otro ejemplo", "como asi", "continua", "amplia", "profundiza",
        "que significa eso", "cuanto seria", "y el otro", "y la otra"
    )
    private val shortFollowUpWords = setOf(
        "eso", "ese", "esa", "otro", "otra", "ejemplo", "explica",
        "continua", "amplia", "mas", "porque", "cuando", "como", "donde"
    )

    fun contextualize(question: String, previousMessages: List<String>): String {
        val normalized = LocalQueryLanguage.normalize(question)
        if (!isFollowUp(normalized)) return question

        val priorUsers = previousMessages.mapIndexedNotNull { index, message ->
            if (message.startsWith("Tú:")) index to message.substringAfter("Tú:").trim()
            else null
        }
        val topic = priorUsers.asReversed().firstOrNull { (_, prior) ->
            prior.isNotBlank() && !isFollowUp(LocalQueryLanguage.normalize(prior))
        } ?: return question

        val topicIndex = topic.first
        val previousAnswer = previousMessages.drop(topicIndex + 1)
            .lastOrNull { !it.startsWith("Tú:") && it.contains(":") }
            ?.substringAfter(":")?.trim()?.take(500).orEmpty()

        return buildString {
            append("Tema original: ")
            append(topic.second.take(420))
            if (previousAnswer.isNotBlank()) {
                append("\nRespuesta anterior relevante: ")
                append(previousAnswer)
            }
            append("\nPregunta de seguimiento: ")
            append(question.take(420))
        }
    }

    private fun isFollowUp(normalized: String): Boolean {
        if (normalized.isBlank()) return false
        if (continuationPrefixes.any(normalized::startsWith)) return true
        if (continuationCues.any(normalized::contains)) return true
        val words = normalized.split(' ').filter(String::isNotBlank)
        return words.size <= 3 && words.any { it in shortFollowUpWords }
    }
}
