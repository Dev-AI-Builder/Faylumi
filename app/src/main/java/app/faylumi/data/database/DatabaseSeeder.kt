package app.faylumi.data.database

import app.faylumi.data.database.entities.CategoryEntity
import app.faylumi.data.database.entities.ChecklistItemEntity
import app.faylumi.data.database.entities.FlashcardEntity
import app.faylumi.data.database.entities.LifeCardEntity
import app.faylumi.data.database.entities.LifeCardSectionEntity
import app.faylumi.data.database.entities.MaintenanceEntity
import app.faylumi.data.database.entities.QuizEntity
import app.faylumi.data.database.entities.QuizQuestionEntity
import app.faylumi.data.database.entities.RoutineEntity
import app.faylumi.data.database.entities.RoutineStepEntity
import app.faylumi.data.database.entities.SafetyInfoEntity
import app.faylumi.data.database.entities.ShoppingListEntity
import app.faylumi.data.database.entities.ShoppingListItemEntity
import app.faylumi.data.database.entities.TaskEntity
import app.faylumi.data.database.entities.TemplateBlockEntity
import app.faylumi.data.database.entities.TemplateEntity
import app.faylumi.data.database.entities.VocabularyEntity
import java.time.LocalDate

/**
 * Seeds default categories, 9 editable templates, AND helpful pre-built starter items
 * once on first setup (gated by DataStore flag so deleted items stay deleted).
 * Never inserts fake phone numbers or fake personal financial records.
 */
object DatabaseSeeder {
    val defaultCategories = listOf(
        CategoryEntity("cat-personal", "Personal", "#55B9A7", false, 0),
        CategoryEntity("cat-home", "Home", "#F5B8A5", false, 1),
        CategoryEntity("cat-learning", "Learning", "#B8A9E8", false, 2),
        CategoryEntity("cat-work", "Work", "#55B9A7", false, 3),
        CategoryEntity("cat-travel", "Travel", "#F4D879", false, 4),
        CategoryEntity("cat-food", "Food", "#F5B8A5", false, 5),
        CategoryEntity("cat-health", "Health and Safety", "#2D7A6D", false, 6),
        CategoryEntity("cat-tech", "Technology", "#B8A9E8", false, 7),
        CategoryEntity("cat-other", "Other", "#62696A", false, 8)
    )

    private data class SeedTemplate(
        val id: String,
        val title: String,
        val description: String,
        val category: String,
        val colorHex: String,
        val blocks: List<Pair<String, String>>
    )

    private val starterTemplates = listOf(
        SeedTemplate(
            "tpl-daily-routine", "Daily routine", "Calm morning and evening checklist.", "Personal", "#55B9A7",
            listOf("HEADING" to "Morning", "CHECKLIST" to "Drink water", "CHECKLIST" to "Review today's top task", "HEADING" to "Evening", "CHECKLIST" to "Prepare tomorrow's essentials")
        ),
        SeedTemplate(
            "tpl-weekly-plan", "Weekly planning", "Review goals, errands, and reminders for the week.", "Work", "#B8A9E8",
            listOf("HEADING" to "Top priorities", "CHECKLIST" to "Priority 1", "CHECKLIST" to "Priority 2", "NOTE" to "Notes for this week")
        ),
        SeedTemplate(
            "tpl-shopping", "Shopping list", "Reusable grocery and essentials list.", "Food", "#F5B8A5",
            listOf("CHECKLIST" to "Fruits & vegetables", "CHECKLIST" to "Staples / grains", "CHECKLIST" to "Household items")
        ),
        SeedTemplate(
            "tpl-travel-packing", "Travel packing", "Pack essentials without forgetting documents.", "Travel", "#F4D879",
            listOf("HEADING" to "Documents", "CHECKLIST" to "ID / Passport / Tickets", "HEADING" to "Essentials", "CHECKLIST" to "Clothes", "CHECKLIST" to "Charger & power bank")
        ),
        SeedTemplate(
            "tpl-study-session", "Study session", "Plan focused practice and review.", "Learning", "#B8A9E8",
            listOf("TEXT" to "Topic to study", "NUMBERED" to "Read core concept", "NUMBERED" to "Practice examples", "NOTE" to "Summary in my own words")
        ),
        SeedTemplate(
            "tpl-home-cleaning", "Household cleaning", "Room-by-room cleaning checklist.", "Home", "#F5B8A5",
            listOf("CHECKLIST" to "Kitchen counters", "CHECKLIST" to "Sweep & mop floors", "CHECKLIST" to "Laundry")
        ),
        SeedTemplate(
            "tpl-project-plan", "Project planning", "Break any project into simple steps.", "Work", "#55B9A7",
            listOf("TEXT" to "Goal", "CHECKLIST" to "Define first milestone", "DATE" to "Target date", "NOTE" to "Risks or reminders")
        ),
        SeedTemplate(
            "tpl-recipe", "Cooking recipe", "Save ingredients and cooking steps.", "Food", "#F4D879",
            listOf("HEADING" to "Ingredients", "CHECKLIST" to "Main ingredient", "HEADING" to "Steps", "NUMBERED" to "Prep ingredients", "NUMBERED" to "Cook and taste")
        ),
        SeedTemplate(
            "tpl-device-maintenance", "Device maintenance", "Simple offline backup and cleanup steps.", "Technology", "#2D7A6D",
            listOf("CHECKLIST" to "Update Faylumi Drive backup", "CHECKLIST" to "Check storage space", "CHECKLIST" to "Update apps")
        )
    )

    suspend fun seedIfNeeded(database: FaylumiDatabase) {
        database.categoryDao().insertAll(defaultCategories)
        val templateDao = database.templateDao()
        starterTemplates.forEach { seed ->
            templateDao.insertTemplateIfAbsent(
                TemplateEntity(
                    id = seed.id,
                    title = seed.title,
                    description = seed.description,
                    categoryName = seed.category,
                    coverColorHex = seed.colorHex,
                    isBuiltIn = true,
                    createdAt = 0L
                )
            )
            val blocks = seed.blocks.mapIndexed { idx, (type, label) ->
                TemplateBlockEntity(
                    id = "${seed.id}-blk-$idx",
                    templateId = seed.id,
                    blockType = type,
                    label = label,
                    sortOrder = idx
                )
            }
            templateDao.insertBlocksIfAbsent(blocks)
        }
    }

    /**
     * One-time pre-built everyday starter pack so new users can explore immediately
     * without typing everything from scratch. Every item can be edited or deleted.
     */
    suspend fun seedPrebuiltStarterPack(database: FaylumiDatabase) {
        val now = System.currentTimeMillis()
        val today = LocalDate.now().toString()

        // 1. Ready-to-use Life Cards
        val starterCards = listOf(
            LifeCardEntity(
                id = "starter-card-morning",
                title = "Morning Routine",
                description = "A calm start to every day. Tap boxes as you go!",
                categoryId = "cat-personal",
                coverColorHex = "#55B9A7",
                notes = "Edit or delete this card anytime.",
                isPinned = true,
                isFavorite = true,
                createdAt = now,
                updatedAt = now
            ),
            LifeCardEntity(
                id = "starter-card-grocery",
                title = "Weekly Grocery Checklist",
                description = "Reusable kitchen and home shopping items.",
                categoryId = "cat-food",
                coverColorHex = "#F5B8A5",
                isPinned = true,
                createdAt = now,
                updatedAt = now - 1000
            ),
            LifeCardEntity(
                id = "starter-card-travel",
                title = "Travel Packing Essentials",
                description = "Keep IDs, clothes, and charger ready before leaving.",
                categoryId = "cat-travel",
                coverColorHex = "#F4D879",
                createdAt = now,
                updatedAt = now - 2000
            ),
            LifeCardEntity(
                id = "starter-card-backup",
                title = "Phone & Backup Setup",
                description = "Keep one safe copy of Faylumi in your Google Drive.",
                categoryId = "cat-tech",
                coverColorHex = "#B8A9E8",
                createdAt = now,
                updatedAt = now - 3000
            )
        )
        database.lifeCardDao().insertAll(starterCards)
        database.lifeCardDao().upsertChecklistItems(
            listOf(
                ChecklistItemEntity("sc-m1", "starter-card-morning", "Drink a glass of water", false, 0),
                ChecklistItemEntity("sc-m2", "starter-card-morning", "Freshen up & stretch", false, 1),
                ChecklistItemEntity("sc-m3", "starter-card-morning", "Check today's top task", false, 2),
                ChecklistItemEntity("sc-m4", "starter-card-morning", "Take keys, wallet & phone", false, 3),

                ChecklistItemEntity("sc-g1", "starter-card-grocery", "Fresh fruits & vegetables", false, 0),
                ChecklistItemEntity("sc-g2", "starter-card-grocery", "Milk / curd / eggs", false, 1),
                ChecklistItemEntity("sc-g3", "starter-card-grocery", "Rice, flour or bread", false, 2),
                ChecklistItemEntity("sc-g4", "starter-card-grocery", "Cooking oil & spices", false, 3),
                ChecklistItemEntity("sc-g5", "starter-card-grocery", "Soap & cleaning supplies", false, 4),

                ChecklistItemEntity("sc-t1", "starter-card-travel", "ID card / Passport / Tickets", false, 0),
                ChecklistItemEntity("sc-t2", "starter-card-travel", "Phone charger & power bank", false, 1),
                ChecklistItemEntity("sc-t3", "starter-card-travel", "Clothes & toiletries", false, 2),
                ChecklistItemEntity("sc-t4", "starter-card-travel", "Medicines & water bottle", false, 3),

                ChecklistItemEntity("sc-b1", "starter-card-backup", "Open More -> Backup & Data", false, 0),
                ChecklistItemEntity("sc-b2", "starter-card-backup", "Create single faylumi-backup.json in Drive", false, 1),
                ChecklistItemEntity("sc-b3", "starter-card-backup", "Update it once a week to stay safe", false, 2)
            )
        )
        database.lifeCardDao().upsertSections(
            listOf(
                LifeCardSectionEntity("ss-b1", "starter-card-backup", "NOTE", "Why single-file backup?", "Faylumi updates the exact same file every time so your Drive stays clean and easy to restore on a new phone.", 0)
            )
        )

        // 2. Ready-to-use Routines
        database.routineDao().insertAllRoutines(
            listOf(
                RoutineEntity("starter-rt-morning", "Morning Start", "Simple 4-step wake-up checklist", "cat-personal", null, null, now, now),
                RoutineEntity("starter-rt-night", "Night Reset", "Wind down calmly before sleep", "cat-personal", null, null, now, now - 1000)
            )
        )
        database.routineDao().upsertSteps(
            listOf(
                RoutineStepEntity("sr-m1", "starter-rt-morning", "Drink water", "", false, 0),
                RoutineStepEntity("sr-m2", "starter-rt-morning", "Freshen up", "", false, 1),
                RoutineStepEntity("sr-m3", "starter-rt-morning", "Eat a healthy breakfast", "", false, 2),
                RoutineStepEntity("sr-m4", "starter-rt-morning", "Review today's tasks", "", false, 3),
                RoutineStepEntity("sr-n1", "starter-rt-night", "Put keys & wallet in one place", "", false, 0),
                RoutineStepEntity("sr-n2", "starter-rt-night", "Plug in phone to charge", "", false, 1),
                RoutineStepEntity("sr-n3", "starter-rt-night", "Check door locks & gas knob", "", false, 2),
                RoutineStepEntity("sr-n4", "starter-rt-night", "Set alarm for tomorrow", "", false, 3)
            )
        )

        // 3. Gentle Starter Tasks
        database.taskDao().insertAll(
            listOf(
                TaskEntity("starter-task-1", "Tap a Life Card to try checklists", "You can edit or delete any starter item.", today, null, "LOW", "cat-personal", "starter-card-morning", false, null, now, now),
                TaskEntity("starter-task-2", "Link one backup file in Google Drive", "More -> Backup & Data", today, null, "MEDIUM", "cat-tech", "starter-card-backup", false, null, now, now),
                TaskEntity("starter-task-3", "Add your trusted family contacts", "More -> Safety & Contacts", null, null, "MEDIUM", "cat-health", null, false, null, now, now)
            )
        )

        // 4. Household Starter Shopping List & Maintenance
        database.householdDao().upsertShoppingList(ShoppingListEntity("starter-shop-1", "Home Essentials", false, now))
        database.householdDao().insertAllShoppingItems(
            listOf(
                ShoppingListItemEntity("sh-1", "starter-shop-1", "Milk", "1 L", "Dairy", false, ""),
                ShoppingListItemEntity("sh-2", "starter-shop-1", "Fresh vegetables", "1 kg", "Produce", false, ""),
                ShoppingListItemEntity("sh-3", "starter-shop-1", "Rice / Flour", "1 bag", "Grains", false, ""),
                ShoppingListItemEntity("sh-4", "starter-shop-1", "Cooking oil", "1 bottle", "Kitchen", false, ""),
                ShoppingListItemEntity("sh-5", "starter-shop-1", "Hand soap", "1 pack", "Home", false, "")
            )
        )
        database.householdDao().insertAllMaintenance(
            listOf(
                MaintenanceEntity("sm-1", "Water purifier filter check", "QUARTERLY", null, null, 0, "Attach service bill if helpful", null, now),
                MaintenanceEntity("sm-2", "AC / Fan dust cleaning", "MONTHLY", null, null, 0, "", null, now),
                MaintenanceEntity("sm-3", "Kitchen gas pipe safety check", "MONTHLY", null, null, 0, "", null, now)
            )
        )

        // 5. Learn & Practice Starter Pack (bilingual EN-HI + flashcards + quiz)
        database.learningDao().insertAllVocabulary(
            listOf(
                VocabularyEntity("sv-1", "Checklist", "जाँच सूची (A list of things to tick off)", "Pack using a travel checklist.", "Everyday", now),
                VocabularyEntity("sv-2", "Reminder", "स्मरण पत्र (A note so you do not forget)", "Set a reminder for evening walk.", "Everyday", now),
                VocabularyEntity("sv-3", "Warranty", "वारंटी (Guarantee paper for an item)", "Attach the receipt to your warranty.", "Home", now),
                VocabularyEntity("sv-4", "Backup", "सुरक्षित प्रति (Extra safe copy of your data)", "Keep one backup file in Drive.", "Tech", now),
                VocabularyEntity("sv-5", "Routine", "दिनचर्या (Daily repeatable steps)", "Follow your morning routine.", "Personal", now)
            )
        )
        database.learningDao().insertAllFlashcards(
            listOf(
                FlashcardEntity("sf-1", "Does Faylumi need internet to work?", "No! Faylumi works 100% offline on your phone.", "Faylumi", "basics", now),
                FlashcardEntity("sf-2", "Where can you attach a bill or warranty photo?", "Inside Life Cards, Household Items, Warranties, Maintenance, Notes, Travel, and Safety.", "Faylumi", "basics", now),
                FlashcardEntity("sf-3", "How do you keep Google Drive clean?", "Use one linked faylumi-backup.json file; Faylumi updates it in place.", "Faylumi", "backup", now)
            )
        )
        database.learningDao().upsertQuiz(QuizEntity("sq-1", "Faylumi Quick Tour", "Basics", null, null, now))
        database.learningDao().insertAllQuestions(
            listOf(
                QuizQuestionEntity("sqq-1", "sq-1", "Faylumi works offline without internet.", "TRUE_FALSE", "True|False", 0),
                QuizQuestionEntity("sqq-2", "sq-1", "You can attach receipts and photos to warranties.", "TRUE_FALSE", "True|False", 0),
                QuizQuestionEntity("sqq-3", "sq-1", "Faylumi automatically uploads data in the background.", "TRUE_FALSE", "True|False", 1)
            )
        )

        // 6. Safety Checklist Info (NO fake phone numbers!)
        database.safetyDao().upsertInfo(
            SafetyInfoEntity(
                id = "starter-safe-info",
                title = "Home Emergency Checklist",
                body = "1. Stay calm and move to a safe spot.\n2. Turn off gas or electricity only if safe.\n3. Take your important ID / document folder.\n4. Call a trusted family member or local emergency number.\n\nTip: You can attach a photo of key documents or insurance cards right here.",
                infoType = "CHECKLIST",
                isSensitive = false,
                attachmentPath = null,
                updatedAt = now
            )
        )
    }
}
