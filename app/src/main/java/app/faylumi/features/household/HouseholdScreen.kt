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
import androidx.compose.material.icons.rounded.Edit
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
    var editingItem by remember { mutableStateOf<HouseholdItemEntity?>(null) }
    var editingWarranty by remember { mutableStateOf<WarrantyEntity?>(null) }
    var editingMaintenance by remember { mutableStateOf<MaintenanceEntity?>(null) }
    var editingShoppingList by remember { mutableStateOf<ShoppingListEntity?>(null) }
    var editingShoppingItem by remember { mutableStateOf<ShoppingListItemEntity?>(null) }

    val clearEditing = {
        editingItem = null
        editingWarranty = null
        editingMaintenance = null
        editingShoppingList = null
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            FaylumiSubTopBar(title = stringResource(R.string.module_household), onBack = onBack)
            ScrollableTabRow(selectedTabIndex = tab, edgePadding = 16.dp) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(stringResource(R.string.household_tab_items)) })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(stringResource(R.string.household_tab_warranties)) })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text(stringResource(R.string.household_tab_maintenance)) })
                Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text(stringResource(R.string.household_tab_shopping)) })
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { Spacer(modifier = Modifier.height(6.dp)) }
                when (tab) {
                    0 -> if (items.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState(stringResource(R.string.household_empty_items_title), stringResource(R.string.household_empty_items_body)) }
                    } else items(items, key = { it.id }) { item ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("${item.name} (×${item.quantity})", style = MaterialTheme.typography.titleMedium)
                                        val locText = if (item.location.isBlank()) stringResource(R.string.label_not_set) else app.faylumi.core.common.LocalizedLabels.location(item.location)
                                        val catText = app.faylumi.core.common.LocalizedLabels.category(item.category)
                                        Text(stringResource(R.string.household_location_prefix, locText, catText), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (item.notes.isNotBlank()) Text(item.notes, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { clearEditing(); editingItem = item; showAddDialog = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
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
                        FaylumiPageContainer { FaylumiEmptyState(stringResource(R.string.household_empty_warranties_title), stringResource(R.string.household_empty_warranties_body)) }
                    } else items(warranties, key = { it.id }) { w ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(w.productName, style = MaterialTheme.typography.titleMedium)
                                        val storeText = w.store.ifBlank { stringResource(R.string.label_store_na) }
                                        Text(stringResource(R.string.household_ends_prefix, w.warrantyEndDate, storeText), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (w.notes.isNotBlank()) Text(w.notes, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { clearEditing(); editingWarranty = w; showAddDialog = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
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
                        FaylumiPageContainer { FaylumiEmptyState(stringResource(R.string.household_empty_maintenance_title), stringResource(R.string.household_empty_maintenance_body)) }
                    } else items(maintenance, key = { it.id }) { m ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(m.title, style = MaterialTheme.typography.titleMedium)
                                        val recText = app.faylumi.core.common.LocalizedLabels.repeatRule(m.recurrenceRule)
                                        Text(stringResource(R.string.household_completed_count, recText, m.completionCount), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (m.notes.isNotBlank()) Text(m.notes, style = MaterialTheme.typography.bodySmall)
                                    }
                                    OutlinedButton(onClick = {
                                        scope.launch {
                                            repo.saveMaintenance(m.copy(lastCompletedAt = System.currentTimeMillis(), completionCount = m.completionCount + 1))
                                        }
                                    }) { Text(stringResource(R.string.action_done)) }
                                    IconButton(onClick = { clearEditing(); editingMaintenance = m; showAddDialog = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                    }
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
                        FaylumiPageContainer { FaylumiEmptyState(stringResource(R.string.household_empty_shopping_title), stringResource(R.string.household_empty_shopping_body)) }
                    } else items(shoppingLists, key = { it.id }) { list ->
                        val listItems by repo.observeShoppingItems(list.id).collectAsStateWithLifecycle(initialValue = emptyList())
                        var newItemText by remember(list.id) { mutableStateOf("") }
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(list.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { clearEditing(); editingShoppingList = list; showAddDialog = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                    }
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
                                        IconButton(onClick = { editingShoppingItem = si }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                        }
                                        IconButton(onClick = { scope.launch { repo.deleteShoppingItem(si.id) } }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete))
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = newItemText,
                                        onValueChange = { newItemText = it },
                                        label = { Text(stringResource(R.string.household_add_item_input)) },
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
            onClick = { clearEditing(); showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add)) }
    }

    if (showAddDialog) {
        val isEditing = (tab == 0 && editingItem != null) ||
            (tab == 1 && editingWarranty != null) ||
            (tab == 2 && editingMaintenance != null) ||
            (tab == 3 && editingShoppingList != null)
        val dialogKey = listOf(tab, editingItem?.id, editingWarranty?.id, editingMaintenance?.id, editingShoppingList?.id)

        var f1 by remember(dialogKey) {
            mutableStateOf(
                when (tab) {
                    0 -> editingItem?.name ?: ""
                    1 -> editingWarranty?.productName ?: ""
                    2 -> editingMaintenance?.title ?: ""
                    else -> editingShoppingList?.title ?: ""
                }
            )
        }
        var f2 by remember(dialogKey) {
            mutableStateOf(
                when (tab) {
                    0 -> editingItem?.location ?: ""
                    1 -> editingWarranty?.store ?: ""
                    2 -> editingMaintenance?.recurrenceRule ?: ""
                    else -> ""
                }
            )
        }
        var f3 by remember(dialogKey) {
            mutableStateOf(
                when (tab) {
                    0 -> editingItem?.quantity?.toString() ?: "1"
                    1 -> editingWarranty?.warrantyEndDate ?: LocalDate.now().plusYears(1).toString()
                    else -> ""
                }
            )
        }
        var notes by remember(dialogKey) {
            mutableStateOf(
                when (tab) {
                    0 -> editingItem?.notes ?: ""
                    1 -> editingWarranty?.notes ?: ""
                    2 -> editingMaintenance?.notes ?: ""
                    else -> ""
                }
            )
        }
        var attachmentPath by remember(dialogKey) {
            mutableStateOf(
                when (tab) {
                    0 -> editingItem?.photoPath
                    1 -> editingWarranty?.receiptPath
                    2 -> editingMaintenance?.attachmentPath
                    else -> null
                }
            )
        }

        val addTitleRes = listOf(R.string.household_dlg_add_item, R.string.household_dlg_add_warranty, R.string.household_dlg_add_maintenance, R.string.household_dlg_add_list)
        val editTitleRes = listOf(R.string.household_dlg_edit_item, R.string.household_dlg_edit_warranty, R.string.household_dlg_edit_maintenance, R.string.household_dlg_edit_list)

        AlertDialog(
            onDismissRequest = { showAddDialog = false; clearEditing() },
            title = { Text(stringResource((if (isEditing) editTitleRes else addTitleRes)[tab])) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = f1, onValueChange = { f1 = it }, label = { Text(stringResource(R.string.label_name_title_required)) }, singleLine = true)
                    if (tab == 0) {
                        OutlinedTextField(value = f2, onValueChange = { f2 = it }, label = { Text(stringResource(R.string.household_where_kept)) }, singleLine = true)
                        QuickLocationChips(selectedLocation = f2, onSelect = { f2 = it })
                        OutlinedTextField(value = f3, onValueChange = { f3 = it }, label = { Text(stringResource(R.string.label_quantity)) }, singleLine = true)
                        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(stringResource(R.string.label_notes)) })
                        AttachmentPickerRow(fileStorage = fileStorage, attachmentPath = attachmentPath, onChanged = { attachmentPath = it }, label = stringResource(R.string.attach_item))
                    } else if (tab == 1) {
                        OutlinedTextField(value = f2, onValueChange = { f2 = it }, label = { Text(stringResource(R.string.household_store_seller)) }, singleLine = true)
                        OutlinedTextField(value = f3, onValueChange = { f3 = it }, label = { Text(stringResource(R.string.household_warranty_end)) }, singleLine = true)
                        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(stringResource(R.string.label_notes)) })
                        AttachmentPickerRow(fileStorage = fileStorage, attachmentPath = attachmentPath, onChanged = { attachmentPath = it }, label = stringResource(R.string.attach_warranty))
                    } else if (tab == 2) {
                        OutlinedTextField(value = f2, onValueChange = { f2 = it }, label = { Text(stringResource(R.string.household_repeat_hint)) }, singleLine = true)
                        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(stringResource(R.string.label_notes)) })
                        AttachmentPickerRow(fileStorage = fileStorage, attachmentPath = attachmentPath, onChanged = { attachmentPath = it }, label = stringResource(R.string.attach_maintenance))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (f1.isNotBlank()) {
                        val now = System.currentTimeMillis()
                        scope.launch {
                            when (tab) {
                                0 -> repo.saveHouseholdItem(
                                    editingItem?.copy(
                                        name = f1.trim(),
                                        quantity = f3.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                                        location = f2.trim(),
                                        notes = notes.trim(),
                                        photoPath = attachmentPath
                                    ) ?: HouseholdItemEntity(UUID.randomUUID().toString(), f1.trim(), "General", f3.toIntOrNull()?.coerceAtLeast(1) ?: 1, f2.trim(), null, notes.trim(), attachmentPath, now)
                                )
                                1 -> repo.saveWarranty(
                                    editingWarranty?.copy(
                                        productName = f1.trim(),
                                        warrantyEndDate = f3.trim().ifEmpty { LocalDate.now().plusYears(1).toString() },
                                        store = f2.trim(),
                                        receiptPath = attachmentPath,
                                        notes = notes.trim()
                                    ) ?: WarrantyEntity(UUID.randomUUID().toString(), f1.trim(), LocalDate.now().toString(), f3.trim().ifEmpty { LocalDate.now().plusYears(1).toString() }, f2.trim(), attachmentPath, notes.trim(), now)
                                )
                                2 -> repo.saveMaintenance(
                                    editingMaintenance?.copy(
                                        title = f1.trim(),
                                        recurrenceRule = f2.trim().ifEmpty { "MONTHLY" },
                                        notes = notes.trim(),
                                        attachmentPath = attachmentPath
                                    ) ?: MaintenanceEntity(UUID.randomUUID().toString(), f1.trim(), f2.trim().ifEmpty { "MONTHLY" }, null, null, 0, notes.trim(), attachmentPath, now)
                                )
                                3 -> repo.saveShoppingList(
                                    editingShoppingList?.copy(title = f1.trim())
                                        ?: ShoppingListEntity(UUID.randomUUID().toString(), f1.trim(), false, now)
                                )
                            }
                        }
                        showAddDialog = false
                        clearEditing()
                    }
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false; clearEditing() }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    editingShoppingItem?.let { si ->
        var itemName by remember(si.id) { mutableStateOf(si.name) }
        var itemQty by remember(si.id) { mutableStateOf(si.quantity) }
        AlertDialog(
            onDismissRequest = { editingShoppingItem = null },
            title = { Text(stringResource(R.string.household_dlg_edit_shop_item)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = itemName, onValueChange = { itemName = it }, label = { Text(stringResource(R.string.household_item_name_req)) }, singleLine = true)
                    OutlinedTextField(value = itemQty, onValueChange = { itemQty = it }, label = { Text(stringResource(R.string.label_quantity)) }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (itemName.isNotBlank()) {
                        scope.launch {
                            repo.saveShoppingItem(si.copy(name = itemName.trim(), quantity = itemQty.trim().ifEmpty { "1" }))
                        }
                        editingShoppingItem = null
                    }
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { editingShoppingItem = null }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}
