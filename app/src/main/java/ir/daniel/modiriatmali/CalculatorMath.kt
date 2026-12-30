package ir.daniel.modiriatmali

/**
 * Pure arithmetic operations used by the finance calculator.
 * A null result represents division by zero or an invalid expression.
 */
object CalculatorMath {
    fun calculate(a: Double, b: Double, operator: String): Double? {
        return when (operator) {
            "+" -> a + b
            "−" -> a - b
            "×" -> a * b
            "÷" -> if (b == 0.0) null else a / b
            else -> null
        }
    }

    /**
     * Evaluates calculator expressions with operator precedence, unary signs,
     * nested parentheses, postfix percent, and implicit multiplication.
     */
    fun evaluateExpression(expression: String): Double? = try {
        ExpressionParser(expression).parse().takeIf { it.isFinite() }
    } catch (_: RuntimeException) {
        null
    }

    private class ExpressionParser(private val source: String) {
        private var position = 0

        fun parse(): Double {
            val value = parseExpression()
            skipSpaces()
            require(position == source.length) { "Unexpected input" }
            return value
        }

        private fun parseExpression(): Double {
            var value = parseTerm()
            while (true) {
                skipSpaces()
                value = when {
                    consume('+') -> value + parseTerm()
                    consume('−') || consume('-') -> value - parseTerm()
                    else -> return value
                }
            }
        }

        private fun parseTerm(): Double {
            var value = parseUnary()
            while (true) {
                skipSpaces()
                when {
                    consume('×') || consume('*') -> value *= parseUnary()
                    consume('÷') || consume('/') -> {
                        val divisor = parseUnary()
                        require(divisor != 0.0) { "Division by zero" }
                        value /= divisor
                    }
                    startsPrimary() -> value *= parseUnary()
                    else -> return value
                }
            }
        }

        private fun parseUnary(): Double {
            skipSpaces()
            return when {
                consume('+') -> parseUnary()
                consume('−') || consume('-') -> -parseUnary()
                else -> parsePostfix()
            }
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                skipSpaces()
                if (consume('%')) value /= 100.0 else return value
            }
        }

        private fun parsePrimary(): Double {
            skipSpaces()
            if (consume('(')) {
                val value = parseExpression()
                skipSpaces()
                require(consume(')')) { "Missing closing parenthesis" }
                return value
            }

            val start = position
            var decimalSeen = false
            while (position < source.length) {
                val ch = source[position]
                when {
                    ch.isDigit() -> position++
                    ch == '.' && !decimalSeen -> {
                        decimalSeen = true
                        position++
                    }
                    else -> break
                }
            }
            require(position > start) { "Number expected" }
            return source.substring(start, position).toDouble()
        }

        private fun startsPrimary(): Boolean {
            skipSpaces()
            if (position >= source.length) return false
            val ch = source[position]
            return ch == '(' || ch.isDigit() || ch == '.'
        }

        private fun consume(expected: Char): Boolean {
            if (position < source.length && source[position] == expected) {
                position++
                return true
            }
            return false
        }

        private fun skipSpaces() {
            while (position < source.length && source[position].isWhitespace()) position++
        }
    }
}
