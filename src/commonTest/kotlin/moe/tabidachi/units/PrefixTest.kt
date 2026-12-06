package moe.tabidachi.units

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PrefixTest {
    @Test
    fun decaAndKiloPreserveTheBaseDimension() {
        val dam = Units.metre.prefixed(SiPrefix.deca)
        val km = Units.metre.prefixed(SiPrefix.kilo)
        assertEquals("dam", dam.symbol)
        assertEquals("km", km.symbol)
        assertEquals(1.0, dam(100).inUnit(Units.kilometre))
        assertEquals(Units.kilometre.exact(3), km.exact(3))
        assertEquals(Units.micrometre.symbol, Units.metre.prefixed(SiPrefix.micro).symbol)
    }

    @Test
    fun smallestAndLargestSiPrefixesRemainExact() {
        val small = Units.gram.prefixed(SiPrefix.quecto)
        val large = Units.gram.prefixed(SiPrefix.quetta)
        assertEquals(Rational.parse("1/1" + "0".repeat(60)), small.exact(1).inUnit(large))
        assertEquals(Rational.parse("1" + "0".repeat(60)), large.exact(1).inUnit(small))
        assertEquals(24, SiPrefix.entries.size)
    }

    @Test
    fun decimalAndBinaryBytesHaveSeparateFactors() {
        val kb = Units.byte.prefixed(SiPrefix.kilo)
        val kib = Units.byte.prefixed(BinaryPrefix.kibi)
        val yib = Units.byte.prefixed(BinaryPrefix.yobi)
        val rib = Units.byte.prefixed(BinaryPrefix.robi)
        val qib = Units.byte.prefixed(BinaryPrefix.quebi)
        assertEquals("KiB", kib.symbol)
        assertEquals(Rational.of(1000), kb.exact(1).inUnit(Units.byte))
        assertEquals(Rational.of(1024), kib.exact(1).inUnit(Units.byte))
        assertEquals(Rational.parse("1208925819614629174706176"), yib.exact(1).inUnit(Units.byte))
        assertEquals(Rational.of(1024), rib.exact(1).inUnit(yib))
        assertEquals("QiB", qib.symbol)
        assertEquals(Rational.parse("1267650600228229401496703205376"), qib.exact(1).inUnit(Units.byte))
    }

    @Test
    fun prefixingACompoundUnitScalesTheEntireUnit() {
        val squareMetre = Units.metre * Units.metre
        val thousandSquareMetres = squareMetre.prefixed(SiPrefix.kilo)
        val km = Units.metre.prefixed(SiPrefix.kilo)
        assertEquals("k(m·m)", thousandSquareMetres.symbol)
        assertEquals(Rational.of(1, 1000), thousandSquareMetres.exact(1).inUnit(km * km))
    }

    @Test
    fun prefixOnApproximateUnitPreservesItsPrecision() {
        val approximate = LinearUnit<Length>("x", 1.25)
        val milliX = approximate.prefixed(SiPrefix.milli)
        assertFailsWith<IllegalArgumentException> { milliX.exact(1) }
        assertEquals(1.25, milliX(1000).inUnit(Units.metre), 1e-12)
    }
}
