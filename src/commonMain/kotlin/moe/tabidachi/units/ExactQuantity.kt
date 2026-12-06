package moe.tabidachi.units

/** Exact arithmetic for quantities whose units have a rational conversion factor. */
class ExactQuantity<D : Dimension> @PublishedApi internal constructor(
    val baseValue: Rational,
    val unit: LinearUnit<D>,
) : Comparable<ExactQuantity<D>> {
    val value: Rational get() = inUnit(unit)

    fun inUnit(target: LinearUnit<D>): Rational = baseValue / target.requireExactScale()
    fun convertTo(target: LinearUnit<D>): ExactQuantity<D> {
        target.requireExactScale()
        return ExactQuantity(baseValue, target)
    }

    fun approximate(): Quantity<D> = Quantity(baseValue.toDouble(), unit)

    operator fun plus(other: ExactQuantity<D>): ExactQuantity<D> = ExactQuantity(baseValue + other.baseValue, unit)
    operator fun minus(other: ExactQuantity<D>): ExactQuantity<D> = ExactQuantity(baseValue - other.baseValue, unit)
    operator fun unaryMinus(): ExactQuantity<D> = ExactQuantity(-baseValue, unit)
    operator fun times(factor: Rational): ExactQuantity<D> = ExactQuantity(baseValue * factor, unit)
    operator fun div(divisor: Rational): ExactQuantity<D> = ExactQuantity(baseValue / divisor, unit)
    operator fun times(factor: Long): ExactQuantity<D> = this * Rational.of(factor)
    operator fun div(divisor: Long): ExactQuantity<D> = this / Rational.of(divisor)
    fun ratioTo(other: ExactQuantity<D>): Rational = baseValue / other.baseValue

    override fun compareTo(other: ExactQuantity<D>): Int = baseValue.compareTo(other.baseValue)
    override fun equals(other: Any?): Boolean =
        other is ExactQuantity<*> && unit.dimension == other.unit.dimension && baseValue == other.baseValue
    override fun hashCode(): Int = 31 * unit.dimension.hashCode() + baseValue.hashCode()
    override fun toString(): String = "$value ${unit.symbol}"
}

private fun LinearUnit<*>.requireExactScale(): Rational =
    requireNotNull(exactScale) { "Unit '$symbol' has no exact rational conversion factor" }

fun <D : Dimension> LinearUnit<D>.exact(amount: Rational): ExactQuantity<D> =
    ExactQuantity(amount * requireExactScale(), this)

fun <D : Dimension> LinearUnit<D>.exact(numerator: Long, denominator: Long = 1): ExactQuantity<D> =
    exact(Rational.of(numerator, denominator))

fun <D : Dimension> LinearUnit<D>.exact(amount: String): ExactQuantity<D> = exact(Rational.parse(amount))

inline operator fun <reified A : Dimension, reified B : Dimension> ExactQuantity<A>.times(
    other: ExactQuantity<B>,
): ExactQuantity<Product<A, B>> = ExactQuantity(baseValue * other.baseValue, unit * other.unit)

inline operator fun <reified A : Dimension, reified B : Dimension> ExactQuantity<A>.div(
    other: ExactQuantity<B>,
): ExactQuantity<Quotient<A, B>> = ExactQuantity(baseValue / other.baseValue, unit / other.unit)

fun <D : Dimension> ExactQuantity<*>.checkedTo(target: LinearUnit<D>): ExactQuantity<D> {
    require(unit.isCompatibleWith(target)) { "Cannot convert ${unit.symbol} to ${target.symbol}" }
    target.requireExactScale()
    return ExactQuantity(baseValue, target)
}
