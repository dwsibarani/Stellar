package com.stellar.app.core.database

import androidx.room.TypeConverter
import com.stellar.app.feature.finance.domain.ExpenseCategory
import com.stellar.app.feature.finance.domain.TransactionSource
import com.stellar.app.feature.finance.domain.TransactionType
import com.stellar.app.feature.finance.domain.WalletDeviceRole
import com.stellar.app.feature.finance.domain.WalletKind

class StellarTypeConverters {

    @TypeConverter
    fun fromWalletDeviceRole(value: WalletDeviceRole): String = value.name

    @TypeConverter
    fun toWalletDeviceRole(value: String): WalletDeviceRole = WalletDeviceRole.valueOf(value)

    @TypeConverter
    fun fromWalletKind(value: WalletKind): String = value.name

    @TypeConverter
    fun toWalletKind(value: String): WalletKind = WalletKind.valueOf(value)

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun fromExpenseCategory(value: ExpenseCategory?): String? = value?.name

    @TypeConverter
    fun toExpenseCategory(value: String?): ExpenseCategory? =
        value?.let(ExpenseCategory::valueOf)

    @TypeConverter
    fun fromTransactionSource(value: TransactionSource): String = value.name

    @TypeConverter
    fun toTransactionSource(value: String): TransactionSource = TransactionSource.valueOf(value)
}
