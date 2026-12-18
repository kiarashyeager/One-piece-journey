package com.example.util

import java.util.Calendar
import java.util.TimeZone

/**
 * Pure Kotlin Jalali (Solar Hijri / Persian) calendar engine with exact Gregorian <-> Jalali
 * conversions and epochDay (days since 1970-01-01) arithmetic.
 */
data class JalaliDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<JalaliDate> {

    override fun compareTo(other: JalaliDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    fun toEpochDay(): Long = JalaliCalendar.jalaliToEpochDay(year, month, day)

    /**
     * Returns Persian weekday index:
     * 0 = شنبه, 1 = یکشنبه, 2 = دوشنبه, 3 = سه‌شنبه, 4 = چهارشنبه, 5 = پنج‌شنبه, 6 = جمعه
     */
    fun persianDayOfWeek(): Int = JalaliCalendar.persianDayOfWeek(toEpochDay())

    fun dayOfWeekName(): String = JalaliCalendar.weekdayNames[persianDayOfWeek()]

    fun monthName(): String = JalaliCalendar.monthNames[(month - 1).coerceIn(0, 11)]

    fun formatShort(): String {
        val y = toPersianDigits(year)
        val m = toPersianDigits(month.toString().padStart(2, '0'))
        val d = toPersianDigits(day.toString().padStart(2, '0'))
        return "$y/$m/$d"
    }

    fun formatFull(): String {
        return "${dayOfWeekName()}، ${toPersianDigits(day)} ${monthName()} ${toPersianDigits(year)}"
    }

    fun formatDayMonth(): String {
        return "${toPersianDigits(day)} ${monthName()}"
    }

    fun toIsoKey(): String {
        val m = month.toString().padStart(2, '0')
        val d = day.toString().padStart(2, '0')
        return "$year-$m-$d"
    }

    fun plusDays(days: Int): JalaliDate = JalaliCalendar.fromEpochDay(toEpochDay() + days)

    fun plusYears(deltaYears: Int): JalaliDate {
        val newYear = (year + deltaYears).coerceAtLeast(1)
        val maxDay = JalaliCalendar.daysInMonth(newYear, month)
        return JalaliDate(newYear, month, day.coerceAtMost(maxDay))
    }

    fun plusMonths(deltaMonths: Int): JalaliDate {
        var totalMonths = year * 12 + (month - 1) + deltaMonths
        if (totalMonths < 0) totalMonths = 0
        val newYear = totalMonths / 12
        val newMonth = (totalMonths % 12) + 1
        val maxDay = JalaliCalendar.daysInMonth(newYear, newMonth)
        return JalaliDate(newYear, month = newMonth, day = day.coerceAtMost(maxDay))
    }
}

object JalaliCalendar {

    val monthNames = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    val weekdayNames = listOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه"
    )

    val weekdayShortNames = listOf(
        "ش", "ی", "د", "س", "چ", "پ", "ج"
    )

    fun todayEpochDay(timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(timeZone)
        return gregorianToEpochDay(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun today(timeZone: TimeZone = TimeZone.getDefault()): JalaliDate =
        fromEpochDay(todayEpochDay(timeZone))

    fun fromTimestampMillis(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): JalaliDate {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = epochMs
        }
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun fromEpochDay(epochDay: Long): JalaliDate {
        val (gy, gm, gd) = epochDayToGregorian(epochDay)
        return gregorianToJalali(gy, gm, gd)
    }

    fun jalaliToEpochDay(jy: Int, jm: Int, jd: Int): Long {
        val (gy, gm, gd) = jalaliToGregorian(jy, jm, jd)
        return gregorianToEpochDay(gy, gm, gd)
    }

    /**
     * 1970-01-01 was Thursday (پنج‌شنبه = index 5 in Sat=0..Fri=6).
     */
    fun persianDayOfWeek(epochDay: Long): Int {
        val mod = ((epochDay + 5L) % 7L + 7L) % 7L
        return mod.toInt()
    }

    fun isJalaliLeapYear(jy: Int): Boolean {
        val (_, _, _) = jalaliToGregorian(jy, 12, 29)
        val nextDay = jalaliToEpochDay(jy, 12, 29) + 1
        val nextJalali = fromEpochDay(nextDay)
        return nextJalali.year == jy && nextJalali.month == 12 && nextJalali.day == 30
    }

    fun daysInMonth(jy: Int, jm: Int): Int {
        return when {
            jm <= 6 -> 31
            jm <= 11 -> 30
            isJalaliLeapYear(jy) -> 30
            else -> 29
        }
    }

    fun parseIsoKey(key: String): JalaliDate? {
        val parts = key.split("-", "/")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        return JalaliDate(y, m, d.coerceAtMost(daysInMonth(y, m)))
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return JalaliDate(jy, jm, jd)
    }

    fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
        val jyAdj = jy + 1595
        var days = -355668 + (365 * jyAdj) + ((jyAdj / 33) * 8) + (((jyAdj % 33) + 3) / 4) + jd +
            if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30) + 186
        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            gy += 100 * (--days / 36524)
            days %= 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }
        var gd = days + 1
        val salA = intArrayOf(
            0, 31,
            if ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)) 29 else 28,
            31, 30, 31, 30, 31, 31, 30, 31, 30, 31
        )
        var gm = 0
        while (gm < 13 && gd > salA[gm]) {
            gd -= salA[gm]
            gm++
        }
        return Triple(gy, gm, gd)
    }

    // Howard Hinnant civil-from-days / days-from-civil algorithm
    fun gregorianToEpochDay(y: Int, m: Int, d: Int): Long {
        val yr = y - if (m <= 2) 1 else 0
        val era = (if (yr >= 0) yr else yr - 399) / 400
        val yoe = yr - era * 400
        val doy = (153 * (m + if (m > 2) -3 else 9) + 2) / 5 + d - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097L + doe - 719468L
    }

    fun epochDayToGregorian(z: Long): Triple<Int, Int, Int> {
        val shifted = z + 719468L
        val era = (if (shifted >= 0) shifted else shifted - 146096L) / 146097L
        val doe = shifted - era * 146097L
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val y = (yoe + era * 400).toInt()
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = (doy - (153 * mp + 2) / 5 + 1).toInt()
        val m = (mp + if (mp < 10) 3 else -9).toInt()
        val finalY = y + if (m <= 2) 1 else 0
        return Triple(finalY, m, d)
    }
}
