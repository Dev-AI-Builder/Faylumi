package app.faylumi.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import app.faylumi.data.database.dao.CategoryDao
import app.faylumi.data.database.dao.HouseholdDao
import app.faylumi.data.database.dao.LearningDao
import app.faylumi.data.database.dao.LifeCardDao
import app.faylumi.data.database.dao.NoteDao
import app.faylumi.data.database.dao.RecordsDao
import app.faylumi.data.database.dao.ReminderDao
import app.faylumi.data.database.dao.RoutineDao
import app.faylumi.data.database.dao.SafetyDao
import app.faylumi.data.database.dao.TagDao
import app.faylumi.data.database.dao.TaskDao
import app.faylumi.data.database.dao.TemplateDao
import app.faylumi.data.database.dao.TravelDao
import app.faylumi.data.database.entities.BudgetEntity
import app.faylumi.data.database.entities.CategoryEntity
import app.faylumi.data.database.entities.ChecklistItemEntity
import app.faylumi.data.database.entities.ExpenseEntity
import app.faylumi.data.database.entities.FlashcardEntity
import app.faylumi.data.database.entities.HouseholdItemEntity
import app.faylumi.data.database.entities.IncomeEntity
import app.faylumi.data.database.entities.LifeCardEntity
import app.faylumi.data.database.entities.LifeCardSectionEntity
import app.faylumi.data.database.entities.LifeCardTagCrossRef
import app.faylumi.data.database.entities.MaintenanceEntity
import app.faylumi.data.database.entities.NoteEntity
import app.faylumi.data.database.entities.NoteTagCrossRef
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
import app.faylumi.data.database.entities.TagEntity
import app.faylumi.data.database.entities.TaskEntity
import app.faylumi.data.database.entities.TemplateBlockEntity
import app.faylumi.data.database.entities.TemplateEntity
import app.faylumi.data.database.entities.TravelChecklistItemEntity
import app.faylumi.data.database.entities.TravelPlanEntity
import app.faylumi.data.database.entities.VocabularyEntity
import app.faylumi.data.database.entities.WarrantyEntity

@Database(
    entities = [
        CategoryEntity::class,
        TagEntity::class,
        LifeCardEntity::class,
        LifeCardSectionEntity::class,
        ChecklistItemEntity::class,
        LifeCardTagCrossRef::class,
        NoteEntity::class,
        NoteTagCrossRef::class,
        TaskEntity::class,
        ReminderEntity::class,
        RoutineEntity::class,
        RoutineStepEntity::class,
        HouseholdItemEntity::class,
        WarrantyEntity::class,
        MaintenanceEntity::class,
        ShoppingListEntity::class,
        ShoppingListItemEntity::class,
        ExpenseEntity::class,
        IncomeEntity::class,
        BudgetEntity::class,
        SavingsGoalEntity::class,
        FlashcardEntity::class,
        QuizEntity::class,
        QuizQuestionEntity::class,
        VocabularyEntity::class,
        StudySessionEntity::class,
        TravelPlanEntity::class,
        TravelChecklistItemEntity::class,
        SafetyContactEntity::class,
        SafetyInfoEntity::class,
        TemplateEntity::class,
        TemplateBlockEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class FaylumiDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun tagDao(): TagDao
    abstract fun lifeCardDao(): LifeCardDao
    abstract fun noteDao(): NoteDao
    abstract fun taskDao(): TaskDao
    abstract fun reminderDao(): ReminderDao
    abstract fun routineDao(): RoutineDao
    abstract fun householdDao(): HouseholdDao
    abstract fun recordsDao(): RecordsDao
    abstract fun learningDao(): LearningDao
    abstract fun travelDao(): TravelDao
    abstract fun safetyDao(): SafetyDao
    abstract fun templateDao(): TemplateDao

    companion object {
        const val DB_NAME = "faylumi.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE maintenance_tasks ADD COLUMN attachmentPath TEXT")
                db.execSQL("ALTER TABLE travel_plans ADD COLUMN attachmentPath TEXT")
                db.execSQL("ALTER TABLE safety_info ADD COLUMN attachmentPath TEXT")
            }
        }

        fun create(context: Context): FaylumiDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                FaylumiDatabase::class.java,
                DB_NAME
            )
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
