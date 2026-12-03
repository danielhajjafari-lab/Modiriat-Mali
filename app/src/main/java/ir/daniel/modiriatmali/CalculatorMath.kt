package ir.daniel.modiriatmali

/**
 * Pure arithmetic operations used by the finance calculator.
 * A null result represents division by zero or an unsupported operator.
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
}
