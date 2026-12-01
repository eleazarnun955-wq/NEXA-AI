package com.eleazarcompany.nexaai

import java.math.BigDecimal
import java.math.RoundingMode

/** Deterministic offline expression parser, isolated from Android UI for JVM tests. */
internal class LocalMathParser(private val source: String) {
    private var position = 0
    private fun skipSpaces() { while (position < source.length && source[position].isWhitespace()) position++ }
    private fun take(char: Char): Boolean {
        skipSpaces()
        if (position < source.length && source[position] == char) { position++; return true }
        return false
    }
    fun parse(): BigDecimal {
        val value = expression()
        skipSpaces()
        require(position == source.length) { "Texto adicional" }
        return value
    }
    private fun expression(): BigDecimal {
        var value = term()
        while (true) {
            value = when {
                take('+') -> value.add(term())
                take('-') -> value.subtract(term())
                else -> return value
            }
        }
    }
    private fun term(): BigDecimal {
        var value = unary()
        while (true) {
            value = when {
                take('*') -> value.multiply(unary())
                take('/') -> {
                    val divisor = unary()
                    require(divisor.compareTo(BigDecimal.ZERO) != 0) { "División entre cero" }
                    value.divide(divisor, 10, RoundingMode.HALF_UP)
                }
                else -> return value
            }
        }
    }
    // Exponentiation binds more tightly than a leading sign: -2^2 = -(2^2).
    // The exponent parses a unary expression so negative exponents remain valid.
    private fun power(): BigDecimal {
        val base = primary()
        if (!take('^')) return base
        val exponentValue = unary().stripTrailingZeros()
        val exponent = exponentValue.intValueExact()
        require(exponent in -12..12) { "Exponente fuera del rango permitido" }
        return if (exponent < 0) {
            require(base.compareTo(BigDecimal.ZERO) != 0) { "División entre cero" }
            BigDecimal.ONE.divide(base.pow(-exponent), 10, RoundingMode.HALF_UP)
        } else base.pow(exponent)
    }
    private fun unary(): BigDecimal {
        if (take('+')) return unary()
        if (take('-')) return unary().negate()
        return power()
    }
    private fun primary(): BigDecimal {
        var value = if (take('(')) {
            val inside = expression()
            require(take(')')) { "Falta cerrar paréntesis" }
            inside
        } else number()
        while (take('%')) value = value.divide(BigDecimal("100"))
        return value
    }
    private fun number(): BigDecimal {
        skipSpaces()
        val begin = position
        var decimalSeen = false
        while (position < source.length) {
            val c = source[position]
            if (c.isDigit()) position++
            else if (c == '.' && !decimalSeen) { decimalSeen = true; position++ }
            else break
        }
        require(position > begin && source.substring(begin, position) != ".") { "Número inválido" }
        return BigDecimal(source.substring(begin, position))
    }
}

