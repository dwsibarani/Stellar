package com.stellar.app.core.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StellarDestinationTest {

    @Test
    fun topLevelDestinations_hasExactFourTabsInCanonicalOrder() {
        val destinations = StellarTopLevelDestination.entries

        assertEquals(4, destinations.size)
        assertEquals(
            listOf(
                StellarTopLevelDestination.HOME,
                StellarTopLevelDestination.FINANCE,
                StellarTopLevelDestination.HEALTH,
                StellarTopLevelDestination.UTILITY
            ),
            destinations
        )
    }

    @Test
    fun startDestination_isHomeWithHomeRoute() {
        assertEquals(StellarTopLevelDestination.HOME, StellarTopLevelDestination.startDestination)
        assertEquals(HomeRoute, StellarTopLevelDestination.startDestination.route)
    }

    @Test
    fun topLevelDestinations_haveUniqueRoutesAndNonZeroUniqueLabels() {
        val destinations = StellarTopLevelDestination.entries
        val routes = destinations.map { it.route }
        val labelResIds = destinations.map { it.labelResId }

        assertEquals(destinations.size, routes.toSet().size)
        assertEquals(destinations.size, labelResIds.toSet().size)
        assertTrue(labelResIds.all { it != 0 })
    }
}
