package de.sschellhoff.editor.core

data class EditorState(
    val buffer: Buffer,
    val cursor: Cursor,
    var mode: Mode,
    var statusMessage: String = "",
    var commandLineText: String = "",
    var filePath: String? = null,

    var topRow: Int = 0,
    var leftCol: Int = 0
)