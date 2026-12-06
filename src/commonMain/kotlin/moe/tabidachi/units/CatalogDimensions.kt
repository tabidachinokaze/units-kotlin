package moe.tabidachi.units

/** A decay rate counts radioactive transformations, and is distinct from a periodic frequency. */
public sealed interface Radioactivity : Dimension

/** A radiation-weighted dose has its own quantity type even though it shares J/kg with absorbed dose. */
public sealed interface EquivalentDose : Dimension

public typealias AbsorbedDose = Quotient<Energy, Mass>
public typealias SolidAngle = Product<Angle, Angle>
public typealias LuminousFlux = Product<LuminousIntensity, SolidAngle>
public typealias Illuminance = Quotient<LuminousFlux, Area>
public typealias Capacitance = Quotient<Charge, Voltage>
public typealias Conductance = Quotient<Current, Voltage>
public typealias MagneticFlux = Product<Voltage, Time>
public typealias MagneticFluxDensity = Quotient<MagneticFlux, Area>
public typealias Inductance = Quotient<MagneticFlux, Current>
public typealias CatalyticActivity = Quotient<Amount, Time>
