package moe.tabidachi.units

import kotlin.reflect.KType
import kotlin.reflect.typeOf

/** Scale is the size of one unit in the dimension's coherent base units. */
class LinearUnit<D : Dimension> @PublishedApi internal constructor(
    val symbol: String,
    val scale: Double,
    val exactScale: Rational?,
    val dimension: KType,
) {
    init {
        require(symbol.isNotBlank()) { "A unit needs a symbol" }
        require(scale.isFinite() && scale > 0.0) { "Scale must be positive and finite" }
    }

    operator fun invoke(value: Number): Quantity<D> = Quantity(value.toDouble() * scale, this)

    /** A unit defined as an exact multiple of this unit inherits its precision. */
    fun scaled(symbol: String, numerator: Long, denominator: Long = 1): LinearUnit<D> {
        return scaled(symbol, Rational.of(numerator, denominator))
    }

    fun scaled(symbol: String, factor: Rational): LinearUnit<D> {
        val exact = exactScale?.times(factor)
        return LinearUnit(symbol, exact?.toDouble() ?: (scale * factor.toDouble()), exact, dimension)
    }

    override fun toString(): String = symbol
}

/** Use a floating-point scale for measured or irrational conversion factors. */
@Suppress("FunctionName")
inline fun <reified D : Dimension> LinearUnit(symbol: String, scale: Double): LinearUnit<D> =
    LinearUnit(symbol, scale, null, typeOf<D>())

@Suppress("FunctionName")
inline fun <reified D : Dimension> LinearUnit(
    symbol: String, numerator: Long, denominator: Long = 1,
): LinearUnit<D> {
    return LinearUnit(symbol, Rational.of(numerator, denominator))
}

@Suppress("FunctionName")
inline fun <reified D : Dimension> LinearUnit(symbol: String, scale: Rational): LinearUnit<D> =
    LinearUnit(symbol, scale.toDouble(), scale, typeOf<D>())

@PublishedApi
internal fun LinearUnit<*>.asFactor(): String =
    if ('/' in symbol || '·' in symbol) "($symbol)" else symbol

inline operator fun <reified A : Dimension, reified B : Dimension> LinearUnit<A>.times(
    other: LinearUnit<B>,
): LinearUnit<Product<A, B>> = combinedUnit(this, other, typeOf<Product<A, B>>(), false)

inline operator fun <reified A : Dimension, reified B : Dimension> LinearUnit<A>.div(
    other: LinearUnit<B>,
): LinearUnit<Quotient<A, B>> = combinedUnit(this, other, typeOf<Quotient<A, B>>(), true)
