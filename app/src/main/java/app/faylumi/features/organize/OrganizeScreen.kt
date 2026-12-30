package app.faylumi.features.organize

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.faylumi.R
import app.faylumi.design.components.FaylumiEmptyState
import app.faylumi.design.theme.FaylumiDimens

@Composable
fun OrganizeScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = FaylumiDimens.ScreenHorizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = FaylumiDimens.MaxContentWidth)
                .fillMaxWidth()
                .padding(vertical = FaylumiDimens.ScreenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(FaylumiDimens.SectionSpacing)
        ) {
            Text(
                text = stringResource(R.string.nav_organize),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            FaylumiEmptyState(
                title = stringResource(R.string.organize_empty_title),
                body = stringResource(R.string.organize_empty_body),
                icon = Icons.Rounded.DateRange
            )
        }
    }
}
