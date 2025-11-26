package de.sschellhoff.editor.ui

import com.googlecode.lanterna.screen.TerminalScreen
import com.googlecode.lanterna.terminal.DefaultTerminalFactory
import de.sschellhoff.editor.core.CommandHandler
import de.sschellhoff.editor.core.EditorState

class LanternUi {
    fun run(state: EditorState) {
        val terminal = DefaultTerminalFactory().createTerminal()
        val screen = TerminalScreen(terminal).apply {
            startScreen()
            cursorPosition = null
        }

        val editorScreen = EditorScreen(screen)
        val commandHandler = CommandHandler()

        var running = true

        try {
            while (running) {
                val size = screen.terminalSize
                val textAreaRows = size.rows - 1

                commandHandler.visibleTextRows = textAreaRows
                commandHandler.visibleColumns = size.columns

                editorScreen.render(state)
                val key = screen.readInput()
                running = commandHandler.handleKey(state, key)
            }
        } finally {
            screen.stopScreen()
        }
    }
}
