package com.arc.academia.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Rise = CubicBezierEasing(0.22f, 0.61f, 0.36f, 1f)

/**
 * The cap starts flat (3 o'clock to 9 o'clock), rises slowly and tilts into
 * the 11 to 5 o'clock axis. No 3D flip. Then the app takes over.
 */
private const val TILT_DEGREES = 60f

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val glow = remember { Animatable(0f) }
    val lift = remember { Animatable(0f) }
    val tilt = remember { Animatable(0f) }
    val logoIn = remember { Animatable(0f) }
    val title = remember { Animatable(0f) }
    val rule = remember { Animatable(0f) }
    val sub = remember { Animatable(0f) }
    val liftPx = with(LocalDensity.current) { 110.dp.toPx() }
    val accent = A.accent
    val primary = A.primary

    LaunchedEffect(Unit) {
        launch { glow.animateTo(1f, tween(1400, easing = FastOutSlowInEasing)) }
        launch { logoIn.animateTo(1f, tween(600, easing = FastOutSlowInEasing)) }
        launch { lift.animateTo(1f, tween(1300, easing = Rise)) }
        launch { tilt.animateTo(TILT_DEGREES, tween(1300, easing = Rise)) }
        delay(700)
        launch { title.animateTo(1f, tween(800, easing = Rise)) }
        delay(150)
        launch { rule.animateTo(1f, tween(600, easing = Rise)) }
        sub.animateTo(1f, tween(700, easing = Rise))
        delay(500)
        onFinished()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(A.surface2, A.bg), center = Offset(540f, 800f), radius = 1300f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(200.dp)) {
                    drawCircle(
                        Brush.radialGradient(
                            listOf(accent.copy(alpha = 0.22f * glow.value), Color.Transparent),
                            center = center,
                            radius = size.minDimension / 2f
                        )
                    )
                }
                GradCap(
                    Modifier
                        .size(140.dp)
                        .graphicsLayer {
                            alpha = logoIn.value
                            val s = 0.9f + 0.1f * logoIn.value
                            scaleX = s
                            scaleY = s
                            translationY = -lift.value * liftPx
                            rotationZ = tilt.value
                        }
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "ARC",
                modifier = Modifier.graphicsLayer {
                    alpha = title.value
                    translationY = (1f - title.value) * 14f
                },
                style = TextStyle(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 36.sp,
                    letterSpacing = 10.sp,
                    color = A.text,
                    textAlign = TextAlign.Center
                )
            )
            Spacer(Modifier.height(8.dp))
            Canvas(Modifier.width(120.dp).height(2.dp)) {
                val half = 0.5f * rule.value
                drawLine(
                    accent.copy(alpha = rule.value),
                    Offset(size.width * (0.5f - half), size.height / 2f),
                    Offset(size.width * (0.5f + half), size.height / 2f),
                    strokeWidth = 2f
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "ACADEMIA",
                modifier = Modifier.graphicsLayer {
                    alpha = sub.value
                    translationY = (1f - sub.value) * 10f
                },
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Light,
                    fontSize = 13.sp,
                    letterSpacing = 9.sp,
                    color = primary,
                    textAlign = TextAlign.Center
                )
            )
        }
    }
}
