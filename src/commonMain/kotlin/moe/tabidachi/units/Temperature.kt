package moe.tabidachi.units

/** The dimension of a temperature interval. */
sealed interface TemperatureDifference : Dimension

typealias TemperatureDelta = Quantity<TemperatureDifference>

/**
 * An absolute temperature scale. [absoluteZero] is the reading at zero kelvin,
 * and [degreesPerKelvin] is the size of a one-kelvin rise in this scale.
 */
class TemperatureScale internal constructor(
    val symbol: String,
    val degreesPerKelvin: Double,
    val absoluteZero: Double,
    /** Unit for intervals measured on this scale. */
    val delta: LinearUnit<TemperatureDifference>,
) {
    constructor(symbol: String, degreesPerKelvin: Double, absoluteZero: Double) : this(
        symbol, degreesPerKelvin, absoluteZero,
        LinearUnit<TemperatureDifference>("Δ$symbol", 1.0 / degreesPerKelvin),
    )

    init {
        require(symbol.isNotBlank()) { "A temperature scale needs a symbol" }
        require(degreesPerKelvin.isFinite() && degreesPerKelvin > 0.0) {
            "Degrees per kelvin must be positive and finite"
        }
        require(absoluteZero.isFinite()) { "Absolute zero must be finite" }
    }

    operator fun invoke(value: Number): Temperature {
        val reading = value.toDouble()
        require(reading.isFinite() && reading >= absoluteZero) {
            "Temperature must be finite and at or above absolute zero"
        }
        return Temperature((reading - absoluteZero) / degreesPerKelvin, this)
    }

    internal fun readingAt(kelvins: Double): Double {
        val result = kelvins * degreesPerKelvin + absoluteZero
        require(result.isFinite()) { "Temperature exceeds the Double range in $symbol" }
        return result
    }
}

object TemperatureUnits {
    val kelvin = TemperatureScale("K", 1.0, 0.0, LinearUnit("ΔK", 1L))
    val celsius = TemperatureScale("°C", 1.0, -273.15, LinearUnit("Δ°C", 1L))
    val fahrenheit = TemperatureScale("°F", 1.8, -459.67, LinearUnit("Δ°F", 5L, 9L))
}

/** An absolute temperature. Subtracting two temperatures yields a signed interval. */
class Temperature internal constructor(kelvins: Double, val unit: TemperatureScale) : Comparable<Temperature> {
    // Normalize signed zero so equality, ordering and hashing agree at absolute zero.
    private val kelvins = if (kelvins == 0.0) 0.0 else kelvins

    init {
        require(kelvins.isFinite() && kelvins >= 0.0) {
            "Temperature must be finite and at or above absolute zero"
        }
        unit.readingAt(kelvins)
    }

    val value: Double get() = inUnit(unit)

    fun inUnit(target: TemperatureScale): Double = target.readingAt(kelvins)

    fun convertTo(target: TemperatureScale): Temperature = Temperature(kelvins, target)

    operator fun plus(delta: TemperatureDelta): Temperature =
        Temperature(kelvins + delta.baseValue, unit)

    operator fun minus(delta: TemperatureDelta): Temperature =
        Temperature(kelvins - delta.baseValue, unit)

    operator fun minus(other: Temperature): TemperatureDelta =
        TemperatureUnits.kelvin.delta(kelvins - other.kelvins)

    override fun compareTo(other: Temperature): Int = kelvins.compareTo(other.kelvins)
    override fun equals(other: Any?): Boolean = other is Temperature && kelvins == other.kelvins
    override fun hashCode(): Int = kelvins.hashCode()
    override fun toString(): String = "$value ${unit.symbol}"
}

operator fun TemperatureDelta.plus(temperature: Temperature): Temperature = temperature + this

val Number.kelvin: Temperature get() = TemperatureUnits.kelvin(this)
val Number.degC: Temperature get() = TemperatureUnits.celsius(this)
val Number.degF: Temperature get() = TemperatureUnits.fahrenheit(this)

val Number.deltaK: TemperatureDelta get() = TemperatureUnits.kelvin.delta(this)
val Number.deltaDegC: TemperatureDelta get() = TemperatureUnits.celsius.delta(this)
val Number.deltaDegF: TemperatureDelta get() = TemperatureUnits.fahrenheit.delta(this)
