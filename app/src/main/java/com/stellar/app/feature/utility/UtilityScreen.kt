package com.stellar.app.feature.utility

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
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Password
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
import com.stellar.app.core.ui.theme.StellarNegative
import com.stellar.app.core.ui.theme.StellarNegativeContainer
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

private data class UtilityModuleOverview(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color
)

private val utilityModules = listOf(
    UtilityModuleOverview(
        title = "PLN Token Tracker",
        description = "Prepaid kWh meter logs, top-up history, and daily consumption forecast.",
        icon = Icons.Rounded.Bolt,
        accentColor = StellarWarning,
        containerColor = StellarWarningContainer
    ),
    UtilityModuleOverview(
        title = "Smart Parking & Location Pin",
        description = "On-demand GPS parking pin with floor notes and quick photo marker.",
        icon = Icons.Rounded.LocalParking,
        accentColor = StellarPrimary,
        containerColor = StellarPrimaryContainer
    ),
    UtilityModuleOverview(
        title = "Pocket Toolkit (Compass & Waterpass)",
        description = "Magnetic compass azimuth and dual-axis spirit level built on device sensors.",
        icon = Icons.Rounded.Explore,
        accentColor = StellarInfo,
        containerColor = StellarInfoContainer
    ),
    UtilityModuleOverview(
        title = "Battery Monitor & Charging Limit Alarm",
        description = "Live charge level monitor with customizable charging limit threshold alerts.",
        icon = Icons.Rounded.BatteryChargingFull,
        accentColor = StellarPositive,
        containerColor = StellarPositiveContainer
    ),
    UtilityModuleOverview(
        title = "Biometric App Lock",
        description = "Fingerprint and PIN protection with quick read-only emergency SOS access.",
        icon = Icons.Rounded.Fingerprint,
        accentColor = StellarNegative,
        containerColor = StellarNegativeContainer
    ),
    UtilityModuleOverview(
        title = "Offline Password & PIN Generator",
        description = "Cryptographically strong local passwords and numeric PINs with zero cloud sync.",
        icon = Icons.Rounded.Password,
        accentColor = StellarTertiary,
        containerColor = StellarTertiaryContainer
    ),
    UtilityModuleOverview(
        title = "Google Drive Auto-Backup & JSON Export",
        description = "Private appDataFolder auto-backup plus portable local JSON export and import.",
        icon = Icons.Rounded.CloudUpload,
        accentColor = StellarSecondary,
        containerColor = StellarSecondaryContainer
    )
)

@Composable
fun UtilityScreen(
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
                text = stringResource(R.string.utility_title),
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
            text = stringResource(R.string.utility_placeholder_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(2.dp))

        utilityModules.forEach { module ->
            UtilityModuleCard(module = module)
        }
    }
}

@Composable
private fun UtilityModuleCard(
    module: UtilityModuleOverview,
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
    name = "Utility Screen (AMOLED)",
    showBackground = true,
    backgroundColor = 0xFF000000
)
@Composable
internal fun UtilityScreenPreview() {
    StellarTheme {
        UtilityScreen()
    }
}
