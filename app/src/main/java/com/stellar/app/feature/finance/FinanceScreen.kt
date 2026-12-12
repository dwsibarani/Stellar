package com.stellar.app.feature.finance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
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
import com.stellar.app.core.ui.theme.StellarTertiary
import com.stellar.app.core.ui.theme.StellarTertiaryContainer
import com.stellar.app.core.ui.theme.StellarTheme
import com.stellar.app.core.ui.theme.StellarWarning
import com.stellar.app.core.ui.theme.StellarWarningContainer

private data class FinanceModuleOverview(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color
)

private val financeModules = listOf(
    FinanceModuleOverview(
        title = "Multi-Wallet Auto-Expense",
        description = "Local ledger across bank, cash, and e-wallet accounts with automated entries.",
        icon = Icons.Rounded.AccountBalanceWallet,
        accentColor = StellarPrimary,
        containerColor = StellarPrimaryContainer
    ),
    FinanceModuleOverview(
        title = "AI Receipt Scanner",
        description = "CameraX receipt capture with structured line-item extraction via Gemini.",
        icon = Icons.Rounded.DocumentScanner,
        accentColor = StellarTertiary,
        containerColor = StellarTertiaryContainer
    ),
    FinanceModuleOverview(
        title = "Investment Portfolio & Forex",
        description = "Multi-currency asset tracking with exchange-rate conversions and P/L view.",
        icon = Icons.AutoMirrored.Rounded.ShowChart,
        accentColor = StellarPositive,
        containerColor = StellarPositiveContainer
    ),
    FinanceModuleOverview(
        title = "Emergency & Sinking Fund",
        description = "Dedicated savings milestones for safety reserves and scheduled big purchases.",
        icon = Icons.Rounded.Savings,
        accentColor = StellarInfo,
        containerColor = StellarInfoContainer
    ),
    FinanceModuleOverview(
        title = "Net Worth Chart",
        description = "Consolidated assets versus liabilities trend across all wallets and holdings.",
        icon = Icons.Rounded.PieChart,
        accentColor = StellarSecondary,
        containerColor = StellarSecondaryContainer
    ),
    FinanceModuleOverview(
        title = "Debt, Split Bill & Bills Tracker",
        description = "Shared bill splits, receivables, payables, and recurring payment reminders.",
        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
        accentColor = StellarWarning,
        containerColor = StellarWarningContainer
    )
)

@Composable
fun FinanceScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.finance_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = stringResource(R.string.placeholder_module_badge),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Text(
            text = stringResource(R.string.finance_placeholder_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(2.dp))

        financeModules.forEach { module ->
            FinanceModuleCard(module = module)
        }
    }
}

@Composable
private fun FinanceModuleCard(
    module: FinanceModuleOverview,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(module.containerColor, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = module.icon,
                    contentDescription = null,
                    tint = module.accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = module.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
        FinanceScreen()
    }
}
