package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Test

class RetrievalEvidencePolicyTest {
    private fun decide(
        score: Double = 8.0,
        coverage: Double = 0.8,
        queryTokenCount: Int = 3,
        secondScore: Double = 5.0,
        focused: Boolean = true,
        negation: Boolean = true,
        phrase: Boolean = false
    ) = RetrievalEvidencePolicy.evaluate(
        score, coverage, queryTokenCount, secondScore, focused, negation, phrase
    )

    @Test fun acceptsStrongFocusedEvidence() {
        assertEquals(EvidenceDecision.ACCEPT, decide())
    }

    @Test fun rejectsWeakScoreAndCoverage() {
        assertEquals(EvidenceDecision.LOW_SCORE, decide(score = 3.99))
        assertEquals(EvidenceDecision.LOW_COVERAGE, decide(coverage = 0.33))
    }

    @Test fun demandsMoreCoverageForLongQuestions() {
        assertEquals(
            EvidenceDecision.INSUFFICIENT_QUERY_COVERAGE,
            decide(queryTokenCount = 4, coverage = 0.44)
        )
        assertEquals(EvidenceDecision.ACCEPT, decide(queryTokenCount = 4, coverage = 0.45))
    }

    @Test fun rejectsSingleGenericTokenWithoutAnExactPhrase() {
        assertEquals(EvidenceDecision.LOW_QUERY_SPECIFICITY, decide(queryTokenCount = 1, phrase = false))
        assertEquals(EvidenceDecision.ACCEPT, decide(queryTokenCount = 1, phrase = true))
    }

    @Test fun requiresFocusedTitleOrKeywordEvidence() {
        assertEquals(EvidenceDecision.NO_FOCUSED_MATCH, decide(focused = false))
    }

    @Test fun rejectsUnsupportedNegation() {
        assertEquals(EvidenceDecision.UNSUPPORTED_NEGATION, decide(negation = false))
    }

    @Test fun rejectsAmbiguousRankingUnlessPhraseMatches() {
        assertEquals(
            EvidenceDecision.AMBIGUOUS_RANKING,
            decide(score = 8.0, secondScore = 7.5)
        )
        assertEquals(
            EvidenceDecision.ACCEPT,
            decide(score = 8.0, secondScore = 7.5, phrase = true)
        )
    }
}
