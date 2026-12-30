package app.faylumi.features.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AssistChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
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
import app.faylumi.design.components.FaylumiActionTile
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiEmptyState
import app.faylumi.design.components.FaylumiIconBadge
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.parseHexColor
import app.faylumi.design.theme.FaylumiDimens
import app.faylumi.design.theme.FaylumiLavender
import app.faylumi.design.theme.FaylumiPeach
import app.faylumi.design.theme.FaylumiTeal
import app.faylumi.design.theme.FaylumiTextDark
import app.faylumi.design.theme.FaylumiYellow
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.time.LocalDate
import java.time.LocalTime
import java.util.Date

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
    val activeLocale = remember(prefs.languageTag) {
        app.faylumi.core.common.LocaleHelper.resolveLocale(prefs.languageTag)
    }
    val dateLabel = remember(activeLocale) { DateGreeting.formatFullDate(LocalDate.now(), activeLocale) }
    val todayIso = remember { LocalDate.now().toString() }

    val isSimple = prefs.interfaceMode == InterfaceMode.SIMPLE
    val spacing = if (prefs.dashboardDensity == DashboardDensity.COMPACT) 12.dp else 18.dp
    val badgeSize = if (isSimple) 56.dp else 48.dp

    val showSection: (DashboardSection) -> Boolean = { section ->
        when {
            isSimple -> section in setOf(
                DashboardSection.QUICK_CAPTURE,
                DashboardSection.PINNED_CARDS,
                DashboardSection.TODAY_TASKS,
                DashboardSection.RECENT_TOOLS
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

    Box(modifier = modifier.fillMaxSize()) {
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

                    // Offline lock badge
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_lock_offline),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.home_offline_badge),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // Visual 2x2 Big-Button Quick Actions (easy to understand with icons + colors!)
                    if (showSection(DashboardSection.QUICK_CAPTURE)) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FaylumiActionTile(
                                    title = stringResource(R.string.lifecards_new),
                                    iconRes = R.drawable.ic_card,
                                    badgeColor = FaylumiTeal,
                                    badgeSize = badgeSize,
                                    onClick = onOpenNewCard,
                                    modifier = Modifier.weight(1f)
                                )
                                FaylumiActionTile(
                                    title = stringResource(R.string.home_section_quick_capture),
                                    iconRes = R.drawable.ic_note,
                                    badgeColor = FaylumiPeach,
                                    badgeSize = badgeSize,
                                    onClick = onOpenQuickCapture,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FaylumiActionTile(
                                    title = stringResource(R.string.organize_tab_reminders),
                                    iconRes = R.drawable.ic_bell,
                                    badgeColor = FaylumiYellow,
                                    badgeSize = badgeSize,
                                    onClick = onOpenOrganize,
                                    modifier = Modifier.weight(1f)
                                )
                                FaylumiActionTile(
                                    title = stringResource(R.string.module_voice),
                                    iconRes = R.drawable.ic_mic,
                                    badgeColor = FaylumiLavender,
                                    badgeSize = badgeSize,
                                    onClick = { onOpenModule("voice") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    if (!hasAnyContent) {
                        FaylumiEmptyState(
                            title = stringResource(R.string.home_empty_title),
                            body = stringResource(R.string.home_empty_body)
                        )
                    }

                    if (showSection(DashboardSection.PINNED_CARDS) && pinnedCards.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_pin),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.home_section_pinned_cards), style = MaterialTheme.typography.titleMedium)
                            }
                            pinnedCards.take(4).forEach { card ->
                                FaylumiCard(
                                    containerColor = parseHexColor(card.coverColorHex),
                                    onClick = { onOpenCard(card.id) }
                                ) {
                                    val textColor = if (card.coverColorHex.equals("#2D7A6D", true)) Color.White else FaylumiTextDark
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_card),
                                            contentDescription = null,
                                            tint = textColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(card.title, style = MaterialTheme.typography.titleMedium, color = textColor)
                                            if (card.description.isNotBlank()) {
                                                Text(card.description, style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.85f), maxLines = 2)
                                            }
                                        }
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_checklist),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.home_section_today_tasks), style = MaterialTheme.typography.titleMedium)
                                }
                                AssistChip(onClick = onOpenOrganize, label = { Text(stringResource(R.string.action_see_all)) })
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_bell),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.home_section_upcoming_reminders), style = MaterialTheme.typography.titleMedium)
                            }
                            upcomingReminders.forEach { rem ->
                                FaylumiCard(onClick = onOpenOrganize) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        FaylumiIconBadge(
                                            iconRes = R.drawable.ic_bell,
                                            backgroundColor = FaylumiYellow,
                                            size = 40.dp,
                                            iconSize = 20.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rem.title, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, activeLocale)
                                                    .format(Date(rem.triggerAtEpochMs)),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (showSection(DashboardSection.ROUTINES) && routines.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_repeat),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.home_section_routines), style = MaterialTheme.typography.titleMedium)
                            }
                            routines.take(3).forEach { r ->
                                FaylumiCard(onClick = onOpenOrganize) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        FaylumiIconBadge(
                                            iconRes = R.drawable.ic_repeat,
                                            backgroundColor = FaylumiTeal,
                                            size = 38.dp,
                                            iconSize = 20.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(r.title, style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                            }
                        }
                    }

                    if (showSection(DashboardSection.RECENT_TOOLS)) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(stringResource(R.string.home_section_recent_tools), style = MaterialTheme.typography.titleMedium)
                            val quickTools = listOf(
                                Triple("household", R.string.module_household, R.drawable.ic_home_tool to FaylumiPeach),
                                Triple("records", R.string.module_records, R.drawable.ic_wallet to FaylumiYellow),
                                Triple("learn", R.string.module_learn, R.drawable.ic_book to FaylumiLavender),
                                Triple("travel", R.string.module_travel, R.drawable.ic_bag to FaylumiTeal),
                                Triple("safety", R.string.module_safety, R.drawable.ic_shield to FaylumiPeach),
                                Triple("templates", R.string.module_templates, R.drawable.ic_grid to FaylumiYellow)
                            )
                            quickTools.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { (key, labelRes, iconAndColor) ->
                                        FaylumiActionTile(
                                            title = stringResource(labelRes),
                                            iconRes = iconAndColor.first,
                                            badgeColor = iconAndColor.second,
                                            badgeSize = 44.dp,
                                            onClick = { onOpenModule(key) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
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
