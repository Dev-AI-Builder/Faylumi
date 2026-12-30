package app.faylumi.features.lifecards

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.faylumi.R
import app.faylumi.core.di.AppContainer
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiEmptyState
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.parseHexColor
import app.faylumi.design.theme.FaylumiDimens
import app.faylumi.design.theme.FaylumiTextDark
import app.faylumi.domain.usecase.FaylumiLogic
import kotlinx.coroutines.launch

@Composable
fun LifeCardsScreen(
    container: AppContainer,
    onOpenCard: (String) -> Unit,
    onCreateCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val repo = container.repository
    val scope = rememberCoroutineScope()
    val activeCards by repo.observeActiveCards().collectAsStateWithLifecycle(initialValue = emptyList())
    val archivedCards by repo.observeArchivedCards().collectAsStateWithLifecycle(initialValue = emptyList())
    val categories by repo.observeCategories().collectAsStateWithLifecycle(initialValue = emptyList())
    val templates by repo.observeTemplates().collectAsStateWithLifecycle(initialValue = emptyList())

    var tabIndex by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }

    val sourceCards = if (tabIndex == 0) activeCards else archivedCards
    val filtered = remember(sourceCards, searchQuery, selectedCategoryId) {
        sourceCards.filter { card ->
            val catOk = selectedCategoryId == null || card.categoryId == selectedCategoryId
            val queryOk = FaylumiLogic.matchesKeywordQuery(searchQuery, card.title, card.description, card.notes)
            catOk && queryOk
        }
    }
    val categoryNameMap = remember(categories) { categories.associate { it.id to it.name } }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FaylumiPageContainer {
                    Column(
                        modifier = Modifier.padding(top = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.nav_life_cards),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TabRow(selectedTabIndex = tabIndex) {
                            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text(stringResource(R.string.lifecards_active)) })
                            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text(stringResource(R.string.lifecards_archived)) })
                        }
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(stringResource(R.string.lifecards_filter_hint)) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (categories.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = selectedCategoryId == null,
                                    onClick = { selectedCategoryId = null },
                                    label = { Text(stringResource(R.string.filter_all)) }
                                )
                                categories.forEach { cat ->
                                    FilterChip(
                                        selected = selectedCategoryId == cat.id,
                                        onClick = { selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id },
                                        label = { Text(app.faylumi.core.common.LocalizedLabels.category(cat.name)) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (tabIndex == 0 && templates.isNotEmpty()) {
                item {
                    FaylumiPageContainer {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.lifecards_templates),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                templates.forEach { tpl ->
                                    AssistChip(
                                        onClick = {
                                            scope.launch {
                                                val createdId = repo.createCardFromTemplate(tpl.id)
                                                if (createdId != null) onOpenCard(createdId)
                                            }
                                        },
                                        label = { Text(app.faylumi.core.common.LocalizedLabels.templateTitle(tpl.id, tpl.title)) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    FaylumiPageContainer {
                        FaylumiEmptyState(
                            title = stringResource(R.string.lifecards_empty_title),
                            body = stringResource(R.string.lifecards_empty_body),
                            icon = Icons.Rounded.Star,
                            actionLabel = if (tabIndex == 0) stringResource(R.string.lifecards_new) else null,
                            onAction = if (tabIndex == 0) onCreateCard else null
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { card ->
                    FaylumiPageContainer {
                        val textColor = if (card.coverColorHex.equals("#2D7A6D", true)) Color.White else FaylumiTextDark
                        FaylumiCard(
                            containerColor = parseHexColor(card.coverColorHex),
                            onClick = { onOpenCard(card.id) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(card.title, style = MaterialTheme.typography.titleMedium, color = textColor)
                                    val catName = card.categoryId?.let { categoryNameMap[it] }
                                    if (!catName.isNullOrBlank()) {
                                        Text(app.faylumi.core.common.LocalizedLabels.category(catName), style = MaterialTheme.typography.labelMedium, color = textColor.copy(alpha = 0.8f))
                                    }
                                }
                                if (card.isFavorite) {
                                    Icon(Icons.Rounded.Favorite, contentDescription = stringResource(R.string.action_favorite), tint = textColor)
                                }
                            }
                            if (card.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(card.description, style = MaterialTheme.typography.bodyMedium, color = textColor.copy(alpha = 0.9f), maxLines = 2)
                            }
                            if (card.isPinned) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(stringResource(R.string.label_pinned), style = MaterialTheme.typography.labelMedium, color = textColor.copy(alpha = 0.75f))
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(92.dp)) }
        }

        FloatingActionButton(
            onClick = onCreateCard,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(FaylumiDimens.ScreenHorizontalPadding)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.lifecards_new))
        }
    }
}
