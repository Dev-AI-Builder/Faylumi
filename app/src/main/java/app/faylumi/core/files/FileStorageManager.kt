package app.faylumi.core.files

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import app.faylumi.domain.usecase.FaylumiLogic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Manages app-private attachments and SAF text export/import safely.
 * Supports persistable single-file URIs (e.g., Google Drive via Android's document picker)
 * so backups update ONE file in place with zero clutter and zero INTERNET permission.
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

    fun takePersistableReadWritePermission(uri: Uri) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        runCatching { context.contentResolver.takePersistableUriPermission(uri, flags) }
            .onFailure {
                // Some providers grant read-only; keep at least read access if available.
                runCatching {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
    }

    fun getDisplayName(uri: Uri, fallback: String = "faylumi-backup.json"): String {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: fallback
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

    /**
     * Truncates and overwrites the target document in place ("wt" mode, fallback "w").
     */
    suspend fun writeTextToUri(uri: Uri, content: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val bytes = content.toByteArray(Charsets.UTF_8)
                val stream = runCatching {
                    context.contentResolver.openOutputStream(uri, "wt")
                }.getOrNull() ?: context.contentResolver.openOutputStream(uri, "w")
                    ?: return@withContext Result.failure(IllegalStateException("Cannot write to selected location. The file may be read-only or moved."))
                stream.use { output ->
                    output.write(bytes)
                    output.flush()
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun readTextFromUri(uri: Uri, maxBytes: Int = FaylumiLogic.MAX_IMPORT_BYTES): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val text = context.contentResolver.openInputStream(uri)?.use { input ->
                    val buffer = ByteArray(8192)
                    val out = java.io.ByteArrayOutputStream()
                    var total = 0
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        total += read
                        if (total > maxBytes) {
                            return@withContext Result.failure(IllegalArgumentException("File exceeds maximum allowed size (10 MB)."))
                        }
                        out.write(buffer, 0, read)
                    }
                    out.toString(Charsets.UTF_8.name())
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
