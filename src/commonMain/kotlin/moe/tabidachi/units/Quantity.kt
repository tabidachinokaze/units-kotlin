package moe.tabidachi.units

import kotlin.math.abs

/** Immutable physical amount. Conversion changes the display unit and preserves the base value. */
class Quantity<D : Dimension> @PublishedApi internal constructor(
    val baseValue: Double,
    val unit: LinearUnit<D>,
) : Comparable<Quantity<D>> {
    init {
        require(baseValue.isFinite()) { "Quantity must be finite" }
        inUnit(unit)
    }

    val value: Double get() = inUnit(unit)
    fun inUnit(target: LinearUnit<D>): Double {
        val result = baseValue / target.scale
        require(result.isFinite()) { "Quantity exceeds the Double range in ${target.symbol}" }
        return result
    }
    fun convertTo(target: LinearUnit<D>): Quantity<D> = Quantity(baseValue, target)

    operator fun plus(other: Quantity<D>): Quantity<D> = Quantity(baseValue + other.baseValue, unit)
    operator fun minus(other: Quantity<D>): Quantity<D> = Quantity(baseValue - other.baseValue, unit)
    operator fun unaryMinus(): Quantity<D> = Quantity(-baseValue, unit)
    operator fun times(factor: Number): Quantity<D> = Quantity(baseValue * factor.toDouble(), unit)
    operator fun div(divisor: Number): Quantity<D> {
        val number = divisor.toDouble()
        require(number.isFinite() && number != 0.0) { "Divisor must be finite and nonzero" }
        return Quantity(baseValue / number, unit)
    }

    fun ratioTo(other: Quantity<D>): Double {
        require(other.baseValue != 0.0) { "Division by zero quantity" }
        return baseValue / other.baseValue
    }

    /** Express tolerance as a quantity, e.g. a millimetre for a length comparison. */
    fun isCloseTo(other: Quantity<D>, tolerance: Quantity<D>): Boolean {
        require(tolerance.baseValue >= 0.0) { "Tolerance must be nonnegative" }
        return abs(baseValue - other.baseValue) <= tolerance.baseValue
    }

    override fun compareTo(other: Quantity<D>): Int = when {
        baseValue == other.baseValue -> 0
        else -> baseValue.compareTo(other.baseValue)
    }

    override fun equals(other: Any?): Boolean =
        other is Quantity<*> && unit.dimension == other.unit.dimension && baseValue == other.baseValue

    override fun hashCode(): Int =
        31 * unit.dimension.hashCode() + (if (baseValue == 0.0) 0.0 else baseValue).hashCode()

    override fun toString(): String = "$value ${unit.symbol}"
}

operator fun <D : Dimension> Number.times(quantity: Quantity<D>): Quantity<D> = quantity * this
operator fun <D : Dimension> Number.times(unit: LinearUnit<D>): Quantity<D> = unit(this)

inline operator fun <reified A : Dimension, reified B : Dimension> Quantity<A>.times(
    other: Quantity<B>,
): Quantity<Product<A, B>> = Quantity(baseValue * other.baseValue, unit * other.unit)

inline operator fun <reified A : Dimension, reified B : Dimension> Quantity<A>.div(
    other: Quantity<B>,
): Quantity<Quotient<A, B>> {
    require(other.baseValue != 0.0) { "Division by zero quantity" }
    return Quantity(baseValue / other.baseValue, unit / other.unit)
}
