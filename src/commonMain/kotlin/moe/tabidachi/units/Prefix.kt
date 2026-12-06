package moe.tabidachi.units

import kotlin.math.abs

sealed interface UnitPrefix {
    val symbol: String
    val factor: Rational
}

/** Decimal SI prefixes, from 10⁻³⁰ to 10³⁰. */
enum class SiPrefix(override val symbol: String, val exponent: Int) : UnitPrefix {
    quecto("q", -30),
    ronto("r", -27),
    yocto("y", -24),
    zepto("z", -21),
    atto("a", -18),
    femto("f", -15),
    pico("p", -12),
    nano("n", -9),
    micro("µ", -6),
    milli("m", -3),
    centi("c", -2),
    deci("d", -1),
    deca("da", 1),
    hecto("h", 2),
    kilo("k", 3),
    mega("M", 6),
    giga("G", 9),
    tera("T", 12),
    peta("P", 15),
    exa("E", 18),
    zetta("Z", 21),
    yotta("Y", 24),
    ronna("R", 27),
    quetta("Q", 30);

    override val factor: Rational = run {
        val magnitude = "1" + "0".repeat(abs(exponent))
        Rational.parse(if (exponent < 0) "1/$magnitude" else magnitude)
    }
}

/** Binary prefixes from kibi (2¹⁰) through quebi (2¹⁰⁰), as defined by IEC 80000-13:2025. */
enum class BinaryPrefix(override val symbol: String, val exponent: Int) : UnitPrefix {
    kibi("Ki", 10),
    mebi("Mi", 20),
    gibi("Gi", 30),
    tebi("Ti", 40),
    pebi("Pi", 50),
    exbi("Ei", 60),
    zebi("Zi", 70),
    yobi("Yi", 80),
    robi("Ri", 90),
    quebi("Qi", 100);

    override val factor: Rational = run {
        val kibiFactor = Rational.of(1024)
        var magnitude = Rational.of(1)
        repeat(exponent / 10) { magnitude *= kibiFactor }
        magnitude
    }
}

/**
 * Scales the entire unit. To obtain square kilometres, prefix the metre before squaring it.
 * For SI prefixes on mass, apply the prefix to the gram.
 */
fun <D : Dimension> LinearUnit<D>.prefixed(prefix: UnitPrefix): LinearUnit<D> {
    val baseSymbol = if (symbol.all { it.isLetter() }) symbol else "($symbol)"
    return scaled(prefix.symbol + baseSymbol, prefix.factor)
}
