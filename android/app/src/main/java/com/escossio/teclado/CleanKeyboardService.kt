package com.escossio.teclado

import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.text.SpannableString
import android.text.Spanned
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.SuperscriptSpan
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.Toast
import java.util.Locale

class CleanKeyboardService : InputMethodService() {
    private enum class Shift { OFF, ONCE, LOCKED }
    private var shift = Shift.OFF
    private var symbols = false
    private var extraSymbols = false
    private var numericField = false
    private var phoneField = false
    private var dateTimeField = false
    private var passwordField = false
    private var keyboard: LinearLayout? = null
    private var toolbar: LinearLayout? = null
    private var inputViewActive = false
    private var inputSession = 0L
    private var selectionStart = -1
    private var selectionEnd = -1
    private val clipboard by lazy { ClipboardController(this) }
    private val recentScreenshots by lazy { RecentScreenshotController(this) }
    private var recentScreenshot: RecentScreenshotController.Screenshot? = null
    private var accentPopup: PopupWindow? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val toolbarUpdate = Runnable { refreshToolbar() }
    private data class WordSnapshot(
        val session: Long,
        val connection: InputConnection,
        val cursor: Int,
        val prefix: String,
        val following: String
    )
    private var repeatingDelete = false
    private val repeatDelete = object : Runnable {
        override fun run() {
            if (repeatingDelete) {
                deleteOne()
                mainHandler.postDelayed(this, 70)
            }
        }
    }
    private val portuguese = Locale.forLanguageTag("pt-BR")
    private val backgroundColor = Color.rgb(21, 27, 36)
    private val keyColor = Color.rgb(39, 49, 62)
    private val actionColor = Color.rgb(51, 66, 84)
    private val accentColor = Color.rgb(169, 204, 255)

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
            setPadding(dp(3), dp(5), dp(3), dp(4))
            setOnApplyWindowInsetsListener { view, insets ->
                val bottom = if (Build.VERSION.SDK_INT >= 30) {
                    insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                } else {
                    @Suppress("DEPRECATION")
                    insets.systemWindowInsetBottom
                }
                view.setPadding(dp(3), dp(5), dp(3), dp(4) + bottom)
                insets
            }
        }
        keyboard = root
        renderKeyboard()
        return root
    }

    override fun onEvaluateFullscreenMode() = false

    override fun onStartInput(attribute: EditorInfo, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        inputSession++
        recentScreenshot = null
        recentScreenshots.stop()
        selectionStart = attribute.initialSelStart
        selectionEnd = attribute.initialSelEnd
        mainHandler.removeCallbacks(toolbarUpdate)
        stopRepeatingDelete()
        accentPopup?.dismiss()
        val typeClass = attribute.inputType and InputType.TYPE_MASK_CLASS
        val variation = attribute.inputType and InputType.TYPE_MASK_VARIATION
        numericField = typeClass == InputType.TYPE_CLASS_NUMBER ||
            typeClass == InputType.TYPE_CLASS_PHONE || typeClass == InputType.TYPE_CLASS_DATETIME
        phoneField = typeClass == InputType.TYPE_CLASS_PHONE
        dateTimeField = typeClass == InputType.TYPE_CLASS_DATETIME
        passwordField = (typeClass == InputType.TYPE_CLASS_TEXT && variation in setOf(
            InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
        )) || (typeClass == InputType.TYPE_CLASS_NUMBER &&
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
        symbols = false
        extraSymbols = false
        shift = Shift.OFF
        refreshAutomaticShift()
        renderKeyboard()
    }

    override fun onStartInputView(info: EditorInfo, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        inputSession++
        inputViewActive = true
        clipboard.start { scheduleToolbarUpdate() }
        refreshAutomaticShift()
        renderKeyboard()
        startScreenshotSuggestions(info)
        scheduleToolbarUpdate()
    }

    override fun onUpdateSelection(
        oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int,
        candidatesStart: Int, candidatesEnd: Int
    ) {
        super.onUpdateSelection(
            oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd
        )
        selectionStart = newSelStart
        selectionEnd = newSelEnd
        val previous = shift
        refreshAutomaticShift()
        if (previous != shift && !symbols && !numericField) renderKeyboard()
        scheduleToolbarUpdate()
    }

    override fun onFinishInput() {
        clearToolbarSession()
        stopRepeatingDelete()
        accentPopup?.dismiss()
        super.onFinishInput()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        clearToolbarSession()
        stopRepeatingDelete()
        accentPopup?.dismiss()
        super.onFinishInputView(finishingInput)
    }

    override fun onDestroy() {
        clearToolbarSession()
        stopRepeatingDelete()
        accentPopup?.dismiss()
        keyboard = null
        toolbar = null
        recentScreenshots.destroy()
        super.onDestroy()
    }

    private fun renderKeyboard() {
        val root = keyboard ?: return
        stopRepeatingDelete()
        root.removeAllViews()
        toolbar = addRow(if (isLandscape()) 36 else 42)
        refreshToolbar()
        if (numericField) {
            addNumberKeyboard()
            return
        }
        addNumberShortcutRow()
        if (symbols) addSymbolRows() else addLetterRows()
        val bottom = addRow()
        addKey(bottom, if (symbols) "ABC" else "123", 1.25f, "Letras ou símbolos", true) {
            symbols = !symbols
            extraSymbols = false
            renderKeyboard()
        }
        addSwitchKey(bottom)
        addCharacter(bottom, ",", 0.8f)
        addKey(bottom, "espaço", 3.5f, "Espaço") { insertText(" ") }
        addCharacter(bottom, ".", 0.8f)
        addEnterKey(bottom)
    }

    private fun addNumberShortcutRow() {
        val row = addRow(if (isLandscape()) 36 else 46)
        val symbols = listOf("!", "@", "#", "$", "%", "&", "*", "(", ")", "/")
        "1234567890".forEachIndexed { index, digit ->
            val number = digit.toString()
            val symbol = symbols[index]
            addKey(row, number, description = number + "; segure para " + symbol) {
                insertText(number)
            }.apply {
                textSize = 20f
                includeFontPadding = false
                text = SpannableString(number + " " + symbol).apply {
                    setSpan(RelativeSizeSpan(0.6f), 2, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    setSpan(SuperscriptSpan(), 2, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    setSpan(ForegroundColorSpan(accentColor), 2, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                setOnLongClickListener { insertText(symbol); true }
            }
        }
    }

    private fun addLetterRows() {
        for (letters in listOf("qwertyuiop", "asdfghjklç")) {
            val row = addRow()
            letters.forEach { addCharacter(row, it.toString()) }
        }
        val row = addRow()
        addKey(
            row, if (shift == Shift.LOCKED) "⇪" else "⇧", 1.45f,
            when (shift) {
                Shift.OFF -> "Maiúsculas; segure para travar"
                Shift.ONCE -> "Próxima letra maiúscula; toque para minúsculas"
                Shift.LOCKED -> "Maiúsculas travadas; toque para minúsculas"
            }, true
        ) {
            shift = if (shift == Shift.OFF) Shift.ONCE else Shift.OFF
            renderKeyboard()
        }.apply {
            if (shift != Shift.OFF) setTextColor(accentColor)
            setOnLongClickListener {
                shift = Shift.LOCKED
                renderKeyboard()
                true
            }
        }
        "zxcvbnm".forEach { addCharacter(row, it.toString()) }
        addDeleteKey(row, 1.45f)
    }

    private fun addSymbolRows() {
        val first = if (extraSymbols) {
            listOf("[", "]", "{", "}", "<", ">", "^", "~", "=", "\\")
        } else {
            listOf("@", "#", "$", "%", "&", "-", "+", "(", ")", "/")
        }
        val second = if (extraSymbols) {
            listOf("_", "|", "€", "£", "¢", "°", "•", "©", "®", "✓")
        } else {
            listOf("*", "\"", "'", ":", ";", "!", "?", "_", "=", "\\")
        }
        for (characters in listOf(first, second)) {
            val row = addRow()
            characters.forEach { addCharacter(row, it) }
        }
        val third = addRow()
        addKey(third, if (extraSymbols) "123" else "=\\<", 1.45f, "Mais símbolos", true) {
            extraSymbols = !extraSymbols
            renderKeyboard()
        }
        val punctuation = if (extraSymbols) listOf("*", "\"", "'", ":", ";", "!", "?")
            else listOf("<", ">", "[", "]", "{", "}", "~")
        punctuation.forEach { addCharacter(third, it) }
        addDeleteKey(third, 1.45f)
    }

    private fun addNumberKeyboard() {
        var row = addRow()
        listOf("1", "2", "3").forEach { addCharacter(row, it) }
        addDeleteKey(row)
        row = addRow()
        listOf("4", "5", "6", when {
            phoneField -> "*"
            dateTimeField -> "/"
            else -> "-"
        }).forEach { addCharacter(row, it) }
        row = addRow()
        listOf("7", "8", "9", when {
            phoneField -> "#"
            dateTimeField -> ":"
            else -> "+"
        }).forEach { addCharacter(row, it) }
        row = addRow()
        addSwitchKey(row)
        addCharacter(row, ",", 0.8f)
        addCharacter(row, "0", 1.4f).apply {
            if (phoneField) setOnLongClickListener { insertText("+"); true }
        }
        addCharacter(row, ".", 0.8f)
        addEnterKey(row)
    }

    private fun addRow(height: Int = if (isLandscape()) 44 else 60): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            keyboard?.addView(this, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(height)
            ))
        }
    }

    private fun addCharacter(row: LinearLayout, value: String, weight: Float = 1f): Button {
        val label = displayCharacter(value)
        return addKey(row, label, weight, label) { insertText(displayCharacter(value)) }.apply {
            val accents = when (value) {
                "a" -> listOf("a", "á", "à", "â", "ã", "ä")
                "e" -> listOf("e", "é", "ê", "è", "ë")
                "i" -> listOf("i", "í", "ì", "î", "ï")
                "o" -> listOf("o", "ó", "ô", "õ", "ò", "ö")
                "u" -> listOf("u", "ú", "ü", "ù", "û")
                "c" -> listOf("c", "ç")
                "n" -> listOf("n", "ñ")
                else -> emptyList()
            }
            if (accents.isNotEmpty()) {
                contentDescription = "$label; segure para acentos"
                setOnLongClickListener { showAccents(this, accents); true }
            }
        }
    }

    private fun addSwitchKey(row: LinearLayout) {
        addKey(row, "⌨", 0.95f, "Trocar teclado", true) {
            getSystemService(InputMethodManager::class.java).showInputMethodPicker()
        }
    }

    private fun addDeleteKey(row: LinearLayout, weight: Float = 1f) {
        addKey(row, "⌫", weight, "Apagar; segure para repetir", true) { deleteOne() }.apply {
            setOnLongClickListener {
                repeatingDelete = true
                mainHandler.post(repeatDelete)
                true
            }
            setOnTouchListener { _, event ->
                if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
                    stopRepeatingDelete()
                }
                false
            }
        }
    }

    private fun addEnterKey(row: LinearLayout) {
        val action = enterAction()
        val label = when (action) {
            EditorInfo.IME_ACTION_GO -> "Ir"
            EditorInfo.IME_ACTION_SEARCH -> "Buscar"
            EditorInfo.IME_ACTION_SEND -> "Enviar"
            EditorInfo.IME_ACTION_NEXT -> "Próximo"
            EditorInfo.IME_ACTION_DONE -> "OK"
            EditorInfo.IME_ACTION_PREVIOUS -> "Anterior"
            else -> "↵"
        }
        addKey(row, label, 1.75f, if (label == "↵") "Nova linha" else label, true) {
            val currentAction = enterAction()
            val connection = currentInputConnection ?: return@addKey
            if (currentAction != EditorInfo.IME_ACTION_NONE && currentAction != EditorInfo.IME_ACTION_UNSPECIFIED) {
                connection.performEditorAction(currentAction)
            } else if (currentInputEditorInfo?.inputType == InputType.TYPE_NULL) {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            } else {
                insertText("\n")
            }
        }
    }

    private fun enterAction(): Int {
        val options = currentInputEditorInfo?.imeOptions ?: return EditorInfo.IME_ACTION_NONE
        if (options and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0) return EditorInfo.IME_ACTION_NONE
        return options and EditorInfo.IME_MASK_ACTION
    }

    private fun addKey(
        row: LinearLayout, label: String, weight: Float = 1f, description: String = label,
        action: Boolean = false, onPress: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            contentDescription = description
            isAllCaps = false
            textSize = if (label.length > 2) 15f else 24f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(Color.WHITE)
            minWidth = 0
            minimumWidth = 0
            minHeight = 0
            minimumHeight = 0
            setPadding(0, 0, 0, 0)
            gravity = Gravity.CENTER
            background = StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_pressed), keyBackground(Color.rgb(77, 100, 127)))
                addState(intArrayOf(), keyBackground(if (action) actionColor else keyColor))
            }
            setOnClickListener { onPress() }
            row.addView(this, LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.MATCH_PARENT, weight
            ).apply {
                setMargins(dp(2), dp(3), dp(2), dp(3))
            })
        }
    }

    private fun showAccents(anchor: View, values: List<String>) {
        accentPopup?.dismiss()
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(3), dp(3), dp(3), dp(3))
            background = keyBackground(actionColor)
        }
        val width = (dp(48) * values.size + dp(6)).coerceAtMost(resources.displayMetrics.widthPixels - dp(12))
        val popup = PopupWindow(row, width, dp(62), false).apply {
            isOutsideTouchable = true
            setBackgroundDrawable(keyBackground(actionColor))
            elevation = dp(8).toFloat()
            inputMethodMode = PopupWindow.INPUT_METHOD_NOT_NEEDED
        }
        values.forEach { value ->
            addKey(row, displayCharacter(value)) {
                popup.dismiss()
                insertText(displayCharacter(value))
            }
        }
        val location = IntArray(2)
        anchor.getLocationOnScreen(location)
        val maxX = (resources.displayMetrics.widthPixels - width - dp(6)).coerceAtLeast(dp(6))
        val x = (location[0] + anchor.width / 2 - width / 2).coerceIn(dp(6), maxX)
        accentPopup = popup
        popup.setOnDismissListener { if (accentPopup === popup) accentPopup = null }
        popup.showAtLocation(anchor, Gravity.TOP or Gravity.START, x, (location[1] - dp(65)).coerceAtLeast(dp(4)))
    }

    private fun insertText(value: String) {
        val connection = currentInputConnection ?: return
        if (currentInputEditorInfo?.inputType == InputType.TYPE_NULL) {
            sendKeyChar(value.first())
        } else {
            val edit = punctuationEdit(connection, value)
            if (edit == null) {
                connection.commitText(value, 1)
            } else {
                connection.beginBatchEdit()
                try {
                    connection.finishComposingText()
                    if (edit.deleteBefore == 0 || connection.deleteSurroundingText(edit.deleteBefore, 0)) {
                        connection.commitText(edit.text, 1)
                    } else {
                        connection.commitText(value, 1)
                    }
                } finally {
                    connection.endBatchEdit()
                }
            }
        }
        if (shift == Shift.ONCE) {
            shift = Shift.OFF
            if (!symbols && !numericField) renderKeyboard()
        }
        scheduleToolbarUpdate()
    }

    private fun punctuationEdit(connection: InputConnection, value: String): PortuguesePunctuation.Edit? {
        if (value.length != 1 || value[0] !in ".,!?;:" || passwordField || numericField) return null
        val type = currentInputEditorInfo?.inputType ?: return null
        if (type and InputType.TYPE_MASK_CLASS != InputType.TYPE_CLASS_TEXT) return null
        if (type and InputType.TYPE_MASK_VARIATION in setOf(
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
                InputType.TYPE_TEXT_VARIATION_URI
            )) return null
        if (selectionStart < 0 || selectionStart != selectionEnd) return null
        return try {
            if (!connection.getSelectedText(0).isNullOrEmpty()) return null
            val before = connection.getTextBeforeCursor(128, 0)?.toString() ?: return null
            val after = connection.getTextAfterCursor(1, 0)?.toString() ?: return null
            PortuguesePunctuation.plan(before, after, value)
        } catch (_: RuntimeException) {
            null
        }
    }

    private fun deleteOne() {
        val connection = currentInputConnection ?: return
        if (currentInputEditorInfo?.inputType == InputType.TYPE_NULL) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            scheduleToolbarUpdate()
            return
        }
        connection.finishComposingText()
        val selected = connection.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            connection.commitText("", 1)
        } else if (!connection.deleteSurroundingTextInCodePoints(1, 0)) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        }
        scheduleToolbarUpdate()
    }

    private fun clearToolbarSession() {
        inputSession++
        inputViewActive = false
        mainHandler.removeCallbacks(toolbarUpdate)
        clipboard.stop()
        toolbar?.removeAllViews()
        recentScreenshot = null
        recentScreenshots.stop()
    }

    private fun startScreenshotSuggestions(editor: EditorInfo) {
        recentScreenshot = null
        val supported = editor.contentMimeTypes ?: emptyArray()
        if (passwordField || !supported.any { it.startsWith("image/") || it == "*/*" }) {
            recentScreenshots.stop()
            return
        }
        val session = inputSession
        recentScreenshots.start(supported) { screenshot ->
            if (inputViewActive && inputSession == session) {
                recentScreenshot = screenshot
                scheduleToolbarUpdate()
            }
        }
    }

    private fun scheduleToolbarUpdate() {
        mainHandler.removeCallbacks(toolbarUpdate)
        if (inputViewActive) mainHandler.postDelayed(toolbarUpdate, 40)
    }

    private fun refreshToolbar() {
        val row = toolbar ?: return
        row.removeAllViews()
        if (!inputViewActive) return
        val session = inputSession
        val clipAction = clipboard.peek(currentInputEditorInfo)
        val screenshot = recentScreenshot
        val showScreenshot = screenshot != null &&
            System.currentTimeMillis() - screenshot.modifiedAt in 0L..600_000L &&
            (clipAction == null || screenshot.modifiedAt >= clipAction.timestampMillis)
        if (showScreenshot && screenshot != null) {
            addKey(row, "Print", 1f, "Colar captura de tela recente", true) {
                if (!inputViewActive || inputSession != session) return@addKey
                val connection = currentInputConnection ?: return@addKey
                val editor = currentInputEditorInfo ?: return@addKey
                val error = recentScreenshots.paste(screenshot, connection, editor)
                if (error != null) Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                scheduleToolbarUpdate()
            }.apply {
                textSize = 13f
                setPadding(dp(4), 0, dp(4), 0)
                screenshot.thumbnail?.let { bitmap ->
                    val scale = dp(30).toFloat() / maxOf(bitmap.width, bitmap.height)
                    val thumbnail = BitmapDrawable(resources, bitmap).apply {
                        setBounds(0, 0, (bitmap.width * scale).toInt().coerceAtLeast(1),
                            (bitmap.height * scale).toInt().coerceAtLeast(1))
                    }
                    setCompoundDrawables(thumbnail, null, null, null)
                    compoundDrawablePadding = dp(4)
                }
                layoutParams = (layoutParams as LinearLayout.LayoutParams).apply {
                    width = dp(94)
                    weight = 0f
                }
            }
        } else if (clipAction != null) {
            addKey(row, clipAction.label, 1.15f, clipAction.label, true) {
                if (!inputViewActive || inputSession != session) return@addKey
                val connection = currentInputConnection ?: return@addKey
                val editor = currentInputEditorInfo ?: return@addKey
                val error = clipboard.paste(clipAction.kind, connection, editor)
                if (error != null) Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                scheduleToolbarUpdate()
            }.apply {
                textSize = 13f
                layoutParams = (layoutParams as LinearLayout.LayoutParams).apply {
                    width = dp(94)
                    weight = 0f
                }
            }
        }
        val snapshot = currentWord() ?: return
        PortugueseAutocomplete.suggest(snapshot.prefix).forEach { word ->
            addKey(row, word, 1f, "Completar com " + word) {
                acceptSuggestion(snapshot, word)
            }.apply {
                textSize = 16f
                setSingleLine(true)
                ellipsize = TextUtils.TruncateAt.END
                setPadding(dp(4), 0, dp(4), 0)
            }
        }
    }

    private fun currentWord(): WordSnapshot? {
        if (!inputViewActive || numericField || passwordField || symbols) return null
        val editor = currentInputEditorInfo ?: return null
        val type = editor.inputType
        if (type and InputType.TYPE_MASK_CLASS != InputType.TYPE_CLASS_TEXT ||
            type and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS != 0) return null
        if (type and InputType.TYPE_MASK_VARIATION in setOf(
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
                InputType.TYPE_TEXT_VARIATION_URI
            )) return null
        if (selectionStart < 0 || selectionStart != selectionEnd) return null
        val connection = currentInputConnection ?: return null
        return try {
            if (!connection.getSelectedText(0).isNullOrEmpty()) return null
            val before = connection.getTextBeforeCursor(64, 0)?.toString() ?: return null
            val following = connection.getTextAfterCursor(1, 0)?.toString() ?: return null
            // Complete only at the end of a word, without replacing text to the right.
            if (following.firstOrNull()?.let { isWordCharacter(it) || it.isDigit() || it == '_' } == true) return null
            val prefix = before.takeLastWhile { isWordCharacter(it) }
            if (prefix.length !in 2..48 || selectionStart < prefix.length) return null
            if (prefix.length == before.length && selectionStart > prefix.length) return null
            val boundary = before.dropLast(prefix.length).lastOrNull()
            if (boundary != null && (boundary.isDigit() || boundary in "_@./#")) return null
            WordSnapshot(inputSession, connection, selectionStart, prefix, following)
        } catch (_: RuntimeException) {
            null
        }
    }

    private fun acceptSuggestion(expected: WordSnapshot, word: String) {
        val current = currentWord() ?: return
        if (current.session != expected.session || current.connection !== expected.connection ||
            current.cursor != expected.cursor || current.prefix != expected.prefix ||
            current.following != expected.following) {
            scheduleToolbarUpdate()
            return
        }
        val connection = current.connection
        connection.beginBatchEdit()
        try {
            connection.finishComposingText()
            if (connection.setComposingRegion(current.cursor - current.prefix.length, current.cursor)) {
                val ending = if (current.following.isEmpty()) " " else ""
                connection.commitText(word + ending, 1)
            }
            connection.finishComposingText()
        } finally {
            connection.endBatchEdit()
        }
        scheduleToolbarUpdate()
    }

    private fun isWordCharacter(value: Char) = value.isLetter() ||
        Character.getType(value) == Character.NON_SPACING_MARK.toInt()

    private fun isLandscape() =
        resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    private fun refreshAutomaticShift() {
        if (shift == Shift.LOCKED || numericField || passwordField) return
        val type = currentInputEditorInfo?.inputType ?: return
        shift = if ((currentInputConnection?.getCursorCapsMode(type) ?: 0) != 0) Shift.ONCE else Shift.OFF
    }

    private fun stopRepeatingDelete() {
        repeatingDelete = false
        mainHandler.removeCallbacks(repeatDelete)
    }

    private fun displayCharacter(value: String) =
        if (!symbols && shift != Shift.OFF) value.uppercase(portuguese) else value

    private fun keyBackground(color: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(7).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()
}
