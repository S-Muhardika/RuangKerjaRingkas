package com.ruangkerja.companion.ocr

import kotlin.math.abs

data class PdfWord(val text: String, val left: Float, val right: Float, val y: Float, val size: Float)

object PdfTableLayout {
    private const val SAME_LINE = 0.5f
    private const val COLUMN_GAP = 0.9f
    private const val ALIGN_TOLERANCE = 1.5f
    private const val MAX_LABEL_CHARS = 42
    private const val LONG_LABEL_CHARS = 27
    private const val DASH_GAP = 0.3f
    private const val ROW_GAP = 3.5f
    private const val MAX_LABEL_LINES = 2
    private const val MIN_AMOUNT_ROWS = 3
    private const val HEADER_LINES = 3

    private val AMOUNT = Regex(
        "(Rp\\.?\\s*)?(\\(?\\d{1,3}([.,]\\d{3})+(,-|,\\d{2})?\\)?|[xX]{3,}|\\(\\s*[xX]{3,}\\s*\\)|-)(\\s*[+\\-])?"
    )
    private val CURRENCY = Regex("Rp\\.?")
    private val HEADER = Regex("(?i)\\b(debet|debit|kredit|jumlah|saldo)\\b")

    private data class Cell(val words: List<PdfWord>) {
        val text = words.joinToString(" ") { it.text }
        val left = words.first().left
        val right = words.last().right
        val isAmount = AMOUNT.matches(text.trim()) && text.trim() != "-"
        val isDash = text.trim() == "-"
    }

    private class Line(val y: Float, val size: Float, val words: List<PdfWord>) {
        val text = words.joinToString(" ") { it.text }
        private val split = splitCells(words)
        val isProse = split.any { !it.isAmount && it.text.length > MAX_LABEL_CHARS }
        val cells = if (isProse) listOf(Cell(words)) else split
        val hasAmount = !isProse && cells.any { it.isAmount }
    }

    private class Column(var left: Float, var right: Float, var count: Int)

    fun render(words: List<PdfWord>): String? {
        val lines = toLines(words)
        val out = StringBuilder()
        var done = 0
        var found = false
        var i = 0
        while (i < lines.size) {
            if (!lines[i].hasAmount) {
                i++
                continue
            }
            val end = regionEnd(lines, i)
            val columns = columnsOf(lines.subList(i, end + 1))
            val amountRows = lines.subList(i, end + 1).count { it.hasAmount }
            if (amountRows < MIN_AMOUNT_ROWS || columns.size < 2 || readsAsSentences(lines.subList(i, end + 1))) {
                i = end + 1
                continue
            }
            val start = headerStart(lines, done, i)
            for (k in done until start) out.appendLine(lines[k].text)
            out.appendLine()
            appendTable(out, lines.subList(start, end + 1), i - start, columns)
            out.appendLine()
            found = true
            done = end + 1
            i = end + 1
        }
        if (!found) return null
        for (k in done until lines.size) out.appendLine(lines[k].text)
        return out.toString().trim()
    }

    private fun readsAsSentences(lines: List<Line>): Boolean {
        val wordy = lines.count { line ->
            line.isProse || (line.hasAmount && line.cells.any { !it.isAmount && it.text.length > LONG_LABEL_CHARS })
        }
        return wordy * 2 > lines.count { it.hasAmount }
    }

    private fun toLines(words: List<PdfWord>): List<Line> {
        val groups = mutableListOf<MutableList<PdfWord>>()
        for (word in words.filter { it.text.isNotBlank() }.sortedBy { it.y }) {
            val group = groups.lastOrNull()
            if (group != null && abs(word.y - group.first().y) <= SAME_LINE * word.size) group.add(word)
            else groups.add(mutableListOf(word))
        }
        return groups.map { group ->
            Line(group.first().y, group.maxOf { it.size }, group.sortedBy { it.left })
        }
    }

    private fun splitCells(words: List<PdfWord>): List<Cell> {
        val cells = mutableListOf<MutableList<PdfWord>>()
        words.forEachIndexed { index, word ->
            val cell = cells.lastOrNull()
            if (cell != null && !startsAmount(words, index) && joins(cell, word)) cell.add(word)
            else cells.add(mutableListOf(word))
        }
        return cells.map { Cell(it) }
    }

    private fun joins(cell: List<PdfWord>, word: PdfWord): Boolean {
        val previous = cell.last()
        if (CURRENCY.matches(previous.text)) return true
        if (word.text == "+") return word.left - previous.right <= ALIGN_TOLERANCE * word.size
        if (word.text == "-") return word.left - previous.right <= DASH_GAP * word.size
        if (isNumber(previous.text) && isNumber(word.text)) return false
        return word.left - previous.right <= COLUMN_GAP * word.size
    }

    private fun startsAmount(words: List<PdfWord>, index: Int): Boolean {
        if (!CURRENCY.matches(words[index].text)) return false
        val amount = words.getOrNull(index + 1) ?: return false
        if (!isNumber(amount.text)) return false
        val after = words.getOrNull(index + 2) ?: return true
        return after.text == "+" || after.text == "-" || after.left - amount.right > COLUMN_GAP * after.size
    }

    private fun isNumber(text: String): Boolean = text != "-" && AMOUNT.matches(text)

    private fun regionEnd(lines: List<Line>, first: Int): Int {
        var end = first
        var labels = 0
        var k = first + 1
        while (k < lines.size) {
            val line = lines[k]
            if (line.y - lines[k - 1].y > ROW_GAP * line.size) break
            if (line.hasAmount) {
                end = k
                labels = 0
            } else if (++labels > MAX_LABEL_LINES) {
                break
            }
            k++
        }
        return end
    }

    private fun columnsOf(lines: List<Line>): List<Column> {
        val columns = mutableListOf<Column>()
        val amounts = lines.flatMap { line -> line.cells.filter { it.isAmount }.map { it to line.size } }
        for ((cell, size) in amounts.sortedBy { it.first.right }) {
            val column = columns.lastOrNull()
            if (column != null && cell.right - column.right <= ALIGN_TOLERANCE * size) {
                column.left = minOf(column.left, cell.left)
                column.right = cell.right
                column.count++
            } else {
                columns.add(Column(cell.left, cell.right, 1))
            }
        }
        return columns
    }

    private fun headerStart(lines: List<Line>, done: Int, first: Int): Int {
        var start = first
        var k = first - 1
        while (k >= done && first - k <= HEADER_LINES) {
            if (lines[k + 1].y - lines[k].y > ROW_GAP * lines[k].size) break
            if (HEADER.containsMatchIn(lines[k].text) && lines[k].words.none { isNumber(it.text) }) start = k
            k--
        }
        return start
    }

    private fun appendTable(out: StringBuilder, lines: List<Line>, headerCount: Int, columns: List<Column>) {
        val body = lines.drop(headerCount).map { line ->
            val slots = Array(columns.size * 2 + 1) { mutableListOf<String>() }
            for (cell in line.cells) slots[bodySlot(cell, columns, line.size)].add(cell.text)
            slots
        }
        val textSlots = (0..columns.size).map { it * 2 }.filter { slot -> body.any { it[slot].isNotEmpty() } }.toSet()
        val header = lines.take(headerCount).map { line ->
            val slots = Array(columns.size * 2 + 1) { mutableListOf<String>() }
            for (word in line.words) slots[headerSlot(word, columns, textSlots)].add(word.text)
            slots
        }
        val rows = (header + body).map { slots -> slots.map { it.joinToString(" ").replace('|', '/') } }
        val used = rows.first().indices.filter { slot -> rows.any { it[slot].isNotEmpty() } }
        rows.forEachIndexed { index, row ->
            out.appendLine(used.joinToString(" | ", "| ", " |") { row[it] })
            if (index == 0) out.appendLine(used.joinToString(" | ", "| ", " |") { "---" })
        }
    }

    private fun bodySlot(cell: Cell, columns: List<Column>, size: Float): Int {
        if (cell.isAmount || cell.isDash) {
            val nearest = columns.indices.minByOrNull { abs(columns[it].right - cell.right) } ?: 0
            if (abs(columns[nearest].right - cell.right) <= ALIGN_TOLERANCE * 2 * size) return nearest * 2 + 1
        }
        return columns.count { it.right <= cell.left } * 2
    }

    private fun headerSlot(word: PdfWord, columns: List<Column>, textSlots: Set<Int>): Int {
        val center = (word.left + word.right) / 2
        val index = columns.indexOfFirst { center >= it.left - word.size && center <= it.right + word.size }
        if (index >= 0) return index * 2 + 1
        val between = columns.count { it.right <= center } * 2
        if (between == 0 || between in textSlots) return between
        val nearest = columns.indices.minBy { abs((columns[it].left + columns[it].right) / 2 - center) }
        return nearest * 2 + 1
    }
}
