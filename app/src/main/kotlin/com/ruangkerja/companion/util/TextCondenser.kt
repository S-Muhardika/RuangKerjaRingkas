package com.ruangkerja.companion.util

internal object TextCondenser {
    fun fit(text: String, budget: Int): String {
        if (budget <= 0) return ""
        if (text.length <= budget) return text
        val condensed = MindMapCondenser.condense(listOf("" to text), budget).firstOrNull().orEmpty()
        return condensed.ifBlank { text.take(budget) }.let { if (it.length > budget) it.take(budget) else it }
    }
}
