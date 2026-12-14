package com.stellar.app.feature.finance.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.stellar.app.R
import com.stellar.app.core.ui.theme.StellarInfo
import com.stellar.app.core.ui.theme.StellarInfoContainer
import com.stellar.app.core.ui.theme.StellarNegative
import com.stellar.app.core.ui.theme.StellarNegativeContainer
import com.stellar.app.core.ui.theme.StellarPositive
import com.stellar.app.core.ui.theme.StellarPositiveContainer
import com.stellar.app.core.ui.theme.StellarPrimary
import com.stellar.app.core.ui.theme.StellarPrimaryContainer
import com.stellar.app.core.ui.theme.StellarWarning
import com.stellar.app.core.ui.theme.StellarWarningContainer
import com.stellar.app.feature.finance.domain.ExpenseCategory
import com.stellar.app.feature.finance.domain.IdrFormatter
import com.stellar.app.feature.finance.domain.PaydayCycle
import com.stellar.app.feature.finance.domain.SinkingGoal
import com.stellar.app.feature.finance.domain.Wallet
import com.stellar.app.feature.finance.domain.WalletId
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DEFAULT_CYCLE_LABEL_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MMM yyyy", Locale.US)

enum class AddTransactionMode {
    EXPENSE,
    INCOME,
    TRANSFER,
    INVESTMENT
}

@Composable
fun AddTransactionDialog(
    onDismiss: () -> Unit,
    onRecordExpense: (WalletId, Long, ExpenseCategory, String?) -> Unit,
    onRecordIncome: (WalletId, Long, String?, String?) -> Unit,
    onRecordTransfer: (WalletId, WalletId, Long, String?) -> Unit,
    onRecordInvestment: (WalletId, Long, String, String?) -> Unit
) {
    var mode by remember { mutableStateOf(AddTransactionMode.EXPENSE) }
    var amountInput by remember { mutableStateOf("") }
    var selectedWallet by remember { mutableStateOf(WalletId.SHOPEEPAY) }
    var destinationWallet by remember { mutableStateOf(WalletId.DANA) }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.STAPLE_FOOD) }
    var externalSourceInput by remember { mutableStateOf("Krom") }
    var externalDestinationInput by remember { mutableStateOf("Bank Jago") }
    var noteInput by remember { mutableStateOf("") }

    val parsedAmount = IdrFormatter.parseInput(amountInput)
    val isValid = parsedAmount != null &&
        parsedAmount > 0L &&
        (mode != AddTransactionMode.TRANSFER || selectedWallet != destinationWallet)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = stringResource(R.string.finance_add_transaction),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ModeChip(
                        label = stringResource(R.string.finance_tx_expense),
                        selected = mode == AddTransactionMode.EXPENSE,
                        accentColor = StellarNegative,
                        containerColor = StellarNegativeContainer,
                        onClick = { mode = AddTransactionMode.EXPENSE }
                    )
                    ModeChip(
                        label = stringResource(R.string.finance_tx_income),
                        selected = mode == AddTransactionMode.INCOME,
                        accentColor = StellarPositive,
                        containerColor = StellarPositiveContainer,
                        onClick = { mode = AddTransactionMode.INCOME }
                    )
                    ModeChip(
                        label = stringResource(R.string.finance_record_transfer),
                        selected = mode == AddTransactionMode.TRANSFER,
                        accentColor = StellarInfo,
                        containerColor = StellarInfoContainer,
                        onClick = {
                            mode = AddTransactionMode.TRANSFER
                            if (destinationWallet == selectedWallet) {
                                destinationWallet = WalletId.entries.first { it != selectedWallet }
                            }
                        }
                    )
                    ModeChip(
                        label = stringResource(R.string.finance_record_investment),
                        selected = mode == AddTransactionMode.INVESTMENT,
                        accentColor = StellarInfo,
                        containerColor = StellarInfoContainer,
                        onClick = { mode = AddTransactionMode.INVESTMENT }
                    )
                }

                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text(stringResource(R.string.finance_field_amount_idr)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = parsedAmount?.let { value ->
                        { Text(IdrFormatter.format(value)) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                val primaryWalletLabel = when (mode) {
                    AddTransactionMode.TRANSFER,
                    AddTransactionMode.INVESTMENT -> stringResource(R.string.finance_field_from_wallet)
                    else -> stringResource(R.string.finance_field_wallet)
                }
                WalletChipPicker(
                    label = primaryWalletLabel,
                    wallets = WalletId.entries,
                    selected = selectedWallet,
                    onSelect = { chosen ->
                        selectedWallet = chosen
                        if (mode == AddTransactionMode.TRANSFER && destinationWallet == chosen) {
                            destinationWallet = WalletId.entries.first { it != chosen }
                        }
                    }
                )

                when (mode) {
                    AddTransactionMode.EXPENSE -> {
                        ExpenseCategoryPicker(
                            selected = selectedCategory,
                            onSelect = { selectedCategory = it }
                        )
                    }

                    AddTransactionMode.INCOME -> {
                        OutlinedTextField(
                            value = externalSourceInput,
                            onValueChange = { externalSourceInput = it },
                            label = { Text(stringResource(R.string.finance_field_source)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    AddTransactionMode.TRANSFER -> {
                        WalletChipPicker(
                            label = stringResource(R.string.finance_field_to_wallet),
                            wallets = WalletId.entries.filter { it != selectedWallet },
                            selected = destinationWallet,
                            onSelect = { destinationWallet = it }
                        )
                    }

                    AddTransactionMode.INVESTMENT -> {
                        OutlinedTextField(
                            value = externalDestinationInput,
                            onValueChange = { externalDestinationInput = it },
                            label = { Text(stringResource(R.string.finance_field_destination)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text(stringResource(R.string.finance_field_note_optional)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.finance_action_cancel))
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    val validAmount = parsedAmount ?: return@Button
                    val normalizedNote = noteInput.trim().takeIf { it.isNotEmpty() }
                    when (mode) {
                        AddTransactionMode.EXPENSE -> onRecordExpense(
                            selectedWallet,
                            validAmount,
                            selectedCategory,
                            normalizedNote
                        )

                        AddTransactionMode.INCOME -> onRecordIncome(
                            selectedWallet,
                            validAmount,
                            externalSourceInput.trim().takeIf { it.isNotEmpty() },
                            normalizedNote
                        )

                        AddTransactionMode.TRANSFER -> onRecordTransfer(
                            selectedWallet,
                            destinationWallet,
                            validAmount,
                            normalizedNote
                        )

                        AddTransactionMode.INVESTMENT -> onRecordInvestment(
                            selectedWallet,
                            validAmount,
                            externalDestinationInput.trim().ifEmpty { "Bank Jago" },
                            normalizedNote
                        )
                    }
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.finance_action_save))
            }
        }
    )
}

@Composable
fun PaydayCycleDialog(
    isNewCycle: Boolean,
    activeCycle: PaydayCycle?,
    remainingDays: Int,
    onDismiss: () -> Unit,
    onConfirm: (monthlyBudgetIdr: Long, targetEndEpochMillis: Long, label: String) -> Unit
) {
    val zoneId = remember { ZoneId.systemDefault() }
    val defaultLabel = remember(isNewCycle, activeCycle) {
        if (!isNewCycle && !activeCycle?.label.isNullOrBlank()) {
            activeCycle.label
        } else {
            "${LocalDate.now(zoneId).format(DEFAULT_CYCLE_LABEL_FORMATTER)} Cycle"
        }
    }
    var labelInput by remember(defaultLabel) { mutableStateOf(defaultLabel) }
    var budgetInput by remember(isNewCycle, activeCycle) {
        val initial = activeCycle?.monthlyBudgetIdr?.takeIf { it > 0L }?.toString().orEmpty()
        mutableStateOf(initial)
    }
    var durationDaysInput by remember(isNewCycle, remainingDays) {
        val initialDays = if (isNewCycle) 30 else remainingDays.coerceAtLeast(1)
        mutableStateOf(initialDays.toString())
    }

    val parsedBudget = if (budgetInput.isBlank()) 0L else IdrFormatter.parseInput(budgetInput)
    val parsedDays = durationDaysInput.trim().toIntOrNull()
    val isValid = parsedBudget != null && parsedBudget >= 0L && parsedDays != null && parsedDays >= 1

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = stringResource(
                    if (isNewCycle) R.string.finance_start_new_cycle else R.string.finance_edit_budget
                ),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = labelInput,
                    onValueChange = { labelInput = it },
                    label = { Text(stringResource(R.string.finance_field_cycle_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = budgetInput,
                    onValueChange = { budgetInput = it },
                    label = { Text(stringResource(R.string.finance_cycle_budget_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = parsedBudget?.let { value ->
                        { Text(IdrFormatter.format(value)) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = durationDaysInput,
                    onValueChange = { durationDaysInput = it },
                    label = { Text(stringResource(R.string.finance_field_cycle_duration_days)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.finance_action_cancel))
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    val budget = parsedBudget ?: return@Button
                    val days = parsedDays ?: return@Button
                    val targetEndEpochMillis = LocalDate.now(zoneId)
                        .plusDays(days.toLong() - 1L)
                        .atTime(23, 59, 59)
                        .atZone(zoneId)
                        .toInstant()
                        .toEpochMilli()
                    val resolvedLabel = labelInput.trim().ifEmpty { defaultLabel }
                    onConfirm(budget, targetEndEpochMillis, resolvedLabel)
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.finance_action_save))
            }
        }
    )
}

@Composable
fun ReconcileWalletDialog(
    wallet: Wallet,
    onDismiss: () -> Unit,
    onConfirm: (actualBalanceIdr: Long, note: String?) -> Unit
) {
    var actualBalanceInput by remember(wallet.id) { mutableStateOf(wallet.balanceIdr.toString()) }
    var noteInput by remember(wallet.id) { mutableStateOf("") }

    val parsedBalance = parseSignedIdrInput(actualBalanceInput)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = stringResource(R.string.finance_reconcile_title, wallet.displayName),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.finance_reconcile_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = actualBalanceInput,
                    onValueChange = { actualBalanceInput = it },
                    label = { Text(stringResource(R.string.finance_field_actual_balance)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = parsedBalance?.let { value ->
                        val diff = value - wallet.balanceIdr
                        {
                            Text(
                                "${IdrFormatter.format(value)} (${IdrFormatter.format(diff, includeSign = true)})"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text(stringResource(R.string.finance_field_note_optional)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.finance_action_cancel))
            }
        },
        confirmButton = {
            Button(
                enabled = parsedBalance != null,
                onClick = {
                    val actual = parsedBalance ?: return@Button
                    onConfirm(actual, noteInput.trim().takeIf { it.isNotEmpty() })
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.finance_action_confirm))
            }
        }
    )
}

@Composable
fun SuperbankTargetDialog(
    wallet: Wallet,
    onDismiss: () -> Unit,
    onConfirm: (targetAmountIdr: Long?) -> Unit
) {
    var targetInput by remember(wallet.id) {
        mutableStateOf(wallet.targetAmountIdr?.toString().orEmpty())
    }
    val parsedTarget = IdrFormatter.parseInput(targetInput)
    val isValid = parsedTarget != null && parsedTarget > 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = stringResource(R.string.finance_set_target_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = targetInput,
                    onValueChange = { targetInput = it },
                    label = { Text(stringResource(R.string.finance_field_target_amount)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = parsedTarget?.let { value ->
                        { Text(IdrFormatter.format(value)) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (wallet.targetAmountIdr != null) {
                    OutlinedButton(
                        onClick = {
                            onConfirm(null)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StellarNegative.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = stringResource(R.string.finance_clear_target),
                            color = StellarNegative
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.finance_action_cancel))
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    val validTarget = parsedTarget ?: return@Button
                    onConfirm(validTarget)
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.finance_action_save))
            }
        }
    )
}

@Composable
fun AddSinkingGoalDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, targetAmountIdr: Long, notes: String?) -> Unit
) {
    var titleInput by remember { mutableStateOf("") }
    var targetInput by remember { mutableStateOf("") }
    var notesInput by remember { mutableStateOf("") }

    val parsedTarget = IdrFormatter.parseInput(targetInput)
    val isValid = titleInput.trim().isNotEmpty() && parsedTarget != null && parsedTarget > 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = stringResource(R.string.finance_add_goal_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text(stringResource(R.string.finance_field_goal_title)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetInput,
                    onValueChange = { targetInput = it },
                    label = { Text(stringResource(R.string.finance_field_target_amount)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = parsedTarget?.let { value ->
                        { Text(IdrFormatter.format(value)) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text(stringResource(R.string.finance_field_note_optional)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.finance_action_cancel))
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    val target = parsedTarget ?: return@Button
                    onConfirm(
                        titleInput.trim(),
                        target,
                        notesInput.trim().takeIf { it.isNotEmpty() }
                    )
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.finance_action_save))
            }
        }
    )
}

@Composable
fun MarkGoalPurchasedDialog(
    goal: SinkingGoal,
    onDismiss: () -> Unit,
    onConfirm: (purchasedAmountIdr: Long, note: String?) -> Unit
) {
    var amountInput by remember(goal.id) { mutableStateOf(goal.targetAmountIdr.toString()) }
    var noteInput by remember(goal.id) { mutableStateOf(goal.notes.orEmpty()) }

    val parsedAmount = IdrFormatter.parseInput(amountInput)
    val isValid = parsedAmount != null && parsedAmount > 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = stringResource(R.string.finance_confirm_purchase_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.finance_confirm_purchase_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text(stringResource(R.string.finance_field_amount_idr)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = parsedAmount?.let { value ->
                        { Text(IdrFormatter.format(value)) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text(stringResource(R.string.finance_field_note_optional)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.finance_action_cancel))
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    val amount = parsedAmount ?: return@Button
                    onConfirm(amount, noteInput.trim().takeIf { it.isNotEmpty() })
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.finance_action_confirm))
            }
        }
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.finance_action_cancel))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = StellarNegativeContainer,
                    contentColor = StellarNegative
                )
            ) {
                Text(stringResource(R.string.finance_action_delete))
            }
        }
    )
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    containerColor: Color,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = containerColor,
            selectedLabelColor = accentColor
        )
    )
}

@Composable
private fun WalletChipPicker(
    label: String,
    wallets: List<WalletId>,
    selected: WalletId,
    onSelect: (WalletId) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            wallets.forEach { walletId ->
                FilterChip(
                    selected = walletId == selected,
                    onClick = { onSelect(walletId) },
                    label = {
                        Text(
                            text = walletId.displayName,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StellarPrimaryContainer,
                        selectedLabelColor = StellarPrimary
                    )
                )
            }
        }
    }
}

@Composable
private fun ExpenseCategoryPicker(
    selected: ExpenseCategory,
    onSelect: (ExpenseCategory) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(R.string.finance_field_category),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "· ${stringResource(R.string.finance_badge_essential)}",
                style = MaterialTheme.typography.labelMedium,
                color = StellarPositive
            )
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExpenseCategory.essentialCategories.forEach { category ->
                FilterChip(
                    selected = category == selected,
                    onClick = { onSelect(category) },
                    label = {
                        Text(
                            text = category.displayName,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StellarPositiveContainer,
                        selectedLabelColor = StellarPositive
                    )
                )
            }
        }

        Text(
            text = stringResource(R.string.finance_badge_non_essential),
            style = MaterialTheme.typography.labelMedium,
            color = StellarWarning
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExpenseCategory.nonEssentialCategories.forEach { category ->
                FilterChip(
                    selected = category == selected,
                    onClick = { onSelect(category) },
                    label = {
                        Text(
                            text = category.displayName,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StellarWarningContainer,
                        selectedLabelColor = StellarWarning
                    )
                )
            }
        }
    }
}

private fun parseSignedIdrInput(raw: String): Long? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val isNegative = trimmed.startsWith("-")
    val unsigned = trimmed.removePrefix("-").removePrefix("+")
    val parsedMagnitude = IdrFormatter.parseInput(unsigned) ?: return null
    return if (isNegative) -parsedMagnitude else parsedMagnitude
}
