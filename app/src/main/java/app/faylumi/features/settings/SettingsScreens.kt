package app.faylumi.features.settings

import android.app.Activity
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.faylumi.R
import app.faylumi.core.common.LocaleHelper
import app.faylumi.core.di.AppContainer
import app.faylumi.data.preferences.DashboardDensity
import app.faylumi.data.preferences.DashboardSection
import app.faylumi.data.preferences.InterfaceMode
import app.faylumi.data.preferences.UserPreferences
import app.faylumi.design.components.ConfirmDeleteDialog
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.FaylumiSubTopBar
import app.faylumi.design.theme.ThemeMode
import app.faylumi.domain.usecase.BackupPreview
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsMainScreen(
    container: AppContainer,
    prefs: UserPreferences,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsRepo = container.preferencesRepository

    Column(modifier = modifier.fillMaxSize()) {
        FaylumiSubTopBar(title = stringResource(R.string.action_settings), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            FaylumiPageContainer {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FaylumiCard {
                        Text(stringResource(R.string.more_appearance_title), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.more_appearance_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                ThemeMode.SYSTEM to R.string.theme_system,
                                ThemeMode.LIGHT to R.string.theme_light,
                                ThemeMode.DARK to R.string.theme_dark
                            ).forEach { (mode, res) ->
                                FilterChip(
                                    selected = prefs.themeMode == mode,
                                    onClick = { scope.launch { prefsRepo.setThemeMode(mode) } },
                                    label = { Text(stringResource(res)) }
                                )
                            }
                        }
                    }

                    FaylumiCard {
                        Text(stringResource(R.string.more_mode_title), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.more_mode_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                InterfaceMode.SIMPLE to R.string.mode_simple,
                                InterfaceMode.STANDARD to R.string.mode_standard,
                                InterfaceMode.CUSTOM to R.string.mode_custom
                            ).forEach { (mode, res) ->
                                FilterChip(
                                    selected = prefs.interfaceMode == mode,
                                    onClick = { scope.launch { prefsRepo.setInterfaceMode(mode) } },
                                    label = { Text(stringResource(res)) }
                                )
                            }
                        }
                    }

                    FaylumiCard {
                        Text(stringResource(R.string.more_language_title), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.more_language_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "system" to R.string.lang_system,
                                "en" to R.string.lang_en,
                                "hi" to R.string.lang_hi
                            ).forEach { (tag, res) ->
                                FilterChip(
                                    selected = prefs.languageTag == tag,
                                    onClick = {
                                        scope.launch {
                                            prefsRepo.setLanguageTag(tag)
                                            LocaleHelper.applyAppLanguage(context, tag)
                                            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                                                (context as? Activity)?.recreate()
                                            }
                                        }
                                    },
                                    label = { Text(stringResource(res)) }
                                )
                            }
                        }
                    }

                    FaylumiCard {
                        Text("${stringResource(R.string.more_text_size_title)}: ${(prefs.textScaleBoost * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
                        Slider(
                            value = prefs.textScaleBoost,
                            onValueChange = { value -> scope.launch { prefsRepo.setTextScaleBoost(value) } },
                            valueRange = 0.9f..1.4f,
                            steps = 4
                        )
                    }

                    FaylumiCard {
                        Text(stringResource(R.string.settings_dashboard_custom), style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DashboardDensity.entries.forEach { d ->
                                FilterChip(
                                    selected = prefs.dashboardDensity == d,
                                    onClick = { scope.launch { prefsRepo.setDashboardDensity(d) } },
                                    label = { Text(app.faylumi.core.common.LocalizedLabels.density(d)) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.settings_show_completed))
                            Switch(
                                checked = prefs.showCompletedTasks,
                                onCheckedChange = { scope.launch { prefsRepo.setShowCompletedTasks(it) } }
                            )
                        }
                        DashboardSection.entries.forEach { sec ->
                            val visible = prefs.visibleSections.contains(sec.key)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(app.faylumi.core.common.LocalizedLabels.dashboardSection(sec))
                                Switch(
                                    checked = visible,
                                    onCheckedChange = { scope.launch { prefsRepo.toggleDashboardSection(sec.key, it) } }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DataManagementScreen(
    container: AppContainer,
    prefs: UserPreferences,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val activeLocale = remember(prefs.languageTag) { LocaleHelper.resolveLocale(prefs.languageTag) }
    var status by remember { mutableStateOf<String?>(null) }
    var preview by remember { mutableStateOf<BackupPreview?>(null) }
    var confirmErase by remember { mutableStateOf(false) }

    val hasLinkedFile = prefs.linkedBackupUri.isNotBlank()

    // Helper to write full backup to a given URI and remember timestamp
    fun writeBackupToUri(uri: android.net.Uri, persistAndRemember: Boolean) {
        scope.launch {
            if (persistAndRemember) {
                container.fileStorageManager.takePersistableReadWritePermission(uri)
                val name = container.fileStorageManager.getDisplayName(uri)
                container.preferencesRepository.setLinkedBackup(uri.toString(), name)
            }
            val jsonText = container.backupManager.exportJson()
            val res = container.fileStorageManager.writeTextToUri(uri, jsonText)
            if (res.isSuccess) {
                val now = System.currentTimeMillis()
                container.preferencesRepository.setLastBackupTime(now)
                val name = container.fileStorageManager.getDisplayName(uri)
                status = context.getString(R.string.data_updated_ok, name)
            } else {
                status = context.getString(R.string.data_backup_failed, res.exceptionOrNull()?.message.orEmpty())
            }
        }
    }

    // Helper to read, validate, and show preview before restoring
    fun readAndPreviewBackup(uri: android.net.Uri, persistAndRemember: Boolean) {
        scope.launch {
            if (persistAndRemember) {
                container.fileStorageManager.takePersistableReadWritePermission(uri)
                val name = container.fileStorageManager.getDisplayName(uri)
                container.preferencesRepository.setLinkedBackup(uri.toString(), name)
            }
            val read = container.fileStorageManager.readTextFromUri(uri)
            if (read.isFailure) {
                status = context.getString(R.string.data_read_failed, read.exceptionOrNull()?.message.orEmpty())
            } else {
                val parsed = container.backupManager.validateAndPreview(read.getOrThrow())
                if (parsed.isFailure) {
                    status = context.getString(R.string.data_invalid, parsed.exceptionOrNull()?.message.orEmpty())
                } else {
                    preview = parsed.getOrThrow()
                }
            }
        }
    }

    val createDriveFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) writeBackupToUri(uri, persistAndRemember = true)
    }

    val linkDriveFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) readAndPreviewBackup(uri, persistAndRemember = true)
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) writeBackupToUri(uri, persistAndRemember = false)
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) readAndPreviewBackup(uri, persistAndRemember = false)
    }

    Column(modifier = modifier.fillMaxSize()) {
        FaylumiSubTopBar(title = stringResource(R.string.more_data_title), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            FaylumiPageContainer {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    status?.let {
                        FaylumiCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                            Text(it, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    // Single-file Google Drive / Portable Backup card (zero clutter, zero INTERNET permission!)
                    FaylumiCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            app.faylumi.design.components.FaylumiIconBadge(
                                iconRes = R.drawable.ic_cloud_save,
                                backgroundColor = app.faylumi.design.theme.FaylumiTeal,
                                size = 40.dp,
                                iconSize = 22.dp
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                            Text(stringResource(R.string.data_drive_title), style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            stringResource(R.string.data_drive_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        if (hasLinkedFile) {
                            val lastLabel = if (prefs.lastBackupEpochMs > 0L) {
                                java.text.DateFormat.getDateTimeInstance(
                                    java.text.DateFormat.MEDIUM,
                                    java.text.DateFormat.SHORT,
                                    activeLocale
                                ).format(java.util.Date(prefs.lastBackupEpochMs))
                            } else stringResource(R.string.data_not_updated)
                            Text(
                                stringResource(R.string.data_linked_file, prefs.linkedBackupName.ifBlank { "faylumi-backup.json" }),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                stringResource(R.string.data_last_updated, lastLabel),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    writeBackupToUri(android.net.Uri.parse(prefs.linkedBackupUri), persistAndRemember = false)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                androidx.compose.material3.Icon(
                                    painter = androidx.compose.ui.res.painterResource(R.drawable.ic_cloud_save),
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(stringResource(R.string.data_update_now))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    readAndPreviewBackup(android.net.Uri.parse(prefs.linkedBackupUri), persistAndRemember = false)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                androidx.compose.material3.Icon(
                                    painter = androidx.compose.ui.res.painterResource(R.drawable.ic_cloud_restore),
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(stringResource(R.string.data_restore_linked))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        container.preferencesRepository.clearLinkedBackup()
                                        status = context.getString(R.string.data_unlinked)
                                    }
                                }
                            ) { Text(stringResource(R.string.data_unlink)) }
                        } else {
                            Button(
                                onClick = { createDriveFileLauncher.launch("faylumi-backup.json") },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                androidx.compose.material3.Icon(
                                    painter = androidx.compose.ui.res.painterResource(R.drawable.ic_cloud_save),
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(stringResource(R.string.data_create_drive))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { linkDriveFileLauncher.launch(arrayOf("application/json", "text/plain")) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                androidx.compose.material3.Icon(
                                    painter = androidx.compose.ui.res.painterResource(R.drawable.ic_cloud_restore),
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(stringResource(R.string.data_link_drive))
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            stringResource(R.string.data_drive_privacy),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FaylumiCard {
                        Text(stringResource(R.string.data_oneoff_title), style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            stringResource(R.string.data_oneoff_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { exportLauncher.launch("faylumi-backup.json") },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(stringResource(R.string.action_export)) }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(stringResource(R.string.action_import)) }
                    }

                    FaylumiCard {
                        Text(stringResource(R.string.data_delete_title), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            stringResource(R.string.data_delete_desc),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { confirmErase = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(stringResource(R.string.action_clear_all)) }
                    }
                }
            }
        }
    }

    preview?.let { p ->
        AlertDialog(
            onDismissRequest = { preview = null },
            title = { Text(stringResource(R.string.data_restore_preview_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.data_restore_preview_body,
                        p.schemaVersion,
                        p.lifeCardCount,
                        p.noteCount,
                        p.taskCount,
                        p.reminderCount,
                        p.routineCount,
                        p.everydayRecordCount
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val payload = p.payload
                    preview = null
                    scope.launch {
                        val res = container.backupManager.importPayload(payload)
                        status = if (res.isSuccess) {
                            context.getString(R.string.data_restored_ok, res.getOrThrow())
                        } else {
                            context.getString(R.string.data_restore_failed, res.exceptionOrNull()?.message.orEmpty())
                        }
                    }
                }) { Text(stringResource(R.string.data_confirm_restore)) }
            },
            dismissButton = { TextButton(onClick = { preview = null }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    if (confirmErase) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.action_clear_all),
            message = stringResource(R.string.data_delete_confirm_msg),
            onConfirm = {
                confirmErase = false
                scope.launch {
                    container.repository.clearAllUserData()
                    container.fileStorageManager.deleteAllAttachments()
                    container.preferencesRepository.clearCaptureDraft()
                    status = context.getString(R.string.data_all_deleted)
                }
            },
            onDismiss = { confirmErase = false }
        )
    }
}

@Composable
fun PrivacyScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        FaylumiSubTopBar(title = stringResource(R.string.more_privacy_title), onBack = onBack)
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
            FaylumiPageContainer {
                FaylumiCard {
                    Text(stringResource(R.string.privacy_body), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
fun AboutScreen(versionName: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        FaylumiSubTopBar(title = stringResource(R.string.more_about_title), onBack = onBack)
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
            FaylumiPageContainer {
                FaylumiCard {
                    Text(stringResource(R.string.app_title), style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(stringResource(R.string.app_tagline), style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.more_about_subtitle, versionName), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.about_stack), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
