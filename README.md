# units-kotlin

English · [简体中文](README.zh-CN.md)

A Kotlin Multiplatform library for calculations with physical quantities. Combine metric, British imperial and US customary units in the same expression. The Kotlin package is `moe.tabidachi.units`.

```kotlin
import moe.tabidachi.units.*

val height = 5.ft + 8.inches
val heightCm = height.inUnit(Units.centimetre)         // ≈ 172.72
val speed: Quantity<Speed> = 1.mi / 2.min
val mph = speed.inUnit(Units.milePerHour)              // ≈ 30
val distance = (speed * 10.min).convertTo(Units.mile) // ≈ 5 mi
val power = (12.V * 2.A).convertTo(Units.watt)        // 24 W
```

`inUnit(unit)` returns the numeric value. `convertTo(unit)` returns a quantity displayed in the requested unit. Addition and subtraction preserve the left operand's display unit. The dimension is part of the Kotlin type, so the compiler rejects both `1.m + 1.s` and `1.m.inUnit(Units.pound)`.

## Add the library to a project

When using a release from Maven Central, enable `mavenCentral()` in the consuming project's repositories. To use a local build, run `./gradlew publishToMavenLocal` in this repository and also enable `mavenLocal()` in the consuming project. Add the dependency to `commonMain`.

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("moe.tabidachi.units:units-kotlin:0.1.0")
        }
    }
}
```

The library targets JVM, Kotlin/JS (browser and Node.js), Linux x64, iOS arm64 and iOS simulator arm64. JVM artifacts target Java 8 bytecode. The project builds with Kotlin 2.5.0 and Gradle 9.9.3.

## Built-in units

| Category | Examples |
| --- | --- |
| SI base units and named derived units | Metre, kilogram, second, ampere, kelvin, mole and candela, plus newton, watt, volt, weber and lumen |
| Metric, imperial and US customary | Inch, foot, mile, nautical mile, acre, pound, pound-force, short ton, long ton, knot and psi |
| Volume | Litre, US liquid gallon, imperial gallon, and the corresponding pints and fluid ounces |
| Information and prefixes | bit, B, kB and KiB. SI prefixes span quecto to quetta and binary prefixes span kibi to quebi. |

`1.usGal` is approximately 3.78541 L and `1.impGal` is exactly 4.54609 L. Use `lb` for mass and `lbf` for force. The catalog includes [named units](src/commonMain/kotlin/moe/tabidachi/units/Catalog.kt) and [numeric extensions](src/commonMain/kotlin/moe/tabidachi/units/CatalogDsl.kt). The conversion factors draw on the [NIST conversion tables](https://www.nist.gov/pml/special-publication-811/nist-guide-si-appendix-b-conversion-factors/nist-guide-si-appendix-b8).

## Temperatures and intervals

```kotlin
val warmer = (20.degC + 18.deltaDegF).convertTo(TemperatureUnits.celsius)
val rise = (212.degF - 32.degF).inUnit(TemperatureUnits.kelvin.delta)
// warmer.value ≈ 30, rise ≈ 100
```

You can compare two temperatures or subtract them to get a signed interval. Adding or subtracting an interval shifts a temperature. The compiler rejects `1.degC + 2.degC`, and the library rejects temperatures below absolute zero. Use `TemperatureUnits.kelvin.delta` to express an interval in a compound unit such as joules per kelvin.

## Exact fractions

Numeric extensions use `Double`. Supply a tolerance when comparing measurements, for example `height.isCloseTo(172.72.cm, 1.mm)`. For exact ratios, `exact` preserves arbitrary-precision fractions through arithmetic and unit conversions.

```kotlin
val thirdOfFoot = Units.foot.exact(1, 3)
val inches = thirdOfFoot.inUnit(Units.inch) // exactly 4
val litres = Units.usGallon.exact(1).inUnit(Units.litre)
check(litres == Rational.parse("3.785411784"))
```

`exact("0.1")` reads an exact decimal from a string. Conversions based on π, such as degrees to radians, use floating-point quantities. Call `ExactQuantity.approximate()` to convert an exact quantity to a floating-point quantity. Rational arithmetic uses [Kotlin Multiplatform Bignum](https://github.com/ionspin/kotlin-multiplatform-bignum).

## Custom units and formulas

```kotlin
val hand = Units.inch.scaled("hand", 4)
val heightInHands = 16 * hand
val terawatt = Units.watt.prefixed(SiPrefix.tera)
val mebibyte = Units.byte.prefixed(BinaryPrefix.mebi)
val feetPerMinute = Units.foot / Units.minute
val airflowSpeed = feetPerMinute(120)
```

Define a new unit as an exact multiple of an existing unit, or implement `Dimension` to model a new kind of quantity. Multiplication and division produce `Product<A, B>` and `Quotient<A, B>` types. Common formulas simplify at compile time. Different operand orders or groupings can produce different Kotlin types. Use `checkedTo` to compare the base-dimension exponents at runtime before converting a rearranged formula.

```kotlin
val force = ((2.kg * 3.m) / (2.s * 3.s)).checkedTo(Units.newton)
// force.value == 1.0
```

## Run the tests

```sh
./gradlew jvmTest jsNodeTest
./gradlew jsBrowserTest
./gradlew linuxX64Test
./gradlew iosSimulatorArm64Test
```

## Publishing and license

The [publishing guide](PUBLISHING.md) explains how to verify and publish a release. The [Apache License 2.0](LICENSE) permits use, modification and redistribution under its terms.
