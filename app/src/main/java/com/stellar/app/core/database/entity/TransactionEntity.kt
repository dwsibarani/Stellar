package com.stellar.app.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.stellar.app.feature.finance.domain.ExpenseCategory
import com.stellar.app.feature.finance.domain.TransactionSource
import com.stellar.app.feature.finance.domain.TransactionType

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["wallet_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["counterparty_wallet_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = PaydayCycleEntity::class,
            parentColumns = ["id"],
            childColumns = ["cycle_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = SinkingGoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["sinking_goal_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["wallet_id"], name = "idx_transactions_wallet_id"),
        Index(value = ["counterparty_wallet_id"], name = "idx_transactions_counterparty_wallet_id"),
        Index(value = ["cycle_id"], name = "idx_transactions_cycle_id"),
        Index(value = ["sinking_goal_id"], name = "idx_transactions_sinking_goal_id"),
        Index(value = ["external_ref_id"], name = "idx_transactions_external_ref_id"),
        Index(value = ["occurred_at_epoch_millis"], name = "idx_transactions_occurred_at"),
        Index(value = ["cycle_id", "type"], name = "idx_transactions_cycle_type")
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "type")
    val type: TransactionType,
    @ColumnInfo(name = "wallet_id")
    val walletId: String,
    @ColumnInfo(name = "counterparty_wallet_id")
    val counterpartyWalletId: String? = null,
    @ColumnInfo(name = "amount_idr")
    val amountIdr: Long,
    @ColumnInfo(name = "category")
    val category: ExpenseCategory? = null,
    @ColumnInfo(name = "is_essential_expense")
    val isEssentialExpense: Boolean = false,
    @ColumnInfo(name = "cycle_id")
    val cycleId: Long? = null,
    @ColumnInfo(name = "sinking_goal_id")
    val sinkingGoalId: Long? = null,
    @ColumnInfo(name = "external_destination")
    val externalDestination: String? = null,
    @ColumnInfo(name = "note")
    val note: String? = null,
    @ColumnInfo(name = "source")
    val source: TransactionSource = TransactionSource.MANUAL,
    @ColumnInfo(name = "external_ref_id")
    val externalRefId: String? = null,
    @ColumnInfo(name = "occurred_at_epoch_millis")
    val occurredAtEpochMillis: Long,
    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
