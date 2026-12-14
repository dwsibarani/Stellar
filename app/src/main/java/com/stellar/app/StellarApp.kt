package com.stellar.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.stellar.app.core.di.AppContainer
import com.stellar.app.core.ui.navigation.FinanceRoute
import com.stellar.app.core.ui.navigation.HealthRoute
import com.stellar.app.core.ui.navigation.HomeRoute
import com.stellar.app.core.ui.navigation.StellarTopLevelDestination
import com.stellar.app.core.ui.navigation.UtilityRoute
import com.stellar.app.core.ui.theme.StellarTheme
import com.stellar.app.feature.finance.FinanceScreen
import com.stellar.app.feature.health.HealthScreen
import com.stellar.app.feature.home.HomeScreen
import com.stellar.app.feature.utility.UtilityScreen

@Composable
fun StellarApp(
    modifier: Modifier = Modifier,
    appContainer: AppContainer? = null
) {
    if (LocalInspectionMode.current) {
        StellarAppShell(
            selectedDestination = StellarTopLevelDestination.startDestination,
            onSelectDestination = {},
            modifier = modifier
        ) { innerPadding ->
            HomeScreen(modifier = Modifier.padding(innerPadding))
        }
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val selectedDestination = StellarTopLevelDestination.entries.firstOrNull { tab ->
        currentDestination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
    } ?: StellarTopLevelDestination.startDestination

    StellarAppShell(
        selectedDestination = selectedDestination,
        onSelectDestination = { destination ->
            navController.navigate(destination.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        },
        modifier = modifier
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<HomeRoute> {
                HomeScreen()
            }
            composable<FinanceRoute> {
                FinanceScreen(
                    financeRepository = if (LocalInspectionMode.current) {
                        null
                    } else {
                        appContainer?.financeRepository
                    }
                )
            }
            composable<HealthRoute> {
                HealthScreen()
            }
            composable<UtilityRoute> {
                UtilityScreen()
            }
        }
    }
}

@Composable
private fun StellarAppShell(
    selectedDestination: StellarTopLevelDestination,
    onSelectDestination: (StellarTopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        bottomBar = {
            StellarBottomBar(
                selectedDestination = selectedDestination,
                onSelectDestination = onSelectDestination
            )
        },
        content = content
    )
}

@Composable
private fun StellarBottomBar(
    selectedDestination: StellarTopLevelDestination,
    onSelectDestination: (StellarTopLevelDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = 0.dp
        ) {
            StellarTopLevelDestination.entries.forEach { destination ->
                val isSelected = destination == selectedDestination
                val label = stringResource(destination.labelResId)
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onSelectDestination(destination) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) {
                                destination.selectedIcon
                            } else {
                                destination.unselectedIcon
                            },
                            contentDescription = label
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Preview(
    name = "Stellar App Shell (AMOLED)",
    showBackground = true,
    backgroundColor = 0xFF000000
)
@Composable
internal fun StellarAppPreview() {
    StellarTheme {
        StellarApp(appContainer = null)
    }
}
