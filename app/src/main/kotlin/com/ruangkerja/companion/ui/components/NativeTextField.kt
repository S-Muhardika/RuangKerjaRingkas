package com.ruangkerja.companion.ui.components

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import com.ruangkerja.companion.editor.core.HeadingLineMarker
import com.ruangkerja.companion.editor.core.InlineStyleRange
import com.ruangkerja.companion.editor.core.LiveStylePalette
import com.ruangkerja.companion.editor.core.NativeTextState
import com.ruangkerja.companion.editor.core.applyLiveSpans
import com.ruangkerja.companion.editor.core.extractHeadingLines
import com.ruangkerja.companion.editor.core.extractInlineStyles
import com.ruangkerja.companion.ui.theme.AppAccent
import com.ruangkerja.companion.ui.theme.AppTextDim
import com.ruangkerja.companion.ui.theme.AppTextMuted
import com.ruangkerja.companion.ui.theme.Success

private class SelectionAwareEditText(context: Context, attrs: AttributeSet? = null) : EditText(context, attrs) {
    var onSelectionChange: ((Int, Int) -> Unit)? = null
    override fun onSelectionChanged(selStart: Int, selEnd: Int) {
        super.onSelectionChanged(selStart, selEnd)
        onSelectionChange?.invoke(selStart, selEnd)
    }
}

@Composable
internal fun NativeTextField(
    state: NativeTextState,
    modifier: Modifier = Modifier,
    textColor: Color,
    fontSizeSp: Float = 12f,
    placeholder: String? = null,
    shouldHaveFocus: Boolean = false,
    focusRequestToken: Int = 0,
    onFocusChanged: ((Boolean) -> Unit)? = null
) {
    val accentArgb = AppAccent.toArgb()
    val dimArgb = AppTextDim.toArgb()
    val mutedArgb = AppTextMuted.toArgb()
    val successArgb = Success.toArgb()
    val textColorArgb = textColor.toArgb()
    val palette = remember(accentArgb, dimArgb, mutedArgb, successArgb) {
        LiveStylePalette(accent = accentArgb, dim = dimArgb, muted = mutedArgb, success = successArgb, codeBg = 0x22FFFFFF.toInt())
    }
    val appliedSpans = remember { mutableListOf<Any>() }
    val currentOnFocusChanged = rememberUpdatedState(onFocusChanged)
    val lastAppliedFocusToken = remember { intArrayOf(focusRequestToken - 1) }

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            SelectionAwareEditText(ctx).apply {
                inputType = android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                    android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                setPadding(0, 0, 0, 0)
                minHeight = 0
                gravity = Gravity.TOP or Gravity.START
                includeFontPadding = false
                textSize = fontSizeSp
                setTextColor(textColorArgb)
                setHintTextColor(dimArgb)
                setText(state.text)
                setSelection(state.selectionStart.coerceIn(0, state.text.length), state.selectionEnd.coerceIn(0, state.text.length))
                hint = placeholder
                imeOptions = android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI
                onSelectionChange = { s, e ->
                    state.syncFromEditable(text?.toString().orEmpty(), extractInlineStyles(editableText), extractHeadingLines(editableText), s, e)
                }
                addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                    override fun afterTextChanged(s: Editable?) {
                        if (s == null) return
                        val extractedStyles = extractInlineStyles(s)
                        val extractedHeadings = extractHeadingLines(s)
                        applyLiveSpans(s, extractedStyles, extractedHeadings, appliedSpans, palette, resources.displayMetrics)
                        state.syncFromEditable(s.toString(), extractedStyles, extractedHeadings, selectionStart, selectionEnd)
                    }
                })
                setOnFocusChangeListener { _, hasFocus -> currentOnFocusChanged.value?.invoke(hasFocus) }
                applyLiveSpans(editableText, state.inlineStyles, state.headingLines, appliedSpans, palette, resources.displayMetrics)
            }
        },
        update = { editText ->
            val stateText = state.text
            val stateStyles = state.inlineStyles
            val stateHeadingLines = state.headingLines
            val stateSelStart = state.selectionStart.coerceIn(0, stateText.length)
            val stateSelEnd = state.selectionEnd.coerceIn(0, stateText.length)
            val currentText = editText.text?.toString().orEmpty()
            val currentStyles = extractInlineStyles(editText.editableText)
            val currentHeadingLines = extractHeadingLines(editText.editableText)
            val textChanged = currentText != stateText
            val stylesChanged = !stylesEqual(currentStyles, stateStyles)
            val headingLinesChanged = !headingLinesEqual(currentHeadingLines, stateHeadingLines)
            if (textChanged || stylesChanged || headingLinesChanged) {
                if (textChanged) editText.setText(stateText)
                applyLiveSpans(editText.editableText, stateStyles, stateHeadingLines, appliedSpans, palette, editText.resources.displayMetrics)
                editText.setSelection(stateSelStart, stateSelEnd)
            } else if (editText.selectionStart != stateSelStart || editText.selectionEnd != stateSelEnd) {
                editText.setSelection(stateSelStart, stateSelEnd)
            }
            editText.setTextColor(textColorArgb)
            if (shouldHaveFocus && focusRequestToken != lastAppliedFocusToken[0]) {
                if (!editText.hasFocus()) editText.requestFocus()
                val imm = editText.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                imm?.showSoftInput(editText, InputMethodManager.SHOW_FORCED)
            }
            lastAppliedFocusToken[0] = focusRequestToken
        }
    )
}

private fun stylesEqual(a: List<InlineStyleRange>, b: List<InlineStyleRange>): Boolean {
    if (a.size != b.size) return false
    val sa = a.sortedWith(compareBy({ it.start }, { it.end }, { it.style }))
    val sb = b.sortedWith(compareBy({ it.start }, { it.end }, { it.style }))
    return sa == sb
}

private fun headingLinesEqual(a: List<HeadingLineMarker>, b: List<HeadingLineMarker>): Boolean {
    if (a.size != b.size) return false
    val sa = a.sortedWith(compareBy({ it.start }, { it.end }, { it.level }))
    val sb = b.sortedWith(compareBy({ it.start }, { it.end }, { it.level }))
    return sa == sb
}
