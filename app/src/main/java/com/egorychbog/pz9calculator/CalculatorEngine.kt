package com.egorychbog.pz9calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** Состояние калькулятора, отделённое от пользовательского интерфейса. */
data class CalculatorState(
    val display: String = "0",
    val expression: String = "",
    val firstOperand: BigDecimal? = null,
    val operation: String? = null,
    val isStartingNewNumber: Boolean = true,
    val isError: Boolean = false
)

/** Обрабатывает нажатия кнопок и выполняет вычисления с BigDecimal. */
object CalculatorEngine {
    private val mathContext = MathContext(12, RoundingMode.HALF_UP)
    private const val MAX_INPUT_LENGTH = 15

    fun press(state: CalculatorState, key: String): CalculatorState = when {
        key == "AC" -> CalculatorState()
        state.isError && key in "0123456789." -> enterDigit(CalculatorState(), key)
        state.isError -> state
        key in "0123456789" -> enterDigit(state, key)
        key == "." -> enterDigit(state, key)
        key in listOf("+", "−", "×", "÷") -> chooseOperation(state, key)
        key == "=" -> calculate(state)
        key == "%" -> percentage(state)
        key == "±" -> changeSign(state)
        else -> state
    }

    private fun enterDigit(state: CalculatorState, digit: String): CalculatorState {
        if (state.isStartingNewNumber) {
            return state.copy(
                display = if (digit == ".") "0." else digit,
                expression = if (state.operation == null) "" else state.expression,
                isStartingNewNumber = false
            )
        }

        if (digit == "." && state.display.contains('.')) return state
        if (state.display.count { it.isDigit() } >= MAX_INPUT_LENGTH) return state

        val nextDisplay = when {
            state.display == "0" && digit != "." -> digit
            state.display == "-0" && digit != "." -> "-$digit"
            else -> state.display + digit
        }
        return state.copy(display = nextDisplay)
    }

    private fun chooseOperation(state: CalculatorState, nextOperation: String): CalculatorState {
        val current = state.display.toBigDecimalOrNull() ?: BigDecimal.ZERO
        var first = state.firstOperand ?: current
        var display = state.display

        // Последовательный ввод операций: 2 + 3 + сначала вычислит 2 + 3.
        if (state.operation != null && !state.isStartingNewNumber && state.firstOperand != null) {
            val result = evaluate(state.firstOperand, state.operation, current)
                ?: return divisionError()
            first = result
            display = format(result)
        }

        return state.copy(
            display = display,
            expression = "${format(first)} $nextOperation",
            firstOperand = first,
            operation = nextOperation,
            isStartingNewNumber = true
        )
    }

    private fun calculate(state: CalculatorState): CalculatorState {
        val operation = state.operation ?: return state
        val first = state.firstOperand ?: return state
        val second = if (state.isStartingNewNumber) first
                     else state.display.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val result = evaluate(first, operation, second) ?: return divisionError()

        return CalculatorState(
            display = format(result),
            expression = "${format(first)} $operation ${format(second)} =",
            isStartingNewNumber = true
        )
    }

    private fun percentage(state: CalculatorState): CalculatorState {
        val current = state.display.toBigDecimalOrNull() ?: return state
        val result = if (state.firstOperand != null && state.operation in listOf("+", "−")) {
            state.firstOperand.multiply(current).divide(BigDecimal("100"), mathContext)
        } else {
            current.divide(BigDecimal("100"), mathContext)
        }
        return state.copy(display = format(result), isStartingNewNumber = false)
    }

    private fun changeSign(state: CalculatorState): CalculatorState {
        val current = state.display.toBigDecimalOrNull() ?: return state
        if (current.compareTo(BigDecimal.ZERO) == 0) return state
        return state.copy(display = format(current.negate()), isStartingNewNumber = false)
    }

    private fun evaluate(first: BigDecimal, operation: String, second: BigDecimal): BigDecimal? = try {
        when (operation) {
            "+" -> first.add(second, mathContext)
            "−" -> first.subtract(second, mathContext)
            "×" -> first.multiply(second, mathContext)
            "÷" -> if (second.compareTo(BigDecimal.ZERO) == 0) null
                   else first.divide(second, mathContext)
            else -> second
        }
    } catch (_: ArithmeticException) {
        null
    }

    private fun divisionError() = CalculatorState(
        display = "Ошибка",
        expression = "На ноль делить нельзя",
        isError = true
    )

    private fun format(value: BigDecimal): String {
        val rounded = value.round(mathContext).stripTrailingZeros()
        return if (rounded.compareTo(BigDecimal.ZERO) == 0) "0" else rounded.toPlainString()
    }
}
