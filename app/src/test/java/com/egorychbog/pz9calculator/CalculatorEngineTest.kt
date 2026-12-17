package com.egorychbog.pz9calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {
    @Test
    fun additionReturnsCorrectResult() {
        var state = CalculatorState()
        state = CalculatorEngine.press(state, "2")
        state = CalculatorEngine.press(state, "+")
        state = CalculatorEngine.press(state, "3")
        state = CalculatorEngine.press(state, "=")
        assertEquals("5", state.display)
    }

    @Test
    fun divisionByZeroShowsError() {
        var state = CalculatorState()
        state = CalculatorEngine.press(state, "8")
        state = CalculatorEngine.press(state, "÷")
        state = CalculatorEngine.press(state, "0")
        state = CalculatorEngine.press(state, "=")
        assertTrue(state.isError)
        assertEquals("Ошибка", state.display)
    }

    @Test
    fun percentCalculatesPercentageOfFirstOperandForAddition() {
        var state = CalculatorState()
        state = CalculatorEngine.press(state, "2")
        state = CalculatorEngine.press(state, "0")
        state = CalculatorEngine.press(state, "0")
        state = CalculatorEngine.press(state, "+")
        state = CalculatorEngine.press(state, "1")
        state = CalculatorEngine.press(state, "0")
        state = CalculatorEngine.press(state, "%")
        state = CalculatorEngine.press(state, "=")
        assertEquals("220", state.display)
    }

    @Test
    fun clearResetsCalculator() {
        var state = CalculatorState()
        state = CalculatorEngine.press(state, "9")
        state = CalculatorEngine.press(state, "AC")
        assertEquals(CalculatorState(), state)
    }
}
