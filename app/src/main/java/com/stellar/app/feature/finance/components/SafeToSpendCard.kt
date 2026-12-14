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
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.stellar.app.R
import com.stellar.app.core.ui.theme.StellarNegative
import com.stellar.app.core.ui.theme.StellarNegativeContainer
import com.stellar.app.core.ui.theme.StellarPositive
import com.stellar.app.core.ui.theme.StellarPrimary
import com.stellar.app.core.ui.theme.StellarPrimaryContainer
import com.stellar.app.core.ui.theme.StellarTheme
import com.stellar.app.core.ui.theme.StellarWarning
import com.stellar.app.core.ui.theme.StellarWarningContainer
import com.stellar.app.feature.finance.domain.IdrFormatter
import com.stellar.app.feature.finance.domain.PaydayCycle
import com.stellar.app.feature.finance.domain.SafeToSpendSnapshot
import com.stellar.app.feature.finance.previewFinanceUiState

@Composable
fun SafeToSpendCard(
    activeCycle: PaydayCycle?,
    safeToSpend: SafeToSpendSnapshot?,
    onSetBudgetClick: () -> Unit,
    onStartNewCycleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isConfigured = safeToSpend?.isBudgetConfigured == true
    val isOverBudget = safeToSpend?.isOverBudget == true
    val isOverDailyLimit = safeToSpend?.isOverDailyLimit == true
    val isLowDailyRemaining = isConfigured &&
        !isOverBudget &&
        !isOverDailyLimit &&
        safeToSpend.dailyAllowanceIdr > 0L &&
        safeToSpend.dailySafeToSpendIdr <= (safeToSpend.dailyAllowanceIdr / 4L)
    val spentFraction = safeToSpend?.spentProgressFraction ?: 0f

    val accentColor = when {
        isOverBudget || isOverDailyLimit -> StellarNegative
        isLowDailyRemaining -> StellarWarning
        isConfigured -> StellarPrimary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val badgeContainerColor = when {
        isOverBudget || isOverDailyLimit -> StellarNegativeContainer
        isLowDailyRemaining -> StellarWarningContainer
        else -> StellarPrimaryContainer
    }

    val borderColor = when {
        isOverBudget || isOverDailyLimit -> StellarNegative.copy(alpha = 0.5f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(width = 1.dp, color = borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.finance_safe_to_spend_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    activeCycle?.let { cycle ->
                        Text(
                            text = cycle.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                safeToSpend?.let { snapshot ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = badgeContainerColor
                    ) {
                        Text(
                            text = stringResource(
                                R.string.finance_days_left_full,
                                snapshot.remainingDays
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isConfigured) accentColor else StellarPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            if (safeToSpend != null && safeToSpend.isBudgetConfigured) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.finance_safe_to_spend_left_today),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (isOverBudget) {
                            StatusWarningBadge(
                                label = stringResource(R.string.finance_over_budget)
                            )
                        } else if (isOverDailyLimit) {
                            StatusWarningBadge(
                                label = stringResource(R.string.finance_safe_to_spend_over_daily_limit)
                            )
                        }
                    }

                    Text(
                        text = IdrFormatter.format(safeToSpend.dailySafeToSpendIdr),
                        style = MaterialTheme.typography.displaySmall,
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Daily Breakdown Row: Today's Limit / Spent Today / Est. Tomorrow
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BudgetMetricTile(
                        label = stringResource(R.string.finance_safe_to_spend_todays_limit),
                        value = IdrFormatter.format(safeToSpend.dailyAllowanceIdr),
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    BudgetMetricTile(
                        label = stringResource(R.string.finance_safe_to_spend_spent_today),
                        value = IdrFormatter.format(safeToSpend.spentTodayIdr),
                        valueColor = if (safeToSpend.spentTodayIdr > 0L) {
                            StellarNegative
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.weight(1f)
                    )
                    safeToSpend.nextDayAllowanceIdr?.let { tomorrowIdr ->
                        val tomorrowColor = when {
                            tomorrowIdr <= 0L -> StellarNegative
                            tomorrowIdr > safeToSpend.dailyAllowanceIdr -> StellarPositive
                            tomorrowIdr < safeToSpend.dailyAllowanceIdr -> StellarWarning
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        BudgetMetricTile(
                            label = stringResource(R.string.finance_safe_to_spend_est_tomorrow),
                            value = IdrFormatter.format(tomorrowIdr),
                            valueColor = tomorrowColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                // Cycle Summary Progress & Metrics
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinearProgressIndicator(
                        progress = { spentFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (isOverBudget) StellarNegative else accentColor,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        drawStopIndicator = {}
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BudgetMetricTile(
                            label = stringResource(R.string.finance_remaining_budget),
                            value = IdrFormatter.format(safeToSpend.remainingBudgetIdr),
                            valueColor = if (isOverBudget) StellarNegative else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        BudgetMetricTile(
                            label = stringResource(R.string.finance_spent_label),
                            value = IdrFormatter.format(safeToSpend.totalCycleExpenseIdr),
                            valueColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        BudgetMetricTile(
                            label = stringResource(R.string.finance_cycle_budget_label),
                            value = IdrFormatter.formatCompact(safeToSpend.monthlyBudgetIdr),
                            valueColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.finance_budget_not_set),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.finance_budget_not_set_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (safeToSpend != null && safeToSpend.totalCycleExpenseIdr > 0L) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BudgetMetricTile(
                                label = stringResource(R.string.finance_safe_to_spend_spent_today),
                                value = IdrFormatter.format(safeToSpend.spentTodayIdr),
                                valueColor = if (safeToSpend.spentTodayIdr > 0L) {
                                    StellarNegative
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.weight(1f)
                            )
                            BudgetMetricTile(
                                label = stringResource(R.string.finance_spent_label),
                                value = IdrFormatter.format(safeToSpend.totalCycleExpenseIdr),
                                valueColor = StellarNegative,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isConfigured) {
                    OutlinedButton(
                        onClick = onSetBudgetClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.finance_edit_budget),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Button(
                        onClick = onSetBudgetClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.finance_set_budget),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = onStartNewCycleClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Autorenew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.finance_start_new_cycle),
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
private fun StatusWarningBadge(label: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = StellarNegativeContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = StellarNegative,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = StellarNegative
            )
        }
    }
}

@Composable
private fun BudgetMetricTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(
    name = "Safe-to-Spend Card (Normal)",
    showBackground = true,
    backgroundColor = 0xFF000000
)
@Composable
internal fun SafeToSpendCardPreview() {
    val sample = previewFinanceUiState()
    StellarTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            SafeToSpendCard(
                activeCycle = sample.activeCycle,
                safeToSpend = sample.safeToSpend,
                onSetBudgetClick = {},
                onStartNewCycleClick = {}
            )
        }
    }
}

@Preview(
    name = "Safe-to-Spend Card (Over Daily Limit)",
    showBackground = true,
    backgroundColor = 0xFF000000
)
@Composable
internal fun SafeToSpendCardOverDailyLimitPreview() {
    val sample = previewFinanceUiState()
    StellarTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            SafeToSpendCard(
                activeCycle = sample.activeCycle?.copy(monthlyBudgetIdr = 3_000_000L),
                safeToSpend = SafeToSpendSnapshot(
                    monthlyBudgetIdr = 3_000_000L,
                    totalCycleExpenseIdr = 200_000L,
                    remainingBudgetIdr = 2_800_000L,
                    remainingDays = 30,
                    dailySafeToSpendIdr = -100_000L,
                    isBudgetConfigured = true,
                    isOverBudget = false,
                    spentBeforeTodayIdr = 0L,
                    spentTodayIdr = 200_000L,
                    dailyAllowanceIdr = 100_000L,
                    isOverDailyLimit = true,
                    nextDayAllowanceIdr = 96_551L
                ),
                onSetBudgetClick = {},
                onStartNewCycleClick = {}
            )
        }
    }
}

@Preview(
    name = "Safe-to-Spend Card (Unconfigured)",
    showBackground = true,
    backgroundColor = 0xFF000000
)
@Composable
internal fun SafeToSpendCardUnconfiguredPreview() {
    val sample = previewFinanceUiState()
    StellarTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            SafeToSpendCard(
                activeCycle = sample.activeCycle?.copy(monthlyBudgetIdr = 0L),
                safeToSpend = SafeToSpendSnapshot(
                    monthlyBudgetIdr = 0L,
                    totalCycleExpenseIdr = 250_000L,
                    remainingBudgetIdr = 0L,
                    remainingDays = 24,
                    dailySafeToSpendIdr = 0L,
                    isBudgetConfigured = false,
                    isOverBudget = false,
                    spentBeforeTodayIdr = 180_000L,
                    spentTodayIdr = 70_000L,
                    dailyAllowanceIdr = 0L,
                    isOverDailyLimit = false,
                    nextDayAllowanceIdr = null
                ),
                onSetBudgetClick = {},
                onStartNewCycleClick = {}
            )
        }
    }
}
