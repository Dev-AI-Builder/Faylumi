package app.faylumi.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.faylumi.design.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.faylumiDataStore: DataStore<Preferences> by preferencesDataStore(name = "faylumi_prefs")

enum class InterfaceMode {
    SIMPLE,
    STANDARD,
    CUSTOM
}

enum class DashboardDensity {
    COMFORTABLE,
    COMPACT
}

enum class DashboardSection(val key: String) {
    QUICK_CAPTURE("quick_capture"),
    PINNED_CARDS("pinned_cards"),
    TODAY_TASKS("today_tasks"),
    UPCOMING_REMINDERS("upcoming_reminders"),
    ROUTINES("routines"),
    RECENT_TOOLS("recent_tools")
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val interfaceMode: InterfaceMode = InterfaceMode.STANDARD,
    val textScaleBoost: Float = 1.0f,
    val languageTag: String = "system",
    val dashboardDensity: DashboardDensity = DashboardDensity.COMFORTABLE,
    val visibleSections: Set<String> = DashboardSection.entries.map { it.key }.toSet(),
    val showCompletedTasks: Boolean = false,
    val linkedBackupUri: String = "",
    val linkedBackupName: String = "",
    val lastBackupEpochMs: Long = 0L
)

data class CaptureDraft(
    val captureType: String = "NOTE",
    val title: String = "",
    val body: String = ""
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val INTERFACE_MODE = stringPreferencesKey("interface_mode")
        val TEXT_SCALE_BOOST = floatPreferencesKey("text_scale_boost")
        val LANGUAGE_TAG = stringPreferencesKey("language_tag")
        val DASHBOARD_DENSITY = stringPreferencesKey("dashboard_density")
        val VISIBLE_SECTIONS = stringSetPreferencesKey("visible_sections")
        val SHOW_COMPLETED_TASKS = stringPreferencesKey("show_completed_tasks")
        val LINKED_BACKUP_URI = stringPreferencesKey("linked_backup_uri")
        val LINKED_BACKUP_NAME = stringPreferencesKey("linked_backup_name")
        val LAST_BACKUP_EPOCH_MS = longPreferencesKey("last_backup_epoch_ms")
        val DRAFT_TYPE = stringPreferencesKey("draft_capture_type")
        val DRAFT_TITLE = stringPreferencesKey("draft_capture_title")
        val DRAFT_BODY = stringPreferencesKey("draft_capture_body")
        val STARTER_PACK_SEEDED = booleanPreferencesKey("starter_pack_seeded_v1")
    }

    suspend fun isStarterPackSeeded(): Boolean =
        context.faylumiDataStore.data.first()[Keys.STARTER_PACK_SEEDED] == true

    suspend fun markStarterPackSeeded() {
        context.faylumiDataStore.edit { it[Keys.STARTER_PACK_SEEDED] = true }
    }

    val userPreferences: Flow<UserPreferences> = context.faylumiDataStore.data
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw e
        }
        .map { prefs ->
            UserPreferences(
                themeMode = runCatching {
                    ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
                }.getOrDefault(ThemeMode.SYSTEM),
                interfaceMode = runCatching {
                    InterfaceMode.valueOf(prefs[Keys.INTERFACE_MODE] ?: InterfaceMode.STANDARD.name)
                }.getOrDefault(InterfaceMode.STANDARD),
                textScaleBoost = (prefs[Keys.TEXT_SCALE_BOOST] ?: 1.0f).coerceIn(0.9f, 1.4f),
                languageTag = prefs[Keys.LANGUAGE_TAG] ?: "system",
                dashboardDensity = runCatching {
                    DashboardDensity.valueOf(prefs[Keys.DASHBOARD_DENSITY] ?: DashboardDensity.COMFORTABLE.name)
                }.getOrDefault(DashboardDensity.COMFORTABLE),
                visibleSections = prefs[Keys.VISIBLE_SECTIONS]
                    ?: DashboardSection.entries.map { it.key }.toSet(),
                showCompletedTasks = prefs[Keys.SHOW_COMPLETED_TASKS] == "true",
                linkedBackupUri = prefs[Keys.LINKED_BACKUP_URI] ?: "",
                linkedBackupName = prefs[Keys.LINKED_BACKUP_NAME] ?: "",
                lastBackupEpochMs = prefs[Keys.LAST_BACKUP_EPOCH_MS] ?: 0L
            )
        }

    val captureDraft: Flow<CaptureDraft> = context.faylumiDataStore.data
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw e
        }
        .map { prefs ->
            CaptureDraft(
                captureType = prefs[Keys.DRAFT_TYPE] ?: "NOTE",
                title = prefs[Keys.DRAFT_TITLE] ?: "",
                body = prefs[Keys.DRAFT_BODY] ?: ""
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.faylumiDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setInterfaceMode(mode: InterfaceMode) {
        context.faylumiDataStore.edit { it[Keys.INTERFACE_MODE] = mode.name }
    }

    suspend fun setTextScaleBoost(scale: Float) {
        context.faylumiDataStore.edit { it[Keys.TEXT_SCALE_BOOST] = scale.coerceIn(0.9f, 1.4f) }
    }

    suspend fun setLanguageTag(tag: String) {
        val safe = if (tag in setOf("system", "en", "hi")) tag else "system"
        app.faylumi.core.common.LocaleHelper.saveLanguageTag(context, safe)
        context.faylumiDataStore.edit { it[Keys.LANGUAGE_TAG] = safe }
    }

    suspend fun setDashboardDensity(density: DashboardDensity) {
        context.faylumiDataStore.edit { it[Keys.DASHBOARD_DENSITY] = density.name }
    }

    suspend fun toggleDashboardSection(sectionKey: String, visible: Boolean) {
        context.faylumiDataStore.edit { prefs ->
            val current = (prefs[Keys.VISIBLE_SECTIONS]
                ?: DashboardSection.entries.map { it.key }.toSet()).toMutableSet()
            if (visible) current.add(sectionKey) else current.remove(sectionKey)
            prefs[Keys.VISIBLE_SECTIONS] = current
        }
    }

    suspend fun setShowCompletedTasks(show: Boolean) {
        context.faylumiDataStore.edit { it[Keys.SHOW_COMPLETED_TASKS] = show.toString() }
    }

    suspend fun setLinkedBackup(uri: String, displayName: String) {
        context.faylumiDataStore.edit { prefs ->
            prefs[Keys.LINKED_BACKUP_URI] = uri
            prefs[Keys.LINKED_BACKUP_NAME] = displayName
        }
    }

    suspend fun setLastBackupTime(epochMs: Long) {
        context.faylumiDataStore.edit { it[Keys.LAST_BACKUP_EPOCH_MS] = epochMs }
    }

    suspend fun clearLinkedBackup() {
        context.faylumiDataStore.edit { prefs ->
            prefs.remove(Keys.LINKED_BACKUP_URI)
            prefs.remove(Keys.LINKED_BACKUP_NAME)
            prefs.remove(Keys.LAST_BACKUP_EPOCH_MS)
        }
    }

    suspend fun saveCaptureDraft(draft: CaptureDraft) {
        context.faylumiDataStore.edit { prefs ->
            prefs[Keys.DRAFT_TYPE] = draft.captureType
            prefs[Keys.DRAFT_TITLE] = draft.title
            prefs[Keys.DRAFT_BODY] = draft.body
        }
    }

    suspend fun clearCaptureDraft() {
        context.faylumiDataStore.edit { prefs ->
            prefs[Keys.DRAFT_TITLE] = ""
            prefs[Keys.DRAFT_BODY] = ""
        }
    }
}
