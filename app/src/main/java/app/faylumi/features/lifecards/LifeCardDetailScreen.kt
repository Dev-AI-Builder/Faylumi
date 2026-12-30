package app.faylumi.features.lifecards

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.faylumi.R
import app.faylumi.core.di.AppContainer
import app.faylumi.design.components.ConfirmDeleteDialog
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiEmptyState
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.FaylumiSubTopBar
import app.faylumi.design.components.parseHexColor
import app.faylumi.design.theme.FaylumiTextDark
import app.faylumi.domain.usecase.FaylumiLogic
import app.faylumi.domain.usecase.SharedCardPayload
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LifeCardDetailScreen(
    cardId: String,
    container: AppContainer,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onOpenCard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val repo = container.repository
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val card by repo.observeCard(cardId).collectAsStateWithLifecycle(initialValue = null)
    val sections by repo.observeSections(cardId).collectAsStateWithLifecycle(initialValue = emptyList())
    val checklist by repo.observeChecklist(cardId).collectAsStateWithLifecycle(initialValue = emptyList())
    val categories by repo.observeCategories().collectAsStateWithLifecycle(initialValue = emptyList())

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var sharePreviewJson by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        FaylumiSubTopBar(
            title = card?.title ?: stringResource(R.string.nav_life_cards),
            onBack = onBack,
            actions = {
                card?.let { current ->
                    IconButton(onClick = { scope.launch { repo.toggleCardFavorite(current) } }) {
                        Icon(
                            imageVector = if (current.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = stringResource(R.string.action_favorite)
                        )
                    }
                    IconButton(onClick = { onEdit(current.id) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                    }
                    IconButton(onClick = {
                        sharePreviewJson = container.backupManager.encodeSharedCard(
                            SharedCardPayload(
                                card = current.copy(imagePath = null),
                                sections = sections,
                                checklist = checklist
                            )
                        )
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.action_share))
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        )

        val currentCard = card
        if (currentCard == null) {
            FaylumiPageContainer {
                FaylumiEmptyState(
                    title = stringResource(R.string.lifecards_not_found_title),
                    body = stringResource(R.string.lifecards_not_found_body)
                )
            }
            return@Column
        }

        val catName = categories.firstOrNull { it.id == currentCard.categoryId }?.name
        val doneCount = checklist.count { it.isChecked }
        val textColor = if (currentCard.coverColorHex.equals("#2D7A6D", true)) Color.White else FaylumiTextDark

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            FaylumiPageContainer {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    FaylumiCard(containerColor = parseHexColor(currentCard.coverColorHex)) {
                        Text(currentCard.title, style = MaterialTheme.typography.headlineMedium, color = textColor)
                        if (!catName.isNullOrBlank()) {
                            Text(app.faylumi.core.common.LocalizedLabels.category(catName), style = MaterialTheme.typography.labelMedium, color = textColor.copy(alpha = 0.85f))
                        }
                        if (currentCard.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(currentCard.description, style = MaterialTheme.typography.bodyLarge, color = textColor)
                        }
                        currentCard.eventDate?.takeIf { it.isNotBlank() }?.let {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(stringResource(R.string.label_date_prefix, it), style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.85f))
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = { scope.launch { repo.toggleCardPinned(currentCard) } },
                            label = { Text(stringResource(if (currentCard.isPinned) R.string.action_unpin else R.string.action_pin)) }
                        )
                        AssistChip(
                            onClick = {
                                scope.launch {
                                    val copyId = repo.duplicateLifeCard(currentCard.id)
                                    if (copyId != null) onOpenCard(copyId)
                                }
                            },
                            label = { Text(stringResource(R.string.action_duplicate)) }
                        )
                        AssistChip(
                            onClick = {
                                scope.launch {
                                    repo.setCardArchived(currentCard, !currentCard.isArchived)
                                }
                            },
                            label = {
                                Text(
                                    if (currentCard.isArchived) stringResource(R.string.action_unarchive)
                                    else stringResource(R.string.action_archive)
                                )
                            }
                        )
                    }

                    if (!currentCard.imagePath.isNullOrBlank()) {
                        app.faylumi.design.components.AttachmentPreviewBar(
                            fileStorage = container.fileStorageManager,
                            attachmentPath = currentCard.imagePath
                        )
                    }

                    if (checklist.isNotEmpty()) {
                        FaylumiCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(stringResource(R.string.label_checklist), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "$doneCount / ${checklist.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { FaylumiLogic.progressFraction(doneCount, checklist.size) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            checklist.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = item.isChecked,
                                        onCheckedChange = { checked ->
                                            scope.launch { repo.toggleChecklistItem(item.id, checked) }
                                        }
                                    )
                                    Text(item.text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    if (sections.isNotEmpty()) {
                        FaylumiCard {
                            var stepIndex = 0
                            sections.forEach { sec ->
                                when (sec.sectionType) {
                                    "DIVIDER" -> HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                    "HEADING" -> Text(sec.heading, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
                                    "NUMBERED" -> {
                                        stepIndex++
                                        Text("$stepIndex. ${sec.heading.ifBlank { sec.bodyText }}", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 4.dp))
                                    }
                                    else -> {
                                        if (sec.heading.isNotBlank()) {
                                            Text(sec.heading, style = MaterialTheme.typography.titleMedium)
                                        }
                                        if (sec.bodyText.isNotBlank()) {
                                            Text(sec.bodyText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }
                            }
                        }
                    }

                    if (currentCard.notes.isNotBlank()) {
                        FaylumiCard {
                            Text(stringResource(R.string.label_notes), style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(currentCard.notes, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && card != null) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.confirm_delete_title),
            message = stringResource(R.string.confirm_delete_body, card!!.title),
            onConfirm = {
                val id = card!!.id
                showDeleteConfirm = false
                scope.launch {
                    repo.deleteCard(id)
                    onBack()
                }
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    sharePreviewJson?.let { jsonPreview ->
        AlertDialog(
            onDismissRequest = { sharePreviewJson = null },
            title = { Text(stringResource(R.string.lifecards_share_preview_title)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        stringResource(R.string.lifecards_share_preview_body),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(jsonPreview.take(1500), style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    clipboard.setText(AnnotatedString(jsonPreview))
                    sharePreviewJson = null
                }) {
                    Text(stringResource(R.string.action_copy_json))
                }
            },
            dismissButton = {
                TextButton(onClick = { sharePreviewJson = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
