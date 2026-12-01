package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.math.BigDecimal

class LocalMathParserTest {
    private fun calculate(expression: String): BigDecimal = LocalMathParser(expression).parse()
    private fun assertDecimal(expected: String, actual: BigDecimal) {
        assertEquals(0, BigDecimal(expected).compareTo(actual))
    }

    @Test fun respectsOperatorPrecedence() { assertDecimal("14", calculate("2 + 3 * 4")) }
    @Test fun supportsParentheses() { assertDecimal("20", calculate("(2 + 3) * 4")) }
    @Test fun supportsPowersAndNegativeExponents() {
        assertDecimal("256", calculate("2^8"))
        assertDecimal("0.25", calculate("2^-2"))
    }
    @Test fun exponentiationBindsBeforeUnarySigns() {
        assertDecimal("-4", calculate("-2^2"))
        assertDecimal("4", calculate("(-2)^2"))
        assertDecimal("512", calculate("2^3^2"))
    }
    @Test fun supportsPercentages() {
        assertDecimal("0.15", calculate("15%"))
        assertDecimal("50", calculate("200 * 25%"))
    }
    @Test fun supportsUnarySignsAndDecimals() {
        assertDecimal("-1.5", calculate("-(2.5 - 1)"))
        assertDecimal("1", calculate("-2 + 3"))
        assertDecimal("-6", calculate("2 * -3"))
    }
    @Test fun rejectsDivisionByZeroAndMalformedInput() {
        assertThrows(IllegalArgumentException::class.java) { calculate("8 / 0") }
        assertThrows(IllegalArgumentException::class.java) { calculate("(2 + 3") }
        assertThrows(IllegalArgumentException::class.java) { calculate("2 + xyz") }
    }
    @Test fun rejectsExponentsOutsideSafeRange() {
        assertThrows(IllegalArgumentException::class.java) { calculate("2^13") }
    }
    @Test fun boundsInputAndNumericLiteralSize() {
        assertThrows(IllegalArgumentException::class.java) { calculate("1".repeat(129)) }
        assertThrows(IllegalArgumentException::class.java) { calculate("9".repeat(33)) }
    }
    @Test fun boundsIntermediateAndFinalResultSize() {
        assertThrows(IllegalArgumentException::class.java) { calculate("999999999999999999999999999999999999 * 999999999999999999999999999999999999") }
    }
}
