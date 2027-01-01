package com.example.util

import kotlin.math.abs
import kotlin.math.roundToLong

object PersianFormat {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else if (ch == '.') {
                sb.append('٫')
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun integer(value: Long): String {
        val neg = value < 0
        val raw = abs(value).toString()
        val sb = StringBuilder()
        var count = 0
        for (i in raw.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0) {
                sb.append('٬')
            }
            sb.append(persianDigits[raw[i] - '0'])
            count++
        }
        if (neg) sb.append('−')
        return sb.reverse().toString()
    }

    fun integer(value: Int): String = integer(value.toLong())

    fun compactToman(value: Long): String {
        val neg = if (value < 0) "−" else ""
        val absVal = abs(value)
        return when {
            absVal >= 1_000_000_000_000L -> {
                val t = absVal / 1_000_000_000_000.0
                "$neg${toPersianDigits(String.format(java.util.Locale.US, "%.1f", t))} همت"
            }
            absVal >= 1_000_000_000L -> {
                val b = absVal / 1_000_000_000.0
                "$neg${toPersianDigits(String.format(java.util.Locale.US, "%.1f", b))} میلیارد"
            }
            absVal >= 1_000_000L -> {
                val m = absVal / 1_000_000.0
                "$neg${toPersianDigits(String.format(java.util.Locale.US, "%.1f", m))} میلیون"
            }
            absVal >= 10_000L -> {
                val k = absVal / 1_000.0
                "$neg${toPersianDigits(String.format(java.util.Locale.US, "%.0f", k))} هزار"
            }
            else -> "$neg${integer(absVal)}"
        }
    }

    fun toman(value: Long): String = "${integer(value)} تومان"

    fun compactTomanFull(value: Long): String = "${compactToman(value)} تومان"

    fun tons(value: Double): String {
        return if (value >= 100.0) {
            "${integer(value.roundToLong())} تن"
        } else {
            "${toPersianDigits(String.format(java.util.Locale.US, "%.1f", value))} تن"
        }
    }

    fun percent(value: Int): String = "${integer(value)}٪"

    fun decimal(value: Double, digits: Int = 1): String =
        toPersianDigits(String.format(java.util.Locale.US, "%.${digits}f", value))

    fun timer(seconds: Int): String {
        val s = seconds.coerceAtLeast(0)
        val m = s / 60
        val rem = s % 60
        val mStr = m.toString().padStart(2, '0')
        val sStr = rem.toString().padStart(2, '0')
        return toPersianDigits("$mStr:$sStr")
    }
}
