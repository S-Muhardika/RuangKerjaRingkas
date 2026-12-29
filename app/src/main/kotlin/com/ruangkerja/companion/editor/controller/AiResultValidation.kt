package com.ruangkerja.companion.editor.controller

private val LENGTH_FAITHFUL_ACTIONS = setOf("rewrite", "improve", "tone")

private const val MIN_LENGTH_RATIO = 0.65

private val NUMBER = Regex("\\d+(?:[.,]\\d+)*")
private fun numbersIn(text: String): Set<String> = NUMBER.findAll(text).map { it.value }.toSet()

internal fun aiResultFailsValidation(action: String, originalText: String, result: String): Boolean {
    if (action !in LENGTH_FAITHFUL_ACTIONS || originalText.isBlank()) return false
    if (result.length < originalText.length * MIN_LENGTH_RATIO) return true
    return !numbersIn(originalText).all { it in result }
}
