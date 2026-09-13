package com.example.hesabyar.util

import java.util.*

object JalaliCalendarHelper {
    class JalaliDate(val year: Int, val month: Int, val day: Int) {
        override fun toString(): String = "$year/${month.toString().padStart(2, '0')}/${day.toString().padStart(2, '0')}"

        fun getMonthName(): String {
            val isEnglish = Locale.getDefault().language == "en"
            return when (month) {
                1 -> if (isEnglish) "Farvardin" else "فروردین"
                2 -> if (isEnglish) "Ordibehesht" else "اردیبهشت"
                3 -> if (isEnglish) "Khordad" else "خرداد"
                4 -> if (isEnglish) "Tir" else "تیر"
                5 -> if (isEnglish) "Mordad" else "مرداد"
                6 -> if (isEnglish) "Shahrivar" else "شهریور"
                7 -> if (isEnglish) "Mehr" else "مهر"
                8 -> if (isEnglish) "Aban" else "آبان"
                9 -> if (isEnglish) "Azar" else "آذر"
                10 -> if (isEnglish) "Dey" else "دی"
                11 -> if (isEnglish) "Bahman" else "بهمن"
                12 -> if (isEnglish) "Esfand" else "اسفند"
                else -> ""
            }
        }

        fun formatFull(): String = "$day ${getMonthName()} $year"
    }

    fun fromGregorian(dateInMillis: Long): JalaliDate {
        return fromGregorian(Date(dateInMillis))
    }

    fun fromGregorian(date: Date): JalaliDate {
        val calendar = Calendar.getInstance()
        calendar.time = date
        return fromGregorian(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun fromGregorian(gy: Int, gm: Int, gd: Int): JalaliDate {
        val g_d_m = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + g_d_m[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += ((days - 1) / 365)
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

    fun toGregorian(jy: Int, jm: Int, jd: Int): Long {
        val j_np = jy + 1595
        var days = -355668 + (365 * j_np) + (j_np / 33) * 8 + ((j_np % 33) + 3) / 4 + jd + (if (jm < 7) (jm - 1) * 31 else (jm - 7) * 30 + 186)
        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            days--
            gy += 100 * (days / 36524)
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
        val g_d_m = intArrayOf(0, 31, if ((gy % 4 == 0 && gy % 100 != 0) || gy % 400 == 0) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gm = 0
        while (gm < 13 && gd > g_d_m[gm]) {
            gd -= g_d_m[gm]
            gm++
        }
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(gy, gm - 1, gd, 12, 0, 0)
        return cal.timeInMillis
    }

    fun isJalaliLeapYear(jy: Int): Boolean {
        val remainder = jy % 33
        return remainder == 1 || remainder == 5 || remainder == 9 || remainder == 13 || remainder == 17 || remainder == 22 || remainder == 26 || remainder == 30
    }

    fun getDaysInJalaliMonth(jy: Int, jm: Int): Int {
        return when (jm) {
            in 1..6 -> 31
            in 7..11 -> 30
            12 -> if (isJalaliLeapYear(jy)) 30 else 29
            else -> 30
        }
    }

    fun getFirstDayOfWeek(jy: Int, jm: Int): Int {
        val timestamp = toGregorian(jy, jm, 1)
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        return cal.get(Calendar.DAY_OF_WEEK) % 7
    }

    fun getStartOfCurrentMonth(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
