package app.faylumi.features.library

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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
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
import app.faylumi.data.database.entities.NoteEntity
import app.faylumi.design.components.ConfirmDeleteDialog
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiEmptyState
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.domain.usecase.FaylumiLogic
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun LibraryScreen(
    container: AppContainer,
    onOpenCard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val repo = container.repository
    val scope = rememberCoroutineScope()
    val notes by repo.observeActiveNotes().collectAsStateWithLifecycle(initialValue = emptyList())
    val cards by repo.observeActiveCards().collectAsStateWithLifecycle(initialValue = emptyList())

    var query by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("ALL") }
    var showNoteDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var noteToDelete by remember { mutableStateOf<NoteEntity?>(null) }

    val matchingNotes = remember(notes, query, filterType) {
        notes.filter { note ->
            val typeOk = filterType == "ALL" || filterType == "FAV" && note.isFavorite || note.noteType == filterType
            typeOk && FaylumiLogic.matchesKeywordQuery(query, note.title, note.body, note.tagsCsv)
        }
    }
    val matchingCards = remember(cards, query, filterType) {
        if (filterType !in setOf("ALL", "FAV", "CARDS")) emptyList()
        else cards.filter { c ->
            (filterType != "FAV" || c.isFavorite) &&
                FaylumiLogic.matchesKeywordQuery(query, c.title, c.description, c.notes)
        }
    }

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
                            text = stringResource(R.string.nav_library),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text(stringResource(R.string.library_search_hint)) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("ALL", "FAV", "NOTE", "IDEA", "BOOKMARK", "DOC_REF", "CARDS").forEach { t ->
                                FilterChip(
                                    selected = filterType == t,
                                    onClick = { filterType = t },
                                    label = { Text(app.faylumi.core.common.LocalizedLabels.noteType(t)) }
                                )
                            }
                        }
                    }
                }
            }

            if (matchingNotes.isEmpty() && matchingCards.isEmpty()) {
                item {
                    FaylumiPageContainer {
                        FaylumiEmptyState(
                            title = stringResource(R.string.library_empty_title),
                            body = stringResource(R.string.library_empty_body),
                            icon = Icons.Rounded.Search
                        )
                    }
                }
            }

            if (matchingCards.isNotEmpty()) {
                item {
                    FaylumiPageContainer {
                        Text(stringResource(R.string.nav_life_cards), style = MaterialTheme.typography.titleMedium)
                    }
                }
                items(matchingCards, key = { "card_${it.id}" }) { card ->
                    FaylumiPageContainer {
                        FaylumiCard(onClick = { onOpenCard(card.id) }) {
                            Text(card.title, style = MaterialTheme.typography.titleMedium)
                            if (card.description.isNotBlank()) {
                                Text(card.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            if (matchingNotes.isNotEmpty()) {
                item {
                    FaylumiPageContainer {
                        Text(stringResource(R.string.library_saved_notes), style = MaterialTheme.typography.titleMedium)
                    }
                }
                items(matchingNotes, key = { "note_${it.id}" }) { note ->
                    FaylumiPageContainer {
                        FaylumiCard(onClick = { editingNote = note; showNoteDialog = true }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(note.title, style = MaterialTheme.typography.titleMedium)
                                    Text(app.faylumi.core.common.LocalizedLabels.noteType(note.noteType), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                Row {
                                    IconButton(onClick = { scope.launch { repo.saveNote(note.copy(isFavorite = !note.isFavorite)) } }) {
                                        Icon(
                                            if (note.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = stringResource(R.string.action_favorite)
                                        )
                                    }
                                    IconButton(onClick = { editingNote = note; showNoteDialog = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                    }
                                    IconButton(onClick = { noteToDelete = note }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            if (note.body.isNotBlank()) {
                                Text(note.body, style = MaterialTheme.typography.bodyMedium, maxLines = 3)
                            }
                            if (note.tagsCsv.isNotBlank()) {
                                Text(stringResource(R.string.label_tags_prefix, note.tagsCsv), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (!note.uriOrRef.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                app.faylumi.design.components.AttachmentPreviewBar(
                                    fileStorage = container.fileStorageManager,
                                    attachmentPath = note.uriOrRef
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(92.dp)) }
        }

        FloatingActionButton(
            onClick = { editingNote = null; showNoteDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.library_add_note))
        }
    }

    if (showNoteDialog) {
        NoteEditorDialog(
            initial = editingNote,
            fileStorage = container.fileStorageManager,
            onSave = { saved ->
                scope.launch { repo.saveNote(saved) }
                showNoteDialog = false
            },
            onDismiss = { showNoteDialog = false }
        )
    }

    noteToDelete?.let { target ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.confirm_delete_title),
            message = stringResource(R.string.confirm_delete_body, target.title),
            onConfirm = {
                scope.launch { repo.deleteNote(target.id) }
                noteToDelete = null
            },
            onDismiss = { noteToDelete = null }
        )
    }
}

@Composable
private fun NoteEditorDialog(
    initial: NoteEntity?,
    fileStorage: app.faylumi.core.files.FileStorageManager,
    onSave: (NoteEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val errTitleReq = stringResource(R.string.err_title_required)
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var body by remember { mutableStateOf(initial?.body.orEmpty()) }
    var type by remember { mutableStateOf(initial?.noteType ?: "NOTE") }
    var tags by remember { mutableStateOf(initial?.tagsCsv.orEmpty()) }
    var attachmentPath by remember { mutableStateOf(initial?.uriOrRef) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.library_new_note else R.string.library_edit_note)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("NOTE", "IDEA", "BOOKMARK", "DOC_REF").forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(app.faylumi.core.common.LocalizedLabels.noteType(t)) })
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it; error = null }, label = { Text(stringResource(R.string.label_title_required)) }, singleLine = true)
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text(stringResource(R.string.library_content)) }, minLines = 3)
                OutlinedTextField(value = tags, onValueChange = { tags = it }, label = { Text(stringResource(R.string.label_tags_comma)) }, singleLine = true)
                app.faylumi.design.components.AttachmentPickerRow(
                    fileStorage = fileStorage,
                    attachmentPath = attachmentPath,
                    onChanged = { attachmentPath = it },
                    label = stringResource(R.string.attach_note)
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank()) {
                    error = errTitleReq
                } else {
                    val now = System.currentTimeMillis()
                    onSave(
                        NoteEntity(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            title = title.trim(),
                            body = body.trim(),
                            noteType = type,
                            uriOrRef = attachmentPath,
                            tagsCsv = tags.trim(),
                            isFavorite = initial?.isFavorite ?: false,
                            isArchived = initial?.isArchived ?: false,
                            createdAt = initial?.createdAt ?: now,
                            updatedAt = now
                        )
                    )
                }
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}
