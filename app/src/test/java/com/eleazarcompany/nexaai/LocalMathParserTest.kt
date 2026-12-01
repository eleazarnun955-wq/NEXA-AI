package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.math.BigDecimal

class LocalMathParserTest {
    private fun calculate(expression: String): BigDecimal = LocalMathParser(expression).parse()

    @Test fun respectsOperatorPrecedence() {
        assertEquals(BigDecimal("14"), calculate("2 + 3 * 4"))
    }

    @Test fun supportsParentheses() {
        assertEquals(BigDecimal("20"), calculate("(2 + 3) * 4"))
    }

    @Test fun supportsPowersAndNegativeExponents() {
        assertEquals(BigDecimal("256"), calculate("2^8"))
        assertEquals(BigDecimal("0.25"), calculate("2^-2").stripTrailingZeros())
    }

    @Test fun supportsPercentages() {
        assertEquals(BigDecimal("0.15"), calculate("15%"))
        assertEquals(BigDecimal("50"), calculate("200 * 25%"))
    }

    @Test fun supportsUnarySignsAndDecimals() {
        assertEquals(BigDecimal("-1.5"), calculate("-(2.5 - 1)"))
    }

    @Test fun rejectsDivisionByZeroAndMalformedInput() {
        assertThrows(IllegalArgumentException::class.java) { calculate("8 / 0") }
        assertThrows(IllegalArgumentException::class.java) { calculate("(2 + 3") }
        assertThrows(IllegalArgumentException::class.java) { calculate("2 + xyz") }
    }

    @Test fun rejectsExponentsOutsideSafeRange() {
        assertThrows(IllegalArgumentException::class.java) { calculate("2^13") }
    }
}
