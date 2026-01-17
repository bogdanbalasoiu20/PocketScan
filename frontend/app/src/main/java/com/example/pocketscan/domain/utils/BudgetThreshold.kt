package com.example.pocketscan.domain.utils

enum class BudgetThreshold {
    NINETY,
    HUNDRED
}

object ThresholdDetector {

    fun detect(previous: Int, current: Int): Set<BudgetThreshold> {
        val events = mutableSetOf<BudgetThreshold>()

        if (previous < 90 && current >= 90) {
            events.add(BudgetThreshold.NINETY)
        }

        if (previous < 100 && current >= 100) {
            events.add(BudgetThreshold.HUNDRED)
        }

        return events
    }
}