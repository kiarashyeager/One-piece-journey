package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun toPersianDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
        if (ch in '0'..'9') {
            sb.append(persianDigits[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun toPersianDigits(number: Int): String = toPersianDigits(number.toString())

fun toPersianDigits(number: Long): String = toPersianDigits(number.toString())

fun formatPersianNumber(number: Long): String {
    val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = '،'
    }
    val df = DecimalFormat("#,###", symbols)
    return toPersianDigits(df.format(number))
}

fun formatBerries(amount: Long): String {
    return "${formatPersianNumber(amount)} بلی"
}

fun formatPercent(value: Float): String {
    val clamped = value.coerceIn(0f, 100f)
    val rounded = ((clamped * 10).toInt()) / 10f
    val str = if (rounded % 1f == 0f) rounded.toInt().toString() else String.format(Locale.US, "%.1f", rounded)
    return "${toPersianDigits(str)}٪"
}

fun weekdayMaskContains(mask: Int, persianWeekdayIndex: Int): Boolean {
    return (mask and (1 shl persianWeekdayIndex)) != 0
}

fun toggleWeekdayMask(mask: Int, persianWeekdayIndex: Int): Int {
    return mask xor (1 shl persianWeekdayIndex)
}

fun formatWeekdaysMask(mask: Int): String {
    if (mask == ALL_WEEKDAYS_MASK) return "هر روز هفته"
    if (mask == 0) return "بدون روز مشخص"
    val selected = (0..6).filter { weekdayMaskContains(mask, it) }
        .map { JalaliCalendar.weekdayNames[it] }
    return selected.joinToString("، ")
}

fun formatSignedEpisodes(value: Int): String {
    return when {
        value > 0 -> "+${toPersianDigits(value)}"
        value < 0 -> "-${toPersianDigits(-value)}"
        else -> "۰"
    }
}

const val ALL_WEEKDAYS_MASK = 0b1111111 // 127
