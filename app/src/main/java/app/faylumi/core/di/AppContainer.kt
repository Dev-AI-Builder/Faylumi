package app.faylumi.core.di

import android.content.Context
import app.faylumi.core.files.FileStorageManager
import app.faylumi.core.notifications.ReminderNotificationHelper
import app.faylumi.core.notifications.ReminderScheduler
import app.faylumi.data.database.DatabaseSeeder
import app.faylumi.data.database.FaylumiDatabase
import app.faylumi.data.preferences.PreferencesRepository
import app.faylumi.data.repository.FaylumiRepository
import app.faylumi.domain.usecase.BackupManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Manual dependency injection container holding Faylumi's offline-first singletons.
 */
class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: FaylumiDatabase by lazy { FaylumiDatabase.create(appContext) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(appContext) }
    val reminderScheduler: ReminderScheduler by lazy { ReminderScheduler(appContext) }
    val fileStorageManager: FileStorageManager by lazy { FileStorageManager(appContext) }
    val repository: FaylumiRepository by lazy { FaylumiRepository(database, reminderScheduler) }
    val backupManager: BackupManager by lazy { BackupManager(database) }

    fun initializeAsync() {
        ReminderNotificationHelper.ensureChannel(appContext)
        appScope.launch {
            DatabaseSeeder.seedIfNeeded(database)
            if (!preferencesRepository.isStarterPackSeeded()) {
                DatabaseSeeder.seedPrebuiltStarterPack(database)
                preferencesRepository.markStarterPackSeeded()
            }
            val enabled = database.reminderDao().getEnabled()
            reminderScheduler.rescheduleAll(enabled)
        }
    }
}
