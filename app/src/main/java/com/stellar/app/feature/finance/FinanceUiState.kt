package com.stellar.app.feature.finance

import com.stellar.app.feature.finance.domain.ExpenseCategory
import com.stellar.app.feature.finance.domain.FinanceTransaction
import com.stellar.app.feature.finance.domain.PaydayCycle
import com.stellar.app.feature.finance.domain.SafeToSpendSnapshot
import com.stellar.app.feature.finance.domain.SinkingGoal
import com.stellar.app.feature.finance.domain.TransactionType
import com.stellar.app.feature.finance.domain.Wallet
import com.stellar.app.feature.finance.domain.WalletDeviceRole
import com.stellar.app.feature.finance.domain.WalletId
import com.stellar.app.feature.finance.domain.WalletKind

data class FinanceUiState(
    val isLoading: Boolean = true,
    val activeCycle: PaydayCycle? = null,
    val safeToSpend: SafeToSpendSnapshot? = null,
    val liquidWallets: List<Wallet> = emptyList(),
    val totalLiquidBalanceIdr: Long = 0L,
    val superbankWallet: Wallet? = null,
    val seabankWallet: Wallet? = null,
    val sinkingGoals: List<SinkingGoal> = emptyList(),
    val recentTransactions: List<FinanceTransaction> = emptyList(),
    val totalCombinedBalanceIdr: Long = 0L,
    val statusMessage: String? = null,
    val errorMessage: String? = null
) {
    val activeSinkingGoals: List<SinkingGoal>
        get() = sinkingGoals.filter { !it.isPurchased }

    val purchasedSinkingGoals: List<SinkingGoal>
        get() = sinkingGoals.filter { it.isPurchased }

    val allWallets: List<Wallet>
        get() = buildList {
            addAll(liquidWallets)
            superbankWallet?.let(::add)
            seabankWallet?.let(::add)
        }
}

fun previewFinanceUiState(): FinanceUiState {
    val sampleNow = 1_797_200_000_000L
    val sampleCycleEnd = sampleNow + 14L * 86_400_000L
    val liquidWallets = listOf(
        Wallet(
            id = WalletId.SHOPEEPAY,
            displayName = WalletId.SHOPEEPAY.displayName,
            deviceRole = WalletDeviceRole.DEVICE_1_DAILY,
            walletKind = WalletKind.LIQUID,
            balanceIdr = 1_850_000L,
            sortOrder = 1,
            updatedAtEpochMillis = sampleNow
        ),
        Wallet(
            id = WalletId.DANA,
            displayName = WalletId.DANA.displayName,
            deviceRole = WalletDeviceRole.DEVICE_1_DAILY,
            walletKind = WalletKind.LIQUID,
            balanceIdr = 420_000L,
            sortOrder = 2,
            updatedAtEpochMillis = sampleNow
        ),
        Wallet(
            id = WalletId.CASH,
            displayName = WalletId.CASH.displayName,
            deviceRole = WalletDeviceRole.DEVICE_1_DAILY,
            walletKind = WalletKind.LIQUID,
            balanceIdr = 280_000L,
            sortOrder = 3,
            updatedAtEpochMillis = sampleNow
        )
    )
    val superbank = Wallet(
        id = WalletId.SUPERBANK,
        displayName = WalletId.SUPERBANK.displayName,
        deviceRole = WalletDeviceRole.DEVICE_2_PASSIVE,
        walletKind = WalletKind.EMERGENCY_FUND,
        balanceIdr = 9_600_000L,
        targetAmountIdr = 15_000_000L,
        sortOrder = 4,
        updatedAtEpochMillis = sampleNow
    )
    val seabank = Wallet(
        id = WalletId.SEABANK,
        displayName = WalletId.SEABANK.displayName,
        deviceRole = WalletDeviceRole.DEVICE_2_PASSIVE,
        walletKind = WalletKind.SINKING_FUND,
        balanceIdr = 3_250_000L,
        sortOrder = 5,
        updatedAtEpochMillis = sampleNow
    )
    val totalLiquid = liquidWallets.sumOf { it.balanceIdr }
    val totalCombined = totalLiquid + superbank.balanceIdr + seabank.balanceIdr

    return FinanceUiState(
        isLoading = false,
        activeCycle = PaydayCycle(
            id = 1L,
            label = "Dec 2026 Cycle",
            startEpochMillis = sampleNow - 15L * 86_400_000L,
            targetEndEpochMillis = sampleCycleEnd,
            monthlyBudgetIdr = 3_500_000L,
            isActive = true,
            createdAtEpochMillis = sampleNow - 15L * 86_400_000L
        ),
        safeToSpend = SafeToSpendSnapshot(
            monthlyBudgetIdr = 3_500_000L,
            totalCycleExpenseIdr = 1_300_000L,
            remainingBudgetIdr = 2_200_000L,
            remainingDays = 15,
            dailySafeToSpendIdr = 100_000L,
            isBudgetConfigured = true,
            isOverBudget = false,
            spentBeforeTodayIdr = 1_250_000L,
            spentTodayIdr = 50_000L,
            dailyAllowanceIdr = 150_000L,
            isOverDailyLimit = false,
            nextDayAllowanceIdr = 157_142L
        ),
        liquidWallets = liquidWallets,
        totalLiquidBalanceIdr = totalLiquid,
        superbankWallet = superbank,
        seabankWallet = seabank,
        sinkingGoals = listOf(
            SinkingGoal(
                id = 1L,
                walletId = WalletId.SEABANK,
                title = "Mechanical Keyboard",
                targetAmountIdr = 1_250_000L,
                notes = "75% wireless",
                isPurchased = false,
                createdAtEpochMillis = sampleNow - 5L * 86_400_000L
            ),
            SinkingGoal(
                id = 2L,
                walletId = WalletId.SEABANK,
                title = "Running Shoes",
                targetAmountIdr = 950_000L,
                isPurchased = true,
                purchasedAtEpochMillis = sampleNow - 2L * 86_400_000L,
                purchasedAmountIdr = 920_000L,
                createdAtEpochMillis = sampleNow - 10L * 86_400_000L
            )
        ),
        recentTransactions = listOf(
            FinanceTransaction(
                id = 1L,
                type = TransactionType.EXPENSE,
                walletId = WalletId.SHOPEEPAY,
                amountIdr = 85_000L,
                category = ExpenseCategory.STAPLE_FOOD,
                isEssentialExpense = true,
                cycleId = 1L,
                note = "Weekly groceries",
                occurredAtEpochMillis = sampleNow - 3_600_000L,
                createdAtEpochMillis = sampleNow - 3_600_000L
            ),
            FinanceTransaction(
                id = 2L,
                type = TransactionType.EXPENSE,
                walletId = WalletId.DANA,
                amountIdr = 38_000L,
                category = ExpenseCategory.SNACKS_COFFEE,
                isEssentialExpense = false,
                cycleId = 1L,
                note = "Iced Americano",
                occurredAtEpochMillis = sampleNow - 7_200_000L,
                createdAtEpochMillis = sampleNow - 7_200_000L
            ),
            FinanceTransaction(
                id = 3L,
                type = TransactionType.INVESTMENT_TRANSFER,
                walletId = WalletId.SHOPEEPAY,
                amountIdr = 1_000_000L,
                cycleId = 1L,
                externalDestination = "Bank Jago",
                note = "Monthly DCA",
                occurredAtEpochMillis = sampleNow - 86_400_000L,
                createdAtEpochMillis = sampleNow - 86_400_000L
            )
        ),
        totalCombinedBalanceIdr = totalCombined
    )
}
