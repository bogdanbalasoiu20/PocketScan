package com.example.pocketscan.domain.utils

import java.time.LocalDate
import java.time.ZoneId

object MonthUtils {

    fun currentMonthRange(): Pair<Long, Long> {
        val zone = ZoneId.systemDefault()
        val now = LocalDate.now()

        val start = now.withDayOfMonth(1)
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()

        val end = now.plusMonths(1)
            .withDayOfMonth(1)
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli() - 1

        return start to end
    }
}