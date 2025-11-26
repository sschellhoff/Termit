package de.sschellhoff.editor

import de.sschellhoff.editor.core.Buffer
import de.sschellhoff.editor.core.Cursor
import de.sschellhoff.editor.core.EditorState
import de.sschellhoff.editor.core.Mode
import de.sschellhoff.editor.ui.LanternUi

class App {
    fun run(initialFilePath: String?) {
        val state = EditorState(
                buffer = Buffer(mutableListOf("")),
        cursor = Cursor(),
        mode = Mode.NORMAL,
        statusMessage =  "new buffer",
        filePath = initialFilePath
        )

        LanternUi().run(state)
    }
}
