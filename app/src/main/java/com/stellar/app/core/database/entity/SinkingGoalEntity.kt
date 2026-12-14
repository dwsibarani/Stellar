package com.stellar.app.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.stellar.app.feature.finance.domain.WalletId

@Entity(
    tableName = "sinking_goals",
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["wallet_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["wallet_id"], name = "idx_sinking_goals_wallet_id"),
        Index(value = ["is_purchased"], name = "idx_sinking_goals_purchased")
    ]
)
data class SinkingGoalEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "wallet_id")
    val walletId: String = WalletId.SEABANK.name,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "target_amount_idr")
    val targetAmountIdr: Long,
    @ColumnInfo(name = "notes")
    val notes: String? = null,
    @ColumnInfo(name = "is_purchased")
    val isPurchased: Boolean = false,
    @ColumnInfo(name = "purchased_at_epoch_millis")
    val purchasedAtEpochMillis: Long? = null,
    @ColumnInfo(name = "purchased_amount_idr")
    val purchasedAmountIdr: Long? = null,
    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
