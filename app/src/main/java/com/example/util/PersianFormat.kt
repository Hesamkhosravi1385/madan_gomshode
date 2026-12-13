package com.example.util

private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun String.toPersianDigits(): String {
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') {
            sb.append(PERSIAN_DIGITS[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun Int.toPersianDigits(): String = toString().toPersianDigits()

fun Int.formatPersianNumber(): String {
    val raw = toString()
    val negative = raw.startsWith("-")
    val digits = if (negative) raw.substring(1) else raw
    val grouped = StringBuilder()
    for (i in digits.indices) {
        val posFromRight = digits.length - i
        if (i > 0 && posFromRight % 3 == 0) {
            grouped.append('٬')
        }
        grouped.append(digits[i])
    }
    val prefix = if (negative) "−" else ""
    return (prefix + grouped.toString()).toPersianDigits()
}

fun Int.formatToman(): String = "${formatPersianNumber()} تومان"
