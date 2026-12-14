package com.stellar.app.feature.finance.data

import com.stellar.app.core.database.entity.PaydayCycleEntity
import com.stellar.app.core.database.entity.SinkingGoalEntity
import com.stellar.app.core.database.entity.TransactionEntity
import com.stellar.app.core.database.entity.WalletEntity
import com.stellar.app.feature.finance.domain.FinanceTransaction
import com.stellar.app.feature.finance.domain.PaydayCycle
import com.stellar.app.feature.finance.domain.SinkingGoal
import com.stellar.app.feature.finance.domain.Wallet
import com.stellar.app.feature.finance.domain.WalletId

fun defaultWalletEntities(nowEpochMillis: Long): List<WalletEntity> =
    WalletId.entries.map { walletId ->
        WalletEntity(
            id = walletId.code,
            displayName = walletId.displayName,
            deviceRole = walletId.deviceRole,
            walletKind = walletId.walletKind,
            balanceIdr = 0L,
            targetAmountIdr = null,
            sortOrder = walletId.sortOrder,
            updatedAtEpochMillis = nowEpochMillis
        )
    }

fun WalletEntity.toDomain(): Wallet = Wallet(
    id = requireWalletId(id),
    displayName = displayName,
    deviceRole = deviceRole,
    walletKind = walletKind,
    balanceIdr = balanceIdr,
    targetAmountIdr = targetAmountIdr,
    sortOrder = sortOrder,
    updatedAtEpochMillis = updatedAtEpochMillis
)

fun PaydayCycleEntity.toDomain(): PaydayCycle = PaydayCycle(
    id = id,
    label = label,
    startEpochMillis = startEpochMillis,
    targetEndEpochMillis = targetEndEpochMillis,
    actualEndEpochMillis = actualEndEpochMillis,
    monthlyBudgetIdr = monthlyBudgetIdr,
    isActive = isActive,
    createdAtEpochMillis = createdAtEpochMillis
)

fun SinkingGoalEntity.toDomain(): SinkingGoal = SinkingGoal(
    id = id,
    walletId = requireWalletId(walletId),
    title = title,
    targetAmountIdr = targetAmountIdr,
    notes = notes,
    isPurchased = isPurchased,
    purchasedAtEpochMillis = purchasedAtEpochMillis,
    purchasedAmountIdr = purchasedAmountIdr,
    createdAtEpochMillis = createdAtEpochMillis
)

fun TransactionEntity.toDomain(): FinanceTransaction = FinanceTransaction(
    id = id,
    type = type,
    walletId = requireWalletId(walletId),
    counterpartyWalletId = counterpartyWalletId?.let(::requireWalletId),
    amountIdr = amountIdr,
    category = category,
    isEssentialExpense = isEssentialExpense,
    cycleId = cycleId,
    sinkingGoalId = sinkingGoalId,
    externalDestination = externalDestination,
    note = note,
    source = source,
    externalRefId = externalRefId,
    occurredAtEpochMillis = occurredAtEpochMillis,
    createdAtEpochMillis = createdAtEpochMillis
)

private fun requireWalletId(code: String): WalletId =
    WalletId.fromCode(code) ?: error("Unknown wallet id in database: $code")
