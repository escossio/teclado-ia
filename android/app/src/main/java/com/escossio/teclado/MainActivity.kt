package com.escossio.teclado

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.View
import android.view.WindowInsets
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val backgroundColor = Color.rgb(21, 27, 36)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
        } else {
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        }

        val scroll = ScrollView(this).apply {
            setBackgroundColor(backgroundColor)
            isFillViewport = true
            clipToPadding = false
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }
        scroll.addView(content)
        scroll.setOnApplyWindowInsetsListener { view, insets ->
            if (Build.VERSION.SDK_INT >= 30) {
                val bars = insets.getInsets(
                    WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
                        or WindowInsets.Type.ime()
                )
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            } else {
                @Suppress("DEPRECATION")
                view.setPadding(
                    insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
                    insets.systemWindowInsetRight, insets.systemWindowInsetBottom
                )
            }
            insets
        }

        content.addView(label("Teclado", 30f).apply {
            setTypeface(typeface, Typeface.BOLD)
        })
        content.addView(label("Simples, em português e sem conexão com a internet.", 17f))
        status = label("", 15f)
        content.addView(status, spaced())
        content.addView(actionButton("1. Habilitar teclado") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }, spaced())
        content.addView(actionButton("2. Selecionar teclado") {
            getSystemService(InputMethodManager::class.java).showInputMethodPicker()
        }, spaced())
        content.addView(label("Experimente aqui", 20f), spaced(24))
        content.addView(EditText(this).apply {
            hint = "Toque para escrever"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.rgb(178, 187, 201))
            textSize = 19f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            minLines = 4
            gravity = android.view.Gravity.TOP or android.view.Gravity.START
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = GradientDrawable().apply {
                setColor(Color.rgb(39, 49, 62))
                cornerRadius = dp(10).toFloat()
            }
            isSaveEnabled = false
        }, spaced())
        content.addView(label(
            "Toque em uma sugestão para completar a palavra. Segure um número para usar " +
                "o símbolo indicado e uma vogal para escolher um acento. O atalho Colar aparece " +
                "quando há conteúdo compatível copiado. Segure a seta de maiúsculas para " +
                "travá-las. Use a tecla de troca para escolher outro teclado.", 16f
        ), spaced(20))
        content.isFocusableInTouchMode = true
        content.requestFocus()
        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        val manager = getSystemService(InputMethodManager::class.java)
        val enabled = manager.enabledInputMethodList.any { it.packageName == packageName }
        val selected = Settings.Secure.getString(
            contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD
        )?.startsWith("$packageName/") == true
        status.text = when {
            selected -> "Teclado selecionado. Pronto para usar."
            enabled -> "Teclado habilitado. Agora selecione-o."
            else -> "Habilite o teclado nas configurações do Android."
        }
        status.setTextColor(Color.rgb(169, 204, 255))
    }

    private fun label(value: String, size: Float) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(Color.WHITE)
        setLineSpacing(dp(3).toFloat(), 1f)
    }

    private fun actionButton(value: String, action: () -> Unit) = Button(this).apply {
        text = value
        textSize = 17f
        isAllCaps = false
        minHeight = dp(52)
        setOnClickListener { action() }
    }

    private fun spaced(top: Int = 12) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = dp(top) }

    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()
}
