package com.stellar.app.core.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

val StellarDarkColorScheme = darkColorScheme(
    primary = StellarPrimary,
    onPrimary = StellarOnPrimary,
    primaryContainer = StellarPrimaryContainer,
    onPrimaryContainer = StellarOnPrimaryContainer,
    inversePrimary = StellarInversePrimary,
    secondary = StellarSecondary,
    onSecondary = StellarOnSecondary,
    secondaryContainer = StellarSecondaryContainer,
    onSecondaryContainer = StellarOnSecondaryContainer,
    tertiary = StellarTertiary,
    onTertiary = StellarOnTertiary,
    tertiaryContainer = StellarTertiaryContainer,
    onTertiaryContainer = StellarOnTertiaryContainer,
    background = StellarBlack,
    onBackground = StellarOnBackground,
    surface = StellarBlack,
    onSurface = StellarOnSurface,
    surfaceVariant = StellarSurfaceContainerHigh,
    onSurfaceVariant = StellarOnSurfaceVariant,
    surfaceTint = StellarPrimary,
    inverseSurface = StellarInverseSurface,
    inverseOnSurface = StellarInverseOnSurface,
    error = StellarError,
    onError = StellarOnError,
    errorContainer = StellarErrorContainer,
    onErrorContainer = StellarOnErrorContainer,
    outline = StellarOutline,
    outlineVariant = StellarOutlineVariant,
    scrim = StellarBlack,
    surfaceBright = StellarSurfaceBright,
    surfaceDim = StellarSurfaceDim,
    surfaceContainerLowest = StellarSurfaceContainerLowest,
    surfaceContainerLow = StellarSurfaceContainerLow,
    surfaceContainer = StellarSurfaceContainer,
    surfaceContainerHigh = StellarSurfaceContainerHigh,
    surfaceContainerHighest = StellarSurfaceContainerHighest
)

@Composable
fun StellarTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StellarDarkColorScheme,
        typography = StellarTypography,
        content = content
    )
}

@Preview(
    name = "Stellar AMOLED Theme",
    showBackground = true,
    backgroundColor = 0xFF000000
)
@Composable
internal fun StellarThemePreview() {
    StellarTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Stellar",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "AMOLED Dark Mode Only · Material 3",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Net Balance",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$12,480.50",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SemanticChipPreview(
                    label = "Income",
                    containerColor = StellarPositiveContainer,
                    contentColor = StellarPositive,
                    modifier = Modifier.weight(1f)
                )
                SemanticChipPreview(
                    label = "Expense",
                    containerColor = StellarNegativeContainer,
                    contentColor = StellarNegative,
                    modifier = Modifier.weight(1f)
                )
                SemanticChipPreview(
                    label = "Limit",
                    containerColor = StellarWarningContainer,
                    contentColor = StellarWarning,
                    modifier = Modifier.weight(1f)
                )
                SemanticChipPreview(
                    label = "Info",
                    containerColor = StellarInfoContainer,
                    contentColor = StellarInfo,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SemanticChipPreview(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(containerColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor
        )
    }
}
