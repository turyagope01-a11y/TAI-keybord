package com.tai.keyboard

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

class TaiKeyboardService : InputMethodService() {

    private var isShift = false
    private var isBangla = false

    private val englishRows = listOf(
        listOf("q","w","e","r","t","y","u","i","o","p"),
        listOf("a","s","d","f","g","h","j","k","l"),
        listOf("⇧","z","x","c","v","b","n","m","⌫"),
        listOf("?123",",","🌐","English","বাংলা",".","↵")
    )

    private val banglaRows = listOf(
        listOf("অ","আ","ই","ঈ","উ","ঊ","এ","ঐ","ও"),
        listOf("ক","খ","গ","ঘ","চ","ছ","জ","ঝ","ট"),
        listOf("⇧","ত","থ","দ","ধ","ন","প","ব","⌫"),
        listOf("?123",",","🌐","বাংলা","English",".","↵")
    )

    override fun onCreateInputView(): View {
        return createKeyboard()
    }

    private fun createKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4, 8, 4, 8)
            setBackgroundColor(Color.rgb(22, 25, 42))
        }

        val title = Button(this).apply {
            text = "TAI Keyboard"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            textSize = 16f
        }
        root.addView(title)

        val rows = if (isBangla) banglaRows else englishRows

        rows.forEach { row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            row.forEach { key ->
                val button = Button(this).apply {
                    text = when {
                        key == "English" || key == "বাংলা" -> key
                        key.length == 1 && isShift && !isBangla ->
                            key.uppercase()
                        else -> key
                    }
                    textSize = if (key.length > 2) 11f else 17f
                    setTextColor(Color.WHITE)
                    background = GradientDrawable().apply {
                        setColor(Color.rgb(54, 62, 91))
                        cornerRadius = 12f
                    }
                    isAllCaps = false
                    setPadding(0, 0, 0, 0)
                    setOnClickListener {
                        handleKey(key)
                    }
                }

                val weight = when (key) {
                    "English", "বাংলা" -> 1.7f
                    "🌐", "?123" -> 1.2f
                    else -> 1f
                }

                line.addView(
                    button,
                    LinearLayout.LayoutParams(
                        0,
                        52,
                        weight
                    ).apply {
                        setMargins(2, 3, 2, 3)
                    }
                )
            }

            root.addView(
                line,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }

        val spaceRow = LinearLayout(this).apply {
            gravity = Gravity.CENTER
        }

        val space = Button(this).apply {
            text = "SPACE"
            textSize = 14f
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.rgb(75, 85, 125))
                cornerRadius = 12f
            }
            setOnClickListener {
                currentInputConnection?.commitText(" ", 1)
            }
        }

        spaceRow.addView(
            space,
            LinearLayout.LayoutParams(
                0,
                48,
                1f
            ).apply {
                setMargins(4, 3, 4, 3)
            }
        )

        root.addView(spaceRow)

        return root
    }

    private fun handleKey(key: String) {
        val connection: InputConnection =
            currentInputConnection ?: return

        when (key) {
            "⇧" -> {
                isShift = !isShift
                setInputView(createKeyboard())
            }

            "⌫" -> {
                connection.deleteSurroundingText(1, 0)
            }

            "↵" -> {
                connection.commitText("\n", 1)
            }

            "🌐" -> {
                switchToNextInputMethod(false)
            }

            "English" -> {
                isBangla = false
                setInputView(createKeyboard())
            }

            "বাংলা" -> {
                isBangla = true
                setInputView(createKeyboard())
            }

            "?123" -> {
                connection.commitText("", 1)
            }

            "," , "." -> {
                connection.commitText(key, 1)
            }

            else -> {
                val output = if (isShift && !isBangla) {
                    key.uppercase()
                } else {
                    key
                }

                connection.commitText(output, 1)
                if (isShift) {
                    isShift = false
                    setInputView(createKeyboard())
                }
            }
        }
    }
}
