package com.antdm.compose.internal

/**
 * Minimal arbitrary-precision decimal (sign + digits + scale) supporting what
 * `@rc-component/mini-decimal` is used for by Stepper: parse, add, negate, compare, toFixed.
 */
class MiniDecimal private constructor(
    private val negative: Boolean,
    /** Unscaled magnitude digits, no leading zeros (except "0"). */
    private val digits: String,
    private val scale: Int,
) : Comparable<MiniDecimal> {

    val isZero get() = digits == "0"

    fun negate() = if (isZero) this else MiniDecimal(!negative, digits, scale)

    operator fun plus(o: MiniDecimal): MiniDecimal {
        val s = maxOf(scale, o.scale)
        val a = digits + "0".repeat(s - scale)
        val b = o.digits + "0".repeat(s - o.scale)
        return if (negative == o.negative) {
            of(negative, addMag(a, b), s)
        } else {
            val c = cmpMag(a, b)
            when {
                c == 0 -> ZERO
                c > 0 -> of(negative, subMag(a, b), s)
                else -> of(o.negative, subMag(b, a), s)
            }
        }
    }

    operator fun minus(o: MiniDecimal) = this + o.negate()

    override fun compareTo(other: MiniDecimal): Int {
        if (negative != other.negative) return if (negative) -1 else 1
        val s = maxOf(scale, other.scale)
        val c = cmpMag(digits + "0".repeat(s - scale), other.digits + "0".repeat(s - other.scale))
        return if (negative) -c else c
    }

    override fun equals(other: Any?) = other is MiniDecimal && compareTo(other) == 0
    override fun hashCode() = toString().hashCode()

    override fun toString(): String {
        val padded = digits.padStart(scale + 1, '0')
        val intPart = padded.substring(0, padded.length - scale)
        val frac = padded.substring(padded.length - scale).trimEnd('0')
        val body = if (frac.isEmpty()) intPart else "$intPart.$frac"
        return if (negative && !isZero) "-$body" else body
    }

    fun toDouble(): Double = toString().toDouble()

    /** Rounds half-up to [precision] fraction digits, padding with zeros (rc `toFixed`). */
    fun toFixed(precision: Int): String {
        var v = this
        if (scale > precision) {
            val drop = scale - precision
            val padded = digits.padStart(drop + 1, '0')
            val kept = padded.substring(0, padded.length - drop)
            val roundUp = padded[padded.length - drop] >= '5'
            val mag = if (roundUp) addMag(kept, "1") else kept
            v = of(negative, mag, precision)
        }
        val s = v.toString()
        if (precision <= 0) return s.substringBefore('.')
        val dot = s.indexOf('.')
        return if (dot < 0) s + "." + "0".repeat(precision) else s + "0".repeat(precision - (s.length - dot - 1))
    }

    companion object {
        val ZERO = MiniDecimal(false, "0", 0)

        private fun of(neg: Boolean, mag: String, scale: Int): MiniDecimal {
            var m = mag.trimStart('0').ifEmpty { "0" }
            var s = scale
            while (s > 0 && m.length > 1 && m.endsWith('0')) { m = m.dropLast(1); s-- }
            if (m == "0") s = 0
            return MiniDecimal(neg && m != "0", m, s)
        }

        /** Parses a decimal string; returns null when invalid (rc `isInvalidate`). */
        fun parse(text: String): MiniDecimal? {
            val t = text.trim()
            if (t.isEmpty()) return null
            val m = Regex("^([+-])?(\\d*)(?:\\.(\\d*))?(?:[eE]([+-]?\\d+))?$").find(t) ?: return null
            val neg = m.groupValues[1] == "-"
            val ip = m.groupValues[2]
            val fp = m.groupValues[3]
            if (ip.isEmpty() && fp.isEmpty()) return null
            var mag = ip + fp
            var scale = fp.length
            val exp = m.groupValues[4].takeIf { it.isNotEmpty() }?.toInt() ?: 0
            if (exp > 0) {
                if (exp >= scale) { mag += "0".repeat(exp - scale); scale = 0 } else scale -= exp
            } else if (exp < 0) scale += -exp
            return of(neg, mag, scale)
        }

        fun of(value: Double): MiniDecimal = parse(formatDouble(value)) ?: ZERO
        fun of(value: Long): MiniDecimal = parse(value.toString())!!

        private fun formatDouble(v: Double): String {
            if (v == v.toLong().toDouble() && kotlin.math.abs(v) < 1e15) return v.toLong().toString()
            return v.toString()
        }

        private fun addMag(a: String, b: String): String {
            val sb = StringBuilder()
            var i = a.length - 1; var j = b.length - 1; var carry = 0
            while (i >= 0 || j >= 0 || carry > 0) {
                val s = (if (i >= 0) a[i--] - '0' else 0) + (if (j >= 0) b[j--] - '0' else 0) + carry
                sb.append('0' + s % 10); carry = s / 10
            }
            return sb.reverse().toString()
        }

        /** a >= b */
        private fun subMag(a: String, b: String): String {
            val sb = StringBuilder()
            var i = a.length - 1; var j = b.length - 1; var borrow = 0
            while (i >= 0) {
                var s = (a[i--] - '0') - borrow - (if (j >= 0) b[j--] - '0' else 0)
                borrow = if (s < 0) { s += 10; 1 } else 0
                sb.append('0' + s)
            }
            return sb.reverse().toString().trimStart('0').ifEmpty { "0" }
        }

        private fun cmpMag(a0: String, b0: String): Int {
            val a = a0.trimStart('0'); val b = b0.trimStart('0')
            if (a.length != b.length) return a.length.compareTo(b.length)
            return a.compareTo(b)
        }
    }
}
