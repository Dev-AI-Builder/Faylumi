package app.faylumi.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.faylumi.data.database.entities.BudgetEntity
import app.faylumi.data.database.entities.ExpenseEntity
import app.faylumi.data.database.entities.FlashcardEntity
import app.faylumi.data.database.entities.HouseholdItemEntity
import app.faylumi.data.database.entities.IncomeEntity
import app.faylumi.data.database.entities.MaintenanceEntity
import app.faylumi.data.database.entities.QuizEntity
import app.faylumi.data.database.entities.QuizQuestionEntity
import app.faylumi.data.database.entities.SafetyContactEntity
import app.faylumi.data.database.entities.SafetyInfoEntity
import app.faylumi.data.database.entities.SavingsGoalEntity
import app.faylumi.data.database.entities.ShoppingListEntity
import app.faylumi.data.database.entities.ShoppingListItemEntity
import app.faylumi.data.database.entities.StudySessionEntity
import app.faylumi.data.database.entities.TemplateBlockEntity
import app.faylumi.data.database.entities.TemplateEntity
import app.faylumi.data.database.entities.TravelChecklistItemEntity
import app.faylumi.data.database.entities.TravelPlanEntity
import app.faylumi.data.database.entities.VocabularyEntity
import app.faylumi.data.database.entities.WarrantyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HouseholdDao {
    @Query("SELECT * FROM household_items ORDER BY name ASC")
    fun observeItems(): Flow<List<HouseholdItemEntity>>

    @Query("SELECT * FROM household_items")
    suspend fun getAllItems(): List<HouseholdItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: HouseholdItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllItems(items: List<HouseholdItemEntity>)

    @Query("DELETE FROM household_items WHERE id = :id")
    suspend fun deleteItem(id: String)

    @Query("SELECT * FROM warranties ORDER BY warrantyEndDate ASC")
    fun observeWarranties(): Flow<List<WarrantyEntity>>

    @Query("SELECT * FROM warranties")
    suspend fun getAllWarranties(): List<WarrantyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWarranty(warranty: WarrantyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllWarranties(warranties: List<WarrantyEntity>)

    @Query("DELETE FROM warranties WHERE id = :id")
    suspend fun deleteWarranty(id: String)

    @Query("SELECT * FROM maintenance_tasks ORDER BY CASE WHEN nextDueDate IS NULL THEN 1 ELSE 0 END ASC, nextDueDate ASC")
    fun observeMaintenance(): Flow<List<MaintenanceEntity>>

    @Query("SELECT * FROM maintenance_tasks")
    suspend fun getAllMaintenance(): List<MaintenanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMaintenance(task: MaintenanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMaintenance(tasks: List<MaintenanceEntity>)

    @Query("DELETE FROM maintenance_tasks WHERE id = :id")
    suspend fun deleteMaintenance(id: String)

    @Query("SELECT * FROM shopping_lists WHERE isArchived = 0 ORDER BY updatedAt DESC")
    fun observeShoppingLists(): Flow<List<ShoppingListEntity>>

    @Query("SELECT * FROM shopping_lists")
    suspend fun getAllShoppingLists(): List<ShoppingListEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShoppingList(list: ShoppingListEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllShoppingLists(lists: List<ShoppingListEntity>)

    @Query("DELETE FROM shopping_lists WHERE id = :id")
    suspend fun deleteShoppingList(id: String)

    @Query("SELECT * FROM shopping_list_items WHERE listId = :listId ORDER BY isPurchased ASC, name ASC")
    fun observeShoppingItems(listId: String): Flow<List<ShoppingListItemEntity>>

    @Query("SELECT * FROM shopping_list_items")
    suspend fun getAllShoppingItems(): List<ShoppingListItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShoppingItem(item: ShoppingListItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllShoppingItems(items: List<ShoppingListItemEntity>)

    @Query("UPDATE shopping_list_items SET isPurchased = :purchased WHERE id = :id")
    suspend fun setShoppingItemPurchased(id: String, purchased: Boolean)

    @Query("DELETE FROM shopping_list_items WHERE id = :id")
    suspend fun deleteShoppingItem(id: String)
}

@Dao
interface RecordsDao {
    @Query("SELECT * FROM expenses ORDER BY date DESC, createdAt DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses")
    suspend fun getAllExpenses(): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpense(expense: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllExpenses(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpense(id: String)

    @Query("SELECT * FROM income ORDER BY date DESC, createdAt DESC")
    fun observeIncome(): Flow<List<IncomeEntity>>

    @Query("SELECT * FROM income")
    suspend fun getAllIncome(): List<IncomeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIncome(income: IncomeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllIncome(income: List<IncomeEntity>)

    @Query("DELETE FROM income WHERE id = :id")
    suspend fun deleteIncome(id: String)

    @Query("SELECT * FROM budgets ORDER BY monthKey DESC, title ASC")
    fun observeBudgets(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets")
    suspend fun getAllBudgets(): List<BudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: BudgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllBudgets(budgets: List<BudgetEntity>)

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteBudget(id: String)

    @Query("SELECT * FROM savings_goals ORDER BY createdAt DESC")
    fun observeGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals")
    suspend fun getAllGoals(): List<SavingsGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGoal(goal: SavingsGoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllGoals(goals: List<SavingsGoalEntity>)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteGoal(id: String)
}

@Dao
interface LearningDao {
    @Query("SELECT * FROM flashcards ORDER BY createdAt DESC")
    fun observeFlashcards(): Flow<List<FlashcardEntity>>

    @Query("SELECT * FROM flashcards")
    suspend fun getAllFlashcards(): List<FlashcardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlashcard(card: FlashcardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllFlashcards(cards: List<FlashcardEntity>)

    @Query("DELETE FROM flashcards WHERE id = :id")
    suspend fun deleteFlashcard(id: String)

    @Query("SELECT * FROM quizzes ORDER BY createdAt DESC")
    fun observeQuizzes(): Flow<List<QuizEntity>>

    @Query("SELECT * FROM quizzes")
    suspend fun getAllQuizzes(): List<QuizEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuiz(quiz: QuizEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllQuizzes(quizzes: List<QuizEntity>)

    @Query("DELETE FROM quizzes WHERE id = :id")
    suspend fun deleteQuiz(id: String)

    @Query("SELECT * FROM quiz_questions WHERE quizId = :quizId")
    fun observeQuestions(quizId: String): Flow<List<QuizQuestionEntity>>

    @Query("SELECT * FROM quiz_questions")
    suspend fun getAllQuestions(): List<QuizQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestion(question: QuizQuestionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllQuestions(questions: List<QuizQuestionEntity>)

    @Query("DELETE FROM quiz_questions WHERE id = :id")
    suspend fun deleteQuestion(id: String)

    @Query("SELECT * FROM vocabulary ORDER BY word ASC")
    fun observeVocabulary(): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary")
    suspend fun getAllVocabulary(): List<VocabularyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVocabulary(entry: VocabularyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllVocabulary(entries: List<VocabularyEntity>)

    @Query("DELETE FROM vocabulary WHERE id = :id")
    suspend fun deleteVocabulary(id: String)

    @Query("SELECT * FROM study_sessions ORDER BY startTimeEpochMs DESC")
    fun observeStudySessions(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions")
    suspend fun getAllStudySessions(): List<StudySessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudySession(session: StudySessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllStudySessions(sessions: List<StudySessionEntity>)

    @Query("DELETE FROM study_sessions WHERE id = :id")
    suspend fun deleteStudySession(id: String)
}

@Dao
interface TravelDao {
    @Query("SELECT * FROM travel_plans ORDER BY createdAt DESC")
    fun observePlans(): Flow<List<TravelPlanEntity>>

    @Query("SELECT * FROM travel_plans")
    suspend fun getAllPlans(): List<TravelPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlan(plan: TravelPlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPlans(plans: List<TravelPlanEntity>)

    @Query("DELETE FROM travel_plans WHERE id = :id")
    suspend fun deletePlan(id: String)

    @Query("SELECT * FROM travel_checklist_items WHERE planId = :planId ORDER BY itemGroup ASC, isChecked ASC")
    fun observeChecklist(planId: String): Flow<List<TravelChecklistItemEntity>>

    @Query("SELECT * FROM travel_checklist_items")
    suspend fun getAllChecklistItems(): List<TravelChecklistItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChecklistItem(item: TravelChecklistItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllChecklistItems(items: List<TravelChecklistItemEntity>)

    @Query("UPDATE travel_checklist_items SET isChecked = :checked WHERE id = :id")
    suspend fun setChecked(id: String, checked: Boolean)

    @Query("DELETE FROM travel_checklist_items WHERE id = :id")
    suspend fun deleteChecklistItem(id: String)
}

@Dao
interface SafetyDao {
    @Query("SELECT * FROM safety_contacts ORDER BY isHousehold DESC, name ASC")
    fun observeContacts(): Flow<List<SafetyContactEntity>>

    @Query("SELECT * FROM safety_contacts")
    suspend fun getAllContacts(): List<SafetyContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContact(contact: SafetyContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllContacts(contacts: List<SafetyContactEntity>)

    @Query("DELETE FROM safety_contacts WHERE id = :id")
    suspend fun deleteContact(id: String)

    @Query("SELECT * FROM safety_info ORDER BY updatedAt DESC")
    fun observeInfo(): Flow<List<SafetyInfoEntity>>

    @Query("SELECT * FROM safety_info")
    suspend fun getAllInfo(): List<SafetyInfoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInfo(info: SafetyInfoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllInfo(info: List<SafetyInfoEntity>)

    @Query("DELETE FROM safety_info WHERE id = :id")
    suspend fun deleteInfo(id: String)
}

@Dao
interface TemplateDao {
    @Query("SELECT * FROM templates ORDER BY isBuiltIn DESC, title ASC")
    fun observeTemplates(): Flow<List<TemplateEntity>>

    @Query("SELECT * FROM templates ORDER BY isBuiltIn DESC, title ASC")
    suspend fun getAllTemplates(): List<TemplateEntity>

    @Query("SELECT * FROM template_blocks WHERE templateId = :templateId ORDER BY sortOrder ASC")
    fun observeBlocks(templateId: String): Flow<List<TemplateBlockEntity>>

    @Query("SELECT * FROM template_blocks WHERE templateId = :templateId ORDER BY sortOrder ASC")
    suspend fun getBlocks(templateId: String): List<TemplateBlockEntity>

    @Query("SELECT * FROM template_blocks ORDER BY templateId ASC, sortOrder ASC")
    suspend fun getAllBlocks(): List<TemplateBlockEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTemplate(template: TemplateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTemplates(templates: List<TemplateEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTemplateIfAbsent(template: TemplateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBlocks(blocks: List<TemplateBlockEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBlocksIfAbsent(blocks: List<TemplateBlockEntity>)

    @Query("DELETE FROM template_blocks WHERE templateId = :templateId")
    suspend fun deleteBlocksForTemplate(templateId: String)

    @Query("DELETE FROM templates WHERE id = :id")
    suspend fun deleteTemplate(id: String)
}
