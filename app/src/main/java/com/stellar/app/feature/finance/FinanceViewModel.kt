package com.stellar.app.feature.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stellar.app.feature.finance.data.FinanceRepository
import com.stellar.app.feature.finance.domain.ExpenseCategory
import com.stellar.app.feature.finance.domain.SafeToSpendCalculator
import com.stellar.app.feature.finance.domain.WalletId
import com.stellar.app.feature.finance.domain.WalletKind
import java.time.ZoneId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FinanceViewModel(
    private val repository: FinanceRepository,
    private val nowProvider: () -> Long = { System.currentTimeMillis() },
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val _messages = MutableStateFlow<Pair<String?, String?>>(null to null)

    private val activeCycleWithSafeToSpend = repository.observeActiveCycle()
        .flatMapLatest { cycle ->
            if (cycle == null) {
                flowOf(null to null)
            } else {
                repository.observeTransactionsForCycle(cycle.id).map { cycleTransactions ->
                    val snapshot = SafeToSpendCalculator.calculateFromTransactions(
                        cycle = cycle,
                        transactions = cycleTransactions,
                        nowEpochMillis = nowProvider(),
                        zoneId = zoneId
                    )
                    cycle to snapshot
                }
            }
        }

    val uiState: StateFlow<FinanceUiState> = combine(
        repository.observeWallets(),
        activeCycleWithSafeToSpend,
        repository.observeSinkingGoals(WalletId.SEABANK),
        repository.observeRecentTransactions(limit = RECENT_TRANSACTIONS_LIMIT),
        _messages
    ) { wallets, cyclePair, sinkingGoals, recentTransactions, messages ->
        val (activeCycle, safeToSpend) = cyclePair
        val liquidWallets = wallets.filter { it.walletKind == WalletKind.LIQUID }
        val superbankWallet = wallets.firstOrNull { it.id == WalletId.SUPERBANK }
        val seabankWallet = wallets.firstOrNull { it.id == WalletId.SEABANK }

        FinanceUiState(
            isLoading = false,
            activeCycle = activeCycle,
            safeToSpend = safeToSpend,
            liquidWallets = liquidWallets,
            totalLiquidBalanceIdr = liquidWallets.sumOf { it.balanceIdr },
            superbankWallet = superbankWallet,
            seabankWallet = seabankWallet,
            sinkingGoals = sinkingGoals,
            recentTransactions = recentTransactions,
            totalCombinedBalanceIdr = wallets.sumOf { it.balanceIdr },
            statusMessage = messages.first,
            errorMessage = messages.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = FinanceUiState()
    )

    init {
        viewModelScope.launch {
            try {
                repository.ensureInitialized(nowProvider())
            } catch (e: IllegalArgumentException) {
                _messages.value = null to (e.message ?: "Unable to initialize finance data.")
            } catch (e: IllegalStateException) {
                _messages.value = null to (e.message ?: "Unable to initialize finance data.")
            }
        }
    }

    fun updateActiveCycleBudget(
        monthlyBudgetIdr: Long,
        targetEndEpochMillis: Long? = null,
        label: String? = null
    ) {
        launchAction {
            repository.updateActiveCycleConfig(
                monthlyBudgetIdr = monthlyBudgetIdr,
                targetEndEpochMillis = targetEndEpochMillis,
                label = label,
                nowEpochMillis = nowProvider()
            )
            "Cycle budget updated."
        }
    }

    fun startNewPaydayCycle(
        monthlyBudgetIdr: Long,
        targetEndEpochMillis: Long,
        label: String
    ) {
        launchAction {
            repository.startNewPaydayCycle(
                monthlyBudgetIdr = monthlyBudgetIdr,
                targetEndEpochMillis = targetEndEpochMillis,
                label = label,
                nowEpochMillis = nowProvider()
            )
            "New payday cycle started."
        }
    }

    fun updateSuperbankTarget(targetAmountIdr: Long?) {
        launchAction {
            repository.updateWalletTarget(
                walletId = WalletId.SUPERBANK,
                targetAmountIdr = targetAmountIdr,
                nowEpochMillis = nowProvider()
            )
            if (targetAmountIdr == null) {
                "Emergency fund target cleared."
            } else {
                "Emergency fund target updated."
            }
        }
    }

    fun reconcileWallet(
        walletId: WalletId,
        actualBalanceIdr: Long,
        note: String? = null
    ) {
        launchAction {
            val txId = repository.reconcileWalletBalance(
                walletId = walletId,
                actualBalanceIdr = actualBalanceIdr,
                note = note,
                nowEpochMillis = nowProvider()
            )
            if (txId == null) {
                "${walletId.displayName} balance is already up to date."
            } else {
                "${walletId.displayName} balance reconciled."
            }
        }
    }

    fun addSinkingGoal(
        title: String,
        targetAmountIdr: Long,
        notes: String? = null
    ) {
        launchAction {
            repository.addSinkingGoal(
                title = title,
                targetAmountIdr = targetAmountIdr,
                notes = notes,
                walletId = WalletId.SEABANK,
                nowEpochMillis = nowProvider()
            )
            "Bucket list goal added."
        }
    }

    fun deleteSinkingGoal(goalId: Long) {
        launchAction {
            repository.deleteSinkingGoal(goalId)
            "Bucket list goal removed."
        }
    }

    fun markSinkingGoalPurchased(
        goalId: Long,
        purchasedAmountIdr: Long? = null,
        note: String? = null
    ) {
        launchAction {
            repository.markSinkingGoalPurchased(
                goalId = goalId,
                purchasedAmountIdr = purchasedAmountIdr,
                note = note,
                nowEpochMillis = nowProvider()
            )
            "Goal marked as purchased from SeaBank."
        }
    }

    fun recordExpense(
        walletId: WalletId,
        amountIdr: Long,
        category: ExpenseCategory,
        note: String? = null
    ) {
        launchAction {
            repository.recordExpense(
                walletId = walletId,
                amountIdr = amountIdr,
                category = category,
                note = note,
                occurredAtEpochMillis = nowProvider()
            )
            "Expense recorded."
        }
    }

    fun recordIncome(
        walletId: WalletId,
        amountIdr: Long,
        externalSource: String? = DEFAULT_INCOME_SOURCE,
        note: String? = null
    ) {
        launchAction {
            repository.recordIncome(
                walletId = walletId,
                amountIdr = amountIdr,
                externalSource = externalSource,
                note = note,
                occurredAtEpochMillis = nowProvider()
            )
            "Income recorded."
        }
    }

    fun recordInternalTransfer(
        fromWalletId: WalletId,
        toWalletId: WalletId,
        amountIdr: Long,
        note: String? = null
    ) {
        launchAction {
            repository.recordInternalTransfer(
                fromWalletId = fromWalletId,
                toWalletId = toWalletId,
                amountIdr = amountIdr,
                note = note,
                occurredAtEpochMillis = nowProvider()
            )
            "Transfer recorded."
        }
    }

    fun recordInvestmentTransfer(
        fromWalletId: WalletId,
        amountIdr: Long,
        externalDestination: String = DEFAULT_INVESTMENT_DESTINATION,
        note: String? = null
    ) {
        launchAction {
            repository.recordInvestmentTransfer(
                fromWalletId = fromWalletId,
                amountIdr = amountIdr,
                externalDestination = externalDestination,
                note = note,
                occurredAtEpochMillis = nowProvider()
            )
            "Investment transfer recorded."
        }
    }

    fun deleteTransaction(transactionId: Long) {
        launchAction {
            val deleted = repository.deleteTransaction(transactionId)
            if (deleted) {
                "Transaction deleted and balance restored."
            } else {
                "Transaction no longer exists."
            }
        }
    }

    fun clearMessages() {
        _messages.value = null to null
    }

    private fun launchAction(block: suspend () -> String?) {
        viewModelScope.launch {
            try {
                val successMessage = block()
                _messages.value = successMessage to null
            } catch (e: IllegalArgumentException) {
                _messages.value = null to (e.message ?: "Invalid input.")
            } catch (e: IllegalStateException) {
                _messages.value = null to (e.message ?: "Unable to complete action.")
            }
        }
    }

    companion object {
        private const val RECENT_TRANSACTIONS_LIMIT = 50
        private const val STOP_TIMEOUT_MILLIS = 5_000L
        private const val DEFAULT_INCOME_SOURCE = "Krom"
        private const val DEFAULT_INVESTMENT_DESTINATION = "Bank Jago"

        fun factory(repository: FinanceRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                FinanceViewModel(repository = repository)
            }
        }
    }
}
