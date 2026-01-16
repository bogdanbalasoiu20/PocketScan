package com.example.pocketscan.domain.utils

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId


data class YearMonthKey(
    val year: Int,
    val month: Int
)
object DateRangeUtils {

    fun monthRange(year: Int, month: Int): Pair<Long, Long> {
        val startDate = LocalDate.of(year, month, 1)

        val start = startDate
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val end = startDate
            .plusMonths(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        return start to end
    }

    fun lastMonthsStart(months: Int): Long {
        return LocalDate.now()
            .minusMonths(months.toLong())
            .withDayOfMonth(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    fun lastNMonths(months: Int): List<YearMonthKey> {
        val now = YearMonth.now()

        return (months - 1 downTo 0).map {
            val ym = now.minusMonths(it.toLong())
            YearMonthKey(
                year = ym.year,
                month = ym.monthValue
            )
        }
    }
}
