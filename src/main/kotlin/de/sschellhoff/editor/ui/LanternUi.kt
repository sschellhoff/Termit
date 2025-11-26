package de.sschellhoff.editor.ui

import com.googlecode.lanterna.input.KeyStroke
import com.googlecode.lanterna.screen.TerminalScreen
import com.googlecode.lanterna.terminal.DefaultTerminalFactory
import de.sschellhoff.editor.core.CommandHandler
import de.sschellhoff.editor.core.EditorState

class LanternUi {
    fun run(initialState: EditorState) {
        val terminal = DefaultTerminalFactory().createTerminal()
        val screen = TerminalScreen(terminal)
        screen.startScreen()
        screen.cursorPosition = null

        val editorScreen = EditorScreen(screen)
        val commandHandler = CommandHandler()

        val state = initialState
        var running = true

        try {
            while (running) {
                val size = screen.terminalSize
                val textAreaRows = size.rows - 1

                commandHandler.visibleTextRows = textAreaRows
                commandHandler.visibleColumns = size.columns

                editorScreen.render(state)
                val key: KeyStroke = screen.readInput()
                running = commandHandler.handleKey(state, key)
            }
        } finally {
            screen.stopScreen()
        }
    }
}