package de.sschellhoff.editor.core

import com.googlecode.lanterna.input.KeyStroke
import com.googlecode.lanterna.input.KeyType

class CommandHandler {

    private val commandLineExecutor = CommandLineExecutor()

    var visibleTextRows: Int = 0
    var visibleColumns: Int = 0

    fun handleKey(state: EditorState, key: KeyStroke): Boolean {
        // Return false if the app should exit
        return when (state.mode) {
            Mode.NORMAL -> handleNormalMode(state, key)
            Mode.INSERT -> handleInsertMode(state, key)
            Mode.COMMAND_LINE -> handleCommandLineMode(state, key)
        }
    }

    private fun handleNormalMode(state: EditorState, key: KeyStroke): Boolean {
        if (key.keyType == KeyType.Character && key.character != null) {
            when (key.character) {
                'i' -> {
                    state.mode = Mode.INSERT
                    state.statusMessage = "INSERT"
                    return true
                }
                'h' -> moveLeft(state)
                'j' -> moveDown(state)
                'k' -> moveUp(state)
                'l' -> moveRight(state)
                ':' -> {
                    state.mode = Mode.COMMAND_LINE
                    state.commandLineText = ""
                    state.statusMessage = ""
                    return true
                }
                'q' -> return false // quit
            }
        }
        return true
    }

    private fun handleInsertMode(state: EditorState, key: KeyStroke): Boolean {
        when (key.keyType) {
            KeyType.Escape -> {
                state.mode = Mode.NORMAL
                state.statusMessage = "NORMAL"
            }
            KeyType.Backspace -> {
                state.buffer.deleteChar(state.cursor.row, state.cursor.col)
                if (state.cursor.col > 0) state.cursor.col--
            }
            KeyType.Character -> {
                val ch = key.character ?: return true
                state.buffer.insertChar(state.cursor.row, state.cursor.col, ch)
                state.cursor.col++
            }
            KeyType.Enter -> {
                val line = state.buffer.getLine(state.cursor.row)
                val left = line.substring(0, state.cursor.col)
                val right = line.substring(state.cursor.col)

                state.buffer.setLine(state.cursor.row, left)
                state.buffer.lines.add(state.cursor.row + 1, right)
                state.cursor.row++
                state.cursor.col = 0
                clampCursorCol(state)
            }
            else -> { /* ignore for now */ }
        }
        scrollToKeepCursorVisible(state)
        return true
    }

    private fun handleCommandLineMode(state: EditorState, key: KeyStroke): Boolean {
        when (key.keyType) {
            KeyType.Escape -> {
                // Cancel command-line mode
                state.mode = Mode.NORMAL
                state.commandLineText = ""
                // Don't change statusMessage; could show last info
            }

            KeyType.Backspace -> {
                if (state.commandLineText.isNotEmpty()) {
                    state.commandLineText =
                        state.commandLineText.dropLast(1)
                }
            }

            KeyType.Enter -> {
                // Execute the command and leave COMMAND_LINE mode
                val cmd = state.commandLineText
                state.commandLineText = ""
                state.mode = Mode.NORMAL
                return commandLineExecutor.execute(state, cmd)
            }

            KeyType.Character -> {
                val ch = key.character ?: return true
                state.commandLineText += ch
            }

            else -> { /* ignore */ }
        }
        return true
    }

    private fun moveLeft(state: EditorState) {
        if (state.cursor.col > 0) state.cursor.col--
        clampCursorCol(state)
        scrollToKeepCursorVisible(state)
    }

    private fun moveRight(state: EditorState) {
        val lineLen = state.buffer.getLine(state.cursor.row).length
        if (state.cursor.col < lineLen) state.cursor.col++
        clampCursorCol(state)
        scrollToKeepCursorVisible(state)
    }

    private fun moveUp(state: EditorState) {
        if (state.cursor.row > 0) {
            state.cursor.row--
            clampCursorCol(state)
            scrollToKeepCursorVisible(state)
        }
    }

    private fun moveDown(state: EditorState) {
        if (state.cursor.row < state.buffer.lineCount() - 1) {
            state.cursor.row++
            clampCursorCol(state)
            scrollToKeepCursorVisible(state)
        }
    }

    private fun clampCursorCol(state: EditorState) {
        val lineLen = state.buffer.getLine(state.cursor.row).length
        state.cursor.col = state.cursor.col.coerceAtMost(lineLen)
    }

    private fun scrollToKeepCursorVisible(state: EditorState) {
        if (visibleTextRows <= 0 || visibleColumns <= 0) return

        // vertical visible range: [topRow, topRow + visibleTextRows - 1]
        run {
            val minRow = state.topRow
            val maxRow = state.topRow + visibleTextRows - 1

            if (state.cursor.row < minRow) {
                state.topRow = state.cursor.row
            } else if (state.cursor.row > maxRow) {
                state.topRow = state.cursor.row - visibleTextRows + 1
            }

            val maxTop = (state.buffer.lineCount() - visibleTextRows).coerceAtLeast(0)
            state.topRow = state.topRow.coerceIn(0, maxTop)
        }

        // horizontal visible range: [leftCol, leftCol + visibleColumns - 1]
        run {
            val minCol = state.leftCol
            val maxCol = state.leftCol + visibleColumns - 1

            if (state.cursor.col < minCol) {
                state.leftCol = state.cursor.col
            } else if (state.cursor.col > maxCol) {
                state.leftCol = state.cursor.col - visibleColumns + 1
            }

            // We don't know a global max width, but we can clamp to current line length
            val lineLen = state.buffer.getLine(state.cursor.row).length
            val maxLeft = (lineLen - visibleColumns).coerceAtLeast(0)
            state.leftCol = state.leftCol.coerceIn(0, maxLeft)
        }
    }
}