package com.example.hesabyar.util

import java.util.*

object JalaliCalendarHelper {
    class JalaliDate(val year: Int, val month: Int, val day: Int) {
        override fun toString(): String = "$year/${month.toString().padStart(2, '0')}/${day.toString().padStart(2, '0')}"
        
        fun getMonthName(): String {
            return when (month) {
                1 -> "فروردین"
                2 -> "اردیبهشت"
                3 -> "خرداد"
                4 -> "تیر"
                5 -> "مرداد"
                6 -> "شهریور"
                7 -> "مهر"
                8 -> "آبان"
                9 -> "آذر"
                10 -> "دی"
                11 -> "بهمن"
                12 -> "اسفند"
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
        val march21 = Calendar.getInstance()
        march21.set(jy + 621, Calendar.MARCH, 21, 0, 0, 0)
        march21.set(Calendar.MILLISECOND, 0)
        
        val dayOffset = if (jm <= 6) (jm - 1) * 31 + jd - 1 else (jm - 7) * 30 + jd + 186 - 1
        march21.add(Calendar.DAY_OF_YEAR, dayOffset)
        return march21.timeInMillis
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
