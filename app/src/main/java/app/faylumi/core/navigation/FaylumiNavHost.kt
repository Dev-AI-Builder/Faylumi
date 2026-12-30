package app.faylumi.core.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.faylumi.core.di.AppContainer
import app.faylumi.data.preferences.UserPreferences
import app.faylumi.features.capture.QuickCaptureScreen
import app.faylumi.features.dashboard.HomeScreen
import app.faylumi.features.family.FamilyScreen
import app.faylumi.features.household.HouseholdScreen
import app.faylumi.features.learning.LearningScreen
import app.faylumi.features.library.LibraryScreen
import app.faylumi.features.lifecards.LifeCardDetailScreen
import app.faylumi.features.lifecards.LifeCardEditorScreen
import app.faylumi.features.lifecards.LifeCardsScreen
import app.faylumi.features.organize.OrganizeScreen
import app.faylumi.features.records.RecordsScreen
import app.faylumi.features.safety.SafetyScreen
import app.faylumi.features.settings.AboutScreen
import app.faylumi.features.settings.DataManagementScreen
import app.faylumi.features.settings.MoreScreen
import app.faylumi.features.settings.PrivacyScreen
import app.faylumi.features.settings.SettingsMainScreen
import app.faylumi.features.templates.TemplatesScreen
import app.faylumi.features.travel.TravelScreen
import app.faylumi.features.voice.VoiceScreen

@Composable
fun FaylumiApp(
    container: AppContainer,
    prefs: UserPreferences,
    widthSizeClass: WindowWidthSizeClass,
    versionName: String
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val topLevelRoutes = FaylumiDestination.entries.map { it.route }.toSet()
    val isTopLevel = currentRoute == null || currentRoute in topLevelRoutes

    val navigateToTopLevel: (FaylumiDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openCardDetail: (String) -> Unit = { cardId ->
        navController.navigate("lifecards/detail/$cardId")
    }

    val navGraphContent: @Composable (Modifier) -> Unit = { contentModifier ->
        NavHost(
            navController = navController,
            startDestination = FaylumiDestination.HOME.route,
            modifier = contentModifier,
            enterTransition = { fadeIn(animationSpec = tween(200)) + slideInHorizontally(animationSpec = tween(200)) { it / 18 } },
            exitTransition = { fadeOut(animationSpec = tween(160)) },
            popEnterTransition = { fadeIn(animationSpec = tween(200)) },
            popExitTransition = { fadeOut(animationSpec = tween(160)) + slideOutHorizontally(animationSpec = tween(180)) { it / 18 } }
        ) {
            composable(FaylumiDestination.HOME.route) {
                HomeScreen(
                    container = container,
                    prefs = prefs,
                    onOpenSearch = { navigateToTopLevel(FaylumiDestination.LIBRARY) },
                    onOpenSettings = { navController.navigate("settings/main") },
                    onOpenQuickCapture = { navController.navigate("capture") },
                    onOpenCard = openCardDetail,
                    onOpenNewCard = { navController.navigate("lifecards/edit") },
                    onOpenOrganize = { navigateToTopLevel(FaylumiDestination.ORGANIZE) },
                    onOpenModule = { key -> navController.navigate("module/$key") }
                )
            }
            composable(FaylumiDestination.LIFE_CARDS.route) {
                LifeCardsScreen(
                    container = container,
                    onOpenCard = openCardDetail,
                    onCreateCard = { navController.navigate("lifecards/edit") }
                )
            }
            composable(
                route = "lifecards/detail/{cardId}",
                arguments = listOf(navArgument("cardId") { type = NavType.StringType })
            ) { entry ->
                val cardId = entry.arguments?.getString("cardId") ?: ""
                LifeCardDetailScreen(
                    cardId = cardId,
                    container = container,
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate("lifecards/edit/$id") },
                    onOpenCard = openCardDetail
                )
            }
            composable("lifecards/edit") {
                LifeCardEditorScreen(
                    cardId = null,
                    container = container,
                    onSaved = { newId ->
                        navController.popBackStack()
                        openCardDetail(newId)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "lifecards/edit/{cardId}",
                arguments = listOf(navArgument("cardId") { type = NavType.StringType })
            ) { entry ->
                LifeCardEditorScreen(
                    cardId = entry.arguments?.getString("cardId"),
                    container = container,
                    onSaved = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("capture") {
                QuickCaptureScreen(
                    container = container,
                    onDone = { navController.popBackStack() }
                )
            }
            composable(FaylumiDestination.ORGANIZE.route) {
                OrganizeScreen(container = container)
            }
            composable(FaylumiDestination.LIBRARY.route) {
                LibraryScreen(container = container, onOpenCard = openCardDetail)
            }
            composable(FaylumiDestination.MORE.route) {
                MoreScreen(
                    onOpenRoute = { route -> navController.navigate(route) },
                    versionName = versionName
                )
            }
            composable("module/household") { HouseholdScreen(container = container, onBack = { navController.popBackStack() }) }
            composable("module/records") { RecordsScreen(container = container, onBack = { navController.popBackStack() }) }
            composable("module/learn") { LearningScreen(container = container, onBack = { navController.popBackStack() }) }
            composable("module/voice") { VoiceScreen(container = container, onBack = { navController.popBackStack() }) }
            composable("module/family") { FamilyScreen(container = container, onOpenCard = openCardDetail, onBack = { navController.popBackStack() }) }
            composable("module/travel") { TravelScreen(container = container, onBack = { navController.popBackStack() }) }
            composable("module/safety") { SafetyScreen(container = container, onBack = { navController.popBackStack() }) }
            composable("module/templates") { TemplatesScreen(container = container, onOpenCard = openCardDetail, onBack = { navController.popBackStack() }) }
            composable("settings/main") { SettingsMainScreen(container = container, prefs = prefs, onBack = { navController.popBackStack() }) }
            composable("settings/data") { DataManagementScreen(container = container, prefs = prefs, onBack = { navController.popBackStack() }) }
            composable("settings/privacy") { PrivacyScreen(onBack = { navController.popBackStack() }) }
            composable("settings/about") { AboutScreen(versionName = versionName, onBack = { navController.popBackStack() }) }
        }
    }

    if (isTopLevel) {
        FaylumiAdaptiveScaffold(
            widthSizeClass = widthSizeClass,
            currentRoute = currentRoute,
            onNavigate = navigateToTopLevel,
            content = navGraphContent
        )
    } else {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            navGraphContent(Modifier.fillMaxSize().padding(innerPadding))
        }
    }
}
