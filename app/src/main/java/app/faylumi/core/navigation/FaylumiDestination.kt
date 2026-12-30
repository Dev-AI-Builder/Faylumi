package app.faylumi.core.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.ui.graphics.vector.ImageVector
import app.faylumi.R

/**
 * Top-level navigation destinations matching Part 2 §8.
 */
enum class FaylumiDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    HOME(
        route = "home",
        labelRes = R.string.nav_home,
        icon = Icons.Rounded.Home
    ),
    LIFE_CARDS(
        route = "lifecards",
        labelRes = R.string.nav_life_cards,
        icon = Icons.Rounded.Star
    ),
    ORGANIZE(
        route = "organize",
        labelRes = R.string.nav_organize,
        icon = Icons.Rounded.DateRange
    ),
    LIBRARY(
        route = "library",
        labelRes = R.string.nav_library,
        icon = Icons.Rounded.Search
    ),
    MORE(
        route = "more",
        labelRes = R.string.nav_more,
        icon = Icons.Rounded.Menu
    );

    companion object {
        fun fromRoute(route: String?): FaylumiDestination =
            entries.firstOrNull { it.route == route } ?: HOME
    }
}
