package com.stellar.app.feature.finance.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.stellar.app.R
import com.stellar.app.core.ui.theme.StellarInfo
import com.stellar.app.core.ui.theme.StellarInfoContainer
import com.stellar.app.core.ui.theme.StellarPositive
import com.stellar.app.core.ui.theme.StellarPositiveContainer
import com.stellar.app.core.ui.theme.StellarPrimary
import com.stellar.app.core.ui.theme.StellarPrimaryContainer
import com.stellar.app.core.ui.theme.StellarSecondary
import com.stellar.app.core.ui.theme.StellarSecondaryContainer
import com.stellar.app.core.ui.theme.StellarTheme
import com.stellar.app.feature.finance.domain.IdrFormatter
import com.stellar.app.feature.finance.domain.SinkingGoal
import com.stellar.app.feature.finance.domain.Wallet
import com.stellar.app.feature.finance.domain.WalletId
import com.stellar.app.feature.finance.previewFinanceUiState
import kotlin.math.roundToInt

@Composable
fun LiquidWalletsSection(
    liquidWallets: List<Wallet>,
    totalLiquidBalanceIdr: Long,
    onWalletReconcileClick: (Wallet) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.finance_liquid_wallets_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                SectionBadge(
                    text = stringResource(R.string.finance_device_1_badge),
                    containerColor = StellarPrimaryContainer,
                    contentColor = StellarPrimary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.finance_total_liquid_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = IdrFormatter.format(totalLiquidBalanceIdr),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            liquidWallets.forEach { wallet ->
                LiquidWalletCard(
                    wallet = wallet,
                    onReconcileClick = { onWalletReconcileClick(wallet) }
                )
            }
        }
    }
}

@Composable
private fun LiquidWalletCard(
    wallet: Wallet,
    onReconcileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, tint, container) = when (wallet.id) {
        WalletId.SHOPEEPAY -> Triple(
            Icons.Rounded.AccountBalanceWallet,
            StellarPrimary,
            StellarPrimaryContainer
        )
        WalletId.DANA -> Triple(
            Icons.Rounded.AccountBalance,
            StellarInfo,
            StellarInfoContainer
        )
        else -> Triple(
            Icons.Rounded.Payments,
            StellarPositive,
            StellarPositiveContainer
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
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
                    .background(container, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = wallet.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = IdrFormatter.format(wallet.balanceIdr),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            TextButton(
                onClick = onReconcileClick,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = stringResource(R.string.finance_reconcile),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
fun PassiveVaultsSection(
    superbankWallet: Wallet?,
    seabankWallet: Wallet?,
    activeSinkingGoals: List<SinkingGoal>,
    purchasedSinkingGoals: List<SinkingGoal>,
    onReconcileWalletClick: (Wallet) -> Unit,
    onSetSuperbankTargetClick: (Wallet) -> Unit,
    onAddSinkingGoalClick: () -> Unit,
    onMarkGoalPurchasedClick: (SinkingGoal) -> Unit,
    onDeleteGoalClick: (SinkingGoal) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.finance_device_2_vaults_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            SectionBadge(
                text = stringResource(R.string.finance_device_2_badge),
                containerColor = StellarSecondaryContainer,
                contentColor = StellarSecondary
            )
        }

        superbankWallet?.let { wallet ->
            SuperbankEmergencyFundCard(
                wallet = wallet,
                onReconcileClick = { onReconcileWalletClick(wallet) },
                onSetTargetClick = { onSetSuperbankTargetClick(wallet) }
            )
        }

        seabankWallet?.let { wallet ->
            SeaBankSinkingFundCard(
                wallet = wallet,
                activeGoals = activeSinkingGoals,
                purchasedGoals = purchasedSinkingGoals,
                onReconcileClick = { onReconcileWalletClick(wallet) },
                onAddGoalClick = onAddSinkingGoalClick,
                onMarkGoalPurchasedClick = onMarkGoalPurchasedClick,
                onDeleteGoalClick = onDeleteGoalClick
            )
        }
    }
}

@Composable
private fun SuperbankEmergencyFundCard(
    wallet: Wallet,
    onReconcileClick: () -> Unit,
    onSetTargetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = wallet.progressFraction
    val targetIdr = wallet.targetAmountIdr

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VaultCardHeader(
                title = wallet.displayName,
                subtitle = stringResource(R.string.finance_emergency_fund_subtitle),
                balanceIdr = wallet.balanceIdr,
                icon = Icons.Rounded.Shield,
                accentColor = StellarPositive,
                containerColor = StellarPositiveContainer
            )

            if (targetIdr != null && progress != null) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${stringResource(R.string.finance_target_label)}: ${IdrFormatter.format(targetIdr)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(progress * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = StellarPositive
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = StellarPositive,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        drawStopIndicator = {}
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.finance_target_not_set),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReconcileClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.finance_reconcile),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onSetTargetClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.finance_set_target),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SeaBankSinkingFundCard(
    wallet: Wallet,
    activeGoals: List<SinkingGoal>,
    purchasedGoals: List<SinkingGoal>,
    onReconcileClick: () -> Unit,
    onAddGoalClick: () -> Unit,
    onMarkGoalPurchasedClick: (SinkingGoal) -> Unit,
    onDeleteGoalClick: (SinkingGoal) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VaultCardHeader(
                title = wallet.displayName,
                subtitle = stringResource(R.string.finance_sinking_fund_subtitle),
                balanceIdr = wallet.balanceIdr,
                icon = Icons.Rounded.Savings,
                accentColor = StellarInfo,
                containerColor = StellarInfoContainer
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReconcileClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.finance_reconcile),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onAddGoalClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.finance_add_goal),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (activeGoals.isEmpty() && purchasedGoals.isEmpty()) {
                Text(
                    text = stringResource(R.string.finance_no_sinking_goals),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    activeGoals.forEach { goal ->
                        ActiveSinkingGoalRow(
                            goal = goal,
                            seaBankBalanceIdr = wallet.balanceIdr,
                            onMarkPurchasedClick = { onMarkGoalPurchasedClick(goal) },
                            onDeleteClick = { onDeleteGoalClick(goal) }
                        )
                    }

                    purchasedGoals.forEach { goal ->
                        PurchasedSinkingGoalRow(
                            goal = goal,
                            onDeleteClick = { onDeleteGoalClick(goal) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveSinkingGoalRow(
    goal: SinkingGoal,
    seaBankBalanceIdr: Long,
    onMarkPurchasedClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val readiness = if (goal.targetAmountIdr <= 0L || seaBankBalanceIdr <= 0L) {
        0f
    } else {
        (seaBankBalanceIdr.toDouble() / goal.targetAmountIdr.toDouble()).toFloat().coerceIn(0f, 1f)
    }
    val isFunded = seaBankBalanceIdr >= goal.targetAmountIdr

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${stringResource(R.string.finance_target_label)}: ${IdrFormatter.format(goal.targetAmountIdr)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "${(readiness * 100f).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = if (isFunded) StellarPositive else StellarInfo
            )
        }

        LinearProgressIndicator(
            progress = { readiness },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = if (isFunded) StellarPositive else StellarInfo,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            drawStopIndicator = {}
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onMarkPurchasedClick,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = StellarPositive,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(R.string.finance_mark_purchased),
                    style = MaterialTheme.typography.labelMedium,
                    color = StellarPositive
                )
            }

            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.finance_action_delete),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PurchasedSinkingGoalRow(
    goal: SinkingGoal,
    onDeleteClick: () -> Unit
) {
    val finalAmountIdr = goal.purchasedAmountIdr ?: goal.targetAmountIdr
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = StellarPositive,
            modifier = Modifier.size(18.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = goal.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = IdrFormatter.format(finalAmountIdr),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SectionBadge(
            text = stringResource(R.string.finance_purchased_badge),
            containerColor = StellarPositiveContainer,
            contentColor = StellarPositive
        )
        IconButton(
            onClick = onDeleteClick,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = stringResource(R.string.finance_action_delete),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun VaultCardHeader(
    title: String,
    subtitle: String,
    balanceIdr: Long,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(containerColor, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = IdrFormatter.format(balanceIdr),
            style = MaterialTheme.typography.titleMedium,
            color = accentColor
        )
    }
}

@Composable
private fun SectionBadge(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Preview(
    name = "Liquid Wallets & Passive Vaults",
    showBackground = true,
    backgroundColor = 0xFF000000
)
@Composable
internal fun WalletsAndVaultsSectionPreview() {
    val sample = previewFinanceUiState()
    StellarTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            LiquidWalletsSection(
                liquidWallets = sample.liquidWallets,
                totalLiquidBalanceIdr = sample.totalLiquidBalanceIdr,
                onWalletReconcileClick = {}
            )
            PassiveVaultsSection(
                superbankWallet = sample.superbankWallet,
                seabankWallet = sample.seabankWallet,
                activeSinkingGoals = sample.activeSinkingGoals,
                purchasedSinkingGoals = sample.purchasedSinkingGoals,
                onReconcileWalletClick = {},
                onSetSuperbankTargetClick = {},
                onAddSinkingGoalClick = {},
                onMarkGoalPurchasedClick = {},
                onDeleteGoalClick = {}
            )
        }
    }
}
