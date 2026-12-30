package app.faylumi.core.files

import android.content.Context
import android.net.Uri
import app.faylumi.domain.usecase.FaylumiLogic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Manages app-private attachments and SAF text export/import safely.
 * Always validates filenames to prevent path traversal.
 */
class FileStorageManager(private val context: Context) {
    private val attachmentsDir: File
        get() = File(context.filesDir, "attachments").apply { mkdirs() }

    fun resolveSafeFile(relativeFilename: String?): File? {
        if (!FaylumiLogic.isSafeRelativeFilename(relativeFilename)) return null
        val candidate = File(attachmentsDir, relativeFilename!!)
        return try {
            val baseCanonical = attachmentsDir.canonicalPath
            val targetCanonical = candidate.canonicalPath
            if (targetCanonical.startsWith(baseCanonical + File.separator) && candidate.exists()) {
                candidate
            } else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun copyUriToPrivateStorage(uri: Uri, extension: String = "bin"): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val safeExt = extension.filter { it.isLetterOrDigit() }.ifEmpty { "bin" }
                val filename = "att_${UUID.randomUUID()}.$safeExt"
                val dest = File(attachmentsDir, filename)
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext Result.failure(IllegalStateException("Cannot open selected file."))
                Result.success(filename)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun writeTextToUri(uri: Uri, content: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    output.write(content.toByteArray(Charsets.UTF_8))
                } ?: return@withContext Result.failure(IllegalStateException("Cannot write to selected location."))
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun readTextFromUri(uri: Uri, maxBytes: Int = FaylumiLogic.MAX_IMPORT_BYTES): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val text = context.contentResolver.openInputStream(uri)?.use { input ->
                    val bytes = input.readNBytes(maxBytes + 1)
                    if (bytes.size > maxBytes) {
                        return@withContext Result.failure(IllegalArgumentException("File exceeds maximum allowed size (10 MB)."))
                    }
                    String(bytes, Charsets.UTF_8)
                } ?: return@withContext Result.failure(IllegalStateException("Cannot read selected file."))
                Result.success(text)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun deleteAllAttachments() {
        attachmentsDir.listFiles()?.forEach { runCatching { it.delete() } }
    }
}
