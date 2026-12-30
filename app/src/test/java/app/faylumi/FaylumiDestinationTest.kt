package app.faylumi

import app.faylumi.core.navigation.FaylumiDestination
import org.junit.Assert.assertEquals
import org.junit.Test

class FaylumiDestinationTest {
    @Test
    fun fromRoute_returnsMatchingDestination() {
        assertEquals(FaylumiDestination.HOME, FaylumiDestination.fromRoute("home"))
        assertEquals(FaylumiDestination.LIFE_CARDS, FaylumiDestination.fromRoute("lifecards"))
        assertEquals(FaylumiDestination.ORGANIZE, FaylumiDestination.fromRoute("organize"))
        assertEquals(FaylumiDestination.LIBRARY, FaylumiDestination.fromRoute("library"))
        assertEquals(FaylumiDestination.MORE, FaylumiDestination.fromRoute("more"))
    }

    @Test
    fun fromRoute_unknownOrNull_defaultsToHome() {
        assertEquals(FaylumiDestination.HOME, FaylumiDestination.fromRoute(null))
        assertEquals(FaylumiDestination.HOME, FaylumiDestination.fromRoute("unknown"))
    }
}
