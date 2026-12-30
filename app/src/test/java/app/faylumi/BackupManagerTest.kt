package app.faylumi

import app.faylumi.data.database.entities.LifeCardEntity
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
    fun validateAndPreview_stripsUnsafeImagePathsAndAcceptsValidBackup() {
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
            )
        )
        val raw = Json.encodeToString(payload)
        val result = manager.validateAndPreview(raw)
        assertTrue(result.isSuccess)
        val preview = result.getOrThrow()
        assertEquals(1, preview.lifeCardCount)
        assertNull(preview.payload.lifeCards.first().imagePath)
    }

    @Test
    fun validateAndPreview_rejectsWrongAppOrMalformedJson() {
        assertTrue(manager.validateAndPreview("{not json").isFailure)
        assertTrue(manager.validateAndPreview("""{"schemaVersion":1,"app":"Other","exportedAtEpochMs":1}""").isFailure)
        assertTrue(manager.validateAndPreview("""{"schemaVersion":99,"app":"Faylumi","exportedAtEpochMs":1}""").isFailure)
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
