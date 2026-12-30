package app.faylumi.domain.usecase

import androidx.room.withTransaction
import app.faylumi.data.database.FaylumiDatabase
import app.faylumi.data.database.entities.BudgetEntity
import app.faylumi.data.database.entities.CategoryEntity
import app.faylumi.data.database.entities.ChecklistItemEntity
import app.faylumi.data.database.entities.ExpenseEntity
import app.faylumi.data.database.entities.FlashcardEntity
import app.faylumi.data.database.entities.HouseholdItemEntity
import app.faylumi.data.database.entities.IncomeEntity
import app.faylumi.data.database.entities.LifeCardEntity
import app.faylumi.data.database.entities.LifeCardSectionEntity
import app.faylumi.data.database.entities.MaintenanceEntity
import app.faylumi.data.database.entities.NoteEntity
import app.faylumi.data.database.entities.QuizEntity
import app.faylumi.data.database.entities.QuizQuestionEntity
import app.faylumi.data.database.entities.ReminderEntity
import app.faylumi.data.database.entities.RoutineEntity
import app.faylumi.data.database.entities.RoutineStepEntity
import app.faylumi.data.database.entities.SafetyContactEntity
import app.faylumi.data.database.entities.SafetyInfoEntity
import app.faylumi.data.database.entities.SavingsGoalEntity
import app.faylumi.data.database.entities.ShoppingListEntity
import app.faylumi.data.database.entities.ShoppingListItemEntity
import app.faylumi.data.database.entities.StudySessionEntity
import app.faylumi.data.database.entities.TaskEntity
import app.faylumi.data.database.entities.TemplateBlockEntity
import app.faylumi.data.database.entities.TemplateEntity
import app.faylumi.data.database.entities.TravelChecklistItemEntity
import app.faylumi.data.database.entities.TravelPlanEntity
import app.faylumi.data.database.entities.VocabularyEntity
import app.faylumi.data.database.entities.WarrantyEntity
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
    val routineSteps: List<RoutineStepEntity> = emptyList(),
    // Full portable everyday module tables (default empty for v1 backward compatibility)
    val householdItems: List<HouseholdItemEntity> = emptyList(),
    val warranties: List<WarrantyEntity> = emptyList(),
    val maintenanceTasks: List<MaintenanceEntity> = emptyList(),
    val shoppingLists: List<ShoppingListEntity> = emptyList(),
    val shoppingListItems: List<ShoppingListItemEntity> = emptyList(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val income: List<IncomeEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val flashcards: List<FlashcardEntity> = emptyList(),
    val quizzes: List<QuizEntity> = emptyList(),
    val quizQuestions: List<QuizQuestionEntity> = emptyList(),
    val vocabulary: List<VocabularyEntity> = emptyList(),
    val studySessions: List<StudySessionEntity> = emptyList(),
    val travelPlans: List<TravelPlanEntity> = emptyList(),
    val travelChecklistItems: List<TravelChecklistItemEntity> = emptyList(),
    val safetyContacts: List<SafetyContactEntity> = emptyList(),
    val safetyInfo: List<SafetyInfoEntity> = emptyList(),
    val templates: List<TemplateEntity> = emptyList(),
    val templateBlocks: List<TemplateBlockEntity> = emptyList()
)

data class BackupPreview(
    val schemaVersion: Int,
    val exportedAtEpochMs: Long,
    val lifeCardCount: Int,
    val noteCount: Int,
    val taskCount: Int,
    val reminderCount: Int,
    val routineCount: Int,
    val everydayRecordCount: Int,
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
            routineSteps = db.routineDao().getAllSteps(),
            householdItems = db.householdDao().getAllItems(),
            warranties = db.householdDao().getAllWarranties(),
            maintenanceTasks = db.householdDao().getAllMaintenance(),
            shoppingLists = db.householdDao().getAllShoppingLists(),
            shoppingListItems = db.householdDao().getAllShoppingItems(),
            expenses = db.recordsDao().getAllExpenses(),
            income = db.recordsDao().getAllIncome(),
            budgets = db.recordsDao().getAllBudgets(),
            savingsGoals = db.recordsDao().getAllGoals(),
            flashcards = db.learningDao().getAllFlashcards(),
            quizzes = db.learningDao().getAllQuizzes(),
            quizQuestions = db.learningDao().getAllQuestions(),
            vocabulary = db.learningDao().getAllVocabulary(),
            studySessions = db.learningDao().getAllStudySessions(),
            travelPlans = db.travelDao().getAllPlans(),
            travelChecklistItems = db.travelDao().getAllChecklistItems(),
            safetyContacts = db.safetyDao().getAllContacts(),
            safetyInfo = db.safetyDao().getAllInfo(),
            templates = db.templateDao().getAllTemplates().filter { !it.isBuiltIn },
            templateBlocks = db.templateDao().getAllBlocks()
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
            val sanitizedCards = payload.lifeCards.mapNotNull { card ->
                if (card.id.isBlank() || card.title.isBlank()) null
                else card.copy(
                    imagePath = if (FaylumiLogic.isSafeRelativeFilename(card.imagePath)) card.imagePath else null
                )
            }
            val sanitizedHousehold = payload.householdItems.map { item ->
                item.copy(photoPath = if (FaylumiLogic.isSafeRelativeFilename(item.photoPath)) item.photoPath else null)
            }
            val sanitizedWarranties = payload.warranties.map { w ->
                w.copy(receiptPath = if (FaylumiLogic.isSafeRelativeFilename(w.receiptPath)) w.receiptPath else null)
            }
            val sanitizedMaintenance = payload.maintenanceTasks.map { m ->
                m.copy(attachmentPath = if (FaylumiLogic.isSafeRelativeFilename(m.attachmentPath)) m.attachmentPath else null)
            }
            val sanitizedTravel = payload.travelPlans.map { t ->
                t.copy(attachmentPath = if (FaylumiLogic.isSafeRelativeFilename(t.attachmentPath)) t.attachmentPath else null)
            }
            val sanitizedSafety = payload.safetyInfo.map { s ->
                s.copy(attachmentPath = if (FaylumiLogic.isSafeRelativeFilename(s.attachmentPath)) s.attachmentPath else null)
            }
            val sanitizedNotes = payload.notes.map { n ->
                n.copy(uriOrRef = if (FaylumiLogic.isSafeRelativeFilename(n.uriOrRef)) n.uriOrRef else null)
            }
            val sanitizedPayload = payload.copy(
                lifeCards = sanitizedCards,
                notes = sanitizedNotes,
                householdItems = sanitizedHousehold,
                warranties = sanitizedWarranties,
                maintenanceTasks = sanitizedMaintenance,
                travelPlans = sanitizedTravel,
                safetyInfo = sanitizedSafety
            )
            val everydayCount = sanitizedPayload.householdItems.size +
                sanitizedPayload.warranties.size +
                sanitizedPayload.maintenanceTasks.size +
                sanitizedPayload.shoppingLists.size +
                sanitizedPayload.expenses.size +
                sanitizedPayload.income.size +
                sanitizedPayload.budgets.size +
                sanitizedPayload.savingsGoals.size +
                sanitizedPayload.flashcards.size +
                sanitizedPayload.quizzes.size +
                sanitizedPayload.vocabulary.size +
                sanitizedPayload.studySessions.size +
                sanitizedPayload.travelPlans.size +
                sanitizedPayload.safetyContacts.size +
                sanitizedPayload.safetyInfo.size +
                sanitizedPayload.templates.size

            Result.success(
                BackupPreview(
                    schemaVersion = sanitizedPayload.schemaVersion,
                    exportedAtEpochMs = sanitizedPayload.exportedAtEpochMs,
                    lifeCardCount = sanitizedPayload.lifeCards.size,
                    noteCount = sanitizedPayload.notes.size,
                    taskCount = sanitizedPayload.tasks.size,
                    reminderCount = sanitizedPayload.reminders.size,
                    routineCount = sanitizedPayload.routines.size,
                    everydayRecordCount = everydayCount,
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

                db.householdDao().insertAllItems(payload.householdItems)
                db.householdDao().insertAllWarranties(payload.warranties)
                db.householdDao().insertAllMaintenance(payload.maintenanceTasks)
                db.householdDao().insertAllShoppingLists(payload.shoppingLists)
                db.householdDao().insertAllShoppingItems(payload.shoppingListItems)

                db.recordsDao().insertAllExpenses(payload.expenses)
                db.recordsDao().insertAllIncome(payload.income)
                db.recordsDao().insertAllBudgets(payload.budgets)
                db.recordsDao().insertAllGoals(payload.savingsGoals)

                db.learningDao().insertAllFlashcards(payload.flashcards)
                db.learningDao().insertAllQuizzes(payload.quizzes)
                db.learningDao().insertAllQuestions(payload.quizQuestions)
                db.learningDao().insertAllVocabulary(payload.vocabulary)
                db.learningDao().insertAllStudySessions(payload.studySessions)

                db.travelDao().insertAllPlans(payload.travelPlans)
                db.travelDao().insertAllChecklistItems(payload.travelChecklistItems)

                db.safetyDao().insertAllContacts(payload.safetyContacts)
                db.safetyDao().insertAllInfo(payload.safetyInfo)

                db.templateDao().insertAllTemplates(payload.templates)
                val validTplIds = db.templateDao().getAllTemplates().map { it.id }.toSet()
                db.templateDao().upsertBlocks(payload.templateBlocks.filter { it.templateId in validTplIds })

                count = payload.lifeCards.size + payload.notes.size + payload.tasks.size +
                    payload.reminders.size + payload.routines.size +
                    payload.householdItems.size + payload.warranties.size + payload.maintenanceTasks.size +
                    payload.shoppingLists.size + payload.expenses.size + payload.income.size +
                    payload.budgets.size + payload.savingsGoals.size + payload.flashcards.size +
                    payload.quizzes.size + payload.vocabulary.size + payload.studySessions.size +
                    payload.travelPlans.size + payload.safetyContacts.size + payload.safetyInfo.size +
                    payload.templates.size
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
            val clean = decoded.copy(card = decoded.card.copy(imagePath = null))
            Result.success(clean)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Malformed share payload: ${e.message ?: "invalid JSON"}"))
        }
    }
}
