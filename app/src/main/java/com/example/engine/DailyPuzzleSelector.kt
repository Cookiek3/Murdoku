package com.example.engine

import com.example.data.MurdokuRepository
import java.util.Calendar

data class DailyPuzzleInfo(
    val epochDay: Long,
    val puzzleNumber: Int,
    val dateLabelNl: String
)

object DailyPuzzleSelector {

    private val dutchMonths = listOf(
        "januari", "februari", "maart", "april", "mei", "juni",
        "juli", "augustus", "september", "oktober", "november", "december"
    )

    fun getTodayInfo(calendar: Calendar = Calendar.getInstance()): DailyPuzzleInfo {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val jdn = gregorianToJulianDay(year, month, day)
        return DailyPuzzleInfo(
            epochDay = jdn,
            puzzleNumber = puzzleNumberForDay(jdn),
            dateLabelNl = "$day ${dutchMonths[month - 1]} $year"
        )
    }

    /**
     * Deterministische bijectieve permutatie over 10000 puzzels (gcd(1093, 10000) == 1),
     * zodat elke dag voor alle spelers wereldwijd exact dezelfde unieke puzzel gekozen wordt.
     */
    fun puzzleNumberForDay(epochDay: Long): Int {
        val count = MurdokuRepository.BASE_PUZZLE_COUNT.toLong()
        val idx = ((epochDay * 1093L + 747L) % count + count) % count
        return idx.toInt() + 1
    }

    private fun gregorianToJulianDay(year: Int, month: Int, day: Int): Long {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day.toLong() + (153L * m + 2L) / 5L + 365L * y + y / 4L - y / 100L + y / 400L - 32045L
    }
}
