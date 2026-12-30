package app.faylumi.core.files

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import app.faylumi.domain.usecase.FaylumiLogic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import java.util.UUID

/**
 * Manages app-private attachments and SAF text export/import safely.
 * Supports persistable single-file URIs (e.g., Google Drive via Android's document picker)
 * and safe offline attachment viewing via FileProvider (zero INTERNET permission).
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

    fun isImageFilename(filename: String?): Boolean {
        val ext = filename?.substringAfterLast('.', "")?.lowercase(Locale.ROOT).orEmpty()
        return ext in setOf("jpg", "jpeg", "png", "webp", "gif", "bmp")
    }

    fun friendlyLabel(filename: String?): String {
        if (filename.isNullOrBlank()) return ""
        return if (isImageFilename(filename)) "Photo (${filename.substringAfterLast('.', "").uppercase(Locale.ROOT)})"
        else "File (${filename.substringAfterLast('.', "FILE").uppercase(Locale.ROOT)})"
    }

    fun resolveMimeType(filename: String): String {
        val ext = filename.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
    }

    fun openAttachment(filename: String?): Result<Unit> {
        val file = resolveSafeFile(filename)
            ?: return Result.failure(IllegalStateException("Attached file not found on this device."))
        return try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, resolveMimeType(file.name))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (_: Exception) {
            Result.failure(IllegalStateException("No app available to open this file type."))
        }
    }

    suspend fun loadThumbnail(relativeFilename: String?, maxDimensionPx: Int = 360): Bitmap? =
        withContext(Dispatchers.IO) {
            if (!isImageFilename(relativeFilename)) return@withContext null
            val file = resolveSafeFile(relativeFilename) ?: return@withContext null
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, bounds)
                var sample = 1
                while (bounds.outWidth / sample > maxDimensionPx || bounds.outHeight / sample > maxDimensionPx) {
                    sample *= 2
                }
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                BitmapFactory.decodeFile(file.absolutePath, opts)
            } catch (_: Exception) {
                null
            }
        }

    fun deleteAttachment(relativeFilename: String?) {
        resolveSafeFile(relativeFilename)?.let { runCatching { it.delete() } }
    }

    fun takePersistableReadWritePermission(uri: Uri) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        runCatching { context.contentResolver.takePersistableUriPermission(uri, flags) }
            .onFailure {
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

    suspend fun copySelectedUriToPrivateStorage(uri: Uri, maxBytes: Int = 25 * 1024 * 1024): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val display = getDisplayName(uri, "")
                val mime = context.contentResolver.getType(uri)
                val inferredExt = display.substringAfterLast('.', "").takeIf { it.isNotBlank() && it != display }
                    ?: mime?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
                    ?: "bin"
                val safeExt = inferredExt.filter { it.isLetterOrDigit() }.lowercase(Locale.ROOT).take(8).ifEmpty { "bin" }
                val filename = "att_${UUID.randomUUID()}.$safeExt"
                val dest = File(attachmentsDir, filename)
                val input = context.contentResolver.openInputStream(uri)
                    ?: return@withContext Result.failure(IllegalStateException("Cannot open selected file."))
                input.use { stream ->
                    dest.outputStream().use { out ->
                        val buffer = ByteArray(8192)
                        var total = 0L
                        while (true) {
                            val read = stream.read(buffer)
                            if (read == -1) break
                            total += read
                            if (total > maxBytes) {
                                runCatching { dest.delete() }
                                return@withContext Result.failure(IllegalArgumentException("Attachment exceeds 25 MB limit."))
                            }
                            out.write(buffer, 0, read)
                        }
                    }
                }
                Result.success(filename)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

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
                    val out = ByteArrayOutputStream()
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
