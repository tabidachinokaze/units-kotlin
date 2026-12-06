package moe.tabidachi.units

import kotlin.jvm.JvmName
import kotlin.reflect.KType
import kotlin.reflect.typeOf

/** Cancel the denominator in (A/B) × B. Also accepts differently scaled units of B. */
@JvmName("multiplyRateByDenominator")
inline operator fun <reified A : Dimension, B : Dimension> Quantity<Quotient<A, B>>.times(
    other: Quantity<B>,
): Quantity<A> = Quantity(baseValue * other.baseValue, combinedUnit(unit, other.unit, typeOf<A>(), false))

@JvmName("multiplyDenominatorByRate")
inline operator fun <reified A : Dimension, B : Dimension> Quantity<B>.times(
    other: Quantity<Quotient<A, B>>,
): Quantity<A> = other * this

@JvmName("divideProductByLastFactor")
inline operator fun <reified A : Dimension, B : Dimension> Quantity<Product<A, B>>.div(
    other: Quantity<B>,
): Quantity<A> {
    require(other.baseValue != 0.0) { "Division by zero quantity" }
    return Quantity(baseValue / other.baseValue, combinedUnit(unit, other.unit, typeOf<A>(), true))
}

@PublishedApi
internal fun <D : Dimension> combinedUnit(
    left: LinearUnit<*>, right: LinearUnit<*>, result: KType, divide: Boolean,
): LinearUnit<D> {
    val fraction = left.exactScale?.let { a -> right.exactScale?.let { b -> if (divide) a / b else a * b } }
    val scale = fraction?.toDouble() ?: if (divide) left.scale / right.scale else left.scale * right.scale
    val operator = if (divide) "/" else "·"
    return LinearUnit(left.asFactor() + operator + right.asFactor(), scale, fraction, result)
}

/** Common commuted products have the same static type in both orders. */
@JvmName("multiplyLengthByArea")
operator fun Quantity<Length>.times(other: Quantity<Area>): Quantity<Volume> = other * this

@JvmName("multiplyAccelerationByMass")
operator fun Quantity<Acceleration>.times(other: Quantity<Mass>): Quantity<Force> = other * this

@JvmName("multiplyLengthByForce")
operator fun Quantity<Length>.times(other: Quantity<Force>): Quantity<Energy> = other * this

@JvmName("multiplyTimeByCurrent")
operator fun Quantity<Time>.times(other: Quantity<Current>): Quantity<Charge> = other * this

@JvmName("divideVolumeByArea")
operator fun Quantity<Volume>.div(other: Quantity<Area>): Quantity<Length> {
    require(other.baseValue != 0.0) { "Division by zero quantity" }
    return Quantity(baseValue / other.baseValue, Units.metre)
}

/** Verify dimension exponents when a formula has a different product order or grouping. */
fun <D : Dimension> Quantity<*>.checkedTo(target: LinearUnit<D>): Quantity<D> {
    require(unit.isCompatibleWith(target)) { "Cannot convert ${unit.symbol} to ${target.symbol}" }
    return Quantity(baseValue, target)
}

fun LinearUnit<*>.isCompatibleWith(other: LinearUnit<*>): Boolean =
    dimension == other.dimension || dimension.exponents() == other.dimension.exponents()

private fun KType.exponents(): Map<KType, Int> {
    val powers = mutableMapOf<KType, Int>()
    fun visit(type: KType, exponent: Int) {
        when (type.classifier) {
            Dimensionless::class -> return
            Product::class, Quotient::class -> {
                val left = type.arguments[0].type
                val right = type.arguments[1].type
                if (left == null || right == null) {
                    powers[type] = (powers[type] ?: 0) + exponent
                    return
                }
                visit(left, exponent)
                visit(right, if (type.classifier == Quotient::class) -exponent else exponent)
            }
            else -> powers[type] = (powers[type] ?: 0) + exponent
        }
    }
    visit(this, 1)
    return powers.filterValues { it != 0 }
}
