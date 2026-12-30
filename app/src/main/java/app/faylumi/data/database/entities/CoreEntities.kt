package app.faylumi.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "categories",
    indices = [Index(value = ["name"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorHex: String,
    val isCustom: Boolean = false,
    val sortOrder: Int = 0
)

@Serializable
@Entity(
    tableName = "tags",
    indices = [Index(value = ["name"], unique = true)]
)
data class TagEntity(
    @PrimaryKey val id: String,
    val name: String
)

@Serializable
@Entity(
    tableName = "life_cards",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["title"]),
        Index(value = ["categoryId"]),
        Index(value = ["isPinned"]),
        Index(value = ["isArchived"]),
        Index(value = ["updatedAt"])
    ]
)
data class LifeCardEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String = "",
    val categoryId: String? = null,
    val coverColorHex: String = "#55B9A7",
    val imagePath: String? = null,
    val notes: String = "",
    val eventDate: String? = null,
    val isFavorite: Boolean = false,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isTemplate: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
@Entity(
    tableName = "life_card_sections",
    foreignKeys = [
        ForeignKey(
            entity = LifeCardEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["cardId"]), Index(value = ["sortOrder"])]
)
data class LifeCardSectionEntity(
    @PrimaryKey val id: String,
    val cardId: String,
    /** TEXT, NUMBERED, NOTE, DATE, DIVIDER */
    val sectionType: String = "TEXT",
    val heading: String = "",
    val bodyText: String = "",
    val sortOrder: Int = 0
)

@Serializable
@Entity(
    tableName = "checklist_items",
    foreignKeys = [
        ForeignKey(
            entity = LifeCardEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["cardId"]), Index(value = ["sortOrder"])]
)
data class ChecklistItemEntity(
    @PrimaryKey val id: String,
    val cardId: String,
    val text: String,
    val isChecked: Boolean = false,
    val sortOrder: Int = 0
)

@Serializable
@Entity(
    tableName = "life_card_tags",
    primaryKeys = ["cardId", "tagId"],
    foreignKeys = [
        ForeignKey(
            entity = LifeCardEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tagId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["cardId"]), Index(value = ["tagId"])]
)
data class LifeCardTagCrossRef(
    val cardId: String,
    val tagId: String
)

@Serializable
@Entity(
    tableName = "notes",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["title"]),
        Index(value = ["categoryId"]),
        Index(value = ["noteType"]),
        Index(value = ["isArchived"]),
        Index(value = ["updatedAt"])
    ]
)
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String = "",
    /** NOTE, IDEA, BOOKMARK, DOC_REF, CARD_DRAFT */
    val noteType: String = "NOTE",
    val categoryId: String? = null,
    val uriOrRef: String? = null,
    val tagsCsv: String = "",
    val isFavorite: Boolean = false,
    val isArchived: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
@Entity(
    tableName = "note_tags",
    primaryKeys = ["noteId", "tagId"],
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["noteId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tagId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["noteId"]), Index(value = ["tagId"])]
)
data class NoteTagCrossRef(
    val noteId: String,
    val tagId: String
)

@Serializable
@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = LifeCardEntity::class,
            parentColumns = ["id"],
            childColumns = ["linkedCardId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["dueDate"]),
        Index(value = ["isCompleted"]),
        Index(value = ["categoryId"]),
        Index(value = ["linkedCardId"])
    ]
)
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String = "",
    /** ISO-8601 yyyy-MM-dd */
    val dueDate: String? = null,
    /** HH:mm optional */
    val dueTime: String? = null,
    /** LOW, MEDIUM, HIGH */
    val priority: String = "MEDIUM",
    val categoryId: String? = null,
    val linkedCardId: String? = null,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
@Entity(
    tableName = "reminders",
    indices = [Index(value = ["triggerAtEpochMs"]), Index(value = ["isEnabled"])]
)
data class ReminderEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String = "",
    val triggerAtEpochMs: Long,
    /** NONE, DAILY, WEEKLY, MONTHLY, YEARLY */
    val repeatRule: String = "NONE",
    val isEnabled: Boolean = true,
    val targetType: String? = null,
    val targetId: String? = null,
    val lastFiredAt: Long? = null,
    val createdAt: Long
)

@Serializable
@Entity(
    tableName = "routines",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["title"]), Index(value = ["categoryId"])]
)
data class RoutineEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String = "",
    val categoryId: String? = null,
    val lastStartedAt: Long? = null,
    val lastCompletedAt: Long? = null,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
@Entity(
    tableName = "routine_steps",
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["routineId"]), Index(value = ["sortOrder"])]
)
data class RoutineStepEntity(
    @PrimaryKey val id: String,
    val routineId: String,
    val title: String,
    val note: String = "",
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)
