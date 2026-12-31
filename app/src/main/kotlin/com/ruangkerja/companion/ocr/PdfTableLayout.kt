package com.ruangkerja.companion.ocr

import kotlin.math.abs

data class PdfWord(val text: String, val left: Float, val right: Float, val y: Float, val size: Float)

object PdfTableLayout {
    private const val SAME_LINE = 0.5f
    private const val COLUMN_GAP = 0.9f
    private const val ALIGN_TOLERANCE = 1.5f
    private const val MAX_LABEL_CHARS = 42
    private const val LONG_LABEL_CHARS = 27
    private const val ROW_GAP = 3.5f
    private const val MAX_LABEL_LINES = 2
    private const val MIN_AMOUNT_ROWS = 3
    private const val HEADER_LINES = 3
    private const val MIN_LIST_ROWS = 8
    private const val MAX_ENTRY_CELLS = 4

    private val AMOUNT = Regex(
        "(Rp\\.?\\s*)?(\\(?\\d{1,4}([.,]\\d{3})+(,-|,\\d{2})?\\)?|[xX]{3,}|\\(\\s*[xX]{3,}\\s*\\)|-)(\\s*[+\\-])?"
    )
    private val CURRENCY = Regex("Rp\\.?")
    private val GLUED_CURRENCY = Regex("(.*[a-z])(Rp\\.?)")
    private val LEADING_DIGITS = Regex("\\d{1,2}")
    private val SIDE = Regex("(?i)debet|debit|kredit|D|K")
    private val NOTE_MARKER = Regex("^[a-z]\\.\\s")
    private val NUMBER_ONLY = Regex("\\d{1,2}")
    private val MONTH = Regex("(?i)^(jan|feb|mar|apr|mei|jun|jul|agu|sep|okt|nov|des)\\b")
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

    private class Column(var left: Float, var right: Float)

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
            val listed = numberedRun(lines, i)
            if (listed >= MIN_LIST_ROWS) {
                val start = headerStart(lines, done, i)
                for (k in done until start) out.appendLine(lines[k].text)
                appendList(out, lines.subList(start, i), lines.subList(i, i + listed))
                found = true
                i += listed
                done = i
                continue
            }
            val end = regionEnd(lines, i)
            val start = headerStart(lines, done, i)
            val header = lines.subList(start, i)
            val region = lines.subList(i, end + 1)
            val columns = columnsOf(header, region)
            val amountRows = region.count { it.hasAmount }
            if ((amountRows < MIN_AMOUNT_ROWS && !isEntry(region, columns)) || (columns.size < 2 && (columns.isEmpty() || amountRows < MIN_LIST_ROWS)) || readsAsSentences(region)) {
                i = end + 1
                continue
            }
            for (k in done until start) out.appendLine(lines[k].text)
            appendRegion(out, header, region, columns)
            found = true
            done = end + 1
            i = end + 1
        }
        if (!found) return null
        for (k in done until lines.size) out.appendLine(lines[k].text)
        return out.toString().trim()
    }

    private fun isEntry(region: List<Line>, columns: List<Column>): Boolean {
        if (region.size != 2 || columns.size != 2) return false
        val amounts = region.map { line -> line.cells.filter { it.isAmount }.singleOrNull() ?: return false }
        return amounts[1].right - amounts[0].right > ALIGN_TOLERANCE * region.first().size &&
            region.all { line -> line.cells.size in 2..MAX_ENTRY_CELLS && line.cells.last().isAmount }
    }

    private fun numberedRun(lines: List<Line>, first: Int): Int {
        var count = 0
        var number = 0
        var right = 0f
        for (line in lines.drop(first)) {
            val next = line.words.first().text.toIntOrNull() ?: break
            val amount = line.cells.last()
            if (line.cells.size < 2 || !amount.isAmount || line.words.size < 2) break
            if (count > 0 && (next != number + 1 || abs(amount.right - right) > ALIGN_TOLERANCE * line.size)) break
            number = next
            right = amount.right
            count++
        }
        return count
    }

    private fun appendList(out: StringBuilder, header: List<Line>, rows: List<Line>) {
        val body = rows.map { line ->
            val amount = line.cells.last()
            val label = line.words.drop(1).filter { it.right <= amount.left }
            listOf(line.words.first().text, label.joinToString(" ") { it.text }, amount.text)
        }
        val labelLeft = rows.minOf { it.words[1].left }
        val amountLeft = rows.minOf { it.cells.last().left }
        val title = if (header.isEmpty()) null else {
            val slots = Array(3) { mutableListOf<String>() }
            for (word in header.flatMap { it.words }) {
                val slot = when {
                    word.right <= labelLeft -> 0
                    word.right >= amountLeft -> 2
                    else -> 1
                }
                slots[slot].add(word.text)
            }
            slots.map { it.joinToString(" ") }
        }
        appendTable(out, title, body)
    }

    private fun readsAsSentences(lines: List<Line>): Boolean {
        val wordy = lines.count { line ->
            line.isProse || (line.hasAmount && line.cells.any { !it.isAmount && it.text.length > LONG_LABEL_CHARS })
        }
        return wordy * 2 > lines.count { it.hasAmount }
    }

    internal fun textLines(words: List<PdfWord>): List<List<PdfWord>> = toLines(words).map { it.words }

    internal fun isAmountText(text: String): Boolean = text != "-" && AMOUNT.matches(text.trim())

    private fun toLines(words: List<PdfWord>): List<Line> {
        val groups = mutableListOf<MutableList<PdfWord>>()
        for (word in words.filter { it.text.isNotBlank() }.flatMap { unglue(it) }.sortedBy { it.y }) {
            val group = groups.lastOrNull()
            if (group != null && abs(word.y - group.first().y) <= SAME_LINE * word.size) group.add(word)
            else groups.add(mutableListOf(word))
        }
        return groups.map { group ->
            Line(group.first().y, group.maxOf { it.size }, repairAmounts(group.sortedBy { it.left }))
        }
    }

    private fun unglue(word: PdfWord): List<PdfWord> {
        val match = GLUED_CURRENCY.matchEntire(word.text) ?: return listOf(word)
        val (label, currency) = match.destructured
        val cut = word.left + (word.right - word.left) * label.length / word.text.length
        return listOf(word.copy(text = label, right = cut), word.copy(text = currency, left = cut))
    }

    private fun repairAmounts(words: List<PdfWord>): List<PdfWord> {
        val out = mutableListOf<PdfWord>()
        for (word in words) {
            val last = out.lastOrNull()
            val split = last != null && out.size > 1 && CURRENCY.matches(out[out.size - 2].text) &&
                LEADING_DIGITS.matches(last.text) && isNumber(last.text + word.text)
            if (split) out[out.lastIndex] = last!!.copy(text = last.text + word.text, right = word.right)
            else out.add(word)
        }
        return out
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
        if (word.text == "-" || previous.text == "-") {
            if (isNumber(previous.text) || isNumber(word.text)) return false
        }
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

    internal fun isNumber(text: String): Boolean = text != "-" && AMOUNT.matches(text)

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

    private fun columnsOf(header: List<Line>, region: List<Line>): List<Column> {
        val sides = sideRow(header)
        if (sides != null) return sides.words.filter { SIDE.matches(it.text) }.map { Column(it.left, it.right) }
        val columns = mutableListOf<Column>()
        val amounts = region.flatMap { line -> line.cells.filter { it.isAmount }.map { it to line.size } }
        for ((cell, size) in amounts.sortedBy { it.first.right }) {
            val column = columns.lastOrNull()
            if (column != null && cell.right - column.right <= ALIGN_TOLERANCE * size) {
                column.left = minOf(column.left, cell.left)
                column.right = cell.right
            } else {
                columns.add(Column(cell.left, cell.right))
            }
        }
        return columns
    }

    private fun sideRow(header: List<Line>): Line? =
        header.lastOrNull { line -> line.words.count { SIDE.matches(it.text) } >= 2 }

    private fun headerStart(lines: List<Line>, done: Int, first: Int): Int {
        var start = first
        var k = first - 1
        while (k >= done && first - k <= HEADER_LINES) {
            val line = lines[k]
            if (lines[k + 1].y - line.y > ROW_GAP * line.size) break
            if (line.words.any { isNumber(it.text) }) break
            if (HEADER.containsMatchIn(line.text) && line.cells.size > 1) start = k
            k--
        }
        return start
    }

    private fun appendRegion(out: StringBuilder, header: List<Line>, region: List<Line>, columns: List<Column>) {
        var title: List<String>? = if (header.isEmpty()) null else headerRow(header, columns)
        val rows = mutableListOf<Array<MutableList<String>>>()
        val pending = mutableListOf<String>()
        fun flush() {
            if (rows.isEmpty()) return
            if (rows.size == 1 && title == null && pending.first().first().isLowerCase()) {
                pending.forEach { out.appendLine(it) }
                pending.clear()
                rows.clear()
                return
            }
            pending.clear()
            appendTable(out, title, tidy(gather(rows.map { row -> row.map { it.joinToString(" ") } })))
            rows.clear()
            title = null
        }
        for (line in region) {
            if (!line.hasAmount && isNote(line)) {
                flush()
                out.appendLine(line.text)
                continue
            }
            val slots = emptySlots(columns)
            var afterAmount = false
            for (cell in line.cells) {
                val slot = bodySlot(cell, columns, line.size)
                if (cell.isDash && slot % 2 == 0 && afterAmount) {
                    val free = columns.indices.map { it * 2 + 1 }.firstOrNull { it > slot && slots[it].isEmpty() }
                    if (free != null) slots[free].add(cell.text)
                } else {
                    slots[slot].add(cell.text)
                }
                afterAmount = cell.isAmount || cell.isDash
            }
            rows.add(slots)
            pending.add(line.text)
        }
        flush()
    }

    private fun isNote(line: Line): Boolean {
        val text = line.text.trim()
        return line.isProse || text.startsWith("(") || text.startsWith(")") || text.endsWith(")") || NOTE_MARKER.containsMatchIn(text)
    }

    private fun emptySlots(columns: List<Column>) = Array(columns.size * 2 + 1) { mutableListOf<String>() }

    private fun gather(rows: List<List<String>>): List<List<String>> {
        val result = rows.map { it.toMutableList() }
        for (slot in 2 until result.first().size step 2) {
            val only = result.singleOrNull { it[slot].isNotEmpty() } ?: continue
            if (result.size > 1 && only[0].isEmpty()) {
                only[0] = only[slot]
                only[slot] = ""
            }
        }
        return result
    }

    internal fun tidy(rows: List<List<String>>): List<List<String>> {
        val out = mutableListOf<MutableList<String>>()
        for (row in rows) {
            val cells = row.toMutableList()
            val previous = out.lastOrNull()
            val label = cells.first()
            val others = cells.drop(1)
            if (previous != null && NUMBER_ONLY.matches(label) && others.all { it.isEmpty() }) {
                previous[0] = withDay(previous[0], label)
            } else if (previous != null && NUMBER_ONLY.matches(label) && previous.drop(1).all { it.isEmpty() } &&
                previous[0].isNotEmpty()
            ) {
                cells[0] = "$label ${previous[0]}"
                out[out.lastIndex] = cells
            } else {
                out.add(cells)
            }
        }
        return out
    }

    private fun withDay(label: String, day: String): String {
        val month = MONTH.find(label) ?: return "$day $label".trim()
        return "${month.value} $day ${label.substring(month.range.last + 1).trim()}".trim()
    }

    internal fun appendTable(out: StringBuilder, title: List<String>?, body: List<List<String>>) {
        val width = body.first().size
        val head = title ?: List(width) { "" }
        val rows = listOf(head) + body
        val used = head.indices.filter { slot -> rows.any { it[slot].isNotEmpty() } }
        out.appendLine()
        rows.forEachIndexed { index, row ->
            out.appendLine(used.joinToString(" | ", "| ", " |") { row[it].replace('|', '/') })
            if (index == 0) out.appendLine(used.joinToString(" | ", "| ", " |") { "---" })
        }
        out.appendLine()
    }

    private fun headerRow(header: List<Line>, columns: List<Column>): List<String> {
        val slots = emptySlots(columns)
        val sides = sideRow(header)
        for (line in header) {
            for (word in line.words) {
                val center = (word.left + word.right) / 2
                val before = columns.count { it.right <= center }
                if (center < columns.first().left - word.size) {
                    slots[0].add(word.text)
                } else if (sides != null && line !== sides) {
                    for (column in pairOf(columns, center)) slots[column * 2 + 1].add(word.text)
                } else {
                    val index = columns.indexOfFirst { center >= it.left - word.size && center <= it.right + word.size }
                    val column = if (index >= 0) index else minOf(before, columns.lastIndex)
                    slots[column * 2 + 1].add(word.text)
                }
            }
        }
        return slots.map { it.joinToString(" ") }
    }

    private fun pairOf(columns: List<Column>, center: Float): List<Int> {
        val pairs = columns.indices.chunked(2)
        return pairs.minBy { pair -> abs((columns[pair.first()].left + columns[pair.last()].right) / 2 - center) }
    }

    private fun bodySlot(cell: Cell, columns: List<Column>, size: Float): Int {
        if (cell.isAmount || cell.isDash) {
            val center = (cell.left + cell.right) / 2
            val nearest = columns.indices.minBy {
                minOf(abs(columns[it].right - cell.right), abs((columns[it].left + columns[it].right) / 2 - center))
            }
            val column = columns[nearest]
            val distance = minOf(abs(column.right - cell.right), abs((column.left + column.right) / 2 - center))
            if (distance <= ALIGN_TOLERANCE * 2 * size) return nearest * 2 + 1
        }
        return columns.count { it.right <= cell.left } * 2
    }
}
