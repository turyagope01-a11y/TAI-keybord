
package com.tai.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.view.Gravity
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout

class TaiKeyboardService : InputMethodService() {

    override fun onCreateInputView(): View {
        val keyboard = LinearLayout(this)
        keyboard.orientation = LinearLayout.VERTICAL
        keyboard.setBackgroundColor(Color.rgb(20, 24, 45))
        keyboard.setPadding(5, 8, 5, 8)

        val rows = listOf(
            listOf("q","w","e","r","t","y","u","i","o","p"),
            listOf("a","s","d","f","g","h","j","k","l"),
            listOf("z","x","c","v","b","n","m"),
            listOf("?123", "🌐", ",", "SPACE", ".", "⌫", "↵")
        )

        for (row in rows) {
            val line = LinearLayout(this)
            line.gravity = Gravity.CENTER
            line.orientation = LinearLayout.HORIZONTAL

            for (key in row) {
                val button = Button(this)
                button.text = key
                button.textSize = 16f
                button.setTextColor(Color.WHITE)
                button.setBackgroundColor(Color.rgb(55, 62, 95))

                val params = LinearLayout.LayoutParams(
                    0,
                    52,
                    if (key == "SPACE") 3f else 1f
                )
                params.setMargins(2, 3, 2, 3)
                line.addView(button, params)

                button.setOnClickListener {
                    val ic: InputConnection? = currentInputConnection
                    when (key) {
                        "SPACE" -> ic?.commitText(" ", 1)
                        "⌫" -> ic?.deleteSurroundingText(1, 0)
                        "↵" -> ic?.commitText("\n", 1)
                        "?123", "🌐" -> { }
                        else -> ic?.commitText(key, 1)
                    }
                }
            }
            keyboard.addView(
                line,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
        return keyboard
    }
}
