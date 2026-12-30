package app.faylumi.features.templates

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import app.faylumi.data.database.entities.TemplateBlockEntity
import app.faylumi.data.database.entities.TemplateEntity
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.FaylumiSubTopBar
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun TemplatesScreen(
    container: AppContainer,
    onOpenCard: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val repo = container.repository
    val scope = rememberCoroutineScope()
    val templates by repo.observeTemplates().collectAsStateWithLifecycle(initialValue = emptyList())
    var showCreate by remember { mutableStateOf(false) }
    var editingTemplate by remember { mutableStateOf<TemplateEntity?>(null) }
    var editingBlocks by remember { mutableStateOf<List<TemplateBlockEntity>>(emptyList()) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            FaylumiSubTopBar(title = stringResource(R.string.module_templates), onBack = onBack)
            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item { Spacer(modifier = Modifier.height(6.dp)) }
                items(templates, key = { it.id }) { tpl ->
                    val blocks by repo.observeTemplateBlocks(tpl.id).collectAsStateWithLifecycle(initialValue = emptyList())
                    FaylumiPageContainer {
                        FaylumiCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(app.faylumi.core.common.LocalizedLabels.templateTitle(tpl.id, tpl.title), style = MaterialTheme.typography.titleMedium)
                                    val catText = app.faylumi.core.common.LocalizedLabels.category(tpl.categoryName)
                                    val kindText = stringResource(if (tpl.isBuiltIn) R.string.templates_built_in else R.string.templates_custom)
                                    Text("$catText • $kindText", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    if (tpl.description.isNotBlank()) Text(app.faylumi.core.common.LocalizedLabels.templateDesc(tpl.id, tpl.description), style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { editingTemplate = tpl; editingBlocks = blocks; showCreate = true }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                }
                                if (!tpl.isBuiltIn) {
                                    IconButton(onClick = { scope.launch { repo.deleteTemplate(tpl.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = {
                                scope.launch {
                                    val newCardId = repo.createCardFromTemplate(tpl.id)
                                    if (newCardId != null) onOpenCard(newCardId)
                                }
                            }) { Text(stringResource(R.string.templates_create_card)) }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(88.dp)) }
            }
        }
        FloatingActionButton(
            onClick = { editingTemplate = null; editingBlocks = emptyList(); showCreate = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.templates_new)) }
    }

    if (showCreate) {
        var title by remember(editingTemplate) { mutableStateOf(editingTemplate?.title ?: "") }
        var desc by remember(editingTemplate) { mutableStateOf(editingTemplate?.description ?: "") }
        var lines by remember(editingTemplate, editingBlocks) {
            mutableStateOf(editingBlocks.sortedBy { it.sortOrder }.joinToString("\n") { it.label })
        }
        AlertDialog(
            onDismissRequest = { showCreate = false; editingTemplate = null; editingBlocks = emptyList() },
            title = {
                Text(
                    stringResource(
                        when {
                            editingTemplate == null -> R.string.templates_dlg_create
                            editingTemplate?.isBuiltIn == true -> R.string.templates_dlg_edit_copy
                            else -> R.string.templates_dlg_edit
                        }
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(stringResource(R.string.templates_title_req)) }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(stringResource(R.string.label_description)) })
                    OutlinedTextField(value = lines, onValueChange = { lines = it }, label = { Text(stringResource(R.string.templates_blocks_lines)) }, minLines = 3)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) {
                        val existing = editingTemplate
                        val tid = if (existing != null && !existing.isBuiltIn) existing.id else UUID.randomUUID().toString()
                        val blocks = lines.lines().map { it.trim() }.filter { it.isNotEmpty() }.mapIndexed { i, text ->
                            TemplateBlockEntity(UUID.randomUUID().toString(), tid, "CHECKLIST", text, "", i)
                        }
                        scope.launch {
                            repo.saveTemplate(
                                if (existing != null && !existing.isBuiltIn) {
                                    existing.copy(title = title.trim(), description = desc.trim())
                                } else {
                                    TemplateEntity(tid, title.trim(), desc.trim(), existing?.categoryName ?: "Personal", existing?.coverColorHex ?: "#55B9A7", false, System.currentTimeMillis())
                                },
                                blocks
                            )
                        }
                        showCreate = false
                        editingTemplate = null
                        editingBlocks = emptyList()
                    }
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showCreate = false; editingTemplate = null; editingBlocks = emptyList() }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}
