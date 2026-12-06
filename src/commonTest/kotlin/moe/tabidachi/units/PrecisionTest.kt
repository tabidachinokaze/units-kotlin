package moe.tabidachi.units

import kotlin.test.*

class PrecisionTest {
    @Test fun exactMixedUnitArithmetic() {
        assertEquals(0.9144, Units.yard.scale)
        assertEquals(3.785411784e-3, Units.usGallon.scale)
        val third = Units.foot.exact(1, 3)
        assertEquals(Rational.of(4), third.inUnit(Units.inch))
        assertEquals(Rational.of(5), (third + Units.inch.exact(1)).inUnit(Units.inch))
        assertEquals(Units.foot.exact(1), Units.inch.exact(12))
        assertEquals(Rational.of(454609, 100000), Units.imperialGallon.exact(1).inUnit(Units.litre))
        assertEquals(Rational.parse("3.785411784"), Units.usGallon.exact(1).inUnit(Units.litre))
        val speed = Units.mile.exact(1) / Units.minute.exact(3)
        assertEquals(Rational.of(20), speed.inUnit(Units.milePerHour))
        assertEquals(Units.mile.exact(1), (speed * Units.minute.exact(3)).checkedTo(Units.mile))
        assertEquals(Rational.of(1, 2), Rational.parse("-100/-200"))
    }

    @Test fun exactQuantitiesPreserveHugeValuesAndDecimals() {
        val huge = "1234567890123456789012345678901234567890"
        val length = Units.metre.exact(huge)
        assertEquals(huge + "00", length.inUnit(Units.centimetre).toString())
        assertEquals(Rational.of(-1, 8), Rational.parse("-0.125"))
        assertEquals(Rational.of(1, 8), Rational.parse("+0.125"))
        val rational = Rational.parse("1" + "0".repeat(350)) / Rational.parse("3" + "0".repeat(349) + "1")
        assertEquals(1.0 / 3.0, rational.toDouble(), 1e-15)
        assertEquals(Rational.of(0), Rational.parse("0/-381"))
    }

    @Test fun floatingConversionRoundsAtNormalAndSubnormalBoundaries() {
        assertEquals(0.5, Rational.parse("4503599627370497/9007199254740993").toDouble())
        val evenTie = Rational.parse("9007199254740993/9007199254740992")
        assertEquals(1.0, evenTie.toDouble())
        var tiny = Rational.of(1, 2)
        repeat(10) { tiny *= tiny }
        val smallest = tiny * Rational.of(1, 1L shl 50)
        assertEquals(Double.MIN_VALUE, smallest.toDouble())
        assertEquals(0L, (smallest / Rational.of(2)).toDouble().toBits())
        assertEquals(Long.MIN_VALUE, (-smallest / Rational.of(2)).toDouble().toBits())
        assertEquals(2L, (smallest * Rational.of(3, 2)).toDouble().toBits())
    }

    @Test fun approximationIsExplicit() {
        assertFailsWith<IllegalArgumentException> { Units.degree.exact(1) }
        assertFailsWith<IllegalArgumentException> { Units.radian.exact(1).convertTo(Units.degree) }
        assertFailsWith<IllegalArgumentException> { Rational.of(1, 0) }
        assertFailsWith<IllegalArgumentException> { Rational.parse("1/2/3") }
        assertTrue(Units.inch.exact("0.5").approximate().isCloseTo(12.7.mm, 1.nm))
    }
}
