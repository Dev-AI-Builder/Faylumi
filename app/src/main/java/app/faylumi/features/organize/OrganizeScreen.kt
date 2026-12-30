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
    var showReminderDialog by remember { mutableStateOf(false) }
    var showRoutineDialog by remember { mutableStateOf(false) }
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
                                    actionLabel = "Add task",
                                    onAction = { showTaskDialog = true }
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
                                            val meta = listOfNotNull(task.dueDate, task.priority).joinToString(" • ")
                                            if (meta.isNotBlank()) {
                                                Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            if (task.description.isNotBlank()) {
                                                Text(task.description, style = MaterialTheme.typography.bodySmall)
                                            }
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
                                        label = { Text("Enable notifications") }
                                    )
                                }
                            }
                        }
                    }
                    if (reminders.isEmpty()) {
                        item {
                            FaylumiPageContainer {
                                FaylumiEmptyState(
                                    title = "No reminders yet",
                                    body = "Schedule local offline alerts with optional repeat rules.",
                                    actionLabel = "Add reminder",
                                    onAction = { showReminderDialog = true }
                                )
                            }
                        }
                    } else {
                        items(reminders, key = { it.id }) { rem ->
                            FaylumiPageContainer {
                                FaylumiCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rem.title, style = MaterialTheme.typography.titleMedium)
                                            val whenText = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                                                .format(Date(rem.triggerAtEpochMs))
                                            Text("$whenText • ${rem.repeatRule}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            if (rem.message.isNotBlank()) Text(rem.message, style = MaterialTheme.typography.bodySmall)
                                        }
                                        Switch(
                                            checked = rem.isEnabled,
                                            onCheckedChange = { scope.launch { repo.toggleReminder(rem) } }
                                        )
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
                                    title = "No routines yet",
                                    body = "Build reusable sequences like morning, evening, or study routines.",
                                    actionLabel = "Add routine",
                                    onAction = { showRoutineDialog = true }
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
                                            Text("$done / ${steps.size} steps complete", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Row {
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
                                Text("Selected: $iso", style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(6.dp))
                                if (dayTasks.isEmpty() && dayReminders.isEmpty()) {
                                    Text("No tasks or reminders on this day.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                } else {
                                    dayTasks.forEach { Text("• Task: ${it.title}", style = MaterialTheme.typography.bodyMedium) }
                                    dayReminders.forEach { Text("• Reminder: ${it.title}", style = MaterialTheme.typography.bodyMedium) }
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
                        0 -> showTaskDialog = true
                        1 -> showReminderDialog = true
                        2 -> showRoutineDialog = true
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
            onSave = { t -> scope.launch { repo.saveTask(t) }; showTaskDialog = false },
            onDismiss = { showTaskDialog = false }
        )
    }
    if (showReminderDialog) {
        AddReminderDialog(
            onSave = { r -> scope.launch { repo.saveReminder(r) }; showReminderDialog = false },
            onDismiss = { showReminderDialog = false }
        )
    }
    if (showRoutineDialog) {
        AddRoutineDialog(
            onSave = { r, steps -> scope.launch { repo.saveRoutine(r, steps) }; showRoutineDialog = false },
            onDismiss = { showRoutineDialog = false }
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

    FaylumiCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { onSelectDate(selectedDate.minusMonths(1)) }) { Text("Prev") }
            Text("${month.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${month.year}", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { onSelectDate(selectedDate.plusMonths(1)) }) { Text("Next") }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                Text(d, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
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
private fun AddTaskDialog(onSave: (TaskEntity) -> Unit, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var priority by remember { mutableStateOf("MEDIUM") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it; err = null }, label = { Text("Title *") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due date (yyyy-MM-dd)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("LOW", "MEDIUM", "HIGH").forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
                    }
                }
                err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank()) err = "Title is required."
                else {
                    val now = System.currentTimeMillis()
                    onSave(TaskEntity(UUID.randomUUID().toString(), title.trim(), desc.trim(), dueDate.trim().ifEmpty { null }, null, priority, null, null, false, null, now, now))
                }
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}

@Composable
private fun AddReminderDialog(onSave: (ReminderEntity) -> Unit, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf(LocalDate.now().toString()) }
    var timeText by remember { mutableStateOf("09:00") }
    var repeat by remember { mutableStateOf("NONE") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it; err = null }, label = { Text("Title *") }, singleLine = true)
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") })
                OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text("Date (yyyy-MM-dd)") }, singleLine = true)
                OutlinedTextField(value = timeText, onValueChange = { timeText = it }, label = { Text("Time (HH:mm)") }, singleLine = true)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("NONE", "DAILY", "WEEKLY", "MONTHLY").forEach { r ->
                        FilterChip(selected = repeat == r, onClick = { repeat = r }, label = { Text(r) })
                    }
                }
                err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank()) {
                    err = "Title is required."
                    return@TextButton
                }
                val parsedDate = FaylumiLogic.parseIsoDateOrNull(dateText)
                val parsedTime = runCatching { LocalTime.parse(timeText.trim()) }.getOrNull()
                if (parsedDate == null || parsedTime == null) {
                    err = "Use yyyy-MM-dd and HH:mm."
                    return@TextButton
                }
                val epoch = ZonedDateTime.of(parsedDate, parsedTime, ZoneId.systemDefault()).toInstant().toEpochMilli()
                val now = System.currentTimeMillis()
                onSave(ReminderEntity(UUID.randomUUID().toString(), title.trim(), message.trim(), epoch, repeat, true, null, null, null, now))
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}

@Composable
private fun AddRoutineDialog(onSave: (RoutineEntity, List<RoutineStepEntity>) -> Unit, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var stepsText by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New routine") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it; err = null }, label = { Text("Routine title *") }, singleLine = true)
                OutlinedTextField(value = stepsText, onValueChange = { stepsText = it }, label = { Text("Steps (one per line)") }, minLines = 4)
                err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank()) err = "Title is required."
                else {
                    val now = System.currentTimeMillis()
                    val rid = UUID.randomUUID().toString()
                    val steps = stepsText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                        .mapIndexed { i, s -> RoutineStepEntity(UUID.randomUUID().toString(), rid, s, "", false, i) }
                    onSave(RoutineEntity(rid, title.trim(), "", null, null, null, now, now), steps)
                }
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}
