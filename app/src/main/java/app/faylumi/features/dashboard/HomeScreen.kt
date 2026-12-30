package app.faylumi.features.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.faylumi.R
import app.faylumi.core.common.DateGreeting
import app.faylumi.core.common.GreetingPeriod
import app.faylumi.core.di.AppContainer
import app.faylumi.data.preferences.DashboardDensity
import app.faylumi.data.preferences.DashboardSection
import app.faylumi.data.preferences.InterfaceMode
import app.faylumi.data.preferences.UserPreferences
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiEmptyState
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.parseHexColor
import app.faylumi.design.theme.FaylumiDimens
import app.faylumi.design.theme.FaylumiTextDark
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.time.LocalDate
import java.time.LocalTime
import java.util.Date

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    container: AppContainer,
    prefs: UserPreferences,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQuickCapture: () -> Unit,
    onOpenCard: (String) -> Unit,
    onOpenNewCard: () -> Unit,
    onOpenOrganize: () -> Unit,
    onOpenModule: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val repo = container.repository
    val pinnedCards by repo.observePinnedCards().collectAsStateWithLifecycle(initialValue = emptyList())
    val allTasks by repo.observeTasks().collectAsStateWithLifecycle(initialValue = emptyList())
    val reminders by repo.observeReminders().collectAsStateWithLifecycle(initialValue = emptyList())
    val routines by repo.observeRoutines().collectAsStateWithLifecycle(initialValue = emptyList())
    val activeCards by repo.observeActiveCards().collectAsStateWithLifecycle(initialValue = emptyList())

    val greetingRes = remember {
        when (DateGreeting.periodFor(LocalTime.now())) {
            GreetingPeriod.MORNING -> R.string.greeting_morning
            GreetingPeriod.AFTERNOON -> R.string.greeting_afternoon
            GreetingPeriod.EVENING -> R.string.greeting_evening
        }
    }
    val dateLabel = remember { DateGreeting.formatFullDate(LocalDate.now()) }
    val todayIso = remember { LocalDate.now().toString() }

    val spacing = if (prefs.dashboardDensity == DashboardDensity.COMPACT) 12.dp else FaylumiDimens.SectionSpacing
    val isSimple = prefs.interfaceMode == InterfaceMode.SIMPLE
    val showSection: (DashboardSection) -> Boolean = { section ->
        when {
            isSimple -> section in setOf(
                DashboardSection.QUICK_CAPTURE,
                DashboardSection.PINNED_CARDS,
                DashboardSection.TODAY_TASKS
            )
            else -> prefs.visibleSections.contains(section.key)
        }
    }

    val visibleTasks = remember(allTasks, prefs.showCompletedTasks) {
        allTasks.filter { (prefs.showCompletedTasks || !it.isCompleted) && (it.dueDate == null || it.dueDate <= todayIso) }
            .take(5)
    }
    val upcomingReminders = remember(reminders) {
        reminders.filter { it.isEnabled }.take(4)
    }
    val hasAnyContent = activeCards.isNotEmpty() || allTasks.isNotEmpty() || reminders.isNotEmpty() || routines.isNotEmpty()

    androidx.compose.foundation.layout.Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            FaylumiPageContainer {
                Column(
                    modifier = Modifier.padding(top = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(spacing)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(greetingRes),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            IconButton(
                                onClick = onOpenSearch,
                                modifier = Modifier.sizeIn(minWidth = FaylumiDimens.MinTouchTarget, minHeight = FaylumiDimens.MinTouchTarget)
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.action_search))
                            }
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.sizeIn(minWidth = FaylumiDimens.MinTouchTarget, minHeight = FaylumiDimens.MinTouchTarget)
                            ) {
                                Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.action_settings))
                            }
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = stringResource(R.string.home_offline_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    if (!hasAnyContent) {
                        FaylumiEmptyState(
                            title = stringResource(R.string.home_empty_title),
                            body = stringResource(R.string.home_empty_body),
                            actionLabel = stringResource(R.string.lifecards_new),
                            onAction = onOpenNewCard
                        )
                    }

                    if (showSection(DashboardSection.QUICK_CAPTURE)) {
                        FaylumiCard(onClick = onOpenQuickCapture) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(stringResource(R.string.home_section_quick_capture), style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Note, task, idea, bookmark, or Life Card draft",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(onClick = onOpenQuickCapture) {
                                    Icon(Icons.Rounded.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.padding(2.dp))
                                    Text(stringResource(R.string.action_add))
                                }
                            }
                        }
                    }

                    if (showSection(DashboardSection.PINNED_CARDS) && pinnedCards.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.home_section_pinned_cards), style = MaterialTheme.typography.titleMedium)
                            pinnedCards.take(4).forEach { card ->
                                FaylumiCard(
                                    containerColor = parseHexColor(card.coverColorHex),
                                    onClick = { onOpenCard(card.id) }
                                ) {
                                    val textColor = if (card.coverColorHex.equals("#2D7A6D", true)) {
                                        androidx.compose.ui.graphics.Color.White
                                    } else FaylumiTextDark
                                    Text(card.title, style = MaterialTheme.typography.titleMedium, color = textColor)
                                    if (card.description.isNotBlank()) {
                                        Text(card.description, style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.85f), maxLines = 2)
                                    }
                                }
                            }
                        }
                    }

                    if (showSection(DashboardSection.TODAY_TASKS) && visibleTasks.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(stringResource(R.string.home_section_today_tasks), style = MaterialTheme.typography.titleMedium)
                                AssistChip(onClick = onOpenOrganize, label = { Text("See all") })
                            }
                            FaylumiCard {
                                visibleTasks.forEach { task ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = task.isCompleted,
                                            onCheckedChange = { scope.launch { repo.toggleTask(task) } }
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(task.title, style = MaterialTheme.typography.bodyLarge)
                                            task.dueDate?.let {
                                                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (showSection(DashboardSection.UPCOMING_REMINDERS) && upcomingReminders.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.home_section_upcoming_reminders), style = MaterialTheme.typography.titleMedium)
                            upcomingReminders.forEach { rem ->
                                FaylumiCard(onClick = onOpenOrganize) {
                                    Text(rem.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                                            .format(Date(rem.triggerAtEpochMs)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (showSection(DashboardSection.ROUTINES) && routines.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.home_section_routines), style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                routines.take(6).forEach { r ->
                                    AssistChip(onClick = onOpenOrganize, label = { Text(r.title) })
                                }
                            }
                        }
                    }

                    if (showSection(DashboardSection.RECENT_TOOLS)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.home_section_recent_tools), style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AssistChip(onClick = { onOpenModule("household") }, label = { Text(stringResource(R.string.module_household)) })
                                AssistChip(onClick = { onOpenModule("records") }, label = { Text(stringResource(R.string.module_records)) })
                                AssistChip(onClick = { onOpenModule("learn") }, label = { Text(stringResource(R.string.module_learn)) })
                                AssistChip(onClick = { onOpenModule("travel") }, label = { Text(stringResource(R.string.module_travel)) })
                                AssistChip(onClick = { onOpenModule("safety") }, label = { Text(stringResource(R.string.module_safety)) })
                                AssistChip(onClick = { onOpenModule("templates") }, label = { Text(stringResource(R.string.module_templates)) })
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onOpenQuickCapture,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.capture_title))
        }
    }
}
