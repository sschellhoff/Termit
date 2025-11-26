package de.sschellhoff.editor

import de.sschellhoff.editor.core.Buffer
import de.sschellhoff.editor.core.Cursor
import de.sschellhoff.editor.core.EditorState
import de.sschellhoff.editor.core.Mode
import de.sschellhoff.editor.ui.LanternUi

class App {
    fun run() {
        val filePath = null

        val state = EditorState(
            buffer = Buffer(mutableListOf("")),
            cursor = Cursor(0, 0),
            mode = Mode.NORMAL,
            statusMessage =  "NORMAL -- Kotlin + Laterna",
            filePath = filePath
        )

        LanternUi().run(state)
    }
}