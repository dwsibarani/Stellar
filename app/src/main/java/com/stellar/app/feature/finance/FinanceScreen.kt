package com.stellar.app.feature.finance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stellar.app.R
import com.stellar.app.core.ui.theme.StellarTheme
import com.stellar.app.feature.finance.components.AddSinkingGoalDialog
import com.stellar.app.feature.finance.components.AddTransactionDialog
import com.stellar.app.feature.finance.components.ConfirmDeleteDialog
import com.stellar.app.feature.finance.components.LiquidWalletsSection
import com.stellar.app.feature.finance.components.MarkGoalPurchasedDialog
import com.stellar.app.feature.finance.components.PassiveVaultsSection
import com.stellar.app.feature.finance.components.PaydayCycleDialog
import com.stellar.app.feature.finance.components.RecentTransactionsSection
import com.stellar.app.feature.finance.components.ReconcileWalletDialog
import com.stellar.app.feature.finance.components.SafeToSpendCard
import com.stellar.app.feature.finance.components.SuperbankTargetDialog
import com.stellar.app.feature.finance.data.FinanceRepository
import com.stellar.app.feature.finance.domain.ExpenseCategory
import com.stellar.app.feature.finance.domain.FinanceTransaction
import com.stellar.app.feature.finance.domain.IdrFormatter
import com.stellar.app.feature.finance.domain.SinkingGoal
import com.stellar.app.feature.finance.domain.Wallet
import com.stellar.app.feature.finance.domain.WalletId

private sealed interface FinanceDialogState {
    data object None : FinanceDialogState
    data object AddTransaction : FinanceDialogState
    data object EditCycle : FinanceDialogState
    data object StartNewCycle : FinanceDialogState
    data class ReconcileWallet(val wallet: Wallet) : FinanceDialogState
    data class SuperbankTarget(val wallet: Wallet) : FinanceDialogState
    data object AddSinkingGoal : FinanceDialogState
    data class MarkGoalPurchased(val goal: SinkingGoal) : FinanceDialogState
    data class ConfirmDeleteTransaction(val transaction: FinanceTransaction) : FinanceDialogState
    data class ConfirmDeleteGoal(val goal: SinkingGoal) : FinanceDialogState
}

@Composable
fun FinanceScreen(
    modifier: Modifier = Modifier,
    financeRepository: FinanceRepository? = null
) {
    if (LocalInspectionMode.current || financeRepository == null) {
        FinanceScreenContent(
            uiState = previewFinanceUiState(),
            onUpdateCycleBudget = { _, _, _ -> },
            onStartNewCycle = { _, _, _ -> },
            onUpdateSuperbankTarget = {},
            onReconcileWallet = { _, _, _ -> },
            onAddSinkingGoal = { _, _, _ -> },
            onDeleteSinkingGoal = {},
            onMarkGoalPurchased = { _, _, _ -> },
            onRecordExpense = { _, _, _, _ -> },
            onRecordIncome = { _, _, _, _ -> },
            onRecordTransfer = { _, _, _, _ -> },
            onRecordInvestment = { _, _, _, _ -> },
            onDeleteTransaction = {},
            onClearMessages = {},
            modifier = modifier
        )
        return
    }

    val viewModel: FinanceViewModel = viewModel(
        factory = FinanceViewModel.factory(financeRepository)
    )
    val uiState by viewModel.uiState.collectAsState()

    FinanceScreenContent(
        uiState = uiState,
        onUpdateCycleBudget = { budgetIdr, targetEndMillis, label ->
            viewModel.updateActiveCycleBudget(
                monthlyBudgetIdr = budgetIdr,
                targetEndEpochMillis = targetEndMillis,
                label = label
            )
        },
        onStartNewCycle = { budgetIdr, targetEndMillis, label ->
            viewModel.startNewPaydayCycle(
                monthlyBudgetIdr = budgetIdr,
                targetEndEpochMillis = targetEndMillis,
                label = label
            )
        },
        onUpdateSuperbankTarget = viewModel::updateSuperbankTarget,
        onReconcileWallet = { walletId, actualBalanceIdr, note ->
            viewModel.reconcileWallet(
                walletId = walletId,
                actualBalanceIdr = actualBalanceIdr,
                note = note
            )
        },
        onAddSinkingGoal = viewModel::addSinkingGoal,
        onDeleteSinkingGoal = viewModel::deleteSinkingGoal,
        onMarkGoalPurchased = { goalId, purchasedAmountIdr, note ->
            viewModel.markSinkingGoalPurchased(
                goalId = goalId,
                purchasedAmountIdr = purchasedAmountIdr,
                note = note
            )
        },
        onRecordExpense = viewModel::recordExpense,
        onRecordIncome = viewModel::recordIncome,
        onRecordTransfer = viewModel::recordInternalTransfer,
        onRecordInvestment = viewModel::recordInvestmentTransfer,
        onDeleteTransaction = viewModel::deleteTransaction,
        onClearMessages = viewModel::clearMessages,
        modifier = modifier
    )
}

@Composable
fun FinanceScreenContent(
    uiState: FinanceUiState,
    onUpdateCycleBudget: (monthlyBudgetIdr: Long, targetEndEpochMillis: Long, label: String) -> Unit,
    onStartNewCycle: (monthlyBudgetIdr: Long, targetEndEpochMillis: Long, label: String) -> Unit,
    onUpdateSuperbankTarget: (targetAmountIdr: Long?) -> Unit,
    onReconcileWallet: (walletId: WalletId, actualBalanceIdr: Long, note: String?) -> Unit,
    onAddSinkingGoal: (title: String, targetAmountIdr: Long, notes: String?) -> Unit,
    onDeleteSinkingGoal: (goalId: Long) -> Unit,
    onMarkGoalPurchased: (goalId: Long, purchasedAmountIdr: Long, note: String?) -> Unit,
    onRecordExpense: (WalletId, Long, ExpenseCategory, String?) -> Unit,
    onRecordIncome: (WalletId, Long, String?, String?) -> Unit,
    onRecordTransfer: (WalletId, WalletId, Long, String?) -> Unit,
    onRecordInvestment: (WalletId, Long, String, String?) -> Unit,
    onDeleteTransaction: (transactionId: Long) -> Unit,
    onClearMessages: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var dialogState by remember { mutableStateOf<FinanceDialogState>(FinanceDialogState.None) }

    val activeMessage = uiState.errorMessage ?: uiState.statusMessage
    LaunchedEffect(activeMessage) {
        if (!activeMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(activeMessage)
            onClearMessages()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { dialogState = FinanceDialogState.AddTransaction },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.finance_add_transaction)
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 20.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "finance_header") {
                FinanceHeader(totalCombinedBalanceIdr = uiState.totalCombinedBalanceIdr)
            }

            item(key = "safe_to_spend_card") {
                SafeToSpendCard(
                    activeCycle = uiState.activeCycle,
                    safeToSpend = uiState.safeToSpend,
                    onSetBudgetClick = { dialogState = FinanceDialogState.EditCycle },
                    onStartNewCycleClick = { dialogState = FinanceDialogState.StartNewCycle }
                )
            }

            item(key = "liquid_wallets_section") {
                LiquidWalletsSection(
                    liquidWallets = uiState.liquidWallets,
                    totalLiquidBalanceIdr = uiState.totalLiquidBalanceIdr,
                    onWalletReconcileClick = { wallet ->
                        dialogState = FinanceDialogState.ReconcileWallet(wallet)
                    }
                )
            }

            item(key = "passive_vaults_section") {
                PassiveVaultsSection(
                    superbankWallet = uiState.superbankWallet,
                    seabankWallet = uiState.seabankWallet,
                    activeSinkingGoals = uiState.activeSinkingGoals,
                    purchasedSinkingGoals = uiState.purchasedSinkingGoals,
                    onReconcileWalletClick = { wallet ->
                        dialogState = FinanceDialogState.ReconcileWallet(wallet)
                    },
                    onSetSuperbankTargetClick = { wallet ->
                        dialogState = FinanceDialogState.SuperbankTarget(wallet)
                    },
                    onAddSinkingGoalClick = { dialogState = FinanceDialogState.AddSinkingGoal },
                    onMarkGoalPurchasedClick = { goal ->
                        dialogState = FinanceDialogState.MarkGoalPurchased(goal)
                    },
                    onDeleteGoalClick = { goal ->
                        dialogState = FinanceDialogState.ConfirmDeleteGoal(goal)
                    }
                )
            }

            item(key = "recent_transactions_section") {
                RecentTransactionsSection(
                    transactions = uiState.recentTransactions,
                    onDeleteTransactionClick = { transaction ->
                        dialogState = FinanceDialogState.ConfirmDeleteTransaction(transaction)
                    }
                )
            }
        }
    }

    when (val current = dialogState) {
        FinanceDialogState.None -> Unit

        FinanceDialogState.AddTransaction -> {
            AddTransactionDialog(
                onDismiss = { dialogState = FinanceDialogState.None },
                onRecordExpense = onRecordExpense,
                onRecordIncome = onRecordIncome,
                onRecordTransfer = onRecordTransfer,
                onRecordInvestment = onRecordInvestment
            )
        }

        FinanceDialogState.EditCycle -> {
            PaydayCycleDialog(
                isNewCycle = false,
                activeCycle = uiState.activeCycle,
                remainingDays = uiState.safeToSpend?.remainingDays ?: 30,
                onDismiss = { dialogState = FinanceDialogState.None },
                onConfirm = onUpdateCycleBudget
            )
        }

        FinanceDialogState.StartNewCycle -> {
            PaydayCycleDialog(
                isNewCycle = true,
                activeCycle = uiState.activeCycle,
                remainingDays = 30,
                onDismiss = { dialogState = FinanceDialogState.None },
                onConfirm = onStartNewCycle
            )
        }

        is FinanceDialogState.ReconcileWallet -> {
            ReconcileWalletDialog(
                wallet = current.wallet,
                onDismiss = { dialogState = FinanceDialogState.None },
                onConfirm = { actualBalanceIdr, note ->
                    onReconcileWallet(current.wallet.id, actualBalanceIdr, note)
                }
            )
        }

        is FinanceDialogState.SuperbankTarget -> {
            SuperbankTargetDialog(
                wallet = current.wallet,
                onDismiss = { dialogState = FinanceDialogState.None },
                onConfirm = onUpdateSuperbankTarget
            )
        }

        FinanceDialogState.AddSinkingGoal -> {
            AddSinkingGoalDialog(
                onDismiss = { dialogState = FinanceDialogState.None },
                onConfirm = onAddSinkingGoal
            )
        }

        is FinanceDialogState.MarkGoalPurchased -> {
            MarkGoalPurchasedDialog(
                goal = current.goal,
                onDismiss = { dialogState = FinanceDialogState.None },
                onConfirm = { amountIdr, note ->
                    onMarkGoalPurchased(current.goal.id, amountIdr, note)
                }
            )
        }

        is FinanceDialogState.ConfirmDeleteTransaction -> {
            val tx = current.transaction
            ConfirmDeleteDialog(
                title = stringResource(R.string.finance_action_delete),
                message = "${tx.type.displayName} · ${IdrFormatter.format(tx.amountIdr)} (${tx.walletId.displayName})",
                onDismiss = { dialogState = FinanceDialogState.None },
                onConfirm = { onDeleteTransaction(tx.id) }
            )
        }

        is FinanceDialogState.ConfirmDeleteGoal -> {
            val goal = current.goal
            ConfirmDeleteDialog(
                title = stringResource(R.string.finance_action_delete),
                message = "${goal.title} · ${IdrFormatter.format(goal.targetAmountIdr)}",
                onDismiss = { dialogState = FinanceDialogState.None },
                onConfirm = { onDeleteSinkingGoal(goal.id) }
            )
        }
    }
}

@Composable
private fun FinanceHeader(
    totalCombinedBalanceIdr: Long,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.finance_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = stringResource(R.string.finance_total_balance_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = IdrFormatter.format(totalCombinedBalanceIdr),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(
    name = "Finance Screen (AMOLED)",
    showBackground = true,
    backgroundColor = 0xFF000000
)
@Composable
internal fun FinanceScreenPreview() {
    StellarTheme {
        FinanceScreenContent(
            uiState = previewFinanceUiState(),
            onUpdateCycleBudget = { _, _, _ -> },
            onStartNewCycle = { _, _, _ -> },
            onUpdateSuperbankTarget = {},
            onReconcileWallet = { _, _, _ -> },
            onAddSinkingGoal = { _, _, _ -> },
            onDeleteSinkingGoal = {},
            onMarkGoalPurchased = { _, _, _ -> },
            onRecordExpense = { _, _, _, _ -> },
            onRecordIncome = { _, _, _, _ -> },
            onRecordTransfer = { _, _, _, _ -> },
            onRecordInvestment = { _, _, _, _ -> },
            onDeleteTransaction = {},
            onClearMessages = {}
        )
    }
}
