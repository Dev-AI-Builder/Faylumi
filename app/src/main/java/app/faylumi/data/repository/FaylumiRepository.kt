package app.faylumi.data.repository

import app.faylumi.core.notifications.ReminderScheduler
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
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Unified local-only repository wrapping Room DAOs and ReminderScheduler.
 * Every write runs off the main thread via Dispatchers.IO.
 */
class FaylumiRepository(
    val database: FaylumiDatabase,
    private val reminderScheduler: ReminderScheduler
) {
    // Categories
    fun observeCategories(): Flow<List<CategoryEntity>> = database.categoryDao().observeAll()
    suspend fun addCustomCategory(name: String, colorHex: String = "#55B9A7") = withContext(Dispatchers.IO) {
        val clean = name.trim()
        if (clean.isNotEmpty()) {
            database.categoryDao().insert(
                CategoryEntity(id = UUID.randomUUID().toString(), name = clean, colorHex = colorHex, isCustom = true, sortOrder = 50)
            )
        }
    }

    // Life Cards
    fun observeActiveCards(): Flow<List<LifeCardEntity>> = database.lifeCardDao().observeActive()
    fun observeArchivedCards(): Flow<List<LifeCardEntity>> = database.lifeCardDao().observeArchived()
    fun observePinnedCards(): Flow<List<LifeCardEntity>> = database.lifeCardDao().observePinned()
    fun observeCard(id: String): Flow<LifeCardEntity?> = database.lifeCardDao().observeById(id)
    fun observeSections(cardId: String): Flow<List<LifeCardSectionEntity>> = database.lifeCardDao().observeSections(cardId)
    fun observeChecklist(cardId: String): Flow<List<ChecklistItemEntity>> = database.lifeCardDao().observeChecklist(cardId)

    suspend fun saveLifeCard(
        card: LifeCardEntity,
        sections: List<LifeCardSectionEntity>,
        checklist: List<ChecklistItemEntity>
    ) = withContext(Dispatchers.IO) {
        database.withTransaction {
            val dao = database.lifeCardDao()
            dao.upsert(card.copy(updatedAt = System.currentTimeMillis()))
            dao.deleteSectionsForCard(card.id)
            dao.upsertSections(sections.mapIndexed { idx, s -> s.copy(cardId = card.id, sortOrder = idx) })
            dao.deleteChecklistForCard(card.id)
            dao.upsertChecklistItems(checklist.mapIndexed { idx, c -> c.copy(cardId = card.id, sortOrder = idx) })
        }
    }

    suspend fun toggleCardFavorite(card: LifeCardEntity) = withContext(Dispatchers.IO) {
        database.lifeCardDao().upsert(card.copy(isFavorite = !card.isFavorite, updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleCardPinned(card: LifeCardEntity) = withContext(Dispatchers.IO) {
        database.lifeCardDao().upsert(card.copy(isPinned = !card.isPinned, updatedAt = System.currentTimeMillis()))
    }

    suspend fun setCardArchived(card: LifeCardEntity, archived: Boolean) = withContext(Dispatchers.IO) {
        database.lifeCardDao().upsert(card.copy(isArchived = archived, updatedAt = System.currentTimeMillis()))
    }

    suspend fun duplicateLifeCard(cardId: String): String? = withContext(Dispatchers.IO) {
        val dao = database.lifeCardDao()
        val orig = dao.getById(cardId) ?: return@withContext null
        val newId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        database.withTransaction {
            dao.upsert(orig.copy(id = newId, title = "${orig.title} (Copy)", isPinned = false, isArchived = false, createdAt = now, updatedAt = now))
            val sections = dao.getSections(cardId).map { it.copy(id = UUID.randomUUID().toString(), cardId = newId) }
            val checks = dao.getChecklist(cardId).map { it.copy(id = UUID.randomUUID().toString(), cardId = newId, isChecked = false) }
            dao.upsertSections(sections)
            dao.upsertChecklistItems(checks)
        }
        newId
    }

    suspend fun createCardFromTemplate(templateId: String): String? = withContext(Dispatchers.IO) {
        val tplDao = database.templateDao()
        val tpl = tplDao.getAllTemplates().firstOrNull { it.id == templateId } ?: return@withContext null
        val blocks = tplDao.getBlocks(templateId)
        val categories = database.categoryDao().getAll()
        val matchedCat = categories.firstOrNull { it.name.equals(tpl.categoryName, ignoreCase = true) }
        val cardId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val sections = mutableListOf<LifeCardSectionEntity>()
        val checks = mutableListOf<ChecklistItemEntity>()
        blocks.forEachIndexed { idx, b ->
            when (b.blockType) {
                "CHECKBOX", "CHECKLIST" -> checks.add(
                    ChecklistItemEntity(UUID.randomUUID().toString(), cardId, b.label, false, checks.size)
                )
                else -> sections.add(
                    LifeCardSectionEntity(UUID.randomUUID().toString(), cardId, b.blockType, b.label, b.defaultValue, idx)
                )
            }
        }
        saveLifeCard(
            card = LifeCardEntity(
                id = cardId,
                title = tpl.title,
                description = tpl.description,
                categoryId = matchedCat?.id,
                coverColorHex = tpl.coverColorHex,
                createdAt = now,
                updatedAt = now
            ),
            sections = sections,
            checklist = checks
        )
        cardId
    }

    suspend fun toggleChecklistItem(itemId: String, checked: Boolean) = withContext(Dispatchers.IO) {
        database.lifeCardDao().setChecklistChecked(itemId, checked)
    }

    suspend fun deleteCard(cardId: String) = withContext(Dispatchers.IO) {
        database.lifeCardDao().deleteById(cardId)
    }

    // Notes & Library
    fun observeActiveNotes(): Flow<List<NoteEntity>> = database.noteDao().observeActive()
    fun observeArchivedNotes(): Flow<List<NoteEntity>> = database.noteDao().observeArchived()
    suspend fun saveNote(note: NoteEntity) = withContext(Dispatchers.IO) {
        database.noteDao().upsert(note.copy(updatedAt = System.currentTimeMillis()))
    }
    suspend fun deleteNote(id: String) = withContext(Dispatchers.IO) { database.noteDao().deleteById(id) }

    // Tasks
    fun observeTasks(): Flow<List<TaskEntity>> = database.taskDao().observeAll()
    suspend fun saveTask(task: TaskEntity) = withContext(Dispatchers.IO) {
        database.taskDao().upsert(task.copy(updatedAt = System.currentTimeMillis()))
    }
    suspend fun toggleTask(task: TaskEntity) = withContext(Dispatchers.IO) {
        val completed = !task.isCompleted
        database.taskDao().upsert(
            task.copy(
                isCompleted = completed,
                completedAt = if (completed) System.currentTimeMillis() else null,
                updatedAt = System.currentTimeMillis()
            )
        )
    }
    suspend fun deleteTask(id: String) = withContext(Dispatchers.IO) { database.taskDao().deleteById(id) }

    // Reminders
    fun observeReminders(): Flow<List<ReminderEntity>> = database.reminderDao().observeAll()
    suspend fun saveReminder(reminder: ReminderEntity) = withContext(Dispatchers.IO) {
        database.reminderDao().upsert(reminder)
        reminderScheduler.schedule(reminder)
    }
    suspend fun toggleReminder(reminder: ReminderEntity) = withContext(Dispatchers.IO) {
        val updated = reminder.copy(isEnabled = !reminder.isEnabled)
        database.reminderDao().upsert(updated)
        reminderScheduler.schedule(updated)
    }
    suspend fun deleteReminder(id: String) = withContext(Dispatchers.IO) {
        reminderScheduler.cancel(id)
        database.reminderDao().deleteById(id)
    }

    // Routines
    fun observeRoutines(): Flow<List<RoutineEntity>> = database.routineDao().observeAll()
    fun observeRoutineSteps(routineId: String): Flow<List<RoutineStepEntity>> = database.routineDao().observeSteps(routineId)
    suspend fun saveRoutine(routine: RoutineEntity, steps: List<RoutineStepEntity>) = withContext(Dispatchers.IO) {
        database.withTransaction {
            database.routineDao().upsertRoutine(routine.copy(updatedAt = System.currentTimeMillis()))
            database.routineDao().deleteStepsForRoutine(routine.id)
            database.routineDao().upsertSteps(steps.mapIndexed { idx, s -> s.copy(routineId = routine.id, sortOrder = idx) })
        }
    }
    suspend fun setRoutineStepCompleted(stepId: String, completed: Boolean) = withContext(Dispatchers.IO) {
        database.routineDao().setStepCompleted(stepId, completed)
    }
    suspend fun resetRoutine(routineId: String) = withContext(Dispatchers.IO) {
        database.routineDao().resetSteps(routineId)
    }
    suspend fun deleteRoutine(id: String) = withContext(Dispatchers.IO) { database.routineDao().deleteRoutineById(id) }

    // Household
    fun observeHouseholdItems(): Flow<List<HouseholdItemEntity>> = database.householdDao().observeItems()
    suspend fun saveHouseholdItem(item: HouseholdItemEntity) = withContext(Dispatchers.IO) { database.householdDao().upsertItem(item) }
    suspend fun deleteHouseholdItem(id: String) = withContext(Dispatchers.IO) { database.householdDao().deleteItem(id) }

    fun observeWarranties(): Flow<List<WarrantyEntity>> = database.householdDao().observeWarranties()
    suspend fun saveWarranty(w: WarrantyEntity) = withContext(Dispatchers.IO) { database.householdDao().upsertWarranty(w) }
    suspend fun deleteWarranty(id: String) = withContext(Dispatchers.IO) { database.householdDao().deleteWarranty(id) }

    fun observeMaintenance(): Flow<List<MaintenanceEntity>> = database.householdDao().observeMaintenance()
    suspend fun saveMaintenance(m: MaintenanceEntity) = withContext(Dispatchers.IO) { database.householdDao().upsertMaintenance(m) }
    suspend fun deleteMaintenance(id: String) = withContext(Dispatchers.IO) { database.householdDao().deleteMaintenance(id) }

    fun observeShoppingLists(): Flow<List<ShoppingListEntity>> = database.householdDao().observeShoppingLists()
    suspend fun saveShoppingList(l: ShoppingListEntity) = withContext(Dispatchers.IO) { database.householdDao().upsertShoppingList(l) }
    suspend fun deleteShoppingList(id: String) = withContext(Dispatchers.IO) { database.householdDao().deleteShoppingList(id) }
    fun observeShoppingItems(listId: String): Flow<List<ShoppingListItemEntity>> = database.householdDao().observeShoppingItems(listId)
    suspend fun saveShoppingItem(i: ShoppingListItemEntity) = withContext(Dispatchers.IO) { database.householdDao().upsertShoppingItem(i) }
    suspend fun toggleShoppingItem(id: String, purchased: Boolean) = withContext(Dispatchers.IO) { database.householdDao().setShoppingItemPurchased(id, purchased) }
    suspend fun deleteShoppingItem(id: String) = withContext(Dispatchers.IO) { database.householdDao().deleteShoppingItem(id) }

    // Personal Records
    fun observeExpenses(): Flow<List<ExpenseEntity>> = database.recordsDao().observeExpenses()
    suspend fun saveExpense(e: ExpenseEntity) = withContext(Dispatchers.IO) { database.recordsDao().upsertExpense(e) }
    suspend fun deleteExpense(id: String) = withContext(Dispatchers.IO) { database.recordsDao().deleteExpense(id) }

    fun observeIncome(): Flow<List<IncomeEntity>> = database.recordsDao().observeIncome()
    suspend fun saveIncome(i: IncomeEntity) = withContext(Dispatchers.IO) { database.recordsDao().upsertIncome(i) }
    suspend fun deleteIncome(id: String) = withContext(Dispatchers.IO) { database.recordsDao().deleteIncome(id) }

    fun observeBudgets(): Flow<List<BudgetEntity>> = database.recordsDao().observeBudgets()
    suspend fun saveBudget(b: BudgetEntity) = withContext(Dispatchers.IO) { database.recordsDao().upsertBudget(b) }
    suspend fun deleteBudget(id: String) = withContext(Dispatchers.IO) { database.recordsDao().deleteBudget(id) }

    fun observeGoals(): Flow<List<SavingsGoalEntity>> = database.recordsDao().observeGoals()
    suspend fun saveGoal(g: SavingsGoalEntity) = withContext(Dispatchers.IO) { database.recordsDao().upsertGoal(g) }
    suspend fun deleteGoal(id: String) = withContext(Dispatchers.IO) { database.recordsDao().deleteGoal(id) }

    // Learning
    fun observeFlashcards(): Flow<List<FlashcardEntity>> = database.learningDao().observeFlashcards()
    suspend fun saveFlashcard(c: FlashcardEntity) = withContext(Dispatchers.IO) { database.learningDao().upsertFlashcard(c) }
    suspend fun deleteFlashcard(id: String) = withContext(Dispatchers.IO) { database.learningDao().deleteFlashcard(id) }

    fun observeQuizzes(): Flow<List<QuizEntity>> = database.learningDao().observeQuizzes()
    suspend fun saveQuiz(q: QuizEntity) = withContext(Dispatchers.IO) { database.learningDao().upsertQuiz(q) }
    suspend fun deleteQuiz(id: String) = withContext(Dispatchers.IO) { database.learningDao().deleteQuiz(id) }
    fun observeQuizQuestions(quizId: String): Flow<List<QuizQuestionEntity>> = database.learningDao().observeQuestions(quizId)
    suspend fun saveQuizQuestion(q: QuizQuestionEntity) = withContext(Dispatchers.IO) { database.learningDao().upsertQuestion(q) }
    suspend fun deleteQuizQuestion(id: String) = withContext(Dispatchers.IO) { database.learningDao().deleteQuestion(id) }

    fun observeVocabulary(): Flow<List<VocabularyEntity>> = database.learningDao().observeVocabulary()
    suspend fun saveVocabulary(v: VocabularyEntity) = withContext(Dispatchers.IO) { database.learningDao().upsertVocabulary(v) }
    suspend fun deleteVocabulary(id: String) = withContext(Dispatchers.IO) { database.learningDao().deleteVocabulary(id) }

    fun observeStudySessions(): Flow<List<StudySessionEntity>> = database.learningDao().observeStudySessions()
    suspend fun saveStudySession(s: StudySessionEntity) = withContext(Dispatchers.IO) { database.learningDao().upsertStudySession(s) }
    suspend fun deleteStudySession(id: String) = withContext(Dispatchers.IO) { database.learningDao().deleteStudySession(id) }

    // Travel
    fun observeTravelPlans(): Flow<List<TravelPlanEntity>> = database.travelDao().observePlans()
    suspend fun saveTravelPlan(p: TravelPlanEntity) = withContext(Dispatchers.IO) { database.travelDao().upsertPlan(p) }
    suspend fun deleteTravelPlan(id: String) = withContext(Dispatchers.IO) { database.travelDao().deletePlan(id) }
    fun observeTravelChecklist(planId: String): Flow<List<TravelChecklistItemEntity>> = database.travelDao().observeChecklist(planId)
    suspend fun saveTravelItem(i: TravelChecklistItemEntity) = withContext(Dispatchers.IO) { database.travelDao().upsertChecklistItem(i) }
    suspend fun toggleTravelItem(id: String, checked: Boolean) = withContext(Dispatchers.IO) { database.travelDao().setChecked(id, checked) }
    suspend fun deleteTravelItem(id: String) = withContext(Dispatchers.IO) { database.travelDao().deleteChecklistItem(id) }

    // Safety
    fun observeSafetyContacts(): Flow<List<SafetyContactEntity>> = database.safetyDao().observeContacts()
    suspend fun saveSafetyContact(c: SafetyContactEntity) = withContext(Dispatchers.IO) { database.safetyDao().upsertContact(c) }
    suspend fun deleteSafetyContact(id: String) = withContext(Dispatchers.IO) { database.safetyDao().deleteContact(id) }

    fun observeSafetyInfo(): Flow<List<SafetyInfoEntity>> = database.safetyDao().observeInfo()
    suspend fun saveSafetyInfo(i: SafetyInfoEntity) = withContext(Dispatchers.IO) { database.safetyDao().upsertInfo(i) }
    suspend fun deleteSafetyInfo(id: String) = withContext(Dispatchers.IO) { database.safetyDao().deleteInfo(id) }

    // Templates
    fun observeTemplates(): Flow<List<TemplateEntity>> = database.templateDao().observeTemplates()
    fun observeTemplateBlocks(templateId: String): Flow<List<TemplateBlockEntity>> = database.templateDao().observeBlocks(templateId)
    suspend fun saveTemplate(template: TemplateEntity, blocks: List<TemplateBlockEntity>) = withContext(Dispatchers.IO) {
        database.withTransaction {
            database.templateDao().upsertTemplate(template)
            database.templateDao().deleteBlocksForTemplate(template.id)
            database.templateDao().upsertBlocks(blocks.mapIndexed { idx, b -> b.copy(templateId = template.id, sortOrder = idx) })
        }
    }
    suspend fun deleteTemplate(id: String) = withContext(Dispatchers.IO) { database.templateDao().deleteTemplate(id) }

    // Clear all local user data (explicit confirmation in Settings!)
    suspend fun clearAllUserData() = withContext(Dispatchers.IO) {
        database.clearAllTables()
        app.faylumi.data.database.DatabaseSeeder.seedIfNeeded(database)
    }
}
