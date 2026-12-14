package com.stellar.app.feature.finance.domain

enum class WalletDeviceRole {
    DEVICE_1_DAILY,
    DEVICE_2_PASSIVE
}

enum class WalletKind {
    LIQUID,
    EMERGENCY_FUND,
    SINKING_FUND
}

enum class WalletId(
    val displayName: String,
    val deviceRole: WalletDeviceRole,
    val walletKind: WalletKind,
    val sortOrder: Int
) {
    SHOPEEPAY(
        displayName = "ShopeePay",
        deviceRole = WalletDeviceRole.DEVICE_1_DAILY,
        walletKind = WalletKind.LIQUID,
        sortOrder = 1
    ),
    DANA(
        displayName = "DANA",
        deviceRole = WalletDeviceRole.DEVICE_1_DAILY,
        walletKind = WalletKind.LIQUID,
        sortOrder = 2
    ),
    CASH(
        displayName = "Cash",
        deviceRole = WalletDeviceRole.DEVICE_1_DAILY,
        walletKind = WalletKind.LIQUID,
        sortOrder = 3
    ),
    SUPERBANK(
        displayName = "Superbank",
        deviceRole = WalletDeviceRole.DEVICE_2_PASSIVE,
        walletKind = WalletKind.EMERGENCY_FUND,
        sortOrder = 4
    ),
    SEABANK(
        displayName = "SeaBank",
        deviceRole = WalletDeviceRole.DEVICE_2_PASSIVE,
        walletKind = WalletKind.SINKING_FUND,
        sortOrder = 5
    );

    val code: String
        get() = name

    companion object {
        fun fromCode(code: String): WalletId? {
            val normalized = code.trim()
            return entries.firstOrNull { it.name.equals(normalized, ignoreCase = true) }
        }
    }
}

enum class TransactionType(val displayName: String) {
    EXPENSE("Expense"),
    INCOME("Income"),
    INTERNAL_TRANSFER("Transfer"),
    INVESTMENT_TRANSFER("Investment"),
    SINKING_PURCHASE("Bucket List"),
    RECONCILE_ADJUSTMENT("Reconcile")
}

enum class ExpenseCategory(
    val displayName: String,
    val isEssential: Boolean
) {
    // Essential categories (do NOT break No-Spend Day streak)
    ROUTINE_BILLS("Routine Bills", isEssential = true),
    ELECTRICITY("Electricity", isEssential = true),
    FUEL_GAS("Fuel & Gas", isEssential = true),
    LAUNDRY("Laundry", isEssential = true),
    STAPLE_FOOD("Staple Food", isEssential = true),

    // Non-Essential categories (break No-Spend Day streak)
    SNACKS_COFFEE("Snacks & Coffee", isEssential = false),
    DINING_OUT("Dining Out", isEssential = false),
    SHOPPING("Shopping", isEssential = false),
    ENTERTAINMENT("Entertainment", isEssential = false),
    OTHER("Other", isEssential = false);

    companion object {
        val essentialCategories: List<ExpenseCategory> = entries.filter { it.isEssential }
        val nonEssentialCategories: List<ExpenseCategory> = entries.filter { !it.isEssential }
    }
}

enum class TransactionSource {
    MANUAL,
    NOTIFICATION_AUTO
}
