package app.faylumi.features.travel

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.faylumi.R
import app.faylumi.core.di.AppContainer
import app.faylumi.data.database.entities.TravelChecklistItemEntity
import app.faylumi.data.database.entities.TravelPlanEntity
import app.faylumi.design.components.AttachmentPickerRow
import app.faylumi.design.components.AttachmentPreviewBar
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiEmptyState
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.FaylumiSubTopBar
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun TravelScreen(container: AppContainer, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val repo = container.repository
    val fileStorage = container.fileStorageManager
    val scope = rememberCoroutineScope()
    val plans by repo.observeTravelPlans().collectAsStateWithLifecycle(initialValue = emptyList())
    var showAdd by remember { mutableStateOf(false) }
    var editingPlan by remember { mutableStateOf<TravelPlanEntity?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            FaylumiSubTopBar(title = stringResource(R.string.module_travel), onBack = onBack)
            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    FaylumiPageContainer {
                        FaylumiCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                            Text(stringResource(R.string.travel_disclaimer), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if (plans.isEmpty()) {
                    item {
                        FaylumiPageContainer {
                            FaylumiEmptyState(
                                stringResource(R.string.travel_empty_title),
                                stringResource(R.string.travel_empty_body)
                            )
                        }
                    }
                } else {
                    items(plans, key = { it.id }) { plan ->
                        val items by repo.observeTravelChecklist(plan.id).collectAsStateWithLifecycle(initialValue = emptyList())
                        var newItem by remember(plan.id) { mutableStateOf("") }
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(plan.title, style = MaterialTheme.typography.titleMedium)
                                        if (plan.destination.isNotBlank()) Text(plan.destination, style = MaterialTheme.typography.bodySmall)
                                        if (!plan.startDate.isNullOrBlank()) Text("${plan.startDate} → ${plan.endDate ?: ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { editingPlan = plan; showAdd = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                    }
                                    IconButton(onClick = { scope.launch { repo.deleteTravelPlan(plan.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                if (plan.itineraryNotes.isNotBlank()) Text(stringResource(R.string.travel_itinerary_prefix, plan.itineraryNotes), style = MaterialTheme.typography.bodySmall)
                                if (plan.reservationNotes.isNotBlank()) Text(stringResource(R.string.travel_reservations_prefix, plan.reservationNotes), style = MaterialTheme.typography.bodySmall)
                                if (!plan.attachmentPath.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    AttachmentPreviewBar(fileStorage = fileStorage, attachmentPath = plan.attachmentPath)
                                }
                                items.forEach { ci ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = ci.isChecked, onCheckedChange = { c -> scope.launch { repo.toggleTravelItem(ci.id, c) } })
                                        Text(ci.text, modifier = Modifier.weight(1f))
                                        IconButton(onClick = { scope.launch { repo.deleteTravelItem(ci.id) } }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete))
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = newItem, onValueChange = { newItem = it }, label = { Text(stringResource(R.string.travel_add_packing)) }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedButton(onClick = {
                                        if (newItem.isNotBlank()) {
                                            scope.launch {
                                                repo.saveTravelItem(TravelChecklistItemEntity(UUID.randomUUID().toString(), plan.id, newItem.trim()))
                                                newItem = ""
                                            }
                                        }
                                    }) { Text(stringResource(R.string.action_add)) }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(88.dp)) }
            }
        }
        FloatingActionButton(
            onClick = { editingPlan = null; showAdd = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.travel_new_trip)) }
    }

    if (showAdd) {
        var title by remember(editingPlan) { mutableStateOf(editingPlan?.title ?: "") }
        var dest by remember(editingPlan) { mutableStateOf(editingPlan?.destination ?: "") }
        var startDate by remember(editingPlan) { mutableStateOf(editingPlan?.startDate ?: "") }
        var endDate by remember(editingPlan) { mutableStateOf(editingPlan?.endDate ?: "") }
        var itinerary by remember(editingPlan) { mutableStateOf(editingPlan?.itineraryNotes ?: "") }
        var reservations by remember(editingPlan) { mutableStateOf(editingPlan?.reservationNotes ?: "") }
        var attachmentPath by remember(editingPlan) { mutableStateOf(editingPlan?.attachmentPath) }
        AlertDialog(
            onDismissRequest = { showAdd = false; editingPlan = null },
            title = { Text(stringResource(if (editingPlan == null) R.string.travel_dlg_new else R.string.travel_dlg_edit)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(stringResource(R.string.travel_trip_title_req)) }, singleLine = true)
                    OutlinedTextField(value = dest, onValueChange = { dest = it }, label = { Text(stringResource(R.string.travel_destination)) }, singleLine = true)
                    OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text(stringResource(R.string.travel_start_date)) }, singleLine = true)
                    OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text(stringResource(R.string.travel_end_date)) }, singleLine = true)
                    OutlinedTextField(value = itinerary, onValueChange = { itinerary = it }, label = { Text(stringResource(R.string.travel_itinerary_notes)) })
                    OutlinedTextField(value = reservations, onValueChange = { reservations = it }, label = { Text(stringResource(R.string.travel_reservation_notes)) })
                    AttachmentPickerRow(fileStorage = fileStorage, attachmentPath = attachmentPath, onChanged = { attachmentPath = it }, label = stringResource(R.string.attach_ticket))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) {
                        scope.launch {
                            repo.saveTravelPlan(
                                editingPlan?.copy(
                                    title = title.trim(),
                                    destination = dest.trim(),
                                    startDate = startDate.trim().ifEmpty { null },
                                    endDate = endDate.trim().ifEmpty { null },
                                    itineraryNotes = itinerary.trim(),
                                    reservationNotes = reservations.trim(),
                                    attachmentPath = attachmentPath
                                ) ?: TravelPlanEntity(UUID.randomUUID().toString(), title.trim(), dest.trim(), startDate.trim().ifEmpty { null }, endDate.trim().ifEmpty { null }, itinerary.trim(), reservations.trim(), "", attachmentPath, System.currentTimeMillis())
                            )
                        }
                        showAdd = false
                        editingPlan = null
                    }
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false; editingPlan = null }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}
