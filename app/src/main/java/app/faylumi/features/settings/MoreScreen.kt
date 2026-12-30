package app.faylumi.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.faylumi.R
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiPageContainer

private data class MoreMenuItem(val route: String, val titleRes: Int, val descRes: Int)

@Composable
fun MoreScreen(
    onOpenRoute: (String) -> Unit,
    versionName: String,
    modifier: Modifier = Modifier
) {
    val toolkitItems = listOf(
        MoreMenuItem("module/household", R.string.module_household, R.string.module_household_desc),
        MoreMenuItem("module/records", R.string.module_records, R.string.module_records_desc),
        MoreMenuItem("module/learn", R.string.module_learn, R.string.module_learn_desc),
        MoreMenuItem("module/voice", R.string.module_voice, R.string.module_voice_desc),
        MoreMenuItem("module/family", R.string.module_family, R.string.module_family_desc),
        MoreMenuItem("module/travel", R.string.module_travel, R.string.module_travel_desc),
        MoreMenuItem("module/safety", R.string.module_safety, R.string.module_safety_desc),
        MoreMenuItem("module/templates", R.string.module_templates, R.string.module_templates_desc)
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
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    stringResource(R.string.more_section_tools),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                toolkitItems.forEach { item ->
                    MenuRowCard(
                        title = stringResource(item.titleRes),
                        subtitle = stringResource(item.descRes),
                        onClick = { onOpenRoute(item.route) }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    stringResource(R.string.more_section_app),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                MenuRowCard(
                    title = stringResource(R.string.action_settings),
                    subtitle = "Theme, interface mode, language, text size, dashboard",
                    onClick = { onOpenRoute("settings/main") }
                )
                MenuRowCard(
                    title = stringResource(R.string.more_data_title),
                    subtitle = "Export/import JSON backups or delete local data",
                    onClick = { onOpenRoute("settings/data") }
                )
                MenuRowCard(
                    title = stringResource(R.string.more_privacy_title),
                    subtitle = stringResource(R.string.more_privacy_subtitle),
                    onClick = { onOpenRoute("settings/privacy") }
                )
                MenuRowCard(
                    title = stringResource(R.string.more_about_title),
                    subtitle = stringResource(R.string.more_about_subtitle, versionName),
                    onClick = { onOpenRoute("settings/about") }
                )
            }
        }
    }
}

@Composable
private fun MenuRowCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    FaylumiCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
        }
    }
}
