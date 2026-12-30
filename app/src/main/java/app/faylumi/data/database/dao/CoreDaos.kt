package app.faylumi.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import app.faylumi.data.database.entities.CategoryEntity
import app.faylumi.data.database.entities.ChecklistItemEntity
import app.faylumi.data.database.entities.LifeCardEntity
import app.faylumi.data.database.entities.LifeCardSectionEntity
import app.faylumi.data.database.entities.NoteEntity
import app.faylumi.data.database.entities.ReminderEntity
import app.faylumi.data.database.entities.RoutineEntity
import app.faylumi.data.database.entities.RoutineStepEntity
import app.faylumi.data.database.entities.TagEntity
import app.faylumi.data.database.entities.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Delete
    suspend fun delete(category: CategoryEntity)
}

@Dao
interface TagDao {
    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun observeAll(): Flow<List<TagEntity>>

    @Query("SELECT * FROM tags ORDER BY name ASC")
    suspend fun getAll(): List<TagEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(tag: TagEntity)
}

@Dao
interface LifeCardDao {
    @Query("SELECT * FROM life_cards WHERE isArchived = 0 AND isTemplate = 0 ORDER BY isPinned DESC, isFavorite DESC, updatedAt DESC")
    fun observeActive(): Flow<List<LifeCardEntity>>

    @Query("SELECT * FROM life_cards WHERE isArchived = 1 ORDER BY updatedAt DESC")
    fun observeArchived(): Flow<List<LifeCardEntity>>

    @Query("SELECT * FROM life_cards WHERE isPinned = 1 AND isArchived = 0 AND isTemplate = 0 ORDER BY updatedAt DESC")
    fun observePinned(): Flow<List<LifeCardEntity>>

    @Query("SELECT * FROM life_cards ORDER BY updatedAt DESC")
    suspend fun getAll(): List<LifeCardEntity>

    @Query("SELECT * FROM life_cards WHERE id = :id")
    fun observeById(id: String): Flow<LifeCardEntity?>

    @Query("SELECT * FROM life_cards WHERE id = :id")
    suspend fun getById(id: String): LifeCardEntity?

    @Query(
        "SELECT * FROM life_cards WHERE isArchived = 0 AND isTemplate = 0 AND " +
            "(title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%') " +
            "ORDER BY isFavorite DESC, updatedAt DESC"
    )
    suspend fun search(query: String): List<LifeCardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(card: LifeCardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<LifeCardEntity>)

    @Query("DELETE FROM life_cards WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM life_card_sections WHERE cardId = :cardId ORDER BY sortOrder ASC")
    fun observeSections(cardId: String): Flow<List<LifeCardSectionEntity>>

    @Query("SELECT * FROM life_card_sections WHERE cardId = :cardId ORDER BY sortOrder ASC")
    suspend fun getSections(cardId: String): List<LifeCardSectionEntity>

    @Query("SELECT * FROM life_card_sections ORDER BY cardId ASC, sortOrder ASC")
    suspend fun getAllSections(): List<LifeCardSectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSections(sections: List<LifeCardSectionEntity>)

    @Query("DELETE FROM life_card_sections WHERE cardId = :cardId")
    suspend fun deleteSectionsForCard(cardId: String)

    @Query("SELECT * FROM checklist_items WHERE cardId = :cardId ORDER BY sortOrder ASC")
    fun observeChecklist(cardId: String): Flow<List<ChecklistItemEntity>>

    @Query("SELECT * FROM checklist_items WHERE cardId = :cardId ORDER BY sortOrder ASC")
    suspend fun getChecklist(cardId: String): List<ChecklistItemEntity>

    @Query("SELECT * FROM checklist_items ORDER BY cardId ASC, sortOrder ASC")
    suspend fun getAllChecklistItems(): List<ChecklistItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChecklistItems(items: List<ChecklistItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChecklistItem(item: ChecklistItemEntity)

    @Query("DELETE FROM checklist_items WHERE cardId = :cardId")
    suspend fun deleteChecklistForCard(cardId: String)

    @Query("UPDATE checklist_items SET isChecked = :checked WHERE id = :itemId")
    suspend fun setChecklistChecked(itemId: String, checked: Boolean)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes WHERE isArchived = 0 ORDER BY isFavorite DESC, updatedAt DESC")
    fun observeActive(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE isArchived = 1 ORDER BY updatedAt DESC")
    fun observeArchived(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    suspend fun getAll(): List<NoteEntity>

    @Query(
        "SELECT * FROM notes WHERE isArchived = 0 AND " +
            "(title LIKE '%' || :query || '%' OR body LIKE '%' || :query || '%' OR tagsCsv LIKE '%' || :query || '%') " +
            "ORDER BY isFavorite DESC, updatedAt DESC"
    )
    suspend fun search(query: String): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<NoteEntity>)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, CASE WHEN dueDate IS NULL THEN 1 ELSE 0 END ASC, dueDate ASC, updatedAt DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    suspend fun getAll(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE dueDate = :isoDate AND isCompleted = 0 ORDER BY priority DESC")
    fun observeForDate(isoDate: String): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<TaskEntity>)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY isEnabled DESC, triggerAtEpochMs ASC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE isEnabled = 1 ORDER BY triggerAtEpochMs ASC")
    suspend fun getEnabled(): List<ReminderEntity>

    @Query("SELECT * FROM reminders ORDER BY triggerAtEpochMs ASC")
    suspend fun getAll(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getById(id: String): ReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(reminder: ReminderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reminders: List<ReminderEntity>)

    @Update
    suspend fun update(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines ORDER BY updatedAt DESC")
    suspend fun getAll(): List<RoutineEntity>

    @Query("SELECT * FROM routines WHERE id = :id")
    fun observeById(id: String): Flow<RoutineEntity?>

    @Query("SELECT * FROM routine_steps WHERE routineId = :routineId ORDER BY sortOrder ASC")
    fun observeSteps(routineId: String): Flow<List<RoutineStepEntity>>

    @Query("SELECT * FROM routine_steps WHERE routineId = :routineId ORDER BY sortOrder ASC")
    suspend fun getSteps(routineId: String): List<RoutineStepEntity>

    @Query("SELECT * FROM routine_steps ORDER BY routineId ASC, sortOrder ASC")
    suspend fun getAllSteps(): List<RoutineStepEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutine(routine: RoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllRoutines(routines: List<RoutineEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSteps(steps: List<RoutineStepEntity>)

    @Query("DELETE FROM routine_steps WHERE routineId = :routineId")
    suspend fun deleteStepsForRoutine(routineId: String)

    @Query("UPDATE routine_steps SET isCompleted = :completed WHERE id = :stepId")
    suspend fun setStepCompleted(stepId: String, completed: Boolean)

    @Query("UPDATE routine_steps SET isCompleted = 0 WHERE routineId = :routineId")
    suspend fun resetSteps(routineId: String)

    @Query("DELETE FROM routines WHERE id = :id")
    suspend fun deleteRoutineById(id: String)
}
