package com.ruangkerja.companion.ui.components

import androidx.compose.ui.text.input.KeyboardCapitalization

enum class TextCaps {
    Sentences,
    Words,
    None
}

internal fun TextCaps.toKeyboard(): KeyboardCapitalization = when (this) {
    TextCaps.Sentences -> KeyboardCapitalization.Sentences
    TextCaps.Words -> KeyboardCapitalization.Words
    TextCaps.None -> KeyboardCapitalization.None
}
