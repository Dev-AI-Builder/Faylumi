package app.faylumi.domain.usecase

import app.faylumi.data.database.FaylumiDatabase
import app.faylumi.data.database.entities.CategoryEntity
import app.faylumi.data.database.entities.ChecklistItemEntity
import app.faylumi.data.database.entities.LifeCardEntity
import app.faylumi.data.database.entities.LifeCardSectionEntity
import app.faylumi.data.database.entities.NoteEntity
import app.faylumi.data.database.entities.ReminderEntity
import app.faylumi.data.database.entities.RoutineEntity
import app.faylumi.data.database.entities.RoutineStepEntity
import app.faylumi.data.database.entities.TaskEntity
import androidx.room.withTransaction
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class FaylumiBackupPayload(
    val schemaVersion: Int = 1,
    val app: String = "Faylumi",
    val exportedAtEpochMs: Long,
    val categories: List<CategoryEntity> = emptyList(),
    val lifeCards: List<LifeCardEntity> = emptyList(),
    val lifeCardSections: List<LifeCardSectionEntity> = emptyList(),
    val checklistItems: List<ChecklistItemEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val reminders: List<ReminderEntity> = emptyList(),
    val routines: List<RoutineEntity> = emptyList(),
    val routineSteps: List<RoutineStepEntity> = emptyList()
)

data class BackupPreview(
    val schemaVersion: Int,
    val exportedAtEpochMs: Long,
    val lifeCardCount: Int,
    val noteCount: Int,
    val taskCount: Int,
    val reminderCount: Int,
    val routineCount: Int,
    val payload: FaylumiBackupPayload
)

@Serializable
data class SharedCardPayload(
    val schemaVersion: Int = 1,
    val app: String = "FaylumiShare",
    val card: LifeCardEntity,
    val sections: List<LifeCardSectionEntity> = emptyList(),
    val checklist: List<ChecklistItemEntity> = emptyList()
)

class BackupManager(private val database: FaylumiDatabase? = null) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun exportJson(): String {
        val db = requireNotNull(database) { "Database required for export" }
        val payload = FaylumiBackupPayload(
            schemaVersion = 1,
            exportedAtEpochMs = System.currentTimeMillis(),
            categories = db.categoryDao().getAll(),
            lifeCards = db.lifeCardDao().getAll(),
            lifeCardSections = db.lifeCardDao().getAllSections(),
            checklistItems = db.lifeCardDao().getAllChecklistItems(),
            notes = db.noteDao().getAll(),
            tasks = db.taskDao().getAll(),
            reminders = db.reminderDao().getAll(),
            routines = db.routineDao().getAll(),
            routineSteps = db.routineDao().getAllSteps()
        )
        return json.encodeToString(payload)
    }

    fun validateAndPreview(rawJson: String): Result<BackupPreview> {
        val byteSize = rawJson.toByteArray(Charsets.UTF_8).size
        if (byteSize > FaylumiLogic.MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup file is too large (max 10 MB)."))
        }
        return try {
            val payload = json.decodeFromString<FaylumiBackupPayload>(rawJson)
            if (payload.app != "Faylumi") {
                return Result.failure(IllegalArgumentException("Not a valid Faylumi backup file."))
            }
            if (payload.schemaVersion != 1) {
                return Result.failure(IllegalArgumentException("Unsupported backup version: ${payload.schemaVersion}."))
            }
            // Validate required non-blank titles and strip unsafe media paths.
            val sanitizedCards = payload.lifeCards.mapNotNull { card ->
                if (card.id.isBlank() || card.title.isBlank()) null
                else card.copy(
                    imagePath = if (FaylumiLogic.isSafeRelativeFilename(card.imagePath)) card.imagePath else null
                )
            }
            val sanitizedPayload = payload.copy(lifeCards = sanitizedCards)
            Result.success(
                BackupPreview(
                    schemaVersion = sanitizedPayload.schemaVersion,
                    exportedAtEpochMs = sanitizedPayload.exportedAtEpochMs,
                    lifeCardCount = sanitizedPayload.lifeCards.size,
                    noteCount = sanitizedPayload.notes.size,
                    taskCount = sanitizedPayload.tasks.size,
                    reminderCount = sanitizedPayload.reminders.size,
                    routineCount = sanitizedPayload.routines.size,
                    payload = sanitizedPayload
                )
            )
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Could not read backup JSON: ${e.message ?: "invalid format"}"))
        }
    }

    suspend fun importPayload(payload: FaylumiBackupPayload): Result<Int> {
        val db = requireNotNull(database) { "Database required for import" }
        return try {
            var count = 0
            db.withTransaction {
                db.categoryDao().insertAll(payload.categories)
                db.lifeCardDao().insertAll(payload.lifeCards)
                db.lifeCardDao().upsertSections(payload.lifeCardSections)
                db.lifeCardDao().upsertChecklistItems(payload.checklistItems)
                db.noteDao().insertAll(payload.notes)
                db.taskDao().insertAll(payload.tasks)
                db.reminderDao().insertAll(payload.reminders)
                db.routineDao().insertAllRoutines(payload.routines)
                db.routineDao().upsertSteps(payload.routineSteps)
                count = payload.lifeCards.size + payload.notes.size + payload.tasks.size +
                    payload.reminders.size + payload.routines.size
            }
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun encodeSharedCard(payload: SharedCardPayload): String = json.encodeToString(payload)

    fun decodeAndValidateSharedCard(rawJson: String): Result<SharedCardPayload> {
        if (rawJson.toByteArray(Charsets.UTF_8).size > 256 * 1024) {
            return Result.failure(IllegalArgumentException("Shared payload is too large."))
        }
        return try {
            val decoded = json.decodeFromString<SharedCardPayload>(rawJson)
            if (decoded.app != "FaylumiShare" || decoded.card.title.isBlank()) {
                return Result.failure(IllegalArgumentException("Invalid Faylumi share payload."))
            }
            // Strip media paths so unknown payloads never reference local files.
            val clean = decoded.copy(card = decoded.card.copy(imagePath = null))
            Result.success(clean)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Malformed share payload: ${e.message ?: "invalid JSON"}"))
        }
    }
}
