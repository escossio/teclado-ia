package com.escossio.teclado

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.ContentResolver
import android.content.Context
import android.os.PersistableBundle
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputContentInfo

class ClipboardController(context: Context) {
    enum class Kind { TEXT, IMAGE }
    data class Action(val kind: Kind, val label: String, val timestampMillis: Long)

    private val clipboard = context.getSystemService(ClipboardManager::class.java)
    private val resolver = context.contentResolver
    private var onChanged: (() -> Unit)? = null
    private var listening = false
    private val listener = ClipboardManager.OnPrimaryClipChangedListener {
        onChanged?.invoke()
    }

    fun start(onChanged: () -> Unit) {
        this.onChanged = onChanged
        if (listening) return
        try {
            clipboard.addPrimaryClipChangedListener(listener)
            listening = true
        } catch (_: RuntimeException) {
            this.onChanged = null
        }
    }

    fun stop() {
        onChanged = null
        if (!listening) return
        listening = false
        try {
            clipboard.removePrimaryClipChangedListener(listener)
        } catch (_: RuntimeException) {
            // A referência ao callback da interface já foi removida.
        }
    }

    fun peek(editorInfo: EditorInfo?): Action? {
        if (editorInfo == null) return null
        return try {
            val description = clipboard.primaryClipDescription ?: return null
            when (kindOf(description)) {
                Kind.TEXT -> Action(Kind.TEXT, "Colar texto", description.timestamp)
                Kind.IMAGE -> {
                    val supported = (0 until description.mimeTypeCount).any {
                        val mime = description.getMimeType(it)
                        mime.startsWith("image/") && accepts(mime, editorInfo)
                    }
                    if (supported) Action(Kind.IMAGE, "Colar imagem", description.timestamp) else null
                }
                null -> null
            }
        } catch (_: RuntimeException) {
            null
        }
    }

    fun paste(
        expectedKind: Kind,
        connection: InputConnection,
        editorInfo: EditorInfo
    ): String? {
        return try {
            val clip = clipboard.primaryClip ?: return PASTE_FAILED
            if (kindOf(clip.description) != expectedKind) {
                return "O conteúdo copiado mudou. Confira a opção de colar."
            }
            if (clip.itemCount != 1) {
                return "Copie apenas um texto ou uma imagem por vez."
            }
            val item = clip.getItemAt(0)
            val accepted = when (expectedKind) {
                Kind.TEXT -> {
                    val text = item.text ?: return PASTE_FAILED
                    if (text.length > MAX_TEXT_LENGTH) {
                        return "O texto copiado é muito longo para colar de uma vez."
                    }
                    if (text.isEmpty()) return PASTE_FAILED
                    connection.finishComposingText()
                    connection.commitText(text, 1)
                }
                Kind.IMAGE -> {
                    val uri = item.uri ?: return PASTE_FAILED
                    if (uri.scheme != ContentResolver.SCHEME_CONTENT) return PASTE_FAILED
                    val mime = resolver.getType(uri) ?: return PASTE_FAILED
                    if (!mime.startsWith("image/") || mime == "image/*") return PASTE_FAILED
                    if (!accepts(mime, editorInfo)) {
                        return "Este campo não aceita essa imagem."
                    }
                    val description = ClipDescription("Imagem copiada", arrayOf(mime)).apply {
                        clip.description.extras?.let { extras = PersistableBundle(it) }
                    }
                    connection.finishComposingText()
                    connection.commitContent(
                        InputContentInfo(uri, description, null),
                        InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
                        null
                    )
                }
            }
            if (accepted) null else PASTE_FAILED
        } catch (_: SecurityException) {
            PASTE_FAILED
        } catch (_: RuntimeException) {
            PASTE_FAILED
        }
    }

    private fun kindOf(description: ClipDescription): Kind? = when {
        description.hasMimeType("image/*") -> Kind.IMAGE
        description.hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN) ||
            description.hasMimeType(ClipDescription.MIMETYPE_TEXT_HTML) -> Kind.TEXT
        else -> null
    }

    private fun accepts(mime: String, editorInfo: EditorInfo): Boolean =
        editorInfo.contentMimeTypes?.any { ClipDescription.compareMimeTypes(mime, it) } == true

    private companion object {
        const val MAX_TEXT_LENGTH = 100_000
        const val PASTE_FAILED = "Não foi possível colar esse conteúdo neste campo."
    }
}
