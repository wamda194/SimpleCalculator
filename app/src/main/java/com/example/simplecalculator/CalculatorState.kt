package com.example.simplecalculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * منطق الآلة الحاسبة، منفصل عن الواجهة حتى يسهل اختباره.
 */
class CalculatorState {
    var display: String = "0"
        private set

    private var firstOperand: BigDecimal? = null
    private var pendingOp: Char? = null
    private var startNewNumber = true

    fun onDigit(d: Char) {
        if (display == "خطأ") clear()
        if (startNewNumber) {
            display = d.toString()
            startNewNumber = false
        } else {
            display = if (display == "0") d.toString() else display + d
        }
    }

    fun onDecimal() {
        if (display == "خطأ") clear()
        if (startNewNumber) {
            display = "0."
            startNewNumber = false
        } else if (!display.contains('.')) {
            display += "."
        }
    }

    fun onOperator(op: Char) {
        if (display == "خطأ") return
        if (pendingOp != null && !startNewNumber) {
            calculate()
            if (display == "خطأ") return
        }
        firstOperand = BigDecimal(display)
        pendingOp = op
        startNewNumber = true
    }

    fun onEquals() {
        if (pendingOp == null || display == "خطأ") return
        calculate()
        pendingOp = null
        firstOperand = null
    }

    fun onBackspace() {
        if (startNewNumber || display == "خطأ") return
        display = if (display.length <= 1 || (display.length == 2 && display.startsWith("-"))) "0"
        else display.dropLast(1)
    }

    fun clear() {
        display = "0"
        firstOperand = null
        pendingOp = null
        startNewNumber = true
    }

    private fun calculate() {
        val a = firstOperand ?: return
        val b = BigDecimal(display)
        val result: BigDecimal? = when (pendingOp) {
            '+' -> a.add(b)
            '−' -> a.subtract(b)
            '×' -> a.multiply(b)
            '÷' -> if (b.signum() == 0) null else a.divide(b, MathContext(15, RoundingMode.HALF_UP))
            else -> b
        }
        display = result?.let { format(it) } ?: "خطأ"
        firstOperand = result
        startNewNumber = true
    }

    private fun format(v: BigDecimal): String {
        val s = v.round(MathContext(15, RoundingMode.HALF_UP)).stripTrailingZeros().toPlainString()
        return if (s == "-0") "0" else s
    }
}
