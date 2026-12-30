package app.faylumi.core.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.ui.graphics.vector.ImageVector
import app.faylumi.R

/**
 * Top-level navigation destinations with unmistakable custom icons.
 */
enum class FaylumiDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val vectorIcon: ImageVector? = null,
    @DrawableRes val drawableRes: Int? = null
) {
    HOME(
        route = "home",
        labelRes = R.string.nav_home,
        vectorIcon = Icons.Rounded.Home
    ),
    LIFE_CARDS(
        route = "lifecards",
        labelRes = R.string.nav_life_cards,
        drawableRes = R.drawable.ic_card
    ),
    ORGANIZE(
        route = "organize",
        labelRes = R.string.nav_organize,
        drawableRes = R.drawable.ic_calendar
    ),
    LIBRARY(
        route = "library",
        labelRes = R.string.nav_library,
        vectorIcon = Icons.Rounded.Search
    ),
    MORE(
        route = "more",
        labelRes = R.string.nav_more,
        drawableRes = R.drawable.ic_grid
    );

    companion object {
        fun fromRoute(route: String?): FaylumiDestination =
            entries.firstOrNull { it.route == route } ?: HOME
    }
}
