package de.sschellhoff.editor.core

import java.io.File

class CommandLineExecutor {

    /**
     * Returns false if the application should exit.
     */
    fun execute(state: EditorState, command: String): Boolean {
        val trimmed = command.trim()
        if (trimmed.isEmpty()) {
            state.statusMessage = ""
            return true
        }

        return when {
            trimmed == "q" -> {
                // :q
                false
            }
            trimmed == "w" -> {
                // :w
                saveToFile(state)
                true
            }
            trimmed == "wq" -> {
                // :wq
                saveToFile(state)
                false
            }
            trimmed.startsWith("w ") -> {
                // :w filename
                val fileName = trimmed.removePrefix("w ").trim()
                state.filePath = fileName
                saveToFile(state)
                true
            }
            else -> {
                state.statusMessage = "Unknown command: $trimmed"
                true
            }
        }
    }

    private fun saveToFile(state: EditorState) {
        val path = state.filePath
        if (path == null) {
            state.statusMessage = "No file name"
            return
        }

        try {
            File(path).writeText(state.buffer.lines.joinToString("\n"))
            state.statusMessage = "Written to $path"
        } catch (e: Exception) {
            state.statusMessage = "Error writing to $path: ${e.message}"
        }
    }
}