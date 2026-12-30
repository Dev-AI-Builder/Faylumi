package app.faylumi.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "household_items",
    indices = [Index(value = ["name"]), Index(value = ["location"])]
)
data class HouseholdItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String = "General",
    val quantity: Int = 1,
    val location: String = "",
    val purchaseDate: String? = null,
    val notes: String = "",
    val photoPath: String? = null,
    val createdAt: Long
)

@Serializable
@Entity(
    tableName = "warranties",
    indices = [Index(value = ["warrantyEndDate"]), Index(value = ["productName"])]
)
data class WarrantyEntity(
    @PrimaryKey val id: String,
    val productName: String,
    val purchaseDate: String? = null,
    val warrantyEndDate: String,
    val store: String = "",
    val receiptPath: String? = null,
    val notes: String = "",
    val createdAt: Long
)

@Serializable
@Entity(
    tableName = "maintenance_tasks",
    indices = [Index(value = ["nextDueDate"])]
)
data class MaintenanceEntity(
    @PrimaryKey val id: String,
    val title: String,
    val recurrenceRule: String = "MONTHLY",
    val nextDueDate: String? = null,
    val lastCompletedAt: Long? = null,
    val completionCount: Int = 0,
    val notes: String = "",
    val attachmentPath: String? = null,
    val createdAt: Long
)

@Serializable
@Entity(tableName = "shopping_lists")
data class ShoppingListEntity(
    @PrimaryKey val id: String,
    val title: String,
    val isArchived: Boolean = false,
    val updatedAt: Long
)

@Serializable
@Entity(
    tableName = "shopping_list_items",
    foreignKeys = [
        ForeignKey(
            entity = ShoppingListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["listId"]), Index(value = ["isPurchased"])]
)
data class ShoppingListItemEntity(
    @PrimaryKey val id: String,
    val listId: String,
    val name: String,
    val quantity: String = "1",
    val category: String = "General",
    val isPurchased: Boolean = false,
    val notes: String = ""
)

@Serializable
@Entity(
    tableName = "expenses",
    indices = [Index(value = ["date"]), Index(value = ["category"])]
)
data class ExpenseEntity(
    @PrimaryKey val id: String,
    /** Stored in minor currency units (e.g., paise or cents) to avoid float rounding bugs. */
    val amountMinor: Long,
    val currencyCode: String = "INR",
    val description: String,
    val category: String = "General",
    /** ISO-8601 yyyy-MM-dd */
    val date: String,
    val notes: String = "",
    val createdAt: Long
)

@Serializable
@Entity(
    tableName = "income",
    indices = [Index(value = ["date"])]
)
data class IncomeEntity(
    @PrimaryKey val id: String,
    val amountMinor: Long,
    val currencyCode: String = "INR",
    val description: String,
    val category: String = "Income",
    val date: String,
    val createdAt: Long
)

@Serializable
@Entity(
    tableName = "budgets",
    indices = [Index(value = ["monthKey"])]
)
data class BudgetEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String? = null,
    /** yyyy-MM */
    val monthKey: String,
    val limitMinor: Long,
    val currencyCode: String = "INR"
)

@Serializable
@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey val id: String,
    val title: String,
    val targetMinor: Long,
    val currentMinor: Long = 0L,
    val currencyCode: String = "INR",
    val targetDate: String? = null,
    val createdAt: Long
)

@Serializable
@Entity(
    tableName = "flashcards",
    indices = [Index(value = ["category"])]
)
data class FlashcardEntity(
    @PrimaryKey val id: String,
    val question: String,
    val answer: String,
    val category: String = "General",
    val tagsCsv: String = "",
    val createdAt: Long
)

@Serializable
@Entity(tableName = "quizzes")
data class QuizEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String = "General",
    val lastScore: Int? = null,
    val lastTotal: Int? = null,
    val createdAt: Long
)

@Serializable
@Entity(
    tableName = "quiz_questions",
    foreignKeys = [
        ForeignKey(
            entity = QuizEntity::class,
            parentColumns = ["id"],
            childColumns = ["quizId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["quizId"])]
)
data class QuizQuestionEntity(
    @PrimaryKey val id: String,
    val quizId: String,
    val prompt: String,
    /** MCQ or TRUE_FALSE */
    val questionType: String = "MCQ",
    /** Pipe-separated options string (simple, validated on write/read) */
    val optionsCsv: String,
    val correctIndex: Int
)

@Serializable
@Entity(
    tableName = "vocabulary",
    indices = [Index(value = ["word"])]
)
data class VocabularyEntity(
    @PrimaryKey val id: String,
    val word: String,
    val meaning: String,
    val example: String = "",
    val category: String = "General",
    val createdAt: Long
)

@Serializable
@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subject: String = "",
    val startTimeEpochMs: Long,
    val durationMinutes: Int = 30,
    val notes: String = ""
)

@Serializable
@Entity(tableName = "travel_plans")
data class TravelPlanEntity(
    @PrimaryKey val id: String,
    val title: String,
    val destination: String = "",
    val startDate: String? = null,
    val endDate: String? = null,
    val itineraryNotes: String = "",
    val reservationNotes: String = "",
    val personalNotes: String = "",
    val attachmentPath: String? = null,
    val createdAt: Long
)

@Serializable
@Entity(
    tableName = "travel_checklist_items",
    foreignKeys = [
        ForeignKey(
            entity = TravelPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["planId"])]
)
data class TravelChecklistItemEntity(
    @PrimaryKey val id: String,
    val planId: String,
    val text: String,
    /** PACKING, DOCUMENT, TASK */
    val itemGroup: String = "PACKING",
    val isChecked: Boolean = false
)

@Serializable
@Entity(tableName = "safety_contacts")
data class SafetyContactEntity(
    @PrimaryKey val id: String,
    val name: String,
    val relationship: String = "",
    val phone: String,
    val notes: String = "",
    val isHousehold: Boolean = false
)

@Serializable
@Entity(tableName = "safety_info")
data class SafetyInfoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    /** INFO, INSTRUCTION, CHECKLIST */
    val infoType: String = "INFO",
    val isSensitive: Boolean = false,
    val attachmentPath: String? = null,
    val updatedAt: Long
)

@Serializable
@Entity(tableName = "templates")
data class TemplateEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String = "",
    val categoryName: String = "Personal",
    val coverColorHex: String = "#55B9A7",
    val isBuiltIn: Boolean = false,
    val createdAt: Long
)

@Serializable
@Entity(
    tableName = "template_blocks",
    foreignKeys = [
        ForeignKey(
            entity = TemplateEntity::class,
            parentColumns = ["id"],
            childColumns = ["templateId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["templateId"]), Index(value = ["sortOrder"])]
)
data class TemplateBlockEntity(
    @PrimaryKey val id: String,
    val templateId: String,
    /** TEXT, HEADING, CHECKBOX, CHECKLIST, NUMBERED, DATE, IMAGE, NOTE, REMINDER, DIVIDER */
    val blockType: String,
    val label: String,
    val defaultValue: String = "",
    val sortOrder: Int = 0
)
