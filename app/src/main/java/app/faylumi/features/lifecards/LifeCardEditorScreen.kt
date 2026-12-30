package app.faylumi.features.lifecards

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import app.faylumi.data.database.entities.ChecklistItemEntity
import app.faylumi.data.database.entities.LifeCardEntity
import app.faylumi.data.database.entities.LifeCardSectionEntity
import app.faylumi.design.components.ColorSwatchRow
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.FaylumiSubTopBar
import app.faylumi.design.theme.FaylumiDimens
import app.faylumi.domain.usecase.FaylumiLogic
import app.faylumi.domain.usecase.ValidationResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun LifeCardEditorScreen(
    cardId: String?,
    container: AppContainer,
    onSaved: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val repo = container.repository
    val scope = rememberCoroutineScope()
    val categories by repo.observeCategories().collectAsStateWithLifecycle(initialValue = emptyList())

    var loaded by remember { mutableStateOf(cardId == null) }
    var existingCreatedAt by remember { mutableStateOf(System.currentTimeMillis()) }
    var existingFavorite by remember { mutableStateOf(false) }
    var existingPinned by remember { mutableStateOf(false) }
    var existingArchived by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var eventDate by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var coverColorHex by remember { mutableStateOf("#55B9A7") }
    var imagePath by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val sections = remember { mutableStateListOf<LifeCardSectionEntity>() }
    val checklist = remember { mutableStateListOf<ChecklistItemEntity>() }
    val workingCardId = remember(cardId) { cardId ?: UUID.randomUUID().toString() }

    LaunchedEffect(cardId) {
        if (cardId != null) {
            val c = repo.observeCard(cardId).first()
            if (c != null) {
                title = c.title
                description = c.description
                notes = c.notes
                eventDate = c.eventDate.orEmpty()
                selectedCategoryId = c.categoryId
                coverColorHex = c.coverColorHex
                imagePath = c.imagePath
                existingCreatedAt = c.createdAt
                existingFavorite = c.isFavorite
                existingPinned = c.isPinned
                existingArchived = c.isArchived
                sections.clear()
                sections.addAll(repo.observeSections(cardId).first())
                checklist.clear()
                checklist.addAll(repo.observeChecklist(cardId).first())
            }
            loaded = true
        }
    }

    var newCheckText by remember { mutableStateOf("") }
    var newSectionType by remember { mutableStateOf("TEXT") }
    var newSectionHeading by remember { mutableStateOf("") }
    var newSectionBody by remember { mutableStateOf("") }
    val errTitleReq = stringResource(R.string.err_title_required)

    Column(modifier = modifier.fillMaxSize().imePadding()) {
        FaylumiSubTopBar(
            title = if (cardId == null) stringResource(R.string.lifecards_new) else stringResource(R.string.lifecards_edit),
            onBack = onBack,
            actions = {
                TextButton(
                    onClick = {
                        when (val valid = FaylumiLogic.requireNonBlank(title, "Title", 160)) {
                            is ValidationResult.Invalid -> errorMessage = if (title.isBlank()) errTitleReq else valid.message
                            ValidationResult.Valid -> {
                                errorMessage = null
                                scope.launch {
                                    repo.saveLifeCard(
                                        card = LifeCardEntity(
                                            id = workingCardId,
                                            title = title.trim(),
                                            description = description.trim(),
                                            categoryId = selectedCategoryId,
                                            coverColorHex = coverColorHex,
                                            imagePath = imagePath,
                                            notes = notes.trim(),
                                            eventDate = eventDate.trim().ifEmpty { null },
                                            isFavorite = existingFavorite,
                                            isPinned = existingPinned,
                                            isArchived = existingArchived,
                                            createdAt = existingCreatedAt,
                                            updatedAt = System.currentTimeMillis()
                                        ),
                                        sections = sections.toList(),
                                        checklist = checklist.toList()
                                    )
                                    onSaved(workingCardId)
                                }
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
        )

        if (!loaded) return@Column

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            FaylumiPageContainer {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    errorMessage?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorMessage = null },
                        label = { Text(stringResource(R.string.label_title_required)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(stringResource(R.string.label_description)) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = eventDate,
                        onValueChange = { eventDate = it },
                        label = { Text(stringResource(R.string.label_optional_date_format)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(stringResource(R.string.label_category), style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategoryId == cat.id,
                                onClick = { selectedCategoryId = cat.id },
                                label = { Text(app.faylumi.core.common.LocalizedLabels.category(cat.name)) }
                            )
                        }
                    }

                    Text(stringResource(R.string.lifecards_cover_color), style = MaterialTheme.typography.titleMedium)
                    ColorSwatchRow(selectedHex = coverColorHex, onSelect = { coverColorHex = it })

                    app.faylumi.design.components.AttachmentPickerRow(
                        fileStorage = container.fileStorageManager,
                        attachmentPath = imagePath,
                        onChanged = { imagePath = it },
                        label = stringResource(R.string.attach_card)
                    )

                    // Checklist builder
                    FaylumiCard {
                        Text(stringResource(R.string.lifecards_checklist_items), style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        checklist.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("• ${item.text}", modifier = Modifier.weight(1f))
                                IconButton(onClick = { checklist.removeAt(idx) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.lifecards_remove_item))
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newCheckText,
                                onValueChange = { newCheckText = it },
                                label = { Text(stringResource(R.string.lifecards_add_checklist_item)) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = {
                                    if (newCheckText.isNotBlank()) {
                                        checklist.add(
                                            ChecklistItemEntity(
                                                id = UUID.randomUUID().toString(),
                                                cardId = workingCardId,
                                                text = newCheckText.trim(),
                                                sortOrder = checklist.size
                                            )
                                        )
                                        newCheckText = ""
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add))
                            }
                        }
                    }

                    // Sections builder
                    FaylumiCard {
                        Text(stringResource(R.string.lifecards_sections_title), style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        sections.forEachIndexed { idx, sec ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("[${app.faylumi.core.common.LocalizedLabels.sectionType(sec.sectionType)}] ${sec.heading}", style = MaterialTheme.typography.labelLarge)
                                    if (sec.bodyText.isNotBlank()) Text(sec.bodyText, style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { sections.removeAt(idx) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.lifecards_remove_section))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("TEXT", "HEADING", "NUMBERED", "NOTE").forEach { type ->
                                FilterChip(
                                    selected = newSectionType == type,
                                    onClick = { newSectionType = type },
                                    label = { Text(app.faylumi.core.common.LocalizedLabels.sectionType(type)) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = newSectionHeading,
                            onValueChange = { newSectionHeading = it },
                            label = { Text(stringResource(R.string.lifecards_section_heading)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newSectionBody,
                            onValueChange = { newSectionBody = it },
                            label = { Text(stringResource(R.string.label_details_optional)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                if (newSectionHeading.isNotBlank() || newSectionBody.isNotBlank()) {
                                    sections.add(
                                        LifeCardSectionEntity(
                                            id = UUID.randomUUID().toString(),
                                            cardId = workingCardId,
                                            sectionType = newSectionType,
                                            heading = newSectionHeading.trim(),
                                            bodyText = newSectionBody.trim(),
                                            sortOrder = sections.size
                                        )
                                    )
                                    newSectionHeading = ""
                                    newSectionBody = ""
                                }
                            }
                        ) {
                            Text(stringResource(R.string.lifecards_add_section))
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(stringResource(R.string.label_extra_notes)) },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier.weight(1f).height(FaylumiDimens.PrimaryButtonMinHeight)
                        ) { Text(stringResource(R.string.action_cancel)) }
                        Button(
                            onClick = {
                                when (val valid = FaylumiLogic.requireNonBlank(title, "Title", 160)) {
                                    is ValidationResult.Invalid -> errorMessage = if (title.isBlank()) errTitleReq else valid.message
                                    ValidationResult.Valid -> {
                                        errorMessage = null
                                        scope.launch {
                                            repo.saveLifeCard(
                                                card = LifeCardEntity(
                                                    id = workingCardId,
                                                    title = title.trim(),
                                                    description = description.trim(),
                                                    categoryId = selectedCategoryId,
                                                    coverColorHex = coverColorHex,
                                                    imagePath = imagePath,
                                                    notes = notes.trim(),
                                                    eventDate = eventDate.trim().ifEmpty { null },
                                                    isFavorite = existingFavorite,
                                                    isPinned = existingPinned,
                                                    isArchived = existingArchived,
                                                    createdAt = existingCreatedAt,
                                                    updatedAt = System.currentTimeMillis()
                                                ),
                                                sections = sections.toList(),
                                                checklist = checklist.toList()
                                            )
                                            onSaved(workingCardId)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(FaylumiDimens.PrimaryButtonMinHeight)
                        ) { Text(stringResource(R.string.action_save)) }
                    }
                }
            }
        }
    }
}
