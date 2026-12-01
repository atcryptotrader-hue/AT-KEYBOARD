package com.attech.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * AT-KEYBOARD prototype. Letters/digits are encoded in Unicode Private Use Area
 * (PUA), so a matching font is required to display them outside this keyboard.
 */
class ATKeyboardService : InputMethodService() {
    private val blue = Color.rgb(0, 44, 105)
    private val cyan = Color.rgb(0, 190, 235)
    private var page = 0 // 0 letters, 1 digits

    // Stable code assignments: A..Z = U+E000..U+E019, digits 0..9 = U+E01A..U+E023
    private fun letterCode(ch: Char) = (0xE000 + (ch - 'A')).toChar().toString()
    private fun digitCode(d: Int) = (0xE01A + d).toChar().toString()

    override fun onCreateInputView(): View = buildKeyboard()

    private fun buildKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(6, 8, 6, 8)
            setBackgroundColor(Color.rgb(228, 242, 255))
        }
        val title = TextView(this).apply {
            text = if (page == 0) "AT-KEYBOARD  •  ALPHABET" else "AT-KEYBOARD  •  CHIFFRES"
            setTextColor(blue); textSize = 15f; typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER; setPadding(4, 5, 4, 9)
        }
        root.addView(title, LinearLayout.LayoutParams(-1, -2))
        if (page == 0) {
            val rows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
            rows.forEachIndexed { idx, row ->
                val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
                row.forEach { ch -> line.addView(key(ch.toString(), letterCode(ch)), weightParams()) }
                if (idx == 2) {
                    line.addView(actionKey("⌫") { currentInputConnection?.deleteSurroundingText(1, 0) }, weightParams())
                }
                root.addView(line, rowParams())
            }
        } else {
            val rows = listOf("12345", "67890")
            rows.forEach { row ->
                val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
                row.forEach { c -> val d = c.digitToInt(); line.addView(key(c.toString(), digitCode(d)), weightParams()) }
                root.addView(line, rowParams())
            }
        }
        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        controls.addView(actionKey(if (page == 0) "123" else "ABC") { page = 1 - page; setInputView(buildKeyboard()) }, weightParams(1.2f))
        controls.addView(actionKey("Espace") { currentInputConnection?.commitText(" ", 1) }, weightParams(3f))
        controls.addView(actionKey("↵") { currentInputConnection?.commitText("\n", 1) }, weightParams(1.2f))
        root.addView(controls, rowParams())
        val hint = TextView(this).apply {
            text = "Prototype PUA : police AT nécessaire pour afficher les signes dans les autres applications."
            textSize = 10f; setTextColor(Color.DKGRAY); gravity = Gravity.CENTER; setPadding(3, 5, 3, 2)
        }
        root.addView(hint, LinearLayout.LayoutParams(-1, -2))
        return root
    }

    private fun rowParams() = LinearLayout.LayoutParams(-1, 52).apply { bottomMargin = 4 }
    private fun weightParams(w: Float = 1f) = LinearLayout.LayoutParams(0, -1, w).apply { setMargins(2, 2, 2, 2) }

    private fun key(label: String, output: String): View = Button(this).apply {
        text = label
        textSize = 18f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.WHITE)
        isAllCaps = false
        background = rounded(blue)
        setPadding(0, 0, 0, 0)
        setOnClickListener { currentInputConnection?.commitText(output, 1) }
    }

    private fun actionKey(label: String, action: () -> Unit): View = Button(this).apply {
        text = label; textSize = 15f; isAllCaps = false; setTextColor(blue)
        background = rounded(Color.rgb(190, 226, 255)); setOnClickListener { action() }
    }

    private fun rounded(color: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = 12f; setStroke(1, cyan)
    }
}
