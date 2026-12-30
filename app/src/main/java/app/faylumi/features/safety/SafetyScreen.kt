package app.faylumi.features.safety

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import app.faylumi.data.database.entities.SafetyContactEntity
import app.faylumi.data.database.entities.SafetyInfoEntity
import app.faylumi.design.components.AttachmentPickerRow
import app.faylumi.design.components.AttachmentPreviewBar
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiEmptyState
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.FaylumiSubTopBar
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun SafetyScreen(container: AppContainer, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val repo = container.repository
    val fileStorage = container.fileStorageManager
    val scope = rememberCoroutineScope()
    val contacts by repo.observeSafetyContacts().collectAsStateWithLifecycle(initialValue = emptyList())
    val info by repo.observeSafetyInfo().collectAsStateWithLifecycle(initialValue = emptyList())
    var tab by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<SafetyContactEntity?>(null) }
    var editingInfo by remember { mutableStateOf<SafetyInfoEntity?>(null) }

    val clearEditing = {
        editingContact = null
        editingInfo = null
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            FaylumiSubTopBar(title = stringResource(R.string.module_safety), onBack = onBack)
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(stringResource(R.string.safety_tab_contacts)) })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(stringResource(R.string.safety_tab_docs)) })
            }
            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    FaylumiPageContainer {
                        Column(Modifier.padding(top = 8.dp)) {
                            FaylumiCard(containerColor = MaterialTheme.colorScheme.errorContainer) {
                                Text(stringResource(R.string.safety_disclaimer), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                if (tab == 0) {
                    if (contacts.isEmpty()) item {
                        FaylumiPageContainer {
                            FaylumiEmptyState(
                                stringResource(R.string.safety_empty_contacts_title),
                                stringResource(R.string.safety_empty_contacts_body)
                            )
                        }
                    } else items(contacts, key = { it.id }) { c ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(c.name, style = MaterialTheme.typography.titleMedium)
                                        Text("${c.phone} • ${c.relationship}", style = MaterialTheme.typography.bodyMedium)
                                        if (c.notes.isNotBlank()) Text(c.notes, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { clearEditing(); editingContact = c; showAdd = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                    }
                                    IconButton(onClick = { scope.launch { repo.deleteSafetyContact(c.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (info.isEmpty()) item {
                        FaylumiPageContainer {
                            FaylumiEmptyState(
                                stringResource(R.string.safety_empty_docs_title),
                                stringResource(R.string.safety_empty_docs_body)
                            )
                        }
                    } else items(info, key = { it.id }) { itemInfo ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(itemInfo.title, style = MaterialTheme.typography.titleMedium)
                                        Text(itemInfo.body, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    IconButton(onClick = { clearEditing(); editingInfo = itemInfo; showAdd = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                    }
                                    IconButton(onClick = { scope.launch { repo.deleteSafetyInfo(itemInfo.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                if (!itemInfo.attachmentPath.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    AttachmentPreviewBar(fileStorage = fileStorage, attachmentPath = itemInfo.attachmentPath)
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(88.dp)) }
            }
        }
        FloatingActionButton(
            onClick = { clearEditing(); showAdd = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add)) }
    }

    if (showAdd) {
        val isEditing = (tab == 0 && editingContact != null) || (tab == 1 && editingInfo != null)
        val dialogKey = listOf(tab, editingContact?.id, editingInfo?.id)
        var f1 by remember(dialogKey) { mutableStateOf(if (tab == 0) editingContact?.name ?: "" else editingInfo?.title ?: "") }
        var f2 by remember(dialogKey) { mutableStateOf(if (tab == 0) editingContact?.phone ?: "" else editingInfo?.body ?: "") }
        var f3 by remember(dialogKey) { mutableStateOf(editingContact?.relationship ?: "") }
        var notes by remember(dialogKey) { mutableStateOf(editingContact?.notes ?: "") }
        var attachmentPath by remember(dialogKey) { mutableStateOf(editingInfo?.attachmentPath) }
        AlertDialog(
            onDismissRequest = { showAdd = false; clearEditing() },
            title = {
                Text(
                    stringResource(
                        if (tab == 0) {
                            if (isEditing) R.string.safety_dlg_edit_contact else R.string.safety_dlg_add_contact
                        } else {
                            if (isEditing) R.string.safety_dlg_edit_info else R.string.safety_dlg_add_info
                        }
                    )
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = f1, onValueChange = { f1 = it }, label = { Text(stringResource(if (tab == 0) R.string.safety_name_req else R.string.label_title_required)) }, singleLine = true)
                    OutlinedTextField(value = f2, onValueChange = { f2 = it }, label = { Text(stringResource(if (tab == 0) R.string.safety_phone_req else R.string.safety_instructions_req)) })
                    if (tab == 0) {
                        OutlinedTextField(value = f3, onValueChange = { f3 = it }, label = { Text(stringResource(R.string.safety_relationship)) }, singleLine = true)
                        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(stringResource(R.string.label_notes)) })
                    } else {
                        AttachmentPickerRow(fileStorage = fileStorage, attachmentPath = attachmentPath, onChanged = { attachmentPath = it }, label = stringResource(R.string.attach_safety))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (f1.isNotBlank() && f2.isNotBlank()) {
                        scope.launch {
                            if (tab == 0) repo.saveSafetyContact(
                                editingContact?.copy(name = f1.trim(), relationship = f3.trim(), phone = f2.trim(), notes = notes.trim())
                                    ?: SafetyContactEntity(UUID.randomUUID().toString(), f1.trim(), f3.trim(), f2.trim(), notes.trim(), true)
                            )
                            else repo.saveSafetyInfo(
                                editingInfo?.copy(title = f1.trim(), body = f2.trim(), attachmentPath = attachmentPath)
                                    ?: SafetyInfoEntity(UUID.randomUUID().toString(), f1.trim(), f2.trim(), "INFO", false, attachmentPath, System.currentTimeMillis())
                            )
                        }
                        showAdd = false
                        clearEditing()
                    }
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false; clearEditing() }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}
