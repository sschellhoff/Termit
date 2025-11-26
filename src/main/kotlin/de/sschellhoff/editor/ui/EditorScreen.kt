package de.sschellhoff.editor.ui

import com.googlecode.lanterna.SGR
import com.googlecode.lanterna.TerminalPosition
import com.googlecode.lanterna.TerminalSize
import com.googlecode.lanterna.TextColor
import com.googlecode.lanterna.screen.Screen
import de.sschellhoff.editor.core.EditorState
import de.sschellhoff.editor.core.Mode

class EditorScreen(private val screen: Screen) {

    fun render(state: EditorState) {
        screen.clear()
        val size: TerminalSize = screen.terminalSize

        val textAreaRows = size.rows - 1

        // 1. Draw buffer lines
        for (viewRow in 0 until textAreaRows) { // last row = status bar
            val bufferRow = state.topRow + viewRow
            val line = state.buffer.getLine(bufferRow)

            val lineSlice = if (state.leftCol < line.length) {
                // Take substring from leftCol, up to visible width
                val from = state.leftCol
                val to = (from + size.columns).coerceAtMost(line.length)
                line.substring(from, to)
            } else {
                "" // leftCol beyond line length -> empty
            }

            val textGraphics = screen.newTextGraphics()
            textGraphics.putString(0, viewRow, lineSlice)
        }

        // 2. Draw last line: either status bar or command line
        when (state.mode) {
            Mode.COMMAND_LINE -> drawCommandLine(state, size)
            else -> drawStatusBar(state, size)
        }

        // 3. Set cursor
        when (state.mode) {
            Mode.COMMAND_LINE -> {
                val prefix = ":"
                val col = (prefix.length + state.commandLineText.length)
                    .coerceAtMost(size.columns - 1)
                screen.cursorPosition = TerminalPosition(col, size.rows - 1)
            }
            else -> {
                // Map buffer row to screen row using topRow
                val cursorViewRow =
                    (state.cursor.row - state.topRow).coerceIn(0, textAreaRows - 1)

                // Map buffer col to screen column using leftCol
                val cursorViewCol =
                    (state.cursor.col - state.leftCol).coerceIn(0, size.columns - 1)

                screen.cursorPosition = TerminalPosition(cursorViewCol, cursorViewRow)
            }
        }

        // 4. Refresh
        screen.refresh()
    }

    private fun drawStatusBar(state: EditorState, size: TerminalSize) {
        val textGraphics = screen.newTextGraphics()
        textGraphics.setBackgroundColor(TextColor.ANSI.BLUE)
        textGraphics.setForegroundColor(TextColor.ANSI.WHITE)
        textGraphics.enableModifiers(SGR.BOLD)

        val modeText = when (state.mode) {
            Mode.NORMAL -> "-- NORMAL --"
            Mode.INSERT -> "-- INSERT --"
            Mode.COMMAND_LINE -> "-- CMD --"
        }

        val status = "$modeText  ${state.statusMessage}"
        val padded = status.padEnd(size.columns, ' ').take(size.columns)

        textGraphics.putString(0, size.rows - 1, padded)
    }

    private fun drawCommandLine(state: EditorState, size: TerminalSize) {
        val textGraphics = screen.newTextGraphics()
        textGraphics.setBackgroundColor(TextColor.ANSI.BLACK)
        textGraphics.setForegroundColor(TextColor.ANSI.WHITE)
        textGraphics.disableModifiers(SGR.BOLD)

        val cmd = ":" + state.commandLineText
        val padded = cmd.padEnd(size.columns, ' ').take(size.columns)

        textGraphics.putString(0, size.rows - 1, padded)
    }
}