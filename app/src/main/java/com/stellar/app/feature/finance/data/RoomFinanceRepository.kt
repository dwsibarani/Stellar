package com.stellar.app.feature.finance.data

import androidx.room.withTransaction
import com.stellar.app.core.database.StellarDatabase
import com.stellar.app.core.database.dao.PaydayCycleDao
import com.stellar.app.core.database.dao.SinkingGoalDao
import com.stellar.app.core.database.dao.TransactionDao
import com.stellar.app.core.database.dao.WalletDao
import com.stellar.app.core.database.entity.PaydayCycleEntity
import com.stellar.app.core.database.entity.SinkingGoalEntity
import com.stellar.app.core.database.entity.TransactionEntity
import com.stellar.app.feature.finance.domain.ExpenseCategory
import com.stellar.app.feature.finance.domain.FinanceTransaction
import com.stellar.app.feature.finance.domain.PaydayCycle
import com.stellar.app.feature.finance.domain.SinkingGoal
import com.stellar.app.feature.finance.domain.TransactionSource
import com.stellar.app.feature.finance.domain.TransactionType
import com.stellar.app.feature.finance.domain.Wallet
import com.stellar.app.feature.finance.domain.WalletId
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomFinanceTransactionRunner(
    private val database: StellarDatabase
) : FinanceTransactionRunner {

    override suspend fun <T> runInTransaction(block: suspend () -> T): T =
        database.withTransaction(block)
}

class RoomFinanceRepository(
    private val walletDao: WalletDao,
    private val paydayCycleDao: PaydayCycleDao,
    private val sinkingGoalDao: SinkingGoalDao,
    private val transactionDao: TransactionDao,
    private val transactionRunner: FinanceTransactionRunner,
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : FinanceRepository {

    override fun observeWallets(): Flow<List<Wallet>> =
        walletDao.observeAllWallets().map { entities -> entities.map { it.toDomain() } }

    override fun observeActiveCycle(): Flow<PaydayCycle?> =
        paydayCycleDao.observeActiveCycle().map { it?.toDomain() }

    override fun observeAllCycles(): Flow<List<PaydayCycle>> =
        paydayCycleDao.observeAllCycles().map { entities -> entities.map { it.toDomain() } }

    override fun observeSinkingGoals(walletId: WalletId): Flow<List<SinkingGoal>> =
        sinkingGoalDao.observeGoalsForWallet(walletId.code).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeRecentTransactions(limit: Int): Flow<List<FinanceTransaction>> =
        transactionDao.observeRecentTransactions(limit).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeTransactionsForCycle(cycleId: Long): Flow<List<FinanceTransaction>> =
        transactionDao.observeTransactionsForCycle(cycleId).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeTotalExpenseForCycle(cycleId: Long): Flow<Long> =
        transactionDao.observeTotalExpenseForCycle(
            cycleId = cycleId,
            type = TransactionType.EXPENSE
        )

    override suspend fun ensureInitialized(nowEpochMillis: Long) {
        transactionRunner.runInTransaction {
            ensureInitializedInternal(nowEpochMillis)
        }
    }

    override suspend fun updateActiveCycleConfig(
        monthlyBudgetIdr: Long,
        targetEndEpochMillis: Long?,
        label: String?,
        nowEpochMillis: Long
    ) {
        require(monthlyBudgetIdr >= 0L) { "Monthly budget must not be negative." }
        transactionRunner.runInTransaction {
            val activeCycle = ensureInitializedInternal(nowEpochMillis)
            val resolvedTargetEnd = targetEndEpochMillis ?: activeCycle.targetEndEpochMillis
            require(resolvedTargetEnd >= activeCycle.startEpochMillis) {
                "Target end timestamp must not precede cycle start."
            }
            val resolvedLabel = label?.trim()?.takeIf { it.isNotEmpty() } ?: activeCycle.label
            paydayCycleDao.updateCycleConfig(
                cycleId = activeCycle.id,
                label = resolvedLabel,
                targetEndEpochMillis = resolvedTargetEnd,
                monthlyBudgetIdr = monthlyBudgetIdr
            )
        }
    }

    override suspend fun startNewPaydayCycle(
        monthlyBudgetIdr: Long,
        targetEndEpochMillis: Long,
        label: String,
        nowEpochMillis: Long
    ): Long {
        require(monthlyBudgetIdr >= 0L) { "Monthly budget must not be negative." }
        require(targetEndEpochMillis >= nowEpochMillis) {
            "Target end timestamp must not precede cycle start."
        }
        return transactionRunner.runInTransaction {
            walletDao.insertWalletsIgnore(defaultWalletEntities(nowEpochMillis))
            paydayCycleDao.closeActiveCycles(actualEndEpochMillis = nowEpochMillis)
            val resolvedLabel = label.trim().ifEmpty { defaultCycleLabel(nowEpochMillis) }
            paydayCycleDao.insertCycle(
                PaydayCycleEntity(
                    label = resolvedLabel,
                    startEpochMillis = nowEpochMillis,
                    targetEndEpochMillis = targetEndEpochMillis,
                    actualEndEpochMillis = null,
                    monthlyBudgetIdr = monthlyBudgetIdr,
                    isActive = true,
                    createdAtEpochMillis = nowEpochMillis
                )
            )
        }
    }

    override suspend fun updateWalletTarget(
        walletId: WalletId,
        targetAmountIdr: Long?,
        nowEpochMillis: Long
    ) {
        require(targetAmountIdr == null || targetAmountIdr > 0L) {
            "Wallet target amount must be positive when set."
        }
        transactionRunner.runInTransaction {
            ensureInitializedInternal(nowEpochMillis)
            walletDao.updateTargetAmount(
                walletId = walletId.code,
                targetAmountIdr = targetAmountIdr,
                updatedAtEpochMillis = nowEpochMillis
            )
        }
    }

    override suspend fun reconcileWalletBalance(
        walletId: WalletId,
        actualBalanceIdr: Long,
        note: String?,
        nowEpochMillis: Long
    ): Long? = transactionRunner.runInTransaction {
        val activeCycle = ensureInitializedInternal(nowEpochMillis)
        val wallet = walletDao.getWalletById(walletId.code)
            ?: error("Wallet not found: ${walletId.code}")
        val deltaIdr = actualBalanceIdr - wallet.balanceIdr
        if (deltaIdr == 0L) {
            return@runInTransaction null
        }

        walletDao.setBalance(
            walletId = walletId.code,
            balanceIdr = actualBalanceIdr,
            updatedAtEpochMillis = nowEpochMillis
        )
        transactionDao.insertTransaction(
            TransactionEntity(
                type = TransactionType.RECONCILE_ADJUSTMENT,
                walletId = walletId.code,
                counterpartyWalletId = null,
                amountIdr = deltaIdr,
                category = null,
                isEssentialExpense = false,
                cycleId = activeCycle.id,
                sinkingGoalId = null,
                externalDestination = null,
                note = normalizeOptionalText(note),
                source = TransactionSource.MANUAL,
                externalRefId = null,
                occurredAtEpochMillis = nowEpochMillis,
                createdAtEpochMillis = nowEpochMillis
            )
        )
    }

    override suspend fun addSinkingGoal(
        title: String,
        targetAmountIdr: Long,
        notes: String?,
        walletId: WalletId,
        nowEpochMillis: Long
    ): Long {
        val trimmedTitle = title.trim()
        require(trimmedTitle.isNotEmpty()) { "Sinking goal title must not be blank." }
        require(targetAmountIdr > 0L) { "Sinking goal target amount must be positive." }
        return transactionRunner.runInTransaction {
            ensureInitializedInternal(nowEpochMillis)
            sinkingGoalDao.insertGoal(
                SinkingGoalEntity(
                    walletId = walletId.code,
                    title = trimmedTitle,
                    targetAmountIdr = targetAmountIdr,
                    notes = normalizeOptionalText(notes),
                    isPurchased = false,
                    purchasedAtEpochMillis = null,
                    purchasedAmountIdr = null,
                    createdAtEpochMillis = nowEpochMillis
                )
            )
        }
    }

    override suspend fun deleteSinkingGoal(goalId: Long) {
        transactionRunner.runInTransaction {
            sinkingGoalDao.deleteGoalById(goalId)
        }
    }

    override suspend fun markSinkingGoalPurchased(
        goalId: Long,
        purchasedAmountIdr: Long?,
        note: String?,
        nowEpochMillis: Long
    ): Long = transactionRunner.runInTransaction {
        val activeCycle = ensureInitializedInternal(nowEpochMillis)
        val goal = sinkingGoalDao.getGoalById(goalId)
            ?: throw IllegalArgumentException("Sinking goal not found: $goalId")
        require(!goal.isPurchased) { "Sinking goal is already purchased." }

        val finalAmountIdr = purchasedAmountIdr ?: goal.targetAmountIdr
        require(finalAmountIdr > 0L) { "Purchased amount must be positive." }

        val updated = sinkingGoalDao.markAsPurchased(
            goalId = goal.id,
            purchasedAmountIdr = finalAmountIdr,
            purchasedAtEpochMillis = nowEpochMillis
        )
        check(updated > 0) { "Failed to mark sinking goal as purchased: $goalId" }

        walletDao.adjustBalance(
            walletId = goal.walletId,
            deltaIdr = -finalAmountIdr,
            updatedAtEpochMillis = nowEpochMillis
        )

        transactionDao.insertTransaction(
            TransactionEntity(
                type = TransactionType.SINKING_PURCHASE,
                walletId = goal.walletId,
                counterpartyWalletId = null,
                amountIdr = finalAmountIdr,
                category = null,
                isEssentialExpense = false,
                cycleId = activeCycle.id,
                sinkingGoalId = goal.id,
                externalDestination = null,
                note = normalizeOptionalText(note) ?: goal.title,
                source = TransactionSource.MANUAL,
                externalRefId = null,
                occurredAtEpochMillis = nowEpochMillis,
                createdAtEpochMillis = nowEpochMillis
            )
        )
    }

    override suspend fun recordExpense(
        walletId: WalletId,
        amountIdr: Long,
        category: ExpenseCategory,
        note: String?,
        occurredAtEpochMillis: Long,
        source: TransactionSource,
        externalRefId: String?
    ): Long {
        require(amountIdr > 0L) { "Expense amount must be positive." }
        return transactionRunner.runInTransaction {
            val activeCycle = ensureInitializedInternal(occurredAtEpochMillis)
            walletDao.adjustBalance(
                walletId = walletId.code,
                deltaIdr = -amountIdr,
                updatedAtEpochMillis = occurredAtEpochMillis
            )
            transactionDao.insertTransaction(
                TransactionEntity(
                    type = TransactionType.EXPENSE,
                    walletId = walletId.code,
                    counterpartyWalletId = null,
                    amountIdr = amountIdr,
                    category = category,
                    isEssentialExpense = category.isEssential,
                    cycleId = activeCycle.id,
                    sinkingGoalId = null,
                    externalDestination = null,
                    note = normalizeOptionalText(note),
                    source = source,
                    externalRefId = normalizeOptionalText(externalRefId),
                    occurredAtEpochMillis = occurredAtEpochMillis,
                    createdAtEpochMillis = occurredAtEpochMillis
                )
            )
        }
    }

    override suspend fun recordIncome(
        walletId: WalletId,
        amountIdr: Long,
        externalSource: String?,
        note: String?,
        occurredAtEpochMillis: Long,
        source: TransactionSource,
        externalRefId: String?
    ): Long {
        require(amountIdr > 0L) { "Income amount must be positive." }
        return transactionRunner.runInTransaction {
            val activeCycle = ensureInitializedInternal(occurredAtEpochMillis)
            walletDao.adjustBalance(
                walletId = walletId.code,
                deltaIdr = amountIdr,
                updatedAtEpochMillis = occurredAtEpochMillis
            )
            transactionDao.insertTransaction(
                TransactionEntity(
                    type = TransactionType.INCOME,
                    walletId = walletId.code,
                    counterpartyWalletId = null,
                    amountIdr = amountIdr,
                    category = null,
                    isEssentialExpense = false,
                    cycleId = activeCycle.id,
                    sinkingGoalId = null,
                    externalDestination = normalizeOptionalText(externalSource),
                    note = normalizeOptionalText(note),
                    source = source,
                    externalRefId = normalizeOptionalText(externalRefId),
                    occurredAtEpochMillis = occurredAtEpochMillis,
                    createdAtEpochMillis = occurredAtEpochMillis
                )
            )
        }
    }

    override suspend fun recordInternalTransfer(
        fromWalletId: WalletId,
        toWalletId: WalletId,
        amountIdr: Long,
        note: String?,
        occurredAtEpochMillis: Long,
        source: TransactionSource,
        externalRefId: String?
    ): Long {
        require(amountIdr > 0L) { "Transfer amount must be positive." }
        require(fromWalletId != toWalletId) { "Source and destination wallets must differ." }
        return transactionRunner.runInTransaction {
            val activeCycle = ensureInitializedInternal(occurredAtEpochMillis)
            walletDao.adjustBalance(
                walletId = fromWalletId.code,
                deltaIdr = -amountIdr,
                updatedAtEpochMillis = occurredAtEpochMillis
            )
            walletDao.adjustBalance(
                walletId = toWalletId.code,
                deltaIdr = amountIdr,
                updatedAtEpochMillis = occurredAtEpochMillis
            )
            transactionDao.insertTransaction(
                TransactionEntity(
                    type = TransactionType.INTERNAL_TRANSFER,
                    walletId = fromWalletId.code,
                    counterpartyWalletId = toWalletId.code,
                    amountIdr = amountIdr,
                    category = null,
                    isEssentialExpense = false,
                    cycleId = activeCycle.id,
                    sinkingGoalId = null,
                    externalDestination = null,
                    note = normalizeOptionalText(note),
                    source = source,
                    externalRefId = normalizeOptionalText(externalRefId),
                    occurredAtEpochMillis = occurredAtEpochMillis,
                    createdAtEpochMillis = occurredAtEpochMillis
                )
            )
        }
    }

    override suspend fun recordInvestmentTransfer(
        fromWalletId: WalletId,
        amountIdr: Long,
        externalDestination: String,
        note: String?,
        occurredAtEpochMillis: Long,
        source: TransactionSource,
        externalRefId: String?
    ): Long {
        require(amountIdr > 0L) { "Investment transfer amount must be positive." }
        val resolvedDestination = externalDestination.trim().ifEmpty { DEFAULT_INVESTMENT_DESTINATION }
        return transactionRunner.runInTransaction {
            val activeCycle = ensureInitializedInternal(occurredAtEpochMillis)
            walletDao.adjustBalance(
                walletId = fromWalletId.code,
                deltaIdr = -amountIdr,
                updatedAtEpochMillis = occurredAtEpochMillis
            )
            transactionDao.insertTransaction(
                TransactionEntity(
                    type = TransactionType.INVESTMENT_TRANSFER,
                    walletId = fromWalletId.code,
                    counterpartyWalletId = null,
                    amountIdr = amountIdr,
                    category = null,
                    isEssentialExpense = false,
                    cycleId = activeCycle.id,
                    sinkingGoalId = null,
                    externalDestination = resolvedDestination,
                    note = normalizeOptionalText(note),
                    source = source,
                    externalRefId = normalizeOptionalText(externalRefId),
                    occurredAtEpochMillis = occurredAtEpochMillis,
                    createdAtEpochMillis = occurredAtEpochMillis
                )
            )
        }
    }

    override suspend fun deleteTransaction(transactionId: Long): Boolean =
        transactionRunner.runInTransaction {
            val existing = transactionDao.getTransactionById(transactionId)
                ?: return@runInTransaction false
            val now = System.currentTimeMillis()
            when (existing.type) {
                TransactionType.EXPENSE,
                TransactionType.INVESTMENT_TRANSFER,
                TransactionType.SINKING_PURCHASE -> {
                    walletDao.adjustBalance(
                        walletId = existing.walletId,
                        deltaIdr = existing.amountIdr,
                        updatedAtEpochMillis = now
                    )
                }

                TransactionType.INCOME -> {
                    walletDao.adjustBalance(
                        walletId = existing.walletId,
                        deltaIdr = -existing.amountIdr,
                        updatedAtEpochMillis = now
                    )
                }

                TransactionType.INTERNAL_TRANSFER -> {
                    walletDao.adjustBalance(
                        walletId = existing.walletId,
                        deltaIdr = existing.amountIdr,
                        updatedAtEpochMillis = now
                    )
                    existing.counterpartyWalletId?.let { counterpartyId ->
                        walletDao.adjustBalance(
                            walletId = counterpartyId,
                            deltaIdr = -existing.amountIdr,
                            updatedAtEpochMillis = now
                        )
                    }
                }

                TransactionType.RECONCILE_ADJUSTMENT -> {
                    walletDao.adjustBalance(
                        walletId = existing.walletId,
                        deltaIdr = -existing.amountIdr,
                        updatedAtEpochMillis = now
                    )
                }
            }
            transactionDao.deleteTransactionById(transactionId) > 0
        }

    private suspend fun ensureInitializedInternal(nowEpochMillis: Long): PaydayCycleEntity {
        walletDao.insertWalletsIgnore(defaultWalletEntities(nowEpochMillis))
        val existingCycle = paydayCycleDao.getActiveCycle()
        if (existingCycle != null) {
            return existingCycle
        }

        val initialCycle = PaydayCycleEntity(
            label = defaultCycleLabel(nowEpochMillis),
            startEpochMillis = nowEpochMillis,
            targetEndEpochMillis = defaultTargetEndMillis(nowEpochMillis),
            actualEndEpochMillis = null,
            monthlyBudgetIdr = 0L,
            isActive = true,
            createdAtEpochMillis = nowEpochMillis
        )
        val insertedId = paydayCycleDao.insertCycle(initialCycle)
        return initialCycle.copy(id = insertedId)
    }

    private fun defaultTargetEndMillis(startEpochMillis: Long): Long {
        val startDate = Instant.ofEpochMilli(startEpochMillis).atZone(zoneId).toLocalDate()
        return startDate
            .plusDays(DEFAULT_CYCLE_INCLUSIVE_DAYS - 1L)
            .atTime(23, 59, 59)
            .atZone(zoneId)
            .toInstant()
            .toEpochMilli()
    }

    private fun defaultCycleLabel(epochMillis: Long): String {
        val date = Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate()
        return "${date.format(CYCLE_LABEL_FORMATTER)} Cycle"
    }

    private fun normalizeOptionalText(raw: String?): String? =
        raw?.trim()?.takeIf { it.isNotEmpty() }

    companion object {
        private const val DEFAULT_CYCLE_INCLUSIVE_DAYS = 30L
        private const val DEFAULT_INVESTMENT_DESTINATION = "Bank Jago"
        private val CYCLE_LABEL_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("MMM yyyy", Locale.US)
    }
}
