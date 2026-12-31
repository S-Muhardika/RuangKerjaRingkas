package com.ruangkerja.companion.ocr

import kotlin.math.abs

data class PdfRule(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val isHorizontal = bottom - top < THIN && right - left >= THIN
    val isVertical = right - left < THIN && bottom - top >= THIN

    private companion object {
        const val THIN = 2.5f
    }
}

object PdfGridLayout {
    private const val TOUCH = 2f
    private const val SAME_EDGE = 4f
    private const val BASELINE_LIFT = 0.3f
    private const val MAX_HEADER_LINES = 4
    private const val MAX_SIDE_LINE = 6
    private const val SIDE_GAP = 1.5f
    private const val MAX_WRAPPED = 3
    private val SIDE = Regex("(?i)debet|debit|kredit|D|K")
    private val ROW_NUMBER = Regex("\\d{1,3}")

    private class Grid(val vertical: List<PdfRule>, val rules: List<PdfRule>) {
        val left = rules.minOf { it.left }
        val right = rules.maxOf { it.right }
        val top = rules.minOf { it.top }
        val bottom = rules.maxOf { it.bottom }
        val edges = distinct(vertical.map { (it.left + it.right) / 2 })
        val rows = distinct(rules.filter { it.isHorizontal }.map { (it.top + it.bottom) / 2 })

        fun contains(word: PdfWord): Boolean {
            val x = (word.left + word.right) / 2
            val y = word.y - BASELINE_LIFT * word.size
            return x > left && x < right && y > top && y < bottom
        }

        fun span(word: PdfWord): IntRange {
            val x = (word.left + word.right) / 2
            val y = word.y - BASELINE_LIFT * word.size
            val present = edges.indices.filter { index ->
                index == 0 || index == edges.lastIndex || vertical.any {
                    abs((it.left + it.right) / 2 - edges[index]) <= SAME_EDGE && y >= it.top - TOUCH && y <= it.bottom + TOUCH
                }
            }
            val first = present.lastOrNull { edges[it] <= x } ?: 0
            val end = present.firstOrNull { edges[it] > x } ?: edges.lastIndex
            return first until maxOf(end, first + 1)
        }
    }

    private class Cell(val span: IntRange, val text: String)

    fun render(words: List<PdfWord>, rules: List<PdfRule>): String? {
        val grids = grids(rules).sortedBy { it.top }
        val tables = mutableListOf<Pair<Grid, String>>()
        var free = words
        for (grid in grids) {
            val inside = free.filter { grid.contains(it) }
            val table = table(grid, inside) ?: continue
            tables.add(grid to table)
            free = free - inside.toSet()
        }
        if (tables.isEmpty()) return null
        val out = StringBuilder()
        var remaining = free
        for ((grid, table) in tables) {
            val above = remaining.filter { it.y - BASELINE_LIFT * it.size <= grid.top }
            remaining = remaining - above.toSet()
            appendText(out, above)
            out.appendLine().appendLine(table).appendLine()
        }
        appendText(out, remaining)
        return out.toString().trim()
    }

    private fun appendText(out: StringBuilder, words: List<PdfWord>) {
        if (words.isEmpty()) return
        val text = PdfTableLayout.render(words)
            ?: PdfTableLayout.textLines(words).joinToString("\n") { line -> line.joinToString(" ") { it.text } }
        out.appendLine(text)
    }

    private fun grids(rules: List<PdfRule>): List<Grid> {
        val lines = rules.filter { it.isHorizontal || it.isVertical }
        val parent = IntArray(lines.size) { it }
        fun root(index: Int): Int {
            var i = index
            while (parent[i] != i) {
                parent[i] = parent[parent[i]]
                i = parent[i]
            }
            return i
        }
        for (i in lines.indices) {
            for (j in i + 1 until lines.size) {
                if (touches(lines[i], lines[j])) parent[root(i)] = root(j)
            }
        }
        return lines.indices.groupBy { root(it) }.values.mapNotNull { group ->
            val members = group.map { lines[it] }
            val vertical = members.filter { it.isVertical }
            if (vertical.isEmpty()) return@mapNotNull null
            Grid(vertical, members).takeIf { it.edges.size >= 3 && it.rows.size >= 2 }
        }
    }

    private fun touches(a: PdfRule, b: PdfRule): Boolean =
        a.left <= b.right + TOUCH && b.left <= a.right + TOUCH && a.top <= b.bottom + TOUCH && b.top <= a.bottom + TOUCH

    private fun distinct(values: List<Float>): List<Float> {
        val out = mutableListOf<Float>()
        for (value in values.sorted()) {
            if (out.isEmpty() || value - out.last() > SAME_EDGE) out.add(value)
        }
        return out
    }

    private fun table(grid: Grid, words: List<PdfWord>): String? {
        val split = withSideColumns(grid, words)
        if (split !== grid) return table(split, words)
        val bands = words.groupBy { word -> grid.rows.count { it < word.y - BASELINE_LIFT * word.size } }
        val banded = bands.toSortedMap().entries.flatMap { (band, inBand) ->
            PdfTableLayout.textLines(inBand).map { band to cells(grid, it) }
        }
        val lines = banded.map { it.second }
        if (lines.count { it.size >= 2 } < 2) return null
        val width = grid.edges.size - 1
        val headerCount = headerCount(lines)
        val header = lines.take(headerCount)
        val titles = header.filter { line -> line.size == 1 && line.first().span.count() >= width }
        val labels = List(width) { column ->
            (header - titles.toSet()).flatMap { line -> line.filter { column in it.span }.map { it.text } }
                .joinToString(" ")
        }
        val rows = lines.drop(headerCount)
        val blank = rows.isEmpty() && header.any { isSideHeader(it) }
        if (rows.isEmpty() && !blank) return null
        if (rows.any { line -> line.any { runsAcross(it) } }) {
            val extended = extended(grid)
            return if (grid.vertical.any { it.bottom < grid.bottom - SAME_EDGE }) table(extended, words) else null
        }
        val filled = banded.drop(headerCount).map { (band, line) ->
            val slots = Array(width) { mutableListOf<String>() }
            for (cell in line) place(slots, cell)
            band to slots.map { it.joinToString(" ") }
        }
        val body = joinWrapped(filled)
        val out = StringBuilder()
        for (title in titles) out.appendLine(title.first().text)
        val groups = mutableListOf<MutableList<Int>>()
        for (column in 0 until width) {
            val previous = groups.lastOrNull()
            if (previous != null && labels[column].isNotEmpty() && labels[previous.first()] == labels[column]) previous.add(column)
            else groups.add(mutableListOf(column))
        }
        val head = groups.map { labels[it.first()] }.takeIf { row -> row.any { it.isNotEmpty() } }
        val merged = body.map { row -> groups.map { group -> group.map { row[it] }.filter { it.isNotEmpty() }.joinToString(" ") } }
        if (blank && head != null) {
            out.appendLine(head.joinToString(" | ", "| ", " |"))
            out.appendLine(head.joinToString("|", "|", "|") { "---" })
            out.appendLine(head.joinToString("|", "|", "|") { "  " })
        } else {
            PdfTableLayout.appendTable(out, head, PdfTableLayout.tidy(merged))
        }
        return out.toString().trim()
    }

    private fun headerCount(lines: List<List<Cell>>): Int {
        val firstAmount = lines.indexOfFirst { line -> line.any { PdfTableLayout.isAmountText(it.text) } }
        var sides = lines.take(MAX_SIDE_LINE).indexOfFirst { line -> isSideHeader(line) }
        val under = lines.getOrNull(sides + 1)
        if (sides >= 0 && under != null && words(under).all { SIDE.matches(it) }) sides++
        return when {
            firstAmount in 1..MAX_HEADER_LINES -> firstAmount
            sides >= 0 && (firstAmount < 0 || sides < firstAmount) -> sides + 1
            firstAmount == 0 -> 0
            else -> 1
        }
    }

    private fun joinWrapped(rows: List<Pair<Int, List<String>>>): List<List<String>> =
        rows.groupBy { it.first }.values.flatMap { group ->
            val lines = group.map { it.second }
            val withAmount = lines.count { line -> line.any { PdfTableLayout.isAmountText(it) } }
            if (lines.size in 2..MAX_WRAPPED && withAmount == 1) {
                listOf(lines.first().indices.map { column ->
                    lines.map { it[column] }.filter { it.isNotEmpty() }.joinToString(" ")
                })
            } else {
                lines
            }
        }

    private fun extended(grid: Grid): Grid {
        val added = grid.vertical.map { PdfRule(it.left, it.top, it.right, grid.bottom) }
        return Grid(added, grid.rules + added)
    }

    private fun isSideHeader(line: List<Cell>): Boolean {
        val sides = words(line).filter { SIDE.matches(it) }
        return sides.size >= 2 && sides.zipWithNext().none { it.first.equals(it.second, ignoreCase = true) }
    }

    private fun words(line: List<Cell>): List<String> = line.flatMap { it.text.split(' ') }

    private fun runsAcross(cell: Cell): Boolean {
        val tokens = cell.text.split(' ')
        return cell.span.count() > 1 && tokens.size > 1 && PdfTableLayout.isAmountText(tokens.last())
    }

    private fun place(slots: Array<MutableList<String>>, cell: Cell) {
        val number = cell.text.substringBefore(' ')
        val rest = cell.text.substringAfter(' ', "")
        val dashes = cell.text.split(' ')
        if (cell.span.count() >= dashes.size && dashes.size > 1 && dashes.all { it == "-" }) {
            dashes.forEachIndexed { offset, dash -> slots[cell.span.first + offset].add(dash) }
        } else if (cell.span.count() > 1 && ROW_NUMBER.matches(number) && rest.isNotEmpty()) {
            slots[cell.span.first].add(number)
            slots[cell.span.first + 1].add(rest)
        } else {
            slots[cell.span.first].add(cell.text)
        }
    }

    private fun withSideColumns(grid: Grid, words: List<PdfWord>): Grid {
        val added = PdfTableLayout.textLines(words).flatMap { line ->
            line.zipWithNext().filter { (first, second) ->
                SIDE.matches(first.text) && SIDE.matches(second.text) &&
                    !first.text.equals(second.text, ignoreCase = true) &&
                    second.left - first.right > SIDE_GAP * first.size && grid.span(first) == grid.span(second)
            }.map { (first, second) ->
                val middle = (first.right + second.left) / 2
                PdfRule(middle, first.y - first.size, middle, grid.bottom)
            }
        }.distinctBy { (it.left / SAME_EDGE).toInt() }
        if (added.isEmpty()) return grid
        return Grid(grid.vertical + added, grid.rules + added)
    }

    private fun cells(grid: Grid, line: List<PdfWord>): List<Cell> {
        val out = mutableListOf<Pair<IntRange, MutableList<String>>>()
        for (word in line) {
            val span = grid.span(word)
            val last = out.lastOrNull()
            if (last != null && last.first == span) last.second.add(word.text) else out.add(span to mutableListOf(word.text))
        }
        return out.map { Cell(it.first, it.second.joinToString(" ")) }
    }
}
