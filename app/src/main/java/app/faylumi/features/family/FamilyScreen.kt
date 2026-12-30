package app.faylumi.features.family

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.faylumi.R
import app.faylumi.core.di.AppContainer
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.FaylumiSubTopBar
import app.faylumi.domain.usecase.SharedCardPayload
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun FamilyScreen(
    container: AppContainer,
    onOpenCard: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var rawPayload by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }
    var pendingImport by remember { mutableStateOf<SharedCardPayload?>(null) }
    val importedOkMsg = stringResource(R.string.family_imported_ok)
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(modifier = modifier.fillMaxSize()) {
        FaylumiSubTopBar(title = stringResource(R.string.module_family), onBack = onBack)
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
            FaylumiPageContainer {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FaylumiCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            stringResource(R.string.family_info),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    FaylumiCard {
                        Text(stringResource(R.string.family_import_title), style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = rawPayload,
                            onValueChange = { rawPayload = it },
                            label = { Text(stringResource(R.string.family_paste_label)) },
                            minLines = 5,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val res = container.backupManager.decodeAndValidateSharedCard(rawPayload)
                                if (res.isFailure) {
                                    status = context.getString(R.string.family_rejected, res.exceptionOrNull()?.message.orEmpty())
                                } else {
                                    pendingImport = res.getOrThrow()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(stringResource(R.string.family_validate_preview)) }
                    }

                    status?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
    }

    pendingImport?.let { payload ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text(stringResource(R.string.family_preview_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.family_preview_body,
                        payload.card.title,
                        payload.sections.size,
                        payload.checklist.size
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val safeNewId = UUID.randomUUID().toString()
                    val now = System.currentTimeMillis()
                    pendingImport = null
                    scope.launch {
                        container.repository.saveLifeCard(
                            card = payload.card.copy(id = safeNewId, isPinned = false, isArchived = false, imagePath = null, createdAt = now, updatedAt = now),
                            sections = payload.sections.map { it.copy(id = UUID.randomUUID().toString(), cardId = safeNewId) },
                            checklist = payload.checklist.map { it.copy(id = UUID.randomUUID().toString(), cardId = safeNewId) }
                        )
                        rawPayload = ""
                        status = importedOkMsg
                        onOpenCard(safeNewId)
                    }
                }) { Text(stringResource(R.string.family_approve_import)) }
            },
            dismissButton = { TextButton(onClick = { pendingImport = null }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}
