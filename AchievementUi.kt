package com.arc.academia.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arc.academia.data.Achievements

fun achIcon(key: String): ImageVector = when (key) {
    "start" -> Icons.Rounded.Flag
    "fire" -> Icons.Rounded.LocalFireDepartment
    "clock" -> Icons.Rounded.Schedule
    "book" -> Icons.Rounded.MenuBook
    "moon" -> Icons.Rounded.NightsStay
    "sun" -> Icons.Rounded.WbSunny
    "star" -> Icons.Rounded.Star
    "trophy" -> Icons.Rounded.EmojiEvents
    "globe" -> Icons.Rounded.Public
    "word" -> Icons.Rounded.Spellcheck
    "target" -> Icons.Rounded.TrackChanges
    "bolt" -> Icons.Rounded.Bolt
    else -> Icons.Rounded.AutoAwesome
}

@Composable
fun AchievementDialog(ids: List<String>, onDismiss: () -> Unit) {
    val defs = ids.mapNotNull { id -> Achievements.all.firstOrNull { it.id == id } }
    if (defs.isEmpty()) {
        LaunchedEffect(Unit) { onDismiss() }
        return
    }
    ArcDialog(
        title = if (defs.size == 1) "Achievement unlocked" else "${defs.size} achievements unlocked",
        onDismiss = onDismiss,
        confirmText = "Nice",
        onConfirm = onDismiss,
        dismissText = ""
    ) {
        val inf = rememberInfiniteTransition(label = "ach")
        val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart), label = "ring")
        val pulse by inf.animateFloat(0.92f, 1.08f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulse")
        val ringC = A.accent
        Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(150.dp)) {
                for (k in 0..1) {
                    val p = (t + k * 0.5f) % 1f
                    drawCircle(
                        ringC.copy(alpha = (1f - p) * 0.6f),
                        radius = size.minDimension * (0.28f + 0.22f * p),
                        center = Offset(size.width / 2f, size.height / 2f),
                        style = Stroke(width = 3f)
                    )
                }
            }
            Box(
                Modifier
                    .size(76.dp)
                    .graphicsLayer { scaleX = pulse; scaleY = pulse }
                    .clip(CircleShape)
                    .background(A.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(achIcon(defs.first().icon), null, tint = A.onPrimary, modifier = Modifier.size(38.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        defs.take(6).forEach { d ->
            Column(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(d.title, style = MaterialTheme.typography.titleMedium, color = A.text, textAlign = TextAlign.Center)
                Text(d.desc, style = MaterialTheme.typography.bodyMedium, color = A.textDim, textAlign = TextAlign.Center)
            }
        }
        if (defs.size > 6) Text("and ${defs.size - 6} more", color = A.textDim, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

