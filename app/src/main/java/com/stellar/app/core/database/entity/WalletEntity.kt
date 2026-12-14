package com.stellar.app.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.stellar.app.feature.finance.domain.WalletDeviceRole
import com.stellar.app.feature.finance.domain.WalletKind

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "display_name")
    val displayName: String,
    @ColumnInfo(name = "device_role")
    val deviceRole: WalletDeviceRole,
    @ColumnInfo(name = "wallet_kind")
    val walletKind: WalletKind,
    @ColumnInfo(name = "balance_idr")
    val balanceIdr: Long = 0L,
    @ColumnInfo(name = "target_amount_idr")
    val targetAmountIdr: Long? = null,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
