package moe.tabidachi.units

import kotlin.test.*

class QuantityTest {
    @Test fun mixedUnitsKeepTheLeftDisplayUnit() {
        val height = 6.ft + 2.m
        assertEquals(Units.foot, height.unit)
        assertEquals(3.8288, height.convertTo(Units.metre).value, 1e-12)
        assertEquals(1.m, 100.cm)
        assertEquals(1.m.hashCode(), 100.cm.hashCode())
        assertFalse(1.m.equals(1.kg))
        assertEquals((-0.0).m, 0.m)
        assertEquals((-0.0).m.hashCode(), 0.m.hashCode())
        assertTrue((0.1.m + 0.2.m).isCloseTo(0.3.m, 1.nm))
        assertEquals(2.0, 2.m.ratioTo(100.cm))
    }

    @Test fun derivesAndCancelsDimensions() {
        val speed: Quantity<Speed> = 100.m / 4.s
        assertEquals(90.0, speed.inUnit(Units.kilometrePerHour), 1e-12)
        val trip: Quantity<Length> = speed * 3.s
        assertEquals(trip, 3.s * speed)
        assertEquals(75.0, trip.inUnit(Units.metre))
        val area = 3.m * 2.m
        val tank: Quantity<Volume> = area * 4.m
        assertEquals(tank, 4.m * area)
        assertEquals(4.m, tank / area)
        assertEquals(3.m, area / 2.m)
        val work = 3.kg * (speed / 5.s) * 2.m
        assertEquals(30.0, work.inUnit(Units.joule))
        assertEquals(24.0, (12.V * 2.A).inUnit(Units.watt))
    }

    @Test fun supportsCustomDimensionsUnitsAndAlternativeFormulaOrders() {
        val tile = LinearUnit<Tiles>("tile", 1)
        val pack = tile.scaled("pack", 8)
        assertEquals(24.0, pack(3).inUnit(tile))
        val tilesPerArea = tile / Units.squareMetre
        assertEquals(4.0, (tile(8) / Units.squareMetre(2)).inUnit(tilesPerArea))

        val alternativeForce = (2.kg * 3.m) / (2.s * 3.s)
        assertEquals(1.0, alternativeForce.checkedTo(Units.newton).value)
        assertFailsWith<IllegalArgumentException> { alternativeForce.checkedTo(Units.ampere) }
        assertFalse(tile.isCompatibleWith(Units.one))
        assertFalse(LinearUnit<Product<*, *>>("unknown", 1).isCompatibleWith(Units.metre))
    }

    @Test fun rejectsInvalidInput() {
        assertFailsWith<IllegalArgumentException> { LinearUnit<Length>("m", -1) }
        assertFailsWith<IllegalArgumentException> { LinearUnit<Length>("", 1) }
        assertFailsWith<IllegalArgumentException> { LinearUnit<Length>("m", Double.NaN) }
        assertFailsWith<IllegalArgumentException> { Units.metre(Double.POSITIVE_INFINITY) }
        assertFailsWith<IllegalArgumentException> { 1.m / 0.s }
        assertFailsWith<IllegalArgumentException> { 1.m / 0 }
        assertFailsWith<IllegalArgumentException> { Double.MAX_VALUE.m.convertTo(Units.nanometre) }
        assertFailsWith<IllegalArgumentException> { Double.MAX_VALUE.kelvin.convertTo(TemperatureUnits.fahrenheit) }
    }

    private interface Tiles : Dimension
}
