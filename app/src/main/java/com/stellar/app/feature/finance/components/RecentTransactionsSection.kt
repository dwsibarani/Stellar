package com.stellar.app.feature.finance.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.stellar.app.R
import com.stellar.app.core.ui.theme.StellarInfo
import com.stellar.app.core.ui.theme.StellarInfoContainer
import com.stellar.app.core.ui.theme.StellarNegative
import com.stellar.app.core.ui.theme.StellarNegativeContainer
import com.stellar.app.core.ui.theme.StellarPositive
import com.stellar.app.core.ui.theme.StellarPositiveContainer
import com.stellar.app.core.ui.theme.StellarTheme
import com.stellar.app.core.ui.theme.StellarWarning
import com.stellar.app.core.ui.theme.StellarWarningContainer
import com.stellar.app.feature.finance.domain.FinanceTransaction
import com.stellar.app.feature.finance.domain.IdrFormatter
import com.stellar.app.feature.finance.domain.TransactionType
import com.stellar.app.feature.finance.previewFinanceUiState
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val TRANSACTION_TIME_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd MMM · HH:mm", Locale.US)

@Composable
fun RecentTransactionsSection(
    transactions: List<FinanceTransaction>,
    onDeleteTransactionClick: (FinanceTransaction) -> Unit,
    modifier: Modifier = Modifier,
    zoneId: ZoneId = ZoneId.systemDefault()
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.finance_recent_transactions_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        if (transactions.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text(
                    text = stringResource(R.string.finance_no_transactions),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(18.dp)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                transactions.forEach { transaction ->
                    TransactionRowCard(
                        transaction = transaction,
                        zoneId = zoneId,
                        onDeleteClick = { onDeleteTransactionClick(transaction) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionRowCard(
    transaction: FinanceTransaction,
    zoneId: ZoneId,
    onDeleteClick: () -> Unit
) {
    val visual = transactionVisualFor(transaction.type)
    val signedAmountIdr = when (transaction.type) {
        TransactionType.EXPENSE,
        TransactionType.INVESTMENT_TRANSFER,
        TransactionType.SINKING_PURCHASE -> -transaction.amountIdr

        TransactionType.INCOME,
        TransactionType.INTERNAL_TRANSFER,
        TransactionType.RECONCILE_ADJUSTMENT -> transaction.amountIdr
    }
    val includeSign = transaction.type != TransactionType.INTERNAL_TRANSFER
    val formattedAmount = IdrFormatter.format(signedAmountIdr, includeSign = includeSign)
    val amountColor = when (transaction.type) {
        TransactionType.EXPENSE -> StellarNegative
        TransactionType.INCOME -> StellarPositive
        TransactionType.RECONCILE_ADJUSTMENT -> {
            if (transaction.amountIdr >= 0L) StellarPositive else StellarNegative
        }

        TransactionType.INTERNAL_TRANSFER,
        TransactionType.INVESTMENT_TRANSFER,
        TransactionType.SINKING_PURCHASE -> StellarInfo
    }

    val title = transactionTitleFor(transaction)
    val routeSubtitle = transactionRouteFor(transaction)
    val timestampText = Instant.ofEpochMilli(transaction.occurredAtEpochMillis)
        .atZone(zoneId)
        .format(TRANSACTION_TIME_FORMATTER)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(visual.containerColor, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = null,
                    tint = visual.accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (transaction.type == TransactionType.EXPENSE) {
                        ExpenseEssentialChip(isEssential = transaction.isEssentialExpense)
                    }
                }

                Text(
                    text = routeSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val metaLine = if (!transaction.note.isNullOrBlank()) {
                    "${transaction.note} · $timestampText"
                } else {
                    timestampText
                }
                Text(
                    text = metaLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = formattedAmount,
                    style = MaterialTheme.typography.labelLarge,
                    color = amountColor,
                    maxLines = 1
                )
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.finance_action_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpenseEssentialChip(isEssential: Boolean) {
    val containerColor = if (isEssential) StellarPositiveContainer else StellarWarningContainer
    val contentColor = if (isEssential) StellarPositive else StellarWarning
    val labelRes = if (isEssential) {
        R.string.finance_badge_essential
    } else {
        R.string.finance_badge_non_essential
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = containerColor
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun transactionTitleFor(transaction: FinanceTransaction): String = when (transaction.type) {
    TransactionType.EXPENSE -> transaction.category?.displayName
        ?: stringResource(R.string.finance_tx_expense)
    TransactionType.INCOME -> stringResource(R.string.finance_tx_income)
    TransactionType.INTERNAL_TRANSFER -> stringResource(R.string.finance_tx_internal_transfer)
    TransactionType.INVESTMENT_TRANSFER -> stringResource(R.string.finance_tx_investment)
    TransactionType.SINKING_PURCHASE -> stringResource(R.string.finance_tx_sinking_purchase)
    TransactionType.RECONCILE_ADJUSTMENT -> stringResource(R.string.finance_tx_reconcile)
}

private fun transactionRouteFor(transaction: FinanceTransaction): String = when (transaction.type) {
    TransactionType.INTERNAL_TRANSFER -> {
        val target = transaction.counterpartyWalletId?.displayName ?: "-"
        "${transaction.walletId.displayName} → $target"
    }

    TransactionType.INVESTMENT_TRANSFER -> {
        val destination = transaction.externalDestination ?: "Bank Jago"
        "${transaction.walletId.displayName} → $destination"
    }

    TransactionType.INCOME -> {
        val source = transaction.externalDestination
        if (!source.isNullOrBlank()) {
            "$source → ${transaction.walletId.displayName}"
        } else {
            transaction.walletId.displayName
        }
    }

    TransactionType.EXPENSE,
    TransactionType.SINKING_PURCHASE,
    TransactionType.RECONCILE_ADJUSTMENT -> transaction.walletId.displayName
}

private data class TransactionVisual(
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color
)

private fun transactionVisualFor(type: TransactionType): TransactionVisual = when (type) {
    TransactionType.EXPENSE -> TransactionVisual(
        icon = Icons.Rounded.ArrowUpward,
        accentColor = StellarNegative,
        containerColor = StellarNegativeContainer
    )

    TransactionType.INCOME -> TransactionVisual(
        icon = Icons.Rounded.ArrowDownward,
        accentColor = StellarPositive,
        containerColor = StellarPositiveContainer
    )

    TransactionType.INTERNAL_TRANSFER -> TransactionVisual(
        icon = Icons.Rounded.SwapHoriz,
        accentColor = StellarInfo,
        containerColor = StellarInfoContainer
    )

    TransactionType.INVESTMENT_TRANSFER -> TransactionVisual(
        icon = Icons.AutoMirrored.Rounded.ShowChart,
        accentColor = StellarInfo,
        containerColor = StellarInfoContainer
    )

    TransactionType.SINKING_PURCHASE -> TransactionVisual(
        icon = Icons.Rounded.ShoppingBag,
        accentColor = StellarInfo,
        containerColor = StellarInfoContainer
    )

    TransactionType.RECONCILE_ADJUSTMENT -> TransactionVisual(
        icon = Icons.Rounded.Tune,
        accentColor = StellarWarning,
        containerColor = StellarWarningContainer
    )
}

@Preview(
    name = "Recent Transactions (Populated)",
    showBackground = true,
    backgroundColor = 0xFF000000
)
@Composable
internal fun RecentTransactionsSectionPreview() {
    val sample = previewFinanceUiState()
    StellarTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            RecentTransactionsSection(
                transactions = sample.recentTransactions,
                onDeleteTransactionClick = {},
                zoneId = ZoneId.of("Asia/Jakarta")
            )
        }
    }
}

@Preview(
    name = "Recent Transactions (Empty)",
    showBackground = true,
    backgroundColor = 0xFF000000
)
@Composable
internal fun RecentTransactionsEmptyPreview() {
    StellarTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            RecentTransactionsSection(
                transactions = emptyList(),
                onDeleteTransactionClick = {},
                zoneId = ZoneId.of("Asia/Jakarta")
            )
        }
    }
}
