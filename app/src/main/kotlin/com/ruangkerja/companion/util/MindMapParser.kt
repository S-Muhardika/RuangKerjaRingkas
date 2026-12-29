package com.ruangkerja.companion.util

import com.ruangkerja.companion.data.db.MindMapData
import com.ruangkerja.companion.data.db.MindMapNode

object MindMapParser {
    private val headingRegex = Regex("^(#{1,6})\\s+(.+)$")
    private val bulletRegex = Regex("^\\s*(?:[-*•▪◦]|\\d+[.)])\\s+")
    private val numberedRegex = Regex("^\\s*\\d+[.)]\\s+")
    private val introRegex = Regex("^(berikut|berikut ini|rangkuman|ringkasan)\\b.*[:：]?$", RegexOption.IGNORE_CASE)

    private class Item(val depth: Int, val text: String, val numbered: Boolean, val rootCandidate: Boolean) {
        var note: String = ""
    }

    private class Builder(val label: String, val depth: Int, val numbered: Boolean, val note: String) {
        val kids = ArrayList<Builder>()
    }

    fun parseOutline(raw: String, fallbackRoot: String, forceRoot: Boolean = false): MindMapData? {
        val lines = raw.lines().map { it.replace("\t", "  ") }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return null

        val items = ArrayList<Item>()
        val plainStack = ArrayList<Int>()
        val bulletStack = ArrayList<Int>()
        var lastDepth = 0
        var afterHeading = false
        for ((i, line) in lines.withIndex()) {
            val heading = headingRegex.find(line.trim())
            val isBullet = bulletRegex.containsMatchIn(line)

            if (i == 0 && heading == null && !isBullet && introRegex.matches(line.trim())) continue

            if (heading != null) {
                val depth = heading.groupValues[1].length
                items.add(Item(depth, cleanText(heading.groupValues[2]), false, false))
                lastDepth = depth
                bulletStack.clear()
                afterHeading = true
                continue
            }
            if (isBullet) {
                afterHeading = false
                val level = bulletLevel(bulletStack, line.takeWhile { it == ' ' }.length)
                val text = cleanText(line.replace(bulletRegex, ""))
                if (text.isNotBlank()) items.add(Item(lastDepth + 1 + level, text, numberedRegex.containsMatchIn(line), false))
                continue
            }
            bulletStack.clear()
            val lvl = plainLevel(plainStack, line.takeWhile { it == ' ' }.length)
            val text = cleanText(line)
            if (text.isBlank()) continue
            if (lvl == 0 && afterHeading && items.isNotEmpty() && isSentence(text)) {
                val last = items.last()
                last.note = (last.note + " " + text).trim()
                continue
            }
            afterHeading = false
            items.add(Item(lvl, text, false, lvl == 0))
            lastDepth = lvl
        }
        if (items.isEmpty()) return null

        val useFirstAsRoot = !forceRoot && items.first().rootCandidate
        val rootLabel = if (useFirstAsRoot) items.first().text else fallbackRoot
        val body = if (useFirstAsRoot) items.drop(1) else items

        val root = Builder(rootLabel, 0, false, "")
        val stack = ArrayList<Builder>()
        stack.add(root)
        for (item in body) {
            val d = item.depth.coerceAtLeast(1)
            while (stack.size > 1 && stack.last().depth >= d) stack.removeAt(stack.size - 1)
            val b = Builder(item.text, d, item.numbered, item.note)
            stack.last().kids.add(b)
            stack.add(b)
        }
        if (root.kids.isEmpty()) return null
        return MindMapOps.sanitize(MindMapData(toNode(root)), mergeRepeats = true)
    }

    private fun toNode(b: Builder): MindMapNode {
        val kids = b.kids.map { toNode(it) }
        return MindMapNode(
            label = b.label,
            category = MindMapCategories.infer(b.label),
            children = kids,
            ordered = kids.size >= 2 && b.kids.all { it.numbered },
            note = b.note
        )
    }

    private fun isSentence(text: String): Boolean =
        text.endsWith(".") || text.endsWith("!") || text.endsWith("?") || text.split(' ').size >= 9

    private fun cleanText(s: String): String {
        val collapsed = s.trim().removePrefix("**").removeSuffix("**").trim()
            .replace(WHITESPACE_RUN, " ")
        return collapsed.take(160)
    }

    private fun bulletLevel(stack: MutableList<Int>, indent: Int): Int {
        while (stack.isNotEmpty() && indent <= stack.last() - 2) stack.removeAt(stack.size - 1)
        if (stack.isNotEmpty() && indent < stack.last() + 2) return stack.size - 1
        stack.add(indent)
        return stack.size - 1
    }

    private fun plainLevel(stack: MutableList<Int>, indent: Int): Int {
        while (stack.isNotEmpty() && indent < stack.last()) stack.removeAt(stack.size - 1)
        if (stack.isNotEmpty() && stack.last() == indent) return stack.size - 1
        stack.add(indent)
        return stack.size - 1
    }
}
