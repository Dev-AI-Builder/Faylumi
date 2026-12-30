package app.faylumi

import app.faylumi.data.database.entities.ExpenseEntity
import app.faylumi.data.database.entities.HouseholdItemEntity
import app.faylumi.data.database.entities.LifeCardEntity
import app.faylumi.data.database.entities.WarrantyEntity
import app.faylumi.domain.usecase.BackupManager
import app.faylumi.domain.usecase.FaylumiBackupPayload
import app.faylumi.domain.usecase.SharedCardPayload
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupManagerTest {
    private val manager = BackupManager()

    @Test
    fun validateAndPreview_stripsUnsafePathsAndCountsAllModules() {
        val payload = FaylumiBackupPayload(
            schemaVersion = 1,
            app = "Faylumi",
            exportedAtEpochMs = 1_700_000_000_000L,
            lifeCards = listOf(
                LifeCardEntity(
                    id = "c1",
                    title = "Travel List",
                    imagePath = "../../evil.db",
                    createdAt = 1L,
                    updatedAt = 2L
                )
            ),
            householdItems = listOf(
                HouseholdItemEntity(id = "h1", name = "Kettle", photoPath = "../secret.jpg", createdAt = 1L)
            ),
            warranties = listOf(
                WarrantyEntity(id = "w1", productName = "Phone", warrantyEndDate = "2028-01-01", receiptPath = "/etc/passwd", createdAt = 1L)
            ),
            expenses = listOf(
                ExpenseEntity(id = "e1", amountMinor = 5000L, description = "Groceries", date = "2026-12-30", createdAt = 1L)
            ),
            maintenanceTasks = listOf(
                app.faylumi.data.database.entities.MaintenanceEntity(id = "m1", title = "Filter", attachmentPath = "../../bad.pdf", createdAt = 1L)
            ),
            travelPlans = listOf(
                app.faylumi.data.database.entities.TravelPlanEntity(id = "t1", title = "Trip", attachmentPath = "/root/ticket.pdf", createdAt = 1L)
            ),
            safetyInfo = listOf(
                app.faylumi.data.database.entities.SafetyInfoEntity(id = "s1", title = "Docs", body = "Checklist", attachmentPath = "dir\\id.png", updatedAt = 1L)
            ),
            notes = listOf(
                app.faylumi.data.database.entities.NoteEntity(id = "n1", title = "Doc Note", uriOrRef = "../evil.pdf", createdAt = 1L, updatedAt = 1L)
            )
        )
        val raw = Json.encodeToString(payload)
        val result = manager.validateAndPreview(raw)
        assertTrue(result.isSuccess)
        val preview = result.getOrThrow()
        assertEquals(1, preview.lifeCardCount)
        assertEquals(1, preview.noteCount)
        assertEquals(6, preview.everydayRecordCount)
        assertNull(preview.payload.lifeCards.first().imagePath)
        assertNull(preview.payload.householdItems.first().photoPath)
        assertNull(preview.payload.warranties.first().receiptPath)
        assertNull(preview.payload.maintenanceTasks.first().attachmentPath)
        assertNull(preview.payload.travelPlans.first().attachmentPath)
        assertNull(preview.payload.safetyInfo.first().attachmentPath)
        assertNull(preview.payload.notes.first().uriOrRef)
    }

    @Test
    fun validateAndPreview_rejectsWrongAppOrMalformedJson() {
        assertTrue(manager.validateAndPreview("{not json").isFailure)
        assertTrue(manager.validateAndPreview("""{"schemaVersion":1,"app":"Other","exportedAtEpochMs":1}""").isFailure)
        assertTrue(manager.validateAndPreview("""{"schemaVersion":99,"app":"Faylumi","exportedAtEpochMs":1}""").isFailure)
    }

    @Test
    fun validateAndPreview_supportsLegacyV1WithoutEverydayFields() {
        val legacyJson = """{"schemaVersion":1,"app":"Faylumi","exportedAtEpochMs":1000}"""
        val res = manager.validateAndPreview(legacyJson)
        assertTrue(res.isSuccess)
        assertEquals(0, res.getOrThrow().everydayRecordCount)
    }

    @Test
    fun sharedCardPayload_roundTripsAndStripsImagePath() {
        val card = LifeCardEntity(
            id = "share-1",
            title = "Tea Recipe",
            description = "Simple chai",
            imagePath = "private_photo.jpg",
            createdAt = 10L,
            updatedAt = 20L
        )
        val encoded = manager.encodeSharedCard(SharedCardPayload(card = card))
        val decoded = manager.decodeAndValidateSharedCard(encoded)
        assertTrue(decoded.isSuccess)
        assertEquals("Tea Recipe", decoded.getOrThrow().card.title)
        assertNull(decoded.getOrThrow().card.imagePath)
    }
}
