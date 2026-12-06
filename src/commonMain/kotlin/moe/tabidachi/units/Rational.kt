package moe.tabidachi.units

import com.ionspin.kotlin.bignum.integer.BigInteger

/** Reduced arbitrary-precision fraction with a positive denominator. */
class Rational private constructor(
    private val numerator: BigInteger,
    private val denominator: BigInteger,
) : Comparable<Rational> {
    companion object {
        private val integer = Regex("[+-]?[0-9]+")
        private val decimal = Regex("[+-]?[0-9]+\\.[0-9]+")

        fun of(numerator: Long, denominator: Long = 1): Rational =
            reduced(BigInteger.fromLong(numerator), BigInteger.fromLong(denominator))

        /** Read a signed integer, a finite decimal such as "-0.25", or a fraction such as "1/3". */
        fun parse(text: String): Rational {
            val value = text.trim()
            val slash = value.indexOf('/')
            if (slash >= 0) {
                return reduced(parseInteger(value.substring(0, slash)), parseInteger(value.substring(slash + 1)))
            }
            if (decimal.matches(value)) {
                val digits = value.length - value.indexOf('.') - 1
                return reduced(parseInteger(value.replace(".", "")), BigInteger.TEN.pow(digits))
            }
            return reduced(parseInteger(value), BigInteger.ONE)
        }

        private fun parseInteger(text: String): BigInteger {
            require(integer.matches(text)) { "Expected a signed integer, got '$text'" }
            return BigInteger.parseString(text.removePrefix("+"), 10)
        }

        private fun reduced(n: BigInteger, d: BigInteger): Rational {
            require(d != BigInteger.ZERO) { "Denominator must be nonzero" }
            if (n == BigInteger.ZERO) return Rational(BigInteger.ZERO, BigInteger.ONE)
            val gcd = n.abs().gcd(d.abs())
            val divisor = if (d < BigInteger.ZERO) -gcd else gcd
            return Rational(n / divisor, d / divisor)
        }
    }

    operator fun plus(other: Rational): Rational =
        reduced(numerator * other.denominator + other.numerator * denominator, denominator * other.denominator)

    operator fun minus(other: Rational): Rational = this + (-other)
    operator fun unaryMinus(): Rational = Rational(-numerator, denominator)
    operator fun times(other: Rational): Rational = reduced(numerator * other.numerator, denominator * other.denominator)
    operator fun div(other: Rational): Rational = reduced(numerator * other.denominator, denominator * other.numerator)
    override fun compareTo(other: Rational): Int = (numerator * other.denominator).compareTo(other.numerator * denominator)

    /** Convert with one rounding step using IEEE 754 round-to-nearest, ties-to-even. */
    fun toDouble(): Double {
        if (numerator == BigInteger.ZERO) return 0.0
        val sign = if (numerator < BigInteger.ZERO) Long.MIN_VALUE else 0L
        val magnitude = numerator.abs()
        var exponent = magnitude.bitLength() - denominator.bitLength()
        if (exponent > 1024) return Double.fromBits(sign or Double.POSITIVE_INFINITY.toBits())
        if (exponent < -1075) return Double.fromBits(sign)

        // bitLength gives one of two possible exponents. Compare the ratio to 2^exponent.
        val belowPower = if (exponent >= 0) {
            magnitude < (denominator shl exponent)
        } else {
            (magnitude shl -exponent) < denominator
        }
        if (belowPower) exponent--
        if (exponent > 1023) return Double.fromBits(sign or Double.POSITIVE_INFINITY.toBits())

        // Subnormals keep the same 2^-1074 quantum across the entire subnormal range.
        val shift = 52 - maxOf(exponent, -1022)
        val dividend = if (shift >= 0) magnitude shl shift else magnitude
        val divisor = if (shift < 0) denominator shl -shift else denominator
        val (whole, remainder) = dividend.divideAndRemainder(divisor)
        var significand = whole.longValue(true)
        val halfway = (remainder shl 1).compareTo(divisor)
        if (halfway > 0 || (halfway == 0 && significand and 1L == 1L)) significand++

        // Adding the significand also carries a rounded 2^53 into the next exponent.
        val exponentBits = if (exponent < -1022) 0L else (exponent + 1022).toLong() shl 52
        return Double.fromBits(sign or (exponentBits + significand))
    }

    override fun equals(other: Any?): Boolean =
        other is Rational && numerator == other.numerator && denominator == other.denominator

    override fun hashCode(): Int = 31 * numerator.hashCode() + denominator.hashCode()
    override fun toString(): String = if (denominator == BigInteger.ONE) "$numerator" else "$numerator/$denominator"
}
