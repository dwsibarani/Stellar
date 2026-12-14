package com.stellar.app.feature.finance.data

import com.stellar.app.feature.finance.domain.ExpenseCategory
import com.stellar.app.feature.finance.domain.FinanceTransaction
import com.stellar.app.feature.finance.domain.PaydayCycle
import com.stellar.app.feature.finance.domain.SinkingGoal
import com.stellar.app.feature.finance.domain.TransactionSource
import com.stellar.app.feature.finance.domain.Wallet
import com.stellar.app.feature.finance.domain.WalletId
import kotlinx.coroutines.flow.Flow

interface FinanceTransactionRunner {
    suspend fun <T> runInTransaction(block: suspend () -> T): T
}

interface FinanceRepository {

    fun observeWallets(): Flow<List<Wallet>>

    fun observeActiveCycle(): Flow<PaydayCycle?>

    fun observeAllCycles(): Flow<List<PaydayCycle>>

    fun observeSinkingGoals(walletId: WalletId = WalletId.SEABANK): Flow<List<SinkingGoal>>

    fun observeRecentTransactions(limit: Int = 50): Flow<List<FinanceTransaction>>

    fun observeTransactionsForCycle(cycleId: Long): Flow<List<FinanceTransaction>>

    fun observeTotalExpenseForCycle(cycleId: Long): Flow<Long>

    suspend fun ensureInitialized(nowEpochMillis: Long = System.currentTimeMillis())

    suspend fun updateActiveCycleConfig(
        monthlyBudgetIdr: Long,
        targetEndEpochMillis: Long? = null,
        label: String? = null,
        nowEpochMillis: Long = System.currentTimeMillis()
    )

    suspend fun startNewPaydayCycle(
        monthlyBudgetIdr: Long,
        targetEndEpochMillis: Long,
        label: String,
        nowEpochMillis: Long = System.currentTimeMillis()
    ): Long

    suspend fun updateWalletTarget(
        walletId: WalletId,
        targetAmountIdr: Long?,
        nowEpochMillis: Long = System.currentTimeMillis()
    )

    suspend fun reconcileWalletBalance(
        walletId: WalletId,
        actualBalanceIdr: Long,
        note: String? = null,
        nowEpochMillis: Long = System.currentTimeMillis()
    ): Long?

    suspend fun addSinkingGoal(
        title: String,
        targetAmountIdr: Long,
        notes: String? = null,
        walletId: WalletId = WalletId.SEABANK,
        nowEpochMillis: Long = System.currentTimeMillis()
    ): Long

    suspend fun deleteSinkingGoal(goalId: Long)

    suspend fun markSinkingGoalPurchased(
        goalId: Long,
        purchasedAmountIdr: Long? = null,
        note: String? = null,
        nowEpochMillis: Long = System.currentTimeMillis()
    ): Long

    suspend fun recordExpense(
        walletId: WalletId,
        amountIdr: Long,
        category: ExpenseCategory,
        note: String? = null,
        occurredAtEpochMillis: Long = System.currentTimeMillis(),
        source: TransactionSource = TransactionSource.MANUAL,
        externalRefId: String? = null
    ): Long

    suspend fun recordIncome(
        walletId: WalletId,
        amountIdr: Long,
        externalSource: String? = "Krom",
        note: String? = null,
        occurredAtEpochMillis: Long = System.currentTimeMillis(),
        source: TransactionSource = TransactionSource.MANUAL,
        externalRefId: String? = null
    ): Long

    suspend fun recordInternalTransfer(
        fromWalletId: WalletId,
        toWalletId: WalletId,
        amountIdr: Long,
        note: String? = null,
        occurredAtEpochMillis: Long = System.currentTimeMillis(),
        source: TransactionSource = TransactionSource.MANUAL,
        externalRefId: String? = null
    ): Long

    suspend fun recordInvestmentTransfer(
        fromWalletId: WalletId,
        amountIdr: Long,
        externalDestination: String = "Bank Jago",
        note: String? = null,
        occurredAtEpochMillis: Long = System.currentTimeMillis(),
        source: TransactionSource = TransactionSource.MANUAL,
        externalRefId: String? = null
    ): Long

    suspend fun deleteTransaction(transactionId: Long): Boolean
}
