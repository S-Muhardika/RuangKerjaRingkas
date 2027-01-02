package com.ruangkerja.companion.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.theme.*
import kotlinx.coroutines.launch

data class CardMenuAction(
    val label: String,
    val icon: ImageVector,
    val danger: Boolean = false,
    val enabled: Boolean = true,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardOverflowMenu(actions: List<CardMenuAction>, modifier: Modifier = Modifier, expanded: Boolean? = null, onExpandedChange: ((Boolean) -> Unit)? = null) {
    var internalExpanded by remember { mutableStateOf(false) }
    val isExpanded = expanded ?: internalExpanded
    val setExpanded: (Boolean) -> Unit = onExpandedChange ?: { internalExpanded = it }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    Box(modifier) {
        IconButton(onClick = { setExpanded(true) }, modifier = Modifier.size(32.dp)) {
            Icon(RkrIcon.More.vector(), "Menu", tint = AppTextDim, modifier = Modifier.size(18.dp))
        }
        if (isExpanded) {
            ModalBottomSheet(
                onDismissRequest = { setExpanded(false) },
                sheetState = sheetState,
                containerColor = AppBgCard,
                contentColor = AppText,
                dragHandle = { BottomSheetDefaults.DragHandle(color = AppBorder) }
            ) {
                Column(Modifier.navigationBarsPadding().padding(bottom = Spacing.md)) {
                    actions.forEachIndexed { idx, action ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable(enabled = action.enabled) {
                                    action.onClick()
                                    scope.launch { sheetState.hide() }.invokeOnCompletion { setExpanded(false) }
                                }
                                .padding(horizontal = Spacing.xl, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.lg)
                        ) {
                            Icon(
                                action.icon, null,
                                tint = if (!action.enabled) AppTextDim else if (action.danger) Danger else AppTextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                action.label,
                                color = if (!action.enabled) AppTextDim else if (action.danger) AppDanger else AppText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (idx < actions.lastIndex) HorizontalDivider(color = AppBorder.copy(alpha = 0.4f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    cornerRadius: Dp = Radius.card,
    contentPadding: Dp = Spacing.lg,
    content: @Composable ColumnScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.985f else 1f, tween(100), label = "s")
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(cornerRadius))
            .background(AppBgCard)
            .then(
                if (onClick != null) Modifier.combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick?.let { longClick -> { haptic.performHapticFeedback(HapticFeedbackType.LongPress); longClick() } }
                ) else Modifier
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun IconBox(icon: ImageVector, tint: Color = AppAccent, bg: Color = AppAccentSoft, size: Int = 44, shape: Shape = RoundedCornerShape(Radius.card)) {
    Box(
        Modifier.size(size.dp).clip(shape).background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size((size * 0.46f).dp))
    }
}

@Composable
fun Pill(text: String, color: Color, icon: ImageVector? = null) {
    Row(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) Icon(icon, null, tint = color, modifier = Modifier.size(11.dp))
        Text(text, color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun EyebrowLabel(text: String, color: Color = AppText, modifier: Modifier = Modifier) {
    Text(
        text, color = color, fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
    )
}

@Composable
fun PrimaryBtn(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, icon: ImageVector? = null, loading: Boolean = false, trailingIcon: Boolean = false) {
    Button(
        onClick = onClick, modifier = modifier.height(48.dp), enabled = enabled && !loading,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppAccent, contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = AppAccent.copy(alpha = 0.3f), disabledContentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        if (loading) { CircularProgressIndicator(Modifier.size(15.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary); Spacer(Modifier.width(8.dp)) }
        else if (icon != null && !trailingIcon) { Icon(icon, null, Modifier.size(15.dp)); Spacer(Modifier.width(6.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        if (!loading && icon != null && trailingIcon) { Spacer(Modifier.width(6.dp)); Icon(icon, null, Modifier.size(15.dp)) }
    }
}

@Composable
fun GhostBtn(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, color: Color = AppText, icon: ImageVector? = null) {
    OutlinedButton(
        onClick = onClick, modifier = modifier.height(48.dp), enabled = enabled,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color),
        border = BorderStroke(1.dp, AppBorder)
    ) {
        if (icon != null) { Icon(icon, null, Modifier.size(14.dp)); Spacer(Modifier.width(5.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun AppInput(
    value: String, onChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier, singleLine: Boolean = true, minLines: Int = 1,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(Radius.control),
    caps: TextCaps = TextCaps.Sentences,
    maxLines: Int = Int.MAX_VALUE
) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = AppTextDim, fontSize = 14.sp) },
        singleLine = singleLine, minLines = minLines, maxLines = if (singleLine) 1 else maxLines,
        keyboardOptions = keyboardOptions.copy(capitalization = caps.toKeyboard()), visualTransformation = visualTransformation, trailingIcon = trailing, leadingIcon = leading,
        shape = shape,
        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp, color = AppText),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor    = AppAccent,
            unfocusedBorderColor  = AppBorder,
            focusedContainerColor = AppBgMuted,
            unfocusedContainerColor = AppBgMuted,
            focusedTextColor      = AppText,
            unfocusedTextColor    = AppText,
            cursorColor           = AppAccent
        )
    )
}

@Composable
fun AppInputFlat(value: String, onChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier, singleLine: Boolean = true, minLines: Int = 1, maxLength: Int? = null, caps: TextCaps = TextCaps.Sentences) {
    Column(modifier) {
        BasicTextField(
            value = value, onValueChange = { if (maxLength == null || it.length <= maxLength) onChange(it) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, color = AppText),
            cursorBrush = SolidColor(AppAccent),
            singleLine = singleLine, minLines = minLines,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(capitalization = caps.toKeyboard()),
            decorationBox = { inner ->
                Box { if (value.isEmpty()) Text(placeholder, color = AppTextDim, fontSize = 13.sp); inner() }
            }
        )
        if (maxLength != null) {
            Text("${value.length}/$maxLength", color = AppTextDim, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().wrapContentWidth(Alignment.End).padding(top = 2.dp))
        }
        HorizontalDivider(color = AppBorder, thickness = 1.dp, modifier = Modifier.padding(top = 7.dp))
    }
}

@Composable
fun EmptyIconBadge(icon: ImageVector, tint: Color = AppAccent, bg: Color = AppAccentSoft, size: Int = 64) {
    Box(Modifier.size((size * 1.4f).dp), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().clip(CircleShape).background(tint.copy(alpha = 0.08f)))
        Box(
            Modifier
                .size(size.dp)
                .clip(RoundedCornerShape((size * 0.28f).dp))
                .background(bg)
                .border(1.dp, tint.copy(alpha = 0.12f), RoundedCornerShape((size * 0.28f).dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size((size * 0.44f).dp))
        }
    }
}

@Composable
fun Modifier.emptyEntrance(): Modifier {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val entranceAlpha by animateFloatAsState(if (visible) 1f else 0f, tween(320), label = "emptyAlpha")
    val entranceScale by animateFloatAsState(if (visible) 1f else 0.94f, tween(320, easing = FastOutSlowInEasing), label = "emptyScale")
    return this.graphicsLayer { alpha = entranceAlpha; scaleX = entranceScale; scaleY = entranceScale }
}

@Composable
fun EmptyView(
    icon: ImageVector,
    title: String,
    sub: String = "",
    actionLabel: String? = null,
    actionIcon: ImageVector? = null,
    actionLoading: Boolean = false,
    onAction: (() -> Unit)? = null,
    illustration: RkrIllustration? = null
) {
    Column(
        Modifier
            .fillMaxWidth()
            .emptyEntrance()
            .clip(RoundedCornerShape(Radius.card))
            .border(1.5.dp, AppBorder, RoundedCornerShape(Radius.card), PathEffect.dashPathEffect(floatArrayOf(10f, 6f)))
            .padding(vertical = 44.dp, horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (illustration != null) RkrIllustrationImage(illustration) else EmptyIconBadge(icon)
        Spacer(Modifier.height(18.dp))
        Text(title, color = AppText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        if (sub.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(sub, color = AppTextMuted, fontSize = 13.sp, lineHeight = 19.sp, textAlign = TextAlign.Center)
        }
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            PrimaryBtn(actionLabel, onAction, icon = actionIcon, loading = actionLoading)
        }
    }
}

@Composable
fun EmptyHint(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        IconBox(icon, size = 32, shape = CircleShape)
        Text(text, color = AppTextMuted, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f, fill = false))
    }
}

private fun Modifier.border(width: Dp, color: Color, shape: RoundedCornerShape, pathEffect: PathEffect): Modifier =
    this.drawBehind {
        val strokeWidth = width.toPx()
        val paint = androidx.compose.ui.graphics.Paint().apply {
            this.color = color
            this.pathEffect = pathEffect
            this.style = androidx.compose.ui.graphics.PaintingStyle.Stroke
            this.strokeWidth = strokeWidth
        }
        drawContext.canvas.drawRoundRect(
            strokeWidth / 2, strokeWidth / 2,
            size.width - strokeWidth / 2, size.height - strokeWidth / 2,
            shape.topStart.toPx(size, this), shape.topStart.toPx(size, this), paint
        )
    }

@Composable
fun AppDialog(title: String, onDismiss: () -> Unit, icon: ImageVector? = null, content: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(AppBgCard, RoundedCornerShape(Radius.dialog))
                .border(1.dp, AppBorder, RoundedCornerShape(Radius.dialog))
                .padding(Spacing.xxl)
        ) {
            if (icon != null) {
                IconBox(icon, shape = CircleShape)
                Spacer(Modifier.height(Spacing.md))
            }
            Text(title, color = AppText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(Spacing.lg))
            content()
        }
    }
}

@Composable
fun cappedStatusBarTopPadding(max: Dp = 32.dp): Dp {
    val reported = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    return reported.coerceAtMost(max)
}

@Composable
fun AppHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    titleContent: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Column(modifier.fillMaxWidth().background(AppBg).padding(top = cappedStatusBarTopPadding())) {
        Row(
            Modifier.fillMaxWidth().padding(start = if (onBack != null) 4.dp else Spacing.lg, end = Spacing.sm, top = Spacing.sm, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(RkrIcon.Back.vector(), "Kembali", tint = AppAccent)
                }
            }
            Column(Modifier.weight(1f)) {
                if (titleContent != null) titleContent()
                else Text(title, color = AppText, fontWeight = FontWeight.Bold, fontSize = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!subtitle.isNullOrBlank()) Text(subtitle, color = AppTextMuted, fontSize = 12.sp, maxLines = 1, modifier = Modifier.padding(top = 1.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }
        HorizontalDivider(color = AppBorder, thickness = 1.dp)
    }
}

@Composable
fun EntranceItem(index: Int, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay((index.coerceAtMost(8)) * 24L); visible = true }
    AnimatedVisibility(visible = visible, enter = fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 5 }) { content() }
}

data class SpeedDialItem(val label: String, val icon: ImageVector, val onClick: () -> Unit)

@Composable
fun SpeedDialFab(items: List<SpeedDialItem>, mainIcon: ImageVector? = null, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier.fillMaxSize()) {
        AnimatedVisibility(visible = expanded, enter = fadeIn(tween(150)), exit = fadeOut(tween(150))) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { expanded = false })
        }
        Column(Modifier.align(Alignment.BottomEnd).padding(bottom = 20.dp, end = 16.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items.forEachIndexed { i, item ->
                AnimatedVisibility(visible = expanded, enter = fadeIn(tween(120, i * 35)) + slideInVertically(tween(160, i * 35)) { it / 2 }, exit = fadeOut(tween(80)) + slideOutVertically(tween(100)) { it / 2 }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.background(AppBgCard, RoundedCornerShape(Radius.control)).border(1.dp, AppBorder, RoundedCornerShape(Radius.control)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Text(item.label, color = AppText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                        SmallFloatingActionButton(onClick = { item.onClick(); expanded = false }, containerColor = AppBgCard, contentColor = AppAccent, shape = RoundedCornerShape(12.dp)) {
                            Icon(item.icon, item.label, Modifier.size(19.dp))
                        }
                    }
                }
            }
            val rotation by animateFloatAsState(if (expanded) 45f else 0f, tween(200), label = "r")
            FloatingActionButton(onClick = { expanded = !expanded }, containerColor = AppAccent, contentColor = MaterialTheme.colorScheme.onPrimary, shape = RoundedCornerShape(16.dp)) {
                Icon(mainIcon ?: RkrIcon.Add.vector(), null, Modifier.size(22.dp).rotate(rotation))
            }
        }
    }
}

@Composable
fun IconActionBtn(icon: ImageVector, contentDescription: String, iconSize: Dp, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
        Icon(icon, contentDescription, tint = AppTextMuted, modifier = Modifier.size(iconSize))
    }
}
