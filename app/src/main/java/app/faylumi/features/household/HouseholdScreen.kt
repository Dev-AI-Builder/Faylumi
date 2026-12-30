package app.faylumi.features.household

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.faylumi.R
import app.faylumi.core.di.AppContainer
import app.faylumi.data.database.entities.HouseholdItemEntity
import app.faylumi.data.database.entities.MaintenanceEntity
import app.faylumi.data.database.entities.ShoppingListEntity
import app.faylumi.data.database.entities.ShoppingListItemEntity
import app.faylumi.data.database.entities.WarrantyEntity
import app.faylumi.design.components.AttachmentPickerRow
import app.faylumi.design.components.AttachmentPreviewBar
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiEmptyState
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.FaylumiSubTopBar
import app.faylumi.design.components.QuickLocationChips
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

@Composable
fun HouseholdScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val repo = container.repository
    val fileStorage = container.fileStorageManager
    val scope = rememberCoroutineScope()
    val items by repo.observeHouseholdItems().collectAsStateWithLifecycle(initialValue = emptyList())
    val warranties by repo.observeWarranties().collectAsStateWithLifecycle(initialValue = emptyList())
    val maintenance by repo.observeMaintenance().collectAsStateWithLifecycle(initialValue = emptyList())
    val shoppingLists by repo.observeShoppingLists().collectAsStateWithLifecycle(initialValue = emptyList())

    var tab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            FaylumiSubTopBar(title = stringResource(R.string.module_household), onBack = onBack)
            ScrollableTabRow(selectedTabIndex = tab, edgePadding = 16.dp) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Items & Location") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Warranties") })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Maintenance") })
                Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("Shopping") })
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { Spacer(modifier = Modifier.height(6.dp)) }
                when (tab) {
                    0 -> if (items.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState("No household items", "Save item name, where it is kept, and a photo or bill.") }
                    } else items(items, key = { it.id }) { item ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("${item.name} (×${item.quantity})", style = MaterialTheme.typography.titleMedium)
                                        Text("Location: ${item.location.ifBlank { "Not set" }} • ${item.category}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (item.notes.isNotBlank()) Text(item.notes, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { scope.launch { repo.deleteHouseholdItem(item.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                if (!item.photoPath.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    AttachmentPreviewBar(fileStorage = fileStorage, attachmentPath = item.photoPath)
                                }
                            }
                        }
                    }

                    1 -> if (warranties.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState("No warranties recorded", "Attach receipt photos or warranty PDFs offline.") }
                    } else items(warranties, key = { it.id }) { w ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(w.productName, style = MaterialTheme.typography.titleMedium)
                                        Text("Ends: ${w.warrantyEndDate} • ${w.store.ifBlank { "Store N/A" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (w.notes.isNotBlank()) Text(w.notes, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { scope.launch { repo.deleteWarranty(w.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                if (!w.receiptPath.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    AttachmentPreviewBar(fileStorage = fileStorage, attachmentPath = w.receiptPath)
                                }
                            }
                        }
                    }

                    2 -> if (maintenance.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState("No maintenance tasks", "Track recurring home upkeep and attach service bills.") }
                    } else items(maintenance, key = { it.id }) { m ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(m.title, style = MaterialTheme.typography.titleMedium)
                                        Text("${m.recurrenceRule} • Completed ${m.completionCount}×", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (m.notes.isNotBlank()) Text(m.notes, style = MaterialTheme.typography.bodySmall)
                                    }
                                    OutlinedButton(onClick = {
                                        scope.launch {
                                            repo.saveMaintenance(m.copy(lastCompletedAt = System.currentTimeMillis(), completionCount = m.completionCount + 1))
                                        }
                                    }) { Text("Done") }
                                    IconButton(onClick = { scope.launch { repo.deleteMaintenance(m.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                if (!m.attachmentPath.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    AttachmentPreviewBar(fileStorage = fileStorage, attachmentPath = m.attachmentPath)
                                }
                            }
                        }
                    }

                    3 -> if (shoppingLists.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState("No shopping lists", "Create reusable grocery and household lists.") }
                    } else items(shoppingLists, key = { it.id }) { list ->
                        val listItems by repo.observeShoppingItems(list.id).collectAsStateWithLifecycle(initialValue = emptyList())
                        var newItemText by remember(list.id) { mutableStateOf("") }
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(list.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { scope.launch { repo.deleteShoppingList(list.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                listItems.forEach { si ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = si.isPurchased,
                                            onCheckedChange = { c -> scope.launch { repo.toggleShoppingItem(si.id, c) } }
                                        )
                                        Text("${si.name} (${si.quantity})", modifier = Modifier.weight(1f))
                                        IconButton(onClick = { scope.launch { repo.deleteShoppingItem(si.id) } }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete))
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = newItemText,
                                        onValueChange = { newItemText = it },
                                        label = { Text("Add item") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(onClick = {
                                        if (newItemText.isNotBlank()) {
                                            scope.launch {
                                                repo.saveShoppingItem(ShoppingListItemEntity(UUID.randomUUID().toString(), list.id, newItemText.trim()))
                                                newItemText = ""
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
            onClick = { showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add)) }
    }

    if (showAddDialog) {
        var f1 by remember { mutableStateOf("") }
        var f2 by remember { mutableStateOf("") }
        var f3 by remember { mutableStateOf(if (tab == 1) LocalDate.now().plusYears(1).toString() else "1") }
        var attachmentPath by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(listOf("Add item & location", "Add warranty & receipt", "Add maintenance task", "New shopping list")[tab]) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = f1, onValueChange = { f1 = it }, label = { Text("Name / Title *") }, singleLine = true)
                    if (tab == 0) {
                        OutlinedTextField(value = f2, onValueChange = { f2 = it }, label = { Text("Where is it kept?") }, singleLine = true)
                        QuickLocationChips(selectedLocation = f2, onSelect = { f2 = it })
                        OutlinedTextField(value = f3, onValueChange = { f3 = it }, label = { Text("Quantity") }, singleLine = true)
                        AttachmentPickerRow(fileStorage = fileStorage, attachmentPath = attachmentPath, onChanged = { attachmentPath = it }, label = "Attach item photo / bill")
                    } else if (tab == 1) {
                        OutlinedTextField(value = f2, onValueChange = { f2 = it }, label = { Text("Store / seller") }, singleLine = true)
                        OutlinedTextField(value = f3, onValueChange = { f3 = it }, label = { Text("Warranty end date (yyyy-MM-dd)") }, singleLine = true)
                        AttachmentPickerRow(fileStorage = fileStorage, attachmentPath = attachmentPath, onChanged = { attachmentPath = it }, label = "Attach receipt / warranty PDF")
                    } else if (tab == 2) {
                        OutlinedTextField(value = f2, onValueChange = { f2 = it }, label = { Text("Repeat (WEEKLY/MONTHLY/QUARTERLY)") }, singleLine = true)
                        AttachmentPickerRow(fileStorage = fileStorage, attachmentPath = attachmentPath, onChanged = { attachmentPath = it }, label = "Attach service bill / manual")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (f1.isNotBlank()) {
                        val now = System.currentTimeMillis()
                        scope.launch {
                            when (tab) {
                                0 -> repo.saveHouseholdItem(HouseholdItemEntity(UUID.randomUUID().toString(), f1.trim(), "General", f3.toIntOrNull()?.coerceAtLeast(1) ?: 1, f2.trim(), null, "", attachmentPath, now))
                                1 -> repo.saveWarranty(WarrantyEntity(UUID.randomUUID().toString(), f1.trim(), LocalDate.now().toString(), f3.trim().ifEmpty { LocalDate.now().plusYears(1).toString() }, f2.trim(), attachmentPath, "", now))
                                2 -> repo.saveMaintenance(MaintenanceEntity(UUID.randomUUID().toString(), f1.trim(), f2.trim().ifEmpty { "MONTHLY" }, null, null, 0, "", attachmentPath, now))
                                3 -> repo.saveShoppingList(ShoppingListEntity(UUID.randomUUID().toString(), f1.trim(), false, now))
                            }
                        }
                        showAddDialog = false
                    }
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}
