package com.eleazarcompany.nexaai

/**
 * Explicit, deterministic acceptance policy for local retrieval.
 * Keeps low-evidence and ambiguous matches from being presented as facts.
 */
internal enum class EvidenceDecision {
    ACCEPT,
    LOW_SCORE,
    LOW_COVERAGE,
    INSUFFICIENT_QUERY_COVERAGE,
    NO_FOCUSED_MATCH,
    LOW_QUERY_SPECIFICITY,
    UNSUPPORTED_NEGATION,
    AMBIGUOUS_RANKING
}

internal object RetrievalEvidencePolicy {
    fun evaluate(
        score: Double,
        coverage: Double,
        queryTokenCount: Int,
        secondScore: Double,
        hasFocusedMatch: Boolean,
        negationSupported: Boolean,
        confidentPhrase: Boolean
    ): EvidenceDecision {
        if (score < 4.0) return EvidenceDecision.LOW_SCORE
        if (coverage < 0.34) return EvidenceDecision.LOW_COVERAGE
        if (queryTokenCount >= 4 && coverage < 0.45) return EvidenceDecision.INSUFFICIENT_QUERY_COVERAGE
        if (!hasFocusedMatch) return EvidenceDecision.NO_FOCUSED_MATCH
        if (queryTokenCount <= 1 && !confidentPhrase) return EvidenceDecision.LOW_QUERY_SPECIFICITY
        if (!negationSupported) return EvidenceDecision.UNSUPPORTED_NEGATION
        val clearlyBest = score >= secondScore + 1.0 || score >= secondScore * 1.18
        if (!clearlyBest && !confidentPhrase) return EvidenceDecision.AMBIGUOUS_RANKING
        return EvidenceDecision.ACCEPT
    }
}
