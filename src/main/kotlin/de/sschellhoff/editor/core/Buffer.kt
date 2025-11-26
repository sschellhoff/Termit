package de.sschellhoff.editor.core

class Buffer(
    val lines: MutableList<String> = mutableListOf("")
) {
    fun lineCount(): Int = lines.size

    fun getLine(row: Int): String =
        lines.getOrElse(row) { "" }

    fun setLine(row: Int, value: String) {
        while (row >= lines.size) {
            lines.add("")
        }
        lines[row] = value
    }

    fun insertChar(row: Int, column: Int, character: Char) {
        val line = getLine(row)
        val columnInBounds = column.coerceIn(0, line.length)
        val newLine = line.take(columnInBounds) + character + line.substring(columnInBounds)
        setLine(row, newLine)
    }

    fun deleteChar(row: Int, column: Int) {
        val line = getLine(row)
        if (line.isEmpty() || column <= 0 || column > line.length) return
        val newLine = line.removeRange(column - 1, column)
        setLine(row, newLine)
    }
}