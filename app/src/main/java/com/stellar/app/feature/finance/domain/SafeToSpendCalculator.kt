package com.stellar.app.feature.finance.domain

import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

object SafeToSpendCalculator {

    fun calculate(
        cycle: PaydayCycle,
        spentBeforeTodayIdr: Long,
        spentTodayIdr: Long,
        nowEpochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): SafeToSpendSnapshot {
        val today = Instant.ofEpochMilli(nowEpochMillis).atZone(zoneId).toLocalDate()
        val targetEndDate = Instant.ofEpochMilli(cycle.targetEndEpochMillis).atZone(zoneId).toLocalDate()
        val remainingDays = (ChronoUnit.DAYS.between(today, targetEndDate) + 1L)
            .coerceAtLeast(1L)
            .toInt()
        val safeSpentBeforeToday = spentBeforeTodayIdr.coerceAtLeast(0L)
        val safeSpentToday = spentTodayIdr.coerceAtLeast(0L)
        val totalCycleExpenseIdr = safeSpentBeforeToday + safeSpentToday

        if (cycle.monthlyBudgetIdr <= 0L) {
            return SafeToSpendSnapshot(
                monthlyBudgetIdr = cycle.monthlyBudgetIdr.coerceAtLeast(0L),
                totalCycleExpenseIdr = totalCycleExpenseIdr,
                remainingBudgetIdr = 0L,
                remainingDays = remainingDays,
                dailySafeToSpendIdr = 0L,
                isBudgetConfigured = false,
                isOverBudget = false,
                spentBeforeTodayIdr = safeSpentBeforeToday,
                spentTodayIdr = safeSpentToday,
                dailyAllowanceIdr = 0L,
                isOverDailyLimit = false,
                nextDayAllowanceIdr = null
            )
        }

        val budgetAtStartOfToday = cycle.monthlyBudgetIdr - safeSpentBeforeToday
        val dailyAllowanceIdr = if (budgetAtStartOfToday <= 0L) {
            0L
        } else {
            budgetAtStartOfToday / remainingDays.toLong()
        }
        val dailySafeToSpendIdr = dailyAllowanceIdr - safeSpentToday
        val isOverDailyLimit = dailySafeToSpendIdr < 0L
        val remainingBudgetIdr = cycle.monthlyBudgetIdr - totalCycleExpenseIdr
        val isOverBudget = remainingBudgetIdr < 0L
        val nextDayAllowanceIdr = if (remainingDays > 1) {
            if (remainingBudgetIdr <= 0L) {
                0L
            } else {
                remainingBudgetIdr / (remainingDays - 1).toLong()
            }
        } else {
            null
        }

        return SafeToSpendSnapshot(
            monthlyBudgetIdr = cycle.monthlyBudgetIdr,
            totalCycleExpenseIdr = totalCycleExpenseIdr,
            remainingBudgetIdr = remainingBudgetIdr,
            remainingDays = remainingDays,
            dailySafeToSpendIdr = dailySafeToSpendIdr,
            isBudgetConfigured = true,
            isOverBudget = isOverBudget,
            spentBeforeTodayIdr = safeSpentBeforeToday,
            spentTodayIdr = safeSpentToday,
            dailyAllowanceIdr = dailyAllowanceIdr,
            isOverDailyLimit = isOverDailyLimit,
            nextDayAllowanceIdr = nextDayAllowanceIdr
        )
    }

    fun calculateFromTransactions(
        cycle: PaydayCycle,
        transactions: List<FinanceTransaction>,
        nowEpochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): SafeToSpendSnapshot {
        val today = Instant.ofEpochMilli(nowEpochMillis).atZone(zoneId).toLocalDate()
        val startOfTodayEpochMillis = today.atStartOfDay(zoneId).toInstant().toEpochMilli()

        var spentBeforeTodayIdr = 0L
        var spentTodayIdr = 0L
        for (transaction in transactions) {
            if (
                transaction.type == TransactionType.EXPENSE &&
                transaction.cycleId == cycle.id &&
                transaction.amountIdr > 0L
            ) {
                if (transaction.occurredAtEpochMillis < startOfTodayEpochMillis) {
                    spentBeforeTodayIdr += transaction.amountIdr
                } else {
                    spentTodayIdr += transaction.amountIdr
                }
            }
        }

        return calculate(
            cycle = cycle,
            spentBeforeTodayIdr = spentBeforeTodayIdr,
            spentTodayIdr = spentTodayIdr,
            nowEpochMillis = nowEpochMillis,
            zoneId = zoneId
        )
    }

    fun sumCycleExpenses(
        cycleId: Long,
        transactions: List<FinanceTransaction>
    ): Long {
        var total = 0L
        for (transaction in transactions) {
            if (
                transaction.type == TransactionType.EXPENSE &&
                transaction.cycleId == cycleId &&
                transaction.amountIdr > 0L
            ) {
                total += transaction.amountIdr
            }
        }
        return total
    }
}
