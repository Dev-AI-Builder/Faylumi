package app.faylumi.features.capture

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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.faylumi.R
import app.faylumi.core.di.AppContainer
import app.faylumi.data.database.entities.ChecklistItemEntity
import app.faylumi.data.database.entities.LifeCardEntity
import app.faylumi.data.database.entities.NoteEntity
import app.faylumi.data.database.entities.ReminderEntity
import app.faylumi.data.database.entities.TaskEntity
import app.faylumi.data.preferences.CaptureDraft
import app.faylumi.design.components.FaylumiActionTile
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.FaylumiSubTopBar
import app.faylumi.design.theme.FaylumiDimens
import app.faylumi.design.theme.FaylumiLavender
import app.faylumi.design.theme.FaylumiPeach
import app.faylumi.design.theme.FaylumiTeal
import app.faylumi.design.theme.FaylumiYellow
import app.faylumi.domain.usecase.FaylumiLogic
import app.faylumi.domain.usecase.ValidationResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

private data class CaptureOption(val key: String, val labelRes: Int, val iconRes: Int, val color: androidx.compose.ui.graphics.Color)

@Composable
fun QuickCaptureScreen(
    container: AppContainer,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val repo = container.repository
    val prefsRepo = container.preferencesRepository

    val options = listOf(
        CaptureOption("NOTE", R.string.capture_opt_note, R.drawable.ic_note, FaylumiPeach),
        CaptureOption("TASK", R.string.capture_opt_task, R.drawable.ic_checklist, FaylumiTeal),
        CaptureOption("CHECKLIST", R.string.capture_opt_list, R.drawable.ic_card, FaylumiYellow),
        CaptureOption("REMINDER", R.string.capture_opt_remind, R.drawable.ic_bell, FaylumiLavender),
        CaptureOption("IDEA", R.string.capture_opt_idea, R.drawable.ic_lightbulb, FaylumiYellow),
        CaptureOption("CARD_DRAFT", R.string.capture_opt_card, R.drawable.ic_grid, FaylumiTeal)
    )
    val savedMsg = stringResource(R.string.capture_saved)
    val errTitleReq = stringResource(R.string.err_title_required)

    var captureType by remember { mutableStateOf("NOTE") }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val draft = prefsRepo.captureDraft.first()
        captureType = draft.captureType
        title = draft.title
        body = draft.body
    }

    LaunchedEffect(captureType, title, body) {
        prefsRepo.saveCaptureDraft(CaptureDraft(captureType, title, body))
    }

    Column(modifier = modifier.fillMaxSize().imePadding()) {
        FaylumiSubTopBar(title = stringResource(R.string.capture_title), onBack = onDone)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            FaylumiPageContainer {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(R.string.capture_draft_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Easy 3x2 visual icon picker
                    options.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { opt ->
                                val selected = captureType == opt.key
                                FaylumiActionTile(
                                    title = stringResource(opt.labelRes),
                                    iconRes = opt.iconRes,
                                    badgeColor = if (selected) opt.color else MaterialTheme.colorScheme.surfaceVariant,
                                    badgeSize = 42.dp,
                                    onClick = { captureType = opt.key },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorMessage = null },
                        label = { Text(stringResource(R.string.label_title_required)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text(stringResource(if (captureType == "CHECKLIST") R.string.capture_items_lines else R.string.label_details)) },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    statusMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

                    Button(
                        onClick = {
                            when (val valid = FaylumiLogic.requireNonBlank(title, "Title", 160)) {
                                is ValidationResult.Invalid -> errorMessage = if (title.isBlank()) errTitleReq else valid.message
                                ValidationResult.Valid -> {
                                    scope.launch {
                                        val now = System.currentTimeMillis()
                                        val id = UUID.randomUUID().toString()
                                        when (captureType) {
                                            "TASK" -> repo.saveTask(
                                                TaskEntity(id, title.trim(), body.trim(), LocalDate.now().toString(), null, "MEDIUM", null, null, false, null, now, now)
                                            )
                                            "REMINDER" -> repo.saveReminder(
                                                ReminderEntity(id, title.trim(), body.trim(), now + 3_600_000L, "NONE", true, null, null, null, now)
                                            )
                                            "CHECKLIST", "CARD_DRAFT" -> {
                                                val items = body.lines().map { it.trim() }.filter { it.isNotEmpty() }
                                                    .mapIndexed { idx, line -> ChecklistItemEntity(UUID.randomUUID().toString(), id, line, false, idx) }
                                                repo.saveLifeCard(
                                                    LifeCardEntity(id, title.trim(), if (captureType == "CHECKLIST") "" else body.trim(), createdAt = now, updatedAt = now),
                                                    emptyList(),
                                                    if (captureType == "CHECKLIST") items else emptyList()
                                                )
                                            }
                                            else -> repo.saveNote(
                                                NoteEntity(id, title.trim(), body.trim(), captureType, null, null, "", false, false, now, now)
                                            )
                                        }
                                        prefsRepo.clearCaptureDraft()
                                        title = ""
                                        body = ""
                                        statusMessage = savedMsg
                                        onDone()
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(FaylumiDimens.PrimaryButtonMinHeight)
                    ) {
                        Text(stringResource(R.string.action_save))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}
