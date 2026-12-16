package com.escossio.teclado

import android.content.ClipDescription
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputContentInfo
import java.io.IOException
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.atomic.AtomicLong

class RecentScreenshotController(context: Context) {
    data class Screenshot(
        val uri: Uri,
        val mimeType: String,
        val modifiedAt: Long,
        val thumbnail: Bitmap?
    )

    private val appContext = context.applicationContext
    private val resolver = appContext.contentResolver
    private val mainHandler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()
    private val generation = AtomicLong()
    private var query: Future<*>? = null
    private var cancellation: CancellationSignal? = null
    @Volatile private var destroyed = false

    fun start(acceptedMimeTypes: Array<String>, onChanged: (Screenshot?) -> Unit) {
        stop()
        if (destroyed) return
        val token = generation.get()
        val accepted = acceptedMimeTypes.copyOf()
        val signal = CancellationSignal()
        cancellation = signal
        query = executor.submit {
            val result = try {
                findLatest(accepted, signal)
            } catch (_: RuntimeException) {
                null
            }
            mainHandler.post {
                if (destroyed || generation.get() != token || signal.isCanceled) {
                    result?.thumbnail?.recycle()
                } else if (result != null && (!isRecent(result.modifiedAt) ||
                        !belongsToFolder(result.uri, storedFolder(appContext)))) {
                    result.thumbnail?.recycle()
                    onChanged(null)
                } else {
                    onChanged(result)
                }
            }
        }
    }

    fun stop() {
        generation.incrementAndGet()
        cancellation?.cancel()
        cancellation = null
        query?.cancel(true)
        query = null
        mainHandler.removeCallbacksAndMessages(null)
    }

    fun destroy() {
        destroyed = true
        stop()
        executor.shutdownNow()
    }

    fun paste(item: Screenshot, connection: InputConnection, editor: EditorInfo): String? {
        return try {
            val folder = configuredFolder(appContext) ?: return PASTE_FAILED
            if (!belongsToFolder(item.uri, folder)) return PASTE_FAILED
            if (!isRecent(item.modifiedAt)) return "Essa captura deixou de ser recente."
            if (!isImage(item.mimeType) || !accepts(item.mimeType, editor.contentMimeTypes)) {
                return "Este campo não aceita essa imagem."
            }
            connection.finishComposingText()
            val accepted = connection.commitContent(
                InputContentInfo(
                    item.uri,
                    ClipDescription("Captura recente", arrayOf(item.mimeType)),
                    null
                ),
                InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
                null
            )
            if (accepted) null else PASTE_FAILED
        } catch (_: RuntimeException) {
            PASTE_FAILED
        }
    }

    private fun findLatest(accepted: Array<String>, signal: CancellationSignal): Screenshot? {
        if (accepted.isEmpty()) return null
        val folder = configuredFolder(appContext) ?: return null
        signal.throwIfCanceled()
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(
            folder, DocumentsContract.getTreeDocumentId(folder)
        )
        val columns = arrayOf(
            Document.COLUMN_DOCUMENT_ID,
            Document.COLUMN_DISPLAY_NAME,
            Document.COLUMN_MIME_TYPE,
            Document.COLUMN_LAST_MODIFIED
        )
        var latest: Screenshot? = null
        var latestName = ""
        resolver.query(children, columns, null, null, null, signal)?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(Document.COLUMN_DOCUMENT_ID)
            val nameColumn = cursor.getColumnIndexOrThrow(Document.COLUMN_DISPLAY_NAME)
            val mimeColumn = cursor.getColumnIndexOrThrow(Document.COLUMN_MIME_TYPE)
            val modifiedColumn = cursor.getColumnIndexOrThrow(Document.COLUMN_LAST_MODIFIED)
            while (cursor.moveToNext()) {
                signal.throwIfCanceled()
                val mime = cursor.getString(mimeColumn) ?: continue
                val modified = if (cursor.isNull(modifiedColumn)) 0L else cursor.getLong(modifiedColumn)
                if (!isImage(mime) || !accepts(mime, accepted) || !isRecent(modified)) continue
                val name = cursor.getString(nameColumn).orEmpty()
                val previous = latest
                if (previous != null && (modified < previous.modifiedAt ||
                        (modified == previous.modifiedAt && name <= latestName))) continue
                val documentId = cursor.getString(idColumn) ?: continue
                latest = Screenshot(
                    DocumentsContract.buildDocumentUriUsingTree(folder, documentId),
                    mime, modified, null
                )
                latestName = name
            }
        }
        signal.throwIfCanceled()
        val item = latest ?: return null
        return item.copy(thumbnail = loadThumbnail(item.uri, signal))
    }

    private fun loadThumbnail(uri: Uri, signal: CancellationSignal): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            decode(uri, bounds, signal)
            val width = bounds.outWidth
            val height = bounds.outHeight
            if (width !in 1..MAX_IMAGE_SIDE || height !in 1..MAX_IMAGE_SIDE ||
                width.toLong() * height > MAX_IMAGE_PIXELS) return null
            var sample = 1
            while ((width + sample - 1) / sample > THUMBNAIL_SIDE ||
                (height + sample - 1) / sample > THUMBNAIL_SIDE) sample *= 2
            val options = BitmapFactory.Options().apply {
                inSampleSize = sample
                inScaled = false
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val bitmap = decode(uri, options, signal) ?: return null
            if (signal.isCanceled || bitmap.width > THUMBNAIL_SIDE ||
                bitmap.height > THUMBNAIL_SIDE || bitmap.allocationByteCount > MAX_THUMBNAIL_BYTES) {
                bitmap.recycle()
                null
            } else {
                bitmap
            }
        } catch (_: IOException) {
            null
        } catch (_: RuntimeException) {
            null
        } catch (_: OutOfMemoryError) {
            null
        }
    }

    private fun decode(uri: Uri, options: BitmapFactory.Options, signal: CancellationSignal): Bitmap? {
        signal.throwIfCanceled()
        return resolver.openAssetFileDescriptor(uri, "r", signal)?.use { descriptor ->
            descriptor.createInputStream().use { BitmapFactory.decodeStream(it, null, options) }
        }
    }

    companion object {
        private const val PREFERENCES = "recent_screenshot_folder"
        private const val FOLDER_URI = "folder_uri"
        private const val MAX_AGE_MILLIS = 10 * 60 * 1000L
        private const val THUMBNAIL_SIDE = 192
        private const val MAX_IMAGE_SIDE = 32_768
        private const val MAX_IMAGE_PIXELS = 40_000_000L
        private const val MAX_THUMBNAIL_BYTES = THUMBNAIL_SIDE * THUMBNAIL_SIDE * 4
        private const val PASTE_FAILED = "Não foi possível colar essa captura neste campo."
        private const val FOLDER_FAILED = "Não foi possível acessar essa pasta. Escolha-a novamente."

        fun configuredFolder(context: Context): Uri? = try {
            storedFolder(context)?.takeIf { hasReadGrant(context.contentResolver, it) }
        } catch (_: RuntimeException) {
            null
        }

        fun setFolder(context: Context, uri: Uri, readFlags: Int): String? {
            if (!isFolderUri(uri) || readFlags and Intent.FLAG_GRANT_READ_URI_PERMISSION == 0) {
                return FOLDER_FAILED
            }
            val resolver = context.contentResolver
            val old = storedFolder(context)
            var acquired = false
            return try {
                val alreadyGranted = hasReadGrant(resolver, uri)
                resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                acquired = !alreadyGranted
                if (!hasReadGrant(resolver, uri)) {
                    if (acquired) releaseGrant(resolver, uri)
                    return FOLDER_FAILED
                }
                context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                    .edit().putString(FOLDER_URI, uri.toString()).apply()
                if (old != null && old != uri) releaseGrant(resolver, old)
                null
            } catch (_: RuntimeException) {
                if (acquired) releaseGrant(resolver, uri)
                FOLDER_FAILED
            }
        }

        fun clearFolder(context: Context) {
            val old = storedFolder(context)
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                .edit().remove(FOLDER_URI).apply()
            if (old != null) releaseGrant(context.contentResolver, old)
        }

        private fun storedFolder(context: Context): Uri? = try {
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                .getString(FOLDER_URI, null)?.let(Uri::parse)?.takeIf(::isFolderUri)
        } catch (_: RuntimeException) {
            null
        }

        private fun isFolderUri(uri: Uri): Boolean = try {
            uri.scheme == ContentResolver.SCHEME_CONTENT && !uri.authority.isNullOrEmpty() &&
                DocumentsContract.isTreeUri(uri) && uri.pathSegments.size == 2 &&
                DocumentsContract.getTreeDocumentId(uri).isNotEmpty()
        } catch (_: RuntimeException) {
            false
        }

        private fun belongsToFolder(uri: Uri, folder: Uri?): Boolean = try {
            folder != null && uri.scheme == ContentResolver.SCHEME_CONTENT &&
                uri.authority == folder.authority && DocumentsContract.isTreeUri(uri) &&
                DocumentsContract.getTreeDocumentId(uri) == DocumentsContract.getTreeDocumentId(folder) &&
                DocumentsContract.getDocumentId(uri).isNotEmpty()
        } catch (_: RuntimeException) {
            false
        }

        private fun hasReadGrant(resolver: ContentResolver, uri: Uri): Boolean =
            resolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission }

        private fun releaseGrant(resolver: ContentResolver, uri: Uri) {
            try {
                resolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: RuntimeException) {
                // A permissão pode já ter sido revogada pelo sistema ou pelo usuário.
            }
        }

        private fun isRecent(modifiedAt: Long): Boolean {
            val now = System.currentTimeMillis()
            return modifiedAt > 0 && modifiedAt <= now && now - modifiedAt <= MAX_AGE_MILLIS
        }

        private fun isImage(mime: String): Boolean =
            mime.startsWith("image/") && mime.length > 6 && mime != "image/*"

        private fun accepts(mime: String, accepted: Array<String>?): Boolean =
            accepted?.any { ClipDescription.compareMimeTypes(mime, it) } == true
    }
}
