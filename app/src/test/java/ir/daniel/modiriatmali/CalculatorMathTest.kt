package ir.daniel.modiriatmali

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorMathTest {
    @Test
    fun addsNumbers() {
        assertEquals(15.0, CalculatorMath.calculate(7.0, 8.0, "+")!!, 0.0)
    }

    @Test
    fun subtractsNumbers() {
        assertEquals(3.0, CalculatorMath.calculate(8.0, 5.0, "−")!!, 0.0)
    }

    @Test
    fun multipliesNumbers() {
        assertEquals(42.0, CalculatorMath.calculate(6.0, 7.0, "×")!!, 0.0)
    }

    @Test
    fun dividesNumbers() {
        assertEquals(2.5, CalculatorMath.calculate(10.0, 4.0, "÷")!!, 0.0)
    }

    @Test
    fun divisionByZeroReturnsNull() {
        assertNull(CalculatorMath.calculate(10.0, 0.0, "÷"))
    }

    @Test
    fun unsupportedOperatorReturnsNull() {
        assertNull(CalculatorMath.calculate(10.0, 2.0, "%"))
    }

    @Test
    fun supportsNegativeNumbers() {
        assertEquals(-12.0, CalculatorMath.calculate(-3.0, 4.0, "×")!!, 0.0)
    }
    @Test
    fun evaluatesParenthesesAndPrecedence() {
        assertEquals(14.0, CalculatorMath.evaluateExpression("2+(3×4)")!!, 0.0)
    }

    @Test
    fun evaluatesNestedParenthesesAndImplicitMultiplication() {
        assertEquals(24.0, CalculatorMath.evaluateExpression("2(3+9)")!!, 0.0)
    }

    @Test
    fun evaluatesUnaryMinusAndPercent() {
        assertEquals(-0.5, CalculatorMath.evaluateExpression("−(25%×2)")!!, 0.0000001)
    }

    @Test
    fun invalidParenthesesReturnNull() {
        assertNull(CalculatorMath.evaluateExpression("(2+3"))
    }

    @Test
    fun expressionDivisionByZeroReturnsNull() {
        assertNull(CalculatorMath.evaluateExpression("(8÷(2−2))"))
    }

}
