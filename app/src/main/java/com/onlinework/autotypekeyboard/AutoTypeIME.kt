
package com.onlinework.autotypekeyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.os.Handler
import android.os.Looper

class AutoTypeIME : InputMethodService() {

    private val handler = Handler(Looper.getMainLooper())
    private var isTyping = false
    private var currentIndex = 0
    private var savedText = ""

    private lateinit var textBox: EditText
    private lateinit var startButton: Button

    override fun onCreateInputView(): View {

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(16, 16, 16, 16)

        textBox = EditText(this)
        textBox.hint = "Enter your text here"
        textBox.minLines = 3

        val saveButton = Button(this)
        saveButton.text = "Save Text"

        startButton = Button(this)
        startButton.text = "Start Auto Typing"

        val stopButton = Button(this)
        stopButton.text = "Stop"

        layout.addView(textBox)
        layout.addView(saveButton)
        layout.addView(startButton)
        layout.addView(stopButton)

        saveButton.setOnClickListener {
            savedText = textBox.text.toString()
            getSharedPreferences("AutoType", MODE_PRIVATE)
                .edit()
                .putString("savedText", savedText)
                .apply()
        }

        savedText = getSharedPreferences("AutoType", MODE_PRIVATE)
            .getString("savedText", "") ?: ""

        textBox.setText(savedText)

        startButton.setOnClickListener {
            savedText = textBox.text.toString()
            currentIndex = 0
            isTyping = true
            typeNextCharacter()
        }

        stopButton.setOnClickListener {
            isTyping = false
            handler.removeCallbacksAndMessages(null)
        }

        return layout
    }

    private fun typeNextCharacter() {
        if (!isTyping || currentIndex >= savedText.length) {
            isTyping = false
            return
        }

        val connection: InputConnection? = currentInputConnection

        if (connection == null) {
            isTyping = false
            return
        }

        connection.commitText(
            savedText[currentIndex].toString(), 1
        )

        currentIndex++

        handler.postDelayed({
            typeNextCharacter()
        }, 50)
    }
}
