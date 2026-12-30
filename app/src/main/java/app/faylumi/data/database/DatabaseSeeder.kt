package app.faylumi.data.database

import app.faylumi.data.database.entities.CategoryEntity
import app.faylumi.data.database.entities.TemplateBlockEntity
import app.faylumi.data.database.entities.TemplateEntity

/**
 * Seeds default categories and editable starter templates (Part 2 §10.4–10.5).
 * Never inserts fake user records into personal data tables.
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
            listOf("CHECKLIST" to "Export Faylumi JSON backup", "CHECKLIST" to "Check storage space", "CHECKLIST" to "Update apps")
        )
    )

    suspend fun seedIfNeeded(database: FaylumiDatabase) {
        database.categoryDao().insertAll(defaultCategories)
        val templateDao = database.templateDao()
        val now = 0L
        starterTemplates.forEach { seed ->
            templateDao.insertTemplateIfAbsent(
                TemplateEntity(
                    id = seed.id,
                    title = seed.title,
                    description = seed.description,
                    categoryName = seed.category,
                    coverColorHex = seed.colorHex,
                    isBuiltIn = true,
                    createdAt = now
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
}
