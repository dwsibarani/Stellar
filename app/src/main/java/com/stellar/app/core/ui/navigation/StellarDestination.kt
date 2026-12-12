package com.stellar.app.core.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.ui.graphics.vector.ImageVector
import com.stellar.app.R
import kotlinx.serialization.Serializable

sealed interface StellarRoute

@Serializable
data object HomeRoute : StellarRoute

@Serializable
data object FinanceRoute : StellarRoute

@Serializable
data object HealthRoute : StellarRoute

@Serializable
data object UtilityRoute : StellarRoute

enum class StellarTopLevelDestination(
    val route: StellarRoute,
    @param:StringRes val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(
        route = HomeRoute,
        labelResId = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    FINANCE(
        route = FinanceRoute,
        labelResId = R.string.nav_finance,
        selectedIcon = Icons.Rounded.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet
    ),
    HEALTH(
        route = HealthRoute,
        labelResId = R.string.nav_health,
        selectedIcon = Icons.Rounded.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder
    ),
    UTILITY(
        route = UtilityRoute,
        labelResId = R.string.nav_utility,
        selectedIcon = Icons.Rounded.GridView,
        unselectedIcon = Icons.Outlined.GridView
    );

    companion object {
        val startDestination: StellarTopLevelDestination = HOME
    }
}
