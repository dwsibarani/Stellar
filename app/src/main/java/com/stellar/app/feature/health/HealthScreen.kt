package com.stellar.app.feature.health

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
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Timer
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

private data class HealthModuleOverview(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color
)

private val healthModules = listOf(
    HealthModuleOverview(
        title = "AI Calorie Counter",
        description = "Photo and text meal logging with Gemini macro and calorie estimation.",
        icon = Icons.Rounded.Restaurant,
        accentColor = StellarTertiary,
        containerColor = StellarTertiaryContainer
    ),
    HealthModuleOverview(
        title = "Weight & TDEE Auto-Sync",
        description = "Daily weight progression with automatic TDEE calorie target recalibration.",
        icon = Icons.Rounded.MonitorWeight,
        accentColor = StellarPositive,
        containerColor = StellarPositiveContainer
    ),
    HealthModuleOverview(
        title = "Intermittent Fasting Timer",
        description = "Auto-synced eating windows paired with manual start, pause, and stage controls.",
        icon = Icons.Rounded.Timer,
        accentColor = StellarPrimary,
        containerColor = StellarPrimaryContainer
    ),
    HealthModuleOverview(
        title = "Step Counter & Smart Hydration",
        description = "Daily step activity tracking with adaptive hydration reminder alarms.",
        icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
        accentColor = StellarInfo,
        containerColor = StellarInfoContainer
    ),
    HealthModuleOverview(
        title = "Doomscroll \"Tax\" & Screen Time Audit",
        description = "App usage breakdown with self-imposed focus tax accountability.",
        icon = Icons.Rounded.HourglassBottom,
        accentColor = StellarWarning,
        containerColor = StellarWarningContainer
    ),
    HealthModuleOverview(
        title = "1-Photo-a-Day Life Grid",
        description = "Private local visual journal capturing one daily moment in a calendar grid.",
        icon = Icons.Rounded.PhotoCamera,
        accentColor = StellarSecondary,
        containerColor = StellarSecondaryContainer
    )
)

@Composable
fun HealthScreen(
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
                text = stringResource(R.string.health_title),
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
            text = stringResource(R.string.health_placeholder_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(2.dp))

        healthModules.forEach { module ->
            HealthModuleCard(module = module)
        }
    }
}

@Composable
private fun HealthModuleCard(
    module: HealthModuleOverview,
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
    name = "Health Screen (AMOLED)",
    showBackground = true,
    backgroundColor = 0xFF000000
)
@Composable
internal fun HealthScreenPreview() {
    StellarTheme {
        HealthScreen()
    }
}
