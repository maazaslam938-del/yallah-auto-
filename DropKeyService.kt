package com.example.dropkey

import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.Toast
import android.view.inputmethod.EditorInfo

class DropKeyService : InputMethodService() {

    private var autoDropEnabled = true
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreateInputView(): View {
        // Root layout
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(0xFF000000.toInt()) // Dark background

        // Top bar (Auto Drop Toggle jaisa screenshot me hai)
        val topBar = LinearLayout(this)
        topBar.orientation = LinearLayout.HORIZONTAL
        val toggleBtn = Button(this)
        toggleBtn.text = "Auto Drop: ON"
        toggleBtn.setOnClickListener {
            autoDropEnabled = !autoDropEnabled
            toggleBtn.text = if (autoDropEnabled) "Auto Drop: ON" else "Auto Drop: OFF"
        }
        topBar.addView(toggleBtn)
        root.addView(topBar)

        // Keyboard Grid (QWERTY)
        val grid = GridLayout(this)
        grid.columnCount = 10 // 10 keys per row (qwertyuiop)

        val keys = listOf(
            "q","w","e","r","t","y","u","i","o","p",
            "a","s","d","f","g","h","j","k","l",
            "z","x","c","v","b","n","m"
        )

        for (key in keys) {
            val btn = Button(this)
            btn.text = key
            btn.textSize = 18f
            btn.setBackgroundColor(0xFF333333.toInt())
            btn.setTextColor(0xFFFFFFFF.toInt())
            
            // Har button ka size
            val params = GridLayout.LayoutParams()
            params.width = 0
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            params.setMargins(4, 4, 4, 4)
            btn.layoutParams = params

            btn.setOnClickListener {
                sendCharacter(key)
            }
            grid.addView(btn)
        }
        root.addView(grid)

        // Bottom row: 123, Space, Backspace, Send
        val bottomRow = LinearLayout(this)
        bottomRow.orientation = LinearLayout.HORIZONTAL
        
        // Space Button
        val spaceBtn = Button(this)
        spaceBtn.text = "space"
        spaceBtn.setOnClickListener { sendCharacter(" ") }
        bottomRow.addView(spaceBtn)

        // Backspace
        val backBtn = Button(this)
        backBtn.text = "⌫"
        backBtn.setOnClickListener { deleteCharacter() }
        bottomRow.addView(backBtn)

        root.addView(bottomRow)

        return root
    }

    // Character type aur foran send karne ka function
    private fun sendCharacter(char: String) {
        val ic = currentInputConnection ?: return
        
        // Pehle character type karo
        ic.commitText(char, 1)

        // Agar Auto Drop ON hai, toh foran Send/Enter event bhejo
        if (autoDropEnabled) {
            // Chhota sa delay taaki game text process kar le (120ms jaisa screenshot me hai)
            handler.postDelayed({
                // Method 1: IME_ACTION_SEND try karo
                ic.performEditorAction(EditorInfo.IME_ACTION_SEND)
                
                // Method 2: KeyEvent ENTER bhejo (backup)
                val enterDown = KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)
                val enterUp = KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER)
                ic.sendKeyEvent(enterDown)
                ic.sendKeyEvent(enterUp)
                
            }, 120) // 120ms delay, jaisa aapke screenshot me likha hai
        }
    }

    // Backspace function
    private fun deleteCharacter() {
        val ic = currentInputConnection ?: return
        ic.deleteSurroundingText(1, 0)
    }
}
