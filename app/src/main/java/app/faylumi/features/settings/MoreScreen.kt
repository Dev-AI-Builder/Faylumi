package app.faylumi.features.settings

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.faylumi.R
import app.faylumi.design.components.FaylumiActionTile
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiIconBadge
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.theme.FaylumiLavender
import app.faylumi.design.theme.FaylumiPeach
import app.faylumi.design.theme.FaylumiTeal
import app.faylumi.design.theme.FaylumiTextDark
import app.faylumi.design.theme.FaylumiYellow

private data class MoreMenuItem(
    val route: String,
    val titleRes: Int,
    val descRes: Int,
    @DrawableRes val iconRes: Int,
    val badgeColor: Color
)

@Composable
fun MoreScreen(
    onOpenRoute: (String) -> Unit,
    versionName: String,
    modifier: Modifier = Modifier
) {
    val toolkitItems = listOf(
        MoreMenuItem("module/household", R.string.module_household, R.string.module_household_desc, R.drawable.ic_home_tool, FaylumiPeach),
        MoreMenuItem("module/records", R.string.module_records, R.string.module_records_desc, R.drawable.ic_wallet, FaylumiYellow),
        MoreMenuItem("module/learn", R.string.module_learn, R.string.module_learn_desc, R.drawable.ic_book, FaylumiLavender),
        MoreMenuItem("module/voice", R.string.module_voice, R.string.module_voice_desc, R.drawable.ic_mic, FaylumiTeal),
        MoreMenuItem("module/family", R.string.module_family, R.string.module_family_desc, R.drawable.ic_people, FaylumiYellow),
        MoreMenuItem("module/travel", R.string.module_travel, R.string.module_travel_desc, R.drawable.ic_bag, FaylumiTeal),
        MoreMenuItem("module/safety", R.string.module_safety, R.string.module_safety_desc, R.drawable.ic_shield, FaylumiPeach),
        MoreMenuItem("module/templates", R.string.module_templates, R.string.module_templates_desc, R.drawable.ic_grid, FaylumiLavender)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        FaylumiPageContainer {
            Column(
                modifier = Modifier.padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(stringResource(R.string.nav_more), style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    stringResource(R.string.more_section_tools),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Friendly 2-column visual icon grid
                toolkitItems.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { item ->
                            FaylumiActionTile(
                                title = stringResource(item.titleRes),
                                subtitle = stringResource(item.descRes),
                                iconRes = item.iconRes,
                                badgeColor = item.badgeColor,
                                badgeSize = 50.dp,
                                onClick = { onOpenRoute(item.route) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    stringResource(R.string.more_section_app),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconMenuRowCard(
                    title = stringResource(R.string.action_settings),
                    subtitle = stringResource(R.string.more_settings_subtitle),
                    iconRes = R.drawable.ic_palette,
                    badgeColor = FaylumiLavender,
                    onClick = { onOpenRoute("settings/main") }
                )
                IconMenuRowCard(
                    title = stringResource(R.string.more_data_title),
                    subtitle = stringResource(R.string.more_data_subtitle),
                    iconRes = R.drawable.ic_cloud_save,
                    badgeColor = FaylumiTeal,
                    onClick = { onOpenRoute("settings/data") }
                )
                IconMenuRowCard(
                    title = stringResource(R.string.more_privacy_title),
                    subtitle = stringResource(R.string.more_privacy_subtitle),
                    iconRes = R.drawable.ic_lock_offline,
                    badgeColor = FaylumiYellow,
                    onClick = { onOpenRoute("settings/privacy") }
                )
                FaylumiCard(onClick = { onOpenRoute("settings/about") }) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = FaylumiPeach,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                Icons.Rounded.Info,
                                contentDescription = null,
                                tint = FaylumiTextDark,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.more_about_title), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.more_about_subtitle, versionName), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
private fun IconMenuRowCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    badgeColor: Color,
    onClick: () -> Unit
) {
    FaylumiCard(onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            FaylumiIconBadge(iconRes = iconRes, backgroundColor = badgeColor, size = 44.dp, iconSize = 22.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
        }
    }
}
