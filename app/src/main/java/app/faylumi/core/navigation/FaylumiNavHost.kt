package app.faylumi.core.navigation

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.faylumi.design.theme.ThemeMode
import app.faylumi.features.dashboard.HomeScreen
import app.faylumi.features.library.LibraryScreen
import app.faylumi.features.lifecards.LifeCardsScreen
import app.faylumi.features.organize.OrganizeScreen
import app.faylumi.features.settings.MoreScreen

@Composable
fun FaylumiApp(
    widthSizeClass: WindowWidthSizeClass,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    versionName: String
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val navigateToTopLevel: (FaylumiDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    FaylumiAdaptiveScaffold(
        widthSizeClass = widthSizeClass,
        currentRoute = currentRoute,
        onNavigate = navigateToTopLevel
    ) { contentModifier ->
        NavHost(
            navController = navController,
            startDestination = FaylumiDestination.HOME.route,
            modifier = contentModifier
        ) {
            composable(FaylumiDestination.HOME.route) {
                HomeScreen(
                    onOpenSearch = { navigateToTopLevel(FaylumiDestination.LIBRARY) },
                    onOpenSettings = { navigateToTopLevel(FaylumiDestination.MORE) }
                )
            }
            composable(FaylumiDestination.LIFE_CARDS.route) {
                LifeCardsScreen()
            }
            composable(FaylumiDestination.ORGANIZE.route) {
                OrganizeScreen()
            }
            composable(FaylumiDestination.LIBRARY.route) {
                LibraryScreen()
            }
            composable(FaylumiDestination.MORE.route) {
                MoreScreen(
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    versionName = versionName
                )
            }
        }
    }
}
