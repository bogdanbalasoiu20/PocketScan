package com.example.pocketscan.domain.utils

import java.time.LocalDate
import java.time.ZoneId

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
}
