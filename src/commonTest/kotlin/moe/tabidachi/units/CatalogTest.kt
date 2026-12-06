package moe.tabidachi.units

import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class CatalogTest {
    @Test
    fun lengthAreaAndVolumeUseTheInternationalFoot() {
        assertEquals(0.3048, 1.ft.inUnit(Units.metre), 1e-15)
        assertEquals(12.0, 1.ft.inUnit(Units.inch), 1e-12)
        assertEquals(43_560.0, 1.acres.inUnit(Units.squareFoot), 1e-9)
        assertEquals(1_728.0, 1.ft3.inUnit(Units.cubicInch), 1e-10)
        assertEquals(1.0, 1.mi.convertTo(Units.kilometre).inUnit(Units.mile), 1e-14)
    }

    @Test
    fun usAndImperialLiquidUnitsHaveIndependentDefinitions() {
        assertEquals(3.785411784, 1.usGal.inUnit(Units.litre), 1e-12)
        assertEquals(4.54609, 1.impGal.inUnit(Units.litre), 1e-12)
        assertEquals(Rational.parse("3.785411784"), Units.usGallon.exact(1).inUnit(Units.litre))
        assertEquals(Rational.parse("4.54609"), Units.imperialGallon.exact(1).inUnit(Units.litre))
        assertEquals(16.0, 1.usPt.inUnit(Units.usFluidOunce), 1e-12)
        assertEquals(20.0, 1.impPt.inUnit(Units.imperialFluidOunce), 1e-12)
        assertEquals(48.0, 1.usCup.inUnit(Units.usTeaspoon), 1e-12)
        assertEquals(1.0, 1.impGal.convertTo(Units.usGallon).inUnit(Units.imperialGallon), 1e-14)
    }

    @Test
    fun poundMassAndPoundForceHaveDifferentPhysicalDefinitions() {
        assertEquals(0.45359237, 1.lb.inUnit(Units.kilogram), 1e-14)
        assertEquals(16.0, 1.lb.inUnit(Units.ounce), 1e-12)
        assertEquals(4.4482216152605, 1.lbf.inUnit(Units.newton), 1e-13)
        assertEquals(6_894.757293168, 1.psi.inUnit(Units.pascal), 1e-8)
    }

    @Test
    fun informationUsesBothDecimalAndBinaryPrefixes() {
        assertEquals(8.0, 1.bytes.inUnit(Units.bit))
        assertEquals(1_000.0, 1.kB.inUnit(Units.byte))
        assertEquals(1_024.0, 1.KiB.inUnit(Units.byte))
        assertEquals(8.0, 1.GiB.inUnit(Units.gibibit))
    }

    @Test
    fun engineeringUnitsConvertToTheirReferenceUnits() {
        assertEquals(10.0, 36.kmPerHour.inUnit(Units.metrePerSecond), 1e-12)
        assertEquals(0.44704, 1.mph.inUnit(Units.metrePerSecond), 1e-12)
        assertEquals(3_600_000.0, 1.kWh.inUnit(Units.joule))
        assertEquals(3.6, 1.mAh.inUnit(Units.coulomb), 1e-12)
        assertEquals(PI, 180.deg.inUnit(Units.radian), 1e-14)
        assertEquals(0.75, 75.percent.inUnit(Units.one), 1e-12)
    }

    @Test
    fun namedDerivedUnitsAgreeWithTheirConstituents() {
        assertEquals(1.0, 1.F.inUnit(Units.coulomb / Units.volt))
        assertEquals(1.0, 1.H.inUnit(Units.weber / Units.ampere))
        assertEquals(1.0, 1.lm.inUnit(Units.candela * Units.steradian))
        assertEquals(1.0, 1.lx.inUnit(Units.lumen / Units.squareMetre))
        assertEquals(1.0, 1.kat.inUnit(Units.mole / Units.second))
    }

    @Test
    fun radioactiveActivityAndDosesRetainTheirPhysicalMeaning() {
        assertNotEquals(Units.hertz.dimension, Units.becquerel.dimension)
        assertNotEquals(Units.gray.dimension, Units.sievert.dimension)
        assertEquals(1.0, 1.Gy.inUnit(Units.joule / Units.kilogram))
    }
}
