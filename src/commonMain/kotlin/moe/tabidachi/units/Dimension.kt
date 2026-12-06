package moe.tabidachi.units

/** Implement this interface to introduce a distinct physical or domain-specific quantity. */
interface Dimension

sealed interface Length : Dimension
sealed interface Mass : Dimension
sealed interface Time : Dimension
sealed interface Current : Dimension
sealed interface Amount : Dimension
sealed interface LuminousIntensity : Dimension
sealed interface Angle : Dimension
sealed interface Information : Dimension
sealed interface Dimensionless : Dimension

/** Structural types also allow applications to define units outside the built-in catalog. */
sealed interface Product<A : Dimension, B : Dimension> : Dimension
sealed interface Quotient<A : Dimension, B : Dimension> : Dimension

typealias Area = Product<Length, Length>
typealias Volume = Product<Area, Length>
typealias Speed = Quotient<Length, Time>
typealias Acceleration = Quotient<Speed, Time>
typealias Force = Product<Mass, Acceleration>
typealias Pressure = Quotient<Force, Area>
typealias Energy = Product<Force, Length>
typealias Power = Quotient<Energy, Time>
typealias Voltage = Quotient<Power, Current>
typealias Resistance = Quotient<Voltage, Current>
typealias Charge = Product<Current, Time>
typealias Frequency = Quotient<Dimensionless, Time>
typealias Density = Quotient<Mass, Volume>
