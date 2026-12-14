package com.stellar.app.feature.finance.domain

import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeToSpendCalculatorTest {

    private val jakartaZone: ZoneId = ZoneId.of("Asia/Jakarta")

    private fun epochAt(
        year: Int,
        month: Int,
        day: Int,
        hour: Int = 9,
        minute: Int = 0
    ): Long = LocalDate.of(year, month, day)
        .atTime(hour, minute)
        .atZone(jakartaZone)
        .toInstant()
        .toEpochMilli()

    private fun sampleCycle(
        id: Long = 1L,
        monthlyBudgetIdr: Long = 3_000_000L,
        startEpochMillis: Long = epochAt(2026, 12, 1),
        targetEndEpochMillis: Long = epochAt(2026, 12, 30, hour = 23, minute = 59)
    ): PaydayCycle = PaydayCycle(
        id = id,
        label = "Dec 2026 Cycle",
        startEpochMillis = startEpochMillis,
        targetEndEpochMillis = targetEndEpochMillis,
        actualEndEpochMillis = null,
        monthlyBudgetIdr = monthlyBudgetIdr,
        isActive = true,
        createdAtEpochMillis = startEpochMillis
    )

    private fun sampleTransaction(
        id: Long,
        type: TransactionType,
        amountIdr: Long,
        walletId: WalletId = WalletId.SHOPEEPAY,
        counterpartyWalletId: WalletId? = null,
        category: ExpenseCategory? = null,
        cycleId: Long? = 1L,
        sinkingGoalId: Long? = null,
        externalDestination: String? = null,
        occurredAtEpochMillis: Long = epochAt(2026, 12, 5)
    ): FinanceTransaction = FinanceTransaction(
        id = id,
        type = type,
        walletId = walletId,
        counterpartyWalletId = counterpartyWalletId,
        amountIdr = amountIdr,
        category = category,
        isEssentialExpense = category?.isEssential ?: false,
        cycleId = cycleId,
        sinkingGoalId = sinkingGoalId,
        externalDestination = externalDestination,
        occurredAtEpochMillis = occurredAtEpochMillis,
        createdAtEpochMillis = occurredAtEpochMillis
    )

    @Test
    fun calculate_day1UnderDailyAllowance_deductsTodayAndProjectsTomorrowCarryOver() {
        val cycle = sampleCycle(monthlyBudgetIdr = 3_000_000L)
        val snapshot = SafeToSpendCalculator.calculate(
            cycle = cycle,
            spentBeforeTodayIdr = 0L,
            spentTodayIdr = 70_000L,
            nowEpochMillis = epochAt(2026, 12, 1, hour = 14),
            zoneId = jakartaZone
        )

        assertTrue(snapshot.isBudgetConfigured)
        assertFalse(snapshot.isOverBudget)
        assertFalse(snapshot.isOverDailyLimit)
        assertEquals(30, snapshot.remainingDays)
        assertEquals(100_000L, snapshot.dailyAllowanceIdr)
        assertEquals(0L, snapshot.spentBeforeTodayIdr)
        assertEquals(70_000L, snapshot.spentTodayIdr)
        assertEquals(70_000L, snapshot.totalCycleExpenseIdr)
        assertEquals(30_000L, snapshot.dailySafeToSpendIdr)
        assertEquals(2_930_000L, snapshot.remainingBudgetIdr)
        assertEquals(101_034L, snapshot.nextDayAllowanceIdr)
    }

    @Test
    fun calculate_day2AfterSurplusCarryOver_increasesDailyAllowance() {
        val cycle = sampleCycle(monthlyBudgetIdr = 3_000_000L)
        val snapshot = SafeToSpendCalculator.calculate(
            cycle = cycle,
            spentBeforeTodayIdr = 70_000L,
            spentTodayIdr = 0L,
            nowEpochMillis = epochAt(2026, 12, 2, hour = 8),
            zoneId = jakartaZone
        )

        assertTrue(snapshot.isBudgetConfigured)
        assertFalse(snapshot.isOverDailyLimit)
        assertFalse(snapshot.isOverBudget)
        assertEquals(29, snapshot.remainingDays)
        assertEquals(101_034L, snapshot.dailyAllowanceIdr)
        assertEquals(101_034L, snapshot.dailySafeToSpendIdr)
        assertEquals(2_930_000L, snapshot.remainingBudgetIdr)
    }

    @Test
    fun calculate_day1OverDailyLimit_reportsNegativeTodayAndReducedTomorrowProjection() {
        val cycle = sampleCycle(monthlyBudgetIdr = 3_000_000L)
        val snapshot = SafeToSpendCalculator.calculate(
            cycle = cycle,
            spentBeforeTodayIdr = 0L,
            spentTodayIdr = 200_000L,
            nowEpochMillis = epochAt(2026, 12, 1, hour = 19),
            zoneId = jakartaZone
        )

        assertTrue(snapshot.isBudgetConfigured)
        assertTrue(snapshot.isOverDailyLimit)
        assertFalse(snapshot.isOverBudget)
        assertEquals(30, snapshot.remainingDays)
        assertEquals(100_000L, snapshot.dailyAllowanceIdr)
        assertEquals(-100_000L, snapshot.dailySafeToSpendIdr)
        assertEquals(2_800_000L, snapshot.remainingBudgetIdr)
        assertEquals(96_551L, snapshot.nextDayAllowanceIdr)
    }

    @Test
    fun calculate_day2AfterDeficitCarryOver_reducesDailyAllowance() {
        val cycle = sampleCycle(monthlyBudgetIdr = 3_000_000L)
        val snapshot = SafeToSpendCalculator.calculate(
            cycle = cycle,
            spentBeforeTodayIdr = 200_000L,
            spentTodayIdr = 0L,
            nowEpochMillis = epochAt(2026, 12, 2, hour = 8),
            zoneId = jakartaZone
        )

        assertTrue(snapshot.isBudgetConfigured)
        assertFalse(snapshot.isOverDailyLimit)
        assertFalse(snapshot.isOverBudget)
        assertEquals(29, snapshot.remainingDays)
        assertEquals(96_551L, snapshot.dailyAllowanceIdr)
        assertEquals(96_551L, snapshot.dailySafeToSpendIdr)
    }

    @Test
    fun calculate_onFinalDayOfCycle_returnsNullTomorrowProjectionAndFullStartOfDayRemaining() {
        val cycle = sampleCycle(
            monthlyBudgetIdr = 2_500_000L,
            targetEndEpochMillis = epochAt(2026, 12, 10, hour = 23, minute = 59)
        )
        val snapshot = SafeToSpendCalculator.calculate(
            cycle = cycle,
            spentBeforeTodayIdr = 2_125_000L,
            spentTodayIdr = 125_000L,
            nowEpochMillis = epochAt(2026, 12, 10, hour = 21),
            zoneId = jakartaZone
        )

        assertTrue(snapshot.isBudgetConfigured)
        assertFalse(snapshot.isOverDailyLimit)
        assertFalse(snapshot.isOverBudget)
        assertEquals(1, snapshot.remainingDays)
        assertEquals(375_000L, snapshot.dailyAllowanceIdr)
        assertEquals(250_000L, snapshot.dailySafeToSpendIdr)
        assertEquals(250_000L, snapshot.remainingBudgetIdr)
        assertNull(snapshot.nextDayAllowanceIdr)
    }

    @Test
    fun calculate_pastTargetEndDate_clampsRemainingDaysToOneAndReturnsNullTomorrowProjection() {
        val cycle = sampleCycle(
            monthlyBudgetIdr = 2_000_000L,
            targetEndEpochMillis = epochAt(2026, 12, 10, hour = 23, minute = 59)
        )
        val snapshot = SafeToSpendCalculator.calculate(
            cycle = cycle,
            spentBeforeTodayIdr = 1_600_000L,
            spentTodayIdr = 100_000L,
            nowEpochMillis = epochAt(2026, 12, 15),
            zoneId = jakartaZone
        )

        assertEquals(1, snapshot.remainingDays)
        assertEquals(400_000L, snapshot.dailyAllowanceIdr)
        assertEquals(300_000L, snapshot.dailySafeToSpendIdr)
        assertEquals(300_000L, snapshot.remainingBudgetIdr)
        assertNull(snapshot.nextDayAllowanceIdr)
        assertFalse(snapshot.isOverDailyLimit)
        assertFalse(snapshot.isOverBudget)
    }

    @Test
    fun calculate_whenBudgetDepletedOrOverTotalBudget_handlesAllowanceAndZeroTomorrowProjection() {
        val cycle = sampleCycle(
            monthlyBudgetIdr = 1_500_000L,
            targetEndEpochMillis = epochAt(2026, 12, 10, hour = 23, minute = 59)
        )

        // Exactly depleted today (5 days left, started day with 500k -> 100k allowance, spent 500k today)
        val depleted = SafeToSpendCalculator.calculate(
            cycle = cycle,
            spentBeforeTodayIdr = 1_000_000L,
            spentTodayIdr = 500_000L,
            nowEpochMillis = epochAt(2026, 12, 6),
            zoneId = jakartaZone
        )
        assertTrue(depleted.isBudgetConfigured)
        assertFalse(depleted.isOverBudget)
        assertTrue(depleted.isOverDailyLimit)
        assertEquals(0L, depleted.remainingBudgetIdr)
        assertEquals(100_000L, depleted.dailyAllowanceIdr)
        assertEquals(-400_000L, depleted.dailySafeToSpendIdr)
        assertEquals(0L, depleted.nextDayAllowanceIdr)

        // Already over budget before today started
        val overBeforeToday = SafeToSpendCalculator.calculate(
            cycle = cycle,
            spentBeforeTodayIdr = 1_700_000L,
            spentTodayIdr = 50_000L,
            nowEpochMillis = epochAt(2026, 12, 6),
            zoneId = jakartaZone
        )
        assertTrue(overBeforeToday.isBudgetConfigured)
        assertTrue(overBeforeToday.isOverBudget)
        assertTrue(overBeforeToday.isOverDailyLimit)
        assertEquals(0L, overBeforeToday.dailyAllowanceIdr)
        assertEquals(-50_000L, overBeforeToday.dailySafeToSpendIdr)
        assertEquals(-250_000L, overBeforeToday.remainingBudgetIdr)
        assertEquals(0L, overBeforeToday.nextDayAllowanceIdr)
    }

    @Test
    fun calculate_whenBudgetNotConfigured_preservesBeforeAndTodayTotalsAndReportsUnconfigured() {
        val cycle = sampleCycle(
            monthlyBudgetIdr = 0L,
            targetEndEpochMillis = epochAt(2026, 12, 10, hour = 23, minute = 59)
        )
        val snapshot = SafeToSpendCalculator.calculate(
            cycle = cycle,
            spentBeforeTodayIdr = 300_000L,
            spentTodayIdr = 150_000L,
            nowEpochMillis = epochAt(2026, 12, 5),
            zoneId = jakartaZone
        )

        assertFalse(snapshot.isBudgetConfigured)
        assertFalse(snapshot.isOverBudget)
        assertFalse(snapshot.isOverDailyLimit)
        assertNull(snapshot.nextDayAllowanceIdr)
        assertEquals(0L, snapshot.monthlyBudgetIdr)
        assertEquals(300_000L, snapshot.spentBeforeTodayIdr)
        assertEquals(150_000L, snapshot.spentTodayIdr)
        assertEquals(450_000L, snapshot.totalCycleExpenseIdr)
        assertEquals(0L, snapshot.remainingBudgetIdr)
        assertEquals(0L, snapshot.dailyAllowanceIdr)
        assertEquals(0L, snapshot.dailySafeToSpendIdr)
        assertEquals(6, snapshot.remainingDays)
    }

    @Test
    fun calculateFromTransactions_splitsBeforeAndAfterJakartaMidnightAndIgnoresNonCycleExpenses() {
        val activeCycle = sampleCycle(
            id = 10L,
            monthlyBudgetIdr = 2_000_000L,
            startEpochMillis = epochAt(2026, 12, 1),
            targetEndEpochMillis = epochAt(2026, 12, 10, hour = 23, minute = 59)
        )
        // Evaluating on Dec 7 (4 inclusive days: Dec 7, 8, 9, 10)
        val transactions = listOf(
            // Before midnight (Dec 6 23:59 WIB) -> spentBeforeToday
            sampleTransaction(
                id = 1L,
                type = TransactionType.EXPENSE,
                amountIdr = 400_000L,
                category = ExpenseCategory.STAPLE_FOOD,
                cycleId = 10L,
                occurredAtEpochMillis = epochAt(2026, 12, 6, hour = 23, minute = 59)
            ),
            // Exactly at midnight (Dec 7 00:00 WIB) -> spentToday
            sampleTransaction(
                id = 2L,
                type = TransactionType.EXPENSE,
                amountIdr = 50_000L,
                category = ExpenseCategory.SNACKS_COFFEE,
                cycleId = 10L,
                occurredAtEpochMillis = epochAt(2026, 12, 7, hour = 0, minute = 0)
            ),
            // Later today (Dec 7 12:30 WIB) -> spentToday
            sampleTransaction(
                id = 3L,
                type = TransactionType.EXPENSE,
                amountIdr = 100_000L,
                category = ExpenseCategory.DINING_OUT,
                cycleId = 10L,
                occurredAtEpochMillis = epochAt(2026, 12, 7, hour = 12, minute = 30)
            ),
            // Ignored non-expense transaction types on active cycle
            sampleTransaction(
                id = 4L,
                type = TransactionType.INCOME,
                amountIdr = 5_000_000L,
                externalDestination = "Krom",
                cycleId = 10L,
                occurredAtEpochMillis = epochAt(2026, 12, 7, hour = 9)
            ),
            sampleTransaction(
                id = 5L,
                type = TransactionType.INTERNAL_TRANSFER,
                amountIdr = 500_000L,
                walletId = WalletId.SHOPEEPAY,
                counterpartyWalletId = WalletId.DANA,
                cycleId = 10L,
                occurredAtEpochMillis = epochAt(2026, 12, 7, hour = 10)
            ),
            sampleTransaction(
                id = 6L,
                type = TransactionType.INVESTMENT_TRANSFER,
                amountIdr = 1_000_000L,
                walletId = WalletId.SHOPEEPAY,
                externalDestination = "Bank Jago",
                cycleId = 10L,
                occurredAtEpochMillis = epochAt(2026, 12, 7, hour = 11)
            ),
            sampleTransaction(
                id = 7L,
                type = TransactionType.SINKING_PURCHASE,
                amountIdr = 800_000L,
                walletId = WalletId.SEABANK,
                sinkingGoalId = 7L,
                cycleId = 10L,
                occurredAtEpochMillis = epochAt(2026, 12, 7, hour = 13)
            ),
            sampleTransaction(
                id = 8L,
                type = TransactionType.RECONCILE_ADJUSTMENT,
                amountIdr = 75_000L,
                walletId = WalletId.SUPERBANK,
                cycleId = 10L,
                occurredAtEpochMillis = epochAt(2026, 12, 7, hour = 14)
            ),
            // Ignored expenses from older cycle & unlinked
            sampleTransaction(
                id = 9L,
                type = TransactionType.EXPENSE,
                amountIdr = 300_000L,
                category = ExpenseCategory.SHOPPING,
                cycleId = 9L,
                occurredAtEpochMillis = epochAt(2026, 12, 7, hour = 15)
            ),
            sampleTransaction(
                id = 10L,
                type = TransactionType.EXPENSE,
                amountIdr = 100_000L,
                category = ExpenseCategory.OTHER,
                cycleId = null,
                occurredAtEpochMillis = epochAt(2026, 12, 7, hour = 16)
            )
        )

        val snapshot = SafeToSpendCalculator.calculateFromTransactions(
            cycle = activeCycle,
            transactions = transactions,
            nowEpochMillis = epochAt(2026, 12, 7, hour = 18),
            zoneId = jakartaZone
        )

        // Start of Dec 7 budget: 2_000_000 - 400_000 = 1_600_000 over 4 days -> 400_000/day
        // Spent today: 150_000 -> safe today: 250_000; remaining: 1_450_000 over 3 days -> 483_333
        assertEquals(400_000L, snapshot.spentBeforeTodayIdr)
        assertEquals(150_000L, snapshot.spentTodayIdr)
        assertEquals(550_000L, snapshot.totalCycleExpenseIdr)
        assertEquals(4, snapshot.remainingDays)
        assertEquals(400_000L, snapshot.dailyAllowanceIdr)
        assertEquals(250_000L, snapshot.dailySafeToSpendIdr)
        assertEquals(1_450_000L, snapshot.remainingBudgetIdr)
        assertEquals(483_333L, snapshot.nextDayAllowanceIdr)
        assertFalse(snapshot.isOverDailyLimit)
        assertFalse(snapshot.isOverBudget)
    }

    @Test
    fun noSpendRules_essentialCategoriesAndNonExpenseTypesDoNotBreakStreak() {
        val expectedEssential = listOf(
            ExpenseCategory.ROUTINE_BILLS,
            ExpenseCategory.ELECTRICITY,
            ExpenseCategory.FUEL_GAS,
            ExpenseCategory.LAUNDRY,
            ExpenseCategory.STAPLE_FOOD
        )

        assertEquals(expectedEssential, ExpenseCategory.essentialCategories)
        expectedEssential.forEach { category ->
            assertTrue("Expected $category to be essential", category.isEssential)
            val tx = sampleTransaction(
                id = 1L,
                type = TransactionType.EXPENSE,
                amountIdr = 100_000L,
                category = category
            )
            assertFalse("Essential $category must not break No-Spend streak", tx.breaksNoSpendStreak)
        }

        val nonExpenseTypes = listOf(
            TransactionType.SINKING_PURCHASE,
            TransactionType.INVESTMENT_TRANSFER,
            TransactionType.INTERNAL_TRANSFER,
            TransactionType.INCOME,
            TransactionType.RECONCILE_ADJUSTMENT
        )
        nonExpenseTypes.forEach { type ->
            val tx = sampleTransaction(
                id = 2L,
                type = type,
                amountIdr = 250_000L,
                walletId = if (type == TransactionType.SINKING_PURCHASE) WalletId.SEABANK else WalletId.SHOPEEPAY,
                category = null
            )
            assertFalse("$type must never break No-Spend streak", tx.breaksNoSpendStreak)
        }
    }

    @Test
    fun noSpendRules_nonEssentialExpensesBreakStreak() {
        val expectedNonEssential = listOf(
            ExpenseCategory.SNACKS_COFFEE,
            ExpenseCategory.DINING_OUT,
            ExpenseCategory.SHOPPING,
            ExpenseCategory.ENTERTAINMENT,
            ExpenseCategory.OTHER
        )

        assertEquals(expectedNonEssential, ExpenseCategory.nonEssentialCategories)
        expectedNonEssential.forEach { category ->
            assertFalse("Expected $category to be non-essential", category.isEssential)
            val tx = sampleTransaction(
                id = 3L,
                type = TransactionType.EXPENSE,
                amountIdr = 35_000L,
                category = category
            )
            assertTrue("Non-essential $category must break No-Spend streak", tx.breaksNoSpendStreak)
        }
    }
}
