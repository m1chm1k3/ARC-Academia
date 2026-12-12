@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.arc.academia.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun Modifier.bounceClick(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 600f),
        label = "bounce"
    )
    this
        .graphicsLayer { scaleX = s; scaleY = s }
        .clickable(interactionSource = src, indication = null, enabled = enabled, onClick = onClick)
}

fun Modifier.staggerIn(index: Int, stepMs: Int = 55): Modifier = composed {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(10) * stepMs).toLong())
        shown = true
    }
    val a by animateFloatAsState(if (shown) 1f else 0f, tween(450), label = "sa")
    val o by animateFloatAsState(if (shown) 0f else 36f, tween(500, easing = FastOutSlowInEasing), label = "so")
    this.graphicsLayer { alpha = a; translationY = o }
}

@Composable
fun ArcCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    corner: Dp = 22.dp,
    contentPadding: Dp = 18.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(corner)
    val base = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(Brush.verticalGradient(listOf(A.surface2.copy(alpha = if (A.isDark) 0.6f else 1f), A.surface)))
        .border(BorderStroke(1.dp, A.outline.copy(alpha = if (A.isDark) 0.55f else 0.8f)), shape)
    val m = if (onClick != null) base.bounceClick(onClick = onClick) else base
    Box(m.padding(contentPadding)) { content() }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) {
    Row(
        modifier.fillMaxWidth().padding(top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = A.text, modifier = Modifier.weight(1f))
        trailing?.invoke()
    }
}

@Composable
fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (enabled) A.primary else A.track)
            .bounceClick(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, null, tint = A.onPrimary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = A.onPrimary, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun SoftButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    Row(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(A.accentSoft)
            .bounceClick(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, null, tint = if (A.isDark) A.primary else A.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = if (A.isDark) A.primary else A.primary, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun ArcChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) A.primary else A.surface2, tween(220), label = "chipbg")
    val fg by animateColorAsState(if (selected) A.onPrimary else A.textDim, tween(220), label = "chipfg")
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .bounceClick(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = fg, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
fun Tag(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(8.dp))
            .background(A.accentSoft)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text, color = A.primary, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}

@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    stroke: Dp = 7.dp,
    content: @Composable () -> Unit = {}
) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing), label = "ring")
    val track = A.track
    val c1 = A.accent
    val c2 = A.primary
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val sw = stroke.toPx()
            val inset = sw / 2
            val arcSize = Size(this.size.width - sw, this.size.height - sw)
            drawArc(track, -90f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(sw, cap = StrokeCap.Round))
            if (p > 0.001f) {
                drawArc(
                    Brush.sweepGradient(listOf(c1, c2, c1)),
                    -90f, 360f * p, false, Offset(inset, inset), arcSize,
                    style = Stroke(sw, cap = StrokeCap.Round)
                )
            }
        }
        content()
    }
}

@Composable
fun ProgressBarArc(progress: Float, modifier: Modifier = Modifier, height: Dp = 8.dp) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(800, easing = FastOutSlowInEasing), label = "bar")
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(A.track)
    ) {
        Box(
            Modifier
                .fillMaxWidth(p)
                .height(height)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(A.accent, A.primary)))
        )
    }
}

@Composable
fun AnimatedCount(target: Int, style: androidx.compose.ui.text.TextStyle, color: Color, suffix: String = "") {
    val v by animateIntAsState(target, tween(900, easing = FastOutSlowInEasing), label = "count")
    Text("$v$suffix", style = style, color = color)
}

@Composable
fun ArcTextField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailing: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        trailingIcon = trailing,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = A.accent,
            unfocusedBorderColor = A.outline,
            focusedLabelColor = A.accent,
            unfocusedLabelColor = A.textDim,
            cursorColor = A.accent,
            focusedTextColor = A.text,
            unfocusedTextColor = A.text
        )
    )
}

@Composable
fun ArcSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = A.onPrimary,
            checkedTrackColor = A.accent,
            checkedBorderColor = A.accent,
            uncheckedThumbColor = A.textDim,
            uncheckedTrackColor = A.surface2,
            uncheckedBorderColor = A.outline
        )
    )
}

@Composable
fun StarRating(rating: Int, onChange: ((Int) -> Unit)?, size: Dp = 28.dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 1..5) {
            val on = i <= rating
            val sc by animateFloatAsState(if (on) 1f else 0.85f, spring(dampingRatio = 0.5f, stiffness = 400f), label = "star")
            val m = Modifier
                .size(size)
                .graphicsLayer { scaleX = sc; scaleY = sc }
            Icon(
                if (on) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                null,
                tint = if (on) A.accent else A.textDim,
                modifier = if (onChange != null) m.bounceClick { onChange(if (rating == i) 0 else i) } else m
            )
        }
    }
}

@Composable
fun EmptyState(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(vertical = 28.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GradCap(Modifier.size(54.dp).alpha(0.55f))
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = A.text, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = A.textDim, textAlign = TextAlign.Center)
    }
}

/** Custom dialog shell with a soft scale-in animation. */
@Composable
fun ArcDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmText: String? = "Save",
    onConfirm: (() -> Unit)? = null,
    confirmEnabled: Boolean = true,
    dismissText: String = "Cancel",
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val sc = remember { Animatable(0.9f) }
        val al = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            kotlinx.coroutines.coroutineScope {
                launch { sc.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 420f)) }
                launch { al.animateTo(1f, tween(200)) }
            }
        }
        Column(
            Modifier
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .fillMaxWidth()
                .graphicsLayer { scaleX = sc.value; scaleY = sc.value; alpha = al.value }
                .clip(RoundedCornerShape(28.dp))
                .background(A.surface)
                .border(BorderStroke(1.dp, A.outline), RoundedCornerShape(28.dp))
                .padding(22.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = A.text)
            Spacer(Modifier.height(14.dp))
            Column(
                Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
            ) { content() }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                if (dismissText.isNotEmpty()) TextButton(onClick = onDismiss) { Text(dismissText, color = A.textDim) }
                if (confirmText != null && onConfirm != null) {
                    Spacer(Modifier.width(8.dp))
                    PrimaryButton(confirmText, enabled = confirmEnabled, onClick = onConfirm)
                }
            }
        }
    }
}

@Composable
fun ArcTimePicker(initialMin: Int, title: String = "Select time", onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    val st = rememberTimePickerState(initialHour = (initialMin / 60) % 24, initialMinute = initialMin % 60, is24Hour = true)
    ArcDialog(title = title, onDismiss = onDismiss, confirmText = "OK", onConfirm = { onConfirm(st.hour * 60 + st.minute) }) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TimePicker(
                state = st,
                colors = TimePickerDefaults.colors(
                    clockDialColor = A.surface2,
                    clockDialSelectedContentColor = A.onPrimary,
                    clockDialUnselectedContentColor = A.text,
                    selectorColor = A.primary,
                    timeSelectorSelectedContainerColor = A.accentSoft,
                    timeSelectorUnselectedContainerColor = A.surface2,
                    timeSelectorSelectedContentColor = A.text,
                    timeSelectorUnselectedContentColor = A.textDim
                )
            )
        }
    }
}

@Composable
fun ArcDatePicker(initialDay: Long, onDismiss: () -> Unit, onConfirm: (Long) -> Unit) {
    val st = rememberDatePickerState(initialSelectedDateMillis = initialDay * 86_400_000L)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val ms = st.selectedDateMillis
                if (ms != null) onConfirm(Math.floorDiv(ms, 86_400_000L)) else onDismiss()
            }) { Text("OK", color = A.accent) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = A.textDim) } },
        colors = DatePickerDefaults.colors(containerColor = A.surface)
    ) {
        DatePicker(
            state = st,
            colors = DatePickerDefaults.colors(
                containerColor = A.surface,
                selectedDayContainerColor = A.primary,
                selectedDayContentColor = A.onPrimary,
                todayContentColor = A.accent,
                todayDateBorderColor = A.accent
            )
        )
    }
}
