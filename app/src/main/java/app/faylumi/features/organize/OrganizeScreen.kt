package app.faylumi.features.organize

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.faylumi.R
import app.faylumi.core.di.AppContainer
import app.faylumi.core.notifications.ReminderNotificationHelper
import app.faylumi.data.database.entities.ReminderEntity
import app.faylumi.data.database.entities.RoutineEntity
import app.faylumi.data.database.entities.RoutineStepEntity
import app.faylumi.data.database.entities.TaskEntity
import app.faylumi.design.components.ConfirmDeleteDialog
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiEmptyState
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.domain.usecase.FaylumiLogic
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Date
import java.util.UUID

@Composable
fun OrganizeScreen(
    container: AppContainer,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repo = container.repository
    val scope = rememberCoroutineScope()

    val tasks by repo.observeTasks().collectAsStateWithLifecycle(initialValue = emptyList())
    val reminders by repo.observeReminders().collectAsStateWithLifecycle(initialValue = emptyList())
    val routines by repo.observeRoutines().collectAsStateWithLifecycle(initialValue = emptyList())

    var tabIndex by remember { mutableIntStateOf(0) }
    var showTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<ReminderEntity?>(null) }
    var showRoutineDialog by remember { mutableStateOf(false) }
    var editingRoutine by remember { mutableStateOf<RoutineEntity?>(null) }
    var editingRoutineSteps by remember { mutableStateOf<List<RoutineStepEntity>>(emptyList()) }
    var taskToDelete by remember { mutableStateOf<TaskEntity?>(null) }
    var reminderToDelete by remember { mutableStateOf<ReminderEntity?>(null) }
    var routineToDelete by remember { mutableStateOf<RoutineEntity?>(null) }
    var selectedCalendarDate by remember { mutableStateOf(LocalDate.now()) }
    var notifPermissionGranted by remember { mutableStateOf(ReminderNotificationHelper.hasNotificationPermission(context)) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifPermissionGranted = granted
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FaylumiPageContainer {
                    Column(modifier = Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.nav_organize), style = MaterialTheme.typography.headlineMedium)
                        ScrollableTabRow(selectedTabIndex = tabIndex, edgePadding = 0.dp) {
                            Tab(
                                selected = tabIndex == 0,
                                onClick = { tabIndex = 0 },
                                text = { Text(stringResource(R.string.organize_tab_tasks)) },
                                icon = { Icon(androidx.compose.ui.res.painterResource(R.drawable.ic_checklist), contentDescription = null) }
                            )
                            Tab(
                                selected = tabIndex == 1,
                                onClick = { tabIndex = 1 },
                                text = { Text(stringResource(R.string.organize_tab_reminders)) },
                                icon = { Icon(androidx.compose.ui.res.painterResource(R.drawable.ic_bell), contentDescription = null) }
                            )
                            Tab(
                                selected = tabIndex == 2,
                                onClick = { tabIndex = 2 },
                                text = { Text(stringResource(R.string.organize_tab_routines)) },
                                icon = { Icon(androidx.compose.ui.res.painterResource(R.drawable.ic_repeat), contentDescription = null) }
                            )
                            Tab(
                                selected = tabIndex == 3,
                                onClick = { tabIndex = 3 },
                                text = { Text(stringResource(R.string.organize_tab_calendar)) },
                                icon = { Icon(androidx.compose.ui.res.painterResource(R.drawable.ic_calendar), contentDescription = null) }
                            )
                        }
                    }
                }
            }

            when (tabIndex) {
                0 -> {
                    if (tasks.isEmpty()) {
                        item {
                            FaylumiPageContainer {
                                FaylumiEmptyState(
                                    title = stringResource(R.string.organize_empty_title),
                                    body = stringResource(R.string.organize_empty_body),
                                    icon = Icons.Rounded.DateRange,
                                    actionLabel = stringResource(R.string.organize_add_task),
                                    onAction = { editingTask = null; showTaskDialog = true }
                                )
                            }
                        }
                    } else {
                        items(tasks, key = { it.id }) { task ->
                            FaylumiPageContainer {
                                FaylumiCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = task.isCompleted,
                                            onCheckedChange = { scope.launch { repo.toggleTask(task) } }
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                task.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                                            )
                                            val meta = listOfNotNull(
                                                task.dueDate,
                                                app.faylumi.core.common.LocalizedLabels.priority(task.priority)
                                            ).joinToString(" • ")
                                            if (meta.isNotBlank()) {
                                                Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            if (task.description.isNotBlank()) {
                                                Text(task.description, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                        IconButton(onClick = { editingTask = task; showTaskDialog = true }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                        }
                                        IconButton(onClick = { taskToDelete = task }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (!notifPermissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        item {
                            FaylumiPageContainer {
                                FaylumiCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                    Text(stringResource(R.string.reminder_permission_note), style = MaterialTheme.typography.bodySmall)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    AssistChip(
                                        onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                        label = { Text(stringResource(R.string.organize_enable_notifications)) }
                                    )
                                }
                            }
                        }
                    }
                    if (reminders.isEmpty()) {
                        item {
                            FaylumiPageContainer {
                                FaylumiEmptyState(
                                    title = stringResource(R.string.organize_no_reminders_title),
                                    body = stringResource(R.string.organize_no_reminders_body),
                                    actionLabel = stringResource(R.string.organize_add_reminder),
                                    onAction = { editingReminder = null; showReminderDialog = true }
                                )
                            }
                        }
                    } else {
                        val activeLocale = androidx.compose.ui.platform.LocalConfiguration.current.locales.get(0) ?: java.util.Locale.getDefault()
                        items(reminders, key = { it.id }) { rem ->
                            FaylumiPageContainer {
                                FaylumiCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rem.title, style = MaterialTheme.typography.titleMedium)
                                            val whenText = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, activeLocale)
                                                .format(Date(rem.triggerAtEpochMs))
                                            val repeatLabel = app.faylumi.core.common.LocalizedLabels.repeatRule(rem.repeatRule)
                                            Text("$whenText • $repeatLabel", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            if (rem.message.isNotBlank()) Text(rem.message, style = MaterialTheme.typography.bodySmall)
                                        }
                                        Switch(
                                            checked = rem.isEnabled,
                                            onCheckedChange = { scope.launch { repo.toggleReminder(rem) } }
                                        )
                                        IconButton(onClick = { editingReminder = rem; showReminderDialog = true }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                        }
                                        IconButton(onClick = { reminderToDelete = rem }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    if (routines.isEmpty()) {
                        item {
                            FaylumiPageContainer {
                                FaylumiEmptyState(
                                    title = stringResource(R.string.organize_no_routines_title),
                                    body = stringResource(R.string.organize_no_routines_body),
                                    actionLabel = stringResource(R.string.organize_add_routine),
                                    onAction = { editingRoutine = null; editingRoutineSteps = emptyList(); showRoutineDialog = true }
                                )
                            }
                        }
                    } else {
                        items(routines, key = { it.id }) { routine ->
                            val steps by repo.observeRoutineSteps(routine.id).collectAsStateWithLifecycle(initialValue = emptyList())
                            val done = steps.count { it.isCompleted }
                            FaylumiPageContainer {
                                FaylumiCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(routine.title, style = MaterialTheme.typography.titleMedium)
                                            Text(stringResource(R.string.organize_steps_complete, done, steps.size), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Row {
                                            IconButton(onClick = { editingRoutine = routine; editingRoutineSteps = steps; showRoutineDialog = true }) {
                                                Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                            }
                                            IconButton(onClick = { scope.launch { repo.resetRoutine(routine.id) } }) {
                                                Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.action_reset))
                                            }
                                            IconButton(onClick = { routineToDelete = routine }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                    if (steps.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        LinearProgressIndicator(
                                            progress = { FaylumiLogic.progressFraction(done, steps.size) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        steps.forEach { step ->
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Checkbox(
                                                    checked = step.isCompleted,
                                                    onCheckedChange = { c -> scope.launch { repo.setRoutineStepCompleted(step.id, c) } }
                                                )
                                                Text(step.title, style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        FaylumiPageContainer {
                            OfflineMonthCalendar(
                                selectedDate = selectedCalendarDate,
                                onSelectDate = { selectedCalendarDate = it },
                                taskDates = tasks.mapNotNull { FaylumiLogic.parseIsoDateOrNull(it.dueDate) }.toSet(),
                                reminderDates = reminders.filter { it.isEnabled }.map {
                                    Instant.ofEpochMilli(it.triggerAtEpochMs).atZone(ZoneId.systemDefault()).toLocalDate()
                                }.toSet()
                            )
                        }
                    }
                    val iso = selectedCalendarDate.toString()
                    val dayTasks = tasks.filter { it.dueDate == iso }
                    val dayReminders = reminders.filter {
                        Instant.ofEpochMilli(it.triggerAtEpochMs).atZone(ZoneId.systemDefault()).toLocalDate() == selectedCalendarDate
                    }
                    item {
                        FaylumiPageContainer {
                            FaylumiCard {
                                Text(stringResource(R.string.organize_selected_day, iso), style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(6.dp))
                                if (dayTasks.isEmpty() && dayReminders.isEmpty()) {
                                    Text(stringResource(R.string.organize_no_day_items), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                } else {
                                    dayTasks.forEach { Text(stringResource(R.string.organize_day_task, it.title), style = MaterialTheme.typography.bodyMedium) }
                                    dayReminders.forEach { Text(stringResource(R.string.organize_day_reminder, it.title), style = MaterialTheme.typography.bodyMedium) }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(92.dp)) }
        }

        if (tabIndex in 0..2) {
            FloatingActionButton(
                onClick = {
                    when (tabIndex) {
                        0 -> { editingTask = null; showTaskDialog = true }
                        1 -> { editingReminder = null; showReminderDialog = true }
                        2 -> { editingRoutine = null; editingRoutineSteps = emptyList(); showRoutineDialog = true }
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add))
            }
        }
    }

    if (showTaskDialog) {
        AddTaskDialog(
            initial = editingTask,
            onSave = { t -> scope.launch { repo.saveTask(t) }; showTaskDialog = false; editingTask = null },
            onDismiss = { showTaskDialog = false; editingTask = null }
        )
    }
    if (showReminderDialog) {
        AddReminderDialog(
            initial = editingReminder,
            onSave = { r -> scope.launch { repo.saveReminder(r) }; showReminderDialog = false; editingReminder = null },
            onDismiss = { showReminderDialog = false; editingReminder = null }
        )
    }
    if (showRoutineDialog) {
        AddRoutineDialog(
            initial = editingRoutine,
            initialSteps = editingRoutineSteps,
            onSave = { r, steps -> scope.launch { repo.saveRoutine(r, steps) }; showRoutineDialog = false; editingRoutine = null; editingRoutineSteps = emptyList() },
            onDismiss = { showRoutineDialog = false; editingRoutine = null; editingRoutineSteps = emptyList() }
        )
    }
    taskToDelete?.let { t ->
        ConfirmDeleteDialog(stringResource(R.string.confirm_delete_title), stringResource(R.string.confirm_delete_body, t.title), {
            scope.launch { repo.deleteTask(t.id) }; taskToDelete = null
        }, { taskToDelete = null })
    }
    reminderToDelete?.let { r ->
        ConfirmDeleteDialog(stringResource(R.string.confirm_delete_title), stringResource(R.string.confirm_delete_body, r.title), {
            scope.launch { repo.deleteReminder(r.id) }; reminderToDelete = null
        }, { reminderToDelete = null })
    }
    routineToDelete?.let { r ->
        ConfirmDeleteDialog(stringResource(R.string.confirm_delete_title), stringResource(R.string.confirm_delete_body, r.title), {
            scope.launch { repo.deleteRoutine(r.id) }; routineToDelete = null
        }, { routineToDelete = null })
    }
}

@Composable
private fun OfflineMonthCalendar(
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    taskDates: Set<LocalDate>,
    reminderDates: Set<LocalDate>
) {
    val month = YearMonth.from(selectedDate)
    val firstDay = month.atDay(1)
    val offset = firstDay.dayOfWeek.value - 1
    val totalDays = month.lengthOfMonth()

    val activeLocale = androidx.compose.ui.platform.LocalConfiguration.current.locales.get(0) ?: java.util.Locale.getDefault()
    val monthLabel = month.month.getDisplayName(java.time.format.TextStyle.FULL, activeLocale)

    FaylumiCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { onSelectDate(selectedDate.minusMonths(1)) }) { Text(stringResource(R.string.action_prev)) }
            Text("$monthLabel ${month.year}", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { onSelectDate(selectedDate.plusMonths(1)) }) { Text(stringResource(R.string.action_next)) }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf(
                R.string.cal_mon, R.string.cal_tue, R.string.cal_wed,
                R.string.cal_thu, R.string.cal_fri, R.string.cal_sat, R.string.cal_sun
            ).forEach { dRes ->
                Text(stringResource(dRes), modifier = Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        val cells = offset + totalDays
        val rows = (cells + 6) / 7
        for (r in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                for (c in 0 until 7) {
                    val idx = r * 7 + c - offset + 1
                    if (idx in 1..totalDays) {
                        val date = month.atDay(idx)
                        val isSelected = date == selectedDate
                        val hasDot = date in taskDates || date in reminderDates
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                .clickable { onSelectDate(date) }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                idx.toString(),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (hasDot) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AddTaskDialog(
    initial: TaskEntity?,
    onSave: (TaskEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val errTitleReq = stringResource(R.string.err_title_required)
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var desc by remember(initial) { mutableStateOf(initial?.description ?: "") }
    var dueDate by remember(initial) { mutableStateOf(initial?.dueDate ?: LocalDate.now().toString()) }
    var priority by remember(initial) { mutableStateOf(initial?.priority ?: "MEDIUM") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.organize_new_task else R.string.organize_edit_task)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it; err = null }, label = { Text(stringResource(R.string.label_title_required)) }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(stringResource(R.string.label_description)) })
                OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text(stringResource(R.string.label_due_date_format)) }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("LOW", "MEDIUM", "HIGH").forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(app.faylumi.core.common.LocalizedLabels.priority(p)) })
                    }
                }
                err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank()) err = errTitleReq
                else {
                    val now = System.currentTimeMillis()
                    val task = initial?.copy(
                        title = title.trim(),
                        description = desc.trim(),
                        dueDate = dueDate.trim().ifEmpty { null },
                        priority = priority,
                        updatedAt = now
                    ) ?: TaskEntity(UUID.randomUUID().toString(), title.trim(), desc.trim(), dueDate.trim().ifEmpty { null }, null, priority, null, null, false, null, now, now)
                    onSave(task)
                }
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}

@Composable
private fun AddReminderDialog(
    initial: ReminderEntity?,
    onSave: (ReminderEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val errTitleReq = stringResource(R.string.err_title_required)
    val errDateTime = stringResource(R.string.err_date_time_format)
    val initialZdt = remember(initial) {
        initial?.let { Instant.ofEpochMilli(it.triggerAtEpochMs).atZone(ZoneId.systemDefault()) }
    }
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var message by remember(initial) { mutableStateOf(initial?.message ?: "") }
    var dateText by remember(initial) { mutableStateOf(initialZdt?.toLocalDate()?.toString() ?: LocalDate.now().toString()) }
    var timeText by remember(initial) { mutableStateOf(initialZdt?.toLocalTime()?.let { "%02d:%02d".format(it.hour, it.minute) } ?: "09:00") }
    var repeat by remember(initial) { mutableStateOf(initial?.repeatRule ?: "NONE") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.organize_new_reminder else R.string.organize_edit_reminder)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it; err = null }, label = { Text(stringResource(R.string.label_title_required)) }, singleLine = true)
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text(stringResource(R.string.organize_message)) })
                OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text(stringResource(R.string.label_date_format)) }, singleLine = true)
                OutlinedTextField(value = timeText, onValueChange = { timeText = it }, label = { Text(stringResource(R.string.label_time_format)) }, singleLine = true)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("NONE", "DAILY", "WEEKLY", "MONTHLY").forEach { r ->
                        FilterChip(selected = repeat == r, onClick = { repeat = r }, label = { Text(app.faylumi.core.common.LocalizedLabels.repeatRule(r)) })
                    }
                }
                err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank()) {
                    err = errTitleReq
                    return@TextButton
                }
                val parsedDate = FaylumiLogic.parseIsoDateOrNull(dateText)
                val parsedTime = runCatching { LocalTime.parse(timeText.trim()) }.getOrNull()
                if (parsedDate == null || parsedTime == null) {
                    err = errDateTime
                    return@TextButton
                }
                val epoch = ZonedDateTime.of(parsedDate, parsedTime, ZoneId.systemDefault()).toInstant().toEpochMilli()
                val now = System.currentTimeMillis()
                val rem = initial?.copy(
                    title = title.trim(),
                    message = message.trim(),
                    triggerAtEpochMs = epoch,
                    repeatRule = repeat
                ) ?: ReminderEntity(UUID.randomUUID().toString(), title.trim(), message.trim(), epoch, repeat, true, null, null, null, now)
                onSave(rem)
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}

@Composable
private fun AddRoutineDialog(
    initial: RoutineEntity?,
    initialSteps: List<RoutineStepEntity>,
    onSave: (RoutineEntity, List<RoutineStepEntity>) -> Unit,
    onDismiss: () -> Unit
) {
    val errTitleReq = stringResource(R.string.err_title_required)
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var stepsText by remember(initial, initialSteps) {
        mutableStateOf(initialSteps.sortedBy { it.sortOrder }.joinToString("\n") { it.title })
    }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.organize_new_routine else R.string.organize_edit_routine)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it; err = null }, label = { Text(stringResource(R.string.organize_routine_title_req)) }, singleLine = true)
                OutlinedTextField(value = stepsText, onValueChange = { stepsText = it }, label = { Text(stringResource(R.string.organize_steps_lines)) }, minLines = 4)
                err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank()) err = errTitleReq
                else {
                    val now = System.currentTimeMillis()
                    val rid = initial?.id ?: UUID.randomUUID().toString()
                    val existingByTitle = initialSteps.associateBy { it.title.trim() }
                    val steps = stepsText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                        .mapIndexed { i, s ->
                            existingByTitle[s]?.copy(sortOrder = i)
                                ?: RoutineStepEntity(UUID.randomUUID().toString(), rid, s, "", false, i)
                        }
                    val routine = initial?.copy(title = title.trim(), updatedAt = now)
                        ?: RoutineEntity(rid, title.trim(), "", null, null, null, now, now)
                    onSave(routine, steps)
                }
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}
