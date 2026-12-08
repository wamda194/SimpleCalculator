package com.example.simplecalculator

import org.junit.Assert.assertEquals
import org.junit.Test

class CalculatorStateTest {
    private fun run(keys: String): String {
        val c = CalculatorState()
        for (k in keys) when (k) {
            in '0'..'9' -> c.onDigit(k)
            '.' -> c.onDecimal()
            '=' -> c.onEquals()
            'C' -> c.clear()
            else -> c.onOperator(k)
        }
        return c.display
    }

    @Test fun add() = assertEquals("5", run("2+3="))
    @Test fun subtract() = assertEquals("-4", run("3−7="))
    @Test fun multiply() = assertEquals("7.5", run("2.5×3="))
    @Test fun divide() = assertEquals("0.333333333333333", run("1÷3="))
    @Test fun divideByZero() = assertEquals("خطأ", run("5÷0="))
    @Test fun chained() = assertEquals("20", run("2+3×4="))
    @Test fun decimals() = assertEquals("0.3", run("0.1+0.2="))
    @Test fun clear() = assertEquals("0", run("12+3C"))
}
