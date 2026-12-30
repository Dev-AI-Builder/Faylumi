package app.faylumi.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.faylumi.R
import app.faylumi.design.theme.FaylumiDimens

@Composable
private fun DestinationIcon(destination: FaylumiDestination) {
    val iconMod = Modifier.size(24.dp)
    if (destination.drawableRes != null) {
        Icon(
            painter = painterResource(destination.drawableRes),
            contentDescription = null,
            modifier = iconMod
        )
    } else if (destination.vectorIcon != null) {
        Icon(
            imageVector = destination.vectorIcon,
            contentDescription = null,
            modifier = iconMod
        )
    }
}

@Composable
fun FaylumiAdaptiveScaffold(
    widthSizeClass: WindowWidthSizeClass,
    currentRoute: String?,
    onNavigate: (FaylumiDestination) -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    val destinations = FaylumiDestination.entries

    when (widthSizeClass) {
        WindowWidthSizeClass.Expanded -> {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(240.dp),
                        drawerContainerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)
                        )
                        destinations.forEach { destination ->
                            val selected = currentRoute == destination.route
                            NavigationDrawerItem(
                                label = { Text(stringResource(destination.labelRes)) },
                                icon = { DestinationIcon(destination) },
                                selected = selected,
                                onClick = { onNavigate(destination) },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            ) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    content(Modifier.fillMaxSize().padding(innerPadding))
                }
            }
        }

        WindowWidthSizeClass.Medium -> {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(FaylumiDimens.SmallSpacing))
                        destinations.forEach { destination ->
                            val selected = currentRoute == destination.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onNavigate(destination) },
                                icon = { DestinationIcon(destination) },
                                label = { Text(stringResource(destination.labelRes)) }
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        content(Modifier.fillMaxSize())
                    }
                }
            }
        }

        else -> {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        destinations.forEach { destination ->
                            val selected = currentRoute == destination.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onNavigate(destination) },
                                icon = { DestinationIcon(destination) },
                                label = {
                                    Text(
                                        text = stringResource(destination.labelRes),
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                content(Modifier.fillMaxSize().padding(innerPadding))
            }
        }
    }
}
