package com.stellar.app.feature.finance.domain

data class Wallet(
    val id: WalletId,
    val displayName: String,
    val deviceRole: WalletDeviceRole,
    val walletKind: WalletKind,
    val balanceIdr: Long,
    val targetAmountIdr: Long? = null,
    val sortOrder: Int,
    val updatedAtEpochMillis: Long
) {
    val progressFraction: Float?
        get() {
            val target = targetAmountIdr ?: return null
            if (target <= 0L) return null
            if (balanceIdr <= 0L) return 0f
            return (balanceIdr.toDouble() / target.toDouble()).toFloat().coerceIn(0f, 1f)
        }
}

data class PaydayCycle(
    val id: Long,
    val label: String,
    val startEpochMillis: Long,
    val targetEndEpochMillis: Long,
    val actualEndEpochMillis: Long? = null,
    val monthlyBudgetIdr: Long,
    val isActive: Boolean,
    val createdAtEpochMillis: Long
)

data class SinkingGoal(
    val id: Long,
    val walletId: WalletId = WalletId.SEABANK,
    val title: String,
    val targetAmountIdr: Long,
    val notes: String? = null,
    val isPurchased: Boolean = false,
    val purchasedAtEpochMillis: Long? = null,
    val purchasedAmountIdr: Long? = null,
    val createdAtEpochMillis: Long
)

data class FinanceTransaction(
    val id: Long,
    val type: TransactionType,
    val walletId: WalletId,
    val counterpartyWalletId: WalletId? = null,
    val amountIdr: Long,
    val category: ExpenseCategory? = null,
    val isEssentialExpense: Boolean = false,
    val cycleId: Long? = null,
    val sinkingGoalId: Long? = null,
    val externalDestination: String? = null,
    val note: String? = null,
    val source: TransactionSource = TransactionSource.MANUAL,
    val externalRefId: String? = null,
    val occurredAtEpochMillis: Long,
    val createdAtEpochMillis: Long
) {
    val breaksNoSpendStreak: Boolean
        get() = type == TransactionType.EXPENSE && !isEssentialExpense
}

data class SafeToSpendSnapshot(
    val monthlyBudgetIdr: Long,
    val totalCycleExpenseIdr: Long,
    val remainingBudgetIdr: Long,
    val remainingDays: Int,
    val dailySafeToSpendIdr: Long,
    val isBudgetConfigured: Boolean,
    val isOverBudget: Boolean,
    val spentBeforeTodayIdr: Long = 0L,
    val spentTodayIdr: Long = 0L,
    val dailyAllowanceIdr: Long = 0L,
    val isOverDailyLimit: Boolean = false,
    val nextDayAllowanceIdr: Long? = null
) {
    val spentProgressFraction: Float
        get() {
            if (!isBudgetConfigured || monthlyBudgetIdr <= 0L) return 0f
            if (totalCycleExpenseIdr <= 0L) return 0f
            return (totalCycleExpenseIdr.toDouble() / monthlyBudgetIdr.toDouble())
                .toFloat()
                .coerceIn(0f, 1f)
        }
}
