package moe.tabidachi.units

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class TemperatureTest {
    @Test
    fun waterFreezingAndBoilingPoints() {
        assertEquals(273.15, 32.degF.inUnit(TemperatureUnits.kelvin), 1e-10)
        assertEquals(32.0, 0.degC.inUnit(TemperatureUnits.fahrenheit), 1e-10)
        assertEquals(100.0, 212.degF.convertTo(TemperatureUnits.celsius).value, 1e-10)
        assertEquals(-40.0, (-40).degC.inUnit(TemperatureUnits.fahrenheit), 1e-10)
        assertTrue(0.degC < 212.degF)
    }

    @Test
    fun temperatureArithmeticUsesSignedIntervals() {
        val rise: TemperatureDelta = 212.degF - 0.degC
        assertEquals(100.0, rise.inUnit(TemperatureUnits.kelvin.delta), 1e-10)
        assertEquals(180.0, rise.inUnit(TemperatureUnits.fahrenheit.delta), 1e-10)
        assertEquals(-100.0, (0.degC - 212.degF).inUnit(TemperatureUnits.celsius.delta), 1e-10)
        assertEquals(30.0, (20.degC + 18.deltaDegF).inUnit(TemperatureUnits.celsius), 1e-10)
        assertEquals(10.0, (20.degC - 10.deltaK).inUnit(TemperatureUnits.celsius), 1e-10)
        assertEquals(10.0, ((-10).deltaDegC + 20.degC).inUnit(TemperatureUnits.celsius), 1e-10)
    }

    @Test
    fun temperatureHasAnAbsoluteLowerBound() {
        assertEquals(0.kelvin, (-273.15).degC)
        assertEquals(0.kelvin, (-459.67).degF)
        assertFailsWith<IllegalArgumentException> { (-0.01).kelvin }
        assertFailsWith<IllegalArgumentException> { (-459.68).degF }
        assertFailsWith<IllegalArgumentException> { 1.kelvin - 2.deltaK }
        assertFailsWith<IllegalArgumentException> { Double.NaN.degC }
        assertFailsWith<IllegalArgumentException> { Double.POSITIVE_INFINITY.degF }
        assertEquals(-500.0, (-500).deltaK.inUnit(TemperatureUnits.kelvin.delta))
    }

    @Test
    fun customAffineScaleUsesTheSameUnitsForDifferences() {
        val rankine = TemperatureScale("°R", degreesPerKelvin = 1.8, absoluteZero = 0.0)
        assertEquals(10.0, rankine(18).inUnit(TemperatureUnits.kelvin), 1e-10)
        assertEquals(36.0, (rankine(18) + 10.deltaK).inUnit(rankine), 1e-10)
        assertEquals(18.0, 10.deltaK.inUnit(rankine.delta), 1e-10)
        assertFailsWith<IllegalArgumentException> { TemperatureScale("X", 0.0, 1.0) }
    }
}
